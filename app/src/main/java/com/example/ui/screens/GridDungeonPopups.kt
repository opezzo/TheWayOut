package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.text.style.TextOverflow
import com.example.model.ChallengeModifierMasteryState
import com.example.model.DungeonBoundItemCatalog
import com.example.model.DungeonSupplyChestCatalog
import com.example.model.DungeonSupplyChestEngine
import com.example.model.DungeonSupplyChestOpenResult
import com.example.model.PrefixWeaponPolicyRegistry
import com.example.model.DungeonBoundItemDef
import com.example.model.GridDungeonCatalog
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.GridDungeonDef
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridDungeonRewardBundle
import com.example.model.GridDungeonShopCatalog
import com.example.model.GridDungeonShopCategory
import com.example.model.GridDungeonShopOfferDef
import com.example.model.GridPuzzleDef
import com.example.model.GridPuzzleType
import com.example.model.MachineMoonBaseTriumphCatalog
import com.example.model.MachineMoonBaseTriumphStatus
import com.example.model.MachineWeaponCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.SecretHunterRewardChoice
import com.example.model.SpecialOpsWeaponCatalog
import com.example.ui.hd2d.Hd2dSignatureWeaponSprite
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

enum class GridDungeonHubTab(val label: String, val tag: String) {
    WEEKLY_PROGRESS("PROGRESS", "dungeon_hub_tab_progress"),
    WEAPONS_ITEMS("ARMORY", "dungeon_hub_tab_weapons"),
    GRID_SHOP("SHOP", "dungeon_hub_tab_shop"),
}

