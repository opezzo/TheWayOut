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
import com.example.ui.hd2d.anim.MmprGreenWeaponOverlay
import com.example.ui.hd2d.anim.drawHdAnimatedSpriteFrame
import com.example.ui.hd2d.anim.drawHdSpriteVfxCue
import com.example.ui.hd2d.anim.drawMmprGreenMachineDragonDaggerOverlay
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min
import kotlin.math.roundToInt

private val proceduralIdleBoundsCache = ConcurrentHashMap<String, ApprovedRangerArtworkRegistry.OpaqueSpriteBounds>()

internal fun resolveProceduralIdleBounds(spec: Hd2dRangerVisualSpec): ApprovedRangerArtworkRegistry.OpaqueSpriteBounds {
    val key = "${spec.rangerId}:${spec.suitFormId ?: "std"}"
    return proceduralIdleBoundsCache.getOrPut(key) {
        val idleSheet = RangerAnimationCatalog.spriteSheetFor(spec.rangerId)
        val idleFrame = RangerAnimationCatalog.resolveFrame(idleSheet, RangerAnimCategory.IDLE, 0f)
        val canvas = OptionBRangerChibiRenderer.renderRangerSpriteCanvas(
            spec = spec,
            frame = idleFrame,
            category = RangerAnimCategory.IDLE,
            victoryVariant = idleSheet.profile.victoryPoseVariant,
            isHit = false,
            isAttacking = false,
            flutterPhase = 0,
        )
        measureCanvasOpaqueBounds(canvas)
    }
}

internal fun measureCanvasOpaqueBounds(canvas: OptionBPixelCanvas): ApprovedRangerArtworkRegistry.OpaqueSpriteBounds {
    val w = canvas.width
    val h = canvas.height
    var minX = w
    var maxX = -1
    var minY = h
    var maxY = -1
    for (y in 0 until h) {
        val row = y * w
        for (x in 0 until w) {
            val a = (canvas.pixels[row + x] ushr 24) and 0xFF
            if (a > 12) {
                if (x < minX) minX = x
                if (x > maxX) maxX = x
                if (y < minY) minY = y
                if (y > maxY) maxY = y
            }
        }
    }
    if (maxX < minX || maxY < minY) {
        return ApprovedRangerArtworkRegistry.OpaqueSpriteBounds(
            heightFraction = 0.935f,
            bottomFraction = 0.985f,
            centerXFraction = 0.50f,
            widthFraction = 0.68f,
        )
    }
    return ApprovedRangerArtworkRegistry.OpaqueSpriteBounds(
        heightFraction = (maxY - minY + 1).toFloat() / h.toFloat(),
        bottomFraction = (maxY + 1).toFloat() / h.toFloat(),
        centerXFraction = ((minX + maxX + 1) * 0.5f) / w.toFloat(),
        widthFraction = (maxX - minX + 1).toFloat() / w.toFloat(),
    )
}

internal enum class RangerBattleRenderMode {
    HD_SPRITE_SHEET,
    LEGACY_OR_OPTION_B_FALLBACK,
}

internal data class RangerBattleRenderPlan(
    val mode: RangerBattleRenderMode,
    val hdAnimPkg: com.example.ui.hd2d.anim.HdCharacterAnimPackage?,
    val hdResolvedState: HdRangerAnimState,
    val hdSequence: com.example.ui.hd2d.anim.HdAnimSequenceMeta?,
    val resolvedLegacySheet: RangerSpriteSheetSpec? = null,
    val resolvedLegacyFrame: AnimFrameSpec? = null,
)

