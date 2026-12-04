package com.example.combat.vfx.pixel

interface PixelVfxEffectInstance {
    val id: String
    val layer: PixelVfxLayer
    val priority: Int
    val isDone: Boolean
    fun update(dt: Float)
    fun render(buffer: PixelVfxBuffer)
    fun cancel()
}

/**
 * Effect orchestration manager supporting concurrent effects, update/render ordering,
 * and combat speed scaling (1x, 2x, 4x).
 */
class PixelVfxOrchestrator(var width: Int, var height: Int) {
    val compositor = PixelVfxCompositor(width, height)
    private val activeEffects = mutableListOf<PixelVfxEffectInstance>()

    fun resize(newWidth: Int, newHeight: Int) {
        if (newWidth <= 0 || newHeight <= 0) return
        if (newWidth == width && newHeight == height) return
        width = newWidth
        height = newHeight
        compositor.resize(newWidth, newHeight)
    }

    fun addEffect(effect: PixelVfxEffectInstance) {
        if (activeEffects.none { it.id == effect.id }) {
            activeEffects.add(effect)
            activeEffects.sortBy { it.priority }
        }
    }

    fun removeEffect(effect: PixelVfxEffectInstance): Boolean {
        return activeEffects.remove(effect)
    }

    fun removeEffectById(id: String): Boolean {
        return activeEffects.removeAll { it.id == id }
    }

    fun retainAll(activeIds: Set<String>) {
        activeEffects.removeAll { it.id !in activeIds }
    }

    fun getActiveEffects(): List<PixelVfxEffectInstance> = activeEffects.toList()

    fun update(dt: Float, speedMultiplier: Float = 1f) {
        val scaledDt = dt * speedMultiplier.coerceIn(0.1f, 8f)
        val iterator = activeEffects.iterator()
        while (iterator.hasNext()) {
            val fx = iterator.next()
            fx.update(scaledDt)
            if (fx.isDone) {
                iterator.remove()
            }
        }
    }

    fun renderAll() {
        compositor.clearAll(0)
        for (fx in activeEffects) {
            if (!fx.isDone) {
                val buf = compositor.getBuffer(fx.layer)
                fx.render(buf)
            }
        }
    }

    fun clearAll() {
        for (fx in activeEffects) {
            fx.cancel()
        }
        activeEffects.clear()
        compositor.clearAll(0)
    }

    val activeCount: Int
        get() = activeEffects.size
}
