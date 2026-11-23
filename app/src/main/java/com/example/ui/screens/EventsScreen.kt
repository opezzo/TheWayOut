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
import com.example.R
import com.example.model.MaterialFarmingCatalog
import com.example.model.MaterialFarmingEventDef
import com.example.model.MissionDef
import com.example.model.PlayerProfile
import com.example.model.SpecialCampaignCatalog
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

/**
 * Dedicated top-level Events Tab hosting all Character Unlock Event Campaigns.
 * Every campaign added to [SpecialCampaignCatalog.eventCampaigns] displays with its custom artwork banner
 * and concludes by unlocking the featured Ranger at base stats (Lv. 1 • 1★ • Gear Tier 1, no upgrades).
 */
@Composable
fun EventsScreen(
    data: GameDashboardData,
    onLaunchMission: (MissionDef) -> Unit,
    onClaimChapterChest: (String) -> Unit,
) {
    val events = SpecialCampaignCatalog.eventCampaigns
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
                activeEventsCount = events.size,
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

        // 3. All Character Unlock Event Campaigns (In Space Blue Ranger, Ninjor & Future Campaigns)
        items(events, key = { it.id }) { event ->
            CharacterEventCampaignCard(
                event = event,
                data = data,
                onLaunchMission = onLaunchMission,
                onClaimChapterChest = onClaimChapterChest,
                defaultExpanded = true,
            )
        }

        // 4. Earmarked Color-Aligned Crystal Trials (Small, Medium, Large & Super Charged Gems)
        item(key = "color_crystal_trials_section") {
            ColorCrystalTrialsSection(
                profile = data.profile,
                onLaunchMission = onLaunchMission,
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
                            text = "All upcoming seasonal Character Campaigns deploy directly to this Events Console. Completing each campaign's final stage unlocks its featured Ranger at Base Rank (Lv. 1 • 1★ • Gear T1) ready for custom training in your Roster.",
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
            width = 1.5.dp,
            brush = Brush.horizontalGradient(listOf(MorphinGold, MetallicChrome, CyberCyan)),
        ),
        shape = RoundedCornerShape(18.dp),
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
                    painter = painterResource(id = R.drawable.img_events_hub_banner),
                    contentDescription = "Command Center Character Unlock Events hub banner",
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
                        text = "EVENT RULE: Clear a campaign's final boss stage to recruit the Base Character (Lv. 1 • 1★ • Gear T1) & permanently unlock its Post-Event Crystal Farm.",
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
