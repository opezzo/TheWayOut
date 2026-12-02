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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.combat.ZordArtPreview
import com.example.model.GameCatalog
import com.example.model.MasterId
import com.example.model.MasterProgressSnapshot
import com.example.model.MasterRewardCategory
import com.example.model.PairingStatus
import com.example.model.PlayerProfile
import com.example.model.TerraVentureCatalog
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.EarthPrimeBladeStyle
import com.example.ui.components.EarthPrimeBladesContainer
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.hd2d.Hd2dSignatureWeaponSprite
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlin.math.PI
import kotlin.math.sin

enum class TerraVentureSection(val label: String) {
    COUNCIL("Council"),
    REWARD_SHOP("Rewards"),
    MASTERED_WEAPONS("Weapons"),
    VISUAL_EFFECTS("VFX"),
    LEGACY("Legacy"),
    ARCHIVE("Archive"),
}

private data class StationMasterAnchor(
    val master: MasterId,
    val moduleLabel: String,
    val xFraction: Float,
    val yFraction: Float,
)

/**
 * TERRA VENTURE Screen — Orbital Master Headquarters & Endgame Mentorship Facility.
 *
 * - COUNCIL displays the interactive external view of Terra Venture with all 6 Master modules
 *   placed across distinct sections of the space station.
 * - Tapping ANY Master module enters that Master's individual Sanctuary Room (accessible at any
 *   time regardless of which Master is currently committed), which houses that Master's bespoke
 *   Environment Chamber plus their Progression, Focus Tree, and Challenges.
 * - Masters are NEVER auto-assigned: players freely visit rooms and explicitly commit to 1 Master
 *   at a time (100% completion required to switch).
 * - REWARD SHOP (level-gated, no separate currency), VISUAL EFFECTS (VFX Collection & Equip Armory),
 *   LEGACY, and ARCHIVE remain accessible at top level.
 */
