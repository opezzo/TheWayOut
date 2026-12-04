package com.example.combat.vfx.pixel

class PixelVfxParticle {
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var life: Float = 0f
    var maxLife: Float = 1f
    var color: Int = 0
    var active: Boolean = false

    fun reset(px: Float, py: Float, pvx: Float, pvy: Float, pLife: Float, pColor: Int) {
        x = px
        y = py
        vx = pvx
        vy = pvy
        life = pLife
        maxLife = pLife
        color = pColor
        active = true
    }
}

class PixelVfxParticlePool(capacity: Int = 256) {
    private val pool = Array(capacity) { PixelVfxParticle() }
    var activeCount: Int = 0
        private set

    fun obtain(x: Float, y: Float, vx: Float, vy: Float, life: Float, color: Int): PixelVfxParticle? {
        for (p in pool) {
            if (!p.active) {
                p.reset(x, y, vx, vy, life, color)
                activeCount++
                return p
            }
        }
        return null
    }

    fun stepPhysics(dt: Float, gravity: Float = 0f) {
        activeCount = 0
        for (p in pool) {
            if (!p.active) continue
            p.life -= dt
            if (p.life <= 0f) {
                p.active = false
                continue
            }
            p.vy += gravity * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            activeCount++
        }
    }

    fun forEachActive(action: (PixelVfxParticle) -> Unit) {
        for (p in pool) {
            if (p.active) {
                action(p)
            }
        }
    }

    fun updateAndDraw(dt: Float, buffer: PixelVfxBuffer, gravity: Float = 0f) {
        activeCount = 0
        for (p in pool) {
            if (!p.active) continue
            p.life -= dt
            if (p.life <= 0f) {
                p.active = false
                continue
            }
            p.vy += gravity * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            activeCount++

            PixelVfxRasterizer.dot(buffer, p.x, p.y, p.color, (p.life / p.maxLife).coerceIn(0f, 1f))
        }
    }

    fun clear() {
        for (p in pool) {
            p.active = false
        }
        activeCount = 0
    }
}
