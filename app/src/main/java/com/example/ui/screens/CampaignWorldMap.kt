package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CampaignCatalog
import com.example.model.CampaignChapterDef
import com.example.model.CampaignMissionDef
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

enum class MapPathState {
    COMPLETED,
    UNLOCKED_FRONTIER,
    LOCKED,
}

enum class MapNodeState {
    MASTERED_3_STAR,
    CLEARED,
    FRONTIER_READY,
    LOCKED,
}

data class CampaignMapNodeSpec(
    val mission: CampaignMissionDef,
    val chapter: CampaignChapterDef,
    val xFraction: Float,
    val yFraction: Float,
    val earnedStars: Int,
    val nodeState: MapNodeState,
)

data class CampaignMapEdgeSpec(
    val fromMissionId: String,
    val toMissionId: String,
    val fromX: Float,
    val fromY: Float,
    val toX: Float,
    val toY: Float,
    val isChapterTransition: Boolean,
    val pathState: MapPathState,
)

data class CampaignWorldMapGraph(
    val nodes: List<CampaignMapNodeSpec>,
    val edges: List<CampaignMapEdgeSpec>,
    val chapterStartFractions: Map<String, Float>,
    val recommendedFrontierMissionId: String,
)

/**
 * Pure layout & state builder for the panoramic 4-sector Morphin Grid World Map.
 * Maps every chapter's missions along a winding tactical path with normalized coordinates.
 */
fun buildCampaignWorldMapGraph(missionStars: Map<String, Long>): CampaignWorldMapGraph {
    val chapters = CampaignCatalog.chapters
    val chapterWidth = 1f / chapters.size.coerceAtLeast(1)
    // Winding tactical elevation pattern per chapter so paths curve dramatically across the terrain
    val yPatterns = listOf(
        listOf(0.68f, 0.36f, 0.56f), // Ch 1: Angel Grove climb to Spire
        listOf(0.32f, 0.68f, 0.42f), // Ch 2: Lunar Palace ridge
        listOf(0.66f, 0.34f, 0.58f), // Ch 3: Reefside -> Newtech Flagship
        listOf(0.36f, 0.68f, 0.44f), // Ch 4: Shattered Grid Citadel nexus
    )
    val xOffsetsInChapter = listOf(0.18f, 0.50f, 0.82f)

    val nodes = mutableListOf<CampaignMapNodeSpec>()
    val chapterStarts = mutableMapOf<String, Float>()

    chapters.forEachIndexed { chIdx, chapter ->
        val sectorLeft = chIdx * chapterWidth
        chapterStarts[chapter.id] = sectorLeft
        val yPattern = yPatterns[chIdx % yPatterns.size]

        chapter.missions.forEachIndexed { mIdx, mission ->
            val xFrac = sectorLeft + xOffsetsInChapter[mIdx.coerceAtMost(xOffsetsInChapter.lastIndex)] * chapterWidth
            val yFrac = yPattern[mIdx.coerceAtMost(yPattern.lastIndex)]
            val stars = CampaignCatalog.earnedStarsForMission(mission.id, missionStars)
            val unlocked = CampaignCatalog.isMissionUnlocked(chapter, mission, missionStars)
            val state = when {
                !unlocked -> MapNodeState.LOCKED
                stars >= 3 -> MapNodeState.MASTERED_3_STAR
                stars >= 1 -> MapNodeState.CLEARED
                else -> MapNodeState.FRONTIER_READY
            }
            nodes.add(
                CampaignMapNodeSpec(
                    mission = mission,
                    chapter = chapter,
                    xFraction = xFrac,
                    yFraction = yFrac,
                    earnedStars = stars,
                    nodeState = state,
                ),
            )
        }
    }

    val edges = mutableListOf<CampaignMapEdgeSpec>()
    for (i in 0 until nodes.lastIndex) {
        val from = nodes[i]
        val to = nodes[i + 1]
        val isTransition = from.chapter.id != to.chapter.id
        val pathState = when {
            to.nodeState == MapNodeState.LOCKED -> MapPathState.LOCKED
            from.earnedStars >= 1 && to.earnedStars >= 1 -> MapPathState.COMPLETED
            else -> MapPathState.UNLOCKED_FRONTIER
        }
        edges.add(
            CampaignMapEdgeSpec(
                fromMissionId = from.mission.id,
                toMissionId = to.mission.id,
                fromX = from.xFraction,
                fromY = from.yFraction,
                toX = to.xFraction,
                toY = to.yFraction,
                isChapterTransition = isTransition,
                pathState = pathState,
            ),
        )
    }

    val frontierId = nodes.firstOrNull { it.nodeState == MapNodeState.FRONTIER_READY }?.mission?.id
        ?: nodes.lastOrNull { it.nodeState != MapNodeState.LOCKED }?.mission?.id
        ?: nodes.first().mission.id

    return CampaignWorldMapGraph(
        nodes = nodes,
        edges = edges,
        chapterStartFractions = chapterStarts,
        recommendedFrontierMissionId = frontierId,
    )
}

