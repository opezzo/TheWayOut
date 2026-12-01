package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActMissionDef
import com.example.model.CampaignActDef
import com.example.model.ComicSceneDef
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.PerformanceRatingConfig
import com.example.model.PlayerProfile
import com.example.model.StoryDifficulty
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Renders each Earth Prime Campaign Act inside [CampaignScreen] as a collapsible dropdown card
 * matching the Events tab pattern:
 * - Compact Hero Banner with Act badge, progress/completion pill, star tally, and OPEN/HIDE toggle
 * - Expandable dropdown deck housing Synopsis, Star Rating bar, Permanent Completion Rewards &
 *   Optional Act Mastery, Star Milestones (25%/50%/75%/100%), Independent Act Challenges, and
 *   chronological Story Missions (with per-difficulty 1-5 star ratings & cutscene replay).
 */
@Suppress("UNUSED_PARAMETER")
fun LazyListScope.earthPrimeActContent(
    profile: PlayerProfile,
    selectedActId: String = EarthPrimeCampaignCatalog.ACT_1_ID,
    onSelectAct: (String) -> Unit = {},
    onLaunchActMission: (ActMissionDef, StoryDifficulty) -> Unit,
    onSelectDifficulty: (String, StoryDifficulty) -> Unit,
    onClaimActMilestone: (String, String) -> Unit,
    onClaimActChallenge: (String, String) -> Unit,
    onClaimActMastery: (String) -> Unit,
    onReplayCutscene: (ComicSceneDef) -> Unit,
) {
    item(key = "earth_prime_campaign_header") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "EARTH PRIME CAMPAIGN",
                fontFamily = PixelifySansFamily,
                fontSize = 16.sp,
                color = MorphinGold,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "${EarthPrimeCampaignCatalog.acts.size} STORY ACT${if (EarthPrimeCampaignCatalog.acts.size == 1) "" else "S"}",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    items(EarthPrimeCampaignCatalog.acts, key = { "earth_prime_act_${it.id}" }) { act ->
        EarthPrimeActDropdownCard(
            act = act,
            profile = profile,
            onLaunchActMission = onLaunchActMission,
            onSelectDifficulty = onSelectDifficulty,
            onClaimActMilestone = onClaimActMilestone,
            onClaimActChallenge = onClaimActChallenge,
            onClaimActMastery = onClaimActMastery,
            onReplayCutscene = onReplayCutscene,
        )
    }
}

