package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.model.BattlizerChoiceSlot
import com.example.model.BattlizerSelectionRewardDef
import com.example.model.ColorSeasonPassCatalog
import com.example.model.FreePassRankDef
import com.example.model.GameCatalog
import com.example.model.PassRewardCategory
import com.example.model.PlayerProfile
import com.example.model.ProfileCatalog
import com.example.model.SeasonPassTrackId
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.EarthPrimeBladeStyle
import com.example.ui.components.EarthPrimeBladesContainer
import com.example.ui.state.BattlePassUiTempState
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CommandYellowDim
import com.example.ui.theme.CyberCyan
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
import kotlinx.coroutines.launch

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

fun computeTierMilestoneProgress(
    rankDef: FreePassRankDef,
    passXp: Long,
    claimedPassTiers: List<String>,
    trackId: SeasonPassTrackId = SeasonPassTrackId.GENERAL,
): TierMilestoneProgress {
    val tierSpan = trackId.xpPerRank
    val tierStart = (rankDef.requiredXp - tierSpan).coerceAtLeast(0)
    val earnedInTier = (passXp.toInt() - tierStart).coerceIn(0, tierSpan)
    val fraction = (earnedInTier.toFloat() / tierSpan.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val unlocked = passXp >= rankDef.requiredXp
    val claimed = trackId.rankClaimKey(rankDef.rank) in claimedPassTiers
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
 * Independent Season Pass Screen hosting Season Pass 1 (preserved untouched) and the six
 * color-themed Season Passes (Crimson, Cobalt, Emerald, Solar, Obsidian, Aurelia), each ending
 * with a 3-choice Battlizer Selection Finale.
 *
 * Note: Tower Battle Passes (Standard Tower & Advanced Tower) are separated into their
 * respective Battle Tower interfaces in Earth Prime and never appear here.
 */
@Composable
fun BattlePassScreen(
    data: GameDashboardData,
    onBack: () -> Unit,
    onSetActivePass: (SeasonPassTrackId) -> Unit = {},
    onClaimRank: (Int, SeasonPassTrackId) -> Unit,
    onClaimPrestige: (SeasonPassTrackId) -> Unit,
    onClaimAct: (String) -> Unit,
    onClaimAllActs: () -> Unit = {},
    onClaimAllTrack: (SeasonPassTrackId) -> Unit = {},
    onClaimBattlizerSelection: (SeasonPassTrackId, String) -> Unit = { _, _ -> },
    onPurchaseOffering: (String) -> Unit,
    onEquipSuit: (String, String) -> Unit,
    sessionState: BattlePassUiTempState? = null,
    onUpdateSession: ((BattlePassUiTempState) -> BattlePassUiTempState) -> Unit = {},
) {
    val profile = data.profile
    val seasonTracks = BattlePassCatalog.seasonPassTracks
    val activeTrackId = remember(profile.activeSeasonPassId) {
        BattlePassCatalog.activeSeasonPassTrack(profile)
    }
    var localViewedTrackId by rememberSaveable { mutableStateOf(activeTrackId) }
    val viewedTrackId = sessionState?.viewedTrackId?.let { id ->
        seasonTracks.find { it.id == id }
    } ?: localViewedTrackId.takeIf { it in seasonTracks } ?: activeTrackId

    fun setViewedTrackId(track: SeasonPassTrackId) {
        if (track !in seasonTracks) return
        localViewedTrackId = track
        onUpdateSession { it.copy(viewedTrackId = track.id) }
    }

    val isViewingActiveTrack = viewedTrackId == activeTrackId
    val colorThemeSpec = remember(viewedTrackId) { ColorSeasonPassCatalog.themeSpec(viewedTrackId) }
    val battlizerSelectionDef = remember(viewedTrackId) { ColorSeasonPassCatalog.battlizerSelectionFor(viewedTrackId) }
    var showBattlizerDialog by remember { mutableStateOf(false) }

    val trackXp = remember(profile.passXp, profile.passXpByTrack, viewedTrackId) {
        BattlePassCatalog.xpForTrack(profile, viewedTrackId)
    }
    val progressSnapshot = remember(profile.passXp, profile.passXpByTrack, profile.claimedPassTiers, viewedTrackId) {
        BattlePassCatalog.computeProgressSnapshot(profile, viewedTrackId)
    }
    val trackRanks = remember(viewedTrackId) {
        BattlePassCatalog.ranksForTrack(viewedTrackId)
    }
    val currentRank = progressSnapshot.baseRank
    val nextTierDef = progressSnapshot.nextTierReward
    val nextTierProgress = remember(trackXp, profile.claimedPassTiers, viewedTrackId, nextTierDef) {
        nextTierDef?.let { computeTierMilestoneProgress(it, trackXp, profile.claimedPassTiers, viewedTrackId) }
    }
    val milestoneProgressList = remember(trackRanks, trackXp, profile.claimedPassTiers, viewedTrackId) {
        trackRanks.map { rankDef ->
            rankDef to computeTierMilestoneProgress(rankDef, trackXp, profile.claimedPassTiers, viewedTrackId)
        }
    }
    val prestigeStatus = remember(trackXp, profile.claimedPassTiers, viewedTrackId) {
        BattlePassCatalog.prestigeStatus(trackXp, profile.claimedPassTiers, viewedTrackId)
    }
    val claimableBaseRanks = remember(profile.passXp, profile.passXpByTrack, profile.claimedPassTiers, viewedTrackId) {
        BattlePassCatalog.claimableBaseRanksForTrack(profile, viewedTrackId)
    }
    val claimablePrestigeRanks = remember(profile.passXp, profile.passXpByTrack, profile.claimedPassTiers, viewedTrackId) {
        BattlePassCatalog.claimablePrestigeRanksForTrack(profile, viewedTrackId)
    }
    val actProgressList = remember(profile, data.rangers, data.zords) {
        BattlePassCatalog.acts.map { act ->
            BattlePassCatalog.evaluateActProgress(act, profile, data.rangers, data.zords)
        }
    }
    val claimableMilestonesCount = claimableBaseRanks.size + claimablePrestigeRanks.size
    val claimableActsCount = remember(actProgressList) {
        actProgressList.count { it.isCompleted && !it.isClaimed }
    }
    val milestonesListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var localSelectedTab by rememberSaveable { mutableIntStateOf(0) }
    val selectedTab = sessionState?.selectedTab?.coerceIn(0, 2) ?: localSelectedTab
    fun setSelectedTab(tabIndex: Int) {
        localSelectedTab = tabIndex
        onUpdateSession { it.copy(selectedTab = tabIndex) }
    }

    val tabLabels = listOf(
        if (claimableMilestonesCount > 0) "MILESTONES ($claimableMilestonesCount)" else "MILESTONES",
        if (claimableActsCount > 0) "CHALLENGES ($claimableActsCount)" else "CHALLENGES",
        "CRED SHOP",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("battle_pass_screen"),
    ) {
        // Compact Season Pass Header + Active Track Banner (138.dp height for maximum content viewport)
        Card(
            shape = com.example.ui.theme.ArcadePixelShapeSmall,
            border = BorderStroke(2.dp, viewedTrackId.accentColor.copy(alpha = 0.90f)),
            colors = CardDefaults.cardColors(containerColor = MetallicGunmetal),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.height(if (colorThemeSpec != null) 146.dp else 138.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.img_pixel_pass_banner),
                    contentDescription = "Season Pass HD Pixel Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                if (colorThemeSpec != null) {
                                    listOf(
                                        colorThemeSpec.gradientStart.copy(alpha = 0.88f),
                                        colorThemeSpec.gradientMid.copy(alpha = 0.93f),
                                        colorThemeSpec.gradientEnd.copy(alpha = 0.97f),
                                    )
                                } else {
                                    listOf(
                                        ObsidianVoid.copy(alpha = 0.68f),
                                        MetallicGunmetal.copy(alpha = 0.90f),
                                        ObsidianVoid.copy(alpha = 0.97f),
                                    )
                                },
                            ),
                        ),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Surface(
                                        color = viewedTrackId.accentColor,
                                        shape = RoundedCornerShape(5.dp),
                                    ) {
                                        Text(
                                            text = if (isViewingActiveTrack) "ACTIVE PASS" else "PREVIEW TRACK",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ObsidianVoid,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                    if (colorThemeSpec != null) {
                                        CanonicalResourceIcon(
                                            kind = CanonicalResourceKind.COLOR_CRYSTAL,
                                            gemColor = colorThemeSpec.gemColor,
                                            size = 15.dp,
                                            contentDescription = colorThemeSpec.gemColor.label,
                                        )
                                    }
                                    Text(
                                        text = viewedTrackId.title.uppercase(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = viewedTrackId.accentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = if (colorThemeSpec != null) {
                                        "${viewedTrackId.subtitle} • ${viewedTrackId.xpPerRank} XP/Rank"
                                    } else {
                                        viewedTrackId.subtitle
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MetallicSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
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
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                CanonicalResourceIcon(
                                    kind = CanonicalResourceKind.GRID_CREDS,
                                    size = 16.dp,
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

                    // Bottom Compact Track Progress & Next Milestone Meter
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (prestigeStatus.unlockedPrestigeRanks > 0) {
                                    "RANK ${BattlePassCatalog.MAX_BASE_RANK} + PRESTIGE ${prestigeStatus.unlockedPrestigeRanks} • $trackXp XP"
                                } else {
                                    "RANK $currentRank / ${BattlePassCatalog.MAX_BASE_RANK} • $trackXp / ${viewedTrackId.maxBaseXp} XP"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${progressSnapshot.claimedBaseCount}/${BattlePassCatalog.MAX_BASE_RANK} Claimed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MetallicSilver,
                            )
                        }

                        LinearProgressIndicator(
                            progress = {
                                (trackXp.toFloat() / viewedTrackId.maxBaseXp.toFloat()).coerceIn(0f, 1f)
                            },
                            color = viewedTrackId.accentColor,
                            trackColor = MetallicAlloy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .testTag("battle_pass_season_progress_bar"),
                        )

                        if (nextTierDef != null && nextTierProgress != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "NEXT: Rank ${nextTierDef.rank} — ${nextTierDef.title}",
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
                                text = "ALL ${BattlePassCatalog.MAX_BASE_RANK} RANKS UNLOCKED • ${progressSnapshot.remainingXpForNextTier} XP TO PRESTIGE ${progressSnapshot.nextTierLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DragonEmerald,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Compact Track Selector Strip + Single-Active-Pass Toggle + Prominent CLAIM ALL Button
        Surface(
            color = MetallicGunmetal,
            border = BorderStroke(1.dp, BorderSteel),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        seasonTracks.forEach { track ->
                            val isViewed = track == viewedTrackId
                            val isActiveXp = track == activeTrackId
                            FilterChip(
                                selected = isViewed,
                                onClick = { setViewedTrackId(track) },
                                leadingIcon = track.gemColor?.let { gemColor ->
                                    {
                                        CanonicalResourceIcon(
                                            kind = CanonicalResourceKind.COLOR_CRYSTAL,
                                            gemColor = gemColor,
                                            size = 13.dp,
                                            contentDescription = gemColor.label,
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = if (isActiveXp) "${track.shortLabel} ★" else track.shortLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = track.accentColor,
                                    selectedLabelColor = ObsidianVoid,
                                    containerColor = CommandDeck,
                                    labelColor = TextSecondary,
                                ),
                                modifier = Modifier.testTag("pass_track_chip_${track.id}"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Unobtrusive, naturally integrated Claim All pill
                    OutlinedButton(
                        onClick = { onClaimAllTrack(viewedTrackId) },
                        enabled = claimableMilestonesCount > 0,
                        border = BorderStroke(
                            1.dp,
                            if (claimableMilestonesCount > 0) DragonEmerald.copy(alpha = 0.85f) else BorderSteel.copy(alpha = 0.6f),
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (claimableMilestonesCount > 0) DragonEmerald.copy(alpha = 0.14f) else CommandDeck,
                            contentColor = if (claimableMilestonesCount > 0) DragonEmerald else TextSecondary,
                            disabledContainerColor = CommandDeck,
                            disabledContentColor = TextSecondary,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("pass_claim_all_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (claimableMilestonesCount > 0) {
                                "CLAIM ALL ($claimableMilestonesCount)"
                            } else {
                                "CLAIM ALL"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }

                if (!isViewingActiveTrack) {
                    OutlinedButton(
                        onClick = { onSetActivePass(viewedTrackId) },
                        border = BorderStroke(1.dp, viewedTrackId.accentColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = viewedTrackId.accentColor.copy(alpha = 0.14f),
                            contentColor = viewedTrackId.accentColor,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("activate_season_pass_${viewedTrackId.id}"),
                    ) {
                        Text(
                            text = "SET ${viewedTrackId.shortLabel.uppercase()} AS ACTIVE PASS (ROUTES ALL NEW XP HERE)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else {
                    Text(
                        text = "Active XP Track: ${activeTrackId.title} • Switch anytime without losing progress.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // 3-Blade Unified Navigation: MILESTONES | CHALLENGES | CRED SHOP
        val bladeIndices = listOf(0, 1, 2)
        EarthPrimeBladesContainer(
            items = bladeIndices,
            selectedIndex = selectedTab,
            onSelectIndex = { setSelectedTab(it) },
            compactChrome = true,
            showSelectorPills = true,
            pillTestTagFor = { idx -> "pass_tab_$idx" },
            testTagPrefix = "pass",
            styleFor = { idx ->
                battlePassBladeStyle(
                    tabIndex = idx,
                    tabLabel = tabLabels[idx],
                    trackId = viewedTrackId,
                    claimableMilestones = claimableMilestonesCount,
                    claimableActs = claimableActsCount,
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 6.dp, vertical = 4.dp),
        ) { idx, _, contentModifier ->
            Box(modifier = contentModifier) {
                when (idx) {
                    0 -> {
                        val quickJumps = listOf(1, 5, 15, 50, 100, 150, 200)
                        val headerItemCount = if (battlizerSelectionDef != null) 4 else 3
                LazyColumn(
                    state = milestonesListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("battle_pass_milestones_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (battlizerSelectionDef != null) {
                        item(key = "battlizer_finale_preview_${viewedTrackId.id}") {
                            BattlizerSelectionFinaleCard(
                                selectionDef = battlizerSelectionDef,
                                profile = profile,
                                isUnlocked = ColorSeasonPassCatalog.isSelectionUnlocked(profile, viewedTrackId),
                                claimedBattlizerId = ColorSeasonPassCatalog.claimedBattlizerFor(profile, viewedTrackId),
                                accentColor = viewedTrackId.accentColor,
                                onOpenSelection = { showBattlizerDialog = true },
                            )
                        }
                    }

                    item {
                        SeasonalEventPassProgressionBar(
                            snapshot = progressSnapshot,
                            onClaimRank = { r -> onClaimRank(r, viewedTrackId) },
                            onJumpToRank = { targetRank ->
                                coroutineScope.launch {
                                    val targetIndex = (targetRank + headerItemCount - 1)
                                        .coerceIn(headerItemCount, milestoneProgressList.size + headerItemCount - 1)
                                    milestonesListState.animateScrollToItem(index = targetIndex)
                                }
                            },
                        )
                    }

                    // Quick Jump Chips for navigating 200 Ranks fast
                    item(key = "quick_jump_bar") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            quickJumps.forEach { jumpRank ->
                                OutlinedButton(
                                    onClick = {
                                        coroutineScope.launch {
                                            val targetIdx = (jumpRank + headerItemCount - 1)
                                                .coerceIn(headerItemCount, milestoneProgressList.size + headerItemCount - 1)
                                            milestonesListState.animateScrollToItem(index = targetIdx)
                                        }
                                    },
                                    border = BorderStroke(1.dp, viewedTrackId.accentColor.copy(alpha = 0.7f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text("R$jumpRank", style = MaterialTheme.typography.labelSmall, color = MorphinGold, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Major Spotlight Milestone Roadmap Strip
                    item {
                        TierMilestoneRoadmapStrip(
                            milestones = milestoneProgressList.filter { (r, _) ->
                                r.rank in setOf(1, 5, 10, 15, 25, 50, 75, 100, 125, 150, 175, 200)
                            },
                            onSelectClaimable = { rank -> onClaimRank(rank, viewedTrackId) },
                        )
                    }

                    // 200 Rank Cards
                    items(milestoneProgressList, key = { (rankDef, _) -> "${viewedTrackId.id}_${rankDef.rank}" }) { (rankDef, tierProgress) ->
                        TierMilestoneCard(
                            rankDef = rankDef,
                            progress = tierProgress,
                            profile = profile,
                            onClaimRank = { onClaimRank(rankDef.rank, viewedTrackId) },
                            onEquipSuit = onEquipSuit,
                        )
                    }

                    item {
                        PrestigeCredBannerCard(
                            status = prestigeStatus,
                            onClaimPrestige = { onClaimPrestige(viewedTrackId) },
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
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "SEASON CHALLENGES: Complete Daily, Weekly, and Elite Challenges across Campaign, Battle Towers, Support Tactics, and Zord Hangar to advance your active Season Pass.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MetallicSilver,
                                    modifier = Modifier.weight(1f),
                                )
                                if (claimableActsCount > 0) {
                                    OutlinedButton(
                                        onClick = onClaimAllActs,
                                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.85f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = MorphinGold.copy(alpha = 0.14f),
                                            contentColor = MorphinGold,
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("claim_all_pass_acts_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "CLAIM ALL ($claimableActsCount)",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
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
                                        text = "GRID CRED EXCHANGE",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MorphinGold,
                                    )
                                    Text(
                                        text = "Exchange Grid Creds earned from Season Pass milestones for Alternate Suit Forms, Plates, Zord Coatings, Ability VFX, Shards, and Materials.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MetallicSilver,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    CanonicalResourceIcon(kind = CanonicalResourceKind.GRID_CREDS, size = 20.dp)
                                    Text(
                                        text = "${profile.gridCreds}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RangerYellow,
                                    )
                                }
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
    }

    if (showBattlizerDialog && battlizerSelectionDef != null) {
        BattlizerSelectionDialog(
            selectionDef = battlizerSelectionDef,
            isUnlocked = ColorSeasonPassCatalog.isSelectionUnlocked(profile, viewedTrackId),
            claimedBattlizerId = ColorSeasonPassCatalog.claimedBattlizerFor(profile, viewedTrackId),
            accentColor = viewedTrackId.accentColor,
            onSelectBattlizer = { battlizerId ->
                onClaimBattlizerSelection(viewedTrackId, battlizerId)
                showBattlizerDialog = false
            },
            onDismiss = { showBattlizerDialog = false },
        )
    }
}

private fun battlePassBladeStyle(
    tabIndex: Int,
    tabLabel: String,
    trackId: SeasonPassTrackId,
    claimableMilestones: Int,
    claimableActs: Int,
): EarthPrimeBladeStyle {
    return when (tabIndex) {
        0 -> EarthPrimeBladeStyle(
            tagSuffix = "milestones",
            verticalTabLabel = tabLabel,
            headerTitle = "${trackId.shortLabel} • Milestones",
            headerBadge = if (claimableMilestones > 0) "$claimableMilestones READY" else "200 RANKS",
            accentColor = trackId.accentColor,
            secondaryAccent = MorphinGold,
            bodyTopColor = Color(0xFF141B2B),
            bodyMidColor = Color(0xFF0E1420),
            bodyBottomColor = ObsidianVoid,
            hasAlertDot = claimableMilestones > 0,
        )
        1 -> EarthPrimeBladeStyle(
            tagSuffix = "challenges",
            verticalTabLabel = tabLabel,
            headerTitle = "Season Challenges",
            headerBadge = if (claimableActs > 0) "$claimableActs READY" else "MISSIONS",
            accentColor = CyberCyan,
            secondaryAccent = trackId.accentColor,
            bodyTopColor = Color(0xFF10202C),
            bodyMidColor = Color(0xFF0C1520),
            bodyBottomColor = ObsidianVoid,
            hasAlertDot = claimableActs > 0,
        )
        else -> EarthPrimeBladeStyle(
            tagSuffix = "cred_shop",
            verticalTabLabel = tabLabel,
            headerTitle = "Grid Cred Exchange",
            headerBadge = "PERMANENT",
            accentColor = MorphinGold,
            secondaryAccent = DragonEmerald,
            bodyTopColor = Color(0xFF1B1912),
            bodyMidColor = Color(0xFF121218),
            bodyBottomColor = ObsidianVoid,
        )
    }
}

@Composable
private fun BattlizerSelectionFinaleCard(
    selectionDef: BattlizerSelectionRewardDef,
    profile: PlayerProfile,
    isUnlocked: Boolean,
    claimedBattlizerId: String?,
    accentColor: Color,
    onOpenSelection: () -> Unit,
) {
    val implementedCount = selectionDef.implementedSlots.size
    val reservedCount = selectionDef.reservedCount
    Card(
        colors = CardDefaults.cardColors(containerColor = MetallicGunmetal),
        border = BorderStroke(
            width = if (isUnlocked && claimedBattlizerId == null) 2.dp else 1.2.dp,
            color = if (claimedBattlizerId != null) SuccessGreen else accentColor,
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("battlizer_finale_card_${selectionDef.trackId.id}"),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.16f),
                            ObsidianVoid.copy(alpha = 0.85f),
                        ),
                    ),
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stars,
                        contentDescription = "Final Battlizer Selection",
                        tint = accentColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = "RANK ${BattlePassCatalog.MAX_BASE_RANK} FINALE • ${selectionDef.title.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Exclusive Season Pass Acquisition • Choose 1 of 3 ${selectionDef.gemColor.label} Battlizers",
                            style = MaterialTheme.typography.labelSmall,
                            color = MetallicSilver,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Surface(
                    color = when {
                        claimedBattlizerId != null -> SuccessGreen.copy(alpha = 0.2f)
                        isUnlocked -> accentColor.copy(alpha = 0.22f)
                        else -> CommandDeck
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            claimedBattlizerId != null -> SuccessGreen
                            isUnlocked -> accentColor
                            else -> BorderSteel
                        },
                    ),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = when {
                            claimedBattlizerId != null -> "CLAIMED"
                            isUnlocked -> "UNLOCKED"
                            else -> "R200"
                        },
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            claimedBattlizerId != null -> SuccessGreen
                            isUnlocked -> accentColor
                            else -> TextSecondary
                        },
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                selectionDef.slots.forEach { slot ->
                    val isPicked = slot is BattlizerChoiceSlot.Implemented && slot.battlizerId == claimedBattlizerId
                    Surface(
                        color = if (isPicked) SuccessGreen.copy(alpha = 0.16f) else ObsidianVoid.copy(alpha = 0.85f),
                        border = BorderStroke(
                            1.dp,
                            when {
                                isPicked -> SuccessGreen
                                slot is BattlizerChoiceSlot.Implemented -> accentColor.copy(alpha = 0.8f)
                                else -> BorderSteel.copy(alpha = 0.7f)
                            },
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "SLOT ${slot.slotIndex}",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (slot is BattlizerChoiceSlot.Implemented) accentColor else MetallicSilver,
                            )
                            Text(
                                text = when (slot) {
                                    is BattlizerChoiceSlot.Implemented -> slot.title
                                    is BattlizerChoiceSlot.ReservedFuture -> "Reserved Slot"
                                },
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (slot is BattlizerChoiceSlot.Implemented) TextPrimary else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenSelection,
                border = BorderStroke(1.dp, accentColor),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = accentColor.copy(alpha = 0.14f),
                    contentColor = accentColor,
                ),
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_battlizer_selection_${selectionDef.trackId.id}"),
            ) {
                Text(
                    text = when {
                        claimedBattlizerId != null -> "VIEW CLAIMED BATTLIZER SELECTION"
                        isUnlocked && implementedCount > 0 -> "CHOOSE YOUR FINAL BATTLIZER (1 OF 3)"
                        else -> "INSPECT 3-CHOICE BATTLIZER VAULT ($implementedCount LIVE • $reservedCount RESERVED)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BattlizerSelectionDialog(
    selectionDef: BattlizerSelectionRewardDef,
    isUnlocked: Boolean,
    claimedBattlizerId: String?,
    accentColor: Color,
    onSelectBattlizer: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MetallicGunmetal,
        titleContentColor = accentColor,
        textContentColor = TextPrimary,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = selectionDef.title.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                )
                Text(
                    text = "Rank ${BattlePassCatalog.MAX_BASE_RANK} Exclusive Reward • Choose 1 of 3",
                    style = MaterialTheme.typography.labelSmall,
                    color = MetallicSilver,
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("battlizer_selection_dialog_${selectionDef.trackId.id}"),
            ) {
                Text(
                    text = selectionDef.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )

                selectionDef.slots.forEach { slot ->
                    val isClaimedSlot = slot is BattlizerChoiceSlot.Implemented && slot.battlizerId == claimedBattlizerId
                    val canSelect = isUnlocked && claimedBattlizerId == null && slot is BattlizerChoiceSlot.Implemented
                    Surface(
                        color = when {
                            isClaimedSlot -> SuccessGreen.copy(alpha = 0.16f)
                            slot is BattlizerChoiceSlot.Implemented -> CommandDeck
                            else -> ObsidianVoid.copy(alpha = 0.85f)
                        },
                        border = BorderStroke(
                            1.2.dp,
                            when {
                                isClaimedSlot -> SuccessGreen
                                slot is BattlizerChoiceSlot.Implemented -> accentColor
                                else -> BorderSteel
                            },
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("battlizer_choice_slot_${selectionDef.trackId.id}_${slot.slotIndex}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "CHOICE ${slot.slotIndex}: ${slot.title}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (slot is BattlizerChoiceSlot.Implemented) accentColor else TextSecondary,
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    color = if (slot is BattlizerChoiceSlot.Implemented) accentColor.copy(alpha = 0.18f) else SteelSurface,
                                    shape = RoundedCornerShape(5.dp),
                                ) {
                                    Text(
                                        text = when {
                                            isClaimedSlot -> "SELECTED"
                                            slot is BattlizerChoiceSlot.Implemented -> "AVAILABLE"
                                            else -> "RESERVED"
                                        },
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = when {
                                            isClaimedSlot -> SuccessGreen
                                            slot is BattlizerChoiceSlot.Implemented -> accentColor
                                            else -> MetallicSilver
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = slot.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MetallicSilver,
                            )
                            if (slot is BattlizerChoiceSlot.Implemented) {
                                Button(
                                    onClick = { onSelectBattlizer(slot.battlizerId) },
                                    enabled = canSelect,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accentColor,
                                        contentColor = ObsidianVoid,
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("select_battlizer_${slot.battlizerId}"),
                                ) {
                                    Text(
                                        text = when {
                                            isClaimedSlot -> "CLAIMED"
                                            !isUnlocked -> "REACH RANK ${BattlePassCatalog.MAX_BASE_RANK} TO SELECT"
                                            claimedBattlizerId != null -> "SELECTION COMPLETED"
                                            else -> "SELECT ${slot.title.uppercase()}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("close_battlizer_dialog_button"),
            ) {
                Text("CLOSE", color = MorphinGold, fontWeight = FontWeight.ExtraBold)
            }
        },
    )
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
                    text = "KEY MILESTONE NODES (1–${BattlePassCatalog.MAX_BASE_RANK})",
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
                                .size(width = 54.dp, height = 52.dp)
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
                                        contentDescription = "Rank ${rankDef.rank} claimed",
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(16.dp),
                                    )
                                } else {
                                    Text(
                                        text = "R${rankDef.rank}",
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
            width = if (progress.isClaimable || rankDef.category == PassRewardCategory.SUIT_FORM || rankDef.unlockRangerId != null || rankDef.unlockZordId != null) 1.5.dp else 1.dp,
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
                            text = "RANK ${rankDef.rank}",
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PassRewardThumbnail(
                    category = rankDef.category,
                    accent = accent,
                    size = 46.dp,
                    unlockRangerId = rankDef.unlockRangerId,
                    shardTargetId = rankDef.shardTargetId,
                    isZordShard = rankDef.isZordShard,
                    suitFormId = rankDef.suitFormId,
                    rankDef = rankDef,
                )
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
                        color = MetallicSilver,
                    )
                }
            }

            if (rewardChips.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rewardChips.forEach { (chipLabel, chipColor) ->
                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, chipColor.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = chipLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = chipColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "RANK PROGRESS (${progress.earnedInTierXp}/${progress.tierSpanXp} XP)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MetallicSilver,
                    )
                    Text(
                        text = "${(progress.progressFraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (progress.isUnlocked) SuccessGreen else MorphinGold,
                    )
                }
                LinearProgressIndicator(
                    progress = { progress.progressFraction },
                    color = when {
                        progress.isClaimed -> SuccessGreen
                        progress.isUnlocked -> MorphinGold
                        else -> accent
                    },
                    trackColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    progress.isClaimed -> {
                        Surface(
                            color = SuccessGreen.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.5f)),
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
                                    text = "RANK ${rankDef.rank} CLAIMED",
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
                                text = "CLAIM RANK ${rankDef.rank} REWARD",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    else -> {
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
                                    text = "REQUIRES ${rankDef.requiredXp} XP IN THIS TRACK",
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
    if (rankDef.morphinCrystals > 0) chips += "+${rankDef.morphinCrystals} Morphin Crystals" to DragonEmerald
    if (rankDef.supplyKeys > 0) chips += "+${rankDef.supplyKeys} Supply Keys" to RangerCrimson
    if (rankDef.upgradeCores > 0) chips += "+${rankDef.upgradeCores} Upgrade Cores" to MetallicSilver
    if (rankDef.zordAlloys > 0) chips += "+${rankDef.zordAlloys} X-A Alloys" to MetallicSilver
    if (rankDef.materialX > 0) chips += "+${rankDef.materialX} Zord Mat X" to CyberCyan
    if (rankDef.materialY > 0) chips += "+${rankDef.materialY} Zord Mat Y" to DragonEmerald
    if (rankDef.materialZ > 0) chips += "+${rankDef.materialZ} Zord Mat Z" to MorphinGold
    if (rankDef.gemColor != null && rankDef.gemAmount > 0) {
        chips += "+${rankDef.gemAmount} ${rankDef.gemColor.label} (${rankDef.gemTier?.label ?: ""})" to rankDef.gemColor.accent
    }
    if (!rankDef.shardTargetId.isNullOrBlank() && rankDef.shardAmount > 0) {
        val targetName = if (rankDef.isZordShard) {
            GameCatalog.getZord(rankDef.shardTargetId)?.name ?: rankDef.shardTargetId
        } else {
            GameCatalog.getRanger(rankDef.shardTargetId)?.name ?: rankDef.shardTargetId
        }
        chips += "+${rankDef.shardAmount} $targetName Shards" to if (rankDef.isZordShard) RangerCrimson else DragonEmerald
    }
    rankDef.unlockRangerId?.let { rId ->
        val rName = GameCatalog.getRanger(rId)?.name ?: rId
        chips += "UNLOCK RANGER: $rName (Base Lv.1)" to MorphinGold
    }
    rankDef.unlockZordId?.let { zId ->
        val zName = GameCatalog.getZord(zId)?.name ?: zId
        chips += "UNLOCK ZORD: $zName (Base Lv.1)" to MorphinGold
    }
    rankDef.cosmeticId?.let { cId ->
        val cName = ProfileCatalog.getCosmetic(cId)?.name ?: ProfileCatalog.plates.find { it.id == cId }?.name ?: cId
        chips += "COSMETIC: $cName" to CyberCyan
    }
    BattlePassCatalog.getSuitForm(rankDef.suitFormId)?.let { suit ->
        chips += "ALT SUIT: ${suit.statSummary()}" to MorphinGold
    }
    return chips
}
