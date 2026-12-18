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
import androidx.compose.ui.semantics.role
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
import com.example.model.AuricConquerorRules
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.onClick
import com.example.combat.battlefield.BattlefieldCameraAndProjection
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.combat.battlefield.DimensionalBattlefieldCanvas
import com.example.combat.battlefield.living.EnvInteractionResolver
import com.example.combat.battlefield.living.LivingEnvironmentController
import com.example.combat.battlefield.living.LivingEnvironmentRenderer
import com.example.combat.battlefield.living.LivingEnvironmentVfxBridge
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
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
    onInteractLivingEnvObject: (String) -> Unit = {},
    inspectedTargetOverride: CombatantInspectionTarget? = null,
    isExplorationMode: Boolean = false,
    onTriggerBossMechanic: (conditionId: String, zeoMechanic: com.example.model.ZeoSignatureMechanic?, signatureTag: String?) -> Unit = { _, _, _ -> },
    onCounterBattleBomb: (redirectToEnemy: Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    var selectedStageBossMechId by remember(state.dungeonRoomId, state.machineBossState?.currentPhaseIndex, state.turnNumber) {
        mutableStateOf<String?>(null)
    }
    var selectedStageBombId by remember(state.dungeonRoomId, state.activeBombs.size, state.turnNumber) {
        mutableStateOf<String?>(null)
    }
    val combatPhysicalLayout = remember(
        isExplorationMode,
        state.dungeonRoomId,
        state.dungeonFloorNumber,
        state.isPedestalActivatedRoom,
        state.roomCombatHazard,
        state.dungeonEnvObjects,
        state.selectedEnvObjectId,
        state.machineBossState,
        state.activeBombs,
        selectedStageBossMechId,
        selectedStageBombId,
    ) {
        if (isExplorationMode) {
            null
        } else {
            com.example.model.MachineMoonBasePhysicalEnvResolver.resolveCombatStageLayout(
                state = state,
                selectedBossMechanicId = selectedStageBossMechId,
                selectedBombId = selectedStageBombId,
            )
        }
    }
    val combatPhysicalByEnvId = remember(combatPhysicalLayout) {
        combatPhysicalLayout?.objects
            ?.mapNotNull { obj -> obj.combatEnvObjectId?.let { it to obj } }
            ?.toMap()
            ?: emptyMap()
    }
    remember<Unit>(context) {
        ApprovedRangerBitmapStore.init(context)
        com.example.combat.vfx.pixel.PixelVfxAssetLibrary.bindContext(context)
    }
    val vfxProgress = remember { Animatable(0f) }

    // Centralized Combat VFX Manager (presentation-only, auto-cleaned on dispose)
    val vfxManager = remember { CombatVfxManager(VfxQualityPreset.HIGH) }
    var vfxDispatchPulse by remember { mutableLongStateOf(0L) }
    val vfxFrameTickState = remember { mutableLongStateOf(0L) }
    var prevInZordPhase by remember { mutableStateOf(state.inZordPhase) }
    var prevVictory by remember { mutableStateOf(state.result?.victory == true) }
    var prevUnitSnapshots by remember {
        mutableStateOf((state.allies + state.enemies).associate { it.id to CombatUnitVfxSnapshot.from(it) })
    }

    DisposableEffect(vfxManager) {
        onDispose {
            vfxManager.clearAll()
            HdPixelVfxCanvasRenderer.clearCombatPassState()
        }
    }

    val combatUnitVisualSignature = remember(state.allies, state.enemies) {
        buildList(state.allies.size + state.enemies.size) {
            state.allies.forEach { u ->
                add("A|${u.id}|${u.isZord}|${u.zordFormId}|${u.suitFormId.orEmpty()}|${u.equippedAlternateWeaponId}")
            }
            state.enemies.forEach { u ->
                add("E|${u.id}|${u.isZord}|${u.codexKey}|${u.machineRole}|${u.cogRole}|${u.isGiant}")
            }
        }
    }
    val combatHdPackages = remember(combatUnitVisualSignature) {
        (state.allies + state.enemies).mapNotNull { unit ->
            when {
                unit.isZord -> com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordPackage(unit.id, unit.zordFormId)
                !unit.isAlly -> com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveEnemyPackage(
                    enemyId = unit.id,
                    enemyName = unit.name,
                    codexKey = unit.codexKey,
                    machineRole = unit.machineRole,
                    isGiant = unit.isGiant,
                    cogRole = unit.cogRole,
                )
                else -> com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage(
                    rangerId = unit.id,
                    suitFormId = unit.suitFormId,
                    equippedAlternateWeaponId = unit.equippedAlternateWeaponId.ifBlank { null },
                )
            }
        }.distinctBy { it.entityId }
    }
    val encounterEnemyHdPackages = remember(combatHdPackages) {
        combatHdPackages.filter {
            it.entityClass == com.example.ui.hd2d.anim.HdEntityClass.ENEMY ||
                it.entityClass == com.example.ui.hd2d.anim.HdEntityClass.BOSS
        }
    }
    DisposableEffect(encounterEnemyHdPackages) {
        onDispose {
            // Release per-encounter enemy sprite-sheet atlases cleanly on encounter/floor exit
            com.example.ui.hd2d.anim.HdSpriteAtlasStore.releasePackages(encounterEnemyHdPackages)
        }
    }
    remember(context) {
        com.example.ui.hd2d.anim.HdSpriteAtlasStore.init(context)
        true
    }
    LaunchedEffect(context, combatHdPackages) {
        if (combatHdPackages.isEmpty()) return@LaunchedEffect
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            com.example.ui.hd2d.anim.HdSpriteAtlasStore.init(context)
            combatHdPackages.forEach { pkg ->
                val combatKeys = when (pkg.entityClass) {
                    com.example.ui.hd2d.anim.HdEntityClass.ZORD,
                    com.example.ui.hd2d.anim.HdEntityClass.MEGAZORD,
                    -> listOf(
                        com.example.ui.hd2d.anim.HdZordAnimState.BATTLE_STANCE.stateKey,
                        com.example.ui.hd2d.anim.HdZordAnimState.DRILL_ATTACK.stateKey,
                        com.example.ui.hd2d.anim.HdZordAnimState.TAIL_ATTACK.stateKey,
                        com.example.ui.hd2d.anim.HdZordAnimState.BASIC_ATTACK.stateKey,
                        com.example.ui.hd2d.anim.HdZordAnimState.HIT_REACTION.stateKey,
                    )
                    com.example.ui.hd2d.anim.HdEntityClass.ENEMY,
                    com.example.ui.hd2d.anim.HdEntityClass.BOSS,
                    -> listOf(
                        com.example.ui.hd2d.anim.HdEnemyAnimState.IDLE.stateKey,
                        com.example.ui.hd2d.anim.HdEnemyAnimState.ALERT_READY.stateKey,
                        com.example.ui.hd2d.anim.HdEnemyAnimState.BASIC_ATTACK.stateKey,
                        com.example.ui.hd2d.anim.HdEnemyAnimState.TELEGRAPH_CHARGE.stateKey,
                        com.example.ui.hd2d.anim.HdEnemyAnimState.HIT_REACTION.stateKey,
                    )
                    else -> if (pkg.entityId == com.example.ui.hd2d.anim.MmprGreenWeaponOverlay.CLASSIC_MMPR_GREEN_ID) {
                        com.example.ui.hd2d.anim.HdPhase3CIllustratedPocManifest.allMmprGreenIllustratedSequences.keys.toList()
                    } else {
                        listOf(
                            com.example.ui.hd2d.anim.HdRangerAnimState.BATTLE_IDLE.stateKey,
                            com.example.ui.hd2d.anim.HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
                            com.example.ui.hd2d.anim.HdRangerAnimState.WEAPON_ATTACK.stateKey,
                            com.example.ui.hd2d.anim.HdRangerAnimState.UNIQUE_ABILITY.stateKey,
                            com.example.ui.hd2d.anim.HdRangerAnimState.HIT_REACTION.stateKey,
                        )
                    }
                }
                com.example.ui.hd2d.anim.HdSpriteAtlasStore.preloadSequences(pkg, combatKeys)
            }
        }
    }

    // Reusable King Mondo & Giant King Mondo Upset / Angry Ear-Sparks trigger state
    var mondoEarSparksUnitId by remember { mutableStateOf<String?>(null) }
    var mondoEarSparksTriggerKey by remember { mutableLongStateOf(0L) }
    LaunchedEffect(
        state.bossPhaseAlert?.id,
        state.activeVfx?.id,
        state.recentEventCues,
        state.enemies.map { Triple(it.id, it.isStaggered, it.isExposed) },
    ) {
        val mondoUnit = state.enemies.firstOrNull {
            it.isAlive && (it.id.contains("mondo", ignoreCase = true) || it.name.contains("mondo", ignoreCase = true))
        } ?: return@LaunchedEffect

        val activeVfx = state.activeVfx
        val isMondoStruckOrEscalating =
            (state.bossPhaseAlert != null) ||
                mondoUnit.isStaggered ||
                mondoUnit.isExposed ||
                (Phase4CombatEventCue.ENEMY_INTERRUPT_SHATTER in state.recentEventCues) ||
                (activeVfx != null && activeVfx.attackerId == mondoUnit.id &&
                    (activeVfx.kind == VfxKind.BOSS_PHASE_SHIFT ||
                        activeVfx.abilityName?.contains("fury", ignoreCase = true) == true ||
                        activeVfx.abilityName?.contains("taunt", ignoreCase = true) == true ||
                        activeVfx.abilityName?.contains("decree", ignoreCase = true) == true ||
                        activeVfx.abilityName?.contains("ear", ignoreCase = true) == true)) ||
                (activeVfx != null && mondoUnit.id in activeVfx.targetIds && activeVfx.isCrit)

        if (isMondoStruckOrEscalating) {
            mondoEarSparksUnitId = mondoUnit.id
            mondoEarSparksTriggerKey++
            vfxManager.dispatch(
                CombatVfxEventBridge.createKingMondoEarSparksEvent(
                    mondoUnitId = mondoUnit.id,
                    isGiant = mondoUnit.isGiant,
                ),
            )
            vfxDispatchPulse++
        }
    }
    LaunchedEffect(mondoEarSparksTriggerKey) {
        if (mondoEarSparksTriggerKey == 0L) return@LaunchedEffect
        kotlinx.coroutines.delay(950L)
        mondoEarSparksUnitId = null
    }

    // Deduplicated Prompt 3 -> Prompt 4 Animation & VFX Event Bridge (zero duplicate playback!)
    val prompt4PlaybackTracker = remember(state.title, state.dungeonRoomId) { Prompt4EventPlaybackTracker() }
    var activePrompt4Overrides by remember(state.title, state.dungeonRoomId) {
        mutableStateOf<Map<String, Prompt4UnitAnimOverride>>(emptyMap())
    }
    var activePrompt4Cues by remember(state.title, state.dungeonRoomId) {
        mutableStateOf<List<Prompt4StageVisualCue>>(emptyList())
    }
    var prompt4ClockMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(state.prompt3AnimEvents.size, state.prompt3AnimEvents.lastOrNull()) {
        val unseen = prompt4PlaybackTracker.drainUnseenEvents(state.prompt3AnimEvents)
        if (unseen.isEmpty()) return@LaunchedEffect
        val nowMs = System.currentTimeMillis()
        prompt4ClockMs = nowMs
        val nextOverrides = activePrompt4Overrides.filterValues { it.isActiveAt(nowMs) }.toMutableMap()
        val nextCues = activePrompt4Cues.filter { it.isActiveAt(nowMs) }.toMutableList()
        var dispatchedAnyVfx = false
        unseen.forEach { rec ->
            val bundle = MachineMoonBasePrompt4VfxBridge.resolveHook(rec, state, nowMs)
            bundle.vfxEvents.forEach { evt ->
                vfxManager.dispatch(evt)
                dispatchedAnyVfx = true
            }
            bundle.animOverride?.let { ov ->
                nextOverrides[ov.unitId] = ov
            }
            bundle.stageCue?.let { cue ->
                nextCues.add(cue)
            }
            if (bundle.triggersMondoEarSparks && !bundle.mondoUnitId.isNullOrBlank()) {
                mondoEarSparksUnitId = bundle.mondoUnitId
                mondoEarSparksTriggerKey++
            }
        }
        activePrompt4Overrides = nextOverrides
        activePrompt4Cues = nextCues.takeLast(12)
        if (dispatchedAnyVfx) {
            vfxDispatchPulse++
        }
    }
    LaunchedEffect(activePrompt4Cues.size, activePrompt4Overrides.size) {
        if (activePrompt4Cues.isEmpty() && activePrompt4Overrides.isEmpty()) return@LaunchedEffect
        while (activePrompt4Cues.isNotEmpty() || activePrompt4Overrides.isNotEmpty()) {
            withFrameMillis {
                val now = System.currentTimeMillis()
                prompt4ClockMs = now
                val prunedOverrides = activePrompt4Overrides.filterValues { it.isActiveAt(now) }
                val prunedCues = activePrompt4Cues.filter { it.isActiveAt(now) }
                if (prunedOverrides.size != activePrompt4Overrides.size) {
                    activePrompt4Overrides = prunedOverrides
                }
                if (prunedCues.size != activePrompt4Cues.size) {
                    activePrompt4Cues = prunedCues
                }
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "stageAnimations")
    val idlePulseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "idlePulse",
    )
    val hdIdlePhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "hdIdlePhase",
    )
    val envCyclePhaseState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "envCyclePhase",
    )
    val hdStageClockMsState = remember { mutableLongStateOf(0L) }
    val speedMult = state.combatSpeedMultiplier.coerceIn(1, 3)
    LaunchedEffect(isExplorationMode, combatHdPackages.isNotEmpty(), isHitStopped, speedMult) {
        if (isExplorationMode || combatHdPackages.isEmpty() || isHitStopped) return@LaunchedEffect
        var lastFrameMs = 0L
        val rate = CombatPacing.speedRate(speedMult)
        while (true) {
            withFrameMillis { nowMs ->
                if (lastFrameMs != 0L) {
                    val deltaMs = ((nowMs - lastFrameMs).coerceIn(0L, 64L) * rate).roundToInt().toLong()
                    hdStageClockMsState.longValue += deltaMs
                }
                lastFrameMs = nowMs
            }
        }
    }
    val reticleRotationState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "reticleRotation",
    )

    // Immediate Special Boss Archetype Phase Transition Alert Banner (auto-hides proportionally to speed)
    var visibleBossPhaseAlert by remember { mutableStateOf<BossPhaseAlertState?>(null) }
    LaunchedEffect(state.bossPhaseAlert?.id) {
        val alert = state.bossPhaseAlert
        visibleBossPhaseAlert = alert
        if (alert != null) {
            delay(CombatPacing.scaleDurationMs(2600L, speedMult, minMs = 700L))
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
        val duration = CombatPacing.scaledVfxDurationMs(vfx.kind, speedMult).toInt()
        vfxProgress.animateTo(1f, animationSpec = tween(durationMillis = duration, easing = LinearEasing))
        vfxManager.syncExternalProgress(vfx.id, 1f)
    }

    // Dispatch gameplay-triggered environmental VFX cues strictly through PixelVfxEngine
    LaunchedEffect(state.livingEnvState?.pendingEnvironmentalVfxCue?.cueId) {
        val cue = state.livingEnvState?.pendingEnvironmentalVfxCue ?: return@LaunchedEffect
        if (LivingEnvironmentVfxBridge.dispatchCue(vfxManager, cue) != null) {
            vfxDispatchPulse++
        }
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
        val rate = CombatPacing.speedRate(speedMult) * 0.84f
        while (vfxManager.activeInstances().isNotEmpty()) {
            withFrameMillis { nowMs ->
                if (lastFrameMs != 0L) {
                    val deltaMs = ((nowMs - lastFrameMs).coerceIn(0L, 64L) * rate).roundToInt().toLong()
                    vfxManager.advanceTime(deltaMs)
                }
                lastFrameMs = nowMs
                vfxFrameTickState.longValue = nowMs
            }
        }
    }

    LaunchedEffect(isHitStopped, state.activeVfx?.id, speedMult) {
        val vfx = state.activeVfx ?: return@LaunchedEffect
        if (isHitStopped) {
            vfxProgress.stop()
        } else if (vfxProgress.value < 0.99f) {
            val totalDuration = CombatPacing.scaledVfxDurationMs(vfx.kind, speedMult).toInt()
            val remainingMs = ((1f - vfxProgress.value) * totalDuration).roundToInt().coerceAtLeast(110)
            vfxProgress.animateTo(1f, animationSpec = tween(durationMillis = remainingMs, easing = LinearEasing))
        }
    }

    val vfx = state.activeVfx
    val density = LocalDensity.current

    // Determine exact currently acting unit ID & active player attacker profile for matchup indicators
    val actingUnitId = remember(isExplorationMode, state.isPlayerTurn, state.activeAllyIndex, state.allies, state.enemies, vfx?.attackerId) {
        if (isExplorationMode) {
            null
        } else if (state.isPlayerTurn) {
            state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }?.id
                ?: state.allies.firstOrNull { it.isAlive }?.id
        } else {
            val activeAttacker = vfx?.attackerId?.takeIf { id -> state.enemies.any { it.id == id && it.isAlive } }
            activeAttacker ?: state.enemies.filter { it.isAlive }.maxByOrNull { it.spd }?.id
        }
    }
    val activeAllyProfile = remember(isExplorationMode, state.activeAllyIndex, state.allies) {
        if (isExplorationMode) {
            null
        } else {
            state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }?.archetypeProfile
                ?: state.allies.firstOrNull { it.isAlive }?.archetypeProfile
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianVoid)
            .testTag(if (isExplorationMode) "exploration_battlefield_stage" else "combat_stage_canvas"),
    ) {
        val stageWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(320f)
        val stageHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(240f)
        val isCrowdedGrid = !state.inZordPhase && (state.allies.size >= 4 || state.enemies.size >= 4)

        val activeEnvironment = remember(
            state.customBackdropResId,
            state.mode,
            state.towerId,
            state.endlessArenaKind,
            state.title,
        ) {
            BattlefieldEnvironmentRegistry.resolveForBattleState(state)
        }

        // Responsive sprite scale sized to the actual stage dimensions so Rangers, Enemies,
        // Megazords, and Giant Kaiju render large, crisp, and 100% visible without clipping.
        val baseSpriteScale = remember(stageWidthPx, stageHeightPx, isCrowdedGrid) {
            BattlefieldCameraAndProjection.computeBaseSpriteScale(stageWidthPx, stageHeightPx, isCrowdedGrid)
        }
        val isMultiZordGrid = state.inZordPhase && (state.allies.size > 1 || state.enemies.size > 1)
        val colossalSpriteScale = remember(stageWidthPx, stageHeightPx, isMultiZordGrid) {
            BattlefieldCameraAndProjection.computeColossalSpriteScale(stageWidthPx, stageHeightPx, isMultiZordGrid)
        }

        // Real-time Living Battlefield Environment Controller (ambient timing independent of 1x/2x/3x speed)
        val livingController = remember(activeEnvironment.id, state.mode, state.title) {
            LivingEnvironmentController(activeEnvironment.id)
        }
        val lastLivingStageClockRef = remember(livingController) { floatArrayOf(-1f) }
        DisposableEffect(livingController) {
            onDispose { livingController.clear() }
        }
        LaunchedEffect(livingController, isHitStopped, state.result != null) {
            if (isHitStopped || state.result != null) {
                livingController.pause()
            } else {
                livingController.resume()
            }
        }
        LaunchedEffect(livingController, state.activeVfx?.id) {
            val active = state.activeVfx ?: return@LaunchedEffect
            val cue = livingController.onCombatEvent(
                kind = active.kind,
                isCrit = active.isCrit,
                primaryColor = active.primaryColor,
                targetIds = active.targetIds,
            )
            if (cue != null && LivingEnvironmentVfxBridge.dispatchCue(vfxManager, cue) != null) {
                vfxDispatchPulse++
            }
        }

        val activeRangerEp = state.allies.getOrNull(state.activeAllyIndex)?.ep ?: 0
        val eligibleLivingObjects = remember(
            isExplorationMode,
            state.livingEnvState,
            state.isPlayerTurn,
            state.isAnimating,
            state.result,
            state.inZordPhase,
            activeRangerEp,
        ) {
            val runtime = state.livingEnvState
            if (!isExplorationMode && runtime != null && state.isPlayerTurn && !state.isAnimating && state.result == null && !state.inZordPhase) {
                EnvInteractionResolver.eligibleRangerObjects(runtime, activeRangerEp)
            } else {
                emptyList()
            }
        }
        val eligibleLivingObjectIds = remember(eligibleLivingObjects) {
            eligibleLivingObjects.map { it.defId }.toSet()
        }

        val baseCameraState = remember(
            stageWidthPx,
            stageHeightPx,
            activeEnvironment,
            state.inZordPhase,
            state.isPlayerTurn,
            state.result != null,
            state.allies.size,
            state.enemies.size,
        ) {
            BattlefieldCameraAndProjection.computeCamera(
                stageWidthPx = stageWidthPx,
                stageHeightPx = stageHeightPx,
                environment = activeEnvironment,
                state = state,
                animPhase = 0.5f,
                vfxProgress = 0f,
            )
        }

        // Smooth step-forward animation value for active ally (read in Canvas DrawScope only)
        val activeAllyStepState = animateFloatAsState(
            targetValue = if (!isExplorationMode && state.isPlayerTurn && !state.isAnimating) 1f else 0f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "allyStepForward",
        )

        // Pre-resolved per-unit HD packages & aura scales to eliminate per-frame allocations in Canvas
        val allyHdPackages = remember(state.allies) {
            state.allies.map { unit ->
                if (unit.isZord) {
                    com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordPackage(unit.id, unit.zordFormId)
                } else {
                    com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage(
                        rangerId = unit.id,
                        suitFormId = unit.suitFormId,
                        equippedAlternateWeaponId = unit.equippedAlternateWeaponId.ifBlank { null },
                    )
                }
            }
        }
        val enemyHdPackages = remember(state.enemies) {
            state.enemies.map { unit ->
                com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordPackage(unit.id, unit.zordFormId)
                    ?: com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveEnemyPackage(
                        enemyId = unit.id,
                        enemyName = unit.name,
                        codexKey = unit.codexKey,
                        machineRole = unit.machineRole,
                        isGiant = unit.isGiant,
                        cogRole = unit.cogRole,
                    )
            }
        }
        val allyAuraScales = remember(state.allies, baseSpriteScale, colossalSpriteScale) {
            state.allies.map { unit ->
                if (unit.isMegazord || unit.isZord || unit.isGiant) {
                    colossalSpriteScale
                } else if (AuricConquerorRules.isAuricRanger(unit.id)) {
                    baseSpriteScale * AuricConquerorRules.RANGER_SCALE_MULTIPLIER
                } else {
                    baseSpriteScale
                }
            }
        }
        val enemyAuraScales = remember(state.enemies, baseSpriteScale, colossalSpriteScale) {
            state.enemies.map { unit ->
                if (unit.isMegazord || unit.isGiant || unit.isZord) {
                    colossalSpriteScale
                } else if (AuricConquerorRules.isAuricRanger(unit.id)) {
                    baseSpriteScale * AuricConquerorRules.RANGER_SCALE_MULTIPLIER
                } else {
                    baseSpriteScale
                }
            }
        }

        // Independent press-and-hold inspection state (strictly read-only, never mutates combat state)
        var heldInspectionTarget by remember { mutableStateOf<CombatantInspectionTarget?>(null) }
        val activeInspectionTarget = inspectedTargetOverride ?: heldInspectionTarget
        val liveInspectedUnit = remember(state.allies, state.enemies, state.result, activeInspectionTarget) {
            CombatantInspectionResolver.resolveLiveUnit(state, activeInspectionTarget)
        }
        LaunchedEffect(liveInspectedUnit?.id, state.result) {
            if (heldInspectionTarget != null && liveInspectedUnit == null) {
                heldInspectionTarget = null
            }
        }

        // Precompute projected dimensional placements shared identically by sprites,
        // grounding shadows, tap/hold hitboxes, damage popups, and PixelVfxEngine anchors.
        val allyPlacements = remember(
            state.allies.map { Triple(it.id, it.gridSlot, it.isZord || it.isMegazord) },
            state.inZordPhase,
            stageWidthPx,
            stageHeightPx,
            baseSpriteScale,
            colossalSpriteScale,
            baseCameraState,
        ) {
            BattlefieldCameraAndProjection.projectUnits(
                units = state.allies,
                isAllySide = true,
                state = state,
                camera = baseCameraState,
                baseSpriteScale = baseSpriteScale,
                colossalSpriteScale = colossalSpriteScale,
            )
        }
        val enemyPlacements = remember(
            state.enemies.map { Triple(it.id, it.gridSlot, it.isGiant || it.isZord) },
            state.inZordPhase,
            stageWidthPx,
            stageHeightPx,
            baseSpriteScale,
            colossalSpriteScale,
            baseCameraState,
        ) {
            BattlefieldCameraAndProjection.projectUnits(
                units = state.enemies,
                isAllySide = false,
                state = state,
                camera = baseCameraState,
                baseSpriteScale = baseSpriteScale,
                colossalSpriteScale = colossalSpriteScale,
            )
        }
        val allyBasePositions = remember(allyPlacements) { allyPlacements.map { it.anchor } }
        val enemyBasePositions = remember(enemyPlacements) { enemyPlacements.map { it.anchor } }

        val envObjAnchors = remember(state.dungeonEnvObjects.map { it.id to it.slotPosition }, stageWidthPx, stageHeightPx, baseCameraState) {
            state.dungeonEnvObjects.associate { obj ->
                obj.id to BattlefieldCameraAndProjection.projectEnvObjectAnchor(obj.slotPosition, baseCameraState)
            }
        }

        // Layer 1 (Far Backdrop): Curated HD 32-Bit Pixel-Art Environment with subtle parallax & zoom
        Image(
            painter = painterResource(id = activeEnvironment.backdropResId),
            contentDescription = "${activeEnvironment.displayName} Battlefield Environment",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val liveCamera = BattlefieldCameraAndProjection.computeCamera(
                        stageWidthPx = stageWidthPx,
                        stageHeightPx = stageHeightPx,
                        environment = activeEnvironment,
                        state = state,
                        animPhase = idlePulseState.value,
                        vfxProgress = vfxProgress.value,
                    )
                    val backdropScale = 1.015f * liveCamera.cameraZoom
                    val maxBleedX = stageWidthPx * ((backdropScale - 1f) * 0.48f).coerceAtLeast(0f)
                    val maxBleedY = stageHeightPx * ((backdropScale - 1f) * 0.48f).coerceAtLeast(0f)
                    scaleX = backdropScale
                    scaleY = backdropScale
                    translationX = (liveCamera.parallaxOffsetXPx * 0.45f).coerceIn(-maxBleedX, maxBleedX)
                    translationY = (liveCamera.parallaxOffsetYPx * 0.45f).coerceIn(-maxBleedY, maxBleedY)
                }
                .testTag("battlefield_backdrop_${activeEnvironment.id}"),
        )
        if (state.customBackdropTintHex != 0L) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(state.customBackdropTintHex)),
            )
        }

        // Cinematic background vignette dimming flag (drawn inside Canvas DrawScope to avoid 60fps recomposition)
        val isCinematicAttack = vfx != null && when (vfx.kind) {
            VfxKind.ULTIMATE,
            VfxKind.COMBO,
            VfxKind.ZORD_FINISHER,
            VfxKind.GRID_POWER,
            VfxKind.SPECIAL,
            VfxKind.BOSS_PHASE_SHIFT -> true
            else -> false
        }

        val activeHasSingleAllySupport = !state.inZordPhase &&
            state.allies.getOrNull(state.activeAllyIndex)?.moves?.any {
                it.isSupport && it.range == MoveRange.ALLY_SINGLE
            } == true

        // Main Animated Battlefield Canvas (5-Layer Dimensional Stage, Ground Shadows, Spotlights, Sprites, PixelVfxEngine)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val idlePulse = idlePulseState.value
            val hdIdlePhase = hdIdlePhaseState.value
            val envCyclePhase = envCyclePhaseState.value
            val stageClockSec = envCyclePhase * 12f
            val reticleRotation = reticleRotationState.value
            val hdStageClockMs = hdStageClockMsState.longValue
            val p = vfxProgress.value
            val activeAllyStepFraction = activeAllyStepState.value
            val cameraState = BattlefieldCameraAndProjection.computeCamera(
                stageWidthPx = stageWidthPx,
                stageHeightPx = stageHeightPx,
                environment = activeEnvironment,
                state = state,
                animPhase = idlePulse,
                vfxProgress = p,
            )

            if (isCinematicAttack) {
                val cinematicDim = (sin(p.coerceIn(0f, 1f) * PI.toFloat()) * 0.48f).coerceIn(0f, 0.48f)
                if (cinematicDim > 0.01f) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = cinematicDim * 0.56f),
                                Color.Black.copy(alpha = cinematicDim),
                            ),
                        ),
                    )
                }
            }

            // Advance real-time Living Environment ambient clock cleanly from 1.0x envCyclePhase (12s real-time loop)
            val prevClock = lastLivingStageClockRef[0]
            if (prevClock >= 0f) {
                var realDeltaSec = stageClockSec - prevClock
                if (realDeltaSec < 0f) realDeltaSec += 12f
                if (realDeltaSec in 0.0001f..0.25f) {
                    val isIntenseCombat = vfx != null && when (vfx.kind) {
                        VfxKind.ULTIMATE, VfxKind.COMBO, VfxKind.ZORD_FINISHER, VfxKind.BOSS_PHASE_SHIFT -> true
                        else -> vfxManager.activeInstances().size >= 5
                    }
                    livingController.advanceFrame(
                        realDeltaSec = realDeltaSec,
                        combatSpeedMultiplier = state.combatSpeedMultiplier,
                        isIntenseCombat = isIntenseCombat,
                    )
                }
            }
            lastLivingStageClockRef[0] = stageClockSec

            // Layers 1–4: Dimensional Far Sky Glow, Midground Landmarks, Living Environment Cycles,
            // Near Framing, Straight-On Floor Deck, Tactical Pads, Hazard Warnings, Objects & Contact Shadows
            with(DimensionalBattlefieldCanvas) {
                drawBackdropMidgroundAndGroundLayers(
                    environment = activeEnvironment,
                    camera = cameraState,
                    state = state,
                    allyPlacements = allyPlacements,
                    enemyPlacements = enemyPlacements,
                    baseSpriteScale = baseSpriteScale,
                    animPhase = idlePulse,
                    stageClockSec = stageClockSec,
                    vfxProgress = p,
                    livingController = livingController,
                    livingRuntimeState = state.livingEnvState,
                    eligibleRangerObjectIds = eligibleLivingObjectIds,
                )
            }

            // Layer 1A: Pedestal Warm Golden Lighting + Gold Zeo Wall Monitors, 4-State Room Hazard Layer,
            // and Integrated Machine Moon Base Physical Architecture / Conduits / Boss Mechanisms / Bombs
            with(MachineMoonBaseStageVisualOverlay) {
                drawRoomAmbientMoodOverlay(
                    state = state,
                    camera = cameraState,
                    idlePulse = idlePulse,
                )
                drawRoomCombatHazardLayer(
                    state = state,
                    camera = cameraState,
                    idlePulse = idlePulse,
                    stageClockSec = stageClockSec,
                )
            }
            if (combatPhysicalLayout != null) {
                with(com.example.ui.components.MachineMoonBasePhysicalEnvRenderer) {
                    drawPhysicalStageLayout(
                        layout = combatPhysicalLayout,
                        animClockSec = stageClockSec,
                        renderCombatObjects = false,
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
                    val cy = cameraState.horizonYPx + cameraState.groundPlaneHeightPx * (0.28f + (cIdx % 3) * 0.24f)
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
            val hitStartP = if (vfx != null && CombatPacing.isRangedOrSpellKind(vfx.kind)) 0.36f else 0.25f
            val hitEndP = 0.80f
            val liveAllyPositions = state.allies.mapIndexed { idx, unit ->
                val base = allyBasePositions[idx]
                val isActing = unit.id == actingUnitId && unit.isAlive
                val heavyScale = if (unit.isMegazord) 0.72f else if (unit.isZord) 0.86f else 1.0f
                val stepForward = if (isActing && state.isPlayerTurn) w * 0.045f * activeAllyStepFraction * heavyScale else 0f
                val isAttacking = vfx != null && vfx.attackerId == unit.id && p < 0.84f
                val isRangedCast = vfx != null && CombatPacing.isRangedOrSpellKind(vfx.kind)
                val lunge = if (isAttacking) {
                    val windupEnd = if (unit.isMegazord) 0.22f else if (isRangedCast) 0.24f else 0.14f
                    val maxLungeFrac = when {
                        isRangedCast -> 0.09f
                        unit.isMegazord -> 0.18f
                        else -> 0.24f
                    }
                    if (p < windupEnd) {
                        -(p / windupEnd) * (w * if (unit.isZord) 0.042f else 0.032f)
                    } else {
                        val dashP = ((p - windupEnd) / (0.84f - windupEnd)).coerceIn(0f, 1f)
                        val curve = sin(dashP * PI).toFloat()
                        val heavyEase = if (unit.isMegazord) curve * curve else curve
                        heavyEase * (w * maxLungeFrac)
                    }
                } else 0f
                val isHit = vfx != null && unit.id in vfx.targetIds && (isHitStopped || p in hitStartP..hitEndP)
                val recoil = if (isHit) -w * (if (unit.isBracing) 0.012f else 0.025f) else 0f
                val heavyDrop = if (unit.isZord && unit.isBracing) h * 0.016f else 0f
                val spaceHoverBob = if (activeEnvironment.isZeroGravitySpaceOrSky) {
                    sin((stageClockSec * 2.1f + idx * 1.3f).toDouble()).toFloat() * (h * 0.012f)
                } else 0f
                Offset(base.x + stepForward + lunge + recoil, base.y + heavyDrop + spaceHoverBob)
            }

            val liveEnemyPositions = state.enemies.mapIndexed { idx, unit ->
                val base = enemyBasePositions[idx]
                val isActing = unit.id == actingUnitId && unit.isAlive && !state.isPlayerTurn
                val stepForward = if (isActing) -w * (if (unit.isGiant) 0.028f else 0.038f) else 0f
                val isAttacking = vfx != null && vfx.attackerId == unit.id && p < 0.82f
                val isRangedCast = vfx != null && CombatPacing.isRangedOrSpellKind(vfx.kind)
                val lunge = if (isAttacking) {
                    val windupEnd = if (unit.isGiant) 0.20f else if (isRangedCast) 0.22f else 0.14f
                    val maxLungeFrac = when {
                        isRangedCast -> 0.09f
                        unit.isGiant -> 0.18f
                        else -> 0.22f
                    }
                    if (p < windupEnd) {
                        (p / windupEnd) * (w * 0.035f)
                    } else {
                        val dashP = ((p - windupEnd) / (0.82f - windupEnd)).coerceIn(0f, 1f)
                        -sin(dashP * PI).toFloat() * (w * maxLungeFrac)
                    }
                } else 0f
                val isHit = vfx != null && unit.id in vfx.targetIds && (isHitStopped || p in hitStartP..hitEndP)
                val recoil = if (isHit) w * (if (unit.isStaggered) 0.042f else 0.028f) else 0f
                val staggerJitter = if (unit.isStaggered) sin(idlePulse * PI * 4f).toFloat() * 4f else 0f
                val spaceHoverBob = if (activeEnvironment.isZeroGravitySpaceOrSky) {
                    sin((stageClockSec * 1.9f + idx * 1.7f + 1.1f).toDouble()).toFloat() * (h * 0.012f)
                } else 0f
                Offset(base.x + stepForward + lunge + recoil + staggerJitter, base.y + spaceHoverBob)
            }

            // 1. LAYER 1 (FLOOR LAYER — UNDERNEATH ALL SPRITES):
            // Draw Floor Spotlights, Target Reticles, and Under-Foot Pedestal HP/EP Bars BEFORE sprites
            // so zero UI elements or text boxes ever cover any Ranger or Enemy sprite!
            state.allies.forEachIndexed { idx, unit ->
                if (unit.isAlive || isExplorationMode) {
                    val pos = liveAllyPositions[idx]
                    val depthScale = allyPlacements.getOrNull(idx)?.perspectiveScale ?: 1f
                    val isActing = !isExplorationMode && unit.id == actingUnitId && state.isPlayerTurn
                    val isSelectedAlly = !isExplorationMode &&
                        idx == state.selectedAllyTargetIndex &&
                        state.isPlayerTurn &&
                        activeHasSingleAllySupport
                    val unitScale = (if (unit.isZord) colossalSpriteScale else baseSpriteScale) * depthScale
                    if (isActing) {
                        val isHeavy = AuricConquerorRules.isAuricRanger(unit.id)
                        val spotlightScale = if (isHeavy) unitScale * AuricConquerorRules.RANGER_SCALE_MULTIPLIER else unitScale
                        drawActiveTurnSpotlight(
                            center = pos,
                            isAlly = true,
                            isGiant = unit.isZord,
                            pulsePhase = idlePulse,
                            rotationAngle = reticleRotation,
                            scale = spotlightScale,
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
                    val depthScale = enemyPlacements.getOrNull(idx)?.perspectiveScale ?: 1f
                    val isActingEnemy = unit.id == actingUnitId && !state.isPlayerTurn
                    val isSelectedEnemy = idx == state.selectedTargetIndex && state.isPlayerTurn
                    val isColossal = unit.isGiant || unit.isZord
                    val unitScale = (if (isColossal) colossalSpriteScale else if (isActingEnemy) baseSpriteScale * 1.07f else baseSpriteScale) * depthScale
                    val isHeavyEnemy = AuricConquerorRules.isAuricRanger(unit.id)
                    val reticleScale = if (isHeavyEnemy) unitScale * AuricConquerorRules.RANGER_SCALE_MULTIPLIER else unitScale
                    if (isActingEnemy) {
                        drawActiveTurnSpotlight(
                            center = pos,
                            isAlly = false,
                            isGiant = isColossal,
                            pulsePhase = idlePulse,
                            rotationAngle = reticleRotation,
                            scale = reticleScale,
                        )
                    }
                    if (isSelectedEnemy) {
                        drawTargetLockReticle(
                            center = pos,
                            isGiant = isColossal,
                            pulsePhase = idlePulse,
                            rotationAngle = reticleRotation,
                            scale = reticleScale,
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
            val frameObserver = vfxFrameTickState.longValue
            val activeManagedVfx = vfxManager.activeInstances()
            val protectedAllyAnchor = if (state.protectedAlly != null) {
                val shuttleBob = if (activeEnvironment.isZeroGravitySpaceOrSky) {
                    sin((stageClockSec * 2.4f + 0.8f).toDouble()).toFloat() * (h * 0.011f)
                } else 0f
                if (state.inZordPhase || activeEnvironment.isZeroGravitySpaceOrSky) {
                    Offset(w * 0.10f, h * 0.44f + shuttleBob)
                } else {
                    Offset(w * 0.11f, h * 0.52f + shuttleBob)
                }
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
                    } else if (unitId.startsWith("env_")) {
                        val objId = unitId.removePrefix("env_")
                        val livingObj = state.livingEnvState?.objectById(objId)
                        if (livingObj != null) {
                            LivingEnvironmentRenderer.resolveObjectAnchor(livingObj.placement, w, h, cameraState)
                        } else {
                            envObjAnchors[unitId]
                        }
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
                baseUnitSpanPx = (106f * baseSpriteScale).coerceIn(84f, h * 0.56f),
                resolveUnitScale = resolveUnitScaleRatio,
                safeTopPx = topHudClearancePx,
                safeBottomPx = bottomHudClearancePx,
                safeHorizontalPx = sideHudClearancePx,
            )

            // Layer 1B: Floor & Behind-Unit VFX (ground cracks, dust clouds, Zord summon pillars)
            with(HdPixelVfxCanvasRenderer) {
                drawBackgroundVfxPass(
                    instances = activeManagedVfx,
                    quality = vfxManager.qualityPreset,
                    resolveAnchor = resolveUnitAnchor,
                    stageCenter = Offset(w * 0.5f, h * 0.68f),
                    metrics = vfxStageMetrics,
                )
            }

            // Layer 1C: Persistent Unit Auras (PixelVfxEngine: Rangers, Zords & Megazords)
            // Rendered strictly behind unit sprites with zero-allocation buffer caching
            with(HdPixelVfxCanvasRenderer) {
                drawPersistentUnitAurasPass(
                    units = state.allies,
                    unitPositions = liveAllyPositions,
                    unitScales = allyAuraScales,
                    speedMultiplier = state.combatSpeedMultiplier,
                    isPaused = isHitStopped,
                )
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
                    if (unit.isAlive || isExplorationMode) {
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

            if (state.protectedAlly != null && protectedAllyAnchor != null) {
                val guarded = state.protectedAlly
                val guardedHit = guarded.isHit ||
                    (vfx != null && guarded.id in vfx.targetIds && (isHitStopped || p in 0.20f..0.76f))
                val padW = w * 0.16f
                val padH = h * 0.085f
                val padColor = if (guarded.hpFraction <= 0.35f) DangerRed else DragonEmerald
                if (!activeEnvironment.isZeroGravitySpaceOrSky) {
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
                } else {
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                CyberCyan.copy(alpha = 0.28f),
                                padColor.copy(alpha = 0.12f),
                                Color.Transparent,
                            ),
                            center = protectedAllyAnchor,
                            radius = padW * 0.55f,
                        ),
                        topLeft = Offset(protectedAllyAnchor.x - padW * 0.55f, protectedAllyAnchor.y - padH * 0.5f),
                        size = Size(padW * 1.1f, padH),
                    )
                }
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
                    val isActing = !isExplorationMode && unit.id == actingUnitId && state.isPlayerTurn
                    val isSelfUtility = vfx != null && vfx.attackerId == unit.id && unit.id in vfx.targetIds
                    val isSupportOnlyVfx = vfx != null && (
                        isSelfUtility || (
                            (vfx.abilityEffectType == AbilityEffectType.HEAL || vfx.abilityEffectType == AbilityEffectType.SHIELD) &&
                                vfx.damageNumbers.isEmpty()
                            )
                        )
                    val isHelpfulVfx = isSupportOnlyVfx
                    val isAttacking = vfx != null && vfx.attackerId == unit.id &&
                        (vfx.kind == VfxKind.MODE_CHANGE || p < 0.78f) &&
                        !(unit.isZord && isSelfUtility)
                    val isHit = vfx != null && unit.id in vfx.targetIds && !isHelpfulVfx && (isHitStopped || p in 0.22f..0.76f)
                    val depthScale = allyPlacements.getOrNull(idx)?.perspectiveScale ?: 1f
                    val unitScale = (if (unit.isZord) colossalSpriteScale else baseSpriteScale) * depthScale
                    val isMoving = kotlin.math.abs(pos.x - entry.basePos.x) > 10f && p < 0.25f
                    val allyHdPkg = allyHdPackages.getOrNull(idx)
                    val hasHdPkg = allyHdPkg != null
                    val rangerPose = when {
                        isHit -> Hd2dRangerAnimPose.HIT
                        isAttacking -> when {
                            isSupportOnlyVfx -> Hd2dRangerAnimPose.ATTACK_SUPPORT
                            vfx.kind == VfxKind.SPECIAL || vfx.kind == VfxKind.GRID_POWER ||
                                vfx.kind == VfxKind.WEAPON_ABILITY || vfx.kind == VfxKind.ULTIMATE ||
                                vfx.kind == VfxKind.COMBO -> Hd2dRangerAnimPose.ATTACK_SPECIAL
                            vfx.kind == VfxKind.PHYSICAL -> Hd2dRangerAnimPose.ATTACK_RANGED
                            else -> Hd2dRangerAnimPose.ATTACK_MELEE
                        }
                        isActing -> Hd2dRangerAnimPose.SELECTED
                        else -> Hd2dRangerAnimPose.IDLE
                    }
                    val animCategory = when {
                        isHit -> com.example.ui.hd2d.RangerAnimCategory.DAMAGE_REACTION
                        isMoving -> com.example.ui.hd2d.RangerAnimCategory.MOVEMENT
                        isAttacking -> when {
                            isSupportOnlyVfx -> com.example.ui.hd2d.RangerAnimCategory.DEFENSIVE_REACTION
                            vfx.kind == VfxKind.WEAPON_ABILITY -> com.example.ui.hd2d.RangerAnimCategory.WEAPON_ATTACK
                            vfx.kind == VfxKind.SPECIAL || vfx.kind == VfxKind.ULTIMATE ||
                                vfx.kind == VfxKind.COMBO -> com.example.ui.hd2d.RangerAnimCategory.SIGNATURE_ATTACK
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
                            vfxKind = if (isAttacking) vfx.kind else null,
                            abilityName = if (isAttacking) (vfx.abilityName ?: vfx.bannerTitle) else null,
                            rangerId = unit.id,
                            suitFormId = unit.suitFormId,
                        )
                    } else {
                        null
                    }
                    val completedAttackStateKey = if (!unit.isZord && vfx != null && vfx.attackerId == unit.id && !isAttacking && p in 0.78f..<1.0f && !isSupportOnlyVfx) {
                        com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerState(
                            category = when (vfx.kind) {
                                VfxKind.WEAPON_ABILITY -> com.example.ui.hd2d.RangerAnimCategory.WEAPON_ATTACK
                                VfxKind.SPECIAL, VfxKind.ULTIMATE, VfxKind.COMBO -> com.example.ui.hd2d.RangerAnimCategory.SIGNATURE_ATTACK
                                else -> com.example.ui.hd2d.RangerAnimCategory.BASIC_ATTACK
                            },
                            pose = when (vfx.kind) {
                                VfxKind.SPECIAL, VfxKind.GRID_POWER, VfxKind.WEAPON_ABILITY, VfxKind.ULTIMATE, VfxKind.COMBO -> Hd2dRangerAnimPose.ATTACK_SPECIAL
                                VfxKind.PHYSICAL -> Hd2dRangerAnimPose.ATTACK_RANGED
                                else -> Hd2dRangerAnimPose.ATTACK_MELEE
                            },
                            isActing = isActing,
                            isAttacking = true,
                            isHit = false,
                            inCombat = true,
                            vfxKind = vfx.kind,
                            abilityName = vfx.abilityName ?: vfx.bannerTitle,
                            rangerId = unit.id,
                            suitFormId = unit.suitFormId,
                        ).stateKey
                    } else {
                        null
                    }
                    val hdRecoveryStateKey = if (!unit.isZord && state.result?.victory != true) {
                        com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolvePostAttackRecoveryStateKey(
                            pkg = allyHdPkg,
                            completedAttackStateKey = completedAttackStateKey,
                            isAttacker = vfx != null && vfx.attackerId == unit.id,
                            isAttacking = isAttacking,
                            isHit = isHit,
                            isAlive = unit.isAlive,
                            vfxProgress = p,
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
                            abilityName = if (isAttacking) (vfx.abilityName ?: vfx.bannerTitle) else null,
                            zordId = unit.id,
                        )
                    } else {
                        null
                    }
                    val allyActiveHdSeq = when {
                        allyHdPkg == null -> null
                        hdRecoveryStateKey != null -> allyHdPkg.sequenceFor(hdRecoveryStateKey)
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
                        isRecoveringFromAttack = hdRecoveryStateKey != null,
                    )
                    val isRangerBlockingOrParrying = !unit.isZord && isAttacking && isSupportOnlyVfx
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
                            isBlockingOrParrying = isRangerBlockingOrParrying,
                            attackProgress = p,
                            hdStateKeyOverride = hdRecoveryStateKey,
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
                            isBlockingOrParrying = isRangerBlockingOrParrying,
                            attackProgress = p,
                            hdStateKeyOverride = hdRecoveryStateKey,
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
                        alpha = if (isExplorationMode && !unit.isAlive) 0.36f else 1f,
                        isBlockingOrParrying = isRangerBlockingOrParrying,
                        attackProgress = p,
                        hdStateKeyOverride = hdRecoveryStateKey,
                    )
                } else {
                    val isActing = unit.id == actingUnitId && !state.isPlayerTurn
                    val isSelfUtility = vfx != null && vfx.attackerId == unit.id && unit.id in vfx.targetIds
                    val isHelpfulVfx = vfx != null && (
                        isSelfUtility || (
                            (vfx.abilityEffectType == AbilityEffectType.HEAL || vfx.abilityEffectType == AbilityEffectType.SHIELD) &&
                                vfx.damageNumbers.isEmpty()
                            )
                        )
                    val isAttacking = vfx != null && vfx.attackerId == unit.id && p < 0.78f && !(unit.isZord && isSelfUtility)
                    val isHit = vfx != null && unit.id in vfx.targetIds && !isHelpfulVfx && (isHitStopped || p in 0.22f..0.76f)
                    val isColossal = unit.isGiant || unit.isZord
                    val tierScaleBoost = when (unit.enemyVisualTier) {
                        com.example.model.EnemyVisualTier.STANDARD -> 1.0f
                        com.example.model.EnemyVisualTier.LESSER_ELITE -> 1.04f
                        com.example.model.EnemyVisualTier.MAJOR_ELITE -> 1.09f
                        com.example.model.EnemyVisualTier.BOSS -> 1.15f
                    }
                    val depthScale = enemyPlacements.getOrNull(idx)?.perspectiveScale ?: 1f
                    val orbusEnlargeBoost = if (
                        state.machineBossState?.encounterId == MachineBossEncounterId.KLANK_ORBUS &&
                        state.machineBossState.isOrbusEnlarged &&
                        !isColossal &&
                        (unit.id.contains("klank", ignoreCase = true) || unit.name.contains("klank", ignoreCase = true) || unit.enemyVisualTier == com.example.model.EnemyVisualTier.BOSS)
                    ) {
                        1.24f
                    } else {
                        1.0f
                    }
                    val unitScale = (if (isColossal) colossalSpriteScale else (if (isActing) baseSpriteScale * 1.07f else baseSpriteScale) * tierScaleBoost * orbusEnlargeBoost) * depthScale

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

                    val enemyHdPkg = enemyHdPackages.getOrNull(idx)
                    val enemyHasHdZord = enemyHdPkg != null &&
                        (enemyHdPkg.entityClass == com.example.ui.hd2d.anim.HdEntityClass.ZORD ||
                            enemyHdPkg.entityClass == com.example.ui.hd2d.anim.HdEntityClass.MEGAZORD)
                    val enemyHasHdEnemy = enemyHdPkg != null &&
                        (enemyHdPkg.entityClass == com.example.ui.hd2d.anim.HdEntityClass.ENEMY ||
                            enemyHdPkg.entityClass == com.example.ui.hd2d.anim.HdEntityClass.BOSS)
                    val enemyHdZordState = if (enemyHasHdZord) {
                        com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveZordState(
                            isHit = isHit,
                            isAttacking = isAttacking,
                            isStaggered = unit.isStaggered,
                            isBracing = unit.isBracing || isSelfUtility,
                            isDefeat = !unit.isAlive,
                            inCombat = true,
                            abilityName = if (isAttacking) (vfx.abilityName ?: vfx.bannerTitle) else null,
                            zordId = unit.id,
                        )
                    } else {
                        null
                    }
                    val enemyHdEnemyState = if (enemyHasHdEnemy) {
                        val prompt4Override = activePrompt4Overrides[unit.id]?.takeIf { it.isActiveAt(prompt4ClockMs) }?.animState
                        val isMondoAngryNow = mondoEarSparksUnitId == unit.id ||
                            prompt4Override == com.example.ui.hd2d.anim.HdEnemyAnimState.ANGRY_EAR_SPARKS
                        val hasBombForUnit = state.activeBombs.any { it.isActive && it.ownerEnemyId == unit.id }
                        prompt4Override ?: com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveEnemyState(
                            isAlive = unit.isAlive,
                            isHit = isHit,
                            isAttacking = isAttacking,
                            isGiant = unit.isGiant,
                            isBoss = unit.enemyVisualTier == com.example.model.EnemyVisualTier.BOSS ||
                                enemyHdPkg.entityClass == com.example.ui.hd2d.anim.HdEntityClass.BOSS,
                            isExposed = unit.isExposed,
                            isStaggered = unit.isStaggered,
                            isGuarding = unit.isGuarding || unit.isBracing || unit.barrierShieldHp > 0 || isSelfUtility,
                            isAngryEarSparks = isMondoAngryNow,
                            isPhaseTransition = isAttacking && vfx.kind == VfxKind.BOSS_PHASE_SHIFT,
                            hasActiveBombFuse = hasBombForUnit,
                            hasShieldTether = !unit.shieldTetherTargetId.isNullOrBlank(),
                            activeIntentType = unit.activeIntent?.type,
                            enemyAnimCue = unit.enemyAnimCue,
                            vfxKind = if (isAttacking) vfx.kind else null,
                            abilityName = if (isAttacking) (vfx.abilityName ?: vfx.bannerTitle) else null,
                            inCombat = true,
                        )
                    } else {
                        null
                    }
                    val activeEnemySeq = when {
                        enemyHdPkg != null && enemyHdZordState != null -> enemyHdPkg.sequenceFor(enemyHdZordState)
                        enemyHdPkg != null && enemyHdEnemyState != null -> enemyHdPkg.sequenceFor(enemyHdEnemyState)
                        else -> null
                    }
                    val enemyPacedLoopPhase = com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveLoopPhaseForSequence(
                        sequence = activeEnemySeq,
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
                        hasHdPackage = enemyHasHdZord || enemyHasHdEnemy,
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
                            hdEnemyAnimState = enemyHdEnemyState,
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
                            hdEnemyAnimState = enemyHdEnemyState,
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
                        hdEnemyAnimState = enemyHdEnemyState,
                    )
                    with(MachineMoonBaseStageVisualOverlay) {
                        drawBossInvulnerabilityAndEnlargementField(
                            state = state,
                            unit = unit,
                            pos = pos,
                            baseSpriteScale = baseSpriteScale,
                            idlePulse = idlePulse,
                        )
                    }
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
                            val boxW = 40f * baseSpriteScale
                            val boxH = 24f * baseSpriteScale
                            val isOffline = obj.isDestroyed || obj.isDisabled
                            val isFiring = !isOffline && obj.turretState == TurretLifecycleState.FIRING
                            val isCharging = !isOffline && (
                                obj.turretState == TurretLifecycleState.CHARGING ||
                                    obj.turretState == TurretLifecycleState.ACQUIRING_TARGET
                                )
                            val lockedAllyIdx = obj.targetAllyId?.let { tid ->
                                state.allies.indexOfFirst { it.id == tid && it.isAlive }
                            }?.takeIf { it >= 0 }
                            val lockedAnchor = lockedAllyIdx?.let { allyBasePositions.getOrNull(it) }
                            val aimRad = if (lockedAnchor != null) {
                                kotlin.math.atan2(
                                    (lockedAnchor.y - 26f * baseSpriteScale) - center.y,
                                    lockedAnchor.x - center.x,
                                )
                            } else {
                                Math.toRadians(obj.barrelAimAngleDeg.toDouble()).toFloat()
                            }
                            val dirX = kotlin.math.cos(aimRad)
                            val dirY = kotlin.math.sin(aimRad)
                            val recoilPx = if (isFiring) 5.5f * baseSpriteScale else 0f
                            val barrelStart = Offset(center.x - dirX * recoilPx, center.y + 3f * baseSpriteScale - dirY * recoilPx)
                            val barrelLen = 30f * baseSpriteScale
                            val barrelEnd = Offset(barrelStart.x + dirX * barrelLen, barrelStart.y + dirY * barrelLen)

                            val bodyColor = when {
                                obj.isDestroyed -> Color(0xFF1F2430)
                                obj.isDisabled -> Color(0xFF2B3445)
                                else -> Color(0xFF475569)
                            }
                            val accentColor = when {
                                obj.isDestroyed -> Color(0xFF4B5563)
                                obj.isDisabled -> Color(0xFF64748B)
                                isStruck -> Color.White
                                isFiring -> MorphinGold
                                isCharging -> RangerCrimson
                                else -> CyberCyan
                            }
                            // Ceiling mount pylon & swivel collar
                            drawLine(
                                color = Color(0xFF64748B).copy(alpha = if (isOffline) 0.35f else 0.90f),
                                start = Offset(center.x, 0f),
                                end = Offset(center.x, center.y - boxH * 0.45f),
                                strokeWidth = 4.2f * baseSpriteScale,
                            )
                            drawRect(
                                color = bodyColor.copy(alpha = if (isOffline) 0.50f else 0.96f),
                                topLeft = Offset(center.x - boxW * 0.5f, center.y - boxH * 0.5f),
                                size = Size(boxW, boxH),
                            )
                            drawRect(
                                color = accentColor,
                                topLeft = Offset(center.x - boxW * 0.5f, center.y - boxH * 0.5f),
                                size = Size(boxW, boxH),
                                style = Stroke(width = 2.2f),
                            )
                            if (!isOffline) {
                                // Targeting sightline toward locked Ranger
                                if (lockedAnchor != null && (isCharging || isFiring)) {
                                    drawLine(
                                        color = (if (isFiring) MorphinGold else RangerCrimson).copy(
                                            alpha = if (isFiring) 0.92f else (0.35f + obj.chargeFraction * 0.45f),
                                        ),
                                        start = barrelEnd,
                                        end = Offset(lockedAnchor.x, lockedAnchor.y - 26f * baseSpriteScale),
                                        strokeWidth = (if (isFiring) 3.4f else 1.5f) * baseSpriteScale,
                                    )
                                }
                                // Rotating twin mechanical barrel
                                val perpX = -dirY * 2.6f * baseSpriteScale
                                val perpY = dirX * 2.6f * baseSpriteScale
                                drawLine(
                                    color = Color(0xFFCBD5E1),
                                    start = Offset(barrelStart.x + perpX, barrelStart.y + perpY),
                                    end = Offset(barrelEnd.x + perpX, barrelEnd.y + perpY),
                                    strokeWidth = 2.6f * baseSpriteScale,
                                )
                                drawLine(
                                    color = Color(0xFF94A3B8),
                                    start = Offset(barrelStart.x - perpX, barrelStart.y - perpY),
                                    end = Offset(barrelEnd.x - perpX, barrelEnd.y - perpY),
                                    strokeWidth = 2.6f * baseSpriteScale,
                                )
                                // Glowing energy core + radial charge ring
                                val coreCenter = Offset(center.x, center.y)
                                val coreRadius = 6.5f * baseSpriteScale
                                drawCircle(
                                    color = (if (isFiring) MorphinGold else RangerCrimson).copy(
                                        alpha = 0.45f + 0.50f * obj.chargeFraction.coerceAtLeast(idlePulse * 0.5f),
                                    ),
                                    radius = coreRadius,
                                    center = coreCenter,
                                )
                                drawArc(
                                    color = if (obj.chargeFraction >= 0.99f || isFiring) MorphinGold else CyberCyan,
                                    startAngle = -90f,
                                    sweepAngle = 360f * obj.chargeFraction.coerceIn(0f, 1f),
                                    useCenter = false,
                                    topLeft = Offset(coreCenter.x - coreRadius * 1.45f, coreCenter.y - coreRadius * 1.45f),
                                    size = Size(coreRadius * 2.9f, coreRadius * 2.9f),
                                    style = Stroke(width = 2.2f * baseSpriteScale),
                                )
                                if (isFiring) {
                                    drawCircle(
                                        color = MorphinGold.copy(alpha = 0.90f),
                                        radius = 8f * baseSpriteScale,
                                        center = barrelEnd,
                                    )
                                }
                            }
                        }
                        com.example.model.DungeonEnvObjectKind.BREAKABLE_PANEL,
                        com.example.model.DungeonEnvObjectKind.ENV_SWITCH,
                        com.example.model.DungeonEnvObjectKind.HAZARD_VENT,
                        -> {
                            val physObj = combatPhysicalByEnvId[obj.id]
                            val bw = (if (obj.kind == com.example.model.DungeonEnvObjectKind.ENV_SWITCH) 34f else 40f) * baseSpriteScale
                            val bh = (if (obj.kind == com.example.model.DungeonEnvObjectKind.HAZARD_VENT) 30f else 42f) * baseSpriteScale
                            val drawRect = androidx.compose.ui.geometry.Rect(
                                left = center.x - bw * 0.5f,
                                top = center.y - bh * 0.5f,
                                right = center.x + bw * 0.5f,
                                bottom = center.y + bh * 0.5f,
                            )
                            if (physObj != null) {
                                with(com.example.ui.components.MachineMoonBasePhysicalEnvRenderer) {
                                    drawSinglePhysicalObject(
                                        obj = physObj,
                                        bounds = drawRect,
                                        animClockSec = stageClockSec,
                                    )
                                }
                            } else {
                                drawRect(
                                    color = Color(0xFF334155).copy(alpha = if (obj.isDestroyed) 0.30f else 0.92f),
                                    topLeft = drawRect.topLeft,
                                    size = drawRect.size,
                                )
                            }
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
                drawSustainedStatusIndicatorsPass(
                    allies = state.allies,
                    allyPositions = liveAllyPositions,
                    allyScales = allyAuraScales,
                    enemies = state.enemies,
                    enemyPositions = liveEnemyPositions,
                    enemyScales = enemyAuraScales,
                    pulsePhase = idlePulse,
                    safeTopPx = vfxStageMetrics.safeTopPx,
                )
            }

            // 3. LAYER 3: Exclusive Centralized HD Pixel-Art Combat VFX Manager Pass + Prompt 4 Stage Cues
            with(HdPixelVfxCanvasRenderer) {
                drawForegroundVfxPass(
                    instances = activeManagedVfx,
                    quality = vfxManager.qualityPreset,
                    resolveAnchor = resolveUnitAnchor,
                    stageCenter = Offset(w * 0.5f, h * 0.68f),
                    spriteSheetLookup = { resName -> VfxSpriteSheetStore.resolve(context, resName) },
                    metrics = vfxStageMetrics,
                )
            }
            if (activePrompt4Cues.isNotEmpty()) {
                with(MachineMoonBaseStageVisualOverlay) {
                    drawActivePrompt4StageCues(
                        cues = activePrompt4Cues,
                        nowMs = prompt4ClockMs,
                        baseSpriteScale = baseSpriteScale,
                        resolveAnchor = resolveUnitAnchor,
                    )
                }
            }

            // 4. LAYER 5 (FOREGROUND ATMOSPHERE): Restrained depth particles, volumetric light shafts & living reactions
            with(DimensionalBattlefieldCanvas) {
                drawForegroundAtmosphereLayer(
                    environment = activeEnvironment,
                    camera = cameraState,
                    state = state,
                    stageClockSec = stageClockSec,
                    animPhase = idlePulse,
                    vfxProgress = p,
                    livingController = livingController,
                )
            }
        }

        // Transparent Direct Tap-to-Select + Press-and-Hold-to-Inspect Hitboxes over ALL Living Allies
        // (including single Megazords/Zords so EVERY combatant supports press-and-hold inspection!)
        val allyTapSizeDp = when {
            state.inZordPhase && state.allies.size <= 1 -> 110.dp
            isCrowdedGrid -> 62.dp
            isMultiZordGrid -> 78.dp
            else -> 82.dp
        }
        val allyTapBoxPx = with(density) { allyTapSizeDp.toPx() }
        if (!isExplorationMode) {
        state.allies.forEachIndexed { idx, unit ->
            if (unit.isAlive) {
                val base = allyBasePositions[idx]
                val canTapSelectAlly = !state.inZordPhase || state.allies.size > 1
                DisposableEffect(unit.id) {
                    onDispose {
                        if (heldInspectionTarget?.unitId == unit.id && heldInspectionTarget?.isAlly == true) {
                            heldInspectionTarget = null
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(allyTapSizeDp)
                        .offset {
                            IntOffset(
                                x = (base.x - allyTapBoxPx / 2f).roundToInt(),
                                y = (base.y - allyTapBoxPx * 0.58f).roundToInt(),
                            )
                        }
                        .semantics {
                            contentDescription = if (canTapSelectAlly) {
                                "Select ally ${unit.name} for support or hold to inspect"
                            } else {
                                "Hold to inspect ${unit.name}"
                            }
                            role = Role.Button
                            if (canTapSelectAlly) {
                                onClick(label = "Select ally ${unit.name}") {
                                    onSelectAlly(idx)
                                    true
                                }
                            }
                        }
                        .combatantTapAndHoldGesture(
                            unitId = unit.id,
                            isAlly = true,
                            onTap = { if (canTapSelectAlly) onSelectAlly(idx) },
                            onInspectStart = { target -> heldInspectionTarget = target },
                            onInspectEnd = { endedId ->
                                if (heldInspectionTarget?.unitId == endedId && heldInspectionTarget?.isAlly == true) {
                                    heldInspectionTarget = null
                                }
                            },
                        )
                        .testTag("stage_ally_target_$idx"),
                )
            }
        }

        val enemyTapSizeDp = when {
            state.inZordPhase && state.enemies.size <= 1 -> 110.dp
            isCrowdedGrid -> 64.dp
            isMultiZordGrid -> 78.dp
            else -> 86.dp
        }
        val enemyTapBoxPx = with(density) { enemyTapSizeDp.toPx() }
        state.enemies.forEachIndexed { idx, unit ->
            if (unit.isAlive) {
                val base = enemyBasePositions[idx]
                DisposableEffect(unit.id) {
                    onDispose {
                        if (heldInspectionTarget?.unitId == unit.id && heldInspectionTarget?.isAlly == false) {
                            heldInspectionTarget = null
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(enemyTapSizeDp)
                        .offset {
                            IntOffset(
                                x = (base.x - enemyTapBoxPx / 2f).roundToInt(),
                                y = (base.y - enemyTapBoxPx * 0.58f).roundToInt(),
                            )
                        }
                        .semantics {
                            contentDescription = "Target ${unit.name} or hold to inspect"
                            role = Role.Button
                            onClick(label = "Target ${unit.name}") {
                                onSelectEnemy(idx)
                                true
                            }
                        }
                        .combatantTapAndHoldGesture(
                            unitId = unit.id,
                            isAlly = false,
                            onTap = { onSelectEnemy(idx) },
                            onInspectStart = { target -> heldInspectionTarget = target },
                            onInspectEnd = { endedId ->
                                if (heldInspectionTarget?.unitId == endedId && heldInspectionTarget?.isAlly == false) {
                                    heldInspectionTarget = null
                                }
                            },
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
        // Direct Tap Hitboxes for Physical Boss Arena Zeo Mechanisms & Clockwork Toy Bombs (>=48.dp)
        val minStageTouchPx = with(density) { 48.dp.toPx() }
        val canOperateStageMech = state.isPlayerTurn && !state.isAnimating
        combatPhysicalLayout?.objects
            ?.filter {
                it.bindingKind == com.example.model.PhysicalObjectBindingKind.BOSS_MECHANIC_STATION &&
                    it.isInteractive &&
                    it.bossConditionId != null
            }
            ?.forEach { bossObj ->
                val hitRect = bossObj.resolveHitboxPx(stageWidthPx, stageHeightPx, minStageTouchPx)
                val condId = bossObj.bossConditionId ?: return@forEach
                Box(
                    modifier = Modifier
                        .offset { IntOffset(hitRect.left.roundToInt(), hitRect.top.roundToInt()) }
                        .size(
                            width = with(density) { hitRect.width.toDp() },
                            height = with(density) { hitRect.height.toDp() },
                        )
                        .semantics { contentDescription = "Operate ${bossObj.displayName}" }
                        .clickable(
                            enabled = canOperateStageMech,
                            role = Role.Button,
                            onClick = {
                                if (selectedStageBossMechId == condId) {
                                    onTriggerBossMechanic(
                                        condId,
                                        bossObj.zeoMechanic,
                                        bossObj.bossSignatureTag?.ifBlank { null },
                                    )
                                    selectedStageBossMechId = null
                                } else {
                                    selectedStageBossMechId = condId
                                    selectedStageBombId = null
                                }
                            },
                        )
                        .testTag(bossObj.testTag),
                )
            }

        combatPhysicalLayout?.objects
            ?.filter {
                it.bindingKind == com.example.model.PhysicalObjectBindingKind.CLOCKWORK_BATTLE_BOMB &&
                    it.battleBombId != null
            }
            ?.forEach { bombObj ->
                val hitRect = bombObj.resolveHitboxPx(stageWidthPx, stageHeightPx, minStageTouchPx)
                val bombId = bombObj.battleBombId ?: return@forEach
                Box(
                    modifier = Modifier
                        .offset { IntOffset(hitRect.left.roundToInt(), hitRect.top.roundToInt()) }
                        .size(
                            width = with(density) { hitRect.width.toDp() },
                            height = with(density) { hitRect.height.toDp() },
                        )
                        .semantics { contentDescription = "Counter ${bombObj.displayName}" }
                        .clickable(
                            enabled = canOperateStageMech,
                            role = Role.Button,
                            onClick = {
                                selectedStageBombId = if (selectedStageBombId == bombId) null else bombId
                                selectedStageBossMechId = null
                            },
                        )
                        .testTag(bombObj.testTag),
                )
            }

        // Compact Diegetic On-Stage Contextual Popover for Selected Boss Mechanism or Clockwork Toy Bomb
        val activeSelectedBossMech = combatPhysicalLayout?.objects?.firstOrNull {
            it.bossConditionId != null && it.bossConditionId == selectedStageBossMechId && it.isInteractive
        }
        if (activeSelectedBossMech != null && canOperateStageMech) {
            val accent = activeSelectedBossMech.zeoMechanic?.accentColor ?: MorphinGold
            val condId = activeSelectedBossMech.bossConditionId!!
            Surface(
                color = ObsidianVoid.copy(alpha = 0.94f),
                border = BorderStroke(1.4.dp, accent),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp, start = 12.dp, end = 12.dp)
                    .testTag("stage_boss_mech_context_bar"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    activeSelectedBossMech.zeoMechanic?.let { zm ->
                        com.example.ui.components.ZeoSymbolIcon(
                            digit = zm.digit,
                            size = 20.dp,
                            withMedallionFrame = false,
                        )
                    }
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = activeSelectedBossMech.displayName.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (activeSelectedBossMech.bossConditionStepIndex != null) {
                                "STEP ${activeSelectedBossMech.bossConditionStepIndex}/${activeSelectedBossMech.bossConditionTotalSteps} • Tap again or Engage"
                            } else {
                                "Tap mechanism again or press Engage"
                            },
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accent,
                            maxLines = 1,
                        )
                    }
                    Surface(
                        onClick = {
                            onTriggerBossMechanic(
                                condId,
                                activeSelectedBossMech.zeoMechanic,
                                activeSelectedBossMech.bossSignatureTag?.ifBlank { null },
                            )
                            selectedStageBossMechId = null
                        },
                        color = accent.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, accent),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("stage_boss_mech_engage_btn"),
                    ) {
                        Text(
                            text = "ENGAGE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        } else if (selectedStageBombId != null && state.activeBombs.isNotEmpty() && canOperateStageMech) {
            Surface(
                color = ObsidianVoid.copy(alpha = 0.94f),
                border = BorderStroke(1.4.dp, MorphinGold),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp, start = 12.dp, end = 12.dp)
                    .testTag("stage_bomb_context_bar"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "TOY BOMB (${state.activeBombs.first().fuseTurnsRemaining}T)",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = MorphinGold,
                    )
                    Surface(
                        onClick = {
                            onCounterBattleBomb(false)
                            selectedStageBombId = null
                        },
                        color = CyberCyan.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, CyberCyan),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("stage_bomb_defuse_btn"),
                    ) {
                        Text(
                            text = "DEFUSE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = CyberCyan,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        )
                    }
                    Surface(
                        onClick = {
                            onCounterBattleBomb(true)
                            selectedStageBombId = null
                        },
                        color = MorphinGold.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, MorphinGold),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("stage_bomb_redirect_btn"),
                    ) {
                        Text(
                            text = "REDIRECT",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            color = MorphinGold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
        } // end if (!isExplorationMode)

        // Contextual direct tap hitboxes ONLY for currently eligible Living Environment Objects (>=48.dp)
        // (No universal interaction button is ever shown — interaction is strictly contextual per object)
        val livingTapSizeDp = 48.dp
        val livingTapBoxPx = with(density) { livingTapSizeDp.toPx() }
        eligibleLivingObjects.forEach { obj ->
            val anchor = LivingEnvironmentRenderer.resolveObjectAnchor(obj.placement, stageWidthPx, stageHeightPx, baseCameraState)
            Box(
                modifier = Modifier
                    .size(livingTapSizeDp)
                    .offset {
                        IntOffset(
                            x = (anchor.x - livingTapBoxPx / 2f).roundToInt().coerceIn(0, (stageWidthPx - livingTapBoxPx).roundToInt().coerceAtLeast(0)),
                            y = (anchor.y - livingTapBoxPx / 2f).roundToInt().coerceIn(0, (stageHeightPx - livingTapBoxPx).roundToInt().coerceAtLeast(0)),
                        )
                    }
                    .semantics { contentDescription = "Interact with ${obj.displayName}" }
                    .clickable(
                        role = Role.Button,
                        onClick = { onInteractLivingEnvObject(obj.defId) },
                    )
                    .testTag("stage_living_env_object_${obj.defId}"),
            )
        }

        if (state.protectedAlly != null) {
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
                    CombatArcadeHealthBar(
                        hpFraction = guarded.hpFraction,
                        tier = HealthBarVisualTier.STANDARD,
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

        if (!isExplorationMode) {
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
        }

        inspectedSkyStatus?.let { activeSt ->
            StatusInspectorDialog(
                status = activeSt,
                onDismiss = { inspectedSkyStatus = null },
            )
        }

        // Spatial Floating Damage, Multi-Hit Breakdown, & CRIT Numbers (isolated scope so stage never recomposes at 60fps)
        if (vfx != null) {
            CombatFloatingDamageOverlay(
                vfx = vfx,
                vfxProgress = vfxProgress,
                state = state,
                allyBasePositions = allyBasePositions,
                enemyBasePositions = enemyBasePositions,
                envObjAnchors = envObjAnchors,
                stageWidthPx = stageWidthPx,
                stageHeightPx = stageHeightPx,
                baseSpriteScale = baseSpriteScale,
            )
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

        // Third, Independent Fixed-Position Press-and-Hold Combatant Inspection Panel
        // Strictly isolated from battle_ally_info_bubble and battle_enemy_info_bubble,
        // anchored consistently along the lower HUD band without covering top telemetry or following the finger.
        CombatantInspectionPanel(
            unit = liveInspectedUnit,
            inZordPhase = state.inZordPhase,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 10.dp, vertical = 10.dp),
        )

        // Slim Combo / Finisher Callout Ribbon docked at the bottom frame border below all sprites
        if (vfx?.bannerTitle != null && liveInspectedUnit == null) {
            CombatAbilityBannerRibbon(
                vfx = vfx,
                vfxProgress = vfxProgress,
                equippedAbilityVfxId = state.equippedAbilityVfxId,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp),
            )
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
private fun CombatFloatingDamageOverlay(
    vfx: CombatVfxState,
    vfxProgress: Animatable<Float, *>,
    state: BattleState,
    allyBasePositions: List<Offset>,
    enemyBasePositions: List<Offset>,
    envObjAnchors: Map<String, Offset>,
    stageWidthPx: Float,
    stageHeightPx: Float,
    baseSpriteScale: Float,
) {
    val p = vfxProgress.value
    val damagePopupStartP = if (CombatPacing.isRangedOrSpellKind(vfx.kind)) 0.34f else 0.22f
    if (p !in damagePopupStartP..0.96f) return
    val liftPx = ((p - damagePopupStartP) / (0.96f - damagePopupStartP) * -48f).roundToInt()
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

@Composable
private fun CombatAbilityBannerRibbon(
    vfx: CombatVfxState,
    vfxProgress: Animatable<Float, *>,
    equippedAbilityVfxId: String,
    modifier: Modifier = Modifier,
) {
    val bannerTitle = vfx.bannerTitle ?: return
    if (vfxProgress.value >= 0.85f) return
    val equippedVfxDef = com.example.model.ProfileCatalog.getCosmetic(equippedAbilityVfxId)
    val vfxBorderColor = equippedVfxDef?.accentColor ?: vfx.primaryColor
    Surface(
        color = ObsidianVoid.copy(alpha = 0.84f),
        border = BorderStroke(1.5.dp, vfxBorderColor),
        shape = RoundedCornerShape(999.dp),
        modifier = modifier,
    ) {
        Text(
            text = bannerTitle.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MorphinGold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
        )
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
        // Left Information Bubble: Active Ranger (or Active Zord) — strictly independent from press-and-hold inspection
        if (ally != null) {
            val allyTier = HealthBarVisualTier.forUnit(ally, inZordPhase)
            val allyAccent = when {
                allyIsSupportTarget -> ArcadeNeonCyan
                allyTier == HealthBarVisualTier.COLOSSAL -> MorphinGold
                else -> DragonEmerald
            }
            val allyHpFraction = (ally.hp.toFloat() / ally.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            val allyShieldFraction = (ally.barrierShieldHp.toFloat() / ally.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
            val allyHpColor = pokemonStyleHpColor(allyHpFraction)
            Surface(
                color = ArcadeCabinetDark.copy(alpha = 0.84f),
                border = BorderStroke(
                    width = if (allyTier == HealthBarVisualTier.COLOSSAL) 1.5.dp else 1.2.dp,
                    color = allyAccent.copy(alpha = 0.88f),
                ),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .weight(1f)
                    .testTag("battle_ally_info_bubble"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (ally.isMegazord) {
                            Text(
                                text = "MEGA",
                                fontFamily = PixelifySansFamily,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Black,
                                color = MorphinGold,
                            )
                        } else if (ally.isZord) {
                            Text(
                                text = "ZORD",
                                fontFamily = PixelifySansFamily,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Black,
                                color = CyberCyan,
                            )
                        }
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
                            fontWeight = FontWeight.ExtraBold,
                            color = allyHpColor,
                            maxLines = 1,
                        )
                    }
                    CombatArcadeHealthBar(
                        hpFraction = allyHpFraction,
                        shieldFraction = allyShieldFraction,
                        tier = allyTier,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        // Right Information Bubble: Locked Enemy Target — strictly independent from press-and-hold inspection
        if (enemy != null) {
            val enemyTier = HealthBarVisualTier.forUnit(enemy, inZordPhase)
            val enemyAccent = when {
                isEnemyTurn -> RangerCrimson
                enemyTier == HealthBarVisualTier.BOSS -> RangerCrimson
                enemyTier == HealthBarVisualTier.ELITE -> MorphinGold
                else -> ArcadeNeonGold
            }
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
                color = ArcadeCabinetDark.copy(alpha = 0.84f),
                border = BorderStroke(
                    width = if (enemyTier == HealthBarVisualTier.BOSS) 1.5.dp else 1.2.dp,
                    color = enemyAccent.copy(alpha = 0.88f),
                ),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .weight(1f)
                    .testTag("battle_enemy_info_bubble"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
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
                            color = if (isEnemyTurn || enemyTier == HealthBarVisualTier.BOSS) TextPrimary else ArcadeNeonGold,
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
                            fontWeight = FontWeight.ExtraBold,
                            color = enemyHpColor,
                            maxLines = 1,
                        )
                    }
                    CombatArcadeHealthBar(
                        hpFraction = enemyHpFraction,
                        shieldFraction = enemyShieldFraction,
                        tier = enemyTier,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

private fun pokemonStyleHpColor(hpFraction: Float): Color = combatHpColor(hpFraction)

/**
 * Unified battlefield combatant touch gesture:
 * - Short tap (< 200ms within touch slop) fires [onTap] identically to prior tap-to-target behavior.
 * - Press-and-hold (>= 200ms) opens the independent read-only inspection panel via [onInspectStart]
 *   without firing [onTap], and dismisses cleanly on pointer release, cancel, or drag-out.
 */
private fun Modifier.combatantTapAndHoldGesture(
    unitId: String,
    isAlly: Boolean,
    holdThresholdMs: Long = 200L,
    onTap: () -> Unit,
    onInspectStart: (CombatantInspectionTarget) -> Unit,
    onInspectEnd: (String) -> Unit,
): Modifier = pointerInput(unitId, isAlly) {
    val touchSlop = viewConfiguration.touchSlop.coerceAtLeast(18f)
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val downPos = down.position
        var releasedEarly = false
        var movedOut = false
        var cancelled = false

        // Phase 1: Wait up to holdThresholdMs to distinguish quick tap from press-and-hold
        withTimeoutOrNull(holdThresholdMs) {
            while (true) {
                val event = awaitPointerEvent()
                val activeChange = event.changes.firstOrNull { it.id == down.id }
                if (activeChange == null || !activeChange.pressed) {
                    if (activeChange != null && activeChange.isConsumed) {
                        cancelled = true
                    } else {
                        releasedEarly = true
                    }
                    break
                }
                val dx = abs(activeChange.position.x - downPos.x)
                val dy = abs(activeChange.position.y - downPos.y)
                if (dx > touchSlop * 2.2f || dy > touchSlop * 2.2f) {
                    movedOut = true
                    break
                }
            }
        }

        if (releasedEarly && !movedOut && !cancelled) {
            onTap()
            return@awaitEachGesture
        }
        if (movedOut || cancelled) {
            return@awaitEachGesture
        }

        // Phase 2: Hold threshold elapsed while pointer stayed pressed -> open read-only inspection
        onInspectStart(CombatantInspectionTarget(unitId = unitId, isAlly = isAlly))
        try {
            val maxDriftX = size.width.toFloat().coerceAtLeast(96f) * 1.35f
            val maxDriftY = size.height.toFloat().coerceAtLeast(96f) * 1.35f
            while (true) {
                val event = awaitPointerEvent()
                val activeChange = event.changes.firstOrNull { it.id == down.id }
                if (activeChange == null || !activeChange.pressed) {
                    break
                }
                activeChange.consume()
                val dx = abs(activeChange.position.x - downPos.x)
                val dy = abs(activeChange.position.y - downPos.y)
                if (dx > maxDriftX || dy > maxDriftY) {
                    break
                }
            }
        } finally {
            onInspectEnd(unitId)
        }
    }
}


