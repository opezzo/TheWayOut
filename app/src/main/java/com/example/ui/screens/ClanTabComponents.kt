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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Clan
import com.example.model.ClanMessage
import com.example.model.GameCatalog
import com.example.model.PlayerProfile
import com.example.model.PvpProfile
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class ClanMemberDisplay(
    val uid: String,
    val callsign: String,
    val isLeader: Boolean,
    val isCurrentUser: Boolean,
    val level: Long?,
    val pvpRating: Long?,
    val activeZordName: String?,
    val zordContribution: Long,
)

data class ClanZordProgress(
    val tier: Int,
    val tierTitle: String,
    val currentPower: Long,
    val tierFloor: Long,
    val nextMilestone: Long,
    val progressToNextTier: Float,
    val activePerkLabel: String,
)

private data class ZordTierMilestone(
    val tier: Int,
    val floor: Long,
    val nextTarget: Long,
    val title: String,
    val perk: String,
)

private val clanZordMilestones = listOf(
    ZordTierMilestone(1, 0L, 2_500L, "Dino Megazord Frame", "+5% Clan Raid Output"),
    ZordTierMilestone(2, 2_500L, 7_500L, "Dragonzord Battle Mode", "+10% Raid & +1 Alloy Drop"),
    ZordTierMilestone(3, 7_500L, 15_000L, "Mega Dragonzord Link", "+18% Clan Zord Finisher"),
    ZordTierMilestone(4, 15_000L, 30_000L, "Titanus Carrier Sync", "+25% Team Morphin Shield"),
    ZordTierMilestone(5, 30_000L, 60_000L, "Mighty Morphin Ultrazord", "MAX TIER • +35% All Raid DMG"),
)

