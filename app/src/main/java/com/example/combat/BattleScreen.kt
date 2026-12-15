package com.example.combat

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.ArchetypeMatchupEngine
import com.example.model.AttackCategory
import com.example.model.BattleComponentState
import com.example.model.CodexEnemyRecord
import com.example.model.CombatCodexCatalog
import com.example.model.ComboAttackDef
import com.example.model.ComponentCondition
import com.example.model.GameCatalog
import com.example.model.MegazordActionCategory
import com.example.model.MoveProgressionCatalog
import com.example.model.MoveRange
import com.example.model.MoveStyle
import com.example.model.MultiZordComboDef
import com.example.model.RangerMoveDef
import com.example.model.RangerSkill
import com.example.model.RangerUltimateDef
import com.example.model.ResistanceCategory
import com.example.model.StatusEffectRegistry
import com.example.model.StatusEffectType
import com.example.model.StoryDifficulty
import com.example.model.SupportAffixEngine
import com.example.model.SupportKind
import com.example.model.TeamSynergyEngine
import com.example.model.WeaponActiveAbilityDef
import com.example.model.WeaponOverhaulCatalog
import com.example.model.ZordAttackType
import com.example.model.ZordCombatMoveDef
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordMoveClassification
import com.example.model.ZordMoveSlotRole
import com.example.model.ZordSkill
import com.example.model.ZordTeamBonusEngine
import kotlin.math.roundToInt
import com.example.ui.components.ArcadeSegmentedBar
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.ArchetypeMatchupChip
import com.example.ui.components.CombatMetricIcon
import com.example.ui.components.CombatMetricKind
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.components.StatusEffectIconBadge
import com.example.ui.components.ZordMoveClassBadge
import com.example.ui.components.ZordPixelPortraitThumbnail
import com.example.ui.theme.ArcadeCabinetDark
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun BattleScreen(
    state: BattleState,
    onSelectEnemy: (Int) -> Unit,
    onRangerAttack: (AttackCategory) -> Unit,
    onRangerMove: (Int) -> Unit = { idx ->
        when (idx) {
            0 -> onRangerAttack(AttackCategory.PHYSICAL)
            1 -> onRangerAttack(AttackCategory.MELEE)
            else -> onRangerAttack(AttackCategory.SPECIAL)
        }
    },
    onUnleashCombo: () -> Unit,
    onUnleashComboById: (String) -> Unit = { onUnleashCombo() },
    onWeaponAbility: () -> Unit = {},
    onRangerUltimate: () -> Unit = {},
    onCallZordStrike: () -> Unit,
    onZordAttack: (ZordAttackType) -> Unit,
    onZordAction: (String) -> Unit = { actionKey ->
        when (actionKey.lowercase()) {
            "signature", "special", "beam" -> onZordAttack(ZordAttackType.BEAM_CANNON)
            "finisher" -> onZordAttack(ZordAttackType.MEGAZORD_FINISHER)
            else -> onZordAttack(ZordAttackType.PHYSICAL_STRIKE)
        }
    },
    onActivateZordArenaObject: () -> Unit = {},
    onTriggerModeChange: () -> Unit = {},
    onTriggerModeChangeForm: (String) -> Unit = { _ -> onTriggerModeChange() },
    onSelectActiveZordAlly: (Int) -> Unit = {},
    onTriggerZordFusion: () -> Unit = {},
    onSeparateFusedZord: () -> Unit = {},
    onPerformMultiZordCombo: () -> Unit = {},
    onPerformMultiZordComboById: (String) -> Unit = { onPerformMultiZordCombo() },
    onToggleAuto: () -> Unit,
    onCycleCombatSpeed: () -> Unit = {},
    onExitBattle: () -> Unit,
) {
    BackHandler { onExitBattle() }

    val activeVfx = state.activeVfx
    val impactState = rememberCombatImpactState(
        triggerId = activeVfx?.id,
        kind = activeVfx?.kind,
        isCrit = activeVfx?.isCrit == true,
        accentColor = activeVfx?.primaryColor ?: MorphinGold,
        speedMultiplier = state.combatSpeedMultiplier,
    )

    LaunchedEffect(state.autoBattle, state.isPlayerTurn, state.isAnimating, state.result, state.combatSpeedMultiplier) {
        if (state.autoBattle && state.isPlayerTurn && !state.isAnimating && state.result == null) {
            delay(CombatPacing.autoBattlePauseMs(state.combatSpeedMultiplier))
            if (state.inZordPhase) {
                val zord = state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }
                    ?: state.allies.firstOrNull { it.isAlive }
                    ?: state.allies.firstOrNull()
                val profile = zord?.let { ZordCombatReworkCatalog.profileFor(it.id, it.zordFormId) }
                val zordEp = zord?.ep ?: 0
                val hpRatio = if (zord != null && zord.maxHp > 0) zord.hp.toFloat() / zord.maxHp else 1f
                val chosenMove = profile?.moves
                    ?.filter { it.energyCost <= zordEp }
                    ?.maxByOrNull { move ->
                        when {
                            move.role == ZordMoveSlotRole.FINISHER -> 100f
                            move.role == ZordMoveSlotRole.SIGNATURE -> 80f
                            move.role == ZordMoveSlotRole.SPECIAL -> 60f
                            move.role == ZordMoveSlotRole.DEFENSE && hpRatio < 0.55f -> 75f
                            move.role == ZordMoveSlotRole.DEFENSE -> 10f
                            else -> 40f + move.multiplier * 10f
                        }
                    }
                    ?: profile?.moves?.firstOrNull()
                onZordAction(chosenMove?.actionKey ?: "primary")
            } else {
                val active = state.allies.getOrNull(state.activeAllyIndex)
                val ep = active?.ep ?: 0
                when {
                    active != null && !active.isModeChanged && active.modeChangeUnlocked && active.modeChangeCharge >= 100 &&
                        com.example.model.RangerModeChangeCatalog.hasModeChange(active.id) -> onTriggerModeChange()
                    state.comboGauge >= 100 -> onUnleashCombo()
                    (state.mode == BattleMode.PVP || (state.mode == BattleMode.MISSION && state.campaignZordOptionEnabled)) &&
                        state.zordGauge >= 100 -> onCallZordStrike()
                    ep >= 40 -> onRangerAttack(AttackCategory.SPECIAL)
                    ep >= 20 -> onRangerAttack(AttackCategory.MELEE)
                    else -> onRangerAttack(AttackCategory.PHYSICAL)
                }
            }
        }
    }

    val baseDensity = androidx.compose.ui.platform.LocalDensity.current
    val battleZoomedOutDensity = remember(baseDensity) {
        androidx.compose.ui.unit.Density(
            density = baseDensity.density * com.example.combat.battlefield.BattlefieldCameraAndProjection.BATTLEFIELD_ZOOM_OUT_FACTOR,
            fontScale = baseDensity.fontScale,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides battleZoomedOutDensity,
        ) {
        Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 800.dp)
                .align(Alignment.Center)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Top Battle Telemetry Header
            Surface(
                color = ArcadeCabinetDark,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (state.inZordPhase) ArcadeNeonGold.copy(alpha = 0.85f) else ArcadeNeonCyan.copy(alpha = 0.65f),
                ),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(
                            onClick = onExitBattle,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("battle_exit_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Retreat from battle",
                                tint = TextPrimary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.title.uppercase(),
                                fontFamily = PixelifySansFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (state.inZordPhase) {
                                    if (state.mode == BattleMode.CLAN_RAID) {
                                        "CLAN ZORD RAID • ${state.zordTurnsRemaining} TURNS LEFT"
                                    } else {
                                        "MEGAZORD PHASE • TURN ${state.turnNumber}"
                                    }
                                } else {
                                    "RANGER SQUAD PHASE • TURN ${state.turnNumber}"
                                },
                                fontFamily = PixelifySansFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = if (state.inZordPhase) ArcadeNeonGold else DragonEmerald,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val speedMult = state.combatSpeedMultiplier.coerceIn(1, 3)
                        Surface(
                            shape = ArcadePixelShapeSmall,
                            color = if (speedMult > 1) ArcadeNeonCyan.copy(alpha = 0.24f) else ArcadePanelDeep,
                            border = BorderStroke(1.5.dp, if (speedMult > 1) ArcadeNeonCyan else BorderSteel),
                            onClick = onCycleCombatSpeed,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("battle_speed_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${speedMult}×",
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 11.sp,
                                    color = if (speedMult > 1) ArcadeNeonCyan else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        Surface(
                            shape = ArcadePixelShapeSmall,
                            color = if (state.autoBattle) ArcadeNeonGold else ArcadePanelDeep,
                            border = BorderStroke(1.5.dp, if (state.autoBattle) ArcadeNeonGold else ArcadeNeonCyan.copy(alpha = 0.7f)),
                            onClick = onToggleAuto,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("battle_auto_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Auto battle",
                                    tint = if (state.autoBattle) ObsidianVoid else ArcadeNeonCyan,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = if (state.autoBattle) "AUTO ON" else "AUTO",
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 11.sp,
                                    color = if (state.autoBattle) ObsidianVoid else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            // Combo Resonance & Zord Gauge Row
            if (!state.inZordPhase) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GaugeMeterCard(
                        label = "COMBO: ${state.activeCombo.name}",
                        progress = state.comboGauge / 100f,
                        valueText = "${state.comboGauge}%",
                        color = MorphinGold,
                        modifier = Modifier.weight(1f),
                    )
                    if (state.mode == BattleMode.PVP || (state.mode == BattleMode.MISSION && state.campaignZordOptionEnabled)) {
                        val eqZordName = GameCatalog.getZord(state.activeZordId)?.name ?: "Equipped Zord"
                        GaugeMeterCard(
                            label = "ZORD: $eqZordName",
                            progress = state.zordGauge / 100f,
                            valueText = if (state.zordGauge >= 100) "READY!" else "${state.zordGauge}%",
                            color = DragonEmerald,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                val zordUnit = state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }
                    ?: state.allies.firstOrNull { it.isAlive }
                    ?: state.allies.firstOrNull()
                val zordCharge = zordUnit?.ep ?: 0
                val zordCap = (zordUnit?.maxEp ?: ZordCombatReworkCatalog.INDIVIDUAL_ZORD_MAX_ENERGY).coerceAtLeast(1)
                GaugeMeterCard(
                    label = if (zordUnit?.isMegazord == true) "MEGAZORD REACTOR ENERGY" else "ZORD ENERGY",
                    progress = zordCharge / zordCap.toFloat(),
                    valueText = "$zordCharge / $zordCap",
                    color = MorphinGold,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Animated Combat Stage with Kinematic Screen Shake & Impact Zoom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .heightIn(min = 196.dp)
                    .graphicsLayer {
                        translationX = impactState.shakeX
                        translationY = impactState.shakeY
                        scaleX = impactState.impactScale
                        scaleY = impactState.impactScale
                    },
            ) {
                CombatStageCanvas(
                    state = state,
                    onSelectEnemy = onSelectEnemy,
                    isHitStopped = impactState.isHitStopped,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Live Combat Log Ticker
            Surface(
                color = ArcadeCabinetDark,
                border = BorderStroke(1.dp, if (state.inZordPhase) ArcadeNeonGold.copy(alpha = 0.6f) else ArcadeNeonCyan.copy(alpha = 0.5f)),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = state.combatLog.firstOrNull() ?: "Select an attack to engage!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }

            // Action Command Deck
            if (state.inZordPhase) {
                ZordCommandDeck(
                    state = state,
                    onZordAttack = onZordAttack,
                    onZordAction = onZordAction,
                    onActivateZordArenaObject = onActivateZordArenaObject,
                    onTriggerModeChange = onTriggerModeChange,
                    onTriggerModeChangeForm = onTriggerModeChangeForm,
                    onSelectActiveZordAlly = onSelectActiveZordAlly,
                    onTriggerZordFusion = onTriggerZordFusion,
                    onSeparateFusedZord = onSeparateFusedZord,
                    onPerformMultiZordCombo = onPerformMultiZordCombo,
                    onPerformMultiZordComboById = onPerformMultiZordComboById,
                )
            } else {
                RangerCommandDeck(
                    state = state,
                    onRangerAttack = onRangerAttack,
                    onRangerMove = onRangerMove,
                    onWeaponAbility = onWeaponAbility,
                    onRangerUltimate = onRangerUltimate,
                    onUnleashCombo = onUnleashCombo,
                    onUnleashComboById = onUnleashComboById,
                    onCallZordStrike = onCallZordStrike,
                    onTriggerModeChange = onTriggerModeChange,
                    onTriggerModeChangeForm = onTriggerModeChangeForm,
                )
            }
        }

        // Victory / Defeat Summary Modal Overlay
        state.result?.let { summary ->
            BattleResultOverlay(
                summary = summary,
                onContinue = onExitBattle,
            )
        }
        }
        }
    }
}

@Composable
fun GaugeMeterCard(
    label: String,
    progress: Float,
    valueText: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ArcadePanelDeep,
        border = BorderStroke(1.2.dp, color.copy(alpha = 0.65f)),
        shape = ArcadePixelShapeSmall,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label.uppercase(),
                    fontFamily = PixelifySansFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = valueText,
                    fontFamily = PixelifySansFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = color,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            ArcadeSegmentedBar(
                progress = progress.coerceIn(0f, 1f),
                fillColor = color,
                segments = 12,
                height = 7.dp,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RangerCommandDeck(
    state: BattleState,
    onRangerAttack: (AttackCategory) -> Unit,
    onRangerMove: (Int) -> Unit = { idx ->
        when (idx) {
            0 -> onRangerAttack(AttackCategory.PHYSICAL)
            1 -> onRangerAttack(AttackCategory.MELEE)
            else -> onRangerAttack(AttackCategory.SPECIAL)
        }
    },
    onWeaponAbility: () -> Unit = {},
    onRangerUltimate: () -> Unit = {},
    onUnleashCombo: () -> Unit,
    onUnleashComboById: (String) -> Unit = { onUnleashCombo() },
    onCallZordStrike: () -> Unit,
    onTriggerModeChange: () -> Unit = {},
    onTriggerModeChangeForm: (String) -> Unit = { _ -> onTriggerModeChange() },
    onMoveInfoOpenChanged: (Boolean) -> Unit = {},
    onIntelMenuOpenChanged: (Boolean) -> Unit = {},
    onComboMenuOpenChanged: (Boolean) -> Unit = {},
    isMoveTrayCollapsed: Boolean = false,
    onToggleMoveTrayCollapsed: (() -> Unit)? = null,
) {
    val activeUnit = state.allies.getOrNull(state.activeAllyIndex)
    val rangerDef = activeUnit?.let { GameCatalog.getRanger(it.id) }
    val modeChangeOptions = activeUnit?.takeIf { it.modeChangeUnlocked }?.let { unit ->
        val allForRanger = com.example.model.RangerModeChangeCatalog.specsFor(unit.id)
        if (unit.unlockedModeChangeSuitIds.isNotEmpty()) {
            allForRanger.filter { spec ->
                unit.unlockedModeChangeSuitIds.any { it.equals(spec.transformedSuitFormId, ignoreCase = true) }
            }.ifEmpty { allForRanger }
        } else {
            allForRanger
        }
    }.orEmpty()
    val modeChangeSpec = activeUnit?.let { unit ->
        com.example.model.RangerModeChangeCatalog.specBySuitFormId(unit.suitFormId)
            ?: modeChangeOptions.firstOrNull()
    }
    val activeMoves = activeUnit?.moves?.ifEmpty { rangerDef?.moves.orEmpty() }
        ?: rangerDef?.moves.orEmpty()
    val canAct = state.isPlayerTurn && !state.isAnimating && state.result == null && activeUnit != null
    val currentEp = activeUnit?.ep ?: 0
    val epProgress by animateFloatAsState(
        targetValue = (currentEp / 100f).coerceIn(0f, 1f),
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "activeEpBar",
    )
    val comboProgress by animateFloatAsState(
        targetValue = (state.comboGauge / 100f).coerceIn(0f, 1f),
        animationSpec = tween(280, easing = FastOutSlowInEasing),
        label = "comboGaugeBar",
    )
    val ultimateEnergy = activeUnit?.ultimateEnergy ?: 0
    val ultimateProgress by animateFloatAsState(
        targetValue = (ultimateEnergy / 100f).coerceIn(0f, 1f),
        animationSpec = tween(280, easing = FastOutSlowInEasing),
        label = "ultimateEnergyBar",
    )

    val aliveRangerIds = remember(state.allies) {
        state.allies.filter { it.isAlive && !it.isZord }.map { it.id }
    }
    val usableCombos = remember(state.availableCombos, state.activeCombo, aliveRangerIds) {
        state.availableCombos.ifEmpty {
            TeamSynergyEngine.evaluateSquad(aliveRangerIds).unlockedCombos.ifEmpty {
                listOf(state.activeCombo)
            }
        }
    }

    var inspectedMove by remember { mutableStateOf<InspectedMoveInfo?>(null) }
    var inspectedStatus by remember { mutableStateOf<ActiveStatus?>(null) }
    var showEnemyIntelDialog by remember { mutableStateOf(false) }
    var showComboMenu by remember { mutableStateOf(false) }

    val targetEnemy = state.enemies.getOrNull(state.selectedTargetIndex)?.takeIf { it.isAlive }
        ?: state.enemies.firstOrNull { it.isAlive }
    val isIntelMenuOpen = showEnemyIntelDialog && targetEnemy != null && state.result == null

    LaunchedEffect(canAct, state.comboGauge, usableCombos.size, state.turnNumber, state.activeAllyIndex) {
        if (!canAct || state.comboGauge < 100 || usableCombos.size <= 1) {
            showComboMenu = false
        }
    }
    LaunchedEffect(inspectedMove != null) {
        onMoveInfoOpenChanged(inspectedMove != null)
    }
    LaunchedEffect(isIntelMenuOpen) {
        onIntelMenuOpenChanged(isIntelMenuOpen)
    }
    LaunchedEffect(showComboMenu) {
        onComboMenuOpenChanged(showComboMenu)
    }
    DisposableEffect(Unit) {
        onDispose {
            onMoveInfoOpenChanged(false)
            onIntelMenuOpenChanged(false)
            onComboMenuOpenChanged(false)
        }
    }
    val hasCombatLockdown = activeUnit?.statuses?.any { it.type == StatusEffectType.COMBAT_LOCKDOWN } == true
    val weaponLevel = activeUnit?.weaponLevel ?: 1
    val weaponAbility = activeUnit?.let {
        WeaponOverhaulCatalog.weaponAbilityFor(
            rangerId = it.id,
            equippedAlternateWeaponId = it.equippedAlternateWeaponId.ifBlank { null },
            suitFormId = it.suitFormId,
        )
    }
    val weaponAbilityUnlocked = WeaponOverhaulCatalog.isWeaponAbilityUnlocked(weaponLevel)
    val weaponAbilityCd = activeUnit?.weaponAbilityCooldown ?: 0
    val ultimateDef = activeUnit?.let {
        WeaponOverhaulCatalog.ultimateFor(
            rangerId = it.id,
            equippedAlternateWeaponId = it.equippedAlternateWeaponId.ifBlank { null },
            suitFormId = it.suitFormId,
        )
    }
    val ultimateUnlocked = WeaponOverhaulCatalog.isUltimateUnlocked(weaponLevel)
    val ultimateReady = canAct && ultimateUnlocked && ultimateEnergy >= 100

    val equippedEnhancements = remember(activeUnit?.id, activeUnit?.weaponLevel, activeUnit?.equippedEnhancementIds) {
        if (activeUnit == null) emptyList()
        else WeaponOverhaulCatalog.equippedEnhancementsFor(
            rangerId = activeUnit.id,
            weaponLevel = activeUnit.weaponLevel,
            equippedIds = activeUnit.equippedEnhancementIds,
        )
    }

    val pulseTransition = rememberInfiniteTransition(label = "comboReadyPulse")
    val comboScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (state.comboGauge >= 100 && canAct) 1.035f else 1f,
        animationSpec = infiniteRepeatable(tween(480), RepeatMode.Reverse),
        label = "comboReadyScale",
    )
    val ultScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (ultimateReady) 1.025f else 1f,
        animationSpec = infiniteRepeatable(tween(460), RepeatMode.Reverse),
        label = "ultimateReadyScale",
    )

    Surface(
        color = CommandDeck.copy(alpha = 0.94f),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (state.isPlayerTurn) DragonEmerald.copy(alpha = 0.65f) else RangerCrimson.copy(alpha = 0.50f),
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(3.5.dp),
        ) {
            // Integrated Active Ranger Portrait + EP Meter + Enemy Intel + Combo Gauge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (activeUnit != null) {
                    if (activeUnit.isZord) {
                        ZordPixelPortraitThumbnail(
                            zordId = activeUnit.id,
                            zordName = activeUnit.name,
                            primaryColor = activeUnit.primaryColor,
                            accentColor = if (state.isPlayerTurn) activeUnit.accentColor else BorderSteel,
                            formId = activeUnit.zordFormId,
                            size = 34.dp,
                        )
                    } else {
                        RangerPortraitThumbnail(
                            rangerId = activeUnit.id,
                            rangerName = activeUnit.name,
                            accentColor = if (state.isPlayerTurn) activeUnit.primaryColor else BorderSteel,
                            size = 34.dp,
                            suitFormId = activeUnit.suitFormId,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = activeUnit?.name ?: "Ranger",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (activeUnit != null) {
                            ArchetypeBadgeRow(
                                profile = activeUnit.archetypeProfile,
                                compact = true,
                            )
                            if (targetEnemy != null) {
                                val liveMatchup = ArchetypeMatchupEngine.evaluate(
                                    attacker = activeUnit.archetypeProfile,
                                    defender = targetEnemy.archetypeProfile,
                                )
                                ArchetypeMatchupChip(
                                    matchup = liveMatchup,
                                    compact = true,
                                )
                            }
                        }
                        Text(
                            text = "$currentEp/${activeUnit?.maxEp ?: 100} EP",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RangerYellow,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { epProgress },
                        color = RangerYellow,
                        trackColor = Color(0xFF141B2D),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (!state.isPlayerTurn) {
                                "ENEMY TURN • BRACING"
                            } else {
                                state.combatLog.firstOrNull() ?: "Ready for command"
                            },
                            fontSize = 9.5.sp,
                            color = if (!state.isPlayerTurn) RangerCrimson else TextSecondary,
                            fontWeight = if (!state.isPlayerTurn) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (targetEnemy != null) {
                            Surface(
                                onClick = { showEnemyIntelDialog = true },
                                color = CyberCyan.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .padding(start = 4.dp)
                                    .testTag("battle_enemy_intel_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Visibility,
                                        contentDescription = "Inspect enemy intel",
                                        tint = CyberCyan,
                                        modifier = Modifier.size(11.dp),
                                    )
                                    Text(
                                        text = "INTEL",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CyberCyan,
                                    )
                                }
                            }
                        }
                    }
                }

                // Universal Combo Button (strictly labeled "COMBO"; hold-to-inspect; >1 opens vertical move list)
                val primaryCombo = usableCombos.firstOrNull() ?: state.activeCombo
                if (state.comboGauge >= 100) {
                    val comboColor by animateColorAsState(
                        targetValue = primaryCombo.primaryColor,
                        label = "comboColor",
                    )
                    Surface(
                        color = if (canAct) comboColor else SteelSurface,
                        border = BorderStroke(
                            width = if (showComboMenu) 2.dp else 1.2.dp,
                            color = if (showComboMenu) MorphinGold else Color.White.copy(alpha = 0.4f),
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .graphicsLayer {
                                scaleX = comboScale
                                scaleY = comboScale
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .semantics {
                                role = Role.Button
                                if (!canAct) disabled()
                            }
                            .combinedClickable(
                                onClickLabel = "Execute Combo",
                                onLongClickLabel = "Inspect Combo",
                                onClick = {
                                    if (canAct) {
                                        if (usableCombos.size <= 1) {
                                            showComboMenu = false
                                            onUnleashComboById(primaryCombo.id)
                                        } else {
                                            showComboMenu = !showComboMenu
                                        }
                                    }
                                },
                                onLongClick = {
                                    inspectedMove = InspectedMoveInfo.RangerCombo(
                                        combo = primaryCombo,
                                        comboUseCount = state.comboUseCount,
                                        accentColor = primaryCombo.primaryColor,
                                    )
                                },
                            )
                            .testTag("unleash_combo_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            RetroAbilityIcon(
                                abilityName = primaryCombo.name,
                                size = 18.dp,
                                tintOverride = Color.White,
                            )
                            Text(
                                text = "COMBO",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                } else {
                    Surface(
                        color = SteelSurface,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .width(86.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .combinedClickable(
                                onClickLabel = "Combo Charging",
                                onLongClickLabel = "Inspect Combo",
                                onClick = {},
                                onLongClick = {
                                    inspectedMove = InspectedMoveInfo.RangerCombo(
                                        combo = primaryCombo,
                                        comboUseCount = state.comboUseCount,
                                        accentColor = primaryCombo.primaryColor,
                                    )
                                },
                            )
                            .testTag("combo_gauge_pill"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "COMBO",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CyberCyan,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "${state.comboGauge}%",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                    maxLines = 1,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { comboProgress },
                                color = MorphinGold,
                                trackColor = ObsidianVoid,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            )
                        }
                    }
                }

                if (onToggleMoveTrayCollapsed != null) {
                    Surface(
                        onClick = onToggleMoveTrayCollapsed,
                        color = if (isMoveTrayCollapsed) MorphinGold.copy(alpha = 0.22f) else SteelSurface.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, if (isMoveTrayCollapsed) MorphinGold else CyberCyan.copy(alpha = 0.72f)),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("toggle_move_tray_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isMoveTrayCollapsed) "▲" else "▼",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isMoveTrayCollapsed) MorphinGold else CyberCyan,
                            )
                        }
                    }
                }
            }

            if (showComboMenu && usableCombos.size > 1 && canAct && state.comboGauge >= 100) {
                BackHandler { showComboMenu = false }
                RangerComboSelectionPanelList(
                    combos = usableCombos,
                    onExecuteCombo = { combo ->
                        showComboMenu = false
                        onUnleashComboById(combo.id)
                    },
                    onInspectCombo = { combo ->
                        inspectedMove = InspectedMoveInfo.RangerCombo(
                            combo = combo,
                            comboUseCount = state.comboUseCount,
                            accentColor = combo.primaryColor,
                        )
                    },
                    onDismiss = { showComboMenu = false },
                )
            }

            // 3 Core Moves (2 bespoke core moves + Slot 2 Unique Grid Power) + Independent Weapon Ability
            androidx.compose.animation.AnimatedVisibility(visible = !isMoveTrayCollapsed) {
            if (activeMoves.size >= 3) {
                Column(verticalArrangement = Arrangement.spacedBy(3.5.dp)) {
                    if (modeChangeSpec != null && activeUnit != null) {
                        ModeChangeCommandBar(
                            spec = modeChangeSpec,
                            availableSpecs = modeChangeOptions.ifEmpty { listOf(modeChangeSpec) },
                            charge = activeUnit.modeChangeCharge,
                            isTransformed = activeUnit.isModeChanged,
                            canAct = canAct,
                            onTriggerModeChange = onTriggerModeChange,
                            onTriggerModeChangeForm = onTriggerModeChangeForm,
                            modifier = Modifier.testTag("mode_change_dock_section"),
                        )
                    }

                    if (state.mode == BattleMode.PVP || (state.mode == BattleMode.MISSION && state.campaignZordOptionEnabled)) {
                        val equippedZordDef = remember(state.activeZordId) {
                            GameCatalog.getZord(state.activeZordId)
                        }
                        val zordReady = state.zordGauge >= 100
                        val zordAccent = equippedZordDef?.color ?: DragonEmerald
                        Surface(
                            onClick = { if (canAct && zordReady) onCallZordStrike() },
                            enabled = canAct && zordReady,
                            color = if (zordReady) zordAccent.copy(alpha = 0.24f) else SteelSurface,
                            border = BorderStroke(
                                width = if (zordReady) 1.5.dp else 1.dp,
                                color = if (zordReady) MorphinGold else BorderSteel,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("zord_support_strike_button"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = "Equipped Zord Strike",
                                        tint = if (zordReady) MorphinGold else CyberCyan,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "EQUIPPED ZORD: ${(equippedZordDef?.name ?: "Megazord").uppercase()}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (zordReady) MorphinGold else TextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = if (zordReady) {
                                                "TAP TO UNLEASH ${(equippedZordDef?.beamCannon?.name ?: "ZORD STRIKE").uppercase()}!"
                                            } else {
                                                "Charging Zord Support (${state.zordGauge}% / 100%)"
                                            },
                                            fontSize = 8.5.sp,
                                            color = if (zordReady) DragonEmerald else TextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Surface(
                                    color = if (zordReady) MorphinGold else ObsidianVoid,
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = if (zordReady) "LAUNCH ZORD" else "${state.zordGauge}%",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (zordReady) ObsidianVoid else CyberCyan,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Row 1: Core Move 1 & Core Move 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        listOf(0, 1).forEach { slotIdx ->
                            val move = activeMoves[slotIdx]
                            val unlockedStars = activeUnit?.unlockedStars ?: 1
                            val isUnlocked = unlockedStars >= move.unlockStars
                            val moveRank = activeUnit?.moveRanks?.get(slotIdx) ?: 1
                            val canAfford = currentEp >= move.epCost
                            val enhancedForSlot = equippedEnhancements.any { it.targetMoveSlot == slotIdx }
                            val moveAccent = when {
                                move.isSupport && move.supportKind == SupportKind.ALLY_BUFF -> DragonEmerald
                                move.isSupport -> ShadowViolet
                                move.style == MoveStyle.MELEE -> MorphinGold
                                else -> CyberCyan
                            }
                            val costLabel = when {
                                !isUnlocked -> "LOCK ${move.unlockStars}★"
                                move.epCost > 0 -> "${move.epCost} EP"
                                else -> "+${move.epGain} EP"
                            }
                            val testTagName = if (slotIdx == 0) "attack_physical_button" else "attack_melee_button"
                            TacticalMoveActionButton(
                                move = move,
                                moveRank = moveRank,
                                costBadge = costLabel,
                                tacticalHint = buildString {
                                    if (enhancedForSlot) append("★ ")
                                    append(rangerMoveTacticalHint(move, isUnlocked))
                                },
                                enabled = canAct && isUnlocked && canAfford,
                                accentColor = moveAccent,
                                onClick = { onRangerMove(slotIdx) },
                                onInspect = {
                                    inspectedMove = InspectedMoveInfo.RangerMove(
                                        move = move,
                                        moveRank = moveRank,
                                        unlockedStars = unlockedStars,
                                        teamBadge = activeUnit?.season?.badgeCode,
                                        teamSynergyLive = enhancedForSlot,
                                        accentColor = moveAccent,
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag(testTagName),
                            )
                        }
                    }

                    // Row 2: Slot 2 Unique Grid Power Attack + Independent Weapon Ability (Lv.5+)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        val gridMove = activeMoves[2]
                        val unlockedStars = activeUnit?.unlockedStars ?: 1
                        val gridUnlocked = unlockedStars >= gridMove.unlockStars
                        val gridRank = activeUnit?.moveRanks?.get(2) ?: 1
                        val canAffordGrid = currentEp >= gridMove.epCost
                        val gridEnhanced = equippedEnhancements.any { it.targetMoveSlot == 2 }
                        val gridCostLabel = when {
                            hasCombatLockdown -> "LOCKED"
                            !gridUnlocked -> "LOCK ${gridMove.unlockStars}★"
                            gridMove.epCost > 0 -> "${gridMove.epCost} EP"
                            else -> "+${gridMove.epGain} EP"
                        }
                        val gridAccent = activeUnit?.primaryColor ?: RangerCrimson
                        TacticalMoveActionButton(
                            move = gridMove,
                            moveRank = gridRank,
                            costBadge = gridCostLabel,
                            tacticalHint = if (hasCombatLockdown) {
                                "LOCKDOWN"
                            } else {
                                buildString {
                                    append(if (gridEnhanced) "★ GRID • " else "GRID • ")
                                    append(rangerMoveTacticalHint(gridMove, gridUnlocked))
                                }
                            },
                            enabled = canAct && gridUnlocked && canAffordGrid && !hasCombatLockdown,
                            accentColor = gridAccent,
                            onClick = { onRangerMove(2) },
                            onInspect = {
                                inspectedMove = InspectedMoveInfo.RangerMove(
                                    move = gridMove,
                                    moveRank = gridRank,
                                    unlockedStars = unlockedStars,
                                    teamBadge = activeUnit?.season?.badgeCode,
                                    teamSynergyLive = gridEnhanced,
                                    accentColor = gridAccent,
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("attack_special_button"),
                        )

                        // Independent Signature Weapon Ability Button
                        val weaponCanCast = canAct && weaponAbilityUnlocked && weaponAbilityCd == 0 && !hasCombatLockdown
                        val weaponStatusBadge = when {
                            !weaponAbilityUnlocked -> "LV.5"
                            hasCombatLockdown -> "LOCKED"
                            weaponAbilityCd > 0 -> "CD ${weaponAbilityCd}T"
                            else -> "READY"
                        }
                        val weaponHint = when {
                            weaponAbility == null -> "WEAPON"
                            !weaponAbilityUnlocked -> "UNLOCK WEAPON LV.5"
                            else -> "${weaponAbility.tierLabel(weaponLevel)} • ${weaponAbility.range.shortLabel}"
                        }
                        WeaponAbilityActionButton(
                            abilityName = weaponAbility?.name ?: "Weapon Art",
                            tierAndHint = weaponHint,
                            statusBadge = weaponStatusBadge,
                            enabled = weaponCanCast,
                            locked = !weaponAbilityUnlocked || hasCombatLockdown,
                            accentColor = MorphinGold,
                            onClick = onWeaponAbility,
                            onInspect = {
                                if (weaponAbility != null) {
                                    inspectedMove = InspectedMoveInfo.WeaponAbility(
                                        ability = weaponAbility,
                                        weaponLevel = weaponLevel,
                                        cooldownRemaining = weaponAbilityCd,
                                        accentColor = MorphinGold,
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("weapon_ability_button"),
                        )
                    }

                    // Row 3: Compact Lv.50 Ranger Ultimate Energy Gauge & Launch Bar
                    if (ultimateDef != null) {
                        UltimateCommandBar(
                            ultimate = ultimateDef,
                            weaponLevel = weaponLevel,
                            energy = ultimateEnergy,
                            progress = ultimateProgress,
                            unlocked = ultimateUnlocked,
                            ready = ultimateReady,
                            accentColor = ultimateDef.role.accent,
                            pulseScale = ultScale,
                            onLaunch = onRangerUltimate,
                            onInspect = {
                                inspectedMove = InspectedMoveInfo.RangerUltimate(
                                    ultimate = ultimateDef,
                                    weaponLevel = weaponLevel,
                                    energy = ultimateEnergy,
                                    accentColor = ultimateDef.role.accent,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ranger_ultimate_button"),
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SkillActionButton(
                        title = rangerDef?.physical?.name ?: "Physical Strike",
                        costBadge = "+${rangerDef?.physical?.epGain ?: 18} EP",
                        tacticalHint = rangerSkillTacticalHint(rangerDef?.physical),
                        enabled = canAct,
                        accentColor = DragonEmerald,
                        onClick = { onRangerAttack(AttackCategory.PHYSICAL) },
                        onInspect = {
                            inspectedMove = InspectedMoveInfo.LegacySkill(
                                skill = rangerDef?.physical,
                                fallbackTitle = rangerDef?.physical?.name ?: "Physical Strike",
                                accentColor = DragonEmerald,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attack_physical_button"),
                    )
                    SkillActionButton(
                        title = rangerDef?.melee?.name ?: "Melee Arts",
                        costBadge = "${rangerDef?.melee?.epCost ?: 20} EP",
                        tacticalHint = rangerSkillTacticalHint(rangerDef?.melee),
                        enabled = canAct && currentEp >= (rangerDef?.melee?.epCost ?: 20),
                        accentColor = MorphinGold,
                        onClick = { onRangerAttack(AttackCategory.MELEE) },
                        onInspect = {
                            inspectedMove = InspectedMoveInfo.LegacySkill(
                                skill = rangerDef?.melee,
                                fallbackTitle = rangerDef?.melee?.name ?: "Melee Arts",
                                accentColor = MorphinGold,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attack_melee_button"),
                    )
                    SkillActionButton(
                        title = rangerDef?.special?.name ?: "Special Finisher",
                        costBadge = "${rangerDef?.special?.epCost ?: 40} EP",
                        tacticalHint = rangerSkillTacticalHint(rangerDef?.special),
                        enabled = canAct && currentEp >= (rangerDef?.special?.epCost ?: 40),
                        accentColor = RangerCrimson,
                        onClick = { onRangerAttack(AttackCategory.SPECIAL) },
                        onInspect = {
                            inspectedMove = InspectedMoveInfo.LegacySkill(
                                skill = rangerDef?.special,
                                fallbackTitle = rangerDef?.special?.name ?: "Special Finisher",
                                accentColor = RangerCrimson,
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attack_special_button"),
                    )
                }
            }
            }
        }
    }

    inspectedMove?.let { moveInfo ->
        CombatMoveInspectDialog(
            info = moveInfo,
            onDismiss = { inspectedMove = null },
        )
    }

    inspectedStatus?.let { activeStatus ->
        StatusInspectorDialog(
            status = activeStatus,
            onDismiss = { inspectedStatus = null },
        )
    }

    if (showEnemyIntelDialog && targetEnemy != null) {
        EnemyTacticalIntelDialog(
            enemy = targetEnemy,
            difficulty = state.storyDifficulty,
            knownCodexDiscoveries = state.knownCodexDiscoveries,
            onDismiss = { showEnemyIntelDialog = false },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ZordCommandDeck(
    state: BattleState,
    onZordAttack: (ZordAttackType) -> Unit = {},
    onZordAction: (String) -> Unit = { actionKey ->
        when (actionKey.lowercase()) {
            "signature", "special", "beam" -> onZordAttack(ZordAttackType.BEAM_CANNON)
            "finisher" -> onZordAttack(ZordAttackType.MEGAZORD_FINISHER)
            else -> onZordAttack(ZordAttackType.PHYSICAL_STRIKE)
        }
    },
    onActivateZordArenaObject: () -> Unit = {},
    onTriggerModeChange: () -> Unit = {},
    onTriggerModeChangeForm: (String) -> Unit = { _ -> onTriggerModeChange() },
    onMoveInfoOpenChanged: (Boolean) -> Unit = {},
    onComboMenuOpenChanged: (Boolean) -> Unit = {},
    onSelectActiveZordAlly: (Int) -> Unit = {},
    onTriggerZordFusion: () -> Unit = {},
    onSeparateFusedZord: () -> Unit = {},
    onPerformMultiZordCombo: () -> Unit = {},
    onPerformMultiZordComboById: (String) -> Unit = { onPerformMultiZordCombo() },
    onDeployCarrierZord: () -> Unit = {},
    onRetreatCarrierDeployedZord: () -> Unit = {},
    onPerformCarrierAssistedUltimate: () -> Unit = {},
    isMoveTrayCollapsed: Boolean = false,
    onToggleMoveTrayCollapsed: (() -> Unit)? = null,
) {
    val activeZord = state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }
        ?: state.allies.firstOrNull { it.isAlive }
        ?: state.allies.firstOrNull()
    val zordDef = activeZord?.let { GameCatalog.getZord(it.id) }
    val comboDef = activeZord?.let { ZordCombinationCatalog.getCombination(it.id) }
    val profile = remember(activeZord?.id, activeZord?.zordFormId) {
        ZordCombatReworkCatalog.profileFor(activeZord?.id ?: "zord_dino_megazord", activeZord?.zordFormId)
    }
    val zordAccentColor = zordDef?.color ?: comboDef?.primaryColor ?: MorphinGold
    val charge = activeZord?.ep ?: 0
    val maxCharge = (activeZord?.maxEp ?: profile.maxEnergy).coerceAtLeast(1)
    val canAct = state.isPlayerTurn && !state.isAnimating && state.result == null
    val availableClassifications = activeZord?.allowedClassifications?.takeIf { it.isNotEmpty() }
        ?: profile.availableClassifications
    val moves = activeZord?.zordMoves?.takeIf { it.isNotEmpty() } ?: profile.moves
    val isMegazordDeck = profile.isMegazord && moves.size >= 4
    val targetBoss = state.enemies.getOrNull(state.selectedTargetIndex)?.takeIf { it.isAlive }
        ?: state.enemies.firstOrNull { it.isAlive }

    val reactorProgress by animateFloatAsState(
        targetValue = (charge / maxCharge.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "zordReactorBar",
    )

    val aliveZordIds = remember(state.allies) {
        state.allies.filter { it.isAlive }.map { it.id }
    }
    val usableZordCombos = remember(state.availableZordCombos, state.multiZordComboDef, aliveZordIds, state.fusedCombinationId) {
        state.availableZordCombos.ifEmpty {
            ZordTeamBonusEngine.availableCombosForTeam(aliveZordIds, state.fusedCombinationId)
                .ifEmpty { listOfNotNull(state.multiZordComboDef) }
        }
    }
    val canCombo = canAct &&
        usableZordCombos.isNotEmpty() &&
        (state.allies.count { it.isAlive } >= 2 || state.fusedCombinationId != null) &&
        charge >= 25

    var inspectedMove by remember { mutableStateOf<InspectedMoveInfo?>(null) }
    var inspectedStatus by remember { mutableStateOf<ActiveStatus?>(null) }
    var showComponentDialog by remember { mutableStateOf(false) }
    var showZordComboMenu by remember { mutableStateOf(false) }

    LaunchedEffect(canCombo, usableZordCombos.size, state.turnNumber, state.activeAllyIndex) {
        if (!canCombo || usableZordCombos.size <= 1) {
            showZordComboMenu = false
        }
    }
    LaunchedEffect(inspectedMove != null) {
        onMoveInfoOpenChanged(inspectedMove != null)
    }
    LaunchedEffect(showZordComboMenu) {
        onComboMenuOpenChanged(showZordComboMenu)
    }
    DisposableEffect(Unit) {
        onDispose {
            onMoveInfoOpenChanged(false)
            onComboMenuOpenChanged(false)
        }
    }

    Surface(
        color = CommandDeck.copy(alpha = 0.94f),
        border = BorderStroke(
            width = 1.4.dp,
            color = if (state.isPlayerTurn) MorphinGold.copy(alpha = 0.85f) else RangerCrimson.copy(alpha = 0.55f),
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zord_cockpit_hud"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // 1. Mechanical Cockpit Frame Header + Separate Energy Bar + Last Clash Resolution
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    color = zordAccentColor.copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, MorphinGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Mechanical Cockpit HUD",
                            tint = MorphinGold,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = activeZord?.name ?: "Zord Cockpit",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        val clash = state.lastZordClash
                        if (clash != null) {
                            Surface(
                                color = ObsidianVoid,
                                border = BorderStroke(1.dp, clash.outcome.accentColor),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.testTag("zord_cockpit_last_clash"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    ZordMoveClassBadge(classification = clash.playerClassification, compact = true)
                                    Text(
                                        text = clash.outcome.shortBadge,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = clash.outcome.accentColor,
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = ObsidianVoid,
                                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = if (isMegazordDeck) "MEGAZORD • ${moves.size} MOVES" else "ZORD • ${moves.size} MOVES",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CyberCyan,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CombatMetricIcon(
                            kind = CombatMetricKind.EP,
                            tint = MorphinGold,
                            size = 13.dp,
                        )
                        LinearProgressIndicator(
                            progress = { reactorProgress },
                            color = MorphinGold,
                            trackColor = ObsidianVoid,
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                        )
                        Text(
                            text = "EN $charge/$maxCharge",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val staggerText = if (targetBoss != null) {
                            if (targetBoss.isStaggered) {
                                "BOSS STAGGERED!"
                            } else {
                                "STAGGER ${targetBoss.staggerMeter}/${targetBoss.maxStagger}"
                            }
                        } else {
                            if (availableClassifications.size >= 3) "ALL 3 CLASSES READY" else "${availableClassifications.size}/3 CLASSES READY"
                        }
                        Text(
                            text = staggerText,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (targetBoss?.isStaggered == true) DragonEmerald else CyberCyan,
                        )
                        Text(
                            text = if (!state.isPlayerTurn) "KAIJU ACTING..." else "HOLD MOVE = INFO",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!state.isPlayerTurn) RangerCrimson else TextSecondary,
                        )
                    }
                }
                if (onToggleMoveTrayCollapsed != null) {
                    Surface(
                        onClick = onToggleMoveTrayCollapsed,
                        color = if (isMoveTrayCollapsed) MorphinGold.copy(alpha = 0.22f) else SteelSurface.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, if (isMoveTrayCollapsed) MorphinGold else CyberCyan.copy(alpha = 0.72f)),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("toggle_move_tray_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isMoveTrayCollapsed) "▲" else "▼",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isMoveTrayCollapsed) MorphinGold else CyberCyan,
                            )
                        }
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(visible = !isMoveTrayCollapsed) {
            val isMultiZordLayout = state.isMultiZordBattle || state.allies.size > 1 || state.fusedCombinationId != null
            Column(verticalArrangement = Arrangement.spacedBy(if (isMultiZordLayout) 4.dp else 6.dp)) {

            // 2. Move Classification Legend Strip (Quick > Heavy > Guard > Quick; no separate RPS stance buttons)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                ZordMoveClassification.entries.forEach { cls ->
                    val available = cls in availableClassifications
                    ZordMoveClassBadge(
                        classification = cls,
                        compact = true,
                        enabled = available,
                    )
                }
                Text(
                    text = "QCK>HVY>GRD • Move determines clash",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // 3. Battle-Only Component Condition Strip (100% Ephemeral, Zero Persistent Repairs, tap to inspect)
            val comps = activeZord?.battleComponents.orEmpty()
            if (comps.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showComponentDialog = true }
                        .horizontalScroll(rememberScrollState())
                        .testTag("zord_component_status_strip"),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    comps.forEach { comp ->
                        val shortName = comp.name.split(" ").lastOrNull()?.take(9) ?: comp.name
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, comp.condition.accentColor.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                CombatMetricIcon(
                                    kind = CombatMetricKind.COMPONENT_INTEGRITY,
                                    tint = comp.condition.accentColor,
                                    size = 11.dp,
                                )
                                Text(
                                    text = "$shortName ${comp.integrity}%",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = comp.condition.accentColor,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // 4. Difficulty-Gated Arena Hazard Banner (NEVER present on StoryDifficulty.NORMAL)
            state.activeArenaHazard?.let { hazard ->
                Surface(
                    color = hazard.accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, hazard.accentColor),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("zord_hazard_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "HAZARD: ${hazard.name.uppercase()}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = hazard.accentColor,
                            )
                            Text(
                                text = hazard.counterplayTip,
                                fontSize = 8.5.sp,
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (hazard.hasInteractiveObject) {
                            Surface(
                                onClick = onActivateZordArenaObject,
                                enabled = canAct && !state.hazardInteractiveUsedThisTurn,
                                color = if (!state.hazardInteractiveUsedThisTurn) hazard.accentColor else SteelSurface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("zord_arena_object_button"),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = if (state.hazardInteractiveUsedThisTurn) "ACTIVE" else hazard.interactiveObjectLabel,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (!state.hazardInteractiveUsedThisTurn) ObsidianVoid else TextMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4b. Zord Mode Change Bar (Eligible Multi-Form Zords only: 0..100 charge, free-turn transform)
            val zordModeChangeSpec = activeZord?.let { com.example.model.ZordModeChangeCatalog.specFor(it.id) }
            val carrierDeployedLock = activeZord?.isCarrierZord == true && activeZord.carrierDeployedChildUnitId != null
            if (activeZord != null && zordModeChangeSpec != null && !carrierDeployedLock) {
                ZordModeChangeCommandBar(
                    spec = zordModeChangeSpec,
                    currentFormId = activeZord.zordFormId,
                    charge = activeZord.modeChangeCharge,
                    canAct = canAct,
                    onTriggerModeChange = onTriggerModeChange,
                    onTriggerModeChangeForm = onTriggerModeChangeForm,
                )
            }

            // 4b-ii. Max Carrier Tactical Bar (Deployment Meter, Deploy Approved Zord, Recall, & Carrier-Assisted Ultimate)
            val carrierSpec = activeZord?.let {
                when {
                    it.isCarrierZord -> com.example.model.CarrierZordCatalog.specFor(it.id)
                    it.deployedFromCarrierId != null -> com.example.model.CarrierZordCatalog.specFor(it.deployedFromCarrierId)
                    else -> null
                }
            }
            val carrierUltCtx = activeZord?.let { CarrierBattleEngine.activeCarrierUltContext(state.allies, it) }
            val showCarrierBar = activeZord != null && carrierSpec != null && (
                activeZord.carrierFormationBonusApplied ||
                    activeZord.deployedFromCarrierId != null ||
                    carrierUltCtx != null
                )
            if (showCarrierBar && activeZord != null && carrierSpec != null) {
                val canDeploy = canAct && CarrierBattleEngine.canDeployFromCarrier(activeZord)
                val canRetreat = canAct && CarrierBattleEngine.canRetreatDeployedZord(state.allies, activeZord)
                val canCarrierUlt = canAct && CarrierBattleEngine.canExecuteCarrierAssistedUltimate(state.allies, activeZord)
                val meterProgress = (activeZord.carrierDeploymentMeter / carrierSpec.maxCarrierMeter.toFloat()).coerceIn(0f, 1f)
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.88f),
                    border = BorderStroke(1.2.dp, carrierSpec.accentColor.copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("carrier_zord_battle_hud"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = activeZord.carrierFormationBonusTitle.ifBlank { "${carrierSpec.displayName} Max Carrier" }.uppercase(),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (activeZord.isCarrierZord && activeZord.carrierHasCompleteFormation && activeZord.carrierDeployedChildUnitId == null) {
                                Text(
                                    text = "DEPLOY ${activeZord.carrierDeploymentMeter}%",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (canDeploy) DragonEmerald else CyberCyan,
                                )
                            } else if (carrierUltCtx != null) {
                                Text(
                                    text = "CARRIER + DEPLOYED ACTIVE",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DragonEmerald,
                                )
                            }
                        }

                        if (activeZord.isCarrierZord && activeZord.carrierHasCompleteFormation && activeZord.carrierDeployedChildUnitId == null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                LinearProgressIndicator(
                                    progress = { meterProgress },
                                    color = if (canDeploy) DragonEmerald else carrierSpec.accentColor,
                                    trackColor = SteelSurface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                )
                                Surface(
                                    onClick = onDeployCarrierZord,
                                    enabled = canDeploy,
                                    color = if (canDeploy) MorphinGold else SteelSurface.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("carrier_deploy_button"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = "DEPLOY ${carrierSpec.deployableDisplayName.uppercase()}",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (canDeploy) ObsidianVoid else TextMuted,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        if (carrierUltCtx != null || canRetreat) {
                            val ultDef = carrierSpec.carrierAssistedUltimate
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (carrierUltCtx != null) {
                                    Surface(
                                        onClick = onPerformCarrierAssistedUltimate,
                                        enabled = canCarrierUlt,
                                        color = if (canCarrierUlt) ultDef.primaryColor else SteelSurface.copy(alpha = 0.7f),
                                        border = BorderStroke(1.dp, if (canCarrierUlt) MorphinGold else TextMuted.copy(alpha = 0.4f)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("carrier_assisted_ultimate_button"),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalArrangement = Arrangement.Center,
                                        ) {
                                            Text(
                                                text = "CARRIER ULT: ${ultDef.name}",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Black,
                                                color = if (canCarrierUlt) ObsidianVoid else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${ultDef.energyCost} EN • AoE Assisted Finisher",
                                                fontSize = 7.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (canCarrierUlt) ObsidianVoid.copy(alpha = 0.85f) else MorphinGold,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                                if (canRetreat) {
                                    Surface(
                                        onClick = onRetreatCarrierDeployedZord,
                                        enabled = canRetreat,
                                        color = CommandDeck,
                                        border = BorderStroke(1.dp, CyberCyan),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("carrier_retreat_button"),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        ) {
                                            Text(
                                                text = "RECALL",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = CyberCyan,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4c. Compact Multi-Zord Squadron Selector & Unified Combo / Fusion Bar (<= 3 Units)
            if (isMultiZordLayout) {
                val availableFusion = remember(state.allies, state.fusedCombinationId) {
                    if (state.fusedCombinationId != null) null
                    else com.example.model.ZordFusionCatalog.findAvailableFusion(state.allies)
                }
                val hasIneligible5Comp = remember(state.allies) {
                    state.allies.any { !com.example.model.ZordFusionCatalog.isEligibleForFusion(it.id) }
                }
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.62f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("multi_zord_combat_hud"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        // Row 1: Compact equal-width Zord unit selector pills (constant 48.dp height for 2 or 3 Zords)
                        if (state.allies.size > 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                state.allies.forEachIndexed { idx, zUnit ->
                                    val isCurrentActive = idx == state.activeAllyIndex
                                    val hpFraction = (zUnit.hp.toFloat() / zUnit.maxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                                    val hpPct = (hpFraction * 100f).toInt()
                                    Surface(
                                        onClick = { onSelectActiveZordAlly(idx) },
                                        enabled = canAct && zUnit.isAlive,
                                        color = when {
                                            !zUnit.isAlive -> SteelSurface.copy(alpha = 0.32f)
                                            isCurrentActive -> MorphinGold.copy(alpha = 0.22f)
                                            else -> CommandDeck.copy(alpha = 0.92f)
                                        },
                                        border = BorderStroke(
                                            width = if (isCurrentActive) 1.5.dp else 1.dp,
                                            color = when {
                                                !zUnit.isAlive -> DangerRed.copy(alpha = 0.45f)
                                                isCurrentActive -> MorphinGold
                                                else -> CyberCyan.copy(alpha = 0.50f)
                                            },
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("multi_zord_ally_chip_$idx"),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                            verticalArrangement = Arrangement.Center,
                                        ) {
                                            Text(
                                                text = zUnit.name,
                                                fontSize = 8.sp,
                                                lineHeight = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isCurrentActive) MorphinGold else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            LinearProgressIndicator(
                                                progress = { if (zUnit.isAlive) hpFraction else 0f },
                                                color = when {
                                                    !zUnit.isAlive -> DangerRed
                                                    hpFraction <= 0.30f -> DangerRed
                                                    isCurrentActive -> MorphinGold
                                                    else -> DragonEmerald
                                                },
                                                trackColor = SteelSurface,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(3.dp)
                                                    .clip(RoundedCornerShape(2.dp)),
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (zUnit.isAlive) "$hpPct% • EN ${zUnit.ep}" else "OFFLINE",
                                                fontSize = 7.sp,
                                                lineHeight = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (zUnit.isAlive) CyberCyan else DangerRed,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Row 2: Single Unified Tactical Bar (Fusion Meter left + proportionate COMBO & FUSE/SEPARATE controls right)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (state.fusedCombinationId != null) {
                                            "FUSED (${state.fusedComponentZords.size})"
                                        } else {
                                            "FUSION ${state.zordFusionMeter}%"
                                        },
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (state.zordFusionMeter >= 100 || state.fusedCombinationId != null) MorphinGold else CyberCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (hasIneligible5Comp && state.fusedCombinationId == null) {
                                        Text(
                                            text = "PAIRS ONLY",
                                            fontSize = 6.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextSecondary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = {
                                        if (state.fusedCombinationId != null) 1f
                                        else (state.zordFusionMeter / 100f).coerceIn(0f, 1f)
                                    },
                                    color = if (state.zordFusionMeter >= 100 || state.fusedCombinationId != null) MorphinGold else CyberCyan,
                                    trackColor = SteelSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .testTag("zord_fusion_meter_bar"),
                                )
                            }

                            if (usableZordCombos.isNotEmpty()) {
                                val primaryZordCombo = usableZordCombos.first()
                                Surface(
                                    color = if (canCombo) MorphinGold else SteelSurface,
                                    border = BorderStroke(
                                        width = if (showZordComboMenu) 2.dp else 1.dp,
                                        color = if (canCombo) MorphinGold else BorderSteel,
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .semantics {
                                            role = Role.Button
                                            if (!canCombo) disabled()
                                        }
                                        .combinedClickable(
                                            onClickLabel = "Execute Zord Combo",
                                            onLongClickLabel = "Inspect Zord Combo",
                                            onClick = {
                                                if (canCombo) {
                                                    if (usableZordCombos.size <= 1) {
                                                        showZordComboMenu = false
                                                        onPerformMultiZordComboById(primaryZordCombo.id)
                                                    } else {
                                                        showZordComboMenu = !showZordComboMenu
                                                    }
                                                }
                                            },
                                            onLongClick = {
                                                inspectedMove = InspectedMoveInfo.MultiZordCombo(
                                                    combo = primaryZordCombo,
                                                    accentColor = primaryZordCombo.primaryColor,
                                                )
                                            },
                                        )
                                        .testTag("multi_zord_combo_button"),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = "COMBO",
                                            fontSize = 9.sp,
                                            lineHeight = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (canCombo) ObsidianVoid else TextMuted,
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = if (usableZordCombos.size > 1) "25 EN • ${usableZordCombos.size}" else "25 EN",
                                            fontSize = 7.sp,
                                            lineHeight = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (canCombo) ObsidianVoid.copy(alpha = 0.85f) else TextSecondary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }

                            if (state.fusedCombinationId != null) {
                                Surface(
                                    onClick = onSeparateFusedZord,
                                    enabled = canAct,
                                    color = if (canAct) RangerCrimson else SteelSurface,
                                    border = BorderStroke(1.dp, RangerCrimson),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("zord_fusion_separate_button"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = "SEPARATE",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextPrimary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            } else if (availableFusion != null) {
                                val canFuse = canAct && state.zordFusionMeter >= com.example.model.ZordFusionCatalog.MAX_FUSION_METER
                                Surface(
                                    onClick = onTriggerZordFusion,
                                    enabled = canFuse,
                                    color = if (canFuse) DragonEmerald else SteelSurface,
                                    border = BorderStroke(1.dp, if (canFuse) DragonEmerald else BorderSteel),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("zord_fusion_combine_button"),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = "FUSE",
                                            fontSize = 9.sp,
                                            lineHeight = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (canFuse) ObsidianVoid else TextMuted,
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = if (canFuse) "READY" else "${state.zordFusionMeter}%",
                                            fontSize = 7.sp,
                                            lineHeight = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (canFuse) ObsidianVoid.copy(alpha = 0.85f) else TextSecondary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        if (usableZordCombos.isNotEmpty() && showZordComboMenu && usableZordCombos.size > 1 && canCombo) {
                            BackHandler { showZordComboMenu = false }
                            ZordComboSelectionPanelList(
                                combos = usableZordCombos,
                                onExecuteCombo = { combo ->
                                    showZordComboMenu = false
                                    onPerformMultiZordComboById(combo.id)
                                },
                                onInspectCombo = { combo ->
                                    inspectedMove = InspectedMoveInfo.MultiZordCombo(
                                        combo = combo,
                                        accentColor = combo.primaryColor,
                                    )
                                },
                                onDismiss = { showZordComboMenu = false },
                            )
                        }
                    }
                }
            }

            // 5. Offensive / Command Action Deck:
            //    - Individual Zords: Strictly 3 classified moves (primary, secondary, signature)
            //    - Combined Megazords & Rank-100 Combos: Strictly 4 classified moves (physical, special, defense, finisher)
            if (!isMegazordDeck) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    moves.take(3).forEachIndexed { idx, move ->
                        val testTagName = when (move.actionKey.lowercase()) {
                            "primary" -> "zord_primary_button"
                            "secondary" -> "zord_secondary_button"
                            "signature" -> "zord_signature_button"
                            else -> "zord_move_$idx"
                        }
                        val roleAccent = move.role.accentColor
                        ZordMoveActionCard(
                            move = move,
                            enabled = canAct && charge >= move.energyCost,
                            accentColor = roleAccent,
                            onClick = { onZordAction(move.actionKey) },
                            onInspect = {
                                inspectedMove = buildReworkedZordInspectInfo(
                                    move = move,
                                    maxCharge = maxCharge,
                                    isMegazord = false,
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag(testTagName),
                        )
                    }
                }
            } else {
                val topRow = moves.take(2)
                val bottomRow = moves.drop(2).take(2)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        topRow.forEach { move ->
                            val tag = when (move.actionKey.lowercase()) {
                                "physical" -> "zord_physical_button"
                                "special" -> "zord_beam_button"
                                else -> "zord_move_${move.actionKey.lowercase()}"
                            }
                            ZordMoveActionCard(
                                move = move,
                                enabled = canAct && charge >= move.energyCost,
                                accentColor = move.megazordCategory?.accentColor ?: move.role.accentColor,
                                onClick = { onZordAction(move.actionKey) },
                                onInspect = {
                                    inspectedMove = buildReworkedZordInspectInfo(
                                        move = move,
                                        maxCharge = maxCharge,
                                        isMegazord = true,
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag(tag),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        bottomRow.forEach { move ->
                            val tag = when (move.actionKey.lowercase()) {
                                "defense" -> "zord_defense_button"
                                "finisher" -> "zord_finisher_button"
                                else -> "zord_move_${move.actionKey.lowercase()}"
                            }
                            ZordMoveActionCard(
                                move = move,
                                enabled = canAct && charge >= move.energyCost,
                                accentColor = move.megazordCategory?.accentColor ?: move.role.accentColor,
                                onClick = { onZordAction(move.actionKey) },
                                onInspect = {
                                    inspectedMove = buildReworkedZordInspectInfo(
                                        move = move,
                                        maxCharge = maxCharge,
                                        isMegazord = true,
                                    )
                                },
                                modifier = Modifier
                                .weight(1f)
                                .testTag(tag),
                            )
                        }
                    }
                }
            }
            }
        }
    }
    }

    inspectedMove?.let { moveInfo ->
        CombatMoveInspectDialog(
            info = moveInfo,
            onDismiss = { inspectedMove = null },
        )
    }

    inspectedStatus?.let { st ->
        StatusInspectorDialog(
            status = st,
            onDismiss = { inspectedStatus = null },
        )
    }

    if (showComponentDialog && activeZord != null) {
        ComponentImpairmentDialog(
            zordName = activeZord.name,
            components = activeZord.battleComponents,
            onDismiss = { showComponentDialog = false },
        )
    }
}

private fun buildReworkedZordInspectInfo(
    move: ZordCombatMoveDef,
    maxCharge: Int,
    isMegazord: Boolean,
): InspectedMoveInfo.ReworkedZordMove {
    val prefix = if (isMegazord) "MEGAZORD" else "ZORD"
    val costText = if (move.energyCost > 0) {
        "Costs ${move.energyCost} / $maxCharge EN" + if (move.baseEnergyGain > 0) " (+${move.baseEnergyGain} on Advantage)" else ""
    } else {
        "0 EN (Generates +${move.baseEnergyGain} + Clash Bonus EN)"
    }
    val powerText = if (move.shieldPercent > 0f) {
        "+${(move.shieldPercent * 100).toInt()}% Max HP Shield + ${move.multiplier}x Counter"
    } else {
        "${move.multiplier}x Zord ${move.damageCategory.displayName}"
    }
    val effects = buildList {
        if (move.breaksGuard) add("Breaks Guard")
        if (move.inflictsBurn) add("Inflicts Burn")
        if (move.stabilizesComponent) add("Stabilizes Weakest Component +24%")
        if (move.armorPiercePct > 0f) add("${(move.armorPiercePct * 100).toInt()}% Armor Pierce")
        if (isEmpty()) add("${move.role.label} Strike")
    }.joinToString(" • ")

    return InspectedMoveInfo.ReworkedZordMove(
        title = move.name,
        subtitle = "$prefix ${move.role.label.uppercase()} • ${move.classification.label.uppercase()}",
        costText = costText,
        powerText = powerText,
        effectSummary = effects,
        description = move.description,
        accentColor = move.classification.accentColor,
        classification = move.classification,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ZordMoveActionCard(
    move: ZordCombatMoveDef,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val costBadge = if (move.energyCost > 0) "${move.energyCost} EN" else "+${move.baseEnergyGain} EN"
    val hintText = when {
        move.shieldPercent > 0f -> "SHIELD+FIX"
        move.role == ZordMoveSlotRole.FINISHER -> "FINISHER ${move.multiplier}x"
        else -> "${move.role.label.uppercase()} • ${move.multiplier}x"
    }

    Surface(
        color = if (enabled) SteelElevated else SteelSurface.copy(alpha = 0.38f),
        contentColor = if (enabled) TextPrimary else TextSecondary.copy(alpha = 0.42f),
        border = BorderStroke(
            width = if (enabled) 1.5.dp else 1.dp,
            color = if (enabled) move.classification.accentColor else BorderSteel.copy(alpha = 0.35f),
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(10.dp))
            .semantics {
                role = Role.Button
                if (!enabled) disabled()
            }
            .combinedClickable(
                onClickLabel = "${move.name} (${move.classification.label})",
                onLongClickLabel = "Inspect ${move.name}",
                onClick = { if (enabled) onClick() },
                onLongClick = onInspect,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RetroAbilityIconBadge(
                abilityName = move.name,
                enabled = enabled,
                accentOverride = move.classification.accentColor,
                badgeSize = 24.dp,
                iconSize = 14.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = move.name,
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    ZordMoveClassBadge(
                        classification = move.classification,
                        compact = true,
                        enabled = enabled,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = hintText,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) CyberCyan else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = costBadge,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) accentColor else TextMuted,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }
    }
}

private fun rangerMoveTacticalHint(move: RangerMoveDef, isUnlocked: Boolean): String {
    if (!isUnlocked) return "PROMOTE TO ${move.unlockStars}★"
    val parts = buildList {
        val styleLabel = if (move.isSupport) {
            move.supportKind?.shortBadge ?: move.style.shortLabel
        } else {
            move.style.shortLabel
        }
        add("$styleLabel • ${move.range.shortLabel}")
        if (move.hitCount > 1) add("${move.hitCount}x HIT")
        if (move.healTeamPercent > 0f) add("HEAL")
    }
    return parts.take(3).joinToString(" • ")
}

private fun rangerSkillTacticalHint(skill: RangerSkill?): String {
    if (skill == null) return "STRIKE"
    val parts = buildList {
        if (skill.isAoe) add("ALL FOES")
        if (skill.healTeamPercent > 0f) add("HEAL")
        if (isEmpty()) {
            add("${skill.multiplier}x DMG")
        }
    }
    return parts.take(2).joinToString(" • ")
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SupportMoveActionBar(
    move: RangerMoveDef,
    moveRank: Int,
    costBadge: String,
    tacticalHint: String,
    teamSynergyLive: Boolean,
    teamBadgeCode: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (enabled) SteelElevated else SteelSurface.copy(alpha = 0.38f),
        contentColor = if (enabled) TextPrimary else TextSecondary.copy(alpha = 0.45f),
        border = BorderStroke(
            width = if (enabled) 1.5.dp else 1.dp,
            color = if (enabled) accentColor else BorderSteel.copy(alpha = 0.35f),
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(10.dp))
            .semantics {
                role = Role.Button
                if (!enabled) disabled()
            }
            .combinedClickable(
                onClickLabel = move.name,
                onLongClickLabel = "Inspect ${move.name}",
                onClick = { if (enabled) onClick() },
                onLongClick = onInspect,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            RetroAbilityIconBadge(
                abilityName = move.name,
                enabled = enabled,
                accentOverride = accentColor,
                badgeSize = 24.dp,
                iconSize = 14.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "SUPPORT: ${move.name}",
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "R$moveRank",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tacticalHint,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) CyberCyan else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = costBadge,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) accentColor else TextMuted,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TacticalMoveActionButton(
    move: RangerMoveDef,
    moveRank: Int,
    costBadge: String,
    tacticalHint: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (enabled) SteelElevated else SteelSurface.copy(alpha = 0.38f),
        contentColor = if (enabled) TextPrimary else TextSecondary.copy(alpha = 0.45f),
        border = BorderStroke(
            width = if (enabled) 1.5.dp else 1.dp,
            color = if (enabled) accentColor else BorderSteel.copy(alpha = 0.35f),
        ),
        shape = RoundedCornerShape(9.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .semantics {
                role = Role.Button
                if (!enabled) disabled()
            }
            .combinedClickable(
                onClickLabel = move.name,
                onLongClickLabel = "Inspect ${move.name}",
                onClick = { if (enabled) onClick() },
                onLongClick = onInspect,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RetroAbilityIconBadge(
                abilityName = move.name,
                enabled = enabled,
                accentOverride = accentColor,
                badgeSize = 24.dp,
                iconSize = 14.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = move.name,
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (moveRank > 1) {
                        Text(
                            text = "R$moveRank",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tacticalHint,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) CyberCyan else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = costBadge,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) accentColor else TextMuted,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }
    }
}

private fun zordSkillTacticalHint(skill: ZordSkill?): String {
    if (skill == null) return "MECHA"
    return "${skill.multiplier}x DMG"
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SkillActionButton(
    title: String,
    costBadge: String,
    tacticalHint: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    onInspect: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (enabled) SteelElevated else SteelSurface.copy(alpha = 0.38f),
        contentColor = if (enabled) TextPrimary else TextSecondary.copy(alpha = 0.42f),
        border = BorderStroke(
            width = if (enabled) 1.5.dp else 1.dp,
            color = if (enabled) accentColor else BorderSteel.copy(alpha = 0.35f),
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(10.dp))
            .semantics {
                role = Role.Button
                if (!enabled) disabled()
            }
            .combinedClickable(
                onClickLabel = title,
                onLongClickLabel = "Inspect $title",
                onClick = { if (enabled) onClick() },
                onLongClick = onInspect,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RetroAbilityIconBadge(
                abilityName = title,
                enabled = enabled,
                accentOverride = accentColor,
                badgeSize = 24.dp,
                iconSize = 14.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tacticalHint,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) CyberCyan else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = costBadge,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) accentColor else TextSecondary.copy(alpha = 0.5f),
                        maxLines = 1,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WeaponAbilityActionButton(
    abilityName: String,
    tierAndHint: String,
    statusBadge: String,
    enabled: Boolean,
    locked: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (enabled) SteelElevated else SteelSurface.copy(alpha = 0.38f),
        contentColor = if (enabled) TextPrimary else TextSecondary.copy(alpha = 0.45f),
        border = BorderStroke(
            width = if (enabled) 1.5.dp else 1.dp,
            color = if (enabled) accentColor else BorderSteel.copy(alpha = 0.35f),
        ),
        shape = RoundedCornerShape(9.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .semantics {
                role = Role.Button
                if (!enabled) disabled()
            }
            .combinedClickable(
                onClickLabel = abilityName,
                onLongClickLabel = "Inspect $abilityName",
                onClick = { if (enabled) onClick() },
                onLongClick = onInspect,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                color = if (enabled) accentColor.copy(alpha = 0.22f) else ObsidianVoid.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, if (enabled) accentColor else BorderSteel),
                shape = RoundedCornerShape(7.dp),
                modifier = Modifier.size(24.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (locked) Icons.Filled.Lock else Icons.Filled.FlashOn,
                        contentDescription = abilityName,
                        tint = if (enabled) accentColor else TextMuted,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = abilityName,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = tierAndHint,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (enabled) CyberCyan else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = statusBadge,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) accentColor else TextMuted,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ModeChangeCommandBar(
    spec: com.example.model.RangerModeChangeSpec,
    availableSpecs: List<com.example.model.RangerModeChangeSpec> = listOf(spec),
    charge: Int,
    isTransformed: Boolean,
    canAct: Boolean,
    onTriggerModeChange: () -> Unit,
    onTriggerModeChangeForm: (String) -> Unit = { _ -> onTriggerModeChange() },
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(
        targetValue = (charge / 100f).coerceIn(0f, 1f),
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "modeChangeChargeProgress",
    )
    val isReady = !isTransformed && charge >= 100
    val hasMultipleModes = availableSpecs.size > 1
    val infiniteTransition = rememberInfiniteTransition(label = "modeChangePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isReady && canAct) 1.03f else 1f,
        animationSpec = infiniteRepeatable(tween(440), RepeatMode.Reverse),
        label = "modeChangePulseScale",
    )

    Surface(
        color = if (isTransformed) spec.primaryAuraColor.copy(alpha = 0.16f) else CommandDeck,
        border = BorderStroke(
            width = if (isReady || isTransformed) 1.4.dp else 1.dp,
            color = when {
                isTransformed -> spec.primaryAuraColor
                isReady -> spec.secondaryAuraColor
                else -> BorderSteel
            },
        ),
        shape = RoundedCornerShape(9.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (isTransformed || isReady) spec.secondaryAuraColor else TextSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = when {
                            isTransformed -> "⚡ ${spec.modeName.uppercase()} ACTIVE"
                            hasMultipleModes -> "MODE CHANGE: ${availableSpecs.size} FORMS READY"
                            else -> "MODE CHANGE: ${spec.modeName.uppercase()}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isTransformed || isReady) spec.secondaryAuraColor else TextPrimary,
                    )
                }
                Text(
                    text = when {
                        isTransformed -> "TRANSFORMED"
                        isReady -> "100% READY"
                        else -> "$charge%"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = when {
                        isTransformed -> spec.primaryAuraColor
                        isReady -> spec.secondaryAuraColor
                        else -> TextSecondary
                    },
                )
            }

            if (isTransformed) {
                Text(
                    text = spec.statSummaryLabel,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp,
                    color = TextPrimary.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("mode_change_active_badge"),
                )
            } else if (isReady) {
                if (hasMultipleModes) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        availableSpecs.forEach { option ->
                            Button(
                                onClick = { onTriggerModeChangeForm(option.transformedSuitFormId) },
                                enabled = canAct,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = option.primaryAuraColor,
                                    contentColor = Color.White,
                                    disabledContainerColor = SteelElevated,
                                    disabledContentColor = TextSecondary,
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .graphicsLayer {
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                    }
                                    .testTag("mode_change_choice_${option.transformedSuitFormId}"),
                            ) {
                                Text(
                                    text = "⚡ ${option.modeName.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = onTriggerModeChange,
                        enabled = canAct,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = spec.primaryAuraColor,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = SteelElevated,
                            disabledContentColor = TextSecondary,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            }
                            .testTag("mode_change_button"),
                    ) {
                        Text(
                            text = "⚡ TRIGGER ${spec.modeName.uppercase()} (${spec.transformationTitle})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                LinearProgressIndicator(
                    progress = { progress },
                    color = spec.primaryAuraColor,
                    trackColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                )
                Text(
                    text = "Charges +15/turn • +30 on Core Move • +40 on Weapon • +20 on damage taken",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 9.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ZordModeChangeCommandBar(
    spec: com.example.model.ZordModeChangeSpec,
    currentFormId: String,
    charge: Int,
    canAct: Boolean,
    onTriggerModeChange: () -> Unit,
    onTriggerModeChangeForm: (String) -> Unit = { _ -> onTriggerModeChange() },
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(
        targetValue = (charge / spec.maxCharge.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f),
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "zordModeChangeProgress",
    )
    val isReady = charge >= spec.maxCharge
    val isAlternateActive = !currentFormId.equals(spec.baseFormId, ignoreCase = true)
    val activeFormLabel = spec.formNameFor(currentFormId)
    val nextFormLabel = spec.targetFormName(currentFormId)
    val infiniteTransition = rememberInfiniteTransition(label = "zordModeChangePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isReady && canAct) 1.03f else 1f,
        animationSpec = infiniteRepeatable(tween(440), RepeatMode.Reverse),
        label = "zordModeChangePulseScale",
    )

    Surface(
        color = if (isAlternateActive) spec.primaryAuraColor.copy(alpha = 0.16f) else ObsidianVoid.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (isReady || isAlternateActive) 1.4.dp else 1.dp,
            color = when {
                isReady -> spec.secondaryAuraColor
                isAlternateActive -> spec.primaryAuraColor
                else -> BorderSteel
            },
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (isReady || isAlternateActive) spec.secondaryAuraColor else TextSecondary,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "MODE CHANGE • ${activeFormLabel.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isReady || isAlternateActive) spec.secondaryAuraColor else TextPrimary,
                    )
                }
                Text(
                    text = if (isReady) "100% READY" else "$charge%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isReady) spec.secondaryAuraColor else TextSecondary,
                )
            }
            if (isReady) {
                if (spec.supportsDualChoiceModeChange) {
                    val choices = spec.availableTargetFormIds(currentFormId)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        choices.forEachIndexed { idx, targetFormId ->
                            val targetLabel = if (choices.size >= 3) {
                                spec.shortLabelForForm(targetFormId)
                            } else {
                                spec.formNameFor(targetFormId)
                            }
                            val btnColor = when (idx % 3) {
                                0 -> spec.primaryAuraColor
                                1 -> spec.secondaryAuraColor
                                else -> RangerCrimson
                            }
                            val btnTextColor = if (idx % 3 == 0) Color.Black else Color.White
                            Button(
                                onClick = { onTriggerModeChangeForm(targetFormId) },
                                enabled = canAct,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = btnColor,
                                    contentColor = btnTextColor,
                                    disabledContainerColor = SteelElevated,
                                    disabledContentColor = TextSecondary,
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .graphicsLayer {
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                    }
                                    .testTag("zord_mode_choice_$targetFormId"),
                            ) {
                                Text(
                                    text = "⚡ ${targetLabel.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = onTriggerModeChange,
                        enabled = canAct,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = spec.primaryAuraColor,
                            contentColor = Color.White,
                            disabledContainerColor = SteelElevated,
                            disabledContentColor = TextSecondary,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            }
                            .testTag("zord_mode_change_button"),
                    ) {
                        Text(
                            text = "⚡ SHIFT TO ${nextFormLabel.uppercase()} (FREE TURN)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                LinearProgressIndicator(
                    progress = { progress },
                    color = spec.primaryAuraColor,
                    trackColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                )
                Text(
                    text = "Charges +15/turn • +30 on Zord Strike • +35 on Signature • +20 on hit",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 8.5.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun UltimateCommandBar(
    ultimate: RangerUltimateDef,
    weaponLevel: Int,
    energy: Int,
    progress: Float,
    unlocked: Boolean,
    ready: Boolean,
    accentColor: Color,
    pulseScale: Float,
    onLaunch: () -> Unit,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (ready) accentColor.copy(alpha = 0.24f) else SteelSurface.copy(alpha = 0.72f),
        border = BorderStroke(
            width = if (ready) 1.8.dp else 1.dp,
            color = if (ready) accentColor else if (unlocked) accentColor.copy(alpha = 0.45f) else BorderSteel.copy(alpha = 0.4f),
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .clip(RoundedCornerShape(10.dp))
            .semantics {
                role = Role.Button
                if (!ready) disabled()
            }
            .combinedClickable(
                onClickLabel = ultimate.name,
                onLongClickLabel = "Inspect ${ultimate.name}",
                onClick = { if (ready) onLaunch() },
                onLongClick = onInspect,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                imageVector = if (!unlocked) Icons.Filled.Lock else Icons.Filled.AutoAwesome,
                contentDescription = "Ranger Ultimate",
                tint = if (ready) MorphinGold else if (unlocked) accentColor else TextMuted,
                modifier = Modifier.size(16.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (ready) "UNLEASH: ${ultimate.name.uppercase()}" else "ULTIMATE • ${ultimate.name}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (ready) MorphinGold else if (unlocked) TextPrimary else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (!unlocked) "WEAPON LV.$weaponLevel/50" else "$energy / 100",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (ready) MorphinGold else if (unlocked) accentColor else TextMuted,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
                LinearProgressIndicator(
                    progress = { if (unlocked) progress else (weaponLevel / 50f).coerceIn(0f, 1f) },
                    color = if (ready) MorphinGold else if (unlocked) accentColor else BorderSteel,
                    trackColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                )
            }
        }
    }
}

private sealed interface InspectedMoveInfo {
    data class RangerMove(
        val move: RangerMoveDef,
        val moveRank: Int,
        val unlockedStars: Int,
        val teamBadge: String?,
        val teamSynergyLive: Boolean,
        val accentColor: Color,
    ) : InspectedMoveInfo

    data class WeaponAbility(
        val ability: WeaponActiveAbilityDef,
        val weaponLevel: Int,
        val cooldownRemaining: Int,
        val accentColor: Color,
    ) : InspectedMoveInfo

    data class RangerUltimate(
        val ultimate: RangerUltimateDef,
        val weaponLevel: Int,
        val energy: Int,
        val accentColor: Color,
    ) : InspectedMoveInfo

    data class LegacySkill(
        val skill: RangerSkill?,
        val fallbackTitle: String,
        val accentColor: Color,
    ) : InspectedMoveInfo

    data class ZordMove(
        val skill: ZordSkill?,
        val fallbackTitle: String,
        val accentColor: Color,
    ) : InspectedMoveInfo

    data class ReworkedZordMove(
        val title: String,
        val subtitle: String,
        val costText: String,
        val powerText: String,
        val effectSummary: String,
        val description: String,
        val accentColor: Color,
        val classification: ZordMoveClassification? = null,
    ) : InspectedMoveInfo

    data class RangerCombo(
        val combo: ComboAttackDef,
        val comboUseCount: Int,
        val accentColor: Color,
    ) : InspectedMoveInfo

    data class MultiZordCombo(
        val combo: MultiZordComboDef,
        val accentColor: Color,
    ) : InspectedMoveInfo
}

@Composable
private fun CombatMoveInspectDialog(
    info: InspectedMoveInfo,
    onDismiss: () -> Unit,
) {
    val accent = when (info) {
        is InspectedMoveInfo.RangerMove -> info.accentColor
        is InspectedMoveInfo.WeaponAbility -> info.accentColor
        is InspectedMoveInfo.RangerUltimate -> info.accentColor
        is InspectedMoveInfo.LegacySkill -> info.accentColor
        is InspectedMoveInfo.ZordMove -> info.accentColor
        is InspectedMoveInfo.ReworkedZordMove -> info.accentColor
        is InspectedMoveInfo.RangerCombo -> info.accentColor
        is InspectedMoveInfo.MultiZordCombo -> info.accentColor
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SteelSurface,
            border = BorderStroke(2.dp, accent),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("combat_move_inspect_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when (info) {
                    is InspectedMoveInfo.RangerMove -> {
                        val move = info.move
                        val rankMult = MoveProgressionCatalog.rankMultiplier(info.moveRank)
                        val effectiveMult = move.multiplier * rankMult
                        val unlocked = info.unlockedStars >= move.unlockStars
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            RetroAbilityIconBadge(
                                abilityName = move.name,
                                enabled = unlocked,
                                accentOverride = accent,
                                badgeSize = 38.dp,
                                iconSize = 20.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = move.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary,
                                )
                                val categoryText = if (move.isSupport) {
                                    "Support • ${move.supportKind?.label ?: "Tactical"} • ${move.range.label}"
                                } else {
                                    "${move.style.label} • ${move.range.label}"
                                }
                                Text(
                                    text = categoryText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("move_inspect_close_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close move info",
                                    tint = TextSecondary,
                                )
                            }
                        }

                        HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))

                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, BorderSteel),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                InspectStatRow(
                                    label = "Move Rank",
                                    value = "Rank ${info.moveRank} / ${MoveProgressionCatalog.MAX_MOVE_RANK}",
                                    valueColor = MorphinGold,
                                )
                                InspectStatRow(
                                    label = "Energy",
                                    value = if (move.epCost > 0) "Costs ${move.epCost} EP" else "Generates +${move.epGain} EP",
                                    valueColor = RangerYellow,
                                )
                                if (move.multiplier > 0f) {
                                    InspectStatRow(
                                        label = "Power Scaling",
                                        value = String.format(
                                            Locale.US,
                                            "%.2fx ATK (Base %.2fx)",
                                            effectiveMult,
                                            move.multiplier,
                                        ),
                                        valueColor = CyberCyan,
                                    )
                                } else {
                                    InspectStatRow(
                                        label = "Move Role",
                                        value = move.supportKind?.label ?: "Support Utility",
                                        valueColor = CyberCyan,
                                    )
                                }
                                InspectStatRow(
                                    label = "Hits",
                                    value = if (move.hitCount > 1) "${move.hitCount}x Multi-Hit" else "Single Hit",
                                )
                                InspectStatRow(
                                    label = "Star Unlock",
                                    value = if (unlocked) {
                                        "Unlocked (${move.unlockStars}★ Req)"
                                    } else {
                                        "Locked — Promote Ranger to ${move.unlockStars}★"
                                    },
                                    valueColor = if (unlocked) DragonEmerald else RangerCrimson,
                                )
                                if (move.healTeamPercent > 0f) {
                                    InspectStatRow(
                                        label = "Squad Recovery",
                                        value = "Restores ${(move.healTeamPercent * 100).toInt()}% Max HP",
                                        valueColor = DragonEmerald,
                                    )
                                }
                                move.statusEffect?.let { effect ->
                                    InspectStatRow(
                                        label = "Status Effect",
                                        value = "${effect.label} (${move.statusDuration} Turn${if (move.statusDuration == 1) "" else "s"})",
                                        valueColor = MorphinGold,
                                    )
                                }
                            }
                        }

                        Text(
                            text = move.range.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan,
                        )
                        Text(
                            text = move.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                        )

                        if (move.supportAffixes.isNotEmpty()) {
                            Surface(
                                color = CommandDeck,
                                border = BorderStroke(
                                    1.dp,
                                    if (info.teamSynergyLive) MorphinGold else BorderSteel,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "TEAM SYNERGY AFFIXES (${info.teamBadge ?: "TEAM"})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MorphinGold,
                                        )
                                        if (info.teamSynergyLive) {
                                            Text(
                                                text = "ACTIVE",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = DragonEmerald,
                                            )
                                        }
                                    }
                                    move.supportAffixes.forEach { affix ->
                                        val affixOpen = info.moveRank >= affix.unlockRank
                                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text(
                                                text = "R${affix.unlockRank} • ${affix.title} (${if (affixOpen) "Unlocked" else "Locked"})",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (affixOpen) DragonEmerald else TextMuted,
                                            )
                                            Text(
                                                text = affix.summary,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (affixOpen) TextSecondary else TextMuted,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is InspectedMoveInfo.LegacySkill -> {
                        val skill = info.skill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            RetroAbilityIconBadge(
                                abilityName = info.fallbackTitle,
                                enabled = true,
                                accentOverride = accent,
                                badgeSize = 36.dp,
                                iconSize = 18.dp,
                            )
                            Text(
                                text = skill?.name ?: info.fallbackTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("move_inspect_close_button"),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close move info", tint = TextSecondary)
                            }
                        }
                        HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))
                        if (skill != null) {
                            InspectStatRow(
                                label = "Energy",
                                value = if (skill.epCost > 0) "Costs ${skill.epCost} EP" else "Generates +${skill.epGain} EP",
                                valueColor = RangerYellow,
                            )
                            InspectStatRow(
                                label = "Power Scaling",
                                value = "${skill.multiplier}x ATK",
                                valueColor = CyberCyan,
                            )
                            InspectStatRow(
                                label = "Target",
                                value = if (skill.isAoe) "All Living Enemies" else "Selected Target",
                            )
                            skill.statusEffect?.let { effect ->
                                InspectStatRow(
                                    label = "Status Effect",
                                    value = "${effect.label} (${skill.statusDuration}T)",
                                    valueColor = MorphinGold,
                                )
                            }
                            Text(
                                text = skill.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                            )
                        }
                    }

                    is InspectedMoveInfo.WeaponAbility -> {
                        val ability = info.ability
                        val unlocked = WeaponOverhaulCatalog.isWeaponAbilityUnlocked(info.weaponLevel)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FlashOn,
                                contentDescription = null,
                                tint = MorphinGold,
                                modifier = Modifier.size(28.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ability.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                )
                                Text(
                                    text = "SIGNATURE WEAPON ABILITY • ${ability.tierLabel(info.weaponLevel)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextSecondary)
                            }
                        }
                        HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))
                        InspectStatRow(
                            label = "Status",
                            value = when {
                                !unlocked -> "Locked (Weapon Lv.5)"
                                info.cooldownRemaining > 0 -> "Cooldown: ${info.cooldownRemaining} Turn(s)"
                                else -> "Ready (No EP Cost)"
                            },
                            valueColor = if (unlocked && info.cooldownRemaining == 0) DragonEmerald else MorphinGold,
                        )
                        InspectStatRow(
                            label = "Cooldown",
                            value = "${ability.cooldownTurns} Turns",
                            valueColor = CyberCyan,
                        )
                        InspectStatRow(
                            label = "Effective Power",
                            value = String.format(
                                Locale.US,
                                "%.2fx ATK",
                                ability.multiplier * ability.potencyScale(info.weaponLevel),
                            ),
                            valueColor = MorphinGold,
                        )
                        InspectStatRow(
                            label = "Target",
                            value = ability.range.shortLabel,
                        )
                        ability.statusEffect?.let { status ->
                            InspectStatRow(
                                label = "Effect",
                                value = "${status.label} (${ability.statusDuration}T)",
                                valueColor = CyberCyan,
                            )
                        }
                        Text(
                            text = ability.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Scales automatically at Weapon Lv.5 (Tier I), Lv.20 (Tier II), and Lv.40 (Tier III).",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }

                    is InspectedMoveInfo.RangerUltimate -> {
                        val ult = info.ultimate
                        val unlocked = WeaponOverhaulCatalog.isUltimateUnlocked(info.weaponLevel)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = ult.role.accent,
                                modifier = Modifier.size(28.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ult.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ult.role.accent,
                                )
                                Text(
                                    text = "LV.50 ULTIMATE • ${ult.role.label.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextSecondary)
                            }
                        }
                        HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))
                        InspectStatRow(
                            label = "Unlock Requirement",
                            value = if (unlocked) "Unlocked (Weapon Lv.${info.weaponLevel})" else "Weapon Lv.${info.weaponLevel} / 50",
                            valueColor = if (unlocked) DragonEmerald else RangerCrimson,
                        )
                        InspectStatRow(
                            label = "Ultimate Energy",
                            value = "${info.energy} / 100 (Resets each battle)",
                            valueColor = MorphinGold,
                        )
                        InspectStatRow(
                            label = "Power Scaling",
                            value = String.format(Locale.US, "%.2fx ATK", ult.multiplier),
                            valueColor = CyberCyan,
                        )
                        InspectStatRow(
                            label = "Target",
                            value = ult.range.shortLabel,
                        )
                        Text(
                            text = ult.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                        )
                    }

                    is InspectedMoveInfo.ZordMove -> {
                        val skill = info.skill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            RetroAbilityIconBadge(
                                abilityName = info.fallbackTitle,
                                enabled = true,
                                accentOverride = accent,
                                badgeSize = 36.dp,
                                iconSize = 18.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = skill?.name ?: info.fallbackTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                )
                                Text(
                                    text = skill?.type?.label ?: "Megazord Command",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("move_inspect_close_button"),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close move info", tint = TextSecondary)
                            }
                        }
                        HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))
                        if (skill != null) {
                            InspectStatRow(
                                label = "Reactor Charge",
                                value = if (skill.chargeCost > 0) "Costs ${skill.chargeCost} CHG" else "Generates +${skill.chargeGain} CHG",
                                valueColor = MorphinGold,
                            )
                            InspectStatRow(
                                label = "Power Scaling",
                                value = "${skill.multiplier}x Zord ATK",
                                valueColor = CyberCyan,
                            )
                            if (skill.breaksGuard) {
                                InspectStatRow(
                                    label = "Armor Effect",
                                    value = "Breaks Guard (Armor Break)",
                                    valueColor = DragonEmerald,
                                )
                            }
                            if (skill.inflictsBurn) {
                                InspectStatRow(
                                    label = "Thermal Effect",
                                    value = "Inflicts Burn",
                                    valueColor = RangerCrimson,
                                )
                            }
                            Text(
                                text = skill.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                            )
                        }
                    }

                    is InspectedMoveInfo.ReworkedZordMove -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            RetroAbilityIconBadge(
                                abilityName = info.title,
                                enabled = true,
                                accentOverride = accent,
                                badgeSize = 36.dp,
                                iconSize = 18.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = info.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                )
                                Text(
                                    text = info.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("move_inspect_close_button"),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close move info", tint = TextSecondary)
                            }
                        }
                        info.classification?.let { cls ->
                            ZordMoveClassBadge(classification = cls, compact = false)
                        }
                        HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))
                        info.classification?.let { cls ->
                            InspectStatRow(
                                label = "Classification",
                                value = "${cls.label} (${cls.countersLabel})",
                                valueColor = cls.accentColor,
                            )
                        }
                        InspectStatRow(label = "Energy", value = info.costText, valueColor = MorphinGold)
                        InspectStatRow(label = "Power Scaling", value = info.powerText, valueColor = CyberCyan)
                        InspectStatRow(label = "Tactical Effect", value = info.effectSummary, valueColor = DragonEmerald)
                        info.classification?.let { cls ->
                            Text(
                                text = cls.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan,
                            )
                        }
                        Text(
                            text = info.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                        )
                    }

                    is InspectedMoveInfo.RangerCombo -> {
                        val combo = info.combo
                        val decayPct = when (info.comboUseCount) {
                            0 -> 100
                            1 -> 90
                            else -> 80
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            RetroAbilityIconBadge(
                                abilityName = combo.name,
                                enabled = true,
                                accentOverride = accent,
                                badgeSize = 36.dp,
                                iconSize = 18.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = combo.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                )
                                Text(
                                    text = "TEAM COMBO • ${combo.comboTier?.badgeLabel ?: "PARTNERSHIP"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("move_inspect_close_button"),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close move info", tint = TextSecondary)
                            }
                        }
                        HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))
                        InspectStatRow(
                            label = "Activation Cost",
                            value = "100% Combo Gauge (+Ult Energy)",
                            valueColor = MorphinGold,
                        )
                        InspectStatRow(
                            label = "Power Scaling",
                            value = "${(combo.multiplier * decayPct).roundToInt()}% ATK (${combo.hitCount}x Hits)",
                            valueColor = CyberCyan,
                        )
                        InspectStatRow(
                            label = "Target Range",
                            value = combo.range.label,
                        )
                        if (combo.healTeamPercent > 0f || combo.grantShield) {
                            val supportSummary = buildList {
                                if (combo.healTeamPercent > 0f) add("Heal +${(combo.healTeamPercent * 100).roundToInt()}%")
                                if (combo.grantShield) add("Squad Shield (2T)")
                            }.joinToString(" • ")
                            InspectStatRow(label = "Squad Support", value = supportSummary, valueColor = DragonEmerald)
                        }
                        combo.statusEffect?.let { status ->
                            InspectStatRow(
                                label = "Status Applied",
                                value = "${status.label} (${combo.statusDuration}T)",
                                valueColor = MorphinGold,
                            )
                        }
                        Text(
                            text = combo.effectSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = combo.visualDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                        )
                    }

                    is InspectedMoveInfo.MultiZordCombo -> {
                        val combo = info.combo
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            RetroAbilityIconBadge(
                                abilityName = combo.name,
                                enabled = true,
                                accentOverride = accent,
                                badgeSize = 36.dp,
                                iconSize = 18.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = combo.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                )
                                Text(
                                    text = combo.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("move_inspect_close_button"),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close move info", tint = TextSecondary)
                            }
                        }
                        HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))
                        InspectStatRow(
                            label = "Reactor Cost",
                            value = "25 EN (All Living Giant Foes)",
                            valueColor = MorphinGold,
                        )
                        InspectStatRow(
                            label = "Power Scaling",
                            value = "${String.format(Locale.US, "%.2f", combo.multiplier)}x Zord Special (+Stagger)",
                            valueColor = CyberCyan,
                        )
                        InspectStatRow(
                            label = "Squad Support",
                            value = "Heal +${(combo.healSquadPct * 100).roundToInt()}% • Shield +${(combo.shieldSquadPct * 100).roundToInt()}%",
                            valueColor = DragonEmerald,
                        )
                        val effects = buildList {
                            if (combo.breaksGuard) add("Armor Break (2T)")
                            if (combo.inflictsBurn) add("Burn (2T)")
                            add("+34 Stagger Meter")
                        }.joinToString(" • ")
                        InspectStatRow(label = "Tactical Effects", value = effects, valueColor = MorphinGold)
                        Text(
                            text = combo.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("move_inspect_dismiss_button"),
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CLOSE MOVE INFO", fontWeight = FontWeight.ExtraBold, color = ObsidianVoid)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RangerComboSelectionPanelList(
    combos: List<ComboAttackDef>,
    onExecuteCombo: (ComboAttackDef) -> Unit,
    onInspectCombo: (ComboAttackDef) -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        color = ObsidianVoid.copy(alpha = 0.88f),
        border = BorderStroke(1.5.dp, MorphinGold),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("combo_selection_panel_list"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "USABLE COMBOS (${combos.size}) • TAP TO ACTIVATE • HOLD FOR INFO",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("combo_selection_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close combo selector",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            combos.forEach { combo ->
                val tierLabel = combo.comboTier?.shortLabel ?: "PAIR"
                Surface(
                    color = SteelElevated,
                    border = BorderStroke(1.2.dp, combo.primaryColor),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .semantics { role = Role.Button }
                        .combinedClickable(
                            onClickLabel = "Execute ${combo.name}",
                            onLongClickLabel = "Inspect ${combo.name}",
                            onClick = { onExecuteCombo(combo) },
                            onLongClick = { onInspectCombo(combo) },
                        )
                        .testTag("combo_option_${combo.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RetroAbilityIconBadge(
                            abilityName = combo.name,
                            enabled = true,
                            accentOverride = combo.primaryColor,
                            badgeSize = 30.dp,
                            iconSize = 16.dp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = combo.name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = combo.effectSummary,
                                fontSize = 8.5.sp,
                                color = CyberCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            color = combo.primaryColor.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, combo.primaryColor),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "$tierLabel • ${(combo.multiplier * 100).roundToInt()}%",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ZordComboSelectionPanelList(
    combos: List<MultiZordComboDef>,
    onExecuteCombo: (MultiZordComboDef) -> Unit,
    onInspectCombo: (MultiZordComboDef) -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        color = ObsidianVoid.copy(alpha = 0.90f),
        border = BorderStroke(1.5.dp, MorphinGold),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zord_combo_selection_panel_list"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "USABLE ZORD COMBOS (${combos.size}) • TAP TO ACTIVATE • HOLD FOR INFO",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("zord_combo_selection_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close Zord combo selector",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            combos.forEach { combo ->
                Surface(
                    color = SteelElevated,
                    border = BorderStroke(1.2.dp, combo.primaryColor),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .semantics { role = Role.Button }
                        .combinedClickable(
                            onClickLabel = "Execute ${combo.name}",
                            onLongClickLabel = "Inspect ${combo.name}",
                            onClick = { onExecuteCombo(combo) },
                            onLongClick = { onInspectCombo(combo) },
                        )
                        .testTag("zord_combo_option_${combo.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RetroAbilityIconBadge(
                            abilityName = combo.name,
                            enabled = true,
                            accentOverride = combo.primaryColor,
                            badgeSize = 30.dp,
                            iconSize = 16.dp,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = combo.name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = combo.subtitle,
                                fontSize = 8.5.sp,
                                color = CyberCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            color = combo.primaryColor.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, combo.primaryColor),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "${String.format(Locale.US, "%.2f", combo.multiplier)}x • 25 EN",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectStatRow(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

@Composable
fun BattleResultOverlay(
    summary: BattleResultSummary,
    onContinue: () -> Unit,
    onNextTowerFloor: (() -> Unit)? = null,
    isAdvancingTowerFloor: Boolean = false,
    towerAdvanceError: String? = null,
) {
    val isBattleTowerVictory = summary.mode == BattleMode.BATTLE_TOWER && summary.victory
    val isTowerCompleted = isBattleTowerVictory &&
        summary.maxTowerFloor > 0 &&
        summary.completedTowerFloor >= summary.maxTowerFloor
    val canAdvanceNextTowerFloor = isBattleTowerVictory &&
        !isTowerCompleted &&
        summary.maxTowerFloor > 0 &&
        summary.completedTowerFloor < summary.maxTowerFloor &&
        onNextTowerFloor != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.86f)),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(2.dp, if (summary.victory) MorphinGold else DangerRed),
            shape = com.example.ui.theme.ArcadePixelShapeMedium,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .padding(horizontal = 10.dp, vertical = 12.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (summary.victory) Icons.Filled.Bolt else Icons.Filled.SportsMma,
                        contentDescription = null,
                        tint = if (summary.victory) MorphinGold else DangerRed,
                        modifier = Modifier.size(26.dp),
                    )
                    Text(
                        text = summary.title.uppercase(),
                        fontFamily = com.example.ui.theme.PixelifySansFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (summary.victory) MorphinGold else DangerRed,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = summary.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (summary.mode == BattleMode.MISSION && summary.storyDifficulty != StoryDifficulty.NORMAL) {
                    Surface(
                        color = summary.storyDifficulty.accentColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.2.dp, summary.storyDifficulty.accentColor),
                        shape = com.example.ui.theme.ArcadePixelShapeSmall,
                        modifier = Modifier.testTag("battle_result_difficulty_badge"),
                    ) {
                        Text(
                            text = "${summary.storyDifficulty.label.uppercase()} DIFFICULTY",
                            fontFamily = com.example.ui.theme.PixelifySansFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = summary.storyDifficulty.accentColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }

                if (summary.newlyDiscoveredWeaknesses.isNotEmpty()) {
                    Surface(
                        color = CyberCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CyberCyan),
                        shape = com.example.ui.theme.ArcadePixelShapeSmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("battle_result_codex_discoveries"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "COMBAT CODEX • NEW WEAKNESSES CONFIRMED",
                                fontFamily = com.example.ui.theme.PixelifySansFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan,
                            )
                            summary.newlyDiscoveredWeaknesses.forEach { entry ->
                                Text(
                                    text = "• $entry",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                // Compact Rectangular HD-2D Victory Presentation showing ONLY actual participating Rangers
                if (summary.victory && summary.victoryPresentation != null) {
                    VictoryPresentationCard(
                        spec = summary.victoryPresentation,
                    )
                }

                val breakdown = summary.performanceBreakdown
                if (breakdown != null || (summary.mode == BattleMode.MISSION && summary.victory && summary.starsEarned > 0)) {
                    val displayedStars = (breakdown?.stars ?: summary.starsEarned).coerceIn(0, 5)
                    val starAccent = com.example.model.PerformanceRatingConfig.starAccentColor(displayedStars)
                    Surface(
                        color = CommandDeck,
                        shape = com.example.ui.theme.ArcadePixelShapeSmall,
                        border = BorderStroke(1.5.dp, if (summary.victory) starAccent else DangerRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("battle_result_stars"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                (1..5).forEach { starIndex ->
                                    val earned = starIndex <= displayedStars
                                    Icon(
                                        imageVector = if (earned) Icons.Filled.Star else Icons.Filled.StarBorder,
                                        contentDescription = if (earned) "Star $starIndex earned" else "Star $starIndex unearned",
                                        tint = if (earned) starAccent else BorderSteel,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                            if (breakdown != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${displayedStars}★ RATING • ${breakdown.totalScore} / 1,000 PTS",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = starAccent,
                                    )
                                    if (summary.isNewRecord && summary.victory) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = DragonEmerald.copy(alpha = 0.22f),
                                            border = BorderStroke(1.dp, DragonEmerald),
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = "NEW RECORD!",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = DragonEmerald,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                if (summary.previousBestStars > 0 || summary.previousBestScore > 0) {
                                    Text(
                                        text = "Best on ${summary.storyDifficulty.label}: ${maxOf(summary.previousBestStars, displayedStars)}★ (${maxOf(summary.previousBestScore, breakdown.totalScore)}/1000)" +
                                            if (breakdown.pointsToNextStar > 0) " • ${breakdown.pointsToNextStar} pts to ${displayedStars + 1}★" else " • MAX RATING",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    breakdown.categories.forEach { cat ->
                                        val frac = if (cat.max <= 0) 0f else (cat.earned.toFloat() / cat.max.toFloat()).coerceIn(0f, 1f)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = cat.label,
                                                fontSize = 9.sp,
                                                color = TextSecondary,
                                                modifier = Modifier.width(104.dp),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            LinearProgressIndicator(
                                                progress = { frac },
                                                color = starAccent,
                                                trackColor = ObsidianVoid,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp)),
                                            )
                                            Text(
                                                text = "${cat.earned}/${cat.max}",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                            )
                                        }
                                    }
                                }
                                if (breakdown.antiExploitNotes.isNotEmpty()) {
                                    Text(
                                        text = breakdown.antiExploitNotes.joinToString(" • "),
                                        fontSize = 9.sp,
                                        color = CyberCyan,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            } else if (summary.starCriteriaText.isNotBlank()) {
                                Text(
                                    text = summary.starCriteriaText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphinGold,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            if (summary.protectedAllyHpPct != null || summary.usedModeChange) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    summary.protectedAllyHpPct?.let { pct ->
                                        Surface(
                                            color = DragonEmerald.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, DragonEmerald),
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = "KAKU HP ${(pct * 100f).toInt()}%",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DragonEmerald,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                    if (summary.usedModeChange) {
                                        Surface(
                                            color = CyberCyan.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, CyberCyan),
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = "MODE CHANGE BONUS",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CyberCyan,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (summary.victory && (summary.actFinaleCompleted || summary.newlyUnlockedRangerId != null)) {
                    Surface(
                        color = MorphinGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, MorphinGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("battle_result_act_unlocks_banner"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "ACT I COMPLETE • PERMANENT UNLOCKS EARNED",
                                fontFamily = com.example.ui.theme.PixelifySansFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                            )
                            Text(
                                text = "• Dairanger Red (Lv.1 • 1★ Base) permanently added to your Roster",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "• Act I Unrestricted Squad Replay unlocked for higher scores",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan,
                            )
                            Text(
                                text = "• Permanent Red Dragon Thunder Zord Event unlocked in Special Events",
                                style = MaterialTheme.typography.bodySmall,
                                color = DragonEmerald,
                            )
                        }
                    }
                }

                HorizontalDivider(color = BorderSteel.copy(alpha = 0.45f))

                Surface(
                    color = CommandDeck,
                    shape = com.example.ui.theme.ArcadePixelShapeSmall,
                    border = BorderStroke(1.dp, BorderSteel),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = if (summary.victory) "MISSION REWARDS" else "BATTLE DEBRIEF",
                            fontFamily = com.example.ui.theme.PixelifySansFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                        )
                        if (summary.coinsEarned > 0) RewardLine("Power Coins", "+${summary.coinsEarned}")
                        if (summary.crystalsEarned > 0) RewardLine("Morphin Crystals", "+${summary.crystalsEarned}")
                        if (summary.specOpsCrystalsEarned > 0L) {
                            val clearTag = if (summary.specialOpsFirstClear) " (First Clear)" else ""
                            RewardLine("Spec Ops Crystals$clearTag", "+${summary.specOpsCrystalsEarned}")
                        }
                        if (summary.keysEarned > 0) RewardLine("Supply Keys", "+${summary.keysEarned}")
                        if (summary.coresEarned > 0) RewardLine("Upgrade Cores", "+${summary.coresEarned}")
                        if (summary.alloysEarned > 0) RewardLine("Zord Alloy", "+${summary.alloysEarned}")
                        if (summary.materialXEarned > 0 || summary.materialYEarned > 0 || summary.materialZEarned > 0) {
                            val parts = buildList {
                                if (summary.materialXEarned > 0) add("+${summary.materialXEarned} X")
                                if (summary.materialYEarned > 0) add("+${summary.materialYEarned} Y")
                                if (summary.materialZEarned > 0) add("+${summary.materialZEarned} Z")
                            }.joinToString(" • ")
                            RewardLine("Zord Materials", parts)
                        }
                        if (summary.gridCredsEarned > 0) RewardLine("Grid Creds", "+${summary.gridCredsEarned}")
                        if (summary.passXpEarned > 0) RewardLine("Season Pass Standing", "+${summary.passXpEarned}")
                        if (summary.shardAmount > 0 && summary.shardTargetName != null) {
                            RewardLine("${summary.shardTargetName} Shards", "+${summary.shardAmount}")
                        }
                        if (summary.secondaryShardAmount > 0 && summary.secondaryShardTargetName != null) {
                            RewardLine("${summary.secondaryShardTargetName} Shards", "+${summary.secondaryShardAmount}")
                        }
                        if (!summary.gemRewardText.isNullOrBlank()) {
                            RewardLine("Upgrade Crystals", summary.gemRewardText)
                        }
                        if (!summary.unlockedCosmeticLabel.isNullOrBlank()) {
                            RewardLine("Cosmetic Unlocked", summary.unlockedCosmeticLabel)
                        }
                        if (summary.raidDamageDealt > 0L) {
                            RewardLine("Clan Raid Boss Damage", "${summary.raidDamageDealt} DMG")
                        }
                        if (summary.ratingDelta != 0) {
                            val sign = if (summary.ratingDelta > 0) "+" else ""
                            RewardLine("PvP Rating", "$sign${summary.ratingDelta}")
                        }
                    }
                }

                if (isBattleTowerVictory && !towerAdvanceError.isNullOrBlank()) {
                    Surface(
                        color = DangerRed.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, DangerRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("battle_result_tower_error_banner"),
                    ) {
                        Text(
                            text = "Tower Sync Alert: $towerAdvanceError — Tap Next Floor to retry saving or Return to Base.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                if (isTowerCompleted) {
                    Surface(
                        color = MorphinGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.5.dp, MorphinGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("battle_result_tower_completed_banner"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "TOWER COMPLETED • APEX FLOOR ${summary.completedTowerFloor}/${summary.maxTowerFloor} CLEARED!",
                                style = MaterialTheme.typography.labelMedium,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "You have conquered the highest floor of ${summary.towerId?.title ?: "the Battle Tower"}!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (canAdvanceNextTowerFloor) {
                    val nextFloorNum = summary.completedTowerFloor + 1
                    Button(
                        onClick = { onNextTowerFloor?.invoke() },
                        enabled = !isAdvancingTowerFloor,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DragonEmerald,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = CommandDeck,
                            disabledContentColor = TextSecondary,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("battle_result_next_floor_button"),
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isAdvancingTowerFloor -> "SAVING FLOOR ${summary.completedTowerFloor}..."
                                !towerAdvanceError.isNullOrBlank() -> "RETRY SAVE & NEXT FLOOR (FLOOR $nextFloorNum)"
                                else -> "NEXT FLOOR (FLOOR $nextFloorNum / ${summary.maxTowerFloor})"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("battle_result_continue_button"),
                ) {
                    Icon(Icons.Filled.FlashOn, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBattleTowerVictory) "RETURN TO BASE" else "CLAIM & RETURN TO BASE",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun RewardLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelLarge, color = MorphinGold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EnemyTacticalIntelDialog(
    enemy: CombatUnit,
    difficulty: StoryDifficulty,
    knownCodexDiscoveries: Map<String, String>,
    onDismiss: () -> Unit,
) {
    val codexKey = enemy.codexKey.ifBlank { CombatCodexCatalog.normalizeCodexKey(enemy.id, enemy.name) }
    val profile = CombatCodexCatalog.profileForKey(codexKey)
    val record = CodexEnemyRecord.decode(codexKey, knownCodexDiscoveries[codexKey])
    val keyStatuses = listOf(
        StatusEffectType.STUN,
        StatusEffectType.SLEEP,
        StatusEffectType.BURN,
        StatusEffectType.POISON,
        StatusEffectType.ARMOR_BREAK,
        StatusEffectType.WEAKEN,
        StatusEffectType.ENERGY_DISRUPTION,
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SteelSurface,
            border = BorderStroke(2.dp, enemy.enemyVisualTier.accentColor),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("enemy_tactical_intel_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = enemy.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = enemy.enemyVisualTier.displayLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = enemy.enemyVisualTier.accentColor,
                            )
                            Text(
                                text = "• ${profile.faction.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close enemy intel", tint = TextSecondary)
                    }
                }

                ArchetypeBadgeRow(profile = enemy.archetypeProfile, compact = false)

                HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))

                Text(
                    text = "STATUS RESISTANCES (${difficulty.label.uppercase()})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberCyan,
                )
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        keyStatuses.forEach { status ->
                            val category = CombatCodexCatalog.resistanceFor(
                                profile = profile,
                                status = status,
                                difficulty = difficulty,
                            )
                            val catColor = when (category) {
                                ResistanceCategory.LOW -> DragonEmerald
                                ResistanceCategory.MODERATE -> MorphinGold
                                ResistanceCategory.HIGH -> Color(0xFFFF8A65)
                                ResistanceCategory.VERY_HIGH -> RangerCrimson
                            }
                            InspectStatRow(
                                label = status.label,
                                value = category.displayLabel,
                                valueColor = catColor,
                            )
                        }
                    }
                }

                Text(
                    text = "CONFIRMED WEAKNESSES",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                )
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        val confirmed = profile.hiddenWeaknesses.filter { it in record.discoveredWeaknesses }
                        val undiscoveredCount = (profile.hiddenWeaknesses.size - confirmed.size).coerceAtLeast(0)
                        if (confirmed.isEmpty()) {
                            Text(
                                text = "No weaknesses confirmed yet — trigger vulnerabilities in combat to record them.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        } else {
                            confirmed.forEach { weakness ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    StatusEffectIconBadge(type = weakness, compact = true)
                                    Text(
                                        text = "${weakness.label} (${weakness.counterplayHint})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DragonEmerald,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        if (undiscoveredCount > 0) {
                            Text(
                                text = "$undiscoveredCount undiscovered weakness${if (undiscoveredCount == 1) "" else "es"} — Hidden until confirmed in battle.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                            )
                        }
                    }
                }

                var inspectedEnemyStatus by remember { mutableStateOf<ActiveStatus?>(null) }
                if (enemy.statuses.isNotEmpty()) {
                    Text(
                        text = "ACTIVE EFFECTS (TAP TO INSPECT)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberCyan,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        enemy.statuses.forEach { st ->
                            StatusEffectIconBadge(
                                type = st.type,
                                turnsRemaining = st.turnsRemaining,
                                stacks = st.stacks,
                                compact = false,
                                onClick = { inspectedEnemyStatus = st },
                                modifier = Modifier.testTag("enemy_intel_status_${st.type.name.lowercase()}"),
                            )
                        }
                    }
                }
                inspectedEnemyStatus?.let { st ->
                    StatusInspectorDialog(
                        status = st,
                        onDismiss = { inspectedEnemyStatus = null },
                    )
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("enemy_intel_close_button"),
                ) {
                    Text("CLOSE INTEL", fontWeight = FontWeight.ExtraBold, color = ObsidianVoid)
                }
            }
        }
    }
}

@Composable
fun StatusInspectorDialog(
    status: ActiveStatus,
    onDismiss: () -> Unit,
) {
    val spec = StatusEffectRegistry.specFor(status.type)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SteelSurface,
            border = BorderStroke(2.dp, spec.accentColor),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("status_inspector_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatusEffectIconBadge(
                        type = status.type,
                        turnsRemaining = status.turnsRemaining,
                        stacks = status.stacks,
                        compact = false,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = status.type.label,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${spec.category.label.uppercase()} • ${spec.stackingRule.label}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = spec.accentColor,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("status_inspector_x_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close status details",
                            tint = TextSecondary,
                        )
                    }
                }

                HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))

                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        InspectStatRow(label = "Potency", value = spec.potencySummary, valueColor = spec.accentColor)
                        InspectStatRow(
                            label = "Duration",
                            value = "${status.turnsRemaining} Turn${if (status.turnsRemaining == 1) "" else "s"}",
                            valueColor = CyberCyan,
                        )
                        InspectStatRow(
                            label = "Stacks",
                            value = "${status.stacks} / ${spec.maxStacks}",
                            valueColor = MorphinGold,
                        )
                    }
                }

                Text(
                    text = "MECHANICS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberCyan,
                )
                Text(
                    text = spec.mechanicsSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                )

                Text(
                    text = "COUNTERPLAY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = DragonEmerald,
                )
                Text(
                    text = spec.counterplaySummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = spec.accentColor),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("status_inspector_close_button"),
                ) {
                    Text("CLOSE STATUS", fontWeight = FontWeight.ExtraBold, color = ObsidianVoid)
                }
            }
        }
    }
}

@Composable
fun ComponentImpairmentDialog(
    zordName: String,
    components: List<BattleComponentState>,
    onDismiss: () -> Unit,
) {
    val summary = remember(components) { ZordComponentCatalog.evaluateImpairments(components) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SteelSurface,
            border = BorderStroke(2.dp, MorphinGold),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("component_impairment_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$zordName Systems",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                        Text(
                            text = "EPHEMERAL BATTLE TELEMETRY",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close component telemetry",
                            tint = TextSecondary,
                        )
                    }
                }

                HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))

                components.forEach { comp ->
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, comp.condition.accentColor.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                CombatMetricIcon(
                                    kind = CombatMetricKind.COMPONENT_INTEGRITY,
                                    tint = comp.condition.accentColor,
                                    size = 15.dp,
                                )
                                Text(
                                    text = comp.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                )
                            }
                            Text(
                                text = "${comp.integrity}% • ${comp.condition.label.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = comp.condition.accentColor,
                            )
                        }
                    }
                }

                Surface(
                    color = ObsidianVoid.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, if (summary.activePenaltySummaries.isEmpty()) DragonEmerald else DangerRed),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (summary.activePenaltySummaries.isEmpty()) {
                                "ALL SYSTEMS NOMINAL (100% OUTPUT)"
                            } else {
                                "ACTIVE IMPAIRMENTS"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (summary.activePenaltySummaries.isEmpty()) DragonEmerald else DangerRed,
                        )
                        if (summary.activePenaltySummaries.isEmpty()) {
                            Text(
                                text = "Use Defense Systems or Guard clashes to keep systems above 60% integrity.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        } else {
                            summary.activePenaltySummaries.forEach { penalty ->
                                Text(
                                    text = "• $penalty",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Battle-only condition: integrity resets to 100% every battle with zero repairs.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("component_impairment_close_button"),
                ) {
                    Text("CLOSE TELEMETRY", fontWeight = FontWeight.ExtraBold, color = ObsidianVoid)
                }
            }
        }
    }
}

