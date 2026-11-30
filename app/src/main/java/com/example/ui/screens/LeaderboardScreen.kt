package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameCatalog
import com.example.model.LeaderboardCategory
import com.example.model.LeaderboardEntry
import com.example.model.LeaderboardScope
import com.example.model.LeaderboardValidator
import com.example.model.ProfileCatalog
import com.example.ui.components.ProfileInsigniaCrest
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeaderboardScreen(
    data: GameDashboardData,
    onBack: () -> Unit,
    onPublishLeaderboard: () -> Unit,
    onSetOptIn: (Boolean) -> Unit,
    onAddFriendUid: (String) -> Unit,
    onRemoveFriendUid: (String) -> Unit,
    initialScope: LeaderboardScope = LeaderboardScope.GLOBAL,
) {
    BackHandler { onBack() }

    var scope by rememberSaveable { mutableStateOf(initialScope) }
    LaunchedEffect(initialScope) {
        scope = initialScope
    }
    var category by rememberSaveable { mutableStateOf(LeaderboardCategory.BATTLE_TOWER_SCORE) }
    var friendInput by rememberSaveable { mutableStateOf("") }

    val rankedEntries = remember(
        data.leaderboardEntries,
        data.profile.userId,
        data.profile.friendUids,
        scope,
        category,
    ) {
        LeaderboardValidator.rankEntries(
            rawEntries = data.leaderboardEntries,
            currentUserId = data.profile.userId,
            friendUids = data.profile.friendUids,
            scope = scope,
            category = category,
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("leaderboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header + Back + Sync Score
        item(key = "lb_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("leaderboard_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "COMMAND LEADERBOARDS",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                    Text(
                        text = "Authentic Global & Friends Standings • Your UID: ${data.profile.userId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onPublishLeaderboard,
                    border = BorderStroke(1.dp, DragonEmerald),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("leaderboard_sync_button"),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = DragonEmerald, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SYNC", style = MaterialTheme.typography.labelSmall, color = DragonEmerald, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Scope Toggle (Global / Friends Only) + Visibility Switch
        item(key = "lb_scope_and_privacy") {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LeaderboardScope.entries.forEach { s ->
                            val selected = s == scope
                            FilterChip(
                                selected = selected,
                                onClick = { scope = s },
                                label = {
                                    Text(s.label, fontWeight = FontWeight.ExtraBold)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MorphinGold,
                                    selectedLabelColor = ObsidianVoid,
                                    containerColor = CommandDeck,
                                    labelColor = TextSecondary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lb_scope_${s.name.lowercase()}"),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Public Global Visibility",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (data.profile.leaderboardOptIn) {
                                    "Visible on Global & Friends rankings"
                                } else {
                                    "Hidden from Global rankings (still shown in Friends & local view)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                        Switch(
                            checked = data.profile.leaderboardOptIn,
                            onCheckedChange = onSetOptIn,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianVoid,
                                checkedTrackColor = DragonEmerald,
                            ),
                            modifier = Modifier.testTag("lb_privacy_switch"),
                        )
                    }
                }
            }
        }

        // 5 Category Selector Chips
        item(key = "lb_categories") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LeaderboardCategory.entries.forEach { cat ->
                    val selected = cat == category
                    FilterChip(
                        selected = selected,
                        onClick = { category = cat },
                        label = {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cat.accentColor,
                            selectedLabelColor = ObsidianVoid,
                            containerColor = SteelSurface,
                            labelColor = TextSecondary,
                        ),
                        modifier = Modifier.testTag("lb_category_${cat.key}"),
                    )
                }
            }
        }

        // Friends Management Panel (Shown prominently in Friends scope)
        if (scope == LeaderboardScope.FRIENDS) {
            item(key = "lb_friends_panel") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "FRIENDS ROSTER (${data.profile.friendUids.size}/50)",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = friendInput,
                                onValueChange = { friendInput = it },
                                placeholder = { Text("Enter Friend Commander UID") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberCyan,
                                    unfocusedBorderColor = BorderSteel,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lb_friend_uid_input"),
                            )
                            Button(
                                onClick = {
                                    onAddFriendUid(friendInput)
                                    friendInput = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianVoid),
                                modifier = Modifier
                                    .heightIn(min = 52.dp)
                                    .testTag("lb_add_friend_button"),
                            ) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = "Add Friend")
                            }
                        }

                        if (data.profile.friendUids.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                data.profile.friendUids.forEach { fUid ->
                                    Surface(
                                        color = CommandDeck,
                                        border = BorderStroke(1.dp, BorderSteel),
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                text = fUid,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextPrimary,
                                            )
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Remove friend",
                                                tint = TextSecondary,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { onRemoveFriendUid(fUid) },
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

        // Ranked Entries (Zero fake/placeholder entries)
        if (rankedEntries.isEmpty()) {
            item(key = "lb_empty") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.Leaderboard, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(36.dp))
                        Text(
                            text = "No Commanders match this filter yet.",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (scope == LeaderboardScope.FRIENDS) {
                                "Add friends by their Commander UID above to compare scores."
                            } else {
                                "Sync your progress or complete Battle Tower floors to post your standing."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        } else {
            itemsIndexed(rankedEntries, key = { _, e -> e.userId }) { index, entry ->
                LeaderboardEntryCard(
                    rank = index + 1,
                    entry = entry,
                    category = category,
                    isSelf = entry.userId == data.profile.userId,
                )
            }
        }

        // Seasonal Reward Tiers Footer
        item(key = "lb_rewards_footer") {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                        Text("RANKING COSMETIC TIERS", style = MaterialTheme.typography.labelMedium, color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                    }
                    LeaderboardValidator.cosmeticRewards.forEach { tier ->
                        Text(
                            text = "#${tier.minRank}–#${tier.maxRank} ${tier.badgeTitle}: ${tier.rewardDescription}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardEntryCard(
    rank: Int,
    entry: LeaderboardEntry,
    category: LeaderboardCategory,
    isSelf: Boolean,
) {
    val plate = ProfileCatalog.getPlate(entry.equippedPlateId)
    val title = ProfileCatalog.getTitle(entry.equippedTitleId)
    val insignia = remember(entry.equippedInsigniaId) {
        ProfileCatalog.getInsignia(entry.equippedInsigniaId)
    }
    val rangerDef = GameCatalog.getRanger(entry.favoriteRangerId) ?: GameCatalog.rangers.first()
    val rankColor = when (rank) {
        1 -> MorphinGold
        2 -> CyberCyan
        3 -> DragonEmerald
        else -> TextSecondary
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelf) SteelElevated else SteelSurface,
        ),
        border = BorderStroke(
            width = if (isSelf || rank <= 3) 1.5.dp else 1.dp,
            color = if (isSelf) MorphinGold else plate.borderColor.copy(alpha = 0.7f),
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lb_entry_${entry.userId}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = rankColor,
                modifier = Modifier.width(34.dp),
            )
            RangerPortraitThumbnail(
                rangerId = rangerDef.id,
                rangerName = rangerDef.name,
                accentColor = plate.borderColor,
                size = 44.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (insignia != null) {
                        ProfileInsigniaCrest(
                            insignia = insignia,
                            size = 20.dp,
                            animated = false,
                        )
                    }
                    Text(
                        text = entry.callsign,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelf) MorphinGold else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isSelf) {
                        Surface(
                            color = MorphinGold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp),
                        ) {
                            Text(
                                text = "YOU",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
                Text(
                    text = "${title.label} • ${plate.name}",
                    style = MaterialTheme.typography.labelSmall,
                    color = plate.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${entry.scoreFor(category)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = category.accentColor,
                )
                Text(
                    text = category.metricUnit,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                )
            }
        }
    }
}
