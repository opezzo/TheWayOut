package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.combat.battlefield.BattlefieldCameraAndProjection
import com.example.combat.AbilityFrameAnimationPlaceholder
import com.example.combat.BattleMode
import com.example.combat.BattleResultOverlay
import com.example.combat.BattleState
import com.example.combat.CombatStageCanvas
import com.example.combat.RangerCommandDeck
import com.example.combat.TurnQueueEntry
import com.example.combat.UltimateCinematicOverlay
import com.example.combat.ZordCommandDeck
import com.example.combat.rememberCombatImpactState
import com.example.model.ActMissionDef
import com.example.model.AttackCategory
import com.example.model.ComicSceneDef
import com.example.model.MissionDef
import com.example.model.MoveRange
import com.example.model.SpecialOpsDifficulty
import com.example.model.SpecialOpsMissionDef
import com.example.model.StatusEffectType
import com.example.model.StoryDifficulty
import com.example.model.WeaponOverhaulCatalog
import com.example.model.ZordAttackType
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordMoveSlotRole
import com.example.ui.components.StatusEffectIconBadge
import com.example.ui.state.CombatHubUiTempState
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.CombatViewModel
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.delay

/**
 * Combat Hub Shell rendered on [com.example.CombatRoute]: displays the full-screen
 * Morphin Grid Campaign World Map and Special Ops mission roster.
 */
@Composable
fun CombatScreen(
    data: GameDashboardData,
    onLaunchMission: (MissionDef, StoryDifficulty) -> Unit,
    onLaunchActMission: (ActMissionDef, StoryDifficulty) -> Unit = { m, d -> onLaunchMission(m.toMissionDef(), d) },
    onSelectDifficulty: (String, StoryDifficulty) -> Unit = { _, _ -> },
    onClaimChapterChest: (String) -> Unit,
    onClaimAllChapterChests: (String) -> Unit = {},
    onClaimActMilestone: (String, String) -> Unit = { _, _ -> },
    onClaimActChallenge: (String, String) -> Unit = { _, _ -> },
    onClaimActMastery: (String) -> Unit = {},
    onReplayCutscene: (ComicSceneDef) -> Unit = {},
    onClaimDailyMission: (String) -> Unit = {},
    onClaimDailyBonusCrate: () -> Unit = {},
    onClaimAllDailyRewards: () -> Unit = {},
    onLaunchSpecialOps: (SpecialOpsMissionDef, SpecialOpsDifficulty) -> Unit = { _, _ -> },
    onLaunchEndlessArena: (com.example.model.EndlessArenaKind) -> Unit = {},
    onClaimSpecialOpsChallenge: (String) -> Unit = {},
    onPurchaseSpecialOpsShopItem: (String) -> Unit = {},
    combatHubSession: CombatHubUiTempState? = null,
    onUpdateCombatHubSession: ((CombatHubUiTempState) -> CombatHubUiTempState) -> Unit = {},
) {
    BattleHubScreen(
        data = data,
        onLaunchMission = onLaunchMission,
        onLaunchActMission = onLaunchActMission,
        onSelectDifficulty = onSelectDifficulty,
        onClaimChapterChest = onClaimChapterChest,
        onClaimAllChapterChests = onClaimAllChapterChests,
        onClaimActMilestone = onClaimActMilestone,
        onClaimActChallenge = onClaimActChallenge,
        onClaimActMastery = onClaimActMastery,
        onReplayCutscene = onReplayCutscene,
        onClaimDailyMission = onClaimDailyMission,
        onClaimDailyBonusCrate = onClaimDailyBonusCrate,
        onClaimAllDailyRewards = onClaimAllDailyRewards,
        onLaunchSpecialOps = onLaunchSpecialOps,
        onLaunchEndlessArena = onLaunchEndlessArena,
        onClaimSpecialOpsChallenge = onClaimSpecialOpsChallenge,
        onPurchaseSpecialOpsShopItem = onPurchaseSpecialOpsShopItem,
        combatHubSession = combatHubSession,
        onUpdateCombatHubSession = onUpdateCombatHubSession,
    )
}

/**
 * Full-screen Active Combat Shell rendered while a turn-based battle is running.
 * Streamlined into 4 clean zones:
 * 1. Compact Header Bar (Retreat, Mission Title, Countdown Timer, Auto)
 * 2. Active Turn Spotlight Banner + Portrait Turn-Order Queue
 * 3. Expansive Animated Battlefield Stage (Articulated Sprites, Spatial Unit Plates, Direct Tap-to-Target)
 * 4. Focused Tactical Command Dock (Active Ranger Portrait, EP, Combo, & 3 Ability Cards)
 */
