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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Clan
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

private enum class ClanTab(
    val label: String,
    val icon: ImageVector,
    val tag: String,
) {
    CHAT("CHAT", Icons.Filled.Forum, "clan_tab_chat"),
    MEMBERS("MEMBERS", Icons.Filled.Groups, "clan_tab_members"),
    CLAN_ZORD("CLAN ZORD", Icons.Filled.Shield, "clan_tab_zord"),
}

@Composable
fun ClanScreen(
    data: GameDashboardData,
    currentUserId: String,
    onCreateClan: (String, String) -> Unit,
    onJoinClan: (Clan) -> Unit,
    onLeaveClan: (Clan) -> Unit,
    onSendChat: (String) -> Unit,
    onLaunchClanRaid: (Clan) -> Unit,
    onRespawnRaidBoss: () -> Unit,
    onContributeClanZord: (Boolean) -> Unit = {},
    onSignInForClans: () -> Unit = {},
) {
    if (data.isOfflineMode) {
        OfflineClansGateView(onSignInForClans = onSignInForClans)
        return
    }
    val activeClan = data.activeClan
    if (activeClan == null) {
        ClanBrowserView(
            publicClans = data.publicClans,
            onCreateClan = onCreateClan,
            onJoinClan = onJoinClan,
        )
    } else {
        ActiveClanShell(
            clan = activeClan,
            data = data,
            currentUserId = currentUserId,
            onLeaveClan = { onLeaveClan(activeClan) },
            onSendChat = onSendChat,
            onLaunchClanRaid = { onLaunchClanRaid(activeClan) },
            onRespawnRaidBoss = onRespawnRaidBoss,
            onContributeClanZord = onContributeClanZord,
        )
    }
}

