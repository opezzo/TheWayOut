package com.example.ui.hd2d

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.combat.CombatUnit
import com.example.ui.hd2d.anim.HdSpriteAnimController
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdSpriteAtlasStore
import com.example.ui.hd2d.anim.HdZordAnimState
import com.example.ui.hd2d.anim.drawHdAnimatedSpriteFrame
import com.example.ui.hd2d.anim.drawHdSpriteVfxCue
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Canonical visual silhouette classification for all 18 Zords & Megazords.
 * Animal, vehicle, and dinosaur Zords strictly preserve their source-accurate
 * silhouettes and never collapse into generic humanoid robots.
 */
enum class ZordVisualForm {
    ANIMAL,
    VEHICLE,
    DINOSAUR,
    HUMANOID_MECHA,
    COMBINED_MEGAZORD,
}

enum class ZordComponentVisualCategory {
    PROPULSION_WINGS,
    ENGINE_REACTOR,
    CHASSIS_ARMOR,
    WEAPON_SYSTEM,
    OPTICS_SENSOR,
    WHEELS_MOBILITY,
}

fun zordVisualFormFor(zordId: String, formId: String = ""): ZordVisualForm = when (zordId) {
    "zord_white_falcon",
    "zord_crimson_beetle",
    "zord_navy_beetle",
    -> ZordVisualForm.ANIMAL

    "zord_turbo_red_lightning",
    "zord_turbo_mountain_blaster",
    "zord_turbo_desert_thunder",
    "zord_turbo_dune_star",
    "zord_turbo_wind_chaser",
    -> ZordVisualForm.VEHICLE

    "zord_dragonzord",
    -> ZordVisualForm.DINOSAUR

    "zord_tor_shuttle" -> if (formId.equals("battle", ignoreCase = true) || formId.equals("warrior", ignoreCase = true)) {
        ZordVisualForm.COMBINED_MEGAZORD
    } else {
        ZordVisualForm.DINOSAUR
    }

    "zord_artillatron" -> if (formId.equals("warrior", ignoreCase = true) || formId.equals("battle", ignoreCase = true)) {
        ZordVisualForm.COMBINED_MEGAZORD
    } else {
        ZordVisualForm.VEHICLE
    }

    "zord_pyramidas" -> if (formId.equals("warrior", ignoreCase = true)) {
        ZordVisualForm.COMBINED_MEGAZORD
    } else {
        ZordVisualForm.VEHICLE
    }

    "zord_max_solarzord" -> if (formId.equals("warrior", ignoreCase = true) || formId.equals("battle", ignoreCase = true)) {
        ZordVisualForm.COMBINED_MEGAZORD
    } else {
        ZordVisualForm.VEHICLE
    }

    "zord_robo_racer" -> if (formId.equals("cruiser", ignoreCase = true)) {
        ZordVisualForm.VEHICLE
    } else {
        ZordVisualForm.HUMANOID_MECHA
    }

    "zord_samurai_star" -> if (formId.equals("battle", ignoreCase = true)) {
        ZordVisualForm.HUMANOID_MECHA
    } else {
        ZordVisualForm.VEHICLE
    }

    "zord_red_dragon_thunder" -> if (formId.equals("robot", ignoreCase = true)) {
        ZordVisualForm.HUMANOID_MECHA
    } else {
        ZordVisualForm.DINOSAUR
    }

    "zord_astro_megazord" -> if (formId.equals("megaship", ignoreCase = true) || formId.equals("ship", ignoreCase = true)) {
        ZordVisualForm.VEHICLE
    } else {
        ZordVisualForm.COMBINED_MEGAZORD
    }

    "zord_condor_galactazord" -> ZordVisualForm.ANIMAL

    "zord_stratoforce_megazord" -> when {
        formId.equals("aircraft", ignoreCase = true) -> ZordVisualForm.VEHICLE
        formId.equals("beast", ignoreCase = true) -> ZordVisualForm.ANIMAL
        else -> ZordVisualForm.COMBINED_MEGAZORD
    }

    "zord_solaris_titan" -> if (formId.equals("vehicle", ignoreCase = true) || formId.equals("train", ignoreCase = true)) {
        ZordVisualForm.VEHICLE
    } else {
        ZordVisualForm.COMBINED_MEGAZORD
    }

    "zord_mega_winger" -> if (formId.equals("ship", ignoreCase = true) || formId.equals("fighter", ignoreCase = true)) {
        ZordVisualForm.VEHICLE
    } else {
        ZordVisualForm.COMBINED_MEGAZORD
    }

    "zord_super_zeo_1",
    "zord_super_zeo_2",
    "zord_super_zeo_3",
    "zord_super_zeo_4",
    "zord_super_zeo_5",
    -> ZordVisualForm.HUMANOID_MECHA

    "zord_white_tiger_megazord" -> if (
        formId.equals("warrior", ignoreCase = true) ||
        com.example.model.SpecialOpsWeaponCatalog.isBlackTigerWarriorFormId(formId)
    ) {
        ZordVisualForm.COMBINED_MEGAZORD
    } else {
        ZordVisualForm.ANIMAL
    }

    "zord_dino_megazord",
    "zord_dragonzord_battle_mode",
    "zord_thundersaurus",
    "zord_delta_squad",
    "zord_shogun_megazord",
    "zord_turbo_megazord",
    "zord_super_zeo_megazord",
    "zord_auric_giant",
    "zord_ninjor_battle_mode",
    "combo_mega_dragonzord",
    "combo_shogun_megafalconzord",
    "combo_ninja_thunder_megazord",
    "combo_super_zeo_megazord",
    -> ZordVisualForm.COMBINED_MEGAZORD

    "zord_torozord" -> if (
        formId.equals("torozord", ignoreCase = true) ||
        formId.equals("bull", ignoreCase = true) ||
        formId.equals("mounted", ignoreCase = true)
    ) {
        ZordVisualForm.ANIMAL
    } else {
        ZordVisualForm.COMBINED_MEGAZORD
    }

    else -> ZordVisualForm.COMBINED_MEGAZORD
}

internal fun resolveZordSpriteFallbackState(
    zordId: String,
    hdZordAnimState: HdZordAnimState? = null,
    isHit: Boolean = false,
    isAttacking: Boolean = false,
    isMoving: Boolean = false,
    isStaggered: Boolean = false,
    isBracing: Boolean = false,
    isVictory: Boolean = false,
    isDefeat: Boolean = false,
    inCombat: Boolean = false,
): HdZordAnimState = hdZordAnimState ?: HdSpriteAnimationRegistry.resolveZordState(
    isHit = isHit,
    isAttacking = isAttacking,
    isMoving = isMoving,
    isStaggered = isStaggered,
    isBracing = isBracing,
    isVictory = isVictory,
    isDefeat = isDefeat,
    inCombat = inCombat,
    zordId = zordId,
)

/**
 * Master HD-2D Zord & Megazord sprite renderer shared across combat, collection portraits,
 * hangar inspection cards, combination previews, events, and battle tower dossiers.
 */
fun DrawScope.drawHd2dZordSprite(
    center: Offset,
    zordId: String,
    primaryColor: Color,
    accentColor: Color,
    isHit: Boolean = false,
    isAttacking: Boolean = false,
    idleWave: Float = 0.5f,
    scale: Float = 1f,
    isStaggered: Boolean = false,
    isBracing: Boolean = false,
    formId: String = "",
    hdZordAnimState: HdZordAnimState? = null,
    flipHorizontal: Boolean = false,
    alpha: Float = 1f,
    isMoving: Boolean = false,
    isVictory: Boolean = false,
    isDefeat: Boolean = false,
    inCombat: Boolean = false,
) {
    val staggerJitter = if (isStaggered) ((idleWave - 0.5f) * 6f * scale) else 0f
    val isCombinedMegazord = zordVisualFormFor(zordId, formId) == ZordVisualForm.COMBINED_MEGAZORD
    val megazordBoost = if (isCombinedMegazord) 1.09f else 1.0f
    val s = scale * megazordBoost * (if (isHit) 1.04f else 1f)
    val c = Offset(center.x + staggerJitter, center.y)

    // Subtle volumetric reactor/thruster bloom behind every HD-2D mecha
    val auraAlpha = if (isStaggered) 0.10f else (0.20f + idleWave * 0.12f)
    val auraColor = if (isHit) Color.White else accentColor
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(auraColor.copy(alpha = auraAlpha), Color.Transparent),
            center = Offset(c.x, c.y - 12f * s),
            radius = 74f * s,
        ),
        radius = 74f * s,
        center = Offset(c.x, c.y - 12f * s),
    )

    // 1. Render HD Multi-Frame Mechanical Zord Sprite-Sheet Package when registered (prototype: Dragonzord)
    val hdZordPkg = HdSpriteAnimationRegistry.resolveZordPackage(zordId, formId)
    val hdZordResolvedState = if (hdZordPkg != null) {
        resolveZordSpriteFallbackState(
            zordId = zordId,
            hdZordAnimState = hdZordAnimState,
            isHit = isHit,
            isAttacking = isAttacking,
            isMoving = isMoving,
            isStaggered = isStaggered,
            isBracing = isBracing,
            isVictory = isVictory,
            isDefeat = isDefeat,
            inCombat = inCombat,
        )
    } else {
        null
    }
    val hdZordSequence = if (hdZordPkg != null && hdZordResolvedState != null) {
        hdZordPkg.sequenceFor(hdZordResolvedState)
    } else {
        null
    }
    val hdZordAtlasBitmap = hdZordSequence?.let { HdSpriteAtlasStore.loadAtlas(it.atlas.drawableRes) }

    val approvedZordSpec = OverhaulPipelineCatalog.resolveForZord(zordId, formId)
    val approvedZordBitmap = if (hdZordAtlasBitmap == null) {
        approvedZordSpec?.spriteDrawableRes?.let {
            ApprovedRangerBitmapStore.loadDrawable(it)
        }
    } else {
        null
    }
    val isTorozordBullForm = formId.equals("torozord", ignoreCase = true) || formId.equals("bull", ignoreCase = true)
    val isTorozordMountedForm = formId.equals("mounted", ignoreCase = true)
    val torozordAttackWeaponRes = if (zordId == "zord_torozord" && !isTorozordBullForm) {
        if (isTorozordMountedForm) {
            when (hdZordResolvedState) {
                HdZordAnimState.TAIL_ATTACK,
                HdZordAnimState.SPECIAL_ATTACK,
                HdZordAnimState.DRILL_ATTACK,
                -> com.example.R.drawable.img_weapon_zord_torozord_sword_option_b
                else -> null
            }
        } else {
            when (hdZordResolvedState) {
                HdZordAnimState.TAIL_ATTACK -> com.example.R.drawable.img_weapon_zord_torozord_sword_option_b
                HdZordAnimState.SPECIAL_ATTACK,
                HdZordAnimState.DRILL_ATTACK,
                -> com.example.R.drawable.img_weapon_zord_torozord_axe_option_b
                else -> null
            }
        }
    } else {
        null
    }
    val torozordAttackWeaponBitmap = torozordAttackWeaponRes?.let {
        ApprovedRangerBitmapStore.loadDrawable(it)
    }

    if (hdZordPkg != null && hdZordSequence != null && hdZordAtlasBitmap != null) {
        val sample = HdSpriteAnimController.sampleNormalized(hdZordSequence, idleWave)
        val ruleSpan = approvedZordSpec?.let {
            it.scaleRule.baseReferenceSpanPx * it.scaleRule.displayScaleMultiplier
        } ?: (136f * hdZordPkg.pivot.referenceScale)
        val drawSize = ruleSpan * s
        val groundCenter = Offset(
            x = c.x,
            y = c.y + drawSize * 0.35f,
        )
        val isLockedPreview = primaryColor == Color(0xFF525A6B)
        val isDefeatState = hdZordResolvedState == HdZordAnimState.DEFEAT_SHUTDOWN
        val zordFilter = when {
            isHit -> ColorFilter.tint(Color.White.copy(alpha = 0.65f), BlendMode.SrcAtop)
            isLockedPreview -> ApprovedRangerBitmapStore.lockedDesaturationFilter
            isDefeatState -> ApprovedRangerBitmapStore.lockedDesaturationFilter
            else -> null
        }
        drawHdAnimatedSpriteFrame(
            atlasBitmap = hdZordAtlasBitmap,
            pkg = hdZordPkg,
            sample = sample,
            groundCenter = groundCenter,
            drawWidthPx = drawSize,
            drawHeightPx = drawSize,
            alpha = (if (isLockedPreview) 0.68f else if (isDefeatState) 0.88f else 1f) * alpha,
            colorFilter = zordFilter,
            flipHorizontal = flipHorizontal,
        )
        if (!isLockedPreview && torozordAttackWeaponBitmap != null) {
            val dir = if (flipHorizontal) -1f else 1f
            val swingAngle = (if (hdZordResolvedState == HdZordAnimState.TAIL_ATTACK) -28f else -42f) + idleWave * 74f
            val weaponAnchor = Offset(
                x = groundCenter.x + dir * drawSize * (if (isTorozordMountedForm) 0.14f else 0.24f),
                y = groundCenter.y - drawSize * (if (isTorozordMountedForm) 0.64f else 0.44f),
            )
            val weaponSpan = drawSize * (if (hdZordResolvedState == HdZordAnimState.TAIL_ATTACK) 0.70f else 0.76f)
            withTransform({
                if (flipHorizontal) {
                    scale(scaleX = -1f, scaleY = 1f, pivot = weaponAnchor)
                }
                rotate(degrees = swingAngle, pivot = weaponAnchor)
            }) {
                drawApprovedPixelAsset(
                    bitmap = torozordAttackWeaponBitmap,
                    centerX = weaponAnchor.x,
                    centerY = weaponAnchor.y,
                    drawWidthPx = weaponSpan,
                    drawHeightPx = weaponSpan,
                    alpha = alpha,
                )
            }
        }
        if (!isLockedPreview) {
            drawHdSpriteVfxCue(
                sample = sample,
                pkg = hdZordPkg,
                groundCenter = groundCenter,
                drawWidthPx = drawSize,
                drawHeightPx = drawSize,
                primaryColor = primaryColor,
                accentColor = accentColor,
                flipHorizontal = flipHorizontal,
            )
        }
    } else if (approvedZordBitmap != null) {
        val rule = approvedZordSpec?.scaleRule ?: ZordScaleRule(
            baseReferenceSpanPx = 148f,
            displayScaleMultiplier = 1.06f,
            verticalAnchorOffsetFactor = -0.02f,
        )
        val bobPx = sin(idleWave * PI).toFloat() * 3f * s
        val lungePx = if (isAttacking) 12f * s else 0f
        val drawSize = rule.baseReferenceSpanPx * s * rule.displayScaleMultiplier
        val anchorCenter = Offset(
            x = c.x + lungePx,
            y = c.y + drawSize * rule.verticalAnchorOffsetFactor + bobPx,
        )
        val isLockedPreview = primaryColor == Color(0xFF525A6B)
        val zordFilter = when {
            isHit -> ColorFilter.tint(Color.White.copy(alpha = 0.55f), BlendMode.SrcAtop)
            isLockedPreview -> ApprovedRangerBitmapStore.lockedDesaturationFilter
            else -> null
        }
        val animRot = when {
            isHit -> -6f
            isAttacking -> 5.5f
            isStaggered -> -4f
            else -> (idleWave - 0.5f) * 1.6f
        }
        val animScaleX = if (isAttacking) 1.06f else 1f
        val animScaleY = if (isAttacking) 0.97f else 1f
        withTransform({
            rotate(degrees = animRot, pivot = anchorCenter)
            scale(scaleX = animScaleX, scaleY = animScaleY, pivot = anchorCenter)
        }) {
            drawApprovedPixelAsset(
                bitmap = approvedZordBitmap,
                centerX = anchorCenter.x,
                centerY = anchorCenter.y,
                drawWidthPx = drawSize,
                drawHeightPx = drawSize,
                alpha = (if (isLockedPreview) 0.68f else 1f) * alpha,
                colorFilter = zordFilter,
            )
            if (!isLockedPreview && torozordAttackWeaponBitmap != null) {
                val dir = if (flipHorizontal) -1f else 1f
                val swingAngle = (if (hdZordResolvedState == HdZordAnimState.TAIL_ATTACK) -28f else -42f) + idleWave * 74f
                val weaponAnchor = Offset(
                    x = anchorCenter.x + dir * drawSize * 0.24f,
                    y = anchorCenter.y - drawSize * 0.06f,
                )
                val weaponSpan = drawSize * (if (hdZordResolvedState == HdZordAnimState.TAIL_ATTACK) 0.70f else 0.76f)
                withTransform({
                    if (flipHorizontal) {
                        scale(scaleX = -1f, scaleY = 1f, pivot = weaponAnchor)
                    }
                    rotate(degrees = swingAngle, pivot = weaponAnchor)
                }) {
                    drawApprovedPixelAsset(
                        bitmap = torozordAttackWeaponBitmap,
                        centerX = weaponAnchor.x,
                        centerY = weaponAnchor.y,
                        drawWidthPx = weaponSpan,
                        drawHeightPx = weaponSpan,
                        alpha = alpha,
                    )
                }
            }
        }
    } else {
        when (zordId) {
            // --- ANIMAL ZORDS ---
            "zord_white_falcon" -> drawWhiteFalconZord(c, isHit, isAttacking, idleWave, s)
            "zord_crimson_beetle" -> drawCrimsonBeetleZord(c, isHit, isAttacking, idleWave, s)
            "zord_navy_beetle" -> drawNavyBeetleZord(c, isHit, isAttacking, idleWave, s)

            // --- TURBO VEHICLE ZORDS ---
            "zord_turbo_red_lightning" -> drawTurboRedLightningZord(c, isHit, isAttacking, idleWave, s)
            "zord_turbo_mountain_blaster" -> drawTurboMountainBlasterZord(c, isHit, isAttacking, idleWave, s)
            "zord_turbo_desert_thunder" -> drawTurboDesertThunderZord(c, isHit, isAttacking, idleWave, s)
            "zord_turbo_dune_star" -> drawTurboDuneStarZord(c, isHit, isAttacking, idleWave, s)
            "zord_turbo_wind_chaser" -> drawTurboWindChaserZord(c, isHit, isAttacking, idleWave, s)

            // --- DINOSAUR & SPECIALIZED TRANSFORMABLE ZORDS ---
            "zord_dragonzord" -> drawDragonzordSprite(c, isHit, isAttacking, idleWave, s)
            "zord_tor_shuttle" -> drawTorShuttleZord(c, isHit, isAttacking, idleWave, s, formId)
            "zord_robo_racer" -> if (formId.equals("cruiser", ignoreCase = true)) {
                drawRoboRacerCruiserForm(c, isHit, isAttacking, idleWave, s)
            } else {
                drawRoboRacerZord(c, isHit, isAttacking, idleWave, s, isBracing)
            }
            "zord_samurai_star" -> if (formId.equals("battle", ignoreCase = true)) {
                drawSamuraiStarBattleZord(c, isHit, isAttacking, idleWave, s, isBracing)
            } else {
                drawSamuraiStarChopperZord(c, isHit, isAttacking, idleWave, s)
            }

            // --- COMBINED MEGAZORDS & RANK-100 COMBINATIONS ---
            "zord_turbo_megazord" -> drawTurboMegazordSprite(c, isHit, isAttacking, idleWave, s, isBracing)
            "zord_dino_megazord" -> drawDinoMegazordSprite(c, isHit, isAttacking, idleWave, s, isCombined = false, isBracing = isBracing)
            "zord_dragonzord_battle_mode" -> drawDinoMegazordSprite(c, isHit, isAttacking, idleWave, s, isCombined = true, isBracing = isBracing)
            "combo_mega_dragonzord" -> drawDinoMegazordSprite(c, isHit, isAttacking, idleWave, s, isCombined = true, isBracing = isBracing)
            "zord_thundersaurus" -> drawThundersaurusSprite(c, isHit, isAttacking, idleWave, s)
            "zord_delta_squad" -> drawDeltaSquadMegazordSprite(c, isHit, isAttacking, idleWave, s, isBracing)
            "zord_solaris_titan" -> drawSolarisTitanMegazordSprite(c, isHit, isAttacking, idleWave, s)
            "zord_shogun_megazord" -> drawShogunMegazordSprite(c, isHit, isAttacking, idleWave, s, withFalcon = false)
            "zord_white_tiger_megazord" -> drawWhiteTigerMegazordSprite(
                c = c,
                isHit = isHit,
                isAttacking = isAttacking,
                idleWave = idleWave,
                s = s,
                isBlackForm = com.example.model.SpecialOpsWeaponCatalog.isBlackTigerFormId(formId),
            )
            "combo_shogun_megafalconzord" -> drawShogunMegazordSprite(c, isHit, isAttacking, idleWave, s, withFalcon = true)
            "combo_ninja_thunder_megazord" -> drawThunderNinjaMegazordSprite(c, isHit, isAttacking, idleWave, s)
            "zord_astro_megazord" -> if (formId.equals("megaship", ignoreCase = true) || formId.equals("ship", ignoreCase = true)) {
                drawAstroMegashipSprite(c, isHit, isAttacking, idleWave, s)
            } else {
                drawAstroMegazordSprite(c, isHit, isAttacking, idleWave, s, isBracing)
            }
            "zord_condor_galactazord" -> if (formId.equals("beast", ignoreCase = true)) {
                drawCondorGalactabeastSprite(c, isHit, isAttacking, idleWave, s)
            } else {
                drawCondorGalactazordSprite(c, isHit, isAttacking, idleWave, s)
            }
            "zord_stratoforce_megazord" -> when {
                formId.equals("aircraft", ignoreCase = true) -> drawStratoforceGigaWingSquadron(c, isHit, isAttacking, idleWave, s)
                formId.equals("beast", ignoreCase = true) -> drawPhoenixGalactabeastSprite(c, isHit, isAttacking, idleWave, s)
                else -> drawStratoforceMegazordSprite(c, isHit, isAttacking, idleWave, s, isBracing)
            }
            else -> drawDinoMegazordSprite(c, isHit, isAttacking, idleWave, s, isCombined = false, isBracing = isBracing)
        }
    }

    // Option B Classic 90s Arcade Pixel VFX Pass (thruster/reactor glints & attack energy sparks)
    val pxSize = (3.4f * s).coerceAtLeast(2f)
    val pulseOn = idleWave >= 0.45f
    if (!isHit && !isStaggered) {
        // Electric-cyan arcade visor / cockpit sparkle pixel cross
        val glintX = c.x + (if (isCombinedMegazord) 8f else 6f) * s
        val glintY = c.y - (if (isCombinedMegazord) 56f else 34f) * s
        if (pulseOn) {
            drawRect(Color.White, Offset(glintX, glintY), Size(pxSize, pxSize))
            drawRect(CyberCyan, Offset(glintX - pxSize, glintY), Size(pxSize, pxSize))
            drawRect(CyberCyan, Offset(glintX + pxSize, glintY), Size(pxSize, pxSize))
            drawRect(CyberCyan, Offset(glintX, glintY - pxSize), Size(pxSize, pxSize))
            drawRect(CyberCyan, Offset(glintX, glintY + pxSize), Size(pxSize, pxSize))
        }
        // Subtle pixel thruster exhaust motes beneath aerial/vehicle/mecha Zords
        val exhaustY = c.y + 42f * s + (idleWave * 6f * s)
        drawRect(accentColor.copy(alpha = 0.72f), Offset(c.x - 24f * s, exhaustY), Size(pxSize, pxSize))
        drawRect(MorphinGold.copy(alpha = 0.68f), Offset(c.x + 20f * s, exhaustY - 2f * s), Size(pxSize, pxSize))
    }

    if (isAttacking) {
        // Bold 90s arcade pixel cleave/cannon impact burst in front of the Zord!
        val bx = c.x + 56f * s
        val by = c.y - 18f * s
        drawRect(Color.White, Offset(bx - pxSize, by - pxSize), Size(pxSize * 2.4f, pxSize * 2.4f))
        drawRect(CyberCyan, Offset(bx + pxSize * 1.4f, by - pxSize * 2.2f), Size(pxSize * 1.6f, pxSize * 1.6f))
        drawRect(MorphinGold, Offset(bx + pxSize * 1.6f, by + pxSize * 1.2f), Size(pxSize * 1.6f, pxSize * 1.6f))
        drawRect(accentColor, Offset(bx - pxSize * 2.4f, by - pxSize * 2.6f), Size(pxSize * 1.4f, pxSize * 1.4f))
    }

    if (isBracing) {
        drawOval(
            color = CyberCyan.copy(alpha = 0.24f),
            topLeft = Offset(c.x - 58f * s, c.y - 68f * s),
            size = Size(116f * s, 124f * s),
            style = Stroke(width = 3.2f * s),
        )
        // Crisp Option B arcade pixel barrier corners
        for (i in 0 until 6) {
            val a = i * (PI / 3.0) + idleWave * 0.5
            val sx = c.x + cos(a).toFloat() * 56f * s
            val sy = c.y - 6f * s + sin(a).toFloat() * 58f * s
            drawRect(Color.White, Offset(sx - pxSize * 0.5f, sy - pxSize * 0.5f), Size(pxSize, pxSize))
        }
    }
}

// ============================================================================================
// 1. PURE ANIMAL ZORDS (FALCON + CRIMSON/NAVY BEETLES)
// ============================================================================================

