package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CampaignCatalog
import com.example.model.CampaignChapterDef
import com.example.model.CampaignMissionDef
import com.example.model.DailyMissionCatalog
import com.example.model.MissionDef
import com.example.model.StoryDifficulty
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * CampaignScreen featuring the interactive panoramic Morphin Grid World Map where mission nodes
 * are connected by progress paths and display their star-rating status, paired with a live
 * tactical briefing card, chapter jump strip, and claimable chapter star milestone chests.
 */
@Composable
fun CampaignScreen(
    data: GameDashboardData,
    onLaunchMission: (MissionDef, StoryDifficulty) -> Unit,
    onSelectDifficulty: (String, StoryDifficulty) -> Unit = { _, _ -> },
    onClaimChapterChest: (String) -> Unit,
    onClaimAllChapterChests: (String) -> Unit = {},
    onClaimDailyMission: (String) -> Unit = {},
    onClaimDailyBonusCrate: () -> Unit = {},
    onClaimAllDailyRewards: () -> Unit = {},
) {
    val missionStars = data.profile.missionStars
    val claimedChests = data.profile.claimedChapterChests
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val mapScrollState = rememberScrollState()

    val todayKey = remember { DailyMissionCatalog.currentUtcDateKey() }
    val resetCountdown = remember(todayKey) { DailyMissionCatalog.formatTimeUntilUtcReset() }
    val dailyStatuses = remember(data.profile.dailyResetKey, data.profile.dailyProgress, data.profile.claimedDailyMissionIds, todayKey) {
        DailyMissionCatalog.evaluateDailyMissions(data.profile, todayKey)
    }
    val dailyBonusCrate = remember(data.profile.dailyResetKey, data.profile.claimedDailyMissionIds, todayKey) {
        DailyMissionCatalog.evaluateBonusCrate(data.profile, todayKey)
    }

    val worldGraph = remember(missionStars) {
        buildCampaignWorldMapGraph(missionStars)
    }
    val totalStars = remember(missionStars) { CampaignCatalog.totalEarnedStars(missionStars) }
    val unlockedChapterCount = remember(missionStars) {
        CampaignCatalog.chapters.count { CampaignCatalog.isChapterUnlocked(it, missionStars) }
    }

    var selectedMissionId by remember { mutableStateOf(worldGraph.recommendedFrontierMissionId) }
    var showFullChapterList by remember { mutableStateOf(false) }

    val selectedNode = remember(worldGraph, selectedMissionId) {
        worldGraph.nodes.find { it.mission.id == selectedMissionId } ?: worldGraph.nodes.first()
    }
    val selectedChapter = selectedNode.chapter
    val chapterUnlocked = remember(selectedChapter, missionStars) {
        CampaignCatalog.isChapterUnlocked(selectedChapter, missionStars)
    }
    val chapterStars = remember(selectedChapter, missionStars) {
        CampaignCatalog.chapterEarnedStars(selectedChapter, missionStars)
    }

    // Helper to smoothly center the panoramic World Map on a normalized horizontal coordinate
    val scrollMapToFraction: (Float) -> Unit = { xFraction ->
        scope.launch {
            val maxScroll = mapScrollState.maxValue
            if (maxScroll > 0) {
                val target = ((xFraction - 0.16f).coerceIn(0f, 1f) * maxScroll / 0.68f)
                    .roundToInt()
                    .coerceIn(0, maxScroll)
                mapScrollState.animateScrollTo(target)
            }
        }
    }

    // Center initially on the active frontier mission once the map measures
    LaunchedEffect(mapScrollState.maxValue) {
        if (mapScrollState.maxValue > 0) {
            val frontierNode = worldGraph.nodes.find { it.mission.id == worldGraph.recommendedFrontierMissionId }
            if (frontierNode != null && selectedMissionId == worldGraph.recommendedFrontierMissionId) {
                val target = ((frontierNode.xFraction - 0.16f).coerceIn(0f, 1f) * mapScrollState.maxValue / 0.68f)
                    .roundToInt()
                    .coerceIn(0, mapScrollState.maxValue)
                mapScrollState.scrollTo(target)
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("campaign_screen_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Campaign Overview Progress Banner
        item {
            CampaignOverviewBanner(
                totalStars = totalStars,
                maxStars = CampaignCatalog.maxCampaignStars,
                unlockedChapters = unlockedChapterCount,
                totalChapters = CampaignCatalog.chapters.size,
            )
        }

        // 1b. Quick-Jump Daily Missions Strip (Rotating Pass XP + Upgrade Materials)
        item {
            DailyMissionsQuickStrip(
                statuses = dailyStatuses,
                bonusCrateStatus = dailyBonusCrate,
                resetCountdown = resetCountdown,
                onJumpToDailyOps = {
                    scope.launch {
                        listState.animateScrollToItem(index = 5)
                    }
                },
            )
        }

        // 2. Chapter Jump Strip + Map/List View Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "WORLD SECTORS",
                        style = MaterialTheme.typography.labelLarge,
                        color = MorphinGold,
                    )
                    Surface(
                        color = SteelSurface,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(8.dp),
                        onClick = { showFullChapterList = !showFullChapterList },
                        modifier = Modifier.testTag("campaign_view_mode_toggle"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = if (showFullChapterList) Icons.Filled.Map else Icons.Filled.FormatListBulleted,
                                contentDescription = "Toggle chapter stage list",
                                tint = MorphinGold,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (showFullChapterList) "FOCUS MAP" else "ALL STAGES",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CampaignCatalog.chapters, key = { it.id }) { chapter ->
                        val isUnlocked = CampaignCatalog.isChapterUnlocked(chapter, missionStars)
                        val earned = CampaignCatalog.chapterEarnedStars(chapter, missionStars)
                        val hasClaimableChest = chapter.starChests.any { chest ->
                            CampaignCatalog.isChestClaimable(chest, chapter, missionStars, claimedChests)
                        }
                        ChapterSelectorCard(
                            chapter = chapter,
                            earnedStars = earned,
                            isSelected = chapter.id == selectedChapter.id,
                            isUnlocked = isUnlocked,
                            hasClaimableChest = hasClaimableChest,
                            onSelect = {
                                val chapterNodes = worldGraph.nodes.filter { it.chapter.id == chapter.id }
                                val targetNode = chapterNodes.firstOrNull { it.nodeState == MapNodeState.FRONTIER_READY }
                                    ?: chapterNodes.first()
                                selectedMissionId = targetNode.mission.id
                                scrollMapToFraction(targetNode.xFraction)
                            },
                        )
                    }
                }
            }
        }

        // 3. Interactive Visual World Map with Connected Mission Nodes & Star Ratings
        item {
            CampaignWorldMapPanel(
                graph = worldGraph,
                selectedMissionId = selectedNode.mission.id,
                scrollState = mapScrollState,
                onSelectNode = { tappedNode ->
                    selectedMissionId = tappedNode.mission.id
                },
                onJumpToFrontier = {
                    val frontier = worldGraph.nodes.find { it.mission.id == worldGraph.recommendedFrontierMissionId }
                        ?: worldGraph.nodes.first()
                    selectedMissionId = frontier.mission.id
                    scrollMapToFraction(frontier.xFraction)
                },
            )
        }

        // 4. Selected Mission Tactical Briefing Card (synced live with tapped World Map node)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "SELECTED MISSION NODE • STAGE ${selectedNode.mission.missionCode}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                    )
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = selectedChapter.title.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }

                val prevMissionCode = if (selectedNode.mission.missionIndex > 0) {
                    selectedChapter.missions.getOrNull(selectedNode.mission.missionIndex - 1)?.missionCode
                } else null

                CampaignMissionCard(
                    mission = selectedNode.mission,
                    earnedStars = selectedNode.earnedStars,
                    isUnlocked = selectedNode.nodeState != MapNodeState.LOCKED,
                    chapterUnlocked = chapterUnlocked,
                    requiredStarsForChapter = selectedChapter.requiredPreviousStars,
                    previousMissionCode = prevMissionCode,
                    missionStars = missionStars,
                    selectedDifficulties = data.profile.missionSelectedDifficulties,
                    difficultyClears = data.profile.missionDifficultyClears,
                    onSelectDifficulty = { diff: StoryDifficulty -> onSelectDifficulty(selectedNode.mission.id, diff) },
                    onDeploy = { diff: StoryDifficulty -> onLaunchMission(selectedNode.mission.toMissionDef(), diff) },
                )
            }
        }

        // 5. Rotating Daily Missions Ops Deck (Pass XP + Upgrade Materials + Daily Bonus Crate)
        item {
            DailyMissionsDeckCard(
                statuses = dailyStatuses,
                bonusCrateStatus = dailyBonusCrate,
                dateKey = todayKey,
                onClaimMission = onClaimDailyMission,
                onClaimBonusCrate = onClaimDailyBonusCrate,
                onClaimAllDailyRewards = onClaimAllDailyRewards,
            )
        }

        // 6. Active Chapter Star Milestone Chests
        item {
            ChapterHeaderAndChestsCard(
                chapter = selectedChapter,
                earnedStars = chapterStars,
                isUnlocked = chapterUnlocked,
                claimedChests = claimedChests,
                onClaimChest = onClaimChapterChest,
                onClaimAllChests = onClaimAllChapterChests,
            )
        }

        // 6. Optional Full Stage List for the Selected Chapter
        if (showFullChapterList) {
            item {
                Text(
                    text = "CHAPTER ${selectedChapter.chapterNumber} STAGE ROSTER",
                    style = MaterialTheme.typography.labelLarge,
                    color = MorphinGold,
                )
            }
            items(selectedChapter.missions, key = { "list_${it.id}" }) { mission ->
                val earnedStars = CampaignCatalog.earnedStarsForMission(mission.id, missionStars)
                val isUnlocked = CampaignCatalog.isMissionUnlocked(selectedChapter, mission, missionStars)
                val prevMissionCode = if (mission.missionIndex > 0) {
                    selectedChapter.missions.getOrNull(mission.missionIndex - 1)?.missionCode
                } else null

                CampaignMissionCard(
                    mission = mission,
                    earnedStars = earnedStars,
                    isUnlocked = isUnlocked,
                    chapterUnlocked = chapterUnlocked,
                    requiredStarsForChapter = selectedChapter.requiredPreviousStars,
                    previousMissionCode = prevMissionCode,
                    missionStars = missionStars,
                    selectedDifficulties = data.profile.missionSelectedDifficulties,
                    difficultyClears = data.profile.missionDifficultyClears,
                    onSelectDifficulty = { diff: StoryDifficulty -> onSelectDifficulty(mission.id, diff) },
                    onDeploy = { diff: StoryDifficulty -> onLaunchMission(mission.toMissionDef(), diff) },
                )
            }
        }
    }
}

