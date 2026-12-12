package com.example.ui.hd2d

import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Exact **Option B — Classic 90s Arcade Chibi** 96×96 HD pixel-art Ranger sprite rasterizer
 * (and 64×64 sculpted helmet portrait rasterizer).
 *
 * Faithfully reproduces every artistic hallmark of the approved Option B prototype (`option_b.png`):
 * - Oversized 3/4-turned sculpted chibi helmet (~48% total height) with 4-tone cel shading,
 *   sculpted brow/animal eyes/crests, silver toothed jaw trim, glossy curved black visor with
 *   electric-cyan specular reflection, and silver pixel-shaded mouthpiece with sculpted lips.
 * - Compact athletic chibi torso (~22% height) with crisp high-res season chest emblem/armor
 *   and white Morpher belt with metallic silver frame & gold Power Coin buckle.
 * - Oversized Pocket-Fighter style cuffed white gloved fists (curled fingers & knuckles,
 *   patterned wrist cuffs — viewer-left gripping full-scale signature weapon, viewer-right raised in guard).
 * - Wide planted arcade stance legs & chunky flared white cuffed boots with diamond/season trim.
 * - Crisp 2-pixel ink-black (`#05070C`) morphological outlines separating every anatomical layer.
 */
object OptionBRangerChibiRenderer {

    const val SPRITE_SIZE = 96
    const val PORTRAIT_SIZE = 64

    /**
     * Renders a full-body 96×96 Option B Classic 90s Arcade Chibi Ranger frame into a pure-Kotlin
     * [OptionBPixelCanvas] (directly testable on JVM and cached into [ImageBitmap] at runtime).
     */
    fun renderRangerSpriteCanvas(
        spec: Hd2dRangerVisualSpec,
        frame: AnimFrameSpec,
        category: RangerAnimCategory,
        victoryVariant: Hd2dVictoryPoseVariant,
        isHit: Boolean,
        isAttacking: Boolean,
        flutterPhase: Int,
    ): OptionBPixelCanvas {
        val canvas = OptionBPixelCanvas(SPRITE_SIZE, SPRITE_SIZE)
        val isDefeat = category == RangerAnimCategory.DEFEAT
        val isVictory = category == RangerAnimCategory.VICTORY
        val isGuard = category == RangerAnimCategory.DEFENSIVE_REACTION
        val pal = OptionBPackedPalette.from(spec.palette, isHit = isHit, isDefeat = isDefeat)

        // Translate coarse AnimFrameSpec offsets into 96×96 pixel coordinates
        val bobY = if (isDefeat) 6 else (frame.bodyOffsetY * 2.2f).roundToInt().coerceIn(-6, 5)
        val leanX = (frame.torsoLeanPx * 2).coerceIn(-6, 6)
        val headShiftX = leanX + (frame.headTiltPx * 2).coerceIn(-4, 4)
        val stride = (frame.legStridePx * 2).coerceIn(-4, 6)

        // Reusable temporary layer for crisp per-limb morphological outlining!
        val layer = OptionBPixelCanvas(SPRITE_SIZE, SPRITE_SIZE)

        // --- LAYER 1: Flowing Cape / Ninja Scarf (behind body) ---
        if (spec.capeStyle != Hd2dCapeStyle.NONE) {
            layer.clear()
            drawCapeLayer(layer, spec.capeStyle, pal, bobY, leanX, flutterPhase)
            canvas.blitWithOutline(layer, pal.outline, outlineThickness = 1)
        }

        // --- LAYER 2: Wide Planted Legs & Chunky White Cuffed Arcade Boots (y = 64..92) ---
        layer.clear()
        drawLegsAndBootsLayer(layer, spec, pal, bobY, leanX, stride, isDefeat)
        canvas.blitWithOutline(layer, pal.outline, outlineThickness = 2)

        // --- LAYER 3: Compact Athletic Chibi Torso, Season Chest Armor & Morpher Belt (y = 46..68) ---
        layer.clear()
        drawTorsoAndBeltLayer(layer, spec, pal, bobY, leanX)
        canvas.blitWithOutline(layer, pal.outline, outlineThickness = 1)

        // --- LAYER 4: Viewer-Left Weapon Arm + Full-Scale Detailed Signature Pixel Weapon ---
        val weaponHandX = (25 + leanX + (if (isAttacking) 12 else frame.frontArmDx * 2)).coerceIn(16, 48)
        val weaponHandY = (60 + bobY + (if (isVictory) -8 else frame.frontArmDy * 2)).coerceIn(44, 72)

        // 4A. Upper weapon arm & forearm sleeve connecting shoulder to gripping fist
        layer.clear()
        drawWeaponArmLayer(layer, spec, pal, shoulderX = 39 + leanX, shoulderY = 53 + bobY, handX = weaponHandX, handY = weaponHandY)
        canvas.blitWithOutline(layer, pal.outline, outlineThickness = 1)

        // 4B. Full-scale Option B Signature Pixel Weapon (exact option_b.png Power Sword / 42 weapons!)
        layer.clear()
        drawOptionBSignatureWeaponLayer(
            layer = layer,
            handX = weaponHandX,
            handY = weaponHandY,
            weaponStyle = spec.weaponStyle,
            pal = pal,
            isAttacking = isAttacking,
            weaponSwingStep = frame.weaponSwingStep,
            isDefeat = isDefeat,
        )
        canvas.blitWithOutline(layer, pal.outline, outlineThickness = 1)

        // 4C. Oversized Cuffed White Weapon-Gripping Fist wrapped over the weapon grip!
        layer.clear()
        drawGrippingFistLayer(layer, weaponHandX, weaponHandY, spec, pal)
        canvas.blitWithOutline(layer, pal.outline, outlineThickness = 1)

        // --- LAYER 5: Raised Viewer-Right Pocket-Fighter Guard Fist (x = 70..87, y = 41..61) ---
        val guardFistX = when {
            isGuard -> 63 + leanX
            isVictory && victoryVariant == Hd2dVictoryPoseVariant.LEADER_SALUTE -> 80 + leanX
            isAttacking -> 75 + leanX
            else -> (79 + leanX + frame.backArmDx * 2).coerceIn(66, 85)
        }
        val guardFistY = when {
            isGuard -> 54 + bobY
            isVictory && victoryVariant == Hd2dVictoryPoseVariant.LEADER_SALUTE -> 38 + bobY
            isVictory && victoryVariant == Hd2dVictoryPoseVariant.DUAL_STRIKE -> 42 + bobY
            isDefeat -> 66 + bobY
            else -> (50 + bobY + frame.backArmDy * 2).coerceIn(38, 64)
        }
        layer.clear()
        drawRaisedGuardArmAndFistLayer(
            layer = layer,
            spec = spec,
            pal = pal,
            shoulderX = 64 + leanX,
            shoulderY = 53 + bobY,
            fistX = guardFistX,
            fistY = guardFistY,
        )
        canvas.blitWithOutline(layer, pal.outline, outlineThickness = 2)

        // --- LAYER 6: HUGE SCULPTED 3/4 CHIBI HELMET (~48% sprite height, matches option_b.png!) ---
        layer.clear()
        drawSculptedOptionBHelmet(
            layer = layer,
            cx = 52 + headShiftX,
            cy = 27 + bobY,
            rx = 21.5f,
            ry = 20.5f,
            spec = spec,
            pal = pal,
            glintShift = 0,
        )
        canvas.blitWithOutline(layer, pal.outline, outlineThickness = 2)

        return canvas
    }

    /**
     * Renders a crisp 64×64 zoomed **Option B Sculpted Helmet Portrait** using the exact same
     * helmet geometry so Roster cards, Squad slots, Command screen, Codex, and Battle decks
     * match the full-body Option B Ranger sprite 1-to-1.
     */
    fun renderHelmetPortraitCanvas(
        spec: Hd2dRangerVisualSpec,
        locked: Boolean = false,
        glintPhase: Float = 0.35f,
    ): OptionBPixelCanvas {
        val canvas = OptionBPixelCanvas(PORTRAIT_SIZE, PORTRAIT_SIZE)
        val pal = if (locked) {
            OptionBPackedPalette(
                highlight = 0xFF6B7482.toInt(),
                base = 0xFF424854.toInt(),
                midShadow = 0xFF282D36.toInt(),
                deepShadow = 0xFF161920.toInt(),
                outline = OPTION_B_INK_ARGB,
                trim = 0xFF848D9B.toInt(),
                trimHighlight = 0xFF9EA7B5.toInt(),
                visorDark = OPTION_B_VISOR_BLACK,
                visorGlint = 0xFF64748B.toInt(),
                mouthHi = 0xFF9EA7B5.toInt(),
                mouthMid = 0xFF6B7482.toInt(),
                mouthShadow = 0xFF3E4552.toInt(),
                weaponBlade = 0xFF848D9B.toInt(),
                weaponGlow = 0xFF64748B.toInt(),
            )
        } else {
            OptionBPackedPalette.from(spec.palette)
        }

        val glintShift = ((glintPhase - 0.35f) * 6f).roundToInt().coerceIn(-3, 3)
        val layer = OptionBPixelCanvas(PORTRAIT_SIZE, PORTRAIT_SIZE)
        drawSculptedOptionBHelmetFrontFacing(
            layer = layer,
            cx = 32,
            cy = 32,
            rx = 20.0f,
            ry = 19.0f,
            spec = spec,
            pal = pal,
            glintShift = glintShift,
        )
        canvas.blitWithOutline(layer, pal.outline, outlineThickness = 2)
        return canvas
    }

    // =========================================================================================
    // LAYER 1: CAPES & SCARVES
    // =========================================================================================
    private fun drawCapeLayer(
        layer: OptionBPixelCanvas,
        capeStyle: Hd2dCapeStyle,
        pal: OptionBPackedPalette,
        bobY: Int,
        leanX: Int,
        flutter: Int,
    ) {
        val sway = (flutter - 1) * 3
        when (capeStyle) {
            Hd2dCapeStyle.NINJA_SCARF -> {
                val xs = intArrayOf(40 + leanX, 24 + leanX + sway, 14 + leanX + sway, 22 + leanX, 39 + leanX)
                val ys = intArrayOf(48 + bobY, 47 + bobY + sway / 2, 56 + bobY + sway, 60 + bobY, 55 + bobY)
                layer.fillPolygon(xs, ys, OPTION_B_WHITE_MID)
                layer.drawLine(38 + leanX, 50 + bobY, 18 + leanX + sway, 55 + bobY + sway, OPTION_B_WHITE_SHADE, 2)
            }
            Hd2dCapeStyle.MYSTIC_CAPE, Hd2dCapeStyle.SOLARIS_CAPE -> {
                val mainCol = if (capeStyle == Hd2dCapeStyle.SOLARIS_CAPE) pal.trim else OPTION_B_GOLD_MID
                val hiCol = if (capeStyle == Hd2dCapeStyle.SOLARIS_CAPE) pal.highlight else OPTION_B_GOLD_HI
                val xs = intArrayOf(38 + leanX, 66 + leanX, 78 + leanX + sway, 68 + leanX + sway, 26 + leanX + sway)
                val ys = intArrayOf(49 + bobY, 49 + bobY, 84 + bobY, 88 + bobY, 85 + bobY)
                layer.fillPolygon(xs, ys, mainCol)
                layer.drawLine(44 + leanX, 53 + bobY, 34 + leanX + sway, 82 + bobY, hiCol, 2)
                layer.drawLine(60 + leanX, 53 + bobY, 70 + leanX + sway, 82 + bobY, hiCol, 2)
            }
            Hd2dCapeStyle.NONE -> {}
        }
    }

    private fun isMmprSuit(spec: Hd2dRangerVisualSpec): Boolean =
        spec.chestStyle == Hd2dChestStyle.MMPR_DIAMOND ||
            spec.chestStyle == Hd2dChestStyle.DRAGON_SHIELD ||
            spec.chestStyle == Hd2dChestStyle.WHITE_TIGER_SHIELD ||
            spec.chestStyle == Hd2dChestStyle.TURTLE_CARAPACE_SHIELD

    private fun isThunderRanger(spec: Hd2dRangerVisualSpec): Boolean =
        spec.rangerId == "ninja_crimson" || spec.rangerId == "ninja_navy"

    private fun hasSkirt(spec: Hd2dRangerVisualSpec): Boolean =
        spec.rangerId in setOf(
            "alien_white",
            "mmpr_pink",
            "dino_yellow",
            "turbo_yellow",
            "turbo_pink",
            "mystic_blue",
            "lost_galaxy_phoenix",
            "time_force_pink",
        )

    private fun hasSilverMouthplateWithLips(style: Hd2dHelmetStyle): Boolean =
        style in setOf(
            Hd2dHelmetStyle.TYRANNO_CROWN,
            Hd2dHelmetStyle.DRAGON_CREST,
            Hd2dHelmetStyle.TRICERA_HORNS,
            Hd2dHelmetStyle.PTERA_CREST,
            Hd2dHelmetStyle.MMPR_PTERA,
            Hd2dHelmetStyle.SPD_PATROL,
            Hd2dHelmetStyle.SPD_ENFORCER,
            Hd2dHelmetStyle.SPD_RECON,
            Hd2dHelmetStyle.TURBO_RED_LIGHTNING,
            Hd2dHelmetStyle.TURBO_BLUE_BLASTER,
            Hd2dHelmetStyle.TURBO_GREEN_THUNDER,
            Hd2dHelmetStyle.TURBO_YELLOW_STAR,
            Hd2dHelmetStyle.TURBO_PINK_CHASER,
        )

    // =========================================================================================
    // LAYER 2: WIDE PLANTED STANCE LEGS & CHUNKY WHITE CUFFED ARCADE BOOTS
    // =========================================================================================
    private fun drawLegsAndBootsLayer(
        layer: OptionBPixelCanvas,
        spec: Hd2dRangerVisualSpec,
        pal: OptionBPackedPalette,
        bobY: Int,
        leanX: Int,
        stride: Int,
        isDefeat: Boolean,
    ) {
        val hipY = 66 + bobY
        val leftHipX = 45 + leanX
        val rightHipX = 58 + leanX
        val leftKneeX = (36 + leanX - stride / 2).coerceIn(28, 42)
        val rightKneeX = (66 + leanX + stride / 2).coerceIn(60, 74)
        val kneeY = if (isDefeat) 79 else 76 + bobY / 2

        val thunder = isThunderRanger(spec)
        val thighHi = if (thunder) 0xFF232B3A.toInt() else pal.highlight
        val thighBase = if (thunder) 0xFF141923.toInt() else pal.base
        val thighMid = if (thunder) 0xFF0E121A.toInt() else pal.midShadow
        val thighDeep = if (thunder) 0xFF080B10.toInt() else pal.deepShadow

        // Muscular chibi thighs connecting pelvis to flared boot cuffs
        layer.fillShadedCapsule(leftHipX.toFloat(), hipY.toFloat(), leftKneeX.toFloat(), kneeY.toFloat(), 5.6f, thighBase, thighMid, thighDeep)
        layer.fillShadedCapsule(rightHipX.toFloat(), hipY.toFloat(), rightKneeX.toFloat(), kneeY.toFloat(), 5.6f, thighHi, thighBase, thighMid)
        // Pelvis bridge
        layer.fillEllipse(51.5f + leanX, hipY.toFloat(), 9.5f, 4.5f, thighBase)
        if (thunder) {
            // Rounded metallic gold knee pads on Thunder Ranger black trousers
            layer.fillEllipse(leftKneeX.toFloat(), (kneeY - 2).toFloat(), 3.8f, 3.0f, OPTION_B_GOLD_MID)
            layer.fillEllipse((leftKneeX + 1).toFloat(), (kneeY - 3).toFloat(), 2.0f, 1.4f, OPTION_B_GOLD_HI)
            layer.fillEllipse(rightKneeX.toFloat(), (kneeY - 2).toFloat(), 3.8f, 3.0f, OPTION_B_GOLD_MID)
            layer.fillEllipse((rightKneeX + 1).toFloat(), (kneeY - 3).toFloat(), 2.0f, 1.4f, OPTION_B_GOLD_HI)
        }

        // Canon female Ranger pleated skirts (strictly includes Delphine alien_white; strictly excludes Tori ninja_blue & male Alien Rangers)
        if (hasSkirt(spec)) {
            val skirtTopY = hipY - 2
            val skirtBotY = hipY + 7
            layer.fillPolygon(
                intArrayOf(41 + leanX, 62 + leanX, 66 + leanX, 37 + leanX),
                intArrayOf(skirtTopY, skirtTopY, skirtBotY, skirtBotY),
                pal.base,
            )
            layer.fillPolygon(
                intArrayOf(53 + leanX, 62 + leanX, 66 + leanX, 55 + leanX),
                intArrayOf(skirtTopY, skirtTopY, skirtBotY, skirtBotY),
                pal.highlight,
            )
            layer.fillPolygon(
                intArrayOf(41 + leanX, 46 + leanX, 44 + leanX, 37 + leanX),
                intArrayOf(skirtTopY, skirtTopY, skirtBotY, skirtBotY),
                pal.midShadow,
            )
            layer.drawLine(46 + leanX, skirtTopY + 1, 44 + leanX, skirtBotY - 1, pal.deepShadow, 1)
            layer.drawLine(52 + leanX, skirtTopY + 1, 52 + leanX, skirtBotY - 1, pal.deepShadow, 1)
            layer.drawLine(58 + leanX, skirtTopY + 1, 60 + leanX, skirtBotY - 1, pal.deepShadow, 1)
            val hemTrim = when {
                spec.rangerId == "mystic_blue" -> OPTION_B_GOLD_HI
                spec.rangerId == "alien_white" -> 0xFF1E2430.toInt()
                else -> OPTION_B_WHITE_HI
            }
            layer.drawLine(37 + leanX, skirtBotY, 66 + leanX, skirtBotY, hemTrim, 1)
        }

        val mmpr = isMmprSuit(spec)
        val zeoGold = spec.chestStyle == Hd2dChestStyle.ZEO_KING_SHIELD
        val cuffPatternCol = when {
            zeoGold -> OPTION_B_GOLD_MID
            spec.chestStyle == Hd2dChestStyle.WHITE_TIGER_SHIELD ||
                spec.chestStyle == Hd2dChestStyle.TURTLE_CARAPACE_SHIELD -> OPTION_B_GOLD_MID
            else -> pal.base
        }
        val cuffTrimHi = when {
            zeoGold -> OPTION_B_GOLD_HI
            spec.chestStyle == Hd2dChestStyle.WHITE_TIGER_SHIELD ||
                spec.chestStyle == Hd2dChestStyle.TURTLE_CARAPACE_SHIELD -> OPTION_B_GOLD_HI
            else -> pal.highlight
        }

        // Left oversized flared cuffed boot
        drawChunkyArcadeBoot(
            layer = layer,
            topCx = leftKneeX,
            topY = kneeY - 1,
            toeDir = -1,
            cuffPatternCol = cuffPatternCol,
            cuffTrimHi = cuffTrimHi,
            isMmpr = mmpr,
            isZeoGold = zeoGold,
            isThunder = thunder,
            pal = pal,
        )
        // Right oversized flared cuffed boot
        drawChunkyArcadeBoot(
            layer = layer,
            topCx = rightKneeX,
            topY = kneeY - 1,
            toeDir = 1,
            cuffPatternCol = cuffPatternCol,
            cuffTrimHi = cuffTrimHi,
            isMmpr = mmpr,
            isZeoGold = zeoGold,
            isThunder = thunder,
            pal = pal,
        )
    }