internal fun resolveRangerBattleRenderPlan(
    rangerId: String,
    suitFormId: String? = null,
    equippedAlternateWeaponId: String? = null,
    resolvedCategory: RangerAnimCategory,
    resolvedPose: Hd2dRangerAnimPose,
    isActing: Boolean = false,
    isAttacking: Boolean = false,
    isHit: Boolean = false,
    inCombatScene: Boolean = false,
    vfxKind: com.example.combat.VfxKind? = null,
    abilityName: String? = null,
    isBlockingOrParrying: Boolean = false,
    hdRangerAnimState: HdRangerAnimState? = null,
    hdStateKeyOverride: String? = null,
    idleWave: Float = 0f,
    atlasAvailableChecker: (Int) -> Boolean,
    legacySheetProvider: (String) -> RangerSpriteSheetSpec = RangerAnimationCatalog::spriteSheetFor,
    legacyFrameProvider: (RangerSpriteSheetSpec, RangerAnimCategory, Float) -> AnimFrameSpec =
        RangerAnimationCatalog::resolveFrame,
): RangerBattleRenderPlan {
    val hdAnimPkg = HdSpriteAnimationRegistry.resolveRangerPackage(
        rangerId = rangerId,
        suitFormId = suitFormId,
        equippedAlternateWeaponId = equippedAlternateWeaponId,
    )
    val hdResolvedState = hdRangerAnimState ?: HdSpriteAnimationRegistry.resolveRangerState(
        category = resolvedCategory,
        pose = resolvedPose,
        isActing = isActing || inCombatScene,
        isAttacking = isAttacking,
        isHit = isHit,
        inCombat = inCombatScene,
        vfxKind = vfxKind,
        abilityName = abilityName,
        isBlockingOrParrying = isBlockingOrParrying,
        rangerId = rangerId,
        suitFormId = suitFormId,
    )
    val hdSequence = hdStateKeyOverride
        ?.takeIf { it.isNotBlank() }
        ?.let { hdAnimPkg?.sequenceFor(it) }
        ?: hdAnimPkg?.sequenceFor(hdResolvedState)
    val hasAvailableAtlas = hdSequence != null && atlasAvailableChecker(hdSequence.atlas.drawableRes)
    if (hdAnimPkg != null && hdSequence != null && hasAvailableAtlas) {
        return RangerBattleRenderPlan(
            mode = RangerBattleRenderMode.HD_SPRITE_SHEET,
            hdAnimPkg = hdAnimPkg,
            hdResolvedState = hdResolvedState,
            hdSequence = hdSequence,
            resolvedLegacySheet = null,
            resolvedLegacyFrame = null,
        )
    }
    val legacySheet = legacySheetProvider(rangerId)
    val legacyFrame = legacyFrameProvider(legacySheet, resolvedCategory, idleWave)
    return RangerBattleRenderPlan(
        mode = RangerBattleRenderMode.LEGACY_OR_OPTION_B_FALLBACK,
        hdAnimPkg = hdAnimPkg,
        hdResolvedState = hdResolvedState,
        hdSequence = hdSequence,
        resolvedLegacySheet = legacySheet,
        resolvedLegacyFrame = legacyFrame,
    )
}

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
    vfxKind: com.example.combat.VfxKind? = null,
    abilityName: String? = null,
    hdStateKeyOverride: String? = null,
) {
    val spec = Hd2dRangerRegistry.resolve(rangerId, fallbackDef, suitFormId)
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

    val effectiveHit = isHit || resolvedCategory == RangerAnimCategory.DAMAGE_REACTION
    val effectiveAttacking = isAttacking ||
        resolvedCategory == RangerAnimCategory.BASIC_ATTACK ||
        resolvedCategory == RangerAnimCategory.WEAPON_ATTACK ||
        resolvedCategory == RangerAnimCategory.SIGNATURE_ATTACK ||
        hdRangerAnimState == HdRangerAnimState.COMBO_SEQUENCE ||
        hdRangerAnimState == HdRangerAnimState.MODE_TRANSFORM
    val effectiveGuard = isBlockingOrParrying ||
        resolvedCategory == RangerAnimCategory.DEFENSIVE_REACTION ||
        hdRangerAnimState == HdRangerAnimState.BLOCK_REACTION
    val effectiveVictory = resolvedCategory == RangerAnimCategory.VICTORY
    val effectiveDefeat = resolvedCategory == RangerAnimCategory.DEFEAT
    val effectiveSelected = isActing || resolvedCategory == RangerAnimCategory.SELECTION

    val resolvedCombatAnimState = CharacterAnimationStateMachine.resolveState(
        inCombatScene = inCombatScene || hdRangerAnimState == HdRangerAnimState.BATTLE_IDLE || effectiveSelected,
        isAlive = !effectiveDefeat,
        isVictory = effectiveVictory,
        isAttacking = effectiveAttacking,
        isSpecialOrUltimate = resolvedCategory == RangerAnimCategory.SIGNATURE_ATTACK ||
            hdRangerAnimState == HdRangerAnimState.UNIQUE_ABILITY ||
            hdRangerAnimState == HdRangerAnimState.ULTIMATE_ABILITY ||
            hdRangerAnimState == HdRangerAnimState.COMBO_SEQUENCE ||
            hdRangerAnimState == HdRangerAnimState.MODE_TRANSFORM,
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

    var loadedHdAtlasBitmap: androidx.compose.ui.graphics.ImageBitmap? = null
    val renderPlan = resolveRangerBattleRenderPlan(
        rangerId = rangerId,
        suitFormId = suitFormId,
        equippedAlternateWeaponId = equippedAlternateWeaponId,
        resolvedCategory = resolvedCategory,
        resolvedPose = resolvedPose,
        isActing = isActing,
        isAttacking = effectiveAttacking,
        isHit = effectiveHit,
        inCombatScene = inCombatScene,
        vfxKind = vfxKind,
        abilityName = abilityName,
        isBlockingOrParrying = effectiveGuard,
        hdRangerAnimState = hdRangerAnimState,
        hdStateKeyOverride = hdStateKeyOverride,
        idleWave = idleWave,
        atlasAvailableChecker = { drawableRes ->
            HdSpriteAtlasStore.loadAtlas(drawableRes)?.also { loadedHdAtlasBitmap = it } != null
        },
    )
    val hdAnimPkg = renderPlan.hdAnimPkg
    val hdResolvedState = renderPlan.hdResolvedState
    val hdSequence = renderPlan.hdSequence
    val hdAtlasBitmap = loadedHdAtlasBitmap
    val legacyFrame = renderPlan.resolvedLegacyFrame

    val characterScaleMultiplier = ApprovedRangerArtworkRegistry.scaleForRanger(rangerId, suitFormId)
    val effectiveScale = scale * characterScaleMultiplier

    // World footprint matching existing Battle Arena / Detail / Victory / Roster slots cleanly
    val spriteSizePx = 94f * effectiveScale * (if (effectiveHit) 1.05f else 1f)
    val bodyShiftX = ((legacyFrame?.bodyOffsetX ?: 0f) * 1.4f + kinematicSample.bodyShiftXPx * 0.65f) * effectiveScale
    val bodyShiftY = ((legacyFrame?.bodyOffsetY ?: 0f) * 1.0f + kinematicSample.bodyShiftYPx * 0.65f) * effectiveScale
    val spriteCenter = Offset(center.x + bodyShiftX, center.y - 4f * effectiveScale + bodyShiftY)

    // 1. Option B 90s Arcade Backlight Aura behind the sprite
    val bloomColor = when {
        hdRangerAnimState == HdRangerAnimState.MODE_TRANSFORM -> MorphinGold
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
        effectiveVictory || hdRangerAnimState == HdRangerAnimState.MODE_TRANSFORM -> 58f * effectiveScale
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

    // 2. Render HD Multi-Frame Sprite-Sheet Animation Package first (bypassing legacy catalog evaluation),
    //    or fall back to Approved Option B / Legacy Procedural Choreography when no HD atlas is loaded.
    if (renderPlan.mode == RangerBattleRenderMode.HD_SPRITE_SHEET &&
        hdAnimPkg != null &&
        hdSequence != null &&
        hdAtlasBitmap != null
    ) {
        val samplePhase = if (!hdStateKeyOverride.isNullOrBlank() || hdRangerAnimState != null) {
            idleWave
        } else if (effectiveAttacking) {
            kinematicSample.mappedSheetPhase
        } else {
            idleWave
        }
        val sample = HdSpriteAnimController.sampleNormalized(hdSequence, samplePhase)
        val (hdScaleX, hdScaleY) = HdSpriteAnimationRegistry.resolveRangerDrawScale(hdAnimPkg)
        val hdDrawWidthPx = spriteSizePx * hdScaleX
        val hdDrawHeightPx = spriteSizePx * hdScaleY
        // Ground-pinned alignment keeps feet locked cleanly onto combat/pedestal floor line
        val groundCenter = Offset(
            x = center.x + (if (isDodgingOrEvading || effectiveGuard) kinematicSample.bodyShiftXPx * effectiveScale else 0f),
            y = center.y + spriteSizePx * 0.43f + (if (isDodgingOrEvading) kinematicSample.bodyShiftYPx * effectiveScale else 0f),
        )
        if (isDodgingOrEvading) {
            // Crisp arcade speed-afterimage ghost behind evading Ranger
            drawHdAnimatedSpriteFrame(
                atlasBitmap = hdAtlasBitmap,
                pkg = hdAnimPkg,
                sample = sample,
                groundCenter = Offset(groundCenter.x + 12f * effectiveScale, groundCenter.y),
                drawWidthPx = hdDrawWidthPx,
                drawHeightPx = hdDrawHeightPx,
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
            drawWidthPx = hdDrawWidthPx,
            drawHeightPx = hdDrawHeightPx,
            alpha = (if (effectiveDefeat) 0.86f else 1f) * alpha,
            colorFilter = hdFilter,
            flipHorizontal = flipHorizontal,
        )
        val isMachineDagger = MmprGreenWeaponOverlay.isMachineDragonDaggerEquipped(
            entityId = hdAnimPkg.entityId,
            equippedAlternateWeaponId = equippedAlternateWeaponId,
        )
        if (isMachineDagger) {
            val machineDaggerBitmap = ApprovedRangerBitmapStore.loadDrawable(
                com.example.R.drawable.img_weapon_machine_mmpr_green_option_b,
            )
            if (machineDaggerBitmap != null) {
                drawMmprGreenMachineDragonDaggerOverlay(
                    weaponBitmap = machineDaggerBitmap,
                    pkg = hdAnimPkg,
                    sample = sample,
                    groundCenter = groundCenter,
                    drawWidthPx = hdDrawWidthPx,
                    drawHeightPx = hdDrawHeightPx,
                    alpha = (if (effectiveDefeat) 0.86f else 1f) * alpha,
                    colorFilter = hdFilter,
                    flipHorizontal = flipHorizontal,
                )
            }
        }
        drawHdSpriteVfxCue(
            sample = sample,
            pkg = hdAnimPkg,
            groundCenter = groundCenter,
            drawWidthPx = hdDrawWidthPx,
            drawHeightPx = hdDrawHeightPx,
            primaryColor = if (isMachineDagger) Color(0xFFE11D48) else basePalette.weaponGlow,
            accentColor = if (isMachineDagger) Color(0xFFF59E0B) else MorphinGold,
            flipHorizontal = flipHorizontal,
            equippedAlternateWeaponId = equippedAlternateWeaponId,
        )
    } else {
        val sheet = renderPlan.resolvedLegacySheet ?: RangerAnimationCatalog.spriteSheetFor(rangerId)
        val profile = sheet.profile
        val resolvedVictoryVariant = victoryPoseVariant ?: profile.victoryPoseVariant
        val frame = legacyFrame ?: RangerAnimationCatalog.resolveFrame(sheet, resolvedCategory, idleWave)
        val flutterFrame = ((idleWave * 3f).toInt()).coerceIn(0, 2)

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
        val approvedBitmap = fallbackStaticRes?.let {
            ApprovedRangerBitmapStore.loadDrawable(it)
        }

        if (approvedBitmap != null) {
            val isMoving = resolvedCategory == RangerAnimCategory.MOVEMENT
            val optionBProfile = OptionBChoreographyRenderer.resolveProfile(
                rangerId = rangerId,
                suitFormId = suitFormId,
                equippedAlternateWeaponId = equippedAlternateWeaponId,
            )
        val optionBPhase = if (hdRangerAnimState != null) {
            idleWave
        } else if (effectiveAttacking || effectiveGuard) {
            attackProgress
        } else {
            idleWave
        }
        val optionBMotion = OptionBChoreographyRenderer.computeMotionFrame(
            state = hdResolvedState,
            phase = optionBPhase,
            profile = optionBProfile,
            victoryVariant = resolvedVictoryVariant,
        )
        val optionBWeaponRes = if (
            rangerId == "lost_galaxy_magna_defender" &&
            (hdResolvedState == HdRangerAnimState.BASIC_GRID_ATTACK ||
                hdResolvedState == HdRangerAnimState.WEAPON_ATTACK ||
                hdResolvedState == HdRangerAnimState.COMBO_SEQUENCE)
        ) {
            com.example.R.drawable.img_weapon_lost_galaxy_magna_defender_sword_option_b
        } else {
            approvedSpec?.weaponDrawableRes
        }
        val optionBWeaponBitmap = optionBWeaponRes?.let {
            ApprovedRangerBitmapStore.loadDrawable(it)
        }
        val victoryBob = if (effectiveVictory) (frame.bodyOffsetY * 0.020f) else 0f
        val victoryTilt = if (effectiveVictory) {
            optionBMotion.tiltDeg + frame.bodyOffsetY * -0.9f
        } else 0f
        val animScaleX = when {
            isMoving -> 1.02f + (frame.bodyOffsetY * -0.02f)
            effectiveVictory -> optionBMotion.scaleX - victoryBob
            effectiveDefeat -> optionBMotion.scaleX
            else -> optionBMotion.scaleX
        }
        val animScaleY = when {
            isMoving -> 0.99f + (frame.bodyOffsetY * 0.024f)
            effectiveVictory -> optionBMotion.scaleY + victoryBob
            effectiveDefeat -> optionBMotion.scaleY
            else -> optionBMotion.scaleY
        }
        val animRotationDeg = when {
            isMoving -> 4.5f + frame.torsoLeanPx * 2.5f
            effectiveVictory -> victoryTilt
            effectiveSelected -> optionBMotion.tiltDeg + 2.5f * frame.bodyOffsetX
            else -> optionBMotion.tiltDeg
        }
        val assetFilter = when {
            effectiveHit -> ColorFilter.tint(Color.White.copy(alpha = 0.55f), BlendMode.SrcAtop)
            effectiveGuard -> ColorFilter.tint(CyberCyan.copy(alpha = 0.24f), BlendMode.SrcAtop)
            effectiveDefeat -> ApprovedRangerBitmapStore.lockedDesaturationFilter
            else -> null
        }
        val assetAlpha = (if (effectiveDefeat) 0.72f else 1f) * alpha
        // Canonical presented width (0.690f) & height (0.758f) anchored uniformly across all Rangers & Suit Forms
        val targetCharacterWidthPx = spriteSizePx * ApprovedRangerArtworkRegistry.CANONICAL_RANGER_WIDTH_FRACTION
        val targetCharacterHeightPx = spriteSizePx * ApprovedRangerArtworkRegistry.CANONICAL_RANGER_HEIGHT_FRACTION
        val spriteBounds = approvedSpec?.spriteDrawableRes?.let {
            ApprovedRangerArtworkRegistry.spriteBoundsFor(it)
        } ?: ApprovedRangerArtworkRegistry.OpaqueSpriteBounds(
            heightFraction = 0.94f,
            bottomFraction = 0.97f,
            centerXFraction = 0.50f,
            widthFraction = 0.85f,
        )
        val approvedDrawWidthPx = targetCharacterWidthPx / spriteBounds.widthFraction.coerceIn(0.55f, 1.0f)
        val approvedDrawHeightPx = targetCharacterHeightPx / spriteBounds.heightFraction.coerceIn(0.65f, 1.0f)
        val choreoShiftX = (if (flipHorizontal) -optionBMotion.offsetX else optionBMotion.offsetX) * effectiveScale * 0.55f
        val choreoShiftY = optionBMotion.offsetY * effectiveScale * 0.55f
        val shiftedAnchorX = center.x + bodyShiftX + choreoShiftX
        val groundLineY = center.y + spriteSizePx * 0.43f + bodyShiftY + choreoShiftY
        val drawCenterX = shiftedAnchorX - (spriteBounds.centerXFraction - 0.5f) * approvedDrawWidthPx
        val drawCenterY = groundLineY - (spriteBounds.bottomFraction - 0.5f) * approvedDrawHeightPx
        val footPivot = Offset(shiftedAnchorX, groundLineY)
        val boundsCenterOffsetY = (spriteBounds.bottomFraction - spriteBounds.heightFraction * 0.5f - 0.5f) * approvedDrawHeightPx
        if (isDodgingOrEvading) {
            drawApprovedPixelAsset(
                bitmap = approvedBitmap,
                centerX = drawCenterX + 14f * effectiveScale,
                centerY = drawCenterY + 3f * effectiveScale,
                drawWidthPx = approvedDrawWidthPx,
                drawHeightPx = approvedDrawHeightPx,
                alpha = 0.32f * assetAlpha,
                colorFilter = ColorFilter.tint(CyberCyan.copy(alpha = 0.65f), BlendMode.SrcAtop),
            )
        }
        with(OptionBChoreographyRenderer) {
            drawChoreographyOverlaysAndAfterimages(
                bitmap = approvedBitmap,
                weaponBitmap = optionBWeaponBitmap,
                motion = optionBMotion,
                profile = optionBProfile,
                drawCenterX = drawCenterX,
                drawCenterY = drawCenterY,
                drawWidthPx = approvedDrawWidthPx,
                drawHeightPx = approvedDrawHeightPx,
                footPivot = footPivot,
                spriteBoundsCenterOffsetY = boundsCenterOffsetY,
                primaryColor = basePalette.weaponGlow,
                accentColor = MorphinGold,
                phase = optionBPhase,
                alpha = assetAlpha,
                flipHorizontal = flipHorizontal,
                drawAfterimagesOnly = true,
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
                drawWidthPx = approvedDrawWidthPx,
                drawHeightPx = approvedDrawHeightPx,
                alpha = assetAlpha,
                colorFilter = assetFilter,
            )
        }
        if (!effectiveDefeat) {
            with(OptionBChoreographyRenderer) {
                drawChoreographyOverlaysAndAfterimages(
                    bitmap = approvedBitmap,
                    weaponBitmap = optionBWeaponBitmap,
                    motion = optionBMotion,
                    profile = optionBProfile,
                    drawCenterX = drawCenterX,
                    drawCenterY = drawCenterY,
                    drawWidthPx = approvedDrawWidthPx,
                    drawHeightPx = approvedDrawHeightPx,
                    footPivot = footPivot,
                    spriteBoundsCenterOffsetY = boundsCenterOffsetY,
                    primaryColor = basePalette.weaponGlow,
                    accentColor = MorphinGold,
                    phase = optionBPhase,
                    alpha = assetAlpha,
                    flipHorizontal = flipHorizontal,
                    drawAfterimagesOnly = false,
                )
            }
        }
        } else {
            val optionBProfile = OptionBChoreographyRenderer.resolveProfile(
                rangerId = rangerId,
                suitFormId = suitFormId,
                equippedAlternateWeaponId = equippedAlternateWeaponId,
            )
            val optionBPhase = if (hdRangerAnimState != null) {
                idleWave
            } else if (effectiveAttacking || effectiveGuard) {
                attackProgress
            } else {
                idleWave
            }
            val optionBMotion = OptionBChoreographyRenderer.computeMotionFrame(
                state = hdResolvedState,
                phase = optionBPhase,
                profile = optionBProfile,
                victoryVariant = resolvedVictoryVariant,
            )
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

            // Normalize procedural 96x96 Option B sprite height AND width using measured resting opaque
            // bounds so every procedurally drawn Suit Form matches Tier B/C Rangers uniformly.
            val procBounds = resolveProceduralIdleBounds(spec)
            val targetCharacterWidthPx = spriteSizePx * ApprovedRangerArtworkRegistry.CANONICAL_RANGER_WIDTH_FRACTION
            val targetCharacterHeightPx = spriteSizePx * ApprovedRangerArtworkRegistry.CANONICAL_RANGER_HEIGHT_FRACTION
            val proceduralDrawWidthPx = targetCharacterWidthPx / procBounds.widthFraction.coerceIn(0.45f, 1.0f)
            val proceduralDrawHeightPx = targetCharacterHeightPx / procBounds.heightFraction.coerceIn(0.55f, 1.0f)
            val choreoShiftX = (if (flipHorizontal) -optionBMotion.offsetX else optionBMotion.offsetX) * effectiveScale * 0.45f
            val choreoShiftY = optionBMotion.offsetY * effectiveScale * 0.45f
            val shiftedAnchorX = center.x + bodyShiftX + choreoShiftX
            val groundLineY = center.y + spriteSizePx * 0.43f + bodyShiftY + choreoShiftY
            val drawCenter = Offset(
                x = shiftedAnchorX - (procBounds.centerXFraction - 0.5f) * proceduralDrawWidthPx,
                y = groundLineY - (procBounds.bottomFraction - 0.5f) * proceduralDrawHeightPx,
            )
            val footPivot = Offset(shiftedAnchorX, groundLineY)
            val boundsCenterOffsetY = (procBounds.bottomFraction - procBounds.heightFraction * 0.5f - 0.5f) * proceduralDrawHeightPx
            withTransform({
                if (flipHorizontal) {
                    scale(scaleX = -1f, scaleY = 1f, pivot = footPivot)
                }
                if (hdResolvedState == HdRangerAnimState.MODE_TRANSFORM || hdResolvedState == HdRangerAnimState.BLOCK_REACTION) {
                    rotate(degrees = optionBMotion.tiltDeg * 0.6f, pivot = footPivot)
                    scale(scaleX = optionBMotion.scaleX, scaleY = optionBMotion.scaleY, pivot = footPivot)
                }
            }) {
                drawOptionBPixelBitmap(
                    bitmap = spriteBitmap,
                    center = drawCenter,
                    drawWidthPx = proceduralDrawWidthPx,
                    drawHeightPx = proceduralDrawHeightPx,
                    alpha = alpha,
                )
            }
            if (!effectiveDefeat) {
                with(OptionBChoreographyRenderer) {
                    drawChoreographyOverlaysAndAfterimages(
                        bitmap = null,
                        weaponBitmap = null,
                        motion = optionBMotion,
                        profile = optionBProfile,
                        drawCenterX = drawCenter.x,
                        drawCenterY = drawCenter.y,
                        drawWidthPx = proceduralDrawWidthPx,
                        drawHeightPx = proceduralDrawHeightPx,
                        footPivot = footPivot,
                        spriteBoundsCenterOffsetY = boundsCenterOffsetY,
                        primaryColor = basePalette.weaponGlow,
                        accentColor = MorphinGold,
                        phase = optionBPhase,
                        alpha = alpha,
                        flipHorizontal = flipHorizontal,
                        drawAfterimagesOnly = false,
                    )
                }
            }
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
    val hdPkg = remember(rangerId, suitFormId, equippedAlternateWeaponId) {
        HdSpriteAnimationRegistry.resolveRangerPackage(rangerId, suitFormId, equippedAlternateWeaponId)
    }
    val sheet = remember(rangerId, hdPkg) {
        if (hdPkg == null) RangerAnimationCatalog.spriteSheetFor(rangerId) else null
    }
    val optionBProfile = remember(rangerId, suitFormId, equippedAlternateWeaponId) {
        OptionBChoreographyRenderer.resolveProfile(rangerId, suitFormId, equippedAlternateWeaponId)
    }
    val hasModeChange = remember(rangerId) {
        com.example.model.RangerModeChangeCatalog.specFor(rangerId) != null
    }
    val cycleMs = remember(rangerId, suitFormId, equippedAlternateWeaponId, animCategory, hdRangerAnimState, optionBProfile) {
        val mappedState = hdRangerAnimState ?: HdSpriteAnimationRegistry.resolveRangerState(
            category = animCategory,
            pose = Hd2dRangerAnimPose.IDLE,
            isActing = animCategory == RangerAnimCategory.SELECTION,
            isAttacking = animCategory == RangerAnimCategory.BASIC_ATTACK ||
                animCategory == RangerAnimCategory.WEAPON_ATTACK ||
                animCategory == RangerAnimCategory.SIGNATURE_ATTACK,
            isHit = animCategory == RangerAnimCategory.DAMAGE_REACTION,
            isBlockingOrParrying = animCategory == RangerAnimCategory.DEFENSIVE_REACTION,
            rangerId = rangerId,
            suitFormId = suitFormId,
        )
        if (hdPkg != null) {
            hdPkg.sequenceFor(mappedState).totalDurationMs.coerceIn(550, 2200)
        } else {
            val baseMs = when (mappedState) {
                HdRangerAnimState.BASIC_GRID_ATTACK -> 680
                HdRangerAnimState.WEAPON_ATTACK -> 740
                HdRangerAnimState.UNIQUE_ABILITY -> 880
                HdRangerAnimState.ULTIMATE_ABILITY -> 1060
                HdRangerAnimState.BLOCK_REACTION -> 760
                HdRangerAnimState.COMBO_SEQUENCE -> 980
                HdRangerAnimState.MODE_TRANSFORM -> 1040
                HdRangerAnimState.VICTORY -> 960
                HdRangerAnimState.ENTRANCE -> 980
                HdRangerAnimState.ROLL_CALL -> 1020
                else -> (sheet?.sequences?.get(animCategory)?.totalDurationMs ?: 940)
            }
            (baseMs * optionBProfile.durationScale).roundToInt().coerceIn(520, 1800)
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
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
            HdRangerAnimState.COMBO_SEQUENCE,
            HdRangerAnimState.MODE_TRANSFORM -> RangerAnimCategory.SIGNATURE_ATTACK
            HdRangerAnimState.BLOCK_REACTION -> RangerAnimCategory.DEFENSIVE_REACTION
            HdRangerAnimState.VICTORY,
            HdRangerAnimState.ROLL_CALL -> RangerAnimCategory.VICTORY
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
                    val cycle = previewTapFlourishStates(
                        rangerId = rangerId,
                        suitFormId = suitFormId,
                        hasModeChange = hasModeChange,
                    )
                    val chosenState = cycle[flourishCycleIdx % cycle.size]
                    flourishCycleIdx++
                    activeFlourishHdState = chosenState
                    playingSelectionFlourish = true
                    selectionAnim.snapTo(0f)
                    val duration = if (hdPkg != null) {
                        hdPkg.sequenceFor(chosenState).totalDurationMs
                    } else {
                        val baseMs = when (chosenState) {
                            HdRangerAnimState.BASIC_GRID_ATTACK -> 680
                            HdRangerAnimState.WEAPON_ATTACK -> 740
                            HdRangerAnimState.UNIQUE_ABILITY -> 880
                            HdRangerAnimState.ULTIMATE_ABILITY -> 1060
                            HdRangerAnimState.BLOCK_REACTION -> 760
                            HdRangerAnimState.COMBO_SEQUENCE -> 980
                            HdRangerAnimState.MODE_TRANSFORM -> 1040
                            HdRangerAnimState.ENTRANCE -> 980
                            HdRangerAnimState.ROLL_CALL -> 1020
                            HdRangerAnimState.VICTORY -> 960
                            else -> 760
                        }
                        (baseMs * optionBProfile.durationScale).roundToInt().coerceIn(520, 1500)
                    }
                    selectionAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = duration, easing = LinearEasing),
                    )
                    playingSelectionFlourish = false
                    activeFlourishHdState = null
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
            val pedestalTopY = cy + 94f * pedestalScale * 0.43f - 9.4f * scale
            drawOval(
                color = spec.palette.bloomAccent.copy(alpha = 0.36f),
                topLeft = Offset(cx - 34f * pedestalScale, pedestalTopY),
                size = Size(68f * pedestalScale, 13f * pedestalScale),
            )
            drawOval(
                color = MorphinGold.copy(alpha = 0.78f),
                topLeft = Offset(cx - 27f * pedestalScale, pedestalTopY + 2f * scale),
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

/**
 * Authoritative tap-to-flourish cycle for [Hd2dRangerSpritePreview].
 * For Classic MMPR Green (`mmpr_green` without a suit form override), limits hero-banner tap
 * flourishes strictly to approved Phase 3C illustrated attack states so tapping the banner never
 * falls back to unsupported legacy animation sheets. Metallic Green and all other Rangers retain
 * their full existing cycle.
 */
internal fun previewTapFlourishStates(
    rangerId: String,
    suitFormId: String?,
    hasModeChange: Boolean,
): List<HdRangerAnimState> {
    if (rangerId == "mmpr_green" && suitFormId.isNullOrBlank()) {
        return listOf(
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
        )
    }
    return buildList {
        add(HdRangerAnimState.BASIC_GRID_ATTACK)
        add(HdRangerAnimState.WEAPON_ATTACK)
        add(HdRangerAnimState.UNIQUE_ABILITY)
        add(HdRangerAnimState.ULTIMATE_ABILITY)
        add(HdRangerAnimState.BLOCK_REACTION)
        add(HdRangerAnimState.COMBO_SEQUENCE)
        if (hasModeChange) {
            add(HdRangerAnimState.MODE_TRANSFORM)
        }
        add(HdRangerAnimState.ENTRANCE)
        add(HdRangerAnimState.ROLL_CALL)
        add(HdRangerAnimState.VICTORY)
    }
}

