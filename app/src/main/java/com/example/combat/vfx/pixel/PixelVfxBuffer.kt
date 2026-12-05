package com.example.combat.vfx.pixel

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * High-performance pixel buffer wrapping an IntArray (ARGB_8888) and backed by an Android Bitmap.
 * Designed for preallocated, zero-allocation per-frame rendering and nearest-neighbor scaling.
 */
class PixelVfxBuffer(var width: Int, var height: Int) {
    var pixels: IntArray = IntArray(width * height)
        private set
    private var bitmap: Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        setHasAlpha(true)
    }
    private var cachedImageBitmap: ImageBitmap? = null

    init {
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    fun resize(newWidth: Int, newHeight: Int) {
        if (newWidth <= 0 || newHeight <= 0) return
        if (newWidth == width && newHeight == height) return
        width = newWidth
        height = newHeight
        pixels = IntArray(width * height)
        if (!bitmap.isRecycled) {
            bitmap.recycle()
        }
        bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setHasAlpha(true)
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        cachedImageBitmap = null
    }

    fun clear(color: Int = 0) {
        pixels.fill(color)
    }

    inline fun setPixel(x: Int, y: Int, color: Int) {
        if (x in 0 until width && y in 0 until height) {
            pixels[y * width + x] = color
        }
    }

    inline fun getPixel(x: Int, y: Int): Int {
        return if (x in 0 until width && y in 0 until height) {
            pixels[y * width + x]
        } else {
            0
        }
    }

    fun updateBitmap(): ImageBitmap {
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        if (cachedImageBitmap == null) {
            cachedImageBitmap = bitmap.asImageBitmap()
        }
        return cachedImageBitmap!!
    }

    companion object {
        fun colorFromHex(hexString: String): Int {
            val v = hexString.removePrefix("#").toLong(16)
            val a = ((v shr 24) and 0xFF).toInt()
            val r = ((v shr 16) and 0xFF).toInt()
            val g = ((v shr 8) and 0xFF).toInt()
            val b = (v and 0xFF).toInt()
            return (a shl 24) or (r shl 16) or (g shl 8) or b
        }

        fun argb(a: Int, r: Int, g: Int, b: Int): Int {
            return (a shl 24) or (r shl 16) or (g shl 8) or b
        }
    }
}
