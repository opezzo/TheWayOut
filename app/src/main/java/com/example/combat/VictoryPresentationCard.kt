package com.example.combat

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameCatalog
import com.example.ui.hd2d.ApprovedRangerBitmapStore
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.Hd2dSignatureWeaponRegistry
import com.example.ui.hd2d.Hd2dVictoryPoseVariant
import com.example.ui.hd2d.drawHd2dRangerBattleSprite
import com.example.ui.theme.ArcadeCabinetDark
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePixelShapeMedium
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal data class VictorySlotTransform(
    val normalizedX: Float,
    val normalizedY: Float,
    val depthScale: Float,
    val poseVariant: Hd2dVictoryPoseVariant,
    val zOrder: Float,
)

/**
 * Pure geometry solver for dynamic team-specific Ranger victory formations.
 * Produces compact rectangular widescreen coordinates so all 1–6 participating Rangers
 * appear coordinated, readable, and visually distinct on portrait mobile screens.
 */
internal object VictoryFormationGeometry {

    fun computeSlots(
        rangerIds: List<String>,
        pattern: VictoryFormationPattern,
    ): List<VictorySlotTransform> {
        val count = rangerIds.size.coerceAtLeast(1)
        return rangerIds.mapIndexed { idx, rangerId ->
            val weaponStyle = Hd2dSignatureWeaponRegistry.styleForRanger(rangerId)
            val basePose = Hd2dSignatureWeaponRegistry.defaultVictoryPoseFor(weaponStyle, idx)
            when (count) {
                1 -> VictorySlotTransform(
                    normalizedX = 0.50f,
                    normalizedY = 0.62f,
                    depthScale = 1.04f,
                    poseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
                    zOrder = 1f,
                )
                2 -> {
                    val x = if (idx == 0) 0.36f else 0.64f
                    val y = if (idx == 0) 0.60f else 0.65f
                    val pose = if (idx == 0) Hd2dVictoryPoseVariant.LEADER_SALUTE else basePose
                    VictorySlotTransform(
                        normalizedX = x,
                        normalizedY = y,
                        depthScale = if (idx == 0) 0.96f else 0.92f,
                        poseVariant = pose,
                        zOrder = y,
                    )
                }
                else -> computeMultiRangerSlot(
                    idx = idx,
                    count = count,
                    pattern = pattern,
                    defaultPose = basePose,
                )
            }
        }
    }

