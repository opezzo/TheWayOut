package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.combat.DungeonBattleEnvObject
import com.example.model.AdditiveStatModifiers
import com.example.model.AdditiveStatPipeline
import com.example.model.CheckpointRecoveryPhase
import com.example.model.CheckpointRecoverySession
import com.example.model.CrossFloorConnectionDef
import com.example.model.DungeonBoundItemCatalog
import com.example.model.DungeonCheckpointDef
import com.example.model.DungeonRoomStateChangeKind
import com.example.model.GameCatalog
import com.example.model.GridCoordinate
import com.example.model.GridDirection
import com.example.model.GridDungeonFoundationEngine
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridFloorDef
import com.example.model.GridRoomDef
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.TacticalGridEngine
import com.example.model.TeamSynergyEngine
import com.example.model.TerraVentureCatalog
import com.example.model.WeaponEquipmentResolver
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Computes the deployed squad's exact max HP and persisted current HP for exploration stage
 * rendering and checkpoint recovery math, reusing the unified AdditiveStatPipeline.
 */
fun resolveExplorationSquadUnits(
    profile: PlayerProfile,
    ownedRangers: List<OwnedRanger>,
    weekKey: String,
): List<CombatUnit> {
    val cleanSquadIds = profile.squadIds
        .filter { GameCatalog.getRanger(it) != null }
        .ifEmpty { listOf("mmpr_red", "mmpr_blue", "mmpr_pink") }
        .take(TacticalGridEngine.MAX_SQUAD_SIZE)
    val formationMap = TacticalGridEngine.normalizeFormation(cleanSquadIds, profile.squadFormation)
    val synergy = TeamSynergyEngine.evaluateSquad(cleanSquadIds)
    val masterBonuses = TerraVentureCatalog.evaluateCombatBonuses(profile)

    return cleanSquadIds.map { id ->
        val def = GameCatalog.getRanger(id) ?: GameCatalog.rangers.first()
        val owned = ownedRangers.find { it.rangerId == id }
        val suitFormId = profile.equippedSuits[id]
        val effectiveSuit = suitFormId?.takeUnless { com.example.model.RangerModeChangeCatalog.isModeChangeSuitForm(it) }
        val altWeaponId = WeaponEquipmentResolver.resolveEquippedAlternateWeaponId(id, owned, profile)
        val stats = AdditiveStatPipeline.computeRangerStats(
            rangerDef = def,
            owned = owned,
            synergy = synergy,
            suitFormId = effectiveSuit,
            extraModifiers = masterBonuses.statModifiers,
        )
        // Prefer exact stored maxHp if a battle just recorded it (e.g. with Challenge weapon perks)
        val storedRaw = profile.gridDungeonWeeklyClearedRooms["${GridDungeonFoundationEngine.KEY_PREFIX_RANGER_HP}$id"]
        val storedMax = storedRaw?.split("/")?.getOrNull(1)?.toIntOrNull()?.coerceAtLeast(1)
        val effectiveMaxHp = (storedMax ?: stats.hp).coerceAtLeast(1)
        val persistedHp = GridDungeonFoundationEngine.getPersistedRangerHp(
            profile = profile,
            rangerId = id,
            maxHp = effectiveMaxHp,
            weekKey = weekKey,
        )
        CombatUnit(
            id = def.id,
            name = def.name,
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = persistedHp,
            maxHp = effectiveMaxHp,
            ep = 50,
            maxEp = 100,
            atk = stats.attack,
            def = stats.defense,
            spd = stats.speed,
            accuracy = stats.accuracy,
            rangedAtk = stats.rangedAttack,
            rangedDef = stats.rangedDefense,
            specialAtk = stats.specialAttack,
            specialDef = stats.specialDefense,
            primaryColor = def.color,
            accentColor = def.visorColor,
            gridSlot = formationMap[id] ?: 0,
            season = def.season,
            suitFormId = effectiveSuit,
            equippedAlternateWeaponId = altWeaponId,
            equippedAuraId = com.example.model.ProfileCatalog.effectiveVfxForRanger(profile, def.id),
        )
    }
}

/**
 * Builds a reusable BattleState snapshot so CombatStageCanvas(isExplorationMode = true) renders
 * the exact Ranger Saga battlefield room environment with Rangers in their normal battle positions
 * and zero walking/free movement.
 */
