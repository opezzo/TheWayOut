package com.example.combat.vfx.pixel

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import com.example.combat.vfx.VfxRenderPattern
import com.example.model.StatusEffectType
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

        // 5. Realistic Combat Workload Benchmarks (Ordinary Ranger, Multi-Target AoE, Multi-Status, Zord, Megazord)
        results.addAll(runCombatWorkloadBenchmarks())

        return results
    }

    /**
     * Repeatable combat workload benchmark suite measuring per-frame software rendering cost
     * across ordinary Ranger strikes, multi-target AoE, stacked sustained statuses (including Stun Confusion),
     * Zord cannon salvos, and full-scale Megazord finisher attacks on a 384x256 pixel VFX stage buffer.
     */
    fun runCombatWorkloadBenchmarks(): List<BenchmarkResult> {
        val results = mutableListOf<BenchmarkResult>()
        val stageBuf = PixelVfxBuffer(384, 256)
        val syntheticSheet = createSyntheticTestSheet(96, 96, 8, 2)
        val grade = PixelVfxColorGrade(
            primaryArgb = PixelVfxBuffer.argb(255, 229, 37, 33),
            secondaryArgb = PixelVfxBuffer.argb(255, 255, 180, 0),
            strength = 0.80f,
        )

        // A. Ordinary Ranger single-target strike (30 frames)
        val rangerTime = measureTimeMillis {
            for (f in 0 until 30) {
                stageBuf.clear(0)
                syntheticSheet.blitTransformedCentered(
                    buffer = stageBuf,
                    frameIndex = f % 16,
                    centerX = 250f,
                    centerY = 128f,
                    scaleX = 1.4f,
                    scaleY = 1.4f,
                    rotationRad = 0f,
                    alpha = 0.96f,
                    colorGrade = grade,
                    blend = PixelVfxSpriteBlend.ALPHA,
                )
            }
        }
        results.add(
            BenchmarkResult(
                testName = "Ordinary Ranger Combat (30 frames)",
                durationMs = rangerTime,
                operationsCount = 30,
                success = rangerTime < 450,
                details = "${rangerTime}ms total (${"%.2f".format(rangerTime / 30.0)}ms/frame)",
            ),
        )

        // B. Multi-target AoE (4 targets, rotated + axis-aligned layers, 30 frames)
        val aoeTargets = listOf(Offset(230f, 80f), Offset(280f, 110f), Offset(240f, 165f), Offset(310f, 185f))
        val multiTargetTime = measureTimeMillis {
            for (f in 0 until 30) {
                stageBuf.clear(0)
                aoeTargets.forEachIndexed { idx, tgt ->
                    syntheticSheet.blitTransformedCentered(
                        buffer = stageBuf,
                        frameIndex = (f + idx) % 16,
                        centerX = tgt.x,
                        centerY = tgt.y,
                        scaleX = 1.35f,
                        scaleY = 1.35f,
                        rotationRad = 0f,
                        alpha = 0.92f,
                        colorGrade = grade,
                        blend = PixelVfxSpriteBlend.ALPHA,
                    )
                }
            }
        }
        results.add(
            BenchmarkResult(
                testName = "Multi-Target 4-Unit AoE (30 frames)",
                durationMs = multiTargetTime,
                operationsCount = 120,
                success = multiTargetTime < 900,
                details = "${multiTargetTime}ms total (${"%.2f".format(multiTargetTime / 30.0)}ms/frame)",
            ),
        )

        // C. Multiple sustained statuses on 4 units (Stun Confusion, Burn, Poison, Armor Break — 30 frames)
        PixelVfxAssetLibrary.registerTestSheet(PixelVfxAssetLibrary.GA_STUN_CONFUSION, syntheticSheet)
        PixelVfxAssetLibrary.registerTestSheet(PixelVfxAssetLibrary.GA_FIRE_SHIELD, syntheticSheet)
        PixelVfxAssetLibrary.registerTestSheet(PixelVfxAssetLibrary.GA_DEFENSE_DOWN, syntheticSheet)
        val statusList = listOf(StatusEffectType.STUN, StatusEffectType.BURN, StatusEffectType.ARMOR_BREAK)
        val statusTime = measureTimeMillis {
            for (f in 0 until 30) {
                stageBuf.clear(0)
                val phase = f / 30f
                aoeTargets.forEachIndexed { idx, pos ->
                    statusList.forEach { st ->
                        PixelStatusRendererHelper.renderCharacterAttachedStatus(
                            buffer = stageBuf,
                            statusType = st,
                            unitCenter = pos,
                            spriteSpanPx = 96f,
                            px = 2.4f,
                            pulsePhase = (phase + idx * 0.17f) % 1f,
                            safeTopPx = 16f,
                        )
                    }
                }
            }
        }
        results.add(
            BenchmarkResult(
                testName = "Multi-Status 4-Unit Sustained Pass (30 frames)",
                durationMs = statusTime,
                operationsCount = 30 * 4 * statusList.size,
                success = statusTime < 900,
                details = "${statusTime}ms total (${"%.2f".format(statusTime / 30.0)}ms/frame)",
            ),
        )

        // D. Zord Combat Beam + Explosion (30 frames)
        val zordTime = measureTimeMillis {
            for (f in 0 until 30) {
                stageBuf.clear(0)
                syntheticSheet.blitTransformedCentered(
                    buffer = stageBuf,
                    frameIndex = f % 16,
                    centerX = 192f,
                    centerY = 128f,
                    scaleX = 2.8f,
                    scaleY = 1.4f,
                    rotationRad = 0.22f,
                    alpha = 0.95f,
                    colorGrade = grade,
                    blend = PixelVfxSpriteBlend.ADDITIVE,
                )
                syntheticSheet.blitTransformedCentered(
                    buffer = stageBuf,
                    frameIndex = (f + 4) % 16,
                    centerX = 288f,
                    centerY = 132f,
                    scaleX = 1.8f,
                    scaleY = 1.8f,
                    rotationRad = 0f,
                    alpha = 0.96f,
                    colorGrade = null,
                    blend = PixelVfxSpriteBlend.ALPHA,
                )
            }
        }
        results.add(
            BenchmarkResult(
                testName = "Zord Combat Beam & Explosion (30 frames)",
                durationMs = zordTime,
                operationsCount = 60,
                success = zordTime < 900,
                details = "${zordTime}ms total (${"%.2f".format(zordTime / 30.0)}ms/frame)",
            ),
        )

        // E. Megazord Large-Scale Colossal Slash & Finisher Beam (30 frames)
        val megazordSlash = PixelMegazordEffectInstance(
            id = "bench_mz_slash",
            origin = Offset(96f, 136f),
            targets = listOf(Offset(276f, 128f), Offset(312f, 152f)),
            pattern = VfxRenderPattern.MEGAZORD_COLOSSAL_SLASH,
            primaryColor = PixelVfxBuffer.argb(255, 229, 37, 33),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 213, 79),
            scale = 1.85f,
        )
        val megazordTime = measureTimeMillis {
            for (f in 0 until 30) {
                stageBuf.clear(0)
                megazordSlash.setProgress(f / 29f)
                megazordSlash.render(stageBuf)
                syntheticSheet.blitTransformedCentered(
                    buffer = stageBuf,
                    frameIndex = f % 16,
                    centerX = 276f,
                    centerY = 128f,
                    scaleX = 2.4f,
                    scaleY = 2.4f,
                    rotationRad = 0f,
                    alpha = 0.96f,
                    colorGrade = grade,
                    blend = PixelVfxSpriteBlend.ALPHA,
                )
            }
        }
        results.add(
            BenchmarkResult(
                testName = "Megazord Colossal Slash + HD Sheet Composite (30 frames)",
                durationMs = megazordTime,
                operationsCount = 30,
                success = megazordTime < 1200,
                details = "${megazordTime}ms total (${"%.2f".format(megazordTime / 30.0)}ms/frame)",
            ),
        )

        return results
    }

    private fun createSyntheticTestSheet(fw: Int, fh: Int, cols: Int, rows: Int): PixelVfxSpriteSheet {
        val bmp = Bitmap.createBitmap(fw * cols, fh * rows, Bitmap.Config.ARGB_8888)
        val fill = PixelVfxBuffer.argb(220, 255, 190, 64)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val ox = c * fw + fw / 4
                val oy = r * fh + fh / 4
                for (y in 0 until fh / 2) {
                    for (x in 0 until fw / 2) {
                        if ((x + y) % 2 == 0) {
                            bmp.setPixel(ox + x, oy + y, fill)
                        }
                    }
                }
            }
        }
        return PixelVfxSpriteSheet(bmp, fw, fh, cols, rows, "bench_synthetic_16f")
    }
}

