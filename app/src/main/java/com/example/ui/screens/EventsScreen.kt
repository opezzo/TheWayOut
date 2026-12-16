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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.draw.clip
import com.example.combat.RetroAbilityIcon
import com.example.model.ArchetypeCatalog
import com.example.model.BaseZordUnlockSpec
import com.example.model.CampaignCatalog
import com.example.model.CampaignMissionDef
import com.example.ui.components.EnemyArchetypePreviewRow
import com.example.ui.components.ZordPixelPortraitThumbnail
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import com.example.R
import com.example.combat.ZordArtPreview
import com.example.model.CampaignChapterDef
import com.example.model.ChapterStarChestDef
import com.example.model.EventRotationCatalog
import com.example.model.GameCatalog
import com.example.model.MaterialFarmType
import com.example.model.MaterialFarmingCatalog
import com.example.model.MaterialFarmingEventDef
import com.example.model.MissionDef
import com.example.model.PerformanceRatingConfig
import com.example.model.PlayerProfile
import com.example.model.SpecialCampaignCatalog
import com.example.model.WeeklyEventRotationState
import com.example.model.ZordEventCampaignDef
import com.example.model.ZordMaterialCatalog
import com.example.model.ZordMaterialId
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.UniversalMaterialBannerFlow
import com.example.ui.state.ColorCrystalTrialsUiTempState
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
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
    rotationState: WeeklyEventRotationState = EventRotationCatalog.activeRotationFor(),
) {
    val events = SpecialCampaignCatalog.eventCampaigns
    val zordEvents = SpecialCampaignCatalog.zordEventCampaigns
    val unlockedEventCount = remember(data.rangers, events) {
        events.count { event ->
            data.rangers.any { it.rangerId == event.featuredRangerId && it.unlocked }
        }
    }

    val rotatedUnclaimedChapters = remember(
        rotationState.weekIndex,
        data.profile.missionStars,
        data.profile.activityBestStars,
        data.profile.claimedChapterChests,
    ) {
        val chapters = rotationState.rotatedOutCharacterEvents.map { it.chapter } +
            rotationState.rotatedOutZordEvents.map { it.chapter }
        chapters.mapNotNull { chapter ->
            val claimable = chapter.starChests.filter { chest ->
                CampaignCatalog.isChestClaimable(
                    chest = chest,
                    chapter = chapter,
                    missionStars = data.profile.missionStars,
                    claimedChests = data.profile.claimedChapterChests,
                    activityBestStars = data.profile.activityBestStars,
                )
            }
            if (claimable.isNotEmpty()) chapter to claimable else null
        }
    }

    val rotatedUnlockedCharFarms = remember(rotationState.weekIndex, data.profile.missionStars) {
        rotationState.rotatedOutCharacterEvents.mapNotNull { event ->
            val farm = MaterialFarmingCatalog.postEventFarmForCampaign(event.id)
            if (farm != null && MaterialFarmingCatalog.isPostEventFarmUnlocked(farm, data.profile.missionStars)) {
                event to farm
            } else {
                null
            }
        }
    }

    val rotatedUnlockedZordFarms = remember(
        rotationState.weekIndex,
        data.profile.missionStars,
        data.profile.activityBestStars,
    ) {
        rotationState.rotatedOutZordEvents.filter { zEvent ->
            SpecialCampaignCatalog.isZordEventFinalBossCleared(zEvent, data.profile)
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
                activeEventsCount = rotationState.activeRotatingSlotCount,
                unlockedEventRangers = unlockedEventCount,
                totalEventRangers = events.size,
            )
        }

        // 2. Informed Pre-Commitment Activity Brief
        item(key = "events_activity_brief") {
            com.example.ui.components.ActivityBriefStrip(
                tag = "events_activity_brief",
                title = "Live Events, Weekly Rotation & Permanent Trials",
                summaryLine = "$unlockedEventCount/${events.size} Event Rangers Unlocked • ${rotationState.activeRotatingSlotCount} Weekly Rotating Slots • ${rotationState.permanentZordEvents.size} Permanent Post-Act Zord Events",
                accentColor = CyberCyan,
                details = listOf(
                    "Weekly Event Rotation" to "2 active rotating slots (1 Character Event + 1 Zord Event) reset Monday 00:00 UTC. Progress, unlocks, chests & unlocked farms carry forward.",
                    "Hero & Zord Events" to "Earn up to 5★ per stage. Clear the final stage to unlock the featured Ranger or Zord & its permanent repeatable farm.",
                    "Color Crystal & Material Farms" to "Permanent daily run allowances (reset 00:00 UTC) stay accessible every week.",
                ),
            )
        }

        // 3. Weekly Rotation Status Banner (2 Active Rotating Slots, Server-Controlled Clock)
        item(key = "weekly_event_rotation_banner") {
            WeeklyEventRotationBanner(rotationState = rotationState)
        }

        // 4. Weekly Rotating Slot 1: Featured Character Unlock Event
        item(key = "weekly_slot_character_${rotationState.characterEvent.id}") {
            Box(modifier = Modifier.testTag("weekly_rotation_slot_character")) {
                CharacterEventCampaignCard(
                    event = rotationState.characterEvent,
                    data = data,
                    onLaunchMission = onLaunchMission,
                    onClaimChapterChest = onClaimChapterChest,
                    onClaimAllChapterChests = onClaimAllChapterChests,
                )
            }
        }

        // 5. Weekly Rotating Slot 2: Featured Zord Unlock Event
        item(key = "weekly_slot_zord_${rotationState.zordEvent.id}") {
            Box(modifier = Modifier.testTag("weekly_rotation_slot_zord")) {
                ZordEventCampaignCard(
                    event = rotationState.zordEvent,
                    data = data,
                    onLaunchMission = onLaunchMission,
                    onClaimChapterChest = onClaimChapterChest,
                    onClaimAllChapterChests = onClaimAllChapterChests,
                )
            }
        }

        // 6. Continuity: Claimable Star Chests Earned on Currently Rotated-Out Events
        if (rotatedUnclaimedChapters.isNotEmpty()) {
            item(key = "rotated_event_unclaimed_rewards_section") {
                RotatedEventUnclaimedChestsCard(
                    unclaimedChapters = rotatedUnclaimedChapters,
                    onClaimChapterChest = onClaimChapterChest,
                    onClaimAllChapterChests = onClaimAllChapterChests,
                )
            }
        }

        // 7. Continuity: Already-Unlocked Post-Event Crystal & Zord Shard Farms (always playable even when parent rotates)
        if (rotatedUnlockedCharFarms.isNotEmpty() || rotatedUnlockedZordFarms.isNotEmpty()) {
            item(key = "rotated_event_unlocked_farms_section") {
                RotatedEventUnlockedFarmsCard(
                    profile = data.profile,
                    unlockedCharFarms = rotatedUnlockedCharFarms,
                    unlockedZordFarms = rotatedUnlockedZordFarms,
                    onLaunchMission = onLaunchMission,
                )
            }
        }

        // 8. Permanent Post-Act Zord Events (Always Available After Required Act Completion)
        item(key = "permanent_post_act_events_header") {
            PermanentPostActEventsHeader(count = rotationState.permanentZordEvents.size)
        }

        items(rotationState.permanentZordEvents, key = { it.id }) { zordEvent ->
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

        // 5. Dedicated Material Farming Events (Power Coins, Upgrade Cores, X-A Alloys, Zord Mat X/Y/Z, Morphin Supply, Grid Creds)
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
    totalEventRangers: Int,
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
                    .aspectRatio(16f / 4.5f),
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
                                    0.0f to ObsidianVoid.copy(alpha = 0.65f),
                                    0.32f to Color.Transparent,
                                    1.0f to ObsidianVoid.copy(alpha = 0.95f),
                                ),
                            ),
                        ),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, MorphinGold),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MorphinGold,
                                modifier = Modifier.size(11.dp),
                            )
                            Text(
                                text = "COMMAND CENTER EVENTS CONSOLE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                            )
                        }
                    }

                    Surface(
                        color = CommandDeck.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "$unlockedEventRangers/$totalEventRangers UNLOCKED • $activeEventsCount SLOTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = "CHARACTER UNLOCK EVENTS",
                        fontFamily = PixelifySansFamily,
                        fontSize = 15.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Limited-run Ranger trials ending in a guaranteed base-rank unlock",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 10.5.sp,
                        color = MetallicSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Explicit Base-Character Unlock Rules Readout Strip
            Surface(
                color = CommandDeck,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(14.dp),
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

private data class MaterialFarmRewardEntry(
    val kind: CanonicalResourceKind,
    val amount: Int,
    val ownedBalance: Long,
)

private fun MaterialFarmType.canonicalKind(): CanonicalResourceKind = when (this) {
    MaterialFarmType.POWER_COINS -> CanonicalResourceKind.POWER_COINS
    MaterialFarmType.UPGRADE_CORES -> CanonicalResourceKind.UPGRADE_CORES
    MaterialFarmType.ZORD_ALLOY_XA -> CanonicalResourceKind.ZORD_ALLOY_XA
    MaterialFarmType.ZORD_MATERIALS -> CanonicalResourceKind.ZORD_MAT_X
    MaterialFarmType.MORPHIN_SUPPLY -> CanonicalResourceKind.MORPHIN_CRYSTALS
    MaterialFarmType.GRID_CREDS -> CanonicalResourceKind.GRID_CREDS
}

private fun buildMaterialFarmRewards(
    mission: MissionDef,
    profile: PlayerProfile,
): List<MaterialFarmRewardEntry> = buildList {
    if (mission.rewardCoins > 0) {
        add(MaterialFarmRewardEntry(CanonicalResourceKind.POWER_COINS, mission.rewardCoins, profile.powerCoins))
    }
    if (mission.rewardCores > 0) {
        add(MaterialFarmRewardEntry(CanonicalResourceKind.UPGRADE_CORES, mission.rewardCores, profile.upgradeCores))
    }
    if (mission.rewardAlloys > 0) {
        add(MaterialFarmRewardEntry(CanonicalResourceKind.ZORD_ALLOY_XA, mission.rewardAlloys, profile.zordAlloys))
    }
    if (mission.rewardMaterialX > 0) {
        add(
            MaterialFarmRewardEntry(
                CanonicalResourceKind.ZORD_MAT_X,
                mission.rewardMaterialX,
                ZordMaterialCatalog.materialBalance(profile, ZordMaterialId.X),
            ),
        )
    }
    if (mission.rewardMaterialY > 0) {
        add(
            MaterialFarmRewardEntry(
                CanonicalResourceKind.ZORD_MAT_Y,
                mission.rewardMaterialY,
                ZordMaterialCatalog.materialBalance(profile, ZordMaterialId.Y),
            ),
        )
    }
    if (mission.rewardMaterialZ > 0) {
        add(
            MaterialFarmRewardEntry(
                CanonicalResourceKind.ZORD_MAT_Z,
                mission.rewardMaterialZ,
                ZordMaterialCatalog.materialBalance(profile, ZordMaterialId.Z),
            ),
        )
    }
    if (mission.rewardCrystals > 0) {
        add(MaterialFarmRewardEntry(CanonicalResourceKind.MORPHIN_CRYSTALS, mission.rewardCrystals, profile.morphinCrystals))
    }
    if (mission.rewardKeys > 0) {
        add(MaterialFarmRewardEntry(CanonicalResourceKind.SUPPLY_KEYS, mission.rewardKeys, profile.supplyKeys))
    }
    if (mission.rewardGridCreds > 0) {
        add(MaterialFarmRewardEntry(CanonicalResourceKind.GRID_CREDS, mission.rewardGridCreds, profile.gridCreds))
    }
    if (mission.rewardPassXp > 0) {
        add(MaterialFarmRewardEntry(CanonicalResourceKind.PASS_XP, mission.rewardPassXp, profile.passXp))
    }
}

@Composable
private fun MaterialFarmingEventsSection(
    profile: PlayerProfile,
    onLaunchMission: (MissionDef) -> Unit,
) {
    val vaultBalances = remember(
        profile.powerCoins,
        profile.upgradeCores,
        profile.zordAlloys,
        profile.zordMaterials,
        profile.morphinCrystals,
        profile.supplyKeys,
        profile.gridCreds,
    ) {
        listOf(
            Triple(CanonicalResourceKind.POWER_COINS, "Coins", profile.powerCoins),
            Triple(CanonicalResourceKind.UPGRADE_CORES, "Cores", profile.upgradeCores),
            Triple(CanonicalResourceKind.ZORD_ALLOY_XA, "Zord Alloy", profile.zordAlloys),
            Triple(CanonicalResourceKind.ZORD_MAT_X, "Mat X", ZordMaterialCatalog.materialBalance(profile, ZordMaterialId.X)),
            Triple(CanonicalResourceKind.ZORD_MAT_Y, "Mat Y", ZordMaterialCatalog.materialBalance(profile, ZordMaterialId.Y)),
            Triple(CanonicalResourceKind.ZORD_MAT_Z, "Mat Z", ZordMaterialCatalog.materialBalance(profile, ZordMaterialId.Z)),
            Triple(CanonicalResourceKind.MORPHIN_CRYSTALS, "Crystals", profile.morphinCrystals),
            Triple(CanonicalResourceKind.SUPPLY_KEYS, "Keys", profile.supplyKeys),
            Triple(CanonicalResourceKind.GRID_CREDS, "Grid Creds", profile.gridCreds),
        )
    }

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
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.weight(1f),
            ) {
                CanonicalResourceIcon(
                    kind = CanonicalResourceKind.ZORD_ALLOY_XA,
                    size = 18.dp,
                )
                Text(
                    text = "MATERIAL FARMING EVENTS",
                    fontFamily = PixelifySansFamily,
                    fontSize = 15.sp,
                    color = DragonEmerald,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.75f)),
                shape = ArcadePixelShapeSmall,
            ) {
                Text(
                    text = "${com.example.model.ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL}/DAY • UTC RESET",
                    style = MaterialTheme.typography.labelSmall,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        Text(
            text = "Daily 6v6 tactical operations for Power Coins, Upgrade Cores, Zord Alloys, Zord Materials (X/Y/Z), Morphin Supply Keys, and Grid Creds.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )

        // Live Current Material & Currency Stockpile Strip
        Card(
            colors = CardDefaults.cardColors(containerColor = CommandDeck),
            border = BorderStroke(1.dp, DragonEmerald.copy(alpha = 0.55f)),
            shape = ArcadePixelShapeSmall,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("material_farming_vault_strip"),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "CURRENT MATERIAL & CURRENCY VAULT",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.ExtraBold,
                )
                UniversalMaterialBannerFlow {
                    vaultBalances.forEach { (kind, label, amount) ->
                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, kind.accentColor.copy(alpha = 0.55f)),
                            shape = ArcadePixelShapeSmall,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                CanonicalResourceIcon(
                                    kind = kind,
                                    size = 14.dp,
                                    contentDescription = label,
                                )
                                Text(
                                    text = "$label: $amount",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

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
    val primaryKind = remember(event.materialType) { event.materialType.canonicalKind() }
    val rewards = remember(
        event.id,
        profile.powerCoins,
        profile.upgradeCores,
        profile.zordAlloys,
        profile.zordMaterials,
        profile.morphinCrystals,
        profile.supplyKeys,
        profile.gridCreds,
        profile.passXp,
    ) {
        buildMaterialFarmRewards(event.missionDef, profile)
    }
    val foeArchetypes = remember(event.missionDef.id) {
        event.missionDef.enemies.map { foe ->
            ArchetypeCatalog.profileForEnemy(foe.id, foe.name, foe.tier)
        }
    }
    val hasPhaseBoss = remember(event.missionDef.id) {
        event.missionDef.enemies.any { foe ->
            ArchetypeCatalog.isSpecialPhaseBoss(foe.id, foe.name)
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, event.accentColor.copy(alpha = if (canDeploy) 0.85f else 0.35f)),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("material_farm_card_${event.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Canonical Resource Sprite Emblem
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.3.dp, event.accentColor),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (event.materialType == MaterialFarmType.ZORD_MATERIALS) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    CanonicalResourceIcon(kind = CanonicalResourceKind.ZORD_MAT_X, size = 14.dp)
                                    CanonicalResourceIcon(kind = CanonicalResourceKind.ZORD_MAT_Y, size = 14.dp)
                                }
                                CanonicalResourceIcon(kind = CanonicalResourceKind.ZORD_MAT_Z, size = 14.dp)
                            }
                        } else if (event.materialType == MaterialFarmType.MORPHIN_SUPPLY) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                CanonicalResourceIcon(kind = CanonicalResourceKind.MORPHIN_CRYSTALS, size = 17.dp)
                                CanonicalResourceIcon(kind = CanonicalResourceKind.SUPPLY_KEYS, size = 17.dp)
                            }
                        } else {
                            CanonicalResourceIcon(
                                kind = primaryKind,
                                size = 28.dp,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ArcadePixelBadge(
                            text = event.materialType.shortBadge,
                            accent = event.accentColor,
                            fontSize = 8.5.sp,
                        )
                        ArcadePixelBadge(
                            text = "LV.${event.missionDef.recommendedLevel} • PWR ${event.missionDef.recommendedPower}",
                            accent = CyberCyan,
                            fontSize = 8.5.sp,
                        )
                    }
                    Text(
                        text = event.title,
                        fontFamily = PixelifySansFamily,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = event.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, if (canDeploy) DragonEmerald else BorderSteel),
                    shape = ArcadePixelShapeSmall,
                ) {
                    Text(
                        text = "$runsLeft/${event.maxDailyRuns} LEFT",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (canDeploy) DragonEmerald else TextSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }

            // Enemy Archetype Preview
            EnemyArchetypePreviewRow(
                profiles = foeArchetypes,
                hasSpecialPhaseBoss = hasPhaseBoss,
            )

            // Rectangular Horizontal Reward Banners (Current Standards)
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, BorderSteel.copy(alpha = 0.7f)),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "GUARANTEED OPERATION REWARDS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                    UniversalMaterialBannerFlow(
                        modifier = Modifier.testTag("material_farm_rewards_${event.id}"),
                    ) {
                        rewards.forEach { reward ->
                            MaterialFarmRewardChip(reward = reward)
                        }
                    }
                }
            }

            Button(
                onClick = onDeploy,
                enabled = canDeploy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = event.accentColor,
                    contentColor = ObsidianVoid,
                    disabledContainerColor = MetallicGunmetal,
                    disabledContentColor = MetallicChrome,
                ),
                shape = ArcadePixelShapeSmall,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("deploy_material_farm_${event.id}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (canDeploy) "DEPLOY ${event.materialType.shortBadge} FARM ($runsLeft/${event.maxDailyRuns})" else "DAILY LIMIT REACHED (0/${event.maxDailyRuns})",
                    fontFamily = PixelifySansFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun MaterialFarmRewardChip(
    reward: MaterialFarmRewardEntry,
) {
    Surface(
        color = ObsidianVoid,
        border = BorderStroke(1.dp, reward.kind.accentColor.copy(alpha = 0.65f)),
        shape = ArcadePixelShapeSmall,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CanonicalResourceIcon(
                kind = reward.kind,
                size = 16.dp,
                contentDescription = reward.kind.displayName,
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = "+${reward.amount} ${reward.kind.shortName}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = reward.kind.accentColor,
                    maxLines = 1,
                )
                if (reward.kind != CanonicalResourceKind.PASS_XP) {
                    Text(
                        text = "Vault: ${reward.ownedBalance}",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        maxLines = 1,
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
    defaultExpanded: Boolean = false,
) {
    val profile = data.profile
    val campaign = event.chapter
    val missionStars = profile.missionStars
    val claimedChests = profile.claimedChapterChests
    val zordDef = remember(event.featuredZordId) { GameCatalog.getZord(event.featuredZordId) }
    val ownedZord = remember(event.featuredZordId, data.zords) {
        data.zords.find { it.zordId == event.featuredZordId }
    }
    val isZordUnlocked = ownedZord?.unlocked == true
    val unlockSpec = event.baseUnlockSpec
    val finalMissionCode = remember(event) {
        campaign.missions.find { it.id == event.finalUnlockMissionId }?.missionCode
            ?: campaign.missions.lastOrNull()?.missionCode
            ?: "FINAL"
    }

    val earnedStars = remember(event, missionStars, profile.activityBestStars) {
        SpecialCampaignCatalog.earnedStars(event, profile)
    }
    val clearedStages = remember(event, missionStars, profile.activityBestStars) {
        SpecialCampaignCatalog.completedStageCount(event, profile)
    }
    val hasClaimableChest = remember(event, missionStars, profile.activityBestStars, claimedChests) {
        campaign.starChests.any {
            SpecialCampaignCatalog.isChestClaimable(event, it, missionStars, claimedChests, profile.activityBestStars)
        }
    }

    val initialStageIndex = remember(event, missionStars, profile.activityBestStars) {
        campaign.missions.indexOfFirst { mission ->
            SpecialCampaignCatalog.isZordEventStageUnlocked(event, mission, profile) &&
                SpecialCampaignCatalog.earnedStarsForStage(mission.id, profile) == 0
        }.let { idx -> if (idx >= 0) idx else campaign.missions.lastIndex }
    }
    var selectedStageIndex by remember(initialStageIndex) { mutableIntStateOf(initialStageIndex) }
    var expanded by remember { mutableStateOf(defaultExpanded) }

    val isEventUnlocked = remember(event, profile.completedCampaignActs, missionStars) {
        SpecialCampaignCatalog.isZordEventUnlockedForProfile(event, profile)
    }
    val selectedMission = campaign.missions.getOrElse(selectedStageIndex) { campaign.missions.first() }
    val selectedMissionStars = SpecialCampaignCatalog.earnedStarsForStage(selectedMission.id, profile)
    val selectedMissionScore = SpecialCampaignCatalog.bestScoreForStage(selectedMission.id, profile)
    val selectedMissionUnlocked = isEventUnlocked &&
        SpecialCampaignCatalog.isZordEventStageUnlocked(event, selectedMission, profile)
    val featuredZordName = zordDef?.name ?: event.featuredZordName

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = 1.8.dp,
            brush = Brush.horizontalGradient(listOf(event.accentColor, CyberCyan, MorphinGold)),
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zord_event_campaign_card_${event.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Custom Zord Event Hero Banner (Shrunk 1/4 vertically: 16:6.75)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 6.75f),
            ) {
                Image(
                    painter = painterResource(id = event.bannerRes),
                    contentDescription = "$featuredZordName — ${campaign.title} event banner",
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
                                    0.24f to Color.Transparent,
                                    0.66f to ObsidianVoid.copy(alpha = 0.25f),
                                    1.0f to ObsidianVoid.copy(alpha = 0.95f),
                                ),
                            ),
                        ),
                )

                // Top Row: Event Badge + Accessible Expand/Collapse Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = event.accentColor.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, CyberCyan),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = ObsidianVoid,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = event.eventBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianVoid,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                            )
                        }
                    }

                    BannerOpenToggleButton(
                        expanded = expanded,
                        onToggle = { expanded = !expanded },
                        testTag = "zord_event_campaign_toggle_${event.id}",
                        contentDescription = if (expanded) "Collapse zord event" else "Expand zord event",
                    )
                }

                // Bottom Overlay: Featured Sprite Icon + Event Title + Direct Unlock Status Pill + Star Progress
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (zordDef != null) {
                        ZordPixelPortraitThumbnail(
                            zordId = zordDef.id,
                            zordName = zordDef.name,
                            primaryColor = zordDef.color,
                            accentColor = event.accentColor,
                            size = 46.dp,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = campaign.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 14.sp,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = if (isZordUnlocked) SuccessGreen.copy(alpha = 0.24f) else MorphinGold.copy(alpha = 0.24f),
                                border = BorderStroke(1.dp, if (isZordUnlocked) SuccessGreen else MorphinGold),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f, fill = false),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isZordUnlocked) Icons.Filled.CheckCircle else Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (isZordUnlocked) SuccessGreen else MorphinGold,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = if (isZordUnlocked) {
                                            "DIRECT ZORD UNLOCKED • ${ownedZord?.stars ?: 1}★"
                                        } else {
                                            "CLEAR $finalMissionCode • DIRECT UNLOCK (LV.${unlockSpec.level} • ${unlockSpec.stars}★)"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isZordUnlocked) SuccessGreen else MorphinGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 9.sp,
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
                                    text = "$earnedStars/${campaign.maxStars}★ • $clearedStages/${campaign.missions.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 2. Expandable Zord Operations Deck
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val requiredActNumeral = if (event.requiresActCompletionId == com.example.model.EarthPrimeCampaignCatalog.ACT_2_ID) {
                        "Earth Prime Act II (Mission 2-9)"
                    } else {
                        "Earth Prime Act I (Mission 1-9)"
                    }
                    if (!isEventUnlocked) {
                        Surface(
                            color = RangerCrimson.copy(alpha = 0.16f),
                            border = BorderStroke(1.2.dp, RangerCrimson),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("zord_event_act_lock_banner_${event.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked behind $requiredActNumeral",
                                    tint = RangerCrimson,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "LOCKED • Complete $requiredActNumeral to permanently unlock this Event!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    } else if (event.isPermanentPostActEvent) {
                        Surface(
                            color = DragonEmerald.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, DragonEmerald),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "PERMANENT EVENT • Unlocked via $requiredActNumeral Completion",
                                style = MaterialTheme.typography.labelSmall,
                                color = DragonEmerald,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    Text(
                        text = campaign.synopsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )

                    // Featured Zord Reward Dossier (Stats + Moves)
                    if (zordDef != null) {
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, event.accentColor.copy(alpha = 0.75f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    ZordPixelPortraitThumbnail(
                                        zordId = zordDef.id,
                                        zordName = zordDef.name,
                                        primaryColor = zordDef.color,
                                        accentColor = event.accentColor,
                                        size = 48.dp,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "FINAL UNLOCK • ${zordDef.name.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberCyan,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${zordDef.role} • Rank ${unlockSpec.level} • ${unlockSpec.stars}★",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "Rank 100 Shogun Megazord Compatible",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MorphinGold,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Surface(
                                        color = event.accentColor.copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, event.accentColor),
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = "ATK ${zordDef.baseAtk}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    listOf(
                                        zordDef.physicalStrike.name,
                                        zordDef.beamCannon.name,
                                        zordDef.finisher.name,
                                    ).forEach { moveName ->
                                        Surface(
                                            color = ObsidianVoid,
                                            border = BorderStroke(1.dp, BorderSteel),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                RetroAbilityIcon(
                                                    abilityName = moveName,
                                                    size = 14.dp,
                                                )
                                                Text(
                                                    text = moveName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Interactive Event Stage Selector Strip
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ZORD TRIAL STAGES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            campaign.missions.forEachIndexed { index, mission ->
                                val stageStars = SpecialCampaignCatalog.earnedStarsForStage(mission.id, profile)
                                val stageUnlocked = isEventUnlocked &&
                                    SpecialCampaignCatalog.isZordEventStageUnlocked(event, mission, profile)
                                val isSelected = index == selectedStageIndex
                                val isFinalStage = mission.id == event.finalUnlockMissionId
                                val borderColor = when {
                                    isSelected -> CyberCyan
                                    stageStars >= PerformanceRatingConfig.MAX_STARS -> MorphinGold
                                    stageStars >= 3 -> PerformanceRatingConfig.starAccentColor(stageStars)
                                    stageUnlocked -> event.accentColor
                                    else -> BorderSteel
                                }

                                Surface(
                                    color = if (isSelected) Color(0xFF0E2144) else CommandDeck,
                                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                                    shape = RoundedCornerShape(12.dp),
                                    onClick = { selectedStageIndex = index },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 68.dp)
                                        .testTag("zord_special_stage_node_${mission.missionCode.lowercase()}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            if (!stageUnlocked) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = "Locked stage",
                                                    tint = MetallicChrome,
                                                    modifier = Modifier.size(12.dp),
                                                )
                                            }
                                            Text(
                                                text = mission.missionCode,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isSelected) CyberCyan else TextPrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        }

                                        Text(
                                            text = if (isFinalStage) "ZORD UNLOCK" else "STAGE ${index + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isFinalStage) MorphinGold else TextSecondary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )

                                        val starColor = if (stageStars > 0) {
                                            PerformanceRatingConfig.starAccentColor(stageStars)
                                        } else {
                                            MorphinGold
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                            for (s in 1..PerformanceRatingConfig.MAX_STARS) {
                                                Icon(
                                                    imageVector = if (s <= stageStars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                                    contentDescription = null,
                                                    tint = if (s <= stageStars) starColor else BorderSteel,
                                                    modifier = Modifier.size(11.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Selected Stage Tactical Briefing + Deploy Button
                    ZordCampaignStageBriefing(
                        mission = selectedMission,
                        earnedStars = selectedMissionStars,
                        bestScore = selectedMissionScore,
                        isUnlocked = selectedMissionUnlocked,
                        isFinalUnlockStage = selectedMission.id == event.finalUnlockMissionId,
                        alreadyUnlockedZord = isZordUnlocked,
                        featuredZordName = featuredZordName,
                        unlockSpec = unlockSpec,
                        accentColor = event.accentColor,
                        onDeploy = { onLaunchMission(selectedMission.toMissionDef()) },
                    )

                    HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))

                    // 5. Star Milestone Chests
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "ZORD EVENT STAR MILESTONE CHESTS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "$earnedStars / ${campaign.maxStars} ★ EARNED",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        val claimableZordChestCount = campaign.starChests.count {
                            SpecialCampaignCatalog.isChestClaimable(
                                event,
                                it,
                                missionStars,
                                claimedChests,
                                profile.activityBestStars,
                            )
                        }
                        if (claimableZordChestCount > 0) {
                            Button(
                                onClick = { onClaimAllChapterChests(campaign.id) },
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
                                    text = "CLAIM ALL EVENT CHESTS ($claimableZordChestCount)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            campaign.starChests.forEach { chest ->
                                SpecialCampaignChestTile(
                                    chest = chest,
                                    earnedStars = earnedStars,
                                    isClaimed = chest.id in claimedChests,
                                    onClaim = { onClaimChapterChest(chest.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    // 6. Repeatable Post-Unlock Zord Shard-Farming Sub-Card (3 completions/day)
                    HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))
                    val farmStage = event.shardFarmMission
                    val isFarmUnlocked = SpecialCampaignCatalog.isZordEventFinalBossCleared(event, missionStars)
                    PostEventZordShardFarmingSubCard(
                        profile = data.profile,
                        farmMission = farmStage,
                        featuredZordName = featuredZordName,
                        shardRewardAmount = event.shardFarmRewardAmount,
                        isUnlocked = isFarmUnlocked,
                        finalMissionCode = finalMissionCode,
                        onDeploy = { onLaunchMission(farmStage.toMissionDef()) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ZordCampaignStageBriefing(
    mission: CampaignMissionDef,
    earnedStars: Int,
    bestScore: Int = 0,
    isUnlocked: Boolean,
    isFinalUnlockStage: Boolean,
    alreadyUnlockedZord: Boolean,
    featuredZordName: String,
    unlockSpec: BaseZordUnlockSpec,
    accentColor: Color,
    onDeploy: () -> Unit,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (isFinalUnlockStage) MorphinGold.copy(alpha = 0.85f) else CyberCyan.copy(alpha = 0.6f),
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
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
                    Text(
                        text = "${mission.missionCode}: ${mission.title}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = mission.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = "PWR ${mission.recommendedPower}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    )
                }
            }

            // Enemy Archetype Preview & Phase Boss Callout
            val eventFoeArchetypes = remember(mission.id) {
                mission.allDisplayedOpponents.map { foe ->
                    ArchetypeCatalog.profileForEnemy(foe.id, foe.name, foe.tier)
                }
            }
            val eventHasPhaseBoss = remember(mission.id) {
                mission.allDisplayedOpponents.any { foe ->
                    ArchetypeCatalog.isSpecialPhaseBoss(foe.id, foe.name)
                }
            }
            EnemyArchetypePreviewRow(
                profiles = eventFoeArchetypes,
                hasSpecialPhaseBoss = eventHasPhaseBoss,
            )

            // Opponent Roster Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                mission.allDisplayedOpponents.take(4).forEach { enemy ->
                    Surface(
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, enemy.tier.accentColor.copy(alpha = 0.75f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(enemy.color),
                            )
                            Text(
                                text = enemy.tier.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = enemy.tier.accentColor,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                            )
                            Text(
                                text = enemy.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            EventStageFiveStarCriteriaBox(
                earnedStars = earnedStars,
                bestScore = bestScore,
                targetTurns = mission.toMissionDef().targetTurns,
                testTag = "zord_stage_5star_criteria_${mission.id}",
            )

            // Reward Summary
            val finalUnlockPrefix = if (isFinalUnlockStage && !alreadyUnlockedZord) {
                "FINAL REWARD: DIRECT UNLOCK ${featuredZordName.uppercase()} (RANK ${unlockSpec.level} • ${unlockSpec.stars}★) • "
            } else if (isFinalUnlockStage) {
                "DIRECT ZORD ALREADY UNLOCKED • "
            } else {
                ""
            }
            Text(
                text = "${finalUnlockPrefix}${mission.rewardCoins} Coins • ${mission.rewardCrystals} Crystals • ${mission.rewardKeys} Key • ${mission.rewardAlloys} Zord Alloy • +${mission.rewardPassXp} Pass XP",
                style = MaterialTheme.typography.labelSmall,
                color = if (isFinalUnlockStage) MorphinGold else DragonEmerald,
                fontWeight = FontWeight.Bold,
            )

            if (earnedStars < 3 && (mission.firstThreeStarCoins > 0 || mission.firstThreeStarCrystals > 0)) {
                Text(
                    text = "First 3★+ Mastery Bonus: +${mission.firstThreeStarCoins} Coins, +${mission.firstThreeStarCrystals} Crystals",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                )
            }

            Button(
                onClick = onDeploy,
                enabled = isUnlocked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFinalUnlockStage) accentColor else DragonEmerald,
                    contentColor = ObsidianVoid,
                    disabledContainerColor = MetallicGunmetal,
                    disabledContentColor = MetallicChrome,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("deploy_zord_event_stage_${mission.id}"),
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        !isUnlocked -> "CLEAR PREVIOUS STAGE TO UNLOCK"
                        isFinalUnlockStage && !alreadyUnlockedZord -> "CLEAR ${mission.missionCode} — UNLOCK ${featuredZordName.uppercase()}"
                        earnedStars > 0 -> "REPLAY ${mission.missionCode} (${earnedStars}★)"
                        else -> "DEPLOY TO ${mission.missionCode}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PostEventZordShardFarmingSubCard(
    profile: PlayerProfile,
    farmMission: CampaignMissionDef,
    featuredZordName: String,
    shardRewardAmount: Int,
    isUnlocked: Boolean,
    finalMissionCode: String,
    onDeploy: () -> Unit,
) {
    val missionDef = remember(farmMission.id) { farmMission.toMissionDef() }
    val runsLeft = MaterialFarmingCatalog.runsRemainingToday(profile, farmMission.id)
    val maxRuns = MaterialFarmingCatalog.maxDailyRunsFor(farmMission.id)
    val canRunToday = runsLeft > 0
    val foeArchetypes = remember(farmMission.id) {
        farmMission.allDisplayedOpponents.map { foe ->
            ArchetypeCatalog.profileForEnemy(foe.id, foe.name, foe.tier)
        }
    }
    val hasPhaseBoss = remember(farmMission.id) {
        farmMission.allDisplayedOpponents.any { foe ->
            ArchetypeCatalog.isSpecialPhaseBoss(foe.id, foe.name)
        }
    }

    Surface(
        color = CommandDeck,
        border = BorderStroke(
            width = if (isUnlocked) 1.4.dp else 1.dp,
            color = if (isUnlocked) CyberCyan else BorderSteel,
        ),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zord_event_shard_farm_${farmMission.id}"),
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
                        imageVector = if (isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                        contentDescription = if (isUnlocked) "Zord shard farm unlocked" else "Zord shard farm locked",
                        tint = if (isUnlocked) CyberCyan else MetallicChrome,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (isUnlocked) "PERMANENT ZORD SHARD FARM • UNLOCKED" else "PERMANENT POST-EVENT FARM • LOCKED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnlocked) CyberCyan else MetallicChrome,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isUnlocked) {
                    Surface(
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, if (canRunToday) DragonEmerald else RangerCrimson),
                        shape = ArcadePixelShapeSmall,
                    ) {
                        Text(
                            text = "$runsLeft/$maxRuns TODAY • UTC RESET",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (canRunToday) DragonEmerald else RangerCrimson,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ArcadePixelBadge(
                    text = "ZORD SHARD FARM • $maxRuns/DAY",
                    accent = MorphinGold,
                    fontSize = 8.5.sp,
                )
                ArcadePixelBadge(
                    text = "LV.${missionDef.recommendedLevel} • PWR ${missionDef.recommendedPower}",
                    accent = CyberCyan,
                    fontSize = 8.5.sp,
                )
            }

            Text(
                text = farmMission.title,
                fontFamily = PixelifySansFamily,
                fontSize = 14.sp,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = if (isUnlocked) {
                    "Farm +$shardRewardAmount $featuredZordName Shards per victory ($maxRuns completions/day, resets 00:00 UTC) for 5-Star & Prestige rank upgrades."
                } else {
                    "Clear $finalMissionCode to permanently unlock this repeatable $featuredZordName Shard farming mission ($maxRuns completions/day)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            EnemyArchetypePreviewRow(
                profiles = foeArchetypes,
                hasSpecialPhaseBoss = hasPhaseBoss,
            )

            UniversalMaterialBannerFlow(
                modifier = Modifier.testTag("zord_event_shard_farm_rewards_${farmMission.id}"),
            ) {
                if (shardRewardAmount > 0) {
                    ZordFarmRewardPill(
                        kind = CanonicalResourceKind.ZORD_SHARD,
                        text = "+$shardRewardAmount $featuredZordName Shards",
                    )
                }
                if (missionDef.rewardCoins > 0) {
                    ZordFarmRewardPill(
                        kind = CanonicalResourceKind.POWER_COINS,
                        text = "+${missionDef.rewardCoins} Coins",
                    )
                }
                if (missionDef.rewardCrystals > 0) {
                    ZordFarmRewardPill(
                        kind = CanonicalResourceKind.MORPHIN_CRYSTALS,
                        text = "+${missionDef.rewardCrystals} Crystals",
                    )
                }
                if (missionDef.rewardKeys > 0) {
                    ZordFarmRewardPill(
                        kind = CanonicalResourceKind.SUPPLY_KEYS,
                        text = "+${missionDef.rewardKeys} Key",
                    )
                }
                if (missionDef.rewardAlloys > 0) {
                    ZordFarmRewardPill(
                        kind = CanonicalResourceKind.ZORD_ALLOY_XA,
                        text = "+${missionDef.rewardAlloys} Zord Alloy",
                    )
                }
                if (missionDef.rewardCores > 0) {
                    ZordFarmRewardPill(
                        kind = CanonicalResourceKind.UPGRADE_CORES,
                        text = "+${missionDef.rewardCores} Cores",
                    )
                }
                if (missionDef.rewardPassXp > 0) {
                    ZordFarmRewardPill(
                        kind = CanonicalResourceKind.PASS_XP,
                        text = "+${missionDef.rewardPassXp} Pass XP",
                    )
                }
            }

            Button(
                onClick = onDeploy,
                enabled = isUnlocked && canRunToday,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    contentColor = ObsidianVoid,
                    disabledContainerColor = MetallicGunmetal,
                    disabledContentColor = MetallicChrome,
                ),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("deploy_zord_shard_farm_${farmMission.id}"),
            ) {
                Icon(
                    imageVector = if (isUnlocked && canRunToday) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        !isUnlocked -> "CLEAR $finalMissionCode TO UNLOCK SHARD FARM"
                        !canRunToday -> "DAILY LIMIT REACHED (0/$maxRuns) — RESETS 00:00 UTC"
                        else -> "DEPLOY SHARD TRIAL (+${shardRewardAmount} SHARDS • $runsLeft/$maxRuns LEFT)"
                    },
                    fontFamily = PixelifySansFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun WeeklyEventRotationBanner(
    rotationState: WeeklyEventRotationState,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.4.dp, CyberCyan.copy(alpha = 0.85f)),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weekly_event_rotation_banner"),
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
                    text = "WEEKLY EVENT ROTATION • ${rotationState.activeRotatingSlotCount} ACTIVE ROTATING SLOTS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(
                        1.dp,
                        if (rotationState.isServerControlled) DragonEmerald else CyberCyan,
                    ),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = if (rotationState.isServerControlled) "SERVER SYNCED" else "SESSION LOCKED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (rotationState.isServerControlled) DragonEmerald else CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
            }
            Text(
                text = "Cycle ${rotationState.weekKey} • Resets Mon 00:00 UTC in ${rotationState.formattedCountdown()}",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Slot 1: ${rotationState.characterEvent.chapter.title} • Slot 2: ${rotationState.zordEvent.title}. All stars, unlocked Rangers/Zords, unclaimed chests & unlocked farms are preserved across rotations.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }
}

@Composable
private fun PermanentPostActEventsHeader(count: Int) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.2.dp, DragonEmerald.copy(alpha = 0.8f)),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("permanent_post_act_events_section"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PERMANENT POST-ACT ZORD EVENTS",
                    style = MaterialTheme.typography.labelMedium,
                    color = DragonEmerald,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Unlocked forever after Earth Prime Acts I & II — never rotate out.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Surface(
                color = ObsidianVoid,
                border = BorderStroke(1.dp, DragonEmerald),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = "$count PERMANENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = DragonEmerald,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun RotatedEventUnclaimedChestsCard(
    unclaimedChapters: List<Pair<CampaignChapterDef, List<ChapterStarChestDef>>>,
    onClaimChapterChest: (String) -> Unit,
    onClaimAllChapterChests: (String) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, MorphinGold),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rotated_event_unclaimed_rewards_section"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "ROTATED EVENT REWARDS • UNCLAIMED CHESTS",
                style = MaterialTheme.typography.labelMedium,
                color = MorphinGold,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "Your earned stars and unlocked Milestone Chests from rotated-out events stay claimable anytime.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            unclaimedChapters.forEach { (chapter, claimableChests) ->
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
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
                                text = chapter.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                            if (claimableChests.size > 1) {
                                Button(
                                    onClick = { onClaimAllChapterChests(chapter.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MorphinGold,
                                        contentColor = ObsidianVoid,
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .testTag("claim_all_rotated_chests_${chapter.id}"),
                                ) {
                                    Text(
                                        text = "CLAIM ALL (${claimableChests.size})",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                        claimableChests.forEach { chest ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${chest.requiredStars}★ • ${chest.title}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MorphinGold,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = "${chest.powerCoins} Coins • ${chest.morphinCrystals} Crystals • ${chest.supplyKeys} Key",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberCyan,
                                    )
                                }
                                Button(
                                    onClick = { onClaimChapterChest(chest.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MorphinGold,
                                        contentColor = ObsidianVoid,
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .testTag("claim_rotated_event_chest_${chest.id}"),
                                ) {
                                    Text(
                                        text = "CLAIM",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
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

@Composable
private fun RotatedEventUnlockedFarmsCard(
    profile: PlayerProfile,
    unlockedCharFarms: List<Pair<com.example.model.CharacterEventCampaignDef, com.example.model.PostEventFarmingMissionDef>>,
    unlockedZordFarms: List<ZordEventCampaignDef>,
    onLaunchMission: (MissionDef) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.4.dp, CyberCyan),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rotated_event_unlocked_farms_section"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "UNLOCKED POST-EVENT FARMS (PRESERVED)",
                style = MaterialTheme.typography.labelMedium,
                color = CyberCyan,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "Completed events keep their daily Crystal & Zord Shard farms playable even while rotated out.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            unlockedCharFarms.forEach { (event, farm) ->
                val runsLeft = MaterialFarmingCatalog.runsRemainingToday(profile, farm.missionDef.id)
                val maxRuns = MaterialFarmingCatalog.maxDailyRunsFor(farm.missionDef.id)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = farm.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${event.chapter.title} • $runsLeft/$maxRuns today",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                    Button(
                        onClick = { onLaunchMission(farm.missionDef) },
                        enabled = runsLeft > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan,
                            contentColor = ObsidianVoid,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("rotated_post_farm_deploy_${farm.id}"),
                    ) {
                        Text(
                            text = if (runsLeft > 0) "DEPLOY" else "DONE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
            unlockedZordFarms.forEach { zEvent ->
                val farmMission = zEvent.shardFarmMission
                val runsLeft = MaterialFarmingCatalog.runsRemainingToday(profile, farmMission.id)
                val maxRuns = MaterialFarmingCatalog.maxDailyRunsFor(farmMission.id)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = farmMission.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${zEvent.featuredZordName} • +${zEvent.shardFarmRewardAmount} Shards • $runsLeft/$maxRuns today",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                    Button(
                        onClick = { onLaunchMission(farmMission.toMissionDef()) },
                        enabled = runsLeft > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberCyan,
                            contentColor = ObsidianVoid,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .testTag("rotated_zord_farm_deploy_${farmMission.id}"),
                    ) {
                        Text(
                            text = if (runsLeft > 0) "DEPLOY" else "DONE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZordFarmRewardPill(
    kind: CanonicalResourceKind,
    text: String,
) {
    Surface(
        color = ObsidianVoid,
        border = BorderStroke(1.dp, kind.accentColor.copy(alpha = 0.65f)),
        shape = ArcadePixelShapeSmall,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            CanonicalResourceIcon(
                kind = kind,
                size = 14.dp,
                contentDescription = kind.displayName,
            )
            Text(
                text = text,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = kind.accentColor,
                maxLines = 1,
            )
        }
    }
}