fun buildExplorationStageBattleState(
    room: GridRoomDef,
    profile: PlayerProfile,
    ownedRangers: List<OwnedRanger>,
    weekKey: String,
): BattleState {
    val allies = resolveExplorationSquadUnits(profile, ownedRangers, weekKey)
    val envObjects = room.environmentalObjects.map { obj ->
        val isDestroyed = GridDungeonFoundationEngine.isRoomEnvironmentStateActive(
            profile = profile,
            roomId = room.id,
            kind = DungeonRoomStateChangeKind.MACHINERY_DESTROYED,
            objectId = obj.id,
            weekKey = weekKey,
        )
        val isActivated = GridDungeonFoundationEngine.isRoomEnvironmentStateActive(
            profile = profile,
            roomId = room.id,
            kind = DungeonRoomStateChangeKind.MECHANISM_ACTIVATED,
            objectId = obj.id,
            weekKey = weekKey,
        )
        DungeonBattleEnvObject(
            id = obj.id,
            name = obj.name,
            kind = obj.kind,
            description = obj.description,
            hp = if (isDestroyed) 0 else obj.maxHp,
            maxHp = obj.maxHp,
            slotPosition = obj.slotPosition,
            blockedSwitchId = obj.blockedSwitchId,
            unlockedByPanelId = obj.unlockedByPanelId,
            isUnlocked = obj.unlockedByPanelId == null || isActivated,
            isActivated = isActivated,
            effectSummary = obj.effectSummary,
            actionId = obj.actionId,
        )
    }
    val roomPedestal = com.example.model.MachineMoonBaseEnvironmentalCatalog.pedestalInRoom(room.id)
    val pedestalActivated = roomPedestal != null &&
        com.example.model.MachineMoonBaseEnvironmentEngine.isPedestalActivatedThisWeek(
            profile = profile,
            pedestalId = roomPedestal.id,
            weekKey = weekKey,
        )
    val isSanctumRoom = room.id == com.example.model.MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_SANCTUM_ROOM_ID
    return BattleState(
        mode = BattleMode.GRID_DUNGEON,
        title = "${room.name} [${room.coordLabel}]",
        inZordPhase = false,
        allies = allies,
        enemies = emptyList(),
        activeAllyIndex = 0,
        isPlayerTurn = true,
        activeCombo = GameCatalog.comboAttacks.first(),
        customBackdropResId = room.backdropResId,
        customBackdropTintHex = room.backdropTintHex,
        dungeonEnvObjects = envObjects,
        dungeonFloorNumber = room.floorIndex,
        dungeonRoomCoord = room.coordLabel,
        dungeonRoomId = room.id,
        isPedestalActivatedRoom = pedestalActivated,
        isZeoCrystalSanctumRoom = isSanctumRoom,
    )
}

