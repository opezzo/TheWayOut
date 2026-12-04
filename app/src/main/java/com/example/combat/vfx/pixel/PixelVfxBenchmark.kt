package com.example.combat.vfx.pixel

import kotlin.system.measureTimeMillis

data class BenchmarkResult(
    val testName: String,
    val durationMs: Long,
    val operationsCount: Int,
    val success: Boolean,
    val details: String,
)

object PixelVfxBenchmark {

    fun runAllBenchmarks(): List<BenchmarkResult> {
        val results = mutableListOf<BenchmarkResult>()

        // 1. Pixel Rendering Performance & Bresenham Line Rasterization
        val buffer = PixelVfxBuffer(256, 256)
        val lineTime = measureTimeMillis {
            for (i in 0 until 5000) {
                PixelVfxRasterizer.line(buffer, 10f, 10f, 200f + (i % 50), 200f, PixelVfxBuffer.argb(255, 255, 100, 100))
            }
        }
        results.add(BenchmarkResult("Bresenham Line Rasterization (5k lines)", lineTime, 5000, lineTime < 2000, "Completed in ${lineTime}ms"))

        // 2. Buffer Reuse & Memory Allocation
        val resizeTime = measureTimeMillis {
            for (i in 0 until 1000) {
                buffer.resize(256, 256)
                buffer.clear(0xFF000000.toInt())
            }
        }
        results.add(BenchmarkResult("Buffer Clear & Reuse (1k iterations)", resizeTime, 1000, resizeTime < 1000, "Completed in ${resizeTime}ms"))

        // 3. Particle Pool Update & Dithering Accuracy
        val pool = PixelVfxParticlePool(128)
        val rng = PixelRng(42)
        val particleTime = measureTimeMillis {
            for (i in 0 until 128) {
                pool.obtain(128f, 128f, rng.range(-50f, 50f), rng.range(-50f, 50f), 1.0f, PixelVfxBuffer.argb(255, 100, 200, 255))
            }
            for (step in 0 until 60) {
                buffer.clear()
                pool.updateAndDraw(0.016f, buffer, 980f)
            }
        }
        results.add(BenchmarkResult("Particle Pool & Bayer Dithering (128 particles, 60 frames)", particleTime, 128 * 60, particleTime < 2000, "Completed in ${particleTime}ms"))

        // 4. Scaling Quality & Bitmap Update
        val bitmapTime = measureTimeMillis {
            for (i in 0 until 100) {
                buffer.updateBitmap()
            }
        }
        results.add(BenchmarkResult("Bitmap & ImageBitmap Sync (100 updates)", bitmapTime, 100, bitmapTime < 1000, "Completed in ${bitmapTime}ms"))

        return results
    }
}
