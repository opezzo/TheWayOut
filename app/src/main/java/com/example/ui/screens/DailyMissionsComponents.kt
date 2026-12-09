package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.model.DailyBonusCrateStatus
import com.example.model.DailyMissionCatalog
import com.example.model.DailyMissionCategory
import com.example.model.DailyMissionStatus
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Compact 1-row quick-jump strip displayed at the top of CampaignScreen so players immediately
 * notice today's rotating Daily Missions, reset timer, and claimable Pass XP & upgrade materials.
 */
@Composable
fun DailyMissionsQuickStrip(
    statuses: List<DailyMissionStatus>,
    bonusCrateStatus: DailyBonusCrateStatus,
    resetCountdown: String,
    onJumpToDailyOps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val claimedCount = statuses.count { it.isClaimed }
    val claimableCount = statuses.count { it.isClaimable } + if (bonusCrateStatus.isClaimable) 1 else 0

    Surface(
        color = if (claimableCount > 0) SteelElevated else CommandDeck,
        border = BorderStroke(
            width = if (claimableCount > 0) 1.5.dp else 1.dp,
            color = if (claimableCount > 0) MorphinGold else BorderSteel,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(onClick = onJumpToDailyOps)
            .testTag("daily_missions_quick_strip"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    color = if (claimableCount > 0) MorphinGold else SteelSurface,
                    shape = RoundedCornerShape(7.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = "Daily Missions",
                        tint = if (claimableCount > 0) ObsidianVoid else MorphinGold,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(16.dp),
                    )
                }
                Column {
                    Text(
                        text = "DAILY MISSIONS • $claimedCount/${statuses.size} CLEARED",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (claimableCount > 0) MorphinGold else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Rotating Pass XP + Cores & Zord Alloys • Resets in $resetCountdown",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                color = if (claimableCount > 0) MorphinGold else SteelSurface,
                border = BorderStroke(1.dp, if (claimableCount > 0) MorphinGold else BorderSteel),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = if (claimableCount > 0) "CLAIM ($claimableCount)" else "VIEW OPS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (claimableCount > 0) ObsidianVoid else MorphinGold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                )
            }
        }
    }
}

/**
 * Full Daily Missions Ops Deck embedded inside CampaignScreen: displays today's rotating UTC
 * challenges, progress bars, Battle Pass XP & upgrade material payouts, claim actions, and
 * the 3/4 Daily Command Bonus Crate.
 */
@Composable
fun DailyMissionsDeckCard(
    statuses: List<DailyMissionStatus>,
    bonusCrateStatus: DailyBonusCrateStatus,
    dateKey: String,
    onClaimMission: (String) -> Unit,
    onClaimBonusCrate: () -> Unit,
    onClaimAllDailyRewards: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var resetCountdown by remember { mutableStateOf(DailyMissionCatalog.formatTimeUntilUtcReset()) }
    LaunchedEffect(Unit) {
        while (true) {
            resetCountdown = DailyMissionCatalog.formatTimeUntilUtcReset()
            delay(30_000L)
        }
    }
    val claimableCount = remember(statuses, bonusCrateStatus) {
        statuses.count { it.isClaimable } + if (bonusCrateStatus.isClaimable) 1 else 0
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CommandDeck),
        border = BorderStroke(1.5.dp, MorphinGold.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_missions_deck"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header + UTC Rotation Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DAILY MISSIONS • ROTATING OPS",
                        style = MaterialTheme.typography.labelLarge,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Cycle $dateKey • Earn extra Battle Pass XP & Upgrade Materials",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "Daily reset countdown",
                            tint = MorphinGold,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = resetCountdown,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                    }
                }
            }

            if (claimableCount > 0) {
                Button(
                    onClick = onClaimAllDailyRewards,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MorphinGold,
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("claim_all_daily_rewards_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "CLAIM ALL DAILY REWARDS ($claimableCount)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            // Daily Command Bonus Crate Progress Tracker (unlocks after claiming 3 Daily Missions)
            DailyBonusCrateCard(
                status = bonusCrateStatus,
                onClaim = onClaimBonusCrate,
            )

            // 4 Rotating Daily Mission Cards
            statuses.forEach { status ->
                DailyMissionRowCard(
                    status = status,
                    onClaim = { onClaimMission(status.mission.id) },
                )
            }
        }
    }
}