@Composable
fun CampaignWorldMapPanel(
    graph: CampaignWorldMapGraph,
    selectedMissionId: String,
    scrollState: ScrollState,
    onSelectNode: (CampaignMapNodeSpec) -> Unit,
    onJumpToFrontier: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "worldMapPulse")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulsePhase",
    )
    val beaconScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "beaconScale",
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = CommandDeck),
        border = BorderStroke(1.5.dp, MorphinGold.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("campaign_world_map_panel"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // World Map Command Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SteelSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MORPHIN GRID TACTICAL WORLD MAP",
                        style = MaterialTheme.typography.labelLarge,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Pan across all 4 sectors • Tap any mission node to inspect & deploy",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, MorphinGold),
                    shape = RoundedCornerShape(8.dp),
                    onClick = onJumpToFrontier,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .testTag("map_jump_frontier_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MyLocation,
                            contentDescription = "Center on next active mission",
                            tint = MorphinGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "NEXT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                    }
                }
            }

            // Panoramic Horizontally Scrollable Tactical Map Stage
            val mapCanvasWidth = 1120.dp
            val mapCanvasHeight = 310.dp

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(mapCanvasHeight)
                    .background(ObsidianVoid)
                    .horizontalScroll(scrollState)
                    .testTag("campaign_world_map_scroll"),
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .width(mapCanvasWidth)
                        .height(mapCanvasHeight),
                ) {
                    val fullWidthPx = constraints.maxWidth.toFloat()
                    val fullHeightPx = constraints.maxHeight.toFloat()

                    // 1. Sector Terrain, Radar Grid, & Connected Mission Paths Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawWorldMapBackdrop(pulsePhase = pulsePhase)
                        drawSectorTerrains(chapters = CampaignCatalog.chapters)
                        drawConnectedMissionPaths(
                            edges = graph.edges,
                            pulsePhase = pulsePhase,
                        )
                    }

                    // 2. Sector Banner Labels at Top of Each Region
                    val sectorWidthDp = maxWidth / CampaignCatalog.chapters.size
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                    ) {
                        CampaignCatalog.chapters.forEach { chapter ->
                            val earned = graph.nodes
                                .filter { it.chapter.id == chapter.id }
                                .sumOf { it.earnedStars }
                            val unlocked = graph.nodes.any {
                                it.chapter.id == chapter.id && it.nodeState != MapNodeState.LOCKED
                            }
                            Box(
                                modifier = Modifier
                                    .width(sectorWidthDp)
                                    .padding(horizontal = 10.dp),
                            ) {
                                Surface(
                                    color = ObsidianVoid.copy(alpha = 0.85f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (unlocked) chapter.accentColor.copy(alpha = 0.8f) else BorderSteel.copy(alpha = 0.45f),
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = "SECTOR 0${chapter.chapterNumber}: ${chapter.title.uppercase()}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (unlocked) chapter.accentColor else TextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "$earned/${chapter.maxStars}★",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (earned > 0) MorphinGold else TextMuted,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Interactive Mission Nodes Positioned Along Paths
                    val nodeHalfWidthPx = (48.dp.value * androidx.compose.ui.platform.LocalDensity.current.density)
                    val nodeHalfHeightPx = (46.dp.value * androidx.compose.ui.platform.LocalDensity.current.density)

                    graph.nodes.forEach { node ->
                        val centerX = (fullWidthPx * node.xFraction).roundToInt()
                        val centerY = (fullHeightPx * node.yFraction).roundToInt()
                        CampaignWorldMapNode(
                            node = node,
                            isSelected = node.mission.id == selectedMissionId,
                            beaconScale = if (node.nodeState == MapNodeState.FRONTIER_READY) beaconScale else 1f,
                            onClick = { onSelectNode(node) },
                            modifier = Modifier.offset {
                                IntOffset(
                                    x = centerX - nodeHalfWidthPx.roundToInt(),
                                    y = centerY - nodeHalfHeightPx.roundToInt(),
                                )
                            },
                        )
                    }
                }
            }

            // Compact Map Legend Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SteelSurface.copy(alpha = 0.9f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MapLegendDot(color = MorphinGold, label = "CLEARED PATH")
                MapLegendDot(color = DragonEmerald, label = "ACTIVE ROUTE")
                MapLegendDot(color = RangerCrimson, label = "BOSS STAGE")
                MapLegendDot(color = BorderSteel, label = "LOCKED")
            }
        }
    }
}

