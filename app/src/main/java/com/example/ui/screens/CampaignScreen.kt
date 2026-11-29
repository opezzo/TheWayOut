package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ActMissionDef
import com.example.model.ComicSceneDef
import com.example.model.DailyMissionCatalog
import com.example.model.MissionDef
import com.example.model.StoryDifficulty
import com.example.viewmodel.GameDashboardData

/**
 * CampaignScreen hosting the Earth Prime Campaign Acts (as Event-style collapsible dropdown
 * menus) alongside the Daily Missions Ops Deck. Legacy sector campaign missions have been
 * retired from the UI.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun CampaignScreen(
    data: GameDashboardData,
    onLaunchMission: (MissionDef, StoryDifficulty) -> Unit,
    onLaunchActMission: (ActMissionDef, StoryDifficulty) -> Unit = { m, d -> onLaunchMission(m.toMissionDef(), d) },
    onSelectDifficulty: (String, StoryDifficulty) -> Unit = { _, _ -> },
    onClaimChapterChest: (String) -> Unit = {},
    onClaimAllChapterChests: (String) -> Unit = {},
    onClaimActMilestone: (String, String) -> Unit = { _, _ -> },
    onClaimActChallenge: (String, String) -> Unit = { _, _ -> },
    onClaimActMastery: (String) -> Unit = {},
    onReplayCutscene: (ComicSceneDef) -> Unit = {},
    onClaimDailyMission: (String) -> Unit = {},
    onClaimDailyBonusCrate: () -> Unit = {},
    onClaimAllDailyRewards: () -> Unit = {},
) {
    val listState = rememberLazyListState()
    val todayKey = remember { DailyMissionCatalog.currentUtcDateKey() }
    val dailyStatuses = remember(
        data.profile.dailyResetKey,
        data.profile.dailyProgress,
        data.profile.claimedDailyMissionIds,
        todayKey,
    ) {
        DailyMissionCatalog.evaluateDailyMissions(data.profile, todayKey)
    }
    val dailyBonusCrate = remember(
        data.profile.dailyResetKey,
        data.profile.claimedDailyMissionIds,
        todayKey,
    ) {
        DailyMissionCatalog.evaluateBonusCrate(data.profile, todayKey)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("campaign_screen_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        earthPrimeActContent(
            profile = data.profile,
            onLaunchActMission = onLaunchActMission,
            onSelectDifficulty = onSelectDifficulty,
            onClaimActMilestone = onClaimActMilestone,
            onClaimActChallenge = onClaimActChallenge,
            onClaimActMastery = onClaimActMastery,
            onReplayCutscene = onReplayCutscene,
        )

        item(key = "earth_prime_daily_ops") {
            DailyMissionsDeckCard(
                statuses = dailyStatuses,
                bonusCrateStatus = dailyBonusCrate,
                dateKey = todayKey,
                onClaimMission = onClaimDailyMission,
                onClaimBonusCrate = onClaimDailyBonusCrate,
                onClaimAllDailyRewards = onClaimAllDailyRewards,
            )
        }
    }
}