@Composable
fun TerraVentureScreen(
    data: GameDashboardData,
    onCommitMaster: (String) -> Unit,
    onCompleteChallenge: (String, String) -> Unit,
    onSelectFocusNode: (String, String) -> Unit,
    onClaimReward: (String, String) -> Unit,
    onEquipRangerVfx: (String?, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    var activeSection by remember { mutableStateOf(TerraVentureSection.COUNCIL) }
    var visitingMasterId by remember { mutableStateOf<String?>(null) }

    val profile = data.profile
    val activeCommittedMaster = remember(profile.activeMasterId) {
        MasterId.fromIdOrNull(profile.activeMasterId)
    }
    val activeCommittedSnapshot = remember(profile, activeCommittedMaster) {
        activeCommittedMaster?.let { TerraVentureCatalog.computeSnapshot(it, profile) }
    }

    // Individual Master Room route (Environment + Progression + Focus Tree + Challenges)
    val visitedMaster = remember(visitingMasterId) {
        visitingMasterId?.let { MasterId.fromIdOrNull(it) }
    }
    if (visitedMaster != null) {
        val visitedSnapshot = remember(profile, visitedMaster) {
            TerraVentureCatalog.computeSnapshot(visitedMaster, profile)
        }
        MasterSanctuaryRoomView(
            master = visitedMaster,
            profile = profile,
            snapshot = visitedSnapshot,
            activeCommittedMaster = activeCommittedMaster,
            onBack = { visitingMasterId = null },
            onCommitMaster = onCommitMaster,
            onCompleteChallenge = onCompleteChallenge,
            onSelectFocusNode = onSelectFocusNode,
            onClaimReward = { rewId -> onClaimReward(visitedMaster.id, rewId) },
            modifier = modifier,
        )
        return
    }

    // Reward Shop browse target defaults to active committed Master if present, else Zordon for browsing
    var browsingRewardMasterId by remember(activeCommittedMaster?.id) {
        mutableStateOf(activeCommittedMaster?.id ?: MasterId.ZORDON.id)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("terra_venture_screen"),
    ) {
        // Top Header Banner (never auto-assigns a Master)
        TerraVentureHeader(
            activeMaster = activeCommittedMaster,
            activeSnapshot = activeCommittedSnapshot,
        )

        // 4 Top-Level Sections in Unified Slim Xbox 360 Blades Container
        val sections = TerraVentureSection.entries
        val selectedIndex = sections.indexOf(activeSection).coerceAtLeast(0)
        EarthPrimeBladesContainer(
            items = sections,
            selectedIndex = selectedIndex,
            onSelectIndex = { idx -> activeSection = sections[idx] },
            compactChrome = true,
            showSelectorPills = true,
            alwaysShowSelectorPills = true,
            pillTestTagFor = { section -> "tv_tab_${section.name.lowercase()}" },
            testTagPrefix = "tv",
            styleFor = { section -> terraVentureBladeStyle(section, activeCommittedMaster) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 6.dp, vertical = 4.dp),
        ) { section, _, contentModifier ->
            Box(modifier = contentModifier) {
                when (section) {
                    TerraVentureSection.COUNCIL -> TerraVentureExteriorCouncilSection(
                        profile = profile,
                        activeMaster = activeCommittedMaster,
                        activeSnapshot = activeCommittedSnapshot,
                        onVisitMaster = { visitingMasterId = it },
                    )
                    TerraVentureSection.REWARD_SHOP -> {
                        val shopMaster = remember(browsingRewardMasterId) {
                            TerraVentureCatalog.getMaster(browsingRewardMasterId)
                        }
                        val shopSnapshot = remember(profile, shopMaster) {
                            TerraVentureCatalog.computeSnapshot(shopMaster, profile)
                        }
                        MasterRewardShopSection(
                            selectedMaster = shopMaster,
                            activeCommittedMasterId = profile.activeMasterId,
                            snapshot = shopSnapshot,
                            claimedIds = profile.claimedMasterRewardIds,
                            onSelectBrowseMaster = { browsingRewardMasterId = it },
                            onClaimReward = { rewId -> onClaimReward(shopMaster.id, rewId) },
                            onOpenMasteredWeaponsArmory = { activeSection = TerraVentureSection.MASTERED_WEAPONS },
                        )
                    }
                    TerraVentureSection.MASTERED_WEAPONS -> TerraVentureMasteredWeaponsSection(
                        data = data,
                        selectedMasterFilterId = browsingRewardMasterId,
                        onSelectMasterFilter = { browsingRewardMasterId = it },
                    )
                    TerraVentureSection.VISUAL_EFFECTS -> TerraVentureVisualEffectsSection(
                        data = data,
                        onEquipRangerVfx = onEquipRangerVfx,
                    )
                    TerraVentureSection.LEGACY -> MasterLegacySection(
                        profile = profile,
                        onVisitMaster = { visitingMasterId = it },
                    )
                    TerraVentureSection.ARCHIVE -> MasterArchiveSection(
                        activeCommittedMasterId = profile.activeMasterId,
                        onVisitMaster = { visitingMasterId = it },
                    )
                }
            }
        }
    }
}

private fun terraVentureBladeStyle(
    section: TerraVentureSection,
    activeMaster: MasterId?,
): EarthPrimeBladeStyle {
    return when (section) {
        TerraVentureSection.COUNCIL -> EarthPrimeBladeStyle(
            tagSuffix = section.name.lowercase(),
            verticalTabLabel = section.label.uppercase(),
            headerTitle = "Terra Venture • Council",
            headerBadge = activeMaster?.masterName ?: "6 MASTERS",
            accentColor = ArcadeNeonGold,
            secondaryAccent = ArcadeNeonCyan,
            bodyTopColor = Color(0xFF141B2B),
            bodyMidColor = Color(0xFF0E1420),
            bodyBottomColor = ObsidianVoid,
        )
        TerraVentureSection.REWARD_SHOP -> EarthPrimeBladeStyle(
            tagSuffix = section.name.lowercase(),
            verticalTabLabel = section.label.uppercase(),
            headerTitle = "Master Reward Shop",
            headerBadge = "MILESTONES",
            accentColor = ArcadeNeonEmerald,
            secondaryAccent = MorphinGold,
            bodyTopColor = Color(0xFF10221C),
            bodyMidColor = Color(0xFF0C1618),
            bodyBottomColor = ObsidianVoid,
        )
        TerraVentureSection.MASTERED_WEAPONS -> EarthPrimeBladeStyle(
            tagSuffix = section.name.lowercase(),
            verticalTabLabel = section.label.uppercase(),
            headerTitle = "Terra Venture • Mastered Weapons",
            headerBadge = "18 MASTERED",
            accentColor = MorphinGold,
            secondaryAccent = ArcadeNeonCyan,
            bodyTopColor = Color(0xFF1E1910),
            bodyMidColor = Color(0xFF121420),
            bodyBottomColor = ObsidianVoid,
        )
        TerraVentureSection.VISUAL_EFFECTS -> EarthPrimeBladeStyle(
            tagSuffix = section.name.lowercase(),
            verticalTabLabel = section.label.uppercase(),
            headerTitle = "Terra Venture • Visual Effects",
            headerBadge = "VFX ARMORY",
            accentColor = ArcadeNeonCyan,
            secondaryAccent = MorphinGold,
            bodyTopColor = Color(0xFF121A30),
            bodyMidColor = Color(0xFF0C1222),
            bodyBottomColor = ObsidianVoid,
        )
        TerraVentureSection.LEGACY -> EarthPrimeBladeStyle(
            tagSuffix = section.name.lowercase(),
            verticalTabLabel = section.label.uppercase(),
            headerTitle = "Master Legacy Hall",
            headerBadge = "ACCOLADES",
            accentColor = MorphinGold,
            secondaryAccent = ArcadeNeonEmerald,
            bodyTopColor = Color(0xFF1C1910),
            bodyMidColor = Color(0xFF121218),
            bodyBottomColor = ObsidianVoid,
        )
        TerraVentureSection.ARCHIVE -> EarthPrimeBladeStyle(
            tagSuffix = section.name.lowercase(),
            verticalTabLabel = section.label.uppercase(),
            headerTitle = "Terra Venture Archive",
            headerBadge = "RECORDS",
            accentColor = ArcadeNeonCyan,
            secondaryAccent = ArcadeNeonGold,
            bodyTopColor = Color(0xFF10202C),
            bodyMidColor = Color(0xFF0C1520),
            bodyBottomColor = ObsidianVoid,
        )
    }
}

@Composable
private fun TerraVentureHeader(
    activeMaster: MasterId?,
    activeSnapshot: MasterProgressSnapshot?,
) {
    Surface(
        color = SteelSurface,
        border = BorderStroke(1.dp, BorderSteel),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Filled.Public,
                    contentDescription = "Terra Venture station",
                    tint = ArcadeNeonGold,
                    modifier = Modifier.size(20.dp),
                )
                Column {
                    Text(
                        text = "TERRA VENTURE",
                        fontFamily = PixelifySansFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                    )
                    Text(
                        text = if (activeMaster != null) {
                            "Active Mentor • ${activeMaster.masterName}"
                        } else {
                            "Orbital Mentorship Facility • No Mentor Selected"
                        },
                        fontSize = 10.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            val isDone = activeSnapshot?.is100PercentComplete == true
            val pillAccent = when {
                activeMaster == null -> ArcadeNeonCyan
                isDone -> ArcadeNeonEmerald
                else -> MorphinGold
            }
            Surface(
                color = ObsidianVoid.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, pillAccent),
                shape = RoundedCornerShape(8.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.Stars,
                        contentDescription = null,
                        tint = pillAccent,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = when {
                            activeMaster == null -> "SELECT MENTOR"
                            isDone -> "100% COMPLETE"
                            else -> "LV.${activeSnapshot?.currentLevel ?: 1}/${TerraVentureCatalog.MAX_MASTER_LEVEL}"
                        },
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = pillAccent,
                    )
                }
            }
        }
    }
}

/**
 * 1. Council Station Exterior View:
 * Interactive orbital view of Terra Venture with all 6 Master icons positioned on distinct
 * parts of the station. Pressing any Master icon opens their dedicated Sanctuary Room.
 */
