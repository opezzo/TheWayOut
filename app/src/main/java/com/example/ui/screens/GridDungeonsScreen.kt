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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.GridDungeonDef
import com.example.model.GridDungeonMode
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridDungeonRegistry
import com.example.model.GridDungeonRewardBundle
import com.example.model.GridDungeonShopCatalog
import com.example.model.GridDungeonShopOfferDef
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.SecretHunterRewardChoice
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.EarthPrimeBladeStyle
import com.example.ui.components.EarthPrimeBladesContainer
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
    onEnterDungeon: (
        dungeon: GridDungeonDef,
        startFloor: Int,
        startCoord: String,
        isChallengeMode: Boolean,
        selectedModifierIds: List<String>,
    ) -> Unit,
    onResetCheckpoint: () -> Unit = {},
    onOpenChest: (onComplete: (GridDungeonRewardBundle?) -> Unit) -> Unit,
    onOpenDungeonSupplyChest: (
        dungeonId: String,
        chestId: String,
        onComplete: (com.example.model.DungeonSupplyChestOpenResult?) -> Unit,
    ) -> Unit = { _, _, cb -> cb(null) },
    onPurchaseOffer: (GridDungeonShopOfferDef) -> Unit,
    onEquipWeapon: (rangerId: String, weaponId: String) -> Unit,
    onSelectPassive: (rangerId: String, weaponId: String, passiveId: String) -> Unit,
    onSelectChallengeWeaponPerks: (weaponId: String, perkIds: List<String>) -> Unit = { _, _ -> },
    onClaimTriumph: (triumphId: String) -> Unit = {},
    onClaimSecretHunter: (choice: SecretHunterRewardChoice) -> Unit = {},
    onClaimModifierMastery: () -> Unit = {},
    isGridDungeonCombatActive: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var selectedDungeonIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedModeKey by rememberSaveable { mutableStateOf(GridDungeonMode.NORMAL.key) }
    var selectedChallengeModifierIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var showModeDropdown by remember { mutableStateOf(false) }
    var showDungeonHubModal by remember { mutableStateOf(false) }
    var showChallengeModifiersModal by remember { mutableStateOf(false) }
    var lockedPreviewTarget by remember { mutableStateOf<GridDungeonDef?>(null) }

    val selectedMode = remember(selectedModeKey) {
        if (selectedModeKey == GridDungeonMode.CHALLENGE.key) GridDungeonMode.CHALLENGE else GridDungeonMode.NORMAL
    }
    val isChallengeSelected = selectedMode == GridDungeonMode.CHALLENGE
    val dungeons = remember { GridDungeonRegistry.allDungeons }
    val activeDungeon = dungeons.getOrElse(selectedDungeonIndex) { dungeons.first() }

    val currentIsoWeek = remember { GridDungeonShopCatalog.currentIsoWeekKey() }
    val normalizedProfile = remember(data.profile, currentIsoWeek) {
        GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(data.profile, currentIsoWeek)
    }
    val hasClearedMondoThisWeek = normalizedProfile.gridDungeonWeeklyMondoClearWeek == currentIsoWeek
    val hasClaimableRewards = remember(normalizedProfile, currentIsoWeek) {
        GridDungeonProgressionEngine.hasClaimableTriumphOrMilestone(normalizedProfile, currentIsoWeek)
    }
    val completedWeeklyChallengeMods = remember(normalizedProfile, currentIsoWeek) {
        GridDungeonProgressionEngine.completedChallengeModifiersThisWeek(normalizedProfile, currentIsoWeek)
    }
    val reachedFloors = remember(normalizedProfile) {
        GridDungeonProgressionEngine.reachedFastTravelFloors(normalizedProfile)
    }
    val savedCheckpoint = remember(normalizedProfile.gridDungeonWeeklyClearedRooms, reachedFloors) {
        val raw = normalizedProfile.gridDungeonWeeklyClearedRooms["_checkpoint"]
        val parts = raw?.split(":")
        val floorNum = parts?.getOrNull(0)?.toIntOrNull()
        val coord = parts?.getOrNull(1)
        if (floorNum != null && floorNum in reachedFloors && floorNum in 1..MachineMoonBaseFloorCatalog.floors.size && !coord.isNullOrBlank()) {
            val validRoom = MachineMoonBaseFloorCatalog.getFloor(floorNum).roomAt(coord)
            if (validRoom != null) Pair(floorNum, coord) else null
        } else {
            null
        }
    }
    val activeDungeonModifiers = remember(activeDungeon.id.id) {
        GridDungeonChallengeCatalog.modifiersForDungeon(activeDungeon.id.id)
    }
    val validSelectedMods = remember(selectedChallengeModifierIds, activeDungeonModifiers) {
        val allowed = activeDungeonModifiers.map { it.id }.toSet()
        selectedChallengeModifierIds
            .distinct()
            .filter { it in allowed }
            .take(GridDungeonChallengeCatalog.MAX_SELECTED_MODIFIERS)
    }
    val startFloor = savedCheckpoint?.first ?: 1
    val startCoord = remember(savedCheckpoint) {
        savedCheckpoint?.second ?: MachineMoonBaseFloorCatalog.getFloor(startFloor).entryCoordId
    }
    val posterScrim = remember {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.0f to ObsidianVoid.copy(alpha = 0.56f),
                0.18f to Color.Transparent,
                0.82f to Color.Transparent,
                1.0f to ObsidianVoid.copy(alpha = 0.48f),
            ),
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("grid_dungeons_screen"),
    ) {
        // 1. Compact Header Strip (Grid Dungeons + Weekly Cycle + Credits)
        Surface(
            color = CommandDeck,
            border = BorderStroke(1.dp, activeDungeon.portalPrimaryColor.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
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
                                .padding(6.dp)
                                .size(16.dp),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "GRID DUNGEONS",
                            fontFamily = PixelifySansFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            color = if (hasClearedMondoThisWeek) SuccessGreen.copy(alpha = 0.18f) else CyberCyan.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, if (hasClearedMondoThisWeek) SuccessGreen else CyberCyan.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(4.dp),
                        ) {
                            Text(
                                text = "W$currentIsoWeek",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (hasClearedMondoThisWeek) SuccessGreen else CyberCyan,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.8f)),
                    modifier = Modifier.testTag("grid_dungeons_credits_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        CanonicalResourceIcon(kind = CanonicalResourceKind.GRID_CREDS, size = 15.dp)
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

        // 2. Large, Unobstructed Movie-Poster Artwork Centerpiece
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
                    hasAlertDot = d.isPlayable && (!hasClearedMondoThisWeek || hasClaimableRewards),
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("grid_dungeon_poster_${dungeon.id.name}"),
                ) {
                    Image(
                        painter = painterResource(id = dungeon.bladeBackdropResId),
                        contentDescription = "${dungeon.name} movie poster artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(posterScrim),
                    )
                }
            },
        ) { dungeon, _, bladeModifier ->
            Box(modifier = bladeModifier.fillMaxSize()) {
                // Minimal edge-only pills so the center movie poster remains unobstructed
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PosterInfoChip(
                        text = if (dungeon.isPlayable && isChallengeSelected) {
                            "CHALLENGE • ${GridDungeonChallengeCatalog.CHALLENGE_BASELINE_POWER}+ PR"
                        } else {
                            "PWR ${dungeon.recommendedPower}+"
                        },
                        accent = if (dungeon.isPlayable && isChallengeSelected) RangerCrimson else MorphinGold,
                    )
                    if (dungeon.isPlayable && savedCheckpoint != null) {
                        PosterInfoChip(
                            text = "SECTOR ${savedCheckpoint.first} [${savedCheckpoint.second}]",
                            accent = CyberCyan,
                        )
                    } else if (!dungeon.isPlayable) {
                        PosterInfoChip(
                            text = "COMING SOON",
                            accent = RangerCrimson,
                        )
                    }
                }
            }
        }

        // 3. Compact Consolidated Action Dock (Dungeon Hub + Mode Selector + Prominent Enter Dungeon CTA)
        Surface(
            color = CommandDeck,
            border = BorderStroke(
                width = 1.dp,
                color = if (activeDungeon.isPlayable && isChallengeSelected) {
                    RangerCrimson.copy(alpha = 0.7f)
                } else {
                    activeDungeon.portalPrimaryColor.copy(alpha = 0.5f)
                },
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("grid_dungeon_action_dock"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Single Consolidated Dungeon Hub Entry Point (Weekly Progress + Weapons & Items + Grid Shop)
                    Surface(
                        onClick = { showDungeonHubModal = true },
                        color = SteelSurface,
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.85f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .testTag("btn_open_dungeon_hub"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Dashboard,
                                contentDescription = "Open Dungeon Hub",
                                tint = MorphinGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DUNGEON HUB",
                                fontFamily = PixelifySansFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (hasClaimableRewards) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MorphinGold)
                                        .testTag("dungeon_hub_claimable_dot"),
                                )
                            }
                        }
                    }

                    if (activeDungeon.isPlayable) {
                        // Compact Normal / Challenge Difficulty Dropdown
                        Box {
                            Surface(
                                onClick = { showModeDropdown = true },
                                color = if (isChallengeSelected) RangerCrimson.copy(alpha = 0.22f) else SteelSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isChallengeSelected) RangerCrimson else CyberCyan,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("grid_dungeon_mode_dropdown"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = selectedMode.label.uppercase(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isChallengeSelected) RangerCrimson else CyberCyan,
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = "Select Dungeon Mode",
                                        tint = if (isChallengeSelected) RangerCrimson else CyberCyan,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = showModeDropdown,
                                onDismissRequest = { showModeDropdown = false },
                                containerColor = CommandDeck,
                            ) {
                                GridDungeonMode.entries.forEach { mode ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = mode.label,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (mode == GridDungeonMode.CHALLENGE) RangerCrimson else CyberCyan,
                                                )
                                                Text(
                                                    text = if (mode == GridDungeonMode.CHALLENGE) {
                                                        "15,000+ PR • +25% Pool • Up to 3 Modifiers"
                                                    } else {
                                                        "Standard Machine Moon Base progression"
                                                    },
                                                    fontSize = 10.sp,
                                                    color = TextSecondary,
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedModeKey = mode.key
                                            showModeDropdown = false
                                        },
                                        modifier = Modifier.testTag("grid_dungeon_mode_option_${mode.key}"),
                                    )
                                }
                            }
                        }

                        if (isChallengeSelected && activeDungeonModifiers.isNotEmpty()) {
                            Surface(
                                onClick = { showChallengeModifiersModal = true },
                                color = if (validSelectedMods.isNotEmpty()) RangerCrimson.copy(alpha = 0.25f) else SteelSurface,
                                border = BorderStroke(1.dp, if (validSelectedMods.isNotEmpty()) MorphinGold else RangerCrimson),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_open_challenge_modifiers"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Tune,
                                        contentDescription = "Configure Challenge Modifiers",
                                        tint = MorphinGold,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = "${validSelectedMods.size}/3",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MorphinGold,
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Prominent Primary Action Button — ENTER DUNGEON
                if (activeDungeon.isPlayable) {
                    val effectiveMods = if (isChallengeSelected) validSelectedMods else emptyList()
                    Button(
                        onClick = {
                            onEnterDungeon(
                                activeDungeon,
                                startFloor,
                                startCoord,
                                isChallengeSelected,
                                effectiveMods,
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isChallengeSelected) RangerCrimson else MorphinGold,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("btn_enter_dungeon_${activeDungeon.id.name}"),
                    ) {
                        Icon(
                            imageVector = if (isChallengeSelected) Icons.Filled.Warning else Icons.Filled.Explore,
                            contentDescription = null,
                            tint = if (isChallengeSelected) Color.White else ObsidianVoid,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                isChallengeSelected -> "ENTER CHALLENGE • ${effectiveMods.size}/3 MODS"
                                savedCheckpoint != null -> "RESUME DUNGEON • SECTOR $startFloor [$startCoord]"
                                else -> "ENTER DUNGEON"
                            },
                            fontFamily = PixelifySansFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isChallengeSelected) Color.White else ObsidianVoid,
                        )
                    }
                } else {
                    Button(
                        onClick = { lockedPreviewTarget = activeDungeon },
                        colors = ButtonDefaults.buttonColors(containerColor = activeDungeon.portalPrimaryColor),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("btn_enter_dungeon_${activeDungeon.id.name}"),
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

    // --- Consolidated Dungeon Hub Modal (Weekly Progress + Weapons & Items + Grid Shop) ---
    if (showDungeonHubModal) {
        GridDungeonHubDialog(
            dungeon = activeDungeon,
            data = data,
            temporaryRunItemIds = temporaryRunItemIds,
            hasClearedMondoThisWeek = hasClearedMondoThisWeek,
            currentWeekKey = currentIsoWeek,
            savedCheckpointLabel = savedCheckpoint?.let { "Sector ${it.first} [${it.second}]" },
            isCombatLocked = isGridDungeonCombatActive,
            onResetCheckpoint = if (savedCheckpoint != null) {
                {
                    onResetCheckpoint()
                }
            } else null,
            onClaimTriumph = onClaimTriumph,
            onClaimSecretHunter = onClaimSecretHunter,
            onClaimModifierMastery = onClaimModifierMastery,
            onOpenChest = onOpenChest,
            onOpenDungeonSupplyChest = onOpenDungeonSupplyChest,
            onPurchaseOffer = onPurchaseOffer,
            onEquipWeapon = onEquipWeapon,
            onSelectPassive = onSelectPassive,
            onSelectChallengeWeaponPerks = onSelectChallengeWeaponPerks,
            onDismiss = { showDungeonHubModal = false },
        )
    }

    if (showChallengeModifiersModal) {
        GridDungeonChallengeModifiersDialog(
            dungeonId = activeDungeon.id.id,
            selectedModifierIds = validSelectedMods,
            completedThisWeekIds = completedWeeklyChallengeMods,
            onToggleModifier = { modId ->
                selectedChallengeModifierIds = if (modId in validSelectedMods) {
                    validSelectedMods - modId
                } else if (validSelectedMods.size < GridDungeonChallengeCatalog.MAX_SELECTED_MODIFIERS) {
                    validSelectedMods + modId
                } else {
                    validSelectedMods
                }
            },
            onDismiss = { showChallengeModifiersModal = false },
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
        color = ObsidianVoid.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.85f)),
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