private fun DrawScope.drawWhiteFalconZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val hoverY = sin(idleWave * PI).toFloat() * 6f * s - (8f * s)
    val wingFlap = sin(idleWave * 2.0 * PI).toFloat() * 7f * s + (if (isAttacking) -10f * s else 0f)
    val whiteHull = if (isHit) Color.White else Color(0xFFF8FAFC)
    val pearlShade = if (isHit) Color.White else Color(0xFFDCE3EE)
    val darkJoint = if (isHit) Color.White else Color(0xFF1E293B)
    val goldTrim = if (isHit) Color.White else MorphinGold
    val crimson = if (isHit) Color.White else RangerCrimson

    // Fanned mechanical tail feathers at rear-bottom
    val tail = Path().apply {
        moveTo(center.x - 10f * s, center.y + 18f * s + hoverY)
        lineTo(center.x - 42f * s, center.y + 46f * s + hoverY)
        lineTo(center.x - 16f * s, center.y + 44f * s + hoverY)
        lineTo(center.x - 2f * s, center.y + 50f * s + hoverY)
        lineTo(center.x + 14f * s, center.y + 42f * s + hoverY)
        lineTo(center.x + 10f * s, center.y + 18f * s + hoverY)
        close()
    }
    drawPath(tail, color = pearlShade)
    drawPath(tail, color = goldTrim, style = Stroke(width = 2f * s))

    // Left swept mechanical pinion wing (multi-feather layered blades)
    val leftWing = Path().apply {
        moveTo(center.x - 12f * s, center.y - 6f * s + hoverY)
        lineTo(center.x - 86f * s, center.y - 54f * s + hoverY + wingFlap)
        lineTo(center.x - 78f * s, center.y - 18f * s + hoverY + wingFlap * 0.7f)
        lineTo(center.x - 66f * s, center.y - 4f * s + hoverY + wingFlap * 0.5f)
        lineTo(center.x - 52f * s, center.y + 8f * s + hoverY)
        lineTo(center.x - 18f * s, center.y + 12f * s + hoverY)
        close()
    }
    drawPath(leftWing, color = whiteHull)
    drawPath(leftWing, color = darkJoint, style = Stroke(width = 2.2f * s))

    // Right swept mechanical pinion wing
    val rightWing = Path().apply {
        moveTo(center.x + 12f * s, center.y - 6f * s + hoverY)
        lineTo(center.x + 86f * s, center.y - 54f * s + hoverY + wingFlap)
        lineTo(center.x + 78f * s, center.y - 18f * s + hoverY + wingFlap * 0.7f)
        lineTo(center.x + 66f * s, center.y - 4f * s + hoverY + wingFlap * 0.5f)
        lineTo(center.x + 52f * s, center.y + 8f * s + hoverY)
        lineTo(center.x + 18f * s, center.y + 12f * s + hoverY)
        close()
    }
    drawPath(rightWing, color = whiteHull)
    drawPath(rightWing, color = darkJoint, style = Stroke(width = 2.2f * s))

    // Iconic red/gold feather missile stripes on both wings
    for (i in 0..2) {
        val frac = 0.38f + i * 0.18f
        drawLine(
            color = if (i == 0) crimson else goldTrim,
            start = Offset(center.x - 24f * s, center.y - 4f * s + hoverY + i * 4f * s),
            end = Offset(center.x - (82f * frac + 12f) * s, center.y - (46f * frac) * s + hoverY + wingFlap * frac),
            strokeWidth = 3.6f * s,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = if (i == 0) crimson else goldTrim,
            start = Offset(center.x + 24f * s, center.y - 4f * s + hoverY + i * 4f * s),
            end = Offset(center.x + (82f * frac + 12f) * s, center.y - (46f * frac) * s + hoverY + wingFlap * frac),
            strokeWidth = 3.6f * s,
            cap = StrokeCap.Round,
        )
    }

    // Wingtip dual-missile pods
    drawRoundRect(
        color = crimson,
        topLeft = Offset(center.x - 86f * s, center.y - 48f * s + hoverY + wingFlap),
        size = Size(14f * s, 9f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
    drawRoundRect(
        color = crimson,
        topLeft = Offset(center.x + 72f * s, center.y - 48f * s + hoverY + wingFlap),
        size = Size(14f * s, 9f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )

    // Sleek Avian Body Fuselage (Horizontal/Aerodynamic — NO humanoid torso or belt!)
    val body = Path().apply {
        moveTo(center.x, center.y - 28f * s + hoverY)
        lineTo(center.x + 22f * s, center.y - 6f * s + hoverY)
        lineTo(center.x + 15f * s, center.y + 24f * s + hoverY)
        lineTo(center.x - 15f * s, center.y + 24f * s + hoverY)
        lineTo(center.x - 22f * s, center.y - 6f * s + hoverY)
        close()
    }
    drawPath(body, color = whiteHull)
    drawPath(body, color = darkJoint, style = Stroke(width = 2.2f * s))

    // Crimson chest badge & gold chest ribs
    drawRoundRect(
        color = crimson,
        topLeft = Offset(center.x - 10f * s, center.y - 10f * s + hoverY),
        size = Size(20f * s, 12f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    drawCircle(color = goldTrim, radius = 4f * s, center = Offset(center.x, center.y - 4f * s + hoverY))

    // Tucked Raptor Golden Talons (Left & Right claws)
    for (side in listOf(-1f, 1f)) {
        val tx = center.x + side * 12f * s
        val ty = center.y + 22f * s + hoverY
        drawLine(goldTrim, Offset(tx, ty), Offset(tx + side * 4f * s, ty + 14f * s), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
        drawLine(goldTrim, Offset(tx + side * 4f * s, ty + 14f * s), Offset(tx + side * 10f * s, ty + 17f * s), strokeWidth = 3f * s, cap = StrokeCap.Round)
    }

    // Mechanical Falcon Head + Sharp Golden Hooked Beak + Visor Crest
    val headCenter = Offset(center.x + 4f * s, center.y - 30f * s + hoverY)
    drawOval(
        color = whiteHull,
        topLeft = Offset(headCenter.x - 15f * s, headCenter.y - 14f * s),
        size = Size(28f * s, 22f * s),
    )
    drawOval(
        color = darkJoint,
        topLeft = Offset(headCenter.x - 15f * s, headCenter.y - 14f * s),
        size = Size(28f * s, 22f * s),
        style = Stroke(width = 2f * s),
    )
    //Swept gold helmet crest feathers
    val crest = Path().apply {
        moveTo(headCenter.x - 6f * s, headCenter.y - 12f * s)
        lineTo(headCenter.x - 20f * s, headCenter.y - 24f * s)
        lineTo(headCenter.x + 4f * s, headCenter.y - 14f * s)
        close()
    }
    drawPath(crest, color = goldTrim)
    // Glowing Amber Falcon Eye
    drawCircle(color = crimson, radius = 3.8f * s, center = Offset(headCenter.x + 5f * s, headCenter.y - 4f * s))
    drawCircle(color = Color(0xFFFFF59D), radius = 1.8f * s, center = Offset(headCenter.x + 5.5f * s, headCenter.y - 4f * s))
    // Curved Golden Beak facing right toward enemy
    val beak = Path().apply {
        moveTo(headCenter.x + 11f * s, headCenter.y - 6f * s)
        lineTo(headCenter.x + 28f * s, headCenter.y - 1f * s)
        lineTo(headCenter.x + 24f * s, headCenter.y + 8f * s)
        lineTo(headCenter.x + 10f * s, headCenter.y + 3f * s)
        close()
    }
    drawPath(beak, color = goldTrim)
    drawPath(beak, color = darkJoint, style = Stroke(width = 1.6f * s))
}

private fun DrawScope.drawCrimsonBeetleZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val bob = sin(idleWave * PI).toFloat() * 2.0f * s
    val lunge = if (isAttacking) 12f * s else 0f
    val crimson = if (isHit) Color.White else Color(0xFFB91C1C)
    val brightRed = if (isHit) Color.White else Color(0xFFDC2626)
    val darkSteel = if (isHit) Color.White else Color(0xFF18181B)
    val treadMetal = if (isHit) Color.White else Color(0xFF3F454F)
    val gold = if (isHit) Color.White else MorphinGold

    // 1. Far-side & Near-side Twin Dorsal Rotary Laser Cannons (angled forward-upward, gold 6-barrel tips)
    listOf(-8f to -4f, 4f to 2f).forEach { (ox, oy) ->
        val pivot = Offset(center.x - (34f + ox) * s + lunge * 0.25f, center.y - (20f + oy) * s + bob)
        val muzzleTip = Offset(center.x + (18f - ox) * s + lunge * 0.45f, center.y - (52f + oy) * s + bob)
        drawLine(
            color = darkSteel,
            start = pivot,
            end = muzzleTip,
            strokeWidth = 11f * s,
            cap = StrokeCap.Butt,
        )
        drawLine(
            color = treadMetal,
            start = pivot,
            end = Offset(
                pivot.x + (muzzleTip.x - pivot.x) * 0.72f,
                pivot.y + (muzzleTip.y - pivot.y) * 0.72f,
            ),
            strokeWidth = 7f * s,
            cap = StrokeCap.Butt,
        )
        // Flared gold rotary muzzle tip
        drawLine(
            color = gold,
            start = Offset(
                pivot.x + (muzzleTip.x - pivot.x) * 0.76f,
                pivot.y + (muzzleTip.y - pivot.y) * 0.76f,
            ),
            end = muzzleTip,
            strokeWidth = 12.5f * s,
            cap = StrokeCap.Butt,
        )
        if (isAttacking) {
            drawCircle(color = CyberCyan, radius = 5.5f * s, center = muzzleTip)
        }
        drawCircle(color = gold, radius = 6.2f * s, center = pivot)
    }

    // 2. Domed Crimson Armored Beetle Carapace with Crisp Metallic Gold Trim & Smoked Cockpit Strip
    val carapace = Path().apply {
        moveTo(center.x - 50f * s, center.y + 12f * s + bob)
        lineTo(center.x - 42f * s, center.y - 24f * s + bob)
        lineTo(center.x - 4f * s, center.y - 29f * s + bob)
        lineTo(center.x + 26f * s + lunge * 0.3f, center.y - 14f * s + bob)
        lineTo(center.x + 22f * s + lunge * 0.3f, center.y + 14f * s + bob)
        close()
    }
    drawPath(carapace, color = crimson)
    drawPath(carapace, color = gold, style = Stroke(width = 2.6f * s))

    // Carapace specular dome & smoked cockpit visor strip
    drawOval(
        color = brightRed,
        topLeft = Offset(center.x - 32f * s, center.y - 22f * s + bob),
        size = Size(38f * s, 16f * s),
    )
    drawRoundRect(
        color = darkSteel,
        topLeft = Offset(center.x - 16f * s, center.y - 27f * s + bob),
        size = Size(32f * s, 7f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
    // Raised gold rear circular crest
    drawCircle(color = gold, radius = 5.0f * s, center = Offset(center.x - 28f * s, center.y - 23f * s + bob))

    // 3. Matte-Black Beetle Head Housing, Trapezoidal Gold Cheek Vent & Under-Chin Gold Blasters
    val head = Path().apply {
        moveTo(center.x + 14f * s + lunge * 0.35f, center.y - 17f * s + bob)
        lineTo(center.x + 38f * s + lunge * 0.45f, center.y - 8f * s + bob)
        lineTo(center.x + 38f * s + lunge * 0.45f, center.y + 14f * s + bob)
        lineTo(center.x + 12f * s + lunge * 0.35f, center.y + 16f * s + bob)
        close()
    }
    drawPath(head, color = darkSteel)
    drawRoundRect(
        color = gold,
        topLeft = Offset(center.x + 19f * s + lunge * 0.4f, center.y + 1f * s + bob),
        size = Size(11f * s, 11f * s),
        cornerRadius = CornerRadius(2.5f * s, 2.5f * s),
    )

    // 4. Matte-Black Main Horn Cannon Barrel + Crimson-Trimmed V-Forked Horn Fins
    drawLine(
        color = darkSteel,
        start = Offset(center.x + 32f * s + lunge * 0.4f, center.y - 2f * s + bob),
        end = Offset(center.x + 76f * s + lunge, center.y - 16f * s + bob),
        strokeWidth = 11.5f * s,
        cap = StrokeCap.Butt,
    )
    drawLine(
        color = treadMetal,
        start = Offset(center.x + 62f * s + lunge * 0.8f, center.y - 11.5f * s + bob),
        end = Offset(center.x + 78f * s + lunge, center.y - 16.5f * s + bob),
        strokeWidth = 13f * s,
        cap = StrokeCap.Butt,
    )
    val vHornFin = Path().apply {
        moveTo(center.x + 48f * s + lunge * 0.6f, center.y - 6f * s + bob)
        lineTo(center.x + 62f * s + lunge * 0.85f, center.y - 34f * s + bob)
        lineTo(center.x + 69f * s + lunge * 0.9f, center.y - 31f * s + bob)
        lineTo(center.x + 58f * s + lunge * 0.75f, center.y - 7f * s + bob)
        close()
    }
    drawPath(vHornFin, color = darkSteel)
    drawLine(
        color = crimson,
        start = Offset(center.x + 46f * s + lunge * 0.6f, center.y - 4f * s + bob),
        end = Offset(center.x + 60f * s + lunge * 0.8f, center.y - 8f * s + bob),
        strokeWidth = 4.5f * s,
        cap = StrokeCap.Round,
    )

    // 5. Heavy Gunmetal Armored Tank Treads, 3 Gold-Rimmed Road Wheels & Twin Gold Front Toe-Ram Claws
    drawRoundRect(
        color = darkSteel,
        topLeft = Offset(center.x - 54f * s + lunge * 0.2f, center.y + 16f * s),
        size = Size(88f * s, 26f * s),
        cornerRadius = CornerRadius(7f * s, 7f * s),
    )
    drawRoundRect(
        color = treadMetal,
        topLeft = Offset(center.x - 51f * s + lunge * 0.2f, center.y + 18f * s),
        size = Size(82f * s, 14f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s),
    )
    listOf(-38f, -12f, 14f).forEach { wx ->
        val wc = Offset(center.x + wx * s + lunge * 0.2f, center.y + 30f * s)
        drawCircle(color = gold, radius = 7.2f * s, center = wc)
        drawCircle(color = darkSteel, radius = 4.5f * s, center = wc)
    }
    // Twin golden wedge toe-ram claws on front of treads
    val clawPath = Path().apply {
        moveTo(center.x + 30f * s + lunge * 0.2f, center.y + 26f * s)
        lineTo(center.x + 48f * s + lunge * 0.25f, center.y + 34f * s)
        lineTo(center.x + 44f * s + lunge * 0.25f, center.y + 42f * s)
        lineTo(center.x + 26f * s + lunge * 0.2f, center.y + 40f * s)
        close()
    }
    drawPath(clawPath, color = gold)
    drawPath(clawPath, color = darkSteel, style = Stroke(width = 1.6f * s))
}

private fun DrawScope.drawNavyBeetleZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val bob = sin(idleWave * PI).toFloat() * 2.0f * s
    val pinch = if (isAttacking) 9f * s else 0f
    val lunge = if (isAttacking) 10f * s else 0f
    val tealArmor = if (isHit) Color.White else Color(0xFF102A34)
    val darkSteel = if (isHit) Color.White else Color(0xFF0A141A)
    val cobalt = if (isHit) Color.White else Color(0xFF1D4ED8)
    val steelPiston = if (isHit) Color.White else Color(0xFF64748B)
    val tireRubber = if (isHit) Color.White else Color(0xFF1E242B)
    val gold = if (isHit) Color.White else MorphinGold

    // 1. Far-side Sweeping Dark-Teal Stag Mandible Pincer (facing right in 3/4 view)
    val farMandible = Path().apply {
        moveTo(center.x + 18f * s + lunge * 0.3f, center.y - 14f * s + bob)
        cubicTo(
            center.x + 54f * s + lunge * 0.7f,
            center.y - 36f * s + bob + pinch * 0.4f,
            center.x + 82f * s + lunge,
            center.y - 24f * s + bob + pinch,
            center.x + 90f * s + lunge,
            center.y - 6f * s + bob + pinch,
        )
        cubicTo(
            center.x + 76f * s + lunge * 0.85f,
            center.y - 12f * s + bob + pinch * 0.7f,
            center.x + 56f * s + lunge * 0.65f,
            center.y - 18f * s + bob + pinch * 0.3f,
            center.x + 26f * s + lunge * 0.35f,
            center.y - 4f * s + bob,
        )
        close()
    }
    drawPath(farMandible, color = darkSteel)
    drawPath(farMandible, color = tealArmor, style = Stroke(width = 1.6f * s))

    // 2. Oversized Treaded Off-Road Tires & 3 Flank Hydraulic Cylinders with Gold Stabilizer Claws
    listOf(-4f to 22f, 18f to 25f).forEach { (wx, wy) ->
        val wheelCenter = Offset(center.x + wx * s + lunge * 0.15f, center.y + wy * s)
        // Serrated dark-teal wheel arch
        drawArc(
            color = tealArmor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(wheelCenter.x - 19f * s, wheelCenter.y - 20f * s),
            size = Size(38f * s, 28f * s),
        )
        drawCircle(color = tireRubber, radius = 15.5f * s, center = wheelCenter)
        drawCircle(color = Color(0xFF334155), radius = 13.5f * s, center = wheelCenter, style = Stroke(width = 2.4f * s))
        drawCircle(color = gold, radius = 7.5f * s, center = wheelCenter)
        drawCircle(color = darkSteel, radius = 3.5f * s, center = wheelCenter)
    }
    // 3 angled steel hydraulic flank pistons ending in golden stabilizer toe-claws
    listOf(-46f, -33f, -20f).forEach { px ->
        val pTop = Offset(center.x + px * s + lunge * 0.15f, center.y + 8f * s + bob * 0.4f)
        val pBot = Offset(center.x + (px - 6f) * s + lunge * 0.15f, center.y + 30f * s)
        drawLine(color = steelPiston, start = pTop, end = pBot, strokeWidth = 6.5f * s, cap = StrokeCap.Butt)
        drawLine(color = darkSteel, start = pTop, end = pBot, strokeWidth = 2.0f * s, cap = StrokeCap.Butt)
        val claw = Path().apply {
            moveTo(pBot.x - 4f * s, pBot.y - 2f * s)
            lineTo(pBot.x + 5f * s, pBot.y - 2f * s)
            lineTo(pBot.x + 7f * s, pBot.y + 8f * s)
            lineTo(pBot.x - 7f * s, pBot.y + 7f * s)
            close()
        }
        drawPath(claw, color = gold)
    }

    // 3. Low-Slung Dark Teal-Slate Stag Carapace with Cobalt/Gold Wing Panels & Forehead Crest
    val carapace = Path().apply {
        moveTo(center.x - 56f * s, center.y + 8f * s + bob)
        lineTo(center.x - 48f * s, center.y - 22f * s + bob)
        lineTo(center.x - 4f * s, center.y - 28f * s + bob)
        lineTo(center.x + 30f * s + lunge * 0.3f, center.y - 15f * s + bob)
        lineTo(center.x + 28f * s + lunge * 0.3f, center.y + 12f * s + bob)
        close()
    }
    drawPath(carapace, color = tealArmor)
    drawPath(carapace, color = darkSteel, style = Stroke(width = 2.0f * s))

    // Vivid cobalt dorsal armor panels framed in metallic gold
    val rearWingPanel = Path().apply {
        moveTo(center.x - 44f * s, center.y - 16f * s + bob)
        lineTo(center.x - 10f * s, center.y - 24f * s + bob)
        lineTo(center.x - 6f * s, center.y - 4f * s + bob)
        lineTo(center.x - 42f * s, center.y + 2f * s + bob)
        close()
    }
    drawPath(rearWingPanel, color = cobalt)
    drawPath(rearWingPanel, color = gold, style = Stroke(width = 2.2f * s))

    val midPanel = Path().apply {
        moveTo(center.x - 4f * s, center.y - 22f * s + bob)
        lineTo(center.x + 18f * s + lunge * 0.2f, center.y - 14f * s + bob)
        lineTo(center.x + 14f * s + lunge * 0.2f, center.y - 2f * s + bob)
        lineTo(center.x - 2f * s, center.y - 4f * s + bob)
        close()
    }
    drawPath(midPanel, color = cobalt)
    drawPath(midPanel, color = gold, style = Stroke(width = 2.0f * s))

    // Smoked glass cockpit brow strip, central gold deck crest & twin rectangular gold brow blocks
    drawRoundRect(
        color = darkSteel,
        topLeft = Offset(center.x - 16f * s, center.y - 27f * s + bob),
        size = Size(24f * s, 5.5f * s),
        cornerRadius = CornerRadius(2.5f * s, 2.5f * s),
    )
    drawCircle(color = gold, radius = 4.8f * s, center = Offset(center.x + 14f * s + lunge * 0.2f, center.y - 17f * s + bob))
    // Twin rectangular gold forehead blocks at mandible root
    drawRoundRect(
        color = gold,
        topLeft = Offset(center.x + 22f * s + lunge * 0.3f, center.y - 10f * s + bob),
        size = Size(6.5f * s, 8.5f * s),
        cornerRadius = CornerRadius(1.5f * s, 1.5f * s),
    )
    drawRoundRect(
        color = gold,
        topLeft = Offset(center.x + 29f * s + lunge * 0.32f, center.y - 7f * s + bob),
        size = Size(6.5f * s, 8.5f * s),
        cornerRadius = CornerRadius(1.5f * s, 1.5f * s),
    )

    // 4. Near-side Giant Sweeping Dark-Teal Stag Mandible with Inner Spur & Gold Blade Inlay
    val nearMandible = Path().apply {
        moveTo(center.x + 14f * s + lunge * 0.3f, center.y + 4f * s + bob)
        cubicTo(
            center.x + 42f * s + lunge * 0.6f,
            center.y + 24f * s + bob - pinch * 0.4f,
            center.x + 76f * s + lunge,
            center.y + 18f * s + bob - pinch,
            center.x + 92f * s + lunge,
            center.y - 2f * s + bob - pinch,
        )
        cubicTo(
            center.x + 74f * s + lunge * 0.85f,
            center.y + 6f * s + bob - pinch * 0.7f,
            center.x + 56f * s + lunge * 0.65f,
            center.y + 6f * s + bob - pinch * 0.3f,
            center.x + 38f * s + lunge * 0.45f,
            center.y - 2f * s + bob,
        )
        // Inner stag mandible spur
        lineTo(center.x + 56f * s + lunge * 0.6f, center.y - 8f * s + bob - pinch * 0.4f)
        lineTo(center.x + 32f * s + lunge * 0.4f, center.y - 7f * s + bob)
        close()
    }
    drawPath(nearMandible, color = tealArmor)
    drawPath(nearMandible, color = darkSteel, style = Stroke(width = 1.8f * s))

    // Curved metallic gold outer blade inlay on near mandible
    val goldInlay = Path().apply {
        moveTo(center.x + 34f * s + lunge * 0.4f, center.y + 9f * s + bob - pinch * 0.2f)
        quadraticTo(
            center.x + 60f * s + lunge * 0.7f,
            center.y + 15f * s + bob - pinch * 0.6f,
            center.x + 80f * s + lunge * 0.9f,
            center.y + 4f * s + bob - pinch * 0.85f,
        )
        quadraticTo(
            center.x + 60f * s + lunge * 0.7f,
            center.y + 10f * s + bob - pinch * 0.55f,
            center.x + 38f * s + lunge * 0.45f,
            center.y + 5f * s + bob - pinch * 0.15f,
        )
        close()
    }
    drawPath(goldInlay, color = gold)

    if (isAttacking) {
        drawCircle(
            color = CyberCyan,
            radius = 5.5f * s,
            center = Offset(center.x + 88f * s + lunge, center.y - 4f * s + bob),
        )
    }
}

// ============================================================================================
// 2. TURBO VEHICLE ZORDS (TRUE VEHICLES IN 3/4 SIDE PROFILE — ZERO HUMANOID LIMBS)
// ============================================================================================

private fun DrawScope.drawTurboWheel(
    wheelCenter: Offset,
    radius: Float,
    rimColor: Color,
    isHit: Boolean,
    spinPhase: Float,
) {
    val tireColor = if (isHit) Color.White else Color(0xFF141820)
    val hubColor = if (isHit) Color.White else rimColor
    drawCircle(color = tireColor, radius = radius, center = wheelCenter)
    drawCircle(color = Color(0xFF475569), radius = radius * 0.85f, center = wheelCenter, style = Stroke(width = 2f))
    drawCircle(color = hubColor, radius = radius * 0.56f, center = wheelCenter)
    // Spinning wheel spoke
    val ang = spinPhase * 2.0 * PI
    drawLine(
        color = tireColor,
        start = Offset(wheelCenter.x - cos(ang).toFloat() * radius * 0.5f, wheelCenter.y - sin(ang).toFloat() * radius * 0.5f),
        end = Offset(wheelCenter.x + cos(ang).toFloat() * radius * 0.5f, wheelCenter.y + sin(ang).toFloat() * radius * 0.5f),
        strokeWidth = 2.4f,
    )
    drawCircle(color = Color.White, radius = radius * 0.2f, center = wheelCenter)
}

private fun DrawScope.drawTurboRedLightningZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val drive = if (isAttacking) 12f * s else 0f
    val rumble = sin(idleWave * 4.0 * PI).toFloat() * 1.4f * s
    val bodyRed = if (isHit) Color.White else Color(0xFFE11D48)
    val darkRoof = if (isHit) Color.White else Color(0xFF0F172A)
    val gold = if (isHit) Color.White else MorphinGold

    // Rear Nitro Exhaust Flame
    if (isAttacking || idleWave > 0.3f) {
        val flameLen = (if (isAttacking) 32f else 14f) * s
        val flame = Path().apply {
            moveTo(center.x - 66f * s + drive, center.y + 8f * s + rumble)
            lineTo(center.x - 66f * s - flameLen + drive, center.y + 13f * s + rumble)
            lineTo(center.x - 66f * s + drive, center.y + 18f * s + rumble)
            close()
        }
        drawPath(flame, color = Color(0xFFFF6D00))
    }

    // Sleek Low-Slung Sports Car Chassis (#01)
    val chassis = Path().apply {
        moveTo(center.x - 68f * s + drive, center.y + 22f * s + rumble)
        lineTo(center.x - 66f * s + drive, center.y - 4f * s + rumble)
        lineTo(center.x - 36f * s + drive, center.y - 8f * s + rumble)
        lineTo(center.x - 12f * s + drive, center.y - 26f * s + rumble)
        lineTo(center.x + 24f * s + drive, center.y - 24f * s + rumble)
        lineTo(center.x + 68f * s + drive, center.y + 0f * s + rumble)
        lineTo(center.x + 72f * s + drive, center.y + 22f * s + rumble)
        close()
    }
    drawPath(chassis, color = bodyRed)
    drawPath(chassis, color = Color(0xFF1E293B), style = Stroke(width = 2.2f * s))

    // Rear Gullwing Spoiler
    val spoiler = Path().apply {
        moveTo(center.x - 64f * s + drive, center.y - 4f * s + rumble)
        lineTo(center.x - 74f * s + drive, center.y - 24f * s + rumble)
        lineTo(center.x - 52f * s + drive, center.y - 24f * s + rumble)
        lineTo(center.x - 48f * s + drive, center.y - 6f * s + rumble)
        close()
    }
    drawPath(spoiler, color = bodyRed)
    drawPath(spoiler, color = gold, style = Stroke(width = 1.8f * s))

    // Tinted Wraparound Cockpit Windshield
    val canopy = Path().apply {
        moveTo(center.x - 28f * s + drive, center.y - 8f * s + rumble)
        lineTo(center.x - 10f * s + drive, center.y - 22f * s + rumble)
        lineTo(center.x + 20f * s + drive, center.y - 20f * s + rumble)
        lineTo(center.x + 34f * s + drive, center.y - 6f * s + rumble)
        close()
    }
    drawPath(canopy, color = darkRoof)
    drawPath(canopy, color = CyberCyan.copy(alpha = 0.7f), style = Stroke(width = 1.5f * s))

    // Iconic Gold Racing Stripe & Glowing Dual Headlights
    drawLine(
        color = gold,
        start = Offset(center.x - 54f * s + drive, center.y + 8f * s + rumble),
        end = Offset(center.x + 58f * s + drive, center.y + 10f * s + rumble),
        strokeWidth = 4f * s,
    )
    drawRoundRect(
        color = Color(0xFFFFF59D),
        topLeft = Offset(center.x + 56f * s + drive, center.y + 2f * s + rumble),
        size = Size(14f * s, 9f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )

    // Front & Rear Alloy Racing Wheels
    drawTurboWheel(Offset(center.x - 40f * s + drive, center.y + 24f * s), 16f * s, gold, isHit, idleWave)
    drawTurboWheel(Offset(center.x + 42f * s + drive, center.y + 24f * s), 16f * s, gold, isHit, idleWave)
}

private fun DrawScope.drawTurboMountainBlasterZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val drive = if (isAttacking) 12f * s else 0f
    val rumble = sin(idleWave * 3.0 * PI).toFloat() * 1.5f * s
    val blueTruck = if (isHit) Color.White else Color(0xFF2563EB)
    val darkSteel = if (isHit) Color.White else Color(0xFF0F172A)
    val chrome = if (isHit) Color.White else Color(0xFFE2E8F0)

    // Raised Heavy 4x4 Pickup Truck Body (#02)
    val truckBody = Path().apply {
        moveTo(center.x - 66f * s + drive, center.y + 16f * s + rumble)
        lineTo(center.x - 66f * s + drive, center.y - 12f * s + rumble)
        lineTo(center.x - 16f * s + drive, center.y - 12f * s + rumble)
        lineTo(center.x - 10f * s + drive, center.y - 36f * s + rumble)
        lineTo(center.x + 30f * s + drive, center.y - 36f * s + rumble)
        lineTo(center.x + 44f * s + drive, center.y - 12f * s + rumble)
        lineTo(center.x + 68f * s + drive, center.y - 8f * s + rumble)
        lineTo(center.x + 68f * s + drive, center.y + 16f * s + rumble)
        close()
    }
    drawPath(truckBody, color = blueTruck)
    drawPath(truckBody, color = darkSteel, style = Stroke(width = 2.4f * s))

    // Cab Window & Overhead Red/Cyan Police Siren Turret
    drawRoundRect(
        color = darkSteel,
        topLeft = Offset(center.x - 4f * s + drive, center.y - 31f * s + rumble),
        size = Size(32f * s, 16f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
    drawRoundRect(
        color = darkSteel,
        topLeft = Offset(center.x - 2f * s + drive, center.y - 45f * s + rumble),
        size = Size(24f * s, 9f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
    drawCircle(color = RangerCrimson, radius = 4f * s, center = Offset(center.x + 4f * s + drive, center.y - 41f * s + rumble))
    drawCircle(color = CyberCyan, radius = 4f * s, center = Offset(center.x + 16f * s + drive, center.y - 41f * s + rumble))

    // Front Chrome Steel Bullbar & Headlights
    drawRoundRect(
        color = chrome,
        topLeft = Offset(center.x + 64f * s + drive, center.y - 4f * s + rumble),
        size = Size(10f * s, 20f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
    drawRect(
        color = Color(0xFFFFF59D),
        topLeft = Offset(center.x + 56f * s + drive, center.y - 3f * s + rumble),
        size = Size(10f * s, 7f * s),
    )

    // Oversized Off-Road 4x4 Knobby Tires
    drawTurboWheel(Offset(center.x - 40f * s + drive, center.y + 22f * s), 20f * s, chrome, isHit, idleWave)
    drawTurboWheel(Offset(center.x + 40f * s + drive, center.y + 22f * s), 20f * s, chrome, isHit, idleWave)
}

private fun DrawScope.drawTurboDesertThunderZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val drive = if (isAttacking) 10f * s else 0f
    val rumble = sin(idleWave * 3.0 * PI).toFloat() * 1.2f * s
    val emerald = if (isHit) Color.White else Color(0xFF16A34A)
    val darkArmor = if (isHit) Color.White else Color(0xFF14532D)
    val gold = if (isHit) Color.White else MorphinGold

    // Heavy Armored 6-Wheel Rescue Van / Siege Rig (#03)
    val rigBody = Path().apply {
        moveTo(center.x - 72f * s + drive, center.y + 18f * s + rumble)
        lineTo(center.x - 72f * s + drive, center.y - 30f * s + rumble)
        lineTo(center.x + 36f * s + drive, center.y - 30f * s + rumble)
        lineTo(center.x + 68f * s + drive, center.y - 8f * s + rumble)
        lineTo(center.x + 70f * s + drive, center.y + 18f * s + rumble)
        close()
    }
    drawPath(rigBody, color = emerald)
    drawPath(rigBody, color = Color(0xFF0F172A), style = Stroke(width = 2.4f * s))

    // Roof Rail Cannon Turret
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(center.x - 38f * s + drive, center.y - 44f * s + rumble),
        size = Size(58f * s, 13f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    drawRect(color = gold, topLeft = Offset(center.x + 16f * s + drive, center.y - 40f * s + rumble), size = Size(12f * s, 6f * s))

    // Sloping Armored Cab Visor & Side Hatch Plates
    val visor = Path().apply {
        moveTo(center.x + 26f * s + drive, center.y - 24f * s + rumble)
        lineTo(center.x + 56f * s + drive, center.y - 8f * s + rumble)
        lineTo(center.x + 26f * s + drive, center.y - 8f * s + rumble)
        close()
    }
    drawPath(visor, color = Color(0xFF0F172A))
    drawRoundRect(
        color = darkArmor,
        topLeft = Offset(center.x - 58f * s + drive, center.y - 18f * s + rumble),
        size = Size(72f * s, 22f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    drawLine(color = gold, start = Offset(center.x - 54f * s + drive, center.y - 7f * s + rumble), end = Offset(center.x + 12f * s + drive, center.y - 7f * s + rumble), strokeWidth = 3f * s)

    // Dual Rear Axles + Front Axle (True 6x6 Rescue Rig)
    drawTurboWheel(Offset(center.x - 50f * s + drive, center.y + 24f * s), 16f * s, gold, isHit, idleWave)
    drawTurboWheel(Offset(center.x - 14f * s + drive, center.y + 24f * s), 16f * s, gold, isHit, idleWave)
    drawTurboWheel(Offset(center.x + 44f * s + drive, center.y + 24f * s), 16f * s, gold, isHit, idleWave)
}

private fun DrawScope.drawTurboDuneStarZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val drive = if (isAttacking) 12f * s else 0f
    val rumble = sin(idleWave * 4.0 * PI).toFloat() * 1.5f * s
    val yellow = if (isHit) Color.White else Color(0xFFEAB308)
    val cage = if (isHit) Color.White else Color(0xFF1E293B)

    // Tubular Exposed Desert Buggy Roll-Cage (#04)
    val frame = Path().apply {
        moveTo(center.x - 62f * s + drive, center.y + 18f * s + rumble)
        lineTo(center.x - 48f * s + drive, center.y - 8f * s + rumble)
        lineTo(center.x - 20f * s + drive, center.y - 34f * s + rumble)
        lineTo(center.x + 16f * s + drive, center.y - 32f * s + rumble)
        lineTo(center.x + 66f * s + drive, center.y + 2f * s + rumble)
        lineTo(center.x + 66f * s + drive, center.y + 18f * s + rumble)
        close()
    }
    drawPath(frame, color = yellow)
    drawPath(frame, color = cage, style = Stroke(width = 3f * s))

    // Open Buggy Cage Window & Roof Amber Foglight Bar
    drawLine(cage, Offset(center.x - 18f * s + drive, center.y - 32f * s + rumble), Offset(center.x + 12f * s + drive, center.y - 8f * s + rumble), strokeWidth = 3.5f * s)
    drawRoundRect(
        color = cage,
        topLeft = Offset(center.x - 14f * s + drive, center.y - 42f * s + rumble),
        size = Size(28f * s, 9f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
    drawCircle(color = Color(0xFFFFF59D), radius = 4f * s, center = Offset(center.x + 6f * s + drive, center.y - 37.5f * s + rumble))

    // Rear Dune Wing
    drawRoundRect(
        color = yellow,
        topLeft = Offset(center.x - 66f * s + drive, center.y - 22f * s + rumble),
        size = Size(20f * s, 7f * s),
        cornerRadius = CornerRadius(2f * s, 2f * s),
    )

    // Chunky Desert Paddle Tires
    drawTurboWheel(Offset(center.x - 40f * s + drive, center.y + 22f * s), 19f * s, Color.White, isHit, idleWave)
    drawTurboWheel(Offset(center.x + 42f * s + drive, center.y + 22f * s), 17f * s, Color.White, isHit, idleWave)
}

private fun DrawScope.drawTurboWindChaserZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val drive = if (isAttacking) 12f * s else 0f
    val rumble = sin(idleWave * 4.0 * PI).toFloat() * 1.3f * s
    val rosePink = if (isHit) Color.White else Color(0xFFF43F5E)
    val pearl = if (isHit) Color.White else Color.White
    val darkGlass = if (isHit) Color.White else Color(0xFF0F172A)

    // Twin-Pylon Aero Rear Wing (#05)
    drawLine(darkGlass, Offset(center.x - 50f * s + drive, center.y - 4f * s + rumble), Offset(center.x - 58f * s + drive, center.y - 26f * s + rumble), strokeWidth = 4f * s)
    drawRoundRect(
        color = pearl,
        topLeft = Offset(center.x - 68f * s + drive, center.y - 30f * s + rumble),
        size = Size(24f * s, 7f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )

    // Swept Pink & White Aero Coupe Chassis
    val coupe = Path().apply {
        moveTo(center.x - 64f * s + drive, center.y + 20f * s + rumble)
        lineTo(center.x - 60f * s + drive, center.y - 4f * s + rumble)
        lineTo(center.x - 20f * s + drive, center.y - 24f * s + rumble)
        lineTo(center.x + 20f * s + drive, center.y - 22f * s + rumble)
        lineTo(center.x + 68f * s + drive, center.y + 2f * s + rumble)
        lineTo(center.x + 66f * s + drive, center.y + 20f * s + rumble)
        close()
    }
    drawPath(coupe, color = rosePink)
    drawPath(coupe, color = darkGlass, style = Stroke(width = 2.2f * s))

    // White Side Aero Intake & Bubble Canopy
    drawRoundRect(
        color = pearl,
        topLeft = Offset(center.x - 42f * s + drive, center.y + 4f * s + rumble),
        size = Size(84f * s, 7f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
    val canopy = Path().apply {
        moveTo(center.x - 22f * s + drive, center.y - 6f * s + rumble)
        lineTo(center.x - 10f * s + drive, center.y - 20f * s + rumble)
        lineTo(center.x + 18f * s + drive, center.y - 18f * s + rumble)
        lineTo(center.x + 32f * s + drive, center.y - 6f * s + rumble)
        close()
    }
    drawPath(canopy, color = darkGlass)
    drawRect(color = CyberCyan, topLeft = Offset(center.x + 54f * s + drive, center.y + 3f * s + rumble), size = Size(10f * s, 6f * s))

    // White Racing Wheels
    drawTurboWheel(Offset(center.x - 38f * s + drive, center.y + 22f * s), 16f * s, pearl, isHit, idleWave)
    drawTurboWheel(Offset(center.x + 40f * s + drive, center.y + 22f * s), 16f * s, pearl, isHit, idleWave)
}

private fun DrawScope.drawTorShuttleZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
    formId: String = "",
) {
    val isBattleMode = formId.equals("battle", ignoreCase = true) || formId.equals("warrior", ignoreCase = true)
    val lunge = if (isAttacking) 10f * s else 0f
    val bob = sin(idleWave * 2.0 * PI).toFloat() * 1.6f * s
    val emerald = if (isHit) Color.White else Color(0xFF15803D)
    val darkEmerald = if (isHit) Color.White else Color(0xFF064E3B)
    val gold = if (isHit) Color.White else MorphinGold
    val gunmetal = if (isHit) Color.White else Color(0xFF1E293B)
    val crimson = if (isHit) Color.White else RangerCrimson
    val ink = if (isHit) Color.White else Color(0xFF0A0D12)

    if (isBattleMode) {
        // Upright Tor Battle Mode (Colossal Carrier Megazord Form based on mmpr-zd-tor1 reference)
        // Heavy Armored Carrier Feet
        drawRoundRect(
            color = gunmetal,
            topLeft = Offset(center.x - 42f * s + lunge, center.y + 22f * s),
            size = Size(34f * s, 26f * s),
            cornerRadius = CornerRadius(6f * s, 6f * s),
        )
        drawRoundRect(
            color = gunmetal,
            topLeft = Offset(center.x + 8f * s + lunge, center.y + 22f * s),
            size = Size(34f * s, 26f * s),
            cornerRadius = CornerRadius(6f * s, 6f * s),
        )
        drawRect(color = gold, topLeft = Offset(center.x - 38f * s + lunge, center.y + 24f * s), size = Size(26f * s, 5f * s))
        drawRect(color = gold, topLeft = Offset(center.x + 12f * s + lunge, center.y + 24f * s), size = Size(26f * s, 5f * s))

        // Massive Upright Hexagonal Tortoise Carapace Torso
        drawRoundRect(
            color = darkEmerald,
            topLeft = Offset(center.x - 50f * s + lunge, center.y - 42f * s + bob),
            size = Size(100f * s, 68f * s),
            cornerRadius = CornerRadius(14f * s, 14f * s),
        )
        drawRoundRect(
            color = gold,
            topLeft = Offset(center.x - 50f * s + lunge, center.y - 42f * s + bob),
            size = Size(100f * s, 68f * s),
            cornerRadius = CornerRadius(14f * s, 14f * s),
            style = Stroke(width = 3.5f * s),
        )

        // Chest Hexagonal Honeycomb Shell Plates (matching mmpr-zd-tor1 reference grid)
        // Central Hexagon with Red Ruby Core Gem
        drawCircle(
            color = gold,
            radius = 16f * s,
            center = Offset(center.x + lunge, center.y - 6f * s + bob),
        )
        drawCircle(
            color = crimson,
            radius = 10f * s,
            center = Offset(center.x + lunge, center.y - 6f * s + bob),
        )
        drawCircle(
            color = Color.White,
            radius = 3.5f * s,
            center = Offset(center.x - 3f * s + lunge, center.y - 8f * s + bob),
        )

        // Surrounding Hexagonal Carapace Panels (Top, Bottom, Left, Right, Diagonals)
        val hexOffsets = listOf(
            Offset(0f, -24f),  // Top
            Offset(0f, 16f),   // Bottom
            Offset(-28f, -6f), // Left
            Offset(28f, -6f),  // Right
            Offset(-22f, -22f),// Top-Left
            Offset(22f, -22f), // Top-Right
            Offset(-22f, 10f), // Bottom-Left
            Offset(22f, 10f),  // Bottom-Right
        )
        hexOffsets.forEach { hOff ->
            drawRoundRect(
                color = emerald,
                topLeft = Offset(center.x + hOff.x * s + lunge - 11f * s, center.y + hOff.y * s + bob - 9f * s),
                size = Size(22f * s, 18f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s),
            )
            drawRoundRect(
                color = gold,
                topLeft = Offset(center.x + hOff.x * s + lunge - 11f * s, center.y + hOff.y * s + bob - 9f * s),
                size = Size(22f * s, 18f * s),
                cornerRadius = CornerRadius(6f * s, 6f * s),
                style = Stroke(width = 1.8f * s),
            )
        }

        // Side Shoulder Wheel / Cannon Pods
        drawCircle(color = gunmetal, radius = 16f * s, center = Offset(center.x - 56f * s + lunge, center.y - 18f * s + bob))
        drawCircle(color = gold, radius = 13f * s, center = Offset(center.x - 56f * s + lunge, center.y - 18f * s + bob), style = Stroke(width = 2.5f * s))
        drawCircle(color = gunmetal, radius = 16f * s, center = Offset(center.x + 56f * s + lunge, center.y - 18f * s + bob))
        drawCircle(color = gold, radius = 13f * s, center = Offset(center.x + 56f * s + lunge, center.y - 18f * s + bob), style = Stroke(width = 2.5f * s))

        // Warrior Helmet & Central Horn
        drawRoundRect(
            color = darkEmerald,
            topLeft = Offset(center.x - 20f * s + lunge, center.y - 62f * s + bob),
            size = Size(40f * s, 22f * s),
            cornerRadius = CornerRadius(5f * s, 5f * s),
        )
        drawRoundRect(
            color = gold,
            topLeft = Offset(center.x - 20f * s + lunge, center.y - 62f * s + bob),
            size = Size(40f * s, 22f * s),
            cornerRadius = CornerRadius(5f * s, 5f * s),
            style = Stroke(width = 2f * s),
        )
        // Red Visor
        drawRoundRect(
            color = crimson,
            topLeft = Offset(center.x - 14f * s + lunge, center.y - 54f * s + bob),
            size = Size(28f * s, 6f * s),
            cornerRadius = CornerRadius(2f * s, 2f * s),
        )
        // Central Golden Helmet Horn / Crest
        val helmetHorn = Path().apply {
            moveTo(center.x - 4f * s + lunge, center.y - 62f * s + bob)
            lineTo(center.x + lunge, center.y - 74f * s + bob)
            lineTo(center.x + 4f * s + lunge, center.y - 62f * s + bob)
            close()
        }
        drawPath(helmetHorn, color = gold)
        return
    }

    // Heavy clawed limbs
    drawRoundRect(
        color = gunmetal,
        topLeft = Offset(center.x - 58f * s + lunge, center.y + 12f * s),
        size = Size(26f * s, 26f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s),
    )
    drawRoundRect(
        color = gunmetal,
        topLeft = Offset(center.x + 28f * s + lunge, center.y + 12f * s),
        size = Size(26f * s, 26f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s),
    )

    // Twin Horn Cannons protruding from upper carapace
    drawRoundRect(
        color = ink,
        topLeft = Offset(center.x - 16f * s + lunge, center.y - 54f * s + bob),
        size = Size(44f * s, 10f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
    drawRect(
        color = gold,
        topLeft = Offset(center.x + 20f * s + lunge, center.y - 54f * s + bob),
        size = Size(8f * s, 10f * s),
    )

    // Massive Emerald Domed Tortoise Carapace with Gold Rim & Crimson Core Gem
    drawOval(
        color = darkEmerald,
        topLeft = Offset(center.x - 66f * s + lunge, center.y - 44f * s + bob),
        size = Size(124f * s, 72f * s),
    )
    drawOval(
        color = emerald,
        topLeft = Offset(center.x - 60f * s + lunge, center.y - 40f * s + bob),
        size = Size(112f * s, 62f * s),
    )
    drawOval(
        color = gold,
        topLeft = Offset(center.x - 64f * s + lunge, center.y - 42f * s + bob),
        size = Size(120f * s, 68f * s),
        style = Stroke(width = 3.5f * s),
    )
    drawCircle(
        color = gold,
        radius = 16f * s,
        center = Offset(center.x - 4f * s + lunge, center.y - 10f * s + bob),
    )
    drawCircle(
        color = crimson,
        radius = 10f * s,
        center = Offset(center.x - 4f * s + lunge, center.y - 10f * s + bob),
    )

    // Robotic Tortoise Head & Crimson Optics
    drawRoundRect(
        color = emerald,
        topLeft = Offset(center.x + 48f * s + lunge, center.y - 14f * s + bob),
        size = Size(28f * s, 22f * s),
        cornerRadius = CornerRadius(6f * s, 6f * s),
    )
    drawRect(
        color = crimson,
        topLeft = Offset(center.x + 62f * s + lunge, center.y - 9f * s + bob),
        size = Size(10f * s, 6f * s),
    )
}

// ============================================================================================
// 3. DRAGONZORD (DINOSAUR MECHA) & ROBO RACER (SPECIALIZED HUMANOID POLICE MECHA)
// ============================================================================================

private fun DrawScope.drawDragonzordSprite(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val emerald = if (isHit) Color.White else DragonEmerald
    val emeraldDark = if (isHit) Color.White else Color(0xFF047857)
    val chromeLight = if (isHit) Color.White else Color(0xFFF1F5F9)
    val chromeBase = if (isHit) Color.White else Color(0xFFCBD5E1)
    val chromeShadow = if (isHit) Color.White else Color(0xFF94A3B8)
    val darkSteel = if (isHit) Color.White else Color(0xFF1A202C)
    val gold = if (isHit) Color.White else MorphinGold
    val crimson = if (isHit) Color.White else RangerCrimson
    val bob = sin(idleWave * PI).toFloat() * 3f * s
    val swing = if (isAttacking) 18f * s else 0f

    // 1. Continuous Articulated Armored Tail + Solidly Attached Metallic Tail Drill (ZERO gap!)
    val tailCore = Path().apply {
        moveTo(center.x - 8f * s, center.y + 18f * s + bob)
        lineTo(center.x - 42f * s, center.y + 24f * s + bob)
        lineTo(center.x - 68f * s, center.y + 10f * s + bob)
        lineTo(center.x - 82f * s, center.y - 18f * s + bob)
        lineTo(center.x - 66f * s, center.y - 22f * s + bob)
        lineTo(center.x - 54f * s, center.y + 2f * s + bob)
        lineTo(center.x - 34f * s, center.y + 12f * s + bob)
        lineTo(center.x - 8f * s, center.y + 6f * s + bob)
        close()
    }
    drawPath(tailCore, color = chromeBase)
    drawPath(tailCore, color = darkSteel, style = Stroke(width = 2.4f * s))

    // Connected segmented emerald/gold dorsal armor rings along the tail curve
    val tailSegments = listOf(
        Offset(center.x - 28f * s, center.y + 18f * s + bob),
        Offset(center.x - 46f * s, center.y + 14f * s + bob),
        Offset(center.x - 62f * s, center.y + 3f * s + bob),
        Offset(center.x - 72f * s, center.y - 10f * s + bob),
    )
    tailSegments.forEach { seg ->
        drawRoundRect(
            color = emerald,
            topLeft = Offset(seg.x - 6f * s, seg.y - 5f * s),
            size = Size(12f * s, 10f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s),
        )
        drawRoundRect(
            color = darkSteel,
            topLeft = Offset(seg.x - 6f * s, seg.y - 5f * s),
            size = Size(12f * s, 10f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s),
            style = Stroke(width = 1.5f * s),
        )
    }

    // Solid Gold & Obsidian Mechanical Collar joining Tail directly into the Conical Silver Drill Tip
    val collarCenter = Offset(center.x - 74f * s, center.y - 22f * s + bob)
    drawRoundRect(
        color = gold,
        topLeft = Offset(collarCenter.x - 10f * s, collarCenter.y - 5f * s),
        size = Size(20f * s, 9f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
    drawRoundRect(
        color = darkSteel,
        topLeft = Offset(collarCenter.x - 10f * s, collarCenter.y - 5f * s),
        size = Size(20f * s, 9f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
        style = Stroke(width = 1.6f * s),
    )
    val drill = Path().apply {
        moveTo(collarCenter.x - 9f * s, collarCenter.y - 4f * s)
        lineTo(collarCenter.x - 2f * s, collarCenter.y - 34f * s)
        lineTo(collarCenter.x + 9f * s, collarCenter.y - 4f * s)
        close()
    }
    drawPath(drill, color = chromeLight)
    drawLine(
        color = chromeShadow,
        start = Offset(collarCenter.x - 6f * s, collarCenter.y - 12f * s),
        end = Offset(collarCenter.x + 5f * s, collarCenter.y - 16f * s),
        strokeWidth = 2f * s,
    )
    drawLine(
        color = chromeShadow,
        start = Offset(collarCenter.x - 4f * s, collarCenter.y - 22f * s),
        end = Offset(collarCenter.x + 3f * s, collarCenter.y - 25f * s),
        strokeWidth = 2f * s,
    )
    drawPath(drill, color = darkSteel, style = Stroke(width = 1.8f * s))

    // 2. Television-Canon Metallic Silver Legs + Emerald Knee Pads + Silver/Obsidian 3-Claw Dragon Boots
    for (legSide in listOf(-1f, 1f)) {
        val legX = if (legSide < 0f) center.x - 29f * s else center.x + 7f * s
        // Metallic Silver Upper Thigh
        drawRoundRect(
            color = chromeBase,
            topLeft = Offset(legX, center.y + 10f * s),
            size = Size(22f * s, 19f * s),
            cornerRadius = CornerRadius(5f * s, 5f * s),
        )
        drawRect(
            color = chromeLight,
            topLeft = Offset(legX + 4f * s, center.y + 12f * s),
            size = Size(6f * s, 14f * s),
        )
        // Metallic Silver Lower Shin
        drawRoundRect(
            color = chromeBase,
            topLeft = Offset(legX - 1f * s, center.y + 31f * s),
            size = Size(24f * s, 18f * s),
            cornerRadius = CornerRadius(5f * s, 5f * s),
        )
        drawRect(
            color = crimson,
            topLeft = Offset(legX + 2f * s, center.y + 42f * s),
            size = Size(18f * s, 3.5f * s),
        )
        // Sculpted Emerald-Green Knee Armor Cap with Gold Trim
        drawRoundRect(
            color = emerald,
            topLeft = Offset(legX + 1f * s, center.y + 23f * s),
            size = Size(20f * s, 12f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s),
        )
        drawRoundRect(
            color = gold,
            topLeft = Offset(legX + 1f * s, center.y + 23f * s),
            size = Size(20f * s, 12f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s),
            style = Stroke(width = 1.6f * s),
        )
        // Silver & Dark-Steel Dragon Foot with 3 Gold/Chrome Toe Claws
        val bootX = legX - 3f * s
        drawRoundRect(
            color = darkSteel,
            topLeft = Offset(bootX, center.y + 46f * s),
            size = Size(28f * s, 11f * s),
            cornerRadius = CornerRadius(4f * s, 4f * s),
        )
        for (clawIdx in 0..2) {
            val cx = bootX + (4f + clawIdx * 8f) * s
            drawRoundRect(
                color = if (clawIdx == 1) gold else chromeLight,
                topLeft = Offset(cx, center.y + 51f * s),
                size = Size(5.5f * s, 7f * s),
                cornerRadius = CornerRadius(2f * s, 2f * s),
            )
        }
    }

    // Silver Mechanical Pelvis / Waist Armor
    drawRoundRect(
        color = chromeShadow,
        topLeft = Offset(center.x - 24f * s, center.y + 2f * s + bob),
        size = Size(48f * s, 13f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )

    // 3. Connected Left Arm (Shoulder Pauldron -> Silver Bicep -> Silver/Obsidian Forearm -> 3 Gold Finger-Missiles)
    drawRoundRect(
        color = chromeBase,
        topLeft = Offset(center.x - 46f * s, center.y - 16f * s + bob),
        size = Size(13f * s, 14f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    drawRoundRect(
        color = chromeShadow,
        topLeft = Offset(center.x - 48f * s, center.y - 4f * s + bob),
        size = Size(15f * s, 15f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    drawRect(
        color = crimson,
        topLeft = Offset(center.x - 47f * s, center.y + 5f * s + bob),
        size = Size(13f * s, 3f * s),
    )
    for (f in -1..1) {
        drawLine(
            color = gold,
            start = Offset(center.x - 41f * s + f * 4f * s, center.y + 11f * s + bob),
            end = Offset(center.x - 43f * s + f * 4.5f * s, center.y + 21f * s + bob),
            strokeWidth = 3.2f * s,
            cap = StrokeCap.Round,
        )
    }

    // 4. Bulky Obsidian Dragon Torso + Pentagonal Gold Dragon V-Shield Breastplate
    drawRoundRect(
        color = darkSteel,
        topLeft = Offset(center.x - 32f * s, center.y - 34f * s + bob),
        size = Size(64f * s, 40f * s),
        cornerRadius = CornerRadius(8f * s, 8f * s),
    )
    drawRect(
        color = emeraldDark,
        topLeft = Offset(center.x - 24f * s, center.y - 12f * s + bob),
        size = Size(48f * s, 14f * s),
    )
    val vPlate = Path().apply {
        moveTo(center.x - 30f * s, center.y - 32f * s + bob)
        lineTo(center.x + 1f * s, center.y + 2f * s + bob)
        lineTo(center.x + 31f * s, center.y - 32f * s + bob)
        lineTo(center.x + 16f * s, center.y - 32f * s + bob)
        lineTo(center.x + 1f * s, center.y - 15f * s + bob)
        lineTo(center.x - 15f * s, center.y - 32f * s + bob)
        close()
    }
    drawPath(vPlate, color = gold)
    drawPath(vPlate, color = darkSteel, style = Stroke(width = 1.8f * s))
    drawCircle(color = crimson, radius = 5.5f * s, center = Offset(center.x + 1f * s, center.y - 12f * s + bob))
    drawCircle(color = crimson, radius = 3.2f * s, center = Offset(center.x - 13f * s, center.y - 23f * s + bob))
    drawCircle(color = crimson, radius = 3.2f * s, center = Offset(center.x + 15f * s, center.y - 23f * s + bob))

    // 5. Saurian Mechanical Dragon Head + Gold Fin Crest + Silver Jaws
    val dinoHead = Path().apply {
        moveTo(center.x - 18f * s, center.y - 36f * s + bob)
        lineTo(center.x - 20f * s, center.y - 62f * s + bob)
        lineTo(center.x - 2f * s, center.y - 78f * s + bob)
        lineTo(center.x + 12f * s, center.y - 62f * s + bob)
        lineTo(center.x + 28f * s, center.y - 50f * s + bob)
        lineTo(center.x + 24f * s, center.y - 36f * s + bob)
        close()
    }
    drawPath(dinoHead, color = darkSteel)
    drawPath(dinoHead, color = gold, style = Stroke(width = 2f * s))
    // Silver Mechanical Dragon Snout & Jaws
    drawRoundRect(
        color = chromeLight,
        topLeft = Offset(center.x + 2f * s, center.y - 56f * s + bob),
        size = Size(24f * s, 14f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    drawCircle(color = crimson, radius = 3.8f * s, center = Offset(center.x + 4f * s, center.y - 58f * s + bob))

    // 6. Flared Emerald-Green Shoulder Pauldrons with Gold Rim & Black Stripes
    drawRoundRect(
        color = emerald,
        topLeft = Offset(center.x - 50f * s, center.y - 38f * s + bob),
        size = Size(19f * s, 24f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s),
    )
    drawRoundRect(
        color = gold,
        topLeft = Offset(center.x - 50f * s, center.y - 38f * s + bob),
        size = Size(19f * s, 24f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s),
        style = Stroke(width = 2f * s),
    )
    drawRoundRect(
        color = emerald,
        topLeft = Offset(center.x + 31f * s, center.y - 38f * s + bob),
        size = Size(19f * s, 24f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s),
    )
    drawRoundRect(
        color = gold,
        topLeft = Offset(center.x + 31f * s, center.y - 38f * s + bob),
        size = Size(19f * s, 24f * s),
        cornerRadius = CornerRadius(5f * s, 5f * s),
        style = Stroke(width = 2f * s),
    )

    // 7. Connected Right Arm (Metallic Silver Bicep -> Black Elbow -> Silver Forearm Gauntlet -> 3 Gold Finger-Missiles)
    drawRoundRect(
        color = chromeBase,
        topLeft = Offset(center.x + 33f * s, center.y - 16f * s + bob),
        size = Size(13f * s, 13f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    val forearmX = center.x + 33f * s + swing * 0.25f
    val forearmY = center.y - 6f * s + bob
    drawRoundRect(
        color = chromeLight,
        topLeft = Offset(forearmX, forearmY),
        size = Size(18f * s, 13f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    drawRect(
        color = crimson,
        topLeft = Offset(forearmX + 12f * s, forearmY + 2f * s),
        size = Size(4f * s, 9f * s),
    )
    val hand = Offset(forearmX + 18f * s + swing * 0.20f, forearmY + 6.5f * s)
    drawCircle(color = darkSteel, radius = 8.5f * s, center = hand)
    for (f in -1..1) {
        drawLine(
            color = gold,
            start = Offset(hand.x + 3f * s, hand.y + f * 4.5f * s),
            end = Offset(hand.x + 21f * s + swing * 0.35f, hand.y + f * 5.5f * s),
            strokeWidth = 3.5f * s,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawRoboRacerZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
    isBracing: Boolean,
) {
    val bob = sin(idleWave * PI).toFloat() * 3f * s
    val swing = if (isAttacking) 20f * s else 0f
    val policeBlue = if (isHit) Color.White else Color(0xFF0284C7)
    val whitePlate = if (isHit) Color.White else Color(0xFFF8FAFC)
    val silverJoint = if (isHit) Color.White else Color(0xFFCBD5E1)
    val darkArmor = if (isHit) Color.White else Color(0xFF0F172A)
    val gold = if (isHit) Color.White else MorphinGold

    // Flashing Red & Blue Cruiser Lightbar Pauldrons + Connected Silver Upper Arms
    drawRoundRect(darkArmor, topLeft = Offset(center.x - 48f * s, center.y - 46f * s + bob), size = Size(20f * s, 14f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(darkArmor, topLeft = Offset(center.x + 28f * s, center.y - 46f * s + bob), size = Size(20f * s, 14f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawCircle(color = DangerRed.copy(alpha = 0.7f + idleWave * 0.3f), radius = 5f * s, center = Offset(center.x - 38f * s, center.y - 39f * s + bob))
    drawCircle(color = CyberCyan.copy(alpha = 1f - idleWave * 0.3f), radius = 5f * s, center = Offset(center.x + 38f * s, center.y - 39f * s + bob))
    drawRoundRect(silverJoint, topLeft = Offset(center.x - 45f * s, center.y - 32f * s + bob), size = Size(13f * s, 18f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(silverJoint, topLeft = Offset(center.x + 32f * s, center.y - 32f * s + bob), size = Size(13f * s, 18f * s), cornerRadius = CornerRadius(4f * s, 4f * s))

    // Police Mecha Legs (White Upper Thighs + Police-Blue Lower Shins + White Cruiser Boots)
    drawRoundRect(whitePlate, topLeft = Offset(center.x - 27f * s, center.y + 10f * s), size = Size(20f * s, 16f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(whitePlate, topLeft = Offset(center.x + 7f * s, center.y + 10f * s), size = Size(20f * s, 16f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(policeBlue, topLeft = Offset(center.x - 28f * s, center.y + 24f * s), size = Size(21f * s, 28f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(policeBlue, topLeft = Offset(center.x + 7f * s, center.y + 24f * s), size = Size(21f * s, 28f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(whitePlate, topLeft = Offset(center.x - 31f * s, center.y + 44f * s), size = Size(26f * s, 11f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(whitePlate, topLeft = Offset(center.x + 5f * s, center.y + 44f * s), size = Size(26f * s, 11f * s), cornerRadius = CornerRadius(4f * s, 4f * s))

    // White-trimmed Centurion Torso + Sheriff Gold Star Badge
    drawRoundRect(policeBlue, topLeft = Offset(center.x - 34f * s, center.y - 36f * s + bob), size = Size(68f * s, 48f * s), cornerRadius = CornerRadius(9f * s, 9f * s))
    drawRoundRect(whitePlate, topLeft = Offset(center.x - 22f * s, center.y - 28f * s + bob), size = Size(44f * s, 26f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawCircle(color = gold, radius = 7.5f * s, center = Offset(center.x, center.y - 15f * s + bob))

    // Police Visor Helmet + Radio Antenna
    drawRoundRect(whitePlate, topLeft = Offset(center.x - 16f * s, center.y - 62f * s + bob), size = Size(32f * s, 25f * s), cornerRadius = CornerRadius(6f * s, 6f * s))
    drawLine(gold, Offset(center.x - 14f * s, center.y - 54f * s + bob), Offset(center.x - 18f * s, center.y - 78f * s + bob), strokeWidth = 3f * s, cap = StrokeCap.Round)
    drawRoundRect(CyberCyan, topLeft = Offset(center.x - 10f * s, center.y - 52f * s + bob), size = Size(22f * s, 7f * s), cornerRadius = CornerRadius(3f * s, 3f * s))

    // Left Arm: Connected Forearm + Synergizer Riot Shield
    val shieldShift = if (isBracing) 14f * s else 0f
    drawRoundRect(darkArmor, topLeft = Offset(center.x - 56f * s + shieldShift, center.y - 22f * s + bob), size = Size(20f * s, 38f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRect(color = CyberCyan, topLeft = Offset(center.x - 53f * s + shieldShift, center.y - 6f * s + bob), size = Size(14f * s, 8f * s))

    // Right Arm: Connected Forearm + Oversized Robo Blaster Sidearm
    val gunStart = Offset(center.x + 34f * s + swing * 0.4f, center.y - 14f * s + bob)
    drawRoundRect(policeBlue, topLeft = Offset(center.x + 32f * s, center.y - 18f * s + bob), size = Size(14f * s, 14f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(whitePlate, topLeft = Offset(gunStart.x, gunStart.y - 9f * s), size = Size(36f * s, 16f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRect(color = DangerRed, topLeft = Offset(gunStart.x + 28f * s, gunStart.y - 6f * s), size = Size(8f * s, 10f * s))
}

private fun DrawScope.drawRoboRacerCruiserForm(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val drive = if (isAttacking) 14f * s else 0f
    val rumble = sin(idleWave * 4.0 * PI).toFloat() * 1.3f * s
    val policeBlue = if (isHit) Color.White else Color(0xFF0284C7)
    val whiteHull = if (isHit) Color.White else Color(0xFFF8FAFC)
    val darkGlass = if (isHit) Color.White else Color(0xFF0F172A)
    val gold = if (isHit) Color.White else MorphinGold

    // Turbo Pursuit Booster Exhaust
    val flameLen = (if (isAttacking) 30f else 14f) * s
    val exhaust = Path().apply {
        moveTo(center.x - 66f * s + drive, center.y + 8f * s + rumble)
        lineTo(center.x - 66f * s - flameLen + drive, center.y + 13f * s + rumble)
        lineTo(center.x - 66f * s + drive, center.y + 18f * s + rumble)
        close()
    }
    drawPath(exhaust, color = CyberCyan)

    // Intergalactic Police Interceptor Cruiser Chassis
    val body = Path().apply {
        moveTo(center.x - 68f * s + drive, center.y + 20f * s + rumble)
        lineTo(center.x - 66f * s + drive, center.y - 4f * s + rumble)
        lineTo(center.x - 28f * s + drive, center.y - 10f * s + rumble)
        lineTo(center.x - 10f * s + drive, center.y - 30f * s + rumble)
        lineTo(center.x + 24f * s + drive, center.y - 28f * s + rumble)
        lineTo(center.x + 42f * s + drive, center.y - 8f * s + rumble)
        lineTo(center.x + 70f * s + drive, center.y - 2f * s + rumble)
        lineTo(center.x + 72f * s + drive, center.y + 20f * s + rumble)
        close()
    }
    drawPath(body, color = policeBlue)
    drawPath(body, color = darkGlass, style = Stroke(width = 2.2f * s))

    // White Cruiser Door & Hood Stripes + Gold Sheriff Star Emblem
    drawRoundRect(
        color = whiteHull,
        topLeft = Offset(center.x - 36f * s + drive, center.y - 4f * s + rumble),
        size = Size(68f * s, 18f * s),
        cornerRadius = CornerRadius(4f * s, 4f * s),
    )
    drawCircle(color = gold, radius = 6.5f * s, center = Offset(center.x - 2f * s + drive, center.y + 5f * s + rumble))

    // Tinted Pursuit Canopy
    val canopy = Path().apply {
        moveTo(center.x - 24f * s + drive, center.y - 10f * s + rumble)
        lineTo(center.x - 8f * s + drive, center.y - 26f * s + rumble)
        lineTo(center.x + 20f * s + drive, center.y - 24f * s + rumble)
        lineTo(center.x + 34f * s + drive, center.y - 10f * s + rumble)
        close()
    }
    drawPath(canopy, color = darkGlass)

    // Flashing Red & Cyan Roof Siren Beacon
    drawRoundRect(
        color = darkGlass,
        topLeft = Offset(center.x - 6f * s + drive, center.y - 39f * s + rumble),
        size = Size(26f * s, 9f * s),
        cornerRadius = CornerRadius(3f * s, 3f * s),
    )
    drawCircle(color = DangerRed.copy(alpha = 0.65f + idleWave * 0.35f), radius = 4.5f * s, center = Offset(center.x + 1f * s + drive, center.y - 34.5f * s + rumble))
    drawCircle(color = CyberCyan.copy(alpha = 1f - idleWave * 0.35f), radius = 4.5f * s, center = Offset(center.x + 13f * s + drive, center.y - 34.5f * s + rumble))

    // High-Beam Headlight + Pursuit Wheels
    drawRoundRect(color = Color(0xFFFFF59D), topLeft = Offset(center.x + 58f * s + drive, center.y + 2f * s + rumble), size = Size(12f * s, 8f * s), cornerRadius = CornerRadius(2.5f * s, 2.5f * s))
    drawTurboWheel(Offset(center.x - 40f * s + drive, center.y + 22f * s), 16f * s, whiteHull, isHit, idleWave)
    drawTurboWheel(Offset(center.x + 42f * s + drive, center.y + 22f * s), 16f * s, whiteHull, isHit, idleWave)
}

private fun DrawScope.drawSamuraiStarChopperZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val hoverY = sin(idleWave * 2.0 * PI).toFloat() * 5f * s - 8f * s
    val lunge = if (isAttacking) 12f * s else 0f
    val emerald = if (isHit) Color.White else Color(0xFF15803D)
    val brightGreen = if (isHit) Color.White else DragonEmerald
    val darkSteel = if (isHit) Color.White else Color(0xFF0F172A)
    val gold = if (isHit) Color.White else MorphinGold

    // Spinning Overhead Shuriken Rotor Disk
    val rotorHalfSpan = (48f + sin(idleWave * 6.0 * PI).toFloat() * 14f) * s
    drawLine(
        color = gold,
        start = Offset(center.x - rotorHalfSpan + lunge * 0.3f, center.y - 42f * s + hoverY),
        end = Offset(center.x + rotorHalfSpan + lunge * 0.3f, center.y - 42f * s + hoverY),
        strokeWidth = 4.5f * s,
        cap = StrokeCap.Round,
    )
    drawOval(
        color = brightGreen.copy(alpha = 0.25f),
        topLeft = Offset(center.x - 56f * s + lunge * 0.3f, center.y - 47f * s + hoverY),
        size = Size(112f * s, 10f * s),
    )
    drawRect(darkSteel, Offset(center.x - 4f * s + lunge * 0.3f, center.y - 42f * s + hoverY), Size(8f * s, 14f * s))

    // Rear Tail Boom + Stabilizer Fin + Tail Rotor
    val tail = Path().apply {
        moveTo(center.x - 22f * s + lunge * 0.3f, center.y - 8f * s + hoverY)
        lineTo(center.x - 74f * s + lunge * 0.3f, center.y - 16f * s + hoverY)
        lineTo(center.x - 80f * s + lunge * 0.3f, center.y - 34f * s + hoverY)
        lineTo(center.x - 66f * s + lunge * 0.3f, center.y - 32f * s + hoverY)
        lineTo(center.x - 58f * s + lunge * 0.3f, center.y - 4f * s + hoverY)
        lineTo(center.x - 22f * s + lunge * 0.3f, center.y + 8f * s + hoverY)
        close()
    }
    drawPath(tail, color = emerald)
    drawPath(tail, color = gold, style = Stroke(width = 2f * s))
    drawCircle(gold, 6.5f * s, Offset(center.x - 72f * s + lunge * 0.3f, center.y - 24f * s + hoverY), style = Stroke(width = 2f * s))

    // Sleek Armored Gunship Fuselage
    val hull = Path().apply {
        moveTo(center.x - 30f * s + lunge * 0.5f, center.y + 18f * s + hoverY)
        lineTo(center.x - 26f * s + lunge * 0.5f, center.y - 26f * s + hoverY)
        lineTo(center.x + 26f * s + lunge * 0.5f, center.y - 24f * s + hoverY)
        lineTo(center.x + 68f * s + lunge, center.y + 4f * s + hoverY)
        lineTo(center.x + 56f * s + lunge, center.y + 18f * s + hoverY)
        close()
    }
    drawPath(hull, color = emerald)
    drawPath(hull, color = darkSteel, style = Stroke(width = 2.2f * s))

    // Emerald-Gold Samurai Star Emblem & Armored Cockpit Canopy
    val canopy = Path().apply {
        moveTo(center.x + 12f * s + lunge * 0.5f, center.y - 20f * s + hoverY)
        lineTo(center.x + 54f * s + lunge * 0.8f, center.y + 2f * s + hoverY)
        lineTo(center.x + 16f * s + lunge * 0.5f, center.y + 2f * s + hoverY)
        close()
    }
    drawPath(canopy, color = darkSteel)
    drawPath(canopy, color = CyberCyan.copy(alpha = 0.8f), style = Stroke(width = 1.6f * s))
    drawCircle(color = gold, radius = 8f * s, center = Offset(center.x - 4f * s + lunge * 0.5f, center.y - 4f * s + hoverY))
    drawCircle(color = brightGreen, radius = 4f * s, center = Offset(center.x - 4f * s + lunge * 0.5f, center.y - 4f * s + hoverY))

    // Landing Skids & Nose Rotary Cannon
    drawLine(darkSteel, Offset(center.x - 24f * s + lunge * 0.4f, center.y + 30f * s + hoverY), Offset(center.x + 42f * s + lunge * 0.4f, center.y + 30f * s + hoverY), strokeWidth = 4f * s, cap = StrokeCap.Round)
    drawLine(gold, Offset(center.x - 10f * s + lunge * 0.4f, center.y + 18f * s + hoverY), Offset(center.x - 14f * s + lunge * 0.4f, center.y + 30f * s + hoverY), strokeWidth = 3f * s)
    drawLine(gold, Offset(center.x + 24f * s + lunge * 0.4f, center.y + 18f * s + hoverY), Offset(center.x + 28f * s + lunge * 0.4f, center.y + 30f * s + hoverY), strokeWidth = 3f * s)
    drawRoundRect(darkSteel, Offset(center.x + 54f * s + lunge, center.y + 8f * s + hoverY), Size(20f * s, 7f * s), CornerRadius(3f * s, 3f * s))
}

private fun DrawScope.drawSamuraiStarBattleZord(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
    isBracing: Boolean,
) {
    val bob = sin(idleWave * PI).toFloat() * 3f * s
    val swing = if (isAttacking) 22f * s else 0f
    val emerald = if (isHit) Color.White else Color(0xFF15803D)
    val brightGreen = if (isHit) Color.White else DragonEmerald
    val silverJoint = if (isHit) Color.White else Color(0xFFCBD5E1)
    val darkSteel = if (isHit) Color.White else Color(0xFF0F172A)
    val gold = if (isHit) Color.White else MorphinGold

    // Agile Samurai Mech Legs (Silver Thighs + Emerald Shins + Gold Boots)
    drawRoundRect(silverJoint, Offset(center.x - 25f * s, center.y + 10f * s), Size(18f * s, 16f * s), CornerRadius(4f * s, 4f * s))
    drawRoundRect(silverJoint, Offset(center.x + 7f * s, center.y + 10f * s), Size(18f * s, 16f * s), CornerRadius(4f * s, 4f * s))
    drawRoundRect(emerald, Offset(center.x - 26f * s, center.y + 24f * s), Size(20f * s, 26f * s), CornerRadius(5f * s, 5f * s))
    drawRoundRect(emerald, Offset(center.x + 6f * s, center.y + 24f * s), Size(20f * s, 26f * s), CornerRadius(5f * s, 5f * s))
    drawRoundRect(gold, Offset(center.x - 29f * s, center.y + 44f * s), Size(24f * s, 11f * s), CornerRadius(4f * s, 4f * s))
    drawRoundRect(gold, Offset(center.x + 5f * s, center.y + 44f * s), Size(24f * s, 11f * s), CornerRadius(4f * s, 4f * s))

    // Connected Shoulder Pauldrons & Silver Upper Arms
    drawRoundRect(emerald, Offset(center.x - 46f * s, center.y - 34f * s + bob), Size(16f * s, 18f * s), CornerRadius(4f * s, 4f * s))
    drawRoundRect(emerald, Offset(center.x + 30f * s, center.y - 34f * s + bob), Size(16f * s, 18f * s), CornerRadius(4f * s, 4f * s))
    drawRoundRect(silverJoint, Offset(center.x - 44f * s, center.y - 18f * s + bob), Size(12f * s, 16f * s), CornerRadius(3f * s, 3f * s))
    drawRoundRect(silverJoint, Offset(center.x + 32f * s, center.y - 18f * s + bob), Size(12f * s, 16f * s), CornerRadius(3f * s, 3f * s))

    // Armored Samurai Torso + Chest Star Core
    drawRoundRect(emerald, Offset(center.x - 32f * s, center.y - 34f * s + bob), Size(64f * s, 48f * s), CornerRadius(8f * s, 8f * s))
    drawRoundRect(darkSteel, Offset(center.x - 22f * s, center.y - 26f * s + bob), Size(44f * s, 26f * s), CornerRadius(5f * s, 5f * s))
    drawCircle(gold, 9.5f * s, Offset(center.x, center.y - 13f * s + bob))
    drawCircle(brightGreen, 4.5f * s, Offset(center.x, center.y - 13f * s + bob))

    // Kabuto Samurai Helmet + Gold Crescent Crest
    drawRoundRect(emerald, Offset(center.x - 16f * s, center.y - 60f * s + bob), Size(32f * s, 24f * s), CornerRadius(6f * s, 6f * s))
    val crest = Path().apply {
        moveTo(center.x, center.y - 58f * s + bob)
        lineTo(center.x - 18f * s, center.y - 76f * s + bob)
        lineTo(center.x - 4f * s, center.y - 62f * s + bob)
        lineTo(center.x + 4f * s, center.y - 62f * s + bob)
        lineTo(center.x + 18f * s, center.y - 76f * s + bob)
        close()
    }
    drawPath(crest, color = gold)
    drawRoundRect(CyberCyan, Offset(center.x - 10f * s, center.y - 50f * s + bob), Size(20f * s, 6f * s), CornerRadius(2f * s, 2f * s))

    // Left Arm: Folding Rotor Shuriken Shield
    val shieldShift = if (isBracing) 14f * s else 0f
    drawCircle(gold, 17f * s, Offset(center.x - 44f * s + shieldShift, center.y - 4f * s + bob))
    drawCircle(darkSteel, 11f * s, Offset(center.x - 44f * s + shieldShift, center.y - 4f * s + bob))
    drawCircle(brightGreen, 5f * s, Offset(center.x - 44f * s + shieldShift, center.y - 4f * s + bob))

    // Right Arm: Connected Gauntlet + Samurai Star Saber
    drawRoundRect(gold, Offset(center.x + 31f * s + swing * 0.25f, center.y - 8f * s + bob), Size(12f * s, 10f * s), CornerRadius(3f * s, 3f * s))
    drawLine(
        color = Color(0xFFE2E8F0),
        start = Offset(center.x + 36f * s + swing * 0.3f, center.y - 4f * s + bob),
        end = Offset(center.x + 70f * s + swing * 0.6f, center.y - 46f * s + bob),
        strokeWidth = 6.5f * s,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = brightGreen,
        start = Offset(center.x + 38f * s + swing * 0.3f, center.y - 8f * s + bob),
        end = Offset(center.x + 68f * s + swing * 0.6f, center.y - 44f * s + bob),
        strokeWidth = 2.6f * s,
        cap = StrokeCap.Round,
    )
}

// ============================================================================================
// 4. CANONICAL COMBINED MEGAZORDS (TURBO, DINO, MEGA DRAGON, THUNDERSAURUS, DELTA, SOLARIS, SHOGUN, THUNDER)
// ============================================================================================

private fun DrawScope.drawTurboMegazordSprite(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
    isBracing: Boolean,
) {
    val bob = sin(idleWave * PI).toFloat() * 3.2f * s
    val swing = if (isAttacking) 22f * s else 0f
    val red = if (isHit) Color.White else Color(0xFFDC2626)
    val blue = if (isHit) Color.White else Color(0xFF2563EB)
    val green = if (isHit) Color.White else Color(0xFF16A34A)
    val yellow = if (isHit) Color.White else Color(0xFFEAB308)
    val pink = if (isHit) Color.White else Color(0xFFF43F5E)
    val chrome = if (isHit) Color.White else Color(0xFFCBD5E1)
    val darkSteel = if (isHit) Color.White else Color(0xFF111827)
    val gold = if (isHit) Color.White else MorphinGold

    // Legs: Silver Upper Thighs + Desert Thunder (Green left shin) & Dune Star/Wind Chaser (Yellow/Pink right leg & car-nose feet!)
    drawRoundRect(chrome, topLeft = Offset(center.x - 29f * s, center.y + 10f * s), size = Size(20f * s, 14f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(chrome, topLeft = Offset(center.x + 9f * s, center.y + 10f * s), size = Size(20f * s, 14f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(green, topLeft = Offset(center.x - 31f * s, center.y + 22f * s), size = Size(23f * s, 30f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(yellow, topLeft = Offset(center.x + 8f * s, center.y + 22f * s), size = Size(23f * s, 18f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(pink, topLeft = Offset(center.x + 8f * s, center.y + 36f * s), size = Size(23f * s, 16f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    // Car-nose boots
    drawRoundRect(darkSteel, topLeft = Offset(center.x - 34f * s, center.y + 46f * s), size = Size(30f * s, 11f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(darkSteel, topLeft = Offset(center.x + 6f * s, center.y + 46f * s), size = Size(30f * s, 11f * s), cornerRadius = CornerRadius(4f * s, 4f * s))

    // Mountain Blaster Blue Torso Backing, Heavy Wheel Pauldrons (#02) & Connected Blue/Chrome Arms
    drawRoundRect(blue, topLeft = Offset(center.x - 36f * s, center.y - 38f * s + bob), size = Size(72f * s, 50f * s), cornerRadius = CornerRadius(8f * s, 8f * s))
    drawRoundRect(chrome, topLeft = Offset(center.x - 48f * s, center.y - 24f * s + bob), size = Size(13f * s, 24f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(chrome, topLeft = Offset(center.x + 35f * s, center.y - 24f * s + bob), size = Size(13f * s, 24f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawTurboWheel(Offset(center.x - 45f * s, center.y - 28f * s + bob), 14f * s, gold, isHit, idleWave)
    drawTurboWheel(Offset(center.x + 45f * s, center.y - 28f * s + bob), 14f * s, gold, isHit, idleWave)

    // Red Lightning Vertical Car-Hood Chest Plate (#01) with twin Turbo Headlights
    val hoodChest = Path().apply {
        moveTo(center.x - 24f * s, center.y - 34f * s + bob)
        lineTo(center.x + 24f * s, center.y - 34f * s + bob)
        lineTo(center.x + 18f * s, center.y + 4f * s + bob)
        lineTo(center.x - 18f * s, center.y + 4f * s + bob)
        close()
    }
    drawPath(hoodChest, color = red)
    drawPath(hoodChest, color = gold, style = Stroke(width = 2.2f * s))
    drawRect(color = Color(0xFFFFF59D), topLeft = Offset(center.x - 18f * s, center.y - 24f * s + bob), size = Size(10f * s, 7f * s))
    drawRect(color = Color(0xFFFFF59D), topLeft = Offset(center.x + 8f * s, center.y - 24f * s + bob), size = Size(10f * s, 7f * s))

    // Helmet with Red Lightning Spoiler Crest & Glowing Visor
    drawRoundRect(blue, topLeft = Offset(center.x - 18f * s, center.y - 62f * s + bob), size = Size(36f * s, 25f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    val spoilerCrest = Path().apply {
        moveTo(center.x - 24f * s, center.y - 68f * s + bob)
        lineTo(center.x + 24f * s, center.y - 68f * s + bob)
        lineTo(center.x + 14f * s, center.y - 56f * s + bob)
        lineTo(center.x - 14f * s, center.y - 56f * s + bob)
        close()
    }
    drawPath(spoilerCrest, color = red)
    drawRoundRect(CyberCyan, topLeft = Offset(center.x - 11f * s, center.y - 50f * s + bob), size = Size(22f * s, 6.5f * s), cornerRadius = CornerRadius(2.5f * s, 2.5f * s))

    // Left Arm: Iconic Spinning Turbo Tire Shield
    val shieldShift = if (isBracing) 12f * s else 0f
    drawTurboWheel(Offset(center.x - 48f * s + shieldShift, center.y + 2f * s + bob), 18f * s, gold, isHit, idleWave)

    // Right Arm: Turbo Spinning Saber
    val swordBase = Offset(center.x + 42f * s + swing * 0.4f, center.y - 4f * s + bob)
    val swordTip = Offset(swordBase.x + 34f * s + swing * 0.55f, swordBase.y - 60f * s)
    drawLine(CyberCyan.copy(alpha = 0.55f), swordBase, swordTip, strokeWidth = 15f * s, cap = StrokeCap.Round)
    drawLine(Color(0xFFE2E8F0), swordBase, swordTip, strokeWidth = 7f * s, cap = StrokeCap.Round)
    drawLine(Color.White, swordBase, swordTip, strokeWidth = 2.6f * s, cap = StrokeCap.Round)
    drawCircle(color = gold, radius = 6f * s, center = swordBase)
}

private fun DrawScope.drawDinoMegazordSprite(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
    isCombined: Boolean,
    isBracing: Boolean,
) {
    val bob = sin(idleWave * PI).toFloat() * 3.2f * s
    val swing = if (isAttacking) 22f * s else 0f
    val red = if (isHit) Color.White else RangerCrimson
    val dark = if (isHit) Color.White else Color(0xFF1A202C)
    val steel = if (isHit) Color.White else Color(0xFFD8E1EC)
    val gold = if (isHit) Color.White else MorphinGold

    // Dorsal shoulder cannons (+ Dragonzord emerald-gold harness if Mega Dragonzord)
    if (isCombined) {
        drawRoundRect(DragonEmerald, topLeft = Offset(center.x - 50f * s, center.y - 70f * s + bob), size = Size(20f * s, 34f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
        drawRoundRect(DragonEmerald, topLeft = Offset(center.x + 30f * s, center.y - 70f * s + bob), size = Size(20f * s, 34f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
        drawRect(gold, Offset(center.x - 48f * s, center.y - 66f * s + bob), Size(16f * s, 6f * s))
        drawRect(gold, Offset(center.x + 32f * s, center.y - 66f * s + bob), Size(16f * s, 6f * s))
    } else {
        drawRoundRect(dark, topLeft = Offset(center.x - 32f * s, center.y - 62f * s + bob), size = Size(10f * s, 26f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
        drawRoundRect(dark, topLeft = Offset(center.x + 22f * s, center.y - 62f * s + bob), size = Size(10f * s, 26f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    }

    // Metallic Silver Upper Thighs + Blue Triceratops Left Lower Leg + Yellow Sabertooth Tiger Right Lower Leg
    drawRoundRect(steel, topLeft = Offset(center.x - 29f * s, center.y + 8f * s), size = Size(20f * s, 16f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(steel, topLeft = Offset(center.x + 9f * s, center.y + 8f * s), size = Size(20f * s, 16f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(if (isHit) Color.White else RangerBlue, topLeft = Offset(center.x - 31f * s, center.y + 22f * s), size = Size(23f * s, 32f * s), cornerRadius = CornerRadius(6f * s, 6f * s))
    drawRoundRect(if (isHit) Color.White else RangerYellow, topLeft = Offset(center.x + 8f * s, center.y + 22f * s), size = Size(23f * s, 32f * s), cornerRadius = CornerRadius(6f * s, 6f * s))
    drawRoundRect(dark, topLeft = Offset(center.x - 34f * s, center.y + 46f * s), size = Size(28f * s, 10f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(dark, topLeft = Offset(center.x + 6f * s, center.y + 46f * s), size = Size(28f * s, 10f * s), cornerRadius = CornerRadius(4f * s, 4f * s))

    // Crimson Tyrannosaurus Torso + Ptera Breastplate / Dragon V-Shield
    drawRoundRect(red, topLeft = Offset(center.x - 37f * s, center.y - 38f * s + bob), size = Size(74f * s, 46f * s), cornerRadius = CornerRadius(9f * s, 9f * s))
    if (isCombined) {
        val vPlate = Path().apply {
            moveTo(center.x - 32f * s, center.y - 35f * s + bob)
            lineTo(center.x, center.y - 3f * s + bob)
            lineTo(center.x + 32f * s, center.y - 35f * s + bob)
            lineTo(center.x + 18f * s, center.y - 35f * s + bob)
            lineTo(center.x, center.y - 16f * s + bob)
            lineTo(center.x - 18f * s, center.y - 35f * s + bob)
            close()
        }
        drawPath(vPlate, color = gold)
        drawPath(vPlate, color = DragonEmerald, style = Stroke(width = 2f * s))
    } else {
        val pteraChest = Path().apply {
            moveTo(center.x - 26f * s, center.y - 32f * s + bob)
            lineTo(center.x + 26f * s, center.y - 32f * s + bob)
            lineTo(center.x + 16f * s, center.y - 10f * s + bob)
            lineTo(center.x, center.y - 4f * s + bob)
            lineTo(center.x - 16f * s, center.y - 10f * s + bob)
            close()
        }
        drawPath(pteraChest, color = if (isHit) Color.White else Color(0xFFFF4D94))
        drawPath(pteraChest, color = gold, style = Stroke(width = 2f * s))
    }
    drawCircle(color = gold, radius = 6.5f * s, center = Offset(center.x, center.y - 16f * s + bob))

    // Black Mastodon Shoulders + Connected Silver Biceps & Black Forearms (+ Dragon Emerald Trim if combined)
    val shoulderCol = if (isHit) Color.White else if (isCombined) DragonEmerald else dark
    drawRoundRect(shoulderCol, topLeft = Offset(center.x - 50f * s, center.y - 42f * s + bob), size = Size(19f * s, 24f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(shoulderCol, topLeft = Offset(center.x + 31f * s, center.y - 42f * s + bob), size = Size(19f * s, 24f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(steel, topLeft = Offset(center.x - 48f * s, center.y - 20f * s + bob), size = Size(13f * s, 14f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(steel, topLeft = Offset(center.x + 35f * s, center.y - 20f * s + bob), size = Size(13f * s, 14f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(dark, topLeft = Offset(center.x + 34f * s + swing * 0.25f, center.y - 10f * s + bob), size = Size(14f * s, 13f * s), cornerRadius = CornerRadius(4f * s, 4f * s))

    // Horned Crown Helmet
    drawRoundRect(dark, topLeft = Offset(center.x - 19f * s, center.y - 64f * s + bob), size = Size(38f * s, 26f * s), cornerRadius = CornerRadius(6f * s, 6f * s))
    val leftHorn = Path().apply {
        moveTo(center.x - 14f * s, center.y - 58f * s + bob)
        lineTo(center.x - 28f * s, center.y - 82f * s + bob)
        lineTo(center.x - 5f * s, center.y - 62f * s + bob)
        close()
    }
    val rightHorn = Path().apply {
        moveTo(center.x + 14f * s, center.y - 58f * s + bob)
        lineTo(center.x + 28f * s, center.y - 82f * s + bob)
        lineTo(center.x + 5f * s, center.y - 62f * s + bob)
        close()
    }
    drawPath(leftHorn, color = gold)
    drawPath(rightHorn, color = gold)
    drawRoundRect(CyberCyan, topLeft = Offset(center.x - 11f * s, center.y - 52f * s + bob), size = Size(22f * s, 6.5f * s), cornerRadius = CornerRadius(3f * s, 3f * s))

    // Mastodon Shield Left Arm
    val shieldShift = if (isBracing) 10f * s else 0f
    val shield = Path().apply {
        moveTo(center.x - 58f * s + shieldShift, center.y - 16f * s + bob)
        lineTo(center.x - 36f * s + shieldShift, center.y - 20f * s + bob)
        lineTo(center.x - 38f * s + shieldShift, center.y + 12f * s + bob)
        lineTo(center.x - 50f * s + shieldShift, center.y + 20f * s + bob)
        lineTo(center.x - 62f * s + shieldShift, center.y + 8f * s + bob)
        close()
    }
    drawPath(shield, color = dark)
    drawPath(shield, color = gold, style = Stroke(width = 2.4f * s))

    // Power Sword Right Arm (+ Dragon Emerald Aura when Mega Dragonzord)
    val swordBase = Offset(center.x + 42f * s + swing * 0.4f, center.y - 4f * s + bob)
    val swordTip = Offset(swordBase.x + 32f * s + swing * 0.5f, swordBase.y - 60f * s)
    drawLine((if (isCombined) DragonEmerald else gold).copy(alpha = 0.55f), swordBase, swordTip, strokeWidth = 15f * s, cap = StrokeCap.Round)
    drawLine(steel, swordBase, swordTip, strokeWidth = 7f * s, cap = StrokeCap.Round)
    drawLine(Color.White, swordBase, swordTip, strokeWidth = 2.8f * s, cap = StrokeCap.Round)
}

private fun DrawScope.drawThundersaurusSprite(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    // TV-canon Dino Thunder Thundersaurus Megazord fallback
    val bob = sin(idleWave * PI).toFloat() * 3.0f * s
    val swing = if (isAttacking) 20f * s else 0f
    val ink = if (isHit) Color.White else Color(0xFF05070C)
    val red = if (isHit) Color.White else Color(0xFFD6222E)
    val gold = if (isHit) Color.White else Color(0xFFE8B838)
    val hornGold = if (isHit) Color.White else Color(0xFFD49A42)
    val silver = if (isHit) Color.White else Color(0xFFE6ECF4)
    val dark = if (isHit) Color.White else Color(0xFF1A1F2B)
    val triceraBlue = if (isHit) Color.White else Color(0xFF265CC4)

    // Silver thighs & knee joints
    drawRoundRect(silver, topLeft = Offset(center.x - 28f * s, center.y + 8f * s), size = Size(19f * s, 18f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(silver, topLeft = Offset(center.x + 9f * s, center.y + 8f * s), size = Size(19f * s, 18f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    // Crimson Tyrannozord lower legs + tall engraved gold outer shin guards
    drawRoundRect(red, topLeft = Offset(center.x - 34f * s, center.y + 22f * s), size = Size(25f * s, 30f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(red, topLeft = Offset(center.x + 9f * s, center.y + 22f * s), size = Size(25f * s, 30f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(gold, topLeft = Offset(center.x - 27f * s, center.y + 20f * s), size = Size(11f * s, 30f * s), cornerRadius = CornerRadius(2f * s, 2f * s))
    drawRoundRect(gold, topLeft = Offset(center.x + 16f * s, center.y + 20f * s), size = Size(11f * s, 30f * s), cornerRadius = CornerRadius(2f * s, 2f * s))
    // Black dinosaur feet with 3 golden toe claws
    drawRoundRect(dark, topLeft = Offset(center.x - 37f * s, center.y + 48f * s), size = Size(30f * s, 10f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(dark, topLeft = Offset(center.x + 7f * s, center.y + 48f * s), size = Size(30f * s, 10f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    for (toe in 0..2) {
        drawRect(gold, Offset(center.x - 35f * s + toe * 9f * s, center.y + 53f * s), Size(6.5f * s, 4.5f * s))
        drawRect(gold, Offset(center.x + 10f * s + toe * 9f * s, center.y + 53f * s), Size(6.5f * s, 4.5f * s))
    }

    // Viewer-left curved cobalt-blue Tricera tail spire & gold shoulder plates
    val spire = Path().apply {
        moveTo(center.x - 52f * s, center.y - 36f * s + bob)
        lineTo(center.x - 36f * s, center.y - 68f * s + bob)
        lineTo(center.x - 28f * s, center.y - 36f * s + bob)
        close()
    }
    drawPath(spire, color = triceraBlue)
    drawRoundRect(gold, topLeft = Offset(center.x - 54f * s, center.y - 38f * s + bob), size = Size(24f * s, 14f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(gold, topLeft = Offset(center.x + 30f * s, center.y - 38f * s + bob), size = Size(24f * s, 14f * s), cornerRadius = CornerRadius(3f * s, 3f * s))

    // Viewer-left cobalt-blue Tricera head arm + twin tan-gold serrated horns
    drawRoundRect(triceraBlue, topLeft = Offset(center.x - 62f * s, center.y - 18f * s + bob), size = Size(26f * s, 24f * s), cornerRadius = CornerRadius(7f * s, 7f * s))
    drawLine(hornGold, Offset(center.x - 54f * s, center.y - 4f * s + bob), Offset(center.x - 76f * s, center.y + 18f * s + bob), strokeWidth = 5.5f * s, cap = StrokeCap.Round)
    drawLine(hornGold, Offset(center.x - 46f * s, center.y + 2f * s + bob), Offset(center.x - 68f * s, center.y + 24f * s + bob), strokeWidth = 5.5f * s, cap = StrokeCap.Round)

    // Viewer-right tapered crimson Tyranno tail-drill arm with silver spikes
    val drillTip = Offset(center.x + 76f * s + swing * 0.5f, center.y + 34f * s + bob)
    val drillPath = Path().apply {
        moveTo(center.x + 30f * s, center.y - 20f * s + bob)
        lineTo(center.x + 48f * s, center.y - 26f * s + bob)
        lineTo(drillTip.x, drillTip.y)
        close()
    }
    drawPath(drillPath, color = red)
    drawLine(silver, Offset(center.x + 40f * s, center.y - 18f * s + bob), drillTip, strokeWidth = 4.5f * s, cap = StrokeCap.Round)

    // Golden Ptera V-bib chest shield + white side triangles + crimson Tyranno chest head
    val pteraBib = Path().apply {
        moveTo(center.x - 32f * s, center.y - 36f * s + bob)
        lineTo(center.x + 32f * s, center.y - 36f * s + bob)
        lineTo(center.x + 20f * s, center.y + 2f * s + bob)
        lineTo(center.x, center.y + 14f * s + bob)
        lineTo(center.x - 20f * s, center.y + 2f * s + bob)
        close()
    }
    drawPath(pteraBib, color = gold)
    drawPath(pteraBib, color = silver, style = Stroke(width = 2.4f * s))
    // Crimson Tyranno head centered at upper chest (enlarged iconic chest silhouette)
    drawRoundRect(red, topLeft = Offset(center.x - 19f * s, center.y - 36f * s + bob), size = Size(38f * s, 25f * s), cornerRadius = CornerRadius(7f * s, 7f * s))
    drawRect(silver, Offset(center.x - 13f * s, center.y - 18f * s + bob), Size(26f * s, 4.5f * s))
    // Vertical black/silver Ptera beak fin + black waist belt
    drawRoundRect(dark, topLeft = Offset(center.x - 30f * s, center.y - 2f * s + bob), size = Size(60f * s, 13f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(silver, topLeft = Offset(center.x - 4.5f * s, center.y - 16f * s + bob), size = Size(9f * s, 22f * s), cornerRadius = CornerRadius(3f * s, 3f * s))

    // Black dome helmet + 3 upright golden crest fins + silver robot face
    drawRoundRect(dark, topLeft = Offset(center.x - 16f * s, center.y - 58f * s + bob), size = Size(32f * s, 22f * s), cornerRadius = CornerRadius(8f * s, 8f * s))
    drawRoundRect(gold, topLeft = Offset(center.x - 3f * s, center.y - 72f * s + bob), size = Size(6f * s, 18f * s), cornerRadius = CornerRadius(2f * s, 2f * s))
    drawRoundRect(gold, topLeft = Offset(center.x - 18f * s, center.y - 68f * s + bob), size = Size(4.5f * s, 16f * s), cornerRadius = CornerRadius(2f * s, 2f * s))
    drawRoundRect(gold, topLeft = Offset(center.x + 13.5f * s, center.y - 68f * s + bob), size = Size(4.5f * s, 16f * s), cornerRadius = CornerRadius(2f * s, 2f * s))
    drawRoundRect(silver, topLeft = Offset(center.x - 10f * s, center.y - 47f * s + bob), size = Size(20f * s, 10f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(ink, topLeft = Offset(center.x - 9f * s, center.y - 46f * s + bob), size = Size(18f * s, 4f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))
}

private fun DrawScope.drawDeltaSquadMegazordSprite(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
    isBracing: Boolean,
) {
    val bob = sin(idleWave * PI).toFloat() * 3.0f * s
    val swing = if (isAttacking) 20f * s else 0f
    val blue = if (isHit) Color.White else RangerBlue
    val dark = if (isHit) Color.White else Color(0xFF1A202C)
    val steel = if (isHit) Color.White else Color(0xFFD8E1EC)

    // Patrol Lightbar Overhead
    drawRoundRect(dark, topLeft = Offset(center.x - 32f * s, center.y - 74f * s + bob), size = Size(64f * s, 10f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawCircle(RangerCrimson.copy(alpha = 0.75f + idleWave * 0.25f), radius = 5.5f * s, center = Offset(center.x - 20f * s, center.y - 69f * s + bob))
    drawCircle(CyberCyan.copy(alpha = 1f - idleWave * 0.25f), radius = 5.5f * s, center = Offset(center.x + 20f * s, center.y - 69f * s + bob))

    // Silver Upper Thighs + Runner Blue/Yellow Lower Legs
    drawRoundRect(steel, topLeft = Offset(center.x - 29f * s, center.y + 10f * s), size = Size(20f * s, 15f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(steel, topLeft = Offset(center.x + 9f * s, center.y + 10f * s), size = Size(20f * s, 15f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(Color(0xFF1E88E5), topLeft = Offset(center.x - 31f * s, center.y + 22f * s), size = Size(23f * s, 32f * s), cornerRadius = CornerRadius(6f * s, 6f * s))
    drawRoundRect(RangerYellow, topLeft = Offset(center.x + 8f * s, center.y + 22f * s), size = Size(23f * s, 32f * s), cornerRadius = CornerRadius(6f * s, 6f * s))
    drawRoundRect(dark, topLeft = Offset(center.x - 34f * s, center.y + 46f * s), size = Size(28f * s, 10f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(dark, topLeft = Offset(center.x + 6f * s, center.y + 46f * s), size = Size(28f * s, 10f * s), cornerRadius = CornerRadius(4f * s, 4f * s))

    // Torso, Connected Silver/Green/Pink Arms & #1 Shield Plate
    drawRoundRect(blue, topLeft = Offset(center.x - 37f * s, center.y - 38f * s + bob), size = Size(74f * s, 48f * s), cornerRadius = CornerRadius(9f * s, 9f * s))
    drawRoundRect(DragonEmerald, topLeft = Offset(center.x - 49f * s, center.y - 36f * s + bob), size = Size(14f * s, 22f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(Color(0xFFF43F5E), topLeft = Offset(center.x + 35f * s, center.y - 36f * s + bob), size = Size(14f * s, 22f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(steel, topLeft = Offset(center.x - 20f * s, center.y - 31f * s + bob), size = Size(40f * s, 26f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRect(RangerCrimson, Offset(center.x - 4f * s, center.y - 27f * s + bob), Size(8f * s, 18f * s))

    // Helmet
    drawRoundRect(blue, topLeft = Offset(center.x - 19f * s, center.y - 62f * s + bob), size = Size(38f * s, 25f * s), cornerRadius = CornerRadius(6f * s, 6f * s))
    drawRoundRect(CyberCyan, topLeft = Offset(center.x - 11f * s, center.y - 52f * s + bob), size = Size(22f * s, 6.5f * s), cornerRadius = CornerRadius(3f * s, 3f * s))

    // Left Arm Barrier / Containment Clamp
    val cuffX = if (isBracing) 10f * s else 0f
    drawRoundRect(steel, topLeft = Offset(center.x - 54f * s + cuffX, center.y - 16f * s + bob), size = Size(16f * s, 30f * s), cornerRadius = CornerRadius(5f * s, 5f * s))

    // Right Arm Judgment Blaster
    val muzzleStart = Offset(center.x + 38f * s + swing * 0.35f, center.y - 10f * s + bob)
    drawRoundRect(dark, topLeft = Offset(muzzleStart.x, muzzleStart.y - 8f * s), size = Size(34f * s, 16f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRect(CyberCyan, Offset(muzzleStart.x + 28f * s, muzzleStart.y - 5f * s), Size(8f * s, 10f * s))
}

private fun DrawScope.drawSolarisTitanMegazordSprite(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val bob = sin(idleWave * PI).toFloat() * 3.0f * s
    val swing = if (isAttacking) 20f * s else 0f
    val gold = if (isHit) Color.White else MorphinGold
    val violet = if (isHit) Color.White else ShadowViolet
    val chrome = if (isHit) Color.White else Color(0xFFCBD5E1)
    val dark = if (isHit) Color.White else Color(0xFF1A202C)

    // Arcane Solar Wings
    val leftWing = Path().apply {
        moveTo(center.x - 24f * s, center.y - 24f * s + bob)
        lineTo(center.x - 74f * s, center.y - 54f * s + bob)
        lineTo(center.x - 58f * s, center.y - 4f * s + bob)
        close()
    }
    val rightWing = Path().apply {
        moveTo(center.x + 24f * s, center.y - 24f * s + bob)
        lineTo(center.x + 74f * s, center.y - 54f * s + bob)
        lineTo(center.x + 58f * s, center.y - 4f * s + bob)
        close()
    }
    drawPath(leftWing, color = gold.copy(alpha = 0.90f))
    drawPath(rightWing, color = gold.copy(alpha = 0.90f))

    // Silver Upper Thighs + Cowcatcher Locomotive Shins & Gold Boots
    drawRoundRect(chrome, topLeft = Offset(center.x - 29f * s, center.y + 10f * s), size = Size(20f * s, 15f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(chrome, topLeft = Offset(center.x + 9f * s, center.y + 10f * s), size = Size(20f * s, 15f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(violet, topLeft = Offset(center.x - 31f * s, center.y + 22f * s), size = Size(23f * s, 32f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(violet, topLeft = Offset(center.x + 8f * s, center.y + 22f * s), size = Size(23f * s, 32f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(gold, topLeft = Offset(center.x - 34f * s, center.y + 44f * s), size = Size(28f * s, 12f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(gold, topLeft = Offset(center.x + 6f * s, center.y + 44f * s), size = Size(28f * s, 12f * s), cornerRadius = CornerRadius(4f * s, 4f * s))

    // Golden Locomotive Boiler Chest & Connected Shoulder/Arm Gauntlets
    drawRoundRect(gold, topLeft = Offset(center.x - 37f * s, center.y - 38f * s + bob), size = Size(74f * s, 48f * s), cornerRadius = CornerRadius(10f * s, 10f * s))
    drawRoundRect(violet, topLeft = Offset(center.x - 49f * s, center.y - 34f * s + bob), size = Size(14f * s, 32f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(violet, topLeft = Offset(center.x + 35f * s, center.y - 34f * s + bob), size = Size(14f * s, 32f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawCircle(color = dark, radius = 16f * s, center = Offset(center.x, center.y - 16f * s + bob))
    drawCircle(color = CyberCyan, radius = 8f * s, center = Offset(center.x, center.y - 16f * s + bob))

    // Smokestack Crown Helmet
    drawRoundRect(gold, topLeft = Offset(center.x - 18f * s, center.y - 64f * s + bob), size = Size(36f * s, 26f * s), cornerRadius = CornerRadius(6f * s, 6f * s))
    drawRect(dark, Offset(center.x - 8f * s, center.y - 76f * s + bob), Size(16f * s, 12f * s))
    drawRoundRect(CyberCyan, topLeft = Offset(center.x - 11f * s, center.y - 52f * s + bob), size = Size(22f * s, 6f * s), cornerRadius = CornerRadius(3f * s, 3f * s))

    // Solaris Steam Lance / Spear
    val spearBase = Offset(center.x + 42f * s + swing * 0.4f, center.y + 6f * s + bob)
    val spearTip = Offset(spearBase.x + 30f * s + swing * 0.5f, spearBase.y - 68f * s)
    drawLine(violet, spearBase, spearTip, strokeWidth = 10f * s, cap = StrokeCap.Round)
    drawLine(gold, spearBase, spearTip, strokeWidth = 5f * s, cap = StrokeCap.Round)
}

private fun DrawScope.drawShogunMegazordSprite(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
    withFalcon: Boolean,
) {
    // TV-canon Shogun Megazord & Shogun Mega Falconzord (references: mmpr-zrds-shogunmega.png & a318229ff88ec4e09812ede2511dd38d.jpg)
    val bob = sin(idleWave * PI).toFloat() * 3.0f * s
    val swing = if (isAttacking) 22f * s else 0f
    val stone = if (isHit) Color.White else Color(0xFF222834)
    val stoneLight = if (isHit) Color.White else Color(0xFF3A4456)
    val white = if (isHit) Color.White else Color(0xFFF3F6FA)
    val crimson = if (isHit) Color.White else Color(0xFFD9262E)
    val gold = if (isHit) Color.White else Color(0xFFE6C24C)
    val wolfBlue = if (isHit) Color.White else Color(0xFF1E56A8)
    val bearYellow = if (isHit) Color.White else Color(0xFFEEC036)

    // White Falcon Wings Behind Shoulders if Shogun Mega Falconzord Combination
    if (withFalcon) {
        val leftWing = Path().apply {
            moveTo(center.x - 24f * s, center.y - 32f * s + bob)
            lineTo(center.x - 96f * s, center.y - 78f * s + bob)
            lineTo(center.x - 84f * s, center.y - 18f * s + bob)
            lineTo(center.x - 46f * s, center.y + 4f * s + bob)
            close()
        }
        val rightWing = Path().apply {
            moveTo(center.x + 24f * s, center.y - 32f * s + bob)
            lineTo(center.x + 96f * s, center.y - 78f * s + bob)
            lineTo(center.x + 84f * s, center.y - 18f * s + bob)
            lineTo(center.x + 46f * s, center.y + 4f * s + bob)
            close()
        }
        drawPath(leftWing, color = white)
        drawPath(rightWing, color = white)
        drawPath(leftWing, color = crimson, style = Stroke(width = 2.6f * s))
        drawPath(rightWing, color = crimson, style = Stroke(width = 2.6f * s))
    }

    // Red-and-Gold Upper Thighs + Heavy Castle-Stone Legs (Yellow Bear Right Leg + Black Frog Left Leg)
    drawRoundRect(crimson, topLeft = Offset(center.x - 29f * s, center.y + 10f * s), size = Size(20f * s, 14f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(crimson, topLeft = Offset(center.x + 9f * s, center.y + 10f * s), size = Size(20f * s, 14f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawCircle(gold, radius = 5f * s, center = Offset(center.x - 19f * s, center.y + 17f * s))
    drawCircle(gold, radius = 5f * s, center = Offset(center.x + 19f * s, center.y + 17f * s))

    // Castle-stone flared lower legs with gold roof trims
    drawRoundRect(stone, topLeft = Offset(center.x - 36f * s, center.y + 23f * s), size = Size(29f * s, 34f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(stone, topLeft = Offset(center.x + 7f * s, center.y + 23f * s), size = Size(29f * s, 34f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRect(bearYellow, Offset(center.x - 13f * s, center.y + 26f * s), Size(6f * s, 26f * s))
    drawRect(gold, Offset(center.x - 35f * s, center.y + 29f * s), Size(27f * s, 4.5f * s))
    drawRect(gold, Offset(center.x + 8f * s, center.y + 29f * s), Size(27f * s, 4.5f * s))
    drawRect(crimson, Offset(center.x - 36f * s, center.y + 53f * s), Size(29f * s, 3.5f * s))
    drawRect(crimson, Offset(center.x + 7f * s, center.y + 53f * s), Size(29f * s, 3.5f * s))

    // Castle-Roof Hip Skirt with Twin White Triangular Gables
    val skirt = Path().apply {
        moveTo(center.x - 31f * s, center.y - 5f * s + bob)
        lineTo(center.x + 31f * s, center.y - 5f * s + bob)
        lineTo(center.x + 41f * s, center.y + 13f * s + bob)
        lineTo(center.x - 41f * s, center.y + 13f * s + bob)
        close()
    }
    drawPath(skirt, color = stone)
    drawPath(skirt, color = stoneLight, style = Stroke(width = 2.0f * s))
    val leftGable = Path().apply {
        moveTo(center.x - 28f * s, center.y + 7f * s + bob)
        lineTo(center.x - 16f * s, center.y - 2f * s + bob)
        lineTo(center.x - 4f * s, center.y + 7f * s + bob)
        close()
    }
    val rightGable = Path().apply {
        moveTo(center.x + 4f * s, center.y + 7f * s + bob)
        lineTo(center.x + 16f * s, center.y - 2f * s + bob)
        lineTo(center.x + 28f * s, center.y + 7f * s + bob)
        close()
    }
    drawPath(leftGable, color = white)
    drawPath(rightGable, color = white)

    // Black Castle-Fortress Torso with Golden Pentagonal "忍" Crest
    drawRoundRect(stone, topLeft = Offset(center.x - 33f * s, center.y - 40f * s + bob), size = Size(66f * s, 37f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRect(crimson, Offset(center.x - 24f * s, center.y - 16f * s + bob), Size(48f * s, 6f * s))
    val chestCrest = Path().apply {
        moveTo(center.x, center.y - 36f * s + bob)
        lineTo(center.x + 17f * s, center.y - 23f * s + bob)
        lineTo(center.x + 12f * s, center.y - 10f * s + bob)
        lineTo(center.x - 12f * s, center.y - 10f * s + bob)
        lineTo(center.x - 17f * s, center.y - 23f * s + bob)
        close()
    }
    drawPath(chestCrest, color = gold)
    drawPath(chestCrest, color = white, style = Stroke(width = 2.0f * s))
    // Stylized kanji emblem bars inside pentagonal seal
    drawRect(stone, Offset(center.x - 7f * s, center.y - 27f * s + bob), Size(14f * s, 3f * s))
    drawRect(stone, Offset(center.x - 2f * s, center.y - 27f * s + bob), Size(4f * s, 12f * s))

    // Blue Wolf Right Arm (viewer-left) & White Crane Left Arm (viewer-right) with Black Castle Gauntlets
    drawRoundRect(stone, topLeft = Offset(center.x - 53f * s, center.y - 44f * s + bob), size = Size(20f * s, 26f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRect(wolfBlue, Offset(center.x - 51f * s, center.y - 28f * s + bob), Size(16f * s, 14f * s))
    drawRoundRect(stone, topLeft = Offset(center.x - 55f * s, center.y - 16f * s + bob), size = Size(20f * s, 22f * s), cornerRadius = CornerRadius(5f * s, 5f * s))

    drawRoundRect(white, topLeft = Offset(center.x + 33f * s, center.y - 44f * s + bob), size = Size(20f * s, 26f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRect(stone, Offset(center.x + 35f * s, center.y - 42f * s + bob), Size(16f * s, 10f * s))
    drawRoundRect(stone, topLeft = Offset(center.x + 35f * s, center.y - 16f * s + bob), size = Size(20f * s, 22f * s), cornerRadius = CornerRadius(5f * s, 5f * s))

    // White Crane-Crest Helmet + Yellow V-Horns + Blue Robot Face
    drawRoundRect(white, topLeft = Offset(center.x - 16f * s, center.y - 64f * s + bob), size = Size(32f * s, 24f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(wolfBlue, topLeft = Offset(center.x - 9f * s, center.y - 55f * s + bob), size = Size(18f * s, 13f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRect(crimson, Offset(center.x - 8f * s, center.y - 54f * s + bob), Size(16f * s, 3.5f * s))
    // White vertical crane spire + sweeping yellow V-horns
    drawRoundRect(white, topLeft = Offset(center.x - 4.5f * s, center.y - 80f * s + bob), size = Size(9f * s, 18f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawLine(gold, Offset(center.x - 10f * s, center.y - 58f * s + bob), Offset(center.x - 34f * s, center.y - 74f * s + bob), strokeWidth = 4.2f * s, cap = StrokeCap.Round)
    drawLine(gold, Offset(center.x + 10f * s, center.y - 58f * s + bob), Offset(center.x + 34f * s, center.y - 74f * s + bob), strokeWidth = 4.2f * s, cap = StrokeCap.Round)

    // Twin White-and-Gold 4-Barrel Red-Tipped Shoulder/Chest Cannons for Shogun Mega Falconzord!
    if (withFalcon) {
        drawRoundRect(white, topLeft = Offset(center.x - 36f * s, center.y - 44f * s + bob), size = Size(16f * s, 36f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
        drawRoundRect(white, topLeft = Offset(center.x + 20f * s, center.y - 44f * s + bob), size = Size(16f * s, 36f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
        for (i in 0..3) {
            val cy = center.y - (38f - i * 8.5f) * s + bob
            drawCircle(crimson, radius = 4.2f * s, center = Offset(center.x - 28f * s, cy))
            drawCircle(stone, radius = 2.0f * s, center = Offset(center.x - 28f * s, cy))
            drawCircle(crimson, radius = 4.2f * s, center = Offset(center.x + 28f * s, cy))
            drawCircle(stone, radius = 2.0f * s, center = Offset(center.x + 28f * s, cy))
        }
    }

    // Blazing Shogun Fire Saber (curved golden fish-guard blade)
    val swordBase = Offset(center.x + 44f * s + swing * 0.4f, center.y - 4f * s + bob)
    val swordTip = Offset(swordBase.x + 34f * s + swing * 0.55f, swordBase.y - 68f * s)
    drawLine(Color(0xFFFF5722).copy(alpha = 0.65f), swordBase, swordTip, strokeWidth = 17f * s, cap = StrokeCap.Round)
    drawLine(gold, swordBase, swordTip, strokeWidth = 8.5f * s, cap = StrokeCap.Round)
    drawLine(white, swordBase, swordTip, strokeWidth = 3.0f * s, cap = StrokeCap.Round)
}

private fun DrawScope.drawThunderNinjaMegazordSprite(
    center: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val bob = sin(idleWave * PI).toFloat() * 3.0f * s
    val swing = if (isAttacking) 22f * s else 0f
    val crimson = if (isHit) Color.White else Color(0xFFA31621)
    val crimsonDark = if (isHit) Color.White else Color(0xFF6B0F1A)
    val cobalt = if (isHit) Color.White else Color(0xFF1D4ED8)
    val navyArmor = if (isHit) Color.White else Color(0xFF0F1D3A)
    val chrome = if (isHit) Color.White else Color(0xFFD1D9E6)
    val chromeShade = if (isHit) Color.White else Color(0xFF8A99AD)
    val gold = if (isHit) Color.White else MorphinGold
    val goldHi = if (isHit) Color.White else Color(0xFFFFF3B0)
    val dark = if (isHit) Color.White else Color(0xFF0D111A)

    // 1. Metallic Silver Upper Thighs (3/4 right stance) & Heavy Dark-Navy Lower Legs with Gold-Trimmed Cobalt Shin Plates
    val leftLegX = center.x - 28f * s
    val rightLegX = center.x + 8f * s
    // Silver thighs
    drawRoundRect(chromeShade, topLeft = Offset(leftLegX + 2f * s, center.y + 8f * s), size = Size(18f * s, 16f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(chrome, topLeft = Offset(rightLegX + 2f * s, center.y + 8f * s), size = Size(19f * s, 16f * s), cornerRadius = CornerRadius(3f * s, 3f * s))

    // Bulky dark-navy lower legs (from Navy Beetlezord rear chassis)
    drawRoundRect(navyArmor, topLeft = Offset(leftLegX - 2f * s, center.y + 21f * s), size = Size(25f * s, 30f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(navyArmor, topLeft = Offset(rightLegX - 1f * s, center.y + 21f * s), size = Size(26f * s, 30f * s), cornerRadius = CornerRadius(4f * s, 4f * s))

    // 3 outer silver hydraulic piston cylinders on each calf
    for (i in 0..2) {
        val hy = center.y + (24f + i * 8.5f) * s
        drawRoundRect(chromeShade, topLeft = Offset(leftLegX - 6f * s, hy), size = Size(5f * s, 5.5f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))
        drawRoundRect(chrome, topLeft = Offset(rightLegX + 23f * s, hy), size = Size(5.5f * s, 5.5f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))
    }

    // Gold knee blocks + Gold-trimmed Cobalt-Blue Shin Plates with twin horizontal gold bars
    drawRoundRect(gold, topLeft = Offset(leftLegX + 14f * s, center.y + 25f * s), size = Size(6f * s, 6f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))
    drawRoundRect(gold, topLeft = Offset(rightLegX + 3f * s, center.y + 25f * s), size = Size(6f * s, 6f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))

    drawRoundRect(gold, topLeft = Offset(leftLegX + 2f * s, center.y + 31f * s), size = Size(17f * s, 16f * s), cornerRadius = CornerRadius(2.5f * s, 2.5f * s))
    drawRoundRect(cobalt, topLeft = Offset(leftLegX + 3.5f * s, center.y + 32.5f * s), size = Size(14f * s, 13f * s), cornerRadius = CornerRadius(2f * s, 2f * s))
    drawLine(goldHi, Offset(leftLegX + 5.5f * s, center.y + 37f * s), Offset(leftLegX + 15.5f * s, center.y + 37f * s), strokeWidth = 1.8f * s)
    drawLine(goldHi, Offset(leftLegX + 5.5f * s, center.y + 41f * s), Offset(leftLegX + 15.5f * s, center.y + 41f * s), strokeWidth = 1.8f * s)

    drawRoundRect(gold, topLeft = Offset(rightLegX + 4f * s, center.y + 31f * s), size = Size(18f * s, 16f * s), cornerRadius = CornerRadius(2.5f * s, 2.5f * s))
    drawRoundRect(cobalt, topLeft = Offset(rightLegX + 5.5f * s, center.y + 32.5f * s), size = Size(15f * s, 13f * s), cornerRadius = CornerRadius(2f * s, 2f * s))
    drawLine(goldHi, Offset(rightLegX + 7.5f * s, center.y + 37f * s), Offset(rightLegX + 18.5f * s, center.y + 37f * s), strokeWidth = 1.8f * s)
    drawLine(goldHi, Offset(rightLegX + 7.5f * s, center.y + 41f * s), Offset(rightLegX + 18.5f * s, center.y + 41f * s), strokeWidth = 1.8f * s)

    // Cobalt-blue & gold armored feet (angled 3/4 right)
    drawRoundRect(dark, topLeft = Offset(leftLegX - 3f * s, center.y + 48f * s), size = Size(26f * s, 9f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(gold, topLeft = Offset(leftLegX + 1f * s, center.y + 49f * s), size = Size(18f * s, 7f * s), cornerRadius = CornerRadius(2f * s, 2f * s))
    drawRoundRect(cobalt, topLeft = Offset(leftLegX + 2.5f * s, center.y + 50f * s), size = Size(15f * s, 5f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))

    drawRoundRect(dark, topLeft = Offset(rightLegX, center.y + 48f * s), size = Size(28f * s, 9f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(gold, topLeft = Offset(rightLegX + 4f * s, center.y + 49f * s), size = Size(20f * s, 7f * s), cornerRadius = CornerRadius(2f * s, 2f * s))
    drawRoundRect(cobalt, topLeft = Offset(rightLegX + 5.5f * s, center.y + 50f * s), size = Size(17f * s, 5f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))

    // 2. Black Tank-Tread Shoulders (from Crimson Beetle treads) + Silver Hydraulic Cylinders & Heavy Silver-Knuckled Fists
    val leftShoulderX = center.x - 53f * s
    val rightShoulderX = center.x + 31f * s
    val shoulderY = center.y - 44f * s + bob

    // Left (rear-side) tank-tread shoulder block & arm
    drawRoundRect(dark, topLeft = Offset(leftShoulderX, shoulderY), size = Size(21f * s, 26f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(gold, topLeft = Offset(leftShoulderX + 3f * s, shoulderY - 4f * s), size = Size(5f * s, 4f * s), cornerRadius = CornerRadius(1f * s, 1f * s))
    drawRoundRect(gold, topLeft = Offset(leftShoulderX + 12f * s, shoulderY - 4f * s), size = Size(5f * s, 4f * s), cornerRadius = CornerRadius(1f * s, 1f * s))
    drawRoundRect(chromeShade, topLeft = Offset(leftShoulderX + 2f * s, shoulderY + 10f * s), size = Size(16f * s, 4f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))
    drawRoundRect(chromeShade, topLeft = Offset(leftShoulderX + 2f * s, shoulderY + 17f * s), size = Size(16f * s, 4f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))
    // Left dark forearm & silver-knuckled fist
    drawRoundRect(dark, topLeft = Offset(leftShoulderX - 3f * s, shoulderY + 24f * s), size = Size(22f * s, 19f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(chrome, topLeft = Offset(leftShoulderX + 1f * s, shoulderY + 27f * s), size = Size(14f * s, 12f * s), cornerRadius = CornerRadius(2.5f * s, 2.5f * s))

    // Right (lead 3/4 side) tank-tread shoulder block & arm
    drawRoundRect(dark, topLeft = Offset(rightShoulderX, shoulderY), size = Size(22f * s, 26f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
    drawRoundRect(goldHi, topLeft = Offset(rightShoulderX + 4f * s, shoulderY - 4f * s), size = Size(5f * s, 4f * s), cornerRadius = CornerRadius(1f * s, 1f * s))
    drawRoundRect(goldHi, topLeft = Offset(rightShoulderX + 13f * s, shoulderY - 4f * s), size = Size(5f * s, 4f * s), cornerRadius = CornerRadius(1f * s, 1f * s))
    drawRoundRect(chrome, topLeft = Offset(rightShoulderX + 3f * s, shoulderY + 10f * s), size = Size(17f * s, 4f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))
    drawRoundRect(chrome, topLeft = Offset(rightShoulderX + 3f * s, shoulderY + 17f * s), size = Size(17f * s, 4f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))
    // Right dark forearm & silver-knuckled fist
    drawRoundRect(dark, topLeft = Offset(rightShoulderX + 2f * s + swing * 0.35f, shoulderY + 24f * s), size = Size(23f * s, 19f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(chrome, topLeft = Offset(rightShoulderX + 6f * s + swing * 0.35f, shoulderY + 27f * s), size = Size(15f * s, 12f * s), cornerRadius = CornerRadius(2.5f * s, 2.5f * s))

    // 3. Torso: Deep Crimson Beetle Carapace Core + Dark-Navy Stag Pincer Collar + Twin Gold-Trimmed Cobalt Chest Plates
    drawRoundRect(dark, topLeft = Offset(center.x - 33f * s, center.y - 42f * s + bob), size = Size(68f * s, 38f * s), cornerRadius = CornerRadius(8f * s, 8f * s))
    // Exposed deep crimson-red Beetle carapace core in center/lower chest
    drawRoundRect(crimsonDark, topLeft = Offset(center.x - 21f * s, center.y - 26f * s + bob), size = Size(44f * s, 21f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    drawRoundRect(crimson, topLeft = Offset(center.x - 16f * s, center.y - 25f * s + bob), size = Size(34f * s, 17f * s), cornerRadius = CornerRadius(4f * s, 4f * s))

    // Navy Stag-Pincer Collar curving around upper chest + Twin Gold-Trimmed Cobalt Trapezoidal Chest Plates
    val leftPincerArc = Path().apply {
        moveTo(center.x - 14f * s, center.y - 50f * s + bob)
        lineTo(center.x - 32f * s, center.y - 42f * s + bob)
        lineTo(center.x - 30f * s, center.y - 20f * s + bob)
        lineTo(center.x - 4f * s, center.y - 20f * s + bob)
        lineTo(center.x - 4f * s, center.y - 34f * s + bob)
        close()
    }
    val rightPincerArc = Path().apply {
        moveTo(center.x + 16f * s, center.y - 50f * s + bob)
        lineTo(center.x + 34f * s, center.y - 42f * s + bob)
        lineTo(center.x + 32f * s, center.y - 20f * s + bob)
        lineTo(center.x + 4f * s, center.y - 20f * s + bob)
        lineTo(center.x + 4f * s, center.y - 34f * s + bob)
        close()
    }
    drawPath(leftPincerArc, color = navyArmor)
    drawPath(rightPincerArc, color = navyArmor)

    // Left & Right Gold-Trimmed Cobalt-Blue Chest Plates
    drawRoundRect(gold, topLeft = Offset(center.x - 25f * s, center.y - 35f * s + bob), size = Size(20f * s, 13f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(cobalt, topLeft = Offset(center.x - 23.2f * s, center.y - 33.2f * s + bob), size = Size(16.4f * s, 9.4f * s), cornerRadius = CornerRadius(2f * s, 2f * s))

    drawRoundRect(gold, topLeft = Offset(center.x + 6f * s, center.y - 35f * s + bob), size = Size(21f * s, 13f * s), cornerRadius = CornerRadius(3f * s, 3f * s))
    drawRoundRect(cobalt, topLeft = Offset(center.x + 7.8f * s, center.y - 33.2f * s + bob), size = Size(17.4f * s, 9.4f * s), cornerRadius = CornerRadius(2f * s, 2f * s))

    // 4. Cobalt-Blue & Gold Waist Skirt Armor with Central Gold Pentagonal Thunder Crest
    drawRoundRect(gold, topLeft = Offset(center.x - 29f * s, center.y - 5f * s + bob), size = Size(60f * s, 15f * s), cornerRadius = CornerRadius(3.5f * s, 3.5f * s))
    drawRoundRect(cobalt, topLeft = Offset(center.x - 27f * s, center.y - 3.2f * s + bob), size = Size(56f * s, 11.4f * s), cornerRadius = CornerRadius(2.5f * s, 2.5f * s))
    val waistPentagon = Path().apply {
        moveTo(center.x - 6f * s, center.y - 4.5f * s + bob)
        lineTo(center.x + 8f * s, center.y - 4.5f * s + bob)
        lineTo(center.x + 8f * s, center.y + 3f * s + bob)
        lineTo(center.x + 1f * s, center.y + 8.5f * s + bob)
        lineTo(center.x - 6f * s, center.y + 3f * s + bob)
        close()
    }
    drawPath(waistPentagon, color = goldHi)

    // 5. Helmet: Dark-Charcoal Head + Curved Gold Stag-Antler Brow Crest + Towering T-Branched Black Beetle Horn with Twin Gold Top Prongs
    val headX = center.x + 1f * s
    val headY = center.y - 58f * s + bob
    drawRoundRect(dark, topLeft = Offset(headX - 14f * s, headY), size = Size(28f * s, 18f * s), cornerRadius = CornerRadius(5f * s, 5f * s))
    // Glowing red visor & silver mouthplate
    drawRoundRect(Color(0xFFFF1744), topLeft = Offset(headX - 8f * s, headY + 6f * s), size = Size(17f * s, 4f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))
    drawRoundRect(chrome, topLeft = Offset(headX - 5f * s, headY + 11f * s), size = Size(12f * s, 5f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))

    // Curved Gold Stag-Antler Brow Crest + Circular Forehead Emblem
    val stagAntlerCrest = Path().apply {
        moveTo(headX - 18f * s, headY - 7f * s)
        lineTo(headX - 12f * s, headY + 3f * s)
        lineTo(headX + 13f * s, headY + 3f * s)
        lineTo(headX + 19f * s, headY - 7f * s)
        lineTo(headX + 14f * s, headY - 1f * s)
        lineTo(headX - 13f * s, headY - 1f * s)
        close()
    }
    drawPath(stagAntlerCrest, color = goldHi)
    drawCircle(color = gold, radius = 3.5f * s, center = Offset(headX + 0.5f * s, headY + 1f * s))

    // Towering T-Branched Black Rhinoceros Beetle Horn with Twin Gold Vertical Top Prongs
    drawRoundRect(dark, topLeft = Offset(headX - 4f * s, headY - 26f * s), size = Size(9f * s, 26f * s), cornerRadius = CornerRadius(2f * s, 2f * s))
    // Horizontal T-crossbar at top of horn
    drawRoundRect(dark, topLeft = Offset(headX - 14f * s, headY - 29f * s), size = Size(29f * s, 6f * s), cornerRadius = CornerRadius(2f * s, 2f * s))
    // Twin vertical gold-tipped prongs rising from ends of the T-crossbar
    drawRoundRect(goldHi, topLeft = Offset(headX - 13.5f * s, headY - 36f * s), size = Size(4.5f * s, 10f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))
    drawRoundRect(goldHi, topLeft = Offset(headX + 10f * s, headY - 36f * s), size = Size(4.5f * s, 10f * s), cornerRadius = CornerRadius(1.5f * s, 1.5f * s))
}

// ============================================================================================
// 5. BESPOKE GIANT KAIJU & BOSS TITAN RENDERER (ID-MATCHED SILHOUETTES)
// ============================================================================================

fun DrawScope.drawHd2dGiantBossSprite(
    center: Offset,
    unit: CombatUnit,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    scale: Float,
    hdZordAnimState: HdZordAnimState? = null,
    hdEnemyAnimState: com.example.ui.hd2d.anim.HdEnemyAnimState? = null,
    alpha: Float = 1f,
) {
    val hdBossZordPkg = HdSpriteAnimationRegistry.resolveZordPackage(unit.id, unit.zordFormId)
    if (hdBossZordPkg != null) {
        drawHd2dZordSprite(
            center = center,
            zordId = unit.id,
            primaryColor = unit.primaryColor,
            accentColor = unit.accentColor,
            isHit = isHit,
            isAttacking = isAttacking,
            idleWave = idleWave,
            scale = scale,
            isStaggered = unit.isStaggered,
            isBracing = unit.isBracing,
            formId = unit.zordFormId,
            hdZordAnimState = hdZordAnimState,
            flipHorizontal = true,
            alpha = alpha,
            isDefeat = !unit.isAlive,
            inCombat = true,
        )
        return
    }

    val s = scale * (if (isHit) 1.05f else 1f)
    val key = "${unit.id}_${unit.name}".lowercase()
    val bob = sin(idleWave * PI).toFloat() * 3.5f * s
    val swipe = if (isAttacking) -22f * s else 0f

    // Priority 1: Dedicated Giant-Scale HD Sprite-Sheet Animation Package (e.g. Giant King Mondo 384x384 cells)
    val hdGiantEnemyPkg = HdSpriteAnimationRegistry.resolveEnemyPackage(
        enemyId = unit.id,
        enemyName = unit.name,
        codexKey = unit.codexKey,
        machineRole = unit.machineRole,
        isGiant = true,
    )
    if (hdGiantEnemyPkg != null) {
        val resolvedGiantState = hdEnemyAnimState ?: HdSpriteAnimationRegistry.resolveEnemyState(
            isAlive = unit.isAlive,
            isHit = isHit,
            isAttacking = isAttacking,
            isGiant = true,
            isBoss = true,
            isExposed = unit.isExposed,
            isStaggered = unit.isStaggered,
            isGuarding = unit.isGuarding || unit.isBracing,
            activeIntentType = unit.activeIntent?.type,
            enemyAnimCue = unit.enemyAnimCue,
        )
        val seq = hdGiantEnemyPkg.sequenceFor(resolvedGiantState)
        val atlasBitmap = com.example.ui.hd2d.anim.HdSpriteAtlasStore.loadAtlas(seq.atlas.drawableRes)
        if (atlasBitmap != null) {
            val giantCenter = Offset(center.x + swipe * 0.45f, center.y - 10f * s)
            val auraColor = if (isHit) Color.White else MorphinGold
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        auraColor.copy(alpha = 0.42f * alpha),
                        RangerCrimson.copy(alpha = 0.22f * alpha),
                        Color.Transparent,
                    ),
                    center = giantCenter,
                    radius = 88f * s,
                ),
                radius = 88f * s,
                center = giantCenter,
            )
            val sample = com.example.ui.hd2d.anim.HdSpriteAnimController.sampleNormalized(seq, idleWave)
            val drawSpanPx = 198f * s
            val groundCenter = Offset(giantCenter.x, center.y + 72f * s)
            drawHdAnimatedSpriteFrame(
                atlasBitmap = atlasBitmap,
                pkg = hdGiantEnemyPkg,
                sample = sample,
                groundCenter = groundCenter,
                drawWidthPx = drawSpanPx,
                drawHeightPx = drawSpanPx,
                alpha = alpha,
                colorFilter = if (isHit) ColorFilter.tint(Color.White.copy(alpha = 0.58f), BlendMode.SrcAtop) else null,
            )
            drawHdSpriteVfxCue(
                sample = sample,
                pkg = hdGiantEnemyPkg,
                groundCenter = groundCenter,
                drawWidthPx = drawSpanPx,
                drawHeightPx = drawSpanPx,
                primaryColor = unit.primaryColor,
                accentColor = unit.accentColor,
            )
            return
        }
    }

    val approvedGiantEnemyBitmap = OverhaulPipelineCatalog
        .resolveForEnemy(unit.id, unit.name)
        ?.let { ApprovedRangerBitmapStore.loadDrawable(it.spriteDrawableRes) }
    if (approvedGiantEnemyBitmap != null) {
        val giantCenter = Offset(center.x + swipe * 0.55f, center.y - 12f * s + bob)
        val auraColor = if (isHit) Color.White else MorphinGold
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    auraColor.copy(alpha = 0.42f * alpha),
                    RangerCrimson.copy(alpha = 0.22f * alpha),
                    Color.Transparent,
                ),
                center = giantCenter,
                radius = 86f * s,
            ),
            radius = 86f * s,
            center = giantCenter,
        )
        val drawSpanPx = 184f * s
        drawApprovedPixelAsset(
            bitmap = approvedGiantEnemyBitmap,
            centerX = giantCenter.x,
            centerY = giantCenter.y,
            drawWidthPx = drawSpanPx,
            drawHeightPx = drawSpanPx,
            alpha = alpha,
            colorFilter = if (isHit) {
                ColorFilter.tint(Color.White.copy(alpha = 0.62f), BlendMode.SrcAtop)
            } else {
                null
            },
        )
        return
    }

    when {
        "serpentera" in key || "mecha_dragon" in key -> {
            // Colossal War-Dragon Serpentera Silhouette (Winged crimson/obsidian dragon titan)
            val wingCol = if (isHit) Color.White else Color(0xFF7F1D1D)
            val dragonScale = if (isHit) Color.White else if ("eclipse" in key) Color(0xFF1F2937) else Color(0xFF991B1B)
            val gold = if (isHit) Color.White else MorphinGold

            val wing = Path().apply {
                moveTo(center.x + 12f * s, center.y - 24f * s + bob)
                lineTo(center.x + 86f * s, center.y - 66f * s + bob)
                lineTo(center.x + 68f * s, center.y - 4f * s + bob)
                lineTo(center.x + 24f * s, center.y + 8f * s + bob)
                close()
            }
            drawPath(wing, color = wingCol)
            drawPath(wing, color = gold, style = Stroke(width = 2.4f * s))

            drawRoundRect(dragonScale, Offset(center.x - 30f * s, center.y + 12f * s), Size(24f * s, 42f * s), CornerRadius(6f * s, 6f * s))
            drawRoundRect(dragonScale, Offset(center.x + 8f * s, center.y + 12f * s), Size(24f * s, 42f * s), CornerRadius(6f * s, 6f * s))
            drawRoundRect(dragonScale, Offset(center.x - 36f * s, center.y - 36f * s + bob), Size(72f * s, 50f * s), CornerRadius(10f * s, 10f * s))
            for (rib in 0..2) {
                drawRect(gold, Offset(center.x - 20f * s, center.y - 24f * s + rib * 10f * s + bob), Size(40f * s, 5f * s))
            }
            // Horned Dragon Head facing left
            val head = Path().apply {
                moveTo(center.x - 40f * s, center.y - 44f * s + bob)
                lineTo(center.x - 2f * s, center.y - 66f * s + bob)
                lineTo(center.x + 18f * s, center.y - 52f * s + bob)
                lineTo(center.x + 12f * s, center.y - 36f * s + bob)
                close()
            }
            drawPath(head, color = dragonScale)
            drawPath(head, color = gold, style = Stroke(width = 2f * s))
            drawCircle(DangerRed, 4.5f * s, Offset(center.x - 20f * s, center.y - 48f * s + bob))
            // Dragon Claw Swipe
            drawLine(gold, Offset(center.x - 34f * s + swipe * 0.4f, center.y - 4f * s + bob), Offset(center.x - 62f * s + swipe * 0.5f, center.y - 16f * s + bob), strokeWidth = 6f * s, cap = StrokeCap.Round)
        }

        "cyclopsis" in key -> {
            // Cyclopsis Dreadnought: Crimson-slate armored war machine with giant central amber Cyclops Eye dome
            val armor = if (isHit) Color.White else Color(0xFF475569)
            val crimson = if (isHit) Color.White else RangerCrimson
            drawRoundRect(Color(0xFF1E293B), Offset(center.x - 34f * s, center.y + 12f * s), Size(26f * s, 42f * s), CornerRadius(6f * s, 6f * s))
            drawRoundRect(Color(0xFF1E293B), Offset(center.x + 8f * s, center.y + 12f * s), Size(26f * s, 42f * s), CornerRadius(6f * s, 6f * s))
            drawRoundRect(armor, Offset(center.x - 42f * s, center.y - 38f * s + bob), Size(84f * s, 52f * s), CornerRadius(10f * s, 10f * s))
            // Iconic Cyclops Eye Dome
            drawCircle(crimson, 20f * s, Offset(center.x - 4f * s, center.y - 48f * s + bob))
            drawCircle(MorphinGold, 10f * s, Offset(center.x - 8f * s, center.y - 48f * s + bob))
            drawCircle(Color.White, 4f * s, Offset(center.x - 10f * s, center.y - 49f * s + bob))
            // Twin Cannon Arm facing left
            drawRoundRect(Color(0xFF0F172A), Offset(center.x - 74f * s + swipe * 0.4f, center.y - 14f * s + bob), size = Size(34f * s, 16f * s), cornerRadius = CornerRadius(4f * s, 4f * s))
            drawCircle(DangerRed, 4.5f * s, Offset(center.x - 72f * s + swipe * 0.4f, center.y - 6f * s + bob))
        }

        "goldar" in key -> {
            // Giant Goldar Titan: Griffon Wings + Gold Armor + Colossus Blade
            val gold = if (isHit) Color.White else MorphinGold
            val azure = if (isHit) Color.White else Color(0xFF1D4ED8)
            val wing = Path().apply {
                moveTo(center.x + 14f * s, center.y - 22f * s + bob)
                lineTo(center.x + 76f * s, center.y - 62f * s + bob)
                lineTo(center.x + 60f * s, center.y + 6f * s + bob)
                close()
            }
            drawPath(wing, color = Color(0xFF1E293B))
            drawPath(wing, color = gold, style = Stroke(width = 2.2f * s))
            drawRoundRect(azure, Offset(center.x - 32f * s, center.y + 12f * s), Size(24f * s, 42f * s), CornerRadius(6f * s, 6f * s))
            drawRoundRect(azure, Offset(center.x + 8f * s, center.y + 12f * s), Size(24f * s, 42f * s), CornerRadius(6f * s, 6f * s))
            drawRoundRect(gold, Offset(center.x - 38f * s, center.y - 36f * s + bob), Size(76f * s, 50f * s), CornerRadius(9f * s, 9f * s))
            drawCircle(azure, 16f * s, Offset(center.x - 4f * s, center.y - 52f * s + bob))
            drawCircle(DangerRed, 4f * s, Offset(center.x - 10f * s, center.y - 54f * s + bob))
            val swordTip = Offset(center.x - 74f * s + swipe * 0.5f, center.y - 54f * s + bob)
            drawLine(gold, Offset(center.x - 36f * s + swipe * 0.3f, center.y - 2f * s + bob), swordTip, strokeWidth = 8f * s, cap = StrokeCap.Round)
        }

        "drakkon" in key || "colossus" in key -> {
            // Grid Colossus Mk-X: Obsidian-Emerald-Gold Corrupted Dragon Mech Titan
            val obsidian = if (isHit) Color.White else Color(0xFF18181B)
            val emerald = if (isHit) Color.White else DragonEmerald
            val gold = if (isHit) Color.White else MorphinGold
            drawRoundRect(obsidian, Offset(center.x - 32f * s, center.y + 12f * s), Size(24f * s, 42f * s), CornerRadius(6f * s, 6f * s))
            drawRoundRect(obsidian, Offset(center.x + 8f * s, center.y + 12f * s), Size(24f * s, 42f * s), CornerRadius(6f * s, 6f * s))
            drawRoundRect(obsidian, Offset(center.x - 40f * s, center.y - 38f * s + bob), Size(80f * s, 52f * s), CornerRadius(10f * s, 10f * s))
            drawRect(gold, Offset(center.x - 34f * s, center.y - 32f * s + bob), Size(68f * s, 14f * s))
            drawCircle(emerald, 11f * s, Offset(center.x - 2f * s, center.y - 8f * s + bob))
            drawRoundRect(Color.White, Offset(center.x - 18f * s, center.y - 64f * s + bob), Size(36f * s, 26f * s), CornerRadius(6f * s, 6f * s))
            drawRect(emerald, Offset(center.x - 14f * s, center.y - 54f * s + bob), Size(20f * s, 6f * s))
            drawLine(emerald, Offset(center.x - 40f * s + swipe * 0.3f, center.y - 4f * s + bob), Offset(center.x - 74f * s + swipe * 0.5f, center.y - 46f * s + bob), strokeWidth = 10f * s, cap = StrokeCap.Round)
        }

        else -> {
            // Arcane Omni / Rito / Psycho / Bio-Kaiju Monster
            val hide = if (isHit) Color.White else unit.primaryColor
            val spikes = if (isHit) Color.White else Color(0xFF1F1629)
            for (i in 0..2) {
                val spY = center.y - 42f * s + i * 20f * s + bob
                val spine = Path().apply {
                    moveTo(center.x + 24f * s, spY)
                    lineTo(center.x + 54f * s, spY - 12f * s)
                    lineTo(center.x + 28f * s, spY + 14f * s)
                    close()
                }
                drawPath(spine, color = RangerCrimson)
            }
            drawRoundRect(spikes, Offset(center.x - 32f * s, center.y + 12f * s), Size(24f * s, 42f * s), CornerRadius(8f * s, 8f * s))
            drawRoundRect(spikes, Offset(center.x + 8f * s, center.y + 12f * s), Size(24f * s, 42f * s), CornerRadius(8f * s, 8f * s))
            val bodyPath = Path().apply {
                moveTo(center.x - 42f * s, center.y - 34f * s + bob)
                lineTo(center.x + 38f * s, center.y - 38f * s + bob)
                lineTo(center.x + 30f * s, center.y + 18f * s + bob)
                lineTo(center.x - 30f * s, center.y + 18f * s + bob)
                close()
            }
            drawPath(bodyPath, color = hide)
            drawPath(bodyPath, color = ObsidianVoid, style = Stroke(width = 2.5f * s))
            drawCircle(DangerRed.copy(alpha = 0.55f), 16f * s, Offset(center.x - 4f * s, center.y - 10f * s + bob))
            drawCircle(MorphinGold, 8f * s, Offset(center.x - 4f * s, center.y - 10f * s + bob))
            val head = Offset(center.x - 8f * s, center.y - 52f * s + bob)
            drawOval(hide, Offset(head.x - 22f * s, head.y - 18f * s), Size(44f * s, 32f * s))
            drawCircle(MorphinGold, 4.5f * s, Offset(head.x - 11f * s, head.y - 3f * s))
            drawCircle(MorphinGold, 4.5f * s, Offset(head.x + 1f * s, head.y - 3f * s))
            val clawBase = Offset(center.x - 38f * s + swipe * 0.5f, center.y - 4f * s + bob)
            drawCircle(spikes, 14f * s, clawBase)
            for (c in -1..1) {
                drawLine(MorphinGold, Offset(clawBase.x - 8f * s, clawBase.y + c * 6f * s), Offset(clawBase.x - 26f * s + swipe * 0.4f, clawBase.y + c * 10f * s), strokeWidth = 4f * s, cap = StrokeCap.Round)
            }
        }
    }
}

// ============================================================================================
// 6. HD-2D COMPONENT ARTWORK ICONS FOR UPGRADE SCREEN & BATTLE INTEGRITY CARDS
// ============================================================================================

@Composable
fun Hd2dZordComponentArtwork(
    category: ZordComponentVisualCategory,
    primaryColor: Color,
    accentColor: Color,
    conditionColor: Color? = null,
    modifier: Modifier = Modifier,
) {
    val label = category.name.lowercase().replace('_', ' ')
    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Zord component $label artwork"
        },
    ) {
        val w = size.width
        val h = size.height
        val s = min(w, h) / 48f
        val c = Offset(w * 0.5f, h * 0.5f)
        val trim = conditionColor ?: accentColor

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.28f), Color.Transparent),
                center = c,
                radius = 22f * s,
            ),
            radius = 22f * s,
            center = c,
        )

        when (category) {
            ZordComponentVisualCategory.PROPULSION_WINGS -> {
                val wingL = Path().apply {
                    moveTo(c.x - 2f * s, c.y + 4f * s)
                    lineTo(c.x - 18f * s, c.y - 14f * s)
                    lineTo(c.x - 14f * s, c.y + 6f * s)
                    close()
                }
                val wingR = Path().apply {
                    moveTo(c.x + 2f * s, c.y + 4f * s)
                    lineTo(c.x + 18f * s, c.y - 14f * s)
                    lineTo(c.x + 14f * s, c.y + 6f * s)
                    close()
                }
                drawPath(wingL, primaryColor)
                drawPath(wingR, primaryColor)
                drawPath(wingL, trim, style = Stroke(width = 1.6f * s, join = StrokeJoin.Round))
                drawPath(wingR, trim, style = Stroke(width = 1.6f * s, join = StrokeJoin.Round))
                drawCircle(CyberCyan, 4f * s, Offset(c.x, c.y + 4f * s))
            }

            ZordComponentVisualCategory.ENGINE_REACTOR -> {
                drawCircle(ObsidianVoid, 14f * s, c)
                drawCircle(trim, 14f * s, c, style = Stroke(width = 2.4f * s))
                drawCircle(primaryColor, 9f * s, c)
                drawCircle(Color.White, 4.5f * s, c)
                for (i in 0 until 4) {
                    val a = i * (PI / 2.0) + PI / 4.0
                    drawLine(
                        trim,
                        Offset(c.x + cos(a).toFloat() * 11f * s, c.y + sin(a).toFloat() * 11f * s),
                        Offset(c.x + cos(a).toFloat() * 18f * s, c.y + sin(a).toFloat() * 18f * s),
                        strokeWidth = 2.4f * s,
                        cap = StrokeCap.Round,
                    )
                }
            }

            ZordComponentVisualCategory.CHASSIS_ARMOR -> {
                val plate = Path().apply {
                    moveTo(c.x - 14f * s, c.y - 13f * s)
                    lineTo(c.x + 14f * s, c.y - 13f * s)
                    lineTo(c.x + 12f * s, c.y + 5f * s)
                    lineTo(c.x, c.y + 16f * s)
                    lineTo(c.x - 12f * s, c.y + 5f * s)
                    close()
                }
                drawPath(plate, primaryColor)
                drawPath(plate, trim, style = Stroke(width = 2.4f * s))
                drawLine(Color.White.copy(alpha = 0.85f), Offset(c.x - 7f * s, c.y - 6f * s), Offset(c.x + 7f * s, c.y - 6f * s), strokeWidth = 2.2f * s, cap = StrokeCap.Round)
            }

            ZordComponentVisualCategory.WEAPON_SYSTEM -> {
                drawLine(primaryColor, Offset(c.x - 14f * s, c.y + 13f * s), Offset(c.x + 14f * s, c.y - 14f * s), strokeWidth = 6.5f * s, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(c.x - 14f * s, c.y + 13f * s), Offset(c.x + 14f * s, c.y - 14f * s), strokeWidth = 2.4f * s, cap = StrokeCap.Round)
                drawLine(trim, Offset(c.x - 10f * s, c.y + 2f * s), Offset(c.x - 1f * s, c.y + 11f * s), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
            }

            ZordComponentVisualCategory.OPTICS_SENSOR -> {
                drawRoundRect(primaryColor, Offset(c.x - 15f * s, c.y - 9f * s), Size(30f * s, 18f * s), CornerRadius(5f * s, 5f * s))
                drawRoundRect(ObsidianVoid, Offset(c.x - 11f * s, c.y - 4f * s), Size(22f * s, 8f * s), CornerRadius(3f * s, 3f * s))
                drawCircle(trim, 3.5f * s, c)
                drawCircle(Color.White, 1.5f * s, c)
            }

            ZordComponentVisualCategory.WHEELS_MOBILITY -> {
                drawCircle(ObsidianVoid, 14f * s, c)
                drawCircle(primaryColor, 14f * s, c, style = Stroke(width = 3.2f * s))
                drawCircle(trim, 7.5f * s, c)
                drawCircle(ObsidianVoid, 3f * s, c)
            }
        }
    }
}

/**
 * Condor Galactabeast (Beast Form — left side of prlg-zrds-condor.png):
 * Dark teal-green armored muscular avian beast with crimson eyes, silver curved beak,
 * pale slate scaled neck, 4-plate emerald chest armor, and huge wings with vivid bright yellow-gold membranes.
 */
private fun DrawScope.drawCondorGalactabeastSprite(
    c: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val tealDark = if (isHit) Color(0xFFB7FFE0) else Color(0xFF155E4B)
    val emeraldPlate = if (isHit) Color.White else Color(0xFF1E7E63)
    val wingGold = if (isHit) Color(0xFFFFF8D6) else Color(0xFFFACC15)
    val neckSlate = Color(0xFF94A3B8)
    val silverTrim = Color(0xFFE2E8F0)
    val flap = sin(idleWave * PI).toFloat() * 7f * s

    // Massive bat-raptor wings with dark emerald leading edges and bright yellow-gold membranes
    listOf(-1f, 1f).forEach { dir ->
        val wingMembrane = Path().apply {
            moveTo(c.x + dir * 16f * s, c.y - 12f * s)
            lineTo(c.x + dir * 84f * s, c.y - 44f * s - flap)
            lineTo(c.x + dir * 74f * s, c.y + 18f * s - flap * 0.4f)
            lineTo(c.x + dir * 48f * s, c.y + 8f * s)
            lineTo(c.x + dir * 20f * s, c.y + 16f * s)
            close()
        }
        drawPath(wingMembrane, wingGold)
        drawPath(wingMembrane, ObsidianVoid, style = Stroke(width = 2.2f * s))
        // Leading dark-green armored wing spar
        drawLine(
            color = tealDark,
            start = Offset(c.x + dir * 16f * s, c.y - 12f * s),
            end = Offset(c.x + dir * 84f * s, c.y - 44f * s - flap),
            strokeWidth = 6.5f * s,
            cap = StrokeCap.Round,
        )
    }

    // Thick armored tail & legs with 3 silver-clawed toes
    drawLine(tealDark, Offset(c.x - 10f * s, c.y + 24f * s), Offset(c.x - 42f * s, c.y + 48f * s), strokeWidth = 10f * s, cap = StrokeCap.Round)
    listOf(-18f, 18f).forEach { lx ->
        drawRoundRect(tealDark, Offset(c.x + lx * s - 10f * s, c.y + 16f * s), Size(20f * s, 34f * s), CornerRadius(6f * s, 6f * s))
        drawRoundRect(emeraldPlate, Offset(c.x + lx * s - 8f * s, c.y + 18f * s), Size(16f * s, 16f * s), CornerRadius(4f * s, 4f * s))
        for (claw in -1..1) {
            drawLine(silverTrim, Offset(c.x + (lx + claw * 5f) * s, c.y + 48f * s), Offset(c.x + (lx + claw * 6f) * s, c.y + 56f * s), strokeWidth = 2.8f * s, cap = StrokeCap.Round)
        }
    }

    // 4-plate segmented emerald torso armor
    drawRoundRect(tealDark, Offset(c.x - 22f * s, c.y - 20f * s), Size(44f * s, 44f * s), CornerRadius(10f * s, 10f * s))
    for (r in 0..1) for (col in 0..1) {
        drawRoundRect(
            emeraldPlate,
            Offset(c.x - 17f * s + col * 18f * s, c.y - 14f * s + r * 17f * s),
            Size(16f * s, 14f * s),
            CornerRadius(4f * s, 4f * s),
        )
    }

    // Armored forearms with 4-clawed hands
    listOf(-1f, 1f).forEach { dir ->
        val ax = c.x + dir * (28f + if (isAttacking && dir > 0) 6f else 0f) * s
        drawRoundRect(emeraldPlate, Offset(ax - 7f * s, c.y - 8f * s), Size(14f * s, 22f * s), CornerRadius(4f * s, 4f * s))
        drawLine(silverTrim, Offset(ax, c.y + 14f * s), Offset(ax + dir * 4f * s, c.y + 20f * s), strokeWidth = 2.2f * s)
    }

    // Pale slate-gray wrinkled/scaled neck + swept-back crest horns, crimson eye & silver raptor beak
    drawLine(neckSlate, Offset(c.x, c.y - 16f * s), Offset(c.x + 2f * s, c.y - 38f * s), strokeWidth = 15f * s, cap = StrokeCap.Round)
    drawLine(tealDark, Offset(c.x + 2f * s, c.y - 44f * s), Offset(c.x - 14f * s, c.y - 54f * s), strokeWidth = 4f * s, cap = StrokeCap.Round)
    drawCircle(emeraldPlate, 10.5f * s, Offset(c.x + 4f * s, c.y - 42f * s))
    // Curved silver raptor beak
    val beak = Path().apply {
        moveTo(c.x + 11f * s, c.y - 45f * s)
        lineTo(c.x + 24f * s, c.y - 40f * s)
        lineTo(c.x + 17f * s, c.y - 34f * s)
        close()
    }
    drawPath(beak, silverTrim)
    drawCircle(Color(0xFFEF4444), 2.8f * s, Offset(c.x + 8f * s, c.y - 44f * s))
}

/**
 * Condor Galactazord (Zord Mode — right side of prlg-zrds-condor.png):
 * Metallic emerald & silver mechanical condor with splayed feather-blade wings, white/silver V-collar,
 * silver segmented neck/shins, and blocky golden 3-clawed hands & 3-toed talons.
 */
private fun DrawScope.drawCondorGalactazordSprite(
    c: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val emeraldMetal = if (isHit) Color.White else Color(0xFF0E7452)
    val silverMetal = if (isHit) Color.White else Color(0xFFE2E8F0)
    val goldBlock = if (isHit) Color(0xFFFFF8D6) else Color(0xFFFACC15)
    val flap = sin(idleWave * PI).toFloat() * 5f * s

    // Mechanical silver-rooted wings with splayed emerald feather blades
    listOf(-1f, 1f).forEach { dir ->
        val rootPath = Path().apply {
            moveTo(c.x + dir * 16f * s, c.y - 12f * s)
            lineTo(c.x + dir * 38f * s, c.y - 30f * s - flap)
            lineTo(c.x + dir * 36f * s, c.y - 14f * s - flap * 0.5f)
            close()
        }
        drawPath(rootPath, silverMetal)
        for (blade in 0..4) {
            val yOff = -28f * s + blade * 6.5f * s - flap * (1f - blade * 0.14f)
            drawLine(
                color = emeraldMetal,
                start = Offset(c.x + dir * 34f * s, c.y - 22f * s - flap * 0.4f),
                end = Offset(c.x + dir * (84f - blade * 5f) * s, c.y + yOff),
                strokeWidth = 5.2f * s,
                cap = StrokeCap.Butt,
            )
        }
    }

    // Segmented silver shins, emerald thigh armor & blocky golden 3-toed talons
    listOf(-17f, 17f).forEach { lx ->
        drawRoundRect(emeraldMetal, Offset(c.x + lx * s - 9f * s, c.y + 10f * s), Size(18f * s, 18f * s), CornerRadius(3f * s, 3f * s))
        drawRoundRect(silverMetal, Offset(c.x + lx * s - 7f * s, c.y + 26f * s), Size(14f * s, 20f * s), CornerRadius(3f * s, 3f * s))
        drawLine(ObsidianVoid, Offset(c.x + lx * s - 7f * s, c.y + 34f * s), Offset(c.x + lx * s + 7f * s, c.y + 34f * s), strokeWidth = 1.6f * s)
        // Blocky golden 3-toed talon feet
        drawRoundRect(goldBlock, Offset(c.x + lx * s - 11f * s, c.y + 44f * s), Size(22f * s, 11f * s), CornerRadius(2f * s, 2f * s))
        drawLine(ObsidianVoid, Offset(c.x + lx * s - 4f * s, c.y + 46f * s), Offset(c.x + lx * s - 4f * s, c.y + 55f * s), strokeWidth = 1.5f * s)
        drawLine(ObsidianVoid, Offset(c.x + lx * s + 4f * s, c.y + 46f * s), Offset(c.x + lx * s + 4f * s, c.y + 55f * s), strokeWidth = 1.5f * s)
    }

    // Emerald chest with white/silver V-collar and silver midriff ribs
    drawRoundRect(emeraldMetal, Offset(c.x - 19f * s, c.y - 18f * s), Size(38f * s, 32f * s), CornerRadius(6f * s, 6f * s))
    drawLine(Color.White, Offset(c.x - 15f * s, c.y - 16f * s), Offset(c.x, c.y + 1f * s), strokeWidth = 3.5f * s)
    drawLine(Color.White, Offset(c.x + 15f * s, c.y - 16f * s), Offset(c.x, c.y + 1f * s), strokeWidth = 3.5f * s)
    drawRoundRect(silverMetal, Offset(c.x - 13f * s, c.y + 2f * s), Size(26f * s, 10f * s), CornerRadius(2f * s, 2f * s))

    // Green shoulder pauldrons, silver forearms, blocky gold 3-clawed hands
    listOf(-1f, 1f).forEach { dir ->
        val ax = c.x + dir * (25f + if (isAttacking && dir > 0) 6f else 0f) * s
        drawCircle(emeraldMetal, 8.5f * s, Offset(ax, c.y - 12f * s))
        drawRoundRect(silverMetal, Offset(ax - 5f * s, c.y - 5f * s), Size(10f * s, 17f * s), CornerRadius(2f * s, 2f * s))
        drawRoundRect(goldBlock, Offset(ax - 7f * s, c.y + 10f * s), Size(14f * s, 10f * s), CornerRadius(2f * s, 2f * s))
    }

    // Silver ringed neck + metallic head, green forehead crest, yellow antennae spike, red eyes, silver beak
    drawRoundRect(silverMetal, Offset(c.x - 7f * s, c.y - 36f * s), Size(14f * s, 20f * s), CornerRadius(3f * s, 3f * s))
    drawLine(ObsidianVoid, Offset(c.x - 7f * s, c.y - 29f * s), Offset(c.x + 7f * s, c.y - 29f * s), strokeWidth = 1.6f * s)
    drawLine(ObsidianVoid, Offset(c.x - 7f * s, c.y - 22f * s), Offset(c.x + 7f * s, c.y - 22f * s), strokeWidth = 1.6f * s)
    drawCircle(silverMetal, 10f * s, Offset(c.x + 2f * s, c.y - 42f * s))
    drawRoundRect(emeraldMetal, Offset(c.x - 5f * s, c.y - 52f * s), Size(14f * s, 8f * s), CornerRadius(2f * s, 2f * s))
    drawLine(goldBlock, Offset(c.x + 1f * s, c.y - 50f * s), Offset(c.x - 5f * s, c.y - 60f * s), strokeWidth = 2.6f * s, cap = StrokeCap.Round)
    val silverBeak = Path().apply {
        moveTo(c.x + 9f * s, c.y - 45f * s)
        lineTo(c.x + 22f * s, c.y - 39f * s)
        lineTo(c.x + 12f * s, c.y - 35f * s)
        close()
    }
    drawPath(silverBeak, silverMetal)
    drawCircle(Color(0xFFEF4444), 2.5f * s, Offset(c.x + 7f * s, c.y - 43f * s))
}

/**
 * Combined Stratoforce Megazord (SSG-GigaPhoenix_12205b88.webp + Stratoforce_face.JPG_4b87aa29.webp):
 * Cobalt-blue armored Megazord with bright yellow V/boomerang chest wings & inner red stripes,
 * silver shoulder pods, black forearms with gold cuffs, silver thighs, orange-red toe caps,
 * and blue T-stabilizer crown helmet with red brow slit optics, yellow lower hex optics, and slatted ear fins.
 */
private fun DrawScope.drawStratoforceMegazordSprite(
    c: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
    isBracing: Boolean,
) {
    val cobalt = if (isHit) Color.White else Color(0xFF1D4ED8)
    val darkNavy = if (isHit) Color(0xFFDCE7FF) else Color(0xFF1E293B)
    val silver = Color(0xFFE2E8F0)
    val boomYellow = Color(0xFFFACC15)
    val stripeRed = Color(0xFFDC2626)
    val toeOrangeRed = Color(0xFFEA580C)
    val bob = sin(idleWave * PI).toFloat() * 2.5f * s

    // Silver thighs, cobalt shins with vertical silver panel strip, orange-red toe caps
    listOf(-18f, 18f).forEach { lx ->
        drawRoundRect(silver, Offset(c.x + lx * s - 9f * s, c.y + 12f * s), Size(18f * s, 18f * s), CornerRadius(3f * s, 3f * s))
        drawRoundRect(cobalt, Offset(c.x + lx * s - 10f * s, c.y + 28f * s), Size(20f * s, 28f * s), CornerRadius(4f * s, 4f * s))
        drawRect(silver, Offset(c.x + lx * s - 2f * s, c.y + 32f * s), Size(4f * s, 18f * s))
        // Knee guard
        drawRoundRect(cobalt, Offset(c.x + lx * s - 8f * s, c.y + 24f * s), Size(16f * s, 8f * s), CornerRadius(2f * s, 2f * s))
        // Dark foot + orange-red toe cap
        drawRoundRect(darkNavy, Offset(c.x + lx * s - 11f * s, c.y + 54f * s), Size(22f * s, 10f * s), CornerRadius(3f * s, 3f * s))
        drawRoundRect(toeOrangeRed, Offset(c.x + lx * s - 9f * s, c.y + 57f * s), Size(18f * s, 7f * s), CornerRadius(2f * s, 2f * s))
    }

    // Waist & gold center buckle
    drawRoundRect(cobalt, Offset(c.x - 24f * s, c.y + 2f * s + bob), Size(48f * s, 14f * s), CornerRadius(3f * s, 3f * s))
    drawRoundRect(boomYellow, Offset(c.x - 6f * s, c.y + 5f * s + bob), Size(12f * s, 8f * s), CornerRadius(2f * s, 2f * s))

    // Cobalt torso + black/silver chest vents + red core + bright yellow boomerang V-wings with inner red stripes
    drawRoundRect(cobalt, Offset(c.x - 28f * s, c.y - 34f * s + bob), Size(56f * s, 38f * s), CornerRadius(6f * s, 6f * s))
    drawRoundRect(darkNavy, Offset(c.x - 20f * s, c.y - 26f * s + bob), Size(40f * s, 22f * s), CornerRadius(3f * s, 3f * s))
    val boomPath = Path().apply {
        moveTo(c.x - 30f * s, c.y - 34f * s + bob)
        lineTo(c.x - 16f * s, c.y - 34f * s + bob)
        lineTo(c.x, c.y - 12f * s + bob)
        lineTo(c.x + 16f * s, c.y - 34f * s + bob)
        lineTo(c.x + 30f * s, c.y - 34f * s + bob)
        lineTo(c.x + 4f * s, c.y - 2f * s + bob)
        lineTo(c.x - 4f * s, c.y - 2f * s + bob)
        close()
    }
    drawPath(boomPath, boomYellow)
    drawLine(stripeRed, Offset(c.x - 22f * s, c.y - 32f * s + bob), Offset(c.x - 3f * s, c.y - 9f * s + bob), strokeWidth = 3f * s)
    drawLine(stripeRed, Offset(c.x + 22f * s, c.y - 32f * s + bob), Offset(c.x + 3f * s, c.y - 9f * s + bob), strokeWidth = 3f * s)
    drawCircle(stripeRed, 4.5f * s, Offset(c.x, c.y - 18f * s + bob))

    // Silver shoulder pods, cobalt upper arms, black forearms with gold wrist cuffs
    listOf(-1f, 1f).forEach { dir ->
        val ax = c.x + dir * (35f + if (isAttacking && dir > 0) 7f else 0f) * s
        drawRoundRect(silver, Offset(ax - 9f * s, c.y - 36f * s + bob), Size(18f * s, 16f * s), CornerRadius(5f * s, 5f * s))
        drawRoundRect(cobalt, Offset(ax - 7f * s, c.y - 20f * s + bob), Size(14f * s, 16f * s), CornerRadius(3f * s, 3f * s))
        drawRoundRect(darkNavy, Offset(ax - 8f * s, c.y - 4f * s + bob), Size(16f * s, 18f * s), CornerRadius(3f * s, 3f * s))
        drawRect(boomYellow, Offset(ax - 8f * s, c.y + 8f * s + bob), Size(16f * s, 5f * s))
    }

    // Stratoforce Head (from Stratoforce_face.JPG): blue dome + T-rudder crown + silver wing ear fins + red upper brow slits + yellow lower hex vents
    val hy = c.y - 50f * s + bob
    drawRect(cobalt, Offset(c.x - 16f * s, hy - 22f * s), Size(32f * s, 5f * s))
    drawRect(cobalt, Offset(c.x - 4f * s, hy - 18f * s), Size(8f * s, 8f * s))
    // Flaring slatted ear fins
    listOf(-1f, 1f).forEach { dir ->
        val ear = Path().apply {
            moveTo(c.x + dir * 13f * s, hy - 8f * s)
            lineTo(c.x + dir * 24f * s, hy - 13f * s)
            lineTo(c.x + dir * 22f * s, hy + 6f * s)
            lineTo(c.x + dir * 13f * s, hy + 8f * s)
            close()
        }
        drawPath(ear, silver)
        drawLine(darkNavy, Offset(c.x + dir * 15f * s, hy - 2f * s), Offset(c.x + dir * 22f * s, hy - 3f * s), strokeWidth = 1.6f * s)
    }
    drawCircle(cobalt, 14f * s, Offset(c.x, hy))
    drawRoundRect(silver, Offset(c.x - 10f * s, hy - 4f * s), Size(20f * s, 15f * s), CornerRadius(4f * s, 4f * s))
    // Red slit visor eyes
    drawLine(stripeRed, Offset(c.x - 9f * s, hy - 6f * s), Offset(c.x - 2f * s, hy - 5f * s), strokeWidth = 2.8f * s, cap = StrokeCap.Round)
    drawLine(stripeRed, Offset(c.x + 2f * s, hy - 5f * s), Offset(c.x + 9f * s, hy - 6f * s), strokeWidth = 2.8f * s, cap = StrokeCap.Round)
    // Yellow hexagonal lower optic vents
    drawCircle(boomYellow, 2.4f * s, Offset(c.x - 5f * s, hy + 2f * s))
    drawCircle(boomYellow, 2.4f * s, Offset(c.x + 5f * s, hy + 2f * s))
    drawRect(darkNavy, Offset(c.x - 4f * s, hy + 7f * s), Size(8f * s, 3f * s))

    if (isBracing) {
        drawCircle(CyberCyan.copy(alpha = 0.25f), 58f * s, c, style = Stroke(width = 3f * s))
    }
}

/**
 * All 5 Stratoforce Component Jets (SSG-GigaWing_1..5):
 * 1: Tri-module lead fighter with twin side booster pods
 * 2: Broad blue carrier jet with tall black dorsal stabilizer
 * 3: Heavy dual-nacelle VTOL torso jet
 * 4 & 5: Sleek blue/black stealth wedge leg jets (5 with vertical white tail fin & yellow wingtip trim)
 */
private fun DrawScope.drawStratoforceGigaWingSquadron(
    c: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val cobalt = if (isHit) Color.White else Color(0xFF1D4ED8)
    val darkNavy = Color(0xFF0F172A)
    val amber = Color(0xFFF59E0B)
    val silver = Color(0xFFE2E8F0)
    val yellowTrim = Color(0xFFFACC15)
    val thrust = sin(idleWave * PI).toFloat() * 4f * s
    val lunge = if (isAttacking) 8f * s else 0f

    fun drawJetShell(pos: Offset, scaleJet: Float, hasVerticalWhiteFin: Boolean = false, hasTallBlackFin: Boolean = false, twinPods: Boolean = false) {
        val js = s * scaleJet
        val body = Path().apply {
            moveTo(pos.x + 28f * js, pos.y)
            lineTo(pos.x - 16f * js, pos.y - 16f * js)
            lineTo(pos.x - 22f * js, pos.y)
            lineTo(pos.x - 16f * js, pos.y + 16f * js)
            close()
        }
        drawPath(body, cobalt)
        drawPath(body, darkNavy, style = Stroke(width = 1.6f * js))
        // Amber canopy
        drawRoundRect(amber, Offset(pos.x + 6f * js, pos.y - 4f * js), Size(11f * js, 8f * js), CornerRadius(2f * js, 2f * js))
        if (twinPods) {
            drawRoundRect(silver, Offset(pos.x - 8f * js, pos.y - 18f * js), Size(18f * js, 5f * js), CornerRadius(2f * js, 2f * js))
            drawRoundRect(silver, Offset(pos.x - 8f * js, pos.y + 13f * js), Size(18f * js, 5f * js), CornerRadius(2f * js, 2f * js))
        }
        if (hasTallBlackFin) {
            drawRect(darkNavy, Offset(pos.x - 14f * js, pos.y - 18f * js), Size(10f * js, 8f * js))
            drawLine(yellowTrim, Offset(pos.x - 18f * js, pos.y + 10f * js), Offset(pos.x - 8f * js, pos.y + 10f * js), strokeWidth = 2.2f * js)
        }
        if (hasVerticalWhiteFin) {
            drawRect(Color.White, Offset(pos.x - 16f * js, pos.y - 14f * js), Size(9f * js, 7f * js))
            drawLine(yellowTrim, Offset(pos.x - 16f * js, pos.y - 15f * js), Offset(pos.x - 12f * js, pos.y - 15f * js), strokeWidth = 2.2f * js)
        }
    }

    // GigaWing 2 (upper left) & GigaWing 3 (lower left)
    drawJetShell(Offset(c.x - 36f * s + lunge * 0.6f, c.y - 28f * s - thrust * 0.5f), 0.72f, hasTallBlackFin = true)
    drawJetShell(Offset(c.x - 38f * s + lunge * 0.6f, c.y + 28f * s + thrust * 0.5f), 0.72f, twinPods = true)
    // GigaWing 4 & 5 (upper & lower right flankers)
    drawJetShell(Offset(c.x + 28f * s + lunge * 0.8f, c.y - 34f * s + thrust * 0.3f), 0.68f)
    drawJetShell(Offset(c.x + 28f * s + lunge * 0.8f, c.y + 34f * s - thrust * 0.3f), 0.68f, hasVerticalWhiteFin = true)
    // GigaWing 1 (lead center tri-module fighter)
    drawJetShell(Offset(c.x + 4f * s + lunge, c.y - thrust * 0.3f), 0.94f, twinPods = true)
}

/**
 * Phoenix Galactabeast (SSG-GingaPhoenix_58202cd2.webp — Stratoforce "beast" mode):
 * Cobalt/sapphire armored dragon-phoenix beast with dark-blue-to-cyan ribbed feathered wings,
 * bright orange/gold glowing chest furnace, golden lower shins with 3-clawed talons, and sweeping cobalt tail.
 */
private fun DrawScope.drawPhoenixGalactabeastSprite(
    c: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val sapphire = if (isHit) Color.White else Color(0xFF1D4ED8)
    val deepBlue = if (isHit) Color(0xFFE0ECFF) else Color(0xFF1E3A8A)
    val wingCyan = if (isHit) Color.White else Color(0xFF06B6D4)
    val flameOrange = Color(0xFFF97316)
    val goldTalon = Color(0xFFFACC15)
    val flap = sin(idleWave * PI).toFloat() * 7f * s

    // Large ribbed azure-to-cyan feathered Phoenix wings
    listOf(-1f, 1f).forEach { dir ->
        val wing = Path().apply {
            moveTo(c.x + dir * 14f * s, c.y - 12f * s)
            lineTo(c.x + dir * 86f * s, c.y - 46f * s - flap)
            lineTo(c.x + dir * 68f * s, c.y + 14f * s - flap * 0.4f)
            lineTo(c.x + dir * 18f * s, c.y + 14f * s)
            close()
        }
        drawPath(wing, wingCyan)
        drawLine(deepBlue, Offset(c.x + dir * 14f * s, c.y - 12f * s), Offset(c.x + dir * 86f * s, c.y - 46f * s - flap), strokeWidth = 6f * s, cap = StrokeCap.Round)
    }

    // Sweeping cobalt tail & golden lower shins with 3-clawed talons
    drawLine(sapphire, Offset(c.x - 10f * s, c.y + 24f * s), Offset(c.x - 46f * s, c.y + 44f * s), strokeWidth = 9f * s, cap = StrokeCap.Round)
    listOf(-16f, 16f).forEach { lx ->
        drawRoundRect(sapphire, Offset(c.x + lx * s - 8f * s, c.y + 14f * s), Size(16f * s, 18f * s), CornerRadius(5f * s, 5f * s))
        drawRoundRect(goldTalon, Offset(c.x + lx * s - 6f * s, c.y + 30f * s), Size(12f * s, 18f * s), CornerRadius(3f * s, 3f * s))
        drawRoundRect(flameOrange, Offset(c.x + lx * s - 9f * s, c.y + 46f * s), Size(18f * s, 9f * s), CornerRadius(2f * s, 2f * s))
    }

    // Sapphire belly armor + bright glowing orange-gold Phoenix chest crest
    drawRoundRect(deepBlue, Offset(c.x - 21f * s, c.y - 22f * s), Size(42f * s, 44f * s), CornerRadius(10f * s, 10f * s))
    drawRoundRect(sapphire, Offset(c.x - 16f * s, c.y - 2f * s), Size(32f * s, 20f * s), CornerRadius(5f * s, 5f * s))
    drawOval(flameOrange, Offset(c.x - 12f * s, c.y - 18f * s), Size(24f * s, 14f * s))
    drawOval(goldTalon, Offset(c.x - 7f * s, c.y - 15f * s), Size(14f * s, 8f * s))

    // Horned crested cobalt head
    val lungeHead = if (isAttacking) 5f * s else 0f
    drawLine(sapphire, Offset(c.x, c.y - 20f * s), Offset(c.x + 2f * s + lungeHead, c.y - 38f * s), strokeWidth = 13f * s, cap = StrokeCap.Round)
    drawCircle(sapphire, 10f * s, Offset(c.x + 3f * s + lungeHead, c.y - 42f * s))
    drawLine(goldTalon, Offset(c.x + 2f * s + lungeHead, c.y - 47f * s), Offset(c.x - 10f * s + lungeHead, c.y - 57f * s), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
    drawCircle(goldTalon, 2.6f * s, Offset(c.x + 7f * s + lungeHead, c.y - 43f * s))
}

private fun DrawScope.drawAstroMegazordSprite(
    c: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
    isBracing: Boolean,
) {
    val bob = sin(idleWave * PI).toFloat() * 3.0f * s
    val swing = if (isAttacking) 20f * s else 0f
    val cobalt = if (isHit) Color.White else Color(0xFF1D4ED8)
    val cobaltDeep = if (isHit) Color.White else Color(0xFF1E3A8A)
    val crimson = if (isHit) Color.White else Color(0xFFDC2626)
    val hullBlack = if (isHit) Color.White else Color(0xFF111827)
    val silver = if (isHit) Color.White else Color(0xFFE2E8F0)
    val gold = if (isHit) Color.White else MorphinGold

    // Rear twin red shuttle tail wing fins
    listOf(-1f, 1f).forEach { dir ->
        val wing = Path().apply {
            moveTo(c.x + dir * 18f * s, c.y - 26f * s + bob)
            lineTo(c.x + dir * 52f * s, c.y - 54f * s + bob)
            lineTo(c.x + dir * 44f * s, c.y - 6f * s + bob)
            close()
        }
        drawPath(wing, crimson)
        drawPath(wing, Color.Black, style = Stroke(width = 2.2f * s))
    }

    // Cobalt legs with silver knee crest & red knee fins
    listOf(-18f, 18f).forEach { lx ->
        drawRoundRect(silver, Offset(c.x + lx * s - 9f * s, c.y + 10f * s), Size(18f * s, 14f * s), CornerRadius(3f * s, 3f * s))
        drawRoundRect(cobalt, Offset(c.x + lx * s - 10f * s, c.y + 22f * s), Size(20f * s, 32f * s), CornerRadius(4f * s, 4f * s))
        drawRect(crimson, Offset(c.x + lx * s - 6f * s, c.y + 21f * s), Size(12f * s, 7f * s))
        drawRoundRect(hullBlack, Offset(c.x + lx * s - 12f * s, c.y + 48f * s), Size(24f * s, 10f * s), CornerRadius(3f * s, 3f * s))
        drawRect(gold, Offset(c.x + lx * s - 8f * s, c.y + 52f * s), Size(16f * s, 4f * s))
    }

    // White belt with gold rectangular Astro buckle
    drawRoundRect(cobalt, Offset(c.x - 24f * s, c.y - 2f * s + bob), Size(48f * s, 14f * s), CornerRadius(3f * s, 3f * s))
    drawRect(Color.White, Offset(c.x - 22f * s, c.y + 2f * s + bob), Size(44f * s, 6f * s))
    drawRoundRect(gold, Offset(c.x - 8f * s, c.y + bob), Size(16f * s, 10f * s), CornerRadius(2f * s, 2f * s))

    // Cobalt torso + red chest frame + black/silver shuttle bay w/ gold V-crest (NO 'M')
    drawRoundRect(cobalt, Offset(c.x - 32f * s, c.y - 36f * s + bob), Size(64f * s, 40f * s), CornerRadius(7f * s, 7f * s))
    drawRoundRect(crimson, Offset(c.x - 22f * s, c.y - 31f * s + bob), Size(44f * s, 28f * s), CornerRadius(4f * s, 4f * s))
    drawRoundRect(hullBlack, Offset(c.x - 16f * s, c.y - 26f * s + bob), Size(32f * s, 20f * s), CornerRadius(3f * s, 3f * s))
    drawLine(gold, Offset(c.x - 11f * s, c.y - 22f * s + bob), Offset(c.x, c.y - 10f * s + bob), strokeWidth = 3.6f * s, cap = StrokeCap.Round)
    drawLine(gold, Offset(c.x, c.y - 10f * s + bob), Offset(c.x + 11f * s, c.y - 22f * s + bob), strokeWidth = 3.6f * s, cap = StrokeCap.Round)

    // White-framed shoulder louver vents
    listOf(-1f, 1f).forEach { dir ->
        val sx = c.x + dir * 32f * s
        drawRoundRect(Color.White, Offset(sx - 10f * s, c.y - 36f * s + bob), Size(20f * s, 16f * s), CornerRadius(4f * s, 4f * s))
        drawRect(hullBlack, Offset(sx - 7f * s, c.y - 32f * s + bob), Size(14f * s, 8f * s))
        drawRoundRect(cobaltDeep, Offset(sx - 8f * s, c.y - 18f * s + bob), Size(16f * s, 20f * s), CornerRadius(4f * s, 4f * s))
    }

    // Blue & white shuttle-nose helmet + yellow twin visor optics + metallic faceplate
    val hy = c.y - 51f * s + bob
    drawRoundRect(cobalt, Offset(c.x - 15f * s, hy - 14f * s), Size(30f * s, 26f * s), CornerRadius(6f * s, 6f * s))
    drawRoundRect(Color.White, Offset(c.x - 6f * s, hy - 20f * s), Size(12f * s, 10f * s), CornerRadius(3f * s, 3f * s))
    drawRoundRect(hullBlack, Offset(c.x - 11f * s, hy - 6f * s), Size(22f * s, 8f * s), CornerRadius(2f * s, 2f * s))
    drawRect(gold, Offset(c.x - 9f * s, hy - 4f * s), Size(7f * s, 4f * s))
    drawRect(gold, Offset(c.x + 2f * s, hy - 4f * s), Size(7f * s, 4f * s))
    drawRoundRect(silver, Offset(c.x - 7f * s, hy + 2f * s), Size(14f * s, 9f * s), CornerRadius(2f * s, 2f * s))

    // Winged Astro Shield on right forearm + Astro Megazord Saber on left/active side
    val shieldShift = if (isBracing) 6f * s else 0f
    drawRoundRect(cobalt, Offset(c.x + 30f * s - shieldShift, c.y - 24f * s + bob), Size(20f * s, 30f * s), CornerRadius(4f * s, 4f * s))
    drawRect(gold, Offset(c.x + 34f * s - shieldShift, c.y - 14f * s + bob), Size(12f * s, 10f * s))

    val swordBase = Offset(c.x - 36f * s - swing * 0.2f, c.y - 2f * s + bob)
    val swordTip = Offset(swordBase.x + 38f * s + swing * 0.7f, swordBase.y - 62f * s)
    drawLine(CyberCyan.copy(alpha = 0.72f), swordBase, swordTip, strokeWidth = 10f * s, cap = StrokeCap.Round)
    drawLine(Color.White, swordBase, swordTip, strokeWidth = 4.5f * s, cap = StrokeCap.Round)
}

private fun DrawScope.drawAstroMegashipSprite(
    c: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
) {
    val hover = sin(idleWave * PI).toFloat() * 4.0f * s
    val lunge = if (isAttacking) 12f * s else 0f
    val cobalt = if (isHit) Color.White else Color(0xFF1D4ED8)
    val hullBlack = if (isHit) Color.White else Color(0xFF111827)
    val copper = if (isHit) Color.White else Color(0xFFD97706)
    val silver = if (isHit) Color.White else Color(0xFFE2E8F0)
    val wingYellow = Color(0xFFFACC15)

    // Swept rear black delta wings with yellow wingtip stripes
    val wings = Path().apply {
        moveTo(c.x - 8f * s + lunge, c.y - 4f * s + hover)
        lineTo(c.x - 56f * s + lunge, c.y - 34f * s + hover)
        lineTo(c.x - 62f * s + lunge, c.y + 18f * s + hover)
        lineTo(c.x - 10f * s + lunge, c.y + 24f * s + hover)
        close()
    }
    drawPath(wings, hullBlack)
    drawLine(wingYellow, Offset(c.x - 55f * s + lunge, c.y - 30f * s + hover), Offset(c.x - 60f * s + lunge, c.y + 16f * s + hover), strokeWidth = 4.5f * s)

    // Sleek cobalt delta triangle fuselage facing right
    val hull = Path().apply {
        moveTo(c.x + 62f * s + lunge, c.y + 2f * s + hover)
        lineTo(c.x - 42f * s + lunge, c.y - 20f * s + hover)
        lineTo(c.x - 48f * s + lunge, c.y + 18f * s + hover)
        close()
    }
    drawPath(hull, cobalt)
    drawPath(hull, Color.Black, style = Stroke(width = 2.4f * s))

    // Silver dorsal spine panel + white dorsal tail fin + copper forward canopy
    drawRoundRect(silver, Offset(c.x - 16f * s + lunge, c.y - 8f * s + hover), Size(34f * s, 10f * s), CornerRadius(3f * s, 3f * s))
    val fin = Path().apply {
        moveTo(c.x - 24f * s + lunge, c.y - 10f * s + hover)
        lineTo(c.x - 42f * s + lunge, c.y - 36f * s + hover)
        lineTo(c.x - 42f * s + lunge, c.y - 8f * s + hover)
        close()
    }
    drawPath(fin, Color.White)
    drawPath(fin, Color.Black, style = Stroke(width = 2.0f * s))

    val canopy = Path().apply {
        moveTo(c.x + 48f * s + lunge, c.y + 2f * s + hover)
        lineTo(c.x + 22f * s + lunge, c.y - 7f * s + hover)
        lineTo(c.x + 18f * s + lunge, c.y + 3f * s + hover)
        close()
    }
    drawPath(canopy, copper)
    drawLine(CyberCyan, Offset(c.x - 52f * s + lunge, c.y + 6f * s + hover), Offset(c.x - 68f * s + lunge, c.y + 6f * s + hover), strokeWidth = 5f * s, cap = StrokeCap.Round)
}

private fun DrawScope.drawWhiteTigerMegazordSprite(
    c: Offset,
    isHit: Boolean,
    isAttacking: Boolean,
    idleWave: Float,
    s: Float,
    isBlackForm: Boolean,
) {
    val lunge = if (isAttacking) 12f * s else 0f
    val bob = sin(idleWave * PI).toFloat() * 2.5f * s
    val cx = c.x + lunge
    val cy = c.y - bob
    val ink = Color(0xFF05070C)
    val mainArmor = if (isHit) Color.White else if (isBlackForm) Color(0xFF161B26) else Color(0xFFF3F6FA)
    val shadowArmor = if (isBlackForm) Color(0xFF0C1018) else Color(0xFFC2CBD9)
    val goldTrim = if (isBlackForm) Color(0xFFFFC83D) else Color(0xFFF5B727)
    val visorOptics = if (isBlackForm) Color(0xFFFF3B30) else Color(0xFF10B981)
    val shoulderDark = if (isBlackForm) Color(0xFF2B3242) else Color(0xFF181C24)

    drawRoundRect(mainArmor, Offset(cx - 28f * s, cy + 16f * s), Size(20f * s, 32f * s), CornerRadius(3f * s, 3f * s))
    drawRoundRect(ink, Offset(cx - 28f * s, cy + 16f * s), Size(20f * s, 32f * s), CornerRadius(3f * s, 3f * s), style = Stroke(2.4f * s))
    drawRoundRect(mainArmor, Offset(cx + 8f * s, cy + 16f * s), Size(20f * s, 32f * s), CornerRadius(3f * s, 3f * s))
    drawRoundRect(ink, Offset(cx + 8f * s, cy + 16f * s), Size(20f * s, 32f * s), CornerRadius(3f * s, 3f * s), style = Stroke(2.4f * s))
    drawRect(goldTrim, Offset(cx - 25f * s, cy + 20f * s), Size(14f * s, 5f * s))
    drawRect(goldTrim, Offset(cx + 11f * s, cy + 20f * s), Size(14f * s, 5f * s))

    drawRoundRect(mainArmor, Offset(cx - 24f * s, cy - 28f * s), Size(48f * s, 44f * s), CornerRadius(5f * s, 5f * s))
    drawRoundRect(ink, Offset(cx - 24f * s, cy - 28f * s), Size(48f * s, 44f * s), CornerRadius(5f * s, 5f * s), style = Stroke(2.6f * s))
    drawRect(shadowArmor, Offset(cx - 20f * s, cy - 22f * s), Size(40f * s, 10f * s))
    drawRoundRect(goldTrim, Offset(cx - 14f * s, cy - 19f * s), Size(28f * s, 22f * s), CornerRadius(4f * s, 4f * s))
    drawRoundRect(ink, Offset(cx - 14f * s, cy - 19f * s), Size(28f * s, 22f * s), CornerRadius(4f * s, 4f * s), style = Stroke(2.0f * s))
    drawRect(visorOptics, Offset(cx - 9f * s, cy - 13f * s), Size(5f * s, 4f * s))
    drawRect(visorOptics, Offset(cx + 4f * s, cy - 13f * s), Size(5f * s, 4f * s))
    drawCircle(visorOptics, radius = 4f * s, center = Offset(cx, cy - 4f * s))

    drawRoundRect(shoulderDark, Offset(cx - 42f * s, cy - 30f * s), Size(18f * s, 24f * s), CornerRadius(4f * s, 4f * s))
    drawRoundRect(ink, Offset(cx - 42f * s, cy - 30f * s), Size(18f * s, 24f * s), CornerRadius(4f * s, 4f * s), style = Stroke(2.4f * s))
    drawRoundRect(shoulderDark, Offset(cx + 24f * s, cy - 30f * s), Size(18f * s, 24f * s), CornerRadius(4f * s, 4f * s))
    drawRoundRect(ink, Offset(cx + 24f * s, cy - 30f * s), Size(18f * s, 24f * s), CornerRadius(4f * s, 4f * s), style = Stroke(2.4f * s))
    drawRect(goldTrim, Offset(cx - 40f * s, cy - 24f * s), Size(14f * s, 4f * s))
    drawRect(goldTrim, Offset(cx + 26f * s, cy - 24f * s), Size(14f * s, 4f * s))

    drawRoundRect(mainArmor, Offset(cx - 40f * s, cy - 6f * s), Size(14f * s, 24f * s), CornerRadius(3f * s, 3f * s))
    drawRoundRect(ink, Offset(cx - 40f * s, cy - 6f * s), Size(14f * s, 24f * s), CornerRadius(3f * s, 3f * s), style = Stroke(2.0f * s))
    drawRoundRect(mainArmor, Offset(cx + 26f * s, cy - 6f * s), Size(14f * s, 24f * s), CornerRadius(3f * s, 3f * s))
    drawRoundRect(ink, Offset(cx + 26f * s, cy - 6f * s), Size(14f * s, 24f * s), CornerRadius(3f * s, 3f * s), style = Stroke(2.0f * s))

    val swordStart = Offset(cx + 36f * s, cy + 4f * s)
    val swordTip = Offset(
        cx + (if (isBlackForm) 68f else 58f) * s,
        cy - (if (isAttacking) 32f else if (isBlackForm) 48f else 40f) * s,
    )
    drawLine(ink, swordStart, swordTip, strokeWidth = (if (isBlackForm) 10f else 8f) * s, cap = StrokeCap.Square)
    drawLine(
        color = if (isBlackForm) Color(0xFF1F2735) else Color(0xFFFFE082),
        start = swordStart,
        end = swordTip,
        strokeWidth = (if (isBlackForm) 6f else 4.5f) * s,
        cap = StrokeCap.Square,
    )
    if (isBlackForm) {
        drawLine(goldTrim, Offset(swordStart.x + 2f * s, swordStart.y - 2f * s), swordTip, strokeWidth = 2.0f * s)
    }

    drawRoundRect(mainArmor, Offset(cx - 14f * s, cy - 52f * s), Size(28f * s, 22f * s), CornerRadius(5f * s, 5f * s))
    drawRoundRect(ink, Offset(cx - 14f * s, cy - 52f * s), Size(28f * s, 22f * s), CornerRadius(5f * s, 5f * s), style = Stroke(2.4f * s))
    val crown = Path().apply {
        moveTo(cx, cy - 66f * s)
        lineTo(cx - 16f * s, cy - 48f * s)
        lineTo(cx + 16f * s, cy - 48f * s)
        close()
    }
    drawPath(crown, goldTrim)
    drawPath(crown, ink, style = Stroke(2.0f * s))
    drawRect(visorOptics, Offset(cx - 9f * s, cy - 43f * s), Size(18f * s, 5f * s))
    drawRect(ink, Offset(cx - 9f * s, cy - 43f * s), Size(18f * s, 5f * s), style = Stroke(1.6f * s))
}

/**
 * Reusable framed HD Pixel-Art Zord & Megazord sprite composable for Hangar cards,
 * Codex entries, Loading Screen spotlights, and Event dossiers.
 */
@Composable
fun Hd2dZordSprite(
    zordId: String,
    zordName: String = zordId,
    primaryColor: Color = RangerCrimson,
    accentColor: Color = MorphinGold,
    formId: String = "",
    locked: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember(context) {
        ApprovedRangerBitmapStore.init(context)
        HdSpriteAtlasStore.init(context)
    }
    val form = zordVisualFormFor(zordId, formId)
    val hdZordPkg = remember(zordId, formId) {
        HdSpriteAnimationRegistry.resolveZordPackage(zordId, formId)
    }
    val liveIdleWave = if (hdZordPkg != null && !locked) {
        val idleDuration = remember(hdZordPkg) {
            hdZordPkg.sequenceFor(HdZordAnimState.IDLE_MECHANICAL).totalDurationMs.coerceIn(900, 2200)
        }
        val transition = rememberInfiniteTransition(label = "hdZordIdle_${zordId}_${formId}")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = idleDuration, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "hdZordIdlePhase",
        )
        phase
    } else {
        0.5f
    }
    Canvas(
        modifier = modifier.semantics {
            contentDescription = if (locked) "$zordName locked pixel Zord" else "$zordName HD pixel Zord"
        },
    ) {
        val w = size.width
        val h = size.height
        val minDim = min(w, h)
        // Atmospheric dark arcade hangar backdrop
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF090D18),
                    if (locked) Color(0xFF141822) else primaryColor.copy(alpha = 0.22f),
                    Color(0xFF060911),
                ),
            ),
        )
        // Subtle retro arcade perspective floor grid
        val floorY = h * 0.78f
        drawLine(
            color = (if (locked) Color(0xFF475266) else accentColor).copy(alpha = 0.35f),
            start = Offset(0f, floorY),
            end = Offset(w, floorY),
            strokeWidth = 1.5f,
        )
        val spriteScale = (minDim / 182f).coerceAtLeast(0.10f) * if (form == ZordVisualForm.COMBINED_MEGAZORD) 0.94f else 1.0f
        drawHd2dZordSprite(
            center = Offset(w * 0.5f, h * 0.50f),
            zordId = zordId,
            primaryColor = if (locked) Color(0xFF525A6B) else primaryColor,
            accentColor = if (locked) Color(0xFF7B8599) else accentColor,
            idleWave = liveIdleWave,
            scale = spriteScale,
            formId = formId,
            hdZordAnimState = if (hdZordPkg != null) HdZordAnimState.IDLE_MECHANICAL else null,
        )
        if (locked) {
            drawRect(Color(0x88070910))
        }
    }
}

