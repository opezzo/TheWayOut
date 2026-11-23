package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BattlePassCatalog
import com.example.model.FreePassRankDef
import com.example.model.GameCatalog
import com.example.model.PassRewardCategory
import com.example.model.PlayerProfile
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CommandYellowDim
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicAlloy
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

data class TierMilestoneProgress(
    val rank: Int,
    val tierStartXp: Int,
    val tierTargetXp: Int,
    val earnedInTierXp: Int,
    val tierSpanXp: Int,
    val progressFraction: Float,
    val isUnlocked: Boolean,
    val isClaimed: Boolean,
    val isClaimable: Boolean,
)

/**
 * Computes exact per-tier milestone progress so each Battle Pass tier renders an accurate
 * visual progress bar within its own XP window (e.g. 100..200 XP for Tier 2).
 */
fun computeTierMilestoneProgress(
    rankDef: FreePassRankDef,
    passXp: Long,
    claimedPassTiers: List<String>,
): TierMilestoneProgress {
    val tierSpan = BattlePassCatalog.XP_PER_RANK
    val tierStart = (rankDef.requiredXp - tierSpan).coerceAtLeast(0)
    val earnedInTier = (passXp.toInt() - tierStart).coerceIn(0, tierSpan)
    val fraction = (earnedInTier.toFloat() / tierSpan.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val unlocked = passXp >= rankDef.requiredXp
    val claimed = "F_${rankDef.rank}" in claimedPassTiers
    return TierMilestoneProgress(
        rank = rankDef.rank,
        tierStartXp = tierStart,
        tierTargetXp = rankDef.requiredXp,
        earnedInTierXp = earnedInTier,
        tierSpanXp = tierSpan,
        progressFraction = fraction,
        isUnlocked = unlocked,
        isClaimed = claimed,
        isClaimable = unlocked && !claimed,
    )
}

/**
 * Warframe Nightwave-style 100% Free BattlePassScreen displaying tiered reward milestones
 * with season-wide & per-tier visual progress bars, currency/shard reward tags, alternate suit
 * form unlocks, Nightwave Acts, and the Free Cred Offerings shop.
 */
@Composable
fun BattlePassScreen(
    data: GameDashboardData,
    onBack: () -> Unit,
    onClaimRank: (Int) -> Unit,
    onClaimPrestige: () -> Unit,
    onClaimAct: (String) -> Unit,
    onPurchaseOffering: (String) -> Unit,
    onEquipSuit: (String, String) -> Unit,
) {
    val profile = data.profile
    val progressSnapshot = remember(profile.passXp, profile.claimedPassTiers) {
        BattlePassCatalog.computeProgressSnapshot(profile)
    }
    val currentRank = progressSnapshot.baseRank
    val nextTierDef = progressSnapshot.nextTierReward
    val nextTierProgress = remember(profile.passXp, profile.claimedPassTiers) {
        nextTierDef?.let { computeTierMilestoneProgress(it, profile.passXp, profile.claimedPassTiers) }
    }
    val milestoneProgressList = remember(profile.passXp, profile.claimedPassTiers) {
        BattlePassCatalog.freeRanks.map { rankDef ->
            rankDef to computeTierMilestoneProgress(rankDef, profile.passXp, profile.claimedPassTiers)
        }
    }
    val prestigeStatus = remember(profile.passXp, profile.claimedPassTiers) {
        BattlePassCatalog.prestigeStatus(profile.passXp, profile.claimedPassTiers)
    }
    val actProgressList = remember(profile, data.rangers, data.zords) {
        BattlePassCatalog.acts.map { act ->
            BattlePassCatalog.evaluateActProgress(act, profile, data.rangers, data.zords)
        }
    }
    val claimableMilestonesCount = remember(milestoneProgressList, prestigeStatus) {
        milestoneProgressList.count { (_, p) -> p.isClaimable } +
            if (prestigeStatus.nextClaimableRank != null) 1 else 0
    }
    val claimableActsCount = remember(actProgressList) {
        actProgressList.count { it.isCompleted && !it.isClaimed }
    }
    val milestonesListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabLabels = listOf(
        if (claimableMilestonesCount > 0) "MILESTONES ($claimableMilestonesCount)" else "MILESTONES",
        if (claimableActsCount > 0) "ACTS ($claimableActsCount)" else "ACTS",
        "CRED SHOP",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("battle_pass_screen"),
    ) {
        // Command Center Styled Free Battle Pass Header + Season Visual Progress Bar
        Card(
            shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
            border = BorderStroke(1.5.dp, MorphinGold.copy(alpha = 0.85f)),
            colors = CardDefaults.cardColors(containerColor = MetallicGunmetal),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.height(198.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.img_morphin_pass_banner),
                    contentDescription = "Morphin Wave Free Battle Pass Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianVoid.copy(alpha = 0.62f),
                                    MetallicGunmetal.copy(alpha = 0.90f),
                                    ObsidianVoid.copy(alpha = 0.97f),
                                ),
                            ),
                        ),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Top Row: Back button + 100% Free Badge + Grid Creds balance
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("pass_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Command Center",
                                    tint = MorphinGold,
                                )
                            }
                            Surface(
                                color = MorphinGold,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = "100% FREE BATTLE PASS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ObsidianVoid,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }

                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, MorphinGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("grid_creds_balance"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Stars,
                                    contentDescription = "Grid Creds",
                                    tint = RangerYellow,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${profile.gridCreds} CREDS",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RangerYellow,
                                )
                            }
                        }
                    }

                    // Bottom Season Progression & Next Milestone Meter
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = BattlePassCatalog.SEASON_TITLE,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (prestigeStatus.unlockedPrestigeRanks > 0) {
                                    "TIER 15 + PRESTIGE ${prestigeStatus.unlockedPrestigeRanks} • ${profile.passXp} XP"
                                } else {
                                    "TIER $currentRank / ${BattlePassCatalog.MAX_BASE_RANK} • ${profile.passXp} / ${BattlePassCatalog.MAX_BASE_XP} XP"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${profile.claimedPassTiers.count { it.startsWith("F_") }}/${BattlePassCatalog.MAX_BASE_RANK} Claimed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MetallicSilver,
                            )
                        }

                        // Overall Season Progress Bar
                        LinearProgressIndicator(
                            progress = {
                                (profile.passXp.toFloat() / BattlePassCatalog.MAX_BASE_XP.toFloat()).coerceIn(0f, 1f)
                            },
                            color = MorphinGold,
                            trackColor = MetallicAlloy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .testTag("battle_pass_season_progress_bar"),
                        )

                        // Next Milestone Callout
                        if (nextTierDef != null && nextTierProgress != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "NEXT: Tier ${nextTierDef.rank} — ${nextTierDef.title}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RangerYellow,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${progressSnapshot.remainingXpForNextTier} XP LEFT",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                )
                            }
                        } else {
                            Text(
                                text = "ALL 15 TIERS UNLOCKED • ${progressSnapshot.remainingXpForNextTier} XP TO PRESTIGE ${progressSnapshot.nextTierLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DragonEmerald,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        // 3-Tab Navigation: MILESTONES | ACTS | CRED SHOP
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CommandDeck,
            contentColor = MorphinGold,
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = MorphinGold,
                    )
                }
            },
        ) {
            tabLabels.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("pass_tab_$idx"),
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selectedTab == idx) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (selectedTab == idx) MorphinGold else MetallicSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    state = milestonesListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Seasonal Event Pass Visual Progression Bar (Level, Remaining XP & Highlighted Milestones)
                    item {
                        SeasonalEventPassProgressionBar(
                            snapshot = progressSnapshot,
                            onClaimRank = onClaimRank,
                            onJumpToRank = { targetRank ->
                                coroutineScope.launch {
                                    // Index 0 = SeasonalEventPassProgressionBar, 1 = TierMilestoneRoadmapStrip, 2..16 = Tier 1..15
                                    val targetIndex = (targetRank + 1).coerceIn(2, milestoneProgressList.size + 1)
                                    milestonesListState.animateScrollToItem(index = targetIndex)
                                }
                            },
                        )
                    }

                    // Horizontal Tiered Milestone Roadmap Strip
                    item {
                        TierMilestoneRoadmapStrip(
                            milestones = milestoneProgressList,
                            onSelectClaimable = { rank -> onClaimRank(rank) },
                        )
                    }

                    // Individual Tiered Milestone Cards with per-tier progress bars & claim actions
                    items(milestoneProgressList, key = { (rankDef, _) -> rankDef.rank }) { (rankDef, tierProgress) ->
                        TierMilestoneCard(
                            rankDef = rankDef,
                            progress = tierProgress,
                            profile = profile,
                            onClaimRank = { onClaimRank(rankDef.rank) },
                            onEquipSuit = onEquipSuit,
                        )
                    }

                    item {
                        PrestigeCredBannerCard(
                            status = prestigeStatus,
                            onClaimPrestige = onClaimPrestige,
                        )
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Surface(
                            color = MetallicGunmetal,
                            border = BorderStroke(1.dp, MetallicChrome),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "NIGHTWAVE ACTS: Complete Daily, Weekly, and Elite Weekly directives across Campaign, Events, Roster, and Clans to advance your Battle Pass milestones.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MetallicSilver,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    items(actProgressList, key = { it.act.id }) { actProgress ->
                        PassActCard(
                            progress = actProgress,
                            onClaimAct = { onClaimAct(actProgress.act.id) },
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Surface(
                            color = MetallicGunmetal,
                            border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "FREE CRED OFFERINGS",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MorphinGold,
                                    )
                                    Text(
                                        text = "Exchange free Grid Creds earned from Battle Pass milestones for Alternate Suit Forms, Ranger Shards, Zord Shards, and Materials.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MetallicSilver,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${profile.gridCreds}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RangerYellow,
                                )
                            }
                        }
                    }

                    items(BattlePassCatalog.credOfferings, key = { it.id }) { offering ->
                        CredOfferingCard(
                            offering = offering,
                            profile = profile,
                            onPurchase = { onPurchaseOffering(offering.id) },
                            onEquipSuit = onEquipSuit,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TierMilestoneRoadmapStrip(
    milestones: List<Pair<FreePassRankDef, TierMilestoneProgress>>,
    onSelectClaimable: (Int) -> Unit,
) {
    Surface(
        color = MetallicGunmetal,
        border = BorderStroke(1.dp, MetallicChrome.copy(alpha = 0.75f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("battle_pass_milestone_roadmap"),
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
                    text = "TIER MILESTONE TRACK (1–15)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                )
                Text(
                    text = "TAP READY NODE TO CLAIM",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = MetallicSilver,
                )
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                itemsIndexed(milestones, key = { _, pair -> pair.first.rank }) { index, (rankDef, progress) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val nodeColor = when {
                            progress.isClaimed -> SuccessGreen
                            progress.isClaimable -> MorphinGold
                            progress.progressFraction > 0f -> RangerYellow
                            else -> MetallicChrome
                        }
                        val nodeBg = when {
                            progress.isClaimed -> SuccessGreen.copy(alpha = 0.22f)
                            progress.isClaimable -> CommandYellowDim
                            else -> ObsidianVoid
                        }

                        Surface(
                            onClick = { if (progress.isClaimable) onSelectClaimable(rankDef.rank) },
                            enabled = progress.isClaimable,
                            color = nodeBg,
                            border = BorderStroke(
                                width = if (progress.isClaimable) 2.dp else 1.dp,
                                color = nodeColor,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .size(width = 50.dp, height = 52.dp)
                                .testTag("milestone_node_${rankDef.rank}"),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(4.dp),
                            ) {
                                if (progress.isClaimed) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Tier ${rankDef.rank} claimed",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(16.dp),
                                    )
                                } else {
                                    Text(
                                        text = "T${rankDef.rank}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = nodeColor,
                                    )
                                }
                                Text(
                                    text = when {
                                        progress.isClaimed -> "DONE"
                                        progress.isClaimable -> "CLAIM"
                                        progress.progressFraction > 0f -> "${(progress.progressFraction * 100).toInt()}%"
                                        else -> "LOCK"
                                    },
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (progress.isClaimable) MorphinGold else MetallicSilver,
                                    maxLines = 1,
                                )
                            }
                        }

                        // Connector bar between milestones
                        if (index < milestones.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(12.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        if (progress.isUnlocked) MorphinGold else MetallicAlloy,
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TierMilestoneCard(
    rankDef: FreePassRankDef,
    progress: TierMilestoneProgress,
    profile: PlayerProfile,
    onClaimRank: () -> Unit,
    onEquipSuit: (String, String) -> Unit,
) {
    val accent = categoryAccent(rankDef.category)
    val suitDef = BattlePassCatalog.getSuitForm(rankDef.suitFormId)
    val suitUnlocked = suitDef != null && suitDef.id in profile.unlockedSuitIds
    val suitEquipped = suitDef != null && profile.equippedSuits[suitDef.rangerId] == suitDef.id
    val rewardChips = remember(rankDef) { buildRewardChips(rankDef) }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = if (progress.isClaimable || rankDef.category == PassRewardCategory.SUIT_FORM) 1.5.dp else 1.dp,
            color = when {
                progress.isClaimed -> SuccessGreen.copy(alpha = 0.6f)
                progress.isClaimable -> MorphinGold
                progress.progressFraction > 0f -> RangerYellow.copy(alpha = 0.7f)
                else -> MetallicChrome.copy(alpha = 0.5f)
            },
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("free_pass_rank_card_${rankDef.rank}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header: Tier Badge + Category + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = if (progress.isUnlocked) MorphinGold else MetallicAlloy,
                        border = BorderStroke(1.dp, if (progress.isUnlocked) MorphinGold else MetallicChrome),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "TIER ${rankDef.rank}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (progress.isUnlocked) ObsidianVoid else MetallicSilver,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        color = accent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = rankDef.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }

                val statusLabel = when {
                    progress.isClaimed -> "CLAIMED"
                    progress.isClaimable -> "READY"
                    progress.progressFraction > 0f -> "IN PROGRESS"
                    else -> "${rankDef.requiredXp} XP"
                }
                val statusColor = when {
                    progress.isClaimed -> SuccessGreen
                    progress.isClaimable -> MorphinGold
                    progress.progressFraction > 0f -> RangerYellow
                    else -> MetallicSilver
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(statusColor),
                    )
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor,
                    )
                }
            }

            // Reward Icon + Title + Subtitle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = categoryIcon(rankDef.category),
                            contentDescription = rankDef.category.label,
                            tint = accent,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = rankDef.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    Text(
                        text = rankDef.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            // Explicit Currency, Shard & Suit Reward Chips
            if (rewardChips.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rewardChips.forEach { (label, chipColor) ->
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, chipColor.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = chipColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // Per-Tier Visual Milestone Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "MILESTONE PROGRESS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MetallicSilver,
                    )
                    Text(
                        text = "${progress.earnedInTierXp} / ${progress.tierSpanXp} XP (${(progress.progressFraction * 100).toInt()}%)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (progress.isUnlocked) MorphinGold else MetallicSilver,
                    )
                }
                LinearProgressIndicator(
                    progress = { progress.progressFraction },
                    color = when {
                        progress.isClaimed -> SuccessGreen
                        progress.isUnlocked -> MorphinGold
                        else -> RangerYellow
                    },
                    trackColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .border(0.5.dp, MetallicChrome.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                        .testTag("tier_progress_bar_${rankDef.rank}"),
                )
            }

            // Claim / Equip / Locked Footer Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    progress.isClaimed -> {
                        Surface(
                            color = SuccessGreen.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Claimed",
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "MILESTONE CLAIMED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen,
                                )
                            }
                        }

                        if (suitDef != null && suitUnlocked) {
                            OutlinedButton(
                                onClick = { onEquipSuit(suitDef.rangerId, suitDef.id) },
                                enabled = !suitEquipped,
                                border = BorderStroke(1.dp, if (suitEquipped) SuccessGreen else MorphinGold),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("pass_equip_suit_${suitDef.id}"),
                            ) {
                                Text(
                                    text = if (suitEquipped) "EQUIPPED" else "EQUIP SUIT",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (suitEquipped) SuccessGreen else MorphinGold,
                                )
                            }
                        }
                    }

                    progress.isClaimable -> {
                        Button(
                            onClick = onClaimRank,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MorphinGold,
                                contentColor = ObsidianVoid,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("claim_free_tier_${rankDef.rank}"),
                        ) {
                            Text(
                                text = "CLAIM TIER ${rankDef.rank} REWARD",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    else -> {
                        val remaining = (rankDef.requiredXp - profile.passXp).coerceAtLeast(0L)
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, BorderSteel),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = MetallicSilver,
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "EARN $remaining MORE XP TO UNLOCK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MetallicSilver,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildRewardChips(rankDef: FreePassRankDef): List<Pair<String, Color>> {
    val chips = mutableListOf<Pair<String, Color>>()
    if (rankDef.gridCreds > 0) chips += "+${rankDef.gridCreds} Grid Creds" to RangerYellow
    if (rankDef.powerCoins > 0) chips += "+${rankDef.powerCoins} Power Coins" to MorphinGold
    if (rankDef.morphinCrystals > 0) chips += "+${rankDef.morphinCrystals} Crystals" to DragonEmerald
    if (rankDef.supplyKeys > 0) chips += "+${rankDef.supplyKeys} Supply Keys" to RangerCrimson
    if (rankDef.upgradeCores > 0) chips += "+${rankDef.upgradeCores} Upgrade Cores" to MetallicSilver
    if (rankDef.zordAlloys > 0) chips += "+${rankDef.zordAlloys} XAZord Crystals" to MetallicSilver
    if (!rankDef.shardTargetId.isNullOrBlank() && rankDef.shardAmount > 0) {
        val targetName = if (rankDef.isZordShard) {
            GameCatalog.getZord(rankDef.shardTargetId)?.name ?: rankDef.shardTargetId
        } else {
            GameCatalog.getRanger(rankDef.shardTargetId)?.name ?: rankDef.shardTargetId
        }
        val label = "+${rankDef.shardAmount} $targetName Shards"
        chips += label to if (rankDef.isZordShard) RangerCrimson else DragonEmerald
    }
    BattlePassCatalog.getSuitForm(rankDef.suitFormId)?.let { suit ->
        chips += "ALT SUIT: ${suit.statSummary()}" to MorphinGold
    }
    return chips
}