    private fun computeMultiRangerSlot(
        idx: Int,
        count: Int,
        pattern: VictoryFormationPattern,
        defaultPose: Hd2dVictoryPoseVariant,
    ): VictorySlotTransform {
        // Re-order visual X positions so slot 0 (leader) takes center apex, alternating left/right flanks
        val symmetricRank = when (idx) {
            0 -> 0
            else -> {
                val pair = (idx + 1) / 2
                if (idx % 2 == 1) -pair else pair
            }
        }
        val maxSideSteps = ((count) / 2f).coerceAtLeast(1f)
        val normSide = (symmetricRank / maxSideSteps).coerceIn(-1f, 1f)
        val spread = when {
            count <= 3 -> 0.27f
            count == 4 -> 0.34f
            count == 5 -> 0.38f
            else -> 0.41f
        }
        val baseX = (0.50f + normSide * spread).coerceIn(0.11f, 0.89f)
        val distFromCenter = abs(normSide)

        val (xOffset, yPos, scaleMod, pose) = when (pattern) {
            VictoryFormationPattern.MMPR_DIAMOND -> QuadPos(
                0f,
                0.56f + distFromCenter * 0.14f,
                1.0f - distFromCenter * 0.10f,
                if (idx == 0) Hd2dVictoryPoseVariant.LEADER_SALUTE
                else if (idx % 2 == 1) Hd2dVictoryPoseVariant.GUARD_STANCE
                else Hd2dVictoryPoseVariant.MARTIAL_CREST,
            )
            VictoryFormationPattern.DINO_CHEVRON -> QuadPos(
                0f,
                0.67f - distFromCenter * 0.12f,
                0.98f - distFromCenter * 0.08f,
                if (idx == 0) Hd2dVictoryPoseVariant.LEADER_SALUTE else defaultPose,
            )
            VictoryFormationPattern.SPD_TACTICAL -> QuadPos(
                0f,
                if (idx % 2 == 0) 0.59f else 0.67f,
                0.96f - distFromCenter * 0.06f,
                if (idx == 0) Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH else defaultPose,
            )
            VictoryFormationPattern.NINJA_CYCLONE -> QuadPos(
                if (idx % 2 == 1) -0.015f else 0.015f,
                0.57f + ((idx % 3) * 0.055f),
                0.98f - distFromCenter * 0.09f,
                if (idx == 0) Hd2dVictoryPoseVariant.DUAL_STRIKE else Hd2dVictoryPoseVariant.MARTIAL_CREST,
            )
            VictoryFormationPattern.MYSTIC_ARC -> QuadPos(
                0f,
                0.56f + (distFromCenter * distFromCenter) * 0.14f,
                0.98f - distFromCenter * 0.09f,
                if (idx == 0) Hd2dVictoryPoseVariant.POLEARM_PLANT else defaultPose,
            )
            VictoryFormationPattern.IN_SPACE_WING -> QuadPos(
                0f,
                0.55f + distFromCenter * 0.15f,
                0.98f - distFromCenter * 0.10f,
                if (idx == 0) Hd2dVictoryPoseVariant.LEADER_SALUTE else Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            )
            VictoryFormationPattern.ALIEN_WAVE,
            VictoryFormationPattern.NINJOR_AQUITAR_ALLIANCE,
            -> QuadPos(
                0f,
                0.62f + sin(normSide * 2.2f) * 0.065f,
                0.97f - distFromCenter * 0.08f,
                if (idx == 0) Hd2dVictoryPoseVariant.MARTIAL_CREST else defaultPose,
            )
            VictoryFormationPattern.TURBO_GRID -> QuadPos(
                0f,
                if (idx == 0) 0.58f else if (idx <= 2) 0.65f else 0.60f,
                0.98f - distFromCenter * 0.08f,
                if (idx == 0) Hd2dVictoryPoseVariant.LEADER_SALUTE else defaultPose,
            )
            else -> QuadPos(
                0f,
                0.57f + distFromCenter * 0.12f,
                0.98f - distFromCenter * 0.09f,
                defaultPose,
            )
        }

        val crowdScale = when {
            count <= 3 -> 0.86f
            count == 4 -> 0.78f
            count == 5 -> 0.72f
            else -> 0.66f
        }

        return VictorySlotTransform(
            normalizedX = (baseX + xOffset).coerceIn(0.10f, 0.90f),
            normalizedY = yPos.coerceIn(0.52f, 0.74f),
            depthScale = crowdScale * scaleMod,
            poseVariant = pose,
            zOrder = yPos,
        )
    }

    private data class QuadPos(
        val dx: Float,
        val y: Float,
        val scaleMod: Float,
        val pose: Hd2dVictoryPoseVariant,
    )
}

/**
 * Compact rectangular HD 2D pixel-art Victory Showcase displaying ONLY the Rangers
 * who actually participated in the cleared battle, posed in coordinated team-specific
 * formations wielding their authentic signature weapons.
 */
