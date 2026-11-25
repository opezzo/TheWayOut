package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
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
import com.example.model.SavedFormationManager
import com.example.model.SpecialCampaignCatalog
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArcadePixelPanel
import com.example.ui.components.ArcadeSegmentedBar
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

/**
 * Zero-Scroll 1990s HD Pixel-Art Arcade Command Center (Home Screen).
 *
 * Portrait layout fits ALL essential Command Center activities on ONE screen with zero scrolling:
 * 1. Top Command & Active Squad Strip (Episode Quick-Deploy + 6 pixel Ranger portraits + Squad edit)
 * 2. Current Events Panel (HD pixel event artwork, featured Event Ranger portrait, progress & reset timer)
 * 3. Mid Split Row:
 *    - Left: Expeditions Hub (active runs, Turbo season, 500-Lv Pass progress)
 *    - Right: Battle Tower Hub (direct Standard / Advanced / Expert challenge chips + Tower score)
 * 4. Season Pass Panel (HD pixel pass artwork, active season theme, rank & segmented XP bar, claimable count)
 * 5. Bottom Arcade Command Bar (Global Leaderboard, Friends Leaderboard, Supply Vault, Grid Advisor)
 */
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

    val squadRangers = remember(profile.squadIds) {
        profile.squadIds.mapNotNull { GameCatalog.getRanger(it) }.take(6)
    }
    val teamPower = remember(profile.squadIds, profile.activeZordId, profile.activeCombinedZordId, data.rangers, data.zords) {
        SavedFormationManager.computeTeamPower(
            squadIds = profile.squadIds,
            activeZordId = profile.activeZordId,
            activeCombinedZordId = profile.activeCombinedZordId,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
        )
    }

    val passSnapshot = remember(profile) {
        BattlePassCatalog.computeProgressSnapshot(profile)
    }
    val passClaimableCount = remember(profile, data.rangers, data.zords) {
        BattlePassCatalog.countClaimableRewards(profile, data.rangers, data.zords)
    }
    val homeSummary = remember(profile, data.rangers, passSnapshot, passClaimableCount) {
        computeHomeActivitySummary(
            profile = profile,
            rangers = data.rangers,
            passClaimableCount = passClaimableCount,
        )
    }
    val activeExpeditionsCount = remember(profile.activeExpeditions) {
        ExpeditionEngine.activeDeployments(profile).size
    }
    val expPassSnapshot = remember(profile.expeditionPassXp, profile.claimedExpeditionPassLevels, profile.expeditionStats) {
        ExpeditionPassCatalog.computeSnapshot(profile)
    }

    val featuredEvent = remember(data.rangers) {
        SpecialCampaignCatalog.eventCampaigns.firstOrNull { evt ->
            data.rangers.none { it.rangerId == evt.featuredRangerId && it.unlocked }
        } ?: SpecialCampaignCatalog.eventCampaigns.first()
    }
    val featuredEventRanger = remember(featuredEvent.featuredRangerId) {
        GameCatalog.getRanger(featuredEvent.featuredRangerId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("command_home_no_scroll_root"),
    ) {
        CommandCenterLiveBackdrop(modifier = Modifier.fillMaxSize())

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 7.dp),
        ) {
            val isWide = maxWidth >= 600.dp
            val isCompactHeight = maxHeight < 560.dp
            val gap = if (isCompactHeight) 6.dp else 8.dp

            if (isWide) {
                // Wide / Tablet Canonical 2-Column Arcade Command Deck (also zero-scroll)
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    CommandSquadTelemetryStrip(
                        profile = profile,
                        teamPower = teamPower,
                        episodeNumber = currentEpisode.episodeNumber,
                        episodeTitle = currentEpisode.title,
                        squadRangers = squadRangers,
                        compact = isCompactHeight,
                        onDeployEpisode = { onLaunchMission(episodeMission) },
                        onEditSquad = { onNavigateTab("roster") },
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(gap),
                        ) {
                            HomeCurrentEventsPanel(
                                featuredEventTitle = featuredEvent.chapter.title,
                                featuredRangerId = featuredEventRanger?.id ?: "mmpr_ninjor",
                                featuredRangerName = featuredEventRanger?.name ?: "Ninjor",
                                featuredAccent = featuredEventRanger?.color ?: ArcadeNeonCyan,
                                summary = homeSummary,
                                compact = isCompactHeight,
                                onClick = { onNavigateTab("events") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1.1f),
                            )
                            HomeSeasonPassPanel(
                                snapshot = passSnapshot,
                                claimableCount = passClaimableCount,
                                compact = isCompactHeight,
                                onClick = { onNavigateTab("pass") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(0.9f),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(gap),
                        ) {
                            HomeExpeditionsPanel(
                                activeCount = activeExpeditionsCount,
                                expGems = profile.expeditionGems,
                                passLevel = expPassSnapshot.currentLevel,
                                passClaimable = expPassSnapshot.totalClaimableCount,
                                compact = isCompactHeight,
                                onClick = { onNavigateTab("expeditions") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            )
                            HomeBattleTowerPanel(
                                summary = homeSummary,
                                compact = isCompactHeight,
                                onOpenTowers = { onNavigateTab("towers") },
                                onSelectStandard = { onNavigateTab("tower_standard") },
                                onSelectAdvanced = { onNavigateTab("tower_advanced") },
                                onSelectExpert = { onNavigateTab("tower_expert") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            )
                        }
                    }
                    HomeLeaderboardsAndUtilityDock(
                        supplyKeys = profile.supplyKeys,
                        friendCount = profile.friendUids.size,
                        onOpenGlobalLeaderboard = { onNavigateTab("leaderboard_global") },
                        onOpenFriendsLeaderboard = { onNavigateTab("leaderboard_friends") },
                        onOpenSupplyVault = { onNavigateTab("roster") },
                        onOpenAdvisor = { onNavigateTab("advisor") },
                    )
                }
            } else {
                // Portrait Mobile — Strict ZERO-SCROLL Weighted Arcade Command Center
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    // 1. Compact Command Status, Story Quick-Deploy & 6-Ranger Pixel Strip
                    CommandSquadTelemetryStrip(
                        profile = profile,
                        teamPower = teamPower,
                        episodeNumber = currentEpisode.episodeNumber,
                        episodeTitle = currentEpisode.title,
                        squadRangers = squadRangers,
                        compact = isCompactHeight,
                        onDeployEpisode = { onLaunchMission(episodeMission) },
                        onEditSquad = { onNavigateTab("roster") },
                    )

                    // 2. Current Events Panel (Featured Artwork, Ranger, Progress, Rewards & Reset)
                    HomeCurrentEventsPanel(
                        featuredEventTitle = featuredEvent.chapter.title,
                        featuredRangerId = featuredEventRanger?.id ?: "mmpr_ninjor",
                        featuredRangerName = featuredEventRanger?.name ?: "Ninjor",
                        featuredAccent = featuredEventRanger?.color ?: ArcadeNeonCyan,
                        summary = homeSummary,
                        compact = isCompactHeight,
                        onClick = { onNavigateTab("events") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.08f),
                    )

                    // 3. Split Row: Expeditions (Left) + Battle Tower Std/Adv/Exp (Right)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.22f),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        HomeExpeditionsPanel(
                            activeCount = activeExpeditionsCount,
                            expGems = profile.expeditionGems,
                            passLevel = expPassSnapshot.currentLevel,
                            passClaimable = expPassSnapshot.totalClaimableCount,
                            compact = isCompactHeight,
                            onClick = { onNavigateTab("expeditions") },
                            modifier = Modifier
                                .weight(0.96f)
                                .fillMaxHeight(),
                        )
                        HomeBattleTowerPanel(
                            summary = homeSummary,
                            compact = isCompactHeight,
                            onOpenTowers = { onNavigateTab("towers") },
                            onSelectStandard = { onNavigateTab("tower_standard") },
                            onSelectAdvanced = { onNavigateTab("tower_advanced") },
                            onSelectExpert = { onNavigateTab("tower_expert") },
                            modifier = Modifier
                                .weight(1.04f)
                                .fillMaxHeight(),
                        )
                    }

                    // 4. Season Pass Panel (Artwork, Theme, Segmented Bar, Reward Preview)
                    HomeSeasonPassPanel(
                        snapshot = passSnapshot,
                        claimableCount = passClaimableCount,
                        compact = isCompactHeight,
                        onClick = { onNavigateTab("pass") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.88f),
                    )

                    // 5. Direct Leaderboards (Global + Friends) & Supply Vault / Advisor Dock
                    HomeLeaderboardsAndUtilityDock(
                        supplyKeys = profile.supplyKeys,
                        friendCount = profile.friendUids.size,
                        onOpenGlobalLeaderboard = { onNavigateTab("leaderboard_global") },
                        onOpenFriendsLeaderboard = { onNavigateTab("leaderboard_friends") },
                        onOpenSupplyVault = { onNavigateTab("roster") },
                        onOpenAdvisor = { onNavigateTab("advisor") },
                    )
                }
            }
        }
    }
}