    private fun drawChunkyArcadeBoot(
        layer: OptionBPixelCanvas,
        topCx: Int,
        topY: Int,
        toeDir: Int,
        cuffPatternCol: Int,
        cuffTrimHi: Int,
        isMmpr: Boolean,
        isZeoGold: Boolean,
        isThunder: Boolean = false,
        pal: OptionBPackedPalette? = null,
    ) {
        val cuffW = 8
        val ankleY = topY + 10
        val footY = topY + 15
        val bootMainCol = if (isThunder && pal != null) pal.base else OPTION_B_WHITE_HI
        val bootShadeCol = if (isThunder && pal != null) pal.midShadow else OPTION_B_WHITE_SHADE
        val bootDeepCol = if (isThunder && pal != null) pal.deepShadow else OPTION_B_WHITE_DEEP
        val bootHiCol = if (isThunder && pal != null) pal.highlight else OPTION_B_WHITE_HI
        // 1. Flared boot cuff
        val cuffXs = intArrayOf(topCx - cuffW, topCx + cuffW, topCx + cuffW - 1, topCx - cuffW + 1)
        val cuffYs = intArrayOf(topY, topY, ankleY, ankleY)
        layer.fillPolygon(cuffXs, cuffYs, bootMainCol)
        // Subtle shadow on inner cuff edge
        layer.fillRect(topCx - cuffW + 1, topY + 1, 3, 9, bootShadeCol)
        // Crisp ink line across top rim of boot cuff
        layer.drawLine(topCx - cuffW, topY, topCx + cuffW, topY, OPTION_B_INK_ARGB, 1)

        val midCuffY = topY + 5
        when {
            isThunder -> {
                // Wide metallic gold top cuff band on Crimson/Navy Thunder boots
                layer.fillRect(topCx - cuffW + 1, topY + 1, cuffW * 2 - 2, 3, OPTION_B_GOLD_MID)
                layer.drawLine(topCx - cuffW + 1, topY + 1, topCx + cuffW - 1, topY + 1, OPTION_B_GOLD_HI, 1)
            }
            isMmpr -> {
                // Iconic MMPR repeating diamond band strictly on MMPR white boot cuffs
                layer.fillDiamond(topCx - 4, midCuffY, 3, 3, cuffPatternCol)
                layer.fillDiamond(topCx + 3, midCuffY, 3, 3, cuffPatternCol)
                layer.setPx(topCx - 4, midCuffY - 1, cuffTrimHi)
                layer.setPx(topCx + 3, midCuffY - 1, cuffTrimHi)
            }
            isZeoGold -> {
                // Zeo Gold canonical white boots with crisp gold cuff trim (no diamonds)
                layer.fillRect(topCx - cuffW + 1, topY + 1, cuffW * 2 - 2, 2, OPTION_B_GOLD_MID)
                layer.drawLine(topCx - cuffW + 1, topY + 1, topCx + cuffW - 1, topY + 1, OPTION_B_GOLD_HI, 1)
            }
            else -> {
                // Clean season boot cuff stripe with zero MMPR diamonds
                layer.fillRect(topCx - cuffW + 1, topY + 2, cuffW * 2 - 2, 2, cuffPatternCol)
                layer.drawLine(topCx - cuffW + 1, topY + 2, topCx + cuffW - 1, topY + 2, cuffTrimHi, 1)
            }
        }

        // 2. Chunky rounded arcade boot foot & toe dome
        val toeCx = topCx + toeDir * 5
        layer.fillEllipse(toeCx.toFloat(), footY.toFloat(), 11.0f, 5.4f, bootMainCol)
        // Lower shaded curve & sole shadow
        layer.fillEllipse(toeCx.toFloat(), (footY + 2).toFloat(), 10.2f, 3.2f, bootShadeCol)
        layer.fillRect(toeCx - 10, footY + 3, 20, 2, bootDeepCol)
        // Bright top-toe highlight
        layer.fillEllipse((toeCx + toeDir * 2).toFloat(), (footY - 2).toFloat(), 5.5f, 2.0f, bootHiCol)
        // Crisp ankle crease line
        layer.drawLine(topCx - 6, ankleY, topCx + 6, ankleY, OPTION_B_INK_ARGB, 1)
    }

