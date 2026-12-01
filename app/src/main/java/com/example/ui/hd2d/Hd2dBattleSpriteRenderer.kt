package com.example.ui.hd2d

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.model.RangerDef
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimController
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdSpriteAtlasStore
import com.example.ui.hd2d.anim.drawHdAnimatedSpriteFrame
import com.example.ui.hd2d.anim.drawHdSpriteVfxCue
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Draws an approved **Option B — Classic 90s Arcade Chibi** Ranger sprite rasterized on our
 * high-resolution 96×96 crisp pixel-art framebuffer ([OptionBRangerChibiRenderer]) and drawn
 * with nearest-neighbor (`FilterQuality.None`) pixel fidelity.
 *
 * Matches the approved Option B prototype (`option_b.png`) across all 41 Rangers:
 * - Oversized 3/4 sculpted chibi helmet (~48% height) with dino/animal/season brow details,
 *   silver toothed visor trim, glossy black visor with electric-cyan reflection, and silver lips.
 * - Compact athletic torso with season chest emblem/armor & silver-gold Morpher belt buckle.
 * - Oversized cuffed white Pocket-Fighter fists (viewer-left gripping full-scale signature pixel
 *   weapon, viewer-right raised in fighting guard) and wide-stance flared cuffed boots.
 * - Driven by [RangerAnimationCatalog] across all 11 [RangerAnimCategory] sequences with
 *   decoupled Ranger-color pixel VFX and combat status visual reactions.
 */
