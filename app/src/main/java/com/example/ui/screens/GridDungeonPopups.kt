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
import com.example.model.DungeonBoundItemCatalog
import com.example.model.PrefixWeaponPolicyRegistry
import com.example.model.DungeonBoundItemDef
import com.example.model.GridDungeonCatalog
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.GridDungeonDef
import com.example.model.GridDungeonRewardBundle
import com.example.model.GridDungeonShopCatalog
import com.example.model.GridDungeonShopCategory
import com.example.model.GridDungeonShopOfferDef
import com.example.model.GridPuzzleDef
import com.example.model.GridPuzzleType
import com.example.model.MachineWeaponCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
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
    onOpenChest: (onComplete: (GridDungeonRewardBundle?) -> Unit) -> Unit,
    onPurchaseOffer: (GridDungeonShopOfferDef) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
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
                GridShopPanel(
                    data = data,
                    onOpenChest = onOpenChest,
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
) {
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
                    text = "Cycle: $currentWeekKey • Rooms Explored: ${profile.gridDungeonExploredRooms.size} • Puzzles: ${profile.gridDungeonSolvedPuzzles.size}",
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

@Composable
fun DungeonInventoryPanel(
    profile: PlayerProfile,
    rangers: List<OwnedRanger>,
    temporaryRunItemIds: List<String>,
    onEquipWeapon: (rangerId: String, weaponId: String) -> Unit,
    onSelectPassive: (rangerId: String, weaponId: String, passiveId: String) -> Unit,
    onSelectChallengeWeaponPerks: (weaponId: String, perkIds: List<String>) -> Unit = { _, _ -> },
) {
    val allCatalogItems = remember {
        listOf(
            DungeonBoundItemCatalog.FOUNDRY_VALVE_WRENCH,
            DungeonBoundItemCatalog.CIRCUIT_RELAY_FUSE,
            DungeonBoundItemCatalog.TURRET_DECRYPTION_CHIP,
            DungeonBoundItemCatalog.ARENA_OVERLOAD_CELL,
            DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD,
            DungeonBoundItemCatalog.MONDO_VAULT_DECREE,
        )
    }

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
                            "SOLO SPEC OPS ARENA EXCLUSIVE • AUTO-TRANSFORMS WHITE TIGER MEGAZORD INTO BLACK TIGER MEGAZORD • NO MMB PASSIVE"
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
) {
    var chestOutcomeDialog by remember { mutableStateOf<GridDungeonRewardBundle?>(null) }
    var selectedCategory by remember { mutableStateOf<GridDungeonShopCategory?>(null) }
    var pendingOffer by remember { mutableStateOf<GridDungeonShopOfferDef?>(null) }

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
                            onOpenChest { outcome ->
                                chestOutcomeDialog = outcome
                            }
                        },
                        enabled = data.profile.gridDungeonCredits >= GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST,
                        colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_open_dungeon_chest"),
                    ) {
                        Text("OPEN CRATE", color = ObsidianVoid, fontWeight = FontWeight.ExtraBold)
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
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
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
                            .heightIn(min = 48.dp)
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
                            modifier = Modifier.padding(12.dp),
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
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_execute_puzzle_override"),
            ) {
                Text("EXECUTE OVERRIDE", color = ObsidianVoid, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("CANCEL", color = TextSecondary)
            }
        },
        containerColor = CommandDeck,
    )
}
