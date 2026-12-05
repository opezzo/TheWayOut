package com.example.combat

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.VfxPaletteTokens
import com.example.combat.vfx.VfxSpriteSheetStore
import com.example.model.GameCatalog
import com.example.ui.hd2d.ApprovedRangerBitmapStore
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.Hd2dSignatureWeaponRegistry
import com.example.ui.hd2d.Hd2dVictoryPoseVariant
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdSpriteAtlasStore
import com.example.ui.hd2d.drawHd2dRangerBattleSprite
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.TextPrimary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

internal const val VICTORY_BURST_VFX_ID = "vfx_finish_victory_burst"
internal const val ROLL_CALL_SLOT_DURATION_MS = 1150L
internal const val ROLL_CALL_TRANSITION_MS = 380L

enum class VictoryRollCallPhase {
    ROLL_CALL_SPOTLIGHT,
    TEAM_FORMATION,
}

data class VictoryRollCallState(
    val phase: VictoryRollCallPhase,
    val activeSurvivorIndex: Int,
    val slotNormalizedProgress: Float,
    val formationBlendProgress: Float,
)

/**
 * Pure reusable timeline solver for Sequential Surviving-Ranger Roll-Call Victory:
 * - When 2+ Rangers survive, spotlights each surviving Ranger sequentially in center stage
 *   playing their expanded [HdRangerAnimState.VICTORY] animation (skipping defeated Rangers),
 *   then smoothly blends into the coordinated full-team victory formation.
 * - When 1 Ranger survives, highlights that solo hero directly in formation spotlight.
 */
object VictoryRollCallTimeline {
    fun resolve(survivorCount: Int, elapsedMs: Long): VictoryRollCallState {
        val count = survivorCount.coerceAtLeast(1)
        if (count == 1) {
            return VictoryRollCallState(
                phase = VictoryRollCallPhase.TEAM_FORMATION,
                activeSurvivorIndex = 0,
                slotNormalizedProgress = 1f,
                formationBlendProgress = 1f,
            )
        }
        val totalRollCallMs = count * ROLL_CALL_SLOT_DURATION_MS
        if (elapsedMs < totalRollCallMs) {
            val idx = (elapsedMs / ROLL_CALL_SLOT_DURATION_MS).toInt().coerceIn(0, count - 1)
            val localMs = elapsedMs - idx * ROLL_CALL_SLOT_DURATION_MS
            val slotP = (localMs.toFloat() / ROLL_CALL_SLOT_DURATION_MS.toFloat()).coerceIn(0f, 1f)
            return VictoryRollCallState(
                phase = VictoryRollCallPhase.ROLL_CALL_SPOTLIGHT,
                activeSurvivorIndex = idx,
                slotNormalizedProgress = slotP,
                formationBlendProgress = 0f,
            )
        }
        val blend = ((elapsedMs - totalRollCallMs).toFloat() / ROLL_CALL_TRANSITION_MS.toFloat()).coerceIn(0f, 1f)
        return VictoryRollCallState(
            phase = VictoryRollCallPhase.TEAM_FORMATION,
            activeSurvivorIndex = count - 1,
            slotNormalizedProgress = 1f,
            formationBlendProgress = blend,
        )
    }
}

internal data class VictorySlotTransform(
    val normalizedX: Float,
    val normalizedY: Float,
    val depthScale: Float,
    val poseVariant: Hd2dVictoryPoseVariant,
    val zOrder: Float,
)

