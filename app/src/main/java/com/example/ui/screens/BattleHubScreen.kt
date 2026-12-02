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
import com.example.model.ActMissionDef
import com.example.model.ComicSceneDef
import com.example.model.GameCatalog
import com.example.model.MissionDef
import com.example.model.SpecialOpsDifficulty
import com.example.model.SpecialOpsMissionDef
import com.example.model.StoryDifficulty
import com.example.ui.state.CombatHubUiTempState
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.viewmodel.GameDashboardData

@Composable
fun BattleHubScreen(
    data: GameDashboardData,
    onLaunchMission: (MissionDef, StoryDifficulty) -> Unit,
    onLaunchActMission: (ActMissionDef, StoryDifficulty) -> Unit = { m, d -> onLaunchMission(m.toMissionDef(), d) },
    onSelectDifficulty: (String, StoryDifficulty) -> Unit = { _, _ -> },
    onClaimChapterChest: (String) -> Unit,
    onClaimAllChapterChests: (String) -> Unit = {},
    onClaimActMilestone: (String, String) -> Unit = { _, _ -> },
    onClaimActChallenge: (String, String) -> Unit = { _, _ -> },
    onClaimActMastery: (String) -> Unit = {},
    onReplayCutscene: (ComicSceneDef) -> Unit = {},
    onClaimDailyMission: (String) -> Unit = {},
    onClaimDailyBonusCrate: () -> Unit = {},
    onClaimAllDailyRewards: () -> Unit = {},
    onLaunchSpecialOps: (SpecialOpsMissionDef, SpecialOpsDifficulty) -> Unit = { _, _ -> },
    onLaunchEndlessArena: (com.example.model.EndlessArenaKind) -> Unit = {},
    onClaimSpecialOpsChallenge: (String) -> Unit = {},
    onPurchaseSpecialOpsShopItem: (String) -> Unit = {},
    combatHubSession: CombatHubUiTempState? = null,
    onUpdateCombatHubSession: ((CombatHubUiTempState) -> CombatHubUiTempState) -> Unit = {},
) {
    var localTab by remember { mutableIntStateOf(0) }
    val selectedTab = (combatHubSession?.selectedTab ?: localTab).coerceIn(0, 1)
    val setSelectedTab: (Int) -> Unit = { idx ->
        localTab = idx
        onUpdateCombatHubSession { it.copy(selectedTab = idx) }
    }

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
                onClick = { setSelectedTab(0) },
                text = { Text("CAMPAIGN") },
                modifier = Modifier.testTag("subtab_campaign"),
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { setSelectedTab(1) },
                text = { Text("SPECIAL OPS") },
                modifier = Modifier.testTag("subtab_missions"),
            )
        }

        when (selectedTab) {
            0 -> CampaignScreen(
                data = data,
                onLaunchMission = onLaunchMission,
                onLaunchActMission = onLaunchActMission,
                onSelectDifficulty = onSelectDifficulty,
                onClaimChapterChest = onClaimChapterChest,
                onClaimAllChapterChests = onClaimAllChapterChests,
                onClaimActMilestone = onClaimActMilestone,
                onClaimActChallenge = onClaimActChallenge,
                onClaimActMastery = onClaimActMastery,
                onReplayCutscene = onReplayCutscene,
                onClaimDailyMission = onClaimDailyMission,
                onClaimDailyBonusCrate = onClaimDailyBonusCrate,
                onClaimAllDailyRewards = onClaimAllDailyRewards,
            )
            else -> SpecialOpsTabContent(
                data = data,
                onLaunchSpecialOps = onLaunchSpecialOps,
                onLaunchEndlessArena = onLaunchEndlessArena,
                onClaimSpecialOpsChallenge = onClaimSpecialOpsChallenge,
                onPurchaseSpecialOpsShopItem = onPurchaseSpecialOpsShopItem,
                onLaunchLegacyMission = onLaunchMission,
                combatHubSession = combatHubSession,
                onUpdateCombatHubSession = onUpdateCombatHubSession,
            )
        }
    }
}
