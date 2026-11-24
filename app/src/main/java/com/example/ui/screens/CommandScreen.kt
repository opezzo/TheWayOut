package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.ColorCrystalTrialCatalog
import com.example.model.DailyMissionCatalog
import com.example.model.ExpeditionEngine
import com.example.model.ExpeditionPassCatalog
import com.example.model.GameCatalog
import com.example.model.MissionDef
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.SpecialCampaignCatalog
import com.example.model.TacticalGridEngine
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

@Composable
fun CommandScreen(
    data: GameDashboardData,
    onLaunchMission: (MissionDef) -> Unit,
    onNavigateTab: (String) -> Unit,
) {
    val profile = data.profile
    val currentEpIdx = profile.completedMissions.toInt().coerceIn(0, GameCatalog.storyEpisodes.lastIndex)
    val currentEpisode = GameCatalog.storyEpisodes[currentEpIdx]
    val episodeMission = GameCatalog.missions.find { it.id == currentEpisode.missionId } ?: GameCatalog.missions.first()

    val squadRangers = profile.squadIds.mapNotNull { GameCatalog.getRanger(it) }
    val activeCombos = GameCatalog.findActiveCombos(profile.squadIds)
    val activeZord = GameCatalog.getZord(profile.activeZordId) ?: GameCatalog.zords.first()

    val passSnapshot = remember(profile) {
        BattlePassCatalog.computeProgressSnapshot(profile)
    }
    val passRank = passSnapshot.baseRank
    val passClaimableCount = remember(profile, data.rangers, data.zords) {
        BattlePassCatalog.countClaimableRewards(profile, data.rangers, data.zords)
    }
    val normalizedFormation = remember(profile.squadIds, profile.squadFormation) {
        TacticalGridEngine.normalizeFormation(profile.squadIds, profile.squadFormation)
    }
    val unlockedEventRangersCount = remember(data.rangers) {
        SpecialCampaignCatalog.eventCampaigns.count { event ->
            data.rangers.any { it.rangerId == event.featuredRangerId && it.unlocked }
        }
    }
    val homeSummary = remember(profile, data.rangers, passSnapshot, passClaimableCount) {
        computeHomeActivitySummary(
            profile = profile,
            rangers = data.rangers,
            passClaimableCount = passClaimableCount,
        )
    }

    val panelSurface = SteelSurface.copy(alpha = 0.88f)
    val deckSurface = CommandDeck.copy(alpha = 0.90f)

    Box(modifier = Modifier.fillMaxSize()) {
        // Living 90s Command Center Interior with animated plasma tube, motes, and twinkling console LEDs
        CommandCenterLiveBackdrop(modifier = Modifier.fillMaxSize())

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Live Viewing Globe Console
            item {
                LiveViewingGlobeConsole(
                    profile = profile,
                    currentEpisode = currentEpisode,
                    activeZordName = activeZord.name,
                    activeClanName = data.activeClan?.name,
                )
            }

            // 2. Story Transmission Quick Deploy Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, DragonEmerald.copy(alpha = 0.8f)),
                    colors = CardDefaults.cardColors(containerColor = panelSurface),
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
                            Text(
                                text = "STORY EP. ${currentEpisode.episodeNumber}/5 • ${currentEpisode.senderName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = DragonEmerald,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Surface(
                                color = DragonEmerald.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(5.dp),
                            ) {
                                Text(
                                    text = "LIVE SIGNAL",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DragonEmerald,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Text(
                            text = currentEpisode.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "\"${currentEpisode.transmission}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        Button(
                            onClick = { onLaunchMission(episodeMission) },
                            colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("deploy_story_episode_button"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("DEPLOY TO EPISODE ${currentEpisode.episodeNumber}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 3. Active Squad with Ranger Graphics + Active Combo + Active Zord
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderSteel),
                    colors = CardDefaults.cardColors(containerColor = panelSurface),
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
                            Text(
                                text = "ACTIVE SQUAD (${squadRangers.size}/6)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            OutlinedButton(
                                onClick = { onNavigateTab("roster") },
                                border = BorderStroke(1.dp, DragonEmerald),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_edit_squad_button"),
                            ) {
                                Text("EDIT 6v6", style = MaterialTheme.typography.labelSmall, color = DragonEmerald, fontWeight = FontWeight.Bold)
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            squadRangers.chunked(3).forEach { rowChunk ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowChunk.forEach { ranger ->
                                        val owned = data.rangers.find { it.rangerId == ranger.id }
                                        val equippedSuit = BattlePassCatalog.equippedSuitForRanger(profile, ranger.id)
                                        val borderTint = equippedSuit?.trimAccent ?: ranger.color
                                        val slotCode = normalizedFormation[ranger.id]?.let { TacticalGridEngine.slotShortCode(it) } ?: "F1"
                                        Surface(
                                            color = SteelElevated.copy(alpha = 0.90f),
                                            border = BorderStroke(1.4.dp, borderTint),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                RangerPortraitThumbnail(
                                                    rangerId = ranger.id,
                                                    rangerName = ranger.name,
                                                    accentColor = borderTint,
                                                    size = 48.dp,
                                                    suitFormId = equippedSuit?.id,
                                                )
                                                Text(
                                                    text = ranger.name,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = "$slotCode • Lv.${owned?.level ?: 1} • ${owned?.stars ?: 1}★",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MorphinGold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                    repeat(3 - rowChunk.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        // Compact Synergy + Active Zord Readout
                        Surface(
                            color = deckSurface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (activeCombos.isNotEmpty()) MorphinGold.copy(alpha = 0.7f) else BorderSteel),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = if (activeCombos.isNotEmpty()) Icons.Filled.AutoAwesome else Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = if (activeCombos.isNotEmpty()) MorphinGold else activeZord.color,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = activeCombos.firstOrNull()?.let { "COMBO: ${it.name}" } ?: "ZORD: ${activeZord.name}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (activeCombos.isNotEmpty()) MorphinGold else TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = activeCombos.firstOrNull()?.effectSummary ?: "${activeZord.role} • Ready for Boss Phases",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ZORD ${GameCatalog.computeZordPower(activeZord, data.zords.find { it.zordId == activeZord.id })}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DragonEmerald,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            // 4. Seasonal Event Pass Progression Bar
            item {
                CompactSeasonalPassProgressBanner(
                    snapshot = passSnapshot,
                    totalClaimableCount = passClaimableCount,
                    onOpenPass = { onNavigateTab("pass") },
                )
            }

            // 5. Featured Activity Tiles + Compact Command Utilities
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "FEATURED OPERATIONS",
                            style = MaterialTheme.typography.titleSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            "LIVE GRID TELEMETRY",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                        )
                    }

                    // Featured Tile 1: Current Events & Crystal Trials
                    FeaturedActivityBannerCard(
                        title = "CURRENT EVENTS & CRYSTAL TRIALS",
                        subtitle = "Ninjor, Space Blue, Silver & 24 Color-Aligned Crystal Trials",
                        bannerRes = R.drawable.img_events_hub_banner,
                        accentColor = CyberCyan,
                        badgeLabel = "ACTIVE • RESET ${homeSummary.utcResetFormatted}",
                        badgeHighlight = unlockedEventRangersCount < homeSummary.totalEventCampaigns || homeSummary.crystalRunsRemaining > 0,
                        metrics = listOf(
                            "${homeSummary.unlockedEventRangersCount}/${homeSummary.totalEventCampaigns} Event Rangers",
                            "${homeSummary.crystalRunsRemaining}/${homeSummary.crystalRunsDailyCap} Crystal Runs Left",
                            "${homeSummary.totalEventCampaigns} Campaigns",
                        ),
                        ctaLabel = "OPEN EVENTS",
                        onClick = { onNavigateTab("events") },
                        modifier = Modifier.testTag("directive_character_events"),
                    )

                    // Featured Tile 1.5: Turbo Expedition Hub & Free 500-Level Pass
                    val activeExpeditionsCount = remember(profile.activeExpeditions) {
                        ExpeditionEngine.activeDeployments(profile).size
                    }
                    val expPassSnapshot = remember(profile.expeditionPassXp, profile.claimedExpeditionPassLevels, profile.expeditionStats) {
                        ExpeditionPassCatalog.computeSnapshot(profile)
                    }
                    FeaturedActivityBannerCard(
                        title = "EXPEDITIONS • TURBO SEASON",
                        subtitle = "5 Turbo Missions, Zord Partnerships, Free 500-Level Pass & Turbo Zord Shop",
                        bannerRes = R.drawable.img_arena_cityscape,
                        accentColor = RangerCrimson,
                        badgeLabel = if (expPassSnapshot.totalClaimableCount > 0) {
                            "${expPassSnapshot.totalClaimableCount} PASS REWARDS"
                        } else {
                            "PASS LV.${expPassSnapshot.currentLevel}/500"
                        },
                        badgeHighlight = activeExpeditionsCount > 0 || expPassSnapshot.totalClaimableCount > 0,
                        metrics = listOf(
                            "$activeExpeditionsCount Active",
                            "${profile.expeditionGems} Exp Gems",
                            "Pass Lv.${expPassSnapshot.currentLevel}/500",
                        ),
                        ctaLabel = "OPEN EXPEDITIONS",
                        onClick = { onNavigateTab("expeditions") },
                        modifier = Modifier.testTag("directive_expeditions_hub"),
                    )

                    // Featured Tile 2: Battle Tower Hub
                    FeaturedActivityBannerCard(
                        title = "BATTLE TOWERS",
                        subtitle = "Standard (Purple Wolf), Advanced (Zeo Gold) & Expert: Lord Zedd",
                        bannerRes = R.drawable.img_arena_cityscape,
                        accentColor = ShadowViolet,
                        badgeLabel = "SCORE ${homeSummary.towerScore} PTS",
                        badgeHighlight = homeSummary.towerScore > 0L,
                        metrics = listOf(
                            "Std F${homeSummary.standardHighestFloor}/100",
                            "Adv F${homeSummary.advancedHighestFloor}/100",
                            "Expert F${homeSummary.expertHighestFloor}/50",
                        ),
                        ctaLabel = "CLIMB TOWERS",
                        onClick = { onNavigateTab("towers") },
                        modifier = Modifier.testTag("directive_battle_towers"),
                    )

                    // Featured Tile 3: Season Pass Hub
                    val passRankDisplay = if (passSnapshot.isPrestigeActive && passSnapshot.prestigeRanks > 0) {
                        "Rank ${BattlePassCatalog.MAX_BASE_RANK}+${passSnapshot.prestigeRanks}"
                    } else {
                        "Rank $passRank/${BattlePassCatalog.MAX_BASE_RANK}"
                    }
                    FeaturedActivityBannerCard(
                        title = "SEASON PASS • ${passSnapshot.trackId.shortLabel.uppercase()}",
                        subtitle = passSnapshot.trackId.subtitle,
                        bannerRes = R.drawable.img_morphin_pass_banner,
                        accentColor = passSnapshot.trackId.accentColor,
                        badgeLabel = if (passClaimableCount > 0) "$passClaimableCount REWARDS READY" else passRankDisplay.uppercase(),
                        badgeHighlight = passClaimableCount > 0,
                        metrics = listOf(
                            passRankDisplay,
                            "${passSnapshot.xpIntoCurrentTier}/${passSnapshot.tierXpSpan} XP Tier",
                            "${passSnapshot.remainingXpForNextTier} XP Next",
                        ),
                        progressFraction = passSnapshot.tierProgressFraction,
                        ctaLabel = "VIEW PASS",
                        onClick = { onNavigateTab("pass") },
                        modifier = Modifier.testTag("directive_morphin_pass"),
                    )

                    Text(
                        "COMMAND UTILITIES",
                        style = MaterialTheme.typography.titleSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(top = 2.dp),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickDirectiveCard(
                            title = "Supply Pods",
                            subtitle = "${profile.supplyKeys} Keys • ${profile.gridCreds} Creds",
                            icon = Icons.Filled.Inventory2,
                            tint = MorphinGold,
                            containerColor = panelSurface,
                            highlightBorder = profile.supplyKeys > 0,
                            onClick = { onNavigateTab("roster") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("directive_supply_pods"),
                        )
                        QuickDirectiveCard(
                            title = "Leaderboards",
                            subtitle = "Global & Friends",
                            icon = Icons.Filled.Groups,
                            tint = DragonEmerald,
                            containerColor = panelSurface,
                            onClick = { onNavigateTab("leaderboard") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("directive_leaderboard"),
                        )
                    }

                    QuickDirectiveCard(
                        title = "Grid Advisor",
                        subtitle = "Ask Zordon AI for Squad, Formation & Tower Strategy",
                        icon = Icons.Filled.AutoAwesome,
                        tint = MorphinGold,
                        containerColor = panelSurface,
                        onClick = { onNavigateTab("advisor") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("directive_grid_advisor"),
                    )
                }
            }
        }
    }
}

data class HomeActivitySummary(
    val totalEventCampaigns: Int,
    val unlockedEventRangersCount: Int,
    val crystalRunsRemaining: Int,
    val crystalRunsDailyCap: Int,
    val utcResetFormatted: String,
    val standardHighestFloor: Int,
    val advancedHighestFloor: Int,
    val expertHighestFloor: Int,
    val towerScore: Long,
    val passClaimableCount: Int,
)

fun computeHomeActivitySummary(
    profile: PlayerProfile,
    rangers: List<OwnedRanger>,
    passClaimableCount: Int,
    nowMillis: Long = System.currentTimeMillis(),
): HomeActivitySummary {
    val todayKey = DailyMissionCatalog.currentUtcDateKey(nowMillis)
    val totalEvents = SpecialCampaignCatalog.eventCampaigns.size
    val unlockedEventRangers = SpecialCampaignCatalog.eventCampaigns.count { event ->
        rangers.any { it.rangerId == event.featuredRangerId && it.unlocked }
    }
    val dailyCap = ColorCrystalTrialCatalog.allTrials.size * ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL
    val runsRemaining = ColorCrystalTrialCatalog.allTrials.sumOf { trial ->
        ColorCrystalTrialCatalog.runsRemainingToday(profile, trial.missionDef.id, todayKey)
    }
    val std = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.STANDARD)
    val adv = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.ADVANCED)
    val exp = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.EXPERT_LORD_ZEDD)
    return HomeActivitySummary(
        totalEventCampaigns = totalEvents,
        unlockedEventRangersCount = unlockedEventRangers,
        crystalRunsRemaining = runsRemaining,
        crystalRunsDailyCap = dailyCap,
        utcResetFormatted = DailyMissionCatalog.formatTimeUntilUtcReset(nowMillis),
        standardHighestFloor = std.highestFloor,
        advancedHighestFloor = adv.highestFloor,
        expertHighestFloor = exp.highestFloor,
        towerScore = BattleTowerCatalog.computeBattleTowerScore(profile),
        passClaimableCount = passClaimableCount,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeaturedActivityBannerCard(
    title: String,
    subtitle: String,
    @DrawableRes bannerRes: Int,
    accentColor: Color,
    badgeLabel: String,
    badgeHighlight: Boolean,
    metrics: List<String>,
    ctaLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    progressFraction: Float? = null,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (badgeHighlight) 1.6.dp else 1.2.dp,
            color = if (badgeHighlight) accentColor else BorderSteel,
        ),
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 128.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = bannerRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.94f),
                                ObsidianVoid.copy(alpha = 0.84f),
                                ObsidianVoid.copy(alpha = 0.62f),
                            ),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.14f),
                                Color.Transparent,
                                ObsidianVoid.copy(alpha = 0.68f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = if (badgeHighlight) accentColor.copy(alpha = 0.24f) else ObsidianVoid.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.85f)),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (badgeLabel.contains("RESET")) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(11.dp),
                                )
                            }
                            Text(
                                text = badgeLabel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (badgeHighlight) accentColor else MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = ctaLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                        )
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = ctaLabel,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (progressFraction != null) {
                    LinearProgressIndicator(
                        progress = { progressFraction.coerceIn(0f, 1f) },
                        color = accentColor,
                        trackColor = ObsidianVoid.copy(alpha = 0.72f),
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    metrics.forEach { metric ->
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.76f),
                            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = metric,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickDirectiveCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    containerColor: Color,
    highlightBorder: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(if (highlightBorder) 1.5.dp else 1.dp, if (highlightBorder) MorphinGold else BorderSteel),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.heightIn(min = 68.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                color = tint.copy(alpha = 0.18f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlightBorder) MorphinGold else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