@Composable
fun SquadPersistentHpStrip(
    allies: List<CombatUnit>,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SteelSurface,
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("squad_persistent_hp_strip"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "SQUAD VITALITY (PERSISTENT HP)",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberCyan,
                )
                val aliveCount = allies.count { it.isAlive }
                Text(
                    text = "$aliveCount/${allies.size} ACTIVE",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (aliveCount == 0) RangerCrimson else if (aliveCount < allies.size) MorphinGold else SuccessGreen,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                allies.forEach { unit ->
                    val frac = if (unit.maxHp <= 0) 0f else (unit.hp.toFloat() / unit.maxHp.toFloat()).coerceIn(0f, 1f)
                    val barColor = when {
                        !unit.isAlive -> RangerCrimson
                        frac <= 0.35f -> RangerCrimson
                        frac <= 0.65f -> MorphinGold
                        else -> SuccessGreen
                    }
                    Surface(
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, if (!unit.isAlive) RangerCrimson.copy(alpha = 0.7f) else unit.primaryColor.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("squad_hp_card_${unit.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = unit.name.substringBefore(" "),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (unit.isAlive) TextPrimary else RangerCrimson,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            LinearProgressIndicator(
                                progress = { frac },
                                color = barColor,
                                trackColor = BorderSteel.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                            )
                            Text(
                                text = if (unit.isAlive) "${unit.hp}/${unit.maxHp}" else "DOWNED",
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (unit.isAlive) TextSecondary else RangerCrimson,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CheckpointStationCard(
    room: GridRoomDef,
    checkpointDef: DungeonCheckpointDef,
    isActivated: Boolean,
    isRecoveryConsumed: Boolean,
    recoverySession: CheckpointRecoverySession,
    activatedCheckpointsCount: Int,
    isCombatLocked: Boolean,
    onActivateCheckpoint: () -> Unit,
    onInitiateRecovery: () -> Unit,
    onCancelRecovery: () -> Unit,
    onOpenFastTravel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(checkpointDef.accentColorHex)
    val isRecoveringHere = recoverySession.phase == CheckpointRecoveryPhase.IN_PROGRESS &&
        recoverySession.roomId == room.id
    val progress = if (recoverySession.totalSeconds <= 0) {
        0f
    } else {
        ((recoverySession.totalSeconds - recoverySession.remainingSeconds).toFloat() / recoverySession.totalSeconds.toFloat())
            .coerceIn(0f, 1f)
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, accent),
        modifier = modifier
            .fillMaxWidth()
            .testTag("checkpoint_station_card_${room.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accent.copy(alpha = 0.14f),
                            ObsidianVoid.copy(alpha = 0.25f),
                        ),
                    ),
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.20f))
                        .border(1.5.dp, accent, CircleShape),
                ) {
                    Text(
                        text = checkpointDef.emblemGlyph,
                        fontFamily = PixelifySansFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = checkpointDef.title.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                    Text(
                        text = "${checkpointDef.visualStyle.label} • ${checkpointDef.routeType.label}",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    Text(
                        text = checkpointDef.visualMotif,
                        fontSize = 9.5.sp,
                        color = TextSecondary,
                    )
                }
            }

            // Activation status row (activating marks map & enables fast travel — NEVER starts recovery!)
            if (!isActivated) {
                Button(
                    onClick = onActivateCheckpoint,
                    enabled = !isCombatLocked,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_activate_checkpoint_${room.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null,
                        tint = ObsidianVoid,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ACTIVATE CHECKPOINT (MARK ON MAP & FAST TRAVEL)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ObsidianVoid,
                    )
                }
            } else {
                Surface(
                    color = SuccessGreen.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, SuccessGreen),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkpoint_activated_badge_${room.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Checkpoint Activated",
                            tint = SuccessGreen,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "CHECKPOINT ACTIVATED • MARKED ON GRID MAP • FAST TRAVEL ENABLED",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SuccessGreen,
                        )
                    }
                }
            }

            HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))

            // Mandatory 30-second uninterrupted team recovery section
            if (isRecoveringHere) {
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.5.dp, CyberCyan),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkpoint_recovery_progress_${room.id}"),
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
                                text = "TEAM RECOVERY IN PROGRESS",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                            )
                            Text(
                                text = "${recoverySession.remainingSeconds}s REMAINING",
                                fontFamily = PixelifySansFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                modifier = Modifier.testTag("checkpoint_recovery_countdown_text"),
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = CyberCyan,
                            trackColor = BorderSteel.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                        Text(
                            text = "Remain in this room for 30 uninterrupted seconds (+25% Max HP living • Revive defeated at 50% HP). Leaving cancels and resets countdown.",
                            fontSize = 9.5.sp,
                            color = TextSecondary,
                        )
                        OutlinedButton(
                            onClick = onCancelRecovery,
                            border = BorderStroke(1.dp, RangerCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_cancel_checkpoint_recovery"),
                        ) {
                            Text(
                                text = "CANCEL RECOVERY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RangerCrimson,
                            )
                        }
                    }
                }
            } else if (isRecoveryConsumed) {
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("checkpoint_recovery_consumed_${room.id}"),
                ) {
                    Text(
                        text = "WEEKLY RECOVERY USED (1/1) — Fast travel to and from this checkpoint remains active.",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (recoverySession.phase == CheckpointRecoveryPhase.CANCELLED) {
                        Text(
                            text = "Previous recovery attempt was cancelled. Initiate again to start a fresh 30-second countdown.",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MorphinGold,
                            modifier = Modifier.testTag("checkpoint_recovery_cancelled_notice"),
                        )
                    }
                    Text(
                        text = "Weekly Team Recovery (1/1): Stay 30s uninterrupted → +25% Max HP living, revive defeated at 50% HP.",
                        fontSize = 9.5.sp,
                        color = TextSecondary,
                    )
                    Button(
                        onClick = onInitiateRecovery,
                        enabled = !isCombatLocked,
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_initiate_checkpoint_recovery_${room.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = ObsidianVoid,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "INITIATE TEAM RECOVERY (30s)",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ObsidianVoid,
                        )
                    }
                }
            }

            // Legitimate Checkpoint-to-Checkpoint Fast Travel button (always available even after recovery used)
            OutlinedButton(
                onClick = onOpenFastTravel,
                enabled = !isCombatLocked && activatedCheckpointsCount > 0,
                border = BorderStroke(1.2.dp, if (activatedCheckpointsCount > 0) CyberCyan else BorderSteel),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_open_checkpoint_fast_travel"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = if (activatedCheckpointsCount > 0) CyberCyan else TextSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "CHECKPOINT FAST TRAVEL ($activatedCheckpointsCount ACTIVATED)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (activatedCheckpointsCount > 0) CyberCyan else TextSecondary,
                )
            }
        }
    }
}

