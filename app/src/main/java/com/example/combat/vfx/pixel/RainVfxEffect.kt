package com.example.combat.vfx.pixel

import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Phase 2 Rain VFX Integration for Ranger Saga.
 * Ports the Sprite Fusion procedural pixel-art rain effect into Kotlin,
 * fully integrated with [PixelVfxBuffer], [PixelVfxRasterizer], [PixelRng],
 * and the approved HD arcade pixel art aesthetic (Art Bible Supreme Laws I & II).
 */
data class RainArea(val x: Float = 300f, val y: Float = 230f, val w: Float = 680f, val h: Float = 370f)

class RainDrop(
    var x: Float,
    var y: Float,
    val layer: Int,
    var sp: Float,
    var stop: Float
)

class RainSplashBit(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float
)

class RainSplash(
    val x: Float,
    val t: Float
)

object RainColors {
    val far = PixelVfxBuffer.argb(255, 0x38, 0x44, 0x6e)
    val farH = PixelVfxBuffer.argb(255, 0x56, 0x65, 0x9a)
    val mid = PixelVfxBuffer.argb(255, 0x5f, 0x74, 0xab)
    val midH = PixelVfxBuffer.argb(255, 0x9a, 0xb0, 0xe0)
    val near = PixelVfxBuffer.argb(255, 0x6f, 0x86, 0xbd)
    val nearH = PixelVfxBuffer.argb(255, 0xd6, 0xe5, 0xff)
    val mist = PixelVfxBuffer.argb(255, 0x4b, 0x5a, 0x8c)
}

