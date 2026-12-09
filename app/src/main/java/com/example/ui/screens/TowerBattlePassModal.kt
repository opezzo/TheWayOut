package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.FreePassRankDef
import com.example.model.GameCatalog
import com.example.model.PlayerProfile
import com.example.model.SeasonPassTrackId
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Embedded Battle Pass Banner placed directly inside its associated Battle Tower Blade
 * (Standard Tower -> Standard Tower Battle Pass; Advanced Tower -> Advanced Tower Battle Pass).
 */
@Composable
fun TowerEmbeddedBattlePassBanner(
    trackId: SeasonPassTrackId,
    profile: PlayerProfile,
    onOpenBattlePass: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snapshot = remember(profile, trackId) {
        BattlePassCatalog.computeProgressSnapshot(profile, trackId)
    }
    val claimableCount = remember(profile, trackId) {
        BattlePassCatalog.countClaimableRewardsForTrackOnly(profile, trackId)
    }
    val capstoneRanger = remember(trackId) {
        trackId.capstoneRangerId?.let { GameCatalog.getRanger(it) }
    }
    val accent = trackId.accentColor

    Surface(
        onClick = onOpenBattlePass,
        color = ObsidianVoid.copy(alpha = 0.86f),
        border = BorderStroke(
            width = if (claimableCount > 0) 1.6.dp else 1.2.dp,
            color = if (claimableCount > 0) SuccessGreen else accent.copy(alpha = 0.82f),
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tower_battle_pass_banner_${trackId.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accent.copy(alpha = 0.22f),
                            ObsidianVoid.copy(alpha = 0.90f),
                            accent.copy(alpha = 0.14f),
                        ),
                    ),
                )
                .padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (capstoneRanger != null) {
                RangerPortraitThumbnail(
                    rangerId = capstoneRanger.id,
                    rangerName = capstoneRanger.name,
                    accentColor = accent,
                    size = 36.dp,
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.MilitaryTech,
                    contentDescription = trackId.title,
                    tint = accent,
                    modifier = Modifier.size(30.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = trackId.title.uppercase(),
                        fontFamily = PixelifySansFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        color = if (claimableCount > 0) SuccessGreen else accent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(5.dp),
                    ) {
                        Text(
                            text = if (claimableCount > 0) "$claimableCount READY" else "RK ${snapshot.baseRank}/200",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (claimableCount > 0) ObsidianVoid else accent,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { snapshot.seasonProgressFraction.coerceIn(0.03f, 1f) },
                    color = if (claimableCount > 0) SuccessGreen else accent,
                    trackColor = CommandDeck,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                )

                Text(
                    text = "Rank 200: ${capstoneRanger?.name ?: "Capstone"} • ${snapshot.currentXp} XP • Tap to View & Claim",
                    fontSize = 8.5.sp,
                    color = MetallicSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Full Tower Battle Pass Modal launched directly from a Tower Blade's embedded Battle Pass banner.
 * Preserves 100% of Standard Tower Battle Pass & Advanced Tower Battle Pass rewards, Prestige Creds,
 * Rank 150 Alternate Suit, and Rank 200 Ranger unlocks (`jungle_purple`, `zeo_gold`).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TowerBattlePassModal(
    trackId: SeasonPassTrackId,
    profile: PlayerProfile,
    onClaimRank: (Int, SeasonPassTrackId) -> Unit,
    onClaimPrestige: (SeasonPassTrackId) -> Unit,
    onClaimAll: (SeasonPassTrackId) -> Unit,
    onEquipSuit: (String, String) -> Unit,
    onDismiss: () -> Unit,
    towerId: BattleTowerId? = trackId.associatedTowerId,
    onClaimTowerMilestone: (BattleTowerId, Int) -> Unit = { _, _ -> },
) {
    val snapshot = remember(profile, trackId) {
        BattlePassCatalog.computeProgressSnapshot(profile, trackId)
    }
    val allRanks = remember(trackId) { BattlePassCatalog.ranksForTrack(trackId) }
    val prestigeStatus = remember(snapshot.currentXp, profile.claimedPassTiers, trackId) {
        BattlePassCatalog.prestigeStatus(snapshot.currentXp, profile.claimedPassTiers, trackId)
    }
    val claimableCount = remember(profile, trackId) {
        BattlePassCatalog.countClaimableRewardsForTrackOnly(profile, trackId)
    }
    val capstoneRanger = remember(trackId) {
        trackId.capstoneRangerId?.let { GameCatalog.getRanger(it) }
    }
    val towerMilestones = remember(towerId) {
        if (towerId != null) BattleTowerCatalog.milestones.filter { it.towerId == towerId } else emptyList()
    }
    val towerSnapshot = remember(profile.towerProgress, towerId) {
        towerId?.let { BattleTowerCatalog.snapshotFor(profile, it) }
    }
    val claimableMilestonesCount = remember(towerMilestones, towerSnapshot, profile.claimedTowerMilestones) {
        val highest = towerSnapshot?.highestFloor ?: 0
        towerMilestones.count { highest >= it.floor && it.milestoneKey !in profile.claimedTowerMilestones }
    }
    // 0 = Reward Track, 1 = Tower Floor Milestones
    var activeModalTab by remember(trackId) { mutableIntStateOf(0) }
    // 4 clean 50-rank pages (1-50, 51-100, 101-150, 151-200)
    var selectedRange by remember(trackId) {
        mutableIntStateOf(((snapshot.baseRank.coerceAtLeast(1) - 1) / 50).coerceIn(0, 3))
    }
    val visibleRanks = remember(allRanks, selectedRange) {
        val start = selectedRange * 50
        val end = (start + 50).coerceAtMost(allRanks.size)
        allRanks.subList(start, end)
    }
    val accent = trackId.accentColor

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = ObsidianVoid,
            border = BorderStroke(1.8.dp, accent),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxSize(0.90f)
                .testTag("tower_battle_pass_modal_${trackId.id}"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header with Pass Name + Capstone Artwork
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (capstoneRanger != null) {
                            RangerPortraitThumbnail(
                                rangerId = capstoneRanger.id,
                                rangerName = capstoneRanger.name,
                                accentColor = accent,
                                size = 44.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.MilitaryTech,
                                contentDescription = trackId.title,
                                tint = accent,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = trackId.title.uppercase(),
                                fontFamily = PixelifySansFamily,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = trackId.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MetallicSilver,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_tower_battle_pass_modal"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close Tower Battle Pass",
                            tint = TextPrimary,
                        )
                    }
                }

                // Progress Summary + Claim All
                Surface(
                    color = SteelSurface,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "RANK ${snapshot.baseRank} / ${BattlePassCatalog.MAX_BASE_RANK}" +
                                    if (snapshot.prestigeRanks > 0) " (+${snapshot.prestigeRanks} PRESTIGE)" else "",
                                fontFamily = PixelifySansFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                            )
                            Text(
                                text = "${snapshot.currentXp} XP",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { snapshot.seasonProgressFraction },
                            color = accent,
                            trackColor = ObsidianVoid,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Climb ${trackId.associatedTowerId?.title ?: "this Tower"} to earn Battle Pass XP automatically.",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                modifier = Modifier.weight(1f),
                            )
                            if (claimableCount > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { onClaimAll(trackId) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SuccessGreen,
                                        contentColor = ObsidianVoid,
                                    ),
                                    shape = RoundedCornerShape(9.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("tower_pass_claim_all_${trackId.id}"),
                                ) {
                                    Text(
                                        text = "CLAIM ALL ($claimableCount)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }

                // Modal Section Switcher: Reward Track vs Tower Floor Milestones
                if (towerId != null && towerMilestones.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = activeModalTab == 0,
                            onClick = { activeModalTab = 0 },
                            label = {
                                Text(
                                    text = if (claimableCount > 0) "REWARD TRACK ($claimableCount)" else "REWARD TRACK",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent,
                                selectedLabelColor = ObsidianVoid,
                                containerColor = SteelSurface,
                                labelColor = TextPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("tower_pass_tab_track_${trackId.id}"),
                        )
                        FilterChip(
                            selected = activeModalTab == 1,
                            onClick = { activeModalTab = 1 },
                            label = {
                                Text(
                                    text = if (claimableMilestonesCount > 0) "FLOOR MILESTONES ($claimableMilestonesCount)" else "FLOOR MILESTONES",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MorphinGold,
                                selectedLabelColor = ObsidianVoid,
                                containerColor = SteelSurface,
                                labelColor = TextPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("tower_pass_tab_milestones_${trackId.id}"),
                        )
                    }
                }

                if (activeModalTab == 0 || towerId == null || towerMilestones.isEmpty()) {
                    // 50-Rank Range Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf("1–50", "51–100", "101–150", "151–200").forEachIndexed { idx, label ->
                            val selected = selectedRange == idx
                            FilterChip(
                                selected = selected,
                                onClick = { selectedRange = idx },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent,
                                    selectedLabelColor = ObsidianVoid,
                                    containerColor = SteelSurface,
                                    labelColor = TextPrimary,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Prestige Card if Rank 200 reached
                    if (snapshot.isPrestigeActive) {
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.2.dp, MorphinGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "PRESTIGE GRID CREDS (+${prestigeStatus.credRewardPerRank}/RANK)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MorphinGold,
                                    )
                                    Text(
                                        text = "Unlocked Prestige Ranks: ${prestigeStatus.unlockedPrestigeRanks}",
                                        fontSize = 10.sp,
                                        color = MetallicSilver,
                                    )
                                }
                                if (prestigeStatus.nextClaimableRank != null) {
                                    Button(
                                        onClick = { onClaimPrestige(trackId) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MorphinGold,
                                            contentColor = ObsidianVoid,
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("tower_pass_claim_prestige_${trackId.id}"),
                                    ) {
                                        Text("CLAIM +25", fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Rank List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(visibleRanks, key = { it.rank }) { rankDef ->
                            TowerPassRankRow(
                                trackId = trackId,
                                rankDef = rankDef,
                                currentXp = snapshot.currentXp,
                                profile = profile,
                                accent = accent,
                                onClaim = { onClaimRank(rankDef.rank, trackId) },
                                onEquipSuit = onEquipSuit,
                            )
                        }
                    }
                } else {
                    // Tower Floor Milestones List — secure individual claiming (zero auto-grants)
                    val highestFloor = towerSnapshot?.highestFloor ?: 0
                    Text(
                        text = "${towerId.title.uppercase()} • HIGHEST FLOOR CLEARED: $highestFloor / ${towerId.maxFloor}",
                        fontFamily = PixelifySansFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan,
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("tower_pass_milestones_list_${trackId.id}"),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(towerMilestones, key = { it.milestoneKey }) { milestone ->
                            val claimed = milestone.milestoneKey in profile.claimedTowerMilestones
                            val unlocked = highestFloor >= milestone.floor
                            val claimable = unlocked && !claimed
                            val progressFraction = (highestFloor.toFloat() / milestone.floor.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                                border = BorderStroke(
                                    width = if (claimable) 1.5.dp else 1.dp,
                                    color = when {
                                        claimed -> SuccessGreen.copy(alpha = 0.7f)
                                        claimable -> MorphinGold
                                        else -> BorderSteel
                                    },
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("tower_pass_milestone_${towerId.key}_${milestone.floor}"),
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
                                            text = milestone.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (claimed) SuccessGreen else TextPrimary,
                                        )
                                        Text(
                                            text = "Floor ${highestFloor.coerceAtMost(milestone.floor)} / ${milestone.floor}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (unlocked) MorphinGold else TextSecondary,
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { progressFraction },
                                        color = if (claimed) SuccessGreen else MorphinGold,
                                        trackColor = ObsidianVoid,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        if (milestone.coins > 0) {
                                            TowerPassMiniTag("+${milestone.coins} Power Coins", MorphinGold, CanonicalResourceKind.POWER_COINS)
                                        }
                                        if (milestone.morphinCrystals > 0) {
                                            TowerPassMiniTag("+${milestone.morphinCrystals} Morphin Crystals", CyberCyan, CanonicalResourceKind.MORPHIN_CRYSTALS)
                                        }
                                        if (milestone.gridCreds > 0) {
                                            TowerPassMiniTag("+${milestone.gridCreds} Grid Creds", MorphinGold, CanonicalResourceKind.GRID_CREDS)
                                        }
                                        if (milestone.xazordAlloys > 0) {
                                            TowerPassMiniTag("+${milestone.xazordAlloys} Zord Alloy", MorphinGold, CanonicalResourceKind.ZORD_ALLOY_XA)
                                        }
                                        if (milestone.shardAmount > 0 && !milestone.shardRangerId.isNullOrBlank()) {
                                            val rName = GameCatalog.getRanger(milestone.shardRangerId)?.name ?: "Ranger"
                                            TowerPassMiniTag("+${milestone.shardAmount} $rName Shards", DragonEmerald, CanonicalResourceKind.RANGER_SHARD)
                                        }
                                    }
                                    when {
                                        claimed -> {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = "Claimed", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                                Text("MILESTONE CLAIMED", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = SuccessGreen)
                                            }
                                        }
                                        claimable -> {
                                            Button(
                                                onClick = { onClaimTowerMilestone(towerId, milestone.floor) },
                                                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("claim_tower_pass_milestone_${towerId.key}_${milestone.floor}"),
                                            ) {
                                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("CLAIM FLOOR ${milestone.floor} MILESTONE", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                            }
                                        }
                                        else -> {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            ) {
                                                Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = TextSecondary, modifier = Modifier.size(14.dp))
                                                Text(
                                                    text = "Clear Floor ${milestone.floor} to unlock",
                                                    fontSize = 10.sp,
                                                    color = TextSecondary,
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
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TowerPassRankRow(
    trackId: SeasonPassTrackId,
    rankDef: FreePassRankDef,
    currentXp: Long,
    profile: PlayerProfile,
    accent: Color,
    onClaim: () -> Unit,
    onEquipSuit: (String, String) -> Unit,
) {
    val unlocked = currentXp >= rankDef.requiredXp.toLong()
    val claimed = trackId.rankClaimKey(rankDef.rank) in profile.claimedPassTiers
    val claimable = unlocked && !claimed
    val suitDef = BattlePassCatalog.getSuitForm(rankDef.suitFormId)
    val suitUnlocked = suitDef != null && suitDef.id in profile.unlockedSuitIds
    val suitEquipped = suitDef != null && profile.equippedSuits[suitDef.rangerId] == suitDef.id

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = if (claimable || rankDef.rank % 50 == 0) 1.4.dp else 1.dp,
            color = when {
                claimed -> SuccessGreen.copy(alpha = 0.6f)
                claimable -> MorphinGold
                rankDef.rank == 200 -> accent
                else -> BorderSteel
            },
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tower_pass_rank_${trackId.id}_${rankDef.rank}"),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        color = if (unlocked) accent else CommandDeck,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "RK ${rankDef.rank}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (unlocked) ObsidianVoid else MetallicSilver,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                    Text(
                        text = rankDef.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text = rankDef.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MetallicSilver,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (rankDef.powerCoins > 0) TowerPassMiniTag("+${rankDef.powerCoins} Power Coins", MorphinGold, CanonicalResourceKind.POWER_COINS)
                if (rankDef.morphinCrystals > 0) TowerPassMiniTag("+${rankDef.morphinCrystals} Morphin Crystals", CyberCyan, CanonicalResourceKind.MORPHIN_CRYSTALS)
                if (rankDef.gridCreds > 0) TowerPassMiniTag("+${rankDef.gridCreds} Grid Creds", MorphinGold, CanonicalResourceKind.GRID_CREDS)
                if (rankDef.gemColor != null && rankDef.gemTier != null && rankDef.gemAmount > 0) {
                    TowerPassMiniTag("+${rankDef.gemAmount} ${rankDef.gemColor.label} ${rankDef.gemTier.shortLabel}", rankDef.gemColor.accent, CanonicalResourceKind.COLOR_CRYSTAL, rankDef.gemColor)
                }
                if (rankDef.shardAmount > 0) TowerPassMiniTag("+${rankDef.shardAmount} Ranger Shards", DragonEmerald, CanonicalResourceKind.RANGER_SHARD)
                if (!rankDef.unlockRangerId.isNullOrBlank()) TowerPassMiniTag("RANGER UNLOCK", MorphinGold, CanonicalResourceKind.RANGER_SHARD)
                if (!rankDef.unlockZordId.isNullOrBlank()) TowerPassMiniTag("ZORD UNLOCK", MorphinGold, CanonicalResourceKind.ZORD_SHARD)
                if (!rankDef.suitFormId.isNullOrBlank()) {
                    val sForm = BattlePassCatalog.getSuitForm(rankDef.suitFormId)
                    if (sForm?.isModeChangeForm == true) {
                        TowerPassMiniTag("MODE CHANGE", CyberCyan, CanonicalResourceKind.COSMETIC)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    claimed -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Claimed", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            Text("CLAIMED", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = SuccessGreen)
                        }
                    }
                    claimable -> {
                        Button(
                            onClick = onClaim,
                            colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("tower_pass_claim_rank_${trackId.id}_${rankDef.rank}"),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("CLAIM RANK ${rankDef.rank}", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        }
                    }
                    else -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = TextSecondary, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Requires ${rankDef.requiredXp} Tower Pass XP",
                                fontSize = 10.sp,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TowerPassMiniTag(
    text: String,
    color: Color,
    kind: CanonicalResourceKind? = null,
    gemColor: com.example.model.GemColor? = null,
) {
    Surface(
        color = ObsidianVoid,
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            if (kind != null) {
                CanonicalResourceIcon(kind = kind, gemColor = gemColor, size = 12.dp)
            }
            Text(
                text = text,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = color,
            )
        }
    }
}
