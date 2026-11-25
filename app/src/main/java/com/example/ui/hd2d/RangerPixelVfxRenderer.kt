package com.example.ui.hd2d

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Decoupled, reusable Option B 90s arcade pixel-art VFX renderer.
 * Keeping energy trails, sparks, selection bursts, victory crests, and status reactions
 * separate from base Ranger sprites keeps memory lightweight while maximizing combat punch.
 */
fun DrawScope.drawRangerPixelVfx(
    origin: Offset,
    cell: Float,
    category: RangerAnimCategory,
    motif: RangerEnergyMotif,
    palette: Hd2dColorPalette,
    phase: Float,
    vfxIntensity: Float,
    weaponTipX: Int,
    weaponTipY: Int,
    flourishGlint: Boolean,
) {
    if (vfxIntensity <= 0.05f) return

    val primary = motifPrimaryColor(motif, palette)
    val secondary = motifSecondaryColor(motif, palette)
    val p = ((phase % 1f) + 1f) % 1f

    fun vpx(x: Int, y: Int, color: Color, alpha: Float = 1f) {
        if (x in -6..34 && y in -6..34) {
            drawRect(
                color = color.copy(alpha = (color.alpha * alpha).coerceIn(0f, 1f)),
                topLeft = Offset(origin.x + x * cell, origin.y + y * cell),
                size = Size(cell + 0.35f, cell + 0.35f),
            )
        }
    }

    // 1. Periodic Weapon / Flourish Sparkle Glint (Idle flourish, Selection, Victory)
    if (flourishGlint) {
        val gx = weaponTipX.coerceIn(14, 29)
        val gy = weaponTipY.coerceIn(2, 22)
        vpx(gx, gy, Color.White, vfxIntensity)
        vpx(gx - 1, gy, primary, vfxIntensity * 0.9f)
        vpx(gx + 1, gy, primary, vfxIntensity * 0.9f)
        vpx(gx, gy - 1, secondary, vfxIntensity * 0.9f)
        vpx(gx, gy + 1, secondary, vfxIntensity * 0.9f)
        if (vfxIntensity > 0.7f) {
            vpx(gx - 2, gy, Color.White, 0.7f)
            vpx(gx + 2, gy, Color.White, 0.7f)
            vpx(gx, gy - 2, primary, 0.75f)
            vpx(gx, gy + 2, primary, 0.75f)
        }
    }

    // 2. Category-Specific Arcade Pixel VFX Layer
    when (category) {
        RangerAnimCategory.SELECTION -> {
            // Snappy expanding 90s arcade selection burst ring + rising motif sparks
            val center = Offset(origin.x + 14f * cell, origin.y + 15f * cell)
            val radius = (11f + p * 8f) * cell
            drawCircle(
                color = primary.copy(alpha = (0.65f * (1f - p) * vfxIntensity).coerceIn(0f, 0.75f)),
                radius = radius,
                center = center,
                style = Stroke(width = cell * 0.95f),
            )
            // 4 crisp corner starburst pixels
            val spread = (5 + (p * 5f).toInt()).coerceIn(5, 11)
            vpx(14 - spread, 12 - spread / 2, Color.White, 0.95f * (1f - p * 0.5f))
            vpx(14 + spread, 10 - spread / 2, primary, 0.95f * (1f - p * 0.5f))
            vpx(14 - spread + 1, 21 + spread / 3, secondary, 0.85f * (1f - p * 0.5f))
            vpx(14 + spread, 20 + spread / 3, Color.White, 0.90f * (1f - p * 0.5f))
        }

        RangerAnimCategory.MOVEMENT -> {
            // Trailing pixel speed-lines behind the Ranger
            val trailAlpha = (0.72f * vfxIntensity).coerceIn(0.2f, 0.85f)
            for (row in listOf(9, 15, 22)) {
                val shift = ((p * 4f).toInt() + row) % 3
                vpx(2 - shift, row, primary, trailAlpha)
                vpx(1 - shift, row, secondary, trailAlpha * 0.75f)
                vpx(-shift, row, Color.White, trailAlpha * 0.5f)
            }
        }

        RangerAnimCategory.BASIC_ATTACK,
        RangerAnimCategory.WEAPON_ATTACK,
        -> {
            // Crisp pixel energy trail & impact burst ahead of the weapon
            val sx = (weaponTipX + 2).coerceIn(19, 30)
            val sy = weaponTipY.coerceIn(7, 21)
            vpx(sx, sy - 2, primary, 0.9f)
            vpx(sx + 1, sy - 1, Color.White, 1f)
            vpx(sx + 2, sy, secondary, 0.95f)
            vpx(sx + 1, sy + 1, Color.White, 1f)
            vpx(sx, sy + 2, primary, 0.85f)
        }

        RangerAnimCategory.SIGNATURE_ATTACK,
        RangerAnimCategory.SPECIAL_EFFECT,
        -> {
            // Full 90s arcade power-up aura pillars + motif energy particles
            val pulse = (sin(p * PI * 2.0).toFloat() + 1f) * 0.5f
            val auraCenter = Offset(origin.x + 14f * cell, origin.y + 16f * cell)
            drawCircle(
                color = primary.copy(alpha = (0.38f + pulse * 0.25f) * vfxIntensity),
                radius = (13.5f + pulse * 2.2f) * cell,
                center = auraCenter,
                style = Stroke(width = cell * 1.15f),
            )
            // Orbiting motif energy pixels
            for (i in 0 until 6) {
                val angle = (p * 2.0 * PI) + i * (PI / 3.0)
                val ox = (14 + cos(angle) * 12.0).toInt()
                val oy = (15 + sin(angle) * 11.0).toInt()
                vpx(ox, oy, if (i % 2 == 0) primary else Color.White, 0.92f)
                vpx(ox, oy + 1, secondary, 0.65f)
            }
        }

        RangerAnimCategory.DEFENSIVE_REACTION -> {
            // Crisp hexagonal-styled pixel energy guard barrier in front of Ranger
            val gx = 22
            for (y in 9..22) {
                val curve = if (y <= 11 || y >= 20) -1 else 0
                vpx(gx + curve, y, CyberCyan, 0.82f)
                if (y % 2 == 0) {
                    vpx(gx + curve + 1, y, Color.White, 0.72f)
                }
            }
        }

        RangerAnimCategory.DAMAGE_REACTION -> {
            // Sharp yellow-white hit-spark pixels around impact torso
            vpx(8, 12, Color.White, 0.95f)
            vpx(6, 10, MorphinGold, 0.90f)
            vpx(19, 15, Color.White, 0.95f)
            vpx(21, 13, Color(0xFFFF5252), 0.85f)
            vpx(7, 19, MorphinGold, 0.80f)
        }

        RangerAnimCategory.VICTORY -> {
            // Iconic Ranger-color celebratory pixel starburst motes rising behind the pose
            val lift = (p * 6f).toInt()
            vpx(4, (8 - lift + 6) % 10 + 1, primary, 0.90f)
            vpx(24, (11 - lift + 6) % 10 + 1, secondary, 0.90f)
            vpx(14, 0, Color.White, 0.95f)
            vpx(13, 1, primary, 0.80f)
            vpx(15, 1, primary, 0.80f)
        }

        RangerAnimCategory.IDLE,
        RangerAnimCategory.DEFEAT,
        -> Unit
    }
}