@Composable
fun GridDungeonHubDialog(
    dungeon: GridDungeonDef,
    data: GameDashboardData,
    temporaryRunItemIds: List<String>,
    hasClearedMondoThisWeek: Boolean,
    currentWeekKey: String,
    savedCheckpointLabel: String? = null,
    isCombatLocked: Boolean = false,
    initialTab: GridDungeonHubTab = GridDungeonHubTab.WEEKLY_PROGRESS,
    onResetCheckpoint: (() -> Unit)? = null,
    onClaimTriumph: (triumphId: String) -> Unit = {},
    onClaimSecretHunter: (choice: SecretHunterRewardChoice) -> Unit = {},
    onClaimModifierMastery: () -> Unit = {},
    onOpenChest: (onComplete: (GridDungeonRewardBundle?) -> Unit) -> Unit,
    onOpenDungeonSupplyChest: (
        dungeonId: String,
        chestId: String,
        onComplete: (DungeonSupplyChestOpenResult?) -> Unit,
    ) -> Unit = { _, _, cb -> cb(null) },
    onPurchaseOffer: (GridDungeonShopOfferDef) -> Unit,
    onEquipWeapon: (rangerId: String, weaponId: String) -> Unit,
    onSelectPassive: (rangerId: String, weaponId: String, passiveId: String) -> Unit,
    onSelectChallengeWeaponPerks: (weaponId: String, perkIds: List<String>) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
) {
    var activeTab by remember { mutableStateOf(initialTab) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Dashboard,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "DUNGEON HUB",
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    val dungeonKeys = DungeonSupplyChestEngine.keyBalanceForDungeon(data.profile, dungeon.id.id)
                    if (DungeonSupplyChestCatalog.chestForDungeon(dungeon.id.id) != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                        ) {
                            Text(
                                text = "$dungeonKeys KEY",
                                color = CyberCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                    .testTag("hub_dungeon_supply_key_badge"),
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                    ) {
                        Text(
                            text = "${data.profile.gridDungeonCredits} CR",
                            color = MorphinGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.74f)
                    .testTag("grid_dungeon_hub_dialog"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GridDungeonHubTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val accent = when (tab) {
                            GridDungeonHubTab.WEEKLY_PROGRESS -> MorphinGold
                            GridDungeonHubTab.WEAPONS_ITEMS -> CyberCyan
                            GridDungeonHubTab.GRID_SHOP -> dungeon.portalPrimaryColor
                        }
                        Surface(
                            onClick = { activeTab = tab },
                            color = if (selected) accent.copy(alpha = 0.22f) else ObsidianVoid,
                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else BorderSteel),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag(tab.tag),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = tab.label,
                                    color = if (selected) accent else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    when (activeTab) {
                        GridDungeonHubTab.WEEKLY_PROGRESS -> {
                            WeeklyProgressPanel(
                                dungeon = dungeon,
                                profile = data.profile,
                                zords = data.zords,
                                hasClearedMondoThisWeek = hasClearedMondoThisWeek,
                                currentWeekKey = currentWeekKey,
                                savedCheckpointLabel = savedCheckpointLabel,
                                onResetCheckpoint = onResetCheckpoint,
                                onClaimTriumph = onClaimTriumph,
                                onClaimSecretHunter = onClaimSecretHunter,
                                onClaimModifierMastery = onClaimModifierMastery,
                            )
                        }
                        GridDungeonHubTab.WEAPONS_ITEMS -> {
                            DungeonInventoryPanel(
                                profile = data.profile,
                                rangers = data.rangers,
                                temporaryRunItemIds = temporaryRunItemIds,
                                onEquipWeapon = onEquipWeapon,
                                onSelectPassive = onSelectPassive,
                                onSelectChallengeWeaponPerks = onSelectChallengeWeaponPerks,
                            )
                        }
                        GridDungeonHubTab.GRID_SHOP -> {
                            GridShopPanel(
                                data = data,
                                dungeonId = dungeon.id.id,
                                isCombatLocked = isCombatLocked,
                                onOpenChest = onOpenChest,
                                onOpenDungeonSupplyChest = onOpenDungeonSupplyChest,
                                onPurchaseOffer = onPurchaseOffer,
                                weekKey = currentWeekKey,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_close_dungeon_hub_modal"),
            ) {
                Text("CLOSE", color = ObsidianVoid, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = CommandDeck,
        modifier = Modifier.padding(10.dp),
    )
}

@Composable
fun GridDungeonChallengeModifiersDialog(
    dungeonId: String,
    selectedModifierIds: List<String>,
    completedThisWeekIds: Set<String>,
    onToggleModifier: (modifierId: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val modifiers = remember(dungeonId) {
        GridDungeonChallengeCatalog.modifiersForDungeon(dungeonId)
    }
    val validSelected = remember(selectedModifierIds, modifiers) {
        val allowed = modifiers.map { it.id }.toSet()
        selectedModifierIds.distinct().filter { it in allowed }.take(GridDungeonChallengeCatalog.MAX_SELECTED_MODIFIERS)
    }
    val modBonusPct = remember(validSelected) {
        ((GridDungeonChallengeCatalog.computeModifierRewardMultiplier(validSelected) - 1f) * 100f).toInt()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(imageVector = Icons.Filled.Tune, contentDescription = null, tint = RangerCrimson)
                Column {
                    Text(
                        text = "CHALLENGE MODIFIERS (${validSelected.size}/${GridDungeonChallengeCatalog.MAX_SELECTED_MODIFIERS})",
                        color = RangerCrimson,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                    )
                    Text(
                        text = "+25% Challenge Pool${if (modBonusPct > 0) " • +$modBonusPct% Active Mods" else ""}",
                        color = MorphinGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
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
                    text = "Select up to 3 active modifiers. Complete 3 distinct modifiers on King Mondo this week for Modifier Mastery.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    fontSize = 11.sp,
                )
                modifiers.forEach { mod ->
                    val isSelected = mod.id in validSelected
                    val canToggle = isSelected || validSelected.size < GridDungeonChallengeCatalog.MAX_SELECTED_MODIFIERS
                    val completedForMastery = mod.id in completedThisWeekIds
                    Surface(
                        onClick = { if (canToggle) onToggleModifier(mod.id) },
                        color = if (isSelected) mod.accentColor.copy(alpha = 0.20f) else SteelSurface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) mod.accentColor else BorderSteel,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("mmb_challenge_mod_${mod.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = mod.name,
                                    color = if (isSelected) mod.accentColor else TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (completedForMastery) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Completed this week for Mastery",
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = ObsidianVoid,
                                        border = BorderStroke(1.dp, mod.accentColor.copy(alpha = 0.8f)),
                                    ) {
                                        Text(
                                            text = "+${(mod.rewardBonusFraction * 100).toInt()}%",
                                            color = mod.accentColor,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = mod.description,
                                color = TextSecondary,
                                fontSize = 10.5.sp,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_close_challenge_modifiers_modal"),
            ) {
                Text("CONFIRM", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = CommandDeck,
    )
}

@Composable
fun GridDungeonWeeklyProgressDialog(
    dungeon: GridDungeonDef,
    profile: PlayerProfile,
    zords: List<OwnedZord>,
    hasClearedMondoThisWeek: Boolean,
    currentWeekKey: String,
    actionLabel: String = "CLOSE",
    onAction: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Filled.MilitaryTech, contentDescription = null, tint = MorphinGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "WEEKLY PROGRESS — W$currentWeekKey",
                    color = MorphinGold,
                    fontWeight = FontWeight.Bold,
                )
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
                WeeklyProgressPanel(
                    dungeon = dungeon,
                    profile = profile,
                    zords = zords,
                    hasClearedMondoThisWeek = hasClearedMondoThisWeek,
                    currentWeekKey = currentWeekKey,
                    actionLabel = actionLabel,
                    onActionClick = onAction,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_close_weekly_progress_modal"),
            ) {
                Text("CLOSE", color = ObsidianVoid, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = CommandDeck,
        modifier = Modifier.padding(12.dp),
    )
}

@Composable
fun GridDungeonWeaponsItemsDialog(
    profile: PlayerProfile,
    rangers: List<OwnedRanger>,
    temporaryRunItemIds: List<String>,
    onEquipWeapon: (rangerId: String, weaponId: String) -> Unit,
    onSelectPassive: (rangerId: String, weaponId: String, passiveId: String) -> Unit,
    onSelectChallengeWeaponPerks: (weaponId: String, perkIds: List<String>) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Filled.Shield, contentDescription = null, tint = CyberCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text("WEAPONS & ITEMS", color = CyberCyan, fontWeight = FontWeight.Bold)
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
                DungeonInventoryPanel(
                    profile = profile,
                    rangers = rangers,
                    temporaryRunItemIds = temporaryRunItemIds,
                    onEquipWeapon = onEquipWeapon,
                    onSelectPassive = onSelectPassive,
                    onSelectChallengeWeaponPerks = onSelectChallengeWeaponPerks,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_close_weapons_items_modal"),
            ) {
                Text("CLOSE", color = ObsidianVoid, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = CommandDeck,
        modifier = Modifier.padding(12.dp),
    )
}

@Composable
fun GridDungeonShopDialog(
    data: GameDashboardData,
    currentWeekKey: String,
    dungeonId: String = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID,
    isCombatLocked: Boolean = false,
    onOpenChest: (onComplete: (GridDungeonRewardBundle?) -> Unit) -> Unit,
    onOpenDungeonSupplyChest: (
        dungeonId: String,
        chestId: String,
        onComplete: (DungeonSupplyChestOpenResult?) -> Unit,
    ) -> Unit = { _, _, cb -> cb(null) },
    onPurchaseOffer: (GridDungeonShopOfferDef) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Filled.ShoppingBag, contentDescription = null, tint = MorphinGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("GRID SHOP & MACHINE CRATES", color = MorphinGold, fontWeight = FontWeight.Bold)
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
                GridShopPanel(
                    data = data,
                    dungeonId = dungeonId,
                    isCombatLocked = isCombatLocked,
                    onOpenChest = onOpenChest,
                    onOpenDungeonSupplyChest = onOpenDungeonSupplyChest,
                    onPurchaseOffer = onPurchaseOffer,
                    weekKey = currentWeekKey,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_close_grid_shop_modal"),
            ) {
                Text("CLOSE", color = ObsidianVoid, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = CommandDeck,
        modifier = Modifier.padding(12.dp),
    )
}

@Composable
fun GridDungeonLockedPreviewDialog(
    target: GridDungeonDef,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(imageVector = Icons.Filled.Lock, contentDescription = null, tint = target.portalPrimaryColor)
                Text(
                    text = "${target.name.uppercase()} — COMING SOON",
                    color = target.portalPrimaryColor,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${target.timeline} • ${target.faction}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MorphinGold,
                )
                Text(text = target.loreSummary, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Text(text = "Planned Mechanics:", fontWeight = FontWeight.Bold, color = CyberCyan)
                target.supportedMechanics.forEach { mech ->
                    Text(text = "• $mech", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = target.portalPrimaryColor),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("UNDERSTOOD", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = CommandDeck,
    )
}

@Composable
fun WeeklyProgressPanel(
    dungeon: GridDungeonDef,
    profile: PlayerProfile,
    zords: List<OwnedZord>,
    hasClearedMondoThisWeek: Boolean,
    currentWeekKey: String,
    actionLabel: String = "ENTER DUNGEON",
    onActionClick: (() -> Unit)? = null,
    savedCheckpointLabel: String? = null,
    onResetCheckpoint: (() -> Unit)? = null,
    onClaimTriumph: (triumphId: String) -> Unit = {},
    onClaimSecretHunter: (choice: SecretHunterRewardChoice) -> Unit = {},
    onClaimModifierMastery: () -> Unit = {},
) {
    val solvedCount = remember(profile, currentWeekKey) {
        GridDungeonProgressionEngine.effectiveSolvedPuzzles(profile, currentWeekKey).size
    }
    val discoveredPuzzlesCount = remember(profile.gridDungeonDiscoveredPuzzles) {
        profile.gridDungeonDiscoveredPuzzles.distinct().size
    }
    val secretHunter = remember(profile, currentWeekKey) {
        GridDungeonProgressionEngine.secretHunterProgress(profile, currentWeekKey)
    }
    val modifierMastery = remember(profile, currentWeekKey) {
        GridDungeonProgressionEngine.challengeModifierMasteryState(profile, currentWeekKey)
    }
    val triumphStatuses = remember(profile, currentWeekKey) {
        MachineMoonBaseTriumphCatalog.triumphs.associate { def ->
            def.id to GridDungeonProgressionEngine.triumphStatus(profile, def.id, currentWeekKey)
        }
    }
    val zordById = remember(zords) { zords.associateBy { it.zordId } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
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
                    text = "Cycle: $currentWeekKey • Explored: ${profile.gridDungeonExploredRooms.size} • Weekly Puzzles: $solvedCount/5 (Archive: $discoveredPuzzlesCount/5) • Secrets: ${secretHunter.discoveredCount}/${secretHunter.totalSecrets}",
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
                if (!savedCheckpointLabel.isNullOrBlank() && onResetCheckpoint != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Checkpoint: $savedCheckpointLabel",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                            modifier = Modifier.weight(1f),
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
                if (onActionClick != null && dungeon.isPlayable) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onActionClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(actionLabel, color = ObsidianVoid, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // Phase 8: Mechanic-Specific Weekly Triumphs
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mmb_triumphs_card"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "WEEKLY MECHANIC TRIUMPHS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                )
                MachineMoonBaseTriumphCatalog.triumphs.forEach { triumph ->
                    val status = triumphStatuses[triumph.id] ?: MachineMoonBaseTriumphStatus.UNDISCOVERED
                    val statusColor = when (status) {
                        MachineMoonBaseTriumphStatus.UNDISCOVERED -> TextSecondary
                        MachineMoonBaseTriumphStatus.COMPLETED -> MorphinGold
                        MachineMoonBaseTriumphStatus.CLAIMED -> SuccessGreen
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ObsidianVoid.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("triumph_row_${triumph.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = triumph.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "${triumph.roomId} • +${triumph.rewardCredits} Grid Credits • ${status.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    fontSize = 9.5.sp,
                                )
                            }
                            if (status == MachineMoonBaseTriumphStatus.COMPLETED) {
                                Button(
                                    onClick = { onClaimTriumph(triumph.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_claim_triumph_${triumph.id}"),
                                ) {
                                    Text("CLAIM +${triumph.rewardCredits}", color = ObsidianVoid, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = statusColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, statusColor),
                                ) {
                                    Text(
                                        text = status.label.uppercase(),
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = statusColor,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Phase 8: Secret Hunter (13/13) Weekly Choice Milestone
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mmb_secret_hunter_card"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "SECRET HUNTER (${secretHunter.discoveredCount}/${secretHunter.totalSecrets})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberCyan,
                    )
                    val shColor = when (secretHunter.status) {
                        MachineMoonBaseTriumphStatus.UNDISCOVERED -> TextSecondary
                        MachineMoonBaseTriumphStatus.COMPLETED -> MorphinGold
                        MachineMoonBaseTriumphStatus.CLAIMED -> SuccessGreen
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = shColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, shColor),
                    ) {
                        Text(
                            text = secretHunter.status.label.uppercase(),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = shColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                val mmbSupplyKeys = DungeonSupplyChestEngine.keyBalanceForDungeon(
                    profile = profile,
                    dungeonId = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID,
                )
                Text(
                    text = "Discover all 13 concealed Machine Moon Base rooms (permanent across cycles). Claim +1 Machine Moon Base Supply Chest Key OR +60 Grid Credits once per week. Held Machine Moon Base Keys: $mmbSupplyKeys (only opens Machine Moon Base Supply Chest; separate from global Supply Vault Keys).",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontSize = 10.sp,
                )
                if (secretHunter.isClaimable) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { onClaimSecretHunter(SecretHunterRewardChoice.SUPPLY_CHEST_KEY) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_claim_secret_hunter_key"),
                        ) {
                            Text("+1 MMB CHEST KEY", color = ObsidianVoid, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                        }
                        Button(
                            onClick = { onClaimSecretHunter(SecretHunterRewardChoice.GRID_CREDITS_60) },
                            colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_claim_secret_hunter_credits"),
                        ) {
                            Text("+60 CREDITS", color = ObsidianVoid, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Phase 8: Challenge Modifier Mastery (3-of-6)
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.dp, RangerCrimson.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mmb_modifier_mastery_card"),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "CHALLENGE MODIFIER MASTERY (${modifierMastery.completedCount}/${modifierMastery.requiredDistinctCount})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = RangerCrimson,
                        modifier = Modifier.weight(1f),
                    )
                    val mmColor = when (modifierMastery.status) {
                        MachineMoonBaseTriumphStatus.UNDISCOVERED -> TextSecondary
                        MachineMoonBaseTriumphStatus.COMPLETED -> MorphinGold
                        MachineMoonBaseTriumphStatus.CLAIMED -> SuccessGreen
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = mmColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, mmColor),
                    ) {
                        Text(
                            text = modifierMastery.status.label.uppercase(),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = mmColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = "Defeat Final Boss King Mondo in Challenge Mode with ${modifierMastery.requiredDistinctCount} distinct modifiers out of ${modifierMastery.totalModifiersAvailable} this week (+${modifierMastery.rewardCredits} Credits & Sovereign Mastery Cosmetics).",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontSize = 10.sp,
                )
                val allMods = remember { GridDungeonChallengeCatalog.modifiersForDungeon(GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID) }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    items(allMods, key = { it.id }) { mod ->
                        val done = mod.id in modifierMastery.completedModifierIds
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = if (done) SuccessGreen.copy(alpha = 0.18f) else ObsidianVoid,
                            border = BorderStroke(1.dp, if (done) SuccessGreen else BorderSteel),
                        ) {
                            Text(
                                text = if (done) "✓ ${mod.shortTag}" else mod.shortTag,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (done) SuccessGreen else TextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
                if (modifierMastery.isClaimable) {
                    Button(
                        onClick = onClaimModifierMastery,
                        colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_claim_modifier_mastery"),
                    ) {
                        Text(
                            text = "CLAIM MASTERY (+${modifierMastery.rewardCredits} CREDITS)",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }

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
                    Triple("Pyramidas Carrier Zord (40 Gems)", "King Mondo (Challenge Mode Only)", com.example.model.CarrierZordCatalog.PYRAMIDAS_ID),
                )
                crystals.forEach { (name, source, zid) ->
                    val ownedZord = zordById[zid]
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

@Composable
fun DungeonInventoryPanel(
    profile: PlayerProfile,
    rangers: List<OwnedRanger>,
    temporaryRunItemIds: List<String>,
    onEquipWeapon: (rangerId: String, weaponId: String) -> Unit,
    onSelectPassive: (rangerId: String, weaponId: String, passiveId: String) -> Unit,
    onSelectChallengeWeaponPerks: (weaponId: String, perkIds: List<String>) -> Unit = { _, _ -> },
) {
    val allCatalogItems = remember { DungeonBoundItemCatalog.allItems }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "DUNGEON-BOUND TOOLS & CREDENTIALS",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MorphinGold,
                )
                val mmbSupplyKeys = DungeonSupplyChestEngine.keyBalanceForDungeon(
                    profile = profile,
                    dungeonId = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_KEY_NAME,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                        )
                        Text(
                            text = "Opens only the Machine Moon Base Supply Chest (separate from global Supply Vault Keys).",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 10.sp,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (mmbSupplyKeys > 0L) CyberCyan.copy(alpha = 0.2f) else ObsidianVoid,
                        border = BorderStroke(1.dp, if (mmbSupplyKeys > 0L) CyberCyan else BorderSteel),
                    ) {
                        Text(
                            text = "x$mmbSupplyKeys",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (mmbSupplyKeys > 0L) CyberCyan else TextSecondary,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                .testTag("inventory_mmb_supply_key_count"),
                        )
                    }
                }
                val permanentItems = com.example.model.GridDungeonProgressionEngine.effectivePermanentItems(profile)
                val normalizedWeeklyItems = profile.gridDungeonWeeklyItems
                    .map { com.example.model.GridDungeonProgressionEngine.normalizeLegacyItemId(it) }
                    .toSet()
                val activeItems = (temporaryRunItemIds + permanentItems + normalizedWeeklyItems)
                    .map { com.example.model.GridDungeonProgressionEngine.normalizeLegacyItemId(it) }
                    .distinct()
                if (activeItems.isEmpty()) {
                    Text(
                        text = "No active dungeon sector tools carried yet. Solve floor puzzles and explore secret rooms to collect infiltration tools.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                } else {
                    activeItems.forEach { itemId ->
                        val itemDef: DungeonBoundItemDef? = DungeonBoundItemCatalog.byId(itemId) ?: allCatalogItems.find { it.id == itemId }
                        val isPermanent = itemId in permanentItems ||
                            itemDef?.type == com.example.model.DungeonBoundItemType.PERMANENT
                        val isWeekly = !isPermanent && (
                            itemId in normalizedWeeklyItems ||
                                itemDef?.type == com.example.model.DungeonBoundItemType.WEEKLY
                            )
                        val badgeLabel = when {
                            isPermanent -> "PERMANENT"
                            isWeekly -> "WEEKLY"
                            else -> "RUN TOOL"
                        }
                        val badgeColor = when {
                            isPermanent -> SuccessGreen
                            isWeekly -> CyberCyan
                            else -> MorphinGold
                        }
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
                                color = badgeColor.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, badgeColor),
                            ) {
                                Text(
                                    text = badgeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.dp, CyberCyan),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "MACHINE MOON BASE WEAPON ARSENAL",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Equip Machine Empire alternate weapons and Lunar Forge Challenge Mode weapons obtainable in Grid Dungeons onto eligible Rangers and configure their passives.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        PrefixWeaponPolicyRegistry.gridDungeonWeapons().forEach { weapon ->
            val challengeDef = remember(weapon.id) { GridDungeonChallengeCatalog.challengeWeaponById(weapon.id) }
            val specOpsDef = remember(weapon.id) { SpecialOpsWeaponCatalog.byId(weapon.id) }
            val isOwned = profile.unlockedMachineWeaponIds.contains(weapon.id)
            val ownedRanger = rangers.find { it.rangerId == weapon.rangerId && it.unlocked }
            val isEquipped = profile.equippedMachineWeapons[weapon.rangerId] == weapon.id ||
                ownedRanger?.equippedAlternateWeaponId == weapon.id
            val selectedPassiveId = profile.selectedMachineWeaponPassives[weapon.id]
                ?: ownedRanger?.selectedMachinePassiveId?.takeIf { it.isNotBlank() }
                ?: weapon.passiveOption1.id
            val activeChallengePerks = remember(profile.selectedChallengeWeaponPerks, weapon.id, challengeDef) {
                if (challengeDef != null) {
                    val saved = profile.selectedChallengeWeaponPerks[weapon.id].orEmpty()
                    if (saved.isNotEmpty()) saved else challengeDef.selectablePerks.take(3).map { it.id }
                } else emptyList()
            }
            val cardAccent = challengeDef?.auraPrimaryColor ?: specOpsDef?.accentColor ?: weapon.primaryColor

            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(
                    width = if (challengeDef != null || specOpsDef?.isSoloArenaExclusive == true) 1.6.dp else 1.dp,
                    color = when {
                        isEquipped -> SuccessGreen
                        challengeDef != null -> challengeDef.auraPrimaryColor
                        specOpsDef?.isSoloArenaExclusive == true -> MorphinGold
                        isOwned -> MorphinGold
                        else -> BorderSteel
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("arsenal_weapon_card_${weapon.id}"),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (challengeDef != null || specOpsDef != null) {
                            Hd2dSignatureWeaponSprite(
                                rangerId = weapon.rangerId,
                                size = 50.dp,
                                showArcadeFrame = true,
                                accentOverride = cardAccent,
                                alternateWeaponId = weapon.id,
                            )
                        } else {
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
                        }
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
                                color = cardAccent,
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
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isEquipped -> SuccessGreen
                                    isOwned -> MorphinGold
                                    else -> BorderSteel
                                },
                            ),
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

                    if (challengeDef != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = challengeDef.auraPrimaryColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, challengeDef.auraPrimaryColor),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "MACHINE MOON BASE PASSIVE (ALWAYS ON IN MMB ONLY): ${challengeDef.machineMoonBasePassive.name}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = challengeDef.auraPrimaryColor,
                                )
                                Text(
                                    text = challengeDef.machineMoonBasePassive.description,
                                    fontSize = 9.5.sp,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }

                    if (specOpsDef != null) {
                        val badgeText = if (specOpsDef.isSoloArenaExclusive) {
                            "SOLO SPEC OPS ARENA EXCLUSIVE • RARE BLACK-OPS SABER • NO MMB PASSIVE"
                        } else {
                            "SPECIAL OPS BLACK-OPS EDITION • MASTER MISSION / ENDLESS ARENA DROP • NO MMB PASSIVE"
                        }
                        Text(
                            text = badgeText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (specOpsDef.isSoloArenaExclusive) MorphinGold else CyberCyan,
                        )
                    }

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
                                .heightIn(min = 48.dp)
                                .testTag("btn_equip_${weapon.id}"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = when {
                                    isEquipped -> "EQUIPPED ON RANGER"
                                    challengeDef != null -> "EQUIP CHALLENGE WEAPON"
                                    specOpsDef != null -> "EQUIP BLACK-OPS WEAPON"
                                    else -> "EQUIP MACHINE WEAPON"
                                },
                                color = if (isEquipped) SuccessGreen else ObsidianVoid,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            )
                        }

                        if (challengeDef != null) {
                            Text(
                                text = "SELECTABLE CHALLENGE PERKS (${activeChallengePerks.size}/3 ACTIVE):",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = challengeDef.auraPrimaryColor,
                            )
                            challengeDef.selectablePerks.forEach { perk ->
                                val active = perk.id in activeChallengePerks
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (active) challengeDef.auraPrimaryColor.copy(alpha = 0.16f) else ObsidianVoid,
                                    border = BorderStroke(1.dp, if (active) challengeDef.auraPrimaryColor else BorderSteel),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val updated = if (active) {
                                                (activeChallengePerks - perk.id).ifEmpty { listOf(perk.id) }
                                            } else if (activeChallengePerks.size < 3) {
                                                activeChallengePerks + perk.id
                                            } else {
                                                activeChallengePerks.drop(1) + perk.id
                                            }
                                            onSelectChallengeWeaponPerks(weapon.id, updated)
                                        }
                                        .testTag("btn_challenge_perk_${perk.id}"),
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "SLOT ${perk.slotIndex}: ${perk.name}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (active) challengeDef.auraPrimaryColor else TextPrimary,
                                            )
                                            Text(
                                                text = if (active) "ACTIVE" else "TAP TO EQUIP",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (active) SuccessGreen else TextSecondary,
                                            )
                                        }
                                        Text(
                                            text = perk.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                            }
                        } else if (specOpsDef == null) {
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
}

@Composable
fun GridShopPanel(
    data: GameDashboardData,
    onOpenChest: (onComplete: (GridDungeonRewardBundle?) -> Unit) -> Unit,
    onPurchaseOffer: (GridDungeonShopOfferDef) -> Unit,
    weekKey: String,
    dungeonId: String = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID,
    onOpenDungeonSupplyChest: (
        dungeonId: String,
        chestId: String,
        onComplete: (DungeonSupplyChestOpenResult?) -> Unit,
    ) -> Unit = { _, _, cb -> cb(null) },
    isCombatLocked: Boolean = false,
) {
    var chestOutcomeDialog by remember { mutableStateOf<GridDungeonRewardBundle?>(null) }
    var specialChestOutcomeDialog by remember { mutableStateOf<DungeonSupplyChestOpenResult?>(null) }
    var selectedCategory by remember { mutableStateOf<GridDungeonShopCategory?>(null) }
    var pendingOffer by remember { mutableStateOf<GridDungeonShopOfferDef?>(null) }

    val specialChest = remember(dungeonId) { DungeonSupplyChestCatalog.chestForDungeon(dungeonId) }
    val filteredOffers = remember(selectedCategory, weekKey) {
        if (selectedCategory == null) GridDungeonShopCatalog.allOffersForWeek(weekKey)
        else GridDungeonShopCatalog.allOffersForWeek(weekKey).filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (specialChest != null) {
            val heldDungeonKeys = DungeonSupplyChestEngine.keyBalanceForDungeon(
                profile = data.profile,
                dungeonId = specialChest.owningDungeonId,
            )
            val specialChestsOpened = DungeonSupplyChestEngine.chestsOpenedForDungeon(
                profile = data.profile,
                dungeonId = specialChest.owningDungeonId,
            )
            val hasMatchingKey = heldDungeonKeys >= specialChest.keyCost
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = CommandDeck),
                border = BorderStroke(
                    width = 1.5.dp,
                    color = when {
                        isCombatLocked -> RangerCrimson
                        hasMatchingKey -> CyberCyan
                        else -> BorderSteel
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dungeon_special_supply_chest_card"),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isCombatLocked) {
                        Text(
                            text = "COMBAT ACTIVE: Supply Chest opening is locked until the current encounter ends.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = RangerCrimson,
                            modifier = Modifier.testTag("special_chest_combat_locked_notice"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (hasMatchingKey) Icons.Filled.MilitaryTech else Icons.Filled.Lock,
                                    contentDescription = specialChest.chestTitle,
                                    tint = if (hasMatchingKey) CyberCyan else TextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = specialChest.chestTitle.uppercase(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CyberCyan,
                                )
                            }
                            Text(
                                text = "${specialChest.keyDisplayName}s: $heldDungeonKeys • Opened: $specialChestsOpened",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (hasMatchingKey) SuccessGreen else MorphinGold,
                                modifier = Modifier.testTag("dungeon_supply_chest_key_balance"),
                            )
                            Text(
                                text = "Requires ${specialChest.keyCost} ${specialChest.keyDisplayName}. Separate from global Supply Vault Keys and the 120-Credit Crate.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                fontSize = 10.sp,
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                if (!isCombatLocked && hasMatchingKey) {
                                    onOpenDungeonSupplyChest(
                                        specialChest.owningDungeonId,
                                        specialChest.chestId,
                                    ) { outcome ->
                                        specialChestOutcomeDialog = outcome
                                    }
                                }
                            },
                            enabled = !isCombatLocked && hasMatchingKey,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_open_dungeon_supply_chest"),
                        ) {
                            Text(
                                text = when {
                                    isCombatLocked -> "LOCKED"
                                    hasMatchingKey -> "OPEN KEY"
                                    else -> "NEED KEY"
                                },
                                color = ObsidianVoid,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = CommandDeck),
            border = BorderStroke(1.dp, if (isCombatLocked) RangerCrimson else MorphinGold),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("machine_dungeon_credit_crate_card"),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isCombatLocked) {
                    Text(
                        text = "COMBAT ACTIVE: Dungeon crate opening is locked until the current encounter ends.",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = RangerCrimson,
                        modifier = Modifier.testTag("crate_combat_locked_notice"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.ShoppingBag, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "MACHINE DUNGEON CRATE", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = MorphinGold)
                        }
                        Text(text = "Cost: ${GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST} Credits • Opened: ${data.profile.gridDungeonChestsOpened}", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                    }

                    Button(
                        onClick = {
                            if (!isCombatLocked) {
                                onOpenChest { outcome ->
                                    chestOutcomeDialog = outcome
                                }
                            }
                        },
                        enabled = !isCombatLocked && data.profile.gridDungeonCredits >= GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST,
                        colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_open_dungeon_chest"),
                    ) {
                        Text(
                            text = if (isCombatLocked) "LOCKED" else "OPEN CRATE",
                            color = ObsidianVoid,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            item {
                ShopFilterChip(
                    label = "ALL OFFERS",
                    isSelected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                )
            }
            items(GridDungeonShopCategory.entries.toTypedArray()) { cat ->
                ShopFilterChip(
                    label = cat.name.replace('_', ' '),
                    isSelected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                )
            }
        }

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
                        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_buy_offer_${offer.id}"),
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
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("PURCHASE", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingOffer = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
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
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("CLAIM ALL", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
        )
    }

    if (specialChestOutcomeDialog != null) {
        val result = specialChestOutcomeDialog!!
        val bundle = result.rewards
        AlertDialog(
            onDismissRequest = { specialChestOutcomeDialog = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Filled.MilitaryTech, contentDescription = null, tint = CyberCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${result.chestDef.chestTitle.uppercase()} OPENED",
                        color = CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.testTag("dungeon_supply_chest_outcome_dialog"),
                ) {
                    Text(text = "+${bundle.gridDungeonCreditsEarned} Grid Dungeon Credits", color = MorphinGold, fontWeight = FontWeight.Bold)
                    Text(text = "+${bundle.powerCoinsEarned} Power Coins", color = CyberCyan)
                    if (result.morphinCrystalsEarned > 0) {
                        Text(text = "+${result.morphinCrystalsEarned} Morphin Crystals", color = SuccessGreen, fontWeight = FontWeight.Bold)
                    }
                    if (bundle.droppedMachineWeaponId != null) {
                        Text(
                            text = "WEAPON DROPPED: ${bundle.droppedMachineWeaponId.replace('_', ' ').uppercase()}!",
                            color = SuccessGreen,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    bundle.zordCrystalsEarned.forEach { (zid, amt) ->
                        Text(text = "+$amt $zid Shards", color = TextPrimary)
                    }
                    Text(
                        text = "Remaining ${result.chestDef.keyDisplayName}s: ${result.remainingKeysForDungeon}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { specialChestOutcomeDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_dismiss_dungeon_supply_chest_outcome"),
                ) {
                    Text("CLAIM ALL", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
        )
    }
}

@Composable
private fun ShopFilterChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MorphinGold else ObsidianVoid,
        border = BorderStroke(1.dp, if (isSelected) MorphinGold else BorderSteel),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable { onClick() },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) ObsidianVoid else TextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
        )
    }
}

@Composable
fun InteractivePuzzleDialog(
    puzzle: GridPuzzleDef,
    isSolvedThisWeek: Boolean = false,
    isHistoricallyDiscovered: Boolean = false,
    isChallengeMode: Boolean = false,
    onDismiss: () -> Unit,
    onEvalResult: (com.example.model.GridDungeonPuzzleEngine.PuzzleEvaluationResult) -> Unit = {},
    onSolved: () -> Unit = {},
) {
    GridDungeonInteractivePuzzleDialog(
        puzzle = puzzle,
        isSolvedThisWeek = isSolvedThisWeek,
        isHistoricallyDiscovered = isHistoricallyDiscovered,
        isChallengeMode = isChallengeMode,
        onDismiss = onDismiss,
        onSolved = { evalResult ->
            onEvalResult(evalResult)
            onSolved()
        },
    )
}
