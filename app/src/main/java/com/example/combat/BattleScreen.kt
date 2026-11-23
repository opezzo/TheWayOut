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
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArchetypeMatchupEngine
import com.example.model.AttackCategory
import com.example.model.GameCatalog
import com.example.model.MoveRange
import com.example.model.MoveStyle
import com.example.model.RangerMoveDef
import com.example.model.RangerSkill
import com.example.model.StatusEffectType
import com.example.model.SupportAffixEngine
import com.example.model.SupportKind
import com.example.model.ZordAttackType
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordSkill
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.ArchetypeMatchupChip
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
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
    onCallZordStrike: () -> Unit,
    onZordAttack: (ZordAttackType) -> Unit,
    onToggleAuto: () -> Unit,
    onExitBattle: () -> Unit,
) {
    BackHandler { onExitBattle() }

    LaunchedEffect(state.autoBattle, state.isPlayerTurn, state.isAnimating, state.result) {
        if (state.autoBattle && state.isPlayerTurn && !state.isAnimating && state.result == null) {
            delay(520L)
            if (state.inZordPhase) {
                val zordEp = state.allies.firstOrNull()?.ep ?: 0
                when {
                    zordEp >= 100 -> onZordAttack(ZordAttackType.MEGAZORD_FINISHER)
                    zordEp >= 40 -> onZordAttack(ZordAttackType.BEAM_CANNON)
                    else -> onZordAttack(ZordAttackType.PHYSICAL_STRIKE)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            text = state.title,
                            style = MaterialTheme.typography.titleMedium,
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
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.inZordPhase) MorphinGold else DragonEmerald,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (state.autoBattle) MorphinGold else SteelSurface,
                    border = BorderStroke(1.dp, if (state.autoBattle) MorphinGold else BorderSteel),
                    onClick = onToggleAuto,
                    modifier = Modifier.testTag("battle_auto_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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
                            text = if (state.autoBattle) "AUTO ON" else "AUTO",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.autoBattle) ObsidianVoid else TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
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
                val zordCharge = state.allies.firstOrNull()?.ep ?: 0
                GaugeMeterCard(
                    label = "MEGAZORD REACTOR CHARGE",
                    progress = zordCharge / 100f,
                    valueText = "$zordCharge / 100",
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
                color = CommandDeck,
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = state.combatLog.firstOrNull() ?: "Select an attack to engage!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }

            // Action Command Deck
            if (state.inZordPhase) {
                ZordCommandDeck(
                    state = state,
                    onZordAttack = onZordAttack,
                )
            } else {
                RangerCommandDeck(
                    state = state,
                    onRangerAttack = onRangerAttack,
                    onRangerMove = onRangerMove,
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
        color = SteelSurface,
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelMedium,
                    color = color,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = color,
                trackColor = ObsidianVoid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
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

    val pulseTransition = rememberInfiniteTransition(label = "comboReadyPulse")
    val comboScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (state.comboGauge >= 100 && canAct) 1.035f else 1f,
        animationSpec = infiniteRepeatable(tween(480), RepeatMode.Reverse),
        label = "comboReadyScale",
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
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Integrated Active Ranger Portrait + EP Meter + Combo Gauge / Action Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (activeUnit != null) {
                    RangerPortraitThumbnail(
                        rangerId = activeUnit.id,
                        rangerName = activeUnit.name,
                        accentColor = if (state.isPlayerTurn) activeUnit.primaryColor else BorderSteel,
                        size = 44.dp,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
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
                            val targetEnemy = state.enemies.getOrNull(state.selectedTargetIndex)?.takeIf { it.isAlive }
                                ?: state.enemies.firstOrNull { it.isAlive }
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
                    Text(
                        text = if (!state.isPlayerTurn) {
                            "ENEMY TURN • BRACING FOR IMPACT"
                        } else {
                            state.combatLog.firstOrNull() ?: "Tap an enemy to target, then strike!"
                        },
                        fontSize = 10.sp,
                        color = if (!state.isPlayerTurn) RangerCrimson else TextSecondary,
                        fontWeight = if (!state.isPlayerTurn) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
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
                        modifier = Modifier.width(96.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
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

            // 4-Move Tactical Grid Deck (2x2 layout showing Melee/Ranged, Range, Multi-Hit, Rank, & Star Unlocks)
            if (activeMoves.size >= 4) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to 1, 2 to 3).forEach { (leftIdx, rightIdx) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(leftIdx, rightIdx).forEach { slotIdx ->
                                val move = activeMoves[slotIdx]
                                val isUnlocked = (activeUnit?.unlockedStars ?: 1) >= move.unlockStars
                                val moveRank = activeUnit?.moveRanks?.get(slotIdx) ?: 1
                                val canAfford = currentEp >= move.epCost
                                val moveAccent = when {
                                    slotIdx == 3 -> RangerCrimson
                                    move.style == MoveStyle.MELEE -> MorphinGold
                                    else -> DragonEmerald
                                }
                                val costLabel = when {
                                    !isUnlocked -> "LOCK ${move.unlockStars}★"
                                    move.epCost > 0 -> "${move.epCost} EP"
                                    else -> "+${move.epGain} EP"
                                }
                                val testTagName = when (slotIdx) {
                                    0 -> "attack_physical_button"
                                    1 -> "attack_melee_button"
                                    2 -> "attack_move_slot_2_button"
                                    else -> "attack_special_button"
                                }
                                TacticalMoveActionButton(
                                    move = move,
                                    moveRank = moveRank,
                                    costBadge = costLabel,
                                    tacticalHint = rangerMoveTacticalHint(move, isUnlocked),
                                    enabled = canAct && isUnlocked && canAfford,
                                    accentColor = moveAccent,
                                    onClick = { onRangerMove(slotIdx) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag(testTagName),
                                )
                            }
                        }
                    }

                    // 5th Move Slot: Dedicated Support Move Category (Ally Buff / Enemy Debuff)
                    if (activeMoves.size >= 5) {
                        val supportMove = activeMoves[4]
                        val isUnlocked = (activeUnit?.unlockedStars ?: 1) >= supportMove.unlockStars
                        val supportRank = activeUnit?.moveRanks?.get(4) ?: 1
                        val canAfford = currentEp >= supportMove.epCost
                        val isBuff = supportMove.supportKind == SupportKind.ALLY_BUFF
                        val supportAccent = if (isBuff) DragonEmerald else ShadowViolet
                        val costLabel = when {
                            !isUnlocked -> "LOCK ${supportMove.unlockStars}★"
                            supportMove.epCost > 0 -> "${supportMove.epCost} EP"
                            else -> "+${supportMove.epGain} EP"
                        }
                        val casterSeason = activeUnit?.season
                        val hasUnlockedAffix = supportMove.supportAffixes.any { supportRank >= it.unlockRank }
                        val teamSynergyLive = casterSeason != null && hasUnlockedAffix && when {
                            isBuff && supportMove.range == MoveRange.ALLY_SINGLE -> {
                                val allyTarget = state.allies.getOrNull(state.selectedAllyTargetIndex)
                                    ?.takeIf { it.isAlive } ?: activeUnit
                                allyTarget.season == casterSeason
                            }
                            isBuff -> state.allies.any { it.isAlive && it.season == casterSeason }
                            else -> {
                                val enemyTarget = state.enemies.getOrNull(state.selectedTargetIndex)
                                    ?.takeIf { it.isAlive } ?: state.enemies.firstOrNull { it.isAlive }
                                enemyTarget != null &&
                                    SupportAffixEngine.inferEnemySeason(enemyTarget.id, enemyTarget.name) == casterSeason
                            }
                        }
                        SupportMoveActionBar(
                            move = supportMove,
                            moveRank = supportRank,
                            costBadge = costLabel,
                            tacticalHint = rangerMoveTacticalHint(supportMove, isUnlocked),
                            teamSynergyLive = teamSynergyLive,
                            teamBadgeCode = casterSeason?.badgeCode ?: "TEAM",
                            enabled = canAct && isUnlocked && canAfford,
                            accentColor = supportAccent,
                            onClick = { onRangerMove(4) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("attack_support_button"),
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
                        modifier = Modifier
                            .weight(1f)
                            .testTag("attack_special_button"),
                    )
                }
            }
        }
    }
}

@Composable
fun ZordCommandDeck(
    state: BattleState,
    onZordAttack: (ZordAttackType) -> Unit,
) {
    val activeZord = state.allies.firstOrNull()
    val zordDef = activeZord?.let { GameCatalog.getZord(it.id) }
    val comboDef = activeZord?.let { ZordCombinationCatalog.getCombination(it.id) }
    val zordAccentColor = zordDef?.color ?: comboDef?.primaryColor ?: MorphinGold
    val physicalSkill = zordDef?.physicalStrike ?: comboDef?.physicalStrike
    val beamSkill = zordDef?.beamCannon ?: comboDef?.beamCannon
    val finisherSkill = zordDef?.finisher ?: comboDef?.finisher
    val charge = activeZord?.ep ?: 0
    val canAct = state.isPlayerTurn && !state.isAnimating && state.result == null
    val reactorProgress by animateFloatAsState(
        targetValue = (charge / 100f).coerceIn(0f, 1f),
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "zordReactorBar",
    )

    Surface(
        color = CommandDeck,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (state.isPlayerTurn) MorphinGold.copy(alpha = 0.85f) else RangerCrimson.copy(alpha = 0.55f),
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = zordAccentColor.copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, MorphinGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Active Megazord",
                            tint = MorphinGold,
                            modifier = Modifier.size(22.dp),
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
                    ) {
                        Text(
                            text = activeZord?.name ?: "Megazord",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "REACTOR $charge/100",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { reactorProgress },
                        color = MorphinGold,
                        trackColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                    Text(
                        text = if (!state.isPlayerTurn) {
                            "KAIJU COUNTERATTACK!"
                        } else {
                            state.combatLog.firstOrNull() ?: "Select a Megazord command!"
                        },
                        fontSize = 10.sp,
                        color = if (!state.isPlayerTurn) RangerCrimson else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            state.zordPassive?.takeIf { it.isAnyActive }?.let { zp ->
                Surface(
                    color = MorphinGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "${zp.title} • +${zp.bonusChargePerTurn} CHG/TURN",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SkillActionButton(
                    title = physicalSkill?.name ?: "Physical Strike",
                    costBadge = "+${physicalSkill?.chargeGain ?: 28} CHG",
                    tacticalHint = zordSkillTacticalHint(physicalSkill),
                    enabled = canAct,
                    accentColor = DragonEmerald,
                    onClick = { onZordAttack(ZordAttackType.PHYSICAL_STRIKE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("zord_physical_button"),
                )
                SkillActionButton(
                    title = beamSkill?.name ?: "Beam Cannon",
                    costBadge = "${beamSkill?.chargeCost ?: 40} CHG",
                    tacticalHint = zordSkillTacticalHint(beamSkill),
                    enabled = canAct && charge >= (beamSkill?.chargeCost ?: 40),
                    accentColor = RangerCrimson,
                    onClick = { onZordAttack(ZordAttackType.BEAM_CANNON) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("zord_beam_button"),
                )
                SkillActionButton(
                    title = finisherSkill?.name ?: "Megazord Finisher",
                    costBadge = "${finisherSkill?.chargeCost ?: 100} CHG",
                    tacticalHint = zordSkillTacticalHint(finisherSkill),
                    enabled = canAct && charge >= (finisherSkill?.chargeCost ?: 100),
                    accentColor = MorphinGold,
                    onClick = { onZordAttack(ZordAttackType.MEGAZORD_FINISHER) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("zord_finisher_button"),
                )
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
        when (move.statusEffect) {
            StatusEffectType.STUN -> add("STUN")
            StatusEffectType.ARMOR_BREAK -> add("BREAK")
            StatusEffectType.BURN -> add("BURN")
            StatusEffectType.SHIELD -> add("SHIELD")
            StatusEffectType.SLEEP -> add("SLEEP")
            StatusEffectType.POISON -> add("POISON")
            StatusEffectType.ATK_UP -> add("ATK+")
            StatusEffectType.DEF_UP -> add("DEF+")
            StatusEffectType.WEAKEN -> add("WEAKEN")
            null -> {}
        }
    }
    return parts.take(3).joinToString(" • ")
}

private fun rangerSkillTacticalHint(skill: RangerSkill?): String {
    if (skill == null) return "STRIKE"
    val parts = buildList {
        if (skill.isAoe) add("ALL FOES")
        if (skill.healTeamPercent > 0f) add("HEAL")
        when (skill.statusEffect) {
            StatusEffectType.STUN -> add("STUN")
            StatusEffectType.ARMOR_BREAK -> add("BREAK")
            StatusEffectType.BURN -> add("BURN")
            StatusEffectType.SHIELD -> add("SHIELD")
            StatusEffectType.SLEEP -> add("SLEEP")
            StatusEffectType.POISON -> add("POISON")
            StatusEffectType.ATK_UP -> add("ATK+")
            StatusEffectType.DEF_UP -> add("DEF+")
            StatusEffectType.WEAKEN -> add("WEAKEN")
            null -> {}
        }
        if (isEmpty()) {
            add("${skill.multiplier}x DMG")
        }
    }
    return parts.take(2).joinToString(" • ")
}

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
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = SteelElevated,
            contentColor = TextPrimary,
            disabledContainerColor = SteelSurface.copy(alpha = 0.38f),
            disabledContentColor = TextSecondary.copy(alpha = 0.45f),
        ),
        border = BorderStroke(
            width = if (enabled) 1.5.dp else 1.dp,
            color = if (enabled) accentColor else BorderSteel.copy(alpha = 0.35f),
        ),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        modifier = modifier.height(54.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RetroAbilityIconBadge(
                abilityName = move.name,
                enabled = enabled,
                accentOverride = accentColor,
                badgeSize = 28.dp,
                iconSize = 16.dp,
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

@Composable
private fun TacticalMoveActionButton(
    move: RangerMoveDef,
    moveRank: Int,
    costBadge: String,
    tacticalHint: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = SteelElevated,
            contentColor = TextPrimary,
            disabledContainerColor = SteelSurface.copy(alpha = 0.38f),
            disabledContentColor = TextSecondary.copy(alpha = 0.45f),
        ),
        border = BorderStroke(
            width = if (enabled) 1.5.dp else 1.dp,
            color = if (enabled) accentColor else BorderSteel.copy(alpha = 0.35f),
        ),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        modifier = modifier.height(68.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            RetroAbilityIconBadge(
                abilityName = move.name,
                enabled = enabled,
                accentOverride = accentColor,
                badgeSize = 28.dp,
                iconSize = 16.dp,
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

@Composable
private fun SkillActionButton(
    title: String,
    costBadge: String,
    tacticalHint: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = SteelElevated,
            contentColor = TextPrimary,
            disabledContainerColor = SteelSurface.copy(alpha = 0.38f),
            disabledContentColor = TextSecondary.copy(alpha = 0.42f),
        ),
        border = BorderStroke(
            width = if (enabled) 1.5.dp else 1.dp,
            color = if (enabled) accentColor else BorderSteel.copy(alpha = 0.35f),
        ),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
        modifier = modifier.height(92.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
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

@Composable
fun BattleResultOverlay(
    summary: BattleResultSummary,
    onContinue: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.84f)),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(2.dp, if (summary.victory) MorphinGold else DangerRed),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .padding(24.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (summary.victory) Icons.Filled.Bolt else Icons.Filled.SportsMma,
                    contentDescription = null,
                    tint = if (summary.victory) MorphinGold else DangerRed,
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = summary.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (summary.victory) MorphinGold else DangerRed,
                )
                Text(
                    text = summary.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )

                // Phase 1.3: Animated Victory Presentation showing ONLY the actual participating Rangers
                if (summary.victory && summary.victoryPresentation != null) {
                    VictoryPresentationCard(
                        spec = summary.victoryPresentation,
                    )
                }

                if (summary.mode == BattleMode.MISSION && summary.victory && summary.starsEarned > 0) {
                    Surface(
                        color = CommandDeck,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, MorphinGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("battle_result_stars"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                (1..3).forEach { starIndex ->
                                    val earned = starIndex <= summary.starsEarned
                                    Icon(
                                        imageVector = if (earned) Icons.Filled.Star else Icons.Filled.StarBorder,
                                        contentDescription = if (earned) "Star $starIndex earned" else "Star $starIndex unearned",
                                        tint = if (earned) MorphinGold else BorderSteel,
                                        modifier = Modifier.size(34.dp),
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

                Surface(
                    color = CommandDeck,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderSteel),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (summary.coinsEarned > 0) RewardLine("Power Coins", "+${summary.coinsEarned}")
                        if (summary.crystalsEarned > 0) RewardLine("Morphin Crystals", "+${summary.crystalsEarned}")
                        if (summary.keysEarned > 0) RewardLine("Supply Keys", "+${summary.keysEarned}")
                        if (summary.alloysEarned > 0) RewardLine("Zord Alloys", "+${summary.alloysEarned}")
                        if (summary.passXpEarned > 0) RewardLine("Morphin Pass XP", "+${summary.passXpEarned}")
                        if (summary.shardAmount > 0 && summary.shardTargetName != null) {
                            RewardLine("${summary.shardTargetName} Shards", "+${summary.shardAmount}")
                        }
                        if (!summary.gemRewardText.isNullOrBlank()) {
                            RewardLine("Upgrade Crystals", summary.gemRewardText)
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

                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("battle_result_continue_button"),
                ) {
                    Icon(Icons.Filled.FlashOn, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CLAIM & RETURN TO BASE", style = MaterialTheme.typography.labelLarge)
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
