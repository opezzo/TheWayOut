package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.model.ProfileCatalog
import com.example.model.ProfileInsigniaDef
import com.example.model.ProfilePlateDef
import com.example.model.ProfileStatsSnapshot
import com.example.model.ProfileTitleDef
import com.example.model.RangerDef
import com.example.model.SeasonalPassProgressSnapshot
import com.example.model.SpecialCampaignCatalog
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArcadePixelPanel
import com.example.ui.components.ArcadeSegmentedBar
import com.example.ui.components.EmptyInsigniaCrestSlot
import com.example.ui.components.ProfileInsigniaCrest
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.components.drawProfilePlatePattern
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.screens.customization.PlayerInsigniaSelectionDialog
import com.example.ui.screens.customization.PlayerPlateSelectionDialog
import com.example.ui.screens.customization.PlayerTitleSelectionDialog
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/**
 * Redesigned Arcade Command Center (Home Screen).
 *
 * Layout Hierarchy:
 * 1. Commanding, large near-square/rectangular Player Identity Showcase Centerpiece displaying
 *    the full-body animated Favorite Ranger, illuminated animated Player Title, and full-bleed
 *    animated Player Plate canvas with ambient lighting, energy effects, and particles.
 * 2. Smoothly auto-scrolling horizontal Career Statistics ticker directly underneath.
 * 3. Compact, high-utility 2×2 tactical grid for Live Events, Expeditions, Battle Towers,
 *    and Season Pass with reduced footprint and immediate live metrics.
 * 4. Vault-free bottom utility dock (Global Leaderboard, Friends, Alpha 5).
 */