@Composable
private fun CommandSquadTelemetryStrip(
    profile: PlayerProfile,
    teamPower: Int,
    episodeNumber: Int,
    episodeTitle: String,
    squadRangers: List<com.example.model.RangerDef>,
    compact: Boolean,
    onDeployEpisode: () -> Unit,
    onEditSquad: () -> Unit,
) {
    ArcadePixelPanel(
        borderColor = ArcadeNeonGold.copy(alpha = 0.85f),
        backgroundColor = ArcadePanelDeep.copy(alpha = 0.92f),
        showCornerRivets = false,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("command_center_live_console"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = if (compact) 5.dp else 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            // Active Squad Mini HD Pixel Portraits (clickable to edit 6v6 squad)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = onEditSquad)
                    .testTag("home_edit_squad_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = "LV.${profile.level} ${profile.callsign.uppercase()}",
                            fontFamily = PixelifySansFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        ArcadePixelBadge(
                            text = "PWR $teamPower",
                            accent = ArcadeNeonGold,
                            fontSize = 8.sp,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        squadRangers.forEach { ranger ->
                            val equippedSuit = BattlePassCatalog.equippedSuitForRanger(profile, ranger.id)
                            RangerPortraitThumbnail(
                                rangerId = ranger.id,
                                rangerName = ranger.name,
                                accentColor = equippedSuit?.trimAccent ?: ranger.color,
                                size = if (compact) 24.dp else 28.dp,
                                suitFormId = equippedSuit?.id,
                            )
                        }
                    }
                }
            }

            // Story Episode Quick-Deploy Arcade Button (>= 48dp touch height)
            Surface(
                onClick = onDeployEpisode,
                color = RangerCrimson,
                border = BorderStroke(1.5.dp, ArcadeNeonGold),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("deploy_story_episode_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Deploy to Episode $episodeNumber: $episodeTitle",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Column {
                        Text(
                            text = "EP.$episodeNumber",
                            fontFamily = PixelifySansFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = "DEPLOY",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ArcadeNeonGold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeCurrentEventsPanel(
    featuredEventTitle: String,
    featuredRangerId: String,
    featuredRangerName: String,
    featuredAccent: Color,
    summary: HomeActivitySummary,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArcadePixelPanel(
        borderColor = ArcadeNeonCyan,
        backgroundColor = ArcadePanelDeep,
        onClick = onClick,
        modifier = modifier.testTag("directive_character_events"),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_pixel_events_banner),
            contentDescription = "Current Events HD Pixel Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.90f),
                            ObsidianVoid.copy(alpha = 0.72f),
                            ObsidianVoid.copy(alpha = 0.42f),
                        ),
                    ),
                ),
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = if (compact) 6.dp else 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ArcadePixelBadge(
                        text = "LIVE EVENTS",
                        accent = ArcadeNeonCyan,
                        backgroundColor = ArcadeNeonCyan.copy(alpha = 0.24f),
                        fontSize = 8.5.sp,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = ArcadeNeonGold,
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = "RESET ${summary.utcResetFormatted}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ArcadeNeonGold,
                            maxLines = 1,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = featuredEventTitle.uppercase(),
                    fontFamily = PixelifySansFamily,
                    fontSize = if (compact) 14.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Featured: $featuredRangerName • Crystal Trials & Zord Shards",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.5.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ArcadePixelBadge(
                        text = "${summary.unlockedEventRangersCount}/${summary.totalEventCampaigns} RANGERS",
                        accent = DragonEmerald,
                        fontSize = 8.5.sp,
                    )
                    ArcadePixelBadge(
                        text = "${summary.crystalRunsRemaining} TRIALS LEFT",
                        accent = ArcadeNeonGold,
                        fontSize = 8.5.sp,
                    )
                }
            }

            // Featured Event Ranger HD Pixel Portrait + Arrow
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                RangerPortraitThumbnail(
                    rangerId = featuredRangerId,
                    rangerName = featuredRangerName,
                    accentColor = featuredAccent,
                    size = if (compact) 48.dp else 56.dp,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ENTER",
                        fontFamily = PixelifySansFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonCyan,
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Open Current Events",
                        tint = ArcadeNeonCyan,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeExpeditionsPanel(
    activeCount: Int,
    expGems: Long,
    passLevel: Int,
    passClaimable: Int,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArcadePixelPanel(
        borderColor = RangerCrimson,
        backgroundColor = ArcadePanelDeep,
        onClick = onClick,
        modifier = modifier.testTag("directive_expeditions_hub"),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_pixel_arena_cityscape),
            contentDescription = "Expeditions Hub Pixel Art",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.80f),
                            ObsidianVoid.copy(alpha = 0.90f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp, vertical = if (compact) 6.dp else 8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = null,
                        tint = RangerCrimson,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "EXPEDITIONS",
                        fontFamily = PixelifySansFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Open Expeditions Hub",
                    tint = RangerCrimson,
                    modifier = Modifier.size(15.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "TURBO SEASON",
                    fontFamily = PixelifySansFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArcadeNeonGold,
                    maxLines = 1,
                )
                Text(
                    text = if (activeCount > 0) "$activeCount Squad Run Active" else "5 Missions • Zord Links",
                    fontSize = 9.5.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "PASS LV.$passLevel/500",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (passClaimable > 0) ArcadeNeonEmerald else ArcadeNeonCyan,
                    )
                    Text(
                        text = "${expGems}G",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ArcadeNeonGold,
                    )
                }
                ArcadeSegmentedBar(
                    progress = (passLevel.toFloat() / 500f).coerceIn(0.04f, 1f),
                    fillColor = if (passClaimable > 0) ArcadeNeonEmerald else RangerCrimson,
                    segments = 10,
                    height = 7.dp,
                )
                if (passClaimable > 0) {
                    ArcadePixelBadge(
                        text = "$passClaimable CLAIMABLE",
                        accent = ArcadeNeonEmerald,
                        fontSize = 8.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeBattleTowerPanel(
    summary: HomeActivitySummary,
    compact: Boolean,
    onOpenTowers: () -> Unit,
    onSelectStandard: () -> Unit,
    onSelectAdvanced: () -> Unit,
    onSelectExpert: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArcadePixelPanel(
        borderColor = ShadowViolet,
        backgroundColor = ArcadePanelDeep,
        onClick = onOpenTowers,
        modifier = modifier.testTag("directive_battle_towers"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ShadowViolet.copy(alpha = 0.24f),
                            ObsidianVoid.copy(alpha = 0.92f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp, vertical = if (compact) 6.dp else 8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = ShadowViolet,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "BATTLE TOWER",
                        fontFamily = PixelifySansFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                    )
                }
                Text(
                    text = "${summary.towerScore}PT",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ArcadeNeonGold,
                )
            }

            // Direct clickable chips for Standard, Advanced, and Expert challenges
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                TowerTierMiniRow(
                    label = "STD",
                    bossHint = "Wolf",
                    floorText = "F${summary.standardHighestFloor}/100",
                    accent = ArcadeNeonCyan,
                    onClick = onSelectStandard,
                    testTagName = "home_tower_standard_chip",
                )
                TowerTierMiniRow(
                    label = "ADV",
                    bossHint = "Zeo Gold",
                    floorText = "F${summary.advancedHighestFloor}/100",
                    accent = ArcadeNeonGold,
                    onClick = onSelectAdvanced,
                    testTagName = "home_tower_advanced_chip",
                )
                TowerTierMiniRow(
                    label = "EXP",
                    bossHint = "Zedd",
                    floorText = "F${summary.expertHighestFloor}/50",
                    accent = RangerCrimson,
                    onClick = onSelectExpert,
                    testTagName = "home_tower_expert_chip",
                )
            }
        }
    }
}

@Composable
private fun TowerTierMiniRow(
    label: String,
    bossHint: String,
    floorText: String,
    accent: Color,
    onClick: () -> Unit,
    testTagName: String,
) {
    Surface(
        onClick = onClick,
        color = ObsidianVoid.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.72f)),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTagName),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = label,
                    fontFamily = PixelifySansFamily,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
                Text(
                    text = bossHint,
                    fontSize = 8.5.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = floorText,
                style = MaterialTheme.typography.labelMedium,
                fontSize = 9.sp,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
private fun HomeSeasonPassPanel(
    snapshot: com.example.model.SeasonalPassProgressSnapshot,
    claimableCount: Int,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rankLabel = if (snapshot.isPrestigeActive && snapshot.prestigeRanks > 0) {
        "RANK ${BattlePassCatalog.MAX_BASE_RANK}+${snapshot.prestigeRanks}"
    } else {
        "RANK ${snapshot.baseRank}/${BattlePassCatalog.MAX_BASE_RANK}"
    }

    ArcadePixelPanel(
        borderColor = if (claimableCount > 0) ArcadeNeonGold else snapshot.trackId.accentColor,
        backgroundColor = ArcadePanelDeep,
        onClick = onClick,
        modifier = modifier.testTag("directive_morphin_pass"),
    ) {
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
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.92f),
                            ObsidianVoid.copy(alpha = 0.78f),
                            ObsidianVoid.copy(alpha = 0.56f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = if (compact) 6.dp else 8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stars,
                        contentDescription = null,
                        tint = ArcadeNeonGold,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "SEASON PASS • ${snapshot.trackId.shortLabel.uppercase()}",
                        fontFamily = PixelifySansFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ArcadePixelBadge(
                    text = if (claimableCount > 0) "$claimableCount CLAIM!" else rankLabel,
                    accent = if (claimableCount > 0) ArcadeNeonEmerald else ArcadeNeonGold,
                    fontSize = 8.5.sp,
                )
            }

            ArcadeSegmentedBar(
                progress = snapshot.tierProgressFraction,
                fillColor = snapshot.trackId.accentColor,
                segments = 16,
                height = 8.dp,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${snapshot.xpIntoCurrentTier}/${snapshot.tierXpSpan} XP • ${snapshot.trackId.subtitle}",
                    fontSize = 9.5.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "REWARDS",
                        fontFamily = PixelifySansFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Open Season Pass",
                        tint = ArcadeNeonGold,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeLeaderboardsAndUtilityDock(
    supplyKeys: Long,
    friendCount: Int,
    onOpenGlobalLeaderboard: () -> Unit,
    onOpenFriendsLeaderboard: () -> Unit,
    onOpenSupplyVault: () -> Unit,
    onOpenAdvisor: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HomeDockActionTile(
            title = "GLOBAL",
            subtitle = "RANK",
            icon = Icons.Filled.Public,
            accent = ArcadeNeonEmerald,
            onClick = onOpenGlobalLeaderboard,
            modifier = Modifier
                .weight(1f)
                .testTag("directive_leaderboard"),
        )
        HomeDockActionTile(
            title = "FRIENDS",
            subtitle = "$friendCount LINKED",
            icon = Icons.Filled.Groups,
            accent = ArcadeNeonCyan,
            onClick = onOpenFriendsLeaderboard,
            modifier = Modifier
                .weight(1f)
                .testTag("directive_leaderboard_friends"),
        )
        HomeDockActionTile(
            title = "VAULT",
            subtitle = "$supplyKeys KEYS",
            icon = Icons.Filled.Inventory2,
            accent = ArcadeNeonGold,
            highlight = supplyKeys > 0L,
            onClick = onOpenSupplyVault,
            modifier = Modifier
                .weight(1f)
                .testTag("directive_supply_pods"),
        )
        HomeDockActionTile(
            title = "ZORDON",
            subtitle = "ADVISOR",
            icon = Icons.Filled.AutoAwesome,
            accent = ShadowViolet,
            onClick = onOpenAdvisor,
            modifier = Modifier
                .weight(1f)
                .testTag("directive_grid_advisor"),
        )
    }
}

@Composable
private fun HomeDockActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    highlight: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArcadePixelPanel(
        borderColor = if (highlight) ArcadeNeonGold else accent.copy(alpha = 0.80f),
        backgroundColor = ArcadePanelDeep.copy(alpha = 0.94f),
        showCornerRivets = false,
        onClick = onClick,
        modifier = modifier.heightIn(min = 50.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = title,
                    fontFamily = PixelifySansFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                )
            }
            Text(
                text = subtitle,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlight) ArcadeNeonGold else accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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
