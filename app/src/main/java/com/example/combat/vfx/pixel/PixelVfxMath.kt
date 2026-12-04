package com.example.combat.vfx.pixel

import kotlin.math.floor

class PixelRng(seed: Int = 1) {
    private var s: Int = seed ushr 0 or 1

    fun next(): Float {
        var t = (s + 0x6d2b79f5) ushr 0
        s = t
        t = (t xor (t ushr 15)) * (t or 1)
        t = t xor (t + (t xor (t ushr 7)) * 61)
        return ((t xor (t ushr 14)) ushr 0).toFloat() / 4294967296f
    }

    fun range(a: Float, b: Float): Float = a + (b - a) * next()
    fun intRange(a: Int, b: Int): Int = floor(range(a.toFloat(), b.toFloat() + 1f)).toInt()
    fun chance(p: Float): Boolean = next() < p
}

fun pixelHash(n: Int, k: Int = 0): Float {
    val product = (n + 1 + k * 7919) * 2654435761.toInt()
    val h = (product ushr 0) % 100000
    return h.toFloat() / 100000f
}

fun pixelNoise(x: Float, seed: Int = 0): Float {
    val i = floor(x).toInt()
    val f = x - i
    val u = f * f * (3f - 2f * f)
    val h0 = pixelHash(i, seed) * 2f - 1f
    val h1 = pixelHash(i + 1, seed) * 2f - 1f
    return h0 + (h1 - h0) * u
}

val BAYER_MATRIX = intArrayOf(0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5)
