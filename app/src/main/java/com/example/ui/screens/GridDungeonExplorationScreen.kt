package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DungeonBoundItemCatalog
import com.example.model.DungeonBossTriggerDef
import com.example.model.DungeonEnvObjectKind
import com.example.model.GridCoordinate
import com.example.model.GridDirection
import com.example.model.GridDungeonDef
import com.example.model.GridDungeonRewardBundle
import com.example.model.GridDungeonShopCatalog
import com.example.model.GridDungeonShopOfferDef
import com.example.model.GridFloorDef
import com.example.model.GridLockRequirement
import com.example.model.GridPuzzleDef
import com.example.model.GridRoomCategory
import com.example.model.GridRoomDef
import com.example.model.GridRoomState
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.MissionDef
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun GridDungeonExplorationScreen(
    dungeon: GridDungeonDef,
    data: GameDashboardData,
    initialFloorIndex: Int = 1,
    initialCoordId: String = "A1",
    isChallengeMode: Boolean = false,
    selectedModifierIds: List<String> = emptyList(),
    temporaryRunItemIds: List<String> = emptyList(),
    isInActiveBattleOverlay: Boolean = false,
    onCollectTemporaryItem: (String) -> Unit = {},
    onUpdateLocation: (floorIndex: Int, coordId: String) -> Unit = { _, _ -> },
    onLaunchRoomBattle: (
        floorNumber: Int,
        room: GridRoomDef,
        mission: MissionDef,
        isFirstWeeklyClear: Boolean,
    ) -> Unit,
    onClaimRoomReward: (GridRoomDef, onComplete: (String?) -> Unit) -> Unit = { _, cb -> cb(null) },
    onOpenChest: (onComplete: (GridDungeonRewardBundle?) -> Unit) -> Unit,
    onPurchaseOffer: (GridDungeonShopOfferDef) -> Unit,
    onSaveExploration: (
        exploredRoomIds: List<String>,
        solvedPuzzleIds: List<String>,
        weeklyClearedRoomIds: List<String>,
        unlockedWeeklyItemIds: List<String>,
        triggeredBossRoomIds: List<String>,
        checkpointFloorCoord: String?,
        clearCheckpoint: Boolean,
    ) -> Unit,
    onEquipWeapon: (rangerId: String, weaponId: String) -> Unit,
    onSelectPassive: (rangerId: String, weaponId: String, passiveId: String) -> Unit,
    onSelectChallengeWeaponPerks: (weaponId: String, perkIds: List<String>) -> Unit = { _, _ -> },
    onReturnToBattle: () -> Unit = {},
    onExitDungeon: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = data.profile
    val currentIsoWeek = remember { GridDungeonShopCatalog.currentIsoWeekKey() }
    val hasClearedMondoThisWeek = profile.gridDungeonWeeklyMondoClearWeek == currentIsoWeek

    var currentFloorNumber by rememberSaveable(dungeon.id.id) {
        mutableIntStateOf(initialFloorIndex.coerceIn(1, MachineMoonBaseFloorCatalog.floors.size))
    }
    var currentCoordId by rememberSaveable(dungeon.id.id) {
        mutableStateOf(
            MachineMoonBaseFloorCatalog.getFloor(currentFloorNumber).roomAt(initialCoordId)?.coordLabel
                ?: MachineMoonBaseFloorCatalog.getFloor(currentFloorNumber).entryCoordId,
        )
    }

    // Start in Map view when opened via active combat's MAP button; otherwise start directly inside the room instance
    var isRoomInstanceMode by rememberSaveable(isInActiveBattleOverlay) {
        mutableStateOf(!isInActiveBattleOverlay)
    }
    var isMapFullscreen by remember { mutableStateOf(false) }
    var showLegendOverlay by remember { mutableStateOf(false) }

    var showWeeklyProgressModal by remember { mutableStateOf(false) }
    var showWeaponsItemsModal by remember { mutableStateOf(false) }
    var showGridShopModal by remember { mutableStateOf(false) }
    var showExitConfirmation by remember { mutableStateOf(false) }

    var activePuzzle by remember { mutableStateOf<GridPuzzleDef?>(null) }
    var activePuzzleRoom by remember { mutableStateOf<GridRoomDef?>(null) }
    var lockBlockedPrompt by remember { mutableStateOf<GridLockRequirement?>(null) }
    var mapNoticeText by remember { mutableStateOf<String?>(null) }

    // Optimistic local overlays synced immediately alongside repository persistence
    var localExploredRoomIds by remember { mutableStateOf(profile.gridDungeonExploredRooms.toSet()) }
    var localSolvedPuzzleIds by remember { mutableStateOf(profile.gridDungeonSolvedPuzzles.toSet()) }
    var localTriggeredBossRoomIds by remember {
        mutableStateOf(
            profile.gridDungeonWeeklyClearedRooms
                .filter { (k, v) -> k.startsWith("trigger:") && v == currentIsoWeek }
                .keys
                .map { it.removePrefix("trigger:") }
                .toSet(),
        )
    }
    var localClaimedRoomIds by remember {
        mutableStateOf(
            profile.gridDungeonWeeklyClearedRooms
                .filter { (k, v) -> k.startsWith("claimed:") && v == currentIsoWeek }
                .keys
                .map { it.removePrefix("claimed:") }
                .toSet(),
        )
    }

    val effectiveExploredRooms = remember(profile.gridDungeonExploredRooms, localExploredRoomIds) {
        profile.gridDungeonExploredRooms.toSet() + localExploredRoomIds
    }
    val effectiveSolvedPuzzles = remember(profile.gridDungeonSolvedPuzzles, localSolvedPuzzleIds) {
        profile.gridDungeonSolvedPuzzles.toSet() + localSolvedPuzzleIds
    }
    val effectiveTriggeredBossRooms = remember(profile.gridDungeonWeeklyClearedRooms, localTriggeredBossRoomIds, currentIsoWeek) {
        val persisted = profile.gridDungeonWeeklyClearedRooms
            .filter { (k, v) -> k.startsWith("trigger:") && v == currentIsoWeek }
            .keys
            .map { it.removePrefix("trigger:") }
            .toSet()
        persisted + localTriggeredBossRoomIds
    }
    val effectiveClaimedRooms = remember(profile.gridDungeonWeeklyClearedRooms, localClaimedRoomIds, currentIsoWeek) {
        val persisted = profile.gridDungeonWeeklyClearedRooms
            .filter { (k, v) -> k.startsWith("claimed:") && v == currentIsoWeek }
            .keys
            .map { it.removePrefix("claimed:") }
            .toSet()
        persisted + localClaimedRoomIds
    }
    val effectiveClearedRooms = remember(profile.gridDungeonWeeklyClearedRooms, currentIsoWeek) {
        profile.gridDungeonWeeklyClearedRooms
            .filter { (k, v) -> k.startsWith("room:") && v == currentIsoWeek }
            .keys
            .map { it.removePrefix("room:") }
            .toSet()
    }
    val allHeldItemIds = remember(temporaryRunItemIds, profile.gridDungeonWeeklyItems) {
        (temporaryRunItemIds + profile.gridDungeonWeeklyItems).toSet()
    }

    val floor: GridFloorDef = remember(currentFloorNumber) {
        MachineMoonBaseFloorCatalog.getFloor(currentFloorNumber)
    }
    val currentRoom: GridRoomDef = remember(floor, currentCoordId) {
        floor.roomAt(currentCoordId) ?: floor.roomAt(floor.entryCoordId) ?: floor.rooms.values.first()
    }

    // Ensure initial room is marked explored on mount
    LaunchedEffect(currentRoom.id) {
        if (currentRoom.id !in effectiveExploredRooms) {
            localExploredRoomIds = localExploredRoomIds + currentRoom.id
            onSaveExploration(
                listOf(currentRoom.id),
                emptyList(),
                emptyList(),
                emptyList(),
                emptyList(),
                "${currentRoom.floorIndex}:${currentRoom.coordLabel}",
                false,
            )
        }
    }

    // Fade-to-black transition alpha when moving between coordinates/floors
    val transitionAlpha = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    var mapZoomScale by remember { mutableFloatStateOf(1f) }
    var mapPanX by remember { mutableFloatStateOf(0f) }
    var mapPanY by remember { mutableFloatStateOf(0f) }

    val navigateWithFade: (Int, String, GridRoomDef, Boolean) -> Unit = { targetFloor, targetCoord, destRoom, openRoomMode ->
        mapNoticeText = null
        coroutineScope.launch {
            transitionAlpha.animateTo(1f, animationSpec = tween(durationMillis = 120))
            currentFloorNumber = targetFloor
            currentCoordId = targetCoord
            onUpdateLocation(targetFloor, targetCoord)
            if (openRoomMode) {
                isRoomInstanceMode = true
                isMapFullscreen = false
            }
            val nextExplored = if (destRoom.id !in effectiveExploredRooms) {
                localExploredRoomIds = localExploredRoomIds + destRoom.id
                listOf(destRoom.id)
            } else {
                emptyList()
            }
            // Persist checkpoint for checkpoint rooms or non-battle entry
            val checkpointStr = if (destRoom.isCheckpoint || targetCoord == MachineMoonBaseFloorCatalog.getFloor(targetFloor).entryCoordId) {
                "$targetFloor:$targetCoord"
            } else {
                null
            }
            onSaveExploration(
                nextExplored,
                emptyList(),
                emptyList(),
                emptyList(),
                emptyList(),
                checkpointStr,
                false,
            )
            transitionAlpha.animateTo(0f, animationSpec = tween(durationMillis = 160))
        }
    }

    val attemptEnterRoom: (GridFloorDef, GridRoomDef, Boolean) -> Unit = { targetFloor, destRoom, switchToRoomView ->
        val lockReq = destRoom.lock
        if (lockReq != null && lockReq.keyItemId !in allHeldItemIds) {
            lockBlockedPrompt = lockReq
        } else {
            navigateWithFade(targetFloor.floorIndex, destRoom.coordLabel, destRoom, switchToRoomView)
        }
    }

    BackHandler {
        when {
            isMapFullscreen -> isMapFullscreen = false
            isInActiveBattleOverlay -> onReturnToBattle()
            else -> showExitConfirmation = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("grid_dungeon_exploration_screen"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Tactical Dungeon Header
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, dungeon.portalPrimaryColor.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = (if (isChallengeMode) "CHALLENGE • " else "") +
                                    "${dungeon.name.uppercase()} • SEC $currentFloorNumber/${dungeon.totalFloors}",
                                fontFamily = PixelifySansFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isChallengeMode) RangerCrimson else MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val modSummary = if (isChallengeMode) {
                                "15,000+ PR • ${selectedModifierIds.size}/3 Mods • "
                            } else ""
                            Text(
                                text = "$modSummary[${currentRoom.coordLabel}] ${currentRoom.name}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CyberCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Grid Credits Badge
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianVoid,
                                border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    CanonicalResourceIcon(kind = CanonicalResourceKind.GRID_CREDS, size = 13.dp)
                                    Text(
                                        text = "${profile.gridDungeonCredits}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MorphinGold,
                                    )
                                }
                            }

                            if (!isMapFullscreen) {
                                Surface(
                                    onClick = { isRoomInstanceMode = !isRoomInstanceMode },
                                    color = if (isRoomInstanceMode) CyberCyan.copy(alpha = 0.2f) else MorphinGold.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, if (isRoomInstanceMode) CyberCyan else MorphinGold),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_toggle_map_room"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isRoomInstanceMode) Icons.Filled.GridOn else Icons.Filled.Explore,
                                            contentDescription = if (isRoomInstanceMode) "Open Map" else "Enter Room",
                                            tint = if (isRoomInstanceMode) CyberCyan else MorphinGold,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            text = if (isRoomInstanceMode) "MAP" else "ROOM",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isRoomInstanceMode) CyberCyan else MorphinGold,
                                        )
                                    }
                                }
                            }

                            if (isInActiveBattleOverlay) {
                                Button(
                                    onClick = onReturnToBattle,
                                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_return_to_battle"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SportsMma,
                                        contentDescription = "Return to Combat",
                                        tint = ObsidianVoid,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "BATTLE",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ObsidianVoid,
                                    )
                                }
                            } else {
                                Surface(
                                    onClick = { showExitConfirmation = true },
                                    color = RangerCrimson.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, RangerCrimson),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_exit_dungeon_instance"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Exit Dungeon",
                                            tint = RangerCrimson,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            text = "EXIT",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RangerCrimson,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Compact Tactical Action & Loadout Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ExplorationQuickPill(
                            label = "PROGRESS",
                            icon = Icons.Filled.MilitaryTech,
                            accent = MorphinGold,
                            onClick = { showWeeklyProgressModal = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_explore_weekly_progress"),
                        )
                        ExplorationQuickPill(
                            label = "GEAR (${allHeldItemIds.size})",
                            icon = Icons.Filled.Shield,
                            accent = CyberCyan,
                            onClick = { showWeaponsItemsModal = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_explore_weapons_items"),
                        )
                        ExplorationQuickPill(
                            label = "SHOP",
                            icon = Icons.Filled.ShoppingBag,
                            accent = dungeon.portalPrimaryColor,
                            onClick = { showGridShopModal = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_explore_grid_shop"),
                        )
                    }
                }
            }

            // 2. Sector Switcher Strip (hidden only when map is expanded fullscreen)
            if (!isMapFullscreen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SteelSurface.copy(alpha = 0.7f))
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MachineMoonBaseFloorCatalog.floors.forEach { f ->
                        val isSelected = f.floorIndex == currentFloorNumber
                        val bossCleared = f.primaryBossDef?.let { (profile.gridDungeonBossClears[it.id] ?: 0L) > 0L } == true
                        Surface(
                            onClick = {
                                if (f.floorIndex != currentFloorNumber) {
                                    mapZoomScale = 1f
                                    mapPanX = 0f
                                    mapPanY = 0f
                                    val entryRoom = f.roomAt(f.entryCoordId) ?: f.rooms.values.first()
                                    navigateWithFade(f.floorIndex, entryRoom.coordLabel, entryRoom, isRoomInstanceMode)
                                }
                            },
                            color = if (isSelected) MorphinGold.copy(alpha = 0.22f) else ObsidianVoid,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = when {
                                    isSelected -> MorphinGold
                                    bossCleared -> SuccessGreen.copy(alpha = 0.8f)
                                    else -> BorderSteel
                                },
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("floor_selector_${f.floorIndex}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "SEC ${f.floorIndex}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) MorphinGold else TextPrimary,
                                )
                                if (bossCleared) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Sector ${f.floorIndex} Boss Cleared",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Main Content Body: Coordinate Map View OR Playable Room Instance
            if (!isRoomInstanceMode || isMapFullscreen) {
                InteractiveDungeonMapView(
                    dungeon = dungeon,
                    floor = floor,
                    currentCoordId = currentCoordId,
                    exploredRoomIds = effectiveExploredRooms,
                    clearedRoomIds = effectiveClearedRooms,
                    claimedRoomIds = effectiveClaimedRooms,
                    solvedPuzzleIds = effectiveSolvedPuzzles,
                    triggeredBossRoomIds = effectiveTriggeredBossRooms,
                    heldItemIds = allHeldItemIds,
                    zoomScale = mapZoomScale,
                    panX = mapPanX,
                    panY = mapPanY,
                    isMapFullscreen = isMapFullscreen,
                    showLegendOverlay = showLegendOverlay,
                    mapNoticeText = mapNoticeText,
                    onTransform = { zoomDelta, panDeltaX, panDeltaY ->
                        val maxPan = (maxOf(floor.gridWidth, floor.gridHeight) * 84f).coerceAtLeast(360f)
                        mapZoomScale = (mapZoomScale * zoomDelta).coerceIn(0.55f, 2.3f)
                        mapPanX = (mapPanX + panDeltaX).coerceIn(-maxPan, maxPan)
                        mapPanY = (mapPanY + panDeltaY).coerceIn(-maxPan, maxPan)
                    },
                    onZoomIn = { mapZoomScale = (mapZoomScale + 0.25f).coerceAtMost(2.3f) },
                    onZoomOut = { mapZoomScale = (mapZoomScale - 0.25f).coerceAtLeast(0.55f) },
                    onRecenter = {
                        mapZoomScale = if (floor.gridWidth > 5 || floor.gridHeight > 5) 0.85f else 1f
                        mapPanX = 0f
                        mapPanY = 0f
                        mapNoticeText = null
                    },
                    onToggleFullscreen = { isMapFullscreen = !isMapFullscreen },
                    onToggleLegend = { showLegendOverlay = !showLegendOverlay },
                    onEnterSelectedRoom = {
                        isRoomInstanceMode = true
                        isMapFullscreen = false
                    },
                    onCellSelected = { coordId, cellRoom, state ->
                        if (cellRoom == null || state == GridRoomState.INACCESSIBLE) {
                            return@InteractiveDungeonMapView
                        }
                        if (state == GridRoomState.UNDISCOVERED) {
                            // Verify cell is adjacent to either current room or an already-explored neighbor
                            val isAdjacentToCurrent =
                                abs(cellRoom.coordinate.col - currentRoom.coordinate.col) +
                                    abs(cellRoom.coordinate.row - currentRoom.coordinate.row) == 1
                            val hasExploredNeighbor = cellRoom.connections.any { dir ->
                                val nCoord = GridCoordinate(
                                    cellRoom.coordinate.col + dir.dx,
                                    cellRoom.coordinate.row + dir.dy,
                                )
                                val neighbor = floor.roomAt(nCoord.id)
                                neighbor != null && (
                                    neighbor.id in effectiveExploredRooms ||
                                        neighbor.coordLabel == floor.entryCoordId
                                    )
                            }
                            if (isAdjacentToCurrent || hasExploredNeighbor) {
                                attemptEnterRoom(floor, cellRoom, true)
                            } else {
                                mapNoticeText = "Reach an adjacent explored corridor before infiltrating $coordId."
                            }
                        } else {
                            attemptEnterRoom(floor, cellRoom, true)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            } else {
                // Playable Room Instance View + Fixed Bottom Tactical Info & LEFT-UP-DOWN-RIGHT Controls
                PlayableRoomInstanceContent(
                    floor = floor,
                    room = currentRoom,
                    isRoomExplored = true,
                    isRoomCleared = currentRoom.id in effectiveClearedRooms ||
                        (currentRoom.puzzle?.id in effectiveSolvedPuzzles) ||
                        (currentRoom.id in effectiveClaimedRooms),
                    isCacheClaimed = currentRoom.id in effectiveClaimedRooms,
                    isPuzzleSolved = currentRoom.puzzle?.id in effectiveSolvedPuzzles,
                    isBossTriggered = currentRoom.bossTriggerCondition == null ||
                        currentRoom.id in effectiveTriggeredBossRooms,
                    isBossDefeatedThisWeek = currentRoom.id in effectiveClearedRooms,
                    heldItemIds = allHeldItemIds,
                    isInActiveBattleOverlay = isInActiveBattleOverlay,
                    onOpenPuzzle = { puzzle ->
                        activePuzzle = puzzle
                        activePuzzleRoom = currentRoom
                    },
                    onClaimCache = { cacheRoom ->
                        onClaimRoomReward(cacheRoom) { msg ->
                            if (msg != null) {
                                localClaimedRoomIds = localClaimedRoomIds + cacheRoom.id
                            }
                        }
                    },
                    onTriggerBoss = { bossRoom ->
                        if (bossRoom.id !in localTriggeredBossRoomIds) {
                            localTriggeredBossRoomIds = localTriggeredBossRoomIds + bossRoom.id
                            onSaveExploration(
                                listOf(bossRoom.id),
                                emptyList(),
                                emptyList(),
                                emptyList(),
                                listOf(bossRoom.id),
                                "${bossRoom.floorIndex}:${bossRoom.coordLabel}",
                                false,
                            )
                        }
                    },
                    onAscendFloor = { nextFloorIdx ->
                        val nextFloor = MachineMoonBaseFloorCatalog.getFloor(nextFloorIdx)
                        val entryRoom = nextFloor.roomAt(nextFloor.entryCoordId) ?: nextFloor.rooms.values.first()
                        navigateWithFade(nextFloorIdx, entryRoom.coordLabel, entryRoom, true)
                    },
                    onLaunchBattle = { room ->
                        val baseMission = room.mission ?: return@PlayableRoomInstanceContent
                        val mission = if (isChallengeMode) {
                            com.example.model.GridDungeonChallengeCatalog.buildChallengeMission(
                                baseMission = baseMission,
                                floorNumber = currentFloorNumber,
                                isBoss = room.bossDef != null,
                                selectedModifierIds = selectedModifierIds,
                            )
                        } else {
                            baseMission
                        }
                        val isFirstClear = room.bossDef != null &&
                            (profile.gridDungeonBossClears[room.bossDef.id] ?: 0L) == 0L
                        onLaunchRoomBattle(currentFloorNumber, room, mission, isFirstClear)
                    },
                    onReturnToBattle = onReturnToBattle,
                    onNavigateDirection = { direction ->
                        if (direction in currentRoom.connections) {
                            val targetCoord = GridCoordinate(
                                currentRoom.coordinate.col + direction.dx,
                                currentRoom.coordinate.row + direction.dy,
                            )
                            val targetRoom = floor.roomAt(targetCoord.id)
                            if (targetRoom != null) {
                                attemptEnterRoom(floor, targetRoom, true)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }
        }

        // Fade-to-Black Transition Veil
        if (transitionAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = transitionAlpha.value.coerceIn(0f, 1f))),
            )
        }
    }

    // --- Interactive Popups inside Exploration Instance ---

    if (activePuzzle != null && activePuzzleRoom != null) {
        val puz = activePuzzle!!
        val r = activePuzzleRoom!!
        InteractivePuzzleDialog(
            puzzle = puz,
            onDismiss = {
                activePuzzle = null
                activePuzzleRoom = null
            },
            onSolved = {
                localSolvedPuzzleIds = localSolvedPuzzleIds + puz.id
                puz.rewardTemporaryItem?.let { item ->
                    onCollectTemporaryItem(item.id)
                }
                onSaveExploration(
                    listOf(r.id),
                    listOf(puz.id),
                    listOf(r.id),
                    emptyList(),
                    emptyList(),
                    "${r.floorIndex}:${r.coordLabel}",
                    false,
                )
                activePuzzle = null
                activePuzzleRoom = null
            },
        )
    }

    if (lockBlockedPrompt != null) {
        val req = lockBlockedPrompt!!
        AlertDialog(
            onDismissRequest = { lockBlockedPrompt = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Filled.Lock, contentDescription = null, tint = RangerCrimson)
                    Text(text = "CORRIDOR LOCKED", color = RangerCrimson, fontWeight = FontWeight.ExtraBold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Required Key: ${req.keyItemName}",
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = req.hint,
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { lockBlockedPrompt = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("UNDERSTOOD", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
        )
    }

    if (showWeeklyProgressModal) {
        GridDungeonWeeklyProgressDialog(
            dungeon = dungeon,
            profile = profile,
            zords = data.zords,
            hasClearedMondoThisWeek = hasClearedMondoThisWeek,
            currentWeekKey = currentIsoWeek,
            onDismiss = { showWeeklyProgressModal = false },
        )
    }

    if (showWeaponsItemsModal) {
        GridDungeonWeaponsItemsDialog(
            profile = profile,
            rangers = data.rangers,
            temporaryRunItemIds = temporaryRunItemIds,
            onEquipWeapon = onEquipWeapon,
            onSelectPassive = onSelectPassive,
            onSelectChallengeWeaponPerks = onSelectChallengeWeaponPerks,
            onDismiss = { showWeaponsItemsModal = false },
        )
    }

    if (showGridShopModal) {
        GridDungeonShopDialog(
            data = data,
            currentWeekKey = currentIsoWeek,
            onOpenChest = onOpenChest,
            onPurchaseOffer = onPurchaseOffer,
            onDismiss = { showGridShopModal = false },
        )
    }

    if (showExitConfirmation) {
        AlertDialog(
            onDismissRequest = { showExitConfirmation = false },
            title = {
                Text(
                    text = "EXIT ${dungeon.name.uppercase()}?",
                    color = RangerCrimson,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Text(
                    text = "Your weekly boss clears, weekly keys, and last checkpoint remain saved, but temporary infiltration tools carried for this run will be cleared upon leaving the dungeon.",
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirmation = false
                        onExitDungeon()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_confirm_exit_dungeon"),
                ) {
                    Text("LEAVE DUNGEON", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExitConfirmation = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("STAY IN DUNGEON", color = CyberCyan, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
        )
    }
}

@Composable
private fun InteractiveDungeonMapView(
    dungeon: GridDungeonDef,
    floor: GridFloorDef,
    currentCoordId: String,
    exploredRoomIds: Set<String>,
    clearedRoomIds: Set<String>,
    claimedRoomIds: Set<String>,
    solvedPuzzleIds: Set<String>,
    triggeredBossRoomIds: Set<String>,
    heldItemIds: Set<String>,
    zoomScale: Float,
    panX: Float,
    panY: Float,
    isMapFullscreen: Boolean,
    showLegendOverlay: Boolean,
    mapNoticeText: String?,
    onTransform: (zoomDelta: Float, panDeltaX: Float, panDeltaY: Float) -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onRecenter: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleLegend: () -> Unit,
    onEnterSelectedRoom: () -> Unit,
    onCellSelected: (coordId: String, room: GridRoomDef?, state: GridRoomState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeRoom = floor.roomAt(currentCoordId)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Map Sector Banner + Zoom / Expand / Legend Controls
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.dp, dungeon.portalPrimaryColor.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = floor.name.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${floor.gridWidth}×${floor.gridHeight} ${floor.mapShape.label} • Zoom ${(zoomScale * 100).roundToInt()}% • Drag/Pinch to explore",
                        fontSize = 9.5.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MapControlIconButton(
                        icon = Icons.Filled.Info,
                        contentDescription = "Toggle Map Legend",
                        tint = if (showLegendOverlay) MorphinGold else CyberCyan,
                        onClick = onToggleLegend,
                        modifier = Modifier.testTag("btn_toggle_map_legend"),
                    )
                    MapControlIconButton(
                        icon = if (isMapFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                        contentDescription = if (isMapFullscreen) "Exit Fullscreen Map" else "Expand Fullscreen Map",
                        tint = MorphinGold,
                        onClick = onToggleFullscreen,
                        modifier = Modifier.testTag("btn_toggle_fullscreen_map"),
                    )
                }
            }
        }

        if (mapNoticeText != null) {
            Surface(
                color = RangerCrimson.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, RangerCrimson),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = mapNoticeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        // Interactive Coordinate Grid Canvas (Pinch-to-Zoom, Drag Pan, A1–D4 Matrix)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A0D14))
                .border(1.5.dp, dungeon.portalPrimaryColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .clipToBounds()
                .pointerInput(floor.floorIndex) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        onTransform(zoom, pan.x, pan.y)
                    }
                }
                .testTag("dungeon_coordinate_map_canvas"),
        ) {
            // Subtle Dungeon Floor Backdrop Texture inside Map
            Image(
                painter = painterResource(id = dungeon.bladeBackdropResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.14f,
                modifier = Modifier.fillMaxSize(),
            )

            // Transformable Coordinate Matrix (supports both 4x4 compact grids and expanded 6x6–10x10 varied maps)
            val isExpandedGrid = floor.gridWidth > 4 || floor.gridHeight > 4
            val tileSizeDp = if (isExpandedGrid) 54.dp else 0.dp
            val matrixWidthDp = if (isExpandedGrid) (24.dp + (tileSizeDp + 6.dp) * floor.gridWidth) else 0.dp
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .then(
                        if (isExpandedGrid) {
                            Modifier.requiredWidth(matrixWidthDp + 24.dp)
                        } else {
                            Modifier.fillMaxWidth()
                        },
                    )
                    .padding(12.dp)
                    .offset { IntOffset(panX.roundToInt(), panY.roundToInt()) }
                    .graphicsLayer(scaleX = zoomScale, scaleY = zoomScale),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Column Coordinate Headers (A, B, C, ...)
                Row(
                    modifier = if (isExpandedGrid) Modifier.width(matrixWidthDp) else Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Spacer(modifier = Modifier.width(18.dp))
                    for (col in 0 until floor.gridWidth) {
                        Text(
                            text = "${('A'.code + col).toChar()}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                            textAlign = TextAlign.Center,
                            modifier = if (isExpandedGrid) Modifier.width(tileSizeDp) else Modifier.weight(1f),
                        )
                    }
                }

                for (row in 0 until floor.gridHeight) {
                    Row(
                        modifier = if (isExpandedGrid) Modifier.width(matrixWidthDp) else Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${row + 1}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(18.dp),
                        )
                        for (col in 0 until floor.gridWidth) {
                            val coordId = GridCoordinate(col, row).id
                            val cellRoom = floor.roomAt(coordId)
                            val isCurrent = coordId == currentCoordId
                            val isExplored = cellRoom != null && (
                                cellRoom.id in exploredRoomIds || coordId == floor.entryCoordId
                                )

                            val cellState: GridRoomState = when {
                                cellRoom == null -> GridRoomState.INACCESSIBLE
                                !isExplored -> GridRoomState.UNDISCOVERED
                                else -> {
                                    val isCombatDone = cellRoom.category.isCombat && cellRoom.id in clearedRoomIds
                                    val isPuzzleDone = cellRoom.puzzle != null && cellRoom.puzzle.id in solvedPuzzleIds
                                    val isCacheDone = (cellRoom.category == GridRoomCategory.TREASURE || cellRoom.category == GridRoomCategory.SECRET) &&
                                        cellRoom.id in claimedRoomIds
                                    val isPassiveCleared = (cellRoom.category == GridRoomCategory.EXPLORATION ||
                                        cellRoom.category == GridRoomCategory.FLOOR_TRANSITION ||
                                        cellRoom.category == GridRoomCategory.NPC_INTERACTION ||
                                        cellRoom.category == GridRoomCategory.SPECIAL_ENCOUNTER) &&
                                        cellRoom.id in clearedRoomIds
                                    val triggerSatisfied = cellRoom.bossTriggerCondition == null ||
                                        cellRoom.id in triggeredBossRoomIds
                                    val isCleared = isCombatDone || isPuzzleDone || isCacheDone || isPassiveCleared
                                    if (isCleared && triggerSatisfied) {
                                        GridRoomState.FULLY_EXPLORED
                                    } else if (isCleared) {
                                        GridRoomState.CLEARED
                                    } else {
                                        GridRoomState.VISITED_UNCLEARED
                                    }
                                }
                            }

                            CoordinateGridTile(
                                coordId = coordId,
                                room = cellRoom,
                                state = cellState,
                                isCurrent = isCurrent,
                                isLocked = cellRoom?.lock != null && cellRoom.lock.keyItemId !in heldItemIds,
                                onClick = { onCellSelected(coordId, cellRoom, cellState) },
                                modifier = if (isExpandedGrid) Modifier.width(tileSizeDp) else Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Floating Zoom & Recenter Controls (Bottom-Right of Map Canvas)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MapControlIconButton(
                    icon = Icons.Filled.Add,
                    contentDescription = "Zoom In",
                    tint = TextPrimary,
                    onClick = onZoomIn,
                    modifier = Modifier.testTag("btn_map_zoom_in"),
                )
                MapControlIconButton(
                    icon = Icons.Filled.Remove,
                    contentDescription = "Zoom Out",
                    tint = TextPrimary,
                    onClick = onZoomOut,
                    modifier = Modifier.testTag("btn_map_zoom_out"),
                )
                MapControlIconButton(
                    icon = Icons.Filled.MyLocation,
                    contentDescription = "Recenter Map",
                    tint = CyberCyan,
                    onClick = onRecenter,
                    modifier = Modifier.testTag("btn_map_recenter"),
                )
            }

            // Floating Map Legend Overlay
            if (showLegendOverlay) {
                Surface(
                    color = CommandDeck.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, MorphinGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .width(210.dp)
                        .testTag("dungeon_map_legend_overlay"),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "MAP LEGEND",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                            )
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close Legend",
                                tint = TextSecondary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onToggleLegend() },
                            )
                        }
                        LegendSwatchRow(Color(0xFF2563EB).copy(alpha = 0.55f), "Blue: Visited (Incomplete)")
                        LegendSwatchRow(SuccessGreen.copy(alpha = 0.50f), "Green: Cleared Sector")
                        LegendSwatchRow(Color(0xFF333945), "Gray: Undiscovered (?)")
                        LegendSwatchRow(Color(0xFF000000), "Black: Inaccessible Wall")
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = MorphinGold,
                                modifier = Modifier.size(12.dp),
                            )
                            Text("Star/Check: Fully Explored", fontSize = 9.5.sp, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Current Selected Room Summary + Enter Room Button (when not fullscreen)
        if (!isMapFullscreen && activeRoom != null) {
            Surface(
                color = SteelSurface,
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CURRENT POSITION: [${activeRoom.coordLabel}] ${activeRoom.name}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${activeRoom.category.title} • ${activeRoom.environmentTag}",
                            fontSize = 9.5.sp,
                            color = CyberCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onEnterSelectedRoom,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_map_enter_current_room"),
                    ) {
                        Text(
                            text = "ENTER ROOM",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ObsidianVoid,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoordinateGridTile(
    coordId: String,
    room: GridRoomDef?,
    state: GridRoomState,
    isCurrent: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when (state) {
        GridRoomState.INACCESSIBLE -> Color(0xFF000000)
        GridRoomState.UNDISCOVERED -> Color(0xFF333945)
        GridRoomState.VISITED_UNCLEARED -> Color(0xFF2563EB).copy(alpha = 0.42f)
        GridRoomState.CLEARED, GridRoomState.FULLY_EXPLORED -> SuccessGreen.copy(alpha = 0.34f)
    }

    val borderColor = when {
        isCurrent -> MorphinGold
        state == GridRoomState.INACCESSIBLE -> Color(0xFF1F2937)
        state == GridRoomState.UNDISCOVERED -> Color(0xFF6B7280)
        state == GridRoomState.VISITED_UNCLEARED -> RangerBlue
        state == GridRoomState.CLEARED || state == GridRoomState.FULLY_EXPLORED -> SuccessGreen
        else -> BorderSteel
    }

    // NEVER disclose room category, boss icon, or room name when UNDISCOVERED or INACCESSIBLE
    val accessibleDesc = when (state) {
        GridRoomState.INACCESSIBLE -> "Inaccessible coordinate $coordId"
        GridRoomState.UNDISCOVERED -> "Undiscovered room $coordId"
        else -> "Room $coordId ${room?.name ?: ""}"
    }

    Box(
        modifier = modifier
            .aspectRatio(1.05f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(width = if (isCurrent) 2.2.dp else 1.2.dp, color = borderColor, shape = RoundedCornerShape(8.dp))
            .then(
                if (state != GridRoomState.INACCESSIBLE) {
                    Modifier.clickable(onClickLabel = accessibleDesc, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(4.dp)
            .testTag("grid_cell_$coordId"),
    ) {
        if (state != GridRoomState.INACCESSIBLE) {
            Text(
                text = coordId,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isCurrent) MorphinGold else TextPrimary.copy(alpha = 0.85f),
                modifier = Modifier.align(Alignment.TopStart),
            )
        }

        when (state) {
            GridRoomState.INACCESSIBLE -> Unit
            GridRoomState.UNDISCOVERED -> {
                Text(
                    text = "?",
                    fontFamily = PixelifySansFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFD1D5DB),
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            GridRoomState.VISITED_UNCLEARED,
            GridRoomState.CLEARED,
            GridRoomState.FULLY_EXPLORED -> {
                if (state == GridRoomState.FULLY_EXPLORED) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Fully explored",
                        tint = MorphinGold,
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.TopEnd),
                    )
                } else if (state == GridRoomState.CLEARED) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Cleared",
                        tint = SuccessGreen,
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.TopEnd),
                    )
                }

                // Center Room Type Glyph ONLY after discovery
                val centerIcon: ImageVector? = when {
                    isLocked -> Icons.Filled.Lock
                    room?.category == GridRoomCategory.FINAL_BOSS ||
                        room?.category == GridRoomCategory.MAJOR_BOSS ||
                        room?.category == GridRoomCategory.MINOR_BOSS -> Icons.Filled.Warning
                    room?.category == GridRoomCategory.STANDARD_COMBAT ||
                        room?.category == GridRoomCategory.ELITE_COMBAT -> Icons.Filled.SportsMma
                    room?.category == GridRoomCategory.PUZZLE -> Icons.Filled.Build
                    room?.category == GridRoomCategory.TREASURE ||
                        room?.category == GridRoomCategory.SECRET -> Icons.Filled.ShoppingBag
                    room?.category == GridRoomCategory.FLOOR_TRANSITION -> Icons.Filled.ArrowUpward
                    else -> Icons.Filled.Explore
                }
                val centerTint = when {
                    isLocked -> RangerCrimson
                    room?.category == GridRoomCategory.FINAL_BOSS ||
                        room?.category == GridRoomCategory.MAJOR_BOSS -> MorphinGold
                    room?.category?.isCombat == true -> RangerCrimson
                    room?.category == GridRoomCategory.PUZZLE -> CyberCyan
                    else -> TextPrimary
                }
                if (centerIcon != null) {
                    Icon(
                        imageVector = centerIcon,
                        contentDescription = room?.category?.title ?: "Room",
                        tint = centerTint,
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.Center),
                    )
                }

                if (isCurrent) {
                    Surface(
                        color = MorphinGold,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.align(Alignment.BottomCenter),
                    ) {
                        Text(
                            text = "SQUAD",
                            fontSize = 7.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ObsidianVoid,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayableRoomInstanceContent(
    floor: GridFloorDef,
    room: GridRoomDef,
    isRoomExplored: Boolean,
    isRoomCleared: Boolean,
    isCacheClaimed: Boolean,
    isPuzzleSolved: Boolean,
    isBossTriggered: Boolean,
    isBossDefeatedThisWeek: Boolean,
    heldItemIds: Set<String>,
    isInActiveBattleOverlay: Boolean,
    onOpenPuzzle: (GridPuzzleDef) -> Unit,
    onClaimCache: (GridRoomDef) -> Unit,
    onTriggerBoss: (GridRoomDef) -> Unit,
    onAscendFloor: (Int) -> Unit,
    onLaunchBattle: (GridRoomDef) -> Unit,
    onReturnToBattle: () -> Unit,
    onNavigateDirection: (GridDirection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Scrollable Room Environment Viewport
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Room Environmental Backdrop Card
            Card(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = 1.5.dp,
                    color = when {
                        room.bossTriggerCondition != null && !isBossTriggered -> MorphinGold
                        room.category.isCombat -> RangerCrimson
                        else -> CyberCyan
                    },
                ),
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .testTag("room_backdrop_card_${room.id}"),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = room.backdropResId),
                        contentDescription = "${room.environmentTag} backdrop",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (room.backdropTintHex != 0L) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(room.backdropTintHex)),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianVoid.copy(alpha = 0.65f),
                                        Color.Transparent,
                                        ObsidianVoid.copy(alpha = 0.88f),
                                    ),
                                ),
                            ),
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, CyberCyan),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "[${room.coordLabel}] • ${room.environmentTag.uppercase()}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            if (room.isCheckpoint) {
                                Surface(
                                    color = ObsidianVoid.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, MorphinGold),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = "CHECKPOINT",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MorphinGold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            if (isRoomCleared || isBossDefeatedThisWeek) {
                                Surface(
                                    color = SuccessGreen.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, SuccessGreen),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = "CLEARED",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SuccessGreen,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                    ) {
                        Text(
                            text = room.name,
                            fontFamily = PixelifySansFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${room.subtitle} • ${room.category.title}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MorphinGold,
                        )
                    }
                }
            }

            // Environmental Mechanisms / Objects Overview (Breakable Panels, Turrets, Switches, Hazards)
            if (room.environmentalObjects.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, BorderSteel),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = "ENVIRONMENTAL STRUCTURES & MECHANISMS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberCyan,
                        )
                        room.environmentalObjects.forEach { env ->
                            val badgeColor = when (env.kind) {
                                DungeonEnvObjectKind.CEILING_TURRET -> RangerCrimson
                                DungeonEnvObjectKind.BREAKABLE_PANEL -> MorphinGold
                                DungeonEnvObjectKind.ENV_SWITCH -> CyberCyan
                                DungeonEnvObjectKind.HAZARD_VENT -> Color(0xFFF97316)
                            }
                            Surface(
                                color = ObsidianVoid,
                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        color = badgeColor.copy(alpha = 0.18f),
                                        shape = RoundedCornerShape(4.dp),
                                    ) {
                                        Text(
                                            text = env.kind.label.uppercase(),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = badgeColor,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = env.name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                        )
                                        Text(
                                            text = env.effectSummary.ifBlank { env.description },
                                            fontSize = 9.5.sp,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Room-Type Specific Gameplay Module
            // (Empty exploration & puzzle rooms NEVER render combat controls)

            if (room.puzzle != null) {
                val puz = room.puzzle
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, if (isPuzzleSolved) SuccessGreen else CyberCyan),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isPuzzleSolved) "MECHANIC SOLVED: ${puz.title}" else "MECHANIC PUZZLE: ${puz.title}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isPuzzleSolved) SuccessGreen else CyberCyan,
                        )
                        Text(
                            text = puz.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                        )
                        if (puz.rewardTemporaryItem != null) {
                            Text(
                                text = "Tool Grant: ${puz.rewardTemporaryItem.name}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MorphinGold,
                            )
                        }
                        if (!isPuzzleSolved) {
                            Button(
                                onClick = { onOpenPuzzle(puz) },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_access_puzzle"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Build,
                                    contentDescription = null,
                                    tint = ObsidianVoid,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("INTERACT WITH TERMINAL", color = ObsidianVoid, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            if (room.category == GridRoomCategory.TREASURE || room.category == GridRoomCategory.SECRET) {
                val rwd = room.rewards
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, if (isCacheClaimed) SuccessGreen else MorphinGold),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isCacheClaimed) "CACHE SECURED FOR THIS WEEK" else "DUNGEON TREASURE CACHE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isCacheClaimed) SuccessGreen else MorphinGold,
                        )
                        Text(
                            text = "Contents: +${rwd.gridCredits} Grid Credits • +${rwd.powerCoins} Power Coins • +${rwd.morphinCrystals} Morphin Crystals",
                            fontSize = 10.5.sp,
                            color = TextPrimary,
                        )
                        if (!isCacheClaimed) {
                            Button(
                                onClick = { onClaimCache(room) },
                                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_claim_room_cache"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingBag,
                                    contentDescription = null,
                                    tint = ObsidianVoid,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("CLAIM DUNGEON CACHE", color = ObsidianVoid, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            if (room.isFloorExit && room.targetFloorIndex != null) {
                Button(
                    onClick = { onAscendFloor(room.targetFloorIndex) },
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("btn_ascend_sector"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowUpward,
                        contentDescription = null,
                        tint = ObsidianVoid,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ASCEND TO SECTOR ${room.targetFloorIndex}",
                        color = ObsidianVoid,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            // Combat & Grid Dungeon Boss Trigger Section (ONLY on combat rooms!)
            if (room.category.isCombat && room.mission != null) {
                val triggerDef = room.bossTriggerCondition
                if (triggerDef != null && !isBossTriggered) {
                    BossTriggerConditionPanel(
                        roomId = room.id,
                        trigger = triggerDef,
                        heldItemIds = heldItemIds,
                        onTriggerActivated = { onTriggerBoss(room) },
                    )
                } else {
                    if (triggerDef != null) {
                        Surface(
                            color = SuccessGreen.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SuccessGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = triggerDef.triggeredLog,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SuccessGreen,
                                )
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = SteelSurface),
                        border = BorderStroke(1.dp, RangerCrimson.copy(alpha = 0.75f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (room.bossDef != null) {
                                    "BOSS ENCOUNTER: ${room.bossDef.name.uppercase()}"
                                } else {
                                    "HOSTILE FORCE DETECTED"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RangerCrimson,
                            )
                            Text(
                                text = "Recommended Power: ${room.mission.recommendedPower} • Enemies: ${room.mission.enemies.joinToString { it.name }.ifBlank { room.bossDef?.name ?: "Vanguard" }}",
                                fontSize = 10.5.sp,
                                color = TextSecondary,
                            )
                            if (isInActiveBattleOverlay) {
                                Button(
                                    onClick = onReturnToBattle,
                                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("btn_engage_combat_return"),
                                ) {
                                    Text(
                                        text = "COMBAT IN PROGRESS — RETURN TO BATTLE",
                                        color = ObsidianVoid,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { onLaunchBattle(room) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("btn_engage_combat"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SportsMma,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (room.bossDef != null) "ENGAGE SECTOR BOSS" else "ENGAGE COMBAT ENCOUNTER",
                                        color = Color.White,
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Fixed Bottom Section: Tactical Information Panel directly above LEFT — UP — DOWN — RIGHT controls
        Surface(
            color = CommandDeck,
            border = BorderStroke(1.dp, BorderSteel),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Scrollable Tactical Information Panel directly above directional controls
                val intelScrollState = rememberScrollState()
                LaunchedEffect(room.id) {
                    intelScrollState.scrollTo(0)
                }
                val canScrollIntel = intelScrollState.maxValue > 0
                Surface(
                    color = SteelSurface,
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_tactical_info_panel"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "TACTICAL INTEL • SECTOR ${floor.floorIndex} [${room.coordLabel}]",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (canScrollIntel) {
                                    Text(
                                        text = "SCROLL",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary,
                                    )
                                }
                                Text(
                                    text = room.category.title.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 42.dp, max = 92.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(intelScrollState)
                                    .padding(end = if (canScrollIntel) 8.dp else 0.dp)
                                    .testTag("room_tactical_info_scroll"),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = room.description,
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp,
                                    color = TextPrimary,
                                )
                                if (!room.loreSnippet.isNullOrBlank()) {
                                    Text(
                                        text = room.loreSnippet,
                                        fontSize = 9.5.sp,
                                        lineHeight = 13.sp,
                                        color = TextSecondary,
                                    )
                                }
                            }
                            if (canScrollIntel) {
                                val scrollFraction = (intelScrollState.value.toFloat() / intelScrollState.maxValue.coerceAtLeast(1).toFloat())
                                    .coerceIn(0f, 1f)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .width(3.dp)
                                        .height(64.dp)
                                        .background(BorderSteel.copy(alpha = 0.45f), RoundedCornerShape(999.dp)),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(22.dp)
                                            .offset(y = (42f * scrollFraction).dp)
                                            .background(CyberCyan.copy(alpha = 0.85f), RoundedCornerShape(999.dp)),
                                    )
                                }
                            }
                        }
                    }
                }

                // Exact Order: LEFT — UP — DOWN — RIGHT
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_directional_controls_row"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val navOrder = listOf(
                        Triple(GridDirection.WEST, "LEFT", Icons.AutoMirrored.Filled.ArrowBack) to "dir_left",
                        Triple(GridDirection.NORTH, "UP", Icons.Filled.ArrowUpward) to "dir_up",
                        Triple(GridDirection.SOUTH, "DOWN", Icons.Filled.ArrowDownward) to "dir_down",
                        Triple(GridDirection.EAST, "RIGHT", Icons.AutoMirrored.Filled.ArrowForward) to "dir_right",
                    )
                    navOrder.forEach { (dirSpec, tagName) ->
                        val (dir, label, icon) = dirSpec
                        val neighborCoord = GridCoordinate(
                            room.coordinate.col + dir.dx,
                            room.coordinate.row + dir.dy,
                        )
                        val neighborRoom = if (dir in room.connections) floor.roomAt(neighborCoord.id) else null
                        val canMove = neighborRoom != null
                        val isNeighborLocked = neighborRoom?.lock != null &&
                            neighborRoom.lock.keyItemId !in heldItemIds

                        Button(
                            onClick = { onNavigateDirection(dir) },
                            enabled = canMove,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    !canMove -> ObsidianVoid
                                    isNeighborLocked -> RangerCrimson.copy(alpha = 0.25f)
                                    else -> SteelSurface
                                },
                                disabledContainerColor = ObsidianVoid.copy(alpha = 0.45f),
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = when {
                                    !canMove -> BorderSteel.copy(alpha = 0.35f)
                                    isNeighborLocked -> RangerCrimson
                                    else -> CyberCyan
                                },
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag(tagName),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isNeighborLocked) Icons.Filled.Lock else icon,
                                        contentDescription = label,
                                        tint = when {
                                            !canMove -> TextSecondary.copy(alpha = 0.35f)
                                            isNeighborLocked -> RangerCrimson
                                            else -> CyberCyan
                                        },
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = label,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = when {
                                            !canMove -> TextSecondary.copy(alpha = 0.35f)
                                            isNeighborLocked -> RangerCrimson
                                            else -> TextPrimary
                                        },
                                    )
                                }
                                if (neighborRoom != null) {
                                    Text(
                                        text = "[${neighborRoom.coordLabel}]",
                                        fontSize = 8.sp,
                                        color = MorphinGold,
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
private fun BossTriggerConditionPanel(
    roomId: String,
    trigger: DungeonBossTriggerDef,
    heldItemIds: Set<String>,
    onTriggerActivated: () -> Unit,
) {
    val completedSteps = remember(roomId) { mutableStateListOf<Int>() }
    val allStepsDone = completedSteps.size >= trigger.sequenceSteps.size
    val preferredTool = trigger.preferredToolItemId?.let { id ->
        listOf(
            DungeonBoundItemCatalog.FOUNDRY_VALVE_WRENCH,
            DungeonBoundItemCatalog.CIRCUIT_RELAY_FUSE,
            DungeonBoundItemCatalog.TURRET_DECRYPTION_CHIP,
            DungeonBoundItemCatalog.ARENA_OVERLOAD_CELL,
            DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD,
            DungeonBoundItemCatalog.MONDO_VAULT_DECREE,
        ).find { it.id == id }
    }
    val hasPreferredTool = trigger.preferredToolItemId != null && trigger.preferredToolItemId in heldItemIds

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, MorphinGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("boss_trigger_panel_$roomId"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = MorphinGold,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "BOSS TRIGGER CONDITION: ${trigger.title.uppercase()}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                )
            }
            Text(
                text = trigger.mechanicConnection,
                fontSize = 10.5.sp,
                color = TextPrimary,
            )
            Text(
                text = "Effect: ${trigger.battleAdvantageNote}",
                fontSize = 9.5.sp,
                color = CyberCyan,
            )
            HorizontalDivider(color = BorderSteel)

            trigger.sequenceSteps.forEachIndexed { idx, stepLabel ->
                val isDone = idx in completedSteps
                Surface(
                    onClick = {
                        if (!isDone) completedSteps.add(idx)
                    },
                    color = if (isDone) SuccessGreen.copy(alpha = 0.16f) else ObsidianVoid,
                    border = BorderStroke(1.dp, if (isDone) SuccessGreen else BorderSteel),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_trigger_step_${roomId}_$idx"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${idx + 1}. $stepLabel",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDone) SuccessGreen else TextPrimary,
                        )
                        Icon(
                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.Build,
                            contentDescription = if (isDone) "Completed" else "Execute step",
                            tint = if (isDone) SuccessGreen else MorphinGold,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            if (hasPreferredTool && preferredTool != null) {
                OutlinedButton(
                    onClick = {
                        onTriggerActivated()
                    },
                    border = BorderStroke(1.2.dp, CyberCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_trigger_fast_track_$roomId"),
                ) {
                    Text(
                        text = "USE ${preferredTool.name.uppercase()} (INSTANT OVERRIDE)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberCyan,
                    )
                }
            }

            Button(
                onClick = onTriggerActivated,
                enabled = allStepsDone,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MorphinGold,
                    disabledContainerColor = BorderSteel.copy(alpha = 0.35f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("btn_trigger_boss_condition"),
            ) {
                Text(
                    text = if (allStepsDone) {
                        trigger.actionPrompt
                    } else {
                        "COMPLETE TRIGGER STEPS (${completedSteps.size}/${trigger.sequenceSteps.size})"
                    },
                    color = if (allStepsDone) ObsidianVoid else TextSecondary,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
private fun ExplorationQuickPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = SteelSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = accent, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MapControlIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = CommandDeck.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.size(48.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun LegendSwatchRow(
    color: Color,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
                .border(1.dp, BorderSteel, RoundedCornerShape(3.dp)),
        )
        Text(text = label, fontSize = 9.5.sp, color = TextPrimary)
    }
}