class RainVfxEffect(
    area: RainArea? = null,
    val groundY: Float? = null,
    val groundFn: ((Float) -> Float)? = null,
    density: Float = 1f,
    slant: Float = -0.22f,
    seed: Int = 1
) {
    private val area = area ?: RainArea(300f, 230f, 680f, 370f)
    private val x0 = this.area.x
    private val x1 = this.area.x + this.area.w
    private val top = this.area.y

    private fun groundAt(x: Float): Float {
        return if (groundY != null) {
            groundY
        } else if (groundFn != null) {
            groundFn(x)
        } else {
            this.area.y + this.area.h
        }
    }

    private val rng = PixelRng(seed)
    private val dx = slant
    private val dl = hypot(dx, 1f)
    private val ux = dx / dl
    private val uy = 1f / dl

    private val drops = mutableListOf<RainDrop>()
    private val splashes = mutableListOf<RainSplash>()
    private val bits = mutableListOf<RainSplashBit>()
    private var time = 0f
    private var stopped = false

    init {
        val layerCounts = listOf(Pair(0, 230), Pair(1, 120), Pair(2, 34))
        for ((layer, n) in layerCounts) {
            val count = round(n * density).toInt()
            for (i in 0 until count) {
                val d = RainDrop(0f, 0f, layer, 0f, 0f)
                resetDrop(d, false)
                drops.add(d)
            }
        }
    }

    private fun resetDrop(d: RainDrop, topSpawn: Boolean) {
        d.y = if (topSpawn) top - rng.range(0f, 200f) else rng.range(top - 200f, groundAt(d.x))
        d.x = rng.range(x0, x1 + 180f)
        d.sp = SPEED[d.layer] * rng.range(0.9f, 1.1f)
        d.stop = groundAt(d.x) - rng.range(10f, 140f)
    }

    private fun again(index: Int) {
        if (stopped) {
            if (index in drops.indices) drops.removeAt(index)
        } else {
            if (index in drops.indices) resetDrop(drops[index], true)
        }
    }

    fun update(dt: Float) {
        time += dt
        for (i in drops.indices.reversed()) {
            if (i >= drops.size) continue
            val d = drops[i]
            d.x += ux * d.sp * dt
            d.y += uy * d.sp * dt
            val ground = groundAt(d.x)
            if (d.layer == 0 && d.y > d.stop) {
                again(i)
            } else if (d.y >= ground) {
                if (d.x > x0 - 40f && d.x < x1 + 40f) {
                    if (d.layer == 2 || rng.chance(0.6f)) {
                        splashes.add(RainSplash(d.x, time))
                    }
                    val bitCount = if (d.layer == 2) 3 else rng.intRange(0, 2)
                    for (k in 0 until bitCount) {
                        bits.add(
                            RainSplashBit(
                                x = d.x,
                                y = ground - 1f,
                                vx = rng.range(-90f, 70f),
                                vy = -rng.range(110f, 230f),
                                life = rng.range(0.18f, 0.32f)
                            )
                        )
                    }
                }
                again(i)
            }
        }

        for (i in bits.indices.reversed()) {
            if (i >= bits.size) continue
            val b = bits[i]
            b.life -= dt
            if (b.life <= 0f || b.y > groundAt(b.x)) {
                bits.removeAt(i)
                continue
            }
            b.vy += 1900f * dt
            b.x += b.vx * dt
            b.y += b.vy * dt
        }

        for (i in splashes.indices.reversed()) {
            if (i >= splashes.size) continue
            if (time - splashes[i].t > 0.4f) {
                splashes.removeAt(i)
            }
        }
    }

    fun draw(buffer: PixelVfxBuffer, targetLayer: String? = null) {
        if (targetLayer != "front") {
            drawLayer(buffer, 0)
            drawLayer(buffer, 1)

            val minX = floor(x0 / PX).toInt() - 30
            val maxX = ceil(x1 / PX).toInt() + 30
            for (x in minX until maxX) {
                val worldX = x * PX
                val fy = round(groundAt(worldX) / PX).toInt()
                val m = (pixelNoise(x * 0.06f + time * 0.5f, 3) + pixelNoise(x * 0.15f - time * 0.8f, 4) * 0.5f + 1f) / 2.5f
                if (pixelHash(x, floor(time * 8f).toInt()) < 0.04f) {
                    PixelVfxRasterizer.dot(buffer, x.toFloat(), fy.toFloat(), RainColors.midH)
                }
                for (r in 0 until 9) {
                    val alpha = (m * 0.32f * (1f - r / 9f)).coerceIn(0f, 1f)
                    PixelVfxRasterizer.dot(buffer, x.toFloat(), (fy - r).toFloat(), RainColors.mist, alpha)
                }
            }

            for (s in splashes) {
                val u = (time - s.t) / 0.4f
                val rx = 1f + 5f * sqrt(u.coerceAtLeast(0f))
                val color = if (u < 0.3f) RainColors.midH else RainColors.mid
                val alpha = (1f - u).coerceIn(0f, 1f)
                drawSplash(buffer, s.x / PX, groundAt(s.x) / PX, rx, rx * 0.25f, color, alpha)
            }

            for (b in bits) {
                PixelVfxRasterizer.dot(buffer, b.x / PX, b.y / PX, RainColors.nearH)
            }
        }

        if (targetLayer != "back") {
            drawLayer(buffer, 2)
        }
    }

    private fun drawLayer(buffer: PixelVfxBuffer, layer: Int) {
        val L = LEN[layer]
        val c = BODY[layer]
        val h = HEAD[layer]
        for (d in drops) {
            if (d.layer != layer) continue
            val x = d.x / PX
            val y = d.y / PX
            PixelVfxRasterizer.line(buffer, x - ux * L, y - uy * L, x - ux * L * 0.4f, y - uy * L * 0.4f, c)
            PixelVfxRasterizer.line(buffer, x - ux * L * 0.4f, y - uy * L * 0.4f, x, y, h)
        }
    }

    private fun drawSplash(buffer: PixelVfxBuffer, cx: Float, cy: Float, rx: Float, ry: Float, color: Int, alpha: Float) {
        val n = ceil(max(rx, ry) * TAU * 1.3f).toInt()
        for (j in 0 until n) {
            val ang = (j.toFloat() / n) * TAU
            val ca = cos(ang)
            val sa = sin(ang)
            if (sa < -0.2f) continue
            var o = -0.5f
            while (o <= 0.5f) {
                val px = cx + ca * (rx + o)
                val py = cy + sa * (ry + o * (ry / max(1f, rx)))
                PixelVfxRasterizer.dot(buffer, px, py, color, alpha)
                o += 0.5f
            }
        }
    }

    fun stop() {
        stopped = true
    }

    fun isDone(): Boolean = stopped && drops.isEmpty() && bits.isEmpty()

    companion object {
        private val TAU = (kotlin.math.PI * 2).toFloat()
        private const val PX = 2f

        private val SPEED = floatArrayOf(760f, 1050f, 1450f)
        private val LEN = floatArrayOf(3f, 6f, 12f)
        private val BODY = intArrayOf(RainColors.far, RainColors.mid, RainColors.near)
        private val HEAD = intArrayOf(RainColors.farH, RainColors.midH, RainColors.nearH)
    }
}
