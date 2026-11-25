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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.model.RangerDef
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import kotlinx.coroutines.launch
import kotlin.math.min

/**
 * Draws an approved **Option B — Classic 90s Arcade Chibi** Ranger sprite on a standardized
 * 28x30 virtual pixel sprite-sheet grid (~2-head chibi proportions: oversized bold-outlined
 * helmet ~46% height with electric-cyan arcade visor slash, compact torso ~24% with crisp
 * season chest emblem, and chunky cuffed arcade gloves & wide-stance boots ~30%).
 *
 * Driven by [RangerAnimationCatalog] across all 11 [RangerAnimCategory] sequences with
 * individualized per-Ranger stances, flourishes, weapon choreography, and decoupled pixel VFX.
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

    val breathFrame = if (idleWave >= 0.5f) 1 else 0
    val flutterFrame = ((idleWave * 3f).toInt()).coerceIn(0, 2)

    // 28x30 Option B chibi cell scaled so total world footprint matches existing arena/UI slots cleanly
    val cell = 2.95f * scale * (if (effectiveHit) 1.05f else 1f)
    val gridW = 28f * cell
    val gridH = 30f * cell

    val origin = Offset(
        x = center.x - gridW * 0.48f + frame.bodyOffsetX * cell,
        y = center.y - gridH * 0.54f + frame.bodyOffsetY * cell,
    )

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
                        effectiveVictory -> 0.52f
                        effectiveSelected || effectiveAttacking -> 0.44f
                        effectiveGuard -> 0.36f
                        else -> 0.25f
                    },
                ),
                basePalette.bloomAccent.copy(alpha = if (effectiveDefeat) 0.03f else 0.10f),
                Color.Transparent,
            ),
            center = Offset(center.x, center.y - 4f * scale),
            radius = bloomRadius,
        ),
        radius = bloomRadius,
        center = Offset(center.x, center.y - 4f * scale),
    )

    val palette = when {
        effectiveHit -> basePalette.copy(
            highlight = Color.White,
            base = Color(0xFFFFF8E1),
            midShadow = Color(0xFFFFE082),
            deepShadow = Color(0xFFFFB300),
            trim = Color.White,
            trimHighlight = Color.White,
        )
        effectiveDefeat -> basePalette.copy(
            highlight = basePalette.midShadow,
            base = basePalette.deepShadow,
            midShadow = basePalette.deepShadow,
            trim = basePalette.mouthShadow,
            trimHighlight = basePalette.mouthShadow,
        )
        else -> basePalette
    }

    fun px(x: Int, y: Int, color: Color) {
        if (x in -5..33 && y in -5..33) {
            drawRect(
                color = color,
                topLeft = Offset(origin.x + x * cell, origin.y + y * cell),
                size = Size(cell + 0.38f, cell + 0.38f),
            )
        }
    }

    fun run(xStart: Int, xEnd: Int, y: Int, color: Color) {
        for (x in xStart..xEnd) px(x, y, color)
    }

    val bob = if (effectiveDefeat) 1 else if (frame.bodyOffsetY > 0.55f) 1 else 0
    val lean = frame.torsoLeanPx
    val headShiftX = lean + frame.headTiltPx

    // --- A. Flowing Pixel Cape / Ninja Scarf (behind chibi body) ---
    when (spec.capeStyle) {
        Hd2dCapeStyle.NINJA_SCARF -> {
            val waveY = flutterFrame - 1
            run(2, 7, 13 + bob + waveY, palette.outline)
            run(3, 8, 14 + bob + waveY, Color.White)
            run(2, 7, 15 + bob + waveY, palette.mouthShadow)
            px(1, 15 + bob + waveY, Color.White)
        }
        Hd2dCapeStyle.MYSTIC_CAPE, Hd2dCapeStyle.SOLARIS_CAPE -> {
            val capeCol = if (spec.capeStyle == Hd2dCapeStyle.SOLARIS_CAPE) palette.trim else MorphinGold
            val capeHi = if (spec.capeStyle == Hd2dCapeStyle.SOLARIS_CAPE) palette.highlight else Color(0xFFFFF59D)
            val tailShift = flutterFrame
            for (row in 13..25) {
                val leftEdge = (7 - (row - 13) / 3 - (if (row > 19) tailShift else 0)).coerceAtLeast(1)
                val rightEdge = (10 - (row - 13) / 5).coerceAtLeast(leftEdge + 2)
                px(leftEdge - 1, row + bob / 2, palette.outline)
                run(leftEdge, rightEdge, row + bob / 2, if (row % 3 == 0) capeHi else capeCol)
            }
        }
        Hd2dCapeStyle.NONE -> {}
    }

    // --- B. Option B Chunky Wide-Stance Chibi Legs & Oversized Cuffed Boots (rows 21..29) ---
    val stride = frame.legStridePx
    val backBootX = (6 - (stride / 2)).coerceIn(4, 8)
    // Back leg + chunky white cuffed boot with heavy dark outline
    run(backBootX + 2, backBootX + 5, 21 + bob, palette.midShadow)
    px(backBootX + 1, 21 + bob, palette.outline)
    run(backBootX + 1, backBootX + 5, 22, palette.outline)
    run(backBootX + 2, backBootX + 5, 22, palette.trim)
    run(backBootX + 1, backBootX + 5, 23, Color.White)
    px(backBootX, 23, palette.outline)
    px(backBootX + 6, 23, palette.outline)
    run(backBootX + 1, backBootX + 5, 24, Color.White)
    px(backBootX, 24, palette.outline)
    px(backBootX + 6, 24, palette.outline)
    run(backBootX, backBootX + 5, 25, palette.mouthShadow)
    px(backBootX - 1, 25, palette.outline)
    px(backBootX + 6, 25, palette.outline)
    run(backBootX - 1, backBootX + 6, 26, Color.White)
    px(backBootX - 2, 26, palette.outline)
    px(backBootX + 7, 26, palette.outline)
    run(backBootX - 1, backBootX + 6, 27, palette.mouthShadow)
    run(backBootX - 2, backBootX + 7, 28, palette.outline)

    // Front leg + chunky oversized cuffed arcade boot
    val frontBootX = (14 + stride).coerceIn(13, 18)
    run(frontBootX, frontBootX + 3, 21 + bob, palette.base)
    px(frontBootX + 4, 21 + bob, palette.outline)
    run(frontBootX, frontBootX + 4, 22, palette.trim)
    px(frontBootX - 1, 22, palette.outline)
    px(frontBootX + 5, 22, palette.outline)
    run(frontBootX, frontBootX + 4, 23, Color.White)
    px(frontBootX - 1, 23, palette.outline)
    px(frontBootX + 5, 23, palette.outline)
    run(frontBootX, frontBootX + 4, 24, Color.White)
    px(frontBootX - 1, 24, palette.outline)
    px(frontBootX + 5, 24, palette.outline)
    run(frontBootX, frontBootX + 5, 25, palette.mouthShadow)
    px(frontBootX - 1, 25, palette.outline)
    px(frontBootX + 6, 25, palette.outline)
    run(frontBootX, frontBootX + 6, 26, Color.White)
    px(frontBootX - 1, 26, palette.outline)
    px(frontBootX + 7, 26, palette.outline)
    run(frontBootX, frontBootX + 6, 27, palette.mouthShadow)
    run(frontBootX - 1, frontBootX + 7, 28, palette.outline)

    // --- C. Compact Sturdy Chibi Torso & High-Contrast Season Chest Armor (rows 13..21) ---
    val tx = 9 + lean
    for (row in 13..20) {
        val l = if (row <= 16) tx else tx + 1
        val r = if (row <= 16) tx + 9 else tx + 8
        px(l - 1, row + bob, palette.outline)
        px(r + 1, row + bob, palette.outline)
        for (x in l..r) {
            val col = when {
                x == l -> palette.midShadow
                x == r -> palette.highlight
                else -> palette.base
            }
            px(x, row + bob, col)
        }
    }

    // Chest Emblem Pixels tailored per Ranger Season (centered at cx = tx + 4..5)
    val cx = tx + 4
    when (spec.chestStyle) {
        Hd2dChestStyle.MMPR_DIAMOND -> {
            // Iconic bold MMPR white chest diamonds
            run(cx, cx + 1, 14 + bob, Color.White)
            run(cx - 1, cx + 2, 15 + bob, Color.White)
            run(cx - 2, cx + 3, 16 + bob, Color.White)
            run(cx - 1, cx + 2, 17 + bob, Color.White)
            run(cx, cx + 1, 18 + bob, Color.White)
        }
        Hd2dChestStyle.DRAGON_SHIELD -> {
            run(tx - 1, tx + 10, 13 + bob, Color(0xFFFFF59D))
            run(tx - 1, tx + 10, 14 + bob, MorphinGold)
            run(tx, tx + 9, 15 + bob, MorphinGold)
            run(tx + 1, tx + 8, 16 + bob, Color(0xFFB8860B))
            run(tx + 2, tx + 7, 17 + bob, MorphinGold)
            run(tx + 3, tx + 6, 18 + bob, Color(0xFFFFF59D))
        }
        Hd2dChestStyle.DINO_CHEVRON -> {
            run(tx + 1, tx + 8, 14 + bob, palette.trim)
            run(tx + 2, tx + 7, 15 + bob, Color.White)
            run(tx + 3, tx + 6, 16 + bob, palette.trim)
            run(cx, cx + 1, 17 + bob, palette.trimHighlight)
        }
        Hd2dChestStyle.SPD_BADGE -> {
            run(tx + 1, tx + 3, 14 + bob, Color.Black)
            run(tx + 1, tx + 3, 15 + bob, Color.Black)
            run(tx + 1, tx + 3, 16 + bob, Color.Black)
            run(tx + 6, tx + 8, 14 + bob, Color.White)
            px(tx + 7, 15 + bob, CyberCyan)
            run(tx + 6, tx + 8, 16 + bob, Color.White)
        }
        Hd2dChestStyle.SHADOW_CHEST -> {
            run(tx + 1, tx + 8, 14 + bob, CyberCyan)
            run(tx + 2, tx + 7, 15 + bob, Color(0xFF0A1424))
            run(cx, cx + 1, 15 + bob, MorphinGold)
            run(tx + 2, tx + 7, 16 + bob, CyberCyan)
        }
        Hd2dChestStyle.NINJA_SASH -> {
            run(tx + 1, tx + 2, 14 + bob, MorphinGold)
            run(tx + 2, tx + 3, 15 + bob, MorphinGold)
            run(tx + 3, tx + 5, 16 + bob, Color.White)
            run(tx + 5, tx + 6, 17 + bob, MorphinGold)
            px(tx + 7, 18 + bob, MorphinGold)
        }
        Hd2dChestStyle.MYSTIC_RUNE -> {
            run(tx + 2, tx + 7, 14 + bob, MorphinGold)
            run(cx, cx + 1, 15 + bob, Color(0xFFFFF59D))
            run(tx + 3, tx + 6, 16 + bob, MorphinGold)
            run(cx, cx + 1, 17 + bob, MorphinGold)
        }
        Hd2dChestStyle.SOLARIS_PLATE -> {
            run(tx, tx + 9, 13 + bob, Color(0xFFFFF59D))
            run(tx + 1, tx + 8, 14 + bob, palette.trim)
            run(tx + 2, tx + 7, 15 + bob, MorphinGold)
            run(tx + 1, tx + 8, 16 + bob, palette.trim)
            run(tx + 2, tx + 7, 17 + bob, Color(0xFFFFF59D))
        }
        Hd2dChestStyle.IN_SPACE_STRIPES -> {
            val blocks = listOf(RangerCrimson, Color.Black, Color(0xFF2196F3), Color(0xFFFFD54F), Color(0xFFF06292))
            run(tx + 2, tx + 6, 14 + bob, Color.White)
            blocks.forEachIndexed { idx, col ->
                px(tx + 2 + idx, 15 + bob, col)
                px(tx + 2 + idx, 16 + bob, col)
            }
        }
        Hd2dChestStyle.NINJOR_ARMOR -> {
            run(tx - 1, tx + 1, 13 + bob, palette.trim)
            run(tx + 8, tx + 10, 13 + bob, palette.trim)
            run(tx, tx + 9, 14 + bob, MorphinGold)
            run(tx + 2, tx + 7, 15 + bob, palette.trim)
            run(cx, cx + 1, 15 + bob, Color(0xFFFFF59D))
            run(tx + 2, tx + 7, 16 + bob, MorphinGold)
            px(cx, 17 + bob, CyberCyan)
        }
        Hd2dChestStyle.WHITE_TIGER_SHIELD -> {
            run(tx - 1, tx + 10, 13 + bob, MorphinGold)
            run(tx - 1, tx + 10, 14 + bob, Color(0xFF1A1E28))
            run(tx, tx + 9, 15 + bob, MorphinGold)
            run(tx + 1, tx + 8, 16 + bob, Color(0xFF1A1E28))
            run(tx + 2, tx + 7, 17 + bob, MorphinGold)
            run(cx, cx + 1, 15 + bob, Color(0xFFFFF59D))
            run(cx, cx + 1, 16 + bob, Color(0xFFFFF59D))
        }
        Hd2dChestStyle.SAMURAI_SHIELD -> {
            run(tx - 1, tx + 10, 13 + bob, Color(0xFFFFF59D))
            run(tx, tx + 9, 14 + bob, MorphinGold)
            run(tx + 1, tx + 8, 15 + bob, Color(0xFF1B5E20))
            run(tx + 2, tx + 7, 16 + bob, MorphinGold)
            run(tx + 3, tx + 6, 17 + bob, Color(0xFF69F0AE))
        }
        Hd2dChestStyle.SILVER_SPACE_ARMOR -> {
            run(tx, tx + 9, 13 + bob, MorphinGold)
            run(tx + 1, tx + 8, 14 + bob, Color.White)
            run(tx + 2, tx + 7, 15 + bob, Color(0xFF141822))
            run(cx, cx + 1, 15 + bob, CyberCyan)
            run(tx + 2, tx + 7, 16 + bob, MorphinGold)
            run(tx + 3, tx + 6, 17 + bob, Color.White)
        }
        Hd2dChestStyle.AQUITIAN_SHINOBI -> {
            val wrapCol = if (spec.rangerId == "alien_white") Color(0xFF1A202C) else Color.White
            run(tx + 1, tx + 8, 14 + bob, wrapCol)
            run(tx + 2, tx + 7, 15 + bob, wrapCol)
            run(cx, cx + 1, 15 + bob, MorphinGold)
            run(tx + 2, tx + 7, 16 + bob, wrapCol)
            run(tx + 3, tx + 6, 17 + bob, MorphinGold)
        }
        Hd2dChestStyle.JUNGLE_WOLF_GI -> {
            run(tx, tx + 9, 13 + bob, Color.White)
            run(tx + 2, tx + 7, 14 + bob, palette.deepShadow)
            run(tx + 1, tx + 8, 15 + bob, Color.White)
            run(cx, cx + 1, 15 + bob, Color(0xFFD8B4FE))
            run(tx + 2, tx + 7, 16 + bob, Color.Black)
            run(tx + 1, tx + 8, 17 + bob, palette.highlight)
        }
        Hd2dChestStyle.ZEO_KING_SHIELD -> {
            run(tx, tx + 9, 13 + bob, MorphinGold)
            run(tx + 1, tx + 8, 14 + bob, Color(0xFFFFF59D))
            run(tx + 2, tx + 7, 15 + bob, MorphinGold)
            run(cx, cx + 1, 15 + bob, Color.White)
            run(tx + 1, tx + 8, 16 + bob, MorphinGold)
            run(tx + 2, tx + 7, 17 + bob, Color(0xFFFFF59D))
        }
    }

    // White Morpher Belt + Gleaming Gold Buckle (rows 19..20)
    run(tx + 1, tx + 8, 19 + bob, if (spec.isMetallic) Color(0xFFE0F7FA) else Color.White)
    run(cx - 1, cx + 2, 19 + bob, MorphinGold)
    run(cx, cx + 1, 19 + bob, Color(0xFFFFF59D))
    run(tx + 1, tx + 8, 20 + bob, palette.outline)

    // Alternate Suit Form Structural Overlays (Dragon Cuffs, Super Dino Spikes, SWAT Vest, Spirit Auras)
    if (spec.hasDragonArmorCuffs) {
        run(tx + 9, tx + 10, 14 + bob, MorphinGold)
        px(tx, 18 + bob, MorphinGold)
        px(tx, 19 + bob, Color(0xFF00E676))
    }
    if (spec.hasShoulderSpikes) {
        px(tx - 2, 11 + bob, Color(0xFFFF6E40))
        px(tx - 1, 12 + bob, MorphinGold)
        px(tx - 2, 13 + bob, Color(0xFF141822))
        px(tx + 11, 11 + bob, Color(0xFFFF6E40))
        px(tx + 10, 12 + bob, MorphinGold)
        px(tx + 10, 13 + bob, Color(0xFF141822))
        px(tx + 2, 15 + bob, Color(0xFFFF6E40))
        px(tx + 7, 15 + bob, Color(0xFFFF6E40))
    }
    if (spec.hasSwatTacticalVest) {
        run(tx, tx + 9, 13 + bob, Color(0xFF263238))
        run(tx + 1, tx + 8, 14 + bob, Color(0xFF37474F))
        run(tx + 1, tx + 8, 15 + bob, Color(0xFF263238))
        run(tx + 2, tx + 7, 16 + bob, Color(0xFF37474F))
        px(tx + 2, 14 + bob, MorphinGold)
        px(tx + 7, 14 + bob, Color(0xFF69F0AE))
        px(cx, 15 + bob, MorphinGold)
        px(tx - 1, 11 + bob, Color(0xFF69F0AE))
        px(tx - 1, 12 + bob, Color(0xFF90A4AE))
    }
    if (spec.hasWolfSpiritAura) {
        run(tx, tx + 9, 13 + bob, Color.White)
        run(tx + 1, tx + 8, 14 + bob, Color(0xFF7C3AED))
        px(3, 14 + bob + breathFrame, Color(0xFFC084FC))
        px(24, 12 + bob - breathFrame, Color(0xFFE9D5FF))
    }
    if (spec.hasSovereignAura) {
        px(tx - 2, 12 + bob, CyberCyan)
        px(tx - 1, 12 + bob, Color(0xFFFFF59D))
        px(tx + 11, 12 + bob, CyberCyan)
        px(tx + 10, 12 + bob, Color(0xFFFFF59D))
        px(3, 10 + bob + breathFrame, Color(0xFFFFF59D))
        px(24, 12 + bob - breathFrame, CyberCyan)
    }
    if (spec.isMetallic) {
        px(tx + 2, 14 + bob, Color.White)
        px(tx + 7, 15 + bob, Color.White)
        px(4, 8 + bob + breathFrame, Color.White)
        px(23, 15 + bob - breathFrame, Color(0xFFFFF59D))
    }

    // --- Back Chunky Cuffed Arcade Guard Arm ---
    val bx = (tx - 3 + frame.backArmDx).coerceIn(3, 11)
    val by = (15 + bob + frame.backArmDy).coerceIn(10, 21)
    run(bx, bx + 2, by - 1, if (spec.hasDragonArmorCuffs || spec.hasWhiteTigerTrim) MorphinGold else palette.midShadow)
    px(bx - 1, by, palette.outline)
    px(bx + 3, by, palette.outline)
    run(bx, bx + 2, by, Color.White)
    run(bx, bx + 2, by + 1, Color.White)
    px(bx - 1, by + 1, palette.outline)
    px(bx + 3, by + 1, palette.outline)
    run(bx, bx + 2, by + 2, palette.outline)

    // --- D. Option B Oversized Sculpted Chibi Helmet (rows 1..13, ~46% of sprite height!) ---
    val hx = 7 + headShiftX
    // Heavy Bold Ink-Black Chibi Helmet Outline (rows 2..13)
    run(hx + 3, hx + 10, 2 + bob, palette.outline)
    run(hx + 1, hx + 12, 3 + bob, palette.outline)
    for (row in 4..11) {
        val leftRim = if (row == 4 || row == 11) hx else hx - 1
        val rightRim = if (row == 4 || row == 11) hx + 13 else hx + 14
        px(leftRim, row + bob, palette.outline)
        px(rightRim, row + bob, palette.outline)
    }
    run(hx + 1, hx + 12, 12 + bob, palette.outline)
    run(hx + 3, hx + 10, 13 + bob, palette.outline)

    // 3-Step Vibrant 90s Arcade Cel-Shaded Helmet Dome
    run(hx + 3, hx + 10, 3 + bob, palette.highlight)
    run(hx + 1, hx + 12, 4 + bob, palette.highlight)
    run(hx, hx + 13, 5 + bob, palette.highlight)
    run(hx, hx + 13, 6 + bob, palette.base)
    run(hx, hx + 13, 7 + bob, palette.base)
    run(hx, hx + 13, 8 + bob, palette.base)
    run(hx, hx + 13, 9 + bob, palette.midShadow)
    run(hx, hx + 13, 10 + bob, palette.midShadow)
    run(hx + 1, hx + 12, 11 + bob, palette.deepShadow)
    run(hx + 3, hx + 10, 12 + bob, palette.deepShadow)
    // Specular arcade dome sheen on upper-left brow
    run(hx + 2, hx + 5, 4 + bob, Color.White.copy(alpha = 0.55f))
    px(hx + 2, 5 + bob, Color.White.copy(alpha = 0.45f))

    // Bold Helmet Style Signature Details (scaled for Option B oversized chibi helmet!)
    when (spec.helmetStyle) {
        Hd2dHelmetStyle.TYRANNO_CROWN -> {
            // Iconic MMPR Red white Tyranno teeth & brow ridge
            run(hx + 4, hx + 11, 5 + bob, Color.White)
            px(hx + 6, 4 + bob, Color.White)
            px(hx + 9, 4 + bob, Color.White)
            px(hx + 5, 6 + bob, Color.White)
            px(hx + 10, 6 + bob, Color.White)
        }
        Hd2dHelmetStyle.SPD_SHADOW -> {
            // Tall pointed canine ears
            px(hx + 3, 0 + bob, palette.outline)
            run(hx + 2, hx + 4, 1 + bob, palette.highlight)
            run(hx + 2, hx + 4, 2 + bob, palette.base)
            px(hx + 9, 0 + bob, palette.outline)
            run(hx + 8, hx + 10, 1 + bob, palette.highlight)
            run(hx + 8, hx + 10, 2 + bob, palette.base)
        }
        Hd2dHelmetStyle.NINJA_BEETLE -> {
            px(hx + 7, 0 + bob, MorphinGold)
            run(hx + 7, hx + 10, 1 + bob, Color(0xFFFFF59D))
            run(hx + 6, hx + 11, 2 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.NINJA_THUNDER_CRIMSON_BEETLE -> {
            px(hx + 8, 0 + bob, MorphinGold)
            run(hx + 7, hx + 10, 1 + bob, Color(0xFFFFF59D))
            run(hx + 6, hx + 11, 2 + bob, MorphinGold)
            run(hx + 6, hx + 10, 3 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.NINJA_WATER_DOLPHIN -> {
            run(hx + 6, hx + 8, 1 + bob, CyberCyan)
            run(hx + 5, hx + 10, 2 + bob, Color.White)
            run(hx + 5, hx + 10, 5 + bob, CyberCyan)
        }
        Hd2dHelmetStyle.DRAGON_CREST -> {
            run(hx + 5, hx + 11, 4 + bob, MorphinGold)
            run(hx + 6, hx + 10, 5 + bob, Color(0xFFFFF59D))
            px(hx + 8, 5 + bob, Color(0xFF00E676))
        }
        Hd2dHelmetStyle.SOLARIS_SUN -> {
            run(hx + 6, hx + 8, 1 + bob, Color(0xFFFFF59D))
            run(hx + 4, hx + 10, 2 + bob, MorphinGold)
            run(hx + 5, hx + 10, 4 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.DINO_TYRANNO, Hd2dHelmetStyle.DINO_BRACHIO -> {
            run(hx + 6, hx + 9, 1 + bob, palette.trim)
            run(hx + 5, hx + 10, 2 + bob, palette.trimHighlight)
            run(hx + 5, hx + 11, 5 + bob, palette.trim)
        }
        Hd2dHelmetStyle.ASTRO_SPACE, Hd2dHelmetStyle.ASTRO_RED_VISOR -> {
            run(hx + 6, hx + 11, 5 + bob, Color.White)
            px(hx + 8, 5 + bob, if (spec.helmetStyle == Hd2dHelmetStyle.ASTRO_RED_VISOR) MorphinGold else CyberCyan)
        }
        Hd2dHelmetStyle.TRICERA_HORNS -> {
            px(hx + 9, 0 + bob, Color.White)
            run(hx + 8, hx + 11, 1 + bob, Color.White)
            run(hx + 5, hx + 11, 4 + bob, Color.White)
        }
        Hd2dHelmetStyle.PTERA_CREST, Hd2dHelmetStyle.MMPR_PTERA -> {
            run(hx + 2, hx + 8, 2 + bob, Color.White)
            run(hx + 4, hx + 10, 4 + bob, Color.White)
        }
        Hd2dHelmetStyle.SPD_ENFORCER -> {
            run(hx + 5, hx + 11, 4 + bob, Color.White)
            run(hx + 7, hx + 9, 5 + bob, CyberCyan)
        }
        Hd2dHelmetStyle.NINJA_LION -> {
            run(hx + 4, hx + 10, 2 + bob, Color(0xFFFFF59D))
            run(hx + 3, hx + 11, 4 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.MYSTIC_MINOTAUR -> {
            px(hx + 8, 0 + bob, MorphinGold)
            run(hx + 7, hx + 10, 1 + bob, Color(0xFFFFF59D))
            run(hx + 5, hx + 11, 3 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.NINJOR_TEMPLE -> {
            px(hx + 7, 1 + bob, MorphinGold)
            run(hx + 5, hx + 10, 2 + bob, Color(0xFFFFF59D))
            run(hx + 4, hx + 11, 4 + bob, MorphinGold)
            run(hx + 3, hx + 11, 5 + bob, palette.trim)
        }
        Hd2dHelmetStyle.WHITE_TIGER -> {
            run(hx + 4, hx + 10, 2 + bob, MorphinGold)
            run(hx + 3, hx + 11, 4 + bob, Color(0xFFFFF59D))
            run(hx + 7, hx + 9, 4 + bob, Color(0xFFE53935))
            px(hx + 3, 6 + bob, palette.outline)
            px(hx + 3, 8 + bob, palette.outline)
        }
        Hd2dHelmetStyle.DINO_DRAGO -> {
            run(hx + 6, hx + 9, 1 + bob, Color(0xFF1A1E28))
            run(hx + 4, hx + 10, 2 + bob, Color(0xFF1A1E28))
            run(hx + 5, hx + 11, 4 + bob, Color(0xFFE53935))
        }
        Hd2dHelmetStyle.SPD_RECON -> {
            run(hx + 5, hx + 11, 4 + bob, Color.White)
            run(hx + 7, hx + 9, 5 + bob, Color(0xFF69F0AE))
        }
        Hd2dHelmetStyle.NINJA_SAMURAI -> {
            px(hx + 7, 0 + bob, MorphinGold)
            run(hx + 5, hx + 10, 1 + bob, Color(0xFFFFF59D))
            run(hx + 4, hx + 11, 3 + bob, MorphinGold)
            run(hx + 7, hx + 9, 4 + bob, Color(0xFF69F0AE))
        }
        Hd2dHelmetStyle.MYSTIC_MERMAID -> {
            run(hx + 4, hx + 10, 2 + bob, MorphinGold)
            run(hx + 6, hx + 9, 4 + bob, CyberCyan)
        }
        Hd2dHelmetStyle.ASTRO_LUNAR -> {
            run(hx + 6, hx + 11, 5 + bob, Color.White)
            px(hx + 8, 5 + bob, Color(0xFF80D8FF))
        }
        Hd2dHelmetStyle.ASTRO_SILVER -> {
            run(hx + 5, hx + 11, 4 + bob, MorphinGold)
            px(hx + 8, 5 + bob, CyberCyan)
        }
        Hd2dHelmetStyle.ALIEN_WHITE_CRANE,
        Hd2dHelmetStyle.ALIEN_RED_APE,
        Hd2dHelmetStyle.ALIEN_BLUE_WOLF,
        Hd2dHelmetStyle.ALIEN_YELLOW_BEAR,
        Hd2dHelmetStyle.ALIEN_BLACK_FROG,
        -> {
            val bandCol = if (spec.helmetStyle == Hd2dHelmetStyle.ALIEN_WHITE_CRANE) palette.outline else Color.White
            run(hx + 3, hx + 12, 5 + bob, bandCol)
            run(hx + 5, hx + 10, 4 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.TURBO_RED_LIGHTNING,
        Hd2dHelmetStyle.TURBO_BLUE_BLASTER,
        Hd2dHelmetStyle.TURBO_GREEN_THUNDER,
        Hd2dHelmetStyle.TURBO_YELLOW_STAR,
        Hd2dHelmetStyle.TURBO_PINK_CHASER,
        -> {
            run(hx + 4, hx + 11, 4 + bob, Color.White)
            run(hx + 6, hx + 8, 5 + bob, MorphinGold)
            px(hx + 10, 5 + bob, Color(0xFFFFF59D))
        }
        Hd2dHelmetStyle.CENTURION_VISOR -> {
            run(hx + 4, hx + 6, 2 + bob, RangerCrimson)
            run(hx + 8, hx + 10, 2 + bob, CyberCyan)
            run(hx + 4, hx + 11, 4 + bob, Color.White)
            px(hx + 8, 5 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.JUNGLE_WOLF -> {
            px(hx + 4, 1 + bob, palette.outline)
            px(hx + 4, 2 + bob, palette.highlight)
            px(hx + 10, 1 + bob, palette.outline)
            px(hx + 10, 2 + bob, palette.highlight)
            run(hx + 5, hx + 10, 4 + bob, Color.White)
        }
        Hd2dHelmetStyle.ZEO_GOLD -> {
            run(hx + 6, hx + 8, 1 + bob, MorphinGold)
            run(hx + 4, hx + 10, 2 + bob, Color(0xFFFFF59D))
            run(hx + 4, hx + 11, 4 + bob, MorphinGold)
        }
        else -> {
            run(hx + 5, hx + 10, 4 + bob, palette.trimHighlight)
        }
    }

    // --- Option B Wide Glossy Black Visor + Punchy Electric-Cyan Diagonal Arcade Slash (rows 6..9) ---
    run(hx + 4, hx + 13, 6 + bob, palette.outline)
    run(hx + 4, hx + 13, 7 + bob, palette.visorDark)
    run(hx + 4, hx + 13, 8 + bob, palette.visorMid)
    run(hx + 5, hx + 12, 9 + bob, palette.visorDark)
    // Iconic diagonal electric-cyan arcade visor slash (signature of approved Option B!)
    val slashTint = when (spec.helmetStyle) {
        Hd2dHelmetStyle.DINO_DRAGO -> Color(0xFFFF5252)
        Hd2dHelmetStyle.NINJOR_TEMPLE -> MorphinGold
        else -> palette.visorGlint
    }
    px(hx + 6, 7 + bob, Color.White)
    px(hx + 7, 7 + bob, slashTint)
    px(hx + 5, 8 + bob, slashTint)
    px(hx + 6, 8 + bob, slashTint)
    px(hx + 10, 7 + bob, slashTint)
    px(hx + 11, 7 + bob, Color.White)
    px(hx + 9, 8 + bob, slashTint)
    // Crisp Silver Mouthpiece Plate (rows 10..11)
    val isAlienMask = spec.helmetStyle == Hd2dHelmetStyle.ALIEN_WHITE_CRANE ||
        spec.helmetStyle == Hd2dHelmetStyle.ALIEN_RED_APE ||
        spec.helmetStyle == Hd2dHelmetStyle.ALIEN_BLUE_WOLF ||
        spec.helmetStyle == Hd2dHelmetStyle.ALIEN_YELLOW_BEAR ||
        spec.helmetStyle == Hd2dHelmetStyle.ALIEN_BLACK_FROG
    val mouthTop = when {
        spec.helmetStyle == Hd2dHelmetStyle.NINJOR_TEMPLE -> palette.trim
        spec.helmetStyle == Hd2dHelmetStyle.ALIEN_WHITE_CRANE -> palette.outline
        isAlienMask -> Color.White
        else -> palette.mouthSilver
    }
    val mouthBot = when {
        spec.helmetStyle == Hd2dHelmetStyle.NINJOR_TEMPLE -> MorphinGold
        isAlienMask -> MorphinGold
        else -> palette.mouthShadow
    }
    run(hx + 5, hx + 12, 10 + bob, mouthTop)
    run(hx + 6, hx + 11, 11 + bob, mouthBot)
    px(hx + 8, 10 + bob, Color.White)

    // --- E. Chunky Oversized Weapon Gauntlet + Signature Pixel Weapon ---
    val armX = (tx + 9 + frame.frontArmDx).coerceIn(16, 22)
    val armY = (16 + bob + frame.frontArmDy).coerceIn(10, 21)
    // Sleeve bridge from shoulder to chunky gauntlet
    run(tx + 8, armX, (armY + 1).coerceIn(13 + bob, 18 + bob), palette.base)
    // Oversized cuffed arcade white glove (3x3 with ink outline & trim cuff)
    run(armX - 1, armX, armY, palette.trim)
    run(armX, armX + 2, armY - 1, palette.outline)
    run(armX, armX + 2, armY, Color.White)
    run(armX, armX + 2, armY + 1, Color.White)
    px(armX + 3, armY, palette.outline)
    px(armX + 3, armY + 1, palette.outline)
    run(armX, armX + 2, armY + 2, palette.outline)

    // Victory back-arm individualized choreography accents
    if (effectiveVictory) {
        when (resolvedVictoryVariant) {
            Hd2dVictoryPoseVariant.LEADER_SALUTE -> {
                run(tx - 3, tx - 1, 10 + bob, palette.highlight)
                run(tx - 4, tx - 2, 9 + bob, Color.White)
                px(tx - 2, 3 + bob, if (breathFrame == 0) MorphinGold else Color.White)
            }
            Hd2dVictoryPoseVariant.GUARD_STANCE -> {
                run(tx - 2, tx, 17 + bob, palette.midShadow)
                run(tx - 1, tx, 18 + bob, Color.White)
            }
            Hd2dVictoryPoseVariant.BLASTER_AIM_HIGH -> {
                run(tx - 4, tx - 2, 14 + bob, palette.highlight)
                run(tx - 5, tx - 3, 15 + bob, Color.White)
            }
            Hd2dVictoryPoseVariant.POLEARM_PLANT -> {
                run(tx - 3, tx - 1, 16 + bob, palette.highlight)
                run(tx - 4, tx - 2, 17 + bob, Color.White)
            }
            Hd2dVictoryPoseVariant.DUAL_STRIKE -> {
                run(tx - 4, tx - 1, 12 + bob, palette.highlight)
                run(tx - 5, tx - 3, 11 + bob, Color.White)
                px(tx - 5, 9 + bob, palette.weaponGlow)
                px(tx - 4, 8 + bob, Color.White)
            }
            Hd2dVictoryPoseVariant.MARTIAL_CREST -> {
                run(tx - 3, tx - 1, 12 + bob, palette.highlight)
                run(tx - 4, tx - 2, 11 + bob, Color.White)
            }
        }
    }

    val weaponHandX = armX + 2
    val weaponHandY = armY
    drawHd2dPixelWeapon(
        handX = weaponHandX,
        handY = weaponHandY,
        weaponStyle = spec.weaponStyle,
        palette = palette,
        pose = resolvedPose,
        isActing = effectiveSelected || effectiveVictory || frame.weaponSwingStep == 2,
        isAttacking = effectiveAttacking,
        px = ::px,
    )

    // --- F. Decoupled Reusable Option B Pixel VFX & Status Visual Reactions ---
    drawRangerPixelVfx(
        origin = origin,
        cell = cell,
        category = resolvedCategory,
        motif = profile.energyMotif,
        palette = basePalette,
        phase = idleWave,
        vfxIntensity = frame.vfxIntensity,
        weaponTipX = weaponHandX + 5,
        weaponTipY = weaponHandY - 5,
        flourishGlint = frame.triggerFlourishGlint,
    )

    drawRangerStatusReactionOverlay(
        origin = origin,
        cell = cell,
        reaction = statusReaction,
        phase = idleWave,
    )
}

private fun drawHd2dPixelWeapon(
    handX: Int,
    handY: Int,
    weaponStyle: Hd2dWeaponStyle,
    palette: Hd2dColorPalette,
    pose: Hd2dRangerAnimPose,
    isActing: Boolean,
    isAttacking: Boolean,
    px: (Int, Int, Color) -> Unit,
) {
    val glow = palette.weaponGlow
    val blade = palette.weaponBlade
    val choreography = weaponStyle.choreography()

    if (pose == Hd2dRangerAnimPose.DEFEAT) {
        for (i in 1..4) {
            px(handX + i, handY + i / 2, palette.mouthShadow)
        }
        return
    }

    if (pose == Hd2dRangerAnimPose.VICTORY) {
        px(handX + 2, handY - 6, Color.White)
        px(handX + 1, handY - 5, MorphinGold)
    }

    if (pose == Hd2dRangerAnimPose.ATTACK_SUPPORT) {
        px(handX + 1, handY - 1, MorphinGold)
        for (step in 1..4) px(handX + 1, handY - step - 1, blade)
        px(handX + 1, handY - 6, Color.White)
        px(handX, handY - 6, CyberCyan)
        px(handX + 2, handY - 6, CyberCyan)
        px(handX + 1, handY - 7, glow)
        px(handX + 1, handY - 5, glow)
        return
    }

    if (isAttacking) {
        when (choreography) {
            Hd2dWeaponChoreography.BLASTER_AIM -> {
                px(handX + 1, handY - 1, palette.trim)
                px(handX + 2, handY - 1, blade)
                px(handX + 3, handY - 1, glow)
                px(handX + 4, handY - 1, Color.White)
                px(handX + 5, handY - 2, glow)
                px(handX + 5, handY - 1, Color.White)
                px(handX + 5, handY, glow)
                px(handX + 6, handY - 1, glow)
                px(handX + 7, handY - 1, Color.White)
            }
            Hd2dWeaponChoreography.LANCE_THRUST -> {
                for (i in 1..8) {
                    px(handX + i, handY, if (i >= 6) Color.White else blade)
                    if (i >= 4) px(handX + i, handY - 1, glow)
                }
                px(handX + 5, handY - 2, glow)
                px(handX + 5, handY + 1, glow)
                px(handX + 8, handY - 1, Color.White)
                px(handX + 8, handY + 1, glow)
            }
            Hd2dWeaponChoreography.HAMMER_SLAM -> {
                for (i in 1..5) {
                    px(handX + i, handY - 2 + i / 2, palette.mouthSilver)
                }
                val hx = handX + 5
                val hy = handY + 1
                for (dx in -1..2) for (dy in -1..1) {
                    px(hx + dx, hy + dy, if ((dx + dy) % 2 == 0) glow else MorphinGold)
                }
                px(hx + 3, hy - 2, Color.White)
                px(hx + 3, hy + 2, Color.White)
                px(hx + 1, hy - 3, glow)
            }
            Hd2dWeaponChoreography.DAGGER_SPIN -> {
                for (i in 1..5) {
                    px(handX + i, handY - 3 + i, if (i % 2 == 0) Color.White else glow)
                    px(handX + i, handY + 3 - i, if (i % 2 == 0) glow else blade)
                }
                px(handX + 6, handY, Color.White)
            }
            Hd2dWeaponChoreography.STAFF_CHANNEL -> {
                for (i in 1..5) px(handX + i, handY - 1, MorphinGold)
                val ox = handX + 6
                val oy = handY - 1
                px(ox, oy, Color.White)
                px(ox - 1, oy - 2, glow)
                px(ox + 1, oy - 2, glow)
                px(ox - 1, oy + 2, glow)
                px(ox + 1, oy + 2, glow)
                px(ox + 2, oy, Color.White)
            }
            Hd2dWeaponChoreography.SWORD_CLEAVE -> {
                for (i in 1..6) {
                    px(handX + i, handY, blade)
                    px(handX + i, handY - 1, glow)
                }
                val sx = handX + 5
                px(sx - 1, handY - 5, glow)
                px(sx, handY - 4, Color.White)
                px(sx + 1, handY - 3, glow)
                px(sx + 2, handY - 2, Color.White)
                px(sx + 2, handY - 1, glow)
                px(sx + 2, handY, Color.White)
                px(sx + 2, handY + 1, glow)
                px(sx + 1, handY + 2, Color.White)
                px(sx, handY + 3, glow)
                px(sx - 1, handY + 4, glow.copy(alpha = 0.7f))
            }
        }
        return
    }

    when (weaponStyle) {
        Hd2dWeaponStyle.DELTA_BLASTER, Hd2dWeaponStyle.SOLARIS_LASER -> {
            px(handX + 1, handY - 1, palette.trim)
            px(handX + 2, handY - 1, blade)
            px(handX + 3, handY - 1, glow)
            px(handX + 1, handY, palette.mouthShadow)
            px(handX + 2, handY, palette.mouthShadow)
            if (isActing) px(handX + 4, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.ASTRO_AXE -> {
            for (step in 1..4) {
                px(handX + step, handY - step, palette.mouthSilver)
            }
            val ax = handX + 4
            val ay = handY - 4
            px(ax + 1, ay - 1, CyberCyan)
            px(ax + 2, ay, Color.White)
            px(ax + 2, ay + 1, CyberCyan)
            px(ax + 1, ay + 2, glow)
            px(ax, ay - 1, palette.base)
        }
        Hd2dWeaponStyle.DRAGON_DAGGER -> {
            px(handX + 1, handY - 1, MorphinGold)
            px(handX + 2, handY - 2, Color(0xFFFFF59D))
            px(handX + 3, handY - 3, MorphinGold)
            px(handX + 4, handY - 4, Color.White)
            px(handX + 1, handY - 2, DragonEmerald)
            if (isActing) px(handX + 4, handY - 5, MorphinGold)
        }
        Hd2dWeaponStyle.TYRANNO_STAFF, Hd2dWeaponStyle.BRACHIO_STAFF, Hd2dWeaponStyle.THUNDER_STAFF, Hd2dWeaponStyle.MAGI_STAFF -> {
            for (step in -2..5) {
                px(handX + step / 2 + 1, handY - step, if (step >= 4) MorphinGold else palette.mouthSilver)
            }
            px(handX + 4, handY - 6, glow)
            px(handX + 3, handY - 6, Color.White)
            if (isActing) px(handX + 4, handY - 7, glow.copy(alpha = 0.75f))
        }
        Hd2dWeaponStyle.TEMPLE_NINJA_SWORD -> {
            px(handX, handY + 1, palette.trim)
            px(handX + 1, handY, MorphinGold)
            px(handX + 2, handY, Color(0xFFFFF59D))
            px(handX + 1, handY - 1, MorphinGold)
            for (step in 2..6) {
                px(handX + step, handY - step, blade)
                px(handX + step - 1, handY - step, if (step % 2 == 0) MorphinGold else CyberCyan)
            }
            px(handX + 6, handY - 6, Color.White)
            if (isActing) px(handX + 7, handY - 7, MorphinGold)
        }
        Hd2dWeaponStyle.POWER_LANCE -> {
            for (step in -2..5) {
                px(handX + step / 2 + 1, handY - step, palette.mouthSilver)
            }
            px(handX + 3, handY - 6, CyberCyan)
            px(handX + 4, handY - 6, Color.White)
            px(handX + 5, handY - 6, CyberCyan)
            px(handX + 4, handY - 7, Color.White)
            if (isActing) px(handX + 4, handY - 8, glow)
        }
        Hd2dWeaponStyle.PTERA_GRIPS -> {
            px(handX + 1, handY - 1, MorphinGold)
            px(handX + 2, handY - 2, Color.White)
            px(handX + 3, handY - 2, glow)
            px(handX + 2, handY + 1, MorphinGold)
            px(handX + 3, handY + 1, Color.White)
            if (isActing) px(handX + 4, handY - 2, Color.White)
        }
        Hd2dWeaponStyle.DELTA_BATON -> {
            px(handX + 1, handY, palette.outline)
            for (step in 1..5) {
                px(handX + step, handY - step, if (step >= 3) CyberCyan else palette.mouthSilver)
            }
            px(handX + 5, handY - 5, Color.White)
            if (isActing) px(handX + 6, handY - 6, glow)
        }
        Hd2dWeaponStyle.LION_HAMMER -> {
            for (step in 1..3) {
                px(handX + step, handY - step, palette.mouthSilver)
            }
            val hx = handX + 3
            val hy = handY - 4
            px(hx, hy, MorphinGold)
            px(hx + 1, hy, Color(0xFFFFF59D))
            px(hx + 2, hy, MorphinGold)
            px(hx, hy + 1, MorphinGold)
            px(hx + 1, hy + 1, palette.base)
            px(hx + 2, hy + 1, MorphinGold)
            if (isActing) px(hx + 1, hy - 1, Color.White)
        }
        Hd2dWeaponStyle.MAGI_AXE -> {
            for (step in -1..4) {
                px(handX + step / 2 + 1, handY - step, MorphinGold)
            }
            val mx = handX + 3
            val my = handY - 5
            px(mx + 1, my, DragonEmerald)
            px(mx + 2, my, Color(0xFF69F0AE))
            px(mx + 2, my + 1, Color.White)
            px(mx + 1, my + 2, DragonEmerald)
            if (isActing) px(mx + 3, my, glow)
        }
        Hd2dWeaponStyle.SPIRAL_SABER -> {
            px(handX + 1, handY, MorphinGold)
            for (step in 1..6) {
                px(handX + step, handY - step, if (step % 2 == 0) glow else blade)
                px(handX + step + 1, handY - step, if (step % 2 == 0) blade else palette.base)
            }
            px(handX + 7, handY - 6, Color.White)
        }
        Hd2dWeaponStyle.SABA_SABER -> {
            px(handX, handY + 1, Color.White)
            px(handX + 1, handY, MorphinGold)
            px(handX + 1, handY - 1, Color(0xFFE53935))
            for (step in 2..6) {
                px(handX + step, handY - step, blade)
                px(handX + step - 1, handY - step, MorphinGold)
            }
            px(handX + 6, handY - 6, Color.White)
            if (isActing) px(handX + 7, handY - 7, Color(0xFFFFF59D))
        }
        Hd2dWeaponStyle.DRAGO_SWORD -> {
            px(handX + 1, handY, Color(0xFF1A1E28))
            for (step in 1..6) {
                px(handX + step, handY - step, Color.White)
                px(handX + step - 1, handY - step, if (step % 2 == 0) Color(0xFF1A1E28) else Color(0xFFE53935))
            }
            px(handX + 6, handY - 6, glow)
        }
        Hd2dWeaponStyle.SAMURAI_SABER -> {
            px(handX + 1, handY, MorphinGold)
            px(handX + 2, handY, Color(0xFFFFF59D))
            for (step in 1..6) {
                px(handX + step, handY - step, if (step >= 4) Color(0xFF69F0AE) else blade)
            }
            px(handX + 6, handY - 6, Color.White)
            if (isActing) px(handX + 7, handY - 7, MorphinGold)
        }
        Hd2dWeaponStyle.LUNAR_LANCE -> {
            for (step in -2..6) {
                px(handX + step / 2 + 1, handY - step, if (step >= 5) Color(0xFF80D8FF) else palette.mouthSilver)
            }
            px(handX + 4, handY - 7, Color.White)
            px(handX + 5, handY - 6, MorphinGold)
        }
        Hd2dWeaponStyle.SILVERIZER -> {
            px(handX + 1, handY - 1, MorphinGold)
            px(handX + 2, handY - 1, Color.White)
            px(handX + 3, handY - 2, CyberCyan)
            px(handX + 4, handY - 3, Color.White)
            px(handX + 5, handY - 4, CyberCyan)
            if (isActing) px(handX + 6, handY - 5, Color.White)
        }
        Hd2dWeaponStyle.AQUITIAN_SABER -> {
            px(handX + 1, handY, Color.White)
            px(handX + 2, handY - 1, MorphinGold)
            for (step in 2..6) {
                px(handX + step, handY - step, blade)
                if (step >= 4) px(handX + step - 1, handY - step, glow)
            }
            px(handX + 6, handY - 6, Color.White)
        }
        Hd2dWeaponStyle.AQUITIAN_LASER -> {
            px(handX + 1, handY - 1, Color.White)
            px(handX + 2, handY - 1, palette.base)
            px(handX + 3, handY - 1, glow)
            px(handX + 1, handY, MorphinGold)
            if (isActing) px(handX + 4, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.DELTA_SCANNER_BLASTER -> {
            px(handX + 1, handY - 2, Color(0xFF69F0AE))
            px(handX + 1, handY - 1, palette.trim)
            px(handX + 2, handY - 1, DragonEmerald)
            px(handX + 3, handY - 1, blade)
            px(handX + 4, handY - 1, glow)
            px(handX + 1, handY, palette.mouthShadow)
            if (isActing) px(handX + 5, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.MERMAID_HYDRO_STAFF -> {
            for (step in -2..5) {
                px(handX + step / 2 + 1, handY - step, if (step >= 4) CyberCyan else MorphinGold)
            }
            px(handX + 3, handY - 6, CyberCyan)
            px(handX + 4, handY - 6, Color.White)
            px(handX + 4, handY - 7, Color(0xFF80D8FF))
            if (isActing) px(handX + 5, handY - 6, glow)
        }
        Hd2dWeaponStyle.AQUITIAN_APE_KATANA -> {
            px(handX + 1, handY, Color.White)
            px(handX + 2, handY, Color(0xFFD32F2F))
            for (step in 1..6) {
                px(handX + step, handY - step, if (step >= 5) Color(0xFFFF8A65) else blade)
                px(handX + step - 1, handY - step, if (step % 2 == 0) MorphinGold else Color(0xFFD32F2F))
            }
            px(handX + 6, handY - 6, Color.White)
        }
        Hd2dWeaponStyle.AQUITIAN_BEAR_GAUNTLET -> {
            px(handX + 1, handY, Color.White)
            px(handX + 2, handY - 1, MorphinGold)
            val gx = handX + 2
            val gy = handY - 3
            px(gx, gy, MorphinGold)
            px(gx + 1, gy, Color(0xFFFFF59D))
            px(gx + 2, gy, MorphinGold)
            px(gx, gy + 1, Color.White)
            px(gx + 1, gy + 1, palette.base)
            px(gx + 2, gy + 1, MorphinGold)
            if (isActing) px(gx + 2, gy - 1, Color.White)
        }
        Hd2dWeaponStyle.AQUITIAN_FROG_KUNAI -> {
            px(handX + 1, handY, Color.White)
            px(handX + 2, handY - 1, palette.mouthSilver)
            px(handX + 3, handY - 2, Color(0xFF69F0AE))
            px(handX + 4, handY - 3, Color.White)
            px(handX + 2, handY + 1, Color(0xFF69F0AE))
            px(handX + 3, handY + 1, blade)
            if (isActing) px(handX + 5, handY - 4, glow)
        }
        Hd2dWeaponStyle.WOLF_MORPHER_CLAW -> {
            px(handX + 1, handY, Color.White)
            px(handX + 2, handY - 1, palette.highlight)
            px(handX + 3, handY - 1, glow)
            px(handX + 4, handY - 2, Color.White)
            px(handX + 2, handY + 1, glow)
            px(handX + 3, handY + 1, blade)
            if (isActing) {
                px(handX + 5, handY - 3, glow)
                px(handX + 5, handY, glow)
            }
        }
        Hd2dWeaponStyle.GOLDEN_POWER_STAFF -> {
            for (step in -1..5) {
                px(handX + step, handY - step, MorphinGold)
            }
            px(handX + 5, handY - 6, Color(0xFFFFF59D))
            px(handX + 6, handY - 5, Color(0xFFFFF59D))
            px(handX + 6, handY - 6, Color.White)
            if (isActing) px(handX + 7, handY - 7, glow)
        }
        Hd2dWeaponStyle.POWER_BOW -> {
            px(handX + 1, handY - 3, Color.White)
            px(handX + 2, handY - 2, Color(0xFFEC4899))
            px(handX + 2, handY - 1, Color.White)
            px(handX + 2, handY, Color(0xFFEC4899))
            px(handX + 2, handY + 1, Color.White)
            px(handX + 1, handY + 2, Color.White)
            px(handX, handY - 1, glow)
            px(handX + 3, handY - 1, Color.White)
            px(handX + 4, handY - 1, glow)
            if (isActing) {
                px(handX + 5, handY - 1, Color.White)
                px(handX + 6, handY - 1, glow)
            }
        }
        Hd2dWeaponStyle.SONIC_FIN -> {
            px(handX + 1, handY - 1, palette.base)
            px(handX + 2, handY - 2, CyberCyan)
            px(handX + 2, handY - 1, palette.base)
            px(handX + 3, handY - 2, CyberCyan)
            px(handX + 3, handY - 1, Color.White)
            px(handX + 3, handY, CyberCyan)
            px(handX + 4, handY - 1, glow)
            if (isActing) px(handX + 5, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.HAWK_BLASTER -> {
            px(handX + 1, handY - 1, RangerCrimson)
            px(handX + 2, handY - 2, MorphinGold)
            px(handX + 2, handY - 1, RangerCrimson)
            px(handX + 3, handY - 1, MorphinGold)
            px(handX + 4, handY - 1, Color(0xFFFFF59D))
            if (isActing) px(handX + 5, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.CRIMSON_BLASTER -> {
            px(handX + 1, handY - 1, palette.base)
            px(handX + 2, handY - 1, palette.base)
            px(handX + 3, handY - 2, MorphinGold)
            px(handX + 3, handY - 1, MorphinGold)
            px(handX + 4, handY - 1, glow)
            if (isActing) px(handX + 5, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.TURBO_THUNDER_CANNON -> {
            for (dx in 1..4) px(handX + dx, handY - 1, DragonEmerald)
            for (dx in 1..4) px(handX + dx, handY, palette.midShadow)
            px(handX + 5, handY - 1, MorphinGold)
            px(handX + 5, handY, MorphinGold)
            if (isActing) px(handX + 6, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.TURBO_WIND_FIRE -> {
            px(handX + 1, handY - 2, Color(0xFFEC4899))
            px(handX + 2, handY - 1, Color.White)
            px(handX + 2, handY, Color(0xFFEC4899))
            px(handX + 1, handY + 1, Color(0xFFEC4899))
            px(handX + 3, handY - 1, glow)
            px(handX + 4, handY - 1, Color.White)
            if (isActing) px(handX + 5, handY - 1, glow)
        }
        Hd2dWeaponStyle.CENTURION_SYNERGIZER -> {
            px(handX + 1, handY - 1, RangerCrimson)
            px(handX + 2, handY - 1, CyberCyan)
            px(handX + 3, handY - 1, Color.White)
            px(handX + 4, handY - 1, glow)
            px(handX + 1, handY, palette.mouthShadow)
            if (isActing) px(handX + 5, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.TURBO_HAND_BLASTERS -> {
            for (dx in 1..3) px(handX + dx, handY - 1, palette.base)
            px(handX + 4, handY - 1, CyberCyan)
            px(handX + 2, handY, Color.White)
            if (isActing) px(handX + 5, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.TURBO_STAR_CHARGERS -> {
            for (dx in 1..3) {
                px(handX + dx, handY, MorphinGold)
                px(handX + dx, handY - 1, Color(0xFFFFF59D))
            }
            if (isActing) px(handX + 4, handY - 1, glow)
        }
        else -> {
            // Heroic Power Sword / Shadow Saber / Ninja Katana with bold arcade edge gleam
            px(handX + 1, handY, MorphinGold)
            px(handX + 2, handY, Color(0xFFFFF59D))
            for (step in 1..6) {
                px(handX + step, handY - step, blade)
                px(handX + step - 1, handY - step, if (isActing && step >= 2) glow else palette.mouthSilver)
            }
            px(handX + 6, handY - 6, Color.White)
        }
    }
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
    modifier: Modifier = Modifier,
) {
    val sheet = remember(rangerId) { RangerAnimationCatalog.spriteSheetFor(rangerId) }
    val cycleMs = remember(rangerId, animCategory) {
        (sheet.sequences[animCategory]?.totalDurationMs ?: 1050).coerceIn(550, 1800)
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
    val selectionAnim = remember(rangerId, suitFormId) { Animatable(0f) }

    val spec = remember(rangerId, fallbackDef, suitFormId) {
        Hd2dRangerRegistry.resolve(rangerId, fallbackDef, suitFormId)
    }

    val activeCategory = if (playingSelectionFlourish) RangerAnimCategory.SELECTION else animCategory
    val activePhase = if (playingSelectionFlourish) selectionAnim.value else loopPhase

    val tapModifier = if (interactiveTapFlourish) {
        val interactionSource = remember { MutableInteractionSource() }
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                scope.launch {
                    playingSelectionFlourish = true
                    selectionAnim.snapTo(0f)
                    val duration = sheet.sequences[RangerAnimCategory.SELECTION]?.totalDurationMs ?: 540
                    selectionAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = duration, easing = LinearEasing),
                    )
                    playingSelectionFlourish = false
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
        val cx = size.width * 0.47f
        val cy = size.height * 0.54f
        val scale = (min(size.width, size.height) / 106f).coerceIn(0.42f, 1.95f)

        if (showPedestal) {
            drawOval(
                color = spec.palette.bloomAccent.copy(alpha = 0.36f),
                topLeft = Offset(cx - 32f * scale, cy + 28f * scale),
                size = Size(64f * scale, 13f * scale),
            )
            drawOval(
                color = MorphinGold.copy(alpha = 0.78f),
                topLeft = Offset(cx - 26f * scale, cy + 30f * scale),
                size = Size(52f * scale, 9f * scale),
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
        )
    }
}