@Composable
private fun EarthPrimeActDropdownCard(
    act: CampaignActDef,
    profile: PlayerProfile,
    onLaunchActMission: (ActMissionDef, StoryDifficulty) -> Unit,
    onSelectDifficulty: (String, StoryDifficulty) -> Unit,
    onClaimActMilestone: (String, String) -> Unit,
    onClaimActChallenge: (String, String) -> Unit,
    onClaimActMastery: (String) -> Unit,
    onReplayCutscene: (ComicSceneDef) -> Unit,
    defaultExpanded: Boolean = false,
) {
    var expanded by remember(act.id) { mutableStateOf(defaultExpanded) }
    val snapshot = EarthPrimeCampaignCatalog.evaluateActProgress(profile, act.id)
    val earnedStars = snapshot.earnedStars
    val maxStars = snapshot.maxStars
    val storyCompleted = snapshot.storyCompleted
    val unrestrictedReplay = snapshot.unrestrictedReplayUnlocked
    val completedMissions = snapshot.completedMissionsNormalOrHigher
    val starFrac = if (maxStars <= 0) 0f else (earnedStars.toFloat() / maxStars.toFloat()).coerceIn(0f, 1f)

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = 1.8.dp,
            brush = Brush.horizontalGradient(listOf(act.accentColor, MorphinGold, CyberCyan)),
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("earth_prime_act_hero_${act.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Clickable Act Banner Header with OPEN / HIDE Dropdown Toggle (Events Tab Style)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.5f),
            ) {
                Image(
                    painter = painterResource(id = act.posterRes),
                    contentDescription = "${act.title} Act Poster",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to ObsidianVoid.copy(alpha = 0.62f),
                                    0.38f to Color.Transparent,
                                    0.62f to ObsidianVoid.copy(alpha = 0.38f),
                                    1.0f to ObsidianVoid.copy(alpha = 0.96f),
                                ),
                            ),
                        ),
                )

                // Top Row: Act Pill + Status Pill + Dropdown OPEN/HIDE Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Surface(
                            color = act.accentColor,
                            border = BorderStroke(1.dp, MorphinGold),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "${act.actNumeral} • EARTH PRIME",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                )
                            }
                        }
                        Surface(
                            color = if (storyCompleted) SuccessGreen.copy(alpha = 0.24f) else CommandDeck.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, if (storyCompleted) SuccessGreen else MorphinGold),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = if (storyCompleted) "STORY COMPLETE" else "PROGRESS $completedMissions/${act.missionCount}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (storyCompleted) SuccessGreen else MorphinGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.86f),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.75f)),
                        shape = RoundedCornerShape(8.dp),
                        onClick = { expanded = !expanded },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("earth_prime_act_toggle_${act.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = if (expanded) "HIDE" else "OPEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold,
                            )
                            Icon(
                                imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (expanded) "Collapse ${act.title}" else "Expand ${act.title}",
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                // Bottom Overlay: Title, Subtitle, Unlock Status Pill & Star Meter Pill
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = act.title.uppercase(),
                        fontFamily = PixelifySansFamily,
                        fontSize = 16.sp,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = act.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = if (storyCompleted) SuccessGreen.copy(alpha = 0.24f) else MorphinGold.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, if (storyCompleted) SuccessGreen else MorphinGold),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = if (storyCompleted) Icons.Filled.CheckCircle else Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (storyCompleted) SuccessGreen else MorphinGold,
                                    modifier = Modifier.size(13.dp),
                                )
                                val permanentRangerName = remember(act.completionPackage.permanentRangerId) {
                                    GameCatalog.getRanger(act.completionPackage.permanentRangerId)?.name?.uppercase() ?: "FEATURED RANGER"
                                }
                                Text(
                                    text = if (storyCompleted) {
                                        "$permanentRangerName & REPLAY UNLOCKED"
                                    } else {
                                        "CLEAR ${act.missions.lastOrNull()?.missionCode ?: "FINAL"} • UNLOCK $permanentRangerName"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (storyCompleted) SuccessGreen else MorphinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Surface(
                            color = CommandDeck.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "$earnedStars/$maxStars★ • $completedMissions/${act.missionCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // 2. Dropdown Deck Content (Expands cleanly just like Events Tab)
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = act.synopsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "ACT STAR RATING: $earnedStars / $maxStars★",
                            style = MaterialTheme.typography.labelMedium,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = if (unrestrictedReplay) "REPLAY: ALL SQUADS" else "FIRST RUN: TRIAL LOCKED",
                            fontSize = 9.5.sp,
                            color = if (unrestrictedReplay) DragonEmerald else CyberCyan,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { starFrac },
                        color = MorphinGold,
                        trackColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )

                    EarthPrimeActRewardsAndMasteryCard(
                        act = act,
                        profile = profile,
                        earnedStars = earnedStars,
                        storyCompleted = storyCompleted,
                        completedChallenges = snapshot.completedChallengesCount,
                        totalChallenges = snapshot.totalChallengesCount,
                        masteryUnlocked = snapshot.masteryUnlocked,
                        masteryClaimed = snapshot.masteryClaimed,
                        onClaimMastery = { onClaimActMastery(act.id) },
                    )

                    EarthPrimeActMilestonesCard(
                        act = act,
                        earnedStars = earnedStars,
                        claimedMilestoneIds = profile.claimedActMilestones,
                        onClaimMilestone = { milestoneId -> onClaimActMilestone(act.id, milestoneId) },
                    )

                    EarthPrimeActChallengesCard(
                        act = act,
                        profile = profile,
                        onClaimChallenge = { challengeId -> onClaimActChallenge(act.id, challengeId) },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${act.actNumeral} STORY MISSIONS (${act.missions.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        val actTrialRangerLabel = remember(act.id) {
                            val trialIds = act.missions
                                .flatMap { it.forcedTrialRangerIds.ifEmpty { listOfNotNull(it.forcedTrialRangerId) } }
                                .distinct()
                            trialIds.mapNotNull { GameCatalog.getRanger(it)?.name?.uppercase() }
                                .joinToString(" + ")
                                .ifBlank { "STORY RANGERS" }
                        }
                        Text(
                            text = if (unrestrictedReplay) {
                                "UNRESTRICTED REPLAY ACTIVE"
                            } else {
                                "TRIAL PLAYTHROUGH • $actTrialRangerLabel"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unrestrictedReplay) DragonEmerald else CyberCyan,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    act.missions.forEach { mission ->
                        val isUnlocked = EarthPrimeCampaignCatalog.isMissionUnlocked(profile, mission)
                        val requiresTrial = EarthPrimeCampaignCatalog.requiresForcedTrialRanger(profile, mission)
                        val requiresStoryZord = EarthPrimeCampaignCatalog.requiresForcedStoryZord(profile, mission)
                        EarthPrimeActMissionCard(
                            mission = mission,
                            profile = profile,
                            isUnlocked = isUnlocked,
                            requiresTrialRanger = requiresTrial,
                            requiresStoryZord = requiresStoryZord,
                            unrestrictedReplay = unrestrictedReplay,
                            onSelectDifficulty = { diff -> onSelectDifficulty(mission.id, diff) },
                            onDeploy = { diff -> onLaunchActMission(mission, diff) },
                            onReplayScene = onReplayCutscene,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EarthPrimeActRewardsAndMasteryCard(
    act: CampaignActDef,
    profile: PlayerProfile,
    earnedStars: Int,
    storyCompleted: Boolean,
    completedChallenges: Int,
    totalChallenges: Int,
    masteryUnlocked: Boolean,
    masteryClaimed: Boolean,
    onClaimMastery: () -> Unit,
) {
    val pkg = act.completionPackage
    val mastery = act.mastery
    val masteryStarTarget = ((act.maxStars * mastery.requiredStarPercent) / 100f).toInt()
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.2.dp, if (storyCompleted) DragonEmerald else BorderSteel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("earth_prime_mastery_card_${act.id}"),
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
                    text = "ACT COMPLETION UNLOCKS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = if (storyCompleted) "UNLOCKED" else "CLEAR ${act.missions.last().missionCode}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (storyCompleted) SuccessGreen else CyberCyan,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Text(
                text = pkg.summaryText,
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary,
            )

            Surface(
                color = SteelSurface,
                border = BorderStroke(1.dp, if (masteryUnlocked) MorphinGold else BorderSteel),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "OPTIONAL: ${mastery.title.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Stars: $earnedStars/$masteryStarTarget★ • Challenges: $completedChallenges/${mastery.requiredCompletedChallenges} ($totalChallenges total)",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                        )
                        Text(
                            text = "Reward: +${mastery.rewardCoins} Coins, +${mastery.rewardCrystals} Crystals, +${mastery.rewardSupplyKeys} Keys, Badge \"${mastery.rewardTitleBadge}\"",
                            fontSize = 9.5.sp,
                            color = TextSecondary,
                        )
                    }
                    Button(
                        onClick = onClaimMastery,
                        enabled = masteryUnlocked && !masteryClaimed,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MorphinGold,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = ObsidianVoid,
                            disabledContentColor = TextSecondary,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("claim_act_mastery_${act.id}"),
                    ) {
                        Text(
                            text = when {
                                masteryClaimed -> "CLAIMED"
                                masteryUnlocked -> "CLAIM"
                                else -> "LOCKED"
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EarthPrimeActMilestonesCard(
    act: CampaignActDef,
    earnedStars: Int,
    claimedMilestoneIds: List<String>,
    onClaimMilestone: (String) -> Unit,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("earth_prime_milestones_${act.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "ACT STAR MILESTONES ($earnedStars / ${act.maxStars}★)",
                style = MaterialTheme.typography.labelLarge,
                color = MorphinGold,
                fontWeight = FontWeight.ExtraBold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                act.milestones.forEach { milestone ->
                    val req = milestone.requiredStarsFor(act.maxStars)
                    val claimed = milestone.id in claimedMilestoneIds
                    val claimable = earnedStars >= req && !claimed
                    Surface(
                        onClick = { if (claimable) onClaimMilestone(milestone.id) },
                        color = if (claimable) milestone.accentColor.copy(alpha = 0.22f) else SteelSurface,
                        border = BorderStroke(
                            1.dp,
                            when {
                                claimable -> MorphinGold
                                claimed -> SuccessGreen
                                else -> BorderSteel
                            },
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .testTag("act_milestone_${milestone.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "${milestone.percent}%",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = milestone.accentColor,
                            )
                            Text(
                                text = "${req}★",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                            Text(
                                text = when {
                                    claimed -> "CLAIMED"
                                    claimable -> "CLAIM"
                                    else -> "LOCKED"
                                },
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    claimed -> SuccessGreen
                                    claimable -> MorphinGold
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

@Composable
private fun EarthPrimeActChallengesCard(
    act: CampaignActDef,
    profile: PlayerProfile,
    onClaimChallenge: (String) -> Unit,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("earth_prime_challenges_${act.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "INDEPENDENT ACT CHALLENGES",
                style = MaterialTheme.typography.labelLarge,
                color = CyberCyan,
                fontWeight = FontWeight.ExtraBold,
            )
            act.challenges.forEach { chal ->
                val done = chal.isCompleted(profile)
                val claimed = chal.id in profile.claimedActChallenges
                Surface(
                    color = SteelSurface,
                    border = BorderStroke(1.dp, if (done && !claimed) MorphinGold else if (claimed) SuccessGreen else BorderSteel),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = chal.category.label,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = chal.category.accentColor,
                                )
                                Text(
                                    text = chal.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = chal.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                            Text(
                                text = "${chal.progressLabel(profile)} • +${chal.rewardCoins} Coins, +${chal.rewardCrystals} Crystals",
                                fontSize = 9.5.sp,
                                color = if (done) DragonEmerald else CyberCyan,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Button(
                            onClick = { onClaimChallenge(chal.id) },
                            enabled = done && !claimed,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MorphinGold,
                                contentColor = ObsidianVoid,
                                disabledContainerColor = ObsidianVoid,
                                disabledContentColor = TextSecondary,
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("claim_act_challenge_${chal.id}"),
                        ) {
                            Text(
                                text = when {
                                    claimed -> "DONE"
                                    done -> "CLAIM"
                                    else -> "..."
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EarthPrimeActMissionCard(
    mission: ActMissionDef,
    profile: PlayerProfile,
    isUnlocked: Boolean,
    requiresTrialRanger: Boolean,
    requiresStoryZord: Boolean,
    unrestrictedReplay: Boolean,
    onSelectDifficulty: (StoryDifficulty) -> Unit,
    onDeploy: (StoryDifficulty) -> Unit,
    onReplayScene: (ComicSceneDef) -> Unit,
) {
    val activeDiff = remember(profile.missionSelectedDifficulties, mission.id) {
        profile.missionSelectedDifficulties[mission.id]?.let { raw ->
            StoryDifficulty.entries.find { it.name.equals(raw, ignoreCase = true) }
        } ?: StoryDifficulty.NORMAL
    }
    val selectedStars = EarthPrimeCampaignCatalog.earnedStarsForMission(profile, mission.id, activeDiff)
    val selectedBestScore = EarthPrimeCampaignCatalog.bestScoreForMission(profile, mission.id, activeDiff)
    val diffUnlocked = EarthPrimeCampaignCatalog.isDifficultyUnlockedForMission(profile, mission, activeDiff)
    val starAccent = PerformanceRatingConfig.starAccentColor(selectedStars)

    Surface(
        color = CommandDeck,
        border = BorderStroke(
            width = 1.4.dp,
            color = when {
                !isUnlocked -> BorderSteel
                mission.isActFinale -> MorphinGold
                else -> CyberCyan.copy(alpha = 0.55f)
            },
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("act_mission_card_${mission.id}"),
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
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = mission.storyBeatLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (mission.isActFinale) MorphinGold else CyberCyan,
                    )
                    Text(
                        text = "${mission.missionCode} • ${mission.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isUnlocked) TextPrimary else TextSecondary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    (1..5).forEach { idx ->
                        val earned = idx <= selectedStars
                        Icon(
                            imageVector = if (earned) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = null,
                            tint = if (earned) starAccent else BorderSteel,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }

            Text(
                text = mission.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            // Trial / Story Zord / Replay indicator row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (requiresTrialRanger) {
                    val trialNames = remember(mission.id) {
                        val ids = mission.forcedTrialRangerIds.ifEmpty { listOfNotNull(mission.forcedTrialRangerId) }
                        ids.mapNotNull { GameCatalog.getRanger(it)?.name?.uppercase() }
                            .joinToString(" + ")
                            .ifBlank { "TRIAL RANGER" }
                    }
                    Surface(
                        color = RangerCrimson.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, RangerCrimson),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "TRIAL LOCK: $trialNames",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RangerCrimson,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                } else if (unrestrictedReplay) {
                    Surface(
                        color = DragonEmerald.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, DragonEmerald),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "UNRESTRICTED REPLAY",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DragonEmerald,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                if (requiresStoryZord) {
                    val storyZordNames = remember(mission.id) {
                        val ids = mission.forcedStoryZordIds.ifEmpty { listOfNotNull(mission.forcedStoryZordId) }
                        ids.mapNotNull { GameCatalog.getZord(it)?.name?.uppercase() }
                            .joinToString(" + ")
                            .ifBlank { "STORY ZORD" }
                    }
                    Surface(
                        color = MorphinGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, MorphinGold),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "STORY ZORD: $storyZordNames",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                if (mission.protectedAlly != null) {
                    Surface(
                        color = MorphinGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MorphinGold),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "PROTECT: ${mission.protectedAlly.name.uppercase()}",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            val equippedZordUnlocked = EarthPrimeCampaignCatalog.isEquippedZordUnlockedForCampaign(profile)
            if (equippedZordUnlocked && isUnlocked && mission.hasZordGameplay) {
                val activeZordOption = EarthPrimeCampaignCatalog.zordOptionForMission(mission.id)
                val equippedZordLabel = remember(profile.activeZordId, profile.multiZordIds, mission.allowMultiZordDeployment) {
                    if (mission.allowMultiZordDeployment && profile.multiZordIds.isNotEmpty()) {
                        profile.multiZordIds.mapNotNull { GameCatalog.getZord(it)?.name }.joinToString(" + ")
                            .ifBlank { GameCatalog.getZord(profile.activeZordId)?.name ?: "Dino Megazord" }
                    } else {
                        GameCatalog.getZord(profile.activeZordId)?.name ?: "Dino Megazord"
                    }
                }
                val availableOptions = remember(mission.id) {
                    if (mission.protectedAlly != null) {
                        listOf(
                            com.example.model.CampaignZordDeployOption.EQUIPPED_ZORD,
                            com.example.model.CampaignZordDeployOption.STORY_OR_STANDARD,
                        )
                    } else {
                        com.example.model.CampaignZordDeployOption.entries
                    }
                }
                Surface(
                    color = SteelSurface,
                    border = BorderStroke(1.dp, DragonEmerald.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("campaign_zord_option_box_${mission.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "EQUIPPED ZORD: ${equippedZordLabel.uppercase()}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DragonEmerald,
                            )
                            Text(
                                text = if (mission.isStoryZordMission) "ZORD MISSION" else "CAMPAIGN ZORD OPTION",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = MorphinGold,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            availableOptions.forEach { opt ->
                                val isOptSelected = activeZordOption == opt
                                val optLabel = when {
                                    mission.isStoryZordMission && opt == com.example.model.CampaignZordDeployOption.EQUIPPED_ZORD -> "USE EQUIPPED"
                                    mission.isStoryZordMission && opt == com.example.model.CampaignZordDeployOption.DIRECT_ZORD_COMBAT -> "PILOT EQUIPPED"
                                    mission.isStoryZordMission && opt == com.example.model.CampaignZordDeployOption.STORY_OR_STANDARD -> "STORY ZORD"
                                    else -> opt.shortLabel
                                }
                                Surface(
                                    onClick = { EarthPrimeCampaignCatalog.setZordOptionForMission(mission.id, opt) },
                                    color = if (isOptSelected) DragonEmerald.copy(alpha = 0.22f) else ObsidianVoid,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isOptSelected) DragonEmerald else BorderSteel,
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("zord_opt_${mission.id}_${opt.name.lowercase()}"),
                                ) {
                                    Text(
                                        text = optLabel,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isOptSelected) DragonEmerald else TextSecondary,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Per-Difficulty Selector showing independent 5-star records
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                StoryDifficulty.entries.forEach { diff ->
                    val diffStars = EarthPrimeCampaignCatalog.earnedStarsForMission(profile, mission.id, diff)
                    val dUnlocked = EarthPrimeCampaignCatalog.isDifficultyUnlockedForMission(profile, mission, diff)
                    val isSelected = diff == activeDiff
                    Surface(
                        onClick = { onSelectDifficulty(diff) },
                        color = if (isSelected) diff.accentColor.copy(alpha = 0.20f) else SteelSurface,
                        border = BorderStroke(1.dp, if (isSelected) diff.accentColor else BorderSteel),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("act_diff_${mission.id}_${diff.name.lowercase()}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = diff.label,
                                fontSize = 9.5.sp,
                                color = if (isSelected) diff.accentColor else if (dUnlocked) TextPrimary else TextSecondary,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                            )
                            Text(
                                text = if (dUnlocked) "$diffStars★" else "LOCKED",
                                fontSize = 8.5.sp,
                                color = if (diffStars > 0) MorphinGold else TextSecondary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectedBestScore > 0) {
                            "${activeDiff.label} Best: $selectedStars★ ($selectedBestScore/1000 PTS)"
                        } else {
                            "REC PWR ${mission.recommendedPower} • +${mission.rewardCoins} Coins"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnlocked && diffUnlocked) CyberCyan else RangerCrimson,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isUnlocked) {
                        OutlinedButton(
                            onClick = { onReplayScene(mission.introScene) },
                            border = BorderStroke(1.dp, BorderSteel),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("act_cutscene_${mission.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Movie,
                                contentDescription = "View story panel",
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Button(
                        onClick = { onDeploy(activeDiff) },
                        enabled = isUnlocked && diffUnlocked,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MorphinGold,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = SteelSurface,
                            disabledContentColor = TextSecondary,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("deploy_act_mission_${mission.id}"),
                    ) {
                        Icon(
                            imageVector = if (isUnlocked && diffUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (!isUnlocked || !diffUnlocked) "LOCKED" else "DEPLOY",
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}