    // =========================================================================================
    // LAYER 3: COMPACT ATHLETIC CHIBI TORSO, SEASON CHEST EMBLEM & MORPHER BELT
    // =========================================================================================
    private fun drawTorsoAndBeltLayer(
        layer: OptionBPixelCanvas,
        spec: Hd2dRangerVisualSpec,
        pal: OptionBPackedPalette,
        bobY: Int,
        leanX: Int,
    ) {
        val cx = 52 + leanX
        val topY = 46 + bobY
        val waistY = 65 + bobY

        // Rounded shoulders & athletic V-tapered chibi torso
        layer.fillShadedDome(cx - 12f, topY + 6f, 7.2f, 6.2f, pal.highlight, pal.base, pal.midShadow, pal.deepShadow)
        layer.fillShadedDome(cx + 12f, topY + 6f, 7.2f, 6.2f, pal.highlight, pal.base, pal.midShadow, pal.deepShadow)

        val torsoXs = intArrayOf(cx - 15, cx + 15, cx + 11, cx - 11)
        val torsoYs = intArrayOf(topY + 2, topY + 2, waistY + 2, waistY + 2)
        layer.fillPolygon(torsoXs, torsoYs, pal.base)
        // Left-side rib shadow + right-side arcade highlight
        layer.fillPolygon(
            intArrayOf(cx - 15, cx - 8, cx - 6, cx - 11),
            intArrayOf(topY + 2, topY + 2, waistY + 1, waistY + 2),
            pal.midShadow,
        )
        layer.fillPolygon(
            intArrayOf(cx + 9, cx + 15, cx + 11, cx + 7),
            intArrayOf(topY + 2, topY + 2, waistY + 1, waistY + 1),
            pal.highlight,
        )

        // Crisp High-Res Season Chest Emblem / Armored Shield!
        val chestY = topY + 9
        when (spec.chestStyle) {
            Hd2dChestStyle.MMPR_DIAMOND -> {
                // EXACT Option B MMPR White Chest Diamonds (center diamond + left/right half diamonds!)
                layer.fillDiamond(cx, chestY, 7, 6, OPTION_B_WHITE_HI)
                layer.fillDiamond(cx - 10, chestY, 4, 5, OPTION_B_WHITE_MID)
                layer.fillDiamond(cx + 10, chestY, 4, 5, OPTION_B_WHITE_HI)
                // Soft blue-grey cloth fold along lower chest edge
                layer.drawLine(cx - 5, chestY + 2, cx, chestY + 5, OPTION_B_WHITE_SHADE, 1)
                layer.drawLine(cx + 5, chestY + 2, cx, chestY + 5, OPTION_B_WHITE_SHADE, 1)
            }
            Hd2dChestStyle.DRAGON_SHIELD -> {
                // Iconic Golden Dragon Shield Harness over shoulders & chest!
                val shieldXs = intArrayOf(cx - 17, cx + 17, cx + 13, cx, cx - 13)
                val shieldYs = intArrayOf(topY + 1, topY + 1, chestY + 2, chestY + 8, chestY + 2)
                layer.fillPolygon(shieldXs, shieldYs, OPTION_B_GOLD_MID)
                layer.drawLine(cx - 15, topY + 2, cx + 15, topY + 2, OPTION_B_GOLD_HI, 2)
                layer.drawLine(cx - 12, chestY + 2, cx, chestY + 7, OPTION_B_GOLD_SHADE, 2)
                layer.drawLine(cx + 12, chestY + 2, cx, chestY + 7, OPTION_B_GOLD_SHADE, 2)
                layer.fillDiamond(cx, chestY, 4, 4, OPTION_B_GOLD_HI)
            }
            Hd2dChestStyle.WHITE_TIGER_SHIELD -> {
                val shieldXs = intArrayOf(cx - 16, cx + 16, cx + 12, cx, cx - 12)
                val shieldYs = intArrayOf(topY + 1, topY + 1, chestY + 2, chestY + 8, chestY + 2)
                layer.fillPolygon(shieldXs, shieldYs, 0xFF1A1E28.toInt())
                layer.drawLine(cx - 15, topY + 2, cx + 15, topY + 2, OPTION_B_GOLD_MID, 2)
                layer.drawLine(cx - 12, chestY + 2, cx, chestY + 8, OPTION_B_GOLD_MID, 2)
                layer.drawLine(cx + 12, chestY + 2, cx, chestY + 8, OPTION_B_GOLD_MID, 2)
                layer.fillDiamond(cx, chestY, 4, 4, OPTION_B_GOLD_HI)
            }
            Hd2dChestStyle.TURTLE_CARAPACE_SHIELD -> {
                // White Ranger armored vest redesigned in Tor's dark emerald-charcoal + gleaming gold trim & tortoise medallion
                val shieldXs = intArrayOf(cx - 17, cx + 17, cx + 13, cx, cx - 13)
                val shieldYs = intArrayOf(topY + 1, topY + 1, chestY + 2, chestY + 8, chestY + 2)
                layer.fillPolygon(shieldXs, shieldYs, 0xFF162722.toInt())
                // Broad gold pauldrons & armored vest trim
                layer.drawLine(cx - 16, topY + 2, cx + 16, topY + 2, OPTION_B_GOLD_HI, 2)
                layer.drawLine(cx - 14, topY + 4, cx - 10, chestY + 1, OPTION_B_GOLD_MID, 2)
                layer.drawLine(cx + 14, topY + 4, cx + 10, chestY + 1, OPTION_B_GOLD_MID, 2)
                layer.drawLine(cx - 12, chestY + 2, cx, chestY + 8, OPTION_B_GOLD_MID, 2)
                layer.drawLine(cx + 12, chestY + 2, cx, chestY + 8, OPTION_B_GOLD_MID, 2)
                // Central circular gold & emerald tortoise emblem medallion
                layer.fillEllipse(cx.toFloat(), chestY.toFloat(), 4.5f, 4.5f, OPTION_B_GOLD_MID)
                layer.fillEllipse(cx.toFloat(), chestY.toFloat(), 2.8f, 2.8f, 0xFF16794B.toInt())
                layer.fillDiamond(cx, chestY, 2, 2, OPTION_B_GOLD_HI)
            }
            Hd2dChestStyle.SAMURAI_SHIELD -> {
                val shieldXs = intArrayOf(cx - 16, cx + 16, cx + 12, cx, cx - 12)
                val shieldYs = intArrayOf(topY + 1, topY + 1, chestY + 2, chestY + 8, chestY + 2)
                layer.fillPolygon(shieldXs, shieldYs, OPTION_B_GOLD_MID)
                layer.fillPolygon(
                    intArrayOf(cx - 11, cx + 11, cx + 8, cx, cx - 8),
                    intArrayOf(topY + 3, topY + 3, chestY + 1, chestY + 5, chestY + 1),
                    0xFF14532D.toInt(),
                )
                layer.fillDiamond(cx, chestY, 3, 3, 0xFF69F0AE.toInt())
            }
            Hd2dChestStyle.ZEO_KING_SHIELD, Hd2dChestStyle.SOLARIS_PLATE -> {
                val shieldXs = intArrayOf(cx - 15, cx + 15, cx + 11, cx, cx - 11)
                val shieldYs = intArrayOf(topY + 1, topY + 1, chestY + 2, chestY + 8, chestY + 2)
                layer.fillPolygon(shieldXs, shieldYs, OPTION_B_GOLD_MID)
                layer.fillDiamond(cx, chestY, 5, 4, OPTION_B_GOLD_HI)
                layer.fillDiamond(cx, chestY, 2, 2, OPTION_B_WHITE_HI)
            }
            Hd2dChestStyle.DINO_CHEVRON -> {
                layer.fillPolygon(
                    intArrayOf(cx - 12, cx + 12, cx, cx - 8),
                    intArrayOf(topY + 4, topY + 4, chestY + 6, topY + 4),
                    OPTION_B_WHITE_HI,
                )
                layer.fillDiamond(cx, chestY, 5, 4, pal.trim)
            }
            Hd2dChestStyle.SPD_BADGE -> {
                layer.fillRect(cx - 11, topY + 3, 9, 11, OPTION_B_INK_ARGB)
                layer.fillRect(cx + 2, topY + 4, 8, 9, OPTION_B_WHITE_HI)
                layer.fillRect(cx + 4, topY + 6, 4, 5, CyberCyan.toArgb())
            }
            Hd2dChestStyle.SHADOW_CHEST -> {
                layer.fillRect(cx - 11, topY + 3, 22, 10, 0xFF0A1424.toInt())
                layer.drawLine(cx - 11, topY + 4, cx + 11, topY + 4, CyberCyan.toArgb(), 2)
                layer.fillDiamond(cx, chestY, 4, 4, OPTION_B_GOLD_MID)
            }
            Hd2dChestStyle.NINJA_SASH -> {
                if (isThunderRanger(spec)) {
                    // Molded metallic gold square shoulder pauldrons & centered circular Beetle chest emblem (no diagonal sash)
                    layer.fillRoundRect(cx - 17, topY + 1, 7, 7, 1, OPTION_B_GOLD_MID)
                    layer.drawLine(cx - 16, topY + 2, cx - 11, topY + 2, OPTION_B_GOLD_HI, 1)
                    layer.fillRoundRect(cx + 10, topY + 1, 7, 7, 1, OPTION_B_GOLD_MID)
                    layer.drawLine(cx + 11, topY + 2, cx + 16, topY + 2, OPTION_B_GOLD_HI, 1)
                    layer.fillEllipse(cx.toFloat(), chestY.toFloat(), 5.0f, 5.0f, OPTION_B_GOLD_MID)
                    layer.fillEllipse(cx.toFloat(), chestY.toFloat(), 3.6f, 3.6f, OPTION_B_WHITE_HI)
                    layer.fillDiamond(cx, chestY, 2, 3, pal.base)
                } else if (spec.suitFormId == "suit_ninja_green_super_samurai") {
                    // Super Samurai Mode: sleeveless emerald tunic with gold armhole piping & large metallic gold winged Samurai Wind Crest across chest
                    layer.drawLine(cx - 13, topY + 2, cx - 11, topY + 10, OPTION_B_GOLD_MID, 2)
                    layer.drawLine(cx + 13, topY + 2, cx + 11, topY + 10, OPTION_B_GOLD_MID, 2)
                    layer.fillPolygon(
                        intArrayOf(cx - 9, cx - 3, cx, cx + 3, cx + 9, cx + 6, cx, cx - 6),
                        intArrayOf(chestY - 4, chestY - 1, chestY - 6, chestY - 1, chestY - 4, chestY + 2, chestY + 7, chestY + 2),
                        OPTION_B_GOLD_MID,
                    )
                    layer.fillDiamond(cx, chestY, 3, 5, OPTION_B_GOLD_HI)
                } else {
                    layer.drawLine(cx - 11, topY + 3, cx + 10, waistY - 2, OPTION_B_GOLD_MID, 4)
                    layer.fillEllipse(cx.toFloat(), chestY.toFloat(), 4.0f, 4.0f, OPTION_B_WHITE_HI)
                    layer.fillEllipse(cx.toFloat(), chestY.toFloat(), 2.2f, 2.2f, OPTION_B_GOLD_HI)
                }
            }
            Hd2dChestStyle.MYSTIC_RUNE -> {
                layer.drawLine(cx - 9, topY + 5, cx + 9, topY + 5, OPTION_B_GOLD_MID, 2)
                layer.drawLine(cx, topY + 4, cx, waistY - 3, OPTION_B_GOLD_MID, 2)
                layer.fillDiamond(cx, chestY, 4, 4, OPTION_B_GOLD_HI)
            }
            Hd2dChestStyle.IN_SPACE_STRIPES -> {
                // Canon In Space V-collar (solid bright yellow) + crisp #05070C-outlined white band + Black, Yellow, Red, Pink, Blue squares
                layer.fillPolygon(
                    intArrayOf(cx - 8, cx + 8, cx),
                    intArrayOf(topY + 1, topY + 1, topY + 7),
                    OPTION_B_INK_ARGB,
                )
                layer.fillPolygon(
                    intArrayOf(cx - 7, cx + 7, cx),
                    intArrayOf(topY + 1, topY + 1, topY + 6),
                    0xFFFFD54F.toInt(),
                )
                val cols = intArrayOf(
                    0xFF141822.toInt(),
                    0xFFFFD54F.toInt(),
                    RangerCrimson.toArgb(),
                    0xFFF06292.toInt(),
                    0xFF2196F3.toInt(),
                )
                layer.fillRect(cx - 12, topY + 5, 24, 9, OPTION_B_INK_ARGB)
                layer.fillRect(cx - 11, topY + 6, 22, 7, OPTION_B_WHITE_HI)
                cols.forEachIndexed { idx, col ->
                    layer.fillRect(cx - 10 + idx * 4, topY + 7, 3, 5, col)
                }
            }
            Hd2dChestStyle.SILVER_SPACE_ARMOR -> {
                // Canon Silver Space gold V-collar, shoulder cuffs, and white chest bar with 5 dark emerald-green squares
                layer.fillPolygon(
                    intArrayOf(cx - 8, cx + 8, cx),
                    intArrayOf(topY + 1, topY + 1, topY + 7),
                    OPTION_B_INK_ARGB,
                )
                layer.fillPolygon(
                    intArrayOf(cx - 7, cx + 7, cx),
                    intArrayOf(topY + 1, topY + 1, topY + 6),
                    OPTION_B_GOLD_HI,
                )
                layer.fillRect(cx - 13, topY + 2, 4, 5, OPTION_B_GOLD_MID)
                layer.fillRect(cx + 9, topY + 2, 4, 5, OPTION_B_GOLD_MID)
                layer.fillRect(cx - 12, topY + 5, 24, 9, OPTION_B_INK_ARGB)
                layer.fillRect(cx - 11, topY + 6, 22, 7, OPTION_B_WHITE_HI)
                for (idx in 0 until 5) {
                    layer.fillRect(cx - 10 + idx * 4, topY + 7, 3, 5, 0xFF047857.toInt())
                }
            }
            Hd2dChestStyle.NINJOR_ARMOR -> {
                layer.fillRect(cx - 13, topY + 3, 26, 11, OPTION_B_GOLD_MID)
                layer.fillRect(cx - 8, topY + 5, 16, 7, pal.trim)
                layer.fillDiamond(cx, chestY, 4, 3, CyberCyan.toArgb())
            }
            Hd2dChestStyle.AQUITIAN_SHINOBI -> {
                val wrap = if (spec.rangerId == "alien_white") 0xFF1E2430.toInt() else OPTION_B_WHITE_HI
                layer.drawLine(cx - 11, topY + 3, cx + 9, waistY - 2, wrap, 4)
                layer.drawLine(cx + 11, topY + 3, cx - 9, waistY - 2, wrap, 4)
                layer.fillDiamond(cx, chestY, 3, 3, OPTION_B_GOLD_MID)
            }
            Hd2dChestStyle.JUNGLE_WOLF_GI -> {
                layer.fillPolygon(
                    intArrayOf(cx - 12, cx + 12, cx + 9, cx - 9),
                    intArrayOf(topY + 3, topY + 3, waistY - 2, waistY - 2),
                    OPTION_B_WHITE_HI,
                )
                layer.fillDiamond(cx, chestY, 5, 4, 0xFF7C3AED.toInt())
            }
            Hd2dChestStyle.TURBO_CHEVRON -> {
                // Reference-canon Power Rangers Turbo chest: suit-colored torso, gold collar yoke with black trim,
                // silver/cyan micro-badge, and bold black-framed gold chest trapezoid
                layer.fillRect(cx - 5, topY + 1, 11, 3, OPTION_B_INK_ARGB)
                layer.fillRect(cx - 4, topY + 1, 9, 2, OPTION_B_GOLD_HI)
                layer.fillRect(cx - 3, topY + 4, 7, 1, OPTION_B_SILVER_HI)
                layer.fillRoundRect(cx - 6, chestY - 2, 13, 6, 1, OPTION_B_INK_ARGB)
                layer.fillRect(cx - 4, chestY - 1, 9, 4, OPTION_B_GOLD_HI)
                layer.fillRect(cx - 4, chestY + 1, 9, 2, OPTION_B_GOLD_MID)
            }
            Hd2dChestStyle.CENTURION_ARMOR -> {
                // Reference-canon Blue Centurion chest: cobalt/gunmetal police armor breastplate, gold-edged black
                // diagonal Sam Browne duty strap, and gold/silver Police Star badge
                layer.fillRoundRect(cx - 10, topY + 3, 20, 12, 2, 0xFF141822.toInt())
                layer.fillRect(cx - 9, topY + 4, 9, 10, pal.base)
                layer.drawLine(cx - 9, topY + 3, cx + 9, waistY - 4, 0xFF141822.toInt(), 3)
                layer.drawLine(cx - 9, topY + 3, cx + 9, waistY - 4, OPTION_B_GOLD_MID, 1)
                layer.fillDiamond(cx + 4, chestY - 1, 2, 2, OPTION_B_GOLD_HI)
            }
            Hd2dChestStyle.TIME_FORCE_ARROW -> {
                // Time Force white upper-chest chrono chevron/arrow badge outlined in dark ink with suit core
                val arrowXs = intArrayOf(cx - 12, cx + 12, cx + 8, cx, cx - 8)
                val arrowYs = intArrayOf(topY + 3, topY + 3, chestY + 2, chestY + 7, chestY + 2)
                layer.fillPolygon(arrowXs, arrowYs, OPTION_B_INK_ARGB)
                val innerArrowXs = intArrayOf(cx - 10, cx + 10, cx + 7, cx, cx - 7)
                val innerArrowYs = intArrayOf(topY + 4, topY + 4, chestY + 1, chestY + 6, chestY + 1)
                layer.fillPolygon(innerArrowXs, innerArrowYs, OPTION_B_WHITE_HI)
                layer.fillDiamond(cx, chestY - 1, 3, 2, pal.base)
            }
        }

        // Alternate Suit Form Overlays (SWAT vest, shoulder spikes)
        if (spec.hasSwatTacticalVest) {
            layer.fillRect(cx - 12, topY + 3, 24, 12, 0xFF263238.toInt())
            layer.fillRect(cx - 10, topY + 5, 20, 8, 0xFF37474F.toInt())
            layer.fillRect(cx - 3, topY + 7, 6, 4, OPTION_B_GOLD_MID)
        }
        if (spec.hasShoulderSpikes) {
            // Serrated Super Dino spikes protruding from shoulders
            layer.fillDiamond(cx - 17, topY + 2, 5, 5, OPTION_B_WHITE_HI)
            layer.fillDiamond(cx - 14, topY - 1, 4, 4, OPTION_B_GOLD_HI)
            layer.fillDiamond(cx + 17, topY + 2, 5, 5, OPTION_B_WHITE_HI)
            layer.fillDiamond(cx + 14, topY - 1, 4, 4, OPTION_B_GOLD_HI)
        }

        // --- Suit-Specific Belt System (MMPR Morpher Belt restricted strictly to MMPR suits) ---
        val beltY = waistY - 4
        when {
            isMmprSuit(spec) -> {
                // Crisp White MMPR Morpher Belt + Silver Frame + Gleaming Gold Power Coin Buckle
                layer.fillRect(cx - 12, beltY, 24, 6, OPTION_B_WHITE_HI)
                layer.fillRect(cx - 12, beltY + 4, 24, 2, OPTION_B_WHITE_SHADE)
                layer.drawLine(cx - 12, beltY, cx + 12, beltY, OPTION_B_INK_ARGB, 1)
                layer.drawLine(cx - 12, beltY + 6, cx + 12, beltY + 6, OPTION_B_INK_ARGB, 1)
                layer.fillRoundRect(cx - 6, beltY - 1, 13, 8, 2, OPTION_B_INK_ARGB)
                layer.fillRoundRect(cx - 5, beltY, 11, 6, 1, OPTION_B_SILVER_HI)
                layer.fillRect(cx - 4, beltY + 4, 9, 2, OPTION_B_SILVER_SHADE)
                layer.fillEllipse(cx + 0.5f, beltY + 3f, 3.0f, 2.8f, OPTION_B_GOLD_MID)
                layer.fillEllipse(cx.toFloat(), beltY + 2.4f, 1.6f, 1.5f, OPTION_B_GOLD_HI)
            }
            spec.chestStyle == Hd2dChestStyle.JUNGLE_WOLF_GI -> {
                // RJ's Jungle Fury Wolf Ranger suit has a clean beltless martial arts gi waist
                layer.drawLine(cx - 10, waistY, cx + 10, waistY, OPTION_B_WHITE_SHADE, 1)
            }
            isThunderRanger(spec) -> {
                // Solid metallic gold Thunder Ranger waist belt with crimson center bar
                layer.fillRect(cx - 12, beltY, 24, 5, OPTION_B_GOLD_MID)
                layer.drawLine(cx - 12, beltY, cx + 12, beltY, OPTION_B_GOLD_HI, 1)
                layer.drawLine(cx - 12, beltY + 2, cx + 12, beltY + 2, RangerCrimson.toArgb(), 1)
                layer.fillRoundRect(cx - 4, beltY, 8, 5, 1, OPTION_B_GOLD_HI)
                layer.fillRect(cx - 2, beltY + 1, 4, 3, RangerCrimson.toArgb())
            }
            spec.chestStyle == Hd2dChestStyle.AQUITIAN_SHINOBI ||
                spec.chestStyle == Hd2dChestStyle.NINJA_SASH ||
                spec.chestStyle == Hd2dChestStyle.SAMURAI_SHIELD -> {
                val sashCol = when {
                    spec.rangerId == "alien_white" -> 0xFF1E2430.toInt()
                    spec.chestStyle == Hd2dChestStyle.SAMURAI_SHIELD -> OPTION_B_GOLD_MID
                    else -> OPTION_B_WHITE_HI
                }
                layer.fillRect(cx - 12, beltY + 1, 24, 4, sashCol)
                layer.drawLine(cx - 12, beltY + 1, cx + 12, beltY + 1, OPTION_B_INK_ARGB, 1)
                layer.fillDiamond(cx, beltY + 3, 3, 2, OPTION_B_GOLD_HI)
            }
            spec.chestStyle == Hd2dChestStyle.ZEO_KING_SHIELD -> {
                // Zeo Gold black waist belt + rectangular gold emblem buckle
                layer.fillRect(cx - 12, beltY, 24, 5, 0xFF141822.toInt())
                layer.drawLine(cx - 12, beltY, cx + 12, beltY, OPTION_B_GOLD_MID, 1)
                layer.fillRoundRect(cx - 5, beltY, 10, 5, 1, OPTION_B_GOLD_MID)
                layer.fillRect(cx - 3, beltY + 1, 6, 3, OPTION_B_GOLD_HI)
            }
            spec.chestStyle == Hd2dChestStyle.TURBO_CHEVRON -> {
                // White Turbo belt with gleaming gold rectangular Turbo buckle & red core accent
                layer.fillRect(cx - 12, beltY + 1, 24, 5, OPTION_B_WHITE_HI)
                layer.drawLine(cx - 12, beltY + 1, cx + 12, beltY + 1, OPTION_B_INK_ARGB, 1)
                layer.drawLine(cx - 12, beltY + 6, cx + 12, beltY + 6, OPTION_B_INK_ARGB, 1)
                layer.fillRoundRect(cx - 5, beltY, 10, 6, 1, OPTION_B_GOLD_HI)
                layer.fillRect(cx - 2, beltY + 2, 4, 2, RangerCrimson.toArgb())
            }
            spec.chestStyle == Hd2dChestStyle.CENTURION_ARMOR -> {
                // Metallic silver/black robotic Centurion utility belt with cyan police core
                layer.fillRect(cx - 12, beltY + 1, 24, 5, OPTION_B_SILVER_MID)
                layer.drawLine(cx - 12, beltY + 1, cx + 12, beltY + 1, OPTION_B_INK_ARGB, 1)
                layer.fillRoundRect(cx - 5, beltY, 10, 6, 1, 0xFF141822.toInt())
                layer.fillRect(cx - 3, beltY + 2, 6, 2, CyberCyan.toArgb())
            }
            else -> {
                // Non-MMPR season belt (sleek white/trim utility belt + rectangular clasp, no MMPR Power Coin)
                val beltCol = if (spec.chestStyle == Hd2dChestStyle.SHADOW_CHEST || spec.chestStyle == Hd2dChestStyle.SOLARIS_PLATE) {
                    0xFF141822.toInt()
                } else {
                    OPTION_B_WHITE_HI
                }
                val claspCol = if (spec.chestStyle == Hd2dChestStyle.SPD_BADGE || spec.chestStyle == Hd2dChestStyle.SHADOW_CHEST) {
                    OPTION_B_SILVER_HI
                } else {
                    OPTION_B_GOLD_MID
                }
                layer.fillRect(cx - 12, beltY + 1, 24, 5, beltCol)
                layer.drawLine(cx - 12, beltY + 1, cx + 12, beltY + 1, OPTION_B_INK_ARGB, 1)
                layer.drawLine(cx - 12, beltY + 6, cx + 12, beltY + 6, OPTION_B_INK_ARGB, 1)
                layer.fillRoundRect(cx - 4, beltY, 8, 6, 1, claspCol)
                layer.fillRect(cx - 2, beltY + 2, 4, 2, pal.base)
            }
        }
    }

    // =========================================================================================
    // LAYER 4 & 5: OVERSIZED POCKET-FIGHTER CUFFED WHITE FISTS
    // =========================================================================================
    private fun drawWeaponArmLayer(
        layer: OptionBPixelCanvas,
        spec: Hd2dRangerVisualSpec,
        pal: OptionBPackedPalette,
        shoulderX: Int,
        shoulderY: Int,
        handX: Int,
        handY: Int,
    ) {
        val elbowX = (shoulderX + handX) / 2 + 2
        val elbowY = (shoulderY + handY) / 2 + 3
        val thunder = isThunderRanger(spec)
        val upperHi = if (thunder) OPTION_B_SILVER_HI else pal.highlight
        val upperMid = if (thunder) OPTION_B_SILVER_MID else pal.base
        val upperShade = if (thunder) OPTION_B_SILVER_SHADE else pal.deepShadow
        layer.fillShadedCapsule(shoulderX.toFloat(), shoulderY.toFloat(), elbowX.toFloat(), elbowY.toFloat(), 4.5f, upperHi, upperMid, upperShade)
        // Forearm gauntlet (crimson/navy with gold trim for Thunder Rangers, white cuff for standard suits)
        val foreHi = if (thunder) pal.highlight else OPTION_B_WHITE_HI
        val foreMid = if (thunder) pal.base else OPTION_B_WHITE_MID
        val foreShade = if (thunder) pal.midShadow else OPTION_B_WHITE_SHADE
        layer.fillShadedCapsule(elbowX.toFloat(), elbowY.toFloat(), handX.toFloat(), handY.toFloat(), 4.8f, foreHi, foreMid, foreShade)
        val zeoGold = spec.chestStyle == Hd2dChestStyle.ZEO_KING_SHIELD
        val cuffCol = when {
            thunder || zeoGold -> OPTION_B_GOLD_MID
            spec.hasDragonArmorCuffs || spec.hasWhiteTigerTrim -> OPTION_B_GOLD_MID
            else -> pal.base
        }
        val midX = (elbowX + handX) / 2
        val midY = (elbowY + handY) / 2
        if (isMmprSuit(spec)) {
            layer.fillDiamond(midX, midY, 3, 3, cuffCol)
        } else {
            layer.drawLine(midX - 2, midY - 2, midX + 2, midY + 2, cuffCol, 2)
        }
    }

    private fun drawGrippingFistLayer(
        layer: OptionBPixelCanvas,
        handX: Int,
        handY: Int,
        spec: Hd2dRangerVisualSpec,
        pal: OptionBPackedPalette,
    ) {
        val thunder = isThunderRanger(spec)
        val gloveHi = if (thunder) pal.highlight else OPTION_B_WHITE_HI
        val gloveShade = if (thunder) pal.midShadow else OPTION_B_WHITE_SHADE
        // Chunky rounded arcade glove gripping the weapon hilt (4 stacked knuckles + thumb!)
        layer.fillEllipse(handX.toFloat(), handY.toFloat(), 6.8f, 6.4f, gloveHi)
        layer.fillEllipse(handX - 1f, handY + 2f, 6.0f, 4.4f, gloveShade)
        // Individual curled gloved fingers wrapping across hilt
        for (i in 0..2) {
            val fy = handY - 3 + i * 3
            layer.fillEllipse(handX - 1.5f, fy.toFloat(), 3.6f, 1.7f, gloveHi)
            layer.drawLine(handX - 4, fy + 1, handX + 2, fy + 1, OPTION_B_INK_ARGB, 1)
        }
        // Cuff accent rim at wrist
        val cuffCol = when {
            thunder || spec.chestStyle == Hd2dChestStyle.ZEO_KING_SHIELD -> OPTION_B_GOLD_MID
            spec.hasDragonArmorCuffs -> OPTION_B_GOLD_MID
            else -> pal.base
        }
        layer.fillRect(handX + 4, handY - 4, 3, 8, cuffCol)
    }