/**
 * Renders clean, non-obstructive pixel status-effect visual reactions on a Ranger sprite
 * (Burn embers, Stun stars, Sleep Z-motes, Poison droplets, Armor Break cracks, Shield halo).
 */
fun DrawScope.drawRangerStatusReactionOverlay(
    origin: Offset,
    cell: Float,
    reaction: RangerStatusVisualReaction,
    phase: Float,
) {
    if (reaction == RangerStatusVisualReaction.NONE) return
    val p = ((phase % 1f) + 1f) % 1f

    fun spx(x: Int, y: Int, color: Color, alpha: Float = 0.92f) {
        if (x in -4..32 && y in -4..32) {
            drawRect(
                color = color.copy(alpha = alpha),
                topLeft = Offset(origin.x + x * cell, origin.y + y * cell),
                size = Size(cell + 0.3f, cell + 0.3f),
            )
        }
    }

    when (reaction) {
        RangerStatusVisualReaction.BURN_SCORCH -> {
            val lift = (p * 5f).toInt()
            spx(7, 16 - lift, Color(0xFFFF6D00))
            spx(7, 17 - lift, Color(0xFFFFD54F))
            spx(20, 18 - ((lift + 2) % 5), Color(0xFFFF3D00))
            spx(20, 19 - ((lift + 2) % 5), Color(0xFFFFAB00))
        }
        RangerStatusVisualReaction.STUN_DAZE -> {
            // Classic 90s arcade orbiting stun stars above the chibi helmet
            for (i in 0..2) {
                val ang = p * 2.0 * PI + i * (2.0 * PI / 3.0)
                val sx = (14 + cos(ang) * 6.5).toInt()
                val sy = (0 + sin(ang) * 1.8).toInt()
                spx(sx, sy, if (i == 0) Color.White else MorphinGold)
            }
        }
        RangerStatusVisualReaction.SLEEP_DOZE -> {
            val floatY = (p * 4f).toInt()
            spx(21, 5 - floatY, CyberCyan)
            spx(22, 5 - floatY, CyberCyan)
            spx(21, 6 - floatY, Color.White)
            spx(22, 7 - floatY, CyberCyan)
        }
        RangerStatusVisualReaction.POISON_TOXIN -> {
            val rise = (p * 5f).toInt()
            spx(8, 22 - rise, Color(0xFFA855F7))
            spx(19, 20 - ((rise + 2) % 5), Color(0xFF4ADE80))
            spx(18, 21 - ((rise + 2) % 5), Color(0xFFA855F7))
        }
        RangerStatusVisualReaction.ARMOR_CRACK -> {
            // Crisp crimson fracture glyph at chest flank
            spx(18, 15, Color(0xFFFF5252))
            spx(19, 16, Color.White)
            spx(18, 17, Color(0xFFFF5252))
            spx(19, 18, Color(0xFFFF5252))
        }
        RangerStatusVisualReaction.GUARD_SHIELD -> {
            val pulse = (sin(p * PI * 2.0).toFloat() + 1f) * 0.5f
            drawCircle(
                color = CyberCyan.copy(alpha = 0.28f + pulse * 0.22f),
                radius = 15.5f * cell,
                center = Offset(origin.x + 14f * cell, origin.y + 15f * cell),
                style = Stroke(width = cell * 0.85f),
            )
        }
        RangerStatusVisualReaction.POWER_SURGE -> {
            val rise = (p * 6f).toInt()
            spx(6, 22 - rise, MorphinGold)
            spx(22, 23 - ((rise + 3) % 6), Color(0xFFFFF59D))
        }
        RangerStatusVisualReaction.NONE -> Unit
    }
}

