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
import com.example.model.BehaviorMatchupOutcome
import com.example.model.CodexEnemyRecord
import com.example.model.CombatCodexCatalog
import com.example.model.ComponentCondition
import com.example.model.GameCatalog
import com.example.model.MegazordActionCategory
import com.example.model.MoveProgressionCatalog
import com.example.model.MoveRange
import com.example.model.MoveStyle
import com.example.model.RangerMoveDef
import com.example.model.RangerSkill
import com.example.model.RangerUltimateDef
import com.example.model.ResistanceCategory
import com.example.model.StatusEffectType
import com.example.model.StoryDifficulty
import com.example.model.SupportAffixEngine
import com.example.model.SupportKind
import com.example.model.WeaponActiveAbilityDef
import com.example.model.WeaponOverhaulCatalog
import com.example.model.ZordAttackType
import com.example.model.ZordBehaviorMatrix
import com.example.model.ZordCombatBehavior
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordSkill
import com.example.ui.components.ArcadeSegmentedBar
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.ArchetypeMatchupChip
import com.example.ui.components.RangerPortraitThumbnail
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
    onSelectZordBehavior: (ZordCombatBehavior) -> Unit = {},
    onActivateZordArenaObject: () -> Unit = {},
    onToggleAuto: () -> Unit,
    onExitBattle: () -> Unit,
) {
    BackHandler { onExitBattle() }

    LaunchedEffect(state.autoBattle, state.isPlayerTurn, state.isAnimating, state.result) {
        if (state.autoBattle && state.isPlayerTurn && !state.isAnimating && state.result == null) {
            delay(520L)
            if (state.inZordPhase) {
                val zord = state.allies.firstOrNull()
                val profile = zord?.let { ZordCombatReworkCatalog.profileFor(it.id) }
                val bestBehavior = profile?.allowedBehaviors?.maxByOrNull { b ->
                    ZordBehaviorMatrix.evaluate(b, state.enemyTelegraphedBehavior).damageMultiplier
                }
                if (zord != null && bestBehavior != null && bestBehavior != zord.activeBehavior) {
                    onSelectZordBehavior(bestBehavior)
                }
                val zordEp = zord?.ep ?: 0
                if (profile?.isMegazord == true) {
                    when {
                        zordEp >= MegazordActionCategory.FINISHER.energyCost -> onZordAction("finisher")
                        zordEp >= MegazordActionCategory.SPECIAL_ATTACK.energyCost -> onZordAction("special")
                        else -> onZordAction("physical")
                    }
                } else {
                    val sigCost = profile?.individualMoves?.getOrNull(1)?.energyCost ?: 40
                    if (zordEp >= sigCost) onZordAction("signature") else onZordAction("primary")
                }
            } else {
                val active = state.allies.getOrNull(state.activeAllyIndex)
                val ep = active?.ep ?: 0
                when {
                    state.comboGauge >= 100 -> onUnleashCombo()
                    state.mode == BattleMode.PVP && state.zordGauge >= 100 -> onCallZordStrike()
                    ep >= 40 -> onRangerAttack(AttackCategory.SPECIAL)
                    ep >= 20 -> onRangerAttack(AttackCategory.MELEE)
                    else -> onRangerAttack(AttackCategory.PHYSICAL)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(onClick = onExitBattle, modifier = Modifier.testTag("battle_exit_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Retreat from battle",
                                tint = TextPrimary,
                            )
                        }
                        Column {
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
                                color = if (state.inZordPhase) ArcadeNeonGold else DragonEmerald,
                            )
                        }
                    }

                    Surface(
                        shape = ArcadePixelShapeSmall,
                        color = if (state.autoBattle) ArcadeNeonGold else ArcadePanelDeep,
                        border = BorderStroke(1.5.dp, if (state.autoBattle) ArcadeNeonGold else ArcadeNeonCyan.copy(alpha = 0.7f)),
                        onClick = onToggleAuto,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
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
                    if (state.mode == BattleMode.PVP) {
                        GaugeMeterCard(
                            label = "ZORD SUPPORT",
                            progress = state.zordGauge / 100f,
                            valueText = "${state.zordGauge}%",
                            color = DragonEmerald,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                val zordUnit = state.allies.firstOrNull()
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

            // Animated Combat Stage
            CombatStageCanvas(
                state = state,
                onSelectEnemy = onSelectEnemy,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )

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
                    onSelectZordBehavior = onSelectZordBehavior,
                    onActivateZordArenaObject = onActivateZordArenaObject,
                )
            } else {
                RangerCommandDeck(
                    state = state,
                    onRangerAttack = onRangerAttack,
                    onRangerMove = onRangerMove,
                    onWeaponAbility = onWeaponAbility,
                    onRangerUltimate = onRangerUltimate,
                    onUnleashCombo = onUnleashCombo,
                    onCallZordStrike = onCallZordStrike,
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
    onCallZordStrike: () -> Unit,
) {
    val activeUnit = state.allies.getOrNull(state.activeAllyIndex)
    val rangerDef = activeUnit?.let { GameCatalog.getRanger(it.id) }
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

    var inspectedMove by remember { mutableStateOf<InspectedMoveInfo?>(null) }
    var showEnemyIntelDialog by remember { mutableStateOf(false) }

    val targetEnemy = state.enemies.getOrNull(state.selectedTargetIndex)?.takeIf { it.isAlive }
        ?: state.enemies.firstOrNull { it.isAlive }
    val hasCombatLockdown = activeUnit?.statuses?.any { it.type == StatusEffectType.COMBAT_LOCKDOWN } == true
    val weaponLevel = activeUnit?.weaponLevel ?: 1
    val weaponAbility = activeUnit?.let { WeaponOverhaulCatalog.weaponAbilityFor(it.id) }
    val weaponAbilityUnlocked = WeaponOverhaulCatalog.isWeaponAbilityUnlocked(weaponLevel)
    val weaponAbilityCd = activeUnit?.weaponAbilityCooldown ?: 0
    val ultimateDef = activeUnit?.let { WeaponOverhaulCatalog.ultimateFor(it.id) }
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
        color = CommandDeck,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (state.isPlayerTurn) DragonEmerald.copy(alpha = 0.7f) else RangerCrimson.copy(alpha = 0.55f),
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            // Integrated Active Ranger Portrait + EP Meter + Enemy Intel + Combo Gauge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                if (activeUnit != null) {
                    if (activeUnit.isZord) {
                        ZordPixelPortraitThumbnail(
                            zordId = activeUnit.id,
                            zordName = activeUnit.name,
                            primaryColor = activeUnit.primaryColor,
                            accentColor = if (state.isPlayerTurn) activeUnit.accentColor else BorderSteel,
                            formId = activeUnit.zordFormId,
                            size = 40.dp,
                        )
                    } else {
                        RangerPortraitThumbnail(
                            rangerId = activeUnit.id,
                            rangerName = activeUnit.name,
                            accentColor = if (state.isPlayerTurn) activeUnit.primaryColor else BorderSteel,
                            size = 40.dp,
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
                            text = "$currentEp EP",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RangerYellow,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { epProgress },
                        color = RangerYellow,
                        trackColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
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

                // Combo Resonance Pill -> Transforms into pulsing UNLEASH button at 100%
                val comboTierTag = state.activeCombo.comboTier?.shortLabel ?: "PAIR"
                if (state.comboGauge >= 100) {
                    val comboColor by animateColorAsState(
                        targetValue = state.activeCombo.primaryColor,
                        label = "comboColor",
                    )
                    Button(
                        onClick = onUnleashCombo,
                        enabled = canAct,
                        colors = ButtonDefaults.buttonColors(containerColor = comboColor),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .graphicsLayer {
                                scaleX = comboScale
                                scaleY = comboScale
                            }
                            .testTag("unleash_combo_button"),
                    ) {
                        RetroAbilityIcon(
                            abilityName = state.activeCombo.name,
                            size = 18.dp,
                            tintOverride = Color.White,
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Column {
                            Text(
                                text = "$comboTierTag!",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                lineHeight = 11.sp,
                            )
                            Text(
                                text = "COMBO",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = MorphinGold,
                                lineHeight = 9.sp,
                            )
                        }
                    }
                } else {
                    Surface(
                        color = SteelSurface,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.width(86.dp),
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
                                    text = comboTierTag,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CyberCyan,
                                )
                                Text(
                                    text = "${state.comboGauge}%",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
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
            }

            if (state.activePassives.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    state.activePassives.take(3).forEach { passive ->
                        Surface(
                            color = passive.accentColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, passive.accentColor.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = passive.title,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = passive.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            // 3 Core Moves (2 bespoke core moves + Slot 2 Unique Grid Power) + Independent Weapon Ability
            if (activeMoves.size >= 3) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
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
                                .weight(1.08f)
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
                                .weight(0.92f)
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

    inspectedMove?.let { moveInfo ->
        CombatMoveInspectDialog(
            info = moveInfo,
            onDismiss = { inspectedMove = null },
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
    onSelectZordBehavior: (ZordCombatBehavior) -> Unit = {},
    onActivateZordArenaObject: () -> Unit = {},
) {
    val activeZord = state.allies.firstOrNull()
    val zordDef = activeZord?.let { GameCatalog.getZord(it.id) }
    val comboDef = activeZord?.let { ZordCombinationCatalog.getCombination(it.id) }
    val profile = remember(activeZord?.id) {
        ZordCombatReworkCatalog.profileFor(activeZord?.id ?: "zord_dino_megazord")
    }
    val zordAccentColor = zordDef?.color ?: comboDef?.primaryColor ?: MorphinGold
    val charge = activeZord?.ep ?: 0
    val maxCharge = (activeZord?.maxEp ?: profile.maxEnergy).coerceAtLeast(1)
    val canAct = state.isPlayerTurn && !state.isAnimating && state.result == null
    val activeBehavior = activeZord?.activeBehavior ?: profile.defaultBehavior
    val allowedBehaviors = activeZord?.allowedBehaviors ?: profile.allowedBehaviors
    val matchup = ZordBehaviorMatrix.evaluate(activeBehavior, state.enemyTelegraphedBehavior)
    val targetBoss = state.enemies.getOrNull(state.selectedTargetIndex)?.takeIf { it.isAlive }
        ?: state.enemies.firstOrNull { it.isAlive }

    val reactorProgress by animateFloatAsState(
        targetValue = (charge / maxCharge.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "zordReactorBar",
    )

    var inspectedMove by remember { mutableStateOf<InspectedMoveInfo?>(null) }

    Surface(
        color = CommandDeck,
        border = BorderStroke(
            width = 1.6.dp,
            color = if (state.isPlayerTurn) MorphinGold.copy(alpha = 0.9f) else RangerCrimson.copy(alpha = 0.6f),
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zord_cockpit_hud"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // 1. Mechanical Cockpit Frame Header + Separate Energy Bar + Enemy Telegraph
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
                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, matchup.accentColor),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "FOE ${state.enemyTelegraphedBehavior.shortLabel} • ${matchup.shortBadge}",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = matchup.accentColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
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
                            if (profile.isMegazord) "MEGAZORD (3 BEHAVIORS)" else "INDIVIDUAL (2/3 BEHAVIORS)"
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
            }

            // 2. RPS Behavior Switcher (Assault > Disrupt > Guard > Assault)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ZordCombatBehavior.entries.forEach { behavior ->
                    val isAllowed = behavior in allowedBehaviors
                    val isSelected = behavior == activeBehavior
                    val isSpec = profile.isMegazord && behavior == profile.specializationBehavior
                    val previewOutcome = ZordBehaviorMatrix.evaluate(behavior, state.enemyTelegraphedBehavior)
                    val borderColor = when {
                        !isAllowed -> BorderSteel.copy(alpha = 0.35f)
                        isSelected -> behavior.accentColor
                        else -> BorderSteel
                    }
                    Surface(
                        color = when {
                            !isAllowed -> ObsidianVoid.copy(alpha = 0.45f)
                            isSelected -> behavior.accentColor.copy(alpha = 0.22f)
                            else -> SteelSurface
                        },
                        border = BorderStroke(if (isSelected) 1.6.dp else 1.dp, borderColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = canAct) { onSelectZordBehavior(behavior) }
                            .testTag("zord_behavior_${behavior.name.lowercase()}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                if (!isAllowed) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "${behavior.label} unavailable",
                                        tint = TextMuted,
                                        modifier = Modifier.size(11.dp),
                                    )
                                }
                                Text(
                                    text = behavior.label.uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when {
                                        !isAllowed -> TextMuted
                                        isSelected -> behavior.accentColor
                                        else -> TextPrimary
                                    },
                                    maxLines = 1,
                                )
                            }
                            Text(
                                text = when {
                                    !isAllowed -> "LOCKED"
                                    isSpec -> "+10% • ${previewOutcome.shortBadge.take(3)}"
                                    else -> when (previewOutcome) {
                                        BehaviorMatchupOutcome.ADVANTAGE -> "COUNTERS!"
                                        BehaviorMatchupOutcome.NEUTRAL -> "EVEN"
                                        BehaviorMatchupOutcome.DISADVANTAGE -> "WEAK VS"
                                    }
                                },
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!isAllowed) TextMuted else previewOutcome.accentColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (!profile.isMegazord && !profile.missingBehaviorReason.isNullOrBlank()) {
                Text(
                    text = profile.missingBehaviorReason,
                    fontSize = 8.5.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // 3. Battle-Only Component Condition Strip (100% Ephemeral, Zero Persistent Repairs)
            val comps = activeZord?.battleComponents.orEmpty()
            if (comps.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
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
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Build,
                                    contentDescription = "${comp.name} ${comp.integrity}%",
                                    tint = comp.condition.accentColor,
                                    modifier = Modifier.size(10.dp),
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

            // 5. Offensive / Command Action Deck:
            //    - Individual Zords: Strictly 2 offensive abilities (Primary 0 EN, Signature 40 EN)
            //    - Combined Megazords & Rank-100 Combos: 4-category menu (Physical, Special, Defense, Finisher)
            if (!profile.isMegazord) {
                val primaryMove = profile.individualMoves.getOrNull(0)
                val signatureMove = profile.individualMoves.getOrNull(1)
                val sigCost = signatureMove?.energyCost ?: 40
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SkillActionButton(
                        title = primaryMove?.name ?: "Primary Attack",
                        costBadge = "+${primaryMove?.baseEnergyGain ?: 20} EN",
                        tacticalHint = "${primaryMove?.multiplier ?: 1.15f}x • RPS GAIN",
                        enabled = canAct,
                        accentColor = DragonEmerald,
                        onClick = { onZordAction("primary") },
                        onInspect = {
                            if (primaryMove != null) {
                                inspectedMove = InspectedMoveInfo.ReworkedZordMove(
                                    title = primaryMove.name,
                                    subtitle = "INDIVIDUAL PRIMARY ATTACK",
                                    costText = "0 EN (Generates +${primaryMove.baseEnergyGain} + RPS Bonus EN)",
                                    powerText = "${primaryMove.multiplier}x Zord ATK",
                                    effectSummary = if (primaryMove.breaksGuard) "Armor Break" else "Direct Strike",
                                    description = primaryMove.description,
                                    accentColor = DragonEmerald,
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("zord_primary_button"),
                    )
                    SkillActionButton(
                        title = signatureMove?.name ?: "Signature Attack",
                        costBadge = "$sigCost EN",
                        tacticalHint = "${signatureMove?.multiplier ?: 2.15f}x • SIGNATURE",
                        enabled = canAct && charge >= sigCost,
                        accentColor = RangerCrimson,
                        onClick = { onZordAction("signature") },
                        onInspect = {
                            if (signatureMove != null) {
                                inspectedMove = InspectedMoveInfo.ReworkedZordMove(
                                    title = signatureMove.name,
                                    subtitle = "INDIVIDUAL SIGNATURE ATTACK",
                                    costText = "Costs $sigCost / $maxCharge EN",
                                    powerText = "${signatureMove.multiplier}x Zord ATK",
                                    effectSummary = buildString {
                                        if (signatureMove.breaksGuard) append("Breaks Guard")
                                        if (signatureMove.inflictsBurn) {
                                            if (isNotEmpty()) append(" • ")
                                            append("Inflicts Burn")
                                        }
                                        if (isEmpty()) append("Heavy Burst")
                                    },
                                    description = signatureMove.description,
                                    accentColor = RangerCrimson,
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("zord_signature_button"),
                    )
                }
            } else {
                val physicalMove = profile.megazordMoves[MegazordActionCategory.PHYSICAL_ATTACK]
                val specialMove = profile.megazordMoves[MegazordActionCategory.SPECIAL_ATTACK]
                val defenseMove = profile.megazordMoves[MegazordActionCategory.DEFENSE]
                val finisherMove = profile.megazordMoves[MegazordActionCategory.FINISHER]

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SkillActionButton(
                            title = physicalMove?.name ?: "Physical Attack",
                            costBadge = "+${MegazordActionCategory.PHYSICAL_ATTACK.baseEnergyGain} EN",
                            tacticalHint = "PHYSICAL • ${physicalMove?.multiplier ?: 1.25f}x",
                            enabled = canAct,
                            accentColor = DragonEmerald,
                            onClick = { onZordAction("physical") },
                            onInspect = {
                                if (physicalMove != null) {
                                    inspectedMove = InspectedMoveInfo.ReworkedZordMove(
                                        title = physicalMove.name,
                                        subtitle = "MEGAZORD PHYSICAL ATTACK",
                                        costText = "0 EN (Generates +${MegazordActionCategory.PHYSICAL_ATTACK.baseEnergyGain} + RPS Bonus EN)",
                                        powerText = "${physicalMove.multiplier}x Zord ATK",
                                        effectSummary = "Breaks Guard • Builds Boss Stagger",
                                        description = physicalMove.description,
                                        accentColor = DragonEmerald,
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("zord_physical_button"),
                        )
                        SkillActionButton(
                            title = specialMove?.name ?: "Special Attack",
                            costBadge = "${MegazordActionCategory.SPECIAL_ATTACK.energyCost} EN",
                            tacticalHint = "SPECIAL • BURN ${specialMove?.multiplier ?: 2.15f}x",
                            enabled = canAct && charge >= MegazordActionCategory.SPECIAL_ATTACK.energyCost,
                            accentColor = RangerCrimson,
                            onClick = { onZordAction("special") },
                            onInspect = {
                                if (specialMove != null) {
                                    inspectedMove = InspectedMoveInfo.ReworkedZordMove(
                                        title = specialMove.name,
                                        subtitle = "MEGAZORD SPECIAL ATTACK",
                                        costText = "Costs ${MegazordActionCategory.SPECIAL_ATTACK.energyCost} / $maxCharge EN",
                                        powerText = "${specialMove.multiplier}x Zord ATK",
                                        effectSummary = "Breaks Guard • Inflicts Burn",
                                        description = specialMove.description,
                                        accentColor = RangerCrimson,
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("zord_beam_button"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SkillActionButton(
                            title = defenseMove?.name ?: "Defense Systems",
                            costBadge = "${MegazordActionCategory.DEFENSE.energyCost} EN",
                            tacticalHint = "SHIELD + STABILIZE",
                            enabled = canAct && charge >= MegazordActionCategory.DEFENSE.energyCost,
                            accentColor = CyberCyan,
                            onClick = { onZordAction("defense") },
                            onInspect = {
                                if (defenseMove != null) {
                                    inspectedMove = InspectedMoveInfo.ReworkedZordMove(
                                        title = defenseMove.name,
                                        subtitle = "MEGAZORD DEFENSE SYSTEMS",
                                        costText = "Costs ${MegazordActionCategory.DEFENSE.energyCost} EN (Returns +${MegazordActionCategory.DEFENSE.baseEnergyGain} on Advantage)",
                                        powerText = "+24% Max HP Barrier + Bracing",
                                        effectSummary = "Stabilizes Stressed Components (+24%) & Counters",
                                        description = defenseMove.description,
                                        accentColor = CyberCyan,
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("zord_defense_button"),
                        )
                        SkillActionButton(
                            title = finisherMove?.name ?: "Megazord Finisher",
                            costBadge = "${MegazordActionCategory.FINISHER.energyCost} EN",
                            tacticalHint = "FINISHER • ${finisherMove?.multiplier ?: 3.5f}x",
                            enabled = canAct && charge >= MegazordActionCategory.FINISHER.energyCost,
                            accentColor = MorphinGold,
                            onClick = { onZordAction("finisher") },
                            onInspect = {
                                if (finisherMove != null) {
                                    inspectedMove = InspectedMoveInfo.ReworkedZordMove(
                                        title = finisherMove.name,
                                        subtitle = "MEGAZORD FINISHER",
                                        costText = "Costs ${MegazordActionCategory.FINISHER.energyCost} / $maxCharge EN",
                                        powerText = "${finisherMove.multiplier}x Zord ATK",
                                        effectSummary = "Colossal Finisher • Heavy Stagger & Burn",
                                        description = finisherMove.description,
                                        accentColor = MorphinGold,
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("zord_finisher_button"),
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
        move.statusEffect?.let { add(it.shortCode) }
    }
    return parts.take(3).joinToString(" • ")
}

private fun rangerSkillTacticalHint(skill: RangerSkill?): String {
    if (skill == null) return "STRIKE"
    val parts = buildList {
        if (skill.isAoe) add("ALL FOES")
        if (skill.healTeamPercent > 0f) add("HEAL")
        skill.statusEffect?.let { add(it.shortCode) }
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
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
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
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RetroAbilityIconBadge(
                abilityName = move.name,
                enabled = enabled,
                accentOverride = accentColor,
                badgeSize = 26.dp,
                iconSize = 15.dp,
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
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "R$moveRank",
                        fontSize = 9.sp,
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
                        text = if (teamSynergyLive) {
                            "$tacticalHint • $teamBadgeCode AFFIX ACTIVE!"
                        } else {
                            tacticalHint
                        },
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (teamSynergyLive) MorphinGold else if (enabled) CyberCyan else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = costBadge,
                        fontSize = 9.sp,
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
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(12.dp))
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
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            RetroAbilityIconBadge(
                abilityName = move.name,
                enabled = enabled,
                accentOverride = accentColor,
                badgeSize = 26.dp,
                iconSize = 15.dp,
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
                        text = move.name,
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (moveRank > 1) {
                        Text(
                            text = "R$moveRank",
                            fontSize = 9.sp,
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
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (enabled) CyberCyan else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = costBadge,
                        fontSize = 9.sp,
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
    return when {
        skill.breaksGuard && skill.inflictsBurn -> "BREAK • BURN"
        skill.breaksGuard -> "GUARD BREAK"
        skill.inflictsBurn -> "BURN • ${skill.multiplier}x"
        else -> "${skill.multiplier}x DMG"
    }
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
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(84.dp)
            .clip(RoundedCornerShape(12.dp))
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                RetroAbilityIconBadge(
                    abilityName = title,
                    enabled = enabled,
                    accentOverride = accentColor,
                    badgeSize = 24.dp,
                    iconSize = 14.dp,
                )
                Text(
                    text = costBadge,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (enabled) accentColor else TextSecondary.copy(alpha = 0.5f),
                    maxLines = 1,
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontSize = 11.sp,
                lineHeight = 12.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Surface(
                color = if (enabled) accentColor.copy(alpha = 0.16f) else ObsidianVoid.copy(alpha = 0.35f),
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    text = tacticalHint,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (enabled) CyberCyan else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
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
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(12.dp))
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
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                color = if (enabled) accentColor.copy(alpha = 0.22f) else ObsidianVoid.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, if (enabled) accentColor else BorderSteel),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(26.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (locked) Icons.Filled.Lock else Icons.Filled.FlashOn,
                        contentDescription = abilityName,
                        tint = if (enabled) accentColor else TextMuted,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = abilityName,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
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
        shape = RoundedCornerShape(11.dp),
        modifier = modifier
            .height(44.dp)
            .graphicsLayer {
                scaleX = pulseScale
                scaleY = pulseScale
            }
            .clip(RoundedCornerShape(11.dp))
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
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (!unlocked) Icons.Filled.Lock else Icons.Filled.AutoAwesome,
                contentDescription = "Ranger Ultimate",
                tint = if (ready) MorphinGold else if (unlocked) accentColor else TextMuted,
                modifier = Modifier.size(18.dp),
            )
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
                        HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))
                        InspectStatRow(label = "Energy", value = info.costText, valueColor = MorphinGold)
                        InspectStatRow(label = "Power Scaling", value = info.powerText, valueColor = CyberCyan)
                        InspectStatRow(label = "Tactical Effect", value = info.effectSummary, valueColor = DragonEmerald)
                        Text(
                            text = info.description,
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
                .widthIn(max = 480.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 12.dp),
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

                if (summary.mode == BattleMode.MISSION && summary.victory && summary.starsEarned > 0) {
                    Surface(
                        color = CommandDeck,
                        shape = com.example.ui.theme.ArcadePixelShapeSmall,
                        border = BorderStroke(1.5.dp, MorphinGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("battle_result_stars"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                (1..3).forEach { starIndex ->
                                    val earned = starIndex <= summary.starsEarned
                                    Icon(
                                        imageVector = if (earned) Icons.Filled.Star else Icons.Filled.StarBorder,
                                        contentDescription = if (earned) "Star $starIndex earned" else "Star $starIndex unearned",
                                        tint = if (earned) MorphinGold else BorderSteel,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                            if (summary.starCriteriaText.isNotBlank()) {
                                Text(
                                    text = summary.starCriteriaText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphinGold,
                                    textAlign = TextAlign.Center,
                                )
                            }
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
                        if (summary.alloysEarned > 0) RewardLine("Zord X-A Alloys", "+${summary.alloysEarned}")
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
                                Text(
                                    text = "• ${weakness.label} (${weakness.counterplayHint})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DragonEmerald,
                                    fontWeight = FontWeight.Bold,
                                )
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

                if (enemy.statuses.isNotEmpty()) {
                    Text(
                        text = "ACTIVE EFFECTS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberCyan,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        enemy.statuses.take(4).forEach { st ->
                            Surface(
                                color = if (st.type.isBeneficial) DragonEmerald.copy(alpha = 0.16f) else RangerCrimson.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, if (st.type.isBeneficial) DragonEmerald else RangerCrimson),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = "${st.type.shortCode} ${st.turnsRemaining}T",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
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