@Composable
fun ActiveCombatScreen(
    state: BattleState,
    turnQueue: List<TurnQueueEntry>,
    onSelectEnemy: (Int) -> Unit,
    onSelectAlly: (Int) -> Unit = {},
    onSelectEnvObject: (String) -> Unit = {},
    onInteractLivingEnvObject: (String) -> Unit = {},
    onTriggerBossMechanic: (String?, com.example.model.ZeoSignatureMechanic?, String?) -> Unit = { _, _, _ -> },
    onCounterBattleBomb: (Boolean) -> Unit = {},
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
    onTriggerModeChange: () -> Unit = {},
    onTriggerModeChangeForm: (String) -> Unit = { _ -> onTriggerModeChange() },
    onZordAttack: (ZordAttackType) -> Unit,
    onZordAction: (String) -> Unit = { actionKey ->
        when (actionKey.lowercase()) {
            "signature", "special", "beam" -> onZordAttack(ZordAttackType.BEAM_CANNON)
            "finisher" -> onZordAttack(ZordAttackType.MEGAZORD_FINISHER)
            else -> onZordAttack(ZordAttackType.PHYSICAL_STRIKE)
        }
    },
    onActivateZordArenaObject: () -> Unit = {},
    onSelectActiveZordAlly: (Int) -> Unit = {},
    onTriggerZordFusion: () -> Unit = {},
    onSeparateFusedZord: () -> Unit = {},
    onPerformMultiZordCombo: () -> Unit = {},
    onPerformMultiZordComboById: (String) -> Unit = { onPerformMultiZordCombo() },
    onDeployCarrierZord: () -> Unit = {},
    onRetreatCarrierDeployedZord: () -> Unit = {},
    onPerformCarrierAssistedUltimate: () -> Unit = {},
    onDismissWeaknessNotification: (Long) -> Unit = {},
    onToggleAuto: () -> Unit,
    onCycleCombatSpeed: () -> Unit = {},
    onTurnTimeout: () -> Unit,
    onExitBattle: () -> Unit,
    onSelectEndlessArenaPerk: (String) -> Unit = {},
    onRetreatEndlessArena: () -> Unit = {},
    onOpenDungeonMap: (() -> Unit)? = null,
    onNextTowerFloor: (() -> Unit)? = null,
    isAdvancingTowerFloor: Boolean = false,
    towerAdvanceError: String? = null,
    showLegacyResultOverlay: Boolean = false,
    turnDurationSeconds: Int = CombatViewModel.DEFAULT_TURN_TIMER_SECONDS,
    screenShakeEnabled: Boolean = true,
) {
    BackHandler {
        if (state.endlessArenaKind != null && state.result == null) {
            onRetreatEndlessArena()
        } else {
            onExitBattle()
        }
    }

    val isGridDungeon = state.mode == BattleMode.GRID_DUNGEON
    val isAwaitingPerkChoice = state.endlessPendingPerkChoices.isNotEmpty()
    val totalTurnMs = remember(turnDurationSeconds) { turnDurationSeconds.coerceAtLeast(3) * 1000L }
    var remainingTurnMs by remember { mutableLongStateOf(totalTurnMs) }
    var isMoveInfoOpen by remember { mutableStateOf(false) }
    var isIntelMenuOpen by remember { mutableStateOf(false) }
    var isComboMenuOpen by remember { mutableStateOf(false) }
    var isMoveTrayCollapsed by remember(state.mode) { mutableStateOf(false) }
    val isInfoOrIntelOpen = isMoveInfoOpen || isIntelMenuOpen || isComboMenuOpen || isAwaitingPerkChoice

    LaunchedEffect(state.turnNumber, state.activeAllyIndex, state.inZordPhase, state.isPlayerTurn) {
        remainingTurnMs = totalTurnMs
        isMoveInfoOpen = false
        isComboMenuOpen = false
    }

    val isTimerTicking = state.isPlayerTurn &&
        !state.isAnimating &&
        !state.autoBattle &&
        state.result == null &&
        !isInfoOrIntelOpen &&
        !isGridDungeon
    LaunchedEffect(
        isTimerTicking,
        state.turnNumber,
        state.activeAllyIndex,
        state.inZordPhase,
    ) {
        if (!isTimerTicking) return@LaunchedEffect
        val tickMs = 100L
        while (remainingTurnMs > 0L) {
            delay(tickMs)
            remainingTurnMs = (remainingTurnMs - tickMs).coerceAtLeast(0L)
        }
        onTurnTimeout()
    }

    val activeVfx = state.activeVfx
    val impactState = rememberCombatImpactState(
        triggerId = activeVfx?.id,
        kind = activeVfx?.kind,
        isCrit = activeVfx?.isCrit == true,
        accentColor = activeVfx?.primaryColor ?: MorphinGold,
        screenShakeEnabled = screenShakeEnabled,
        speedMultiplier = state.combatSpeedMultiplier,
    )

    LaunchedEffect(state.autoBattle, state.isPlayerTurn, state.isAnimating, state.result, isInfoOrIntelOpen, state.combatSpeedMultiplier) {
        if (state.autoBattle && state.isPlayerTurn && !state.isAnimating && state.result == null && !isInfoOrIntelOpen) {
            delay(com.example.combat.CombatPacing.autoBattlePauseMs(state.combatSpeedMultiplier))
            if (state.inZordPhase) {
                val zord = state.allies.getOrNull(state.activeAllyIndex)?.takeIf { it.isAlive }
                    ?: state.allies.firstOrNull { it.isAlive }
                    ?: state.allies.firstOrNull()
                val profile = zord?.let { ZordCombatReworkCatalog.profileFor(it.id, it.zordFormId) }
                val zordEp = zord?.ep ?: 0
                val zordModeSpec = zord?.let { com.example.model.ZordModeChangeCatalog.specFor(it.id) }
                val canZordModeChange = zord != null &&
                    zordModeSpec != null &&
                    zord.modeChangeCharge >= zordModeSpec.maxCharge &&
                    !zord.isModeChanged
                if (canZordModeChange) {
                    onTriggerModeChange()
                } else if (profile != null) {
                    val activeMoves = zord?.zordMoves?.takeIf { it.isNotEmpty() } ?: profile.moves
                    val affordable = activeMoves.filter { zordEp >= it.energyCost }
                    val lowHp = zord != null && zord.hp < (zord.maxHp * 0.45f)
                    val chosenMove = affordable.firstOrNull { it.role == ZordMoveSlotRole.FINISHER }
                        ?: (if (lowHp) affordable.firstOrNull { it.role == ZordMoveSlotRole.DEFENSE } else null)
                        ?: affordable.firstOrNull {
                            it.role == ZordMoveSlotRole.SIGNATURE || it.role == ZordMoveSlotRole.SPECIAL
                        }
                        ?: affordable.firstOrNull { it.role != ZordMoveSlotRole.DEFENSE }
                        ?: affordable.firstOrNull()
                        ?: activeMoves.firstOrNull()
                    if (chosenMove != null) {
                        onZordAction(chosenMove.actionKey)
                    }
                }
            } else {
                val active = state.allies.getOrNull(state.activeAllyIndex)
                val ep = active?.ep ?: 0
                val stars = active?.unlockedStars ?: 1
                val moves = active?.moves.orEmpty()
                val weaponLevel = active?.weaponLevel ?: 1
                val lockedDown = active?.statuses?.any { it.type == StatusEffectType.COMBAT_LOCKDOWN } == true
                val canModeChange = active != null &&
                    !active.isModeChanged &&
                    active.modeChangeUnlocked &&
                    active.modeChangeCharge >= 100 &&
                    com.example.model.RangerModeChangeCatalog.specFor(active.id) != null
                if (canModeChange) {
                    onTriggerModeChange()
                } else if (active != null &&
                    WeaponOverhaulCatalog.isUltimateUnlocked(weaponLevel) &&
                    active.ultimateEnergy >= 100
                ) {
                    onRangerUltimate()
                } else if (state.comboGauge >= 100) {
                    onUnleashCombo()
                } else if (active != null &&
                    !lockedDown &&
                    WeaponOverhaulCatalog.isWeaponAbilityUnlocked(weaponLevel) &&
                    active.weaponAbilityCooldown == 0
                ) {
                    onWeaponAbility()
                } else if (moves.size >= 3) {
                    val bestSlot = (2 downTo 0).firstOrNull { idx ->
                        val m = moves[idx]
                        val blockedByLock = m.isGridPower && lockedDown
                        !blockedByLock && stars >= m.unlockStars && ep >= m.epCost
                    } ?: 0
                    onRangerMove(bestSlot)
                } else {
                    when {
                        ep >= 40 -> onRangerAttack(AttackCategory.SPECIAL)
                        ep >= 20 -> onRangerAttack(AttackCategory.MELEE)
                        else -> onRangerAttack(AttackCategory.PHYSICAL)
                    }
                }
            }
        }
    }

    val phaseLabel = when {
        state.inZordPhase && state.mode == BattleMode.CLAN_RAID -> "ZORD RAID • ${state.zordTurnsRemaining} LEFT"
        state.inZordPhase && state.isPlayerTurn -> "MEGAZORD TURN"
        state.isPlayerTurn -> "YOUR TURN"
        else -> "ENEMY TURN"
    }
    val phaseColor = when {
        !state.isPlayerTurn -> RangerCrimson
        state.inZordPhase -> MorphinGold
        else -> DragonEmerald
    }
    val timerOverride = when {
        state.result != null -> "DONE"
        state.autoBattle -> "AUTO"
        !state.isPlayerTurn -> "FOE"
        state.isAnimating -> "HIT"
        else -> null
    }

    val baseDensity = LocalDensity.current
    val battleZoomedOutDensity = remember(baseDensity) {
        Density(
            density = baseDensity.density * BattlefieldCameraAndProjection.BATTLEFIELD_ZOOM_OUT_FACTOR,
            fontScale = baseDensity.fontScale,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        CompositionLocalProvider(LocalDensity provides battleZoomedOutDensity) {
        Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 800.dp)
                .align(Alignment.Center)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            // 1. Slim Top Navigation & Controls Bar (keeps stage visually central)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                IconButton(
                    onClick = {
                        if (state.endlessArenaKind != null && state.result == null) {
                            onRetreatEndlessArena()
                        } else {
                            onExitBattle()
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("battle_exit_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (state.endlessArenaKind != null) "Extract and finalize run" else "Retreat from battle",
                        tint = TextPrimary,
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val activeHasAllySupport = state.allies.getOrNull(state.activeAllyIndex)
                        ?.moves?.any { it.isSupport && it.range == MoveRange.ALLY_SINGLE } == true
                    val diffTag = if (state.mode == BattleMode.MISSION && state.storyDifficulty != StoryDifficulty.NORMAL) {
                        "${state.storyDifficulty.label.uppercase()} • "
                    } else {
                        ""
                    }
                    val headerSubtitle = when {
                        state.isExpertHiddenZordPhase -> "HIDDEN ZORD BOSS • SERPENTERA ECLIPSE"
                        state.mode == BattleMode.GRID_DUNGEON -> {
                            val coordPart = state.dungeonRoomCoord.ifBlank { "SECTOR" }
                            val envPart = if (state.dungeonEnvObjects.any { it.isTargetable }) " • TAP FOE OR PROP" else " • TACTICAL ROOM"
                            "SECTOR ${state.dungeonFloorNumber} • [$coordPart]$envPart"
                        }
                        state.mode == BattleMode.BATTLE_TOWER -> {
                            val modText = if (state.activeModifierIds.isNotEmpty()) "${state.activeModifierIds.size}/3 MODS • " else ""
                            "TOWER FL ${state.towerFloor} • $modText${if (state.inZordPhase) "MEGAZORD" else "TAP TARGET"}"
                        }
                        state.inZordPhase -> "${diffTag}MEGAZORD ENGAGEMENT"
                        activeHasAllySupport -> "$diffTag${state.allies.count { it.isAlive }}v${state.enemies.count { it.isAlive }} GRID • TAP ALLY OR ENEMY"
                        else -> "$diffTag${state.allies.count { it.isAlive }}v${state.enemies.count { it.isAlive }} GRID • TAP ENEMY TO TARGET"
                    }
                    Text(
                        text = headerSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = if (state.isExpertHiddenZordPhase) RangerCrimson else MorphinGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (!isGridDungeon) {
                    TurnCountdownHeaderTimer(
                        remainingMs = remainingTurnMs,
                        totalMs = totalTurnMs,
                        isActive = isTimerTicking,
                        statusOverride = timerOverride,
                    )
                } else if (onOpenDungeonMap != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberCyan.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, CyberCyan),
                        onClick = onOpenDungeonMap,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("battle_dungeon_map_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GridOn,
                                contentDescription = "Open Dungeon Map",
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "MAP",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                            )
                        }
                    }
                }

                val speedMult = state.combatSpeedMultiplier.coerceIn(1, 3)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (speedMult > 1) CyberCyan.copy(alpha = 0.24f) else SteelSurface,
                    border = BorderStroke(1.dp, if (speedMult > 1) CyberCyan else BorderSteel),
                    onClick = onCycleCombatSpeed,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("battle_speed_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "${speedMult}×",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (speedMult > 1) CyberCyan else TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (state.autoBattle) MorphinGold else SteelSurface,
                    border = BorderStroke(1.dp, if (state.autoBattle) MorphinGold else BorderSteel),
                    onClick = onToggleAuto,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("battle_auto_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Auto battle",
                            tint = if (state.autoBattle) ObsidianVoid else TextPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (state.autoBattle) "AUTO" else "AUTO",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.autoBattle) ObsidianVoid else TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                }
            }

            // 2. Unmistakable Active Turn Spotlight + Portrait Turn Order Strip
            TurnIndicatorSystem(
                turnNumber = state.turnNumber,
                isPlayerTurn = state.isPlayerTurn,
                inZordPhase = state.inZordPhase,
                phaseLabel = phaseLabel,
                phaseColor = phaseColor,
                turnQueue = turnQueue,
            )

            // 2B. Active Mode Telemetry Strip (Endless Arena Wave/Perks, Master Debuff, Challenge Mods, Black Tiger Megazord)
            val hasTelemetryStrip = state.endlessArenaKind != null ||
                state.activeMasterDebuffName.isNotBlank() ||
                state.isGridDungeonChallengeMode ||
                state.isBlackTigerMegazordActive
            if (hasTelemetryStrip) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("battle_mode_telemetry_strip"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (state.endlessArenaKind != null) {
                        Surface(
                            color = RangerCrimson.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, MorphinGold),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = "WAVE ${state.endlessWaveNumber} • CLEARED ${state.endlessWavesCleared} • PERKS ${state.endlessActivePerkIds.size} • DROPS ${state.endlessEarnedWeaponIds.size}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (state.activeMasterDebuffName.isNotBlank()) {
                        Surface(
                            color = RangerCrimson.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, RangerCrimson),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = "MASTER DEBUFF: ${state.activeMasterDebuffName.uppercase()}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RangerCrimson,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (state.isGridDungeonChallengeMode) {
                        Surface(
                            color = RangerCrimson.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, MorphinGold),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = "CHALLENGE MODE (15,000+ PR) • ${state.challengeModifierIds.size}/3 MODS",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    if (state.isBlackTigerMegazordActive) {
                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, MorphinGold),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "BLACK TIGER MEGAZORD",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // 3. Expansive Central Animated Battlefield Stage with Kinematic Screen Shake & Impact Zoom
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
                    onSelectAlly = { idx ->
                        if (state.inZordPhase) {
                            onSelectActiveZordAlly(idx)
                        } else {
                            onSelectAlly(idx)
                        }
                    },
                    onSelectEnvObject = onSelectEnvObject,
                    onInteractLivingEnvObject = onInteractLivingEnvObject,
                    onTriggerBossMechanic = onTriggerBossMechanic,
                    onCounterBattleBomb = onCounterBattleBomb,
                    isHitStopped = impactState.isHitStopped,
                    modifier = Modifier.fillMaxSize(),
                )

                val animResource = activeVfx?.animationResourceName
                if (activeVfx != null && !animResource.isNullOrBlank()) {
                    AbilityFrameAnimationPlaceholder(
                        triggerKey = activeVfx.id,
                        animationResourceName = animResource,
                        abilityName = activeVfx.abilityName ?: activeVfx.bannerTitle ?: "Ranger Ability",
                        effectType = activeVfx.abilityEffectType,
                        primaryColor = activeVfx.primaryColor,
                        secondaryColor = activeVfx.secondaryColor,
                        isHitStopped = impactState.isHitStopped,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                val activeWeaknessNotif = com.example.combat.WeaknessNotificationQueue.activeHead(state.weaknessNotifications)
                val queuedWeaknessCount = state.weaknessNotifications.size
                LaunchedEffect(activeWeaknessNotif?.id) {
                    val currentNotif = activeWeaknessNotif ?: return@LaunchedEffect
                    delay(com.example.combat.WeaknessNotificationQueue.AUTO_DISMISS_DURATION_MS)
                    onDismissWeaknessNotification(currentNotif.id)
                }
                androidx.compose.animation.AnimatedContent(
                    targetState = activeWeaknessNotif,
                    contentKey = { it?.id },
                    label = "weaknessDiscoveryToast",
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 56.dp, start = 12.dp, end = 12.dp),
                ) { notif ->
                    if (notif != null) {
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.94f),
                            border = BorderStroke(1.4.dp, CyberCyan),
                            shape = RoundedCornerShape(999.dp),
                            shadowElevation = 4.dp,
                            modifier = Modifier.testTag("weakness_discovery_banner"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
                            ) {
                                StatusEffectIconBadge(type = notif.weakness, compact = true)
                                Text(
                                    text = notif.message,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CyberCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (queuedWeaknessCount > 1) {
                                    Surface(
                                        color = CyberCyan.copy(alpha = 0.20f),
                                        border = BorderStroke(0.8.dp, CyberCyan.copy(alpha = 0.85f)),
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier.testTag("weakness_queue_count_badge"),
                                    ) {
                                        Text(
                                            text = "+${queuedWeaknessCount - 1}",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MorphinGold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDismissWeaknessNotification(notif.id) },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("weakness_banner_dismiss_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Dismiss weakness discovery notification",
                                        tint = CyberCyan,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3A-MMB. Diegetic Boss Environmental Mechanisms, Bomb Counterplay & Room Hazard/Reinforcement Telemetry
            val bossMechState = state.machineBossState
            val activeBattleBombs = state.activeBombs.filter { it.isActive }
            val combatHazard = state.roomCombatHazard
            val showHazardBadge = combatHazard != null &&
                combatHazard.state != com.example.combat.CombatHazardState.INACTIVE &&
                combatHazard.state != com.example.combat.CombatHazardState.DISABLED_WEEKLY
            val reinfState = state.reinforcementState
            val showReinfBadge = reinfState.mode != com.example.combat.ReinforcementMode.NONE && reinfState.canSpawnMore
            if (isGridDungeon && (bossMechState != null || activeBattleBombs.isNotEmpty() || showHazardBadge || showReinfBadge)) {
                androidx.compose.foundation.lazy.LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mmb_boss_mechanic_strip"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (bossMechState != null) {
                        item(key = "boss_state_badge") {
                            val isVulnerable = !bossMechState.isBossInvulnerable
                            val badgeColor = if (isVulnerable) DragonEmerald else MorphinGold
                            Surface(
                                color = badgeColor.copy(alpha = 0.20f),
                                border = BorderStroke(1.2.dp, badgeColor.copy(alpha = 0.90f)),
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("mmb_boss_phase_state_badge"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = if (isVulnerable) {
                                            "DAMAGE PHASE • ${bossMechState.damagePhaseTurnsRemaining}T"
                                        } else {
                                            "SHIELDED • ${bossMechState.activePhase.stageTitle.uppercase()}"
                                        },
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = badgeColor,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = if (isVulnerable) {
                                            "Barrier down — strike now!"
                                        } else if (bossMechState.activePhase.requireStrictOrder) {
                                            "Tap stage stations • Seq ${bossMechState.completedConditionIds.size}/${bossMechState.activePhase.requiredConditions.size}"
                                        } else {
                                            "Tap arena machinery above • " + (bossMechState.nextRequiredCondition?.diegeticPrompt ?: "Engage mechanisms")
                                        },
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        if (bossMechState.isBossInvulnerable) {
                            val isSequenceResetNotice = bossMechState.activePhase.requireStrictOrder &&
                                bossMechState.completedConditionIds.isEmpty() &&
                                bossMechState.lastFeedbackMessage.contains("reset", ignoreCase = true)
                            items(
                                count = bossMechState.activePhase.requiredConditions.size,
                                key = { idx -> "boss_cond_${bossMechState.activePhase.requiredConditions[idx].id}" },
                            ) { idx ->
                                val cond = bossMechState.activePhase.requiredConditions[idx]
                                val isDone = cond.id in bossMechState.completedConditionIds
                                val isNextOrdered = bossMechState.activePhase.requireStrictOrder &&
                                    bossMechState.nextRequiredCondition?.id == cond.id
                                val accent = cond.zeoMechanic?.accentColor ?: CyberCyan
                                val canClick = !isDone && state.isPlayerTurn && !state.isAnimating
                                Surface(
                                    onClick = {
                                        if (canClick) {
                                            onTriggerBossMechanic(
                                                cond.id,
                                                cond.zeoMechanic,
                                                cond.signatureTag.ifBlank { null },
                                            )
                                        }
                                    },
                                    enabled = canClick,
                                    color = when {
                                        isDone -> DragonEmerald.copy(alpha = 0.24f)
                                        isSequenceResetNotice && idx == 0 -> RangerCrimson.copy(alpha = 0.24f)
                                        isNextOrdered -> accent.copy(alpha = 0.30f)
                                        else -> SteelSurface.copy(alpha = 0.92f)
                                    },
                                    border = BorderStroke(
                                        width = if (isNextOrdered) 2.dp else 1.dp,
                                        color = when {
                                            isDone -> DragonEmerald
                                            isSequenceResetNotice && idx == 0 -> RangerCrimson
                                            isNextOrdered -> MorphinGold
                                            else -> accent.copy(alpha = 0.85f)
                                        },
                                    ),
                                    shape = RoundedCornerShape(9.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("mmb_boss_mech_${cond.id}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        cond.zeoMechanic?.let { zm ->
                                            com.example.ui.components.ZeoSymbolIcon(
                                                digit = zm.digit,
                                                size = 24.dp,
                                                withMedallionFrame = true,
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.Center) {
                                            Text(
                                                text = if (bossMechState.activePhase.requireStrictOrder) {
                                                    "STEP ${idx + 1}/${bossMechState.activePhase.requiredConditions.size} • ${cond.label.uppercase()}"
                                                } else {
                                                    cond.label.uppercase()
                                                },
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isDone) DragonEmerald else TextPrimary,
                                                maxLines = 1,
                                            )
                                            Text(
                                                text = when {
                                                    isDone -> "LOCKED IN"
                                                    isSequenceResetNotice && idx == 0 -> "SEQUENCE RESET — START #1"
                                                    isNextOrdered -> "NEXT IN SEQUENCE"
                                                    else -> "ACTIVATE"
                                                },
                                                fontSize = 7.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    isDone -> DragonEmerald
                                                    isSequenceResetNotice && idx == 0 -> RangerCrimson
                                                    isNextOrdered -> MorphinGold
                                                    else -> accent
                                                },
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (activeBattleBombs.isNotEmpty()) {
                        item(key = "bomb_defuse") {
                            Surface(
                                onClick = { if (state.isPlayerTurn && !state.isAnimating) onCounterBattleBomb(false) },
                                enabled = state.isPlayerTurn && !state.isAnimating,
                                color = CyberCyan.copy(alpha = 0.20f),
                                border = BorderStroke(1.2.dp, CyberCyan),
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("bomb_defuse_chip"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = "DEFUSE TOY BOMB",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = CyberCyan,
                                    )
                                    Text(
                                        text = "Fuse: ${activeBattleBombs.first().fuseTurnsRemaining}T",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                    )
                                }
                            }
                        }
                        item(key = "bomb_redirect") {
                            Surface(
                                onClick = { if (state.isPlayerTurn && !state.isAnimating) onCounterBattleBomb(true) },
                                enabled = state.isPlayerTurn && !state.isAnimating,
                                color = MorphinGold.copy(alpha = 0.22f),
                                border = BorderStroke(1.2.dp, MorphinGold),
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("bomb_redirect_chip"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = "REDIRECT BOMB",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MorphinGold,
                                    )
                                    Text(
                                        text = "Blast Toy Shield",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                    )
                                }
                            }
                        }
                    }

                    if (showHazardBadge && combatHazard != null) {
                        item(key = "combat_hazard_badge") {
                            val hColor = when (combatHazard.state) {
                                com.example.combat.CombatHazardState.OVERLOADED -> RangerCrimson
                                com.example.combat.CombatHazardState.ACTIVE -> RangerCrimson
                                else -> MorphinGold
                            }
                            Surface(
                                color = hColor.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, hColor.copy(alpha = 0.85f)),
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("mmb_combat_hazard_badge"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = combatHazard.name.uppercase(),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = hColor,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = combatHazard.state.label.uppercase(),
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    if (showReinfBadge) {
                        item(key = "reinf_badge") {
                            Surface(
                                color = RangerCrimson.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, RangerCrimson.copy(alpha = 0.80f)),
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("mmb_reinforcement_badge"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = reinfState.spawnerDisplayName.ifBlank { "REINFORCEMENTS" }.uppercase(),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RangerCrimson,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = "Next Wave: ${reinfState.turnsUntilNextSpawn}T",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3B. Grid Dungeon Room Mechanics / Environmental Targets Quick Selector
            if (isGridDungeon && state.dungeonEnvObjects.isNotEmpty()) {
                androidx.compose.foundation.lazy.LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dungeon_env_targets_strip"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(state.dungeonEnvObjects.size) { idx ->
                        val obj = state.dungeonEnvObjects[idx]
                        val isSelected = state.selectedEnvObjectId == obj.id && obj.isTargetable
                        val statusTag = when {
                            obj.isActivated -> "ACTIVE"
                            obj.isDestroyed -> "DESTROYED"
                            obj.isDisabled -> "DISABLED"
                            !obj.isUnlocked -> "SEALED"
                            obj.kind == com.example.model.DungeonEnvObjectKind.CEILING_TURRET ->
                                "CHG ${obj.chargeProgress}/${obj.chargeRequiredTurns} • ${obj.hp}/${obj.maxHp}"
                            else -> "${obj.hp}/${obj.maxHp}"
                        }
                        val chipColor = when {
                            isSelected -> MorphinGold
                            obj.isActivated -> DragonEmerald
                            obj.isDestroyed || obj.isDisabled -> BorderSteel
                            !obj.isUnlocked -> TextSecondary
                            obj.kind == com.example.model.DungeonEnvObjectKind.CEILING_TURRET && obj.chargeProgress > 0 -> RangerCrimson
                            else -> CyberCyan
                        }
                        Surface(
                            onClick = { if (obj.isTargetable) onSelectEnvObject(obj.id) },
                            enabled = obj.isTargetable,
                            color = if (isSelected) MorphinGold.copy(alpha = 0.22f) else SteelSurface.copy(alpha = 0.90f),
                            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, chipColor.copy(alpha = 0.85f)),
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("dungeon_env_quick_chip_${obj.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = obj.name.uppercase(),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) MorphinGold else TextPrimary,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "${obj.kind.label} • $statusTag",
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = chipColor,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // 4. Focused Tactical Command Dock (Integrated Active Portrait, EP, Combo, Moves & Ult)
            if (state.inZordPhase) {
                ZordCommandDeck(
                    state = state,
                    onZordAttack = onZordAttack,
                    onZordAction = onZordAction,
                    onActivateZordArenaObject = onActivateZordArenaObject,
                    onTriggerModeChange = onTriggerModeChange,
                    onTriggerModeChangeForm = onTriggerModeChangeForm,
                    onMoveInfoOpenChanged = { isMoveInfoOpen = it },
                    onComboMenuOpenChanged = { isComboMenuOpen = it },
                    onSelectActiveZordAlly = onSelectActiveZordAlly,
                    onTriggerZordFusion = onTriggerZordFusion,
                    onSeparateFusedZord = onSeparateFusedZord,
                    onPerformMultiZordCombo = onPerformMultiZordCombo,
                    onPerformMultiZordComboById = onPerformMultiZordComboById,
                    onDeployCarrierZord = onDeployCarrierZord,
                    onRetreatCarrierDeployedZord = onRetreatCarrierDeployedZord,
                    onPerformCarrierAssistedUltimate = onPerformCarrierAssistedUltimate,
                    isMoveTrayCollapsed = isMoveTrayCollapsed,
                    onToggleMoveTrayCollapsed = { isMoveTrayCollapsed = !isMoveTrayCollapsed },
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
                    onMoveInfoOpenChanged = { isMoveInfoOpen = it },
                    onIntelMenuOpenChanged = { isIntelMenuOpen = it },
                    onComboMenuOpenChanged = { isComboMenuOpen = it },
                    isMoveTrayCollapsed = isMoveTrayCollapsed,
                    onToggleMoveTrayCollapsed = { isMoveTrayCollapsed = !isMoveTrayCollapsed },
                )
            }
        }

        state.activeUltimateCinematic?.let { cinematic ->
            UltimateCinematicOverlay(
                cinematic = cinematic,
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (state.endlessPendingPerkChoices.isNotEmpty() && state.result == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianVoid.copy(alpha = 0.86f))
                    .padding(18.dp)
                    .testTag("endless_arena_perk_modal"),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = SteelSurface,
                    border = BorderStroke(2.dp, MorphinGold),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "WAVE ${state.endlessWavesCleared} MILESTONE • CHOOSE 1 ROGUELITE PERK",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                        Text(
                            text = "Select one permanent upgrade for this continuous ${state.endlessArenaKind?.title ?: "Arena"} run. Next wave teleports in immediately.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        state.endlessPendingPerkChoices.forEach { perk ->
                            Surface(
                                onClick = { onSelectEndlessArenaPerk(perk.id) },
                                color = ObsidianVoid,
                                border = BorderStroke(1.4.dp, perk.accentColor),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 60.dp)
                                    .testTag("endless_perk_choice_${perk.id}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = perk.name.uppercase(),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = perk.accentColor,
                                    )
                                    Text(
                                        text = perk.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showLegacyResultOverlay) {
            state.result?.let { summary ->
                BattleResultOverlay(
                    summary = summary,
                    onContinue = onExitBattle,
                    onNextTowerFloor = onNextTowerFloor,
                    isAdvancingTowerFloor = isAdvancingTowerFloor,
                    towerAdvanceError = towerAdvanceError,
                )
            }
        }
        }
        }
    }
}
