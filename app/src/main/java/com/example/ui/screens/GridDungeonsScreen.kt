package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GridDungeonDef
import com.example.model.GridDungeonRegistry
import com.example.model.GridDungeonRewardBundle
import com.example.model.GridDungeonShopCatalog
import com.example.model.GridDungeonShopOfferDef
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.EarthPrimeBladeStyle
import com.example.ui.components.EarthPrimeBladesContainer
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
import com.example.viewmodel.GameDashboardData

@Composable
fun GridDungeonsScreen(
    data: GameDashboardData,
    temporaryRunItemIds: List<String> = emptyList(),
    onEnterDungeon: (dungeon: GridDungeonDef, startFloor: Int, startCoord: String) -> Unit,
    onResetCheckpoint: () -> Unit = {},
    onOpenChest: (onComplete: (GridDungeonRewardBundle?) -> Unit) -> Unit,
    onPurchaseOffer: (GridDungeonShopOfferDef) -> Unit,
    onEquipWeapon: (rangerId: String, weaponId: String) -> Unit,
    onSelectPassive: (rangerId: String, weaponId: String, passiveId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedDungeonIndex by rememberSaveable { mutableIntStateOf(0) }
    val dungeons = remember { GridDungeonRegistry.allDungeons }
    val activeDungeon = dungeons.getOrElse(selectedDungeonIndex) { dungeons.first() }

    val currentIsoWeek = remember { GridDungeonShopCatalog.currentIsoWeekKey() }
    val hasClearedMondoThisWeek = data.profile.gridDungeonWeeklyMondoClearWeek == currentIsoWeek

    val savedCheckpoint = remember(data.profile.gridDungeonWeeklyClearedRooms) {
        val raw = data.profile.gridDungeonWeeklyClearedRooms["_checkpoint"]
        val parts = raw?.split(":")
        val floorNum = parts?.getOrNull(0)?.toIntOrNull()
        val coord = parts?.getOrNull(1)
        if (floorNum != null && floorNum in 1..MachineMoonBaseFloorCatalog.floors.size && !coord.isNullOrBlank()) {
            val validRoom = MachineMoonBaseFloorCatalog.getFloor(floorNum).roomAt(coord)
            if (validRoom != null) Pair(floorNum, coord) else null
        } else {
            null
        }
    }

    var showWeeklyProgressModal by remember { mutableStateOf(false) }
    var showWeaponsItemsModal by remember { mutableStateOf(false) }
    var showGridShopModal by remember { mutableStateOf(false) }
    var lockedPreviewTarget by remember { mutableStateOf<GridDungeonDef?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("grid_dungeons_screen"),
    ) {
        // Command Header Strip (Retains Grid Dungeons title, icon, weekly cycle & Grid Credits — NO red X)
        Surface(
            color = CommandDeck,
            border = BorderStroke(1.dp, activeDungeon.portalPrimaryColor.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        color = activeDungeon.portalPrimaryColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, activeDungeon.portalPrimaryColor),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GridOn,
                            contentDescription = "Grid Dungeons",
                            tint = activeDungeon.portalPrimaryColor,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(18.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "GRID DUNGEONS",
                            fontFamily = PixelifySansFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "WEEKLY CYCLE • W$currentIsoWeek",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan,
                            )
                            Surface(
                                color = if (hasClearedMondoThisWeek) SuccessGreen.copy(alpha = 0.2f) else MorphinGold.copy(alpha = 0.18f),
                                border = BorderStroke(0.8.dp, if (hasClearedMondoThisWeek) SuccessGreen else MorphinGold),
                                shape = RoundedCornerShape(4.dp),
                            ) {
                                Text(
                                    text = if (hasClearedMondoThisWeek) "CLEARED" else "ACTIVE",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (hasClearedMondoThisWeek) SuccessGreen else MorphinGold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                }

                // Grid Credits Resource Counter
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.8f)),
                    modifier = Modifier.testTag("grid_dungeons_credits_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        CanonicalResourceIcon(kind = CanonicalResourceKind.GRID_CREDS, size = 16.dp)
                        Text(
                            text = "${data.profile.gridDungeonCredits}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                    }
                }
            }
        }

        // Main Movie-Poster Blade Presentation (Fills remaining height above permanent bottom navigation)
        EarthPrimeBladesContainer(
            items = dungeons,
            selectedIndex = selectedDungeonIndex,
            onSelectIndex = { selectedDungeonIndex = it },
            styleFor = { d ->
                EarthPrimeBladeStyle(
                    tagSuffix = d.id.name.lowercase(),
                    verticalTabLabel = d.name.removePrefix("The ").uppercase(),
                    headerTitle = d.name,
                    headerBadge = if (d.isPlayable) "${d.totalFloors} SECTORS" else "LOCKED",
                    accentColor = d.portalPrimaryColor,
                    secondaryAccent = d.portalAccentColor,
                    bodyTopColor = d.portalDarkColor,
                    bodyMidColor = ObsidianVoid,
                    bodyBottomColor = d.portalDarkColor,
                    hasAlertDot = d.isPlayable && !hasClearedMondoThisWeek,
                )
            },
            testTagPrefix = "grid_dungeon",
            compactChrome = true,
            alwaysShowSelectorPills = false,
            navBarAtBottom = false,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            animatedBackdrop = { dungeon, _ ->
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = dungeon.bladeBackdropResId),
                        contentDescription = "${dungeon.name} backdrop",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    // Movie-poster contrast scrim: keep center artwork bright & visible while keeping top/bottom overlays crisp
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to ObsidianVoid.copy(alpha = 0.78f),
                                        0.24f to ObsidianVoid.copy(alpha = 0.22f),
                                        0.52f to Color.Transparent,
                                        0.72f to ObsidianVoid.copy(alpha = 0.68f),
                                        1.0f to ObsidianVoid.copy(alpha = 0.96f),
                                    ),
                                ),
                            ),
                    )
                }
            },
        ) { dungeon, style, bladeModifier ->
            Box(modifier = bladeModifier.fillMaxSize()) {
                // Top Cinematic Info Pills (Villain, Timeline, Power)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PosterInfoChip(
                            text = dungeon.timeline.uppercase(),
                            accent = CyberCyan,
                        )
                        PosterInfoChip(
                            text = "PWR ${dungeon.recommendedPower}+",
                            accent = MorphinGold,
                        )
                        if (!dungeon.isPlayable) {
                            PosterInfoChip(
                                text = "COMING SOON",
                                accent = RangerCrimson,
                            )
                        }
                    }

                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, style.accentColor.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "SOVEREIGN:",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                            )
                            Text(
                                text = dungeon.primaryVillain.uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = style.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "• ${dungeon.faction}",
                                fontSize = 9.sp,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Bottom Overlay HUD — Keeps Center Illustration Unobstructed
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, style.accentColor.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (dungeon.bladeTagline.isNotBlank()) {
                                Text(
                                    text = dungeon.bladeTagline,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = dungeon.loreSummary,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "HEADQUARTERS: ${dungeon.headquarters}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CyberCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    // Clean Overlaid Utility Popups (Weekly Progress | Weapons & Items | Grid Shop)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        BladeOverlayPopupButton(
                            label = "WEEKLY PROGRESS",
                            icon = Icons.Filled.MilitaryTech,
                            accent = MorphinGold,
                            onClick = { showWeeklyProgressModal = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_open_weekly_progress"),
                        )
                        BladeOverlayPopupButton(
                            label = "WEAPONS & ITEMS",
                            icon = Icons.Filled.Shield,
                            accent = CyberCyan,
                            onClick = { showWeaponsItemsModal = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_open_weapons_items"),
                        )
                        BladeOverlayPopupButton(
                            label = "GRID SHOP",
                            icon = Icons.Filled.ShoppingBag,
                            accent = style.accentColor,
                            onClick = { showGridShopModal = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_open_grid_shop"),
                        )
                    }

                    // Active Checkpoint Status + Reset Run Option (only when playable & checkpoint exists)
                    if (dungeon.isPlayable && savedCheckpoint != null) {
                        Surface(
                            color = SteelSurface.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "CHECKPOINT SAVED • SECTOR ${savedCheckpoint.first} [${savedCheckpoint.second}]",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                OutlinedButton(
                                    onClick = onResetCheckpoint,
                                    border = BorderStroke(1.dp, RangerCrimson.copy(alpha = 0.8f)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_reset_dungeon_checkpoint"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Reset checkpoint to Sector 1 A1",
                                        tint = RangerCrimson,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "NEW RUN",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RangerCrimson,
                                    )
                                }
                            }
                        }
                    }

                    // Prominent ENTER DUNGEON CTA
                    if (dungeon.isPlayable) {
                        val startFloor = savedCheckpoint?.first ?: 1
                        val startCoord = savedCheckpoint?.second
                            ?: MachineMoonBaseFloorCatalog.getFloor(startFloor).entryCoordId
                        Button(
                            onClick = { onEnterDungeon(dungeon, startFloor, startCoord) },
                            colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("btn_enter_dungeon_${dungeon.id.name}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Explore,
                                contentDescription = null,
                                tint = ObsidianVoid,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (savedCheckpoint != null) {
                                    "RESUME DUNGEON • SECTOR $startFloor [$startCoord]"
                                } else {
                                    "ENTER DUNGEON"
                                },
                                fontFamily = PixelifySansFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ObsidianVoid,
                            )
                        }
                    } else {
                        Button(
                            onClick = { lockedPreviewTarget = dungeon },
                            colors = ButtonDefaults.buttonColors(containerColor = style.accentColor),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("btn_enter_dungeon_${dungeon.id.name}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PREVIEW LOCKED SECTOR",
                                fontFamily = PixelifySansFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }

    // --- Clean Popups Overlaid Above Selection Blade ---

    if (showWeeklyProgressModal) {
        val startFloor = savedCheckpoint?.first ?: 1
        val startCoord = savedCheckpoint?.second ?: MachineMoonBaseFloorCatalog.getFloor(startFloor).entryCoordId
        GridDungeonWeeklyProgressDialog(
            dungeon = activeDungeon,
            profile = data.profile,
            zords = data.zords,
            hasClearedMondoThisWeek = hasClearedMondoThisWeek,
            currentWeekKey = currentIsoWeek,
            actionLabel = if (savedCheckpoint != null) "RESUME AT SECTOR $startFloor [$startCoord]" else "ENTER DUNGEON",
            onAction = if (activeDungeon.isPlayable) {
                {
                    showWeeklyProgressModal = false
                    onEnterDungeon(activeDungeon, startFloor, startCoord)
                }
            } else {
                null
            },
            onDismiss = { showWeeklyProgressModal = false },
        )
    }

    if (showWeaponsItemsModal) {
        GridDungeonWeaponsItemsDialog(
            profile = data.profile,
            rangers = data.rangers,
            temporaryRunItemIds = temporaryRunItemIds,
            onEquipWeapon = onEquipWeapon,
            onSelectPassive = onSelectPassive,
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

    if (lockedPreviewTarget != null) {
        GridDungeonLockedPreviewDialog(
            target = lockedPreviewTarget!!,
            onDismiss = { lockedPreviewTarget = null },
        )
    }
}

@Composable
private fun PosterInfoChip(
    text: String,
    accent: Color,
) {
    Surface(
        color = ObsidianVoid.copy(alpha = 0.80f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun BladeOverlayPopupButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = CommandDeck.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
