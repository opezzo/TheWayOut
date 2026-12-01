package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DungeonBoundItemCatalog
import com.example.model.DungeonBoundItemDef
import com.example.model.DungeonBoundItemType
import com.example.model.GridCoordinate
import com.example.model.GridDirection
import com.example.model.GridDungeonCatalog
import com.example.model.GridDungeonDef
import com.example.model.GridDungeonId
import com.example.model.GridDungeonRegistry
import com.example.model.GridDungeonRewardBundle
import com.example.model.GridDungeonShopCatalog
import com.example.model.GridDungeonShopCategory
import com.example.model.GridDungeonShopOfferDef
import com.example.model.GridFloorDef
import com.example.model.GridPuzzleDef
import com.example.model.GridPuzzleType
import com.example.model.GridRoomCategory
import com.example.model.GridRoomDef
import com.example.model.MachineAlternateWeaponDef
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.MachineWeaponCatalog
import com.example.model.MissionDef
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlin.math.roundToInt

@Composable
fun GridDungeonsScreen(
    data: GameDashboardData,
    onLaunchBattle: (
        dungeonId: String,
        floorNumber: Int,
        roomId: String,
        bossId: String?,
        mission: MissionDef,
        isFirstWeeklyClear: Boolean,
    ) -> Unit,
    onOpenChest: (onComplete: (GridDungeonRewardBundle?) -> Unit) -> Unit,
    onPurchaseOffer: (GridDungeonShopOfferDef) -> Unit,
    onSaveExploration: (exploredRoomIds: List<String>, solvedPuzzleIds: List<String>) -> Unit,
    onEquipWeapon: (rangerId: String, weaponId: String) -> Unit,
    onSelectPassive: (rangerId: String, weaponId: String, passiveId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedDungeonIndex by rememberSaveable { mutableIntStateOf(0) }
    val dungeons = remember { GridDungeonRegistry.allDungeons }
    val activeDungeon = dungeons.getOrElse(selectedDungeonIndex) { dungeons.first() }

    val currentIsoWeek = remember { GridDungeonShopCatalog.currentIsoWeekKey() }
    val hasClearedMondoThisWeek = data.profile.gridDungeonWeeklyMondoClearWeek == currentIsoWeek

    // Popup modal states
    var showWeeklyProgressModal by remember { mutableStateOf(false) }
    var showWeaponsItemsModal by remember { mutableStateOf(false) }
    var showGridShopModal by remember { mutableStateOf(false) }
    var lockedDungeonPreviewTarget by remember { mutableStateOf<GridDungeonDef?>(null) }
    var showExitConfirmation by remember { mutableStateOf(false) }
    var isRoomInstanceMode by rememberSaveable { mutableStateOf(false) }
    var temporaryRunItemIds by rememberSaveable { mutableStateOf(emptyList<String>()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("grid_dungeons_screen"),
    ) {
        // 1. Blade-Style Dungeon Selection Carousel & Header Bar
        GridDungeonBladeHeader(
            dungeons = dungeons,
            selectedIndex = selectedDungeonIndex,
            onSelectDungeon = { idx ->
                val target = dungeons[idx]
                if (target.isPlayable) {
                    selectedDungeonIndex = idx
                } else {
                    lockedDungeonPreviewTarget = target
                }
            },
            credits = data.profile.gridDungeonCredits,
            onOpenWeeklyProgress = { showWeeklyProgressModal = true },
            onOpenWeaponsItems = { showWeaponsItemsModal = true },
            onOpenGridShop = { showGridShopModal = true },
            onExitDungeon = { showExitConfirmation = true },
            currentWeekKey = currentIsoWeek,
        )

        // 2. Main Infiltration View (Machine Moon Base Playable Area)
        Box(modifier = Modifier.weight(1f)) {
            if (activeDungeon.isPlayable) {
                InfiltrationMapSubtab(
                    dungeon = activeDungeon,
                    profile = data.profile,
                    isRoomInstanceMode = isRoomInstanceMode,
                    onSetRoomInstanceMode = { isRoomInstanceMode = it },
                    onCollectTemporaryItem = { itemId ->
                        if (itemId !in temporaryRunItemIds) {
                            temporaryRunItemIds = temporaryRunItemIds + itemId
                        }
                    },
                    onLaunchBattle = onLaunchBattle,
                    onSaveExploration = onSaveExploration,
                    hasClearedMondoThisWeek = hasClearedMondoThisWeek,
                )
            } else {
                LockedDungeonPreviewSubtab(dungeon = activeDungeon)
            }
        }
    }

    // --- Modal Popups ---

    if (showWeeklyProgressModal) {
        AlertDialog(
            onDismissRequest = { showWeeklyProgressModal = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.MilitaryTech, contentDescription = null, tint = MorphinGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("WEEKLY PROGRESS — W${currentIsoWeek}", color = MorphinGold, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    WeeklyProgressSubtab(
                        dungeon = activeDungeon,
                        profile = data.profile,
                        zords = data.zords,
                        hasClearedMondoThisWeek = hasClearedMondoThisWeek,
                        currentWeekKey = currentIsoWeek,
                        onReplayFloor = { showWeeklyProgressModal = false },
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showWeeklyProgressModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                ) {
                    Text("CLOSE", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
            modifier = Modifier.padding(16.dp),
        )
    }

    if (showWeaponsItemsModal) {
        AlertDialog(
            onDismissRequest = { showWeaponsItemsModal = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.Shield, contentDescription = null, tint = CyberCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("WEAPONS & TEMPORARY ITEMS", color = CyberCyan, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DungeonInventorySubtab(
                        profile = data.profile,
                        rangers = data.rangers,
                        temporaryRunItemIds = temporaryRunItemIds,
                        onEquipWeapon = onEquipWeapon,
                        onSelectPassive = onSelectPassive,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showWeaponsItemsModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                ) {
                    Text("CLOSE", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
            modifier = Modifier.padding(16.dp),
        )
    }

    if (showGridShopModal) {
        AlertDialog(
            onDismissRequest = { showGridShopModal = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.ShoppingBag, contentDescription = null, tint = MorphinGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("GRID SHOP & MACHINE CRATE", color = MorphinGold, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GridShopSubtab(
                        data = data,
                        onOpenChest = onOpenChest,
                        onPurchaseOffer = onPurchaseOffer,
                        weekKey = currentIsoWeek,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showGridShopModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                ) {
                    Text("CLOSE", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
            modifier = Modifier.padding(16.dp),
        )
    }

    if (lockedDungeonPreviewTarget != null) {
        val target = lockedDungeonPreviewTarget!!
        AlertDialog(
            onDismissRequest = { lockedDungeonPreviewTarget = null },
            title = {
                Text(
                    text = "${target.name.uppercase()} — COMING SOON",
                    color = target.portalPrimaryColor,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "${target.timeline} • ${target.faction}", style = MaterialTheme.typography.labelMedium, color = MorphinGold)
                    Text(text = target.loreSummary, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text(text = "Planned mechanics:", fontWeight = FontWeight.Bold, color = CyberCyan)
                    target.supportedMechanics.forEach { mech ->
                        Text(text = "• $mech", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { lockedDungeonPreviewTarget = null },
                    colors = ButtonDefaults.buttonColors(containerColor = target.portalPrimaryColor),
                ) {
                    Text("UNDERSTOOD", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
        )
    }

    if (showExitConfirmation) {
        AlertDialog(
            onDismissRequest = { showExitConfirmation = false },
            title = { Text("CONFIRM EXIT GRID DUNGEON", color = RangerCrimson, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Are you sure you want to exit the Infiltration Sector? Temporary dungeon keys and unspent dungeon tools will be cleared according to protocol.",
                    color = TextPrimary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isRoomInstanceMode = false
                        temporaryRunItemIds = emptyList()
                        showExitConfirmation = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                ) {
                    Text("EXIT SECTOR", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirmation = false }) {
                    Text("STAY", color = TextSecondary)
                }
            },
            containerColor = CommandDeck,
        )
    }
}

// ============================================================================================
// BLADE-STYLE HEADER & NAVIGATION CAROUSEL
// ============================================================================================

@Composable
private fun GridDungeonBladeHeader(
    dungeons: List<GridDungeonDef>,
    selectedIndex: Int,
    onSelectDungeon: (Int) -> Unit,
    credits: Long,
    onOpenWeeklyProgress: () -> Unit,
    onOpenWeaponsItems: () -> Unit,
    onOpenGridShop: () -> Unit,
    onExitDungeon: () -> Unit,
    currentWeekKey: String,
) {
    Card(
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = CommandDeck),
        border = BorderStroke(1.dp, BorderSteel),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Top Bar: Title, Credits & Exit Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.GridOn,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "GRID DUNGEONS",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            letterSpacing = 1.sp,
                        )
                        Text(
                            text = "WEEKLY CYCLE • $currentWeekKey",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontSize = 10.sp,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Credits Badge
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CanonicalResourceIcon(
                                kind = CanonicalResourceKind.GRID_CREDS,
                                size = 14.dp,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$credits",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MorphinGold,
                            )
                        }
                    }

                    // Exit Button
                    IconButton(
                        onClick = onExitDungeon,
                        modifier = Modifier
                            .size(32.dp)
                            .background(RangerCrimson.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                            .border(1.dp, RangerCrimson, RoundedCornerShape(6.dp)),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Exit Sector",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Popup Buttons Bar (Weekly Progress, Weapons & Items, Grid Shop)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Button(
                    onClick = onOpenWeeklyProgress,
                    colors = ButtonDefaults.buttonColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, MorphinGold),
                    modifier = Modifier.weight(1f).height(36.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                ) {
                    Icon(imageVector = Icons.Filled.MilitaryTech, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PROGRESS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MorphinGold)
                }

                Button(
                    onClick = onOpenWeaponsItems,
                    colors = ButtonDefaults.buttonColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, CyberCyan),
                    modifier = Modifier.weight(1f).height(36.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                ) {
                    Icon(imageVector = Icons.Filled.Shield, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("GEAR & ITEMS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                }

                Button(
                    onClick = onOpenGridShop,
                    colors = ButtonDefaults.buttonColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, MorphinGold),
                    modifier = Modifier.weight(1f).height(36.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                ) {
                    Icon(imageVector = Icons.Filled.ShoppingBag, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("GRID SHOP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MorphinGold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Blade-Style Dungeon Selection Carousel
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(dungeons.size) { idx ->
                    val d = dungeons[idx]
                    val isSelected = idx == selectedIndex

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) d.portalPrimaryColor.copy(alpha = 0.3f) else SteelSurface,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) d.portalPrimaryColor else BorderSteel,
                        ),
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { onSelectDungeon(idx) }
                            .testTag("dungeon_blade_${d.id.name}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = d.timeline.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = if (isSelected) MorphinGold else TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (d.isPlayable) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Playable",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(12.dp),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Coming Soon",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = d.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = d.faction,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = d.portalPrimaryColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================================
// 1. INFILTRATION MAP & PLAYABLE ROOM INSTANCE SUBTAB
// ============================================================================================

@Composable
private fun InfiltrationMapSubtab(
    dungeon: GridDungeonDef,
    profile: PlayerProfile,
    isRoomInstanceMode: Boolean,
    onSetRoomInstanceMode: (Boolean) -> Unit,
    onCollectTemporaryItem: (String) -> Unit,
    onLaunchBattle: (
        dungeonId: String,
        floorNumber: Int,
        roomId: String,
        bossId: String?,
        mission: MissionDef,
        isFirstWeeklyClear: Boolean,
    ) -> Unit,
    onSaveExploration: (exploredRoomIds: List<String>, solvedPuzzleIds: List<String>) -> Unit,
    hasClearedMondoThisWeek: Boolean,
) {
    val floors = remember { MachineMoonBaseFloorCatalog.floors }
    var currentFloorIndex by rememberSaveable { mutableIntStateOf(1) }
    val currentFloor = remember(currentFloorIndex) {
        MachineMoonBaseFloorCatalog.getFloor(currentFloorIndex)
    }

    var currentRoomCoordId by rememberSaveable(currentFloorIndex) {
        mutableStateOf(currentFloor.entryCoordId)
    }

    var solvedPuzzleIds by rememberSaveable {
        mutableStateOf(profile.gridDungeonSolvedPuzzles.toSet())
    }
    var exploredRoomIds by rememberSaveable {
        mutableStateOf(profile.gridDungeonExploredRooms.toSet())
    }

    // Zoom and pan state
    var mapZoomScale by rememberSaveable { mutableFloatStateOf(1.0f) }
    var panOffsetX by rememberSaveable { mutableFloatStateOf(0f) }
    var panOffsetY by rememberSaveable { mutableFloatStateOf(0f) }

    val activeRoom = currentFloor.roomAt(currentRoomCoordId)
        ?: currentFloor.roomAt(currentFloor.entryCoordId)
        ?: currentFloor.rooms.values.first()

    var activePuzzleDef by remember { mutableStateOf<GridPuzzleDef?>(null) }
    var roomRewardCollectedMessage by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Floor / Sector Selector Bar & Banner toggle
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.dp, BorderSteel),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(6.dp)) {
                // Cinematic Poster Banner for Machine Moon Base
                Card(
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(containerColor = CommandDeck),
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(id = R.drawable.img_campaign_act1_poster),
                            contentDescription = "Machine Moon Base Cinematics",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().padding(1.dp),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianVoid.copy(alpha = 0.6f)),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "MACHINE MOON BASE • ZEO COMMAND",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                )
                                Text(
                                    text = "Primary Villain: King Mondo & Machine Empire",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = CyberCyan,
                                )
                            }
                            Button(
                                onClick = { onSetRoomInstanceMode(!isRoomInstanceMode) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isRoomInstanceMode) CyberCyan else MorphinGold),
                                modifier = Modifier.height(30.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = if (isRoomInstanceMode) "VIEW MAP" else "ENTER ROOM",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ObsidianVoid,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(floors.size) { idx ->
                            val f = floors[idx]
                            val isSelected = f.floorIndex == currentFloorIndex
                            val isCleared = (profile.gridDungeonBossClears[f.primaryBossDef?.id ?: ""] ?: 0L) > 0L

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when {
                                    isSelected -> MorphinGold
                                    isCleared -> SuccessGreen.copy(alpha = 0.2f)
                                    else -> ObsidianVoid
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isSelected -> MorphinGold
                                        isCleared -> SuccessGreen
                                        else -> BorderSteel
                                    },
                                ),
                                modifier = Modifier
                                    .clickable {
                                        currentFloorIndex = f.floorIndex
                                        currentRoomCoordId = f.entryCoordId
                                        panOffsetX = 0f
                                        panOffsetY = 0f
                                    }
                                    .testTag("floor_selector_${f.floorIndex}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "SEC ${f.floorIndex}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) ObsidianVoid else TextPrimary,
                                    )
                                    if (isCleared) {
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Cleared",
                                            tint = if (isSelected) ObsidianVoid else SuccessGreen,
                                            modifier = Modifier.size(10.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Zoom Controls (when in Map mode)
                    if (!isRoomInstanceMode) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { mapZoomScale = (mapZoomScale - 0.2f).coerceAtLeast(0.7f) },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(imageVector = Icons.Filled.Remove, contentDescription = "Zoom Out", tint = MorphinGold, modifier = Modifier.size(14.dp))
                            }
                            IconButton(
                                onClick = { mapZoomScale = 1.0f; panOffsetX = 0f; panOffsetY = 0f },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Reset", tint = CyberCyan, modifier = Modifier.size(14.dp))
                            }
                            IconButton(
                                onClick = { mapZoomScale = (mapZoomScale + 0.2f).coerceAtMost(1.8f) },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = "Zoom In", tint = MorphinGold, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }

        // Main View: Either Map View or Playable Room Infiltration Instance
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            if (isRoomInstanceMode) {
                // Playable Room Infiltration Instance
                PlayableRoomInstancePanel(
                    room = activeRoom,
                    currentFloor = currentFloor,
                    isExplored = activeRoom.id in exploredRoomIds || activeRoom.coordLabel in exploredRoomIds,
                    solvedPuzzles = solvedPuzzleIds,
                    onMove = { dir ->
                        val nextCol = when (dir) {
                            GridDirection.EAST -> activeRoom.coordinate.col + 1
                            GridDirection.WEST -> activeRoom.coordinate.col - 1
                            else -> activeRoom.coordinate.col
                        }
                        val nextRow = when (dir) {
                            GridDirection.SOUTH -> activeRoom.coordinate.row + 1
                            GridDirection.NORTH -> activeRoom.coordinate.row - 1
                            else -> activeRoom.coordinate.row
                        }
                        val targetRoom = currentFloor.roomAt(nextCol, nextRow)
                        if (targetRoom != null) {
                            currentRoomCoordId = targetRoom.coordLabel
                            val nextExplored = (exploredRoomIds + targetRoom.id + targetRoom.coordLabel).distinct()
                            exploredRoomIds = nextExplored.toSet()
                            onSaveExploration(listOf(targetRoom.id, targetRoom.coordLabel), emptyList())
                        }
                    },
                    onEngageCombat = {
                        val mission = activeRoom.mission
                            ?: activeRoom.bossDef?.let { GridDungeonCatalog.buildMissionForBoss(it) }
                        if (mission != null) {
                            val isFirstClear = if (activeRoom.bossDef?.isFinalBoss == true) {
                                !hasClearedMondoThisWeek
                            } else {
                                (profile.gridDungeonBossClears[activeRoom.bossDef?.id ?: ""] ?: 0L) == 0L
                            }
                            onLaunchBattle(
                                dungeon.id.name,
                                currentFloor.floorIndex,
                                activeRoom.id,
                                activeRoom.bossDef?.id,
                                mission,
                                isFirstClear,
                            )
                        }
                    },
                    onOpenPuzzle = {
                        activePuzzleDef = activeRoom.puzzle
                    },
                    onAscendFloor = {
                        if (currentFloorIndex < floors.size) {
                            currentFloorIndex += 1
                            val nextFloor = MachineMoonBaseFloorCatalog.getFloor(currentFloorIndex)
                            currentRoomCoordId = nextFloor.entryCoordId
                            panOffsetX = 0f
                            panOffsetY = 0f
                        }
                    },
                    onSwitchToMap = { onSetRoomInstanceMode(false) },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                // Coordinate Map View
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0D1017))
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                mapZoomScale = (mapZoomScale * zoom).coerceIn(0.6f, 2.2f)
                                panOffsetX += pan.x
                                panOffsetY += pan.y
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .offset { IntOffset(panOffsetX.roundToInt(), panOffsetY.roundToInt()) }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (r in 0 until currentFloor.gridHeight) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                for (c in 0 until currentFloor.gridWidth) {
                                    val coordId = "${('A'.code + c).toChar()}${r + 1}"
                                    val room = currentFloor.roomAt(coordId)
                                    val isCurrentRoom = coordId == currentRoomCoordId
                                    val isExplored = coordId in exploredRoomIds || (room != null && room.id in exploredRoomIds)
                                    val isConnectedToCurrent = activeRoom.connections.any { dir ->
                                        when (dir) {
                                            GridDirection.NORTH -> room?.coordinate?.row == activeRoom.coordinate.row - 1 && room.coordinate.col == activeRoom.coordinate.col
                                            GridDirection.SOUTH -> room?.coordinate?.row == activeRoom.coordinate.row + 1 && room.coordinate.col == activeRoom.coordinate.col
                                            GridDirection.EAST -> room?.coordinate?.col == activeRoom.coordinate.col + 1 && room.coordinate.row == activeRoom.coordinate.row
                                            GridDirection.WEST -> room?.coordinate?.col == activeRoom.coordinate.col - 1 && room.coordinate.row == activeRoom.coordinate.row
                                        }
                                    }

                                    GridCellView(
                                        coordId = coordId,
                                        room = room,
                                        isCurrentRoom = isCurrentRoom,
                                        isExplored = isExplored,
                                        isConnected = isConnectedToCurrent,
                                        zoomScale = mapZoomScale,
                                        onSelectRoom = {
                                            if (room != null) {
                                                currentRoomCoordId = coordId
                                                val nextExplored = (exploredRoomIds + room.id + coordId).distinct()
                                                exploredRoomIds = nextExplored.toSet()
                                                onSaveExploration(listOf(room.id, coordId), emptyList())
                                                // Automatically switch to room instance on coordinate tap
                                                onSetRoomInstanceMode(true)
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }

                    // Legend Overlay
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianVoid.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, BorderSteel),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                    ) {
                        Column(modifier = Modifier.padding(6.dp)) {
                            Text(
                                text = "${currentFloor.name} (${currentFloor.sectorName})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MorphinGold,
                            )
                            Text(
                                text = "Tap room to inspect • [${activeRoom.coordLabel}]",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontSize = 9.sp,
                            )
                        }
                    }
                }
            }
        }
    }

    // Interactive Puzzle Dialog
    if (activePuzzleDef != null) {
        val puzzle = activePuzzleDef!!
        InteractivePuzzleDialog(
            puzzle = puzzle,
            onDismiss = { activePuzzleDef = null },
            onSolved = {
                val nextSolved = (solvedPuzzleIds + puzzle.id).distinct().toSet()
                solvedPuzzleIds = nextSolved
                onSaveExploration(emptyList(), listOf(puzzle.id))
                val tempItem = puzzle.rewardTemporaryItem
                if (tempItem != null) {
                    onCollectTemporaryItem(tempItem.id)
                }
                activePuzzleDef = null
                val itemSuffix = if (tempItem != null) "\nAcquired Temporary Tool: ${tempItem.name}" else ""
                roomRewardCollectedMessage = "Puzzle Solved! Earned +${puzzle.rewardCredits} Grid Credits!$itemSuffix"
            },
        )
    }

    if (roomRewardCollectedMessage != null) {
        AlertDialog(
            onDismissRequest = { roomRewardCollectedMessage = null },
            title = { Text("OPERATION UPDATE", color = MorphinGold, fontWeight = FontWeight.Bold) },
            text = { Text(roomRewardCollectedMessage ?: "", color = TextPrimary) },
            confirmButton = {
                Button(
                    onClick = { roomRewardCollectedMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                ) {
                    Text("ROGER", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
        )
    }
}

// ============================================================================================
// GRID CELL COMPONENT
// ============================================================================================

@Composable
private fun GridCellView(
    coordId: String,
    room: GridRoomDef?,
    isCurrentRoom: Boolean,
    isExplored: Boolean,
    isConnected: Boolean,
    zoomScale: Float,
    onSelectRoom: () -> Unit,
) {
    val baseSize = (54.dp * zoomScale).coerceIn(40.dp, 84.dp)

    if (room == null) {
        Box(
            modifier = Modifier
                .size(baseSize)
                .background(Color(0xFF07090D), RoundedCornerShape(4.dp))
                .border(0.5.dp, Color(0xFF131720), RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = coordId,
                style = MaterialTheme.typography.labelSmall,
                fontSize = (8 * zoomScale).sp,
                color = Color(0xFF1E2430),
            )
        }
        return
    }

    val isBoss = room.category == GridRoomCategory.MINOR_BOSS ||
        room.category == GridRoomCategory.MAJOR_BOSS ||
        room.category == GridRoomCategory.FINAL_BOSS

    val cellBorderColor = when {
        isCurrentRoom -> MorphinGold
        isExplored -> CyberCyan
        isConnected -> Color(0xFF4A5568)
        else -> Color(0xFF1E2430)
    }

    val cellBgColor = when {
        isCurrentRoom -> MorphinGold.copy(alpha = 0.25f)
        isBoss -> RangerCrimson.copy(alpha = 0.35f)
        room.category == GridRoomCategory.ELITE_COMBAT -> Color(0xFF7C2D12).copy(alpha = 0.35f)
        room.category == GridRoomCategory.PUZZLE -> Color(0xFF1E3A8A).copy(alpha = 0.35f)
        room.category == GridRoomCategory.TREASURE -> Color(0xFF854D0E).copy(alpha = 0.35f)
        isExplored -> SteelSurface
        else -> ObsidianVoid
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = cellBgColor,
        border = BorderStroke(if (isCurrentRoom) 2.dp else 1.dp, cellBorderColor),
        modifier = Modifier
            .size(baseSize)
            .clickable { onSelectRoom() }
            .testTag("grid_cell_$coordId"),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val icon = when {
                    isBoss -> Icons.Filled.MilitaryTech
                    room.category == GridRoomCategory.ELITE_COMBAT || room.category == GridRoomCategory.STANDARD_COMBAT -> Icons.Filled.SportsMma
                    room.category == GridRoomCategory.PUZZLE -> Icons.Filled.Build
                    room.category == GridRoomCategory.TREASURE -> Icons.Filled.ShoppingBag
                    room.isFloorExit -> Icons.Filled.Explore
                    else -> Icons.Filled.Info
                }
                val iconTint = when {
                    isCurrentRoom -> MorphinGold
                    isBoss -> RangerCrimson
                    room.category == GridRoomCategory.PUZZLE -> CyberCyan
                    room.category == GridRoomCategory.TREASURE -> MorphinGold
                    else -> TextSecondary
                }

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size((14 * zoomScale).dp),
                )
                Text(
                    text = coordId,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = (9 * zoomScale).sp,
                    fontWeight = if (isCurrentRoom) FontWeight.ExtraBold else FontWeight.Medium,
                    color = if (isCurrentRoom) MorphinGold else TextPrimary,
                )
            }

            if (isCurrentRoom) {
                Box(
                    modifier = Modifier
                        .size((8 * zoomScale).dp)
                        .background(MorphinGold, CircleShape)
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp),
                )
            }
        }
    }
}

// ============================================================================================
// PLAYABLE ROOM INFILTRATION INSTANCE PANEL (WITH FIXED LEFT -> UP -> DOWN -> RIGHT CONTROLS)
// ============================================================================================

@Composable
private fun PlayableRoomInstancePanel(
    room: GridRoomDef,
    currentFloor: GridFloorDef,
    isExplored: Boolean,
    solvedPuzzles: Set<String>,
    onMove: (GridDirection) -> Unit,
    onEngageCombat: () -> Unit,
    onOpenPuzzle: () -> Unit,
    onAscendFloor: () -> Unit,
    onSwitchToMap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBoss = room.category == GridRoomCategory.MINOR_BOSS ||
        room.category == GridRoomCategory.MAJOR_BOSS ||
        room.category == GridRoomCategory.FINAL_BOSS

    Card(
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, BorderSteel),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // Top Navigation Banner & Map Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MorphinGold.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, MorphinGold),
                        ) {
                            Text(
                                text = "ROOM [${room.coordLabel}]",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MorphinGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = room.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "${currentFloor.name} • ${room.subtitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                    )
                }

                Button(
                    onClick = onSwitchToMap,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Icon(imageVector = Icons.Filled.GridOn, contentDescription = null, tint = ObsidianVoid, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("MAP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ObsidianVoid)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tactical Information Panel
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ObsidianVoid,
                border = BorderStroke(1.dp, BorderSteel),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "TACTICAL ENVIRONMENT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MorphinGold,
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = when {
                                isBoss -> RangerCrimson
                                room.category.isCombat -> Color(0xFFC2410C)
                                room.category == GridRoomCategory.PUZZLE -> Color(0xFF1D4ED8)
                                else -> SteelSurface
                            },
                        ) {
                            Text(
                                text = room.category.title,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = room.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        lineHeight = 16.sp,
                    )

                    if (!room.loreSnippet.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "“${room.loreSnippet}”",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold.copy(alpha = 0.85f),
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary Infiltration Action Buttons (Combat / Puzzle / Ascend)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (room.category.isCombat) {
                    Button(
                        onClick = onEngageCombat,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBoss) RangerCrimson else MorphinGold,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_engage_combat"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SportsMma,
                            contentDescription = null,
                            tint = if (isBoss) Color.White else ObsidianVoid,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBoss) "ENGAGE SECTOR BOSS" else "INFILTRATION BATTLE",
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isBoss) Color.White else ObsidianVoid,
                        )
                    }
                }

                if (room.puzzle != null) {
                    val isSolved = room.puzzle.id in solvedPuzzles
                    Button(
                        onClick = onOpenPuzzle,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSolved) SuccessGreen else CyberCyan,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_access_puzzle"),
                    ) {
                        Icon(
                            imageVector = if (isSolved) Icons.Filled.CheckCircle else Icons.Filled.Build,
                            contentDescription = null,
                            tint = ObsidianVoid,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSolved) "CONSOLE SOLVED" else "ACCESS CONSOLE",
                            fontWeight = FontWeight.Bold,
                            color = ObsidianVoid,
                        )
                    }
                }

                if (room.isFloorExit) {
                    Button(
                        onClick = onAscendFloor,
                        colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_ascend_sector"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Explore,
                            contentDescription = null,
                            tint = ObsidianVoid,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ASCEND TO NEXT SECTOR",
                            fontWeight = FontWeight.ExtraBold,
                            color = ObsidianVoid,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = BorderSteel.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            // ============================================================================================
            // FIXED DIRECTIONAL NAVIGATION CONTROLS (STRICT ORDER: LEFT → UP → DOWN → RIGHT)
            // ============================================================================================
            Text(
                text = "ROOM DIRECTIONAL NAVIGATION",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MorphinGold,
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 1. LEFT
                DirectionButton(
                    label = "LEFT",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    enabled = GridDirection.WEST in room.connections,
                    onClick = { onMove(GridDirection.WEST) },
                )
                // 2. UP
                DirectionButton(
                    label = "UP",
                    icon = Icons.Filled.ArrowUpward,
                    enabled = GridDirection.NORTH in room.connections,
                    onClick = { onMove(GridDirection.NORTH) },
                )
                // 3. DOWN
                DirectionButton(
                    label = "DOWN",
                    icon = Icons.Filled.ArrowDownward,
                    enabled = GridDirection.SOUTH in room.connections,
                    onClick = { onMove(GridDirection.SOUTH) },
                )
                // 4. RIGHT
                DirectionButton(
                    label = "RIGHT",
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    enabled = GridDirection.EAST in room.connections,
                    onClick = { onMove(GridDirection.EAST) },
                )
            }
        }
    }
}

@Composable
private fun DirectionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) SteelSurface else ObsidianVoid,
            disabledContainerColor = ObsidianVoid,
        ),
        border = BorderStroke(1.dp, if (enabled) MorphinGold else BorderSteel),
        modifier = Modifier.size(72.dp, 48.dp),
        contentPadding = PaddingValues(4.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) MorphinGold else TextSecondary.copy(alpha = 0.3f),
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = if (enabled) TextPrimary else TextSecondary.copy(alpha = 0.3f),
            )
        }
    }
}


// ============================================================================================
// WEEKLY PROGRESS SUBTAB & MODAL CONTENT
// ============================================================================================

@Composable
private fun WeeklyProgressSubtab(
    dungeon: GridDungeonDef,
    profile: PlayerProfile,
    zords: List<OwnedZord>,
    hasClearedMondoThisWeek: Boolean,
    currentWeekKey: String,
    onReplayFloor: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.dp, MorphinGold),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "${dungeon.name.uppercase()} • WEEKLY STATUS",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MorphinGold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cycle Key: $currentWeekKey • Rooms Explored: ${profile.gridDungeonExploredRooms.size} • Puzzles Solved: ${profile.gridDungeonSolvedPuzzles.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "King Mondo Weekly Clear:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (hasClearedMondoThisWeek) SuccessGreen.copy(alpha = 0.2f) else RangerCrimson.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, if (hasClearedMondoThisWeek) SuccessGreen else RangerCrimson),
                    ) {
                        Text(
                            text = if (hasClearedMondoThisWeek) "CLEARED" else "BOOST READY",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (hasClearedMondoThisWeek) SuccessGreen else RangerCrimson,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onReplayFloor,
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text("RETURN TO SECTOR MAP / REPLAY", color = ObsidianVoid, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }

        // Sector Boss Records
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.dp, BorderSteel),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "SECTOR BOSS CLEAR RECORDS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                )
                Spacer(modifier = Modifier.height(6.dp))
                GridDungeonCatalog.bosses.forEach { boss ->
                    val clears = profile.gridDungeonBossClears[boss.id] ?: 0L
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sector ${boss.orderIndex}: ${boss.name}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                            Text(
                                text = boss.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                fontSize = 9.sp,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (clears > 0L) SuccessGreen.copy(alpha = 0.2f) else ObsidianVoid,
                            border = BorderStroke(1.dp, if (clears > 0L) SuccessGreen else BorderSteel),
                        ) {
                            Text(
                                text = if (clears > 0L) "$clears Clears" else "Unclear",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (clears > 0L) SuccessGreen else TextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }

        // Super Zeo Crystal Checklist
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.dp, BorderSteel),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "SUPER ZEO ZORD CRYSTAL REWARD ARCHIVE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MorphinGold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                val crystals = listOf(
                    Triple("Super Zeo Zord I (Pink • Circle)", "Klank & Orbus / King Mondo", "zord_super_zeo_1"),
                    Triple("Super Zeo Zord II (Yellow • Double-Bar)", "Prince Sprocket / King Mondo", "zord_super_zeo_2"),
                    Triple("Super Zeo Zord III (Blue • Triangle)", "Princess Archerina / King Mondo", "zord_super_zeo_3"),
                    Triple("Super Zeo Zord IV (Green • Rectangle)", "Prince Gasket / King Mondo", "zord_super_zeo_4"),
                    Triple("Super Zeo Zord V (Red • Star)", "Queen Machina / King Mondo", "zord_super_zeo_5"),
                    Triple("Super Zeo Megazord (Combined 5-Zord)", "King Mondo First Clear & Level 100 Unlock", "zord_super_zeo_megazord"),
                )
                crystals.forEach { (name, source, zid) ->
                    val ownedZord = zords.find { it.zordId == zid }
                    val ownedCount = ownedZord?.shards ?: 0L
                    val isUnlocked = ownedZord?.unlocked == true
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(text = "Source: $source", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 9.sp)
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isUnlocked || ownedCount > 0L) SuccessGreen.copy(alpha = 0.2f) else ObsidianVoid,
                            border = BorderStroke(1.dp, if (isUnlocked || ownedCount > 0L) SuccessGreen else BorderSteel),
                        ) {
                            Text(
                                text = if (isUnlocked) "UNLOCKED ($ownedCount)" else "$ownedCount Shards",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isUnlocked || ownedCount > 0L) SuccessGreen else TextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================================
// DUNGEON INVENTORY & WEAPONS SUBTAB
// ============================================================================================

@Composable
private fun DungeonInventorySubtab(
    profile: PlayerProfile,
    rangers: List<OwnedRanger>,
    temporaryRunItemIds: List<String>,
    onEquipWeapon: (rangerId: String, weaponId: String) -> Unit,
    onSelectPassive: (rangerId: String, weaponId: String, passiveId: String) -> Unit,
) {
    val allCatalogItems = remember {
        listOf(
            DungeonBoundItemCatalog.FOUNDRY_VALVE_WRENCH,
            DungeonBoundItemCatalog.CIRCUIT_RELAY_FUSE,
            DungeonBoundItemCatalog.TURRET_DECRYPTION_CHIP,
            DungeonBoundItemCatalog.ARENA_OVERLOAD_CELL,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Temporary & Weekly Dungeon-Bound Items
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "DUNGEON-BOUND TOOLS & WEEKLY KEYS",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MorphinGold,
                )
                val activeItems = (temporaryRunItemIds + profile.gridDungeonWeeklyItems).distinct()
                if (activeItems.isEmpty()) {
                    Text(
                        text = "No active dungeon keys or sector tools carried yet. Solve floor puzzles and explore secret rooms to collect infiltration tools.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                } else {
                    activeItems.forEach { itemId ->
                        val itemDef: DungeonBoundItemDef? = allCatalogItems.find { it.id == itemId }
                        val isWeekly = itemId in profile.gridDungeonWeeklyItems
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = itemDef?.name ?: itemId.replace('_', ' ').uppercase(),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                )
                                if (itemDef != null) {
                                    Text(
                                        text = itemDef.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        fontSize = 10.sp,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (isWeekly) CyberCyan.copy(alpha = 0.2f) else MorphinGold.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, if (isWeekly) CyberCyan else MorphinGold),
                            ) {
                                Text(
                                    text = if (isWeekly) "WEEKLY" else "RUN TOOL",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isWeekly) CyberCyan else MorphinGold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Machine Empire Alternate Weapon Arsenal Header
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.dp, CyberCyan),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "MACHINE EMPIRE WEAPON ARSENAL",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Equip specialized Machine Empire alternate weapons onto eligible Rangers and select between two tactical Moon Base passive configurations.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        // List all machine weapons in catalog
        MachineWeaponCatalog.allWeapons.forEach { weapon ->
            val isOwned = profile.unlockedMachineWeaponIds.contains(weapon.id)
            val ownedRanger = rangers.find { it.rangerId == weapon.rangerId && it.unlocked }
            val isEquipped = profile.equippedMachineWeapons[weapon.rangerId] == weapon.id ||
                ownedRanger?.equippedAlternateWeaponId == weapon.id
            val selectedPassiveId = profile.selectedMachineWeaponPassives[weapon.id]
                ?: ownedRanger?.selectedMachinePassiveId?.takeIf { it.isNotBlank() }
                ?: weapon.passiveOption1.id

            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.dp, when {
                    isEquipped -> SuccessGreen
                    isOwned -> MorphinGold
                    else -> BorderSteel
                }),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(id = weapon.spriteResId),
                            contentDescription = weapon.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(48.dp)
                                .background(ObsidianVoid, RoundedCornerShape(6.dp))
                                .border(1.dp, weapon.primaryColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                .padding(4.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = weapon.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                            Text(
                                text = weapon.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = weapon.primaryColor,
                            )
                            Text(
                                text = "ATK +${weapon.baseAtkBonus} • HP +${weapon.baseHpBonus} • DEF +${weapon.baseDefBonus} • SPD +${weapon.baseSpdBonus}",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = CyberCyan,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = when {
                                isEquipped -> SuccessGreen.copy(alpha = 0.25f)
                                isOwned -> MorphinGold.copy(alpha = 0.2f)
                                else -> ObsidianVoid
                            },
                            border = BorderStroke(1.dp, when {
                                isEquipped -> SuccessGreen
                                isOwned -> MorphinGold
                                else -> BorderSteel
                            }),
                        ) {
                            Text(
                                text = when {
                                    isEquipped -> "EQUIPPED"
                                    isOwned -> "OWNED"
                                    else -> "LOCKED"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isEquipped -> SuccessGreen
                                    isOwned -> MorphinGold
                                    else -> TextSecondary
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Text(
                        text = weapon.attachmentSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        fontSize = 11.sp,
                    )

                    Text(
                        text = "Skill: ${weapon.replacementWeaponAbility.name} • Ult: ${weapon.replacementUltimate.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontSize = 10.sp,
                    )

                    if (isOwned) {
                        Button(
                            onClick = { onEquipWeapon(weapon.rangerId, weapon.id) },
                            enabled = !isEquipped,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MorphinGold,
                                disabledContainerColor = SuccessGreen.copy(alpha = 0.25f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .testTag("btn_equip_${weapon.id}"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = if (isEquipped) "EQUIPPED ON RANGER" else "EQUIP MACHINE WEAPON",
                                color = if (isEquipped) SuccessGreen else ObsidianVoid,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            )
                        }

                        // Selectable Passives
                        weapon.passiveOptions.forEach { passive ->
                            val isActivePassive = selectedPassiveId == passive.id
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isActivePassive) CyberCyan.copy(alpha = 0.16f) else ObsidianVoid,
                                border = BorderStroke(1.dp, if (isActivePassive) CyberCyan else BorderSteel),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectPassive(weapon.rangerId, weapon.id, passive.id) }
                                    .testTag("btn_passive_${passive.id}"),
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "P${passive.optionSlot}: ${passive.name}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isActivePassive) CyberCyan else TextPrimary,
                                        )
                                        if (isActivePassive) {
                                            Text(
                                                text = "ACTIVE",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = SuccessGreen,
                                            )
                                        }
                                    }
                                    Text(
                                        text = passive.baseDescription,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                    )
                                    Text(
                                        text = passive.moonBaseBonusDescription,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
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

// ============================================================================================
// GRID SHOP SUBTAB
// ============================================================================================

@Composable
private fun GridShopSubtab(
    data: GameDashboardData,
    onOpenChest: (onComplete: (GridDungeonRewardBundle?) -> Unit) -> Unit,
    onPurchaseOffer: (GridDungeonShopOfferDef) -> Unit,
    weekKey: String,
) {
    var chestOutcomeDialog by remember { mutableStateOf<GridDungeonRewardBundle?>(null) }
    var selectedCategory by remember { mutableStateOf<GridDungeonShopCategory?>(null) }
    var pendingOffer by remember { mutableStateOf<GridDungeonShopOfferDef?>(null) }

    val filteredOffers = remember(selectedCategory) {
        if (selectedCategory == null) GridDungeonShopCatalog.allOffersForWeek(weekKey)
        else GridDungeonShopCatalog.allOffersForWeek(weekKey).filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Crate Opening Card
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = CommandDeck),
            border = BorderStroke(1.dp, MorphinGold),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.ShoppingBag, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "MACHINE DUNGEON CRATE", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = MorphinGold)
                        }
                        Text(text = "Cost: ${GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST} Credits • Opened: ${data.profile.gridDungeonChestsOpened}", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                    }

                    Button(
                        onClick = {
                            onOpenChest { outcome ->
                                chestOutcomeDialog = outcome
                            }
                        },
                        enabled = data.profile.gridDungeonCredits >= GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST,
                        colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                        modifier = Modifier.testTag("btn_open_dungeon_chest"),
                    ) {
                        Text("OPEN CRATE", color = ObsidianVoid, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Shop Category Filters
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            item {
                FilterChip(
                    label = "ALL OFFERS",
                    isSelected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                )
            }
            items(GridDungeonShopCategory.entries.toTypedArray()) { cat ->
                FilterChip(
                    label = cat.name.replace('_', ' '),
                    isSelected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                )
            }
        }

        // Shop Offers List
        filteredOffers.forEach { offer ->
            val purchases = data.profile.gridDungeonShopPurchases[offer.id] ?: 0L
            val limitReached = purchases >= offer.weeklyPurchaseLimit
            val canAfford = data.profile.gridDungeonCredits >= offer.creditCost

            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.dp, if (limitReached) BorderSteel else MorphinGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = offer.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(text = offer.subtitle, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                        Text(text = "Purchased: $purchases / ${offer.weeklyPurchaseLimit}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }

                    Button(
                        onClick = { pendingOffer = offer },
                        enabled = !limitReached && canAfford,
                        colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                        modifier = Modifier.testTag("btn_buy_offer_${offer.id}"),
                    ) {
                        Text(
                            text = if (limitReached) "SOLD OUT" else "${offer.creditCost} Creds",
                            color = ObsidianVoid,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }
    }

    if (pendingOffer != null) {
        val offer = pendingOffer!!
        AlertDialog(
            onDismissRequest = { pendingOffer = null },
            title = { Text("CONFIRM PURCHASE", color = MorphinGold, fontWeight = FontWeight.Bold) },
            text = { Text(text = "Purchase ${offer.title} for ${offer.creditCost} Grid Dungeon Credits?", color = TextPrimary) },
            confirmButton = {
                Button(
                    onClick = {
                        onPurchaseOffer(offer)
                        pendingOffer = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                ) {
                    Text("PURCHASE", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingOffer = null }) {
                    Text("CANCEL", color = TextSecondary)
                }
            },
            containerColor = CommandDeck,
        )
    }

    if (chestOutcomeDialog != null) {
        val bundle = chestOutcomeDialog!!
        AlertDialog(
            onDismissRequest = { chestOutcomeDialog = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.ShoppingBag, contentDescription = null, tint = MorphinGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CRATE REWARDS REVEALED", color = MorphinGold, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "+${bundle.gridDungeonCreditsEarned} Grid Dungeon Credits", color = MorphinGold, fontWeight = FontWeight.Bold)
                    Text(text = "+${bundle.powerCoinsEarned} Power Coins", color = CyberCyan)
                    if (bundle.droppedMachineWeaponId != null) {
                        Text(text = "WEAPON DROPPED: ${bundle.droppedMachineWeaponId.replace('_', ' ').uppercase()}!", color = SuccessGreen, fontWeight = FontWeight.ExtraBold)
                    }
                    bundle.zordCrystalsEarned.forEach { (zid, amt) ->
                        Text(text = "+$amt $zid Shards", color = TextPrimary)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { chestOutcomeDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                ) {
                    Text("CLAIM ALL", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
        )
    }
}

@Composable
private fun FilterChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MorphinGold else ObsidianVoid,
        border = BorderStroke(1.dp, if (isSelected) MorphinGold else BorderSteel),
        modifier = Modifier.clickable { onClick() },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) ObsidianVoid else TextSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

// ============================================================================================
// INTERACTIVE PUZZLE DIALOG & ARCHITECTURAL PREVIEW
// ============================================================================================

@Composable
private fun InteractivePuzzleDialog(
    puzzle: GridPuzzleDef,
    onDismiss: () -> Unit,
    onSolved: () -> Unit,
) {
    val puzzleChoices = remember(puzzle.id, puzzle.type) {
        when (puzzle.type) {
            GridPuzzleType.STEAM_VALVES -> Pair(
                listOf(
                    "Open Valve 1 (Left) & Valve 2 (Center)",
                    "Release Valve 1 (Left) & Valve 3 (Right) simultaneously",
                    "Seal all brass valves and vent central boiler",
                ),
                1,
            )
            GridPuzzleType.POWER_ROUTING -> Pair(
                listOf(
                    "Connect Relay Alpha directly to Conduit Gamma (bypass capacitor)",
                    "Route Relay Alpha through the overloaded capacitor bank",
                    "Bridge Relay Beta to Auxiliary Shield Bus",
                ),
                0,
            )
            GridPuzzleType.TARGETING_SYSTEM -> Pair(
                listOf(
                    "Angle Prism 1 at 90° West and Prism 2 at 45° South",
                    "Reflect both prisms toward the central corridor",
                    "Angle Prism 1 at 45° East and Prism 2 at 90° North",
                ),
                2,
            )
            GridPuzzleType.VOLTAGE_OVERLOAD -> Pair(
                listOf(
                    "Charge Capacitor 1 into the outer arena wall",
                    "Discharge Capacitor 2 into the central copper grounding rod",
                    "Reverse polarity across all four floor coils",
                ),
                1,
            )
            GridPuzzleType.OPTIC_FREQUENCY_SYNC -> Pair(
                listOf(
                    "Calibrate Sensor 1 to 650nm (Magenta) & Sensor 2 to 580nm (Gold)",
                    "Calibrate Sensor 1 to 470nm (Blue) & Sensor 2 to 530nm (Green)",
                    "Pulse Sensor 1 and Sensor 2 at 700nm overdrive",
                ),
                0,
            )
        }
    }
    val options = puzzleChoices.first
    val correctIndex = puzzleChoices.second

    var selectedOptionIndex by remember(puzzle.id) { mutableIntStateOf(-1) }
    var showHint by remember(puzzle.id) { mutableStateOf(false) }
    var wrongAttemptMessage by remember(puzzle.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Filled.Build, contentDescription = null, tint = CyberCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = puzzle.title, color = CyberCyan, fontWeight = FontWeight.Bold)
                    Text(
                        text = "MECHANIC: ${puzzle.mechanicFamily.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontSize = 10.sp,
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = puzzle.description, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                TextButton(
                    onClick = { showHint = !showHint },
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text(
                        text = if (showHint) "HIDE TACTICAL SCAN HINT" else "RUN ALPHA-5 TACTICAL SCAN (HINT)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (showHint) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = puzzle.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MorphinGold,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }
                options.forEachIndexed { idx, opt ->
                    val isSelected = selectedOptionIndex == idx
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isSelected) CyberCyan.copy(alpha = 0.2f) else SteelSurface,
                        border = BorderStroke(1.dp, if (isSelected) CyberCyan else BorderSteel),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedOptionIndex = idx
                                wrongAttemptMessage = null
                            }
                            .testTag("puzzle_option_$idx"),
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) CyberCyan else TextPrimary,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                if (wrongAttemptMessage != null) {
                    Text(
                        text = wrongAttemptMessage ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = RangerCrimson,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedOptionIndex == correctIndex) {
                        onSolved()
                    } else if (selectedOptionIndex >= 0) {
                        wrongAttemptMessage = "Override rejected! Check the tactical scan hint and recalibrate."
                    }
                },
                enabled = selectedOptionIndex >= 0,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                modifier = Modifier.testTag("btn_execute_puzzle_override"),
            ) {
                Text("EXECUTE OVERRIDE", color = ObsidianVoid, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = TextSecondary)
            }
        },
        containerColor = CommandDeck,
    )
}

@Composable
private fun LockedDungeonPreviewSubtab(dungeon: GridDungeonDef) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = dungeon.portalPrimaryColor.copy(alpha = 0.2f),
            border = BorderStroke(2.dp, dungeon.portalPrimaryColor),
            modifier = Modifier.size(72.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = dungeon.portalPrimaryColor,
                    modifier = Modifier.size(36.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = dungeon.name.uppercase(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            letterSpacing = 1.sp,
        )
        Text(
            text = "${dungeon.timeline} • ${dungeon.faction}",
            style = MaterialTheme.typography.labelMedium,
            color = dungeon.portalPrimaryColor,
        )

        Spacer(modifier = Modifier.height(12.dp))
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = CommandDeck),
            border = BorderStroke(1.dp, BorderSteel),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "ARCHITECTURAL OVERVIEW",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MorphinGold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dungeon.loreSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Planned Mechanics:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                )
                dungeon.supportedMechanics.forEach { mech ->
                    Text(
                        text = "• $mech",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        fontSize = 11.sp,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ObsidianVoid,
            border = BorderStroke(1.dp, BorderSteel),
        ) {
            Text(
                text = "COMING IN NEXT EXPANSION PHASE",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}