fun computeClanZordProgress(totalPower: Long): ClanZordProgress {
    val safePower = totalPower.coerceAtLeast(0L)
    val milestone = clanZordMilestones.lastOrNull { safePower >= it.floor } ?: clanZordMilestones.first()
    val span = (milestone.nextTarget - milestone.floor).coerceAtLeast(1L)
    val progress = if (milestone.tier == clanZordMilestones.last().tier && safePower >= milestone.nextTarget) {
        1f
    } else {
        ((safePower - milestone.floor).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
    return ClanZordProgress(
        tier = milestone.tier,
        tierTitle = milestone.title,
        currentPower = safePower,
        tierFloor = milestone.floor,
        nextMilestone = milestone.nextTarget,
        progressToNextTier = progress,
        activePerkLabel = milestone.perk,
    )
}

fun buildClanMemberDisplays(
    clan: Clan,
    messages: List<ClanMessage>,
    currentProfile: PlayerProfile,
    pvpProfiles: List<PvpProfile>,
    currentUserId: String,
): List<ClanMemberDisplay> {
    val pvpByUid = pvpProfiles.associateBy { it.userId }
    val contributionsByUid = mutableMapOf<String, Long>()
    val callsignFromMessages = mutableMapOf<String, String>()

    messages.forEach { msg ->
        if (msg.senderCallsign.isNotBlank()) {
            callsignFromMessages[msg.senderId] = msg.senderCallsign
        }
        if (msg.damageDealt > 0L) {
            contributionsByUid[msg.senderId] = (contributionsByUid[msg.senderId] ?: 0L) + msg.damageDealt
        }
    }

    val allUids = clan.memberUids.ifEmpty { listOf(currentUserId) }.distinct()
    return allUids.map { uid ->
        val isCurrent = uid == currentUserId
        val pvp = pvpByUid[uid]
        val callsign = when {
            isCurrent -> currentProfile.callsign.ifBlank { "Ranger Commander" }
            pvp != null && pvp.callsign.isNotBlank() -> pvp.callsign
            callsignFromMessages[uid] != null -> callsignFromMessages[uid]!!
            else -> "Ranger ${uid.take(6).uppercase()}"
        }
        val activeZordId = when {
            isCurrent -> currentProfile.activeZordId
            pvp != null -> pvp.activeZordId
            else -> null
        }
        ClanMemberDisplay(
            uid = uid,
            callsign = callsign,
            isLeader = uid == clan.leaderId,
            isCurrentUser = isCurrent,
            level = if (isCurrent) currentProfile.level else pvp?.level,
            pvpRating = if (isCurrent) currentProfile.pvpRating else pvp?.pvpRating,
            activeZordName = activeZordId?.let { GameCatalog.getZord(it)?.name },
            zordContribution = contributionsByUid[uid] ?: 0L,
        )
    }.sortedWith(
        compareByDescending<ClanMemberDisplay> { it.zordContribution }
            .thenByDescending { it.isLeader }
            .thenByDescending { it.isCurrentUser }
            .thenBy { it.callsign.lowercase() },
    )
}

@Composable
fun ClanChatTab(
    messages: List<ClanMessage>,
    currentUserId: String,
    onSendChat: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var messageInput by remember { mutableStateOf("") }
    val quickCallouts = remember {
        listOf(
            "Rally for Clan Zord Raid!",
            "Charging Clan Zord Reactor!",
            "Boss is low — finish it!",
        )
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Quick Tactical Rally Callouts
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(quickCallouts) { callout ->
                Surface(
                    color = SteelSurface,
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    onClick = { onSendChat(callout) },
                    modifier = Modifier.heightIn(min = 38.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = MorphinGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = callout,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Chat Message Feed
        Surface(
            color = CommandDeck,
            border = BorderStroke(1.dp, BorderSteel),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            if (messages.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                ) {
                    Text(
                        text = "No War Room transmissions yet. Rally your squad or tap a quick callout above!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val isOwn = msg.senderId == currentUserId
                        val isSpecialEvent = msg.messageType != "CHAT"
                        val accent = when (msg.messageType) {
                            "BOSS_DEFEATED" -> MorphinGold
                            "RAID_STRIKE" -> RangerCrimson
                            else -> if (isOwn) DragonEmerald else RangerYellow
                        }
                        Surface(
                            color = when {
                                isSpecialEvent -> SteelElevated
                                isOwn -> DragonEmerald.copy(alpha = 0.14f)
                                else -> SteelSurface
                            },
                            border = BorderStroke(1.dp, accent.copy(alpha = if (isSpecialEvent) 0.75f else 0.35f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (isOwn) "${msg.senderCallsign} (YOU)" else msg.senderCallsign,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                    )
                                    if (msg.damageDealt > 0L) {
                                        Surface(
                                            color = accent.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(4.dp),
                                        ) {
                                            Text(
                                                text = "+${msg.damageDealt} ZORD PWR",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MorphinGold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Chat Input Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = messageInput,
                onValueChange = { if (it.length <= 300) messageInput = it },
                placeholder = { Text("Coordinate Zord strikes...") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("clan_chat_input"),
            )
            IconButton(
                onClick = {
                    val trimmed = messageInput.trim()
                    if (trimmed.isNotEmpty()) {
                        onSendChat(trimmed)
                        messageInput = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(DragonEmerald, RoundedCornerShape(12.dp))
                    .testTag("clan_send_chat_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send clan message", tint = ObsidianVoid)
            }
        }
    }
}

@Composable
fun ClanMembersTab(
    clan: Clan,
    members: List<ClanMemberDisplay>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.5.dp, DragonEmerald.copy(alpha = 0.75f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("RANGER ROSTER CAPACITY", style = MaterialTheme.typography.labelSmall, color = DragonEmerald)
                        Text(
                            text = "${clan.memberCount} / 30 ACTIVE RANGERS",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("TOTAL ZORD PWR", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = "${clan.totalRaidDamage}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                    }
                }
            }
        }

        itemsIndexed(members, key = { _, m -> m.uid }) { index, member ->
            val roleColor = when {
                member.isLeader -> MorphinGold
                member.isCurrentUser -> DragonEmerald
                else -> RangerCrimson
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.dp, if (member.isCurrentUser) DragonEmerald else BorderSteel),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("clan_member_card_${member.uid}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        color = roleColor.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, roleColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (member.isLeader) Icons.Filled.MilitaryTech else Icons.Filled.Person,
                                contentDescription = null,
                                tint = roleColor,
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "#${index + 1} ${member.callsign}",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                color = roleColor.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(4.dp),
                            ) {
                                Text(
                                    text = when {
                                        member.isLeader -> "COMMANDER"
                                        member.isCurrentUser -> "YOU"
                                        else -> "RANGER"
                                    },
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = roleColor,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }

                        val metaParts = buildList {
                            member.level?.let { add("Lv.$it") }
                            member.activeZordName?.let { add(it) }
                        }
                        Text(
                            text = metaParts.ifEmpty { listOf("Active Squad Member") }.joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${member.zordContribution}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                        Text(
                            text = "ZORD PWR",
                            fontSize = 9.sp,
                            color = TextMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClanZordTrackerTab(
    clan: Clan,
    profile: PlayerProfile,
    members: List<ClanMemberDisplay>,
    zordProgress: ClanZordProgress,
    onContributeClanZord: (Boolean) -> Unit,
    onLaunchClanRaid: () -> Unit,
    onRespawnRaidBoss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hpProgress = (clan.raidBossHp.toFloat() / clan.raidBossMaxHp.coerceAtLeast(1L)).coerceIn(0f, 1f)
    val maxMemberContribution = remember(members) {
        members.maxOfOrNull { it.zordContribution }?.coerceAtLeast(1L) ?: 1L
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Shared Clan Zord Contribution Progress Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.5.dp, MorphinGold),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("clan_zord_tracker_card"),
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .rotate(45f)
                                    .background(MorphinGold),
                            )
                            Text(
                                text = "SHARED CLAN ZORD",
                                style = MaterialTheme.typography.labelLarge,
                                color = MorphinGold,
                            )
                        }
                        Surface(
                            color = DragonEmerald.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = "TIER ${zordProgress.tier}/5",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = DragonEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Text(
                        text = zordProgress.tierTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Active Clan Perk: ${zordProgress.activePerkLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = DragonEmerald,
                    )

                    LinearProgressIndicator(
                        progress = { zordProgress.progressToNextTier },
                        color = MorphinGold,
                        trackColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Clan Power: ${zordProgress.currentPower}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MorphinGold,
                        )
                        Text(
                            text = "Next Tier: ${zordProgress.nextMilestone}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }

                    // Tier Milestone Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (t in 1..5) {
                            val reached = t <= zordProgress.tier
                            Surface(
                                color = if (reached) MorphinGold.copy(alpha = 0.22f) else CommandDeck,
                                border = BorderStroke(1.dp, if (reached) MorphinGold else BorderSteel),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                ) {
                                    Text(
                                        text = "T$t",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (reached) MorphinGold else TextMuted,
                                    )
                                }
                            }
                        }
                    }

                    // Direct Resource Contributions to Shared Clan Zord
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { onContributeClanZord(true) },
                            enabled = profile.zordAlloys >= 1L,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DragonEmerald,
                                contentColor = ObsidianVoid,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("contribute_zord_alloy_button"),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("+250 PWR", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                                Text("1 XAZord (${profile.zordAlloys})", fontSize = 10.sp)
                            }
                        }
                        Button(
                            onClick = { onContributeClanZord(false) },
                            enabled = profile.powerCoins >= 150L,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MorphinGold,
                                contentColor = ObsidianVoid,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("contribute_zord_coins_button"),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("+100 PWR", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
                                Text("150 Coins", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // Shared Clan Zord Raid Boss Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.5.dp, RangerCrimson),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("CLAN ZORD RAID BOSS", style = MaterialTheme.typography.labelLarge, color = RangerCrimson)
                        Text("LV.${clan.raidBossLevel}", style = MaterialTheme.typography.labelMedium, color = MorphinGold)
                    }
                    Text(clan.raidBossName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    LinearProgressIndicator(
                        progress = { hpProgress },
                        color = RangerCrimson,
                        trackColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                    )
                    Text(
                        text = "Shared HP: ${clan.raidBossHp} / ${clan.raidBossMaxHp}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MorphinGold,
                    )

                    if (clan.raidBossHp > 0L) {
                        Button(
                            onClick = onLaunchClanRaid,
                            colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("launch_clan_raid_button"),
                        ) {
                            Icon(Icons.Filled.Shield, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PILOT ZORD INTO RAID", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Button(
                            onClick = onRespawnRaidBoss,
                            colors = ButtonDefaults.buttonColors(containerColor = DragonEmerald, contentColor = ObsidianVoid),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("respawn_raid_boss_button"),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SUMMON LV.${clan.raidBossLevel + 1} COLOSSUS", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Member Contribution Leaderboard
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                Text("ZORD CONTRIBUTION TRACKER", style = MaterialTheme.typography.titleSmall, color = MorphinGold)
            }
        }

        itemsIndexed(members, key = { _, m -> "contrib_${m.uid}" }) { rankIdx, member ->
            val shareProgress = (member.zordContribution.toFloat() / maxMemberContribution.toFloat()).coerceIn(0f, 1f)
            val rankColor = when (rankIdx) {
                0 -> MorphinGold
                1 -> DragonEmerald
                else -> RangerCrimson
            }
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, if (rankIdx == 0 && member.zordContribution > 0L) MorphinGold.copy(alpha = 0.7f) else BorderSteel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "#${rankIdx + 1} ${member.callsign}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${member.zordContribution} PWR",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = rankColor,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { shareProgress },
                        color = rankColor,
                        trackColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                }
            }
        }
    }
}
