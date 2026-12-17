package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.CipherSubmitResult
import com.example.model.DungeonInteractiveObjectDef
import com.example.model.DungeonJournalCategory
import com.example.model.EnvObjectInspectionReport
import com.example.model.EnvObjectVisualCondition
import com.example.model.EnvPuzzleOrderMode
import com.example.model.MachineMoonBaseEnvironmentEngine
import com.example.model.MachineMoonBaseEnvironmentalCatalog
import com.example.model.MachineWeaponCatalog
import com.example.model.OptionalSidePuzzleDef
import com.example.model.PlayerProfile
import com.example.model.WeaponPedestalDef
import com.example.model.ZeoCipherConsoleDef
import com.example.model.ZeoCrystalUnlockStatus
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
import kotlin.math.roundToInt

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.platform.LocalDensity
import com.example.model.GridPuzzleDef
import com.example.model.GridRoomDef
import com.example.model.MachineMoonBasePhysicalEnvResolver
import com.example.model.PhysicalObjectBindingKind

/**
 * Integrated Physical Battlefield Scenery Overlay rendered directly on top of the room stage
 * (`CombatStageCanvas` in Exploration Mode).
 *
 * Replaces generic floating fixtures with crisp Classic 90s Arcade Chibi HD Pixel Art machinery
 * anchored to walls, ceilings, and floors (switches, levers, concealed panels, pressure valves,
 * pipes, steam vents, furnaces, power buses, reactors, wall/ceiling monitors, targeting arrays,
 * voltage capacitors, optical emitters, weapon pedestals, CRT cipher consoles, and Zeo Sanctum).
 *
 * Discovery & input rules (strictly enforced):
 * - Interactive machinery blends naturally into the room architecture BEFORE selection:
 *   NO glowing outlines, NO floating puzzle icons, NO pre-discovery markers on concealed panels!
 * - First tap selects the physical object (crisp subtle corner brackets + compact contextual strip).
 * - Second tap operates the selected physical object directly or opens its focused control panel.
 * - Tap and hold (`onLongClick`) inspects the physical object (name, compatible Rangers, state).
 * - Completely hidden & disabled when [isCombatLocked] is true.
 * - When a room's Weapon Pedestal has been activated this week, washes the room in warm golden
 *   ambient light and illuminates the Gold Zeo Ranger symbol (王) directly on the room's wall monitor.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RoomEnvironmentSceneryOverlay(
    roomId: String,
    profile: PlayerProfile,
    isCombatLocked: Boolean,
    selectedSceneryKey: String?,
    weekKey: String,
    onSelectScenery: (String) -> Unit,
    onOpenEnvObjectInteraction: (DungeonInteractiveObjectDef) -> Unit,
    onInspectEnvObject: (DungeonInteractiveObjectDef) -> Unit,
    onOpenPedestal: (WeaponPedestalDef) -> Unit,
    onInspectPedestal: (WeaponPedestalDef) -> Unit,
    onOpenCipherConsole: (ZeoCipherConsoleDef) -> Unit,
    onOpenOptionalPuzzle: (OptionalSidePuzzleDef) -> Unit,
    onOpenZeoSanctum: () -> Unit,
    modifier: Modifier = Modifier,
    room: GridRoomDef? = null,
    discoveredSecretIds: Set<String> = emptySet(),
    isPuzzleSolved: Boolean = false,
    isCheckpointActivated: Boolean = false,
    onOpenPuzzle: (GridPuzzleDef) -> Unit = {},
    onInvestigateSecretClue: (String) -> Unit = {},
    onActivateCheckpoint: (GridRoomDef) -> Unit = {},
) {
    val roomObjects = remember(roomId) { MachineMoonBaseEnvironmentalCatalog.objectsInRoom(roomId) }
    val roomObjectsById = remember(roomObjects) { roomObjects.associateBy { it.id } }
    val roomPedestal = remember(roomId) { MachineMoonBaseEnvironmentalCatalog.pedestalInRoom(roomId) }
    val roomConsole = remember(roomId) { MachineMoonBaseEnvironmentalCatalog.consoleInRoom(roomId) }
    val roomOptionalPuzzle = remember(roomId) { MachineMoonBaseEnvironmentalCatalog.optionalPuzzleInRoom(roomId) }

    val floorIndex = room?.floorIndex ?: MachineMoonBasePhysicalEnvResolver.inferFloorFromRoomId(roomId)
    val stageLayout = remember(
        roomId,
        floorIndex,
        profile,
        weekKey,
        room?.id,
        discoveredSecretIds,
        isPuzzleSolved,
        isCheckpointActivated,
        selectedSceneryKey,
    ) {
        MachineMoonBasePhysicalEnvResolver.resolveExplorationRoomLayout(
            roomId = roomId,
            floorIndex = floorIndex,
            profile = profile,
            weekKey = weekKey,
            room = room,
            discoveredSecretIds = discoveredSecretIds,
            isPuzzleSolved = isPuzzleSolved,
            isCheckpointActivated = isCheckpointActivated,
            selectedSceneryKey = selectedSceneryKey,
        )
    }
    val pedestalLit = stageLayout.pedestalLit

    // Single lightweight shared animation clock for all physical machinery on the room stage
    val transition = rememberInfiniteTransition(label = "mmb_room_physical_env")
    val animClockSec by transition.animateFloat(
        initialValue = 0f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "mmb_room_clock",
    )

    val density = LocalDensity.current
    val minTouchPx = with(density) { 48.dp.toPx() }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val stageW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val stageH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // Activated Weapon Pedestal room environmental effect: warm golden ambient wash
        if (pedestalLit) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MorphinGold.copy(alpha = 0.24f),
                                MorphinGold.copy(alpha = 0.08f),
                                Color.Transparent,
                            ),
                        ),
                    )
                    .testTag("pedestal_room_golden_lighting"),
            )
        }

        // Unified Integrated HD Pixel-Art Facility Machinery & Conduit Network Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("mmb_physical_room_machinery_canvas"),
        ) {
            with(MachineMoonBasePhysicalEnvRenderer) {
                drawPhysicalStageLayout(
                    layout = stageLayout,
                    animClockSec = animClockSec,
                )
            }
        }

        // Physical wall-monitor Gold Zeo crest semantic anchor (strictly visible ONLY when pedestalLit == true)
        if (pedestalLit) {
            val monitorObj = stageLayout.objects.firstOrNull { it.showsGoldZeoCrest && !it.isInteractive }
            val monitorRect = monitorObj?.resolveHitboxPx(stageW, stageH, minTouchPx)
            Box(
                modifier = if (monitorRect != null) {
                    Modifier
                        .offset { IntOffset(monitorRect.left.roundToInt(), monitorRect.top.roundToInt()) }
                        .size(
                            width = with(density) { monitorRect.width.toDp() },
                            height = with(density) { monitorRect.height.toDp() },
                        )
                } else {
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(56.dp)
                }
                    .semantics { contentDescription = "Wall Monitor displaying Gold Zeo Ranger Symbol" }
                    .testTag("pedestal_room_gold_zeo_monitor"),
            )
        }

        // Strict active-combat rule: ZERO exploration environmental interactions during active combat
        if (isCombatLocked) return@BoxWithConstraints

        // Exact hitbox-matched interactive overlays aligned directly over every physical object
        stageLayout.objects
            .filter { it.isInteractive }
            .forEach { physObj ->
                val hitRect = physObj.resolveHitboxPx(stageW, stageH, minTouchPx)
                val isSelected = physObj.isSelected
                val key = physObj.bindingKey

                val onSecondTap: () -> Unit = {
                    when (physObj.bindingKind) {
                        PhysicalObjectBindingKind.EXPLORATION_OBJECT -> {
                            physObj.refObjectId?.let { id -> roomObjectsById[id] }?.let(onOpenEnvObjectInteraction)
                        }
                        PhysicalObjectBindingKind.WEAPON_PEDESTAL -> {
                            roomPedestal?.let(onOpenPedestal)
                        }
                        PhysicalObjectBindingKind.CIPHER_CONSOLE -> {
                            roomConsole?.let(onOpenCipherConsole)
                        }
                        PhysicalObjectBindingKind.OPTIONAL_PUZZLE -> {
                            roomOptionalPuzzle?.let(onOpenOptionalPuzzle)
                        }
                        PhysicalObjectBindingKind.ZEO_SANCTUM -> onOpenZeoSanctum()
                        PhysicalObjectBindingKind.CORE_ROOM_PUZZLE -> {
                            room?.puzzle?.let(onOpenPuzzle)
                        }
                        PhysicalObjectBindingKind.CONCEALED_SECRET_PANEL -> {
                            physObj.refSecretRoomId?.let(onInvestigateSecretClue)
                        }
                        PhysicalObjectBindingKind.CHECKPOINT_MONUMENT -> {
                            room?.let(onActivateCheckpoint)
                        }
                        else -> Unit
                    }
                }

                val onHoldInspect: () -> Unit = {
                    onSelectScenery(key)
                    when (physObj.bindingKind) {
                        PhysicalObjectBindingKind.EXPLORATION_OBJECT -> {
                            physObj.refObjectId?.let { id -> roomObjectsById[id] }?.let(onInspectEnvObject)
                        }
                        PhysicalObjectBindingKind.WEAPON_PEDESTAL -> {
                            roomPedestal?.let(onInspectPedestal)
                        }
                        PhysicalObjectBindingKind.CIPHER_CONSOLE -> {
                            roomConsole?.let(onOpenCipherConsole)
                        }
                        PhysicalObjectBindingKind.OPTIONAL_PUZZLE -> {
                            roomOptionalPuzzle?.let(onOpenOptionalPuzzle)
                        }
                        PhysicalObjectBindingKind.ZEO_SANCTUM -> onOpenZeoSanctum()
                        PhysicalObjectBindingKind.CORE_ROOM_PUZZLE -> {
                            room?.puzzle?.let(onOpenPuzzle)
                        }
                        PhysicalObjectBindingKind.CONCEALED_SECRET_PANEL -> {
                            physObj.refSecretRoomId?.let(onInvestigateSecretClue)
                        }
                        PhysicalObjectBindingKind.CHECKPOINT_MONUMENT -> {
                            room?.let(onActivateCheckpoint)
                        }
                        else -> Unit
                    }
                }

                val semanticDesc = if (isSelected || physObj.isDiscovered && !physObj.isHiddenUntilDiscovered) {
                    if (isSelected) physObj.displayName else physObj.sceneryLabel
                } else {
                    physObj.sceneryLabel
                }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(hitRect.left.roundToInt(), hitRect.top.roundToInt()) }
                        .size(
                            width = with(density) { hitRect.width.toDp() },
                            height = with(density) { hitRect.height.toDp() },
                        )
                        .combinedClickable(
                            onClick = {
                                if (isSelected) onSecondTap() else onSelectScenery(key)
                            },
                            onLongClick = onHoldInspect,
                        )
                        .semantics { contentDescription = semanticDesc }
                        .then(if (physObj.testTag.isNotBlank()) Modifier.testTag(physObj.testTag) else Modifier),
                )
            }

        // Compact diegetic contextual strip shown ONLY after the player selects a physical object
        val selectedObj = stageLayout.objects.firstOrNull { it.isSelected && it.isInteractive }
        if (selectedObj != null) {
            val accent = selectedObj.zeoMechanic?.accentColor ?: MorphinGold
            Surface(
                color = ObsidianVoid.copy(alpha = 0.90f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.2.dp, accent.copy(alpha = 0.90f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 8.dp, start = 12.dp, end = 12.dp)
                    .testTag("env_selected_contextual_bar"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    selectedObj.zeoMechanic?.let { zm ->
                        ZeoSymbolIcon(digit = zm.digit, size = 18.dp, withMedallionFrame = false)
                    }
                    Column {
                        Text(
                            text = selectedObj.displayName.uppercase(),
                            color = TextPrimary,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${selectedObj.visualCondition.label} • Tap again to operate • Hold to inspect",
                            color = accent,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================================
// INSPECTION DIALOG (TAP AND HOLD)
// ============================================================================================

@Composable
fun EnvObjectInspectionDialog(
    report: EnvObjectInspectionReport,
    onInteractNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val obj = report.objectDef
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommandDeck,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                obj.signatureMechanic?.let { sig ->
                    ZeoSymbolIcon(digit = sig.digit, size = 28.dp, withMedallionFrame = true)
                }
                Column {
                    Text(
                        text = obj.inspectedName,
                        fontFamily = PixelifySansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary,
                    )
                    Text(
                        text = "${obj.category.label} • Status: ${report.currentCondition.label}",
                        fontSize = 11.sp,
                        color = CyberCyan,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState())
                    .testTag("env_inspection_dialog"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = obj.inspectedDescription, fontSize = 12.sp, color = TextPrimary)

                if (!report.discoveredClueNote.isNullOrBlank()) {
                    HorizontalDivider(color = BorderSteel)
                    Surface(
                        color = MorphinGold.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("env_inspection_discovered_clue"),
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "DISCOVERED CLUE (LOGGED IN JOURNAL)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                            )
                            Text(
                                text = report.discoveredClueNote,
                                fontSize = 11.sp,
                                color = TextPrimary,
                            )
                        }
                    }
                }

                if (report.linkedRemoteSystems.isNotEmpty()) {
                    HorizontalDivider(color = BorderSteel)
                    Text(
                        text = "LINKED FACILITY SYSTEMS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                    report.linkedRemoteSystems.forEach { linkText ->
                        Text(text = "• $linkText", fontSize = 11.sp, color = TextSecondary)
                    }
                }

                HorizontalDivider(color = BorderSteel)
                Text(
                    text = "COMPATIBLE TEAM METHODS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyberCyan,
                )
                report.methodEligibilities.forEach { entry ->
                    Surface(
                        color = SteelSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (entry.isEligible) SuccessGreen.copy(alpha = 0.6f) else BorderSteel,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = entry.method.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (entry.isEligible) TextPrimary else TextSecondary,
                            )
                            Text(
                                text = "Requirement: ${entry.method.predicate.describeRequirements()}",
                                fontSize = 10.sp,
                                color = CyberCyan,
                            )
                            if (entry.method.resourceCost.hasCost) {
                                Text(
                                    text = "Cost: ${entry.method.resourceCost.describe()}",
                                    fontSize = 10.sp,
                                    color = MorphinGold,
                                )
                            }
                            if (entry.eligibleTeamRangers.isNotEmpty()) {
                                val names = entry.eligibleTeamRangers.joinToString(", ") { "${it.rangerName} (${it.matchedReason})" }
                                Text(
                                    text = "Team Ready: $names",
                                    fontSize = 10.sp,
                                    color = SuccessGreen,
                                )
                            } else if (entry.unavailableReason != null) {
                                Text(
                                    text = entry.unavailableReason,
                                    fontSize = 10.sp,
                                    color = RangerCrimson,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onInteractNow,
                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                modifier = Modifier.testTag("btn_inspection_interact"),
            ) {
                Text("Interact", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        },
    )
}

// ============================================================================================
// INTERACTION OPTIONS DIALOG (SECOND TAP)
// ============================================================================================

@Composable
fun EnvObjectInteractionDialog(
    report: EnvObjectInspectionReport,
    onSelectMethod: (methodId: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val obj = report.objectDef
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommandDeck,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Default.Build, contentDescription = "Interact", tint = MorphinGold)
                Column {
                    Text(
                        text = obj.inspectedName,
                        fontFamily = PixelifySansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Condition: ${report.currentCondition.label}",
                        fontSize = 11.sp,
                        color = CyberCyan,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState())
                    .testTag("env_interaction_dialog"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (report.remotePrerequisiteMessage != null) {
                    Surface(
                        color = RangerCrimson.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, RangerCrimson.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = report.remotePrerequisiteMessage,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }

                report.methodEligibilities.forEach { entry ->
                    Surface(
                        color = SteelSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (entry.isEligible) MorphinGold.copy(alpha = 0.7f) else BorderSteel,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = entry.method.label,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            )
                            Text(
                                text = entry.method.actionDescription,
                                color = TextSecondary,
                                fontSize = 11.sp,
                            )
                            if (entry.method.resourceCost.hasCost) {
                                Text(
                                    text = "Visible Cost: ${entry.method.resourceCost.describe()}",
                                    color = MorphinGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            if (entry.eligibleTeamRangers.isNotEmpty()) {
                                Text(
                                    text = "Eligible Team: ${entry.eligibleTeamRangers.joinToString(", ") { it.rangerName }}",
                                    color = SuccessGreen,
                                    fontSize = 10.sp,
                                )
                            }
                            if (entry.unavailableReason != null) {
                                Text(
                                    text = entry.unavailableReason,
                                    color = RangerCrimson,
                                    fontSize = 10.sp,
                                )
                            }
                            Button(
                                onClick = { onSelectMethod(entry.method.id) },
                                enabled = entry.isEligible,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MorphinGold,
                                    contentColor = ObsidianVoid,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_env_method_${entry.method.id}"),
                            ) {
                                Text("Execute", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        },
    )
}

// ============================================================================================
// OPTIONAL 3-STRIKE SIDE PUZZLE DIALOG (VISIBLE RED X MARKS)
// ============================================================================================

@Composable
fun OptionalSidePuzzleDialog(
    puzzle: OptionalSidePuzzleDef,
    profile: PlayerProfile,
    weekKey: String,
    feedbackBanner: String?,
    onSelectStep: (stepIndex: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val strikes = MachineMoonBaseEnvironmentEngine.getOptionalPuzzleStrikes(profile, puzzle.id, weekKey)
    val locked = MachineMoonBaseEnvironmentEngine.isOptionalPuzzleLockedOut(profile, puzzle.id, weekKey)
    val solved = MachineMoonBaseEnvironmentEngine.isOptionalPuzzleSolved(profile, puzzle.id, weekKey)
    val progress = MachineMoonBaseEnvironmentEngine.getOptionalPuzzleProgress(profile, puzzle.id, weekKey)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommandDeck,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ZeoSymbolIcon(digit = puzzle.primaryMechanic.digit, size = 30.dp, withMedallionFrame = true)
                Column {
                    Text(
                        text = puzzle.title,
                        fontFamily = PixelifySansFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Optional Side Puzzle • ${if (puzzle.orderMode == EnvPuzzleOrderMode.EXACT_SEQUENCE) "Exact Order" else "Any Order"}",
                        fontSize = 10.sp,
                        color = CyberCyan,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("optional_side_puzzle_dialog"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(text = puzzle.description, fontSize = 12.sp, color = TextPrimary)

                // Visible 3-Strike Red X Indicator Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("optional_puzzle_strikes_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "STRIKES ($strikes/${OptionalSidePuzzleDef.MAX_OPTIONAL_STRIKES})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (strikes > 0) RangerCrimson else TextSecondary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 0 until OptionalSidePuzzleDef.MAX_OPTIONAL_STRIKES) {
                            val activeStrike = i < strikes
                            Surface(
                                color = if (activeStrike) RangerCrimson.copy(alpha = 0.22f) else SteelSurface,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (activeStrike) RangerCrimson else BorderSteel,
                                ),
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("optional_puzzle_strike_x_$i"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (activeStrike) "X" else "•",
                                        color = if (activeStrike) RangerCrimson else TextSecondary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                    )
                                }
                            }
                        }
                    }
                }

                if (feedbackBanner != null) {
                    Surface(
                        color = SteelSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (locked) RangerCrimson else CyberCyan),
                    ) {
                        Text(
                            text = feedbackBanner,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }

                when {
                    solved -> {
                        Surface(
                            color = SuccessGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, SuccessGreen),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Solved", tint = SuccessGreen)
                                Text("Completed for this weekly run.", color = TextPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                    locked -> {
                        Surface(
                            color = RangerCrimson.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, RangerCrimson),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = "Locked", tint = RangerCrimson)
                                Text(
                                    "Locked out (3/3 strikes) until next ISO weekly reset. Main routes and unrelated room content remain accessible.",
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                    else -> {
                        puzzle.stepLabels.forEachIndexed { idx, stepLabel ->
                            val alreadyEngaged = idx in progress
                            OutlinedButton(
                                onClick = { onSelectStep(idx) },
                                enabled = !alreadyEngaged,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (alreadyEngaged) SuccessGreen else puzzle.primaryMechanic.accentColor,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_opt_puz_step_$idx"),
                            ) {
                                Text(
                                    text = if (alreadyEngaged) "$stepLabel — ENGAGED" else stepLabel,
                                    color = if (alreadyEngaged) SuccessGreen else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        },
    )
}

// ============================================================================================
// RETRO 5-DIGIT ZEO SYMBOL CIPHER CONSOLE DIALOG (ZERO SECRET OVERRIDE DISCLOSURE!)
// ============================================================================================

@Composable
fun ZeoCipherConsoleDialog(
    console: ZeoCipherConsoleDef,
    profile: PlayerProfile,
    weekKey: String,
    lastResult: CipherSubmitResult?,
    onSubmitCode: (List<Int>) -> Unit,
    onDismiss: () -> Unit,
) {
    val entered = remember(console.id) { mutableStateListOf<Int>() }
    val normalSolved = MachineMoonBaseEnvironmentEngine.isNormalCipherSolvedThisWeek(profile, console.id, weekKey)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Color(0xFF0A1412),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.dp, Color(0xFF22C55E).copy(alpha = 0.72f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("zeo_cipher_console_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Retro CRT Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.Computer, contentDescription = "Retro Terminal", tint = Color(0xFF4ADE80))
                        Column {
                            Text(
                                text = console.consoleTitle,
                                color = Color(0xFF4ADE80),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            )
                            Text(
                                text = if (normalSolved) "STATUS: CIPHER AUTHENTICATED" else "STATUS: AWAITING 5-SYMBOL SEQUENCE",
                                color = Color(0xFF86EFAC).copy(alpha = 0.85f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Console", tint = Color(0xFF86EFAC))
                    }
                }

                Text(
                    text = console.locationFlavor,
                    color = Color(0xFFBBF7D0).copy(alpha = 0.85f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                )

                // Brief Gold Zeo Ranger symbol confirmation shown ONLY after successful secret override activation
                if (lastResult?.showGoldZeoSymbolConfirmation == true) {
                    Surface(
                        color = MorphinGold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.5.dp, MorphinGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cipher_gold_zeo_confirmation"),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            GoldZeoSymbolIcon(size = 42.dp, withMedallionFrame = true)
                            Column {
                                Text(
                                    text = lastResult.feedbackTitle,
                                    color = MorphinGold,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                )
                                Text(
                                    text = lastResult.feedbackMessage,
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                } else if (lastResult != null) {
                    Surface(
                        color = Color(0xFF10241D),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (lastResult.matchedNormalCipher) Color(0xFF4ADE80) else RangerCrimson,
                        ),
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = lastResult.feedbackTitle,
                                color = if (lastResult.matchedNormalCipher) Color(0xFF4ADE80) else RangerCrimson,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            )
                            Text(
                                text = lastResult.feedbackMessage,
                                color = TextPrimary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }

                // 5-Slot CRT Display
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    for (slot in 0 until 5) {
                        val digit = entered.getOrNull(slot)
                        Surface(
                            color = Color(0xFF06100E),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.2.dp, Color(0xFF4ADE80).copy(alpha = 0.65f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("cipher_slot_$slot"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (digit != null) {
                                    ZeoSymbolIcon(digit = digit, size = 34.dp, withMedallionFrame = false)
                                } else {
                                    Text(
                                        text = "_",
                                        color = Color(0xFF4ADE80).copy(alpha = 0.45f),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 18.sp,
                                    )
                                }
                            }
                        }
                    }
                }

                // Fixed 1-5 Zeo Symbol Keypad (1=Pink Oval, 2=Yellow Stacked Rects, 3=Blue Triangle, 4=Green Rect, 5=Red Star)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    (1..5).forEach { digit ->
                        Surface(
                            color = Color(0xFF132620),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFF4ADE80).copy(alpha = 0.55f)),
                            onClick = {
                                if (entered.size < 5) entered.add(digit)
                            },
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("btn_cipher_digit_$digit"),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                ZeoSymbolIcon(digit = digit, size = 28.dp, withMedallionFrame = false)
                                Text(
                                    text = digit.toString(),
                                    color = Color(0xFF86EFAC),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { entered.clear() },
                        border = BorderStroke(1.dp, Color(0xFF4ADE80).copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_cipher_clear"),
                    ) {
                        Text("CLEAR", color = Color(0xFF86EFAC), fontFamily = FontFamily.Monospace)
                    }
                    Button(
                        onClick = {
                            if (entered.size == 5) {
                                val submission = entered.toList()
                                entered.clear()
                                onSubmitCode(submission)
                            }
                        },
                        enabled = entered.size == 5,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF22C55E),
                            contentColor = ObsidianVoid,
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("btn_cipher_submit"),
                    ) {
                        Text("EXECUTE", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// ============================================================================================
// WEAPON PEDESTAL DIALOG (KEEP WEAPON OWNED & USABLE!)
// ============================================================================================

@Composable
fun WeaponPedestalDialog(
    pedestal: WeaponPedestalDef,
    profile: PlayerProfile,
    weekKey: String,
    inspectOnly: Boolean,
    onPlaceWeapon: () -> Unit,
    onDismiss: () -> Unit,
) {
    val weapon = remember(pedestal.requiredWeaponId) { MachineWeaponCatalog.weaponById(pedestal.requiredWeaponId) }
    val ownsWeapon = pedestal.requiredWeaponId in profile.unlockedMachineWeaponIds
    val placed = MachineMoonBaseEnvironmentEngine.isPedestalActivatedThisWeek(profile, pedestal.id, weekKey)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommandDeck,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (placed) {
                    GoldZeoSymbolIcon(size = 30.dp, withMedallionFrame = true)
                }
                Text(
                    text = pedestal.inspectedName,
                    fontFamily = PixelifySansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (placed) MorphinGold else TextPrimary,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.testTag("weapon_pedestal_dialog"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(text = pedestal.inspectedDescription, fontSize = 12.sp, color = TextPrimary)
                if (weapon != null) {
                    Surface(
                        color = SteelSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (placed) MorphinGold else BorderSteel),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Matching Relic: ${weapon.name}",
                                color = MorphinGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            )
                            Text(
                                text = when {
                                    placed -> "Active & Resonating — Chamber illuminated and room monitors synchronized with the Gold Zeo crest. Weapon remains owned & usable."
                                    ownsWeapon -> "Owned in Armory — Placing this weapon resonates with the pedestal while keeping it fully owned and usable in combat."
                                    else -> "Not yet earned in your Armory."
                                },
                                color = if (placed || ownsWeapon) SuccessGreen else TextSecondary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!inspectOnly && !placed && ownsWeapon) {
                Button(
                    onClick = onPlaceWeapon,
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                    modifier = Modifier.testTag("btn_place_pedestal_weapon"),
                ) {
                    Text("Place Weapon", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        },
    )
}

// ============================================================================================
// FLOOR 6 ZEO CRYSTAL SANCTUM DIALOG (M6_D3)
// ============================================================================================

@Composable
fun ZeoCrystalSanctumDialog(
    status: ZeoCrystalUnlockStatus,
    onClaimAura: () -> Unit,
    onClaimSanctumChest: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = CommandDeck,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, if (status.isSanctumUnlocked) MorphinGold else BorderSteel),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("zeo_crystal_sanctum_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ZeoCrystalInsigniaCanvas(size = 96.dp, unlocked = status.isSanctumUnlocked)

                Text(
                    text = "HIDDEN ZEO RESONANCE VAULT",
                    fontFamily = PixelifySansFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (status.isSanctumUnlocked) MorphinGold else TextPrimary,
                    textAlign = TextAlign.Center,
                )

                // Both mandatory unlock conditions clearly verified
                Surface(
                    color = SteelSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderSteel),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SanctumConditionRow(
                            label = "Six Weapon Pedestals Activated (${status.placedPedestalFloorIndices.size}/${status.totalPedestalsRequired})",
                            satisfied = status.allSixPedestalsPlaced,
                        )
                        SanctumConditionRow(
                            label = "King Mondo Defeated",
                            satisfied = status.isKingMondoDefeated,
                        )
                    }
                }

                if (status.isSanctumUnlocked) {
                    Button(
                        onClick = onClaimAura,
                        enabled = !status.isZeoCrystalAuraOwned,
                        colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_claim_zeo_crystal_aura"),
                    ) {
                        Text(
                            text = if (status.isZeoCrystalAuraOwned) "ZEO CRYSTAL AURA UNLOCKED" else "AWAKEN ZEO CRYSTAL AURA & INSIGNIA",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                        )
                    }
                    Button(
                        onClick = onClaimSanctumChest,
                        enabled = !status.isSanctumChestClaimedThisWeek,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_claim_zeo_sanctum_chest"),
                    ) {
                        Text(
                            text = if (status.isSanctumChestClaimedThisWeek) "SANCTUM CHEST CLAIMED THIS WEEK" else "OPEN SANCTUM CHEST (+10 GRID KEYS)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                        )
                    }
                } else {
                    Text(
                        text = "Both seals must resonate before the central Zeo Crystal Pedestal and Sanctum Chest will open.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                    )
                }

                TextButton(onClick = onDismiss) {
                    Text("Close", color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun SanctumConditionRow(label: String, satisfied: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = if (satisfied) Icons.Default.Verified else Icons.Default.Lock,
            contentDescription = if (satisfied) "Condition Met" else "Condition Sealed",
            tint = if (satisfied) SuccessGreen else RangerCrimson,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = label,
            color = if (satisfied) SuccessGreen else TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

// ============================================================================================
// PERMANENT DUNGEON JOURNAL DIALOG (SPOILER-FREE — RECORDED DISCOVERIES ONLY)
// ============================================================================================

@Composable
fun GridDungeonJournalDialog(
    profile: PlayerProfile,
    onDismiss: () -> Unit,
) {
    val entries = remember(profile.gridDungeonJournalEntries) {
        MachineMoonBaseEnvironmentEngine.buildJournalEntries(profile)
    }
    var selectedCategory by remember { mutableStateOf<DungeonJournalCategory?>(null) }
    val filtered = remember(entries, selectedCategory) {
        if (selectedCategory == null) entries else entries.filter { it.category == selectedCategory }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = CommandDeck,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, MorphinGold.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .testTag("grid_dungeon_journal_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.Book, contentDescription = "Dungeon Journal", tint = MorphinGold)
                        Column {
                            Text(
                                text = "MACHINE MOON BASE JOURNAL",
                                fontFamily = PixelifySansFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MorphinGold,
                            )
                            Text(
                                text = "${entries.size} Permanent Discoveries Recorded",
                                fontSize = 11.sp,
                                color = TextSecondary,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Journal", tint = TextSecondary)
                    }
                }

                // Category filter chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    JournalFilterChip(
                        label = "All",
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                    )
                    JournalFilterChip(
                        label = "Controls",
                        selected = selectedCategory == DungeonJournalCategory.MECHANICS_AND_CONTROLS,
                        onClick = { selectedCategory = DungeonJournalCategory.MECHANICS_AND_CONTROLS },
                    )
                    JournalFilterChip(
                        label = "Ciphers",
                        selected = selectedCategory == DungeonJournalCategory.PUZZLES_AND_CIPHERS,
                        onClick = { selectedCategory = DungeonJournalCategory.PUZZLES_AND_CIPHERS },
                    )
                    JournalFilterChip(
                        label = "Secrets",
                        selected = selectedCategory == DungeonJournalCategory.SECRETS_AND_PEDESTALS,
                        onClick = { selectedCategory = DungeonJournalCategory.SECRETS_AND_PEDESTALS },
                    )
                }

                HorizontalDivider(color = BorderSteel)

                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No discoveries logged in this section yet. Inspect machinery, activate checkpoints, and uncover facility links as you explore.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filtered, key = { it.rawKey }) { entry ->
                            Surface(
                                color = SteelSurface,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, BorderSteel),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = entry.title,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = entry.category.label,
                                        color = CyberCyan,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = entry.detail,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        color = if (selected) MorphinGold.copy(alpha = 0.22f) else SteelSurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (selected) MorphinGold else BorderSteel),
        onClick = onClick,
    ) {
        Text(
            text = label,
            color = if (selected) MorphinGold else TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
        )
    }
}
