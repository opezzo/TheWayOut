package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameRepository
import com.example.model.CurrencyType
import com.example.model.GameCatalog
import com.example.model.PlayerInventory
import com.example.model.RangerSeason
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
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
fun InventoryScreen(
    data: GameDashboardData,
    lootOutcome: GameRepository.LootBoxOutcome?,
    onOpenSupplyPod: (Boolean) -> Unit,
    onOpenSeasonalPod: (RangerSeason, Boolean) -> Unit = { _, useCrystals -> onOpenSupplyPod(useCrystals) },
    onDismissLootOutcome: () -> Unit,
    onNavigateToRoster: () -> Unit,
) {
    val inventory = remember(data.profile, data.rangers, data.zords) {
        PlayerInventory.fromDashboardState(
            profile = data.profile,
            rangers = data.rangers,
            zords = data.zords,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Currency Vault Overview
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.5.dp, MorphinGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Inventory2, contentDescription = null, tint = MorphinGold)
                            Text("GRID SUPPLY VAULT", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                        Text(
                            text = "Track Power Coins, Morphin Crystals, Supply Keys, Cores, XAZord Crystals, Ranger Shards & Zord Fragments.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            InventoryStatTile(
                                label = "Power Coins",
                                value = inventory.currencyBalance(CurrencyType.POWER_COINS).toString(),
                                color = MorphinGold,
                                modifier = Modifier.weight(1f),
                            )
                            InventoryStatTile(
                                label = "Crystals",
                                value = inventory.currencyBalance(CurrencyType.MORPHIN_CRYSTALS).toString(),
                                color = DragonEmerald,
                                modifier = Modifier.weight(1f),
                            )
                            InventoryStatTile(
                                label = "Keys",
                                value = inventory.currencyBalance(CurrencyType.SUPPLY_KEYS).toString(),
                                color = RangerCrimson,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            InventoryStatTile(
                                label = "Upgrade Cores",
                                value = inventory.currencyBalance(CurrencyType.UPGRADE_CORES).toString(),
                                color = DragonEmerald,
                                modifier = Modifier.weight(1f),
                            )
                            InventoryStatTile(
                                label = "X-A Alloys",
                                value = inventory.currencyBalance(CurrencyType.ZORD_ALLOYS).toString(),
                                color = RangerCrimson,
                                modifier = Modifier.weight(1f),
                            )
                            InventoryStatTile(
                                label = "Grid Creds",
                                value = data.profile.gridCreds.toString(),
                                color = MorphinGold,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            InventoryStatTile(
                                label = "Material X",
                                value = (data.profile.zordMaterials["x"] ?: 0L).toString(),
                                color = Color(0xFF00E5FF),
                                modifier = Modifier.weight(1f),
                            )
                            InventoryStatTile(
                                label = "Material Y",
                                value = (data.profile.zordMaterials["y"] ?: 0L).toString(),
                                color = DragonEmerald,
                                modifier = Modifier.weight(1f),
                            )
                            InventoryStatTile(
                                label = "Material Z",
                                value = (data.profile.zordMaterials["z"] ?: 0L).toString(),
                                color = Color(0xFF9C27B0),
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            InventoryStatTile(
                                label = "Expedition Gems",
                                value = data.profile.expeditionGems.toString(),
                                color = DragonEmerald,
                                modifier = Modifier.weight(1f),
                            )
                            InventoryStatTile(
                                label = "Ranger Gems",
                                value = GameCatalog.rangers.sumOf { inventory.shardsForRanger(it.id) }.toString(),
                                color = MorphinGold,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Seasonal Supply Pods Unboxing
            item {
                SeasonalSupplyPodsSection(
                    data = data,
                    onOpenSeasonalPod = onOpenSeasonalPod,
                )
            }

            // Ranger Gems Relocation Notice (Ranger Gems Inventory now lives at the bottom of Profile tab)
            item {
                Surface(
                    color = SteelSurface,
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("RANGER GEMS MOVED TO PROFILE", style = MaterialTheme.typography.titleSmall, color = MorphinGold)
                            Text(
                                text = "View all Ranger Gems at the bottom of your Profile tab, or recruit in Roster.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onNavigateToRoster,
                            border = BorderStroke(1.dp, DragonEmerald),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("inventory_to_roster_button"),
                        ) {
                            Text("ROSTER", style = MaterialTheme.typography.labelSmall, color = DragonEmerald)
                        }
                    }
                }
            }

            // Zord Fragments Inventory Section
            item {
                Text("ZORD FRAGMENTS", style = MaterialTheme.typography.titleMedium, color = MorphinGold)
            }

            items(GameCatalog.zords, key = { "inv_z_${it.id}" }) { def ->
                val owned = data.zords.find { it.zordId == def.id }
                val unlocked = owned?.unlocked == true
                val fragments = inventory.fragmentsForZord(def.id)
                ShardInventoryRow(
                    title = def.name,
                    subtitle = "${def.role} • ${if (unlocked) "Assembled Lv.${owned?.level ?: 1}" else "Locked"}",
                    count = fragments,
                    target = def.unlockShards.toLong(),
                    accent = def.color,
                    isZord = true,
                )
            }
        }

        if (lootOutcome != null) {
            SeasonalLootOutcomeDialog(
                outcome = lootOutcome,
                onDismiss = onDismissLootOutcome,
            )
        }
    }
}

@Composable
private fun InventoryStatTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ShardInventoryRow(
    title: String,
    subtitle: String,
    count: Long,
    target: Long,
    accent: Color,
    isZord: Boolean,
) {
    Surface(
        color = SteelSurface,
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                color = accent.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, accent),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isZord) Icons.Filled.Shield else Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$count / $target",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (count >= target) SuccessGreen else MorphinGold,
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                LinearProgressIndicator(
                    progress = { (count.toFloat() / target.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                    color = accent,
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
