package com.example.combat.vfx.pixel

import kotlin.math.max
import kotlin.math.min

/**
 * Reusable pixel-level blending modes for PixelVfxEngine.
 * Supports Alpha Blending (source-over), Additive Blending (energy/lasers),
 * and Screen Blending (controlled light enhancement) with correct ARGB channel clamping.
 */
object PixelVfxBlend {

    fun blendAlpha(dest: Int, src: Int): Int {
        val sa = (src ushr 24) and 0xFF
        if (sa == 0) return dest
        if (sa == 255) return src
        val da = (dest ushr 24) and 0xFF
        val invSa = 255 - sa
        
        val outA = sa + (da * invSa) / 255
        if (outA == 0) return 0
        
        val sr = (src ushr 16) and 0xFF
        val sg = (src ushr 8) and 0xFF
        val sb = src and 0xFF
        
        val dr = (dest ushr 16) and 0xFF
        val dg = (dest ushr 8) and 0xFF
        val db = dest and 0xFF
        
        val outR = min(255, (sr * sa + dr * invSa) / 255)
        val outG = min(255, (sg * sa + dg * invSa) / 255)
        val outB = min(255, (sb * sa + db * invSa) / 255)
        
        return (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
    }

    fun blendAdditive(dest: Int, src: Int): Int {
        val sa = ((src ushr 24) and 0xFF).toFloat() / 255f
        if (sa <= 0f) return dest
        
        val sr = ((src ushr 16) and 0xFF) * sa
        val sg = ((src ushr 8) and 0xFF) * sa
        val sb = (src and 0xFF) * sa
        
        val da = (dest ushr 24) and 0xFF
        val dr = (dest ushr 16) and 0xFF
        val dg = (dest ushr 8) and 0xFF
        val db = dest and 0xFF
        
        val outR = min(255, dr + sr.toInt())
        val outG = min(255, dg + sg.toInt())
        val outB = min(255, db + sb.toInt())
        val outA = max(da, (sa * 255).toInt())
        
        return (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
    }

    fun blendScreen(dest: Int, src: Int): Int {
        val sa = ((src ushr 24) and 0xFF).toFloat() / 255f
        if (sa <= 0f) return dest
        
        val sr = (src ushr 16) and 0xFF
        val sg = (src ushr 8) and 0xFF
        val sb = src and 0xFF
        
        val dr = (dest ushr 16) and 0xFF
        val dg = (dest ushr 8) and 0xFF
        val db = dest and 0xFF
        
        val outR = min(255, dr + sr - (dr * sr) / 255)
        val outG = min(255, dg + sg - (dg * sg) / 255)
        val outB = min(255, db + sb - (db * sb) / 255)
        val outA = max((dest ushr 24) and 0xFF, (sa * 255).toInt())
        
        return (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
    }
}
