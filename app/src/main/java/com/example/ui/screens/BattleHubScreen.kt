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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.GameCatalog
import com.example.model.MissionDef
import com.example.model.StoryDifficulty
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

@Composable
fun BattleHubScreen(
    data: GameDashboardData,
    onLaunchMission: (MissionDef, StoryDifficulty) -> Unit,
    onSelectDifficulty: (String, StoryDifficulty) -> Unit = { _, _ -> },
    onClaimChapterChest: (String) -> Unit,
    onClaimAllChapterChests: (String) -> Unit = {},
    onClaimDailyMission: (String) -> Unit = {},
    onClaimDailyBonusCrate: () -> Unit = {},
    onClaimAllDailyRewards: () -> Unit = {},
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CommandDeck,
            contentColor = MorphinGold,
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("CAMPAIGN") },
                modifier = Modifier.testTag("subtab_campaign"),
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("SPECIAL OPS") },
                modifier = Modifier.testTag("subtab_missions"),
            )
        }

        when (selectedTab) {
            0 -> CampaignScreen(
                data = data,
                onLaunchMission = onLaunchMission,
                onSelectDifficulty = onSelectDifficulty,
                onClaimChapterChest = onClaimChapterChest,
                onClaimAllChapterChests = onClaimAllChapterChests,
                onClaimDailyMission = onClaimDailyMission,
                onClaimDailyBonusCrate = onClaimDailyBonusCrate,
                onClaimAllDailyRewards = onClaimAllDailyRewards,
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(GameCatalog.missions, key = { it.id }) { mission ->
                    MissionCard(mission = mission, onDeploy = { onLaunchMission(mission, StoryDifficulty.NORMAL) })
                }
            }
        }
    }
}

@Composable
private fun MissionCard(
    mission: MissionDef,
    onDeploy: () -> Unit,
) {
    val accent = when {
        mission.isEvent -> RangerCrimson
        mission.isZordMission -> MorphinGold
        else -> DragonEmerald
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f)),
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
                Surface(color = accent.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = when {
                            mission.isEvent -> "SPECIAL OPS"
                            mission.isZordMission -> "ZORD MISSION"
                            else -> "STORY CHAPTER"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = "REC PWR ${mission.recommendedPower}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MorphinGold,
                )
            }
            Text(mission.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Text(mission.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)

            val rewardTarget = if (mission.isZordShardReward) {
                GameCatalog.getZord(mission.rewardShardTargetId)?.name ?: "Zord"
            } else {
                GameCatalog.getRanger(mission.rewardShardTargetId)?.name ?: "Ranger"
            }
            Text(
                text = "Rewards: ${mission.rewardCoins} Coins • ${mission.rewardCrystals} Crystals • ${mission.rewardKeys} Key • ${mission.rewardShardAmount}x $rewardTarget Shards",
                style = MaterialTheme.typography.labelSmall,
                color = DragonEmerald,
            )

            Button(
                onClick = onDeploy,
                colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("launch_mission_${mission.id}"),
            ) {
                Icon(if (mission.isZordMission) Icons.Filled.Shield else Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (mission.isZordMission) "DEPLOY MEGAZORD" else "START BATTLE",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