@Composable
private fun OfflineClansGateView(
    onSignInForClans: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SteelSurface),
            border = BorderStroke(1.5.dp, CyberCyan),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("offline_clans_gate_card"),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    color = CyberCyan.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, CyberCyan),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.OfflineBolt,
                            contentDescription = "Offline Mode",
                            tint = CyberCyan,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                Text(
                    text = "LIVE CLANS REQUIRE SIGN-IN",
                    style = MaterialTheme.typography.titleLarge,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "You are currently playing in Offline Mode with a local on-device save. World Map Campaign, Character Events, Daily Missions, Battle Pass, and Supply Pods all work completely offline.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
                Text(
                    text = "Sign in with Google anytime to unlock live Ranger Clans, War Room Chat, and Co-op Zord Raid Bosses.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberCyan,
                )
                Button(
                    onClick = onSignInForClans,
                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("clan_offline_sign_in_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SIGN IN WITH GOOGLE", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ClanBrowserView(
    publicClans: List<Clan>,
    onCreateClan: (String, String) -> Unit,
    onJoinClan: (Clan) -> Unit,
) {
    var clanName by remember { mutableStateOf("") }
    var clanTag by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.5.dp, DragonEmerald),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Groups, contentDescription = null, tint = DragonEmerald)
                        Text("FOUND A RANGER CLAN", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    }
                    Text(
                        text = "Unlock Clan War Room Chat, Member Roster, and the Shared Clan Zord Contribution Tracker.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ClanFeaturePill("CHAT", Icons.Filled.Forum, DragonEmerald, Modifier.weight(1f))
                        ClanFeaturePill("MEMBERS", Icons.Filled.Groups, MorphinGold, Modifier.weight(1f))
                        ClanFeaturePill("CLAN ZORD", Icons.Filled.Shield, RangerCrimson, Modifier.weight(1f))
                    }
                    OutlinedTextField(
                        value = clanName,
                        onValueChange = { if (it.length <= 32) clanName = it },
                        label = { Text("Clan Name (3–32 chars)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clan_name_input"),
                    )
                    OutlinedTextField(
                        value = clanTag,
                        onValueChange = { if (it.length <= 6) clanTag = it.uppercase() },
                        label = { Text("Clan Tag (2–6 letters)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clan_tag_input"),
                    )
                    Button(
                        onClick = { onCreateClan(clanName, clanTag) },
                        enabled = clanName.trim().length >= 3 && clanTag.trim().length >= 2,
                        colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("create_clan_button"),
                    ) {
                        Text("CREATE CLAN", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            Text("OPEN RANGER CLANS", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }

        if (publicClans.isEmpty()) {
            item {
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "No public clans found yet. Found the first Ranger Clan above!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        } else {
            items(publicClans, key = { it.id }) { clan ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("[${clan.tag}] ${clan.name}", style = MaterialTheme.typography.titleMedium, color = MorphinGold)
                            Text(
                                text = "Members: ${clan.memberCount}/30 • Clan Zord Power: ${clan.totalRaidDamage}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                        Button(
                            onClick = { onJoinClan(clan) },
                            colors = ButtonDefaults.buttonColors(containerColor = DragonEmerald, contentColor = ObsidianVoid),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("join_clan_${clan.id}"),
                        ) {
                            Text("JOIN", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClanFeaturePill(
    label: String,
    icon: ImageVector,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
        }
    }
}

@Composable
private fun ActiveClanShell(
    clan: Clan,
    data: GameDashboardData,
    currentUserId: String,
    onLeaveClan: () -> Unit,
    onSendChat: (String) -> Unit,
    onLaunchClanRaid: () -> Unit,
    onRespawnRaidBoss: () -> Unit,
    onContributeClanZord: (Boolean) -> Unit,
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabs = ClanTab.entries
    val selectedTab = tabs[selectedTabIndex.coerceIn(0, tabs.lastIndex)]

    val members = remember(clan, data.clanMessages, data.profile, data.pvpOpponents, currentUserId) {
        buildClanMemberDisplays(
            clan = clan,
            messages = data.clanMessages,
            currentProfile = data.profile,
            pvpProfiles = data.pvpOpponents,
            currentUserId = currentUserId,
        )
    }
    val zordProgress = remember(clan.totalRaidDamage) {
        computeClanZordProgress(clan.totalRaidDamage)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .imePadding(),
    ) {
        // 90s Clan Command Header
        Surface(
            color = CommandDeck,
            border = BorderStroke(1.dp, BorderSteel),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .rotate(45f)
                                .background(MorphinGold),
                        )
                        Text(
                            text = "[${clan.tag}] ${clan.name}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MorphinGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "${clan.memberCount}/30 Rangers • Tier ${zordProgress.tier} Clan Zord • ${clan.totalRaidDamage} PWR",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (clan.leaderId != currentUserId) {
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onLeaveClan,
                        border = BorderStroke(1.dp, DangerRed),
                        modifier = Modifier.testTag("leave_clan_button"),
                    ) {
                        Text("LEAVE", style = MaterialTheme.typography.labelSmall, color = DangerRed)
                    }
                }
            }
        }

        // 3-Tab Clan Navigation Bar: Chat, Members, Clan Zord
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = CommandDeck,
            contentColor = MorphinGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = MorphinGold,
                )
            },
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = selectedTabIndex == index
                Tab(
                    selected = isSelected,
                    onClick = { selectedTabIndex = index },
                    selectedContentColor = MorphinGold,
                    unselectedContentColor = TextSecondary,
                    modifier = Modifier.testTag(tab.tag),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    },
                )
            }
        }

        // Active Tab Body
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(14.dp),
        ) {
            when (selectedTab) {
                ClanTab.CHAT -> ClanChatTab(
                    messages = data.clanMessages,
                    currentUserId = currentUserId,
                    onSendChat = onSendChat,
                )
                ClanTab.MEMBERS -> ClanMembersTab(
                    clan = clan,
                    members = members,
                )
                ClanTab.CLAN_ZORD -> ClanZordTrackerTab(
                    clan = clan,
                    profile = data.profile,
                    members = members,
                    zordProgress = zordProgress,
                    onContributeClanZord = onContributeClanZord,
                    onLaunchClanRaid = onLaunchClanRaid,
                    onRespawnRaidBoss = onRespawnRaidBoss,
                )
            }
        }
    }
}
