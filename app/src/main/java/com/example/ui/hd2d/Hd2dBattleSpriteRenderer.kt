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
import com.example.model.AuricConquerorRules
import com.example.model.RangerDef
import com.example.ui.hd2d.anim.CharacterAnimationStateMachine
import com.example.ui.hd2d.anim.CharacterCombatAnimState
import com.example.ui.hd2d.anim.CharacterMotionArchetype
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
 * Draws an approved **Option B — Classic 90s Arcade Chibi** Ranger sprite driven by the
 * 12-state [CharacterAnimationStateMachine] across both HD multi-frame sprite sheets and
 * locked 1024×1024 Option B master artwork.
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
    inCombatScene: Boolean = false,
    isBlockingOrParrying: Boolean = false,
    isDodgingOrEvading: Boolean = false,
    attackProgress: Float = idleWave,
    equippedAlternateWeaponId: String? = null,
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
    val effectiveGuard = isBlockingOrParrying || resolvedCategory == RangerAnimCategory.DEFENSIVE_REACTION
    val effectiveVictory = resolvedCategory == RangerAnimCategory.VICTORY
    val effectiveDefeat = resolvedCategory == RangerAnimCategory.DEFEAT
    val effectiveSelected = isActing || resolvedCategory == RangerAnimCategory.SELECTION
    val flutterFrame = ((idleWave * 3f).toInt()).coerceIn(0, 2)

    val resolvedCombatAnimState = CharacterAnimationStateMachine.resolveState(
        inCombatScene = inCombatScene || hdRangerAnimState == HdRangerAnimState.BATTLE_IDLE || effectiveSelected,
        isAlive = !effectiveDefeat,
        isVictory = effectiveVictory,
        isAttacking = effectiveAttacking,
        isSpecialOrUltimate = resolvedCategory == RangerAnimCategory.SIGNATURE_ATTACK ||
            hdRangerAnimState == HdRangerAnimState.UNIQUE_ABILITY ||
            hdRangerAnimState == HdRangerAnimState.ULTIMATE_ABILITY,
        isHit = effectiveHit,
        isBlockingOrParrying = effectiveGuard,
        isDodgingOrEvading = isDodgingOrEvading,
        attackProgress = attackProgress,
    )
    val kinematicSample = CharacterAnimationStateMachine.evaluatePoseSample(
        state = resolvedCombatAnimState,
        archetype = CharacterMotionArchetype.HUMANOID_RANGER,
        idleWave = idleWave,
        attackProgress = attackProgress,
    )

    val characterScaleMultiplier = ApprovedRangerArtworkRegistry.scaleForRanger(rangerId, suitFormId)
    val effectiveScale = scale * characterScaleMultiplier

    // World footprint matching existing Battle Arena / Detail / Victory / Roster slots cleanly
    val spriteSizePx = 94f * effectiveScale * (if (effectiveHit) 1.05f else 1f)
    val bodyShiftX = (frame.bodyOffsetX * 1.4f + kinematicSample.bodyShiftXPx * 0.65f) * effectiveScale
    val bodyShiftY = (frame.bodyOffsetY * 1.0f + kinematicSample.bodyShiftYPx * 0.65f) * effectiveScale
    val spriteCenter = Offset(center.x + bodyShiftX, center.y - 4f * effectiveScale + bodyShiftY)

    // 1. Option B 90s Arcade Backlight Aura behind the sprite
    val bloomColor = when {
        isDodgingOrEvading -> CyberCyan
        effectiveHit -> Color.White
        effectiveVictory -> MorphinGold
        effectiveGuard -> CyberCyan
        effectiveAttacking -> basePalette.weaponGlow
        effectiveSelected -> MorphinGold
        effectiveDefeat -> Color(0xFF39414E)
        else -> basePalette.bloomAccent
    }
    val bloomRadius = when {
        effectiveVictory -> 58f * effectiveScale
        effectiveSelected || effectiveAttacking -> 52f * effectiveScale
        effectiveGuard || isDodgingOrEvading -> 48f * effectiveScale
        effectiveDefeat -> 22f * effectiveScale
        else -> 38f * effectiveScale
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                bloomColor.copy(
                    alpha = when {
                        effectiveDefeat -> 0.14f
                        effectiveVictory -> 0.50f
                        effectiveSelected || effectiveAttacking -> 0.42f
                        effectiveGuard || isDodgingOrEvading -> 0.36f
                        else -> 0.22f
                    },
                ),
                basePalette.bloomAccent.copy(alpha = if (effectiveDefeat) 0.03f else 0.09f),
                Color.Transparent,
            ),
            center = Offset(spriteCenter.x, spriteCenter.y - 2f * effectiveScale),
            radius = bloomRadius,
        ),
        radius = bloomRadius,
        center = Offset(spriteCenter.x, spriteCenter.y - 2f * effectiveScale),
    )

    // 2. Render HD Multi-Frame Sprite-Sheet Animation Package when registered
    val hdAnimPkg = HdSpriteAnimationRegistry.resolveRangerPackage(
        rangerId = rangerId,
        suitFormId = suitFormId,
        equippedAlternateWeaponId = equippedAlternateWeaponId,
    )
    val hdResolvedState = if (hdAnimPkg != null) {
        hdRangerAnimState ?: HdSpriteAnimationRegistry.resolveRangerState(
            category = resolvedCategory,
            pose = resolvedPose,
            isActing = isActing || inCombatScene,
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
    val fallbackStaticRes = if (
        rangerId == "time_force_pink" &&
        suitFormId.isNullOrBlank() &&
        equippedAlternateWeaponId == "wpn_time_force_pink_v5"
    ) {
        com.example.R.drawable.img_ranger_time_force_pink_v5_stance_option_b
    } else {
        approvedSpec?.spriteDrawableRes
    }
    val approvedBitmap = if (hdAtlasBitmap == null) {
        fallbackStaticRes?.let {
            ApprovedRangerBitmapStore.loadDrawable(it)
        }
    } else {
        null
    }

    if (hdAnimPkg != null && hdSequence != null && hdAtlasBitmap != null) {
        val samplePhase = if (hdRangerAnimState != null) idleWave else if (effectiveAttacking) kinematicSample.mappedSheetPhase else idleWave
        val sample = HdSpriteAnimController.sampleNormalized(hdSequence, samplePhase)
        val hdDrawSize = spriteSizePx * hdAnimPkg.pivot.referenceScale
        // Ground-pinned alignment keeps feet locked cleanly onto combat/pedestal floor line
        val groundCenter = Offset(
            x = center.x + (if (isDodgingOrEvading || effectiveGuard) kinematicSample.bodyShiftXPx * scale else 0f),
            y = center.y + spriteSizePx * 0.43f + (if (isDodgingOrEvading) kinematicSample.bodyShiftYPx * scale else 0f),
        )
        if (isDodgingOrEvading) {
            // Crisp arcade speed-afterimage ghost behind evading Ranger
            drawHdAnimatedSpriteFrame(
                atlasBitmap = hdAtlasBitmap,
                pkg = hdAnimPkg,
                sample = sample,
                groundCenter = Offset(groundCenter.x + 12f * scale, groundCenter.y),
                drawWidthPx = hdDrawSize,
                drawHeightPx = hdDrawSize,
                alpha = 0.34f * alpha,
                colorFilter = ColorFilter.tint(CyberCyan.copy(alpha = 0.65f), BlendMode.SrcAtop),
                flipHorizontal = flipHorizontal,
            )
        }
        val hdFilter = when {
            effectiveHit -> ColorFilter.tint(Color.White.copy(alpha = 0.65f), BlendMode.SrcAtop)
            effectiveGuard -> ColorFilter.tint(CyberCyan.copy(alpha = 0.25f), BlendMode.SrcAtop)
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
            effectiveAttacking -> kinematicSample.scaleX
            effectiveVictory -> 1.05f - victoryBob
            isMoving -> 1.02f + (frame.bodyOffsetY * -0.02f)
            effectiveGuard || isDodgingOrEvading -> kinematicSample.scaleX
            effectiveDefeat -> 0.94f
            else -> kinematicSample.scaleX
        }
        val animScaleY = when {
            effectiveAttacking -> kinematicSample.scaleY
            effectiveVictory -> 1.05f + victoryBob
            isMoving -> 0.99f + (frame.bodyOffsetY * 0.024f)
            effectiveGuard || isDodgingOrEvading -> kinematicSample.scaleY
            effectiveDefeat -> 0.88f
            else -> kinematicSample.scaleY
        }
        val animRotationDeg = when {
            effectiveHit -> kinematicSample.torsoTiltDeg
            effectiveAttacking -> kinematicSample.torsoTiltDeg
            effectiveVictory -> victoryTilt
            isMoving -> 4.5f + frame.torsoLeanPx * 2.5f
            effectiveDefeat -> -12f
            effectiveGuard || isDodgingOrEvading -> kinematicSample.torsoTiltDeg
            effectiveSelected -> 4f * frame.bodyOffsetX
            else -> kinematicSample.torsoTiltDeg
        }
        val assetFilter = when {
            effectiveHit -> ColorFilter.tint(Color.White.copy(alpha = 0.55f), BlendMode.SrcAtop)
            effectiveGuard -> ColorFilter.tint(CyberCyan.copy(alpha = 0.24f), BlendMode.SrcAtop)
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
        val groundLineY = center.y + 94f * scale * 0.43f + bodyShiftY
        val drawCenterX = (center.x + bodyShiftX) - (spriteBounds.centerXFraction - 0.5f) * approvedDrawSize
        val drawCenterY = groundLineY - (spriteBounds.bottomFraction - 0.5f) * approvedDrawSize
        val footPivot = Offset(center.x + bodyShiftX, groundLineY)
        if (isDodgingOrEvading) {
            drawApprovedPixelAsset(
                bitmap = approvedBitmap,
                centerX = drawCenterX + 14f * effectiveScale,
                centerY = drawCenterY + 3f * effectiveScale,
                drawWidthPx = approvedDrawSize,
                drawHeightPx = approvedDrawSize,
                alpha = 0.32f * assetAlpha,
                colorFilter = ColorFilter.tint(CyberCyan.copy(alpha = 0.65f), BlendMode.SrcAtop),
            )
        }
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
        // Secondary weapon / cape / armor energy accent pulse during combat stance & attacks
        if ((inCombatScene || effectiveAttacking) && !effectiveDefeat) {
            val px = (2.4f * effectiveScale).coerceAtLeast(1.5f)
            val weaponAccentX = drawCenterX + (18f + kinematicSample.secondaryWeaponAngleDeg * 0.35f) * effectiveScale
            val weaponAccentY = drawCenterY - (8f - kinematicSample.secondaryAppendageLagPx * 0.3f) * effectiveScale
            drawRect(
                color = basePalette.weaponGlow.copy(alpha = (0.35f + 0.45f * kinematicSample.secondaryMechanicalPulse) * assetAlpha),
                topLeft = Offset(weaponAccentX, weaponAccentY),
                size = Size(px, px),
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
        val groundLineY = center.y + 94f * scale * 0.43f + bodyShiftY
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
    equippedAlternateWeaponId: String? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember(context) { ApprovedRangerBitmapStore.init(context) }
    val sheet = remember(rangerId) { RangerAnimationCatalog.spriteSheetFor(rangerId) }
    val hdPkg = remember(rangerId, suitFormId, equippedAlternateWeaponId) {
        HdSpriteAnimationRegistry.resolveRangerPackage(rangerId, suitFormId, equippedAlternateWeaponId)
    }
    val cycleMs = remember(rangerId, suitFormId, equippedAlternateWeaponId, animCategory, hdRangerAnimState) {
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
        label = "spritePreview_${rangerId}_${suitFormId ?: "classic"}_${equippedAlternateWeaponId ?: "default"}_${animCategory.name}",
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
    var playingSelectionFlourish by remember(rangerId, suitFormId, equippedAlternateWeaponId) { mutableStateOf(false) }
    var flourishCycleIdx by remember(rangerId, suitFormId, equippedAlternateWeaponId) { mutableIntStateOf(0) }
    var activeFlourishHdState by remember(rangerId, suitFormId, equippedAlternateWeaponId) { mutableStateOf<HdRangerAnimState?>(null) }
    val selectionAnim = remember(rangerId, suitFormId, equippedAlternateWeaponId) { Animatable(0f) }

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
            val isHeavy = AuricConquerorRules.isAuricRanger(rangerId)
            val pedestalScale = if (isHeavy) scale * AuricConquerorRules.RANGER_SCALE_MULTIPLIER else scale
            drawOval(
                color = spec.palette.bloomAccent.copy(alpha = 0.36f),
                topLeft = Offset(cx - 34f * pedestalScale, cy + 31f * scale),
                size = Size(68f * pedestalScale, 13f * pedestalScale),
            )
            drawOval(
                color = MorphinGold.copy(alpha = 0.78f),
                topLeft = Offset(cx - 27f * pedestalScale, cy + 33f * scale),
                size = Size(54f * pedestalScale, 9f * pedestalScale),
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
            equippedAlternateWeaponId = equippedAlternateWeaponId,
        )
    }
}
