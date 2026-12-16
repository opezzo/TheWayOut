package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.combat.RetroAbilityIcon
import com.example.model.ArchetypeCatalog
import com.example.model.BaseCharacterUnlockSpec
import com.example.model.CampaignCatalog
import com.example.model.CampaignMissionDef
import com.example.model.ChapterStarChestDef
import com.example.model.CharacterEventCampaignDef
import com.example.model.GameCatalog
import com.example.model.GemTier
import com.example.model.MaterialFarmingCatalog
import com.example.model.MissionDef
import com.example.model.OwnedRanger
import com.example.model.PerformanceRatingConfig
import com.example.model.PerformanceRatingEngine
import com.example.model.PostEventFarmingMissionDef
import com.example.model.SpecialCampaignCatalog
import com.example.model.StoryDifficulty
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.EnemyArchetypePreviewRow
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.components.UniversalMaterialBannerFlow
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicChrome
import com.example.ui.theme.MetallicGunmetal
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

/**
 * Standardized compact OPEN/HIDE toggle button used universally across all
 * Character Event, Zord Event, and Earth Prime Act banners.
 *
 * Provides a rock-solid, uniform 74dp x 34dp visual footprint with centered alignment
 * and M3 48dp accessibility touch target support.
 */
@Composable
fun BannerOpenToggleButton(
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    Surface(
        color = ObsidianVoid.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(8.dp),
        onClick = onToggle,
        modifier = modifier
            .testTag(testTag)
            .size(width = 74.dp, height = 34.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = if (expanded) "HIDE" else "OPEN",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = contentDescription
                        ?: if (expanded) "Collapse banner" else "Expand banner",
                    tint = CyberCyan,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * Reusable showcase card for any Character Unlock Event Campaign hosted inside the Events tab.
 * Renders the campaign's custom hero banner, base-character unlock status (Lv. 1 • 1★
 * without upgrades), featured Ranger dossier, sequential trial stages, and star milestone chests.
 */
@Composable
fun CharacterEventCampaignCard(
    event: CharacterEventCampaignDef,
    data: GameDashboardData,
    onLaunchMission: (MissionDef) -> Unit,
    onClaimChapterChest: (String) -> Unit,
    onClaimAllChapterChests: (String) -> Unit = {},
    defaultExpanded: Boolean = false,
) {
    val campaign = event.chapter
    val missionStars = data.profile.missionStars
    val claimedChests = data.profile.claimedChapterChests
    val featuredRanger = remember(event.featuredRangerId) {
        GameCatalog.getRanger(event.featuredRangerId)
    }
    val ownedFeatured: OwnedRanger? = remember(data.rangers, event.featuredRangerId) {
        data.rangers.find { it.rangerId == event.featuredRangerId }
    }
    val isUnlocked = ownedFeatured?.unlocked == true
    val unlockSpec = event.baseUnlockSpec
    val finalMissionCode = remember(event) {
        campaign.missions.find { it.id == event.finalUnlockMissionId }?.missionCode
            ?: campaign.missions.lastOrNull()?.missionCode
            ?: "FINAL"
    }

    val earnedStars = remember(event, missionStars, data.profile.activityBestStars) {
        SpecialCampaignCatalog.earnedStars(event, data.profile)
    }
    val clearedStages = remember(event, missionStars, data.profile.activityBestStars) {
        SpecialCampaignCatalog.completedStageCount(event, data.profile)
    }
    val hasClaimableChest = remember(event, missionStars, data.profile.activityBestStars, claimedChests) {
        campaign.starChests.any {
            SpecialCampaignCatalog.isChestClaimable(event, it, missionStars, claimedChests, data.profile.activityBestStars)
        }
    }

    val initialStageIndex = remember(event, missionStars, data.profile.activityBestStars) {
        campaign.missions.indexOfFirst { mission ->
            SpecialCampaignCatalog.isStageUnlocked(event, mission, data.profile) &&
                SpecialCampaignCatalog.earnedStarsForStage(mission.id, data.profile) == 0
        }.let { idx -> if (idx >= 0) idx else campaign.missions.lastIndex }
    }
    var selectedStageIndex by remember(initialStageIndex) { mutableIntStateOf(initialStageIndex) }
    var expanded by remember { mutableStateOf(defaultExpanded) }

    val selectedMission = campaign.missions.getOrElse(selectedStageIndex) { campaign.missions.first() }
    val selectedMissionStars = SpecialCampaignCatalog.earnedStarsForStage(selectedMission.id, data.profile)
    val selectedMissionScore = SpecialCampaignCatalog.bestScoreForStage(selectedMission.id, data.profile)
    val selectedMissionUnlocked = SpecialCampaignCatalog.isStageUnlocked(event, selectedMission, data.profile)
    val featuredShortName = featuredRanger?.name ?: "Event Ranger"
    val featuredTitle = featuredRanger?.title ?: featuredShortName

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = 1.8.dp,
            brush = Brush.horizontalGradient(listOf(event.accentColor, CyberCyan, MorphinGold)),
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("character_event_card_${event.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Custom Character Event Hero Banner (Shrunk 1/4 vertically: 16:6.75)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 6.75f),
            ) {
                Image(
                    painter = painterResource(id = event.bannerRes),
                    contentDescription = "$featuredShortName — ${campaign.title} event banner",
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
                                imageVector = Icons.Filled.RocketLaunch,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = event.eventBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                            )
                        }
                    }

                    BannerOpenToggleButton(
                        expanded = expanded,
                        onToggle = { expanded = !expanded },
                        testTag = "event_campaign_toggle_${event.id}",
                        contentDescription = if (expanded) "Collapse character event" else "Expand character event",
                    )
                }

                // Bottom Overlay: Featured Sprite Icon + Event Title + Base Unlock Status Pill + Star Progress
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (featuredRanger != null) {
                        RangerPortraitThumbnail(
                            rangerId = featuredRanger.id,
                            rangerName = featuredRanger.name,
                            accentColor = event.accentColor,
                            size = 46.dp,
                            suitFormId = data.profile.equippedSuits[featuredRanger.id],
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
                                color = if (isUnlocked) SuccessGreen.copy(alpha = 0.24f) else MorphinGold.copy(alpha = 0.24f),
                                border = BorderStroke(1.dp, if (isUnlocked) SuccessGreen else MorphinGold),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f, fill = false),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (isUnlocked) SuccessGreen else MorphinGold,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = if (isUnlocked) {
                                            "BASE CHARACTER UNLOCKED"
                                        } else {
                                            "CLEAR $finalMissionCode • BASE UNLOCK (LV.${unlockSpec.level} • ${unlockSpec.stars}★)"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isUnlocked) SuccessGreen else MorphinGold,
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

            // 2. Expandable Event Operations Deck
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = campaign.synopsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )

                    // Featured Base Character Reward Dossier (Stats + 3 Retro Ability Icons)
                    if (featuredRanger != null) {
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
                                    RangerPortraitThumbnail(
                                        rangerId = featuredRanger.id,
                                        rangerName = featuredRanger.name,
                                        accentColor = event.accentColor,
                                        size = 48.dp,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "FINAL UNLOCK • ${featuredRanger.title.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberCyan,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${featuredRanger.role} • Lv.${unlockSpec.level} • ${unlockSpec.stars}★",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        ArchetypeBadgeRow(
                                            profile = featuredRanger.archetypeProfile,
                                            compact = true,
                                        )
                                    }
                                    Surface(
                                        color = event.accentColor.copy(alpha = 0.22f),
                                        border = BorderStroke(1.dp, event.accentColor),
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = "ATK ${featuredRanger.baseAtk}",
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
                                        featuredRanger.physical.name,
                                        featuredRanger.melee.name,
                                        featuredRanger.special.name,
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
                            text = "EVENT TRIAL STAGES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            campaign.missions.chunked(3).forEach { rowMissions ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    rowMissions.forEach { mission ->
                                        val index = campaign.missions.indexOf(mission)
                                        val stageStars = SpecialCampaignCatalog.earnedStarsForStage(mission.id, data.profile)
                                        val stageUnlocked = SpecialCampaignCatalog.isStageUnlocked(event, mission, data.profile)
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
                                                .testTag("special_stage_node_${mission.missionCode.lowercase()}"),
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
                                                    text = if (isFinalStage) "BASE UNLOCK" else "STAGE ${index + 1}",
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
                                    repeat((3 - rowMissions.size).coerceAtLeast(0)) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // 4. Selected Stage Tactical Briefing + Deploy Button
                    SpecialCampaignStageBriefing(
                        mission = selectedMission,
                        earnedStars = selectedMissionStars,
                        bestScore = selectedMissionScore,
                        isUnlocked = selectedMissionUnlocked,
                        isFinalUnlockStage = selectedMission.id == event.finalUnlockMissionId,
                        alreadyUnlockedRanger = isUnlocked,
                        featuredRangerTitle = featuredTitle,
                        featuredRangerShortName = featuredShortName,
                        unlockSpec = unlockSpec,
                        accentColor = event.accentColor,
                        onDeploy = { onLaunchMission(selectedMission.toMissionDef()) },
                    )

                    HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))

                    // 5. Star Milestone Chests (Coins, Crystals, Supply Keys, Zord Alloys)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "EVENT STAR MILESTONE CHESTS",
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

                        val claimableEventChestCount = campaign.starChests.count {
                            SpecialCampaignCatalog.isChestClaimable(
                                event,
                                it,
                                missionStars,
                                claimedChests,
                                data.profile.activityBestStars,
                            )
                        }
                        if (claimableEventChestCount > 0) {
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
                                    text = "CLAIM ALL EVENT CHESTS ($claimableEventChestCount)",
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

                    // 6. Permanent Post-Event Character Crystal Farming (unlocked after clearing final stage)
                    val postEventFarm = remember(event.id) {
                        MaterialFarmingCatalog.postEventFarmForCampaign(event.id)
                    }
                    if (postEventFarm != null) {
                        HorizontalDivider(color = BorderSteel.copy(alpha = 0.6f))
                        PostEventCrystalFarmingSubCard(
                            farm = postEventFarm,
                            finalMissionCode = finalMissionCode,
                            isUnlocked = MaterialFarmingCatalog.isPostEventFarmUnlocked(postEventFarm, missionStars),
                            runsLeft = MaterialFarmingCatalog.runsRemainingToday(data.profile, postEventFarm.missionDef.id),
                            onDeploy = { onLaunchMission(postEventFarm.missionDef) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PostEventCrystalFarmingSubCard(
    farm: PostEventFarmingMissionDef,
    finalMissionCode: String,
    isUnlocked: Boolean,
    runsLeft: Int,
    onDeploy: () -> Unit,
) {
    val canDeploy = isUnlocked && runsLeft > 0
    Surface(
        color = CommandDeck,
        border = BorderStroke(
            width = if (isUnlocked) 1.4.dp else 1.dp,
            color = if (isUnlocked) farm.accentColor else BorderSteel,
        ),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("post_event_farm_card_${farm.id}"),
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
                        imageVector = if (isUnlocked) Icons.Filled.AutoAwesome else Icons.Filled.Lock,
                        contentDescription = if (isUnlocked) "Post-event farm unlocked" else "Post-event farm locked",
                        tint = if (isUnlocked) farm.accentColor else MetallicChrome,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (isUnlocked) "PERMANENT CRYSTAL FARM • UNLOCKED" else "PERMANENT POST-EVENT FARM • LOCKED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnlocked) farm.accentColor else MetallicChrome,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isUnlocked) {
                    Surface(
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, if (runsLeft > 0) DragonEmerald else BorderSteel),
                        shape = ArcadePixelShapeSmall,
                    ) {
                        Text(
                            text = "$runsLeft/${farm.maxDailyRuns} TODAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (runsLeft > 0) DragonEmerald else TextSecondary,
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
                    text = "SEPARATE REWARD POOL",
                    accent = MorphinGold,
                    fontSize = 8.5.sp,
                )
                ArcadePixelBadge(
                    text = "LV.${farm.missionDef.recommendedLevel} • PWR ${farm.missionDef.recommendedPower}",
                    accent = CyberCyan,
                    fontSize = 8.5.sp,
                )
            }

            Text(
                text = farm.title,
                fontFamily = PixelifySansFamily,
                fontSize = 14.sp,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = if (isUnlocked) {
                    "${farm.subtitle} • Daily limit resets at 00:00 UTC."
                } else {
                    "Clear $finalMissionCode to permanently unlock this repeatable Character Crystal farming mission."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            UniversalMaterialBannerFlow(
                modifier = Modifier.testTag("post_event_farm_rewards_${farm.id}"),
            ) {
                val m = farm.missionDef
                if (m.rewardGemColor != null && m.rewardGemTier != null && m.rewardGemAmount > 0) {
                    PostEventRewardPill(
                        kind = CanonicalResourceKind.COLOR_CRYSTAL,
                        gemColor = m.rewardGemColor,
                        text = "+${m.rewardGemAmount} ${m.rewardGemColor.label} ${m.rewardGemTier.shortLabel}",
                        accent = m.rewardGemColor.accent,
                    )
                    val lowerTier = when (m.rewardGemTier) {
                        GemTier.SMALL -> null
                        GemTier.MEDIUM -> GemTier.SMALL
                        GemTier.LARGE -> GemTier.MEDIUM
                        GemTier.SUPER_CHARGED -> GemTier.LARGE
                    }
                    if (lowerTier != null && m.bonusLowerTierGemAmount > 0) {
                        PostEventRewardPill(
                            kind = CanonicalResourceKind.COLOR_CRYSTAL,
                            gemColor = m.rewardGemColor,
                            text = "+${m.bonusLowerTierGemAmount} ${m.rewardGemColor.label} ${lowerTier.shortLabel}",
                            accent = m.rewardGemColor.accent,
                        )
                    }
                }
                if (m.rewardShardAmount > 0) {
                    val primaryName = if (m.isZordShardReward) {
                        GameCatalog.getZord(m.rewardShardTargetId)?.name
                    } else {
                        GameCatalog.getRanger(m.rewardShardTargetId)?.name
                    }
                    PostEventRewardPill(
                        kind = if (m.isZordShardReward) CanonicalResourceKind.ZORD_SHARD else CanonicalResourceKind.RANGER_SHARD,
                        text = if (m.secondaryRewardShardAmount > 0 && !primaryName.isNullOrBlank()) {
                            "+${m.rewardShardAmount} $primaryName Shards"
                        } else {
                            "+${m.rewardShardAmount} Shards"
                        },
                    )
                }
                if (!m.secondaryRewardShardTargetId.isNullOrBlank() && m.secondaryRewardShardAmount > 0) {
                    val secondaryName = if (m.secondaryIsZordShardReward) {
                        GameCatalog.getZord(m.secondaryRewardShardTargetId)?.name ?: "Zord"
                    } else {
                        GameCatalog.getRanger(m.secondaryRewardShardTargetId)?.name ?: "Ranger"
                    }
                    PostEventRewardPill(
                        kind = if (m.secondaryIsZordShardReward) CanonicalResourceKind.ZORD_SHARD else CanonicalResourceKind.RANGER_SHARD,
                        text = "+${m.secondaryRewardShardAmount} $secondaryName Shards",
                    )
                }
                if (m.rewardCoins > 0) {
                    PostEventRewardPill(
                        kind = CanonicalResourceKind.POWER_COINS,
                        text = "+${m.rewardCoins} Coins",
                    )
                }
                if (m.rewardCrystals > 0) {
                    PostEventRewardPill(
                        kind = CanonicalResourceKind.MORPHIN_CRYSTALS,
                        text = "+${m.rewardCrystals} Crystals",
                    )
                }
                if (m.rewardAlloys > 0) {
                    PostEventRewardPill(
                        kind = CanonicalResourceKind.ZORD_ALLOY_XA,
                        text = "+${m.rewardAlloys} Zord Alloy",
                    )
                }
                if (m.rewardCores > 0) {
                    PostEventRewardPill(
                        kind = CanonicalResourceKind.UPGRADE_CORES,
                        text = "+${m.rewardCores} Cores",
                    )
                }
                if (m.rewardPassXp > 0) {
                    PostEventRewardPill(
                        kind = CanonicalResourceKind.PASS_XP,
                        text = "+${m.rewardPassXp} Pass XP",
                    )
                }
            }

            Button(
                onClick = onDeploy,
                enabled = canDeploy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = farm.accentColor,
                    contentColor = ObsidianVoid,
                    disabledContainerColor = MetallicGunmetal,
                    disabledContentColor = MetallicChrome,
                ),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("deploy_post_event_farm_${farm.id}"),
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        !isUnlocked -> "CLEAR $finalMissionCode TO UNLOCK FARM"
                        runsLeft <= 0 -> "DAILY LIMIT REACHED (0/${farm.maxDailyRuns})"
                        else -> "DEPLOY POST-EVENT FARM ($runsLeft/${farm.maxDailyRuns} LEFT)"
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
private fun PostEventRewardPill(
    kind: CanonicalResourceKind,
    text: String,
    gemColor: com.example.model.GemColor? = null,
    accent: Color = kind.accentColor,
) {
    Surface(
        color = ObsidianVoid,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
        shape = ArcadePixelShapeSmall,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            CanonicalResourceIcon(
                kind = kind,
                gemColor = gemColor,
                size = 14.dp,
            )
            Text(
                text = text,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SpecialCampaignStageBriefing(
    mission: CampaignMissionDef,
    earnedStars: Int,
    bestScore: Int = 0,
    isUnlocked: Boolean,
    isFinalUnlockStage: Boolean,
    alreadyUnlockedRanger: Boolean,
    featuredRangerTitle: String,
    featuredRangerShortName: String,
    unlockSpec: BaseCharacterUnlockSpec,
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
                testTag = "event_stage_5star_criteria_${mission.id}",
            )

            // Reward Summary — strictly Base Character Unlock (no pre-applied upgrades) on final clear
            val finalUnlockPrefix = if (isFinalUnlockStage && !alreadyUnlockedRanger) {
                "FINAL REWARD: BASE ${featuredRangerTitle.uppercase()} (LV.${unlockSpec.level} • ${unlockSpec.stars}★ • NO UPGRADES) • "
            } else if (isFinalUnlockStage) {
                "BASE RANGER ALREADY UNLOCKED • "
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
                    containerColor = if (isFinalUnlockStage) accentColor else RangerCrimson,
                    disabledContainerColor = MetallicGunmetal,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("deploy_special_${mission.id}"),
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = if (isUnlocked) TextPrimary else MetallicChrome,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        !isUnlocked -> "CLEAR PREVIOUS STAGE TO UNLOCK"
                        isFinalUnlockStage && !alreadyUnlockedRanger -> "CLEAR ${mission.missionCode} — UNLOCK BASE ${featuredRangerShortName.uppercase()}"
                        earnedStars > 0 -> "REPLAY ${mission.missionCode} (${earnedStars}★)"
                        else -> "DEPLOY TO ${mission.missionCode}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isUnlocked) TextPrimary else MetallicChrome,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SpecialCampaignChestTile(
    chest: ChapterStarChestDef,
    earnedStars: Int,
    isClaimed: Boolean,
    onClaim: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isReady = !isClaimed && earnedStars >= chest.requiredStars
    val borderColor = when {
        isClaimed -> SuccessGreen.copy(alpha = 0.65f)
        isReady -> MorphinGold
        else -> BorderSteel
    }
    val containerColor = when {
        isClaimed -> ObsidianVoid
        isReady -> Color(0xFF1A2A1A)
        else -> CommandDeck
    }

    Surface(
        color = containerColor,
        border = BorderStroke(if (isReady) 1.8.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(12.dp),
        onClick = { if (isReady) onClaim() },
        enabled = isReady,
        modifier = modifier
            .heightIn(min = 84.dp)
            .testTag("special_chest_${chest.id}"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (isClaimed) Icons.Filled.CheckCircle else Icons.Filled.CardGiftcard,
                contentDescription = "${chest.title} ${chest.requiredStars} star chest",
                tint = when {
                    isClaimed -> SuccessGreen
                    isReady -> MorphinGold
                    else -> MetallicChrome
                },
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "${chest.requiredStars}★ CHEST",
                style = MaterialTheme.typography.labelSmall,
                color = if (isReady) MorphinGold else TextPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "${chest.morphinCrystals} Crys • ${chest.supplyKeys} Key",
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = when {
                    isClaimed -> "CLAIMED"
                    isReady -> "TAP CLAIM"
                    else -> "${chest.powerCoins} Coins"
                },
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    isClaimed -> SuccessGreen
                    isReady -> MorphinGold
                    else -> TextSecondary
                },
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun EventStageFiveStarCriteriaBox(
    earnedStars: Int,
    bestScore: Int,
    targetTurns: Int,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val thresholds = remember { PerformanceRatingEngine.thresholdsFor(StoryDifficulty.NORMAL) }
    val safeTargetTurns = targetTurns.coerceAtLeast(4)
    val starAccent = if (earnedStars > 0) PerformanceRatingConfig.starAccentColor(earnedStars) else MorphinGold

    Surface(
        color = ObsidianVoid.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "5-STAR PERFORMANCE CRITERIA",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = buildString {
                        append("$earnedStars/${PerformanceRatingConfig.MAX_STARS} ★")
                        if (bestScore > 0) {
                            append(" • Best $bestScore/${PerformanceRatingConfig.MAX_SCORE}")
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = starAccent,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (s in 1..PerformanceRatingConfig.MAX_STARS) {
                    Icon(
                        imageVector = if (s <= earnedStars) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = null,
                        tint = if (s <= earnedStars) starAccent else BorderSteel,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            Text(
                text = "Thresholds: 1★ ≥${thresholds.oneStar} • 2★ ≥${thresholds.twoStar} • 3★ ≥${thresholds.threeStar} • 4★ ≥${thresholds.fourStar} • 5★ ≥${thresholds.fiveStar}",
                style = MaterialTheme.typography.labelSmall,
                color = MorphinGold,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = "Scoring (1000 pts): Victory (${PerformanceRatingConfig.STORY_COMPLETION_MAX}) • Combat & Skills (${PerformanceRatingConfig.STORY_COMBAT_MAX}) • Survival (${PerformanceRatingConfig.STORY_SURVIVAL_MAX}) • Objective (${PerformanceRatingConfig.STORY_OBJECTIVE_MAX}) • Par ≤$safeTargetTurns Turns (${PerformanceRatingConfig.STORY_EFFICIENCY_MAX}) • Clean Bonus (${PerformanceRatingConfig.STORY_BONUS_MAX})",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
        }
    }
}
