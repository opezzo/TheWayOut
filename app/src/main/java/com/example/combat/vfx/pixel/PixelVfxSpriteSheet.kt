package com.example.combat.vfx.pixel

import android.graphics.Bitmap
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Blend mode used when compositing original HD pixel-art VFX frames into [PixelVfxBuffer].
 */
enum class PixelVfxSpriteBlend {
    ALPHA,
    ADDITIVE,
    SCREEN,
}

/**
 * Non-destructive pixel-art color grading profile for adapting original transparent HD VFX sheets
 * to Ranger, Season, Weapon, Ability, Element, and Form palettes while strictly preserving:
 * - Dark pixel-art ink outlines (luminance < [inkThreshold]) so silhouettes stay razor crisp
 * - Bright white-hot specular cores (luminance > [highlightThreshold])
 * - Original pixel-level transparency and alpha falloff
 */
data class PixelVfxColorGrade(
    val primaryArgb: Int,
    val secondaryArgb: Int,
    val glowArgb: Int = PixelVfxBuffer.argb(255, 255, 255, 255),
    val strength: Float = 0.85f,
    val inkThreshold: Float = 0.14f,
    val highlightThreshold: Float = 0.90f,
) {
    /**
     * Remaps a single source ARGB pixel non-destructively into the target identity palette.
     */
    fun gradePixel(srcArgb: Int): Int {
        val alpha = (srcArgb ushr 24) and 0xFF
        if (alpha == 0 || strength <= 0.001f) return srcArgb

        val sr = (srcArgb ushr 16) and 0xFF
        val sg = (srcArgb ushr 8) and 0xFF
        val sb = srcArgb and 0xFF

        // Perceived luminance normalized to 0..1
        val lum = (0.299f * sr + 0.587f * sg + 0.114f * sb) / 255f

        // Preserve crisp dark pixel-art outlines untouched
        if (lum < inkThreshold) return srcArgb

        val pr = (primaryArgb ushr 16) and 0xFF
        val pg = (primaryArgb ushr 8) and 0xFF
        val pb = primaryArgb and 0xFF

        val qr = (secondaryArgb ushr 16) and 0xFF
        val qg = (secondaryArgb ushr 8) and 0xFF
        val qb = secondaryArgb and 0xFF

        val gr = (glowArgb ushr 16) and 0xFF
        val gg = (glowArgb ushr 8) and 0xFF
        val gb = glowArgb and 0xFF

        val targetR: Float
        val targetG: Float
        val targetB: Float
        when {
            lum >= highlightThreshold -> {
                val t = ((lum - highlightThreshold) / (1f - highlightThreshold).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
                targetR = gr + (255f - gr) * t * 0.72f
                targetG = gg + (255f - gg) * t * 0.72f
                targetB = gb + (255f - gb) * t * 0.72f
            }
            lum >= 0.52f -> {
                val t = ((lum - 0.52f) / (highlightThreshold - 0.52f).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
                targetR = pr + (gr - pr) * t
                targetG = pg + (gg - pg) * t
                targetB = pb + (gb - pb) * t
            }
            else -> {
                val t = ((lum - inkThreshold) / (0.52f - inkThreshold).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
                // Dark rim blends from deep secondary shade into rich primary midtone
                val darkSecR = qr * 0.58f
                val darkSecG = qg * 0.58f
                val darkSecB = qb * 0.58f
                targetR = darkSecR + (pr - darkSecR) * t
                targetG = darkSecG + (pg - darkSecG) * t
                targetB = darkSecB + (pb - darkSecB) * t
            }
        }

        val k = strength.coerceIn(0f, 1f)
        val outR = (sr + (targetR - sr) * k).toInt().coerceIn(0, 255)
        val outG = (sg + (targetG - sg) * k).toInt().coerceIn(0, 255)
        val outB = (sb + (targetB - sb) * k).toInt().coerceIn(0, 255)
        return (alpha shl 24) or (outR shl 16) or (outG shl 8) or outB
    }
}

/**
 * Reusable sprite-sheet asset manager and nearest-neighbor blitter for PixelVfxEngine.
 * Transfers original transparent HD pixel-art PNG sprite frames into [PixelVfxBuffer] with:
 * - Zero-allocation cached frame pixel arrays
 * - Crisp nearest-neighbor integer and floating-point scaling
 * - Arbitrary rotation around frame center without sampling holes
 * - Horizontal / vertical mirroring
 * - Non-destructive color grading (preserving ink outlines, specular highlights, and alpha)
 * - Alpha, Additive, and Screen compositing
 */
class PixelVfxSpriteSheet(
    val bitmap: Bitmap,
    val frameWidth: Int,
    val frameHeight: Int,
    val columns: Int,
    val rows: Int,
    val assetKey: String = "",
) {
    val totalFrames: Int = (columns * rows).coerceAtLeast(1)
    private val framePixelsCache = mutableMapOf<Int, IntArray>()

    fun getFramePixels(frameIndex: Int): IntArray {
        val safeIdx = ((frameIndex % totalFrames) + totalFrames) % totalFrames
        return framePixelsCache.getOrPut(safeIdx) {
            val col = safeIdx % columns.coerceAtLeast(1)
            val row = (safeIdx / columns.coerceAtLeast(1)).coerceAtMost((rows - 1).coerceAtLeast(0))
            val startX = col * frameWidth
            val startY = row * frameHeight
            val w = minOf(frameWidth, bitmap.width - startX)
            val h = minOf(frameHeight, bitmap.height - startY)
            val pixels = IntArray(frameWidth * frameHeight)
            if (w > 0 && h > 0) {
                val temp = IntArray(w * h)
                bitmap.getPixels(temp, 0, w, startX, startY, w, h)
                for (y in 0 until h) {
                    val dstRow = y * frameWidth
                    val srcRow = y * w
                    for (x in 0 until w) {
                        pixels[dstRow + x] = temp[srcRow + x]
                    }
                }
            }
            pixels
        }
    }

    /**
     * Integer-scaled nearest-neighbor blit anchored at top-left ([dstX], [dstY]).
     * Preserved for full backward compatibility with existing PixelVfxEngine tests.
     */
    fun blitFrame(
        buffer: PixelVfxBuffer,
        frameIndex: Int,
        dstX: Int,
        dstY: Int,
        scale: Int = 1,
        flipH: Boolean = false,
        flipV: Boolean = false,
        blendMode: (Int, Int) -> Int = PixelVfxBlend::blendAlpha,
    ) {
        if (scale <= 0) return
        val pixels = getFramePixels(frameIndex)
        val fw = frameWidth
        val fh = frameHeight

        for (fy in 0 until fh) {
            val sy = if (flipV) fh - 1 - fy else fy
            for (fx in 0 until fw) {
                val sx = if (flipH) fw - 1 - fx else fx
                val srcColor = pixels[sy * fw + sx]
                val alpha = (srcColor ushr 24) and 0xFF
                if (alpha == 0) continue

                val baseScreenX = dstX + fx * scale
                val baseScreenY = dstY + fy * scale

                for (dy in 0 until scale) {
                    for (dx in 0 until scale) {
                        val px = baseScreenX + dx
                        val py = baseScreenY + dy
                        if (px in 0 until buffer.width && py in 0 until buffer.height) {
                            val current = buffer.getPixel(px, py)
                            val blended = blendMode(current, srcColor)
                            buffer.setPixel(px, py, blended)
                        }
                    }
                }
            }
        }
    }

    /**
     * Transformed nearest-neighbor pixel-art blit centered at ([centerX], [centerY]) with
     * non-destructive color grading, floating-point scale, rotation, mirroring, alpha modulation,
     * and selectable [PixelVfxSpriteBlend]. Uses inverse nearest-neighbor mapping so rotated
     * pixel art stays solid with zero gaps and zero per-frame array allocations.
     */
    fun blitTransformedCentered(
        buffer: PixelVfxBuffer,
        frameIndex: Int,
        centerX: Float,
        centerY: Float,
        scaleX: Float = 1f,
        scaleY: Float = scaleX,
        rotationRad: Float = 0f,
        flipH: Boolean = false,
        flipV: Boolean = false,
        alpha: Float = 1f,
        colorGrade: PixelVfxColorGrade? = null,
        blend: PixelVfxSpriteBlend = PixelVfxSpriteBlend.ALPHA,
    ): Int {
        if (scaleX <= 0.05f || scaleY <= 0.05f || alpha <= 0.01f) return 0
        val pixels = getFramePixels(frameIndex)
        val fw = frameWidth
        val fh = frameHeight
        val halfW = fw * 0.5f * scaleX
        val halfH = fh * 0.5f * scaleY

        val cosR = cos(rotationRad)
        val sinR = sin(rotationRad)
        val absCos = kotlin.math.abs(cosR)
        val absSin = kotlin.math.abs(sinR)

        val boundHalfW = halfW * absCos + halfH * absSin
        val boundHalfH = halfW * absSin + halfH * absCos

        val minX = max(0, floor(centerX - boundHalfW).toInt())
        val maxX = min(buffer.width - 1, ceil(centerX + boundHalfW).toInt())
        val minY = max(0, floor(centerY - boundHalfH).toInt())
        val maxY = min(buffer.height - 1, ceil(centerY + boundHalfH).toInt())
        if (minX > maxX || minY > maxY) return 0

        val invScaleX = 1f / scaleX
        val invScaleY = 1f / scaleY
        val halfSrcW = fw * 0.5f
        val halfSrcH = fh * 0.5f
        val clampedAlpha = alpha.coerceIn(0f, 1f)
        val bufPixels = buffer.pixels
        val bufW = buffer.width
        var written = 0

        for (py in minY..maxY) {
            val dy = py + 0.5f - centerY
            val rowOffset = py * bufW
            for (px in minX..maxX) {
                val dx = px + 0.5f - centerX
                // Inverse rotate & scale back into source frame pixel coordinates
                val localX = (dx * cosR + dy * sinR) * invScaleX + halfSrcW
                val localY = (-dx * sinR + dy * cosR) * invScaleY + halfSrcH

                val ix = floor(localX).toInt()
                val iy = floor(localY).toInt()
                if (ix < 0 || ix >= fw || iy < 0 || iy >= fh) continue

                val sx = if (flipH) fw - 1 - ix else ix
                val sy = if (flipV) fh - 1 - iy else iy
                val rawSrc = pixels[sy * fw + sx]
                val rawAlpha = (rawSrc ushr 24) and 0xFF
                if (rawAlpha == 0) continue

                val graded = colorGrade?.gradePixel(rawSrc) ?: rawSrc
                val effAlpha = ((rawAlpha * clampedAlpha).toInt()).coerceIn(0, 255)
                if (effAlpha == 0) continue

                val finalSrc = (effAlpha shl 24) or (graded and 0x00FFFFFF)
                val dstIdx = rowOffset + px
                val dst = bufPixels[dstIdx]
                bufPixels[dstIdx] = when (blend) {
                    PixelVfxSpriteBlend.ALPHA -> PixelVfxBlend.blendAlpha(dst, finalSrc)
                    PixelVfxSpriteBlend.ADDITIVE -> PixelVfxBlend.blendAdditive(dst, finalSrc)
                    PixelVfxSpriteBlend.SCREEN -> PixelVfxBlend.blendScreen(dst, finalSrc)
                }
                written++
            }
        }
        return written
    }
}
