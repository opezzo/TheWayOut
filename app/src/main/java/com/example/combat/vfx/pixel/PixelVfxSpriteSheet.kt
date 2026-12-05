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
    private val gradedFrameCache = object : LinkedHashMap<Long, IntArray>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, IntArray>?): Boolean = size > 36
    }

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
                sanitizeFrameTransparency(pixels, frameWidth, frameHeight)
            }
            pixels
        }
    }

    /**
     * Strips sub-threshold alpha bounding boxes (alpha <= 14) and keys out dark border-connected
     * background mattes while preserving intentional dark pixel-art outlines adjacent to bright pixels.
     */
    private fun sanitizeFrameTransparency(pixels: IntArray, w: Int, h: Int) {
        if (w <= 0 || h <= 0 || pixels.size < w * h) return

        val nearBright = BooleanArray(w * h)
        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                val idx = rowOffset + x
                val c = pixels[idx]
                val a = (c ushr 24) and 0xFF
                if (a <= 14) {
                    pixels[idx] = 0
                    continue
                }
                val r = (c ushr 16) and 0xFF
                val g = (c ushr 8) and 0xFF
                val b = c and 0xFF
                val maxCh = maxOf(r, g, b)
                if (a >= 64 && maxCh >= 58) {
                    nearBright[idx] = true
                    if (y > 0) nearBright[idx - w] = true
                    if (y + 1 < h) nearBright[idx + w] = true
                    if (x > 0) nearBright[idx - 1] = true
                    if (x + 1 < w) nearBright[idx + 1] = true
                }
            }
        }

        for (y in 0 until h) {
            val rowOffset = y * w
            val isEdgeY = (y == 0 || y == h - 1)
            for (x in 0 until w) {
                val idx = rowOffset + x
                val c = pixels[idx]
                if (c == 0) continue
                val r = (c ushr 16) and 0xFF
                val g = (c ushr 8) and 0xFF
                val b = c and 0xFF
                val maxCh = maxOf(r, g, b)
                val isEdge = isEdgeY || x == 0 || x == w - 1
                if ((maxCh < 38 && !nearBright[idx]) || (isEdge && maxCh < 48)) {
                    pixels[idx] = 0
                }
            }
        }
    }

    /**
     * Returns a cached color-graded copy of [frameIndex] so large scaled Megazord/AoE blits
     * never re-run per-pixel luminance floating-point grading on every output pixel.
     */
    private fun getGradedFramePixels(frameIndex: Int, colorGrade: PixelVfxColorGrade?): IntArray {
        val base = getFramePixels(frameIndex)
        if (colorGrade == null || colorGrade.strength <= 0.005f) return base
        val safeIdx = ((frameIndex % totalFrames) + totalFrames) % totalFrames
        val strengthBucket = (colorGrade.strength * 20f).toInt().coerceIn(0, 20)
        val key = (safeIdx.toLong() shl 52) xor
            ((strengthBucket.toLong() and 0x3FL) shl 46) xor
            ((colorGrade.primaryArgb.toLong() and 0xFFFFFFL) shl 22) xor
            (colorGrade.secondaryArgb.toLong() and 0x3FFFFFL)
        synchronized(gradedFrameCache) {
            gradedFrameCache[key]?.let { return it }
        }
        val out = IntArray(base.size)
        for (i in base.indices) {
            val px = base[i]
            out[i] = if (((px ushr 24) and 0xFF) == 0) 0 else colorGrade.gradePixel(px)
        }
        synchronized(gradedFrameCache) {
            gradedFrameCache[key] = out
        }
        return out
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
     * cached non-destructive color grading, axis-aligned fast path (for unrotated sprites),
     * floating-point scale, rotation, mirroring, alpha modulation, and selectable [PixelVfxSpriteBlend].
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
        val pixels = getGradedFramePixels(frameIndex, colorGrade)
        val fw = frameWidth
        val fh = frameHeight
        val halfW = fw * 0.5f * scaleX
        val halfH = fh * 0.5f * scaleY
        val clampedAlpha = alpha.coerceIn(0f, 1f)
        val fullAlpha = clampedAlpha >= 0.995f
        val bufPixels = buffer.pixels
        val bufW = buffer.width
        val invScaleX = 1f / scaleX
        val invScaleY = 1f / scaleY
        val halfSrcW = fw * 0.5f
        val halfSrcH = fh * 0.5f
        var written = 0

        // Fast path: axis-aligned unrotated blit avoids per-pixel trigonometry and float multiplies
        val normalizedRot = rotationRad % (2f * kotlin.math.PI.toFloat())
        if (kotlin.math.abs(normalizedRot) < 0.005f) {
            val minX = max(0, floor(centerX - halfW).toInt())
            val maxX = min(bufW - 1, ceil(centerX + halfW).toInt())
            val minY = max(0, floor(centerY - halfH).toInt())
            val maxY = min(buffer.height - 1, ceil(centerY + halfH).toInt())
            if (minX > maxX || minY > maxY) return 0

            for (py in minY..maxY) {
                val iy = floor((py + 0.5f - centerY) * invScaleY + halfSrcH).toInt()
                if (iy < 0 || iy >= fh) continue
                val sy = if (flipV) fh - 1 - iy else iy
                val srcRowOffset = sy * fw
                val dstRowOffset = py * bufW
                var srcXFloat = (minX + 0.5f - centerX) * invScaleX + halfSrcW
                for (px in minX..maxX) {
                    val ix = floor(srcXFloat).toInt()
                    srcXFloat += invScaleX
                    if (ix < 0 || ix >= fw) continue
                    val sx = if (flipH) fw - 1 - ix else ix
                    val graded = pixels[srcRowOffset + sx]
                    val rawAlpha = (graded ushr 24) and 0xFF
                    if (rawAlpha == 0) continue

                    val finalSrc = if (fullAlpha) {
                        graded
                    } else {
                        val effAlpha = (rawAlpha * clampedAlpha).toInt()
                        if (effAlpha <= 0) continue
                        (effAlpha shl 24) or (graded and 0x00FFFFFF)
                    }
                    val dstIdx = dstRowOffset + px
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

        val cosR = cos(rotationRad)
        val sinR = sin(rotationRad)
        val absCos = kotlin.math.abs(cosR)
        val absSin = kotlin.math.abs(sinR)

        val boundHalfW = halfW * absCos + halfH * absSin
        val boundHalfH = halfW * absSin + halfH * absCos

        val minX = max(0, floor(centerX - boundHalfW).toInt())
        val maxX = min(bufW - 1, ceil(centerX + boundHalfW).toInt())
        val minY = max(0, floor(centerY - boundHalfH).toInt())
        val maxY = min(buffer.height - 1, ceil(centerY + boundHalfH).toInt())
        if (minX > maxX || minY > maxY) return 0

        val stepXx = cosR * invScaleX
        val stepYx = -sinR * invScaleY

        for (py in minY..maxY) {
            val dy = py + 0.5f - centerY
            val rowOffset = py * bufW
            val dx0 = minX + 0.5f - centerX
            var localX = (dx0 * cosR + dy * sinR) * invScaleX + halfSrcW
            var localY = (-dx0 * sinR + dy * cosR) * invScaleY + halfSrcH
            for (px in minX..maxX) {
                val ix = floor(localX).toInt()
                val iy = floor(localY).toInt()
                localX += stepXx
                localY += stepYx
                if (ix < 0 || ix >= fw || iy < 0 || iy >= fh) continue

                val sx = if (flipH) fw - 1 - ix else ix
                val sy = if (flipV) fh - 1 - iy else iy
                val graded = pixels[sy * fw + sx]
                val rawAlpha = (graded ushr 24) and 0xFF
                if (rawAlpha == 0) continue

                val finalSrc = if (fullAlpha) {
                    graded
                } else {
                    val effAlpha = (rawAlpha * clampedAlpha).toInt()
                    if (effAlpha <= 0) continue
                    (effAlpha shl 24) or (graded and 0x00FFFFFF)
                }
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
