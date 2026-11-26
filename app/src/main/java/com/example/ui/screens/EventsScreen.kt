package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import com.example.R
import com.example.combat.ZordArtPreview
import com.example.model.GameCatalog
import com.example.model.MaterialFarmingCatalog
import com.example.model.MaterialFarmingEventDef
import com.example.model.MissionDef
import com.example.model.PlayerProfile
import com.example.model.SpecialCampaignCatalog
import com.example.model.ZordEventCampaignDef
import com.example.ui.state.ColorCrystalTrialsUiTempState
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

/**
 * Dedicated top-level Events Tab hosting all Character Unlock Event Campaigns.
 * Every campaign added to [SpecialCampaignCatalog.eventCampaigns] displays with its custom artwork banner
 * and concludes by unlocking the featured Ranger at base stats (Lv. 1 • 1★, no upgrades).
 */
@Composable
fun EventsScreen(
    data: GameDashboardData,
    onLaunchMission: (MissionDef) -> Unit,
    onClaimChapterChest: (String) -> Unit,
    onClaimAllChapterChests: (String) -> Unit = {},
    colorCrystalsSession: ColorCrystalTrialsUiTempState? = null,
    onUpdateColorCrystalsSession: ((ColorCrystalTrialsUiTempState) -> ColorCrystalTrialsUiTempState) -> Unit = {},
) {
    val events = SpecialCampaignCatalog.eventCampaigns
    val zordEvents = SpecialCampaignCatalog.zordEventCampaigns
    val unlockedEventCount = remember(data.rangers, events) {
        events.count { event ->
            data.rangers.any { it.rangerId == event.featuredRangerId && it.unlocked }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("events_screen_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 1. Galactic Event Console Hub Banner
        item(key = "events_hub_hero_banner") {
            EventsHubHeroBanner(
                activeEventsCount = events.size + zordEvents.size,
                unlockedEventRangers = unlockedEventCount,
            )
        }

        // 2. Active Character Unlock Campaigns Header
        item(key = "active_events_section_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stars,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "ACTIVE CHARACTER CAMPAIGNS",
                        style = MaterialTheme.typography.titleMedium,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "${events.size} LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        // 3. All Character Unlock Event Campaigns (In Space Silver, Ninjor, MMPR Pink & Future Campaigns)
        items(events, key = { it.id }) { event ->
            CharacterEventCampaignCard(
                event = event,
                data = data,
                onLaunchMission = onLaunchMission,
                onClaimChapterChest = onClaimChapterChest,
                onClaimAllChapterChests = onClaimAllChapterChests,
                defaultExpanded = true,
            )
        }

        // 3B. Active Zord Unlock Campaigns Header & Cards (White Falconzord)
        item(key = "active_zord_events_section_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = DragonEmerald,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "ACTIVE ZORD UNLOCK EVENTS",
                        style = MaterialTheme.typography.titleMedium,
                        color = DragonEmerald,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "${zordEvents.size} ZORD EVENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        items(zordEvents, key = { it.id }) { zordEvent ->
            ZordEventCampaignCard(
                event = zordEvent,
                data = data,
                onLaunchMission = onLaunchMission,
                onClaimChapterChest = onClaimChapterChest,
                onClaimAllChapterChests = onClaimAllChapterChests,
            )
        }

        // 4. Earmarked Color-Aligned Crystal Trials (Small, Medium, Large & Super Charged Gems)
        item(key = "color_crystal_trials_section") {
            ColorCrystalTrialsSection(
                profile = data.profile,
                onLaunchMission = onLaunchMission,
                colorCrystalsSession = colorCrystalsSession,
                onUpdateColorCrystalsSession = onUpdateColorCrystalsSession,
            )
        }

        // 5. Dedicated Material Farming Events (Power Coins, Upgrade Cores, XAZord Crystals, Morphin Supply)
        item(key = "material_farming_events_section") {
            MaterialFarmingEventsSection(
                profile = data.profile,
                onLaunchMission = onLaunchMission,
            )
        }

        // 5. Upcoming Ranger Event Transmissions Scanner Card (status readout only — no dead-end buttons)
        item(key = "upcoming_events_scanner") {
            Card(
                colors = CardDefaults.cardColors(containerColor = MetallicGunmetal),
                border = BorderStroke(1.dp, MetallicChrome.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("events_upcoming_scanner_card"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Radar,
                                contentDescription = null,
                                tint = MorphinGold,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "MORPHER SIGNAL SCANNER • MORE RANGERS INCOMING",
                            style = MaterialTheme.typography.labelMedium,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "All upcoming seasonal Character Campaigns deploy directly to this Events Console. Completing each campaign's final stage unlocks its featured Ranger at Base Rank (Lv. 1 • 1★) ready for custom training in your Roster.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MetallicSilver,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EventsHubHeroBanner(
    activeEventsCount: Int,
    unlockedEventRangers: Int,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = 2.dp,
            brush = Brush.horizontalGradient(listOf(MorphinGold, MetallicChrome, CyberCyan)),
        ),
        shape = com.example.ui.theme.ArcadePixelShapeSmall,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("events_hub_banner_card"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_pixel_events_banner),
                    contentDescription = "Command Center HD pixel-art events hub banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to ObsidianVoid.copy(alpha = 0.58f),
                                    0.42f to Color.Transparent,
                                    1.0f to ObsidianVoid.copy(alpha = 0.94f),
                                ),
                            ),
                        ),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, MorphinGold),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MorphinGold,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "COMMAND CENTER EVENTS CONSOLE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    Surface(
                        color = CommandDeck.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "$unlockedEventRangers/$activeEventsCount UNLOCKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "CHARACTER UNLOCK EVENTS",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Limited-run Ranger trials ending in a guaranteed base-rank unlock",
                        style = MaterialTheme.typography.bodySmall,
                        color = MetallicSilver,
                    )
                }
            }

            // Explicit Base-Character Unlock Rules Readout Strip
            Surface(
                color = CommandDeck,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "EVENT RULE: Clear a campaign's final boss stage to recruit the Base Character (Lv. 1 • 1★) & permanently unlock its Post-Event Crystal Farm.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun MaterialFarmingEventsSection(
    profile: PlayerProfile,
    onLaunchMission: (MissionDef) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("material_farming_events_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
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
                Icon(
                    imageVector = Icons.Filled.Build,
                    contentDescription = null,
                    tint = DragonEmerald,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "MATERIAL FARMING EVENTS",
                    style = MaterialTheme.typography.titleMedium,
                    color = DragonEmerald,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = "3 RUNS / DAY • UTC",
                    style = MaterialTheme.typography.labelSmall,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        Text(
            text = "Dedicated daily farming operations for Power Coins, Upgrade Cores, XAZord Crystals, and Morphin Supply caches.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )

        MaterialFarmingCatalog.materialEvents.forEach { event ->
            MaterialFarmingEventCard(
                event = event,
                profile = profile,
                onDeploy = { onLaunchMission(event.missionDef) },
            )
        }
    }
}

@Composable
private fun MaterialFarmingEventCard(
    event: MaterialFarmingEventDef,
    profile: PlayerProfile,
    onDeploy: () -> Unit,
) {
    val runsLeft = MaterialFarmingCatalog.runsRemainingToday(profile, event.missionDef.id)
    val canDeploy = runsLeft > 0

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.3.dp, event.accentColor.copy(alpha = if (canDeploy) 0.8f else 0.35f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("material_farm_card_${event.id}"),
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            color = event.accentColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, event.accentColor),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = event.materialType.shortBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = event.accentColor,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = event.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, if (canDeploy) DragonEmerald else BorderSteel),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "$runsLeft/${event.maxDailyRuns} LEFT",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (canDeploy) DragonEmerald else TextSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = event.rewardSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = MorphinGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onDeploy,
                    enabled = canDeploy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = event.accentColor,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = MetallicGunmetal,
                        disabledContentColor = MetallicChrome,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("deploy_material_farm_${event.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (canDeploy) "DEPLOY" else "LIMIT 0/${event.maxDailyRuns}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
fun ZordEventCampaignCard(
    event: ZordEventCampaignDef,
    data: GameDashboardData,
    onLaunchMission: (MissionDef) -> Unit,
    onClaimChapterChest: (String) -> Unit,
    onClaimAllChapterChests: (String) -> Unit = {},
) {
    val profile = data.profile
    val zordDef = remember(event.featuredZordId) { GameCatalog.getZord(event.featuredZordId) }
    val ownedZord = remember(event.featuredZordId, data.zords) {
        data.zords.find { it.zordId == event.featuredZordId }
    }
    val isZordUnlocked = ownedZord?.unlocked == true
    val finalStageId = event.stages.lastOrNull()?.id
    val isFinalStageCleared = finalStageId != null && (profile.missionStars[finalStageId] ?: 0L) >= 1L
    val isShardFarmUnlocked = isZordUnlocked || isFinalStageCleared
    val earnedStars = remember(profile.missionStars, event.id) {
        SpecialCampaignCatalog.earnedStarsForZordEvent(profile.missionStars, event)
    }
    val maxStars = event.stages.size * 3

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.horizontalGradient(listOf(event.accentColor, MorphinGold, CyberCyan)),
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zord_event_campaign_card_${event.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Event Banner + Featured Zord Identity Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
            ) {
                Image(
                    painter = painterResource(id = event.bannerRes),
                    contentDescription = "${event.title} event banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to ObsidianVoid.copy(alpha = 0.55f),
                                    0.45f to Color.Transparent,
                                    1.0f to ObsidianVoid.copy(alpha = 0.95f),
                                ),
                            ),
                        ),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, MorphinGold),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "FIRST ZORD EVENT • ${event.featuredSeason.label.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }

                    Surface(
                        color = if (isZordUnlocked) SuccessGreen.copy(alpha = 0.25f) else CommandDeck.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, if (isZordUnlocked) SuccessGreen else MorphinGold),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = if (isZordUnlocked) "ZORD UNLOCKED • ${ownedZord?.stars ?: 1}★ P${ownedZord?.prestigeLevel ?: 0}" else "DIRECT UNLOCK ON STAGE 3",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isZordUnlocked) SuccessGreen else MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (zordDef != null) {
                        ZordArtPreview(
                            zordId = zordDef.id,
                            zordName = zordDef.name,
                            primaryColor = zordDef.color,
                            accentColor = zordDef.accentColor,
                            modifier = Modifier.size(64.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = event.title.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = event.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MetallicSilver,
                        )
                        Text(
                            text = "Campaign Stars: $earnedStars / $maxStars ★ • Shards Owned: ${ownedZord?.shards ?: 0L}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = event.loreBrief,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )

                val claimableZordEventChests = event.starChests.count { chest ->
                    chest.id !in profile.claimedChapterChests && earnedStars >= chest.requiredStars
                }
                if (claimableZordEventChests > 0) {
                    Button(
                        onClick = { onClaimAllChapterChests(event.chapter.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MorphinGold,
                            contentColor = ObsidianVoid,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("claim_all_event_chests_${event.id}"),
                    ) {
                        Text(
                            text = "CLAIM ALL EVENT CHESTS ($claimableZordEventChests)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                // Star Milestone Chests Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    event.starChests.forEach { chest ->
                        val claimed = chest.id in profile.claimedChapterChests
                        val unlocked = earnedStars >= chest.requiredStars
                        val claimable = unlocked && !claimed
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    claimable -> MorphinGold
                                    claimed -> SuccessGreen
                                    else -> BorderSteel
                                },
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "${chest.requiredStars}★ CHEST",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) MorphinGold else TextSecondary,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "+${chest.rewardCoins}C • +${chest.rewardCrystals}M",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                )
                                Button(
                                    onClick = { onClaimChapterChest(chest.id) },
                                    enabled = claimable,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (claimable) MorphinGold else MetallicGunmetal,
                                        contentColor = ObsidianVoid,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("claim_zord_event_chest_${chest.id}"),
                                ) {
                                    Text(
                                        text = when {
                                            claimed -> "CLAIMED"
                                            claimable -> "CLAIM"
                                            else -> "LOCKED"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }

                // Progression Stages (WF-1, WF-2, WF-3 Final Direct Unlock Stage)
                event.stages.forEachIndexed { idx, stage ->
                    val mission = stage.missionDef
                    val stars = (profile.missionStars[mission.id] ?: 0L).toInt().coerceIn(0, 3)
                    val isFinalStage = idx == event.stages.lastIndex
                    val isCleared = stars >= 1

                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(
                            width = if (isFinalStage) 1.5.dp else 1.dp,
                            color = when {
                                isCleared -> SuccessGreen.copy(alpha = 0.75f)
                                isFinalStage -> MorphinGold
                                else -> BorderSteel
                            },
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zord_event_stage_${mission.id}"),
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${mission.stageCode} • ${mission.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isFinalStage) MorphinGold else TextPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = "Boss: ${mission.bossName} • Rec. Power ${mission.recommendedPower}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberCyan,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    (1..3).forEach { s ->
                                        Icon(
                                            imageVector = if (s <= stars) Icons.Filled.Star else Icons.Filled.StarBorder,
                                            contentDescription = null,
                                            tint = if (s <= stars) MorphinGold else BorderSteel,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }

                            Text(
                                text = stage.tacticalHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )

                            if (isFinalStage) {
                                Surface(
                                    color = MorphinGold.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, MorphinGold),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = if (isZordUnlocked) {
                                            "DIRECT ZORD UNLOCK CLAIMED: ${zordDef?.name ?: "White Falconzord"} is active in your Zord Hangar!"
                                        } else {
                                            "FINAL STAGE REWARD: Directly unlocks ${zordDef?.name ?: "White Falconzord"} (Lv. 1 • 1★ • No shard gate) & unlocks repeatable Shard Trial!"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MorphinGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "+${mission.rewardCoins} Coins • +${mission.rewardCrystals} Crystals",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DragonEmerald,
                                    fontWeight = FontWeight.Bold,
                                )
                                Button(
                                    onClick = { onLaunchMission(mission) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFinalStage) MorphinGold else DragonEmerald,
                                        contentColor = ObsidianVoid,
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("deploy_zord_event_stage_${mission.id}"),
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isFinalStage && !isZordUnlocked) "DEPLOY FOR ZORD UNLOCK" else "DEPLOY",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }

                // Repeatable Post-Unlock White Falconzord Shard-Farming Stage (WF-FARM)
                val farmStage = event.postEventShardFarmStage
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = if (isShardFarmUnlocked) CyberCyan else BorderSteel,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("zord_event_shard_farm_${event.id}"),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = if (isShardFarmUnlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (isShardFarmUnlocked) CyberCyan else TextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column {
                                    Text(
                                        text = "${farmStage.stageCode} • ${farmStage.title} (REPEATABLE SHARD FARM)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isShardFarmUnlocked) CyberCyan else TextSecondary,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = "Awards +${event.shardFarmPerWin} ${zordDef?.name ?: "White Falconzord"} Shards per victory for 5-Star & Prestige upgrades",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MorphinGold,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (isShardFarmUnlocked) {
                                "Repeatable stage unlocked! Farm ${zordDef?.name ?: "White Falconzord"} Shards (currently ${ownedZord?.shards ?: 0L} owned) to upgrade from 1★ to 5★ and Prestige."
                            } else {
                                "Locked until Stage ${event.stages.lastOrNull()?.missionDef?.stageCode ?: "WF-3"} is cleared and ${zordDef?.name ?: "White Falconzord"} is unlocked."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )

                        Button(
                            onClick = { onLaunchMission(farmStage) },
                            enabled = isShardFarmUnlocked,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberCyan,
                                contentColor = ObsidianVoid,
                                disabledContainerColor = MetallicGunmetal,
                                disabledContentColor = TextSecondary,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("deploy_zord_shard_farm_${event.id}"),
                        ) {
                            Icon(
                                imageVector = if (isShardFarmUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isShardFarmUnlocked) {
                                    "FARM +${event.shardFarmPerWin} FALCONZORD SHARDS"
                                } else {
                                    "CLEAR STAGE WF-3 TO UNLOCK SHARD FARM"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }
}
