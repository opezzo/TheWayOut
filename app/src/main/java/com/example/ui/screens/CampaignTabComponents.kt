package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArchetypeCatalog
import com.example.model.CampaignCatalog
import com.example.model.CampaignChapterDef
import com.example.model.CampaignMissionDef
import com.example.model.CampaignOpponentDef
import com.example.model.ChapterStarChestDef
import com.example.model.GameCatalog
import com.example.model.MissionDef
import com.example.model.OpponentTier
import com.example.ui.components.EnemyArchetypePreviewRow
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

@Composable
fun CampaignHubTab(
    data: GameDashboardData,
    onLaunchMission: (MissionDef) -> Unit,
    onClaimChapterChest: (String) -> Unit,
) {
    CampaignScreen(
        data = data,
        onLaunchMission = onLaunchMission,
        onClaimChapterChest = onClaimChapterChest,
    )
}

@Composable
internal fun CampaignOverviewBanner(
    totalStars: Int,
    maxStars: Int,
    unlockedChapters: Int,
    totalChapters: Int,
) {
    val progress = (totalStars.toFloat() / maxStars.coerceAtLeast(1)).coerceIn(0f, 1f)
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, MorphinGold.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campaign_overview_banner"),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(CommandDeck, SteelSurface, SteelElevated),
                    ),
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RANGER UNIVERSE CAMPAIGN",
                        style = MaterialTheme.typography.labelLarge,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Chapters Unlocked: $unlockedChapters / $totalChapters",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, MorphinGold),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Total campaign stars",
                            tint = MorphinGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "$totalStars / $maxStars",
                            style = MaterialTheme.typography.labelLarge,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = MorphinGold,
                trackColor = ObsidianVoid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )

            Text(
                text = "STAR RATINGS: 1★ Clear • 2★ Minimal Loss (+15%) • 3★ Full Squad ≥50% HP (+30% & Mastery Bonus)",
                style = MaterialTheme.typography.labelSmall,
                color = MetallicSilver,
                fontSize = 10.sp,
            )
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
    val borderColor = when {
        isSelected -> MorphinGold
        hasClaimableChest -> DragonEmerald
        isUnlocked -> BorderSteel
        else -> BorderSteel.copy(alpha = 0.45f)
    }

    Surface(
        color = if (isSelected) SteelElevated else SteelSurface,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(172.dp)
            .heightIn(min = 94.dp)
            .clickable(onClick = onSelect)
            .testTag("campaign_chapter_${chapter.id}"),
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
                Surface(
                    color = if (isUnlocked) chapter.accentColor.copy(alpha = 0.22f) else ObsidianVoid,
                    shape = RoundedCornerShape(5.dp),
                ) {
                    Text(
                        text = "CH. 0${chapter.chapterNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isUnlocked) chapter.accentColor else TextMuted,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                if (!isUnlocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Chapter locked",
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp),
                    )
                } else if (hasClaimableChest) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = "Reward chest ready",
                        tint = MorphinGold,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isUnlocked) TextPrimary else TextMuted,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = chapter.eraLabel,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = if (isSelected) MorphinGold else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (earnedStars > 0) MorphinGold else TextMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "$earnedStars / ${chapter.maxStars}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (earnedStars >= chapter.maxStars) DragonEmerald else TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (!isUnlocked) {
                    Text(
                        text = "NEED ${chapter.requiredPreviousStars}★",
                        fontSize = 9.sp,
                        color = RangerCrimson,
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
) {
    val starProgress = (earnedStars.toFloat() / chapter.maxStars.coerceAtLeast(1)).coerceIn(0f, 1f)
    Card(
        colors = CardDefaults.cardColors(containerColor = CommandDeck),
        border = BorderStroke(1.5.dp, if (isUnlocked) chapter.accentColor.copy(alpha = 0.75f) else BorderSteel),
        shape = RoundedCornerShape(16.dp),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CHAPTER ${chapter.chapterNumber} • ${chapter.eraLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Foe Faction: ${chapter.villainFaction}",
                        style = MaterialTheme.typography.labelSmall,
                        color = chapter.accentColor,
                    )
                }
                Surface(
                    color = SteelSurface,
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "$earnedStars / ${chapter.maxStars} ★",
                        style = MaterialTheme.typography.labelLarge,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            Text(
                text = chapter.synopsis,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            if (!isUnlocked) {
                Surface(
                    color = RangerCrimson.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, RangerCrimson),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = RangerCrimson, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Chapter Locked — Earn ${chapter.requiredPreviousStars}★ across the Campaign or defeat Chapter ${chapter.chapterNumber - 1}'s Boss to unlock.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "CHAPTER STAR MILESTONE REWARDS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MetallicSilver,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${(starProgress * 100).toInt()}% MASTERED",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                    )
                }
                LinearProgressIndicator(
                    progress = { starProgress },
                    color = MorphinGold,
                    trackColor = ObsidianVoid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    chapter.starChests.forEach { chest ->
                        val isClaimed = chest.id in claimedChests
                        ChapterStarChestTile(
                            chest = chest,
                            isClaimed = isClaimed,
                            isClaimable = !isClaimed && earnedStars >= chest.requiredStars,
                            onClaim = { onClaimChest(chest.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterStarChestTile(
    chest: ChapterStarChestDef,
    isClaimed: Boolean,
    isClaimable: Boolean,
    onClaim: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = when {
        isClaimed -> DragonEmerald
        isClaimable -> MorphinGold
        else -> BorderSteel.copy(alpha = 0.6f)
    }
    val shardTargetName = if (chest.isZordShard) {
        GameCatalog.getZord(chest.shardTargetId)?.name ?: "Zord"
    } else {
        GameCatalog.getRanger(chest.shardTargetId)?.name ?: "Ranger"
    }

    Surface(
        color = if (isClaimable) SteelElevated else SteelSurface,
        border = BorderStroke(if (isClaimable) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .heightIn(min = 104.dp)
            .then(
                if (isClaimable) {
                    Modifier
                        .clickable(onClick = onClaim)
                        .testTag("claim_chapter_chest_${chest.id}")
                } else {
                    Modifier.testTag("chapter_chest_${chest.id}")
                },
            ),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = when {
                        isClaimed -> Icons.Filled.CheckCircle
                        isClaimable -> Icons.Filled.CardGiftcard
                        else -> Icons.Filled.Lock
                    },
                    contentDescription = chest.title,
                    tint = when {
                        isClaimed -> SuccessGreen
                        isClaimable -> MorphinGold
                        else -> TextMuted
                    },
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "${chest.requiredStars}★",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isClaimable || isClaimed) MorphinGold else TextSecondary,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Text(
                text = "${chest.powerCoins}C • ${chest.morphinCrystals}♦",
                fontSize = 9.sp,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(
                text = "+${chest.shardAmount} ${shardTargetName.substringBefore(' ')}",
                fontSize = 9.sp,
                color = DragonEmerald,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Surface(
                color = when {
                    isClaimed -> DragonEmerald.copy(alpha = 0.2f)
                    isClaimable -> MorphinGold
                    else -> ObsidianVoid
                },
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = when {
                        isClaimed -> "CLAIMED"
                        isClaimable -> "CLAIM"
                        else -> "LOCKED"
                    },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = when {
                        isClaimed -> DragonEmerald
                        isClaimable -> ObsidianVoid
                        else -> TextMuted
                    },
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .align(Alignment.CenterHorizontally),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CampaignMissionCard(
    mission: CampaignMissionDef,
    earnedStars: Int,
    isUnlocked: Boolean,
    chapterUnlocked: Boolean,
    requiredStarsForChapter: Int,
    previousMissionCode: String?,
    onDeploy: () -> Unit,
) {
    val accent = when {
        !isUnlocked -> BorderSteel
        mission.giantBoss != null -> RangerCrimson
        mission.hasBoss -> MorphinGold
        else -> DragonEmerald
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) SteelSurface else SteelSurface.copy(alpha = 0.6f),
        ),
        border = BorderStroke(if (mission.hasBoss && isUnlocked) 1.5.dp else 1.dp, accent.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("campaign_mission_card_${mission.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            // Top Row: Stage Code + Boss/Stage Tag + 3-Star Rating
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
                        color = if (isUnlocked) MorphinGold else BorderSteel,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "STAGE ${mission.missionCode}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = ObsidianVoid,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                    Surface(
                        color = accent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = when {
                                mission.giantBoss != null -> "BOSS + MEGAZORD"
                                mission.hasBoss -> "BOSS BATTLE"
                                else -> "CAMPAIGN"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }

                // Earned Star Rating (0-3)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    (1..3).forEach { idx ->
                        val filled = idx <= earnedStars
                        Icon(
                            imageVector = if (filled) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = "Mission star $idx",
                            tint = if (filled) MorphinGold else TextMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Title + Recommended Power
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = mission.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isUnlocked) TextPrimary else TextMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "REC PWR ${mission.recommendedPower}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MorphinGold,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = mission.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            // Opponent Roster with Explicit Tier Badges & Archetype Previews
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "OPPONENT FORCES",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MetallicSilver,
                    fontWeight = FontWeight.Bold,
                )
                val foeArchetypes = remember(mission.id) {
                    mission.allDisplayedOpponents.map { foe ->
                        ArchetypeCatalog.profileForEnemy(foe.id, foe.name, foe.tier)
                    }
                }
                val hasPhaseBoss = remember(mission.id) {
                    mission.allDisplayedOpponents.any { foe ->
                        ArchetypeCatalog.isSpecialPhaseBoss(foe.id, foe.name)
                    }
                }
                EnemyArchetypePreviewRow(
                    profiles = foeArchetypes,
                    hasSpecialPhaseBoss = hasPhaseBoss,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    mission.allDisplayedOpponents.forEach { foe ->
                        OpponentTierChip(opponent = foe)
                    }
                }
            }

            // Rewards & First-Time 3-Star Mastery Bonus
            val rewardTarget = if (mission.isZordShardReward) {
                GameCatalog.getZord(mission.rewardShardTargetId)?.name ?: "Zord"
            } else {
                GameCatalog.getRanger(mission.rewardShardTargetId)?.name ?: "Ranger"
            }
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, BorderSteel.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "Clear Rewards: ${mission.rewardCoins} Coins • ${mission.rewardCrystals} Crystals • ${mission.rewardShardAmount}x $rewardTarget Shards",
                        style = MaterialTheme.typography.labelSmall,
                        color = DragonEmerald,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = if (earnedStars >= 3) Icons.Filled.CheckCircle else Icons.Filled.MilitaryTech,
                            contentDescription = null,
                            tint = if (earnedStars >= 3) SuccessGreen else MorphinGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = if (earnedStars >= 3) {
                                "3★ Mastery Bonus Claimed!"
                            } else {
                                "3★ First-Clear Bonus: +${mission.firstThreeStarCoins} Coins • +${mission.firstThreeStarCrystals} Crystals • +${mission.firstThreeStarShards} Shards"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = if (earnedStars >= 3) SuccessGreen else MorphinGold,
                        )
                    }
                }
            }

            // Deploy / Lock Button
            Button(
                onClick = onDeploy,
                enabled = isUnlocked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (mission.hasBoss) RangerCrimson else MorphinGold,
                    contentColor = if (mission.hasBoss) TextPrimary else ObsidianVoid,
                    disabledContainerColor = CommandDeck,
                    disabledContentColor = TextMuted,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("launch_mission_${mission.id}"),
            ) {
                val icon = when {
                    !isUnlocked -> Icons.Filled.Lock
                    mission.giantBoss != null -> Icons.Filled.Warning
                    mission.isZordMission -> Icons.Filled.Shield
                    else -> Icons.Filled.PlayArrow
                }
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        !chapterUnlocked -> "LOCKED • NEED $requiredStarsForChapter★"
                        !isUnlocked && previousMissionCode != null -> "LOCKED • CLEAR STAGE $previousMissionCode"
                        !isUnlocked -> "LOCKED"
                        earnedStars in 1..2 -> "REPLAY FOR 3★ (${earnedStars}★)"
                        earnedStars >= 3 -> "REPLAY MASTERED STAGE"
                        mission.giantBoss != null -> "ENGAGE BOSS & TITAN"
                        else -> "DEPLOY RANGERS"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
private fun OpponentTierChip(opponent: CampaignOpponentDef) {
    val tierColor = opponent.tier.accentColor
    Surface(
        color = ObsidianVoid,
        border = BorderStroke(1.dp, tierColor.copy(alpha = 0.75f)),
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Surface(
                color = tierColor.copy(alpha = 0.22f),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text(
                    text = opponent.tier.label,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = tierColor,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                )
            }
            Text(
                text = opponent.name,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
