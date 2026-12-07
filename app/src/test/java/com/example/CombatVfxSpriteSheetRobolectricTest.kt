package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawForegroundVfxPass
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxSpriteSheetStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CombatVfxSpriteSheetRobolectricTest {

    @After
    fun tearDown() {
        VfxSpriteSheetStore.clearCache()
    }

    @Test
    fun allBundledVfxSpriteSheets_resolveTransparentRgbaAndMatchExactGridDimensions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        VfxSpriteSheetStore.clearCache()

        val coreBundledNames = setOf(
            "vfx_sheet_hit_spark", "vfx_sheet_crit_impact", "vfx_sheet_ground_slam",
            "vfx_sheet_sword_slash", "vfx_sheet_dagger_flurry", "vfx_sheet_heavy_cleave",
            "vfx_sheet_spear_thrust", "vfx_sheet_energy_bolt", "vfx_sheet_energy_sphere",
            "vfx_sheet_energy_beam", "vfx_sheet_elem_fire", "vfx_sheet_elem_lightning",
            "vfx_sheet_elem_ice", "vfx_sheet_elem_water", "vfx_sheet_elem_wind",
            "vfx_sheet_elem_earth", "vfx_sheet_elem_light", "vfx_sheet_elem_darkness",
            "vfx_sheet_elem_corrosive", "vfx_sheet_heal_single", "vfx_sheet_heal_team",
            "vfx_sheet_shield_hex", "vfx_sheet_shield_shatter", "vfx_sheet_zord_summon",
            "vfx_sheet_zord_explosion", "vfx_sheet_megazord_finisher", "vfx_sheet_defeat_dissolve",
            "vfx_sheet_victory_burst"
        )
        val wiredByResName = CombatVfxRegistry.builtInSpecs
            .filter { it.spriteSheet.drawableResName in coreBundledNames }
            .distinctBy { it.spriteSheet.drawableResName }

        assertEquals(28, wiredByResName.size)

        val opts = BitmapFactory.Options().apply { inScaled = false }
        wiredByResName.forEach { spec ->
            val ref = spec.spriteSheet
            val resName = ref.drawableResName!!
            val imageBitmap = VfxSpriteSheetStore.resolve(context, resName)
            assertNotNull("Expected drawable $resName to resolve via VfxSpriteSheetStore", imageBitmap)

            val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
            assertTrue("Missing R.drawable.$resName", resId != 0)
            val rawBitmap = BitmapFactory.decodeResource(context.resources, resId, opts)
            assertNotNull("Failed to decode $resName", rawBitmap)

            assertEquals("$resName width % columns must be 0", 0, rawBitmap.width % ref.columns)
            assertEquals("$resName height % rows must be 0", 0, rawBitmap.height % ref.rows)
            assertEquals("$resName frameWidthPx mismatch", ref.frameWidthPx, rawBitmap.width / ref.columns)
            assertEquals("$resName frameHeightPx mismatch", ref.frameHeightPx, rawBitmap.height / ref.rows)

            // Confirm transparent background (corner alpha == 0) and visible RGBA pixel content
            val cornerPixel = rawBitmap.getPixel(0, 0)
            assertEquals("$resName corner pixel must be transparent", 0, (cornerPixel ushr 24) and 0xFF)

            val pixels = IntArray(rawBitmap.width * rawBitmap.height)
            rawBitmap.getPixels(pixels, 0, rawBitmap.width, 0, 0, rawBitmap.width, rawBitmap.height)
            val opaqueOrVisibleCount = pixels.count { ((it ushr 24) and 0xFF) > 0 }
            assertTrue("$resName must contain non-empty pixel artwork", opaqueOrVisibleCount > 100)
        }
    }

    @Test
    fun foregroundRenderer_drawsActiveSpriteSheetInstancesWithoutError() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        VfxSpriteSheetStore.clearCache()

        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        manager.triggerById("vfx_phys_sword_slash", "mmpr_red", listOf("putty_1"))
        manager.triggerById("vfx_elem_fire", "mmpr_red", listOf("putty_1"))
        manager.triggerById("vfx_support_heal_team", "mmpr_pink", listOf("mmpr_red", "mmpr_blue"))
        manager.triggerById("vfx_def_energy_shield", "mmpr_blue", listOf("mmpr_blue"))
        manager.triggerById("vfx_megazord_finisher_beam", "zord_dino_megazord", listOf("giant_goldar"))
        manager.advanceTime(220L)

        val resolvedSheets = mutableListOf<String>()
        val targetBitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(targetBitmap)
        val drawScope = CanvasDrawScope()
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(480f, 320f),
        ) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { unitId ->
                    when (unitId) {
                        "mmpr_red", "mmpr_pink", "mmpr_blue", "zord_dino_megazord" -> Offset(120f, 160f)
                        else -> Offset(360f, 160f)
                    }
                },
                stageCenter = Offset(240f, 160f),
                spriteSheetLookup = { resName ->
                    VfxSpriteSheetStore.resolve(context, resName)?.also { resolvedSheets.add(resName) }
                },
            )
        }

        assertEquals(5, manager.activeInstances().size)
        assertTrue(
            "Expected all 5 active VFX sprite sheets to be looked up & resolved cleanly",
            resolvedSheets.containsAll(
                listOf(
                    "vfx_sheet_sword_slash",
                    "vfx_sheet_elem_fire",
                    "vfx_sheet_heal_team",
                    "vfx_sheet_shield_hex",
                    "vfx_sheet_megazord_finisher",
                ),
            ),
        )
    }

    @Test
    fun openSourceNoticesAsset_creditsPixelfxMitLicense() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val text = context.assets.open("OPEN_SOURCE_NOTICES.txt").bufferedReader().use { it.readText() }
        assertTrue(text.contains("pixelfx"))
        assertTrue(text.contains("Hugo Duprez"))
        assertTrue(text.contains("MIT License"))
    }
}