    private fun drawRaisedGuardArmAndFistLayer(
        layer: OptionBPixelCanvas,
        spec: Hd2dRangerVisualSpec,
        pal: OptionBPackedPalette,
        shoulderX: Int,
        shoulderY: Int,
        fistX: Int,
        fistY: Int,
    ) {
        val elbowX = (shoulderX + fistX) / 2 + 1
        val elbowY = maxOf(shoulderY, fistY) + 7
        val thunder = isThunderRanger(spec)
        // Bicep (silver-grey chainmail sleeve for Thunder Rangers)
        val upperHi = if (thunder) OPTION_B_SILVER_HI else pal.highlight
        val upperMid = if (thunder) OPTION_B_SILVER_MID else pal.base
        val upperShade = if (thunder) OPTION_B_SILVER_SHADE else pal.midShadow
        layer.fillShadedCapsule(shoulderX.toFloat(), shoulderY.toFloat(), elbowX.toFloat(), elbowY.toFloat(), 4.6f, upperHi, upperMid, upperShade)
        // Forearm gauntlet
        val foreHi = if (thunder) pal.highlight else OPTION_B_WHITE_HI
        val foreMid = if (thunder) pal.base else OPTION_B_WHITE_MID
        val foreShade = if (thunder) pal.midShadow else OPTION_B_WHITE_SHADE
        layer.fillShadedCapsule(elbowX.toFloat(), elbowY.toFloat(), fistX.toFloat(), fistY.toFloat(), 5.4f, foreHi, foreMid, foreShade)
        val zeoGold = spec.chestStyle == Hd2dChestStyle.ZEO_KING_SHIELD
        val cuffCol = when {
            thunder || zeoGold -> OPTION_B_GOLD_MID
            spec.hasDragonArmorCuffs || spec.hasWhiteTigerTrim -> OPTION_B_GOLD_MID
            else -> pal.base
        }
        val midX = (elbowX + fistX) / 2
        val midY = (elbowY + fistY) / 2 + 1
        if (isMmprSuit(spec)) {
            layer.fillDiamond(midX - 2, midY, 3, 3, cuffCol)
            layer.fillDiamond(midX + 3, midY, 3, 3, cuffCol)
        } else {
            layer.drawLine(midX - 3, midY - 2, midX + 3, midY + 2, cuffCol, 2)
        }

        // OVERSIZED POCKET-FIGHTER RAISED FIST (x=70..87, y=41..58 in idle!)
        val fistHi = if (thunder) pal.highlight else OPTION_B_WHITE_HI
        val fistMid = if (thunder) pal.base else OPTION_B_WHITE_MID
        val fistShade = if (thunder) pal.midShadow else OPTION_B_WHITE_SHADE
        layer.fillEllipse(fistX.toFloat(), fistY.toFloat(), 8.2f, 7.6f, fistHi)
        // Lower palm shadow
        layer.fillEllipse(fistX + 1.2f, fistY + 2.4f, 7.2f, 4.8f, fistShade)
        // Bright top-left knuckle ridge
        layer.fillEllipse(fistX - 2.0f, fistY - 3.2f, 4.8f, 2.4f, fistHi)
        // Crisp 1px ink lines defining curled arcade knuckles & tucked thumb!
        layer.drawLine(fistX - 4, fistY - 4, fistX - 4, fistY + 1, OPTION_B_INK_ARGB, 1)
        layer.drawLine(fistX - 1, fistY - 5, fistX - 1, fistY + 1, OPTION_B_INK_ARGB, 1)
        layer.drawLine(fistX + 2, fistY - 4, fistX + 2, fistY + 1, OPTION_B_INK_ARGB, 1)
        // Curled thumb across palm
        layer.fillEllipse(fistX - 3.5f, fistY + 1.8f, 3.6f, 2.5f, fistMid)
        layer.drawLine(fistX - 6, fistY + 1, fistX + 1, fistY + 2, OPTION_B_INK_ARGB, 1)
    }

