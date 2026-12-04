package com.example

import com.example.combat.vfx.pixel.PixelVfxBenchmark
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.combat.vfx.pixel.PixelVfxParticlePool
import com.example.combat.vfx.pixel.PixelVfxRasterizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PixelVfxEngineTest {

    @Test
    fun testPixelVfxBufferAllocationAndClear() {
        val buffer = PixelVfxBuffer(64, 64)
        assertEquals(64, buffer.width)
        assertEquals(64, buffer.height)
        buffer.clear(0xFF112233.toInt())
        assertEquals(0xFF112233.toInt(), buffer.getPixel(10, 10))
    }

    @Test
    fun testBresenhamLineAndDot() {
        val buffer = PixelVfxBuffer(32, 32)
        val color = PixelVfxBuffer.argb(255, 255, 255, 255)
        PixelVfxRasterizer.dot(buffer, 5f, 5f, color)
        assertEquals(color, buffer.getPixel(5, 5))

        PixelVfxRasterizer.line(buffer, 0f, 0f, 10f, 0f, color)
        assertEquals(color, buffer.getPixel(5, 0))
    }

    @Test
    fun testParticlePoolLifecycle() {
        val pool = PixelVfxParticlePool(10)
        val color = PixelVfxBuffer.argb(255, 255, 0, 0)
        val p = pool.obtain(0f, 0f, 1f, 1f, 1.0f, color)
        assertTrue(p != null)
        assertEquals(1, pool.activeCount)

        val buffer = PixelVfxBuffer(32, 32)
        pool.updateAndDraw(0.5f, buffer)
        assertEquals(1, pool.activeCount)

        pool.updateAndDraw(0.6f, buffer)
        assertEquals(0, pool.activeCount)
    }

    @Test
    fun testPhase1BenchmarksPassSuccessfully() {
        val results = PixelVfxBenchmark.runAllBenchmarks()
        assertTrue("Benchmarks must not be empty", results.isNotEmpty())
        for (res in results) {
            assertTrue("Benchmark [${res.testName}] failed: ${res.details}", res.success)
        }
    }

    @Test
    fun testRainVfxIntegration() {
        val rain = com.example.combat.vfx.pixel.RainVfxEffect(density = 0.2f)
        val buffer = PixelVfxBuffer(200, 200)
        rain.update(0.016f)
        rain.draw(buffer)
        val bitmap = buffer.updateBitmap()
        assertTrue(bitmap.width > 0)
        assertTrue(bitmap.height > 0)

        rain.stop()
        assertTrue(!rain.isDone()) // has active drops/bits initially
    }

    @Test
    fun testPixelVfxBufferResizeLargerSmallerUnchangedAndBitmapUpdate() {
        val buffer = PixelVfxBuffer(64, 64)
        val initialPixels = buffer.pixels
        assertEquals(64 * 64, initialPixels.size)

        // Unchanged dimensions must preserve exact IntArray instance (zero reallocation)
        buffer.resize(64, 64)
        org.junit.Assert.assertSame(initialPixels, buffer.pixels)

        // Resize larger: reallocates pixels safely and updates bitmap without bounds failure
        buffer.resize(240, 160)
        assertEquals(240, buffer.width)
        assertEquals(160, buffer.height)
        assertEquals(240 * 160, buffer.pixels.size)
        val magenta = PixelVfxBuffer.argb(255, 255, 0, 255)
        buffer.setPixel(239, 159, magenta)
        assertEquals(magenta, buffer.getPixel(239, 159))
        val largerBitmap = buffer.updateBitmap()
        assertEquals(240, largerBitmap.width)
        assertEquals(160, largerBitmap.height)

        // Resize smaller: reallocates pixels safely and produces matching ImageBitmap
        buffer.resize(48, 32)
        assertEquals(48, buffer.width)
        assertEquals(32, buffer.height)
        assertEquals(48 * 32, buffer.pixels.size)
        val cyan = PixelVfxBuffer.argb(255, 0, 255, 255)
        buffer.setPixel(47, 31, cyan)
        assertEquals(cyan, buffer.getPixel(47, 31))
        val smallerBitmap = buffer.updateBitmap()
        assertEquals(48, smallerBitmap.width)
        assertEquals(32, smallerBitmap.height)
    }
}
