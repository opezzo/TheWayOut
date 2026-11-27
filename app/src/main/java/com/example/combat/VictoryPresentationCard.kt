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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.hd2d.drawHd2dRangerBattleSprite
import com.example.ui.theme.ArcadeCabinetDark
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt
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
        // Slot 0 (leader) takes center apex, alternating left/right flanks across the wide rectangle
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
 * Wide Rectangular HD Pixel-Art Mission Complete Victory Pose Banner aligned with the
 * Master Combat VFX Framework and the HD Sprite-Sheet Animation Framework:
 * - True sleek widescreen rectangular proportion (`~2.75:1` stage banner) that flows cleanly
 *   with Mission Complete stars and rewards across compact phones and tablets.
 * - Plays each participating Ranger's forward one-shot [HdRangerAnimState.VICTORY] sprite-sheet
 *   animation (e.g., MMPR Green Ranger's 12-frame Dragon Dagger victory pose) cleanly into its
 *   triumphant hold frame, alongside coordinated Option B team poses.
 * - Renders the bundled `vfx_sheet_victory_burst` HD pixel-art PNG sprite sheet (`FilterQuality.None`),
 *   pixel-snapped Morphin Grid floor accents, `#05070C` ink-outlined pixel celebration motes,
 *   and controlled localized radial bloom.
 */
@Composable
fun VictoryPresentationCard(
    spec: VictoryPresentationSpec,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember(context) { ApprovedRangerBitmapStore.init(context) }

    val victoryVfxSpec = remember { CombatVfxRegistry.getById("vfx_out_victory_burst") }
    val victoryBurstSheet = remember(context, victoryVfxSpec?.spriteSheet?.drawableResName) {
        val resName = victoryVfxSpec?.spriteSheet?.drawableResName ?: "vfx_sheet_victory_burst"
        VfxSpriteSheetStore.resolve(context, resName)
    }

    val rangerIds = remember(spec.participatingRangerIds) {
        spec.participatingRangerIds.distinct().ifEmpty { listOf("mmpr_red") }
    }
    val rangerDefs = remember(rangerIds) {
        rangerIds.map { id -> id to GameCatalog.getRanger(id) }
    }
    val slotTransforms = remember(rangerIds, spec.formationPattern) {
        VictoryFormationGeometry.computeSlots(rangerIds, spec.formationPattern)
    }

    // 1. Crisp entrance stagger (0f -> 1f)
    val entranceProgress = remember(spec) { Animatable(0f) }
    // 2. Dedicated forward-only Victory Sprite Animation timeline (0f -> 1f, holds triumphant final pose!)
    val victoryAnimProgress = remember(spec) { Animatable(0f) }
    // 3. Dedicated forward-only `vfx_sheet_victory_burst` celebratory VFX timeline (0f -> 1f)
    val victoryBurstProgress = remember(spec) { Animatable(0f) }

    LaunchedEffect(spec) {
        entranceProgress.snapTo(0f)
        victoryAnimProgress.snapTo(0f)
        victoryBurstProgress.snapTo(0f)
        entranceProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        )
    }
    LaunchedEffect(spec) {
        victoryAnimProgress.snapTo(0f)
        victoryAnimProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1160, easing = LinearEasing),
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

    val infiniteTransition = rememberInfiniteTransition(label = "victory_arcade_loop")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.2831855f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "victory_pulse",
    )
    // Gentle forward celebratory breathing loop for non-HD-sheet sprites after the victory pose settles
    val holdBreathWave by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "victory_hold_breath",
    )
    // Continuous forward victory loop for looping HD sprite-sheet victory sequences (e.g. MMPR Green Ranger)
    val hdVictoryLoopPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "victory_hd_loop",
    )

    val frameAccent = when (spec.difficultyTier) {
        VictoryDifficultyTier.SPECIAL_TEAM -> ArcadeNeonGold
        VictoryDifficultyTier.BOSS -> RangerCrimson
        VictoryDifficultyTier.ELITE -> ArcadeNeonCyan
        VictoryDifficultyTier.NORMAL -> MorphinGold
    }

    Surface(
        color = ArcadeCabinetDark,
        border = BorderStroke(1.8.dp, frameAccent),
        shape = ArcadePixelShapeSmall,
        modifier = modifier
            .fillMaxWidth()
            .testTag("victory_presentation_card")
            .semantics {
                contentDescription = "Victory formation ${spec.formationLabel} with ${spec.participatingNames.joinToString(", ")}"
            },
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Ultra-compact arcade marquee top strip (preserves sleek horizontal rectangular silhouette)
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
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = frameAccent,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
                Text(
                    text = spec.specialTeamTitle ?: spec.formationPattern.displayTag,
                    fontFamily = PixelifySansFamily,
                    fontSize = 9.5.sp,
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

            // Sleek Widescreen Rectangular HD Pixel-Art Victory Pose Stage (~2.75:1 ratio)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ArcadePixelShapeSmall),
            ) {
                val targetBannerHeight = (maxWidth.value / 2.75f).coerceIn(96f, 128f).dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(targetBannerHeight),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val px = (h / 46f).coerceIn(2.0f, 4.2f)
                        val progress = entranceProgress.value
                        val animP = victoryAnimProgress.value
                        val burstP = victoryBurstProgress.value
                        val pulse = 0.5f + 0.5f * sin(pulsePhase)

                        // 1. Deep nocturnal arcade backdrop gradient
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianVoid,
                                    frameAccent.copy(alpha = 0.14f + 0.05f * pulse),
                                    Color(0xFF0A1326),
                                ),
                            ),
                        )

                        // 2. Controlled localized radial spotlight behind center hero (HD Pixel Lighting standard)
                        val burstCenter = Offset(w * 0.50f, h * 0.50f)
                        val bloomR = min(w * 0.42f, h * 0.85f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    frameAccent.copy(alpha = (0.30f + 0.08f * pulse) * progress),
                                    MorphinGold.copy(alpha = 0.10f * progress),
                                    Color.Transparent,
                                ),
                                center = burstCenter,
                                radius = bloomR,
                            ),
                            radius = bloomR,
                            center = burstCenter,
                        )

                        // 3. Pixel-snapped horizontal speed ribbons across the wide rectangular banner
                        for (band in 0..3) {
                            val by = floor((h * (0.16f + band * 0.14f)) / px) * px
                            val bandW = w * (0.34f + ((band * 0.19f + pulse * 0.12f) % 0.40f))
                            val bx = floor(((w - bandW) * 0.5f) / px) * px
                            drawRect(
                                color = frameAccent.copy(alpha = 0.10f * progress),
                                topLeft = Offset(bx, by),
                                size = Size(bandW, px),
                            )
                        }

                        // 4. Crisp Morphin Grid floor horizon tailored to rectangular stage
                        val horizonY = floor((h * 0.72f) / px) * px
                        drawRect(
                            color = VfxPaletteTokens.InkOutline.copy(alpha = 0.85f),
                            topLeft = Offset(0f, horizonY - px * 0.5f),
                            size = Size(w, px * 1.8f),
                        )
                        drawRect(
                            color = frameAccent.copy(alpha = 0.78f),
                            topLeft = Offset(0f, horizonY),
                            size = Size(w, px * 0.85f),
                        )
                        for (row in 1..2) {
                            val rowY = floor((horizonY + (h - horizonY) * (row / 2.6f)) / px) * px
                            drawRect(
                                color = CyberCyan.copy(alpha = 0.22f),
                                topLeft = Offset(0f, rowY),
                                size = Size(w, px * 0.5f),
                            )
                        }
                        for (col in -4..4) {
                            val topX = w * 0.5f + col * (w * 0.10f)
                            val botX = w * 0.5f + col * (w * 0.20f)
                            drawLine(
                                color = frameAccent.copy(alpha = 0.18f),
                                start = Offset(topX, horizonY + px),
                                end = Offset(botX, h),
                                strokeWidth = px * 0.5f,
                            )
                        }

                        // 5. Bundled `vfx_sheet_victory_burst` HD Pixel-Art PNG Sprite Sheet behind the squad
                        val burstRef = victoryVfxSpec?.spriteSheet
                        if (victoryBurstSheet != null && burstRef != null && burstP < 0.98f) {
                            val cols = burstRef.columns.coerceAtLeast(1)
                            val rows = burstRef.rows.coerceAtLeast(1)
                            val frameIdx = (burstP * burstRef.frameCount).toInt().coerceIn(0, (burstRef.frameCount - 1).coerceAtLeast(0))
                            val col = frameIdx % cols
                            val row = (frameIdx / cols).coerceAtMost(rows - 1)
                            val srcW = (victoryBurstSheet.width / cols).coerceAtLeast(1)
                            val srcH = (victoryBurstSheet.height / rows).coerceAtLeast(1)

                            val aspect = burstRef.frameWidthPx.toFloat() / burstRef.frameHeightPx.coerceAtLeast(1).toFloat()
                            val dstH = (h * 0.96f).roundToInt().coerceAtLeast(48)
                            val dstW = (dstH * aspect).roundToInt().coerceAtMost((w * 0.80f).roundToInt()).coerceAtLeast(48)
                            val dstLeft = (burstCenter.x - dstW * burstRef.originNormalized.x).roundToInt()
                            val dstTop = (burstCenter.y - dstH * burstRef.originNormalized.y).roundToInt()
                            val burstFade = if (burstP > 0.78f) ((1f - burstP) / 0.22f).coerceIn(0f, 1f) else 0.88f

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

                        // 6. Dynamic Responsive Sprite Scale fitting 1–6 Rangers cleanly inside the rectangular stage
                        val squadCount = rangerDefs.size.coerceAtLeast(1)
                        val heightFitScale = (h / 122f).coerceIn(0.68f, 2.6f)
                        val widthFitScale = (w / (squadCount.coerceAtLeast(2) * 84f)).coerceIn(0.62f, 2.6f)
                        val responsiveBaseScale = min(heightFitScale, widthFitScale)

                        val drawList = rangerDefs.indices
                            .map { idx -> Triple(idx, rangerDefs[idx], slotTransforms[idx]) }
                            .sortedBy { it.third.zOrder }

                        drawList.forEach { (idx, pair, slot) ->
                            val (rangerId, def) = pair
                            val stagger = ((progress * 1.45f) - idx * 0.08f).coerceIn(0f, 1f)
                            val cx = w * slot.normalizedX
                            val cy = h * slot.normalizedY + (1f - stagger) * (h * 0.16f)
                            val accentColor = def?.color ?: frameAccent
                            val unitScale = responsiveBaseScale * slot.depthScale * (0.90f + 0.10f * stagger)
                            val suitFormId = spec.equippedSuits[rangerId]
                            val hasHdAnimPkg = HdSpriteAnimationRegistry.resolveRangerPackage(rangerId, suitFormId) != null

                            // Crisp ground shadow pad hugging the rectangular horizon floor
                            val shadowW = 46f * unitScale
                            val shadowH = 8.5f * unitScale
                            drawOval(
                                color = Color.Black.copy(alpha = 0.50f * stagger),
                                topLeft = Offset(cx - shadowW * 0.5f, cy + 32f * unitScale),
                                size = Size(shadowW, shadowH),
                            )
                            drawOval(
                                color = accentColor.copy(alpha = 0.24f * stagger),
                                topLeft = Offset(cx - shadowW * 0.42f, cy + 33f * unitScale),
                                size = Size(shadowW * 0.84f, shadowH * 0.72f),
                            )

                            // Forward Victory Animation: initial entrance sequence then smooth forward loop for HD sprite sheets
                            val spritePhase = if (hasHdAnimPkg) {
                                if (animP < 0.999f) animP else (hdVictoryLoopPhase + idx * 0.09f) % 1f
                            } else if (animP < 0.99f) {
                                animP
                            } else {
                                (holdBreathWave + idx * 0.13f).coerceAtMost(1f)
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
                                victoryPoseVariant = if (rangerDefs.size == 1) null else slot.poseVariant,
                                animCategory = RangerAnimCategory.VICTORY,
                                hdRangerAnimState = HdRangerAnimState.VICTORY,
                            )
                        }

                        // 7. Crisp pixel-snapped #05070C-outlined celebratory motes + subtle CRT scanlines
                        drawVictoryPixelSparks(w = w, h = h, px = px, phase = pulsePhase, color = frameAccent)
                        var scanY = 0f
                        while (scanY < h) {
                            drawLine(
                                color = Color.Black.copy(alpha = 0.08f),
                                start = Offset(0f, scanY),
                                end = Offset(w, scanY),
                                strokeWidth = 1f,
                            )
                            scanY += 4f
                        }
                    }
                }
            }

            // Compact participating squad roster footer
            Text(
                text = spec.participatingNames.joinToString(" • ").uppercase(),
                fontFamily = PixelifySansFamily,
                fontSize = 8.5.sp,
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
    px: Float,
    phase: Float,
    color: Color,
) {
    val sparkSeeds = listOf(0.06f, 0.15f, 0.27f, 0.41f, 0.59f, 0.73f, 0.85f, 0.94f)
    sparkSeeds.forEachIndexed { idx, rx ->
        val drift = ((phase * 0.14f + idx * 0.17f) % 1f)
        val x = floor((w * rx) / px) * px
        val y = floor((h * (0.86f - drift * 0.74f)) / px) * px
        val alpha = (1f - drift) * 0.88f
        val sparkColor = if (idx % 2 == 0) Color.White.copy(alpha = alpha) else color.copy(alpha = alpha)

        // Crisp VFX 14 #05070C-outlined pixel-art celebration star mote
        drawRect(
            color = VfxPaletteTokens.InkOutline.copy(alpha = alpha * 0.75f),
            topLeft = Offset(x - px * 0.45f, y - px * 0.45f),
            size = Size(px * 1.9f, px * 1.9f),
        )
        drawRect(
            color = sparkColor,
            topLeft = Offset(x, y),
            size = Size(px, px),
        )
        if (idx % 3 == 0) {
            drawRect(color = color.copy(alpha = alpha * 0.78f), topLeft = Offset(x - px, y), size = Size(px * 0.8f, px * 0.8f))
            drawRect(color = color.copy(alpha = alpha * 0.78f), topLeft = Offset(x + px * 1.2f, y), size = Size(px * 0.8f, px * 0.8f))
            drawRect(color = color.copy(alpha = alpha * 0.78f), topLeft = Offset(x, y - px), size = Size(px * 0.8f, px * 0.8f))
            drawRect(color = color.copy(alpha = alpha * 0.78f), topLeft = Offset(x, y + px * 1.2f), size = Size(px * 0.8f, px * 0.8f))
        }
    }
}
