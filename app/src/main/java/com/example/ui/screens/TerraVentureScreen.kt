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
 * - REWARD SHOP (level-gated, no separate currency), LEGACY, and ARCHIVE remain accessible at top level.
 */
@Composable
fun TerraVentureScreen(
    data: GameDashboardData,
    onCommitMaster: (String) -> Unit,
    onCompleteChallenge: (String, String) -> Unit,
    onSelectFocusNode: (String, String) -> Unit,
    onClaimReward: (String, String) -> Unit,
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
                        )
                    }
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
            Text(
                text = "NO CURRENCY REQUIRED (${selectedMaster.masterName.uppercase()} • LV.${snapshot.currentLevel}/${TerraVentureCatalog.MAX_MASTER_LEVEL}): Rewards unlock automatically by Master Level and stay permanently owned.",
                fontSize = 8.8.sp,
                color = ArcadeNeonCyan,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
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
                        val showWeaponArt = rew.category == MasterRewardCategory.WEAPON &&
                            selectedMaster.pairingStatus == PairingStatus.CONFIRMED &&
                            GameCatalog.getRanger(selectedMaster.proposedRangerId) != null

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
                                    rangerId = selectedMaster.proposedRangerId,
                                    size = 46.dp,
                                    showArcadeFrame = true,
                                    accentOverride = selectedMaster.secondaryAccent,
                                    animateGlow = canClaim,
                                )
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
                                    text = if (rew.isLegacy) "100% CAPSTONE" else "LV.${rew.requiredLevel}",
                                    accent = if (rew.isLegacy) MorphinGold else selectedMaster.accentColor,
                                    fontSize = 7.5.sp,
                                )
                            }
                            Text(text = rew.description, fontSize = 9.sp, color = TextSecondary)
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