@Composable
fun CommandScreen(
    data: GameDashboardData,
    @Suppress("UNUSED_PARAMETER") onLaunchMission: (MissionDef) -> Unit,
    onNavigateTab: (String) -> Unit,
    onSelectFavoriteRanger: () -> Unit = { onNavigateTab("favorite_ranger_select") },
    onSelectPlayerTitle: (() -> Unit)? = null,
    onSelectPlayerPlate: (() -> Unit)? = null,
    onSelectPlayerInsignia: (() -> Unit)? = null,
    onEquipTitle: (String) -> Unit = {},
    onEquipPlate: (String) -> Unit = {},
    onEquipInsignia: (String) -> Unit = {},
) {
    val profile = data.profile
    var showTitlePopup by remember { mutableStateOf(false) }
    var showPlatePopup by remember { mutableStateOf(false) }
    var showInsigniaPopup by remember { mutableStateOf(false) }
    val handleSelectTitle: () -> Unit = {
        showTitlePopup = true
        onSelectPlayerTitle?.invoke()
    }
    val handleSelectPlate: () -> Unit = {
        showPlatePopup = true
        onSelectPlayerPlate?.invoke()
    }
    val handleSelectInsignia: () -> Unit = {
        showInsigniaPopup = true
        onSelectPlayerInsignia?.invoke()
    }

    val stats = remember(profile, data.rangers, data.zords) {
        ProfileCatalog.computeStats(profile, data.rangers, data.zords)
    }

    val equippedTitle = remember(profile.equippedTitleId) {
        ProfileCatalog.getTitle(profile.equippedTitleId.ifBlank { "title_rookie" })
    }
    val equippedPlate = remember(profile.equippedPlateId) {
        ProfileCatalog.getPlate(profile.equippedPlateId.ifBlank { "plate_command_steel" })
    }
    val equippedInsignia = remember(profile.equippedInsigniaId) {
        ProfileCatalog.getInsignia(profile.equippedInsigniaId)
    }
    val favoriteRanger = remember(profile.favoriteRangerId, data.rangers) {
        GameCatalog.getRanger(profile.favoriteRangerId)
            ?: data.rangers.firstOrNull { it.unlocked }?.let { GameCatalog.getRanger(it.rangerId) }
            ?: GameCatalog.rangers.first()
    }
    val favoriteOwned = remember(favoriteRanger.id, data.rangers) {
        data.rangers.find { it.rangerId == favoriteRanger.id }
    }
    val favoriteSuitFormId = remember(favoriteRanger.id, profile.equippedSuits) {
        profile.equippedSuits[favoriteRanger.id]
    }
    val favoritePower = remember(favoriteRanger, favoriteOwned) {
        if (favoriteOwned != null) {
            GameCatalog.computeRangerPower(favoriteRanger, favoriteOwned)
        } else {
            favoriteRanger.baseHp + favoriteRanger.baseAtk + favoriteRanger.baseDef
        }
    }

    val passSnapshot = remember(profile) {
        BattlePassCatalog.computeProgressSnapshot(
            profile = profile,
            trackId = BattlePassCatalog.activeSeasonPassTrack(profile),
        )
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
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            val isWide = maxWidth >= 600.dp
            val gap = 6.dp

            if (isWide) {
                // Tablet 2-Column Command Deck: Large Hero Centerpiece on Left, Compact Activity Grid on Right
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        CommandCenterpieceCard(
                            callsign = profile.callsign,
                            level = profile.level.toInt(),
                            title = equippedTitle,
                            plate = equippedPlate,
                            insignia = equippedInsignia,
                            favoriteRanger = favoriteRanger,
                            favoriteOwned = favoriteOwned,
                            favoriteSuitFormId = favoriteSuitFormId,
                            favoritePower = favoritePower,
                            onSelectFavoriteRanger = onSelectFavoriteRanger,
                            onSelectPlayerTitle = handleSelectTitle,
                            onSelectPlayerPlate = handleSelectPlate,
                            onSelectPlayerInsignia = handleSelectInsignia,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                        CommandCareerStatsBanner(
                            stats = stats,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        HomeCurrentEventsPanel(
                            featuredEventTitle = featuredEvent.chapter.title,
                            featuredRangerId = featuredEventRanger?.id ?: "mmpr_ninjor",
                            featuredRangerName = featuredEventRanger?.name ?: "Ninjor",
                            featuredAccent = featuredEventRanger?.color ?: ArcadeNeonCyan,
                            summary = homeSummary,
                            onClick = { onNavigateTab("events") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                        HomeExpeditionsPanel(
                            activeCount = activeExpeditionsCount,
                            expGems = profile.expeditionGems,
                            passLevel = expPassSnapshot.currentLevel,
                            passClaimable = expPassSnapshot.totalClaimableCount,
                            onClick = { onNavigateTab("expeditions") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                        HomeBattleTowerPanel(
                            summary = homeSummary,
                            onOpenTowers = { onNavigateTab("towers") },
                            onSelectStandard = { onNavigateTab("tower_standard") },
                            onSelectAdvanced = { onNavigateTab("tower_advanced") },
                            onSelectExpert = { onNavigateTab("tower_expert") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                        HomeSeasonPassPanel(
                            snapshot = passSnapshot,
                            claimableCount = passClaimableCount,
                            onClick = { onNavigateTab("pass") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                        HomeLeaderboardsAndUtilityDock(
                            friendCount = profile.friendUids.size,
                            onOpenGlobalLeaderboard = { onNavigateTab("leaderboard_global") },
                            onOpenFriendsLeaderboard = { onNavigateTab("leaderboard_friends") },
                            onOpenAlpha5 = { onNavigateTab("advisor") },
                        )
                    }
                }
            } else {
                // Mobile Portrait Command Center:
                // Hero Centerpiece dominates (~50% height); Career Stats ticker sits directly below;
                // 4 Activity Banners are compact, crisp, and high-utility in a tight 2×2 grid.
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    // 1. LARGE Prominent Player Identity Showcase Centerpiece (Favorite Ranger, Title, Plate)
                    CommandCenterpieceCard(
                        callsign = profile.callsign,
                        level = profile.level.toInt(),
                        title = equippedTitle,
                        plate = equippedPlate,
                        insignia = equippedInsignia,
                        favoriteRanger = favoriteRanger,
                        favoriteOwned = favoriteOwned,
                        favoriteSuitFormId = favoriteSuitFormId,
                        favoritePower = favoritePower,
                        onSelectFavoriteRanger = onSelectFavoriteRanger,
                        onSelectPlayerTitle = handleSelectTitle,
                        onSelectPlayerPlate = handleSelectPlate,
                        onSelectPlayerInsignia = handleSelectInsignia,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.95f)
                            .heightIn(min = 228.dp),
                    )

                    // 2. Smoothly Auto-Scrolling Career Statistics Banner
                    CommandCareerStatsBanner(
                        stats = stats,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    // 3. Compact 2×2 High-Utility Activity Banners (Live Events + Expeditions / Battle Towers + Season Pass)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.22f),
                        verticalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(gap),
                        ) {
                            HomeCurrentEventsPanel(
                                featuredEventTitle = featuredEvent.chapter.title,
                                featuredRangerId = featuredEventRanger?.id ?: "mmpr_ninjor",
                                featuredRangerName = featuredEventRanger?.name ?: "Ninjor",
                                featuredAccent = featuredEventRanger?.color ?: ArcadeNeonCyan,
                                summary = homeSummary,
                                onClick = { onNavigateTab("events") },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                            HomeExpeditionsPanel(
                                activeCount = activeExpeditionsCount,
                                expGems = profile.expeditionGems,
                                passLevel = expPassSnapshot.currentLevel,
                                passClaimable = expPassSnapshot.totalClaimableCount,
                                onClick = { onNavigateTab("expeditions") },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(gap),
                        ) {
                            HomeBattleTowerPanel(
                                summary = homeSummary,
                                onOpenTowers = { onNavigateTab("towers") },
                                onSelectStandard = { onNavigateTab("tower_standard") },
                                onSelectAdvanced = { onNavigateTab("tower_advanced") },
                                onSelectExpert = { onNavigateTab("tower_expert") },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                            HomeSeasonPassPanel(
                                snapshot = passSnapshot,
                                claimableCount = passClaimableCount,
                                onClick = { onNavigateTab("pass") },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                    }

                    // 4. Direct Leaderboards (Global + Friends) & Alpha 5 Utility Dock (Vault removed)
                    HomeLeaderboardsAndUtilityDock(
                        friendCount = profile.friendUids.size,
                        onOpenGlobalLeaderboard = { onNavigateTab("leaderboard_global") },
                        onOpenFriendsLeaderboard = { onNavigateTab("leaderboard_friends") },
                        onOpenAlpha5 = { onNavigateTab("advisor") },
                    )
                }
            }
        }

        if (showTitlePopup) {
            PlayerTitleSelectionDialog(
                data = data,
                onEquipTitle = onEquipTitle,
                onDismiss = { showTitlePopup = false },
            )
        }
        if (showPlatePopup) {
            PlayerPlateSelectionDialog(
                data = data,
                onEquipPlate = onEquipPlate,
                onDismiss = { showPlatePopup = false },
            )
        }
        if (showInsigniaPopup) {
            PlayerInsigniaSelectionDialog(
                data = data,
                onEquipInsignia = onEquipInsignia,
                onDismiss = { showInsigniaPopup = false },
            )
        }
    }
}

/**
 * Commanding Player Identity Showcase Centerpiece.
 * Large near-square / tall rectangular showcase featuring:
 * - Full-bleed animated Player Plate canvas (ambient light sweep, animated procedural pattern,
 *   glowing border pulse, and floating Morphin energy particles).
 * - Full-body animated Favorite Ranger Option B sprite with continuous idle pose, unlocked suit
 *   form, signature weapon, volumetric aura, pedestal, and interactive tap-to-flourish.
 * - Bold illuminated animated Player Title nameplate with continuous shimmer & glow effects.
 * - Dedicated quick-access controls to open each of the 3 separate selection screens.
 */
@Composable
private fun CommandCenterpieceCard(
    callsign: String,
    level: Int,
    title: ProfileTitleDef,
    plate: ProfilePlateDef,
    insignia: ProfileInsigniaDef?,
    favoriteRanger: RangerDef,
    favoriteOwned: OwnedRanger?,
    favoriteSuitFormId: String?,
    favoritePower: Int,
    onSelectFavoriteRanger: () -> Unit,
    onSelectPlayerTitle: () -> Unit,
    onSelectPlayerPlate: () -> Unit,
    onSelectPlayerInsignia: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "centerpiece_anims")
    val platePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "plate_phase",
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.62f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_pulse",
    )
    val titleSweep by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "title_sweep",
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.2.dp, plate.borderColor.copy(alpha = 0.72f + 0.28f * glowPulse)),
        colors = CardDefaults.cardColors(containerColor = plate.gradientStart),
        modifier = modifier.testTag("command_identity_centerpiece"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(plate.gradientStart, plate.gradientMid, plate.gradientEnd),
                    ),
                ),
        ) {
            // Layer 1: Animated Player Plate Pattern + Ambient Lighting + Energy Particles
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                // Procedural plate pattern (grids, dragon scales, stars, solaris runes, etc.)
                drawProfilePlatePattern(plate, platePhase)

                // Ambient volumetric spotlight behind the Favorite Ranger stage (left-center)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            favoriteRanger.color.copy(alpha = 0.26f * glowPulse),
                            plate.accentColor.copy(alpha = 0.14f * glowPulse),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.28f, h * 0.54f),
                        radius = h * 0.56f,
                    ),
                    radius = h * 0.56f,
                    center = Offset(w * 0.28f, h * 0.54f),
                )

                // Subtle sweeping diagonal ambient light ribbon across the Player Plate
                val sheenX = w * ((platePhase * 1.6f) - 0.3f)
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            plate.accentColor.copy(alpha = 0.11f),
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        start = Offset(sheenX - w * 0.18f, 0f),
                        end = Offset(sheenX + w * 0.18f, h),
                    ),
                )

                // Continuous subtle floating energy motes/particles across the Plate
                val particleSeeds = listOf(
                    Triple(0.10f, 0.24f, 0.00f),
                    Triple(0.24f, 0.78f, 0.22f),
                    Triple(0.44f, 0.20f, 0.48f),
                    Triple(0.62f, 0.82f, 0.65f),
                    Triple(0.84f, 0.26f, 0.34f),
                    Triple(0.91f, 0.68f, 0.80f),
                    Triple(0.52f, 0.52f, 0.15f),
                )
                particleSeeds.forEachIndexed { idx, (fx, fy, phaseOffset) ->
                    val t = (platePhase + phaseOffset) % 1f
                    val yLift = t * h * 0.18f
                    val alpha = sin(t * PI).toFloat().coerceIn(0f, 1f) * 0.68f
                    val col = when (idx % 3) {
                        0 -> plate.accentColor
                        1 -> title.accentColor
                        else -> Color.White
                    }
                    val radius = if (idx % 2 == 0) 2.8f else 2.0f
                    drawCircle(
                        color = col.copy(alpha = alpha),
                        radius = radius,
                        center = Offset(w * fx, (h * fy - yLift).coerceIn(6f, h - 6f)),
                    )
                }
            }

            // Subtle readability scrim behind the middle-right text column while keeping bottom-right Plate artwork vivid
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color.Transparent,
                            0.44f to ObsidianVoid.copy(alpha = 0.14f),
                            1.0f to ObsidianVoid.copy(alpha = 0.38f),
                        ),
                    ),
            )

            // Inner decorative metallic frame hairline
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(4.dp)
                    .border(
                        width = 1.dp,
                        color = plate.accentColor.copy(alpha = 0.28f * glowPulse),
                        shape = RoundedCornerShape(12.dp),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 11.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // TOP ROW: Equipped Player Plate Banner Badge + Commander Level Crest
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onSelectPlayerPlate,
                        color = ObsidianVoid.copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, plate.borderColor.copy(alpha = 0.88f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("centerpiece_player_plate_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Style,
                                contentDescription = "Change Player Plate",
                                tint = plate.accentColor,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = plate.name.uppercase(),
                                fontFamily = PixelifySansFamily,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = plate.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = plate.accentColor,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }

                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.84f),
                        border = BorderStroke(1.2.dp, MorphinGold.copy(alpha = 0.92f)),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stars,
                                contentDescription = null,
                                tint = MorphinGold,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "CMD LV.$level",
                                fontFamily = PixelifySansFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                            )
                        }
                    }
                }

                // MIDDLE HERO SHOWCASE: Large Full-Body Animated Favorite Ranger + Commander Callsign & Illuminated Title
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // LEFT HERO STAGE: Large Full-Body Animated Option B Favorite Ranger Sprite
                    Box(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Hd2dRangerSpritePreview(
                            rangerId = favoriteRanger.id,
                            rangerName = favoriteRanger.name,
                            fallbackDef = favoriteRanger,
                            suitFormId = favoriteSuitFormId,
                            animCategory = RangerAnimCategory.IDLE,
                            interactiveTapFlourish = true,
                            showPedestal = true,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 2.dp),
                        )

                        // Interactive Equipped Insignia Crest pinned to the Favorite Ranger Showcase Card
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 2.dp, end = 2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onSelectPlayerInsignia)
                                .testTag("centerpiece_insignia_crest_badge"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (insignia != null) {
                                ProfileInsigniaCrest(
                                    insignia = insignia,
                                    size = 42.dp,
                                    animated = true,
                                )
                            } else {
                                EmptyInsigniaCrestSlot(
                                    accentColor = plate.accentColor,
                                    size = 34.dp,
                                )
                            }
                        }

                        // Crisp Ranger Nameplate Tag anchored at the bottom of the pedestal
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.86f),
                            border = BorderStroke(1.dp, favoriteRanger.color.copy(alpha = 0.85f)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.align(Alignment.BottomCenter),
                        ) {
                            Text(
                                text = "${favoriteRanger.name.uppercase()} • LV.${favoriteOwned?.level ?: 1}",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }

                    // RIGHT IDENTITY STAGE: Commander Callsign, Large Illuminated Player Title, & Ranger Power Readout
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start,
                    ) {
                        Text(
                            text = "COMMANDER",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            color = plate.accentColor.copy(alpha = 0.92f),
                        )
                        Text(
                            text = callsign.ifBlank { "COMMANDER" },
                            fontFamily = PixelifySansFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Spacer(modifier = Modifier.height(7.dp))

                        // Large Illuminated Animated Player Title Ribbon
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianVoid.copy(alpha = 0.88f))
                                .border(
                                    width = 1.6.dp,
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            title.accentColor.copy(alpha = 0.55f * glowPulse),
                                            title.accentColor.copy(alpha = glowPulse),
                                            Color.White.copy(alpha = 0.85f * glowPulse),
                                            title.accentColor.copy(alpha = 0.65f * glowPulse),
                                        ),
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                )
                                .clickable(onClick = onSelectPlayerTitle)
                                .testTag("centerpiece_player_title_button"),
                        ) {
                            // Continuous shimmering energy sweep across the Title banner
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val sw = size.width
                                val sh = size.height
                                val cx = sw * titleSweep
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            title.accentColor.copy(alpha = 0.24f),
                                            Color.White.copy(alpha = 0.18f),
                                            Color.Transparent,
                                        ),
                                        startX = cx - sw * 0.26f,
                                        endX = cx + sw * 0.26f,
                                    ),
                                )
                                // Subtle glowing energy pips at left/right edges
                                drawCircle(
                                    color = title.accentColor.copy(alpha = 0.55f * glowPulse),
                                    radius = 3.2f,
                                    center = Offset(sw - 10f, sh * 0.30f),
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.45f * glowPulse),
                                    radius = 2.0f,
                                    center = Offset(sw - 18f, sh * 0.72f),
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MilitaryTech,
                                    contentDescription = "Change Player Title",
                                    tint = title.accentColor,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "TITLE",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary,
                                        letterSpacing = 0.8.sp,
                                    )
                                    Text(
                                        text = title.label.uppercase(),
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = title.accentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = null,
                                    tint = title.accentColor.copy(alpha = 0.85f),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(7.dp))

                        // Favorite Ranger Role & Power Showcase Telemetry
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, BorderSteel.copy(alpha = 0.85f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = favoriteRanger.role.uppercase(),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MetallicSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "PWR $favoritePower",
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ArcadeNeonGold,
                                )
                            }
                        }
                    }
                }

                // BOTTOM CUSTOMIZATION BAR: Favorite Ranger & Earned Insignia quick-swap
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CenterpieceCustomizePill(
                        label = "RANGER",
                        icon = Icons.Filled.Person,
                        accent = favoriteRanger.color,
                        onClick = onSelectFavoriteRanger,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("centerpiece_favorite_ranger_button"),
                    )
                    CenterpieceCustomizePill(
                        label = if (insignia != null) insignia.name.uppercase() else "INSIGNIA",
                        icon = Icons.Filled.Shield,
                        accent = insignia?.primaryColor ?: MorphinGold,
                        onClick = onSelectPlayerInsignia,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("centerpiece_insignia_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun CenterpieceCustomizePill(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = ObsidianVoid.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.78f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.heightIn(min = 32.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Customize $label",
                tint = accent,
                modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontFamily = PixelifySansFamily,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Compact horizontal Career Statistics Banner directly beneath the centerpiece.
 * Smoothly auto-scrolls through existing career statistics while still allowing manual horizontal swipe.
 */
@Composable
private fun CommandCareerStatsBanner(
    stats: ProfileStatsSnapshot,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    val statItems = remember(stats) {
        listOf(
            Triple("BATTLES WON", "${stats.battlesWon}", ArcadeNeonGold),
            Triple("SQUAD PWR", "${stats.squadPower}", ArcadeNeonCyan),
            Triple("RANGERS", "${stats.unlockedRangersCount}/${stats.totalRangersCount}", ArcadeNeonEmerald),
            Triple("TOWER MAX", "F${stats.highestTowerFloor}", ShadowViolet),
            Triple("TOWER SCORE", "${stats.towerScore}", ArcadeNeonGold),
            Triple("ZORDS", "${stats.unlockedZordsCount}/${stats.totalZordsCount}", MorphinGold),
            Triple("CAMPAIGN", "${stats.campaignStars}★", ArcadeNeonCyan),
            Triple("PRIME ACTS", "${stats.completedEarthPrimeActsCount}/2", MorphinGold),
            Triple("MOON BOSSES", "${stats.machineBossesCleared}", ArcadeNeonGold),
            Triple("MACHINE WPNS", "${stats.unlockedMachineWeaponsCount}/6", ArcadeNeonCyan),
            Triple("SUIT FORMS", "${stats.unlockedSuitFormsCount}", ShadowViolet),
            Triple("MASTER MAX", "LV.${stats.maxMasterLevel}", DragonEmerald),
            Triple("ZORD PWR", "${stats.activeZordPower}", DragonEmerald),
            Triple("UPGRADES", "${stats.totalWeaponUpgrades + stats.totalMoveUpgrades}", MetallicSilver),
        )
    }

    // Smooth continuous ticker auto-scroll across the existing career stats
    LaunchedEffect(statItems) {
        delay(1200L)
        while (true) {
            if (!scrollState.isScrollInProgress && scrollState.maxValue > 0) {
                val loopPoint = scrollState.maxValue / 2
                val next = scrollState.value + 1
                if (loopPoint > 0 && next >= loopPoint) {
                    scrollState.scrollTo(0)
                } else {
                    scrollState.scrollTo(next)
                }
            }
            delay(36L)
        }
    }

    Surface(
        color = SteelSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .height(32.dp)
            .testTag("command_career_stats_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(scrollState)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Render twice for seamless continuous ticker wrap-around
            repeat(2) { pass ->
                statItems.forEachIndexed { idx, (label, value, accent) ->
                    CareerStatItem(label = label, value = value, accent = accent)
                    if (pass == 0 || idx < statItems.lastIndex) {
                        CareerStatDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun CareerStatItem(
    label: String,
    value: String,
    accent: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            maxLines = 1,
        )
        Text(
            text = value,
            fontFamily = PixelifySansFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
        )
    }
}

@Composable
private fun CareerStatDivider() {
    Text(
        text = "•",
        fontSize = 8.sp,
        color = TextSecondary.copy(alpha = 0.55f),
    )
}

/**
 * Compact, high-utility Live Events tile: featured event portrait, UTC reset countdown,
 * event unlock ratio, and daily Color Crystal Trial runs remaining.
 */
@Composable
private fun HomeCurrentEventsPanel(
    featuredEventTitle: String,
    featuredRangerId: String,
    featuredRangerName: String,
    featuredAccent: Color,
    summary: HomeActivitySummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArcadePixelPanel(
        borderColor = ArcadeNeonCyan,
        backgroundColor = ArcadePanelDeep,
        showCornerRivets = false,
        onClick = onClick,
        modifier = modifier.testTag("directive_character_events"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_pixel_events_banner),
                contentDescription = "Live Events Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ObsidianVoid.copy(alpha = 0.90f),
                                ObsidianVoid.copy(alpha = 0.82f),
                                ObsidianVoid.copy(alpha = 0.94f),
                            ),
                        ),
                    ),
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ArcadePixelBadge(
                        text = "EVENTS",
                        accent = ArcadeNeonCyan,
                        fontSize = 8.sp,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = ArcadeNeonCyan,
                            modifier = Modifier.size(10.dp),
                        )
                        Text(
                            text = summary.utcResetFormatted,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MetallicSilver,
                            maxLines = 1,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    RangerPortraitThumbnail(
                        rangerId = featuredEventIdRemapped(featuredRangerId),
                        rangerName = featuredRangerName,
                        accentColor = featuredAccent,
                        size = 30.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = featuredEventTitle,
                            fontFamily = PixelifySansFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${summary.unlockedEventRangersCount}/${summary.totalEventCampaigns} Hero • ${summary.crystalRunsRemaining}/${summary.crystalRunsDailyCap} Trials",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArcadeNeonGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact, high-utility Expeditions tile: active deployment status, Pass level,
 * Expedition Gems balance, and instant claim alert or segmented progress bar.
 */
@Composable
private fun HomeExpeditionsPanel(
    activeCount: Int,
    expGems: Long,
    passLevel: Int,
    passClaimable: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArcadePixelPanel(
        borderColor = if (passClaimable > 0) ArcadeNeonGold else DragonEmerald,
        backgroundColor = ArcadePanelDeep,
        showCornerRivets = false,
        onClick = onClick,
        modifier = modifier.testTag("directive_expeditions"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArcadePixelBadge(text = "EARTH PRIME", accent = DragonEmerald, fontSize = 8.sp)
                if (passClaimable > 0) {
                    ArcadePixelBadge(text = "$passClaimable CLAIM", accent = ArcadeNeonGold, fontSize = 7.5.sp)
                } else {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = null,
                        tint = DragonEmerald,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = if (activeCount > 0) "$activeCount SQUAD DEPLOYED" else "READY TO DEPLOY",
                    fontFamily = PixelifySansFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (activeCount > 0) ArcadeNeonEmerald else ArcadeNeonGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Pass Lv.$passLevel • ${expGems}G",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MetallicSilver,
                    maxLines = 1,
                )
            }

            ArcadeSegmentedBar(
                progress = (passLevel.toFloat() / 500f).coerceIn(0.06f, 1f),
                fillColor = if (passClaimable > 0) ArcadeNeonGold else DragonEmerald,
                segments = 6,
                height = 4.dp,
            )
        }
    }
}

/**
 * Compact, high-utility Battle Towers tile: live Tower Score + 3 directly tappable
 * quick-launch floor pills (Standard, Advanced, Expert).
 */
@Composable
private fun HomeBattleTowerPanel(
    summary: HomeActivitySummary,
    onOpenTowers: () -> Unit,
    onSelectStandard: () -> Unit,
    onSelectAdvanced: () -> Unit,
    onSelectExpert: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArcadePixelPanel(
        borderColor = ShadowViolet,
        backgroundColor = ArcadePanelDeep,
        showCornerRivets = false,
        onClick = onOpenTowers,
        modifier = modifier.testTag("directive_battle_towers"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArcadePixelBadge(text = "TOWERS", accent = ShadowViolet, fontSize = 8.sp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = ShadowViolet,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "${summary.towerScore} PT",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ArcadeNeonGold,
                        maxLines = 1,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MiniTowerChip("STD", "F${summary.standardHighestFloor}", ArcadeNeonCyan, onSelectStandard, Modifier.weight(1f))
                MiniTowerChip("ADV", "F${summary.advancedHighestFloor}", ArcadeNeonGold, onSelectAdvanced, Modifier.weight(1f))
                MiniTowerChip("EXP", "F${summary.expertHighestFloor}", RangerCrimson, onSelectExpert, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MiniTowerChip(
    label: String,
    floor: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = ObsidianVoid.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.78f)),
        shape = RoundedCornerShape(5.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = label, fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
            Text(
                text = floor,
                fontFamily = PixelifySansFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                maxLines = 1,
            )
        }
    }
}

/**
 * Compact, high-utility Season Pass tile: active track label, Rank/Max, exact XP progress,
 * claimable rewards badge, and segmented progress meter.
 */
@Composable
private fun HomeSeasonPassPanel(
    snapshot: SeasonalPassProgressSnapshot,
    claimableCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArcadePixelPanel(
        borderColor = if (claimableCount > 0) ArcadeNeonGold else snapshot.trackId.accentColor,
        backgroundColor = ArcadePanelDeep,
        showCornerRivets = false,
        onClick = onClick,
        modifier = modifier.testTag("directive_morphin_pass"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArcadePixelBadge(
                    text = "SEASON PASS",
                    accent = snapshot.trackId.accentColor,
                    fontSize = 8.sp,
                )
                if (claimableCount > 0) {
                    ArcadePixelBadge(
                        text = "$claimableCount CLAIM",
                        accent = ArcadeNeonEmerald,
                        fontSize = 7.5.sp,
                    )
                } else {
                    Text(
                        text = "RK ${snapshot.baseRank}/${BattlePassCatalog.MAX_BASE_RANK}",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ArcadeNeonGold,
                        maxLines = 1,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = snapshot.trackId.shortLabel.uppercase(),
                    fontFamily = PixelifySansFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (snapshot.isPrestigeActive) {
                        "PRESTIGE +${snapshot.prestigeRanks} • ${snapshot.xpIntoCurrentTier}/${snapshot.tierXpSpan} XP"
                    } else {
                        "Next: ${snapshot.xpIntoCurrentTier}/${snapshot.tierXpSpan} XP"
                    },
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = MetallicSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            ArcadeSegmentedBar(
                progress = snapshot.tierProgressFraction.coerceIn(0.06f, 1f),
                fillColor = if (claimableCount > 0) ArcadeNeonEmerald else snapshot.trackId.accentColor,
                segments = 6,
                height = 4.dp,
            )
        }
    }
}

/**
 * Bottom Dock without Vault: Global Leaderboard, Friends Leaderboard, and Alpha 5.
 */
@Composable
private fun HomeLeaderboardsAndUtilityDock(
    friendCount: Int,
    onOpenGlobalLeaderboard: () -> Unit,
    onOpenFriendsLeaderboard: () -> Unit,
    onOpenAlpha5: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("command_bottom_dock"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HomeDockActionTile(
            title = "GLOBAL",
            subtitle = "RANKINGS",
            icon = Icons.Filled.Public,
            accent = ArcadeNeonCyan,
            onClick = onOpenGlobalLeaderboard,
            modifier = Modifier
                .weight(1f)
                .testTag("directive_leaderboard_global"),
        )
        HomeDockActionTile(
            title = "FRIENDS",
            subtitle = "$friendCount ALLIES",
            icon = Icons.Filled.Groups,
            accent = DragonEmerald,
            onClick = onOpenFriendsLeaderboard,
            modifier = Modifier
                .weight(1f)
                .testTag("directive_leaderboard_friends"),
        )
        HomeDockActionTile(
            title = "ALPHA 5",
            subtitle = "GUIDANCE",
            icon = Icons.Filled.AutoAwesome,
            accent = ArcadeNeonGold,
            onClick = onOpenAlpha5,
            modifier = Modifier
                .weight(1f)
                .testTag("directive_alpha_5"),
        )
    }
}

@Composable
private fun HomeDockActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ArcadePixelPanel(
        borderColor = accent.copy(alpha = 0.80f),
        backgroundColor = ArcadePanelDeep.copy(alpha = 0.94f),
        showCornerRivets = false,
        onClick = onClick,
        modifier = modifier.heightIn(min = 44.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(13.dp))
                Text(
                    text = title,
                    fontFamily = PixelifySansFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                )
            }
            Text(text = subtitle, fontSize = 7.5.sp, color = TextSecondary, maxLines = 1)
        }
    }
}

private fun featuredEventIdRemapped(id: String): String = when (id) {
    "mmpr_ninjor" -> "mmpr_ninjor"
    "alien_white" -> "alien_white"
    "in_space_silver" -> "in_space_silver"
    else -> id
}

data class HomeActivitySummary(
    val standardHighestFloor: Int,
    val advancedHighestFloor: Int,
    val expertHighestFloor: Int,
    val unlockedEventsCount: Int,
    val eventStarsTotal: Int,
    val eventsResetHours: Int,
    val totalClaimableMissions: Int,
    val passClaimableCount: Int,
    val totalEventCampaigns: Int = unlockedEventsCount,
    val unlockedEventRangersCount: Int = 0,
    val crystalRunsDailyCap: Int = 0,
    val crystalRunsRemaining: Int = 0,
    val towerScore: Long = 0L,
    val utcResetFormatted: String = "00:00 UTC",
)

fun computeHomeActivitySummary(
    profile: PlayerProfile,
    rangers: List<OwnedRanger>,
    passClaimableCount: Int,
    nowMillis: Long = System.currentTimeMillis(),
): HomeActivitySummary {
    val stdSnap = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.STANDARD)
    val advSnap = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.ADVANCED)
    val expSnap = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.EXPERT_LORD_ZEDD)

    val ownedIds = rangers.filter { it.unlocked }.map { it.rangerId }.toSet()
    val totalEventCampaigns = SpecialCampaignCatalog.eventCampaigns.size
    val unlockedEventRangersCount = SpecialCampaignCatalog.eventCampaigns.count { campaign ->
        campaign.featuredRangerId in ownedIds
    }
    val eventStars = SpecialCampaignCatalog.eventCampaigns.sumOf { chapter ->
        chapter.chapter.missions.count { m ->
            m.rewardShardTargetId != null && m.rewardShardTargetId in ownedIds
        } * 3
    }

    val todayKey = DailyMissionCatalog.currentUtcDateKey(nowMillis)
    val crystalRunsDailyCap = ColorCrystalTrialCatalog.allTrials.size * ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL
    val usedCrystalRuns = if (profile.dailyResetKey == todayKey) {
        ColorCrystalTrialCatalog.allTrials.sumOf { trial ->
            (profile.dailyCrystalTrialRuns[trial.missionDef.id] ?: 0L).toInt()
                .coerceIn(0, ColorCrystalTrialCatalog.MAX_DAILY_RUNS_PER_TRIAL)
        }
    } else {
        0
    }
    val crystalRunsRemaining = (crystalRunsDailyCap - usedCrystalRuns).coerceAtLeast(0)

    val millisInDay = 86_400_000L
    val remainingMillis = millisInDay - (nowMillis % millisInDay)
    val resetHours = (remainingMillis / 3_600_000L).toInt()
    val resetMins = ((remainingMillis % 3_600_000L) / 60_000L).toInt()
    val utcResetFormatted = "${resetHours}h ${resetMins}m"

    val towerScore = (stdSnap.highestFloor * 100L) +
        (advSnap.highestFloor * 250L) +
        (expSnap.highestFloor * 500L) +
        (stdSnap.clearCount * 1000L) +
        (advSnap.clearCount * 2500L) +
        (expSnap.clearCount * 5000L)

    return HomeActivitySummary(
        standardHighestFloor = stdSnap.highestFloor,
        advancedHighestFloor = advSnap.highestFloor,
        expertHighestFloor = expSnap.highestFloor,
        unlockedEventsCount = totalEventCampaigns,
        eventStarsTotal = eventStars,
        eventsResetHours = resetHours,
        totalClaimableMissions = 0,
        passClaimableCount = passClaimableCount,
        totalEventCampaigns = totalEventCampaigns,
        unlockedEventRangersCount = unlockedEventRangersCount,
        crystalRunsDailyCap = crystalRunsDailyCap,
        crystalRunsRemaining = crystalRunsRemaining,
        towerScore = towerScore,
        utcResetFormatted = utcResetFormatted,
    )
}