@Composable
private fun DailyBonusCrateCard(
    status: DailyBonusCrateStatus,
    onClaim: () -> Unit,
) {
    val crate = status.crate
    val borderColor = when {
        status.isClaimed -> DragonEmerald
        status.isClaimable -> MorphinGold
        else -> BorderSteel
    }

    Surface(
        color = SteelSurface,
        border = BorderStroke(if (status.isClaimable) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_bonus_crate_card"),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(SteelSurface, SteelElevated.copy(alpha = 0.7f)),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (status.isClaimed) Icons.Filled.CheckCircle else Icons.Filled.CardGiftcard,
                        contentDescription = crate.title,
                        tint = if (status.isClaimed) SuccessGreen else MorphinGold,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = crate.title.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (status.isClaimable) MorphinGold else TextPrimary,
                        )
                        Text(
                            text = "Claim ${status.claimedMissionsCount}/${status.requiredClaims} Daily Missions today",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }

                Button(
                    onClick = onClaim,
                    enabled = status.isClaimable,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MorphinGold,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = ObsidianVoid,
                        disabledContentColor = if (status.isClaimed) DragonEmerald else TextMuted,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("claim_daily_bonus_crate_button"),
                ) {
                    Text(
                        text = when {
                            status.isClaimed -> "CLAIMED"
                            status.isClaimable -> "CLAIM CRATE"
                            else -> "${status.claimedMissionsCount}/${status.requiredClaims}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { status.progressFraction },
                color = if (status.isClaimed) DragonEmerald else MorphinGold,
                trackColor = ObsidianVoid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )

            Text(
                text = "Crate Loot: +${crate.passXpReward} Pass XP • +${crate.upgradeCoresReward} Cores • +${crate.zordAlloysReward} Zord Alloys • +${crate.supplyKeysReward} Key • +${crate.powerCoinsReward} Coins",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = DragonEmerald,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyMissionRowCard(
    status: DailyMissionStatus,
    onClaim: () -> Unit,
) {
    val mission = status.mission
    val categoryAccent = when (mission.category) {
        DailyMissionCategory.CAMPAIGN_WIN -> RangerCrimson
        DailyMissionCategory.THREE_STAR_WIN -> MorphinGold
        DailyMissionCategory.BOSS_CLEAR -> RangerCrimson
        DailyMissionCategory.HANGAR_ACTION -> CyberCyan
        DailyMissionCategory.PVP_MATCH -> RangerBlue
        DailyMissionCategory.CLAN_ACTION -> DragonEmerald
    }

    val borderColor = when {
        status.isClaimable -> MorphinGold
        status.isClaimed -> DragonEmerald.copy(alpha = 0.6f)
        else -> BorderSteel.copy(alpha = 0.7f)
    }

    Surface(
        color = if (status.isClaimed) SteelSurface.copy(alpha = 0.6f) else SteelSurface,
        border = BorderStroke(if (status.isClaimable) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_mission_card_${mission.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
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
                    Surface(
                        color = categoryAccent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(5.dp),
                    ) {
                        Text(
                            text = mission.category.badgeLabel,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = categoryAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = mission.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (status.isClaimed) TextSecondary else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = "${status.currentCount}/${status.targetCount}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = when {
                        status.isClaimed -> SuccessGreen
                        status.isClaimable -> MorphinGold
                        else -> MetallicSilver
                    },
                )
            }

            Text(
                text = mission.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            LinearProgressIndicator(
                progress = { status.progressFraction },
                color = when {
                    status.isClaimed -> SuccessGreen
                    status.isClaimable -> MorphinGold
                    else -> categoryAccent
                },
                trackColor = ObsidianVoid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )

            // Reward Chips + Claim Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    DailyRewardPill(
                        label = "+${mission.passXpReward} PASS XP",
                        color = MorphinGold,
                        kind = com.example.ui.components.CanonicalResourceKind.PASS_XP,
                    )
                    if (mission.upgradeCoresReward > 0) {
                        DailyRewardPill(
                            label = "+${mission.upgradeCoresReward} CORES",
                            color = CyberCyan,
                            kind = com.example.ui.components.CanonicalResourceKind.UPGRADE_CORES,
                        )
                    }
                    if (mission.zordAlloysReward > 0) {
                        DailyRewardPill(
                            label = "+${mission.zordAlloysReward} XAZORD",
                            color = DragonEmerald,
                            kind = com.example.ui.components.CanonicalResourceKind.ZORD_ALLOY_XA,
                        )
                    }
                    if (mission.supplyKeysReward > 0) {
                        DailyRewardPill(
                            label = "+${mission.supplyKeysReward} KEY",
                            color = RangerCrimson,
                            kind = com.example.ui.components.CanonicalResourceKind.SUPPLY_KEYS,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onClaim,
                    enabled = status.isClaimable,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MorphinGold,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = CommandDeck,
                        disabledContentColor = if (status.isClaimed) SuccessGreen else TextMuted,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("claim_daily_mission_${mission.id}"),
                ) {
                    Text(
                        text = when {
                            status.isClaimed -> "CLAIMED"
                            status.isClaimable -> "CLAIM"
                            else -> "ACTIVE"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyRewardPill(
    label: String,
    color: Color,
    kind: com.example.ui.components.CanonicalResourceKind,
) {
    Surface(
        color = ObsidianVoid,
        border = BorderStroke(1.dp, color.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(6.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            com.example.ui.components.CanonicalResourceIcon(
                kind = kind,
                size = 13.dp,
            )
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color,
            )
        }
    }
}
