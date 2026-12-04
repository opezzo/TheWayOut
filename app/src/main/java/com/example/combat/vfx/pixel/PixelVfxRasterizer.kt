package com.example.combat.vfx.pixel

import kotlin.math.abs
import kotlin.math.roundToInt

object PixelVfxRasterizer {

    fun dot(buffer: PixelVfxBuffer, x: Float, y: Float, color: Int, alpha: Float = 1f) {
        val px = x.toInt()
        val py = y.toInt()
        if (alpha >= 1f) {
            buffer.setPixel(px, py, color)
        } else {
            val bayerVal = (BAYER_MATRIX[((py and 3) shl 2) or (px and 3)] + 0.5f) / 16f
            if (alpha > bayerVal) {
                buffer.setPixel(px, py, color)
            }
        }
    }

    fun line(buffer: PixelVfxBuffer, x0: Float, y0: Float, x1: Float, y1: Float, color: Int) {
        var ix0 = x0.roundToInt()
        var iy0 = y0.roundToInt()
        val ix1 = x1.roundToInt()
        val iy1 = y1.roundToInt()

        val dx = abs(ix1 - ix0)
        val dy = -abs(iy1 - iy0)
        val sx = if (ix0 < ix1) 1 else -1
        val sy = if (iy0 < iy1) 1 else -1
        var err = dx + dy

        for (n in 0 until 4096) {
            buffer.setPixel(ix0, iy0, color)
            if (ix0 == ix1 && iy0 == iy1) break
            val e2 = 2 * err
            if (e2 >= dy) {
                err += dy
                ix0 += sx
            }
            if (e2 <= dx) {
                err += dx
                iy0 += sy
            }
        }
    }
}