@Composable
fun CheckpointFastTravelDialog(
    currentRoomId: String,
    activatedCheckpoints: List<GridRoomDef>,
    profile: PlayerProfile,
    weekKey: String,
    onSelectCheckpoint: (GridRoomDef) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommandDeck,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(imageVector = Icons.Filled.Bolt, contentDescription = null, tint = CyberCyan)
                Text(
                    text = "CHECKPOINT FAST TRAVEL",
                    fontFamily = PixelifySansFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberCyan,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Travel freely to any Machine Moon Base checkpoint reached and activated this week. Changing floors resets ordinary combat encounters on the departed floor (boss clears and Ranger HP persist).",
                    fontSize = 10.sp,
                    color = TextSecondary,
                )
                if (activatedCheckpoints.isEmpty()) {
                    Text(
                        text = "No checkpoints activated yet during this weekly run. Reach and activate a checkpoint to unlock fast travel.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MorphinGold,
                    )
                } else {
                    activatedCheckpoints.forEach { cpRoom ->
                        val cpDef = cpRoom.checkpointDef
                        val accent = Color(cpDef?.accentColorHex ?: 0xFF38BDF8L)
                        val isHere = cpRoom.id == currentRoomId
                        val recUsed = GridDungeonFoundationEngine.isCheckpointRecoveryConsumed(profile, cpRoom.id, weekKey)
                        Surface(
                            onClick = { if (!isHere) onSelectCheckpoint(cpRoom) },
                            enabled = !isHere,
                            color = if (isHere) accent.copy(alpha = 0.16f) else ObsidianVoid,
                            border = BorderStroke(1.dp, if (isHere) accent else accent.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("fast_travel_checkpoint_${cpRoom.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.2f))
                                        .border(1.dp, accent, CircleShape),
                                ) {
                                    Text(
                                        text = cpDef?.emblemGlyph ?: "CP",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = accent,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "F${cpRoom.floorIndex} [${cpRoom.coordLabel}] • ${cpDef?.title ?: cpRoom.name}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${cpDef?.routeType?.label ?: "Checkpoint"} • Recovery: ${if (recUsed) "Used (Fast Travel Active)" else "Available (1/1)"}",
                                        fontSize = 9.sp,
                                        color = TextSecondary,
                                    )
                                }
                                Text(
                                    text = if (isHere) "HERE" else "TRAVEL",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isHere) MorphinGold else CyberCyan,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("CLOSE", color = MorphinGold, fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Composable
fun CrossFloorConnectionsCard(
    room: GridRoomDef,
    profile: PlayerProfile,
    temporaryRunItemIds: List<String>,
    weekKey: String,
    isCombatLocked: Boolean,
    onDiscoverLink: (CrossFloorConnectionDef) -> Unit,
    onTraverseLink: (CrossFloorConnectionDef) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (room.crossFloorConnections.isEmpty()) return
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("cross_floor_connections_card_${room.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.SwapVert,
                    contentDescription = null,
                    tint = CyberCyan,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "CROSS-FLOOR PASSAGES & TRANSITS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberCyan,
                )
            }
            room.crossFloorConnections.forEach { link ->
                val isDiscovered = GridDungeonFoundationEngine.isCrossFloorConnectionDiscovered(profile, link, weekKey)
                val bossGateOk = !link.requiresFloorBossCleared ||
                    GridDungeonProgressionEngine.isFloorBossClearedThisWeek(profile, room.floorIndex, weekKey)
                val heldItems = GridDungeonProgressionEngine.effectiveHeldItems(profile, temporaryRunItemIds, weekKey)
                val keyOk = link.requiredKeyItemId.isNullOrBlank() ||
                    GridDungeonProgressionEngine.normalizeLegacyItemId(link.requiredKeyItemId) in heldItems
                val canTraverse = isDiscovered && bossGateOk && keyOk && !isCombatLocked

                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, if (isDiscovered) CyberCyan.copy(alpha = 0.6f) else MorphinGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(9.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (!isDiscovered) {
                            Text(
                                text = "CONCEALED STRUCTURAL ANOMALY DETECTED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                            )
                            Text(
                                text = link.discoveryHint,
                                fontSize = 9.5.sp,
                                color = TextSecondary,
                            )
                            Button(
                                onClick = { onDiscoverLink(link) },
                                enabled = !isCombatLocked,
                                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_discover_xfloor_${link.id}"),
                            ) {
                                Text(
                                    text = "INSPECT & REVEAL PASSAGE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ObsidianVoid,
                                )
                            }
                        } else {
                            Text(
                                text = "${link.label} → Floor ${link.targetFloorIndex} [${link.targetCoordId}]",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                            )
                            Text(
                                text = "${link.kind.label} • Changing floors resets ordinary encounters on Floor ${room.floorIndex}.",
                                fontSize = 9.sp,
                                color = TextSecondary,
                            )
                            if (!bossGateOk) {
                                Text(
                                    text = "SEALED: Defeat Floor ${room.floorIndex}'s Sector Boss first.",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RangerCrimson,
                                )
                            } else if (!keyOk && link.requiredKeyItemId != null) {
                                val keyName = DungeonBoundItemCatalog.byId(link.requiredKeyItemId)?.name ?: link.requiredKeyItemId
                                Text(
                                    text = "LOCKED: Requires $keyName.",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RangerCrimson,
                                )
                            }
                            Button(
                                onClick = { onTraverseLink(link) },
                                enabled = canTraverse,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (canTraverse) CyberCyan else BorderSteel,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_traverse_xfloor_${link.id}"),
                            ) {
                                Icon(
                                    imageVector = if (canTraverse) Icons.Filled.SwapVert else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (canTraverse) ObsidianVoid else TextPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (canTraverse) {
                                        "TRAVERSE TO FLOOR ${link.targetFloorIndex} [${link.targetCoordId}]"
                                    } else {
                                        "PASSAGE SEALED"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (canTraverse) ObsidianVoid else TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoomExitsEnvironmentalStrip(
    floor: GridFloorDef,
    room: GridRoomDef,
    discoveredSecretIds: Set<String>,
    effectiveProfile: PlayerProfile,
    temporaryRunItemIds: List<String>,
    weekKey: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ObsidianVoid.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, BorderSteel.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("room_exits_environmental_strip"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            val dirs = listOf(
                GridDirection.WEST to "W",
                GridDirection.NORTH to "N",
                GridDirection.SOUTH to "S",
                GridDirection.EAST to "E",
            )
            dirs.forEach { (dir, shortTag) ->
                val nCoord = GridCoordinate(room.coordinate.col + dir.dx, room.coordinate.row + dir.dy)
                val rawNeighbor = if (dir in room.connections) floor.roomAt(nCoord.id) else null
                val hiddenSecret = rawNeighbor != null && rawNeighbor.isConcealed && rawNeighbor.id !in discoveredSecretIds
                val visibleNeighbor = if (hiddenSecret) null else rawNeighbor
                val locked = visibleNeighbor != null && GridDungeonProgressionEngine.isRoomLockedForUi(
                    profile = effectiveProfile,
                    room = visibleNeighbor,
                    temporaryRunItemIds = temporaryRunItemIds,
                    weekKey = weekKey,
                )
                val statusLabel = when {
                    visibleNeighbor == null -> "BULKHEAD"
                    locked -> "SEALED"
                    visibleNeighbor.isConcealed -> "SECRET"
                    else -> "OPEN"
                }
                val accent = when {
                    visibleNeighbor == null -> TextSecondary.copy(alpha = 0.55f)
                    locked -> RangerCrimson
                    visibleNeighbor.isConcealed -> MorphinGold
                    else -> SuccessGreen
                }
                Surface(
                    color = SteelSurface.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(5.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "$shortTag: $statusLabel",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
