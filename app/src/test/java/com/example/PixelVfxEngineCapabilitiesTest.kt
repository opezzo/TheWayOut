package com.example

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import com.example.combat.vfx.pixel.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PixelVfxEngineCapabilitiesTest {

    @Test
    fun testPixelBlendingModes() {
        val opaqueRed = PixelVfxBuffer.argb(255, 255, 0, 0)
        val opaqueBlue = PixelVfxBuffer.argb(255, 0, 0, 255)
        val semiGreen = PixelVfxBuffer.argb(128, 0, 255, 0)

        // Alpha blend over
        val alphaRes = PixelVfxBlend.blendAlpha(opaqueRed, semiGreen)
        assertTrue(((alphaRes ushr 24) and 0xFF) > 0)

        // Additive blend
        val addRes = PixelVfxBlend.blendAdditive(opaqueRed, opaqueBlue)
        assertEquals(255, (addRes ushr 16) and 0xFF)
        assertEquals(255, addRes and 0xFF)

        // Screen blend
        val screenRes = PixelVfxBlend.blendScreen(opaqueRed, opaqueBlue)
        assertTrue(screenRes != 0)

        // Ensure pure black pixels in additive/screen modes over transparent dest never produce opaque black squares
        val opaqueBlack = PixelVfxBuffer.argb(255, 0, 0, 0)
        assertEquals(0, PixelVfxBlend.blendAdditive(0, opaqueBlack))
        assertEquals(0, PixelVfxBlend.blendScreen(0, opaqueBlack))

        // Ensure low-alpha background noise does not pull overlapping bright semi-transparent pixels toward black
        val faintDarkNoise = PixelVfxBuffer.argb(4, 10, 10, 10)
        val brightGlow = PixelVfxBuffer.argb(128, 240, 200, 120)
        val blendedGlow = PixelVfxBlend.blendAlpha(faintDarkNoise, brightGlow)
        assertTrue("Red channel should remain bright (>220)", ((blendedGlow ushr 16) and 0xFF) > 220)
    }

    @Test
    fun testSpriteSheetBlitting() {
        val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
        bitmap.setPixel(4, 4, PixelVfxBuffer.argb(255, 255, 255, 255))
        val sheet = PixelVfxSpriteSheet(bitmap, 8, 8, 2, 2)

        val buffer = PixelVfxBuffer(32, 32)
        sheet.blitFrame(buffer, 0, 0, 0, scale = 2)

        val blittedColor = buffer.getPixel(8, 8) // (4,4) * scale 2
        assertEquals(PixelVfxBuffer.argb(255, 255, 255, 255), blittedColor)
    }

    @Test
    fun testMultiLayerCompositing() {
        val compositor = PixelVfxCompositor(64, 64)
        val floorBuf = compositor.getBuffer(PixelVfxLayer.BACKGROUND_FLOOR)
        floorBuf.setPixel(10, 10, PixelVfxBuffer.argb(255, 100, 100, 100))

        val finalBuf = PixelVfxBuffer(64, 64)
        compositor.compositeTo(finalBuf)

        assertEquals(PixelVfxBuffer.argb(255, 100, 100, 100), finalBuf.getPixel(10, 10))
    }

    @Test
    fun testCoordinateMapper() {
        val stageW = 1000f
        val stageH = 600f
        val bufW = 200
        val bufH = 120

        val mapper = PixelVfxCoordinateMapper(stageW, stageH, bufW, bufH)
        val mapped = mapper.mapToBuffer(Offset(500f, 300f))
        assertEquals(100f, mapped.x, 0.01f)
        assertEquals(60f, mapped.y, 0.01f)

        val anchorMapped = mapper.mapUnitAnchor(Offset(500f, 300f), 100f, CombatAnchor.HEAD)
        assertTrue(anchorMapped.y < mapped.y)
    }

    @Test
    fun testOrchestratorAndCombatSpeeds() {
        class MockEffect(override val id: String) : PixelVfxEffectInstance {
            override val layer = PixelVfxLayer.ATTACK_PATTERN
            override val priority = 1
            var progress = 0f
            override val isDone: Boolean
                get() = progress >= 1f

            override fun update(dt: Float) {
                progress += dt
            }

            override fun render(buffer: PixelVfxBuffer) {
                buffer.setPixel(5, 5, PixelVfxBuffer.argb(255, 255, 255, 255))
            }

            override fun cancel() {
                progress = 1f
            }
        }

        val orchestrator = PixelVfxOrchestrator(64, 64)
        val fx = MockEffect("test_fx")
        orchestrator.addEffect(fx)

        // Test 1x speed
        orchestrator.update(0.5f, 1f)
        assertEquals(1, orchestrator.activeCount)

        // Test 4x speed completion
        orchestrator.update(0.2f, 4f) // 0.2 * 4 = 0.8 -> progress = 1.3
        assertEquals(0, orchestrator.activeCount)
    }
}