/**
 * Pure geometry solver for dynamic team-specific Ranger victory formations.
 * Produces wide rectangular widescreen coordinates so all 1–6 participating Rangers
 * stand cleanly along the rectangular arcade floor line with zero vertical or horizontal clipping.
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
                    normalizedY = 0.56f,
                    depthScale = 1.02f,
                    poseVariant = Hd2dVictoryPoseVariant.LEADER_SALUTE,
                    zOrder = 1f,
                )
                2 -> {
                    val x = if (idx == 0) 0.36f else 0.64f
                    val y = if (idx == 0) 0.56f else 0.60f
                    val pose = if (idx == 0) Hd2dVictoryPoseVariant.LEADER_SALUTE else basePose
                    VictorySlotTransform(
                        normalizedX = x,
                        normalizedY = y,
                        depthScale = if (idx == 0) 0.98f else 0.94f,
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
        val symmetricRank = when (idx) {
            0 -> 0
            else -> {
                val pair = (idx + 1) / 2
                if (idx % 2 == 1) -pair else pair
            }
        }
        val maxSideSteps = (count / 2f).coerceAtLeast(1f)
        val normSide = (symmetricRank / maxSideSteps).coerceIn(-1f, 1f)
        val spread = when {
            count <= 3 -> 0.28f
            count == 4 -> 0.35f
            count == 5 -> 0.39f
            else -> 0.41f
        }
        val baseX = (0.50f + normSide * spread).coerceIn(0.11f, 0.89f)
        val distFromCenter = abs(normSide)

        val (xOffset, yPos, scaleMod, pose) = when (pattern) {
            VictoryFormationPattern.MMPR_DIAMOND -> QuadPos(
                0f,
                0.55f + distFromCenter * 0.09f,
                1.0f - distFromCenter * 0.08f,
                if (idx == 0) Hd2dVictoryPoseVariant.LEADER_SALUTE
                else if (idx % 2 == 1) Hd2dVictoryPoseVariant.GUARD_STANCE
                else Hd2dVictoryPoseVariant.MARTIAL_CREST,
            )
            VictoryFormationPattern.DINO_CHEVRON -> QuadPos(
                0f,
                0.63f - distFromCenter * 0.08f,
                0.98f - distFromCenter * 0.07f,
                if (idx == 0) Hd2dVictoryPoseVariant.LEADER_SALUTE else defaultPose,
            )
            VictoryFormationPattern.SPD_TACTICAL -> QuadPos(
                0f,
                if (idx % 2 == 0) 0.56f else 0.62f,
                0.96f - distFromCenter * 0.06f,
                if (idx == 0) Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH else defaultPose,
            )
            VictoryFormationPattern.NINJA_CYCLONE -> QuadPos(
                if (idx % 2 == 1) -0.012f else 0.012f,
                0.55f + ((idx % 3) * 0.038f),
                0.98f - distFromCenter * 0.08f,
                if (idx == 0) Hd2dVictoryPoseVariant.DUAL_STRIKE else Hd2dVictoryPoseVariant.MARTIAL_CREST,
            )
            VictoryFormationPattern.MYSTIC_ARC -> QuadPos(
                0f,
                0.55f + (distFromCenter * distFromCenter) * 0.09f,
                0.98f - distFromCenter * 0.08f,
                if (idx == 0) Hd2dVictoryPoseVariant.POLEARM_PLANT else defaultPose,
            )
            VictoryFormationPattern.IN_SPACE_WING -> QuadPos(
                0f,
                0.54f + distFromCenter * 0.10f,
                0.98f - distFromCenter * 0.08f,
                if (idx == 0) Hd2dVictoryPoseVariant.LEADER_SALUTE else Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH,
            )
            VictoryFormationPattern.ALIEN_WAVE,
            VictoryFormationPattern.NINJOR_AQUITAR_ALLIANCE,
            -> QuadPos(
                0f,
                0.59f + sin(normSide * 2.2f) * 0.045f,
                0.97f - distFromCenter * 0.07f,
                if (idx == 0) Hd2dVictoryPoseVariant.MARTIAL_CREST else defaultPose,
            )
            VictoryFormationPattern.TURBO_GRID -> QuadPos(
                0f,
                if (idx == 0) 0.56f else if (idx <= 2) 0.61f else 0.58f,
                0.98f - distFromCenter * 0.07f,
                if (idx == 0) Hd2dVictoryPoseVariant.LEADER_SALUTE else defaultPose,
            )
            else -> QuadPos(
                0f,
                0.56f + distFromCenter * 0.08f,
                0.98f - distFromCenter * 0.08f,
                defaultPose,
            )
        }

        val crowdScale = when {
            count <= 3 -> 0.94f
            count == 4 -> 0.88f
            count == 5 -> 0.82f
            else -> 0.76f
        }

        return VictorySlotTransform(
            normalizedX = (baseX + xOffset).coerceIn(0.10f, 0.90f),
            normalizedY = yPos.coerceIn(0.52f, 0.66f),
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
 * Resolves a themed Option B 16:9 pixel-art vista for the animated Victory Pose stage,
 * matching mission difficulty and the winning team's formation theme.
 */
@DrawableRes
internal fun victoryBackdropRes(
    pattern: VictoryFormationPattern,
    difficultyTier: VictoryDifficultyTier,
): Int = when (difficultyTier) {
    VictoryDifficultyTier.BOSS -> R.drawable.img_tower_bg_expert_zedd
    VictoryDifficultyTier.SPECIAL_TEAM -> R.drawable.img_tower_bg_advanced
    VictoryDifficultyTier.ELITE, VictoryDifficultyTier.NORMAL -> when (pattern) {
        VictoryFormationPattern.TURBO_GRID -> R.drawable.img_expedition_bg_turbo_speedway
        VictoryFormationPattern.MMPR_DIAMOND -> R.drawable.img_expedition_bg_angel_grove_highway
        VictoryFormationPattern.DINO_CHEVRON -> R.drawable.img_expedition_bg_desert_foundry
        VictoryFormationPattern.NINJA_CYCLONE -> R.drawable.img_expedition_bg_coastal_wind_cliffs
        VictoryFormationPattern.MYSTIC_ARC,
        VictoryFormationPattern.IN_SPACE_WING,
        -> R.drawable.img_expedition_bg_starlight_dunes
        VictoryFormationPattern.ALIEN_WAVE,
        VictoryFormationPattern.NINJOR_AQUITAR_ALLIANCE,
        -> R.drawable.img_expedition_bg_subcraft_vault
        VictoryFormationPattern.SPD_TACTICAL -> R.drawable.img_pixel_arena_cityscape
        VictoryFormationPattern.SOLO_SPOTLIGHT,
        VictoryFormationPattern.DUO_CROSS,
        VictoryFormationPattern.TRIO_V,
        VictoryFormationPattern.FULL_SQUAD_WEDGE,
        -> R.drawable.img_pixel_command_backdrop
    }
}