fun DrawScope.drawHd2dRangerBattleSprite(
    center: Offset,
    rangerId: String,
    fallbackDef: RangerDef? = null,
    isActing: Boolean = false,
    isHit: Boolean = false,
    isAttacking: Boolean = false,
    idleWave: Float = 0f,
    scale: Float = 1f,
    pose: Hd2dRangerAnimPose? = null,
    suitFormId: String? = null,
    victoryPoseVariant: Hd2dVictoryPoseVariant? = null,
    animCategory: RangerAnimCategory? = null,
    statusReaction: RangerStatusVisualReaction = RangerStatusVisualReaction.NONE,
    hdRangerAnimState: HdRangerAnimState? = null,
    flipHorizontal: Boolean = false,
    alpha: Float = 1f,
) {
    val spec = Hd2dRangerRegistry.resolve(rangerId, fallbackDef, suitFormId)
    val sheet = RangerAnimationCatalog.spriteSheetFor(rangerId)
    val profile = sheet.profile
    val basePalette = spec.palette

    val resolvedPose = pose ?: when {
        isHit -> Hd2dRangerAnimPose.HIT
        isAttacking -> Hd2dRangerAnimPose.ATTACK_MELEE
        isActing -> Hd2dRangerAnimPose.SELECTED
        else -> Hd2dRangerAnimPose.IDLE
    }
    val resolvedCategory = animCategory ?: RangerAnimationCatalog.categoryFromPose(
        pose = resolvedPose,
        preferWeaponAttack = isAttacking && resolvedPose != Hd2dRangerAnimPose.ATTACK_SPECIAL,
    )
    val resolvedVictoryVariant = victoryPoseVariant ?: profile.victoryPoseVariant

    val frame = RangerAnimationCatalog.resolveFrame(sheet, resolvedCategory, idleWave)
    val effectiveHit = isHit || resolvedCategory == RangerAnimCategory.DAMAGE_REACTION
    val effectiveAttacking = isAttacking ||
        resolvedCategory == RangerAnimCategory.BASIC_ATTACK ||
        resolvedCategory == RangerAnimCategory.WEAPON_ATTACK ||
        resolvedCategory == RangerAnimCategory.SIGNATURE_ATTACK
    val effectiveGuard = resolvedCategory == RangerAnimCategory.DEFENSIVE_REACTION
    val effectiveVictory = resolvedCategory == RangerAnimCategory.VICTORY
    val effectiveDefeat = resolvedCategory == RangerAnimCategory.DEFEAT
    val effectiveSelected = isActing || resolvedCategory == RangerAnimCategory.SELECTION
    val flutterFrame = ((idleWave * 3f).toInt()).coerceIn(0, 2)

    // World footprint matching existing Battle Arena / Detail / Victory / Roster slots cleanly
    val spriteSizePx = 94f * scale * (if (effectiveHit) 1.05f else 1f)
    val bodyShiftX = frame.bodyOffsetX * 2.2f * scale
    val bodyShiftY = frame.bodyOffsetY * 1.4f * scale
    val spriteCenter = Offset(center.x + bodyShiftX, center.y - 4f * scale + bodyShiftY)

    // 1. Option B 90s Arcade Backlight Aura behind the sprite
    val bloomColor = when {
        effectiveHit -> Color.White
        effectiveVictory -> MorphinGold
        effectiveGuard -> CyberCyan
        effectiveAttacking -> basePalette.weaponGlow
        effectiveSelected -> MorphinGold
        effectiveDefeat -> Color(0xFF39414E)
        else -> basePalette.bloomAccent
    }
    val bloomRadius = when {
        effectiveVictory -> 58f * scale
        effectiveSelected || effectiveAttacking -> 52f * scale
        effectiveGuard -> 48f * scale
        effectiveDefeat -> 22f * scale
        else -> 38f * scale
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                bloomColor.copy(
                    alpha = when {
                        effectiveDefeat -> 0.14f
                        effectiveVictory -> 0.50f
                        effectiveSelected || effectiveAttacking -> 0.42f
                        effectiveGuard -> 0.34f
                        else -> 0.22f
                    },
                ),
                basePalette.bloomAccent.copy(alpha = if (effectiveDefeat) 0.03f else 0.09f),
                Color.Transparent,
            ),
            center = Offset(spriteCenter.x, spriteCenter.y - 2f * scale),
            radius = bloomRadius,
        ),
        radius = bloomRadius,
        center = Offset(spriteCenter.x, spriteCenter.y - 2f * scale),
    )

    // 2. Render HD Multi-Frame Sprite-Sheet Animation Package when registered (prototype: MMPR Green Ranger)
    val hdAnimPkg = HdSpriteAnimationRegistry.resolveRangerPackage(rangerId, suitFormId)
    val hdResolvedState = if (hdAnimPkg != null) {
        hdRangerAnimState ?: HdSpriteAnimationRegistry.resolveRangerState(
            category = resolvedCategory,
            pose = resolvedPose,
            isActing = isActing,
            isAttacking = effectiveAttacking,
            isHit = effectiveHit,
        )
    } else {
        null
    }
    val hdSequence = if (hdAnimPkg != null && hdResolvedState != null) {
        hdAnimPkg.sequenceFor(hdResolvedState)
    } else {
        null
    }
    val hdAtlasBitmap = hdSequence?.let { HdSpriteAtlasStore.loadAtlas(it.atlas.drawableRes) }

    val approvedSpec = ApprovedRangerArtworkRegistry.resolveForRanger(rangerId, suitFormId)
    val approvedBitmap = if (hdAtlasBitmap == null) {
        approvedSpec?.spriteDrawableRes?.let {
            ApprovedRangerBitmapStore.loadDrawable(it)
        }
    } else {
        null
    }

    if (hdAnimPkg != null && hdSequence != null && hdAtlasBitmap != null) {
        val sample = HdSpriteAnimController.sampleNormalized(hdSequence, idleWave)
        val hdDrawSize = spriteSizePx * hdAnimPkg.pivot.referenceScale
        // Ground-pinned alignment keeps feet locked cleanly onto combat/pedestal floor line
        val groundCenter = Offset(
            x = center.x,
            y = center.y + spriteSizePx * 0.43f,
        )
        val hdFilter = when {
            effectiveHit -> ColorFilter.tint(Color.White.copy(alpha = 0.65f), BlendMode.SrcAtop)
            effectiveDefeat -> ApprovedRangerBitmapStore.lockedDesaturationFilter
            else -> null
        }
        drawHdAnimatedSpriteFrame(
            atlasBitmap = hdAtlasBitmap,
            pkg = hdAnimPkg,
            sample = sample,
            groundCenter = groundCenter,
            drawWidthPx = hdDrawSize,
            drawHeightPx = hdDrawSize,
            alpha = (if (effectiveDefeat) 0.86f else 1f) * alpha,
            colorFilter = hdFilter,
            flipHorizontal = flipHorizontal,
        )
        drawHdSpriteVfxCue(
            sample = sample,
            pkg = hdAnimPkg,
            groundCenter = groundCenter,
            drawWidthPx = hdDrawSize,
            drawHeightPx = hdDrawSize,
            primaryColor = basePalette.weaponGlow,
            accentColor = MorphinGold,
            flipHorizontal = flipHorizontal,
        )
    } else if (approvedBitmap != null) {
        val isMoving = resolvedCategory == RangerAnimCategory.MOVEMENT
        val victoryBob = if (effectiveVictory) (frame.bodyOffsetY * 0.020f) else 0f
        val victoryTilt = if (effectiveVictory) {
            when (resolvedVictoryVariant) {
                Hd2dVictoryPoseVariant.LEADER_SALUTE -> -4.5f
                Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH -> -2.5f
                Hd2dVictoryPoseVariant.POLEARM_PLANT -> 2.0f
                Hd2dVictoryPoseVariant.DUAL_STRIKE -> 4.0f
                Hd2dVictoryPoseVariant.GUARD_STANCE -> -1.5f
                Hd2dVictoryPoseVariant.MARTIAL_CREST -> -3.5f
            } + frame.bodyOffsetY * -0.9f
        } else 0f
        val animScaleX = when {
            effectiveAttacking -> 1.08f
            effectiveVictory -> 1.05f - victoryBob
            isMoving -> 1.02f + (frame.bodyOffsetY * -0.02f)
            effectiveGuard -> 0.96f
            effectiveDefeat -> 0.94f
            else -> 1f + (frame.bodyOffsetY * -0.015f)
        }
        val animScaleY = when {
            effectiveAttacking -> 0.96f
            effectiveVictory -> 1.05f + victoryBob
            isMoving -> 0.99f + (frame.bodyOffsetY * 0.024f)
            effectiveGuard -> 0.96f
            effectiveDefeat -> 0.88f
            else -> 1f + (frame.bodyOffsetY * 0.018f)
        }
        val animRotationDeg = when {
            effectiveHit -> -8f
            effectiveAttacking -> 7f + frame.weaponSwingStep * 4.5f
            effectiveVictory -> victoryTilt
            isMoving -> 4.5f + frame.torsoLeanPx * 2.5f
            effectiveDefeat -> -12f
            effectiveSelected -> 4f * frame.bodyOffsetX
            else -> frame.torsoLeanPx * 2.2f
        }
        val assetFilter = when {
            effectiveHit -> ColorFilter.tint(Color.White.copy(alpha = 0.55f), BlendMode.SrcAtop)
            effectiveDefeat -> ApprovedRangerBitmapStore.lockedDesaturationFilter
            else -> null
        }
        val assetAlpha = (if (effectiveDefeat) 0.72f else 1f) * alpha
        // Canonical height fraction anchored to recent HD animated Rangers (194/256 = 0.758f)
        val targetCharacterHeightPx = spriteSizePx * 0.758f
        val spriteBounds = approvedSpec?.spriteDrawableRes?.let {
            ApprovedRangerArtworkRegistry.spriteBoundsFor(it)
        } ?: ApprovedRangerArtworkRegistry.OpaqueSpriteBounds(heightFraction = 0.94f, bottomFraction = 0.97f)
        val approvedDrawSize = targetCharacterHeightPx / spriteBounds.heightFraction.coerceIn(0.65f, 1.0f)
        val groundLineY = center.y + spriteSizePx * 0.43f + bodyShiftY
        val drawCenterX = (center.x + bodyShiftX) - (spriteBounds.centerXFraction - 0.5f) * approvedDrawSize
        val drawCenterY = groundLineY - (spriteBounds.bottomFraction - 0.5f) * approvedDrawSize
        val footPivot = Offset(center.x + bodyShiftX, groundLineY)
        withTransform({
            if (flipHorizontal) {
                scale(scaleX = -1f, scaleY = 1f, pivot = footPivot)
            }
            rotate(degrees = animRotationDeg, pivot = footPivot)
            scale(scaleX = animScaleX, scaleY = animScaleY, pivot = footPivot)
        }) {
            drawApprovedPixelAsset(
                bitmap = approvedBitmap,
                centerX = drawCenterX,
                centerY = drawCenterY,
                drawWidthPx = approvedDrawSize,
                drawHeightPx = approvedDrawSize,
                alpha = assetAlpha,
                colorFilter = assetFilter,
            )
        }
    } else {
        val bobBucket = (frame.bodyOffsetY * 2f).roundToInt().coerceIn(-3, 3)
        val cacheKey = buildString(64) {
            append("optB_r96:")
            append(spec.rangerId)
            append(':')
            append(spec.suitFormId ?: "std")
            append(':')
            append(resolvedCategory.ordinal)
            append(':')
            append(frame.frameIndex)
            append(':')
            append(bobBucket)
            append(':')
            append(if (effectiveHit) 1 else 0)
            append(':')
            append(if (effectiveAttacking) 1 else 0)
            append(':')
            append(if (spec.capeStyle != Hd2dCapeStyle.NONE) flutterFrame else 0)
            if (effectiveVictory) {
                append(':')
                append(resolvedVictoryVariant.ordinal)
            }
        }

        val spriteBitmap = OptionBSpriteBitmapCache.getOrRender(cacheKey) {
            OptionBRangerChibiRenderer.renderRangerSpriteCanvas(
                spec = spec,
                frame = frame,
                category = resolvedCategory,
                victoryVariant = resolvedVictoryVariant,
                isHit = effectiveHit,
                isAttacking = effectiveAttacking,
                flutterPhase = flutterFrame,
            )
        }

        // Normalize procedural 96x96 Option B sprite height (0.935) and boot baseline (0.985)
        // to match the exact visual scale and ground line of recent HD animated Rangers.
        val proceduralDrawSize = spriteSizePx * (0.758f / 0.935f)
        val groundLineY = center.y + spriteSizePx * 0.43f + bodyShiftY
        val drawCenter = Offset(
            x = center.x + bodyShiftX,
            y = groundLineY - (0.985f - 0.5f) * proceduralDrawSize,
        )
        withTransform({
            if (flipHorizontal) {
                scale(scaleX = -1f, scaleY = 1f, pivot = Offset(center.x + bodyShiftX, groundLineY))
            }
        }) {
            drawOptionBPixelBitmap(
                bitmap = spriteBitmap,
                center = drawCenter,
                drawWidthPx = proceduralDrawSize,
                drawHeightPx = proceduralDrawSize,
                alpha = alpha,
            )
        }
    }

    // Note: Legacy per-sprite block-pixel VFX & duplicate status overlays have been removed.
    // All combat VFX & geometric status indicators render exclusively through the centralized
    // HD Pixel VFX Framework (CombatVfxManager + HdPixelVfxCanvasRenderer).
    @Suppress("UNUSED_VARIABLE")
    val unusedStatusReaction = statusReaction
}

