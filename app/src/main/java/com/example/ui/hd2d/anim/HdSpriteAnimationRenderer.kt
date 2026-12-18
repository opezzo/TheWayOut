package com.example.ui.hd2d.anim

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.combat.vfx.VfxPaletteTokens
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Crisp pixel-exact sprite-sheet frame renderer and reusable HD pixel-art VFX cue drawer for the
 * Ranger Saga HD Sprite-Sheet Animation Framework.
 *
 * Key guarantees:
 * - Renders sprite-sheet cells with `FilterQuality.None` (nearest-neighbor) so original HD
 *   pixel-art density is preserved without bilinear blurring.
 * - Aligns every frame to the character package's fixed [HdPivotPoint] and ground line so
 *   switching between Idle, Attack, Hit, Victory, and Defeat never pops vertically.
 * - All reusable Ranger and Dragonzord mechanical VFX cues strictly follow the Master Combat
 *   VFX Framework visual standard: pixel-snapped (`floor(x/px)*px`) clusters, `#05070C` ink
 *   accents, stepped highlight cores, and controlled localized radial bloom scaled dynamically
 *   to the sprite's rendered footprint.
 */
fun DrawScope.drawHdAnimatedSpriteFrame(
    atlasBitmap: ImageBitmap,
    pkg: HdCharacterAnimPackage,
    sample: HdSpriteAnimSample,
    groundCenter: Offset,
    drawWidthPx: Float,
    drawHeightPx: Float,
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null,
    flipHorizontal: Boolean = false,
) {
    val atlas = sample.sequence.atlas
    val col = atlas.cellColumn(sample.frameIndex)
    val row = atlas.cellRow(sample.frameIndex)
    val srcX = col * atlas.cellWidthPx
    val srcY = row * atlas.cellHeightPx

    if (srcX + atlas.cellWidthPx > atlasBitmap.width || srcY + atlas.cellHeightPx > atlasBitmap.height) {
        return
    }

    val dstW = drawWidthPx.roundToInt().coerceAtLeast(1)
    val dstH = drawHeightPx.roundToInt().coerceAtLeast(1)
    val dstLeft = (groundCenter.x - drawWidthPx * pkg.pivot.normalizedX).roundToInt()
    val dstTop = (groundCenter.y - drawHeightPx * pkg.pivot.groundAlignY).roundToInt()

    if (flipHorizontal) {
        withTransform({
            scale(scaleX = -1f, scaleY = 1f, pivot = groundCenter)
        }) {
            drawImage(
                image = atlasBitmap,
                srcOffset = IntOffset(srcX, srcY),
                srcSize = IntSize(atlas.cellWidthPx, atlas.cellHeightPx),
                dstOffset = IntOffset(dstLeft, dstTop),
                dstSize = IntSize(dstW, dstH),
                alpha = alpha.coerceIn(0f, 1f),
                colorFilter = colorFilter,
                filterQuality = FilterQuality.None,
            )
        }
    } else {
        drawImage(
            image = atlasBitmap,
            srcOffset = IntOffset(srcX, srcY),
            srcSize = IntSize(atlas.cellWidthPx, atlas.cellHeightPx),
            dstOffset = IntOffset(dstLeft, dstTop),
            dstSize = IntSize(dstW, dstH),
            alpha = alpha.coerceIn(0f, 1f),
            colorFilter = colorFilter,
            filterQuality = FilterQuality.None,
        )
    }
}

/**
 * Reusable HD Pixel Art with Cinematic Lighting VFX cue pass decoupled from sprite sheets.
 * Anchors effects dynamically onto the character's current cell frame coordinates and scales
 * strictly proportionally to [drawWidthPx] so cues stay clean across every UI screen & arena.
 */
fun DrawScope.drawHdSpriteVfxCue(
    sample: HdSpriteAnimSample,
    pkg: HdCharacterAnimPackage,
    groundCenter: Offset,
    drawWidthPx: Float,
    drawHeightPx: Float,
    primaryColor: Color = DragonEmerald,
    accentColor: Color = MorphinGold,
    flipHorizontal: Boolean = false,
    equippedAlternateWeaponId: String? = null,
) {
    val frame = sample.frameMeta
    if (frame.vfxCue == HdVfxCueType.NONE || frame.vfxIntensity <= 0.01f) return

    val cellLeft = groundCenter.x - drawWidthPx * pkg.pivot.normalizedX
    val cellTop = groundCenter.y - drawHeightPx * pkg.pivot.groundAlignY
    val anchor = Offset(
        x = cellLeft + drawWidthPx * frame.vfxAnchorX,
        y = cellTop + drawHeightPx * frame.vfxAnchorY,
    )
    val resolvedCue = if (
        frame.vfxCue == HdVfxCueType.RANGER_MELODY_WAVE &&
        MmprGreenWeaponOverlay.isMachineDragonDaggerEquipped(pkg.entityId, equippedAlternateWeaponId)
    ) {
        HdVfxCueType.RANGER_MECHA_SONIC_SAW
    } else {
        frame.vfxCue
    }
    drawRangerChoreographyVfxCue(
        cue = resolvedCue,
        anchor = anchor,
        drawWidthPx = drawWidthPx,
        primaryColor = primaryColor,
        accentColor = accentColor,
        intensity = frame.vfxIntensity,
        phase = sample.normalizedProgress,
        flipHorizontal = flipHorizontal,
        flipPivot = groundCenter,
    )
}