    // =========================================================================================
    // LAYER 6: HUGE SCULPTED OPTION B HELMET (USED BY BOTH 96×96 SPRITE AND 64×64 PORTRAITS!)
    // =========================================================================================
    private fun drawSculptedOptionBHelmet(
        layer: OptionBPixelCanvas,
        cx: Int,
        cy: Int,
        rx: Float,
        ry: Float,
        spec: Hd2dRangerVisualSpec,
        pal: OptionBPackedPalette,
        glintShift: Int,
    ) {
        val sx = rx / 21.5f
        val sy = ry / 20.5f
        fun ox(dx: Float): Int = (cx + dx * sx).roundToInt()
        fun oy(dy: Float): Int = (cy + dy * sy).roundToInt()

        // 1. Optional Upper Horns / Ears / Crown Silhouettes (drawn behind/merged into dome!)
        when (spec.helmetStyle) {
            Hd2dHelmetStyle.SPD_SHADOW, Hd2dHelmetStyle.JUNGLE_WOLF -> {
                // Tall sculpted wolf ears!
                layer.fillPolygon(
                    intArrayOf(ox(-15f), ox(-12f), ox(-5f)),
                    intArrayOf(oy(-12f), oy(-26f), oy(-17f)),
                    pal.base,
                )
                layer.fillPolygon(
                    intArrayOf(ox(5f), ox(12f), ox(15f)),
                    intArrayOf(oy(-17f), oy(-26f), oy(-12f)),
                    pal.highlight,
                )
            }
            Hd2dHelmetStyle.NINJA_SAMURAI -> {
                // Ninja Storm Green Samurai Ranger has NO kabuto crescent horns in base or super mode;
                // features the iconic 4-point shuriken star visor in base, rotating 180° into the 5-point crown in Super Samurai Mode.
            }
            Hd2dHelmetStyle.NINJA_THUNDER_CRIMSON_BEETLE -> {
                // Sculpted gold Y-forked Rhinoceros Beetle horn rising from Crimson Thunder helmet!
                layer.fillPolygon(
                    intArrayOf(ox(-1f), ox(6f), ox(10f), ox(3f)),
                    intArrayOf(oy(-15f), oy(-24f), oy(-22f), oy(-14f)),
                    OPTION_B_GOLD_MID,
                )
                // Y-forked upper prongs
                layer.fillPolygon(
                    intArrayOf(ox(3f), ox(5f), ox(8f)),
                    intArrayOf(oy(-23f), oy(-28f), oy(-23f)),
                    OPTION_B_GOLD_HI,
                )
                layer.fillPolygon(
                    intArrayOf(ox(7f), ox(13f), ox(11f)),
                    intArrayOf(oy(-22f), oy(-27f), oy(-20f)),
                    OPTION_B_GOLD_HI,
                )
            }
            Hd2dHelmetStyle.NINJA_BEETLE -> {
                // Sculpted twin curved gold Stag Beetle pincer horns flanking Navy Thunder helmet!
                layer.fillPolygon(
                    intArrayOf(ox(-11f), ox(-15f), ox(-7f), ox(-4f)),
                    intArrayOf(oy(-15f), oy(-26f), oy(-24f), oy(-16f)),
                    OPTION_B_GOLD_MID,
                )
                layer.fillPolygon(
                    intArrayOf(ox(7f), ox(16f), ox(19f), ox(11f)),
                    intArrayOf(oy(-16f), oy(-26f), oy(-23f), oy(-15f)),
                    OPTION_B_GOLD_HI,
                )
            }
            Hd2dHelmetStyle.TRICERA_HORNS, Hd2dHelmetStyle.MYSTIC_MINOTAUR -> {
                val hornCol = if (spec.helmetStyle == Hd2dHelmetStyle.TRICERA_HORNS) OPTION_B_WHITE_HI else OPTION_B_GOLD_HI
                layer.fillPolygon(intArrayOf(ox(-13f), ox(-17f), ox(-7f)), intArrayOf(oy(-14f), oy(-24f), oy(-18f)), hornCol)
                layer.fillPolygon(intArrayOf(ox(7f), ox(17f), ox(13f)), intArrayOf(oy(-18f), oy(-24f), oy(-14f)), hornCol)
            }
            Hd2dHelmetStyle.SOLARIS_SUN -> {
                layer.fillPolygon(
                    intArrayOf(ox(-12f), ox(-8f), ox(0f), ox(8f), ox(12f)),
                    intArrayOf(oy(-16f), oy(-23f), oy(-25f), oy(-23f), oy(-16f)),
                    OPTION_B_GOLD_HI,
                )
            }
            else -> {}
        }

        // 2. Sculpted 4-Tone Cel-Shaded Rounded Dome (exact Option B cranium + jaw contour!)
        layer.fillShadedDome(
            cx = cx.toFloat(),
            cy = cy - 1.0f * sy,
            rx = rx,
            ry = ry * 0.96f,
            highlightArgb = pal.highlight,
            baseArgb = pal.base,
            midShadowArgb = pal.midShadow,
            deepShadowArgb = pal.deepShadow,
        )
        // Tapered lower chin curve for authentic 3/4 chibi helmet silhouette
        layer.fillShadedDome(
            cx = cx + 2.0f * sx,
            cy = cy + 6.5f * sy,
            rx = rx * 0.78f,
            ry = ry * 0.68f,
            highlightArgb = pal.highlight,
            baseArgb = pal.base,
            midShadowArgb = pal.midShadow,
            deepShadowArgb = pal.deepShadow,
        )

        // Glossy upper-right arcade helmet dome specular crescent
        layer.fillEllipse(cx + 6.5f * sx, cy - 14.0f * sy, 7.5f * sx, 2.3f * sy, pal.highlight)
        layer.drawLine(ox(2f), oy(-15.5f), ox(12f), oy(-13.5f), OPTION_B_WHITE_HI, 1)

        // 3. Sculpted Season Forehead / Brow / Animal Details!
        val hasDinoTeeth = spec.helmetStyle == Hd2dHelmetStyle.TYRANNO_CROWN ||
            spec.helmetStyle == Hd2dHelmetStyle.DRAGON_CREST ||
            spec.helmetStyle == Hd2dHelmetStyle.DINO_TYRANNO ||
            spec.helmetStyle == Hd2dHelmetStyle.DINO_BRACHIO ||
            spec.helmetStyle == Hd2dHelmetStyle.DINO_DRAGO ||
            spec.helmetStyle == Hd2dHelmetStyle.TRICERA_HORNS

        when (spec.helmetStyle) {
            Hd2dHelmetStyle.TYRANNO_CROWN -> {
                // EXACT Option B MMPR Red Tyranno Brow Ridges, Dark Almond Eyes w/ Cyan Glint, & Nostril Dots!
                // Left sculpted brow ridge & dark eye socket
                layer.fillCapsule(ox(-13f).toFloat(), oy(-10.5f).toFloat(), ox(-3.5f).toFloat(), oy(-8.0f).toFloat(), 2.2f * sx, pal.highlight)
                layer.fillEllipse(ox(-8.0f).toFloat(), oy(-8.5f).toFloat(), 4.2f * sx, 2.4f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(-6.5f).toFloat(), oy(-8.8f).toFloat(), 1.5f * sx, 1.3f * sy, OPTION_B_CYAN_MID)
                // Right sculpted brow ridge (3/4 perspective edge)
                layer.fillCapsule(ox(12.5f).toFloat(), oy(-11.0f).toFloat(), ox(18.0f).toFloat(), oy(-8.5f).toFloat(), 1.8f * sx, pal.highlight)
                layer.fillEllipse(ox(15.5f).toFloat(), oy(-9.0f).toFloat(), 2.4f * sx, 1.8f * sy, OPTION_B_INK_ARGB)
                // Central snout bridge contour & twin pixel nostril dots!
                layer.drawLine(ox(3f), oy(-11f), ox(6f), oy(-3f), pal.deepShadow, 1)
                layer.drawLine(ox(12f), oy(-11f), ox(13f), oy(-3f), pal.deepShadow, 1)
                layer.fillEllipse(ox(6.5f).toFloat(), oy(-3.2f).toFloat(), 1.2f * sx, 1.0f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(11.5f).toFloat(), oy(-3.2f).toFloat(), 1.2f * sx, 1.0f * sy, OPTION_B_INK_ARGB)
            }
            Hd2dHelmetStyle.DRAGON_CREST -> {
                // Gold V-Crest & Emerald Forehead Gem
                layer.fillPolygon(
                    intArrayOf(ox(-10f), ox(4f), ox(15f), ox(4f)),
                    intArrayOf(oy(-11f), oy(-5f), oy(-11f), oy(-15f)),
                    OPTION_B_GOLD_MID,
                )
                layer.fillDiamond(ox(4f), oy(-9.5f), (2.6f * sx).roundToInt().coerceAtLeast(2), (3.2f * sy).roundToInt().coerceAtLeast(2), DragonEmerald.toArgb())
            }
            Hd2dHelmetStyle.WHITE_TIGER -> {
                // Gold Tiger Crown + Crimson Jewel + Black Tiger Cheek Stripes
                layer.fillPolygon(
                    intArrayOf(ox(-11f), ox(4f), ox(14f), ox(4f)),
                    intArrayOf(oy(-11f), oy(-16f), oy(-11f), oy(-6f)),
                    OPTION_B_GOLD_MID,
                )
                layer.fillDiamond(ox(4f), oy(-10f), (2.5f * sx).roundToInt().coerceAtLeast(2), (3.0f * sy).roundToInt().coerceAtLeast(2), RangerCrimson.toArgb())
                layer.drawLine(ox(-17f), oy(0f), ox(-11f), oy(2f), OPTION_B_INK_ARGB, 2)
                layer.drawLine(ox(-16f), oy(5f), ox(-10f), oy(6f), OPTION_B_INK_ARGB, 2)
            }
            Hd2dHelmetStyle.TURTLE_CARAPACE -> {
                // Sculpted hexagonal tortoise carapace dome plates + golden brow crown + crimson ruby core
                layer.drawLine(ox(-11f), oy(-14f), ox(12f), oy(-14f), OPTION_B_GOLD_MID, 1)
                layer.drawLine(ox(-3f), oy(-19f), ox(-6f), oy(-10f), OPTION_B_GOLD_MID, 1)
                layer.drawLine(ox(9f), oy(-19f), ox(11f), oy(-10f), OPTION_B_GOLD_MID, 1)
                // Sweeping golden brow band (White Ranger silhouette transformed into Turtle crest)
                layer.fillPolygon(
                    intArrayOf(ox(-18f), ox(4f), ox(18f), ox(17f), ox(4f), ox(-17f)),
                    intArrayOf(oy(-9f), oy(-6f), oy(-9f), oy(-5f), oy(-2f), oy(-5f)),
                    OPTION_B_GOLD_MID,
                )
                layer.drawLine(ox(-16f), oy(-8f), ox(4f), oy(-5f), OPTION_B_GOLD_HI, 1)
                layer.drawLine(ox(4f), oy(-5f), ox(16f), oy(-8f), OPTION_B_GOLD_HI, 1)
                // Central diamond golden crest housing faceted crimson ruby gem
                layer.fillDiamond(ox(5f), oy(-7f), (4.5f * sx).roundToInt().coerceAtLeast(3), (5.5f * sy).roundToInt().coerceAtLeast(3), OPTION_B_GOLD_HI)
                layer.fillDiamond(ox(5f), oy(-7f), (2.5f * sx).roundToInt().coerceAtLeast(2), (3.4f * sy).roundToInt().coerceAtLeast(2), 0xFFD32F2F.toInt())
                layer.setPx(ox(4f), oy(-8f), 0xFFFFCDD2.toInt())
            }
            Hd2dHelmetStyle.DAIRANGER_RYU -> {
                // Heavenly Fire Star golden dragon forehead emblem & black center stripe
                layer.drawLine(ox(4f), oy(-18f), ox(4f), oy(-8f), OPTION_B_INK_ARGB, 3)
                layer.fillPolygon(
                    intArrayOf(ox(-11f), ox(4f), ox(15f), ox(4f)),
                    intArrayOf(oy(-10f), oy(-15f), oy(-10f), oy(-5f)),
                    OPTION_B_GOLD_MID,
                )
                layer.drawLine(ox(-12f), oy(-12f), ox(-6f), oy(-8f), OPTION_B_GOLD_HI, 1)
                layer.drawLine(ox(15f), oy(-12f), ox(10f), oy(-8f), OPTION_B_GOLD_HI, 1)
                layer.fillDiamond(ox(4f), oy(-10f), (2.2f * sx).roundToInt().coerceAtLeast(2), (2.8f * sy).roundToInt().coerceAtLeast(2), OPTION_B_GOLD_HI)
            }
            Hd2dHelmetStyle.CENTURION_VISOR -> {
                // Iconic Red & Cyan Police Siren Beacons on forehead!
                layer.fillRoundRect(ox(-9f), oy(-15f), (8 * sx).roundToInt(), (5 * sy).roundToInt(), 2, RangerCrimson.toArgb())
                layer.fillRoundRect(ox(4f), oy(-15f), (8 * sx).roundToInt(), (5 * sy).roundToInt(), 2, OPTION_B_CYAN_MID)
            }
            Hd2dHelmetStyle.SPD_PATROL, Hd2dHelmetStyle.SPD_ENFORCER, Hd2dHelmetStyle.SPD_RECON -> {
                layer.fillRoundRect(ox(-6f), oy(-13f), (16 * sx).roundToInt(), (5 * sy).roundToInt(), 2, OPTION_B_WHITE_HI)
                layer.fillRect(ox(-2f), oy(-12f), (8 * sx).roundToInt(), (3 * sy).roundToInt(), OPTION_B_CYAN_MID)
            }
            Hd2dHelmetStyle.LOST_GALAXY_GREEN -> {
                // Lost Galaxy Green Condor crest: silver-white brow chevron & twin crimson visor accents
                layer.fillPolygon(
                    intArrayOf(ox(-11f), ox(4f), ox(16f), ox(4f)),
                    intArrayOf(oy(-11f), oy(-16f), oy(-11f), oy(-5f)),
                    OPTION_B_WHITE_HI,
                )
                layer.drawLine(ox(-12f), oy(-13f), ox(-4f), oy(-10f), RangerCrimson.toArgb(), 2)
                layer.drawLine(ox(16f), oy(-13f), ox(8f), oy(-10f), RangerCrimson.toArgb(), 2)
                layer.fillDiamond(ox(4f), oy(-11f), (2.2f * sx).roundToInt().coerceAtLeast(2), (2.8f * sy).roundToInt().coerceAtLeast(2), OPTION_B_SILVER_HI)
            }
            Hd2dHelmetStyle.LOST_GALAXY_PHOENIX -> {
                // Lost Galaxy Phoenix helmet: Lost Galaxy brow chevron + Stratoforce Megazord T-stabilizer crown,
                // twin red upper brow slits, silver slatted ear fins, and glowing yellow hexagonal lower optics
                layer.fillRect(ox(-5f), oy(-19f), (18 * sx).roundToInt(), (3 * sy).roundToInt(), 0xFF2563EB.toInt())
                layer.fillRect(ox(2f), oy(-16f), (4 * sx).roundToInt(), (6 * sy).roundToInt(), OPTION_B_SILVER_HI)
                layer.fillPolygon(
                    intArrayOf(ox(-11f), ox(4f), ox(16f), ox(4f)),
                    intArrayOf(oy(-10f), oy(-14f), oy(-10f), oy(-5f)),
                    OPTION_B_SILVER_HI,
                )
                layer.drawLine(ox(-11f), oy(-11f), ox(-3f), oy(-9f), RangerCrimson.toArgb(), 2)
                layer.drawLine(ox(15f), oy(-11f), ox(7f), oy(-9f), RangerCrimson.toArgb(), 2)
                // Silver wing ear grilles + yellow hexagonal lower accents
                layer.fillRect(ox(-19f), oy(-8f), (4 * sx).roundToInt(), (8 * sy).roundToInt(), OPTION_B_SILVER_HI)
                layer.fillRect(ox(19f), oy(-8f), (4 * sx).roundToInt(), (8 * sy).roundToInt(), OPTION_B_SILVER_HI)
                layer.fillRect(ox(-4f), oy(-1f), (4 * sx).roundToInt(), (3 * sy).roundToInt(), OPTION_B_GOLD_HI)
                layer.fillRect(ox(5f), oy(-1f), (4 * sx).roundToInt(), (3 * sy).roundToInt(), OPTION_B_GOLD_HI)
            }
            Hd2dHelmetStyle.ASTRO_SPACE, Hd2dHelmetStyle.ASTRO_RED_VISOR, Hd2dHelmetStyle.ASTRO_LUNAR,
            Hd2dHelmetStyle.ASTRO_YELLOW, Hd2dHelmetStyle.ASTRO_PINK, Hd2dHelmetStyle.ASTRO_SILVER,
            -> {
                val archCol = if (spec.helmetStyle == Hd2dHelmetStyle.ASTRO_SILVER) OPTION_B_GOLD_HI else OPTION_B_WHITE_HI
                layer.fillEllipse(ox(3f).toFloat(), oy(-11.5f).toFloat(), 11.5f * sx, 6.2f * sy, archCol)
                layer.fillEllipse(ox(3f).toFloat(), oy(-12.5f).toFloat(), 9.2f * sx, 4.8f * sy, OPTION_B_INK_ARGB)
                layer.fillRect(ox(1f), oy(-6.5f), (4 * sx).roundToInt(), (2 * sy).roundToInt(), OPTION_B_GOLD_HI)
            }
            Hd2dHelmetStyle.ALIEN_WHITE_CRANE, Hd2dHelmetStyle.ALIEN_RED_APE, Hd2dHelmetStyle.ALIEN_BLUE_WOLF,
            Hd2dHelmetStyle.ALIEN_YELLOW_BEAR, Hd2dHelmetStyle.ALIEN_BLACK_FROG,
            -> {
                val bandCol = if (spec.helmetStyle == Hd2dHelmetStyle.ALIEN_WHITE_CRANE) OPTION_B_INK_ARGB else OPTION_B_WHITE_HI
                layer.fillRect(ox(-16f), oy(-9f), (34 * sx).roundToInt(), (4 * sy).roundToInt(), bandCol)
                layer.fillDiamond(ox(4f), oy(-7f), (3 * sx).roundToInt().coerceAtLeast(2), (3 * sy).roundToInt().coerceAtLeast(2), OPTION_B_GOLD_MID)
            }
            Hd2dHelmetStyle.TURBO_RED_LIGHTNING, Hd2dHelmetStyle.TURBO_BLUE_BLASTER, Hd2dHelmetStyle.TURBO_GREEN_THUNDER,
            Hd2dHelmetStyle.TURBO_YELLOW_STAR, Hd2dHelmetStyle.TURBO_PINK_CHASER,
            -> {
                // Twin turbo racing headlights & grille vent on brow
                layer.fillRoundRect(ox(-10f), oy(-10f), (7 * sx).roundToInt(), (4 * sy).roundToInt(), 1, OPTION_B_WHITE_HI)
                layer.fillRoundRect(ox(9f), oy(-10f), (7 * sx).roundToInt(), (4 * sy).roundToInt(), 1, OPTION_B_GOLD_HI)
                layer.fillRect(ox(-1f), oy(-12f), (8 * sx).roundToInt(), (4 * sy).roundToInt(), OPTION_B_SILVER_MID)
            }
            Hd2dHelmetStyle.TITANIUM_VISOR,
            Hd2dHelmetStyle.OVERDRIVE_BLUE_HELMET -> {
                // Operation Overdrive Blue Ranger / Titanium: gold central forehead band with sculpted silver brow notch
                layer.fillRect(ox(1f), oy(-17f), (6 * sx).roundToInt(), (11 * sy).roundToInt(), OPTION_B_GOLD_HI)
                layer.fillDiamond(ox(4f), oy(-12f), (2.2f * sx).roundToInt().coerceAtLeast(2), (2.2f * sy).roundToInt().coerceAtLeast(2), OPTION_B_SILVER_HI)
            }
            Hd2dHelmetStyle.TIME_FORCE_PINK -> {
                // Time Force Pink faceted silver-white chrono forehead crest over the black rounded visor
                layer.fillPolygon(
                    intArrayOf(ox(-5f), ox(4f), ox(12f), ox(4f)),
                    intArrayOf(oy(-11f), oy(-16f), oy(-11f), oy(-7f)),
                    OPTION_B_INK_ARGB,
                )
                layer.fillPolygon(
                    intArrayOf(ox(-3f), ox(4f), ox(10f), ox(4f)),
                    intArrayOf(oy(-11f), oy(-15f), oy(-11f), oy(-8f)),
                    OPTION_B_WHITE_HI,
                )
                layer.fillDiamond(ox(4f), oy(-11f), (2.0f * sx).roundToInt().coerceAtLeast(2), (2.0f * sy).roundToInt().coerceAtLeast(2), OPTION_B_SILVER_HI)
            }
            Hd2dHelmetStyle.PHANTOM_ELTARIAN -> {
                // Phantom Ranger: stealth silver brow fin crest + glowing crimson Power Ruby emitter
                layer.fillPolygon(
                    intArrayOf(ox(-8f), ox(5f), ox(13f), ox(2f)),
                    intArrayOf(oy(-12f), oy(-17f), oy(-11f), oy(-8f)),
                    OPTION_B_INK_ARGB,
                )
                layer.fillPolygon(
                    intArrayOf(ox(-6f), ox(5f), ox(11f), ox(2f)),
                    intArrayOf(oy(-12f), oy(-16f), oy(-11f), oy(-9f)),
                    OPTION_B_SILVER_HI,
                )
                layer.fillEllipse(ox(5f).toFloat(), oy(-12f).toFloat(), 2.2f * sx, 2.2f * sy, 0xFFDC2626.toInt())
            }
            Hd2dHelmetStyle.MAGNA_DEFENDER_TAURUS -> {
                // Magna Defender: swept golden Taurus bull horns + obsidian brow crest + emerald gem
                layer.fillPolygon(
                    intArrayOf(ox(-11f), ox(-6f), ox(-3f), ox(-7f)),
                    intArrayOf(oy(-16f), oy(-19f), oy(-13f), oy(-11f)),
                    OPTION_B_INK_ARGB,
                )
                layer.fillPolygon(
                    intArrayOf(ox(-10f), ox(-6f), ox(-4f), ox(-7f)),
                    intArrayOf(oy(-15f), oy(-18f), oy(-13f), oy(-12f)),
                    pal.trimHighlight,
                )
                layer.fillPolygon(
                    intArrayOf(ox(11f), ox(15f), ox(9f), ox(7f)),
                    intArrayOf(oy(-13f), oy(-18f), oy(-15f), oy(-11f)),
                    OPTION_B_INK_ARGB,
                )
                layer.fillPolygon(
                    intArrayOf(ox(10f), ox(14f), ox(9f), ox(8f)),
                    intArrayOf(oy(-13f), oy(-17f), oy(-14f), oy(-12f)),
                    pal.trimHighlight,
                )
                layer.fillDiamond(ox(3f), oy(-12f), (2.4f * sx).roundToInt().coerceAtLeast(2), (2.4f * sy).roundToInt().coerceAtLeast(2), 0xFF10B981.toInt())
            }
            else -> {
                // Sculpted gold/silver forehead emblem
                layer.fillDiamond(ox(4f), oy(-10f), (4.5f * sx).roundToInt().coerceAtLeast(2), (3.5f * sy).roundToInt().coerceAtLeast(2), pal.trimHighlight)
            }
        }

        // 4. Sweeping Curved Silver Jaw-Teeth Trim (when dino/MMPR) + Glossy Black Visor!
        val visorLeftX = ox(-14.5f)
        val visorRightX = ox(19.0f)
        val visorTopY = oy(-3.5f)
        val visorBotY = oy(8.5f)

        // Outer silver jaw frame around visor (EXACT option_b.png curved toothed trim!)
        val trimCol = if (hasDinoTeeth) OPTION_B_SILVER_HI else pal.trimHighlight
        val trimShade = if (hasDinoTeeth) OPTION_B_SILVER_SHADE else pal.trim
        val frameXs = intArrayOf(
            ox(-16.0f), ox(-8.0f), ox(5.0f), ox(18.5f),
            ox(19.5f), ox(16.0f), ox(4.0f), ox(-10.0f), ox(-16.5f),
        )
        val frameYs = intArrayOf(
            oy(-2.0f), oy(-4.5f), oy(-1.5f), oy(-4.0f),
            oy(3.5f), oy(9.5f), oy(10.5f), oy(7.5f), oy(2.0f),
        )
        layer.fillPolygon(frameXs, frameYs, OPTION_B_INK_ARGB)

        val innerFrameXs = intArrayOf(
            ox(-14.8f), ox(-7.8f), ox(5.0f), ox(17.5f),
            ox(18.4f), ox(15.2f), ox(4.0f), ox(-9.2f), ox(-15.2f),
        )
        val innerFrameYs = intArrayOf(
            oy(-1.2f), oy(-3.4f), oy(-0.5f), oy(-2.8f),
            oy(3.2f), oy(8.4f), oy(9.3f), oy(6.6f), oy(1.8f),
        )
        layer.fillPolygon(innerFrameXs, innerFrameYs, trimCol)

        // Glossy curved jet-black visor interior
        val visorXs = intArrayOf(
            ox(-11.5f), ox(-5.5f), ox(5.2f), ox(15.8f),
            ox(16.8f), ox(13.8f), ox(4.2f), ox(-7.8f), ox(-12.2f),
        )
        val visorYs = intArrayOf(
            oy(0.0f), oy(-1.2f), oy(1.2f), oy(-0.8f),
            oy(3.6f), oy(7.2f), oy(7.9f), oy(5.2f), oy(2.0f),
        )
        layer.fillPolygon(visorXs, visorYs, pal.visorDark)

        // Iconic Gold King Kanji (王) bar emblem across Zeo Gold's black visor
        if (spec.helmetStyle == Hd2dHelmetStyle.ZEO_GOLD) {
            layer.drawLine(ox(-4.0f), oy(0.4f), ox(12.0f), oy(0.4f), OPTION_B_GOLD_HI, 1)
            layer.drawLine(ox(-3.0f), oy(3.1f), ox(11.0f), oy(3.1f), OPTION_B_GOLD_HI, 1)
            layer.drawLine(ox(-2.0f), oy(5.8f), ox(10.0f), oy(5.8f), OPTION_B_GOLD_HI, 1)
            layer.drawLine(ox(4.0f), oy(0.0f), ox(4.0f), oy(6.4f), OPTION_B_GOLD_HI, 2)
        }

        // Ninja Storm Green Samurai 4-point Shuriken Star (Base) vs 180°-Rotated 5-Point Crown (Super Samurai)
        if (spec.helmetStyle == Hd2dHelmetStyle.NINJA_SAMURAI) {
            if (spec.suitFormId == "suit_ninja_green_super_samurai") {
                // 180°-rotated jagged 5-point crown-topped black visor outlined in gold & white
                val crownXs = intArrayOf(
                    ox(-12f), ox(-9f), ox(-6f), ox(-3f), ox(0f), ox(3f), ox(6f), ox(9f), ox(12f), ox(15f),
                    ox(14f), ox(2f), ox(-11f),
                )
                val crownYs = intArrayOf(
                    oy(0f), oy(-4f), oy(-1f), oy(-5f), oy(-1f), oy(-6f), oy(-1f), oy(-5f), oy(-1f), oy(-4f),
                    oy(6f), oy(7f), oy(5f),
                )
                layer.fillPolygon(crownXs, crownYs, pal.visorDark)
                for (i in 0 until crownXs.size - 3) {
                    layer.drawLine(crownXs[i], crownYs[i], crownXs[i + 1], crownYs[i + 1], OPTION_B_GOLD_HI, 1)
                }
            } else {
                // 4-point black shuriken star visor outlined in gold
                val starXs = intArrayOf(ox(3f), ox(7f), ox(17f), ox(9f), ox(3f), ox(-3f), ox(-13f), ox(-1f))
                val starYs = intArrayOf(oy(-4f), oy(1f), oy(4f), oy(7f), oy(12f), oy(7f), oy(4f), oy(1f))
                layer.fillPolygon(starXs, starYs, pal.visorDark)
                for (i in starXs.indices) {
                    val next = (i + 1) % starXs.size
                    layer.drawLine(starXs[i], starYs[i], starXs[next], starYs[next], OPTION_B_GOLD_MID, 1)
                }
                layer.fillDiamond(ox(3f), oy(4f), 3, 3, OPTION_B_GOLD_HI)
            }
        }

        // Serrated Silver Tyranno Teeth notches biting into the visor rim (exact option_b.png signature!)
        if (hasDinoTeeth) {
            for (step in 0..7) {
                val tx = ox(-11.0f + step * 3.5f)
                val upperY = oy(-1.0f + (if (step in 2..5) 1.5f else 0.0f))
                val lowerY = oy(6.4f + (if (step in 2..5) 1.2f else 0.0f))
                layer.setPx(tx, upperY, OPTION_B_SILVER_HI)
                layer.setPx(tx + 1, upperY, OPTION_B_SILVER_SHADE)
                layer.setPx(tx, lowerY, OPTION_B_SILVER_MID)
                layer.setPx(tx - 1, upperY - 1, trimShade)
            }
        }

        // --- OPTION B SIGNATURE ELECTRIC-CYAN VISOR GLOSSY REFLECTION PANEL (right side of visor!) ---
        val gx = ox(11.0f) + glintShift
        val glintCol = when (spec.helmetStyle) {
            Hd2dHelmetStyle.DINO_DRAGO -> 0xFFFF5252.toInt()
            Hd2dHelmetStyle.NINJOR_TEMPLE -> OPTION_B_GOLD_HI
            else -> OPTION_B_CYAN_MID
        }
        val glintBright = when (spec.helmetStyle) {
            Hd2dHelmetStyle.DINO_DRAGO -> 0xFFFFCDD2.toInt()
            Hd2dHelmetStyle.NINJOR_TEMPLE -> OPTION_B_WHITE_HI
            else -> OPTION_B_CYAN_BRIGHT
        }
        // Main sweeping right-side cyan reflection block (matches option_b.png!)
        val slashXs = intArrayOf(gx - (1.5f * sx).roundToInt(), gx + (3.8f * sx).roundToInt(), gx + (1.8f * sx).roundToInt(), gx - (3.5f * sx).roundToInt())
        val slashYs = intArrayOf(oy(0.5f), oy(-0.2f), oy(6.6f), oy(7.2f))
        layer.fillPolygon(slashXs, slashYs, glintCol)
        // Bright white-cyan highlight core stripe
        layer.drawLine(gx + (1.5f * sx).roundToInt(), oy(0.5f), gx - (0.5f * sx).roundToInt(), oy(6.2f), glintBright, 2)
        // Secondary crisp cyan thin accent stripe just left of the main shine
        layer.drawLine(gx - (4.5f * sx).roundToInt(), oy(1.4f), gx - (6.0f * sx).roundToInt(), oy(6.8f), glintCol, 1)
        // Crisp black inner visor rim for razor-sharp glossy contrast
        layer.drawLine(visorLeftX + 2, visorTopY + 3, visorRightX - 3, visorTopY + 3, OPTION_B_INK_ARGB, 1)
        layer.drawLine(visorLeftX + 5, visorBotY, visorRightX - 4, visorBotY, OPTION_B_INK_ARGB, 1)

        // 5. Canon Lower-Face Sculpting:
        // - Silver mouthplates + sculpted lips STRICTLY for MMPR core, SPD core, and 5 Core Turbo Rangers
        // - Centurion robotic metallic faceplate (no human lips)
        // - Alien & Ninja/Ninjor shinobi cowl/mask wraps (no human lips)
        // - In Space, Dino Thunder, Jungle Fury, Zeo Gold, Mystic Force, MMPR White: smooth lower chin (no silver mouthplate)
        val isAlienCloth = spec.helmetStyle == Hd2dHelmetStyle.ALIEN_WHITE_CRANE ||
            spec.helmetStyle == Hd2dHelmetStyle.ALIEN_RED_APE ||
            spec.helmetStyle == Hd2dHelmetStyle.ALIEN_BLUE_WOLF ||
            spec.helmetStyle == Hd2dHelmetStyle.ALIEN_YELLOW_BEAR ||
            spec.helmetStyle == Hd2dHelmetStyle.ALIEN_BLACK_FROG
        val isNinjaOrNinjor = spec.helmetStyle == Hd2dHelmetStyle.NINJOR_TEMPLE ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_HAWK ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_WATER_DOLPHIN ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_LION ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_BEETLE ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_THUNDER_CRIMSON_BEETLE ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_SAMURAI
        val hasLipsPlate = hasSilverMouthplateWithLips(spec.helmetStyle)
        val isCenturion = spec.helmetStyle == Hd2dHelmetStyle.CENTURION_VISOR
        val isAstroSpace = spec.helmetStyle in setOf(
            Hd2dHelmetStyle.ASTRO_SPACE,
            Hd2dHelmetStyle.ASTRO_RED_VISOR,
            Hd2dHelmetStyle.ASTRO_LUNAR,
            Hd2dHelmetStyle.ASTRO_YELLOW,
            Hd2dHelmetStyle.ASTRO_PINK,
            Hd2dHelmetStyle.ASTRO_SILVER,
        )

        val mHi: Int
        val mMid: Int
        val mShade: Int
        when {
            isAlienCloth -> {
                val darkWrap = spec.helmetStyle == Hd2dHelmetStyle.ALIEN_WHITE_CRANE
                mHi = if (darkWrap) 0xFF2D3748.toInt() else OPTION_B_WHITE_HI
                mMid = if (darkWrap) 0xFF1A202C.toInt() else OPTION_B_WHITE_MID
                mShade = if (darkWrap) 0xFF0E131B.toInt() else OPTION_B_WHITE_SHADE
            }
            hasLipsPlate || isCenturion || isAstroSpace -> {
                mHi = pal.mouthHi
                mMid = pal.mouthMid
                mShade = pal.mouthShadow
            }
            isThunderRanger(spec) -> {
                // Crimson/Navy armored faceplate (no silver mouthplate; matches helmet suit color with vertical/chin detail)
                mHi = pal.highlight
                mMid = pal.base
                mShade = pal.deepShadow
            }
            isNinjaOrNinjor -> {
                mHi = pal.trimHighlight
                mMid = pal.trim
                mShade = pal.deepShadow
            }
            else -> {
                mHi = pal.highlight
                mMid = pal.base
                mShade = pal.midShadow
            }
        }

        val mouthXs = intArrayOf(ox(-2.5f), ox(14.0f), ox(12.2f), ox(6.5f), ox(0.0f))
        val mouthYs = intArrayOf(oy(10.5f), oy(10.5f), oy(17.5f), oy(19.2f), oy(17.2f))
        if (hasLipsPlate || isCenturion || isAstroSpace || isAlienCloth || isNinjaOrNinjor) {
            val mouthBorderXs = intArrayOf(ox(-3.6f), ox(15.0f), ox(13.0f), ox(6.5f), ox(-0.8f))
            val mouthBorderYs = intArrayOf(oy(9.6f), oy(9.6f), oy(18.4f), oy(20.2f), oy(18.2f))
            layer.fillPolygon(mouthBorderXs, mouthBorderYs, OPTION_B_INK_ARGB)
        }
        layer.fillPolygon(mouthXs, mouthYs, mMid)
        layer.fillPolygon(
            intArrayOf(ox(5.5f), ox(13.5f), ox(11.6f), ox(6.5f)),
            intArrayOf(oy(11.0f), oy(11.0f), oy(17.0f), oy(18.5f)),
            mHi,
        )
        layer.fillPolygon(
            intArrayOf(ox(-2.0f), ox(3.5f), ox(4.0f), ox(0.5f)),
            intArrayOf(oy(11.0f), oy(11.0f), oy(17.5f), oy(17.0f)),
            mShade,
        )
        when {
            hasLipsPlate -> {
                // Sculpted pixel-art Ranger helmet lips & chin dimple (MMPR core, SPD core, Core Turbo)
                layer.drawLine(ox(2.2f), oy(14.0f), ox(10.2f), oy(14.0f), OPTION_B_INK_ARGB, 1)
                layer.drawLine(ox(3.2f), oy(13.0f), ox(9.0f), oy(13.0f), mShade, 1)
                layer.drawLine(ox(3.8f), oy(15.2f), ox(8.5f), oy(15.2f), OPTION_B_WHITE_HI, 1)
                layer.drawLine(ox(4.5f), oy(16.6f), ox(8.0f), oy(16.6f), mShade, 1)
            }
            isCenturion -> {
                // Blue Centurion robotic metallic faceplate grille vents (no human lips)
                layer.drawLine(ox(2.0f), oy(12.0f), ox(2.0f), oy(17.0f), OPTION_B_INK_ARGB, 1)
                layer.drawLine(ox(6.0f), oy(12.0f), ox(6.0f), oy(17.5f), OPTION_B_INK_ARGB, 1)
                layer.drawLine(ox(10.0f), oy(12.0f), ox(10.0f), oy(17.0f), OPTION_B_INK_ARGB, 1)
            }
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_THUNDER_CRIMSON_BEETLE -> {
                // Crimson Thunder vertical silver/white center split & gold cheek bars
                layer.drawLine(ox(6.5f), oy(10.8f), ox(6.5f), oy(18.5f), OPTION_B_WHITE_HI, 1)
                layer.drawLine(ox(0.0f), oy(13.5f), ox(4.0f), oy(14.5f), OPTION_B_GOLD_HI, 1)
                layer.drawLine(ox(9.0f), oy(14.5f), ox(12.5f), oy(13.5f), OPTION_B_GOLD_HI, 1)
            }
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_BEETLE -> {
                // Navy Thunder wavy white-outlined chin vent & gold cheek bars
                layer.drawLine(ox(2.5f), oy(14.5f), ox(6.5f), oy(16.0f), OPTION_B_WHITE_HI, 1)
                layer.drawLine(ox(6.5f), oy(16.0f), ox(10.5f), oy(14.5f), OPTION_B_WHITE_HI, 1)
                layer.drawLine(ox(0.0f), oy(12.8f), ox(4.0f), oy(13.5f), OPTION_B_GOLD_HI, 1)
                layer.drawLine(ox(9.0f), oy(13.5f), ox(12.5f), oy(12.8f), OPTION_B_GOLD_HI, 1)
            }
        }

        // 6. Core Turbo Ranger Bilateral Silver Spoked Wheel Ear Medallions (full left wheel + peeking right rim)
        if (isCoreTurboHelmet(spec.helmetStyle)) {
            drawTurboSilverWheelEar(layer, ox(-14.5f).toFloat(), oy(1.5f).toFloat(), 4.8f * sx, 5.4f * sy, fullWheel = true)
            drawTurboSilverWheelEar(layer, ox(20.0f).toFloat(), oy(1.5f).toFloat(), 2.2f * sx, 4.6f * sy, fullWheel = false)
        }
    }

