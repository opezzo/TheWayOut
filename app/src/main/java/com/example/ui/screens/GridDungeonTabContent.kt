package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GridDungeonBossDef
import com.example.model.GridDungeonCatalog
import com.example.model.GridDungeonShopCatalog
import com.example.model.GridDungeonShopOfferDef
import com.example.model.GridDungeonShopRewardType
import com.example.model.MachineWeaponCatalog
import com.example.model.MissionDef
import com.example.model.PlayerProfile
import com.example.model.ZordMaterialId
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.hd2d.Hd2dSignatureWeaponSprite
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

@Composable
fun GridDungeonTabContent(
    data: GameDashboardData,
    onLaunchGridMission: (MissionDef) -> Unit,
    onOpenDungeonChest: () -> Unit,
    onPurchaseShopOffer: (GridDungeonShopOfferDef) -> Unit,
) {
    val weekKey = remember { GridDungeonShopCatalog.currentIsoWeekKey() }
    val shopOffers = remember(weekKey) { GridDungeonShopCatalog.allOffersForWeek(weekKey) }
    var selectedTab by remember { mutableStateOf(0) } // 0=Bosses & Chest, 1=Grid Shop
    var selectedShopCategory by remember { mutableStateOf<com.example.model.GridDungeonShopCategory?>(null) }
    val filteredOffers = remember(shopOffers, selectedShopCategory) {
        if (selectedShopCategory == null) shopOffers else shopOffers.filter { it.category == selectedShopCategory }
    }
    var pendingPurchaseOffer by remember { mutableStateOf<GridDungeonShopOfferDef?>(null) }

    val ownedMachineWeaponIds = data.profile.unlockedMachineWeaponIds.toSet()
    val isSuperZeoMegaUnlocked = remember(data.zords) {
        GridDungeonCatalog.isSuperZeoMegazordLevel100CombinationUnlocked(data.zords)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("grid_dungeon_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header & Grid Dungeon Credits Balance
        item(key = "grid_dungeon_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.5.dp, MorphinGold.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MACHINE MOON BASE • GRID DUNGEON",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                            )
                            Text(
                                text = "Machine Empire Bastion • Super Zeo Crystals & 6 Machine Alternate Weapons",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, MorphinGold),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Diamond,
                                    contentDescription = null,
                                    tint = MorphinGold,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${data.profile.gridDungeonCredits} CREDITS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    // Super Zeo Megazord Level 100 Combination Status Banner
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, if (isSuperZeoMegaUnlocked) SuccessGreen else CyberCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (isSuperZeoMegaUnlocked) Icons.Default.CheckCircle else Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (isSuperZeoMegaUnlocked) SuccessGreen else CyberCyan,
                                modifier = Modifier.size(24.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isSuperZeoMegaUnlocked) "SUPER ZEO MEGAZORD COMBINED FORM UNLOCKED!" else "SUPER ZEO ZORDS I–V (LEVEL 100 GOAL)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSuperZeoMegaUnlocked) SuccessGreen else CyberCyan,
                                )
                                Text(
                                    text = if (isSuperZeoMegaUnlocked) {
                                        "All 5 individual Super Zeo Zords have reached Level 100! Combined Super Zeo Megazord active."
                                    } else {
                                        "Reach Level 100 across Super Zeo Zords I–V (defeat King Mondo for exclusive Megazord crystals)."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }

                    // Section Tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { selectedTab = 0 },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedTab == 0) MorphinGold else CommandDeck,
                                contentColor = if (selectedTab == 0) ObsidianVoid else TextPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("grid_tab_bosses"),
                        ) {
                            Text("MOON BASE BOSSES", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Button(
                            onClick = { selectedTab = 1 },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedTab == 1) MorphinGold else CommandDeck,
                                contentColor = if (selectedTab == 1) ObsidianVoid else TextPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("grid_tab_shop"),
                        ) {
                            Text("GRID SHOP", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }

        if (selectedTab == 0) {
            // Dungeon Chest Banner
            item(key = "dungeon_chest_card") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.5.dp, CyberCyan),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, CyberCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(52.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingBag,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "MACHINE MOON BASE DUNGEON CHEST",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                            )
                            Text(
                                text = "Cost: ${GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST} Credits • Yields Super Zeo Zords I–V crystals, high-end materials & 35% chance for a Machine Alternate Weapon!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Button(
                            onClick = onOpenDungeonChest,
                            enabled = data.profile.gridDungeonCredits >= GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_grid_dungeon_chest_button"),
                        ) {
                            Text("OPEN", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Boss List (Klank & Orbus .. King Mondo)
            items(GridDungeonCatalog.bosses, key = { it.id }) { boss ->
                GridBossCard(
                    boss = boss,
                    profile = data.profile,
                    onLaunch = { onLaunchGridMission(GridDungeonCatalog.buildMissionForBoss(boss)) },
                )
            }
        } else {
            // Grid Shop Category Filter Chips
            item(key = "grid_shop_categories") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedButton(
                        onClick = { selectedShopCategory = null },
                        border = BorderStroke(1.dp, if (selectedShopCategory == null) MorphinGold else BorderSteel),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("shop_cat_all"),
                    ) {
                        Text(
                            text = if (selectedShopCategory == null) "ALL OFFERS ✓" else "ALL OFFERS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedShopCategory == null) MorphinGold else TextPrimary,
                        )
                    }
                    com.example.model.GridDungeonShopCategory.entries.forEach { cat ->
                        val selected = selectedShopCategory == cat
                        OutlinedButton(
                            onClick = { selectedShopCategory = cat },
                            border = BorderStroke(1.dp, if (selected) MorphinGold else BorderSteel),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("shop_cat_${cat.name}"),
                        ) {
                            Text(
                                text = if (selected) "${cat.label.uppercase()} ✓" else cat.label.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MorphinGold else TextPrimary,
                            )
                        }
                    }
                }
            }

            items(filteredOffers, key = { it.id }) { offer ->
                GridShopOfferCard(
                    offer = offer,
                    profile = data.profile,
                    onPurchaseClick = { pendingPurchaseOffer = offer },
                )
            }
        }
    }

    // Purchase Confirmation Dialog
    if (pendingPurchaseOffer != null) {
        val offer = pendingPurchaseOffer!!
        val canAfford = data.profile.gridDungeonCredits >= offer.creditCost
        AlertDialog(
            onDismissRequest = { pendingPurchaseOffer = null },
            containerColor = SteelSurface,
            title = {
                Text(
                    text = "Confirm Grid Shop Purchase",
                    color = MorphinGold,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Acquire ${offer.title} for ${offer.creditCost} Grid Dungeon Credits?",
                        color = TextPrimary,
                    )
                    Text(
                        text = offer.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    if (!canAfford) {
                        Text(
                            text = "Insufficient Credits! Earn more by defeating Machine Moon Base dungeon bosses.",
                            color = RangerCrimson,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onPurchaseShopOffer(offer)
                        pendingPurchaseOffer = null
                    },
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                    modifier = Modifier.testTag("confirm_grid_purchase_button"),
                ) {
                    Text("PURCHASE", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingPurchaseOffer = null },
                    modifier = Modifier.testTag("cancel_grid_purchase_button"),
                ) {
                    Text("CANCEL", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun GridBossCard(
    boss: GridDungeonBossDef,
    profile: PlayerProfile,
    onLaunch: () -> Unit,
) {
    val clears = profile.gridDungeonBossClears[boss.id] ?: 0L
    val isMondo = boss.isFinalBoss
    val isWeeklyMondoClaimed = isMondo && profile.gridDungeonWeeklyMondoClearWeek == GridDungeonShopCatalog.currentIsoWeekKey()

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.4.dp, boss.accentColor.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("grid_boss_card_${boss.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, boss.accentColor),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "SEC ${boss.orderIndex}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = boss.accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Column {
                        Text(
                            text = boss.name.uppercase(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                        )
                        Text(
                            text = boss.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "CLEARS: $clears",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = boss.loreSummary,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            if (isMondo) {
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, if (isWeeklyMondoClaimed) BorderSteel else MorphinGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.MilitaryTech,
                            contentDescription = null,
                            tint = MorphinGold,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (isWeeklyMondoClaimed) {
                                "Weekly First Clear Bonus Claimed for ${GridDungeonShopCatalog.currentIsoWeekKey()}."
                            } else {
                                "WEEKLY FIRST CLEAR BONUS: Guaranteed Super Zeo Megazord shards + 3 individual Super Zeo Zord crystal bundles!"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isWeeklyMondoClaimed) TextSecondary else MorphinGold,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "RECOM. POWER: ${boss.recommendedPower}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "REWARD: +${boss.rewardGridDungeonCredits} Credits • ${boss.rewardCoins} Coins",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                    )
                }
                Button(
                    onClick = onLaunch,
                    colors = ButtonDefaults.buttonColors(containerColor = boss.accentColor, contentColor = ObsidianVoid),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("launch_grid_boss_${boss.id}"),
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("DEPLOY BATTLE", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GridShopOfferCard(
    offer: GridDungeonShopOfferDef,
    profile: PlayerProfile,
    onPurchaseClick: () -> Unit,
) {
    val isOwnedWeapon = offer.rewardType == GridDungeonShopRewardType.MACHINE_WEAPON &&
        offer.targetId in profile.unlockedMachineWeaponIds
    val machineWeaponDef = if (offer.rewardType == GridDungeonShopRewardType.MACHINE_WEAPON) {
        MachineWeaponCatalog.weaponById(offer.targetId)
    } else {
        null
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.3.dp, offer.accentColor.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("grid_shop_offer_${offer.id}"),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (machineWeaponDef != null) {
                Hd2dSignatureWeaponSprite(
                    rangerId = machineWeaponDef.rangerId,
                    size = 48.dp,
                    showArcadeFrame = true,
                    accentOverride = machineWeaponDef.primaryColor,
                    modifier = Modifier.testTag("shop_weapon_sprite_${offer.id}"),
                )
            } else {
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, offer.accentColor),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(44.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = when (offer.rewardType) {
                                GridDungeonShopRewardType.RANGER_CRYSTALS,
                                GridDungeonShopRewardType.ZORD_CRYSTALS -> Icons.Default.AutoAwesome
                                GridDungeonShopRewardType.SUPER_CHARGED_CRYSTALS -> Icons.Default.Diamond
                                else -> Icons.Default.Shield
                            },
                            contentDescription = null,
                            tint = offer.accentColor,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = offer.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = offer.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(imageVector = Icons.Default.Diamond, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(14.dp))
                    Text(
                        text = "${offer.creditCost} Credits",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Button(
                onClick = onPurchaseClick,
                enabled = !isOwnedWeapon,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isOwnedWeapon) BorderSteel else offer.accentColor,
                    contentColor = if (isOwnedWeapon) TextSecondary else ObsidianVoid,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("purchase_offer_${offer.id}"),
            ) {
                Text(
                    text = if (isOwnedWeapon) "OWNED" else "BUY",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