@Composable
internal fun CampaignOverviewBanner(
    totalStars: Int,
    maxStars: Int,
    unlockedChapters: Int,
    totalChapters: Int,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campaign_overview_banner"),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "MORPHIN GRID CAMPAIGN",
                    style = MaterialTheme.typography.titleSmall,
                    color = MorphinGold,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Sectors Online: $unlockedChapters / $totalChapters",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Surface(
                color = SteelSurface,
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(8.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Campaign Stars",
                        tint = MorphinGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "$totalStars / $maxStars",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ChapterSelectorCard(
    chapter: CampaignChapterDef,
    earnedStars: Int,
    isSelected: Boolean,
    isUnlocked: Boolean,
    hasClaimableChest: Boolean,
    onSelect: () -> Unit,
) {
    val borderCol = when {
        isSelected -> MorphinGold
        hasClaimableChest -> DragonEmerald
        isUnlocked -> BorderSteel
        else -> BorderSteel.copy(alpha = 0.4f)
    }
    Surface(
        onClick = onSelect,
        color = if (isSelected) SteelSurface else CommandDeck,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderCol),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .width(172.dp)
            .testTag("chapter_selector_${chapter.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "CH.${chapter.chapterNumber} • ${chapter.eraLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocked) chapter.accentColor else TextSecondary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!isUnlocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = TextSecondary,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.labelMedium,
                color = if (isUnlocked) TextPrimary else TextSecondary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "★ $earnedStars / ${chapter.maxStars}",
                style = MaterialTheme.typography.labelSmall,
                color = MorphinGold,
            )
        }
    }
}