@Composable
private fun CampaignWorldMapNode(
    node: CampaignMapNodeSpec,
    isSelected: Boolean,
    beaconScale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBoss = node.mission.hasBoss
    val isLocked = node.nodeState == MapNodeState.LOCKED
    val isMastered = node.nodeState == MapNodeState.MASTERED_3_STAR
    val isFrontier = node.nodeState == MapNodeState.FRONTIER_READY

    val nodeBorderColor = when {
        isSelected -> Color.White
        isLocked -> BorderSteel.copy(alpha = 0.6f)
        isMastered -> MorphinGold
        isBoss -> RangerCrimson
        isFrontier -> DragonEmerald
        else -> MorphinGold.copy(alpha = 0.85f)
    }

    val nodeFillColor = when {
        isLocked -> CommandDeck
        isBoss -> RangerCrimson.copy(alpha = 0.28f)
        isMastered -> MorphinGold.copy(alpha = 0.22f)
        isFrontier -> DragonEmerald.copy(alpha = 0.24f)
        else -> SteelElevated
    }

    val circleSize = if (isBoss) 56.dp else 48.dp
    val description = "Stage ${node.mission.missionCode} ${node.mission.title}, " +
        if (isLocked) "locked" else "${node.earnedStars} of 3 stars earned"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier
            .width(96.dp)
            .semantics { contentDescription = description }
            .clickable(onClick = onClick)
            .testTag("map_node_${node.mission.id}"),
    ) {
        // Boss / Active tag above node
        if (isBoss) {
            Surface(
                color = if (isLocked) BorderSteel.copy(alpha = 0.4f) else RangerCrimson,
                shape = RoundedCornerShape(4.dp),
            ) {
                Text(
                    text = if (node.mission.giantBoss != null) "TITAN BOSS" else "BOSS",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isLocked) TextMuted else TextPrimary,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }
        } else if (isFrontier) {
            Surface(
                color = DragonEmerald,
                shape = RoundedCornerShape(4.dp),
            ) {
                Text(
                    text = "NEXT",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ObsidianVoid,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }
        }

        // Core Circular Node Marker with Animated Frontier/Selection Ring
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(circleSize + 10.dp),
        ) {
            if (isFrontier || isSelected) {
                Box(
                    modifier = Modifier
                        .size(circleSize + 8.dp)
                        .graphicsLayer {
                            scaleX = if (isFrontier) beaconScale else 1.06f
                            scaleY = if (isFrontier) beaconScale else 1.06f
                        }
                        .clip(CircleShape)
                        .background(
                            (if (isSelected) MorphinGold else DragonEmerald).copy(alpha = 0.25f),
                        ),
                )
            }

            Surface(
                color = nodeFillColor,
                border = BorderStroke(if (isSelected || isBoss) 2.5.dp else 1.8.dp, nodeBorderColor),
                shape = CircleShape,
                shadowElevation = if (isSelected) 6.dp else 2.dp,
                modifier = Modifier.size(circleSize),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = when {
                            isLocked -> Icons.Filled.Lock
                            isBoss -> Icons.Filled.Warning
                            isMastered -> Icons.Filled.Check
                            else -> Icons.Filled.PlayArrow
                        },
                        contentDescription = null,
                        tint = when {
                            isLocked -> TextMuted
                            isBoss -> MorphinGold
                            isMastered -> MorphinGold
                            isFrontier -> DragonEmerald
                            else -> TextPrimary
                        },
                        modifier = Modifier.size(if (isBoss) 18.dp else 16.dp),
                    )
                    Text(
                        text = node.mission.missionCode,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isLocked) TextMuted else TextPrimary,
                    )
                }
            }
        }

        // Star-Rating Status Pill attached right underneath each node
        Surface(
            color = ObsidianVoid.copy(alpha = 0.92f),
            border = BorderStroke(
                1.dp,
                when {
                    isSelected -> MorphinGold
                    isMastered -> MorphinGold.copy(alpha = 0.85f)
                    node.earnedStars > 0 -> DragonEmerald.copy(alpha = 0.65f)
                    else -> BorderSteel.copy(alpha = 0.55f)
                },
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.testTag("map_node_stars_${node.mission.id}"),
        ) {
            if (isLocked) {
                Text(
                    text = "LOCKED",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            } else {
                Row(
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    (1..3).forEach { idx ->
                        val earned = idx <= node.earnedStars
                        Icon(
                            imageVector = if (earned) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = null,
                            tint = if (earned) MorphinGold else TextMuted,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = MetallicSilver,
        )
    }
}

private fun DrawScope.drawWorldMapBackdrop(pulsePhase: Float) {
    // Deep Command Center tactical globe gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A0D12),
                Color(0xFF10151E),
                Color(0xFF090C11),
            ),
        ),
    )

    // Lat/Long Command Grid Lines
    val gridColor = BorderSteel.copy(alpha = 0.16f)
    val verticalSteps = 24
    for (i in 1 until verticalSteps) {
        val x = size.width * (i.toFloat() / verticalSteps)
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
    }
    val horizontalSteps = 6
    for (j in 1 until horizontalSteps) {
        val y = size.height * (j.toFloat() / horizontalSteps)
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    }

    // Subtle moving radar scanline sweeping horizontally across the Morphin Grid map
    val scanX = size.width * pulsePhase
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                MorphinGold.copy(alpha = 0.08f),
                Color.Transparent,
            ),
            startX = (scanX - 90f).coerceAtLeast(0f),
            endX = (scanX + 90f).coerceAtMost(size.width),
        ),
    )
}

