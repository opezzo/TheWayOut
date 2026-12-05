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
        if (sa <= 0) return dest
        if (sa == 255 || dest == 0) return src
        val da = (dest ushr 24) and 0xFF
        if (da <= 0) return src
        val invSa = 255 - sa

        val sr = (src ushr 16) and 0xFF
        val sg = (src ushr 8) and 0xFF
        val sb = src and 0xFF

        val dr = (dest ushr 16) and 0xFF
        val dg = (dest ushr 8) and 0xFF
        val db = dest and 0xFF

        if (da == 255) {
            val outR = min(255, (sr * sa + dr * invSa) / 255)
            val outG = min(255, (sg * sa + dg * invSa) / 255)
            val outB = min(255, (sb * sa + db * invSa) / 255)
            return (0xFF shl 24) or (outR shl 16) or (outG shl 8) or outB
        }

        val dWeight = (da * invSa) / 255
        val outA = min(255, sa + dWeight)
        if (outA <= 0) return 0

        val outR = min(255, (sr * sa + dr * dWeight) / outA)
        val outG = min(255, (sg * sa + dg * dWeight) / outA)
        val outB = min(255, (sb * sa + db * dWeight) / outA)

        return (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
    }

    fun blendAdditive(dest: Int, src: Int): Int {
        val sa = (src ushr 24) and 0xFF
        if (sa <= 0) return dest

        val srRaw = (src ushr 16) and 0xFF
        val sgRaw = (src ushr 8) and 0xFF
        val sbRaw = src and 0xFF
        val maxCh = max(srRaw, max(sgRaw, sbRaw))
        if (maxCh <= 0) return dest

        val da = (dest ushr 24) and 0xFF
        val effSa = if (da == 255) sa else min(sa, maxCh * 4)
        if (effSa <= 0) return dest

        if (dest == 0 || da <= 0) {
            return (effSa shl 24) or (srRaw shl 16) or (sgRaw shl 8) or sbRaw
        }

        val dr = (dest ushr 16) and 0xFF
        val dg = (dest ushr 8) and 0xFF
        val db = dest and 0xFF

        if (da == 255) {
            val outR = min(255, dr + (srRaw * sa) / 255)
            val outG = min(255, dg + (sgRaw * sa) / 255)
            val outB = min(255, db + (sbRaw * sa) / 255)
            return (0xFF shl 24) or (outR shl 16) or (outG shl 8) or outB
        }

        val outA = max(da, effSa)
        if (outA <= 0) return 0
        val premulR = (dr * da + srRaw * effSa) / 255
        val premulG = (dg * da + sgRaw * effSa) / 255
        val premulB = (db * da + sbRaw * effSa) / 255

        val outR = min(255, (premulR * 255) / outA)
        val outG = min(255, (premulG * 255) / outA)
        val outB = min(255, (premulB * 255) / outA)

        return (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
    }

    fun blendScreen(dest: Int, src: Int): Int {
        val sa = (src ushr 24) and 0xFF
        if (sa <= 0) return dest

        val sr = (src ushr 16) and 0xFF
        val sg = (src ushr 8) and 0xFF
        val sb = src and 0xFF
        val maxCh = max(sr, max(sg, sb))
        if (maxCh <= 0) return dest

        val da = (dest ushr 24) and 0xFF
        val effSa = if (da == 255) sa else min(sa, maxCh * 4)
        if (effSa <= 0) return dest

        if (dest == 0 || da <= 0) {
            return (effSa shl 24) or (sr shl 16) or (sg shl 8) or sb
        }

        val dr = (dest ushr 16) and 0xFF
        val dg = (dest ushr 8) and 0xFF
        val db = dest and 0xFF

        val outR = min(255, dr + sr - (dr * sr) / 255)
        val outG = min(255, dg + sg - (dg * sg) / 255)
        val outB = min(255, db + sb - (db * sb) / 255)
        val outA = max(da, effSa)

        return (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
    }
}