@Composable
private fun TerraVentureExteriorCouncilSection(
    profile: PlayerProfile,
    activeMaster: MasterId?,
    activeSnapshot: MasterProgressSnapshot?,
    onVisitMaster: (String) -> Unit,
) {
    val stationAnchors = remember {
        listOf(
            StationMasterAnchor(MasterId.ZORDON, "BIOSPHERE", 0.50f, 0.14f),
            StationMasterAnchor(MasterId.PRINCESS_SHAYLA, "ANIMARIUM POD", 0.17f, 0.27f),
            StationMasterAnchor(MasterId.DIMITRIA, "ORACLE POD", 0.83f, 0.27f),
            StationMasterAnchor(MasterId.GOSEI, "TEMPLE POD", 0.17f, 0.56f),
            StationMasterAnchor(MasterId.CAPTAIN_MITCHELL, "RESCUE BAY", 0.83f, 0.56f),
            StationMasterAnchor(MasterId.MASTER_KAKU, "COMMAND SPIRE", 0.50f, 0.70f),
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "terra_venture_station_anim")
    val beaconPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "beacon_pulse",
    )
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "star_twinkle",
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Compact Top Status Bar
        Surface(
            color = if (activeMaster != null) activeMaster.accentColor.copy(alpha = 0.14f) else SteelSurface.copy(alpha = 0.90f),
            border = BorderStroke(
                width = 1.dp,
                color = if (activeMaster != null) ArcadeNeonEmerald.copy(alpha = 0.7f) else ArcadeNeonCyan.copy(alpha = 0.55f),
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = if (activeMaster != null) {
                            "COMMITTED MENTOR: ${activeMaster.masterName.uppercase()}"
                        } else {
                            "NO MENTOR COMMITTED"
                        },
                        fontFamily = PixelifySansFamily,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (activeMaster != null) ArcadeNeonEmerald else ArcadeNeonGold,
                    )
                    Text(
                        text = if (activeMaster != null && activeSnapshot != null) {
                            "Lv.${activeSnapshot.currentLevel}/${TerraVentureCatalog.MAX_MASTER_LEVEL} • ${activeSnapshot.completionPercent}% Complete • Tap any module to visit"
                        } else {
                            "Tap any Master on Terra Venture to explore their chamber & commit."
                        },
                        fontSize = 8.8.sp,
                        color = TextPrimary.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (activeMaster != null) {
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onVisitMaster(activeMaster.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArcadeNeonEmerald,
                            contentColor = ObsidianVoid,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("btn_enter_active_master"),
                    ) {
                        Text(
                            text = "ENTER",
                            fontFamily = PixelifySansFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        // Interactive External Terra Venture Space Station Viewport
        Surface(
            color = Color(0xFF060A16),
            border = BorderStroke(1.5.dp, ArcadeNeonCyan.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("terra_venture_station_map"),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val mapW = maxWidth
                val mapH = maxHeight

                // External Space Station Artwork
                Image(
                    painter = painterResource(id = R.drawable.img_terra_venture_exterior),
                    contentDescription = "External view of Terra Venture space station with 6 Master quarters",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                // Subtle Dark Scrim for High-Contrast Orbital Legibility
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x55040814),
                                    Color(0x22040814),
                                    Color(0x33040814),
                                    Color(0x99040814),
                                ),
                            ),
                        ),
                )

                // Animated Orbital Conduit Lines, Pulsing Beacon Halos & Twinkling Stars
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val hub = Offset(w * 0.50f, h * 0.42f)

                    // Subtle orbital telemetry links connecting each Master module to the station core
                    stationAnchors.forEach { anchor ->
                        val pos = Offset(w * anchor.xFraction, h * anchor.yFraction)
                        val isCommitted = anchor.master.matchesId(profile.activeMasterId)
                        val isMastered = TerraVentureCatalog.isMasterCompleted(anchor.master, profile)
                        val lineColor = when {
                            isCommitted -> ArcadeNeonEmerald
                            isMastered -> ArcadeNeonGold
                            else -> anchor.master.accentColor
                        }
                        drawLine(
                            color = lineColor.copy(alpha = if (isCommitted) 0.42f else 0.22f),
                            start = hub,
                            end = pos,
                            strokeWidth = if (isCommitted) 2.5f else 1.5f,
                        )
                        // Expanding radar pulse ring around each Master docking node
                        val pulseRadius = 28f + beaconPulse * (if (isCommitted) 34f else 22f)
                        val pulseAlpha = (1f - beaconPulse) * (if (isCommitted) 0.65f else 0.35f)
                        drawCircle(
                            color = lineColor.copy(alpha = pulseAlpha),
                            radius = pulseRadius,
                            center = pos,
                            style = Stroke(width = if (isCommitted) 3f else 2f),
                        )
                    }

                    // Crisp twinkling space stars along outer margins
                    val starCoords = listOf(
                        0.08f to 0.08f, 0.92f to 0.10f, 0.12f to 0.84f,
                        0.88f to 0.82f, 0.31f to 0.07f, 0.69f to 0.07f,
                        0.06f to 0.42f, 0.94f to 0.42f,
                    )
                    starCoords.forEachIndexed { idx, (sx, sy) ->
                        val localAlpha = (0.35f + 0.55f * ((sin(beaconPulse * 2f * PI + idx).toFloat() + 1f) * 0.5f)) * twinkle
                        drawCircle(
                            color = Color.White.copy(alpha = localAlpha),
                            radius = if (idx % 2 == 0) 2.2f else 1.6f,
                            center = Offset(w * sx, h * sy),
                        )
                    }
                }

                // 6 Interactive Master Station Icons anchored across Terra Venture
                val pinWidth = 104.dp
                val pinHeight = 86.dp
                stationAnchors.forEach { anchor ->
                    val master = anchor.master
                    val snap = remember(profile, master) {
                        TerraVentureCatalog.computeSnapshot(master, profile)
                    }
                    val xOffset = (mapW * anchor.xFraction - pinWidth / 2f).coerceIn(2.dp, (mapW - pinWidth - 2.dp).coerceAtLeast(2.dp))
                    val yOffset = (mapH * anchor.yFraction - pinHeight / 2f).coerceIn(4.dp, (mapH - pinHeight - 36.dp).coerceAtLeast(4.dp))

                    StationMasterBeaconPin(
                        anchor = anchor,
                        snapshot = snap,
                        onClick = { onVisitMaster(master.id) },
                        modifier = Modifier
                            .offset(x = xOffset, y = yOffset)
                            .width(pinWidth),
                    )
                }

                // Bottom Translucent Terra Venture Rules Strip
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, BorderSteel.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                ) {
                    Text(
                        text = "ALL 6 CHAMBERS OPEN TO VISIT • COMMIT TO 1 MASTER AT A TIME (100% TO SWITCH)",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonCyan,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StationMasterBeaconPin(
    anchor: StationMasterAnchor,
    snapshot: MasterProgressSnapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val master = anchor.master
    val ringColor = when {
        snapshot.isCommitted -> ArcadeNeonEmerald
        snapshot.is100PercentComplete -> ArcadeNeonGold
        else -> master.accentColor
    }
    val statusLabel = when {
        snapshot.isCommitted -> "ACTIVE • LV.${snapshot.currentLevel}"
        snapshot.is100PercentComplete -> "100% MASTERED"
        snapshot.currentLevel > 0 -> "LV.${snapshot.currentLevel} • VISIT"
        else -> anchor.moduleLabel
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "Visit ${master.masterName}'s chamber on Terra Venture"
            }
            .testTag("station_master_pin_${master.id}"),
    ) {
        // Circular Master Station Icon (50.dp accessible target)
        Box(contentAlignment = Alignment.Center) {
            Surface(
                color = ObsidianVoid.copy(alpha = 0.90f),
                border = BorderStroke(
                    width = if (snapshot.isCommitted || snapshot.is100PercentComplete) 2.5.dp else 2.dp,
                    color = ringColor,
                ),
                shape = CircleShape,
                shadowElevation = 6.dp,
                modifier = Modifier.size(50.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ringColor.copy(alpha = 0.30f),
                                    ObsidianVoid.copy(alpha = 0.92f),
                                ),
                            ),
                        ),
                ) {
                    Icon(
                        imageVector = masterPlaceholderIcon(master),
                        contentDescription = null,
                        tint = ringColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            if (snapshot.isCommitted || snapshot.is100PercentComplete) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (snapshot.isCommitted) ArcadeNeonEmerald else ArcadeNeonGold),
                )
            }
        }

        Spacer(Modifier.height(3.dp))

        // Crisp Nameplate Pill
        Surface(
            color = ObsidianVoid.copy(alpha = 0.90f),
            border = BorderStroke(1.dp, ringColor.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(6.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = master.masterName.uppercase(),
                    fontFamily = PixelifySansFamily,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = statusLabel,
                    fontSize = 6.8.sp,
                    fontWeight = FontWeight.Bold,
                    color = ringColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * 2. Master Reward Shop: Level-gated rewards with NO separate currency required.
 * Players can browse every Master's rewards; claimed rewards remain permanently owned.
 */
@Composable
private fun MasterRewardShopSection(
    selectedMaster: MasterId,
    activeCommittedMasterId: String,
    snapshot: MasterProgressSnapshot,
    claimedIds: List<String>,
    onSelectBrowseMaster: (String) -> Unit,
    onClaimReward: (String) -> Unit,
    onOpenMasteredWeaponsArmory: () -> Unit = {},
) {
    val rewards = remember(selectedMaster) {
        TerraVentureCatalog.rewardsByMaster[selectedMaster].orEmpty()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Horizontal Master Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TerraVentureCatalog.masters.forEach { m ->
                val isSelected = m.id == selectedMaster.id
                val isActive = m.id == activeCommittedMasterId
                Surface(
                    onClick = { onSelectBrowseMaster(m.id) },
                    color = if (isSelected) m.accentColor.copy(alpha = 0.24f) else SteelSurface,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) ArcadeNeonGold else if (isActive) ArcadeNeonEmerald else BorderSteel,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .testTag("reward_filter_${m.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = masterPlaceholderIcon(m),
                            contentDescription = null,
                            tint = if (isSelected) ArcadeNeonGold else m.accentColor,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = m.masterName.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) TextPrimary else TextSecondary,
                        )
                    }
                }
            }
        }

        Surface(
            color = SteelSurface.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, BorderSteel),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "NO CURRENCY REQUIRED (${selectedMaster.masterName.uppercase()} • LV.${snapshot.currentLevel}/${TerraVentureCatalog.MAX_MASTER_LEVEL}): Rewards unlock automatically by Master Level and stay permanently owned.",
                    fontSize = 8.8.sp,
                    color = ArcadeNeonCyan,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onOpenMasteredWeaponsArmory,
                    color = MorphinGold.copy(alpha = 0.20f),
                    border = BorderStroke(1.dp, MorphinGold),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.testTag("tv_open_mastered_weapons_button"),
                ) {
                    Text(
                        text = "VIEW MASTERED WEAPONS",
                        fontFamily = PixelifySansFamily,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = MorphinGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("tv_reward_shop_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(rewards, key = { it.id }) { rew ->
                val isClaimed = claimedIds.contains(rew.id)
                val isUnlocked = if (rew.isLegacy) {
                    snapshot.is100PercentComplete
                } else {
                    snapshot.is100PercentComplete || snapshot.currentLevel >= rew.requiredLevel
                }
                val canClaim = isUnlocked && !isClaimed

                Surface(
                    color = if (isClaimed) ArcadeNeonEmerald.copy(alpha = 0.12f) else SteelSurface,
                    border = BorderStroke(1.dp, if (canClaim) ArcadeNeonGold else BorderSteel),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rew_item_${rew.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val rangerDef = if (rew.isExclusiveRanger) GameCatalog.getRanger(rew.targetId) else null
                        val zordDef = if (rew.isExclusiveZord) GameCatalog.getZord(rew.targetId) else null
                        val masteredWeaponDef = if (rew.isMasteredWeapon) {
                            com.example.model.MasteredWeaponCatalog.weaponById(rew.masteredWeaponId.ifBlank { rew.targetId })
                        } else {
                            null
                        }
                        val showWeaponArt = (rew.category == MasterRewardCategory.WEAPON &&
                            selectedMaster.pairingStatus == PairingStatus.CONFIRMED &&
                            GameCatalog.getRanger(selectedMaster.proposedRangerId) != null) ||
                            masteredWeaponDef != null

                        when {
                            rangerDef != null -> {
                                RangerPortraitThumbnail(
                                    rangerId = rangerDef.id,
                                    rangerName = rangerDef.name,
                                    accentColor = selectedMaster.secondaryAccent,
                                    size = 50.dp,
                                    locked = !isUnlocked && !isClaimed,
                                    fallbackDef = rangerDef,
                                )
                            }
                            zordDef != null -> {
                                Surface(
                                    color = ObsidianVoid,
                                    border = BorderStroke(1.dp, selectedMaster.secondaryAccent.copy(alpha = 0.65f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.size(50.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        ZordArtPreview(
                                            zordId = zordDef.id,
                                            zordName = zordDef.name,
                                            primaryColor = zordDef.color,
                                            accentColor = zordDef.accentColor,
                                            formId = if (zordDef.id == "zord_max_solarzord") "warrior" else "",
                                            modifier = Modifier.size(46.dp),
                                        )
                                    }
                                }
                            }
                            showWeaponArt -> {
                                Hd2dSignatureWeaponSprite(
                                    rangerId = masteredWeaponDef?.rangerId ?: selectedMaster.proposedRangerId,
                                    size = 46.dp,
                                    showArcadeFrame = true,
                                    accentOverride = masteredWeaponDef?.primaryColor ?: selectedMaster.secondaryAccent,
                                    animateGlow = canClaim,
                                )
                            }
                            rew.isMasterVfx -> {
                                Surface(
                                    color = ObsidianVoid,
                                    border = BorderStroke(1.2.dp, selectedMaster.accentColor),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.size(46.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Stars,
                                            contentDescription = rew.title,
                                            tint = selectedMaster.accentColor,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = rew.title,
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUnlocked) TextPrimary else TextSecondary,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                ArcadePixelBadge(
                                    text = when {
                                        rew.isLegacy -> "100% CAPSTONE"
                                        rew.isMasteredWeapon -> "MASTERED • LV.${rew.requiredLevel}"
                                        rew.isMasterVfx -> "COSMETIC VFX • LV.${rew.requiredLevel}"
                                        else -> "LV.${rew.requiredLevel}"
                                    },
                                    accent = when {
                                        rew.isLegacy -> MorphinGold
                                        rew.isMasteredWeapon -> ArcadeNeonGold
                                        rew.isMasterVfx -> ArcadeNeonCyan
                                        else -> selectedMaster.accentColor
                                    },
                                    fontSize = 7.5.sp,
                                )
                            }
                            Text(text = rew.description, fontSize = 9.sp, color = TextSecondary)
                            if (rew.hasResourceBundle) {
                                val summary = buildList {
                                    if (rew.rewardCoins > 0L) add("+${rew.rewardCoins} Coins")
                                    if (rew.rewardCrystals > 0L) add("+${rew.rewardCrystals} Morphin Crystals")
                                    if (rew.rewardColorCrystalAmount > 0L) add("+${rew.rewardColorCrystalAmount} Grid Crystals")
                                    if (rew.rewardGridCreds > 0L) add("+${rew.rewardGridCreds} Grid Creds")
                                    if (rew.rewardUpgradeCores > 0L) add("+${rew.rewardUpgradeCores} Cores")
                                    if (rew.rewardZordAlloys > 0L) add("+${rew.rewardZordAlloys} Alloys")
                                    if (rew.rewardSupplyKeys > 0L) add("+${rew.rewardSupplyKeys} Keys")
                                }.joinToString(" • ")
                                if (summary.isNotBlank()) {
                                    Text(
                                        text = summary,
                                        fontSize = 8.2.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ArcadeNeonGold,
                                    )
                                }
                            }
                        }

                        if (isClaimed) {
                            ArcadePixelBadge(text = "CLAIMED", accent = ArcadeNeonEmerald, fontSize = 8.sp)
                        } else {
                            Button(
                                onClick = { onClaimReward(rew.id) },
                                enabled = canClaim,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArcadeNeonGold,
                                    contentColor = ObsidianVoid,
                                    disabledContainerColor = CommandDeck,
                                    disabledContentColor = MetallicSilver,
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_claim_rew_${rew.id}"),
                            ) {
                                Text(
                                    text = if (canClaim) "CLAIM" else "LOCKED",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 3. Master Legacy Section: Permanent achievements & masteries.
 * Tapping any Master opens their chamber directly.
 */
@Composable
private fun MasterLegacySection(
    profile: PlayerProfile,
    onVisitMaster: (String) -> Unit,
) {
    val completedCount = TerraVentureCatalog.masters.count { TerraVentureCatalog.isMasterCompleted(it, profile) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.5.dp, MorphinGold),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "MASTER LEGACY HALL",
                    fontFamily = PixelifySansFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MorphinGold,
                )
                Text(
                    text = "Completed Masters: $completedCount/6. Reaching 100% completion with a Master enshrines permanent legacy accolades and unlocks commitment to your next Master.",
                    fontSize = 9.5.sp,
                    color = TextPrimary,
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(TerraVentureCatalog.masters, key = { it.id }) { m ->
                val done = TerraVentureCatalog.isMasterCompleted(m, profile)
                val isActive = m.matchesId(profile.activeMasterId)
                Surface(
                    onClick = { onVisitMaster(m.id) },
                    color = if (done) m.accentColor.copy(alpha = 0.16f) else SteelSurface,
                    border = BorderStroke(1.dp, if (done) m.accentColor else if (isActive) ArcadeNeonEmerald else BorderSteel),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = masterPlaceholderIcon(m),
                                contentDescription = null,
                                tint = m.accentColor,
                                modifier = Modifier.size(20.dp),
                            )
                            Column {
                                Text(
                                    text = m.masterName,
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "Capstone: Master of ${m.environmentTheme}",
                                    fontSize = 9.sp,
                                    color = if (done) m.accentColor else TextSecondary,
                                )
                            }
                        }
                        ArcadePixelBadge(
                            text = when {
                                done -> "MASTERED"
                                isActive -> "ACTIVE"
                                else -> "VISIT"
                            },
                            accent = when {
                                done -> ArcadeNeonGold
                                isActive -> ArcadeNeonEmerald
                                else -> ArcadeNeonCyan
                            },
                            fontSize = 8.sp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 4. Master Archive Section: Lore, philosophies & pairing blueprints across all 6 Masters.
 */
@Composable
private fun MasterArchiveSection(
    activeCommittedMasterId: String,
    onVisitMaster: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.dp, BorderSteel),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "TERRA VENTURE ARCHIVE LOG",
                    fontFamily = PixelifySansFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArcadeNeonCyan,
                )
                Text(
                    text = "Historical mentorship records, combat doctrines, and Ranger/Zord pairing lineage across all 6 Council Masters.",
                    fontSize = 9.5.sp,
                    color = TextSecondary,
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(TerraVentureCatalog.masters, key = { it.id }) { master ->
                val isActive = master.id == activeCommittedMasterId
                Surface(
                    onClick = { onVisitMaster(master.id) },
                    color = SteelSurface,
                    border = BorderStroke(1.dp, if (isActive) ArcadeNeonEmerald else master.accentColor.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                                    imageVector = masterPlaceholderIcon(master),
                                    contentDescription = null,
                                    tint = master.accentColor,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${master.masterName} Dossier",
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = master.accentColor,
                                )
                            }
                            ArcadePixelBadge(
                                text = if (isActive) "ACTIVE • ENTER" else "VISIT ROOM",
                                accent = if (isActive) ArcadeNeonEmerald else ArcadeNeonCyan,
                                fontSize = 7.5.sp,
                            )
                        }
                        Text(text = "Chamber: ${master.roomTitle} (${master.seasonName})", fontSize = 9.sp, color = TextPrimary)
                        Text(text = "Doctrine: ${master.philosophyDescription}", fontSize = 9.sp, color = TextSecondary)
                        Text(
                            text = "Status: ${if (master.pairingStatus == PairingStatus.CONFIRMED) "CONFIRMED EXCLUSIVE PAIRING" else "PROPOSED MENTORSHIP BLUEPRINT"}",
                            fontSize = 8.8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (master.pairingStatus == PairingStatus.CONFIRMED) ArcadeNeonEmerald else MorphinGold,
                        )
                        Text(
                            text = "Ranger: ${master.pairingRangerTitle} • Zord: ${master.pairingZordTitle}",
                            fontSize = 8.5.sp,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }
    }
}

/**
 * 5. Terra Venture Visual Effects (VFX) Blade:
 * Dedicated scrollable collection & preview armory where players browse all Visual Effects,
 * preview HD pixel-art energy effects in real time, inspect unlock requirements & compatible Rangers,
 * and equip/change/remove VFX per Ranger or globally.
 */
@Composable
private fun TerraVentureVisualEffectsSection(
    data: GameDashboardData,
    onEquipRangerVfx: (String?, String) -> Unit,
) {
    val profile = data.profile
    val stats = remember(profile, data.rangers, data.zords) {
        com.example.model.ProfileCatalog.computeStats(profile, data.rangers, data.zords)
    }
    val allVfx = remember { com.example.model.ProfileCatalog.abilityVfxCatalog }
    val unlockedRangerDefs = remember(data.rangers) {
        val unlockedIds = data.rangers.filter { it.unlocked }.map { it.rangerId }.toSet()
        GameCatalog.rangers.filter { it.id in unlockedIds }.ifEmpty { listOf(GameCatalog.rangers.first()) }
    }

    var selectedRangerId by remember(profile.favoriteRangerId, unlockedRangerDefs) {
        val defaultId = profile.favoriteRangerId.takeIf { fav -> unlockedRangerDefs.any { it.id == fav } }
            ?: profile.squadIds.firstOrNull { sq -> unlockedRangerDefs.any { it.id == sq } }
            ?: unlockedRangerDefs.first().id
        mutableStateOf<String?>(defaultId)
    }
    var filterMode by remember { mutableStateOf("ALL") }

    val activeEffectiveVfxId = remember(profile.equippedRangerVfx, profile.equippedAbilityVfxId, selectedRangerId) {
        val rId = selectedRangerId
        if (rId != null) {
            com.example.model.ProfileCatalog.effectiveVfxForRanger(profile, rId)
        } else {
            profile.equippedAbilityVfxId.ifBlank { com.example.model.ProfileCatalog.DEFAULT_ABILITY_VFX_ID }
        }
    }

    var previewVfxId by remember(activeEffectiveVfxId) {
        mutableStateOf(activeEffectiveVfxId)
    }
    val previewVfx = remember(previewVfxId, allVfx) {
        allVfx.find { it.id == previewVfxId } ?: allVfx.first()
    }
    val previewRanger = remember(selectedRangerId, unlockedRangerDefs) {
        unlockedRangerDefs.find { it.id == selectedRangerId } ?: unlockedRangerDefs.first()
    }

    val unlockedCount = remember(allVfx, profile, stats) {
        allVfx.count { com.example.model.ProfileCatalog.isAbilityVfxUnlocked(it, profile, stats) }
    }

    val filteredVfx = remember(allVfx, filterMode, profile, stats, selectedRangerId) {
        allVfx.filter { vfx ->
            val unlocked = com.example.model.ProfileCatalog.isAbilityVfxUnlocked(vfx, profile, stats)
            when (filterMode) {
                "UNLOCKED" -> unlocked
                "LOCKED" -> !unlocked
                "COMPATIBLE" -> selectedRangerId == null || vfx.isCompatibleWithRanger(selectedRangerId!!)
                else -> true
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "vfx_preview_pulse")
    val animPhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "vfx_phase",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("terra_venture_vfx_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 1. Compact VFX Bay Header & Explanation Card
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.dp, ArcadeNeonCyan.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("vfx_preview_stage_card"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "VISUAL EFFECTS (VFX) BAY",
                        fontFamily = PixelifySansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ArcadeNeonCyan,
                    )
                    Text(
                        text = "Customize signature combat aura sparks & particle animations per Ranger or globally.",
                        fontSize = 8.5.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ArcadePixelBadge(
                    text = "$unlockedCount/${allVfx.size} UNLOCKED",
                    accent = ArcadeNeonGold,
                    fontSize = 8.sp,
                )
            }
        }

        // Target Ranger Selector Strip (Global + Unlocked Rangers)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val isGlobalSelected = selectedRangerId == null
            Surface(
                onClick = { selectedRangerId = null },
                color = if (isGlobalSelected) ArcadeNeonCyan.copy(alpha = 0.22f) else CommandDeck,
                border = BorderStroke(1.dp, if (isGlobalSelected) ArcadeNeonCyan else BorderSteel),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .testTag("vfx_target_ranger_global"),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "ALL RANGERS (GLOBAL)",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isGlobalSelected) ArcadeNeonCyan else TextSecondary,
                    )
                }
            }

            unlockedRangerDefs.forEach { ranger ->
                val isSelected = selectedRangerId == ranger.id
                val hasCustomVfx = !profile.equippedRangerVfx[ranger.id].isNullOrBlank()
                Surface(
                    onClick = { selectedRangerId = ranger.id },
                    color = if (isSelected) ranger.color.copy(alpha = 0.24f) else CommandDeck,
                    border = BorderStroke(
                        width = if (isSelected) 1.4.dp else 1.dp,
                        color = when {
                            isSelected -> ArcadeNeonGold
                            hasCustomVfx -> ArcadeNeonEmerald
                            else -> BorderSteel
                        },
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .heightIn(min = 36.dp)
                        .testTag("vfx_target_ranger_${ranger.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = ranger.name,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) TextPrimary else TextSecondary,
                            maxLines = 1,
                        )
                        if (hasCustomVfx) {
                            Icon(
                                imageVector = Icons.Filled.Stars,
                                contentDescription = "Custom VFX Equipped",
                                tint = ArcadeNeonEmerald,
                                modifier = Modifier.size(11.dp),
                            )
                        }
                    }
                }
            }
        }

        // Filter Strip + Unequip/Reset Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("ALL", "UNLOCKED", "LOCKED", "COMPATIBLE").forEach { mode ->
                    val active = filterMode == mode
                    Surface(
                        onClick = { filterMode = mode },
                        color = if (active) ArcadeNeonGold.copy(alpha = 0.22f) else CommandDeck,
                        border = BorderStroke(1.dp, if (active) ArcadeNeonGold else BorderSteel),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("vfx_filter_${mode.lowercase()}"),
                    ) {
                        Text(
                            text = mode,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (active) ArcadeNeonGold else TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (activeEffectiveVfxId != com.example.model.ProfileCatalog.DEFAULT_ABILITY_VFX_ID) {
                Surface(
                    onClick = {
                        onEquipRangerVfx(
                            selectedRangerId,
                            com.example.model.ProfileCatalog.DEFAULT_ABILITY_VFX_ID,
                        )
                    },
                    color = Color(0xFF3B1219),
                    border = BorderStroke(1.dp, Color(0xFFF43F5E)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.testTag("vfx_reset_default_button"),
                ) {
                    Text(
                        text = "REMOVE / RESET VFX",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFDA4AF),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        // 2. Scrollable Collection of All Visual Effects
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("vfx_collection_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            items(filteredVfx, key = { it.id }) { vfx ->
                val isUnlocked = com.example.model.ProfileCatalog.isAbilityVfxUnlocked(vfx, profile, stats)
                val isCompatible = selectedRangerId == null || vfx.isCompatibleWithRanger(selectedRangerId!!)
                val isEquipped = activeEffectiveVfxId == vfx.id
                val isPreviewing = previewVfx.id == vfx.id

                val compatibleLabel = remember(vfx.compatibleRangerIds) {
                    if (vfx.isUniversalRangerVfx) {
                        "Universal • All 49 Rangers"
                    } else {
                        val names = vfx.compatibleRangerIds.take(4).mapNotNull { GameCatalog.getRanger(it)?.name }
                        val extra = (vfx.compatibleRangerIds.size - names.size).coerceAtLeast(0)
                        if (extra > 0) "${names.joinToString(", ")} +$extra more" else names.joinToString(", ")
                    }
                }

                Surface(
                    onClick = { previewVfxId = vfx.id },
                    color = if (isPreviewing) Color(0xFF142038) else SteelSurface,
                    border = BorderStroke(
                        width = if (isEquipped || isPreviewing) 1.5.dp else 1.dp,
                        color = when {
                            isEquipped -> ArcadeNeonEmerald
                            isPreviewing -> vfx.accentColor
                            isUnlocked -> vfx.accentColor.copy(alpha = 0.65f)
                            else -> BorderSteel
                        },
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vfx_card_${vfx.id}"),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                // Color dual-swatch orb
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(vfx.secondaryColor, vfx.accentColor, ObsidianVoid),
                                            ),
                                        ),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = vfx.name,
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isUnlocked) vfx.accentColor else TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = vfx.subtitle,
                                        fontSize = 9.sp,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            ArcadePixelBadge(
                                text = when {
                                    isEquipped -> "EQUIPPED"
                                    isUnlocked -> "UNLOCKED"
                                    else -> "LOCKED"
                                },
                                accent = when {
                                    isEquipped -> ArcadeNeonEmerald
                                    isUnlocked -> ArcadeNeonCyan
                                    else -> MetallicSilver
                                },
                                fontSize = 7.5.sp,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "Source (${vfx.unlockSourceCategory}): ${vfx.unlockHint}",
                                    fontSize = 8.5.sp,
                                    color = if (isUnlocked) ArcadeNeonEmerald else MorphinGold,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Rangers: $compatibleLabel",
                                    fontSize = 8.2.sp,
                                    color = if (isCompatible) TextSecondary else Color(0xFFF43F5E),
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    previewVfxId = vfx.id
                                    if (isEquipped && vfx.id != com.example.model.ProfileCatalog.DEFAULT_ABILITY_VFX_ID) {
                                        onEquipRangerVfx(
                                            selectedRangerId,
                                            com.example.model.ProfileCatalog.DEFAULT_ABILITY_VFX_ID,
                                        )
                                    } else {
                                        onEquipRangerVfx(selectedRangerId, vfx.id)
                                    }
                                },
                                enabled = isUnlocked && isCompatible && !(isEquipped && vfx.id == com.example.model.ProfileCatalog.DEFAULT_ABILITY_VFX_ID),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isEquipped) Color(0xFF334155) else vfx.accentColor,
                                    contentColor = if (isEquipped) TextPrimary else ObsidianVoid,
                                    disabledContainerColor = ObsidianVoid,
                                    disabledContentColor = MetallicSilver,
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .heightIn(min = 36.dp)
                                    .testTag("vfx_equip_btn_${vfx.id}"),
                            ) {
                                Text(
                                    text = when {
                                        !isUnlocked -> "LOCKED"
                                        !isCompatible -> "INCOMPATIBLE"
                                        isEquipped && vfx.id == com.example.model.ProfileCatalog.DEFAULT_ABILITY_VFX_ID -> "ACTIVE DEFAULT"
                                        isEquipped -> "UNEQUIP"
                                        else -> "EQUIP VFX"
                                    },
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 9.sp,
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

/**
 * 6. Terra Venture Mastered Weapons Section:
 * Dedicated inspection armory for all 18 Morphin Master [Mastered] prefix weapons.
 * Strictly displays only weapons belonging to the Mastered weapon category (Levels 25, 55, 85
 * across the 6 Council Masters) with zero purchasing functionality.
 */
@Composable
private fun TerraVentureMasteredWeaponsSection(
    data: GameDashboardData,
    selectedMasterFilterId: String,
    onSelectMasterFilter: (String) -> Unit,
) {
    val profile = data.profile
    val allMasteredMetas = remember {
        com.example.model.PrefixWeaponPolicyRegistry.terraVentureMasteredMetas()
    }
    var showAllMasters by remember { mutableStateOf(true) }

    val activeFilterMaster = remember(selectedMasterFilterId) {
        TerraVentureCatalog.getMaster(selectedMasterFilterId)
    }
    val displayedMetas = remember(allMasteredMetas, showAllMasters, activeFilterMaster) {
        if (showAllMasters) {
            allMasteredMetas
        } else {
            allMasteredMetas.filter { it.masterId == activeFilterMaster }
        }
    }
    val ownedCount = remember(allMasteredMetas, profile.unlockedMachineWeaponIds, profile.claimedMasterRewardIds) {
        allMasteredMetas.count { meta ->
            meta.weapon.id in profile.unlockedMachineWeaponIds || meta.rewardId in profile.claimedMasterRewardIds
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("terra_venture_mastered_weapons_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Header Card
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.2.dp, MorphinGold.copy(alpha = 0.85f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tv_mastered_weapons_header"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "MORPHIN MASTER MASTERED WEAPONS ARMORY",
                        fontFamily = PixelifySansFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                    Text(
                        text = "Inspect all 18 Mastered prefix weapons unlocked exclusively via Morphin Master Sanctuary Level Milestones (Lv.25 • Lv.55 • Lv.85). Mastered weapons cannot be purchased.",
                        fontSize = 8.6.sp,
                        color = TextSecondary,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                ArcadePixelBadge(
                    text = "$ownedCount/${allMasteredMetas.size} MASTERED",
                    accent = ArcadeNeonGold,
                    fontSize = 8.sp,
                )
            }
        }

        // Filter Pills (ALL 6 MASTERS + Individual Morphin Masters)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                onClick = { showAllMasters = true },
                color = if (showAllMasters) MorphinGold.copy(alpha = 0.24f) else SteelSurface,
                border = BorderStroke(
                    width = if (showAllMasters) 1.5.dp else 1.dp,
                    color = if (showAllMasters) ArcadeNeonGold else BorderSteel,
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .heightIn(min = 38.dp)
                    .testTag("mastered_weapon_filter_all"),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "ALL MASTERS (${allMasteredMetas.size})",
                        fontFamily = PixelifySansFamily,
                        fontSize = 8.8.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (showAllMasters) MorphinGold else TextSecondary,
                    )
                }
            }

            TerraVentureCatalog.masters.forEach { m ->
                val isSelected = !showAllMasters && m.id == activeFilterMaster.id
                val isActive = m.id == profile.activeMasterId
                Surface(
                    onClick = {
                        showAllMasters = false
                        onSelectMasterFilter(m.id)
                    },
                    color = if (isSelected) m.accentColor.copy(alpha = 0.24f) else SteelSurface,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) ArcadeNeonGold else if (isActive) ArcadeNeonEmerald else BorderSteel,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .testTag("mastered_weapon_filter_${m.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = masterPlaceholderIcon(m),
                            contentDescription = null,
                            tint = if (isSelected) ArcadeNeonGold else m.accentColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = m.masterName.uppercase(),
                            fontFamily = PixelifySansFamily,
                            fontSize = 8.8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) TextPrimary else TextSecondary,
                        )
                    }
                }
            }
        }

        // Scrollable Mastered Weapons List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("tv_mastered_weapons_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp),
        ) {
            items(displayedMetas, key = { it.weapon.id }) { meta ->
                val weapon = meta.weapon
                val master = meta.masterId
                val masterSnapshot = remember(profile, master) {
                    TerraVentureCatalog.computeSnapshot(master, profile)
                }
                val rangerDef = remember(weapon.rangerId) { GameCatalog.getRanger(weapon.rangerId) }
                val isOwned = weapon.id in profile.unlockedMachineWeaponIds || meta.rewardId in profile.claimedMasterRewardIds
                val isMilestoneReached = masterSnapshot.is100PercentComplete || masterSnapshot.currentLevel >= meta.requiredMasterLevel
                val ownedRanger = data.rangers.find { it.rangerId == weapon.rangerId && it.unlocked }
                val isEquipped = profile.equippedMachineWeapons[weapon.rangerId] == weapon.id ||
                    ownedRanger?.equippedAlternateWeaponId == weapon.id

                Surface(
                    color = SteelSurface,
                    border = BorderStroke(
                        width = if (isEquipped || isOwned) 1.5.dp else 1.dp,
                        color = when {
                            isEquipped -> ArcadeNeonEmerald
                            isOwned -> MorphinGold
                            isMilestoneReached -> ArcadeNeonCyan
                            else -> master.accentColor.copy(alpha = 0.6f)
                        },
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tv_mastered_weapon_card_${weapon.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Hd2dSignatureWeaponSprite(
                                rangerId = weapon.rangerId,
                                size = 50.dp,
                                showArcadeFrame = true,
                                accentOverride = weapon.primaryColor,
                                alternateWeaponId = weapon.id,
                                animateGlow = isOwned || isEquipped,
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "MASTERED PREFIX • ${master.masterName.uppercase()} TIER ${meta.tierIndex} (LV.${meta.requiredMasterLevel})",
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = master.accentColor,
                                )
                                Text(
                                    text = weapon.name,
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "Ranger: ${rangerDef?.name ?: weapon.rangerId} • Base: ${weapon.baseWeaponName}",
                                    fontSize = 9.sp,
                                    color = TextSecondary,
                                )
                            }

                            ArcadePixelBadge(
                                text = when {
                                    isEquipped -> "EQUIPPED"
                                    isOwned -> "MASTERED"
                                    isMilestoneReached -> "CLAIM IN REWARDS"
                                    else -> "LV.${meta.requiredMasterLevel} MILESTONE"
                                },
                                accent = when {
                                    isEquipped -> ArcadeNeonEmerald
                                    isOwned -> ArcadeNeonGold
                                    isMilestoneReached -> ArcadeNeonCyan
                                    else -> MetallicSilver
                                },
                                fontSize = 7.5.sp,
                            )
                        }

                        // Stats Strip
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, ArcadeNeonCyan.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "STATS: ATK +${weapon.baseAtkBonus} • HP +${weapon.baseHpBonus} • DEF +${weapon.baseDefBonus} • SPD +${weapon.baseSpdBonus} • CRIT +${weapon.critRateBonusPercent}% • START EP +${weapon.startEpBonus}",
                                fontSize = 8.8.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeNeonCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            )
                        }

                        // Lore & Sanctuary Attunement Summary
                        Text(
                            text = weapon.attachmentSummary,
                            fontSize = 9.2.sp,
                            color = TextPrimary,
                        )

                        // Dual Sanctuary Passives
                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, BorderSteel),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                weapon.passiveOptions.forEach { passive ->
                                    Text(
                                        text = "P${passive.optionSlot} • ${passive.name} (${passive.themeTag}): ${passive.baseDescription}",
                                        fontSize = 8.6.sp,
                                        color = TextSecondary,
                                    )
                                }
                            }
                        }

                        // Replacement Weapon Ability & Ultimate
                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = "SKILL: ${weapon.replacementWeaponAbility.name} — ${weapon.replacementWeaponAbility.description}",
                                    fontSize = 8.6.sp,
                                    color = ArcadeNeonCyan,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "ULTIMATE: ${weapon.replacementUltimate.name} — ${weapon.replacementUltimate.description}",
                                    fontSize = 8.6.sp,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }

                        // Acquisition Requirement Footer (No purchasing)
                        Text(
                            text = "ACQUISITION: ${master.masterName} Sanctuary Level ${meta.requiredMasterLevel} Milestone (Current Level: ${masterSnapshot.currentLevel}/${TerraVentureCatalog.MAX_MASTER_LEVEL} • No Currency or Purchase Required)",
                            fontSize = 8.4.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isOwned || isMilestoneReached) ArcadeNeonEmerald else MorphinGold,
                        )
                    }
                }
            }
        }
    }
}