@Composable
fun VictoryPresentationCard(
    spec: VictoryPresentationSpec,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember(context) { ApprovedRangerBitmapStore.init(context) }
    val rangerIds = remember(spec.participatingRangerIds) {
        spec.participatingRangerIds.distinct().ifEmpty { listOf("mmpr_red") }
    }
    val rangerDefs = remember(rangerIds) {
        rangerIds.map { id -> id to GameCatalog.getRanger(id) }
    }
    val slotTransforms = remember(rangerIds, spec.formationPattern) {
        VictoryFormationGeometry.computeSlots(rangerIds, spec.formationPattern)
    }

    val entranceProgress = remember(spec) { Animatable(0f) }
    LaunchedEffect(spec) {
        entranceProgress.snapTo(0f)
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = (spec.difficultyTier.showcaseDurationMs.coerceIn(1100L, 2200L) * 0.45f).toInt(),
                easing = FastOutSlowInEasing,
            ),
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "victory_arcade_loop")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "victory_pulse",
    )
    val idleWave by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "victory_idle",
    )

    val frameAccent = when (spec.difficultyTier) {
        VictoryDifficultyTier.SPECIAL_TEAM -> ArcadeNeonGold
        VictoryDifficultyTier.BOSS -> RangerCrimson
        VictoryDifficultyTier.ELITE -> ArcadeNeonCyan
        VictoryDifficultyTier.NORMAL -> MorphinGold
    }
    // Sleek compact rectangular widescreen banner height for portrait mobile screens
    val stageHeight = when (spec.difficultyTier) {
        VictoryDifficultyTier.SPECIAL_TEAM,
        VictoryDifficultyTier.BOSS,
        -> 142.dp
        else -> 130.dp
    }

    Surface(
        color = ArcadeCabinetDark,
        border = BorderStroke(2.dp, frameAccent),
        shape = ArcadePixelShapeMedium,
        modifier = modifier
            .fillMaxWidth()
            .testTag("victory_presentation_card")
            .semantics {
                contentDescription = "Victory formation ${spec.formationLabel} with ${spec.participatingNames.joinToString(", ")}"
            },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Compact arcade marquee header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = frameAccent.copy(alpha = 0.20f),
                    border = BorderStroke(1.dp, frameAccent),
                    shape = ArcadePixelShapeSmall,
                ) {
                    Text(
                        text = spec.difficultyTier.label,
                        fontFamily = PixelifySansFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = frameAccent,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = spec.specialTeamTitle ?: spec.formationPattern.displayTag,
                    fontFamily = PixelifySansFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (spec.specialTeamTitle != null) ArcadeNeonGold else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 6.dp),
                )
            }

            // Rectangular 1990s Arcade HD-2D Formation Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val progress = entranceProgress.value
                    val pulse = 0.5f + 0.5f * sin(pulsePhase)

                    // Deep arcade backdrop gradient
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                ObsidianVoid,
                                frameAccent.copy(alpha = 0.14f + 0.06f * pulse),
                                Color(0xFF0A1224),
                            ),
                        ),
                    )

                    // Crisp geometric starburst beams behind center leader
                    val burstCenter = Offset(w * 0.5f, h * 0.52f)
                    val rayCount = if (spec.difficultyTier == VictoryDifficultyTier.SPECIAL_TEAM || spec.isBossVictory) 12 else 8
                    for (r in 0 until rayCount) {
                        val angle = (r * (360f / rayCount) + pulsePhase * 12f) * (Math.PI / 180.0)
                        val endX = burstCenter.x + cos(angle).toFloat() * w * 0.58f
                        val endY = burstCenter.y + sin(angle).toFloat() * h * 0.85f
                        drawLine(
                            color = frameAccent.copy(alpha = (0.12f + 0.08f * pulse) * progress),
                            start = burstCenter,
                            end = Offset(endX, endY),
                            strokeWidth = if (r % 2 == 0) 3.5f else 1.8f,
                        )
                    }

                    // Retro Morphin Grid horizon floor
                    val horizonY = h * 0.68f
                    drawLine(
                        color = frameAccent.copy(alpha = 0.72f),
                        start = Offset(0f, horizonY),
                        end = Offset(w, horizonY),
                        strokeWidth = 2f,
                    )
                    for (row in 1..3) {
                        val rowY = horizonY + (h - horizonY) * (row / 3.4f)
                        drawLine(
                            color = CyberCyan.copy(alpha = 0.22f),
                            start = Offset(0f, rowY),
                            end = Offset(w, rowY),
                            strokeWidth = 1f,
                        )
                    }
                    for (col in -3..3) {
                        val topX = w * 0.5f + col * (w * 0.12f)
                        val botX = w * 0.5f + col * (w * 0.24f)
                        drawLine(
                            color = frameAccent.copy(alpha = 0.18f),
                            start = Offset(topX, horizonY),
                            end = Offset(botX, h),
                            strokeWidth = 1.2f,
                        )
                    }

                    // Draw participating Rangers sorted back-to-front by zOrder so foreground Rangers never clip awkwardly
                    val drawList = rangerDefs.indices
                        .map { idx -> Triple(idx, rangerDefs[idx], slotTransforms[idx]) }
                        .sortedBy { it.third.zOrder }

                    drawList.forEach { (idx, pair, slot) ->
                        val (rangerId, def) = pair
                        val stagger = ((progress * 1.45f) - idx * 0.09f).coerceIn(0f, 1f)
                        val cx = w * slot.normalizedX
                        val cy = h * slot.normalizedY + (1f - stagger) * (h * 0.20f)
                        val accentColor = def?.color ?: frameAccent

                        // Compact ground energy shadow disc
                        drawOval(
                            color = accentColor.copy(alpha = 0.30f * stagger),
                            topLeft = Offset(cx - 22f * slot.depthScale, cy + 16f * slot.depthScale),
                            size = Size(44f * slot.depthScale, 8f * slot.depthScale),
                        )

                        // Render Ranger in individualized Option B victory animation holding their authentic signature weapon!
                        drawHd2dRangerBattleSprite(
                            center = Offset(cx, cy),
                            rangerId = rangerId,
                            fallbackDef = def,
                            isActing = idx == 0,
                            isHit = false,
                            isAttacking = false,
                            idleWave = (idleWave + idx * 0.23f) % 1f,
                            scale = (slot.depthScale * (0.86f + 0.14f * stagger)),
                            pose = Hd2dRangerAnimPose.VICTORY,
                            suitFormId = spec.equippedSuits[rangerId],
                            victoryPoseVariant = if (rangerDefs.size == 1) null else slot.poseVariant,
                            animCategory = com.example.ui.hd2d.RangerAnimCategory.VICTORY,
                        )
                    }

                    // Crisp celebratory pixel sparks & subtle CRT scanlines
                    drawVictoryPixelSparks(w = w, h = h, phase = pulsePhase, color = frameAccent)
                    var scanY = 0f
                    while (scanY < h) {
                        drawLine(
                            color = Color.Black.copy(alpha = 0.12f),
                            start = Offset(0f, scanY),
                            end = Offset(w, scanY),
                            strokeWidth = 1f,
                        )
                        scanY += 4f
                    }
                }
            }

            // Compact participating squad roster footer
            Text(
                text = spec.participatingNames.joinToString(" • ").uppercase(),
                fontFamily = PixelifySansFamily,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun DrawScope.drawVictoryPixelSparks(
    w: Float,
    h: Float,
    phase: Float,
    color: Color,
) {
    val sparkSeeds = listOf(0.08f, 0.18f, 0.29f, 0.42f, 0.58f, 0.71f, 0.82f, 0.92f)
    sparkSeeds.forEachIndexed { idx, rx ->
        val drift = ((phase * 0.15f + idx * 0.17f) % 1f)
        val x = w * rx
        val y = h * (0.86f - drift * 0.72f)
        val alpha = (1f - drift) * 0.90f
        val sparkColor = if (idx % 2 == 0) Color.White.copy(alpha = alpha) else color.copy(alpha = alpha)
        // Crisp VFX 14 outlined pixel-art cross-star mote
        drawRect(
            color = Color(0xFF05070C).copy(alpha = alpha * 0.65f),
            topLeft = Offset(x - 1f, y - 1f),
            size = Size(5f, 5f),
        )
        drawRect(
            color = sparkColor,
            topLeft = Offset(x, y),
            size = Size(3f, 3f),
        )
        if (idx % 3 == 0) {
            drawRect(color = color.copy(alpha = alpha * 0.75f), topLeft = Offset(x - 3f, y + 1f), size = Size(2f, 1.5f))
            drawRect(color = color.copy(alpha = alpha * 0.75f), topLeft = Offset(x + 4f, y + 1f), size = Size(2f, 1.5f))
            drawRect(color = color.copy(alpha = alpha * 0.75f), topLeft = Offset(x + 1f, y - 3f), size = Size(1.5f, 2f))
            drawRect(color = color.copy(alpha = alpha * 0.75f), topLeft = Offset(x + 1f, y + 4f), size = Size(1.5f, 2f))
        }
    }
}
