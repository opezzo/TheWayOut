package com.example.combat.vfx.pixel

enum class PixelVfxLayer {
    BACKGROUND_FLOOR,
    BEHIND_UNIT,
    CHARACTER_ATTACHED,
    ATTACK_PATTERN,
    PROJECTILE_BEAM,
    IMPACT_FLASH,
    FOREGROUND_PARTICLES,
    CINEMATIC_OVERLAY,
    LIGHTING_ATMOSPHERE
}

/**
 * Multi-layer compositing architecture for PixelVfxEngine.
 * Manages ordered render layers, transparency composition, buffer reuse, and clear operations.
 */
class PixelVfxCompositor(var width: Int, var height: Int) {
    private val buffers = mutableMapOf<PixelVfxLayer, PixelVfxBuffer>()
    private val touchedSinceClear = BooleanArray(PixelVfxLayer.entries.size)
    var enabledLayers = PixelVfxLayer.entries.toSet()

    fun getBuffer(layer: PixelVfxLayer): PixelVfxBuffer {
        touchedSinceClear[layer.ordinal] = true
        return buffers.getOrPut(layer) { PixelVfxBuffer(width, height) }
    }

    fun clearAll(color: Int = 0) {
        val markTouched = color != 0
        for ((layer, buf) in buffers) {
            if (touchedSinceClear[layer.ordinal] || markTouched) {
                buf.clear(color)
            }
            touchedSinceClear[layer.ordinal] = markTouched
        }
    }

    fun resize(newWidth: Int, newHeight: Int) {
        if (newWidth <= 0 || newHeight <= 0) return
        if (newWidth == width && newHeight == height) return
        width = newWidth
        height = newHeight
        for ((_, buf) in buffers) {
            buf.resize(newWidth, newHeight)
        }
    }

    fun compositeTo(target: PixelVfxBuffer) {
        val tgtPixels = target.pixels
        var copiedFirstLayer = false
        for (layer in ORDERED_LAYERS) {
            if (layer !in enabledLayers || !touchedSinceClear[layer.ordinal]) continue
            val srcBuf = buffers[layer] ?: continue
            val srcPixels = srcBuf.pixels
            val len = minOf(srcPixels.size, tgtPixels.size)
            if (!copiedFirstLayer) {
                System.arraycopy(srcPixels, 0, tgtPixels, 0, len)
                if (len < tgtPixels.size) {
                    tgtPixels.fill(0, len, tgtPixels.size)
                }
                copiedFirstLayer = true
            } else {
                for (i in 0 until len) {
                    val src = srcPixels[i]
                    if (src == 0) continue
                    val sa = (src ushr 24) and 0xFF
                    if (sa == 0) continue
                    val dst = tgtPixels[i]
                    tgtPixels[i] = if (sa == 255 || dst == 0) {
                        src
                    } else {
                        PixelVfxBlend.blendAlpha(dst, src)
                    }
                }
            }
        }
        if (!copiedFirstLayer) {
            target.clear(0)
        }
    }

    companion object {
        private val ORDERED_LAYERS = PixelVfxLayer.entries
    }
}