/**
 * Animated HD Pixel-Art Mission Complete Victory Pose Stage aligned with `TowerBladeAnimatedStage`
 * and the Master Combat VFX Framework:
 * - Rounded 14.dp showcase window with pulsing dual-tone gradient frame and subtle parallax
 *   16:9 Option B pixel-art backdrop matched to team formation & difficulty tier.
 * - Plays each participating Ranger's sequence-paced [HdRangerAnimState.VICTORY] sprite-sheet
 *   animation smoothly from frame 0 through continuous triumphant hold/loop cadence.
 * - Layers Sentai multi-color team plumes behind each Ranger, concentric Morphin shockwaves,
 *   rotating prism God-rays, bundled `vfx_finish_victory_burst` HD sprite-sheet burst
 *   (`FilterQuality.None`), corner HUD brackets, metallic sheen sweep, and `#05070C`-outlined
 *   celebration sparks + overlaid translucent marquee & squad chips.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VictoryPresentationCard(
    spec: VictoryPresentationSpec,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember(context) {
        ApprovedRangerBitmapStore.init(context)
        HdSpriteAtlasStore.init(context)
    }

    val victoryVfxSpec = remember { CombatVfxRegistry.getById(VICTORY_BURST_VFX_ID) }
    val victoryBurstSheet = remember(context, victoryVfxSpec?.spriteSheet?.drawableResName) {
        val resName = victoryVfxSpec?.spriteSheet?.drawableResName ?: "vfx_sheet_victory_burst"
        VfxSpriteSheetStore.resolve(context, resName)
    }

    val rangerIds = remember(spec.participatingRangerIds) {
        spec.participatingRangerIds.distinct().ifEmpty { listOf("mmpr_red") }
    }
    val rangerDefs = remember(rangerIds) {
        rangerIds.map { id -> id to GameCatalog.getRangerOrStoryTemplate(id) }
    }
    val slotTransforms = remember(rangerIds, spec.formationPattern) {
        VictoryFormationGeometry.computeSlots(rangerIds, spec.formationPattern)
    }
    val backdropRes = remember(spec.formationPattern, spec.difficultyTier) {
        victoryBackdropRes(spec.formationPattern, spec.difficultyTier)
    }

    // 1. Crisp entrance stagger, expanding Morphin shockwave, and victory burst VFX timelines
    val entranceProgress = remember(spec) { Animatable(0f) }
    val shockwaveProgress = remember(spec) { Animatable(0f) }
    val victoryBurstProgress = remember(spec) { Animatable(0f) }
    var elapsedMs by remember(spec) { mutableLongStateOf(0L) }

    LaunchedEffect(spec) {
        entranceProgress.snapTo(0f)
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        )
    }
    LaunchedEffect(spec) {
        shockwaveProgress.snapTo(0f)
        shockwaveProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing),
        )
    }
    LaunchedEffect(spec) {
        victoryBurstProgress.snapTo(0f)
        victoryBurstProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = (victoryVfxSpec?.timing?.totalDurationMs ?: 1020L).toInt(),
                easing = LinearEasing,
            ),
        )
    }
    LaunchedEffect(spec) {
        var startMs = -1L
        while (true) {
            withFrameMillis { now ->
                if (startMs < 0L) startMs = now
                elapsedMs = (now - startMs).coerceAtLeast(0L)
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "victory_stage_loop")
    val parallax by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "victory_parallax",
    )
    val fxPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "victory_fx_phase",
    )
    val sheenSweep by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "victory_sheen",
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "victory_pulse",
    )

    val frameAccent = when (spec.difficultyTier) {
        VictoryDifficultyTier.SPECIAL_TEAM -> ArcadeNeonGold
        VictoryDifficultyTier.BOSS -> RangerCrimson
        VictoryDifficultyTier.ELITE -> ArcadeNeonCyan
        VictoryDifficultyTier.NORMAL -> MorphinGold
    }
    val secondaryAccent = when (spec.difficultyTier) {
        VictoryDifficultyTier.BOSS -> MorphinGold
        VictoryDifficultyTier.SPECIAL_TEAM -> CyberCyan
        VictoryDifficultyTier.ELITE -> MorphinGold
        VictoryDifficultyTier.NORMAL -> CyberCyan
    }

    val stageShape = RoundedCornerShape(14.dp)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("victory_presentation_card")
            .semantics {
                contentDescription = "Victory formation ${spec.formationLabel} with ${spec.participatingNames.joinToString(", ")}"
            },
    ) {
        val targetStageHeight = (maxWidth.value / 2.25f).coerceIn(156f, 200f).dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(targetStageHeight)
                .clip(stageShape)
                .background(ObsidianVoid)
                .border(
                    width = 1.8.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            frameAccent.copy(alpha = 0.72f + 0.28f * pulse),
                            secondaryAccent.copy(alpha = 0.62f),
                            frameAccent.copy(alpha = 0.90f),
                        ),
                    ),
                    shape = stageShape,
                ),
        ) {
            // Layer 1: Parallax 16:9 Option B Pixel-Art Backdrop
            Image(
                painter = painterResource(id = backdropRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = 1.11f
                        scaleY = 1.11f
                        translationX = (parallax - 0.5f) * 20f
                        translationY = (0.5f - parallax) * 6f
                    },
            )

            // Layer 2: Cinematic atmospheric contrast scrim
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to ObsidianVoid.copy(alpha = 0.66f),
                            0.25f to ObsidianVoid.copy(alpha = 0.22f),
                            0.68f to ObsidianVoid.copy(alpha = 0.28f),
                            1.0f to ObsidianVoid.copy(alpha = 0.88f),
                        ),
                    ),
            )

            // Layer 3: Animated Sentai Victory VFX, Perspective Grid, Burst Sheet & HD Sprites
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val px = (h / 56f).coerceIn(2.0f, 4.2f)
                val progress = entranceProgress.value
                val shockP = shockwaveProgress.value
                val burstP = victoryBurstProgress.value
                val pulseRad = fxPhase * 6.2831855f
                val burstCenter = Offset(w * 0.50f, h * 0.48f)

                // A. Initial Triumph Flash & Diagonal Prism God-Rays
                val entranceFlash = (1f - progress * 2.1f).coerceIn(0f, 0.34f)
                if (entranceFlash > 0.01f) {
                    drawRect(color = Color.White.copy(alpha = entranceFlash))
                }

                val rayCount = 6
                val rayLen = w * 0.78f
                for (r in 0 until rayCount) {
                    val baseAngle = -1.25f + r * 0.44f + sin(pulseRad * 0.5f + r) * 0.05f
                    val spreadAngle = 0.09f
                    val origin = Offset(w * 0.50f, h * 0.14f)
                    val p1 = Offset(
                        origin.x + cos(baseAngle - spreadAngle) * rayLen,
                        origin.y + sin(baseAngle - spreadAngle + 1.57f) * rayLen,
                    )
                    val p2 = Offset(
                        origin.x + cos(baseAngle + spreadAngle) * rayLen,
                        origin.y + sin(baseAngle + spreadAngle + 1.57f) * rayLen,
                    )
                    val rayPath = Path().apply {
                        moveTo(origin.x, origin.y)
                        lineTo(p1.x, p1.y)
                        lineTo(p2.x, p2.y)
                        close()
                    }
                    val rayCol = if (r % 2 == 0) frameAccent else secondaryAccent
                    drawPath(
                        path = rayPath,
                        brush = Brush.radialGradient(
                            colors = listOf(
                                rayCol.copy(alpha = (0.14f + 0.06f * pulse) * progress),
                                Color.Transparent,
                            ),
                            center = origin,
                            radius = rayLen * 0.68f,
                        ),
                    )
                }

                // B. Localized Radial Spotlight Behind Squad Center
                val bloomR = min(w * 0.46f, h * 0.88f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            frameAccent.copy(alpha = (0.28f + 0.08f * pulse) * progress),
                            MorphinGold.copy(alpha = 0.11f * progress),
                            Color.Transparent,
                        ),
                        center = burstCenter,
                        radius = bloomR,
                    ),
                    radius = bloomR,
                    center = burstCenter,
                )

                // C. Concentric Expanding Morphin Shockwave Rings (entrance burst + gentle harmonic pulse)
                if (shockP < 0.99f) {
                    val ringRadius = (0.12f + shockP * 0.72f) * maxOf(w, h) * 0.56f
                    val ringAlpha = (1f - shockP).coerceIn(0f, 1f) * 0.85f
                    drawCircle(
                        color = VfxPaletteTokens.InkOutline.copy(alpha = ringAlpha * 0.72f),
                        radius = ringRadius,
                        center = burstCenter,
                        style = Stroke(width = px * 2.2f),
                    )
                    drawCircle(
                        color = frameAccent.copy(alpha = ringAlpha),
                        radius = ringRadius,
                        center = burstCenter,
                        style = Stroke(width = px * 1.15f),
                    )
                    if (shockP > 0.16f) {
                        val innerP = ((shockP - 0.16f) / 0.84f).coerceIn(0f, 1f)
                        drawCircle(
                            color = secondaryAccent.copy(alpha = (1f - innerP) * 0.70f),
                            radius = innerP * maxOf(w, h) * 0.44f,
                            center = burstCenter,
                            style = Stroke(width = px * 0.9f),
                        )
                    }
                }

                // D. Perspective Morphin Grid Floor Line
                val horizonY = floor((h * 0.69f) / px) * px
                drawRect(
                    color = VfxPaletteTokens.InkOutline.copy(alpha = 0.88f),
                    topLeft = Offset(0f, horizonY - px * 0.45f),
                    size = Size(w, px * 1.9f),
                )
                drawRect(
                    color = frameAccent.copy(alpha = 0.82f * pulse),
                    topLeft = Offset(0f, horizonY),
                    size = Size(w, px * 0.90f),
                )
                for (row in 1..2) {
                    val rowY = floor((horizonY + (h - horizonY) * (row / 2.7f)) / px) * px
                    drawRect(
                        color = CyberCyan.copy(alpha = 0.24f),
                        topLeft = Offset(0f, rowY),
                        size = Size(w, px * 0.5f),
                    )
                }
                for (col in -5..5) {
                    val topX = w * 0.5f + col * (w * 0.085f)
                    val botX = w * 0.5f + col * (w * 0.18f)
                    drawLine(
                        color = frameAccent.copy(alpha = 0.20f),
                        start = Offset(topX, horizonY + px),
                        end = Offset(botX, h),
                        strokeWidth = px * 0.45f,
                    )
                }

                val rollCallState = VictoryRollCallTimeline.resolve(rangerDefs.size, elapsedMs)
                val isRollCallSpotlight = rollCallState.phase == VictoryRollCallPhase.ROLL_CALL_SPOTLIGHT

                // E. Multi-Color Sentai Energy Burst Plumes Behind Each Ranger Slot
                val squadCount = rangerDefs.size.coerceAtLeast(1)
                val heightFitScale = (h / 138f).coerceIn(0.70f, 2.5f)
                val widthFitScale = (w / (squadCount.coerceAtLeast(2) * 86f)).coerceIn(0.64f, 2.5f)
                val responsiveBaseScale = min(heightFitScale, widthFitScale)

                val drawList = rangerDefs.indices
                    .map { idx -> Triple(idx, rangerDefs[idx], slotTransforms[idx]) }
                    .sortedBy { it.third.zOrder }

                if (isRollCallSpotlight) {
                    val activeIdx = rollCallState.activeSurvivorIndex.coerceIn(0, rangerDefs.lastIndex)
                    val activePair = rangerDefs[activeIdx]
                    val rangerColor = activePair.second?.color ?: frameAccent
                    val slotIn = (rollCallState.slotNormalizedProgress * 3.4f).coerceIn(0f, 1f)
                    val cx = w * 0.50f
                    val plumeBaseY = horizonY + px * 0.5f
                    val plumeW = (44f + 12f * sin(pulseRad)) * heightFitScale
                    val plumeH = h * (0.58f + 0.05f * pulse) * slotIn
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                rangerColor.copy(alpha = 0.28f * slotIn),
                                rangerColor.copy(alpha = 0.52f * slotIn * pulse),
                            ),
                            startY = plumeBaseY - plumeH,
                            endY = plumeBaseY,
                        ),
                        topLeft = Offset(cx - plumeW * 0.5f, plumeBaseY - plumeH),
                        size = Size(plumeW, plumeH),
                    )
                } else {
                    val formBlend = rollCallState.formationBlendProgress.coerceAtLeast(0.25f)
                    drawList.forEach { (idx, pair, slot) ->
                        val def = pair.second
                        val rangerColor = def?.color ?: frameAccent
                        val stagger = ((progress * 1.45f) - idx * 0.08f).coerceIn(0f, 1f) * formBlend
                        val cx = w * slot.normalizedX
                        val plumeBaseY = horizonY + px * 0.5f
                        val plumeW = (24f + 10f * sin(pulseRad + idx)) * responsiveBaseScale * slot.depthScale
                        val plumeH = h * (0.44f + 0.05f * pulse) * stagger
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    rangerColor.copy(alpha = 0.22f * stagger),
                                    rangerColor.copy(alpha = 0.42f * stagger * pulse),
                                ),
                                startY = plumeBaseY - plumeH,
                                endY = plumeBaseY,
                            ),
                            topLeft = Offset(cx - plumeW * 0.5f, plumeBaseY - plumeH),
                            size = Size(plumeW, plumeH),
                        )
                    }
                }

                // F. Bundled `vfx_sheet_victory_burst` HD Pixel-Art Sprite Sheet (resolved via VICTORY_BURST_VFX_ID)
                val burstRef = victoryVfxSpec?.spriteSheet
                if (victoryBurstSheet != null && burstRef != null && burstP < 0.98f) {
                    val cols = burstRef.columns.coerceAtLeast(1)
                    val rows = burstRef.rows.coerceAtLeast(1)
                    val frameIdx = (burstP * burstRef.frameCount)
                        .toInt()
                        .coerceIn(0, (burstRef.frameCount - 1).coerceAtLeast(0))
                    val col = frameIdx % cols
                    val row = (frameIdx / cols).coerceAtMost(rows - 1)
                    val srcW = (victoryBurstSheet.width / cols).coerceAtLeast(1)
                    val srcH = (victoryBurstSheet.height / rows).coerceAtLeast(1)

                    val aspect = burstRef.frameWidthPx.toFloat() / burstRef.frameHeightPx.coerceAtLeast(1).toFloat()
                    val dstH = (h * 0.94f).roundToInt().coerceAtLeast(48)
                    val dstW = (dstH * aspect).roundToInt().coerceAtMost((w * 0.82f).roundToInt()).coerceAtLeast(48)
                    val dstLeft = (burstCenter.x - dstW * burstRef.originNormalized.x).roundToInt()
                    val dstTop = (burstCenter.y - dstH * burstRef.originNormalized.y).roundToInt()
                    val burstFade = if (burstP > 0.78f) ((1f - burstP) / 0.22f).coerceIn(0f, 1f) else 0.92f

                    drawImage(
                        image = victoryBurstSheet,
                        srcOffset = IntOffset(col * srcW, row * srcH),
                        srcSize = IntSize(srcW, srcH),
                        dstOffset = IntOffset(dstLeft, dstTop),
                        dstSize = IntSize(dstW, dstH),
                        alpha = burstFade,
                        filterQuality = FilterQuality.None,
                    )
                }

                // G. Ground Shadow Halos + Sequential Roll-Call Spotlight -> Coordinated Team Formation
                if (isRollCallSpotlight) {
                    val activeIdx = rollCallState.activeSurvivorIndex.coerceIn(0, rangerDefs.lastIndex)
                    val (rangerId, def) = rangerDefs[activeIdx]
                    val slotIn = (rollCallState.slotNormalizedProgress * 4.0f).coerceIn(0f, 1f)
                    val cx = w * 0.50f
                    val cy = h * 0.56f + (1f - slotIn) * (h * 0.10f)
                    val accentColor = def?.color ?: frameAccent
                    val unitScale = heightFitScale * 1.12f * (0.94f + 0.06f * slotIn)
                    val suitFormId = spec.equippedSuits[rangerId]
                    val altWeaponId = spec.equippedAlternateWeapons[rangerId]?.ifBlank { null }
                    val hdPkg = HdSpriteAnimationRegistry.resolveRangerPackage(
                        rangerId = rangerId,
                        suitFormId = suitFormId,
                        equippedAlternateWeaponId = altWeaponId,
                    )
                    val hdVictorySeq = hdPkg?.sequenceFor(HdRangerAnimState.VICTORY)

                    val shadowW = 56f * unitScale
                    val shadowH = 10f * unitScale
                    drawOval(
                        color = Color.Black.copy(alpha = 0.60f * slotIn),
                        topLeft = Offset(cx - shadowW * 0.5f, cy + 31f * unitScale),
                        size = Size(shadowW, shadowH),
                    )
                    drawOval(
                        color = accentColor.copy(alpha = (0.36f + 0.12f * pulse) * slotIn),
                        topLeft = Offset(cx - shadowW * 0.44f, cy + 32f * unitScale),
                        size = Size(shadowW * 0.88f, shadowH * 0.74f),
                    )

                    val localSlotMs = elapsedMs - activeIdx * ROLL_CALL_SLOT_DURATION_MS
                    val spritePhase = if (hdVictorySeq != null) {
                        HdSpriteAnimationRegistry.resolveLoopPhaseForSequence(
                            sequence = hdVictorySeq,
                            elapsedMs = localSlotMs.coerceAtLeast(0L),
                            staggerFraction = 0f,
                        )
                    } else {
                        rollCallState.slotNormalizedProgress.coerceIn(0f, 1f)
                    }

                    drawHd2dRangerBattleSprite(
                        center = Offset(cx, cy),
                        rangerId = rangerId,
                        fallbackDef = def,
                        isActing = true,
                        isHit = false,
                        isAttacking = false,
                        idleWave = spritePhase,
                        scale = unitScale,
                        pose = Hd2dRangerAnimPose.VICTORY,
                        suitFormId = suitFormId,
                        equippedAlternateWeaponId = altWeaponId,
                        victoryPoseVariant = null,
                        animCategory = RangerAnimCategory.VICTORY,
                        hdRangerAnimState = HdRangerAnimState.VICTORY,
                    )
                } else {
                    val formBlend = rollCallState.formationBlendProgress.coerceIn(0f, 1f)
                    drawList.forEach { (idx, pair, slot) ->
                        val (rangerId, def) = pair
                        val stagger = ((progress * 1.45f) - idx * 0.08f).coerceIn(0f, 1f) * formBlend
                        val cx = w * (0.50f + (slot.normalizedX - 0.50f) * formBlend)
                        val cy = h * slot.normalizedY + (1f - stagger) * (h * 0.10f)
                        val accentColor = def?.color ?: frameAccent
                        val unitScale = responsiveBaseScale * slot.depthScale * (0.92f + 0.08f * stagger)
                        val suitFormId = spec.equippedSuits[rangerId]
                        val altWeaponId = spec.equippedAlternateWeapons[rangerId]?.ifBlank { null }
                        val hdPkg = HdSpriteAnimationRegistry.resolveRangerPackage(
                            rangerId = rangerId,
                            suitFormId = suitFormId,
                            equippedAlternateWeaponId = altWeaponId,
                        )
                        val hdVictorySeq = hdPkg?.sequenceFor(HdRangerAnimState.VICTORY)

                        val shadowW = 48f * unitScale
                        val shadowH = 9f * unitScale
                        drawOval(
                            color = Color.Black.copy(alpha = 0.56f * stagger),
                            topLeft = Offset(cx - shadowW * 0.5f, cy + 31f * unitScale),
                            size = Size(shadowW, shadowH),
                        )
                        drawOval(
                            color = accentColor.copy(alpha = (0.30f + 0.10f * pulse) * stagger),
                            topLeft = Offset(cx - shadowW * 0.44f, cy + 32f * unitScale),
                            size = Size(shadowW * 0.88f, shadowH * 0.74f),
                        )

                        val spritePhase = if (hdVictorySeq != null) {
                            HdSpriteAnimationRegistry.resolveLoopPhaseForSequence(
                                sequence = hdVictorySeq,
                                elapsedMs = elapsedMs,
                                staggerFraction = idx * 0.08f,
                            )
                        } else {
                            val animP = (elapsedMs / 950f).coerceIn(0f, 1f)
                            if (animP < 0.99f) {
                                animP
                            } else {
                                (0.68f + 0.32f * (0.5f + 0.5f * sin(pulseRad + idx * 0.8f)))
                            }
                        }

                        drawHd2dRangerBattleSprite(
                            center = Offset(cx, cy),
                            rangerId = rangerId,
                            fallbackDef = def,
                            isActing = idx == 0,
                            isHit = false,
                            isAttacking = false,
                            idleWave = spritePhase,
                            scale = unitScale,
                            pose = Hd2dRangerAnimPose.VICTORY,
                            suitFormId = suitFormId,
                            equippedAlternateWeaponId = altWeaponId,
                            victoryPoseVariant = if (rangerDefs.size == 1) null else slot.poseVariant,
                            animCategory = RangerAnimCategory.VICTORY,
                            hdRangerAnimState = HdRangerAnimState.VICTORY,
                        )
                    }
                }

                // H. Diagonal Metallic Sheen Sweep
                val sheenX = w * sheenSweep
                val sheenWidth = w * 0.20f
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.08f), Color.Transparent),
                        start = Offset(sheenX - sheenWidth, 0f),
                        end = Offset(sheenX + sheenWidth, h),
                    ),
                )

                // I. Crisp `#05070C`-Outlined Pixel Celebration Sparks + Corner HUD Telemetry Brackets
                drawVictoryPixelSparks(w = w, h = h, px = px, phase = pulseRad, color = frameAccent)
                drawCornerHudBrackets(w = w, h = h, px = px, accent = frameAccent, alpha = 0.70f * pulse)

                var scanY = 0f
                while (scanY < h) {
                    drawLine(
                        color = Color.Black.copy(alpha = 0.07f),
                        start = Offset(0f, scanY),
                        end = Offset(w, scanY),
                        strokeWidth = 1f,
                    )
                    scanY += 4f
                }
            }

            // Layer 4: Top Overlaid Translucent Arcade Marquee Pills
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.82f),
                    border = BorderStroke(1.2.dp, frameAccent.copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(9.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(frameAccent.copy(alpha = pulse)),
                        )
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = frameAccent,
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = spec.difficultyTier.label,
                            fontFamily = PixelifySansFamily,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = frameAccent,
                            maxLines = 1,
                        )
                    }
                }

                val currentRollCall = VictoryRollCallTimeline.resolve(rangerDefs.size, elapsedMs)
                val topBadgeText = if (currentRollCall.phase == VictoryRollCallPhase.ROLL_CALL_SPOTLIGHT) {
                    val idx = currentRollCall.activeSurvivorIndex.coerceIn(0, rangerDefs.lastIndex)
                    val activeName = spec.participatingNames.getOrNull(idx)
                        ?: rangerDefs[idx].second?.name
                        ?: "RANGER"
                    "ROLL CALL ${idx + 1}/${rangerDefs.size} • ${activeName.uppercase()}"
                } else {
                    spec.specialTeamTitle ?: spec.formationPattern.displayTag
                }
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.82f),
                    border = BorderStroke(1.dp, secondaryAccent.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(9.dp),
                ) {
                    Text(
                        text = topBadgeText,
                        fontFamily = PixelifySansFamily,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (currentRollCall.phase == VictoryRollCallPhase.ROLL_CALL_SPOTLIGHT || spec.specialTeamTitle != null) {
                            ArcadeNeonGold
                        } else {
                            TextPrimary
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }

            // Layer 5: Bottom Overlaid Color-Pipped Ranger Squad Chips
            FlowRow(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                rangerDefs.forEachIndexed { idx, (_, def) ->
                    val fallbackName = spec.participatingNames.getOrNull(idx) ?: def?.name ?: "Ranger"
                    val chipColor = def?.color ?: frameAccent
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.80f),
                        border = BorderStroke(1.dp, chipColor.copy(alpha = 0.72f)),
                        shape = RoundedCornerShape(7.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(chipColor),
                            )
                            Text(
                                text = fallbackName.uppercase(),
                                fontFamily = PixelifySansFamily,
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Bold,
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

private fun DrawScope.drawCornerHudBrackets(
    w: Float,
    h: Float,
    px: Float,
    accent: Color,
    alpha: Float,
) {
    val inset = px * 2.2f
    val len = px * 4.5f
    val stroke = (px * 0.75f).coerceAtLeast(1.5f)
    val col = accent.copy(alpha = alpha)

    // Top-left & Top-right
    drawLine(col, Offset(inset, inset), Offset(inset + len, inset), strokeWidth = stroke)
    drawLine(col, Offset(inset, inset), Offset(inset, inset + len), strokeWidth = stroke)
    drawLine(col, Offset(w - inset, inset), Offset(w - inset - len, inset), strokeWidth = stroke)
    drawLine(col, Offset(w - inset, inset), Offset(w - inset, inset + len), strokeWidth = stroke)
    // Bottom-left & Bottom-right
    drawLine(col, Offset(inset, h - inset), Offset(inset + len, h - inset), strokeWidth = stroke)
    drawLine(col, Offset(inset, h - inset), Offset(inset, h - inset - len), strokeWidth = stroke)
    drawLine(col, Offset(w - inset, h - inset), Offset(w - inset - len, h - inset), strokeWidth = stroke)
    drawLine(col, Offset(w - inset, h - inset), Offset(w - inset, h - inset - len), strokeWidth = stroke)
}

private fun DrawScope.drawVictoryPixelSparks(
    w: Float,
    h: Float,
    px: Float,
    phase: Float,
    color: Color,
) {
    val sparkSeeds = listOf(0.06f, 0.14f, 0.24f, 0.36f, 0.48f, 0.61f, 0.73f, 0.85f, 0.94f)
    sparkSeeds.forEachIndexed { idx, rx ->
        val drift = ((phase * 0.14f + idx * 0.17f) % 1f)
        val x = floor((w * rx) / px) * px
        val y = floor((h * (0.86f - drift * 0.74f)) / px) * px
        val alpha = (1f - drift) * 0.90f
        val sparkColor = when (idx % 3) {
            0 -> Color.White.copy(alpha = alpha)
            1 -> MorphinGold.copy(alpha = alpha)
            else -> color.copy(alpha = alpha)
        }

        drawRect(
            color = VfxPaletteTokens.InkOutline.copy(alpha = alpha * 0.78f),
            topLeft = Offset(x - px * 0.45f, y - px * 0.45f),
            size = Size(px * 1.9f, px * 1.9f),
        )
        drawRect(
            color = sparkColor,
            topLeft = Offset(x, y),
            size = Size(px, px),
        )
        if (idx % 2 == 0) {
            drawRect(color = sparkColor.copy(alpha = alpha * 0.78f), topLeft = Offset(x - px, y), size = Size(px * 0.8f, px * 0.8f))
            drawRect(color = sparkColor.copy(alpha = alpha * 0.78f), topLeft = Offset(x + px * 1.2f, y), size = Size(px * 0.8f, px * 0.8f))
            drawRect(color = sparkColor.copy(alpha = alpha * 0.78f), topLeft = Offset(x, y - px), size = Size(px * 0.8f, px * 0.8f))
            drawRect(color = sparkColor.copy(alpha = alpha * 0.78f), topLeft = Offset(x, y + px * 1.2f), size = Size(px * 0.8f, px * 0.8f))
        }
    }
}
