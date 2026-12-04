package com.example.combat.vfx.pixel

import android.graphics.Bitmap

/**
 * Reusable sprite-sheet asset manager and nearest-neighbor blitter for PixelVfxEngine.
 * Transfers transparent PNG sprite frames into [PixelVfxBuffer] with scaling, flipping, and clipping.
 */
class PixelVfxSpriteSheet(
    val bitmap: Bitmap,
    val frameWidth: Int,
    val frameHeight: Int,
    val columns: Int,
    val rows: Int
) {
    private val framePixelsCache = mutableMapOf<Int, IntArray>()

    fun getFramePixels(frameIndex: Int): IntArray {
        return framePixelsCache.getOrPut(frameIndex) {
            val col = frameIndex % columns
            val row = (frameIndex / columns).coerceAtMost(rows - 1)
            val startX = col * frameWidth
            val startY = row * frameHeight
            val w = minOf(frameWidth, bitmap.width - startX)
            val h = minOf(frameHeight, bitmap.height - startY)
            val pixels = IntArray(frameWidth * frameHeight)
            if (w > 0 && h > 0) {
                val temp = IntArray(w * h)
                bitmap.getPixels(temp, 0, w, startX, startY, w, h)
                for (y in 0 until h) {
                    for (x in 0 until w) {
                        pixels[y * frameWidth + x] = temp[y * w + x]
                    }
                }
            }
            pixels
        }
    }

    fun blitFrame(
        buffer: PixelVfxBuffer,
        frameIndex: Int,
        dstX: Int,
        dstY: Int,
        scale: Int = 1,
        flipH: Boolean = false,
        flipV: Boolean = false,
        blendMode: (Int, Int) -> Int = PixelVfxBlend::blendAlpha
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
}