@Composable
internal fun CampaignMissionCard(
    mission: CampaignMissionDef,
    earnedStars: Int,
    isUnlocked: Boolean,
    chapterUnlocked: Boolean,
    requiredStarsForChapter: Int,
    previousMissionCode: String?,
    missionStars: Map<String, Long>,
    selectedDifficulties: Map<String, String>,
    difficultyClears: List<String>,
    onSelectDifficulty: (StoryDifficulty) -> Unit,
    onDeploy: (StoryDifficulty) -> Unit,
) {
    val activeDiff = remember(selectedDifficulties, mission.id) {
        selectedDifficulties[mission.id]?.let { raw ->
            StoryDifficulty.entries.find { it.name.equals(raw, ignoreCase = true) }
        } ?: StoryDifficulty.NORMAL
    }

    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, if (isUnlocked) MorphinGold.copy(alpha = 0.45f) else BorderSteel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campaign_mission_card_${mission.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${mission.missionCode} • ${mission.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = mission.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (star in 1..3) {
                        Icon(
                            imageVector = if (star <= earnedStars) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = null,
                            tint = if (star <= earnedStars) MorphinGold else TextSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StoryDifficulty.entries.forEach { diff ->
                    val isSelected = diff == activeDiff
                    Surface(
                        onClick = { onSelectDifficulty(diff) },
                        color = if (isSelected) MorphinGold.copy(alpha = 0.2f) else SteelSurface,
                        border = BorderStroke(1.dp, if (isSelected) MorphinGold else BorderSteel),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("mission_diff_${mission.id}_${diff.name.lowercase()}"),
                    ) {
                        Text(
                            text = diff.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) MorphinGold else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isUnlocked) {
                        "REC PWR ${mission.recommendedPower} • +${mission.rewardCoins} Coins"
                    } else if (!chapterUnlocked) {
                        "Requires $requiredStarsForChapter★ to unlock chapter"
                    } else {
                        "Clear Stage ${previousMissionCode ?: "previous"} to unlock"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocked) CyberCyan else RangerCrimson,
                )
                Button(
                    onClick = { onDeploy(activeDiff) },
                    enabled = isUnlocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MorphinGold,
                        contentColor = ObsidianVoid,
                    ),
                    modifier = Modifier.testTag("deploy_campaign_mission_${mission.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Deploy",
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "DEPLOY",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ChapterHeaderAndChestsCard(
    chapter: CampaignChapterDef,
    earnedStars: Int,
    isUnlocked: Boolean,
    claimedChests: List<String>,
    onClaimChest: (String) -> Unit,
    onClaimAllChests: (String) -> Unit,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chapter_chests_card_${chapter.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${chapter.title.uppercase()} • STAR MILESTONES ($earnedStars/${chapter.maxStars}★)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MorphinGold,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                chapter.starChests.forEach { chest ->
                    val isClaimed = chest.id in claimedChests
                    val canClaim = isUnlocked && earnedStars >= chest.requiredStars && !isClaimed
                    Surface(
                        onClick = { if (canClaim) onClaimChest(chest.id) },
                        color = if (canClaim) MorphinGold.copy(alpha = 0.18f) else SteelSurface,
                        border = BorderStroke(
                            1.dp,
                            when {
                                canClaim -> MorphinGold
                                isClaimed -> DragonEmerald
                                else -> BorderSteel
                            },
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chapter_chest_${chest.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "${chest.requiredStars}★ CHEST",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (canClaim) MorphinGold else TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = when {
                                    isClaimed -> "CLAIMED"
                                    canClaim -> "TAP TO CLAIM"
                                    else -> "LOCKED"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isClaimed -> DragonEmerald
                                    canClaim -> MorphinGold
                                    else -> TextSecondary
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