private fun DrawScope.drawSectorTerrains(chapters: List<CampaignChapterDef>) {
    val sectorWidth = size.width / chapters.size.coerceAtLeast(1)

    chapters.forEachIndexed { idx, chapter ->
        val left = idx * sectorWidth
        val right = left + sectorWidth
        val accent = when (idx) {
            0 -> RangerCrimson
            1 -> MorphinGold
            2 -> RangerBlue
            else -> CyberCyan
        }

        // Subtle atmospheric sector glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.13f), Color.Transparent),
                center = Offset(left + sectorWidth * 0.5f, size.height * 0.54f),
                radius = sectorWidth * 0.62f,
            ),
            radius = sectorWidth * 0.62f,
            center = Offset(left + sectorWidth * 0.5f, size.height * 0.54f),
        )

        // Stylized topographical terrain silhouette per sector
        val terrainPath = Path().apply {
            moveTo(left + 8f, size.height * 0.88f)
            when (idx) {
                0 -> {
                    // Angel Grove Hills + Command Center Dome + Dark Spire
                    lineTo(left + sectorWidth * 0.22f, size.height * 0.72f)
                    lineTo(left + sectorWidth * 0.45f, size.height * 0.56f)
                    lineTo(left + sectorWidth * 0.68f, size.height * 0.64f)
                    lineTo(left + sectorWidth * 0.86f, size.height * 0.44f)
                    lineTo(right - 8f, size.height * 0.88f)
                }
                1 -> {
                    // Lunar Palace craters & Zedd's Spire
                    lineTo(left + sectorWidth * 0.18f, size.height * 0.62f)
                    lineTo(left + sectorWidth * 0.38f, size.height * 0.74f)
                    lineTo(left + sectorWidth * 0.60f, size.height * 0.50f)
                    lineTo(left + sectorWidth * 0.82f, size.height * 0.36f)
                    lineTo(right - 8f, size.height * 0.88f)
                }
                2 -> {
                    // Reefside Canyon + Newtech Skyline
                    lineTo(left + sectorWidth * 0.16f, size.height * 0.70f)
                    lineTo(left + sectorWidth * 0.35f, size.height * 0.52f)
                    lineTo(left + sectorWidth * 0.52f, size.height * 0.52f)
                    lineTo(left + sectorWidth * 0.52f, size.height * 0.42f)
                    lineTo(left + sectorWidth * 0.72f, size.height * 0.42f)
                    lineTo(left + sectorWidth * 0.86f, size.height * 0.60f)
                    lineTo(right - 8f, size.height * 0.88f)
                }
                else -> {
                    // Shattered Grid Crystal Citadel
                    lineTo(left + sectorWidth * 0.20f, size.height * 0.55f)
                    lineTo(left + sectorWidth * 0.40f, size.height * 0.72f)
                    lineTo(left + sectorWidth * 0.58f, size.height * 0.40f)
                    lineTo(left + sectorWidth * 0.78f, size.height * 0.32f)
                    lineTo(right - 8f, size.height * 0.88f)
                }
            }
            close()
        }
        drawPath(
            path = terrainPath,
            color = accent.copy(alpha = 0.09f),
        )
        drawPath(
            path = terrainPath,
            color = accent.copy(alpha = 0.24f),
            style = Stroke(width = 1.5f),
        )

        // Sector vertical divider beacon between chapters
        if (idx > 0) {
            drawLine(
                color = MorphinGold.copy(alpha = 0.22f),
                start = Offset(left, 14f),
                end = Offset(left, size.height - 14f),
                strokeWidth = 1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f)),
            )
        }
    }
}