    /**
     * Renders a 100% front-facing, perfectly symmetrical, floating Option B Ranger helmet.
     * Guaranteed centered on (cx, cy) with no neck, shoulders, or torso elements,
     * framed with uniform margins to avoid cutting off crests, horns, wolf ears, or visors.
     */
    private fun drawSculptedOptionBHelmetFrontFacing(
        layer: OptionBPixelCanvas,
        cx: Int,
        cy: Int,
        rx: Float,
        ry: Float,
        spec: Hd2dRangerVisualSpec,
        pal: OptionBPackedPalette,
        glintShift: Int,
    ) {
        val sx = rx / 20.0f
        val sy = ry / 19.0f
        fun ox(dx: Float): Int = (cx + dx * sx).roundToInt()
        fun oy(dy: Float): Int = (cy + dy * sy).roundToInt()

        // 1. Symmetrical Upper Horns / Ears / Crown Silhouettes
        when (spec.helmetStyle) {
            Hd2dHelmetStyle.SPD_SHADOW, Hd2dHelmetStyle.JUNGLE_WOLF -> {
                // Symmetrical sculpted wolf ears!
                layer.fillPolygon(
                    intArrayOf(ox(-14f), ox(-10f), ox(-5f)),
                    intArrayOf(oy(-11f), oy(-24f), oy(-15f)),
                    pal.base,
                )
                layer.fillPolygon(
                    intArrayOf(ox(5f), ox(10f), ox(14f)),
                    intArrayOf(oy(-15f), oy(-24f), oy(-11f)),
                    pal.highlight,
                )
            }
            Hd2dHelmetStyle.NINJA_THUNDER_CRIMSON_BEETLE -> {
                // Centered majestic Rhinoceros Beetle horn!
                layer.fillPolygon(
                    intArrayOf(ox(-3f), ox(-2f), ox(2f), ox(3f)),
                    intArrayOf(oy(-14f), oy(-22f), oy(-22f), oy(-14f)),
                    OPTION_B_GOLD_MID,
                )
                layer.fillPolygon(
                    intArrayOf(ox(-3f), ox(-5.5f), ox(-1.5f)),
                    intArrayOf(oy(-21f), oy(-26f), oy(-21f)),
                    OPTION_B_GOLD_HI,
                )
                layer.fillPolygon(
                    intArrayOf(ox(1.5f), ox(5.5f), ox(3f)),
                    intArrayOf(oy(-21f), oy(-26f), oy(-21f)),
                    OPTION_B_GOLD_HI,
                )
            }
            Hd2dHelmetStyle.NINJA_BEETLE -> {
                // Symmetrical Stag Beetle pincer horns!
                layer.fillPolygon(
                    intArrayOf(ox(-8f), ox(-14f), ox(-11f), ox(-5f)),
                    intArrayOf(oy(-14f), oy(-22f), oy(-24f), oy(-15f)),
                    OPTION_B_GOLD_MID,
                )
                layer.fillPolygon(
                    intArrayOf(ox(5f), ox(11f), ox(14f), ox(8f)),
                    intArrayOf(oy(-15f), oy(-24f), oy(-22f), oy(-14f)),
                    OPTION_B_GOLD_HI,
                )
            }
            Hd2dHelmetStyle.TRICERA_HORNS, Hd2dHelmetStyle.MYSTIC_MINOTAUR -> {
                val hornCol = if (spec.helmetStyle == Hd2dHelmetStyle.TRICERA_HORNS) OPTION_B_WHITE_HI else OPTION_B_GOLD_HI
                layer.fillPolygon(intArrayOf(ox(-11f), ox(-15f), ox(-7f)), intArrayOf(oy(-13f), oy(-22f), oy(-16f)), hornCol)
                layer.fillPolygon(intArrayOf(ox(7f), ox(15f), ox(11f)), intArrayOf(oy(-16f), oy(-22f), oy(-13f)), hornCol)
            }
            Hd2dHelmetStyle.SOLARIS_SUN -> {
                layer.fillPolygon(
                    intArrayOf(ox(-12f), ox(-7f), ox(0f), ox(7f), ox(12f)),
                    intArrayOf(oy(-14f), oy(-21f), oy(-24f), oy(-21f), oy(-14f)),
                    OPTION_B_GOLD_HI,
                )
            }
            else -> {}
        }

        // 2. Sculpted Symmetrical 4-Tone Rounded Dome
        layer.fillShadedDome(
            cx = cx.toFloat(),
            cy = cy - 1.0f * sy,
            rx = rx,
            ry = ry * 0.95f,
            highlightArgb = pal.highlight,
            baseArgb = pal.base,
            midShadowArgb = pal.midShadow,
            deepShadowArgb = pal.deepShadow,
        )
        // Symmetrical centered lower jaw contour
        layer.fillShadedDome(
            cx = cx.toFloat(),
            cy = cy + 5.5f * sy,
            rx = rx * 0.78f,
            ry = ry * 0.68f,
            highlightArgb = pal.highlight,
            baseArgb = pal.base,
            midShadowArgb = pal.midShadow,
            deepShadowArgb = pal.deepShadow,
        )

        // Upper dome specular glint
        layer.fillEllipse(cx.toFloat(), cy - 13.0f * sy, 7.5f * sx, 2.2f * sy, pal.highlight)
        layer.drawLine(ox(-5f), oy(-14.0f), ox(5f), oy(-14.0f), OPTION_B_WHITE_HI, 1)

        // 3. Symmetrical Forehead Details
        val hasDinoTeeth = spec.helmetStyle == Hd2dHelmetStyle.TYRANNO_CROWN ||
            spec.helmetStyle == Hd2dHelmetStyle.DRAGON_CREST ||
            spec.helmetStyle == Hd2dHelmetStyle.DINO_TYRANNO ||
            spec.helmetStyle == Hd2dHelmetStyle.DINO_BRACHIO ||
            spec.helmetStyle == Hd2dHelmetStyle.DINO_DRAGO ||
            spec.helmetStyle == Hd2dHelmetStyle.TRICERA_HORNS

        when (spec.helmetStyle) {
            Hd2dHelmetStyle.TYRANNO_CROWN, Hd2dHelmetStyle.DINO_TYRANNO -> {
                // Symmetrical almond dino eyes & cyan glints
                layer.fillCapsule(ox(-13f).toFloat(), oy(-10f).toFloat(), ox(-4f).toFloat(), oy(-8f).toFloat(), 2.0f * sx, pal.highlight)
                layer.fillEllipse(ox(-8f).toFloat(), oy(-8.5f).toFloat(), 3.2f * sx, 2.0f * sy, OPTION_B_INK_ARGB)
                layer.setPx(ox(-7f), oy(-9f), OPTION_B_CYAN_MID)

                layer.fillCapsule(ox(4f).toFloat(), oy(-8f).toFloat(), ox(13f).toFloat(), oy(-10f).toFloat(), 2.0f * sx, pal.highlight)
                layer.fillEllipse(ox(8f).toFloat(), oy(-8.5f).toFloat(), 3.2f * sx, 2.0f * sy, OPTION_B_INK_ARGB)
                layer.setPx(ox(7f), oy(-9f), OPTION_B_CYAN_MID)

                layer.drawLine(ox(-3f), oy(-11f), ox(-2f), oy(-3f), pal.deepShadow, 1)
                layer.drawLine(ox(3f), oy(-11f), ox(2f), oy(-3f), pal.deepShadow, 1)
                layer.fillEllipse(ox(-2.5f).toFloat(), oy(-3.0f).toFloat(), 1.0f * sx, 1.0f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(2.5f).toFloat(), oy(-3.0f).toFloat(), 1.0f * sx, 1.0f * sy, OPTION_B_INK_ARGB)
            }
            Hd2dHelmetStyle.DRAGON_CREST -> {
                layer.fillPolygon(
                    intArrayOf(ox(-12f), ox(0f), ox(12f), ox(0f)),
                    intArrayOf(oy(-11f), oy(-4f), oy(-11f), oy(-15f)),
                    OPTION_B_GOLD_MID,
                )
                layer.fillDiamond(ox(0f), oy(-9f), (3.0f * sx).roundToInt().coerceAtLeast(2), (3.5f * sy).roundToInt().coerceAtLeast(2), DragonEmerald.toArgb())
            }
            Hd2dHelmetStyle.WHITE_TIGER -> {
                layer.fillPolygon(
                    intArrayOf(ox(-11f), ox(0f), ox(11f), ox(0f)),
                    intArrayOf(oy(-11f), oy(-16f), oy(-11f), oy(-6f)),
                    OPTION_B_GOLD_MID,
                )
                layer.fillDiamond(ox(0f), oy(-10f), (2.5f * sx).roundToInt().coerceAtLeast(2), (3.0f * sy).roundToInt().coerceAtLeast(2), RangerCrimson.toArgb())
                layer.drawLine(ox(-16f), oy(0f), ox(-10f), oy(2f), OPTION_B_INK_ARGB, 2)
                layer.drawLine(ox(-15f), oy(5f), ox(-9f), oy(6f), OPTION_B_INK_ARGB, 2)
                layer.drawLine(ox(10f), oy(2f), ox(16f), oy(0f), OPTION_B_INK_ARGB, 2)
                layer.drawLine(ox(9f), oy(6f), ox(15f), oy(5f), OPTION_B_INK_ARGB, 2)
            }
            Hd2dHelmetStyle.TURTLE_CARAPACE -> {
                layer.fillPolygon(
                    intArrayOf(ox(-16f), ox(0f), ox(16f), ox(15f), ox(0f), ox(-15f)),
                    intArrayOf(oy(-9f), oy(-6f), oy(-9f), oy(-5f), oy(-2f), oy(-5f)),
                    OPTION_B_GOLD_MID,
                )
                layer.fillDiamond(ox(0f), oy(-7f), (4.5f * sx).roundToInt().coerceAtLeast(3), (5.5f * sy).roundToInt().coerceAtLeast(3), OPTION_B_GOLD_HI)
                layer.fillDiamond(ox(0f), oy(-7f), (2.5f * sx).roundToInt().coerceAtLeast(2), (3.4f * sy).roundToInt().coerceAtLeast(2), 0xFFD32F2F.toInt())
            }
            Hd2dHelmetStyle.DAIRANGER_RYU -> {
                layer.drawLine(ox(0f), oy(-18f), ox(0f), oy(-8f), OPTION_B_INK_ARGB, 3)
                layer.fillPolygon(
                    intArrayOf(ox(-12f), ox(0f), ox(12f), ox(0f)),
                    intArrayOf(oy(-10f), oy(-15f), oy(-10f), oy(-5f)),
                    OPTION_B_GOLD_MID,
                )
                layer.fillDiamond(ox(0f), oy(-10f), (2.5f * sx).roundToInt().coerceAtLeast(2), (3.0f * sy).roundToInt().coerceAtLeast(2), OPTION_B_GOLD_HI)
            }
            Hd2dHelmetStyle.CENTURION_VISOR -> {
                layer.fillRoundRect(ox(-9f), oy(-15f), (8 * sx).roundToInt(), (5 * sy).roundToInt(), 2, RangerCrimson.toArgb())
                layer.fillRoundRect(ox(1f), oy(-15f), (8 * sx).roundToInt(), (5 * sy).roundToInt(), 2, OPTION_B_CYAN_MID)
            }
            Hd2dHelmetStyle.SPD_PATROL, Hd2dHelmetStyle.SPD_ENFORCER, Hd2dHelmetStyle.SPD_RECON -> {
                layer.fillRoundRect(ox(-7f), oy(-13f), (14 * sx).roundToInt(), (5 * sy).roundToInt(), 2, OPTION_B_WHITE_HI)
                layer.fillRect(ox(-3f), oy(-12f), (6 * sx).roundToInt(), (3 * sy).roundToInt(), OPTION_B_CYAN_MID)
            }
            Hd2dHelmetStyle.LOST_GALAXY_GREEN -> {
                layer.fillPolygon(
                    intArrayOf(ox(-12f), ox(0f), ox(12f), ox(0f)),
                    intArrayOf(oy(-11f), oy(-16f), oy(-11f), oy(-5f)),
                    OPTION_B_WHITE_HI,
                )
                layer.drawLine(ox(-12f), oy(-13f), ox(-4f), oy(-10f), RangerCrimson.toArgb(), 2)
                layer.drawLine(ox(12f), oy(-13f), ox(4f), oy(-10f), RangerCrimson.toArgb(), 2)
                layer.fillDiamond(ox(0f), oy(-11f), (2.2f * sx).roundToInt().coerceAtLeast(2), (2.8f * sy).roundToInt().coerceAtLeast(2), OPTION_B_SILVER_HI)
            }
            Hd2dHelmetStyle.LOST_GALAXY_PHOENIX -> {
                layer.fillRect(ox(-9f), oy(-19f), (18 * sx).roundToInt(), (3 * sy).roundToInt(), 0xFF2563EB.toInt())
                layer.fillRect(ox(-2f), oy(-16f), (4 * sx).roundToInt(), (6 * sy).roundToInt(), OPTION_B_SILVER_HI)
                layer.fillPolygon(
                    intArrayOf(ox(-12f), ox(0f), ox(12f), ox(0f)),
                    intArrayOf(oy(-10f), oy(-14f), oy(-10f), oy(-5f)),
                    OPTION_B_SILVER_HI,
                )
                layer.drawLine(ox(-11f), oy(-11f), ox(-3f), oy(-9f), RangerCrimson.toArgb(), 2)
                layer.drawLine(ox(11f), oy(-11f), ox(3f), oy(-9f), RangerCrimson.toArgb(), 2)
                layer.fillRect(ox(-19f), oy(-8f), (4 * sx).roundToInt(), (8 * sy).roundToInt(), OPTION_B_SILVER_HI)
                layer.fillRect(ox(15f), oy(-8f), (4 * sx).roundToInt(), (8 * sy).roundToInt(), OPTION_B_SILVER_HI)
            }
            Hd2dHelmetStyle.ASTRO_SPACE, Hd2dHelmetStyle.ASTRO_RED_VISOR, Hd2dHelmetStyle.ASTRO_LUNAR,
            Hd2dHelmetStyle.ASTRO_YELLOW, Hd2dHelmetStyle.ASTRO_PINK, Hd2dHelmetStyle.ASTRO_SILVER,
            -> {
                val archCol = if (spec.helmetStyle == Hd2dHelmetStyle.ASTRO_SILVER) OPTION_B_GOLD_HI else OPTION_B_WHITE_HI
                layer.fillEllipse(ox(0f).toFloat(), oy(-11.5f).toFloat(), 11.5f * sx, 6.2f * sy, archCol)
                layer.fillEllipse(ox(0f).toFloat(), oy(-12.5f).toFloat(), 9.2f * sx, 4.8f * sy, OPTION_B_INK_ARGB)
                layer.fillRect(ox(-2f), oy(-6.5f), (4 * sx).roundToInt(), (2 * sy).roundToInt(), OPTION_B_GOLD_HI)
            }
            Hd2dHelmetStyle.ALIEN_WHITE_CRANE, Hd2dHelmetStyle.ALIEN_RED_APE, Hd2dHelmetStyle.ALIEN_BLUE_WOLF,
            Hd2dHelmetStyle.ALIEN_YELLOW_BEAR, Hd2dHelmetStyle.ALIEN_BLACK_FROG,
            -> {
                val bandCol = if (spec.helmetStyle == Hd2dHelmetStyle.ALIEN_WHITE_CRANE) OPTION_B_INK_ARGB else OPTION_B_WHITE_HI
                layer.fillRect(ox(-16f), oy(-9f), (32 * sx).roundToInt(), (4 * sy).roundToInt(), bandCol)
                layer.fillDiamond(ox(0f), oy(-7f), (3 * sx).roundToInt().coerceAtLeast(2), (3 * sy).roundToInt().coerceAtLeast(2), OPTION_B_GOLD_MID)
            }
            Hd2dHelmetStyle.TURBO_RED_LIGHTNING -> {
                // Red Lightning sports car: black roof vent + twin round chrome rally brow lights + angled sports-car corner lamps
                layer.fillRoundRect(ox(-6f), oy(-17f), (12 * sx).roundToInt(), (4 * sy).roundToInt(), 1, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(-4.5f).toFloat(), oy(-9.5f).toFloat(), 2.8f * sx, 2.8f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(-4.5f).toFloat(), oy(-9.5f).toFloat(), 1.9f * sx, 1.9f * sy, OPTION_B_WHITE_HI)
                layer.fillEllipse(ox(4.5f).toFloat(), oy(-9.5f).toFloat(), 2.8f * sx, 2.8f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(4.5f).toFloat(), oy(-9.5f).toFloat(), 1.9f * sx, 1.9f * sy, OPTION_B_WHITE_HI)
                // Sleek angled corner headlamps flanking brow
                layer.fillRoundRect(ox(-14f), oy(-8f), (6 * sx).roundToInt(), (3 * sy).roundToInt(), 1, OPTION_B_SILVER_HI)
                layer.fillRoundRect(ox(8f), oy(-8f), (6 * sx).roundToInt(), (3 * sy).roundToInt(), 1, OPTION_B_SILVER_HI)
            }
            Hd2dHelmetStyle.TURBO_BLUE_BLASTER -> {
                // Mountain Blaster pickup truck: black roof panel + twin round brow spotlights + square chrome corner truck headlamps
                layer.fillRoundRect(ox(-6f), oy(-17f), (12 * sx).roundToInt(), (4 * sy).roundToInt(), 1, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(-4.2f).toFloat(), oy(-10.0f).toFloat(), 2.6f * sx, 2.6f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(-4.2f).toFloat(), oy(-10.0f).toFloat(), 1.8f * sx, 1.8f * sy, OPTION_B_WHITE_HI)
                layer.fillEllipse(ox(4.2f).toFloat(), oy(-10.0f).toFloat(), 2.6f * sx, 2.6f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(4.2f).toFloat(), oy(-10.0f).toFloat(), 1.8f * sx, 1.8f * sy, OPTION_B_WHITE_HI)
                // Distinct square chrome corner truck headlamps
                layer.fillRoundRect(ox(-14.5f), oy(-8.5f), (5 * sx).roundToInt(), (4 * sy).roundToInt(), 1, OPTION_B_INK_ARGB)
                layer.fillRect(ox(-13.5f), oy(-7.5f), (3 * sx).roundToInt(), (2 * sy).roundToInt(), OPTION_B_WHITE_HI)
                layer.fillRoundRect(ox(9.5f), oy(-8.5f), (5 * sx).roundToInt(), (4 * sy).roundToInt(), 1, OPTION_B_INK_ARGB)
                layer.fillRect(ox(10.5f), oy(-7.5f), (3 * sx).roundToInt(), (2 * sy).roundToInt(), OPTION_B_WHITE_HI)
            }
            Hd2dHelmetStyle.TURBO_GREEN_THUNDER -> {
                // Desert Thunder SUV/van: black roof vent + twin round center spotlights + wide gridded rectangular van lamps
                layer.fillRoundRect(ox(-6f), oy(-17f), (12 * sx).roundToInt(), (4 * sy).roundToInt(), 1, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(-3.6f).toFloat(), oy(-10.0f).toFloat(), 2.6f * sx, 2.6f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(-3.6f).toFloat(), oy(-10.0f).toFloat(), 1.8f * sx, 1.8f * sy, OPTION_B_WHITE_HI)
                layer.fillEllipse(ox(3.6f).toFloat(), oy(-10.0f).toFloat(), 2.6f * sx, 2.6f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(3.6f).toFloat(), oy(-10.0f).toFloat(), 1.8f * sx, 1.8f * sy, OPTION_B_WHITE_HI)
                // Wide rectangular chrome-gridded van temple headlamps
                layer.fillRoundRect(ox(-15.5f), oy(-10.5f), (7 * sx).roundToInt(), (4 * sy).roundToInt(), 1, OPTION_B_INK_ARGB)
                layer.fillRect(ox(-14.5f), oy(-9.5f), (5 * sx).roundToInt(), (2 * sy).roundToInt(), OPTION_B_SILVER_HI)
                layer.fillRoundRect(ox(8.5f), oy(-10.5f), (7 * sx).roundToInt(), (4 * sy).roundToInt(), 1, OPTION_B_INK_ARGB)
                layer.fillRect(ox(9.5f), oy(-9.5f), (5 * sx).roundToInt(), (2 * sy).roundToInt(), OPTION_B_SILVER_HI)
            }
            Hd2dHelmetStyle.TURBO_YELLOW_STAR -> {
                // Dune Star 4x4 jeep: black roof vent + twin central round spotlights + angled jeep brow lamps
                layer.fillRoundRect(ox(-6f), oy(-17f), (12 * sx).roundToInt(), (4 * sy).roundToInt(), 1, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(-3.5f).toFloat(), oy(-8.5f).toFloat(), 2.6f * sx, 2.6f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(-3.5f).toFloat(), oy(-8.5f).toFloat(), 1.8f * sx, 1.8f * sy, OPTION_B_WHITE_HI)
                layer.fillEllipse(ox(3.5f).toFloat(), oy(-8.5f).toFloat(), 2.6f * sx, 2.6f * sy, OPTION_B_INK_ARGB)
                layer.fillEllipse(ox(3.5f).toFloat(), oy(-8.5f).toFloat(), 1.8f * sx, 1.8f * sy, OPTION_B_WHITE_HI)
                // Angled horizontal chrome jeep corner headlamps
                layer.fillPolygon(intArrayOf(ox(-14f), ox(-8f), ox(-7.5f), ox(-13.5f)), intArrayOf(oy(-10.5f), oy(-9f), oy(-6.5f), oy(-8f)), OPTION_B_SILVER_HI)
                layer.fillPolygon(intArrayOf(ox(14f), ox(8f), ox(7.5f), ox(13.5f)), intArrayOf(oy(-10.5f), oy(-9f), oy(-6.5f), oy(-8f)), OPTION_B_SILVER_HI)
            }
            Hd2dHelmetStyle.TURBO_PINK_CHASER -> {
                // Wind Chaser sports coupe: black roof vent + 4 round chrome coupe brow lamps (inner pair + outer pair)
                layer.fillRoundRect(ox(-6f), oy(-17f), (12 * sx).roundToInt(), (4 * sy).roundToInt(), 1, OPTION_B_INK_ARGB)
                for (lx in floatArrayOf(-11.0f, -3.8f, 3.8f, 11.0f)) {
                    layer.fillEllipse(ox(lx).toFloat(), oy(-9.5f).toFloat(), 2.4f * sx, 2.4f * sy, OPTION_B_INK_ARGB)
                    layer.fillEllipse(ox(lx).toFloat(), oy(-9.5f).toFloat(), 1.6f * sx, 1.6f * sy, OPTION_B_WHITE_HI)
                }
            }
            Hd2dHelmetStyle.TITANIUM_VISOR,
            Hd2dHelmetStyle.OVERDRIVE_BLUE_HELMET -> {
                layer.fillRect(ox(-3f), oy(-17f), (6 * sx).roundToInt(), (11 * sy).roundToInt(), OPTION_B_GOLD_HI)
                layer.fillDiamond(ox(0f), oy(-12f), (2.2f * sx).roundToInt().coerceAtLeast(2), (2.2f * sy).roundToInt().coerceAtLeast(2), OPTION_B_SILVER_HI)
            }
            Hd2dHelmetStyle.TIME_FORCE_PINK -> {
                layer.fillPolygon(
                    intArrayOf(ox(-8f), ox(0f), ox(8f), ox(0f)),
                    intArrayOf(oy(-11f), oy(-16f), oy(-11f), oy(-7f)),
                    OPTION_B_INK_ARGB,
                )
                layer.fillPolygon(
                    intArrayOf(ox(-6f), ox(0f), ox(6f), ox(0f)),
                    intArrayOf(oy(-11f), oy(-15f), oy(-11f), oy(-8f)),
                    OPTION_B_WHITE_HI,
                )
                layer.fillDiamond(ox(0f), oy(-11f), (2.0f * sx).roundToInt().coerceAtLeast(2), (2.0f * sy).roundToInt().coerceAtLeast(2), OPTION_B_SILVER_HI)
            }
            Hd2dHelmetStyle.PHANTOM_ELTARIAN -> {
                // Phantom Ranger: silver stealth brow cowling + crimson Power Ruby diamond on forehead
                layer.fillRoundRect(ox(-9f), oy(-15f), (18 * sx).roundToInt(), (5 * sy).roundToInt(), 1, OPTION_B_INK_ARGB)
                layer.fillRoundRect(ox(-8f), oy(-14f), (16 * sx).roundToInt(), (3 * sy).roundToInt(), 1, OPTION_B_SILVER_HI)
                layer.fillDiamond(ox(0f), oy(-12f), (2.4f * sx).roundToInt().coerceAtLeast(2), (2.4f * sy).roundToInt().coerceAtLeast(2), 0xFFDC2626.toInt())
            }
            Hd2dHelmetStyle.MAGNA_DEFENDER_TAURUS -> {
                // Magna Defender: symmetrical swept golden Taurus horns + emerald forehead crystal
                layer.fillPolygon(
                    intArrayOf(ox(-13f), ox(-8f), ox(-5f), ox(-9f)),
                    intArrayOf(oy(-17f), oy(-13f), oy(-10f), oy(-11f)),
                    pal.trimHighlight,
                )
                layer.fillPolygon(
                    intArrayOf(ox(13f), ox(8f), ox(5f), ox(9f)),
                    intArrayOf(oy(-17f), oy(-13f), oy(-10f), oy(-11f)),
                    pal.trimHighlight,
                )
                layer.fillDiamond(ox(0f), oy(-12f), (2.6f * sx).roundToInt().coerceAtLeast(2), (2.6f * sy).roundToInt().coerceAtLeast(2), 0xFF10B981.toInt())
            }
            else -> {
                layer.fillDiamond(ox(0f), oy(-10f), (4.0f * sx).roundToInt().coerceAtLeast(2), (3.0f * sy).roundToInt().coerceAtLeast(2), pal.trimHighlight)
            }
        }

        // 4. Symmetrical Visor
        val frameXs = intArrayOf(
            ox(-16f), ox(-7f), ox(0f), ox(7f), ox(16f),
            ox(15f), ox(6f), ox(0f), ox(-6f), ox(-15f),
        )
        val frameYs = intArrayOf(
            oy(-2.0f), oy(-4.5f), oy(-2.0f), oy(-4.5f), oy(-2.0f),
            oy(4.5f), oy(8.5f), oy(9.5f), oy(8.5f), oy(4.5f),
        )
        layer.fillPolygon(frameXs, frameYs, OPTION_B_INK_ARGB)

        val innerXs = intArrayOf(
            ox(-15f), ox(-6.8f), ox(0f), ox(6.8f), ox(15f),
            ox(14f), ox(5.5f), ox(0f), ox(-5.5f), ox(-14f),
        )
        val innerYs = intArrayOf(
            oy(-1.2f), oy(-3.4f), oy(-1.2f), oy(-3.4f), oy(-1.2f),
            oy(4.0f), oy(7.8f), oy(8.7f), oy(7.8f), oy(4.0f),
        )
        layer.fillPolygon(innerXs, innerYs, if (hasDinoTeeth) OPTION_B_SILVER_HI else pal.trimHighlight)

        val vXs = intArrayOf(
            ox(-12f), ox(-5f), ox(0f), ox(5f), ox(12f),
            ox(11f), ox(4.5f), ox(0f), ox(-4.5f), ox(-11f),
        )
        val vYs = intArrayOf(
            oy(0.0f), oy(-1.5f), oy(0.0f), oy(-1.5f), oy(0.0f),
            oy(3.8f), oy(6.8f), oy(7.5f), oy(6.8f), oy(3.8f),
        )
        layer.fillPolygon(vXs, vYs, pal.visorDark)

        // Unique Zord-matched chrome bumper grilles & bullbars around each Turbo Ranger visor
        when (spec.helmetStyle) {
            Hd2dHelmetStyle.TURBO_RED_LIGHTNING -> {
                // Horizontal sports-car chrome bumper bar across lower visor edge
                layer.drawLine(ox(-15f), oy(6.5f), ox(15f), oy(6.5f), OPTION_B_INK_ARGB, 3)
                layer.drawLine(ox(-14f), oy(6.5f), ox(14f), oy(6.5f), OPTION_B_SILVER_HI, 1)
            }
            Hd2dHelmetStyle.TURBO_BLUE_BLASTER -> {
                // Stepped chrome pickup-truck bullbar framing visor corners & cheeks
                layer.drawLine(ox(-15.5f), oy(-2.5f), ox(-15.5f), oy(6.0f), OPTION_B_SILVER_HI, 2)
                layer.drawLine(ox(15.5f), oy(-2.5f), ox(15.5f), oy(6.0f), OPTION_B_SILVER_HI, 2)
                layer.drawLine(ox(-15.5f), oy(6.0f), ox(-10.0f), oy(8.5f), OPTION_B_SILVER_HI, 2)
                layer.drawLine(ox(15.5f), oy(6.0f), ox(10.0f), oy(8.5f), OPTION_B_SILVER_HI, 2)
            }
            Hd2dHelmetStyle.TURBO_GREEN_THUNDER -> {
                // Iconic vertical Desert Thunder SUV chrome brush-guard bars framing the visor & lower faceplate
                layer.drawLine(ox(-7.0f), oy(-3.5f), ox(-7.0f), oy(17.0f), OPTION_B_INK_ARGB, 3)
                layer.drawLine(ox(-7.0f), oy(-3.5f), ox(-7.0f), oy(17.0f), OPTION_B_SILVER_HI, 1)
                layer.drawLine(ox(7.0f), oy(-3.5f), ox(7.0f), oy(17.0f), OPTION_B_INK_ARGB, 3)
                layer.drawLine(ox(7.0f), oy(-3.5f), ox(7.0f), oy(17.0f), OPTION_B_SILVER_HI, 1)
                layer.drawLine(ox(-7.0f), oy(17.0f), ox(7.0f), oy(17.0f), OPTION_B_SILVER_HI, 1)
            }
            Hd2dHelmetStyle.TURBO_YELLOW_STAR -> {
                // Curved chrome Dune Star A-frame cheek bullbar brackets
                layer.drawLine(ox(-15.5f), oy(-2.0f), ox(-11.5f), oy(8.5f), OPTION_B_SILVER_HI, 2)
                layer.drawLine(ox(15.5f), oy(-2.0f), ox(11.5f), oy(8.5f), OPTION_B_SILVER_HI, 2)
            }
            Hd2dHelmetStyle.TURBO_PINK_CHASER -> {
                // Smooth curving Wind Chaser V-dip coupe chrome trim above/below visor
                layer.drawLine(ox(-13f), oy(-3.2f), ox(0f), oy(-0.8f), OPTION_B_SILVER_HI, 2)
                layer.drawLine(ox(0f), oy(-0.8f), ox(13f), oy(-3.2f), OPTION_B_SILVER_HI, 2)
            }
            else -> {}
        }

        // Shuriken / Crown Visor Override for Green Samurai
        if (spec.helmetStyle == Hd2dHelmetStyle.NINJA_SAMURAI) {
            if (spec.suitFormId == "suit_ninja_green_super_samurai") {
                val crownXs = intArrayOf(
                    ox(-12f), ox(-9f), ox(-6f), ox(-3f), ox(0f), ox(3f), ox(6f), ox(9f), ox(12f),
                    ox(11f), ox(0f), ox(-11f),
                )
                val crownYs = intArrayOf(
                    oy(0f), oy(-4f), oy(-1f), oy(-5f), oy(-1f), oy(-5f), oy(-1f), oy(-4f), oy(0f),
                    oy(6f), oy(7.5f), oy(6f),
                )
                layer.fillPolygon(crownXs, crownYs, pal.visorDark)
                for (i in 0 until crownXs.size - 1) {
                    layer.drawLine(crownXs[i], crownYs[i], crownXs[i + 1], crownYs[i + 1], OPTION_B_GOLD_HI, 1)
                }
            } else {
                layer.fillPolygon(
                    intArrayOf(ox(0f), ox(9f), ox(0f), ox(-9f)),
                    intArrayOf(oy(-4f), oy(3f), oy(8f), oy(3f)),
                    pal.visorDark,
                )
                layer.drawLine(ox(0f), oy(-4f), ox(9f), oy(3f), OPTION_B_GOLD_HI, 1)
                layer.drawLine(ox(9f), oy(3f), ox(0f), oy(8f), OPTION_B_GOLD_HI, 1)
                layer.drawLine(ox(0f), oy(8f), ox(-9f), oy(3f), OPTION_B_GOLD_HI, 1)
                layer.drawLine(ox(-9f), oy(3f), ox(0f), oy(-4f), OPTION_B_GOLD_HI, 1)
            }
        }

        // Visor glint reflection
        val gx = ox(2f) + glintShift
        val slashXs = intArrayOf(gx - (1.5f * sx).roundToInt(), gx + (3.8f * sx).roundToInt(), gx + (1.8f * sx).roundToInt(), gx - (3.5f * sx).roundToInt())
        val slashYs = intArrayOf(oy(0.2f), oy(-0.5f), oy(6.2f), oy(6.8f))
        layer.fillPolygon(slashXs, slashYs, OPTION_B_CYAN_MID)
        layer.drawLine(gx + (1.5f * sx).roundToInt(), oy(0.2f), gx - (0.5f * sx).roundToInt(), oy(5.8f), OPTION_B_CYAN_BRIGHT, 2)

        // 5. Lower Face & Symmetrical Mouthplate
        val isAlienCloth = spec.helmetStyle == Hd2dHelmetStyle.ALIEN_WHITE_CRANE ||
            spec.helmetStyle == Hd2dHelmetStyle.ALIEN_RED_APE ||
            spec.helmetStyle == Hd2dHelmetStyle.ALIEN_BLUE_WOLF ||
            spec.helmetStyle == Hd2dHelmetStyle.ALIEN_YELLOW_BEAR ||
            spec.helmetStyle == Hd2dHelmetStyle.ALIEN_BLACK_FROG
        val isNinjaOrNinjor = spec.helmetStyle == Hd2dHelmetStyle.NINJOR_TEMPLE ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_HAWK ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_WATER_DOLPHIN ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_LION ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_BEETLE ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_THUNDER_CRIMSON_BEETLE ||
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_SAMURAI
        val hasLipsPlate = hasSilverMouthplateWithLips(spec.helmetStyle)
        val isCenturion = spec.helmetStyle == Hd2dHelmetStyle.CENTURION_VISOR
        val isAstroSpace = spec.helmetStyle in setOf(
            Hd2dHelmetStyle.ASTRO_SPACE,
            Hd2dHelmetStyle.ASTRO_RED_VISOR,
            Hd2dHelmetStyle.ASTRO_LUNAR,
            Hd2dHelmetStyle.ASTRO_YELLOW,
            Hd2dHelmetStyle.ASTRO_PINK,
            Hd2dHelmetStyle.ASTRO_SILVER,
        )

        val mHi: Int
        val mMid: Int
        val mShade: Int
        when {
            isAlienCloth -> {
                val darkWrap = spec.helmetStyle == Hd2dHelmetStyle.ALIEN_WHITE_CRANE
                mHi = if (darkWrap) 0xFF2D3748.toInt() else OPTION_B_WHITE_HI
                mMid = if (darkWrap) 0xFF1A202C.toInt() else OPTION_B_WHITE_MID
                mShade = if (darkWrap) 0xFF0E131B.toInt() else OPTION_B_WHITE_SHADE
            }
            hasLipsPlate || isCenturion || isAstroSpace -> {
                mHi = pal.mouthHi
                mMid = pal.mouthMid
                mShade = pal.mouthShadow
            }
            isThunderRanger(spec) -> {
                mHi = pal.highlight
                mMid = pal.base
                mShade = pal.deepShadow
            }
            isNinjaOrNinjor -> {
                mHi = pal.trimHighlight
                mMid = pal.trim
                mShade = pal.deepShadow
            }
            else -> {
                mHi = pal.highlight
                mMid = pal.base
                mShade = pal.midShadow
            }
        }

        val mouthXs = intArrayOf(ox(-7.5f), ox(-6.0f), ox(0.0f), ox(6.0f), ox(7.5f))
        val mouthYs = intArrayOf(oy(9.5f), oy(16.5f), oy(18.2f), oy(16.5f), oy(9.5f))
        if (hasLipsPlate || isCenturion || isAstroSpace || isAlienCloth || isNinjaOrNinjor) {
            val mouthBorderXs = intArrayOf(ox(-8.5f), ox(-6.8f), ox(0.0f), ox(6.8f), ox(8.5f))
            val mouthBorderYs = intArrayOf(oy(8.8f), oy(17.2f), oy(19.2f), oy(17.2f), oy(8.8f))
            layer.fillPolygon(mouthBorderXs, mouthBorderYs, OPTION_B_INK_ARGB)
        }
        layer.fillPolygon(mouthXs, mouthYs, mMid)
        layer.fillPolygon(
            intArrayOf(ox(0.0f), ox(6.0f), ox(7.5f)),
            intArrayOf(oy(9.5f), oy(16.5f), oy(9.5f)),
            mHi,
        )
        layer.fillPolygon(
            intArrayOf(ox(-7.5f), ox(-6.0f), ox(0.0f)),
            intArrayOf(oy(9.5f), oy(16.5f), oy(9.5f)),
            mShade,
        )

        when {
            hasLipsPlate -> {
                layer.drawLine(ox(-4.5f), oy(13.5f), ox(4.5f), oy(13.5f), OPTION_B_INK_ARGB, 1)
                layer.drawLine(ox(-3.5f), oy(12.5f), ox(3.5f), oy(12.5f), mShade, 1)
                layer.drawLine(ox(-3.0f), oy(14.8f), ox(3.0f), oy(14.8f), OPTION_B_WHITE_HI, 1)
                layer.drawLine(ox(-2.0f), oy(16.2f), ox(2.0f), oy(16.2f), mShade, 1)
            }
            isCenturion -> {
                layer.drawLine(ox(-4.0f), oy(11.5f), ox(-4.0f), oy(16.5f), OPTION_B_INK_ARGB, 1)
                layer.drawLine(ox(0.0f), oy(11.5f), ox(0.0f), oy(17.5f), OPTION_B_INK_ARGB, 1)
                layer.drawLine(ox(4.0f), oy(11.5f), ox(4.0f), oy(16.5f), OPTION_B_INK_ARGB, 1)
            }
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_THUNDER_CRIMSON_BEETLE -> {
                layer.drawLine(ox(0.0f), oy(10.0f), ox(0.0f), oy(18.0f), OPTION_B_WHITE_HI, 1)
                layer.drawLine(ox(-5.0f), oy(13.5f), ox(-2.0f), oy(14.5f), OPTION_B_GOLD_HI, 1)
                layer.drawLine(ox(2.0f), oy(14.5f), ox(5.0f), oy(13.5f), OPTION_B_GOLD_HI, 1)
            }
            spec.helmetStyle == Hd2dHelmetStyle.NINJA_BEETLE -> {
                layer.drawLine(ox(-4.0f), oy(14.5f), ox(0.0f), oy(16.0f), OPTION_B_WHITE_HI, 1)
                layer.drawLine(ox(0.0f), oy(16.0f), ox(4.0f), oy(14.5f), OPTION_B_WHITE_HI, 1)
                layer.drawLine(ox(-5.0f), oy(13.0f), ox(-2.0f), oy(13.5f), OPTION_B_GOLD_HI, 1)
                layer.drawLine(ox(2.0f), oy(13.5f), ox(5.0f), oy(13.0f), OPTION_B_GOLD_HI, 1)
            }
        }

        // 6. Symmetrical Ear Communicator Discs / Core Turbo Silver Spoked Wheel Ear Covers
        if (isCoreTurboHelmet(spec.helmetStyle)) {
            drawTurboSilverWheelEar(layer, ox(-18.8f).toFloat(), oy(2.0f).toFloat(), 3.6f * sx, 4.8f * sy, fullWheel = true)
            drawTurboSilverWheelEar(layer, ox(18.8f).toFloat(), oy(2.0f).toFloat(), 3.6f * sx, 4.8f * sy, fullWheel = true)
        } else {
            layer.fillEllipse(ox(-18.5f).toFloat(), oy(2.5f).toFloat(), 2.8f * sx, 2.8f * sy, pal.trim)
            layer.fillEllipse(ox(18.5f).toFloat(), oy(2.5f).toFloat(), 2.8f * sx, 2.8f * sy, pal.trimHighlight)
        }
    }