/**
 * Standalone interactive animated **Option B — Classic 90s Arcade Chibi** Ranger showcase.
 * Supports continuous personality-driven idle/attack/victory previews AND interactive tap-to-flourish
 * [RangerAnimCategory.SELECTION] triggers across Ranger Detail, Roster, Profile, and Cinematics.
 */
@Composable
fun Hd2dRangerSpritePreview(
    rangerId: String,
    rangerName: String,
    fallbackDef: RangerDef? = null,
    suitFormId: String? = null,
    animCategory: RangerAnimCategory = RangerAnimCategory.IDLE,
    interactiveTapFlourish: Boolean = true,
    showPedestal: Boolean = true,
    hdRangerAnimState: HdRangerAnimState? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember(context) { ApprovedRangerBitmapStore.init(context) }
    val sheet = remember(rangerId) { RangerAnimationCatalog.spriteSheetFor(rangerId) }
    val hdPkg = remember(rangerId, suitFormId) {
        HdSpriteAnimationRegistry.resolveRangerPackage(rangerId, suitFormId)
    }
    val cycleMs = remember(rangerId, suitFormId, animCategory, hdRangerAnimState) {
        if (hdPkg != null) {
            val mappedState = hdRangerAnimState ?: HdSpriteAnimationRegistry.resolveRangerState(
                category = animCategory,
                pose = Hd2dRangerAnimPose.IDLE,
                isActing = animCategory == RangerAnimCategory.SELECTION,
                isAttacking = animCategory == RangerAnimCategory.BASIC_ATTACK ||
                    animCategory == RangerAnimCategory.WEAPON_ATTACK ||
                    animCategory == RangerAnimCategory.SIGNATURE_ATTACK,
                isHit = animCategory == RangerAnimCategory.DAMAGE_REACTION,
            )
            hdPkg.sequenceFor(mappedState).totalDurationMs.coerceIn(550, 2200)
        } else {
            (sheet.sequences[animCategory]?.totalDurationMs ?: 1050).coerceIn(550, 1800)
        }
    }
    val transition = rememberInfiniteTransition(
        label = "spritePreview_${rangerId}_${suitFormId ?: "classic"}_${animCategory.name}",
    )
    val loopPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "previewLoopPhase",
    )

    val scope = rememberCoroutineScope()
    var playingSelectionFlourish by remember(rangerId, suitFormId) { mutableStateOf(false) }
    var flourishCycleIdx by remember(rangerId, suitFormId) { mutableIntStateOf(0) }
    var activeFlourishHdState by remember(rangerId, suitFormId) { mutableStateOf<HdRangerAnimState?>(null) }
    val selectionAnim = remember(rangerId, suitFormId) { Animatable(0f) }

    val spec = remember(rangerId, fallbackDef, suitFormId) {
        Hd2dRangerRegistry.resolve(rangerId, fallbackDef, suitFormId)
    }

    val activeCategory = if (playingSelectionFlourish) {
        when (activeFlourishHdState) {
            HdRangerAnimState.BASIC_GRID_ATTACK -> RangerAnimCategory.BASIC_ATTACK
            HdRangerAnimState.WEAPON_ATTACK -> RangerAnimCategory.WEAPON_ATTACK
            HdRangerAnimState.UNIQUE_ABILITY, HdRangerAnimState.ULTIMATE_ABILITY -> RangerAnimCategory.SIGNATURE_ATTACK
            HdRangerAnimState.VICTORY -> RangerAnimCategory.VICTORY
            else -> RangerAnimCategory.SELECTION
        }
    } else {
        animCategory
    }
    val activePhase = if (playingSelectionFlourish) selectionAnim.value else loopPhase

    val tapModifier = if (interactiveTapFlourish) {
        val interactionSource = remember { MutableInteractionSource() }
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                scope.launch {
                    if (hdPkg != null) {
                        val cycle = listOf(
                            HdRangerAnimState.BASIC_GRID_ATTACK,
                            HdRangerAnimState.WEAPON_ATTACK,
                            HdRangerAnimState.UNIQUE_ABILITY,
                            HdRangerAnimState.VICTORY,
                        )
                        val chosenState = cycle[flourishCycleIdx % cycle.size]
                        flourishCycleIdx++
                        activeFlourishHdState = chosenState
                        playingSelectionFlourish = true
                        selectionAnim.snapTo(0f)
                        val duration = hdPkg.sequenceFor(chosenState).totalDurationMs
                        selectionAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = duration, easing = LinearEasing),
                        )
                        playingSelectionFlourish = false
                        activeFlourishHdState = null
                    } else {
                        activeFlourishHdState = null
                        playingSelectionFlourish = true
                        selectionAnim.snapTo(0f)
                        val duration = sheet.sequences[RangerAnimCategory.SELECTION]?.totalDurationMs ?: 540
                        selectionAnim.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = duration, easing = LinearEasing),
                        )
                        playingSelectionFlourish = false
                    }
                }
            },
        )
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .then(tapModifier)
            .semantics {
                contentDescription = "$rangerName animated Option B arcade chibi sprite"
            },
    ) {
        val cx = size.width * 0.50f
        val cy = size.height * 0.52f
        val scale = (min(size.width, size.height) / 112f).coerceIn(0.45f, 6.0f)

        if (showPedestal) {
            drawOval(
                color = spec.palette.bloomAccent.copy(alpha = 0.36f),
                topLeft = Offset(cx - 34f * scale, cy + 31f * scale),
                size = Size(68f * scale, 13f * scale),
            )
            drawOval(
                color = MorphinGold.copy(alpha = 0.78f),
                topLeft = Offset(cx - 27f * scale, cy + 33f * scale),
                size = Size(54f * scale, 9f * scale),
            )
        }

        val mappedPose = when (activeCategory) {
            RangerAnimCategory.VICTORY -> Hd2dRangerAnimPose.VICTORY
            RangerAnimCategory.WEAPON_ATTACK -> Hd2dRangerAnimPose.ATTACK_RANGED
            RangerAnimCategory.SIGNATURE_ATTACK -> Hd2dRangerAnimPose.ATTACK_SPECIAL
            RangerAnimCategory.BASIC_ATTACK -> Hd2dRangerAnimPose.ATTACK_MELEE
            RangerAnimCategory.DEFENSIVE_REACTION -> Hd2dRangerAnimPose.ATTACK_SUPPORT
            RangerAnimCategory.DAMAGE_REACTION -> Hd2dRangerAnimPose.HIT
            RangerAnimCategory.DEFEAT -> Hd2dRangerAnimPose.DEFEAT
            RangerAnimCategory.SELECTION -> Hd2dRangerAnimPose.SELECTED
            else -> Hd2dRangerAnimPose.IDLE
        }

        drawHd2dRangerBattleSprite(
            center = Offset(cx, cy),
            rangerId = rangerId,
            fallbackDef = fallbackDef,
            isActing = activeCategory == RangerAnimCategory.SELECTION,
            isHit = activeCategory == RangerAnimCategory.DAMAGE_REACTION,
            isAttacking = activeCategory == RangerAnimCategory.BASIC_ATTACK ||
                activeCategory == RangerAnimCategory.WEAPON_ATTACK ||
                activeCategory == RangerAnimCategory.SIGNATURE_ATTACK,
            idleWave = activePhase,
            scale = scale,
            pose = mappedPose,
            suitFormId = suitFormId,
            animCategory = activeCategory,
            hdRangerAnimState = if (playingSelectionFlourish) activeFlourishHdState else hdRangerAnimState,
        )
    }
}