private fun motifPrimaryColor(motif: RangerEnergyMotif, palette: Hd2dColorPalette): Color = when (motif) {
    RangerEnergyMotif.TYRANNO_FLAME -> Color(0xFFFF5252)
    RangerEnergyMotif.DRAGON_EMERALD -> DragonEmerald
    RangerEnergyMotif.LIGHTNING_ARC -> CyberCyan
    RangerEnergyMotif.CYBER_GRID -> Color(0xFF38F6FF)
    RangerEnergyMotif.CYCLONE_WIND -> Color(0xFF69F0AE)
    RangerEnergyMotif.HYDRO_WAVE -> Color(0xFF29B6F6)
    RangerEnergyMotif.EARTH_QUAKE -> MorphinGold
    RangerEnergyMotif.ARCANE_RUNES -> Color(0xFFFFB300)
    RangerEnergyMotif.SOLAR_FLARE -> Color(0xFFFFEA00)
    RangerEnergyMotif.STARLIGHT_STREAK -> Color(0xFFE0F7FA)
    RangerEnergyMotif.WOLF_SPIRIT -> Color(0xFFC084FC)
    RangerEnergyMotif.TURBO_EXHAUST -> Color(0xFFFF7043)
    RangerEnergyMotif.SONIC_PULSE -> Color(0xFFFFF176)
}

private fun motifSecondaryColor(motif: RangerEnergyMotif, palette: Hd2dColorPalette): Color = when (motif) {
    RangerEnergyMotif.TYRANNO_FLAME -> MorphinGold
    RangerEnergyMotif.DRAGON_EMERALD -> Color(0xFFFFF59D)
    RangerEnergyMotif.LIGHTNING_ARC -> Color.White
    RangerEnergyMotif.CYBER_GRID -> palette.bloomAccent
    RangerEnergyMotif.CYCLONE_WIND -> Color.White
    RangerEnergyMotif.HYDRO_WAVE -> Color(0xFFE0F7FA)
    RangerEnergyMotif.EARTH_QUAKE -> Color(0xFFFF8F00)
    RangerEnergyMotif.ARCANE_RUNES -> palette.weaponGlow
    RangerEnergyMotif.SOLAR_FLARE -> Color.White
    RangerEnergyMotif.STARLIGHT_STREAK -> palette.bloomAccent
    RangerEnergyMotif.WOLF_SPIRIT -> Color(0xFFE9D5FF)
    RangerEnergyMotif.TURBO_EXHAUST -> MorphinGold
    RangerEnergyMotif.SONIC_PULSE -> Color.White
}
