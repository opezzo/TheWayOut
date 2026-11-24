package com.example.ui.hd2d

import androidx.compose.animation.core.FastOutSlowInEasing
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
import kotlin.math.min

/**
 * Draws a crisp, multi-frame animated 24x28 HD-2D pixel-art Ranger battle sprite
 * with authentic 16-bit shading ramps, season-specific helmet/chest/cape/weapon pixels,
 * volumetric HD-2D backlight bloom, and attack slash smear pixels.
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
) {
    val spec = Hd2dRangerRegistry.resolve(rangerId, fallbackDef, suitFormId)
    val basePalette = spec.palette
    val resolvedPose = pose ?: when {
        isHit -> Hd2dRangerAnimPose.HIT
        isAttacking -> Hd2dRangerAnimPose.ATTACK_MELEE
        isActing -> Hd2dRangerAnimPose.SELECTED
        else -> Hd2dRangerAnimPose.IDLE
    }
    val effectiveHit = isHit || resolvedPose == Hd2dRangerAnimPose.HIT
    val effectiveAttacking = isAttacking ||
        resolvedPose == Hd2dRangerAnimPose.ATTACK_MELEE ||
        resolvedPose == Hd2dRangerAnimPose.ATTACK_RANGED ||
        resolvedPose == Hd2dRangerAnimPose.ATTACK_SPECIAL ||
        resolvedPose == Hd2dRangerAnimPose.ATTACK_SUPPORT
    val effectiveVictory = resolvedPose == Hd2dRangerAnimPose.VICTORY
    val effectiveDefeat = resolvedPose == Hd2dRangerAnimPose.DEFEAT
    val effectiveSelected = isActing || resolvedPose == Hd2dRangerAnimPose.SELECTED

    // Discrete 2-frame pixel breathing & 3-frame cape/scarf animation for authentic HD-2D feel
    val breathFrame = if (idleWave >= 0.5f) 1 else 0
    val flutterFrame = ((idleWave * 3f).toInt()).coerceIn(0, 2)

    val cell = 3.25f * scale * (if (effectiveHit) 1.05f else 1f)
    val gridW = 24f * cell
    val gridH = 28f * cell
    val recoilX = when {
        effectiveHit -> -cell * 1.6f
        effectiveDefeat -> -cell * 0.8f
        else -> 0f
    }
    val poseDropY = when {
        effectiveDefeat -> cell * 3.5f
        effectiveVictory -> -cell * (0.4f + breathFrame * 0.5f)
        else -> 0f
    }
    val origin = Offset(
        x = center.x - gridW * 0.44f + recoilX,
        y = center.y - gridH * 0.58f + poseDropY,
    )

    // 1. HD-2D Volumetric Backlight Bloom behind the pixel character
    val bloomColor = when {
        effectiveHit -> Color.White
        effectiveVictory -> MorphinGold
        resolvedPose == Hd2dRangerAnimPose.ATTACK_SUPPORT -> CyberCyan
        effectiveAttacking -> basePalette.weaponGlow
        effectiveSelected -> MorphinGold
        effectiveDefeat -> Color(0xFF39414E)
        else -> basePalette.bloomAccent
    }
    val bloomRadius = when {
        effectiveVictory -> 60f * scale
        effectiveSelected || effectiveAttacking -> 54f * scale
        effectiveDefeat -> 24f * scale
        else -> 38f * scale
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                bloomColor.copy(alpha = when {
                    effectiveDefeat -> 0.14f
                    effectiveVictory -> 0.50f
                    effectiveSelected || effectiveAttacking -> 0.42f
                    else -> 0.24f
                }),
                basePalette.bloomAccent.copy(alpha = if (effectiveDefeat) 0.03f else 0.09f),
                Color.Transparent,
            ),
            center = Offset(center.x, center.y - 6f * scale),
            radius = bloomRadius,
        ),
        radius = bloomRadius,
        center = Offset(center.x, center.y - 6f * scale),
    )

    // 2. Crisp Pixel-Art Character Grid (24x28)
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
        if (x in -3..28 && y in -4..30) {
            drawRect(
                color = color,
                topLeft = Offset(origin.x + x * cell, origin.y + y * cell),
                size = Size(cell + 0.35f, cell + 0.35f),
            )
        }
    }

    fun run(xStart: Int, xEnd: Int, y: Int, color: Color) {
        for (x in xStart..xEnd) px(x, y, color)
    }

    val bob = when {
        effectiveDefeat -> 2
        effectiveAttacking -> 0
        else -> breathFrame
    }

    // --- A. Flowing Pixel Cape / Ninja Scarf (behind body) ---
    when (spec.capeStyle) {
        Hd2dCapeStyle.NINJA_SCARF -> {
            val waveY = flutterFrame - 1
            run(1, 5, 10 + bob + waveY, palette.outline)
            run(2, 6, 11 + bob + waveY, Color.White)
            run(1, 5, 12 + bob + waveY, palette.mouthShadow)
            px(0, 12 + bob + waveY, Color.White)
        }
        Hd2dCapeStyle.MYSTIC_CAPE, Hd2dCapeStyle.SOLARIS_CAPE -> {
            val capeCol = if (spec.capeStyle == Hd2dCapeStyle.SOLARIS_CAPE) palette.trim else MorphinGold
            val capeHi = if (spec.capeStyle == Hd2dCapeStyle.SOLARIS_CAPE) palette.highlight else Color(0xFFFFF59D)
            val tailShift = flutterFrame
            for (row in 10..23) {
                val leftEdge = (5 - (row - 10) / 3 - (if (row > 17) tailShift else 0)).coerceAtLeast(0)
                val rightEdge = (7 - (row - 10) / 5).coerceAtLeast(leftEdge + 2)
                px(leftEdge - 1, row + bob / 2, palette.outline)
                run(leftEdge, rightEdge, row + bob / 2, if (row % 3 == 0) capeHi else capeCol)
            }
        }
        Hd2dCapeStyle.NONE -> {}
    }

    // --- B. Articulated Pixel Legs & White Cuffed Ranger Boots (rows 18..26) ---
    val lungeShift = when {
        effectiveAttacking -> 2
        effectiveVictory -> 1
        effectiveDefeat -> -1
        else -> 0
    }
    // Back leg
    run(6, 8, 18 + bob, palette.midShadow)
    run(5, 7, 19 + bob, palette.midShadow)
    run(4, 6, 20, palette.deepShadow)
    // Back boot (white with colored cuff)
    run(4, 6, 21, palette.trim)
    run(3, 6, 22, Color.White)
    run(3, 6, 23, Color.White)
    run(3, 6, 24, palette.mouthShadow)
    run(2, 7, 25, Color.White)
    run(2, 7, 26, palette.outline)

    // Front leg (planted forward, lunging further when attacking)
    val fx = 11 + lungeShift
    run(fx, fx + 2, 18 + bob, palette.base)
    run(fx + 1, fx + 3, 19 + bob, palette.base)
    run(fx + 1, fx + 3, 20, palette.midShadow)
    // Front boot
    run(fx + 1, fx + 3, 21, palette.trim)
    run(fx + 1, fx + 4, 22, Color.White)
    run(fx + 1, fx + 4, 23, Color.White)
    run(fx + 1, fx + 4, 24, palette.mouthShadow)
    run(fx + 1, fx + 5, 25, Color.White)
    run(fx + 1, fx + 5, 26, palette.outline)

    // --- C. Athletic Pixel Torso & Season Chest Armor (rows 10..18) ---
    for (row in 10..17) {
        val l = if (row <= 13) 6 else 7
        val r = if (row <= 13) 14 else 13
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

    // Chest Emblem Pixels tailored per Ranger Season
    when (spec.chestStyle) {
        Hd2dChestStyle.MMPR_DIAMOND -> {
            px(10, 11 + bob, Color.White)
            run(9, 12, 12 + bob, Color.White)
            run(8, 13, 13 + bob, Color.White)
            run(9, 12, 14 + bob, Color.White)
            px(10, 15 + bob, Color.White)
        }
        Hd2dChestStyle.DRAGON_SHIELD -> {
            // Iconic Gold Dragon Shield Armor + Pauldrons
            run(5, 15, 10 + bob, Color(0xFFFFF59D))
            run(5, 15, 11 + bob, MorphinGold)
            run(6, 14, 12 + bob, MorphinGold)
            run(7, 13, 13 + bob, Color(0xFFB8860B))
            run(8, 12, 14 + bob, MorphinGold)
            run(9, 11, 15 + bob, Color(0xFFFFF59D))
        }
        Hd2dChestStyle.DINO_CHEVRON -> {
            run(7, 13, 11 + bob, palette.trim)
            run(8, 12, 12 + bob, Color.White)
            run(9, 11, 13 + bob, palette.trim)
            px(10, 14 + bob, palette.trimHighlight)
        }
        Hd2dChestStyle.SPD_BADGE -> {
            run(7, 9, 11 + bob, Color.Black)
            run(7, 9, 12 + bob, Color.Black)
            run(7, 9, 13 + bob, Color.Black)
            run(11, 13, 11 + bob, Color.White)
            px(12, 12 + bob, CyberCyan)
            run(11, 13, 13 + bob, Color.White)
        }
        Hd2dChestStyle.SHADOW_CHEST -> {
            run(7, 13, 11 + bob, CyberCyan)
            run(8, 12, 12 + bob, Color(0xFF0A1424))
            px(10, 12 + bob, MorphinGold)
            run(8, 12, 13 + bob, CyberCyan)
        }
        Hd2dChestStyle.NINJA_SASH -> {
            px(7, 11 + bob, MorphinGold)
            px(8, 12 + bob, MorphinGold)
            px(9, 13 + bob, MorphinGold)
            px(10, 14 + bob, Color.White)
            px(11, 15 + bob, MorphinGold)
        }
        Hd2dChestStyle.MYSTIC_RUNE -> {
            run(8, 13, 11 + bob, MorphinGold)
            px(10, 12 + bob, Color(0xFFFFF59D))
            run(9, 12, 13 + bob, MorphinGold)
            px(10, 14 + bob, MorphinGold)
        }
        Hd2dChestStyle.SOLARIS_PLATE -> {
            run(6, 14, 10 + bob, Color(0xFFFFF59D))
            run(7, 13, 11 + bob, palette.trim)
            run(8, 12, 12 + bob, MorphinGold)
            run(7, 13, 13 + bob, palette.trim)
            run(8, 12, 14 + bob, Color(0xFFFFF59D))
        }
        Hd2dChestStyle.IN_SPACE_STRIPES -> {
            // Iconic In Space 5-color chest bar strip
            val blocks = listOf(RangerCrimson, Color.Black, Color(0xFF2196F3), Color(0xFFFFD54F), Color(0xFFF06292))
            blocks.forEachIndexed { idx, col ->
                px(8 + idx, 12 + bob, col)
                px(8 + idx, 13 + bob, col)
            }
            run(8, 12, 11 + bob, Color.White)
        }
        Hd2dChestStyle.NINJOR_ARMOR -> {
            // Ninjor's red shinobi shoulder armor + golden Temple of Power chest crest
            run(5, 7, 10 + bob, palette.trim)
            run(13, 15, 10 + bob, palette.trim)
            run(6, 14, 11 + bob, MorphinGold)
            run(8, 12, 12 + bob, palette.trim)
            px(10, 12 + bob, Color(0xFFFFF59D))
            run(8, 12, 13 + bob, MorphinGold)
            px(10, 14 + bob, CyberCyan)
        }
        Hd2dChestStyle.WHITE_TIGER_SHIELD -> {
            // Iconic White Tiger golden-edged black-gold chest shield & twin tiger pauldrons
            run(5, 15, 10 + bob, MorphinGold)
            run(5, 15, 11 + bob, Color(0xFF1A1E28))
            run(6, 14, 12 + bob, MorphinGold)
            run(7, 13, 13 + bob, Color(0xFF1A1E28))
            run(8, 12, 14 + bob, MorphinGold)
            px(10, 12 + bob, Color(0xFFFFF59D))
            px(10, 13 + bob, Color(0xFFFFF59D))
        }
        Hd2dChestStyle.SAMURAI_SHIELD -> {
            // Green Samurai armored golden-emerald vest + gold shoulder crest
            run(5, 15, 10 + bob, Color(0xFFFFF59D))
            run(6, 14, 11 + bob, MorphinGold)
            run(7, 13, 12 + bob, Color(0xFF1B5E20))
            run(8, 12, 13 + bob, MorphinGold)
            run(9, 11, 14 + bob, Color(0xFF69F0AE))
        }
        Hd2dChestStyle.SILVER_SPACE_ARMOR -> {
            // In Space Silver metallic armor with gold cross-chest trim & black-gold bar
            run(6, 14, 10 + bob, MorphinGold)
            run(7, 13, 11 + bob, Color.White)
            run(8, 12, 12 + bob, Color(0xFF141822))
            px(10, 12 + bob, CyberCyan)
            run(8, 12, 13 + bob, MorphinGold)
            run(9, 11, 14 + bob, Color.White)
        }
        Hd2dChestStyle.AQUITIAN_SHINOBI -> {
            // Aquitian Alien Ranger iconic white cross-wrap tunic + golden shinobi coin
            val wrapCol = if (spec.rangerId == "alien_white") Color(0xFF1A202C) else Color.White
            run(7, 13, 11 + bob, wrapCol)
            run(8, 12, 12 + bob, wrapCol)
            px(10, 12 + bob, MorphinGold)
            run(8, 12, 13 + bob, wrapCol)
            run(9, 11, 14 + bob, MorphinGold)
        }
        Hd2dChestStyle.JUNGLE_WOLF_GI -> {
            // Jungle Fury Pai Zhuq martial-arts gi with crisp white wolf trim & claw slash sash
            run(6, 14, 10 + bob, Color.White)
            run(8, 12, 11 + bob, palette.deepShadow)
            run(7, 13, 12 + bob, Color.White)
            px(10, 12 + bob, Color(0xFFD8B4FE))
            run(8, 12, 13 + bob, Color.Black)
            run(7, 13, 14 + bob, palette.highlight)
        }
        Hd2dChestStyle.ZEO_KING_SHIELD -> {
            // Gold Zeo iconic layered golden pyramid chest armor over obsidian undersuit
            run(6, 14, 10 + bob, MorphinGold)
            run(7, 13, 11 + bob, Color(0xFFFFF59D))
            run(8, 12, 12 + bob, MorphinGold)
            px(10, 12 + bob, Color.White)
            run(7, 13, 13 + bob, MorphinGold)
            run(8, 12, 14 + bob, Color(0xFFFFF59D))
        }
    }

    // White Morpher Belt + Golden Buckle (rows 16..17)
    run(7, 13, 16 + bob, if (spec.isMetallic) Color(0xFFE0F7FA) else Color.White)
    run(9, 11, 16 + bob, MorphinGold)
    px(10, 16 + bob, Color(0xFFFFF59D))
    run(7, 13, 17 + bob, palette.deepShadow)

    // Back Guard Arm & White Glove
    run(4, 5, 11 + bob, if (spec.hasDragonArmorCuffs || spec.hasWhiteTigerTrim) MorphinGold else palette.midShadow)
    run(4, 5, 12 + bob, if (spec.hasDragonArmorCuffs) Color(0xFFFFF59D) else palette.midShadow)
    run(5, 6, 13 + bob, Color.White)
    run(5, 6, 14 + bob, palette.mouthShadow)

    // Alternate Suit Form Structural Overlays (Spikes, SWAT Vest, Metallic Sheen, Spirit Auras)
    if (spec.hasDragonArmorCuffs) {
        // Golden Dragon Arm Cuffs & Dagger Holster glint on hip
        run(14, 15, 11 + bob, MorphinGold)
        px(6, 15 + bob, MorphinGold)
        px(6, 16 + bob, Color(0xFF00E676))
    }
    if (spec.hasShoulderSpikes) {
        // Super Dino Mode: jagged obsidian & golden Dino Gem shoulder spikes + glowing ribs
        px(4, 8 + bob, Color(0xFFFF6E40))
        px(5, 9 + bob, MorphinGold)
        px(4, 10 + bob, Color(0xFF141822))
        px(16, 8 + bob, Color(0xFFFF6E40))
        px(15, 9 + bob, MorphinGold)
        px(15, 10 + bob, Color(0xFF141822))
        px(8, 12 + bob, Color(0xFFFF6E40))
        px(12, 12 + bob, Color(0xFFFF6E40))
        px(8, 14 + bob, MorphinGold)
        px(12, 14 + bob, MorphinGold)
    }
    if (spec.hasSwatTacticalVest) {
        // S.P.D. SWAT Heavy Gunmetal Tactical Chest Rig + Shoulder Comms Antenna
        run(6, 14, 10 + bob, Color(0xFF263238))
        run(7, 13, 11 + bob, Color(0xFF37474F))
        run(7, 13, 12 + bob, Color(0xFF263238))
        run(8, 12, 13 + bob, Color(0xFF37474F))
        px(8, 11 + bob, MorphinGold)
        px(12, 11 + bob, Color(0xFF69F0AE))
        px(10, 12 + bob, MorphinGold)
        px(5, 8 + bob, Color(0xFF69F0AE))
        px(5, 9 + bob, Color(0xFF90A4AE))
    }
    if (spec.hasWolfSpiritAura) {
        // Jungle Master white Pai Zhuq collar + orbiting violet Wolf Spirit chi sparks
        run(6, 14, 10 + bob, Color.White)
        run(7, 13, 11 + bob, Color(0xFF7C3AED))
        px(2, 11 + bob + breathFrame, Color(0xFFC084FC))
        px(18, 9 + bob - breathFrame, Color(0xFFE9D5FF))
        px(3, 16 + bob, Color(0xFF9333EA))
    }
    if (spec.hasSovereignAura) {
        // Pyramidis Sovereign cyan-and-gold shoulder fins + radiant Triforian crown aura
        px(4, 9 + bob, CyberCyan)
        px(5, 9 + bob, Color(0xFFFFF59D))
        px(16, 9 + bob, CyberCyan)
        px(15, 9 + bob, Color(0xFFFFF59D))
        px(10, 12 + bob, CyberCyan)
        px(2, 8 + bob + breathFrame, Color(0xFFFFF59D))
        px(18, 10 + bob - breathFrame, CyberCyan)
    }
    if (spec.isMetallic) {
        // 90s Metallic Armor high-gloss diagonal sheen & animated crystal sparkle motes
        px(8, 11 + bob, Color.White)
        px(12, 12 + bob, Color.White)
        px(9, 14 + bob, palette.highlight)
        px(3, 6 + bob + breathFrame, Color.White)
        px(17, 13 + bob - breathFrame, Color(0xFFFFF59D))
        px(14, 3 + bob, Color.White)
    }

    // --- D. Sculpted Side-Facing Pixel Helmet (rows 2..9) ---
    // Outline
    run(8, 13, 2 + bob, palette.outline)
    run(7, 14, 3 + bob, palette.outline)
    for (row in 4..8) {
        px(6, row + bob, palette.outline)
        px(15, row + bob, palette.outline)
    }
    run(7, 14, 9 + bob, palette.outline)

    // Helmet fill (3-tone pixel dome)
    run(8, 13, 3 + bob, palette.highlight)
    run(7, 14, 4 + bob, palette.highlight)
    run(7, 14, 5 + bob, palette.base)
    run(7, 14, 6 + bob, palette.base)
    run(7, 14, 7 + bob, palette.midShadow)
    run(8, 13, 8 + bob, palette.deepShadow)

    // Helmet Style Signature Details (Canine Ears / Beetle Horns / Dragon Gem / Fin)
    when (spec.helmetStyle) {
        Hd2dHelmetStyle.SPD_SHADOW -> {
            // Tall pointed canine ears
            px(8, 0 + bob, palette.outline)
            px(8, 1 + bob, palette.highlight)
            px(9, 1 + bob, palette.base)
            px(11, 0 + bob, palette.outline)
            px(11, 1 + bob, palette.highlight)
            px(12, 1 + bob, palette.base)
        }
        Hd2dHelmetStyle.NINJA_BEETLE -> {
            // Twin gold stag horns
            px(11, 0 + bob, MorphinGold)
            px(12, 1 + bob, Color(0xFFFFF59D))
            px(13, 1 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.NINJA_THUNDER_CRIMSON_BEETLE -> {
            // Armored Crimson Rhinoceros Beetle horn
            px(12, 0 + bob, MorphinGold)
            run(11, 13, 1 + bob, Color(0xFFFFF59D))
            run(10, 13, 2 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.NINJA_WATER_DOLPHIN -> {
            // Sleek Water Blue Dolphin dorsal fin crest
            px(10, 1 + bob, CyberCyan)
            run(9, 12, 2 + bob, Color.White)
        }
        Hd2dHelmetStyle.DRAGON_CREST -> {
            run(10, 13, 3 + bob, MorphinGold)
            px(12, 4 + bob, Color(0xFF00E676))
        }
        Hd2dHelmetStyle.SOLARIS_SUN -> {
            px(10, 1 + bob, Color(0xFFFFF59D))
            run(9, 13, 2 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.DINO_TYRANNO, Hd2dHelmetStyle.DINO_BRACHIO -> {
            px(11, 1 + bob, palette.trim)
            run(10, 12, 2 + bob, palette.trimHighlight)
        }
        Hd2dHelmetStyle.ASTRO_SPACE, Hd2dHelmetStyle.ASTRO_RED_VISOR -> {
            run(11, 13, 4 + bob, Color.White)
            px(12, 4 + bob, if (spec.helmetStyle == Hd2dHelmetStyle.ASTRO_RED_VISOR) MorphinGold else CyberCyan)
        }
        Hd2dHelmetStyle.TRICERA_HORNS -> {
            px(12, 1 + bob, Color.White)
            px(13, 2 + bob, palette.mouthSilver)
            run(10, 13, 3 + bob, Color.White)
        }
        Hd2dHelmetStyle.PTERA_CREST, Hd2dHelmetStyle.MMPR_PTERA -> {
            run(7, 10, 2 + bob, Color.White)
            run(8, 12, 3 + bob, palette.highlight)
        }
        Hd2dHelmetStyle.SPD_ENFORCER -> {
            run(10, 13, 3 + bob, Color.White)
            px(12, 4 + bob, CyberCyan)
        }
        Hd2dHelmetStyle.NINJA_LION -> {
            run(9, 13, 2 + bob, Color(0xFFFFF59D))
            run(8, 14, 3 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.MYSTIC_MINOTAUR -> {
            px(11, 0 + bob, MorphinGold)
            px(12, 1 + bob, Color(0xFFFFF59D))
            run(10, 13, 2 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.NINJOR_TEMPLE -> {
            px(11, 1 + bob, MorphinGold)
            run(10, 13, 2 + bob, Color(0xFFFFF59D))
            run(9, 14, 3 + bob, MorphinGold)
            run(8, 14, 4 + bob, palette.trim)
        }
        Hd2dHelmetStyle.WHITE_TIGER -> {
            run(9, 13, 2 + bob, MorphinGold)
            run(8, 14, 3 + bob, Color(0xFFFFF59D))
            px(12, 3 + bob, Color(0xFFE53935))
            px(8, 5 + bob, palette.outline)
        }
        Hd2dHelmetStyle.DINO_DRAGO -> {
            px(11, 1 + bob, Color(0xFF1A1E28))
            run(9, 13, 2 + bob, Color(0xFF1A1E28))
            run(10, 13, 3 + bob, Color(0xFFE53935))
        }
        Hd2dHelmetStyle.SPD_RECON -> {
            run(10, 13, 3 + bob, Color.White)
            px(12, 4 + bob, Color(0xFF69F0AE))
        }
        Hd2dHelmetStyle.NINJA_SAMURAI -> {
            px(11, 0 + bob, MorphinGold)
            run(9, 13, 1 + bob, Color(0xFFFFF59D))
            run(9, 14, 2 + bob, MorphinGold)
            px(12, 3 + bob, Color(0xFF69F0AE))
        }
        Hd2dHelmetStyle.MYSTIC_MERMAID -> {
            run(9, 13, 2 + bob, MorphinGold)
            px(11, 3 + bob, CyberCyan)
        }
        Hd2dHelmetStyle.ASTRO_LUNAR -> {
            run(11, 13, 4 + bob, Color.White)
            px(12, 4 + bob, Color(0xFF80D8FF))
        }
        Hd2dHelmetStyle.ASTRO_SILVER -> {
            run(10, 13, 3 + bob, MorphinGold)
            px(12, 4 + bob, CyberCyan)
        }
        Hd2dHelmetStyle.ALIEN_WHITE_CRANE,
        Hd2dHelmetStyle.ALIEN_RED_APE,
        Hd2dHelmetStyle.ALIEN_BLUE_WOLF,
        Hd2dHelmetStyle.ALIEN_YELLOW_BEAR,
        Hd2dHelmetStyle.ALIEN_BLACK_FROG,
        -> {
            val bandCol = if (spec.helmetStyle == Hd2dHelmetStyle.ALIEN_WHITE_CRANE) palette.outline else Color.White
            run(8, 14, 4 + bob, bandCol)
            run(10, 13, 3 + bob, MorphinGold)
        }
        Hd2dHelmetStyle.TURBO_RED_LIGHTNING,
        Hd2dHelmetStyle.TURBO_BLUE_BLASTER,
        Hd2dHelmetStyle.TURBO_GREEN_THUNDER,
        Hd2dHelmetStyle.TURBO_YELLOW_STAR,
        Hd2dHelmetStyle.TURBO_PINK_CHASER,
        -> {
            run(9, 13, 3 + bob, Color.White)
            px(11, 4 + bob, MorphinGold)
            px(13, 4 + bob, Color(0xFFFFF59D))
        }
        Hd2dHelmetStyle.CENTURION_VISOR -> {
            px(10, 2 + bob, RangerCrimson)
            px(12, 2 + bob, CyberCyan)
            run(9, 13, 3 + bob, Color.White)
            px(12, 4 + bob, MorphinGold)
        }
        else -> {
            run(10, 12, 3 + bob, palette.trimHighlight)
        }
    }

    // Glossy Side-Facing Visor + Specular Shine Pixel
    run(10, 14, 5 + bob, palette.visorDark)
    run(10, 14, 6 + bob, palette.visorMid)
    val eyePixel = when (spec.helmetStyle) {
        Hd2dHelmetStyle.SPD_SHADOW -> CyberCyan
        Hd2dHelmetStyle.NINJOR_TEMPLE -> MorphinGold
        Hd2dHelmetStyle.DINO_DRAGO -> Color(0xFFFF5252)
        else -> Color.White
    }
    px(11, 5 + bob, eyePixel)
    px(13, 5 + bob, if (spec.helmetStyle == Hd2dHelmetStyle.SPD_SHADOW || spec.helmetStyle == Hd2dHelmetStyle.NINJOR_TEMPLE) Color.White else palette.visorGlint)
    // Silver mouthpiece plate (or shinobi wrap for Ninjor & Alien Rangers)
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
    run(11, 14, 7 + bob, mouthTop)
    run(11, 13, 8 + bob, mouthBot)

    // --- E. Front Weapon Arm + Signature Pixel Weapon + Individualized Pose/Choreography ---
    val armX = when {
        effectiveVictory -> 15
        effectiveAttacking -> 16
        effectiveDefeat -> 13
        else -> 14
    }
    val armY = when {
        effectiveVictory -> 8 + bob
        resolvedPose == Hd2dRangerAnimPose.ATTACK_SUPPORT -> 9 + bob
        effectiveAttacking -> 11
        effectiveDefeat -> 15
        else -> 12 + bob
    }
    run(14, armX, if (effectiveVictory) 9 + bob else 11 + bob, palette.base)
    run(armX, armX + 1, armY, Color.White)
    run(armX, armX + 1, armY + 1, palette.mouthSilver)

    // Back arm raised in celebration on victory!
    if (effectiveVictory) {
        run(3, 5, 8 + bob, palette.highlight)
        run(3, 4, 7 + bob, Color.White)
        // Golden victory sparkles around crest
        px(6, 1 + bob, if (breathFrame == 0) MorphinGold else Color.White)
        px(16, 2 + bob, if (breathFrame == 1) MorphinGold else palette.weaponGlow)
    }

    drawHd2dPixelWeapon(
        handX = armX + 1,
        handY = armY,
        weaponStyle = spec.weaponStyle,
        palette = palette,
        pose = resolvedPose,
        isActing = effectiveSelected,
        isAttacking = effectiveAttacking,
        px = ::px,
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
        // Weapon resting down diagonally in defeat pose
        for (i in 1..4) {
            px(handX + i, handY + i / 2, palette.mouthShadow)
        }
        return
    }

    if (pose == Hd2dRangerAnimPose.VICTORY) {
        // Triumphant raised weapon salute skyward with Morphin aura tip!
        px(handX, handY, MorphinGold)
        for (step in 1..7) {
            px(handX + step / 3, handY - step, if (step % 2 == 0) blade else glow)
        }
        px(handX + 2, handY - 8, Color.White)
        px(handX + 1, handY - 7, MorphinGold)
        px(handX + 3, handY - 7, MorphinGold)
        return
    }

    if (pose == Hd2dRangerAnimPose.ATTACK_SUPPORT) {
        // Channeling raised support orb above signature weapon!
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
        // Distinct per-weapon choreography instead of a generic single slash!
        when (choreography) {
            Hd2dWeaponChoreography.BLASTER_AIM -> {
                // Aimed dual-tone muzzle flare & energy recoil pulse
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
                // Long piercing horizontal lance spear-thrust + sonic needle rings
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
                // Heavy overhead descending arc smash + shock sparks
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
                // Rapid twin crossed X-slash smear
                for (i in 1..5) {
                    px(handX + i, handY - 3 + i, if (i % 2 == 0) Color.White else glow)
                    px(handX + i, handY + 3 - i, if (i % 2 == 0) glow else blade)
                }
                px(handX + 6, handY, Color.White)
            }
            Hd2dWeaponChoreography.STAFF_CHANNEL -> {
                // Extended energy staff releasing pulsing arc-rings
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
                // Wide heroic sword slash crescent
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
            // Compact pixel blaster held forward
            px(handX + 1, handY - 1, palette.trim)
            px(handX + 2, handY - 1, blade)
            px(handX + 3, handY - 1, glow)
            px(handX + 1, handY, palette.mouthShadow)
            px(handX + 2, handY, palette.mouthShadow)
            if (isActing) px(handX + 4, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.ASTRO_AXE -> {
            // Iconic Blue Space Ranger Astro Axe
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
            // Golden Dragon Dagger held upright
            px(handX + 1, handY - 1, MorphinGold)
            px(handX + 2, handY - 2, Color(0xFFFFF59D))
            px(handX + 3, handY - 3, MorphinGold)
            px(handX + 4, handY - 4, Color.White)
            px(handX + 1, handY - 2, DragonEmerald)
            if (isActing) px(handX + 4, handY - 5, MorphinGold)
        }
        Hd2dWeaponStyle.TYRANNO_STAFF, Hd2dWeaponStyle.BRACHIO_STAFF, Hd2dWeaponStyle.THUNDER_STAFF, Hd2dWeaponStyle.MAGI_STAFF -> {
            // Tall diagonal energy staff with glowing tip crystal
            for (step in -2..5) {
                px(handX + step / 2 + 1, handY - step, if (step >= 4) MorphinGold else palette.mouthSilver)
            }
            px(handX + 4, handY - 6, glow)
            px(handX + 3, handY - 6, Color.White)
            if (isActing) px(handX + 4, handY - 7, glow.copy(alpha = 0.75f))
        }
        Hd2dWeaponStyle.TEMPLE_NINJA_SWORD -> {
            // Ninjor's ornate crimson-wrapped, gold-guarded Temple Ninja Sword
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
            // Double-pronged Blue Tricera Power Lance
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
            // Twin aerodynamic Ptera Grips blade-gauntlets
            px(handX + 1, handY - 1, MorphinGold)
            px(handX + 2, handY - 2, Color.White)
            px(handX + 3, handY - 2, glow)
            px(handX + 2, handY + 1, MorphinGold)
            px(handX + 3, handY + 1, Color.White)
            if (isActing) px(handX + 4, handY - 2, Color.White)
        }
        Hd2dWeaponStyle.DELTA_BATON -> {
            // High-tech S.P.D. Blue energized Delta Baton
            px(handX + 1, handY, palette.outline)
            for (step in 1..5) {
                px(handX + step, handY - step, if (step >= 3) CyberCyan else palette.mouthSilver)
            }
            px(handX + 5, handY - 5, Color.White)
            if (isActing) px(handX + 6, handY - 6, glow)
        }
        Hd2dWeaponStyle.LION_HAMMER -> {
            // Heavy golden Earth Ninja Lion Hammer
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
            // Forest-emerald Mystic Minotaur Magi Axe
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
            // Iconic In Space Red Spiral Saber drill-blade
            px(handX + 1, handY, MorphinGold)
            for (step in 1..6) {
                px(handX + step, handY - step, if (step % 2 == 0) glow else blade)
                px(handX + step + 1, handY - step, if (step % 2 == 0) blade else palette.base)
            }
            px(handX + 7, handY - 6, Color.White)
        }
        Hd2dWeaponStyle.SABA_SABER -> {
            // Iconic Saba talking tiger hilt + gleaming golden-white blade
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
            // Dino White black-and-white feathered Drago Sword
            px(handX + 1, handY, Color(0xFF1A1E28))
            for (step in 1..6) {
                px(handX + step, handY - step, Color.White)
                px(handX + step - 1, handY - step, if (step % 2 == 0) Color(0xFF1A1E28) else Color(0xFFE53935))
            }
            px(handX + 6, handY - 6, glow)
        }
        Hd2dWeaponStyle.SAMURAI_SABER -> {
            // Green Samurai ornate golden-hilted emerald-gleaming Samurai Saber
            px(handX + 1, handY, MorphinGold)
            px(handX + 2, handY, Color(0xFFFFF59D))
            for (step in 1..6) {
                px(handX + step, handY - step, if (step >= 4) Color(0xFF69F0AE) else blade)
            }
            px(handX + 6, handY - 6, Color.White)
            if (isActing) px(handX + 7, handY - 7, MorphinGold)
        }
        Hd2dWeaponStyle.LUNAR_LANCE -> {
            // In Space Black double-ended silver-blue Lunar Lance
            for (step in -2..6) {
                px(handX + step / 2 + 1, handY - step, if (step >= 5) Color(0xFF80D8FF) else palette.mouthSilver)
            }
            px(handX + 4, handY - 7, Color.White)
            px(handX + 5, handY - 6, MorphinGold)
        }
        Hd2dWeaponStyle.SILVERIZER -> {
            // In Space Silver Super Silverizer (sleek silver-gold saber-blaster)
            px(handX + 1, handY - 1, MorphinGold)
            px(handX + 2, handY - 1, Color.White)
            px(handX + 3, handY - 2, CyberCyan)
            px(handX + 4, handY - 3, Color.White)
            px(handX + 5, handY - 4, CyberCyan)
            if (isActing) px(handX + 6, handY - 5, Color.White)
        }
        Hd2dWeaponStyle.AQUITIAN_SABER -> {
            // Curved shinobi Aquitian Saber with white wrap hilt & cyan-gold edge
            px(handX + 1, handY, Color.White)
            px(handX + 2, handY - 1, MorphinGold)
            for (step in 2..6) {
                px(handX + step, handY - step, blade)
                if (step >= 4) px(handX + step - 1, handY - step, glow)
            }
            px(handX + 6, handY - 6, Color.White)
        }
        Hd2dWeaponStyle.AQUITIAN_LASER -> {
            // Sleek Aquitian shinobi laser sidearm
            px(handX + 1, handY - 1, Color.White)
            px(handX + 2, handY - 1, palette.base)
            px(handX + 3, handY - 1, glow)
            px(handX + 1, handY, MorphinGold)
            if (isActing) px(handX + 4, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.DELTA_SCANNER_BLASTER -> {
            // S.P.D. Green tactical Delta Scanner-Blaster with emerald targeting optic
            px(handX + 1, handY - 2, Color(0xFF69F0AE))
            px(handX + 1, handY - 1, palette.trim)
            px(handX + 2, handY - 1, DragonEmerald)
            px(handX + 3, handY - 1, blade)
            px(handX + 4, handY - 1, glow)
            px(handX + 1, handY, palette.mouthShadow)
            if (isActing) px(handX + 5, handY - 1, Color.White)
        }
        Hd2dWeaponStyle.MERMAID_HYDRO_STAFF -> {
            // Mystic Mermaid cresting-wave Mermaid Hydro Magi Staff with aqua orb tip
            for (step in -2..5) {
                px(handX + step / 2 + 1, handY - step, if (step >= 4) CyberCyan else MorphinGold)
            }
            px(handX + 3, handY - 6, CyberCyan)
            px(handX + 4, handY - 6, Color.White)
            px(handX + 4, handY - 7, Color(0xFF80D8FF))
            if (isActing) px(handX + 5, handY - 6, glow)
        }
        Hd2dWeaponStyle.AQUITIAN_APE_KATANA -> {
            // Red Aquitian flame-edged Ape Ninja Katana with crimson tsuba
            px(handX + 1, handY, Color.White)
            px(handX + 2, handY, Color(0xFFD32F2F))
            for (step in 1..6) {
                px(handX + step, handY - step, if (step >= 5) Color(0xFFFF8A65) else blade)
                px(handX + step - 1, handY - step, if (step % 2 == 0) MorphinGold else Color(0xFFD32F2F))
            }
            px(handX + 6, handY - 6, Color.White)
        }
        Hd2dWeaponStyle.AQUITIAN_BEAR_GAUNTLET -> {
            // Yellow Aquitian golden Bear Quake Gauntlet-Hammer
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
            // Black Aquitian twin emerald-glinted shadow kunai daggers
            px(handX + 1, handY, Color.White)
            px(handX + 2, handY - 1, palette.mouthSilver)
            px(handX + 3, handY - 2, Color(0xFF69F0AE))
            px(handX + 4, handY - 3, Color.White)
            px(handX + 2, handY + 1, Color(0xFF69F0AE))
            px(handX + 3, handY + 1, blade)
            if (isActing) px(handX + 5, handY - 4, glow)
        }
        Hd2dWeaponStyle.WOLF_MORPHER_CLAW -> {
            // Purple Wolf gauntlet claw blades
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
            // Triforian Golden Power Staff with Pyramid trident finial
            for (step in -1..5) {
                px(handX + step, handY - step, MorphinGold)
            }
            px(handX + 5, handY - 6, Color(0xFFFFF59D))
            px(handX + 6, handY - 5, Color(0xFFFFF59D))
            px(handX + 6, handY - 6, Color.White)
            if (isActing) px(handX + 7, handY - 7, glow)
        }
        Hd2dWeaponStyle.POWER_BOW -> {
            // Iconic Pink & White MMPR Power Bow with glowing energy arrow
            px(handX + 1, handY - 3, Color.White)
            px(handX + 2, handY - 2, Color(0xFFEC4899))
            px(handX + 2, handY - 1, Color.White)
            px(handX + 2, handY, Color(0xFFEC4899))
            px(handX + 2, handY + 1, Color.White)
            px(handX + 1, handY + 2, Color.White)
            // Drawn bowstring & pink laser arrow
            px(handX, handY - 1, glow)
            px(handX + 3, handY - 1, Color.White)
            px(handX + 4, handY - 1, glow)
            if (isActing) {
                px(handX + 5, handY - 1, Color.White)
                px(handX + 6, handY - 1, glow)
            }
        }
        Hd2dWeaponStyle.HAWK_BLASTER,
        Hd2dWeaponStyle.CRIMSON_BLASTER,
        Hd2dWeaponStyle.TURBO_HAND_BLASTERS,
        Hd2dWeaponStyle.TURBO_THUNDER_CANNON,
        Hd2dWeaponStyle.TURBO_WIND_FIRE,
        Hd2dWeaponStyle.CENTURION_SYNERGIZER,
        -> {
            for (dx in 1..4) px(handX + dx, handY, palette.mouthSilver)
            for (dx in 2..4) px(handX + dx, handY - 1, palette.base)
            px(handX + 5, handY, glow)
            if (isActing) {
                px(handX + 6, handY, Color.White)
                px(handX + 7, handY, glow)
            }
        }
        Hd2dWeaponStyle.TURBO_STAR_CHARGERS -> {
            // Dual golden-yellow Turbo Star Chargers gauntlets
            for (dx in 1..3) {
                px(handX + dx, handY, MorphinGold)
                px(handX + dx, handY - 1, Color(0xFFFFF59D))
            }
            if (isActing) px(handX + 4, handY - 1, glow)
        }
        else -> {
            // Heroic Power Sword / Shadow Saber / Ninja Katana diagonal blade
            px(handX + 1, handY, MorphinGold)
            for (step in 1..6) {
                px(handX + step, handY - step, blade)
                if (isActing && step >= 2) {
                    px(handX + step - 1, handY - step, glow.copy(alpha = 0.8f))
                }
            }
            px(handX + 6, handY - 6, Color.White)
        }
    }
}

/**
 * Standalone animated HD-2D Battle Sprite showcase composable used on [com.example.ui.screens.RangerDetailScreen]
 * so players can admire both the Ranger's HD-2D Helmet and their live animated HD-2D Battle Sprite.
 */
