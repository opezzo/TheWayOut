package com.example.ui.hd2d

import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Pure-Kotlin ARGB pixel framebuffer powering the approved **Option B — Classic 90s Arcade Chibi**
 * 96×96 (and 64×64 portrait) HD pixel-art sprite engine.
 *
 * Drawing each anatomical layer (boots, legs, torso, belt, fists, sculpted helmet, signature weapon)
 * onto an [OptionBPixelCanvas] and compositing with [blitWithOutline] produces authentic 1990s
 * Capcom/SNK arcade pixel linework: crisp 2-pixel ink-black contours, 4-tone cel shading, curved
 * pixel silhouettes, and razor-sharp nearest-neighbor (`FilterQuality.None`) rendering at 60 FPS.
 */
class OptionBPixelCanvas(
    val width: Int,
    val height: Int,
) {
    val pixels: IntArray = IntArray(width * height)

    fun clear() {
        pixels.fill(0)
    }

    inline fun inBounds(x: Int, y: Int): Boolean = x in 0 until width && y in 0 until height

    fun getPx(x: Int, y: Int): Int = if (inBounds(x, y)) pixels[y * width + x] else 0

    fun setPx(x: Int, y: Int, argb: Int) {
        if (inBounds(x, y) && (argb ushr 24) != 0) {
            pixels[y * width + x] = argb
        }
    }

    fun setPxAlpha(x: Int, y: Int, argb: Int) {
        if (!inBounds(x, y)) return
        val a = (argb ushr 24) and 0xFF
        if (a == 0) return
        if (a == 255) {
            pixels[y * width + x] = argb
            return
        }
        val dst = pixels[y * width + x]
        val da = (dst ushr 24) and 0xFF
        if (da == 0) {
            pixels[y * width + x] = argb
            return
        }
        val invA = 255 - a
        val sr = (argb ushr 16) and 0xFF
        val sg = (argb ushr 8) and 0xFF
        val sb = argb and 0xFF
        val dr = (dst ushr 16) and 0xFF
        val dg = (dst ushr 8) and 0xFF
        val db = dst and 0xFF
        val r = (sr * a + dr * invA) / 255
        val g = (sg * a + dg * invA) / 255
        val b = (sb * a + db * invA) / 255
        val outA = min(255, a + (da * invA) / 255)
        pixels[y * width + x] = (outA shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun fillRect(x: Int, y: Int, w: Int, h: Int, argb: Int) {
        if (w <= 0 || h <= 0) return
        val x0 = x.coerceAtLeast(0)
        val y0 = y.coerceAtLeast(0)
        val x1 = (x + w - 1).coerceAtMost(width - 1)
        val y1 = (y + h - 1).coerceAtMost(height - 1)
        for (py in y0..y1) {
            val row = py * width
            for (px in x0..x1) {
                pixels[row + px] = argb
            }
        }
    }

    fun fillRoundRect(x: Int, y: Int, w: Int, h: Int, r: Int, argb: Int) {
        if (w <= 0 || h <= 0) return
        val rad = r.coerceIn(0, min(w, h) / 2)
        val x0 = x.coerceAtLeast(0)
        val y0 = y.coerceAtLeast(0)
        val x1 = (x + w - 1).coerceAtMost(width - 1)
        val y1 = (y + h - 1).coerceAtMost(height - 1)
        val radSq = (rad + 0.35f) * (rad + 0.35f)
        for (py in y0..y1) {
            for (px in x0..x1) {
                val dx = when {
                    px < x + rad -> (x + rad - px).toFloat()
                    px > x + w - 1 - rad -> (px - (x + w - 1 - rad)).toFloat()
                    else -> 0f
                }
                val dy = when {
                    py < y + rad -> (y + rad - py).toFloat()
                    py > y + h - 1 - rad -> (py - (y + h - 1 - rad)).toFloat()
                    else -> 0f
                }
                if (dx * dx + dy * dy <= radSq) {
                    pixels[py * width + px] = argb
                }
            }
        }
    }

    fun fillEllipse(cx: Float, cy: Float, rx: Float, ry: Float, argb: Int) {
        if (rx <= 0.2f || ry <= 0.2f) return
        val x0 = floor(cx - rx).toInt().coerceAtLeast(0)
        val x1 = ceil(cx + rx).toInt().coerceAtMost(width - 1)
        val y0 = floor(cy - ry).toInt().coerceAtLeast(0)
        val y1 = ceil(cy + ry).toInt().coerceAtMost(height - 1)
        val invRx2 = 1f / (rx * rx)
        val invRy2 = 1f / (ry * ry)
        for (py in y0..y1) {
            val dy = py + 0.5f - cy
            val dy2 = dy * dy * invRy2
            if (dy2 > 1.01f) continue
            val row = py * width
            for (px in x0..x1) {
                val dx = px + 0.5f - cx
                if (dx * dx * invRx2 + dy2 <= 1.0f) {
                    pixels[row + px] = argb
                }
            }
        }
    }

    /**
     * Fills a 3D cel-shaded pixel dome matching Option B lighting (bright specular top-right,
     * vibrant midtone center, rich left-cheek mid-shadow, and deep lower-left rim shadow).
     */
    fun fillShadedDome(
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        highlightArgb: Int,
        baseArgb: Int,
        midShadowArgb: Int,
        deepShadowArgb: Int,
        lightDirX: Float = 0.42f,
        lightDirY: Float = -0.58f,
    ) {
        if (rx <= 0.2f || ry <= 0.2f) return
        val x0 = floor(cx - rx).toInt().coerceAtLeast(0)
        val x1 = ceil(cx + rx).toInt().coerceAtMost(width - 1)
        val y0 = floor(cy - ry).toInt().coerceAtLeast(0)
        val y1 = ceil(cy + ry).toInt().coerceAtMost(height - 1)
        val invRx = 1f / rx
        val invRy = 1f / ry
        for (py in y0..y1) {
            val ny = (py + 0.5f - cy) * invRy
            val ny2 = ny * ny
            if (ny2 > 1.01f) continue
            val row = py * width
            for (px in x0..x1) {
                val nx = (px + 0.5f - cx) * invRx
                val r2 = nx * nx + ny2
                if (r2 <= 1.0f) {
                    val nz = sqrt((1f - r2).coerceAtLeast(0f))
                    val ndotl = nx * lightDirX + ny * lightDirY + nz * 0.68f
                    val col = when {
                        ndotl > 0.78f -> highlightArgb
                        ndotl > 0.34f -> baseArgb
                        ndotl > 0.04f -> midShadowArgb
                        else -> deepShadowArgb
                    }
                    pixels[row + px] = col
                }
            }
        }
    }

    fun fillCapsule(x0: Float, y0: Float, x1: Float, y1: Float, radius: Float, argb: Int) {
        val minX = floor(min(x0, x1) - radius).toInt().coerceAtLeast(0)
        val maxX = ceil(max(x0, x1) + radius).toInt().coerceAtMost(width - 1)
        val minY = floor(min(y0, y1) - radius).toInt().coerceAtLeast(0)
        val maxY = ceil(max(y0, y1) + radius).toInt().coerceAtMost(height - 1)
        val vx = x1 - x0
        val vy = y1 - y0
        val lenSq = (vx * vx + vy * vy).coerceAtLeast(0.0001f)
        val rSq = radius * radius
        for (py in minY..maxY) {
            val row = py * width
            val ppy = py + 0.5f
            for (px in minX..maxX) {
                val ppx = px + 0.5f
                val t = (((ppx - x0) * vx + (ppy - y0) * vy) / lenSq).coerceIn(0f, 1f)
                val cx = x0 + vx * t
                val cy = y0 + vy * t
                val dx = ppx - cx
                val dy = ppy - cy
                if (dx * dx + dy * dy <= rSq) {
                    pixels[row + px] = argb
                }
            }
        }
    }

    fun fillShadedCapsule(
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        radius: Float,
        highlightArgb: Int,
        baseArgb: Int,
        shadowArgb: Int,
    ) {
        val minX = floor(min(x0, x1) - radius).toInt().coerceAtLeast(0)
        val maxX = ceil(max(x0, x1) + radius).toInt().coerceAtMost(width - 1)
        val minY = floor(min(y0, y1) - radius).toInt().coerceAtLeast(0)
        val maxY = ceil(max(y0, y1) + radius).toInt().coerceAtMost(height - 1)
        val vx = x1 - x0
        val vy = y1 - y0
        val lenSq = (vx * vx + vy * vy).coerceAtLeast(0.0001f)
        val rSq = radius * radius
        val invR = 1f / radius.coerceAtLeast(0.5f)
        for (py in minY..maxY) {
            val row = py * width
            val ppy = py + 0.5f
            for (px in minX..maxX) {
                val ppx = px + 0.5f
                val t = (((ppx - x0) * vx + (ppy - y0) * vy) / lenSq).coerceIn(0f, 1f)
                val cx = x0 + vx * t
                val cy = y0 + vy * t
                val dx = ppx - cx
                val dy = ppy - cy
                if (dx * dx + dy * dy <= rSq) {
                    val shade = (dx * 0.65f - dy * 0.75f) * invR
                    pixels[row + px] = when {
                        shade > 0.32f -> highlightArgb
                        shade > -0.30f -> baseArgb
                        else -> shadowArgb
                    }
                }
            }
        }
    }

    /** Crisp scanline pixel polygon fill (zero antialiasing blur). */
    fun fillPolygon(xs: IntArray, ys: IntArray, argb: Int) {
        val n = min(xs.size, ys.size)
        if (n < 3) return
        var minY = height
        var maxY = -1
        for (i in 0 until n) {
            if (ys[i] < minY) minY = ys[i]
            if (ys[i] > maxY) maxY = ys[i]
        }
        minY = minY.coerceAtLeast(0)
        maxY = maxY.coerceAtMost(height - 1)
        val nodes = FloatArray(n)
        for (py in minY..maxY) {
            var count = 0
            var j = n - 1
            val scanY = py + 0.5f
            for (i in 0 until n) {
                val yi = ys[i].toFloat()
                val yj = ys[j].toFloat()
                if ((yi < scanY && yj >= scanY) || (yj < scanY && yi >= scanY)) {
                    nodes[count++] = xs[i] + (scanY - yi) / (yj - yi) * (xs[j] - xs[i])
                }
                j = i
            }
            // Insertion sort small intersection array
            for (a in 1 until count) {
                val key = nodes[a]
                var b = a - 1
                while (b >= 0 && nodes[b] > key) {
                    nodes[b + 1] = nodes[b]
                    b--
                }
                nodes[b + 1] = key
            }
            val row = py * width
            var k = 0
            while (k + 1 < count) {
                val sx = ceil(nodes[k] - 0.5f).toInt().coerceAtLeast(0)
                val ex = floor(nodes[k + 1] - 0.5f).toInt().coerceAtMost(width - 1)
                for (px in sx..ex) {
                    pixels[row + px] = argb
                }
                k += 2
            }
        }
    }

    fun fillDiamond(cx: Int, cy: Int, rx: Int, ry: Int, argb: Int) {
        fillPolygon(
            xs = intArrayOf(cx, cx + rx, cx, cx - rx),
            ys = intArrayOf(cy - ry, cy, cy + ry, cy),
            argb = argb,
        )
    }

    fun drawLine(x0: Int, y0: Int, x1: Int, y1: Int, argb: Int, thickness: Int = 1) {
        var cx = x0
        var cy = y0
        val dx = abs(x1 - x0)
        val dy = -abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx + dy
        val r = (thickness - 1).coerceAtLeast(0)
        while (true) {
            if (r == 0) {
                setPx(cx, cy, argb)
            } else {
                for (oy in -r..r) {
                    for (ox in -r..r) {
                        if (ox * ox + oy * oy <= r * r + 1) setPx(cx + ox, cy + oy, argb)
                    }
                }
            }
            if (cx == x1 && cy == y1) break
            val e2 = 2 * err
            if (e2 >= dy) {
                err += dy
                cx += sx
            }
            if (e2 <= dx) {
                err += dx
                cy += sy
            }
        }
    }

    /**
     * Composites [layer] onto this canvas while stamping a crisp, bold ink-black pixel outline
     * around every opaque pixel of [layer].
     *
     * @param outlineThickness 1 = 1px 8-neighbor crisp arcade ink border; 2 = chunky 2px CPS-2 outer silhouette.
     */
    fun blitWithOutline(
        layer: OptionBPixelCanvas,
        outlineArgb: Int = OPTION_B_INK_ARGB,
        outlineThickness: Int = 1,
        offsetX: Int = 0,
        offsetY: Int = 0,
    ) {
        val lw = layer.width
        val lh = layer.height
        val src = layer.pixels

        // Pass 1: crisp morphological pixel outline
        if (outlineThickness >= 1) {
            for (y in 0 until lh) {
                val srcRow = y * lw
                for (x in 0 until lw) {
                    if ((src[srcRow + x] ushr 24) == 0) continue
                    val tx = x + offsetX
                    val ty = y + offsetY
                    if (outlineThickness == 1) {
                        // Crisp 8-connected 1px outline (only on layer boundary pixels)
                        val isInterior = x > 0 && x < lw - 1 && y > 0 && y < lh - 1 &&
                            (src[srcRow + x - 1] ushr 24) != 0 &&
                            (src[srcRow + x + 1] ushr 24) != 0 &&
                            (src[srcRow - lw + x] ushr 24) != 0 &&
                            (src[srcRow + lw + x] ushr 24) != 0
                        if (!isInterior) {
                            for (oy in -1..1) {
                                for (ox in -1..1) {
                                    if (ox == 0 && oy == 0) continue
                                    setPx(tx + ox, ty + oy, outlineArgb)
                                }
                            }
                        }
                    } else {
                        // Chunky rounded 2px outer outline (radius <= 2.15 so corners stay crisp & round)
                        val isDeepInterior = x > 1 && x < lw - 2 && y > 1 && y < lh - 2 &&
                            (src[srcRow + x - 1] ushr 24) != 0 &&
                            (src[srcRow + x + 1] ushr 24) != 0 &&
                            (src[srcRow - lw + x] ushr 24) != 0 &&
                            (src[srcRow + lw + x] ushr 24) != 0
                        if (!isDeepInterior) {
                            for (oy in -2..2) {
                                for (ox in -2..2) {
                                    val d2 = ox * ox + oy * oy
                                    if (d2 in 1..5) {
                                        setPx(tx + ox, ty + oy, outlineArgb)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pass 2: opaque pixel layer on top of its own outline
        for (y in 0 until lh) {
            val srcRow = y * lw
            val dy = y + offsetY
            if (dy !in 0 until height) continue
            val dstRow = dy * width
            for (x in 0 until lw) {
                val p = src[srcRow + x]
                if ((p ushr 24) != 0) {
                    val dx = x + offsetX
                    if (dx in 0 until width) {
                        pixels[dstRow + dx] = p
                    }
                }
            }
        }
    }

    /** Adds an outer silhouette outline pass around the entire composite sprite. */
    fun applyOuterOutline(outlineArgb: Int = OPTION_B_INK_ARGB, thickness: Int = 1) {
        val snapshot = pixels.copyOf()
        for (y in 0 until height) {
            val row = y * width
            for (x in 0 until width) {
                if ((snapshot[row + x] ushr 24) != 0) continue
                var hasOpaqueNeighbor = false
                val r = thickness.coerceIn(1, 2)
                loop@ for (oy in -r..r) {
                    val ny = y + oy
                    if (ny !in 0 until height) continue
                    val nRow = ny * width
                    for (ox in -r..r) {
                        if (ox == 0 && oy == 0) continue
                        if (r == 2 && ox * ox + oy * oy > 5) continue
                        val nx = x + ox
                        if (nx in 0 until width && (snapshot[nRow + nx] ushr 24) != 0) {
                            hasOpaqueNeighbor = true
                            break@loop
                        }
                    }
                }
                if (hasOpaqueNeighbor) {
                    pixels[row + x] = outlineArgb
                }
            }
        }
    }

    fun countOpaquePixels(): Int {
        var count = 0
        for (p in pixels) {
            if ((p ushr 24) != 0) count++
        }
        return count
    }

    fun toImageBitmap(): ImageBitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bmp.setPixels(pixels, 0, width, 0, 0, width, height)
        return bmp.asImageBitmap()
    }
}

/** Signature Option B heavy arcade ink-black outline color (#05070C). */
const val OPTION_B_INK_ARGB: Int = 0xFF05070C.toInt()
const val OPTION_B_WHITE_HI: Int = 0xFFFFFFFF.toInt()
const val OPTION_B_WHITE_MID: Int = 0xFFE6EEF7.toInt()
const val OPTION_B_WHITE_SHADE: Int = 0xFFB5C5DA.toInt()
const val OPTION_B_WHITE_DEEP: Int = 0xFF7A8EA8.toInt()
const val OPTION_B_SILVER_HI: Int = 0xFFF2F7FC.toInt()
const val OPTION_B_SILVER_MID: Int = 0xFFBAC8D9.toInt()
const val OPTION_B_SILVER_SHADE: Int = 0xFF74849A.toInt()
const val OPTION_B_SILVER_DEEP: Int = 0xFF3E4A5C.toInt()
const val OPTION_B_GOLD_HI: Int = 0xFFFFF59D.toInt()
const val OPTION_B_GOLD_MID: Int = 0xFFFFC107.toInt()
const val OPTION_B_GOLD_SHADE: Int = 0xFFD97706.toInt()
const val OPTION_B_GOLD_DEEP: Int = 0xFF854D0E.toInt()
const val OPTION_B_CYAN_BRIGHT: Int = 0xFFB8FDFF.toInt()
const val OPTION_B_CYAN_MID: Int = 0xFF38F6FF.toInt()
const val OPTION_B_CYAN_DEEP: Int = 0xFF00ACC1.toInt()
const val OPTION_B_VISOR_BLACK: Int = 0xFF070A12.toInt()

/** Pre-packed ARGB palette derived directly from [Hd2dColorPalette] for fast pixel buffer fills. */
data class OptionBPackedPalette(
    val highlight: Int,
    val base: Int,
    val midShadow: Int,
    val deepShadow: Int,
    val outline: Int,
    val trim: Int,
    val trimHighlight: Int,
    val visorDark: Int,
    val visorGlint: Int,
    val mouthHi: Int,
    val mouthMid: Int,
    val mouthShadow: Int,
    val weaponBlade: Int,
    val weaponGlow: Int,
) {
    companion object {
        fun from(palette: Hd2dColorPalette, isHit: Boolean = false, isDefeat: Boolean = false): OptionBPackedPalette {
            if (isHit) {
                return OptionBPackedPalette(
                    highlight = 0xFFFFFFFF.toInt(),
                    base = 0xFFFFF8E1.toInt(),
                    midShadow = 0xFFFFE082.toInt(),
                    deepShadow = 0xFFFFB300.toInt(),
                    outline = OPTION_B_INK_ARGB,
                    trim = 0xFFFFFFFF.toInt(),
                    trimHighlight = 0xFFFFFFFF.toInt(),
                    visorDark = 0xFF263238.toInt(),
                    visorGlint = 0xFFFFFFFF.toInt(),
                    mouthHi = 0xFFFFFFFF.toInt(),
                    mouthMid = 0xFFFFF8E1.toInt(),
                    mouthShadow = 0xFFFFE082.toInt(),
                    weaponBlade = 0xFFFFFFFF.toInt(),
                    weaponGlow = 0xFFFFFFFF.toInt(),
                )
            }
            if (isDefeat) {
                return OptionBPackedPalette(
                    highlight = palette.midShadow.toArgb(),
                    base = palette.deepShadow.toArgb(),
                    midShadow = 0xFF1F2532.toInt(),
                    deepShadow = 0xFF11151E.toInt(),
                    outline = OPTION_B_INK_ARGB,
                    trim = 0xFF64748B.toInt(),
                    trimHighlight = 0xFF94A3B8.toInt(),
                    visorDark = OPTION_B_VISOR_BLACK,
                    visorGlint = 0xFF475569.toInt(),
                    mouthHi = 0xFF94A3B8.toInt(),
                    mouthMid = 0xFF64748B.toInt(),
                    mouthShadow = 0xFF334155.toInt(),
                    weaponBlade = 0xFF64748B.toInt(),
                    weaponGlow = 0xFF475569.toInt(),
                )
            }
            return OptionBPackedPalette(
                highlight = palette.highlight.toArgb(),
                base = palette.base.toArgb(),
                midShadow = palette.midShadow.toArgb(),
                deepShadow = palette.deepShadow.toArgb(),
                outline = OPTION_B_INK_ARGB,
                trim = palette.trim.toArgb(),
                trimHighlight = palette.trimHighlight.toArgb(),
                visorDark = OPTION_B_VISOR_BLACK,
                visorGlint = palette.visorGlint.toArgb(),
                mouthHi = OPTION_B_SILVER_HI,
                mouthMid = OPTION_B_SILVER_MID,
                mouthShadow = OPTION_B_SILVER_SHADE,
                weaponBlade = palette.weaponBlade.toArgb(),
                weaponGlow = palette.weaponGlow.toArgb(),
            )
        }
    }
}

/**
 * Memory-bounded LRU cache of rasterized Option B [ImageBitmap] sprites so animated 96×96
 * Rangers, 64×64 Helmets, and 96×96 Villains render at locked 60 FPS without per-frame allocations.
 */
object OptionBSpriteBitmapCache {
    private val cache = object : LruCache<String, ImageBitmap>(180) {}

    fun getOrRender(key: String, builder: () -> OptionBPixelCanvas): ImageBitmap {
        synchronized(cache) {
            cache.get(key)?.let { return it }
        }
        val rendered = builder().toImageBitmap()
        synchronized(cache) {
            cache.put(key, rendered)
        }
        return rendered
    }

    fun clear() {
        synchronized(cache) {
            cache.evictAll()
        }
    }
}

/** Draws a cached Option B [ImageBitmap] centered at [center] using crisp nearest-neighbor scaling. */
fun DrawScope.drawOptionBPixelBitmap(
    bitmap: ImageBitmap,
    center: Offset,
    drawWidthPx: Float,
    drawHeightPx: Float,
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null,
) {
    val w = drawWidthPx.roundToInt().coerceAtLeast(8)
    val h = drawHeightPx.roundToInt().coerceAtLeast(8)
    val left = (center.x - w * 0.5f).roundToInt()
    val top = (center.y - h * 0.5f).roundToInt()
    drawImage(
        image = bitmap,
        dstOffset = IntOffset(left, top),
        dstSize = IntSize(w, h),
        alpha = alpha,
        colorFilter = colorFilter,
        filterQuality = FilterQuality.None,
    )
}
