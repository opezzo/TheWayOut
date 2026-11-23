package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BattlePassCatalog
import com.example.model.GameCatalog
import com.example.model.MissionDef
import com.example.model.SpecialCampaignCatalog
import com.example.model.TacticalGridEngine
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

@Composable
fun CommandScreen(
    data: GameDashboardData,
    onLaunchMission: (MissionDef) -> Unit,
    onNavigateTab: (String) -> Unit,
) {
    val profile = data.profile
    val currentEpIdx = profile.completedMissions.toInt().coerceIn(0, GameCatalog.storyEpisodes.lastIndex)
    val currentEpisode = GameCatalog.storyEpisodes[currentEpIdx]
    val episodeMission = GameCatalog.missions.find { it.id == currentEpisode.missionId } ?: GameCatalog.missions.first()

    val squadRangers = profile.squadIds.mapNotNull { GameCatalog.getRanger(it) }
    val activeCombos = GameCatalog.findActiveCombos(profile.squadIds)
    val activeZord = GameCatalog.getZord(profile.activeZordId) ?: GameCatalog.zords.first()

    val passSnapshot = remember(profile.passXp, profile.claimedPassTiers) {
        BattlePassCatalog.computeProgressSnapshot(profile)
    }
    val passRank = passSnapshot.baseRank
    val passClaimableCount = remember(profile, data.rangers, data.zords) {
        BattlePassCatalog.countClaimableRewards(profile, data.rangers, data.zords)
    }
    val normalizedFormation = remember(profile.squadIds, profile.squadFormation) {
        TacticalGridEngine.normalizeFormation(profile.squadIds, profile.squadFormation)
    }
    val unlockedEventRangersCount = remember(data.rangers) {
        SpecialCampaignCatalog.eventCampaigns.count { event ->
            data.rangers.any { it.rangerId == event.featuredRangerId && it.unlocked }
        }
    }

    val panelSurface = SteelSurface.copy(alpha = 0.88f)
    val deckSurface = CommandDeck.copy(alpha = 0.90f)

    Box(modifier = Modifier.fillMaxSize()) {
        // Living 90s Command Center Interior with animated plasma tube, motes, and twinkling console LEDs
        CommandCenterLiveBackdrop(modifier = Modifier.fillMaxSize())

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Live Viewing Globe Console
            item {
                LiveViewingGlobeConsole(
                    profile = profile,
                    currentEpisode = currentEpisode,
                    activeZordName = activeZord.name,
                    activeClanName = data.activeClan?.name,
                )
            }

            // 2. Story Transmission Quick Deploy Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, DragonEmerald.copy(alpha = 0.8f)),
                    colors = CardDefaults.cardColors(containerColor = panelSurface),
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
                            Text(
                                text = "STORY EP. ${currentEpisode.episodeNumber}/5 • ${currentEpisode.senderName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = DragonEmerald,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Surface(
                                color = DragonEmerald.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(5.dp),
                            ) {
                                Text(
                                    text = "LIVE SIGNAL",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DragonEmerald,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Text(
                            text = currentEpisode.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "\"${currentEpisode.transmission}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        Button(
                            onClick = { onLaunchMission(episodeMission) },
                            colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("deploy_story_episode_button"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("DEPLOY TO EPISODE ${currentEpisode.episodeNumber}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 3. Active Squad with Ranger Graphics + Active Combo + Active Zord
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderSteel),
                    colors = CardDefaults.cardColors(containerColor = panelSurface),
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
                            Text(
                                text = "ACTIVE SQUAD (${squadRangers.size}/6)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            OutlinedButton(
                                onClick = { onNavigateTab("roster") },
                                border = BorderStroke(1.dp, DragonEmerald),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_edit_squad_button"),
                            ) {
                                Text("EDIT 6v6", style = MaterialTheme.typography.labelSmall, color = DragonEmerald, fontWeight = FontWeight.Bold)
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            squadRangers.chunked(3).forEach { rowChunk ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowChunk.forEach { ranger ->
                                        val owned = data.rangers.find { it.rangerId == ranger.id }
                                        val equippedSuit = BattlePassCatalog.equippedSuitForRanger(profile, ranger.id)
                                        val borderTint = equippedSuit?.trimAccent ?: ranger.color
                                        val slotCode = normalizedFormation[ranger.id]?.let { TacticalGridEngine.slotShortCode(it) } ?: "F1"
                                        Surface(
                                            color = SteelElevated.copy(alpha = 0.90f),
                                            border = BorderStroke(1.4.dp, borderTint),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                RangerPortraitThumbnail(
                                                    rangerId = ranger.id,
                                                    rangerName = ranger.name,
                                                    accentColor = borderTint,
                                                    size = 48.dp,
                                                )
                                                Text(
                                                    text = ranger.name,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = "$slotCode • Lv.${owned?.level ?: 1} • ${owned?.stars ?: 1}★",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MorphinGold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                    repeat(3 - rowChunk.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        // Compact Synergy + Active Zord Readout
                        Surface(
                            color = deckSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (activeCombos.isNotEmpty()) MorphinGold.copy(alpha = 0.7f) else BorderSteel),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = if (activeCombos.isNotEmpty()) Icons.Filled.AutoAwesome else Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = if (activeCombos.isNotEmpty()) MorphinGold else activeZord.color,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = activeCombos.firstOrNull()?.let { "COMBO: ${it.name}" } ?: "ZORD: ${activeZord.name}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (activeCombos.isNotEmpty()) MorphinGold else TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = activeCombos.firstOrNull()?.effectSummary ?: "${activeZord.role} • Ready for Boss Phases",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ZORD ${GameCatalog.computeZordPower(activeZord, data.zords.find { it.zordId == activeZord.id })}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DragonEmerald,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            // 4. Seasonal Event Pass Progression Bar
            item {
                CompactSeasonalPassProgressBanner(
                    snapshot = passSnapshot,
                    totalClaimableCount = passClaimableCount,
                    onOpenPass = { onNavigateTab("pass") },
                )
            }

            // 5. Simplified 2x2 Command Directives Grid (Character Events, Morphin Pass, Supply Pods, Clans)
            item {
                Text("COMMAND DIRECTIVES", style = MaterialTheme.typography.titleSmall, color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickDirectiveCard(
                        title = "Events & Crystals",
                        subtitle = if (unlockedEventRangersCount >= SpecialCampaignCatalog.eventCampaigns.size) {
                            "Crystal Trials Live"
                        } else {
                            "Ninjor, Space Blue & Gems"
                        },
                        icon = Icons.Filled.AutoAwesome,
                        tint = CyberCyan,
                        containerColor = panelSurface,
                        highlightBorder = unlockedEventRangersCount < SpecialCampaignCatalog.eventCampaigns.size,
                        onClick = { onNavigateTab("events") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("directive_character_events"),
                    )
                    QuickDirectiveCard(
                        title = "Morphin Pass",
                        subtitle = if (passClaimableCount > 0) {
                            "$passClaimableCount Ready!"
                        } else {
                            "Rank $passRank/15"
                        },
                        icon = Icons.Filled.Bolt,
                        tint = DragonEmerald,
                        containerColor = panelSurface,
                        highlightBorder = passClaimableCount > 0,
                        onClick = { onNavigateTab("pass") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("directive_morphin_pass"),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickDirectiveCard(
                        title = "Supply Pods",
                        subtitle = "${profile.supplyKeys} Keys Ready",
                        icon = Icons.Filled.Inventory2,
                        tint = MorphinGold,
                        containerColor = panelSurface,
                        onClick = { onNavigateTab("inventory") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("directive_supply_pods"),
                    )
                    QuickDirectiveCard(
                        title = "Clan Raid",
                        subtitle = if (data.activeClan != null) data.activeClan.name else "Join a Clan",
                        icon = Icons.Filled.Groups,
                        tint = DragonEmerald,
                        containerColor = panelSurface,
                        onClick = { onNavigateTab("clans") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("directive_clan_raid"),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickDirectiveCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    containerColor: Color,
    highlightBorder: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(if (highlightBorder) 1.5.dp else 1.dp, if (highlightBorder) MorphinGold else BorderSteel),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.heightIn(min = 68.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                color = tint.copy(alpha = 0.18f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlightBorder) MorphinGold else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