    private fun isCoreTurboHelmet(style: Hd2dHelmetStyle): Boolean =
        style == Hd2dHelmetStyle.TURBO_RED_LIGHTNING ||
            style == Hd2dHelmetStyle.TURBO_BLUE_BLASTER ||
            style == Hd2dHelmetStyle.TURBO_GREEN_THUNDER ||
            style == Hd2dHelmetStyle.TURBO_YELLOW_STAR ||
            style == Hd2dHelmetStyle.TURBO_PINK_CHASER

    private fun drawTurboSilverWheelEar(
        layer: OptionBPixelCanvas,
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        fullWheel: Boolean,
    ) {
        layer.fillEllipse(cx, cy, rx + 0.9f, ry + 0.9f, OPTION_B_INK_ARGB)
        layer.fillEllipse(cx, cy, rx, ry, OPTION_B_SILVER_HI)
        layer.fillEllipse(cx + rx * 0.1f, cy + ry * 0.15f, rx * 0.85f, ry * 0.85f, OPTION_B_SILVER_MID)
        if (fullWheel) {
            layer.fillEllipse(cx, cy, rx * 0.62f, ry * 0.62f, OPTION_B_INK_ARGB)
            val ix = cx.roundToInt()
            val iy = cy.roundToInt()
            val srX = (rx * 0.56f).roundToInt().coerceAtLeast(1)
            val srY = (ry * 0.56f).roundToInt().coerceAtLeast(1)
            layer.drawLine(ix - srX, iy, ix + srX, iy, OPTION_B_WHITE_HI, 1)
            layer.drawLine(ix, iy - srY, ix, iy + srY, OPTION_B_WHITE_HI, 1)
            layer.drawLine(ix - (srX * 0.7f).roundToInt(), iy - (srY * 0.7f).roundToInt(), ix + (srX * 0.7f).roundToInt(), iy + (srY * 0.7f).roundToInt(), OPTION_B_SILVER_HI, 1)
            layer.drawLine(ix - (srX * 0.7f).roundToInt(), iy + (srY * 0.7f).roundToInt(), ix + (srX * 0.7f).roundToInt(), iy - (srY * 0.7f).roundToInt(), OPTION_B_SILVER_HI, 1)
            layer.fillEllipse(cx, cy, (rx * 0.24f).coerceAtLeast(1f), (ry * 0.24f).coerceAtLeast(1f), OPTION_B_WHITE_HI)
        }
    }

    private fun drawOptionBSignatureWeaponLayer(
        layer: OptionBPixelCanvas,
        handX: Int,
        handY: Int,
        weaponStyle: Hd2dWeaponStyle,
        pal: OptionBPackedPalette,
        isAttacking: Boolean,
        weaponSwingStep: Int,
        isDefeat: Boolean,
    ) {
        if (isDefeat) return
        val swingDx = if (isAttacking) (weaponSwingStep * 4).coerceIn(-6, 10) else 0
        val swingDy = if (isAttacking) (weaponSwingStep * 3).coerceIn(-8, 6) else 0
        val tipX = (handX - 10 + swingDx).coerceIn(4, 90)
        val tipY = (handY - 18 + swingDy).coerceIn(8, 86)
        layer.drawLine(handX, handY, tipX, tipY, OPTION_B_SILVER_MID, 3)
        layer.drawLine(handX, handY - 1, tipX, tipY - 1, OPTION_B_WHITE_HI, 1)
        layer.fillRect(handX - 2, handY - 2, 5, 4, pal.trim)
    }
}