/**
 * Shared pixel-snapped `#05070C`-outlined HD VFX cue renderer used by both sprite-sheet Rangers
 * ([drawHdSpriteVfxCue]) and Option B choreographed Rangers ([com.example.ui.hd2d.OptionBChoreographyRenderer]).
 */
fun DrawScope.drawRangerChoreographyVfxCue(
    cue: HdVfxCueType,
    anchor: Offset,
    drawWidthPx: Float,
    primaryColor: Color = DragonEmerald,
    accentColor: Color = MorphinGold,
    intensity: Float = 1f,
    phase: Float = 0.5f,
    flipHorizontal: Boolean = false,
    flipPivot: Offset = anchor,
) {
    if (cue == HdVfxCueType.NONE || intensity <= 0.01f) return
    val px = (drawWidthPx / 44f).coerceIn(1.8f, 4.8f)
    val clampedIntensity = intensity.coerceIn(0.1f, 1f)

    val renderCue: DrawScope.() -> Unit = {
        val intensity = clampedIntensity
        when (cue) {
        HdVfxCueType.NONE -> Unit

        // --- RANGER REUSABLE HD PIXEL VFX CUES ---
        HdVfxCueType.RANGER_GRID_SPARK -> {
            drawControlledCueBloom(anchor, px * 6.5f, primaryColor, 0.36f * intensity)
            drawOutlinedPixelStar(anchor, px * 1.25f, Color.White.copy(alpha = intensity), primaryColor.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_WEAPON_SLASH -> {
            drawControlledCueBloom(anchor, px * 8.5f, primaryColor, 0.34f * intensity)
            val arcR = px * 8.2f
            val steps = 9
            for (i in 0 until steps) {
                val frac = i.toFloat() / (steps - 1)
                val theta = (-58.0 + frac * 116.0) * PI / 180.0
                val sx = anchor.x + cos(theta).toFloat() * arcR
                val sy = anchor.y + sin(theta).toFloat() * arcR
                val thick = (1f - kotlin.math.abs(frac - 0.5f) * 1.4f).coerceIn(0.45f, 1.25f)
                snapCuePixel(sx - px * 0.5f, sy - px * 0.5f, 2.2f * thick, 2.2f * thick, px, VfxPaletteTokens.InkOutline.copy(alpha = 0.78f * intensity))
                snapCuePixel(sx, sy, 1.5f * thick, 1.5f * thick, px, primaryColor.copy(alpha = 0.90f * intensity))
                snapCuePixel(sx, sy, 0.85f * thick, 0.85f * thick, px, Color.White.copy(alpha = 0.95f * intensity))
            }
            drawOutlinedPixelStar(Offset(anchor.x + arcR * 0.55f, anchor.y - px * 1.8f), px * 1.15f, Color.White.copy(alpha = intensity), accentColor.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_MELODY_WAVE -> {
            drawControlledCueBloom(anchor, px * 8f, primaryColor, 0.30f * intensity)
            // Pixel-snapped acoustic diamond wave pulses + music sparkle motes
            for (ring in 0..2) {
                val r = px * (4.2f + ring * 3.0f + ((phase * 3f + ring * 0.33f) % 1f) * 2.8f)
                val ringAlpha = (0.76f - ring * 0.20f) * intensity
                val c = Offset(anchor.x + ring * px * 2.0f, anchor.y - ring * px * 0.5f)
                val col = if (ring % 2 == 0) primaryColor.copy(alpha = ringAlpha) else accentColor.copy(alpha = ringAlpha)
                drawPixelSteppedRing(c, r, r, 10, px * 0.85f, col)
            }
            drawOutlinedPixelMote(anchor.x + px * 4.5f, anchor.y - px * 3.5f, px, Color.White.copy(alpha = intensity))
            drawOutlinedPixelMote(anchor.x + px * 8.0f, anchor.y - px * 6.0f, px * 1.1f, accentColor.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_RESONANCE_SURGE -> {
            drawControlledCueBloom(anchor, px * 11.5f, primaryColor, 0.44f * intensity)
            for (i in 0 until 6) {
                val angle = (i * 60.0 + phase * 180.0) * PI / 180.0
                val sx = anchor.x + cos(angle).toFloat() * px * 7.8f
                val sy = anchor.y + sin(angle).toFloat() * px * 7.8f
                drawOutlinedPixelMote(sx, sy, px * 1.15f, (if (i % 2 == 0) Color.White else accentColor).copy(alpha = intensity))
            }
            drawOutlinedPixelStar(anchor, px * 1.4f, Color.White.copy(alpha = intensity), accentColor.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_IMPACT_FLASH -> {
            drawControlledCueBloom(anchor, px * 7.5f, accentColor, 0.38f * intensity)
            drawOutlinedPixelStar(anchor, px * 1.85f, Color.White.copy(alpha = intensity), accentColor.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_VICTORY_SHINE -> {
            drawControlledCueBloom(anchor, px * 6.5f, accentColor, 0.30f * intensity)
            drawOutlinedPixelStar(anchor, px * 1.55f, Color.White.copy(alpha = intensity), accentColor.copy(alpha = intensity))
            drawOutlinedPixelStar(
                Offset(anchor.x + px * 8.5f, anchor.y + px * 3.2f),
                px * 1.0f,
                Color.White.copy(alpha = intensity * 0.82f),
                primaryColor.copy(alpha = intensity * 0.82f),
            )
        }

        HdVfxCueType.RANGER_MODE_TRANSFORM_FLASH -> {
            drawControlledCueBloom(anchor, px * 9.5f, MorphinGold, 0.45f * intensity)
            drawControlledCueBloom(anchor, px * 6.5f, primaryColor, 0.52f * intensity)
            drawOutlinedPixelStar(anchor, px * 2.2f, Color.White.copy(alpha = intensity), MorphinGold.copy(alpha = intensity))
            for (i in 0 until 6) {
                val ang = (i * 60.0) * PI / 180.0
                val dist = px * (5.5f + (i % 2) * 2.5f)
                val sx = anchor.x + cos(ang).toFloat() * dist
                val sy = anchor.y + sin(ang).toFloat() * dist
                snapCuePixel(sx, sy, 1.6f, 1.6f, px, primaryColor.copy(alpha = intensity))
            }
        }

        HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK -> {
            drawControlledCueBloom(anchor, px * 8.2f, CyberCyan, 0.36f * intensity)
            drawPixelSteppedRing(anchor, px * 5.6f, px * 7.2f, 6, px * 0.95f, MorphinGold.copy(alpha = 0.92f * intensity))
            drawPixelSteppedRing(anchor, px * 4.2f, px * 5.6f, 6, px * 0.70f, CyberCyan.copy(alpha = 0.85f * intensity))
            drawOutlinedPixelStar(
                Offset(anchor.x + px * 1.8f, anchor.y - px * 2.2f),
                px * 1.15f,
                Color.White.copy(alpha = intensity),
                CyberCyan.copy(alpha = intensity),
            )
        }

        HdVfxCueType.RANGER_THUNDER_ARC -> {
            val boltCol = Color(0xFFFDE047)
            drawControlledCueBloom(anchor, px * 9.2f, primaryColor, 0.40f * intensity)
            for (b in -1..1) {
                val zig = if ((b + (phase * 6f).toInt()) % 2 == 0) px * 2.0f else -px * 2.0f
                val p0 = Offset(anchor.x - px * 4.2f, anchor.y + b * px * 2.6f)
                val p1 = Offset(anchor.x + zig, anchor.y + b * px * 1.4f - px * 1.8f)
                val p2 = Offset(anchor.x + px * 6.4f, anchor.y + b * px * 2.4f)
                drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.82f * intensity), p0, p1, strokeWidth = px * 1.6f, cap = StrokeCap.Square)
                drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.82f * intensity), p1, p2, strokeWidth = px * 1.4f, cap = StrokeCap.Square)
                val lineCol = if (b == 0) Color.White else boltCol
                drawLine(lineCol.copy(alpha = intensity), p0, p1, strokeWidth = px * 0.9f, cap = StrokeCap.Square)
                drawLine(primaryColor.copy(alpha = intensity), p1, p2, strokeWidth = px * 0.8f, cap = StrokeCap.Square)
            }
            drawOutlinedPixelStar(anchor, px * 1.35f, Color.White.copy(alpha = intensity), boltCol.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_HYDRO_WAVE -> {
            val aquaCol = Color(0xFF38BDF8)
            drawControlledCueBloom(anchor, px * 9.0f, aquaCol, 0.36f * intensity)
            val waveR = px * 7.8f
            for (i in 0 until 8) {
                val frac = i / 7f
                val a = (-72.0 + frac * 144.0) * PI / 180.0
                val wx = anchor.x + cos(a).toFloat() * waveR
                val wy = anchor.y + sin(a).toFloat() * waveR * 0.82f
                snapCuePixel(wx - px * 0.55f, wy - px * 0.55f, 2.1f, 2.1f, px, VfxPaletteTokens.InkOutline.copy(alpha = 0.78f * intensity))
                snapCuePixel(wx, wy, 1.4f, 1.4f, px, aquaCol.copy(alpha = 0.92f * intensity))
                if (i % 2 == 1) {
                    drawOutlinedPixelMote(wx + px * 1.6f, wy - px * 1.4f, px * 0.95f, Color.White.copy(alpha = intensity * 0.9f))
                }
            }
        }

        HdVfxCueType.RANGER_WIND_CYCLONE -> {
            drawControlledCueBloom(anchor, px * 9.5f, primaryColor, 0.34f * intensity)
            for (spiral in 0 until 3) {
                val baseA = (phase * 360.0 + spiral * 120.0) * PI / 180.0
                for (step in 0 until 5) {
                    val r = px * (2.6f + step * 1.6f)
                    val a = baseA + step * 0.55
                    val x = anchor.x + cos(a).toFloat() * r
                    val y = anchor.y + sin(a).toFloat() * r * 0.68f - step * px * 0.7f
                    val col = if (step % 2 == 0) Color.White else primaryColor
                    drawOutlinedPixelMote(x, y, px * (0.85f + step * 0.1f), col.copy(alpha = intensity * 0.92f))
                }
            }
        }

        HdVfxCueType.RANGER_PYRO_FLARE -> {
            val ember = Color(0xFFFB923C)
            val gold = Color(0xFFFDE047)
            drawControlledCueBloom(anchor, px * 10.2f, ember, 0.44f * intensity)
            for (i in 0 until 7) {
                val deg = (-80.0 + i * 26.0) * PI / 180.0
                val dist = px * (4.0f + ((i + (phase * 5f).toInt()) % 3) * 2.1f)
                val fx = anchor.x + cos(deg).toFloat() * dist
                val fy = anchor.y + sin(deg).toFloat() * dist - px * (1.2f + (i % 2) * 1.4f)
                val col = when (i % 3) {
                    0 -> Color.White
                    1 -> gold
                    else -> ember
                }
                drawOutlinedPixelMote(fx, fy, px * 1.15f, col.copy(alpha = intensity))
            }
            drawOutlinedPixelStar(anchor, px * 1.65f, Color.White.copy(alpha = intensity), gold.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_CHRONO_DIAL -> {
            val chronoRose = Color(0xFFF472B6)
            drawControlledCueBloom(anchor, px * 9.0f, chronoRose, 0.36f * intensity)
            drawPixelSteppedRing(anchor, px * 6.4f, px * 6.4f, 12, px * 0.85f, CyberCyan.copy(alpha = 0.90f * intensity))
            val handAngleA = (phase * 360.0) * PI / 180.0
            val handAngleB = (phase * 720.0 - 90.0) * PI / 180.0
            val tipA = Offset(anchor.x + cos(handAngleA).toFloat() * px * 5.0f, anchor.y + sin(handAngleA).toFloat() * px * 5.0f)
            val tipB = Offset(anchor.x + cos(handAngleB).toFloat() * px * 3.6f, anchor.y + sin(handAngleB).toFloat() * px * 3.6f)
            drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.82f * intensity), anchor, tipA, strokeWidth = px * 1.5f, cap = StrokeCap.Square)
            drawLine(Color.White.copy(alpha = intensity), anchor, tipA, strokeWidth = px * 0.8f, cap = StrokeCap.Square)
            drawLine(chronoRose.copy(alpha = intensity), anchor, tipB, strokeWidth = px * 0.9f, cap = StrokeCap.Square)
            drawOutlinedPixelStar(anchor, px * 1.15f, Color.White.copy(alpha = intensity), chronoRose.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_LASER_BOLT -> {
            drawControlledCueBloom(anchor, px * 7.8f, primaryColor, 0.42f * intensity)
            val start = Offset(anchor.x - px * 1.5f, anchor.y)
            val end = Offset(anchor.x + px * 10.8f, anchor.y - px * 0.6f)
            drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.85f * intensity), start, end, strokeWidth = px * 2.4f, cap = StrokeCap.Square)
            drawLine(primaryColor.copy(alpha = 0.95f * intensity), start, end, strokeWidth = px * 1.5f, cap = StrokeCap.Square)
            drawLine(Color.White.copy(alpha = intensity), start, end, strokeWidth = px * 0.7f, cap = StrokeCap.Square)
            drawOutlinedPixelStar(anchor, px * 1.4f, Color.White.copy(alpha = intensity), accentColor.copy(alpha = intensity))
            drawOutlinedPixelMote(end.x + px * 1.2f, end.y, px * 0.95f, Color.White.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_SEISMIC_CRUSH -> {
            drawControlledCueBloom(anchor, px * 9.5f, accentColor, 0.38f * intensity)
            for (i in -3..3) {
                val rx = anchor.x + i * px * 2.6f
                val ry = anchor.y + px * (2.8f - kotlin.math.abs(i) * 0.6f)
                val hLift = px * ((3 - kotlin.math.abs(i)) * 1.5f * (0.4f + 0.6f * sin(phase * PI).toFloat()))
                drawOutlinedPixelMote(rx, ry - hLift, px * 1.2f, (if (i % 2 == 0) accentColor else primaryColor).copy(alpha = intensity))
            }
            drawPixelSteppedRing(Offset(anchor.x, anchor.y + px * 2.5f), px * 8.4f, px * 2.6f, 10, px * 0.9f, accentColor.copy(alpha = 0.88f * intensity))
            drawOutlinedPixelStar(anchor, px * 1.45f, Color.White.copy(alpha = intensity), primaryColor.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_SOLAR_SEAL -> {
            drawControlledCueBloom(anchor, px * 11.0f, MorphinGold, 0.44f * intensity)
            drawPixelSteppedRing(anchor, px * 7.0f, px * 7.0f, 8, px * 0.9f, MorphinGold.copy(alpha = 0.92f * intensity))
            for (i in 0 until 8) {
                val a = (i * 45.0 + phase * 90.0) * PI / 180.0
                val p1 = Offset(anchor.x + cos(a).toFloat() * px * 3.0f, anchor.y + sin(a).toFloat() * px * 3.0f)
                val p2 = Offset(anchor.x + cos(a).toFloat() * px * 8.4f, anchor.y + sin(a).toFloat() * px * 8.4f)
                drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.72f * intensity), p1, p2, strokeWidth = px * 1.4f, cap = StrokeCap.Square)
                drawLine((if (i % 2 == 0) Color.White else MorphinGold).copy(alpha = intensity), p1, p2, strokeWidth = px * 0.75f, cap = StrokeCap.Square)
            }
            drawOutlinedPixelStar(anchor, px * 1.75f, Color.White.copy(alpha = intensity), MorphinGold.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_SHADOW_SLASH -> {
            val shadowViolet = Color(0xFF9333EA)
            drawControlledCueBloom(anchor, px * 9.2f, shadowViolet, 0.42f * intensity)
            val arcR = px * 9.0f
            for (i in 0 until 10) {
                val frac = i / 9f
                val a = (-65.0 + frac * 130.0) * PI / 180.0
                val sx = anchor.x + cos(a).toFloat() * arcR
                val sy = anchor.y + sin(a).toFloat() * arcR * 0.9f
                snapCuePixel(sx - px * 0.55f, sy - px * 0.55f, 2.4f, 2.4f, px, VfxPaletteTokens.InkOutline.copy(alpha = 0.90f * intensity))
                snapCuePixel(sx, sy, 1.5f, 1.5f, px, shadowViolet.copy(alpha = 0.92f * intensity))
                if (i in 3..6) {
                    snapCuePixel(sx, sy, 0.85f, 0.85f, px, primaryColor.copy(alpha = intensity))
                }
            }
            drawOutlinedPixelStar(Offset(anchor.x + arcR * 0.6f, anchor.y), px * 1.3f, Color.White.copy(alpha = intensity), shadowViolet.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_SONIC_RING -> {
            drawControlledCueBloom(anchor, px * 8.8f, primaryColor, 0.36f * intensity)
            for (r in 0..2) {
                val rad = px * (3.6f + r * 2.8f + ((phase * 2.5f + r * 0.33f) % 1f) * 2.2f)
                val col = (if (r % 2 == 0) CyberCyan else primaryColor).copy(alpha = (0.88f - r * 0.22f) * intensity)
                drawPixelSteppedRing(Offset(anchor.x + r * px * 1.6f, anchor.y), rad * 0.72f, rad, 10, px * 0.85f, col)
            }
            drawOutlinedPixelStar(anchor, px * 1.3f, Color.White.copy(alpha = intensity), CyberCyan.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_AEGIS_BARRIER -> {
            drawControlledCueBloom(anchor, px * 9.0f, CyberCyan, 0.40f * intensity)
            drawPixelSteppedRing(anchor, px * 6.2f, px * 8.2f, 6, px * 1.0f, CyberCyan.copy(alpha = 0.95f * intensity))
            drawPixelSteppedRing(anchor, px * 4.4f, px * 6.0f, 6, px * 0.75f, MorphinGold.copy(alpha = 0.90f * intensity))
            drawOutlinedPixelStar(Offset(anchor.x, anchor.y - px * 2.4f), px * 1.25f, Color.White.copy(alpha = intensity), CyberCyan.copy(alpha = intensity))
        }

        HdVfxCueType.RANGER_MECHA_SONIC_SAW -> {
            val sawCrimson = Color(0xFFE11D48)
            val brassGold = Color(0xFFF59E0B)
            drawControlledCueBloom(anchor, px * 9.6f, sawCrimson, 0.40f * intensity)
            // Spinning serrated brass cog-teeth ring radiating forward from the Machine Dragon Dagger resonator
            val teeth = 8
            val spinRad = phase * 360.0 * PI / 180.0
            for (ring in 0..1) {
                val baseR = px * (4.6f + ring * 3.4f)
                val ringCenter = Offset(anchor.x + ring * px * 2.4f, anchor.y)
                val ringCol = if (ring == 0) brassGold else sawCrimson
                drawPixelSteppedRing(ringCenter, baseR, baseR, 12, px * 0.85f, ringCol.copy(alpha = (0.90f - ring * 0.16f) * intensity))
                for (t in 0 until teeth) {
                    val a = spinRad + t * (2.0 * PI / teeth)
                    val tx = ringCenter.x + cos(a).toFloat() * (baseR + px * 1.5f)
                    val ty = ringCenter.y + sin(a).toFloat() * (baseR + px * 1.5f)
                    snapCuePixel(tx - px * 0.45f, ty - px * 0.45f, 1.9f, 1.9f, px, VfxPaletteTokens.InkOutline.copy(alpha = 0.80f * intensity))
                    snapCuePixel(tx, ty, 1.1f, 1.1f, px, (if (t % 2 == 0) brassGold else sawCrimson).copy(alpha = intensity))
                }
            }
            drawOutlinedPixelStar(anchor, px * 1.55f, Color.White.copy(alpha = intensity), sawCrimson.copy(alpha = intensity))
        }

        // --- DRAGONZORD 6 REUSABLE MECHANICAL HD PIXEL VFX CATEGORIES ---
        HdVfxCueType.ZORD_DRILL_IMPACT -> {
            drawControlledCueBloom(anchor, px * 8.5f, CyberCyan, 0.38f * intensity)
            for (i in 0..2) {
                val r = px * (3.8f + i * 2.8f)
                val col = (if (i == 0) Color.White else CyberCyan).copy(alpha = (0.85f - i * 0.22f) * intensity)
                drawPixelSteppedRing(anchor, r * 0.55f, r, 10, px * 0.9f, col)
            }
            for (i in 0 until 5) {
                val ang = (-50.0 + i * 25.0) * PI / 180.0
                val dist = px * (6.2f + (i % 2) * 3.0f)
                val ex = anchor.x + cos(ang).toFloat() * dist
                val ey = anchor.y + sin(ang).toFloat() * dist
                drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.72f * intensity), anchor, Offset(ex, ey), strokeWidth = px * 1.7f, cap = StrokeCap.Square)
                drawLine((if (i % 2 == 0) MorphinGold else Color.White).copy(alpha = intensity), anchor, Offset(ex, ey), strokeWidth = px * 0.9f, cap = StrokeCap.Square)
            }
        }

        HdVfxCueType.ZORD_TAIL_SWEEP -> {
            drawControlledCueBloom(anchor, px * 9.5f, primaryColor, 0.34f * intensity)
            val rx = px * 10.5f
            val ry = px * 6.5f
            val steps = 10
            for (i in 0 until steps) {
                val frac = i.toFloat() / (steps - 1)
                val theta = (-30.0 + frac * 110.0) * PI / 180.0
                val sx = anchor.x - rx * 0.25f + cos(theta).toFloat() * rx
                val sy = anchor.y + sin(theta).toFloat() * ry
                snapCuePixel(sx - px * 0.6f, sy - px * 0.6f, 2.5f, 2.5f, px, VfxPaletteTokens.InkOutline.copy(alpha = 0.78f * intensity))
                snapCuePixel(sx, sy, 1.8f, 1.8f, px, primaryColor.copy(alpha = 0.88f * intensity))
                snapCuePixel(sx, sy, 0.95f, 0.95f, px, Color.White.copy(alpha = 0.94f * intensity))
            }
            drawOutlinedPixelMote(anchor.x + px * 3.8f, anchor.y + px * 1.8f, px * 1.25f, MorphinGold.copy(alpha = intensity))
            drawOutlinedPixelMote(anchor.x + px * 6.5f, anchor.y - px * 1.8f, px * 1.1f, Color.White.copy(alpha = intensity))
        }

        HdVfxCueType.ZORD_ENERGY_PULSE -> {
            drawControlledCueBloom(anchor, px * 9.0f, RangerCrimson, 0.44f * intensity)
            drawOutlinedPixelStar(anchor, px * 1.35f, Color.White.copy(alpha = intensity), RangerCrimson.copy(alpha = intensity))
        }

        HdVfxCueType.ZORD_MECHANICAL_IMPACT -> {
            drawPixelSteppedRing(anchor, px * 9.5f, px * 2.4f, 12, px * 0.95f, MorphinGold.copy(alpha = 0.80f * intensity))
            for (i in -2..2) {
                val dx = i * px * 3.8f
                val dy = -px * (2.2f + kotlin.math.abs(i) * 1.2f)
                drawOutlinedPixelMote(anchor.x + dx, anchor.y + dy, px * 1.1f, (if (i % 2 == 0) Color.White else MorphinGold).copy(alpha = intensity))
            }
        }

        HdVfxCueType.ZORD_ATTACK_FLASH -> {
            drawControlledCueBloom(anchor, px * 9.0f, MorphinGold, 0.46f * intensity)
            drawOutlinedPixelStar(anchor, px * 2.1f, Color.White.copy(alpha = intensity), MorphinGold.copy(alpha = intensity))
        }

        HdVfxCueType.ZORD_SPECIAL_FINISHER -> {
            drawControlledCueBloom(anchor, px * 12.5f, DragonEmerald, 0.46f * intensity)
            for (i in 0 until 8) {
                val angle = (i * 45.0 + phase * 120.0) * PI / 180.0
                val inner = px * 3.8f
                val outer = px * 11.2f
                val st = Offset(anchor.x + cos(angle).toFloat() * inner, anchor.y + sin(angle).toFloat() * inner)
                val en = Offset(anchor.x + cos(angle).toFloat() * outer, anchor.y + sin(angle).toFloat() * outer)
                drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.72f * intensity), st, en, strokeWidth = px * 2.0f, cap = StrokeCap.Square)
                drawLine((if (i % 2 == 0) MorphinGold else CyberCyan).copy(alpha = intensity), st, en, strokeWidth = px * 1.1f, cap = StrokeCap.Square)
            }
            drawOutlinedPixelStar(anchor, px * 1.7f, Color.White.copy(alpha = intensity), RangerCrimson.copy(alpha = intensity))
        }

        // --- MACHINE MOON BASE WAVE 2-3 ENEMY & BOSS REUSABLE PIXEL VFX CUES ---
        HdVfxCueType.MONDO_EAR_SPARKS -> {
            // Twin temple/ear electrical sparks shooting furiously outward from BOTH ears below King Mondo's crown
            val earSpanX = drawWidthPx * 0.135f
            val sparkCyan = Color(0xFF7DD3FC)
            val sparkAmber = Color(0xFFFDE047)
            for (dir in listOf(-1f, 1f)) {
                val earPos = Offset(anchor.x + dir * earSpanX, anchor.y)
                drawControlledCueBloom(earPos, px * 5.2f, sparkCyan, 0.34f * intensity)
                drawOutlinedPixelStar(earPos, px * 1.1f, Color.White.copy(alpha = intensity), sparkCyan.copy(alpha = intensity))
                for (ray in 0 until 4) {
                    val deg = (-28.0 + ray * 18.0) * PI / 180.0
                    val len = px * (5.2f + ((ray + (phase * 7f).toInt()) % 3) * 2.4f)
                    val mid = Offset(
                        earPos.x + dir * cos(deg).toFloat() * len * 0.55f,
                        earPos.y + sin(deg).toFloat() * len * 0.55f + (if (ray % 2 == 0) -px else px),
                    )
                    val tip = Offset(
                        earPos.x + dir * cos(deg).toFloat() * len,
                        earPos.y + sin(deg).toFloat() * len,
                    )
                    drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.78f * intensity), earPos, mid, strokeWidth = px * 1.45f, cap = StrokeCap.Square)
                    drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.78f * intensity), mid, tip, strokeWidth = px * 1.25f, cap = StrokeCap.Square)
                    val col = if (ray % 2 == 0) Color.White else sparkCyan
                    drawLine(col.copy(alpha = intensity), earPos, mid, strokeWidth = px * 0.78f, cap = StrokeCap.Square)
                    drawLine(col.copy(alpha = intensity * 0.92f), mid, tip, strokeWidth = px * 0.65f, cap = StrokeCap.Square)
                    drawOutlinedPixelMote(
                        tip.x + dir * px * (1.5f + phase * 3.2f),
                        tip.y + px * 0.8f * (ray - 1.5f),
                        px * 0.85f,
                        (if (ray == 0) sparkAmber else Color.White).copy(alpha = intensity * 0.9f),
                    )
                }
            }
        }

        HdVfxCueType.ENEMY_TELEGRAPH_LOCK -> {
            drawControlledCueBloom(anchor, px * 7.2f, RangerCrimson, 0.34f * intensity)
            drawPixelSteppedRing(anchor, px * 5.2f, px * 5.2f, 8, px * 0.85f, RangerCrimson.copy(alpha = 0.92f * intensity))
            drawOutlinedPixelStar(anchor, px * 1.35f, Color.White.copy(alpha = intensity), MorphinGold.copy(alpha = intensity))
        }

        HdVfxCueType.ENEMY_BOMB_FUSE_TICK -> {
            drawControlledCueBloom(anchor, px * 6.8f, MorphinGold, 0.42f * intensity)
            drawOutlinedPixelStar(anchor, px * 1.45f, Color.White.copy(alpha = intensity), RangerCrimson.copy(alpha = intensity))
            for (i in 0 until 4) {
                val a = (i * 90.0 + phase * 240.0) * PI / 180.0
                drawOutlinedPixelMote(
                    anchor.x + cos(a).toFloat() * px * 4.2f,
                    anchor.y + sin(a).toFloat() * px * 4.2f,
                    px * 0.9f,
                    (if (i % 2 == 0) MorphinGold else RangerCrimson).copy(alpha = intensity),
                )
            }
        }

        HdVfxCueType.ENEMY_SHIELD_TETHER -> {
            drawControlledCueBloom(anchor, px * 8.0f, CyberCyan, 0.36f * intensity)
            drawPixelSteppedRing(anchor, px * 6.0f, px * 7.2f, 6, px * 0.9f, CyberCyan.copy(alpha = 0.92f * intensity))
            drawPixelSteppedRing(anchor, px * 4.4f, px * 5.2f, 6, px * 0.7f, MorphinGold.copy(alpha = 0.85f * intensity))
        }

        HdVfxCueType.ENEMY_INTERRUPT_SHATTER -> {
            drawControlledCueBloom(anchor, px * 8.2f, MorphinGold, 0.42f * intensity)
            for (i in 0 until 6) {
                val a = (i * 60.0 + phase * 90.0) * PI / 180.0
                val dist = px * (3.5f + phase * 6.5f)
                drawOutlinedPixelMote(
                    anchor.x + cos(a).toFloat() * dist,
                    anchor.y + sin(a).toFloat() * dist,
                    px * 1.05f,
                    (if (i % 2 == 0) Color.White else MorphinGold).copy(alpha = intensity),
                )
            }
            drawOutlinedPixelStar(anchor, px * 1.6f, Color.White.copy(alpha = intensity), CyberCyan.copy(alpha = intensity))
        }

        HdVfxCueType.BOSS_PHASE_SURGE -> {
            drawControlledCueBloom(anchor, px * 10.5f, RangerCrimson, 0.42f * intensity)
            drawPixelSteppedRing(anchor, px * 7.5f, px * 7.5f, 10, px * 0.95f, MorphinGold.copy(alpha = 0.9f * intensity))
            drawOutlinedPixelStar(anchor, px * 1.8f, Color.White.copy(alpha = intensity), RangerCrimson.copy(alpha = intensity))
        }

        HdVfxCueType.BOSS_MONOCLE_ORBITAL_BEAM -> {
            drawControlledCueBloom(anchor, px * 8.5f, Color(0xFFEC4899), 0.44f * intensity)
            val top = Offset(anchor.x, anchor.y - px * 16f)
            drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.75f * intensity), top, anchor, strokeWidth = px * 2.8f, cap = StrokeCap.Square)
            drawLine(Color(0xFFEC4899).copy(alpha = 0.92f * intensity), top, anchor, strokeWidth = px * 1.6f, cap = StrokeCap.Square)
            drawLine(Color.White.copy(alpha = intensity), top, anchor, strokeWidth = px * 0.7f, cap = StrokeCap.Square)
            drawOutlinedPixelStar(anchor, px * 1.6f, Color.White.copy(alpha = intensity), Color(0xFFEC4899).copy(alpha = intensity))
        }

        HdVfxCueType.BOSS_DAMOCLES_LIGHTNING,
        HdVfxCueType.ENV_CAPACITOR_ARC,
        -> {
            drawControlledCueBloom(anchor, px * 9.5f, CyberCyan, 0.42f * intensity)
            for (i in -1..1) {
                val st = Offset(anchor.x + i * px * 2.5f, anchor.y - px * 8.5f)
                val mid = Offset(anchor.x + (i * 1.5f + if (i == 0) 1.5f else -1f) * px, anchor.y - px * 2.5f)
                val en = Offset(anchor.x - px * 4.5f + i * px * 2f, anchor.y + px * 4.5f)
                drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.75f * intensity), st, mid, strokeWidth = px * 1.7f, cap = StrokeCap.Square)
                drawLine(VfxPaletteTokens.InkOutline.copy(alpha = 0.75f * intensity), mid, en, strokeWidth = px * 1.5f, cap = StrokeCap.Square)
                drawLine(CyberCyan.copy(alpha = intensity), st, mid, strokeWidth = px * 0.95f, cap = StrokeCap.Square)
                drawLine(Color.White.copy(alpha = intensity), mid, en, strokeWidth = px * 0.8f, cap = StrokeCap.Square)
            }
            drawOutlinedPixelStar(anchor, px * 1.65f, Color.White.copy(alpha = intensity), MorphinGold.copy(alpha = intensity))
        }

        HdVfxCueType.ENV_STEAM_VENT -> {
            drawControlledCueBloom(anchor, px * 7.5f, Color(0xFFCBD5E1), 0.34f * intensity)
            for (i in 0 until 5) {
                val lift = px * (2.5f + ((phase + i * 0.2f) % 1f) * 7.5f)
                val drift = (i - 2) * px * 2.2f
                drawOutlinedPixelMote(anchor.x + drift, anchor.y - lift, px * 1.15f, Color(0xFFE2E8F0).copy(alpha = intensity * 0.85f))
            }
        }
        }
    }
    if (flipHorizontal) {
        withTransform({
            scale(scaleX = -1f, scaleY = 1f, pivot = flipPivot)
        }) {
            renderCue()
        }
    } else {
        renderCue()
    }
}

private fun DrawScope.drawControlledCueBloom(center: Offset, radius: Float, color: Color, alpha: Float) {
    if (alpha <= 0.01f || radius <= 2f) return
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), color.copy(alpha = alpha * 0.28f), Color.Transparent),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

private fun DrawScope.snapCuePixel(x: Float, y: Float, wUnits: Float, hUnits: Float, px: Float, color: Color) {
    val sx = floor(x / px) * px
    val sy = floor(y / px) * px
    drawRect(color = color, topLeft = Offset(sx, sy), size = Size(wUnits * px + 0.35f, hUnits * px + 0.35f))
}

private fun DrawScope.drawOutlinedPixelMote(x: Float, y: Float, px: Float, core: Color) {
    snapCuePixel(x - px * 0.45f, y - px * 0.45f, 1.9f, 1.9f, px, VfxPaletteTokens.InkOutline.copy(alpha = core.alpha * 0.85f))
    snapCuePixel(x, y, 1.1f, 1.1f, px, core)
}

private fun DrawScope.drawPixelSteppedRing(
    center: Offset,
    rx: Float,
    ry: Float,
    segments: Int,
    px: Float,
    color: Color,
) {
    for (i in 0 until segments) {
        val a = (i.toFloat() / segments) * 2.0 * PI
        val x = center.x + cos(a).toFloat() * rx
        val y = center.y + sin(a).toFloat() * ry
        drawOutlinedPixelMote(x, y, px, color)
    }
}

private fun DrawScope.drawOutlinedPixelStar(
    center: Offset,
    px: Float,
    coreColor: Color,
    armColor: Color,
) {
    val ink = VfxPaletteTokens.InkOutline.copy(alpha = coreColor.alpha * 0.80f)
    snapCuePixel(center.x - px * 1.0f, center.y - px * 1.0f, 2.2f, 2.2f, px, ink)
    snapCuePixel(center.x - px * 2.4f, center.y - px * 0.65f, 4.9f, 1.4f, px, ink)
    snapCuePixel(center.x - px * 0.65f, center.y - px * 2.4f, 1.4f, 4.9f, px, ink)
    snapCuePixel(center.x - px * 2.1f, center.y - px * 0.4f, 4.3f, 0.9f, px, armColor)
    snapCuePixel(center.x - px * 0.4f, center.y - px * 2.1f, 0.9f, 4.3f, px, armColor)
    snapCuePixel(center.x - px * 0.65f, center.y - px * 0.65f, 1.4f, 1.4f, px, coreColor)
}
