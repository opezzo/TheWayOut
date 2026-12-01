package com.example.ui.screens

import com.example.model.CampaignCatalog
import com.example.model.CampaignChapterDef
import com.example.model.CampaignMissionDef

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
    val yPatterns = listOf(
        listOf(0.68f, 0.36f, 0.56f),
        listOf(0.32f, 0.68f, 0.42f),
        listOf(0.66f, 0.34f, 0.58f),
        listOf(0.36f, 0.68f, 0.44f),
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