private fun DrawScope.drawConnectedMissionPaths(
    edges: List<CampaignMapEdgeSpec>,
    pulsePhase: Float,
) {
    edges.forEach { edge ->
        val start = Offset(size.width * edge.fromX, size.height * edge.fromY)
        val end = Offset(size.width * edge.toX, size.height * edge.toY)
        val midX = (start.x + end.x) / 2f
        val curveLift = if (edge.isChapterTransition) -38f else if (start.y > end.y) -28f else 28f
        val control = Offset(midX, (start.y + end.y) / 2f + curveLift)

        val bezier = Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(control.x, control.y, end.x, end.y)
        }

        when (edge.pathState) {
            MapPathState.COMPLETED -> {
                // Soft outer golden glow
                drawPath(
                    path = bezier,
                    color = MorphinGold.copy(alpha = 0.25f),
                    style = Stroke(width = if (edge.isChapterTransition) 13f else 10f, cap = StrokeCap.Round),
                )
                // Core Command Yellow completed route
                drawPath(
                    path = bezier,
                    color = MorphinGold,
                    style = Stroke(width = if (edge.isChapterTransition) 5.5f else 4.5f, cap = StrokeCap.Round),
                )
                // Animated energy pulse traveling along the completed path
                val sparkPos = evaluateQuadraticBezier(start, control, end, pulsePhase)
                drawCircle(color = Color.White, radius = 4.5f, center = sparkPos)
                drawCircle(color = MorphinGold.copy(alpha = 0.45f), radius = 10f, center = sparkPos)
            }
            MapPathState.UNLOCKED_FRONTIER -> {
                // Active emerald route leading into next playable mission
                drawPath(
                    path = bezier,
                    color = DragonEmerald.copy(alpha = 0.24f),
                    style = Stroke(width = 10f, cap = StrokeCap.Round),
                )
                drawPath(
                    path = bezier,
                    color = DragonEmerald,
                    style = Stroke(
                        width = 4f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), phase = -pulsePhase * 52f),
                    ),
                )
                val sparkPos = evaluateQuadraticBezier(start, control, end, pulsePhase)
                drawCircle(color = DragonEmerald, radius = 5f, center = sparkPos)
            }
            MapPathState.LOCKED -> {
                // Muted steel dashed path for locked sectors/stages
                drawPath(
                    path = bezier,
                    color = BorderSteel.copy(alpha = 0.55f),
                    style = Stroke(
                        width = if (edge.isChapterTransition) 3.5f else 3f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 12f)),
                    ),
                )
            }
        }
    }
}

private fun evaluateQuadraticBezier(p0: Offset, p1: Offset, p2: Offset, t: Float): Offset {
    val clamped = t.coerceIn(0f, 1f)
    val oneMinusT = 1f - clamped
    val x = oneMinusT * oneMinusT * p0.x + 2f * oneMinusT * clamped * p1.x + clamped * clamped * p2.x
    val y = oneMinusT * oneMinusT * p0.y + 2f * oneMinusT * clamped * p1.y + clamped * clamped * p2.y
    return Offset(x, y)
}