@Composable
fun Hd2dRangerSpritePreview(
    rangerId: String,
    rangerName: String,
    fallbackDef: RangerDef? = null,
    suitFormId: String? = null,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "spritePreview_${rangerId}_${suitFormId ?: "classic"}")
    val idleWave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "previewIdleWave",
    )
    val spec = remember(rangerId, fallbackDef, suitFormId) {
        Hd2dRangerRegistry.resolve(rangerId, fallbackDef, suitFormId)
    }

    Canvas(
        modifier = modifier.semantics {
            contentDescription = "$rangerName animated HD-2D battle sprite"
        },
    ) {
        val cx = size.width * 0.48f
        val cy = size.height * 0.56f
        val scale = (min(size.width, size.height) / 108f).coerceIn(0.7f, 1.85f)

        // Glowing HD-2D Pedestal Ring under sprite boots
        drawOval(
            color = spec.palette.bloomAccent.copy(alpha = 0.35f),
            topLeft = Offset(cx - 32f * scale, cy + 28f * scale),
            size = Size(64f * scale, 14f * scale),
        )
        drawOval(
            color = MorphinGold.copy(alpha = 0.72f),
            topLeft = Offset(cx - 26f * scale, cy + 30f * scale),
            size = Size(52f * scale, 10f * scale),
        )

        drawHd2dRangerBattleSprite(
            center = Offset(cx, cy),
            rangerId = rangerId,
            fallbackDef = fallbackDef,
            isActing = true,
            isHit = false,
            isAttacking = false,
            idleWave = idleWave,
            scale = scale,
            suitFormId = suitFormId,
        )
    }
}
