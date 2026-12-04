package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawForegroundVfxPass
import com.example.combat.vfx.VfxParticleShape
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxSpriteSheetStore
import com.example.combat.vfx.VfxWeaponFamily
import com.example.combat.vfx.pixel.*
import com.example.model.GameCatalog
import com.example.model.RangerSeason
import com.example.ui.hd2d.Hd2dWeaponStyle
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PixelCombatPilotMigrationTest {

    @Before
    fun setUp() {
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
    }

    @After
    fun tearDown() {
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        VfxSpriteSheetStore.clearCache()
    }

    private fun countNonZeroInBox(
        buf: PixelVfxBuffer,
        centerX: Int,
        centerY: Int,
        halfRadius: Int,
    ): Int {
        var count = 0
        val minX = (centerX - halfRadius).coerceAtLeast(0)
        val maxX = (centerX + halfRadius).coerceAtMost(buf.width - 1)
        val minY = (centerY - halfRadius).coerceAtLeast(0)
        val maxY = (centerY + halfRadius).coerceAtMost(buf.height - 1)
        for (y in minY..maxY) {
            for (x in minX..maxX) {
                if (buf.pixels[y * buf.width + x] != 0) {
                    count++
                }
            }
        }
        return count
    }

    @Test
    fun testWeaponSlashMigrationInstance() {
        val slash = PixelWeaponSlashEffectInstance(
            id = "slash_1",
            origin = Offset(50f, 50f),
            target = Offset(100f, 100f),
            pattern = VfxRenderPattern.SWORD_ARC_SLASH,
            primaryColor = PixelVfxBuffer.argb(255, 255, 255, 255),
            secondaryColor = PixelVfxBuffer.argb(255, 200, 200, 200),
            totalDuration = 0.5f
        )

        assertEquals(PixelVfxLayer.ATTACK_PATTERN, slash.layer)
        assertTrue(!slash.isDone)

        val buffer = PixelVfxBuffer(200, 200)
        slash.update(0.3f)
        slash.render(buffer)
        assertTrue(!slash.isDone)

        slash.update(0.3f)
        assertTrue(slash.isDone)
    }

    @Test
    fun testPhysicalImpactMigrationInstance() {
        val impact = PixelPhysicalImpactEffectInstance(
            id = "impact_1",
            center = Offset(100f, 100f),
            pattern = VfxRenderPattern.MELEE_IMPACT_BURST,
            primaryColor = PixelVfxBuffer.argb(255, 255, 200, 0),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 255, 255),
            totalDuration = 0.4f
        )

        assertEquals(PixelVfxLayer.IMPACT_FLASH, impact.layer)
        assertTrue(!impact.isDone)

        val buffer = PixelVfxBuffer(200, 200)
        impact.update(0.5f)
        impact.render(buffer)
        assertTrue(impact.isDone)
    }

    @Test
    fun testPilotOrchestratorSpeedCompatibility() {
        val orchestrator = PixelVfxOrchestrator(200, 200)
        val slash = PixelWeaponSlashEffectInstance(
            id = "slash_speed",
            origin = Offset(50f, 50f),
            target = Offset(100f, 100f),
            pattern = VfxRenderPattern.SWORD_ARC_SLASH,
            primaryColor = PixelVfxBuffer.argb(255, 255, 255, 255),
            secondaryColor = PixelVfxBuffer.argb(255, 200, 200, 200),
            totalDuration = 0.5f
        )
        orchestrator.addEffect(slash)

        // Test 4x speed progression
        orchestrator.update(0.2f, 4f) // 0.2 * 4 = 0.8s elapsed (greater than 0.5s duration)
        assertEquals(0, orchestrator.activeCount)
    }

    @Test
    fun testEnergyBlastBoltMigrationInstance() {
        val bolt = PixelEnergyBlastEffectInstance(
            id = "bolt_1",
            origins = listOf(Offset(50f, 50f)),
            targets = listOf(Offset(150f, 150f)),
            pattern = VfxRenderPattern.ENERGY_BLAST_BOLT,
            primaryColor = PixelVfxBuffer.argb(255, 0, 255, 255),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 255, 255),
            totalDuration = 0.68f
        )

        assertEquals(PixelVfxLayer.PROJECTILE_BEAM, bolt.layer)
        assertTrue(!bolt.isDone)

        val buffer = PixelVfxBuffer(300, 300)
        bolt.update(0.34f)
        bolt.render(buffer)
        assertTrue(!bolt.isDone)

        bolt.update(0.35f)
        assertTrue(bolt.isDone)
    }

    @Test
    fun testMultiTargetSimultaneousChoreography() {
        val multiBolt = PixelEnergyBlastEffectInstance(
            id = "multi_bolt_sim",
            origins = listOf(Offset(50f, 50f), Offset(50f, 70f)),
            targets = listOf(Offset(150f, 150f), Offset(150f, 200f)),
            pattern = VfxRenderPattern.ENERGY_BLAST_BOLT,
            primaryColor = PixelVfxBuffer.argb(255, 255, 215, 0),
            secondaryColor = PixelVfxBuffer.argb(255, 0, 255, 255),
            totalDuration = 0.68f,
            isSequential = false
        )

        val buffer = PixelVfxBuffer(300, 300)
        multiBolt.update(0.3f)
        multiBolt.render(buffer)
        assertTrue(!multiBolt.isDone)
    }

    @Test
    fun testSequentialChoreography() {
        val seqBolt = PixelEnergyBlastEffectInstance(
            id = "seq_bolt",
            origins = listOf(Offset(50f, 50f), Offset(50f, 70f)),
            targets = listOf(Offset(150f, 150f), Offset(150f, 200f)),
            pattern = VfxRenderPattern.ENERGY_BLAST_BOLT,
            primaryColor = PixelVfxBuffer.argb(255, 255, 0, 0),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 255, 255),
            totalDuration = 0.85f,
            isSequential = true,
            staggerDelay = 0.15f
        )

        val buffer = PixelVfxBuffer(300, 300)
        seqBolt.update(0.4f)
        seqBolt.render(buffer)
        assertTrue(!seqBolt.isDone)
        seqBolt.update(0.5f)
        assertTrue(seqBolt.isDone)
    }

    @Test
    fun testCentralizedAoeChoreography() {
        val aoeBolt = PixelEnergyBlastEffectInstance(
            id = "aoe_bolt",
            origins = listOf(Offset(50f, 50f)),
            targets = listOf(Offset(120f, 120f), Offset(180f, 120f)),
            pattern = VfxRenderPattern.ENERGY_BLAST_BOLT,
            primaryColor = PixelVfxBuffer.argb(255, 120, 0, 255),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 255, 255),
            totalDuration = 0.68f,
            isCentralizedAoe = true,
            aoeCenter = Offset(150f, 120f)
        )

        val buffer = PixelVfxBuffer(300, 300)
        aoeBolt.update(0.34f)
        aoeBolt.render(buffer)
        assertTrue(!aoeBolt.isDone)
    }

    @Test
    fun testEnergyBeamMigrationInstance() {
        val beam = PixelEnergyBeamEffectInstance(
            id = "beam_1",
            origin = Offset(50f, 50f),
            target = Offset(200f, 200f),
            pattern = VfxRenderPattern.ENERGY_BEAM_CANNON,
            primaryColor = PixelVfxBuffer.argb(255, 0, 255, 255),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 255, 255),
            totalDuration = 1.04f
        )

        assertEquals(PixelVfxLayer.PROJECTILE_BEAM, beam.layer)
        assertTrue(!beam.isDone)

        val buffer = PixelVfxBuffer(300, 300)
        beam.update(0.5f)
        beam.render(buffer)
        assertTrue(!beam.isDone)

        beam.update(0.6f)
        assertTrue(beam.isDone)
    }

    @Test
    fun testBlasterMuzzleFlashMigrationInstance() {
        val muzzle = PixelBlasterMuzzleFlashEffectInstance(
            id = "muzzle_1",
            origin = Offset(50f, 50f),
            pattern = VfxRenderPattern.BLASTER_BARRAGE,
            primaryColor = PixelVfxBuffer.argb(255, 255, 255, 0),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 100, 0),
            totalDuration = 0.5f
        )

        assertEquals(PixelVfxLayer.IMPACT_FLASH, muzzle.layer)
        assertTrue(!muzzle.isDone)

        val buffer = PixelVfxBuffer(200, 200)
        muzzle.update(0.2f)
        muzzle.render(buffer)
        assertTrue(!muzzle.isDone)

        muzzle.update(0.4f)
        assertTrue(muzzle.isDone)
    }

    @Test
    fun testBowVolleyMigrationInstance() {
        val volley = PixelBowVolleyEffectInstance(
            id = "volley_1",
            origins = listOf(Offset(50f, 50f)),
            targets = listOf(Offset(180f, 180f)),
            pattern = VfxRenderPattern.BOW_ENERGY_VOLLEY,
            primaryColor = PixelVfxBuffer.argb(255, 0, 255, 128),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 255, 255),
            totalDuration = 0.75f,
            boltCount = 2
        )

        assertEquals(PixelVfxLayer.PROJECTILE_BEAM, volley.layer)
        assertTrue(!volley.isDone)

        val buffer = PixelVfxBuffer(300, 300)
        volley.update(0.35f)
        volley.render(buffer)
        assertTrue(!volley.isDone)

        volley.update(0.45f)
        assertTrue(volley.isDone)
    }

    // =========================================================================
    // PHASE 3C.3G-B1 REGRESSION TESTS (PART 8 ITEMS 1-12)
    // =========================================================================

    /**
     * Covers Part 8 Items 1 & 2:
     * - Migrated melee patterns execute through PixelVfxEngine when a PNG sprite sheet is available.
     * - No unintended duplicate rendering occurs (spriteSheetDrawsLastFrame == 0 for fully migrated patterns,
     *   and foregroundPixelPassDrawsLastFrame == 1 per frame).
     */
    @Test
    fun testMigratedMeleePatternsExecuteThroughPixelVfxEngineWhenSpriteSheetIsPresentWithoutDuplicateDraw() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val meleeEventIds = listOf(
            "vfx_phys_sword_slash",
            "vfx_phys_axe_cleave",
            "vfx_phys_dagger_flurry",
            "vfx_phys_staff_swing"
        )

        val targetBitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(targetBitmap)
        val drawScope = CanvasDrawScope()

        for (eventId in meleeEventIds) {
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val manager = CombatVfxManager(VfxQualityPreset.HIGH)
            manager.triggerById(eventId, "mmpr_red", listOf("putty_1"))
            manager.advanceTime(200L) // Active phase

            var sheetResolved = false
            drawScope.draw(
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
                canvas = canvas,
                size = Size(480f, 320f)
            ) {
                drawForegroundVfxPass(
                    instances = manager.activeInstances(),
                    quality = VfxQualityPreset.HIGH,
                    resolveAnchor = { unitId ->
                        if (unitId == "mmpr_red") Offset(120f, 160f) else Offset(340f, 160f)
                    },
                    stageCenter = Offset(240f, 160f),
                    spriteSheetLookup = { resName ->
                        VfxSpriteSheetStore.resolve(context, resName)?.also { sheetResolved = true }
                    }
                )
            }

            assertTrue("Expected PNG sprite sheet lookup to resolve for $eventId", sheetResolved)
            assertEquals(
                "Expected no duplicate static sprite-sheet draw for migrated melee pattern $eventId",
                0,
                HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame
            )
            assertEquals(
                "Expected exactly 1 composited foreground PixelVfxEngine pass draw for $eventId",
                1,
                HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame
            )

            val fgBuffer = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
            val nonZeroAtTarget = countNonZeroInBox(fgBuffer, 340, 160, 45)
            assertTrue(
                "Expected non-zero PixelVfxEngine pixels at target for $eventId even with sprite sheet present (got $nonZeroAtTarget)",
                nonZeroAtTarget > 25
            )
        }
    }

    /**
     * Covers Part 8 Items 3, 4, 5 & 6:
     * - Cached foreground PixelVfxBuffer is reused across frames at matching dimensions.
     * - Buffer resizing works when stage dimensions change while preserving active instances.
     * - Previous-frame pixels do not leak into later frames when anchor moves or effect completes.
     * - Concurrent effects do not corrupt or overwrite each other's output in the shared buffer.
     */
    @Test
    fun testForegroundBufferReuseResizingNoStalePixelLeakAndConcurrentComposition() {
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        manager.triggerById("vfx_phys_sword_slash", "mmpr_red", listOf("putty_1"))
        manager.triggerById("vfx_phys_axe_cleave", "mmpr_black", listOf("putty_2"))
        manager.advanceTime(180L)

        var putty1Anchor = Offset(320f, 110f)
        val putty2Anchor = Offset(340f, 230f)

        val bitmap1 = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas1 = Canvas(bitmap1)
        val drawScope = CanvasDrawScope()

        // Frame 1 at 480x320
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas1,
            size = Size(480f, 320f)
        ) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { unitId ->
                    when (unitId) {
                        "mmpr_red" -> Offset(120f, 110f)
                        "mmpr_black" -> Offset(120f, 230f)
                        "putty_1" -> putty1Anchor
                        else -> putty2Anchor
                    }
                },
                stageCenter = Offset(240f, 160f)
            )
        }

        val bufferFrame1 = HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest()
        assertNotNull(bufferFrame1)
        // Item 6: Concurrent effects both appear in the same composited foreground buffer without overwriting
        assertTrue(
            "Expected sword slash pixels around putty_1 (320,110)",
            countNonZeroInBox(bufferFrame1!!, 320, 110, 36) > 20
        )
        assertTrue(
            "Expected axe cleave pixels around putty_2 (340,230) in same composited buffer",
            countNonZeroInBox(bufferFrame1, 340, 230, 42) > 20
        )
        assertEquals(
            "Concurrent effects must composite in a single foreground drawImage pass",
            1,
            HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame
        )

        // Frame 2 at same dimensions (480x320), move putty_1 far away to test Item 3 (reuse) & Item 5 (no stale leak)
        putty1Anchor = Offset(240f, 70f)
        manager.advanceTime(32L)
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas1,
            size = Size(480f, 320f)
        ) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { unitId ->
                    when (unitId) {
                        "mmpr_red" -> Offset(120f, 70f)
                        "mmpr_black" -> Offset(120f, 230f)
                        "putty_1" -> putty1Anchor
                        else -> putty2Anchor
                    }
                },
                stageCenter = Offset(240f, 160f)
            )
        }

        val bufferFrame2 = HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest()
        // Item 3: Exact same PixelVfxBuffer instance is reused when dimensions are unchanged
        assertSame("Expected cached foreground PixelVfxBuffer to be reused across frames", bufferFrame1, bufferFrame2)

        // Item 5: Old putty_1 coordinate (355, 110) must be completely cleared (no stale pixel leak)
        assertEquals(
            "Expected stale pixels at old target coordinate (355,110) to be cleared",
            0,
            countNonZeroInBox(bufferFrame2!!, 355, 110, 12)
        )
        assertTrue(
            "Expected updated pixels at new target coordinate (240,70)",
            countNonZeroInBox(bufferFrame2, 240, 70, 36) > 20
        )

        // Item 4: Resize stage to 640x360 and verify buffer resizes cleanly while active instances survive
        val bitmapResized = Bitmap.createBitmap(640, 360, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvasResized = Canvas(bitmapResized)
        manager.advanceTime(16L)
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvasResized,
            size = Size(640f, 360f)
        ) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { unitId ->
                    when (unitId) {
                        "mmpr_red" -> Offset(120f, 70f)
                        "mmpr_black" -> Offset(120f, 230f)
                        "putty_1" -> putty1Anchor
                        else -> putty2Anchor
                    }
                },
                stageCenter = Offset(320f, 180f)
            )
        }

        val bufferResized = HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest()
        assertNotNull(bufferResized)
        assertEquals(640, bufferResized!!.width)
        assertEquals(360, bufferResized.height)
        assertTrue(
            "Expected active effects to survive stage resize and render into resized buffer",
            countNonZeroInBox(bufferResized, 240, 70, 36) > 20 &&
                countNonZeroInBox(bufferResized, 340, 230, 42) > 20
        )
    }

    /**
     * Covers Part 8 Items 7, 8 & 12:
     * - Multiple targets in a single event maintain independent persistent effect instances.
     * - Each logical effect instance is advanced at most once per frame (updateCount == 1 per frame).
     * - Lifecycle cleanup removes completed/expired instances and clears the foreground buffer.
     */
    @Test
    fun testMultiTargetInstanceIsolationSingleFrameAdvanceAndLifecycleCleanup() {
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        manager.triggerById(
            effectId = "vfx_phys_sword_slash",
            attackerId = "mmpr_red",
            targetIds = listOf("putty_1", "putty_2")
        )
        manager.advanceTime(180L)

        val bitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(bitmap)
        val drawScope = CanvasDrawScope()

        val resolveAnchor: (String) -> Offset = { unitId ->
            when (unitId) {
                "mmpr_red" -> Offset(100f, 160f)
                "putty_1" -> Offset(330f, 100f)
                "putty_2" -> Offset(330f, 220f)
                else -> Offset(240f, 160f)
            }
        }

        // Frame 1
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(480f, 320f)
        ) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = resolveAnchor,
                stageCenter = Offset(240f, 160f)
            )
        }

        val activeKeys = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
        val slashKeys = activeKeys.filter { it.contains(":SWORD_ARC_SLASH:") }
        // Item 7: Two distinct persistent instances for the two targets of the same event
        assertEquals("Expected 2 isolated slash instances for 2 targets", 2, slashKeys.size)

        val fgBuffer = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
        assertTrue(
            "Expected pixels at target 1 (330,100)",
            countNonZeroInBox(fgBuffer, 330, 100, 34) > 20
        )
        assertTrue(
            "Expected pixels at target 2 (330,220)",
            countNonZeroInBox(fgBuffer, 330, 220, 34) > 20
        )

        // Item 8: Each target instance was updated exactly once during Frame 1
        slashKeys.forEach { key ->
            val fx = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(key) as PixelWeaponSlashEffectInstance
            assertEquals("Expected updateCount == 1 after Frame 1 for $key", 1, fx.updateCount)
        }

        // Frame 2: Advance one more frame and verify updateCount increments by exactly 1 (to 2)
        manager.advanceTime(32L)
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(480f, 320f)
        ) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = resolveAnchor,
                stageCenter = Offset(240f, 160f)
            )
        }

        slashKeys.forEach { key ->
            val fx = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(key) as PixelWeaponSlashEffectInstance
            assertEquals("Expected updateCount == 2 after Frame 2 for $key", 2, fx.updateCount)
        }

        // Item 12: Advance past total duration and render empty active list -> all persistent instances pruned
        manager.advanceTime(2000L)
        assertTrue("Expected manager instances to expire", manager.activeInstances().isEmpty())
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(480f, 320f)
        ) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = resolveAnchor,
                stageCenter = Offset(240f, 160f)
            )
        }

        assertTrue(
            "Expected all persistent pilot keys to be cleaned up after completion",
            HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().isEmpty()
        )
        assertEquals(
            "Expected foreground buffer to be cleared after all effects complete",
            0,
            fgBuffer.pixels.count { it != 0 }
        )
    }

    /**
     * Covers Part 8 Item 9:
     * - Sword, Axe, Dagger, and Staff produce pairwise distinguishable pixel output even when
     *   given identical origin, target, progress, scale, and colors.
     */
    @Test
    fun testMeleeWeaponPatternsProducePairwiseDistinguishablePixelOutputs() {
        val patterns = listOf(
            VfxRenderPattern.SWORD_ARC_SLASH,
            VfxRenderPattern.AXE_HEAVY_CLEAVE,
            VfxRenderPattern.DAGGER_CROSS_FLURRY,
            VfxRenderPattern.STAFF_SHOCK_SWING
        )
        val primary = PixelVfxBuffer.argb(255, 255, 64, 64)
        val secondary = PixelVfxBuffer.argb(255, 255, 255, 255)
        val origin = Offset(60f, 100f)
        val target = Offset(130f, 100f)

        val snapshots = patterns.associateWith { pattern ->
            val buf = PixelVfxBuffer(220, 220)
            val inst = PixelWeaponSlashEffectInstance(
                id = "melee_${pattern.name}",
                origin = origin,
                target = target,
                pattern = pattern,
                primaryColor = primary,
                secondaryColor = secondary,
                totalDuration = 0.5f,
                scale = 1.0f
            )
            inst.update(0.25f) // progress = 0.5f
            inst.render(buf)
            buf.pixels.clone()
        }

        // Every pattern must render substantial non-zero pixel content
        snapshots.forEach { (pattern, pixels) ->
            val nonZero = pixels.count { it != 0 }
            assertTrue("Expected $pattern to render non-zero pixels (got $nonZero)", nonZero > 50)
        }

        // Every pair of patterns must differ structurally across the pixel buffer
        for (i in patterns.indices) {
            for (j in i + 1 until patterns.size) {
                val pA = patterns[i]
                val pB = patterns[j]
                val pixA = snapshots.getValue(pA)
                val pixB = snapshots.getValue(pB)
                val differingPixels = pixA.indices.count { idx -> pixA[idx] != pixB[idx] }
                assertTrue(
                    "Expected $pA and $pB to have distinct pixel geometry (differingPixels=$differingPixels)",
                    differingPixels > 80
                )
            }
        }
    }

    /**
     * Covers Part 8 Item 10:
     * - Weapon-attached trails (WEAPON_ATTACHED_TRAIL / vfx_weapon_special_form / vfx_weapon_signature_unique)
     *   anchor to and follow the caster's weapon anchor rather than drawing a generic slash around a distant target.
     */
    @Test
    fun testWeaponAttachedTrailFollowsCasterWeaponAnchorAndDifferentiatesWeaponFamilies() {
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        manager.triggerById(
            effectId = "vfx_weapon_special_form",
            attackerId = "mmpr_green",
            targetIds = listOf("far_enemy")
        )
        manager.advanceTime(180L)

        var casterCenter = Offset(100f, 160f)
        val distantTargetCenter = Offset(410f, 160f)

        val bitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(bitmap)
        val drawScope = CanvasDrawScope()

        // Frame 1: Render at initial caster position
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(480f, 320f)
        ) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { unitId ->
                    if (unitId == "mmpr_green") casterCenter else distantTargetCenter
                },
                stageCenter = Offset(240f, 160f)
            )
        }

        // Frame 2: Caster lunges forward so weaponTip moves from (126,144) to (166,144)
        casterCenter = Offset(140f, 160f)
        manager.advanceTime(32L)
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(480f, 320f)
        ) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { unitId ->
                    if (unitId == "mmpr_green") casterCenter else distantTargetCenter
                },
                stageCenter = Offset(240f, 160f)
            )
        }

        val trailKeys = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
            .filter { it.contains(":WEAPON_ATTACHED_TRAIL:") }
        assertEquals("Expected 1 caster-attached weapon trail instance", 1, trailKeys.size)
        val trailInstance = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(trailKeys.first())
        assertTrue(
            "Expected PixelWeaponTrailEffectInstance for WEAPON_ATTACHED_TRAIL",
            trailInstance is PixelWeaponTrailEffectInstance
        )

        val fgBuffer = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
        // Weapon tip at Frame 2 is casterCenter (140,160) + Offset(26,-16) = (166,144)
        val pixelsAroundCasterWeapon = countNonZeroInBox(fgBuffer, 155, 144, 42)
        val pixelsAtDistantTarget = countNonZeroInBox(fgBuffer, 410, 160, 28)

        assertTrue(
            "Expected weapon-attached trail pixels anchored around caster weapon tip (got $pixelsAroundCasterWeapon)",
            pixelsAroundCasterWeapon > 30
        )
        assertEquals(
            "Expected weapon-attached trail NOT to draw a slash circle around distant target (410,160)",
            0,
            pixelsAtDistantTarget
        )

        // Also verify weapon family/style differentiation between SPECIAL_FORM and SIGNATURE_UNIQUE (WOLF_MORPHER_CLAW)
        val bufSpecial = PixelVfxBuffer(220, 220)
        val specialTrail = PixelWeaponTrailEffectInstance(
            id = "trail_special",
            weaponAnchor = Offset(90f, 110f),
            targetAnchor = Offset(180f, 110f),
            primaryColor = PixelVfxBuffer.argb(255, 255, 215, 0),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 255, 255),
            totalDuration = 0.6f,
            weaponFamily = VfxWeaponFamily.SPECIAL_FORM,
            weaponStyle = Hd2dWeaponStyle.SILVERIZER
        )
        specialTrail.update(0.25f)
        specialTrail.updateAnchors(Offset(115f, 110f), Offset(180f, 110f))
        specialTrail.render(bufSpecial)

        val bufClaws = PixelVfxBuffer(220, 220)
        val clawTrail = PixelWeaponTrailEffectInstance(
            id = "trail_claws",
            weaponAnchor = Offset(90f, 110f),
            targetAnchor = Offset(180f, 110f),
            primaryColor = PixelVfxBuffer.argb(255, 255, 215, 0),
            secondaryColor = PixelVfxBuffer.argb(255, 255, 255, 255),
            totalDuration = 0.6f,
            weaponFamily = VfxWeaponFamily.SIGNATURE_UNIQUE,
            weaponStyle = Hd2dWeaponStyle.WOLF_MORPHER_CLAW
        )
        clawTrail.update(0.25f)
        clawTrail.updateAnchors(Offset(115f, 110f), Offset(180f, 110f))
        clawTrail.render(bufClaws)

        val diffTrailPixels = bufSpecial.pixels.indices.count { bufSpecial.pixels[it] != bufClaws.pixels[it] }
        assertTrue(
            "Expected SPECIAL_FORM trail and WOLF_MORPHER_CLAW signature trail to produce distinct pixel geometry (diff=$diffTrailPixels)",
            diffTrailPixels > 40
        )
    }

    /**
     * Covers Part 8 Item 11:
     * - Spear thrust (SPEAR_PIERCE_THRUST / vfx_phys_spear_thrust / vfx_weapon_spear) executes
     *   through PixelVfxEngine in live combat with multi-target isolation and directional pierce geometry.
     */
    @Test
    fun testSpearThrustExecutesThroughPixelVfxEngineInLiveCombatWithMultiTargetIsolation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val spearEvents = listOf("vfx_phys_spear_thrust", "vfx_weapon_spear")

        val bitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(bitmap)
        val drawScope = CanvasDrawScope()

        for (eventId in spearEvents) {
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val manager = CombatVfxManager(VfxQualityPreset.HIGH)
            manager.triggerById(
                effectId = eventId,
                attackerId = "mmpr_blue",
                targetIds = listOf("putty_1", "putty_2")
            )
            manager.advanceTime(360L)

            drawScope.draw(
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
                canvas = canvas,
                size = Size(480f, 320f)
            ) {
                drawForegroundVfxPass(
                    instances = manager.activeInstances(),
                    quality = VfxQualityPreset.HIGH,
                    resolveAnchor = { unitId ->
                        when (unitId) {
                            "mmpr_blue" -> Offset(110f, 160f)
                            "putty_1" -> Offset(340f, 100f)
                            "putty_2" -> Offset(340f, 220f)
                            else -> Offset(240f, 160f)
                        }
                    },
                    stageCenter = Offset(240f, 160f),
                    spriteSheetLookup = { resName ->
                        VfxSpriteSheetStore.resolve(context, resName)
                    }
                )
            }

            val spearKeys = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
                .filter { it.contains(":SPEAR_PIERCE_THRUST:") }
            assertEquals("Expected 2 isolated spear thrust instances for $eventId", 2, spearKeys.size)
            spearKeys.forEach { key ->
                val inst = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(key)
                assertTrue(
                    "Expected PixelSpearThrustEffectInstance for $key",
                    inst is PixelSpearThrustEffectInstance
                )
            }

            assertEquals(
                "Expected no duplicate static sprite-sheet draw for migrated spear pattern $eventId",
                0,
                HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame
            )

            val fgBuffer = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
            assertTrue(
                "Expected spear thrust pixels along lane to target 1 (340,100) for $eventId",
                countNonZeroInBox(fgBuffer, 295, 115, 55) > 25
            )
            assertTrue(
                "Expected spear thrust pixels along lane to target 2 (340,220) for $eventId",
                countNonZeroInBox(fgBuffer, 295, 200, 55) > 25
            )
        }
    }

    /**
     * Covers Part 7:
     * - VfxVisualIdentityResolver.resolve uses weaponStyle for fallback particleShape and motifStyle
     *   while preserving existing season, special-character, and energy-motif resolutions.
     */
    @Test
    fun testVisualIdentityResolverConnectsWeaponStyleFallbackWithoutBreakingSeasonIdentity() {
        val lanceIdentity = VfxVisualIdentityResolver.resolve(
            season = null,
            characterKey = null,
            weaponStyle = Hd2dWeaponStyle.POWER_LANCE,
            energyMotif = null
        )
        assertEquals(VfxParticleShape.JAGGED_BOLT, lanceIdentity.particleShape)
        assertEquals("weapon_power_lance", lanceIdentity.motifStyle)

        val batonIdentity = VfxVisualIdentityResolver.resolve(
            season = null,
            characterKey = null,
            weaponStyle = Hd2dWeaponStyle.DELTA_BATON,
            energyMotif = null
        )
        assertEquals(VfxParticleShape.HEX_SHARD, batonIdentity.particleShape)
        assertEquals("weapon_delta_baton", batonIdentity.motifStyle)

        // Season identity still takes precedence when season is provided
        val zeoLanceIdentity = VfxVisualIdentityResolver.resolve(
            season = RangerSeason.ZEO,
            characterKey = null,
            weaponStyle = Hd2dWeaponStyle.POWER_LANCE,
            energyMotif = null
        )
        assertEquals(VfxParticleShape.HEX_SHARD, zeoLanceIdentity.particleShape)
        assertEquals("season_zeo", zeoLanceIdentity.motifStyle)
    }

    // =========================================================================
    // PHASE 3C.3G-B2 REGRESSION TESTS (BLASTER BARRAGE, ENERGY BEAMS,
    // MULTI-ORIGIN CONVERGENCE, DYNAMIC MULTI-HIT SCALING & ANCHOR LATCHING)
    // =========================================================================

    @Test
    fun testBlasterBarrageFullLiveMigrationMultiTargetAndAliasResolution() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(HdPixelVfxCanvasRenderer.isMigratedPixelVfxPattern(VfxRenderPattern.BLASTER_BARRAGE))
        assertTrue(HdPixelVfxCanvasRenderer.isFullyMigratedPixelVfxPattern(VfxRenderPattern.BLASTER_BARRAGE))

        val bitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(bitmap)
        val drawScope = CanvasDrawScope()

        val blasterIds = listOf("vfx_weapon_blaster", "vfx_weapon_blaster_fire")
        for (effectId in blasterIds) {
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val manager = CombatVfxManager(VfxQualityPreset.HIGH)
            val instance = manager.triggerById(
                effectId = effectId,
                attackerId = "space_red",
                targetIds = listOf("quantron_1", "quantron_2"),
                hitCount = 3,
                weaponStyle = Hd2dWeaponStyle.DELTA_SCANNER_BLASTER,
            )
            assertNotNull("Expected $effectId to resolve and enqueue a valid instance", instance)

            // Phase 1: Early execution (220ms -> p ~ 0.39) where muzzle flash (< 0.40) and in-flight bolts are active
            manager.advanceTime(220L)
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
                            "space_red" -> Offset(100f, 160f)
                            "quantron_1" -> Offset(360f, 95f)
                            "quantron_2" -> Offset(360f, 225f)
                            else -> Offset(240f, 160f)
                        }
                    },
                    stageCenter = Offset(240f, 160f),
                    spriteSheetLookup = { resName ->
                        VfxSpriteSheetStore.resolve(context, resName)
                    },
                )
            }

            val activeKeys = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
            val muzzleKeys = activeKeys.filter { it.contains(":BLASTER_MUZZLE:") }
            val barrageKeys = activeKeys.filter { it.contains(":BLASTER_BARRAGE:") }
            assertEquals("Expected 1 emitter muzzle flash key for $effectId", 1, muzzleKeys.size)
            assertEquals("Expected 2 isolated per-target blaster barrage keys for $effectId", 2, barrageKeys.size)

            assertEquals(
                "Expected 0 static sprite-sheet draws for fully migrated BLASTER_BARRAGE ($effectId)",
                0,
                HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame,
            )
            assertEquals(
                "Expected 1 composited foreground PixelVfxEngine pass for $effectId",
                1,
                HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame,
            )

            val fgFlight = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
            assertTrue(
                "Expected muzzle flash pixels near weapon tip for $effectId",
                countNonZeroInBox(fgFlight, 122, 156, 26) > 8,
            )
            assertTrue(
                "Expected upper lane projectile pixels in flight for $effectId",
                countNonZeroInBox(fgFlight, 230, 126, 55) > 10,
            )
            assertTrue(
                "Expected lower lane projectile pixels in flight for $effectId",
                countNonZeroInBox(fgFlight, 230, 192, 55) > 10,
            )

            // Phase 2: Impact window (advance +530ms -> 750ms / 1040ms -> p = 0.721)
            manager.advanceTime(530L)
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
                            "space_red" -> Offset(100f, 160f)
                            "quantron_1" -> Offset(360f, 95f)
                            "quantron_2" -> Offset(360f, 225f)
                            else -> Offset(240f, 160f)
                        }
                    },
                    stageCenter = Offset(240f, 160f),
                    spriteSheetLookup = { resName ->
                        VfxSpriteSheetStore.resolve(context, resName)
                    },
                )
            }
            val fgImpact = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
            assertTrue(
                "Expected impact burst pixels at target 1 (360,95) for $effectId",
                countNonZeroInBox(fgImpact, 360, 95, 32) > 8,
            )
            assertTrue(
                "Expected impact burst pixels at target 2 (360,225) for $effectId",
                countNonZeroInBox(fgImpact, 360, 225, 32) > 8,
            )
        }
    }

    @Test
    fun testBlasterArchetypesDualEmitterHeavyCannonSonicWaveAndStandardProduceDistinctGeometry() {
        assertEquals(
            BlasterPresentationArchetype.DUAL_EMITTER,
            PixelCombatLiveIntegration.resolveBlasterArchetype(Hd2dWeaponStyle.DELTA_BLASTER),
        )
        assertEquals(
            BlasterPresentationArchetype.DUAL_EMITTER,
            PixelCombatLiveIntegration.resolveBlasterArchetype(Hd2dWeaponStyle.TURBO_HAND_BLASTERS),
        )
        assertEquals(
            BlasterPresentationArchetype.DUAL_EMITTER,
            PixelCombatLiveIntegration.resolveBlasterArchetype(Hd2dWeaponStyle.PTERA_GRIPS),
        )
        assertEquals(
            BlasterPresentationArchetype.HEAVY_CANNON,
            PixelCombatLiveIntegration.resolveBlasterArchetype(Hd2dWeaponStyle.TURBO_THUNDER_CANNON),
        )
        assertEquals(
            BlasterPresentationArchetype.HEAVY_CANNON,
            PixelCombatLiveIntegration.resolveBlasterArchetype(Hd2dWeaponStyle.TITANIUM_LASER),
        )
        assertEquals(
            BlasterPresentationArchetype.SONIC_WAVE,
            PixelCombatLiveIntegration.resolveBlasterArchetype(Hd2dWeaponStyle.SONIC_FIN),
        )
        assertEquals(
            BlasterPresentationArchetype.SONIC_WAVE,
            PixelCombatLiveIntegration.resolveBlasterArchetype(
                weaponStyle = Hd2dWeaponStyle.DELTA_SCANNER_BLASTER,
                energyMotif = com.example.ui.hd2d.RangerEnergyMotif.SONIC_PULSE,
            ),
        )
        assertEquals(
            BlasterPresentationArchetype.STANDARD_LASER,
            PixelCombatLiveIntegration.resolveBlasterArchetype(Hd2dWeaponStyle.DELTA_SCANNER_BLASTER),
        )

        val origin = Offset(80f, 120f)
        val target = Offset(240f, 120f)
        val c1 = PixelVfxBuffer.argb(255, 56, 246, 255)
        val c2 = PixelVfxBuffer.argb(255, 255, 215, 0)

        fun renderArchetype(style: Hd2dWeaponStyle, progress: Float = 0.28f): PixelVfxBuffer {
            val buf = PixelVfxBuffer(320, 240)
            val inst = PixelBlasterBarrageEffectInstance(
                id = "blaster_${style.name}",
                origin = origin,
                target = target,
                primaryColor = c1,
                secondaryColor = c2,
                hitCount = 1,
                weaponStyle = style,
            )
            inst.setProgress(progress)
            inst.render(buf)
            return buf
        }

        val bufStandard = renderArchetype(Hd2dWeaponStyle.DELTA_SCANNER_BLASTER)
        val bufDual = renderArchetype(Hd2dWeaponStyle.DELTA_BLASTER)
        val bufHeavy = renderArchetype(Hd2dWeaponStyle.TURBO_THUNDER_CANNON)
        val bufSonic = renderArchetype(Hd2dWeaponStyle.SONIC_FIN)

        val dualUpperLane = countNonZeroInBox(bufDual, 145, 108, 9)
        val dualLowerLane = countNonZeroInBox(bufDual, 145, 132, 9)
        assertTrue(
            "Expected DUAL_EMITTER to emit from both upper ($dualUpperLane) and lower ($dualLowerLane) lateral emitter lanes",
            dualUpperLane > 5 && dualLowerLane > 5,
        )

        val standardTotal = bufStandard.pixels.count { it != 0 }
        val heavyTotal = bufHeavy.pixels.count { it != 0 }
        assertTrue(
            "Expected HEAVY_CANNON plasma slug ($heavyTotal px) to be heavier than STANDARD_LASER ($standardTotal px)",
            heavyTotal > standardTotal + 35,
        )

        val sonicDiffFromStandard = bufSonic.pixels.indices.count { bufSonic.pixels[it] != bufStandard.pixels[it] }
        assertTrue(
            "Expected SONIC_WAVE to produce distinct curved wavefront geometry vs STANDARD_LASER (diff=$sonicDiffFromStandard)",
            sonicDiffFromStandard > 35,
        )
    }

    @Test
    fun testEnergyBeamCannonAndMultiOriginCombinedWeaponConvergenceLiveMigration() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(HdPixelVfxCanvasRenderer.isMigratedPixelVfxPattern(VfxRenderPattern.ENERGY_BEAM_CANNON))
        assertTrue(HdPixelVfxCanvasRenderer.isFullyMigratedPixelVfxPattern(VfxRenderPattern.ENERGY_BEAM_CANNON))
        assertTrue(HdPixelVfxCanvasRenderer.isMigratedPixelVfxPattern(VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE))
        assertTrue(HdPixelVfxCanvasRenderer.isFullyMigratedPixelVfxPattern(VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE))

        val bitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(bitmap)
        val drawScope = CanvasDrawScope()

        // 1. Concurrent ENERGY_BEAM_CANNON with explicit custom color override
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        val customBeamPrimary = androidx.compose.ui.graphics.Color(0xFF10B981)
        val customBeamSecondary = androidx.compose.ui.graphics.Color(0xFFA7F3D0)

        manager.triggerById(
            effectId = "vfx_energy_beam_laser",
            attackerId = "spd_omega",
            targetIds = listOf("troobian_1", "troobian_2"),
            primaryColor = customBeamPrimary,
            secondaryColor = customBeamSecondary,
        )
        manager.advanceTime(420L)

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
                        "spd_omega" -> Offset(95f, 160f)
                        "troobian_1" -> Offset(370f, 95f)
                        "troobian_2" -> Offset(370f, 225f)
                        else -> Offset(240f, 160f)
                    }
                },
                stageCenter = Offset(240f, 160f),
                spriteSheetLookup = { resName ->
                    VfxSpriteSheetStore.resolve(context, resName)
                },
            )
        }

        val beamKeys = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
            .filter { it.contains(":ENERGY_BEAM_CANNON:") }
        assertEquals("Expected 2 isolated concurrent ENERGY_BEAM_CANNON instances", 2, beamKeys.size)
        assertEquals(
            "Expected 0 duplicate PNG sprite-sheet draws for ENERGY_BEAM_CANNON",
            0,
            HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame,
        )

        val expectedPrimArgb = android.graphics.Color.argb(
            (customBeamPrimary.alpha * 255).toInt(),
            (customBeamPrimary.red * 255).toInt(),
            (customBeamPrimary.green * 255).toInt(),
            (customBeamPrimary.blue * 255).toInt(),
        )
        beamKeys.forEach { key ->
            val inst = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(key) as? PixelEnergyBeamEffectInstance
            assertNotNull("Expected PixelEnergyBeamEffectInstance for $key", inst)
            assertEquals("Expected custom primary color override to be preserved on beam", expectedPrimArgb, inst!!.primaryColor)
        }

        val fgBeam = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
        assertTrue(
            "Expected upper beam pixels in shared foreground buffer",
            countNonZeroInBox(fgBeam, 250, 125, 45) > 60,
        )
        assertTrue(
            "Expected lower beam pixels in shared foreground buffer without overwriting upper beam",
            countNonZeroInBox(fgBeam, 250, 195, 45) > 60,
        )

        // 2. Multi-Origin COMBINED_WEAPON_CONVERGENCE (vfx_weapon_combined_weapon & vfx_weapon_combined_fire)
        val comboEffects = listOf(
            "vfx_weapon_combined_weapon" to com.example.model.ComboVfxStyle.DRAGON_CANNON,
            "vfx_weapon_combined_fire" to com.example.model.ComboVfxStyle.HURRICANE_VORTEX,
        )
        for ((comboEffectId, comboStyle) in comboEffects) {
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val comboMgr = CombatVfxManager(VfxQualityPreset.HIGH)
            val inst = comboMgr.triggerById(
                effectId = comboEffectId,
                attackerId = "mmpr_red",
                targetIds = listOf("boss_goldar"),
                comboStyle = comboStyle,
                participatingUnitIds = listOf("mmpr_red", "mmpr_blue", "mmpr_black", "mmpr_yellow", "mmpr_pink"),
            )
            assertNotNull("Expected $comboEffectId to resolve and enqueue", inst)
            comboMgr.advanceTime(520L)

            drawScope.draw(
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
                canvas = canvas,
                size = Size(480f, 320f),
            ) {
                drawForegroundVfxPass(
                    instances = comboMgr.activeInstances(),
                    quality = VfxQualityPreset.HIGH,
                    resolveAnchor = { unitId ->
                        when (unitId) {
                            "mmpr_red" -> Offset(90f, 70f)
                            "mmpr_blue" -> Offset(90f, 115f)
                            "mmpr_black" -> Offset(90f, 160f)
                            "mmpr_yellow" -> Offset(90f, 205f)
                            "mmpr_pink" -> Offset(90f, 250f)
                            "boss_goldar" -> Offset(380f, 160f)
                            else -> Offset(240f, 160f)
                        }
                    },
                    stageCenter = Offset(240f, 160f),
                    spriteSheetLookup = { resName ->
                        VfxSpriteSheetStore.resolve(context, resName)
                    },
                )
            }

            val convergenceKeys = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
                .filter { it.contains(":COMBINED_WEAPON_CONVERGENCE:") }
            assertEquals(
                "Expected 5 independent emitter beam instances for 5 participating Rangers ($comboEffectId)",
                5,
                convergenceKeys.size,
            )
            assertEquals(
                "Expected 0 duplicate PNG sprite-sheet draws for COMBINED_WEAPON_CONVERGENCE ($comboEffectId)",
                0,
                HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame,
            )

            val distinctPrimaryColors = convergenceKeys.mapNotNull { key ->
                (HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(key) as? PixelEnergyBeamEffectInstance)?.primaryColor
            }.toSet()
            assertTrue(
                "Expected participating Ranger emitters to retain distinct beam colors (found ${distinctPrimaryColors.size})",
                distinctPrimaryColors.size >= 4,
            )

            val fgConvergence = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
            assertTrue("Expected top emitter beam pixels", countNonZeroInBox(fgConvergence, 140, 85, 25) > 20)
            assertTrue("Expected middle emitter beam pixels", countNonZeroInBox(fgConvergence, 140, 160, 25) > 20)
            assertTrue("Expected bottom emitter beam pixels", countNonZeroInBox(fgConvergence, 140, 235, 25) > 20)
            assertTrue("Expected converged impact burst at boss_goldar", countNonZeroInBox(fgConvergence, 380, 160, 35) > 40)
        }
    }

    @Test
    fun testDynamicMultiHitScalingAndSafeBoundsForBowBlasterAndDaggerFlurry() {
        assertEquals(1, PixelCombatLiveIntegration.normalizeRenderHitCount(0))
        assertEquals(1, PixelCombatLiveIntegration.normalizeRenderHitCount(-3))
        assertEquals(8, PixelCombatLiveIntegration.normalizeRenderHitCount(99))
        assertEquals(4, PixelCombatLiveIntegration.normalizeRenderHitCount(4))

        val c1 = PixelVfxBuffer.argb(255, 255, 105, 180)
        val c2 = PixelVfxBuffer.argb(255, 255, 255, 255)
        val origin = Offset(70f, 120f)
        val target = Offset(250f, 120f)

        // 1. BOW_ENERGY_VOLLEY scaling (1 vs 4 bolts)
        val bowBuf1 = PixelVfxBuffer(320, 240)
        val bow1 = PixelBowVolleyEffectInstance(
            id = "bow_1",
            origins = listOf(origin),
            targets = listOf(target),
            pattern = VfxRenderPattern.BOW_ENERGY_VOLLEY,
            primaryColor = c1,
            secondaryColor = c2,
            boltCount = 1,
        )
        bow1.setProgress(0.38f)
        bow1.render(bowBuf1)

        val bowBuf4 = PixelVfxBuffer(320, 240)
        val bow4 = PixelBowVolleyEffectInstance(
            id = "bow_4",
            origins = listOf(origin),
            targets = listOf(target),
            pattern = VfxRenderPattern.BOW_ENERGY_VOLLEY,
            primaryColor = c1,
            secondaryColor = c2,
            boltCount = 4,
        )
        bow4.setProgress(0.38f)
        bow4.render(bowBuf4)

        val bow1Pixels = bowBuf1.pixels.count { it != 0 }
        val bow4Pixels = bowBuf4.pixels.count { it != 0 }
        assertTrue(
            "Expected 4-bolt bow volley ($bow4Pixels px) to render significantly more arrows than 1-bolt ($bow1Pixels px)",
            bow4Pixels >= bow1Pixels * 2,
        )

        // Verify live renderer wires inst.hitCount into PixelBowVolleyEffectInstance
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        manager.triggerById(
            effectId = "vfx_weapon_bow_volley",
            attackerId = "mmpr_pink",
            targetIds = listOf("putty_1"),
            hitCount = 5,
        )
        manager.advanceTime(250L)
        val bitmap = Bitmap.createBitmap(320, 240, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(bitmap)
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(320f, 240f)) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { if (it == "mmpr_pink") Offset(70f, 120f) else Offset(250f, 120f) },
                stageCenter = Offset(160f, 120f),
            )
        }
        val bowKey = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().first { it.contains(":BOW_ENERGY_VOLLEY:") }
        val liveBowInst = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(bowKey) as PixelBowVolleyEffectInstance
        assertEquals("Expected live renderer to pass authoritative hitCount=5 to PixelBowVolleyEffectInstance", 5, liveBowInst.boltCount)

        // 2. BLASTER_BARRAGE scaling (1 vs 4 bolts)
        val blasterBuf1 = PixelVfxBuffer(320, 240)
        val blaster1 = PixelBlasterBarrageEffectInstance(
            id = "blaster_1",
            origin = origin,
            target = target,
            primaryColor = c1,
            secondaryColor = c2,
            hitCount = 1,
            weaponStyle = Hd2dWeaponStyle.DELTA_SCANNER_BLASTER,
        )
        blaster1.setProgress(0.36f)
        blaster1.render(blasterBuf1)

        val blasterBuf4 = PixelVfxBuffer(320, 240)
        val blaster4 = PixelBlasterBarrageEffectInstance(
            id = "blaster_4",
            origin = origin,
            target = target,
            primaryColor = c1,
            secondaryColor = c2,
            hitCount = 4,
            weaponStyle = Hd2dWeaponStyle.DELTA_SCANNER_BLASTER,
        )
        blaster4.setProgress(0.36f)
        blaster4.render(blasterBuf4)

        val blaster1Pixels = blasterBuf1.pixels.count { it != 0 }
        val blaster4Pixels = blasterBuf4.pixels.count { it != 0 }
        assertTrue(
            "Expected 4-hit blaster barrage ($blaster4Pixels px) to render more projectile bolts than 1-hit ($blaster1Pixels px)",
            blaster4Pixels >= blaster1Pixels * 2,
        )

        // 3. DAGGER_CROSS_FLURRY scaling (1 vs 4 strikes)
        val daggerBuf1 = PixelVfxBuffer(320, 240)
        val dagger1 = PixelWeaponSlashEffectInstance(
            id = "dagger_1",
            origin = origin,
            target = target,
            pattern = VfxRenderPattern.DAGGER_CROSS_FLURRY,
            primaryColor = c1,
            secondaryColor = c2,
            hitCount = 1,
        )
        dagger1.setProgress(0.65f)
        dagger1.render(daggerBuf1)

        val daggerBuf4 = PixelVfxBuffer(320, 240)
        val dagger4 = PixelWeaponSlashEffectInstance(
            id = "dagger_4",
            origin = origin,
            target = target,
            pattern = VfxRenderPattern.DAGGER_CROSS_FLURRY,
            primaryColor = c1,
            secondaryColor = c2,
            hitCount = 4,
        )
        dagger4.setProgress(0.65f)
        dagger4.render(daggerBuf4)

        val dagger1Pixels = daggerBuf1.pixels.count { it != 0 }
        val dagger4Pixels = daggerBuf4.pixels.count { it != 0 }
        assertTrue(
            "Expected 4-hit dagger flurry ($dagger4Pixels px) to render more crossing slash strokes than 1-hit ($dagger1Pixels px)",
            dagger4Pixels >= dagger1Pixels * 2,
        )

        // 4. Extreme/invalid hitCount values (0, -3, 99) execute safely without crash
        for (extremeCount in listOf(0, -3, 99)) {
            val safeBuf = PixelVfxBuffer(320, 240)
            PixelCombatLiveIntegration.renderBowVolleyToBuffer(
                buffer = safeBuf,
                origins = listOf(origin),
                targets = listOf(target),
                pattern = VfxRenderPattern.BOW_ENERGY_VOLLEY,
                primaryColor = c1,
                secondaryColor = c2,
                progress = 0.4f,
                boltCount = extremeCount,
            )
            PixelCombatLiveIntegration.renderBlasterBarrageToBuffer(
                buffer = safeBuf,
                origins = listOf(origin),
                targets = listOf(target),
                pattern = VfxRenderPattern.BLASTER_BARRAGE,
                primaryColor = c1,
                secondaryColor = c2,
                progress = 0.4f,
                hitCount = extremeCount,
            )
            PixelCombatLiveIntegration.renderSlashToBuffer(
                buffer = safeBuf,
                origin = origin,
                target = target,
                pattern = VfxRenderPattern.DAGGER_CROSS_FLURRY,
                primaryColor = c1,
                secondaryColor = c2,
                progress = 0.5f,
                hitCount = extremeCount,
            )
            assertTrue("Expected non-zero safe rendering for extreme hitCount=$extremeCount", safeBuf.pixels.any { it != 0 })
        }
    }

    @Test
    fun testBowBlasterBeamAnchorLatchingSingleFrameAdvanceResizeAndCleanupLifecycle() {
        val c1 = PixelVfxBuffer.argb(255, 56, 246, 255)
        val c2 = PixelVfxBuffer.argb(255, 255, 215, 0)

        val initialOrigin = Offset(80f, 140f)
        val movedOrigin = Offset(135f, 95f)
        val initialTarget = Offset(300f, 140f)
        val movedTarget = Offset(340f, 165f)

        val barrage = PixelBlasterBarrageEffectInstance(
            id = "latch_blaster",
            origin = initialOrigin,
            target = initialTarget,
            primaryColor = c1,
            secondaryColor = c2,
            hitCount = 3,
        )
        barrage.setProgress(0.05f)
        assertEquals("Bolt 0 should latch initialOrigin at launch", initialOrigin, barrage.latchedOriginForBolt(0))

        barrage.updateAnchors(movedOrigin, movedTarget, 1.15f)
        barrage.setProgress(0.25f)
        assertEquals(
            "Already-launched bolt 0 must retain its latched initialOrigin without jumping when caster moves",
            initialOrigin,
            barrage.latchedOriginForBolt(0),
        )
        assertEquals(
            "Subsequently launched bolt 2 must latch the updated caster weapon anchor (movedOrigin)",
            movedOrigin,
            barrage.latchedOriginForBolt(2),
        )
        assertEquals("Target anchor should track moving target", movedTarget, barrage.target)

        val bow = PixelBowVolleyEffectInstance(
            id = "latch_bow",
            origins = listOf(initialOrigin),
            targets = listOf(initialTarget),
            pattern = VfxRenderPattern.BOW_ENERGY_VOLLEY,
            primaryColor = c1,
            secondaryColor = c2,
            boltCount = 3,
        )
        bow.setProgress(0.04f)
        assertEquals(initialOrigin, bow.latchedOriginForBolt(0))
        bow.updateAnchors(movedOrigin, movedTarget, 1.1f)
        bow.setProgress(0.22f)
        assertEquals(
            "Already-launched bow arrow 0 must retain its latched initialOrigin",
            initialOrigin,
            bow.latchedOriginForBolt(0),
        )
        assertEquals(
            "Subsequently launched bow arrow 2 must latch movedOrigin",
            movedOrigin,
            bow.latchedOriginForBolt(2),
        )

        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        manager.triggerById(
            effectId = "vfx_energy_beam_laser",
            attackerId = "spd_red",
            targetIds = listOf("krybot_1"),
        )
        manager.triggerById(
            effectId = "vfx_weapon_blaster",
            attackerId = "spd_red",
            targetIds = listOf("krybot_1"),
            hitCount = 2,
        )
        manager.advanceTime(240L)

        var casterAnchor = Offset(90f, 150f)
        var targetAnchor = Offset(340f, 150f)

        val bitmap1 = Bitmap.createBitmap(440, 300, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas1 = Canvas(bitmap1)
        val drawScope = CanvasDrawScope()

        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas1, Size(440f, 300f)) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { if (it == "spd_red") casterAnchor else targetAnchor },
                stageCenter = Offset(220f, 150f),
            )
        }

        val keysBeforeResize = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
        assertEquals("Expected 3 active keys (1 beam, 1 blaster muzzle, 1 blaster barrage)", 3, keysBeforeResize.size)

        val sampleKey = keysBeforeResize.first()
        assertFalse(
            "Expected advancePersistentPilotKeyOnceForFrame to return false on duplicate same-frame call",
            HdPixelVfxCanvasRenderer.advancePersistentPilotKeyOnceForFrame(
                compositeKey = sampleKey,
                progress = 0.5f,
                origin = casterAnchor,
                target = targetAnchor,
                scale = 1.0f,
            ),
        )

        casterAnchor = Offset(115f, 142f)
        targetAnchor = Offset(390f, 175f)
        manager.advanceTime(80L)

        val bitmap2 = Bitmap.createBitmap(520, 360, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas2 = Canvas(bitmap2)
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas2, Size(520f, 360f)) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { if (it == "spd_red") casterAnchor else targetAnchor },
                stageCenter = Offset(260f, 180f),
            )
        }

        val keysAfterResize = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
        assertEquals("Stage resize must preserve active beam and blaster instances", keysBeforeResize, keysAfterResize)
        val beamKey = keysAfterResize.first { it.contains(":ENERGY_BEAM_CANNON:") }
        val beamInst = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(beamKey) as PixelEnergyBeamEffectInstance
        assertEquals("Beam target anchor must update to moved target", targetAnchor, beamInst.target)

        manager.advanceTime(2000L)
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas2, Size(520f, 360f)) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { if (it == "spd_red") casterAnchor else targetAnchor },
                stageCenter = Offset(260f, 180f),
            )
        }
        assertTrue(
            "Expected all completed effects to be cleaned up from persistentPilotInstances",
            HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().isEmpty(),
        )
    }

    private fun testRangerUnit(
        id: String,
        hp: Int = 1000,
        season: RangerSeason? = GameCatalog.getRanger(id)?.season,
    ): com.example.combat.CombatUnit = com.example.combat.CombatUnit(
        id = id,
        name = id,
        isAlly = true,
        isZord = false,
        isGiant = false,
        hp = hp,
        maxHp = 1000,
        ep = 100,
        maxEp = 100,
        atk = 150,
        def = 100,
        spd = 100,
        primaryColor = androidx.compose.ui.graphics.Color.Red,
        accentColor = androidx.compose.ui.graphics.Color.Yellow,
        season = season,
    )

    @Test
    fun testComboParticipantSelectionDuoNamedPairAndSeasonTiers() {
        val squad5 = listOf(
            testRangerUnit("mmpr_red"),
            testRangerUnit("mmpr_blue"),
            testRangerUnit("mmpr_pink"),
            testRangerUnit("mmpr_white"),
            testRangerUnit("mmpr_green"),
        )
        val mmprDragonCombo = GameCatalog.comboAttacks.first { it.id == "combo_mmpr_dragon" }
        val duoState = com.example.combat.BattleState(
            mode = com.example.combat.BattleMode.MISSION,
            title = "Duo Test",
            inZordPhase = false,
            allies = squad5,
            enemies = emptyList(),
            activeCombo = mmprDragonCombo,
        )
        // Non-participating active Ranger triggers the duo combo -> must NOT be prepended
        val duoEvent = com.example.combat.vfx.CombatVfxEventBridge.toPrimaryCombatEvent(
            vfx = com.example.combat.CombatVfxState(
                id = 101L,
                kind = com.example.combat.VfxKind.COMBO,
                attackerId = "mmpr_white",
                targetIds = listOf("putty_1"),
                primaryColor = mmprDragonCombo.primaryColor,
                secondaryColor = mmprDragonCombo.secondaryColor,
            ),
            state = duoState,
        )
        assertEquals(listOf("mmpr_red", "mmpr_green"), duoEvent.participatingUnitIds)

        // Named-pair combos with season field (combo_turbo_ram) resolve named pair before season discovery
        val turboRam = GameCatalog.comboAttacks.first { it.id == "combo_turbo_ram" }
        val turboMixedSquad = listOf(
            testRangerUnit("turbo_red"),
            testRangerUnit("turbo_green"),
            testRangerUnit("turbo_blue"),
            testRangerUnit("turbo_yellow"),
            testRangerUnit("spd_red"),
        )
        val turboNamedEvent = com.example.combat.vfx.CombatVfxEventBridge.toPrimaryCombatEvent(
            vfx = com.example.combat.CombatVfxState(
                id = 102L,
                kind = com.example.combat.VfxKind.COMBO,
                attackerId = "spd_red",
                targetIds = listOf("piranatrons"),
                primaryColor = turboRam.primaryColor,
                secondaryColor = turboRam.secondaryColor,
            ),
            state = duoState.copy(allies = turboMixedSquad, activeCombo = turboRam),
        )
        assertEquals(listOf("turbo_red", "turbo_blue"), turboNamedEvent.participatingUnitIds)

        // When named pair members are KO/absent on a non-season-tier combo, do NOT pull unrelated same-season allies
        val turboMissingPairSquad = listOf(
            testRangerUnit("turbo_red", hp = 0),
            testRangerUnit("turbo_green"),
            testRangerUnit("turbo_yellow"),
            testRangerUnit("spd_red"),
        )
        val turboMissingEvent = com.example.combat.vfx.CombatVfxEventBridge.toPrimaryCombatEvent(
            vfx = com.example.combat.CombatVfxState(
                id = 103L,
                kind = com.example.combat.VfxKind.COMBO,
                attackerId = "spd_red",
                targetIds = listOf("piranatrons"),
                primaryColor = turboRam.primaryColor,
                secondaryColor = turboRam.secondaryColor,
            ),
            state = duoState.copy(allies = turboMissingPairSquad, activeCombo = turboRam),
        )
        assertEquals(listOf("spd_red"), turboMissingEvent.participatingUnitIds)

        // combo_zeo_sovereign_conqueror named pair before Zeo season allies
        val zeoSovereign = GameCatalog.comboAttacks.first { it.id == "combo_zeo_sovereign_conqueror" }
        val zeoSquad = listOf(
            testRangerUnit("zeo_gold"),
            testRangerUnit(com.example.model.AuricConquerorRules.RANGER_ID),
            testRangerUnit("mmpr_red"),
        )
        val zeoEvent = com.example.combat.vfx.CombatVfxEventBridge.toPrimaryCombatEvent(
            vfx = com.example.combat.CombatVfxState(
                id = 104L,
                kind = com.example.combat.VfxKind.COMBO,
                attackerId = "mmpr_red",
                targetIds = listOf("cog_1"),
                primaryColor = zeoSovereign.primaryColor,
                secondaryColor = zeoSovereign.secondaryColor,
            ),
            state = duoState.copy(allies = zeoSquad, activeCombo = zeoSovereign),
        )
        assertEquals(
            listOf("zeo_gold", com.example.model.AuricConquerorRules.RANGER_ID),
            zeoEvent.participatingUnitIds,
        )

        // Season-tier TRIO combo respects requiredCount = 3 and handles dead/cross-season allies cleanly
        val mmprTrio = com.example.model.TeamSynergyEngine.seasonComboFor(
            RangerSeason.MMPR,
            com.example.model.ComboTier.TRIO,
        )
        val mixedMmprSquad = listOf(
            testRangerUnit("mmpr_red", hp = 0),
            testRangerUnit("mmpr_white"),
            testRangerUnit("mmpr_pink"),
            testRangerUnit("mmpr_ninjor"),
            testRangerUnit("spd_red"),
        )
        val trioEvent = com.example.combat.vfx.CombatVfxEventBridge.toPrimaryCombatEvent(
            vfx = com.example.combat.CombatVfxState(
                id = 105L,
                kind = com.example.combat.VfxKind.COMBO,
                attackerId = "spd_red",
                targetIds = listOf("putty_1"),
                primaryColor = mmprTrio.primaryColor,
                secondaryColor = mmprTrio.secondaryColor,
            ),
            state = duoState.copy(allies = mixedMmprSquad, activeCombo = mmprTrio),
        )
        assertEquals(listOf("mmpr_white", "mmpr_pink", "mmpr_ninjor"), trioEvent.participatingUnitIds)

        // Season-tier FULL_TEAM selects all 5 matching living Rangers without non-season filler
        val mmprFull = com.example.model.TeamSynergyEngine.seasonComboFor(
            RangerSeason.MMPR,
            com.example.model.ComboTier.FULL_TEAM,
        )
        val fullEvent = com.example.combat.vfx.CombatVfxEventBridge.toPrimaryCombatEvent(
            vfx = com.example.combat.CombatVfxState(
                id = 106L,
                kind = com.example.combat.VfxKind.COMBO,
                attackerId = "mmpr_white",
                targetIds = listOf("goldar"),
                primaryColor = mmprFull.primaryColor,
                secondaryColor = mmprFull.secondaryColor,
            ),
            state = duoState.copy(allies = squad5, activeCombo = mmprFull),
        )
        assertEquals(5, fullEvent.participatingUnitIds.size)
        assertEquals(
            setOf("mmpr_red", "mmpr_blue", "mmpr_pink", "mmpr_white", "mmpr_green"),
            fullEvent.participatingUnitIds.toSet(),
        )
    }

    @Test
    fun testConvergenceColorOverridesSafeClampingAndSingleOriginFallback() {
        val drawScope = CanvasDrawScope()
        val stageSize = Size(480f, 320f)
        val metrics = com.example.combat.vfx.VfxStageMetrics(
            baseUnitSpanPx = 120f,
            safeTopPx = 40f,
            safeBottomPx = 30f,
            safeHorizontalPx = 20f,
        )
        val overridePrimary = androidx.compose.ui.graphics.Color(0xFF10B981)
        val overrideSecondary = androidx.compose.ui.graphics.Color(0xFFF43F5E)
        val overridePrimArgb = PixelVfxBuffer.argb(255, 16, 185, 129)
        val overrideSecArgb = PixelVfxBuffer.argb(255, 244, 63, 94)

        // 1. Explicit primary/secondary overrides MUST hold even with multiple participatingUnitIds
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        val mgr1 = CombatVfxManager(VfxQualityPreset.HIGH)
        mgr1.triggerById(
            effectId = "vfx_weapon_combined_weapon",
            attackerId = "mmpr_red",
            targetIds = listOf("boss"),
            primaryColor = overridePrimary,
            secondaryColor = overrideSecondary,
            participatingUnitIds = listOf("mmpr_red", "mmpr_blue"),
        )
        mgr1.advanceTime(450L)
        val bitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(bitmap)
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, stageSize) {
            drawForegroundVfxPass(
                instances = mgr1.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { id ->
                    when (id) {
                        // Intentionally outside stage safe margins to verify Branch 2 safe-margin clamping
                        "mmpr_red" -> Offset(-40f, -15f)
                        "mmpr_blue" -> Offset(90f, 400f)
                        else -> Offset(380f, 160f)
                    }
                },
                stageCenter = Offset(240f, 160f),
                metrics = metrics,
            )
        }
        val participantBeams = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
            .filter { it.contains(":COMBINED_WEAPON_CONVERGENCE:") }
            .mapNotNull { HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(it) as? PixelEnergyBeamEffectInstance }
        assertEquals(2, participantBeams.size)
        for (beam in participantBeams) {
            assertEquals(overridePrimArgb, beam.primaryColor)
            assertEquals(overrideSecArgb, beam.secondaryColor)
            assertTrue("Clamped X out of safe bounds: ${beam.origin.x}", beam.origin.x in 20f..460f)
            assertTrue("Clamped Y out of safe bounds: ${beam.origin.y}", beam.origin.y in 40f..290f)
        }

        // 2. Explicit overrides MUST also hold with multiple originAnchors
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        val mgr2 = CombatVfxManager(VfxQualityPreset.HIGH)
        mgr2.triggerById(
            effectId = "vfx_weapon_combined_weapon",
            attackerId = "mmpr_red",
            targetIds = listOf("boss"),
            primaryColor = overridePrimary,
            secondaryColor = overrideSecondary,
            participatingUnitIds = listOf("mmpr_red", "mmpr_blue"),
            originAnchors = listOf(Offset(5f, 10f), Offset(500f, 350f)),
        )
        mgr2.advanceTime(450L)
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, stageSize) {
            drawForegroundVfxPass(
                instances = mgr2.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { Offset(380f, 160f) },
                stageCenter = Offset(240f, 160f),
                metrics = metrics,
            )
        }
        val anchorBeams = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
            .filter { it.contains(":COMBINED_WEAPON_CONVERGENCE:") }
            .mapNotNull { HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(it) as? PixelEnergyBeamEffectInstance }
        assertEquals(2, anchorBeams.size)
        for (beam in anchorBeams) {
            assertEquals(overridePrimArgb, beam.primaryColor)
            assertEquals(overrideSecArgb, beam.secondaryColor)
            assertTrue(beam.origin.x in 20f..460f)
            assertTrue(beam.origin.y in 40f..290f)
        }

        // 3. Ordinary single-origin triggerById with COMBINED_WEAPON_CONVERGENCE pattern (no combo/COMBINED_WEAPON definition)
        // must NOT synthesize 3 emitters
        val singleConvId = "vfx_test_single_origin_convergence"
        val customSpec = com.example.combat.vfx.VfxEffectSpec(
            id = singleConvId,
            displayName = "Single Origin Convergence Test",
            category = com.example.combat.vfx.VfxCategory.VFX_02_ENERGY_COMBAT,
            associatedEventOrAbility = "single_convergence_test",
            pattern = VfxRenderPattern.COMBINED_WEAPON_CONVERGENCE,
            weaponFamily = VfxWeaponFamily.STAFF,
        )
        assertTrue(com.example.combat.vfx.CombatVfxRegistry.register(customSpec))
        try {
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val mgr3 = CombatVfxManager(VfxQualityPreset.HIGH)
            mgr3.triggerById(
                effectId = singleConvId,
                attackerId = "zeo_gold",
                targetIds = listOf("boss"),
            )
            mgr3.advanceTime(450L)
            drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, stageSize) {
                drawForegroundVfxPass(
                    instances = mgr3.activeInstances(),
                    quality = VfxQualityPreset.HIGH,
                    resolveAnchor = { if (it == "zeo_gold") Offset(90f, 160f) else Offset(380f, 160f) },
                    stageCenter = Offset(240f, 160f),
                    metrics = metrics,
                )
            }
            val singleKeys = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
                .filter { it.contains(":COMBINED_WEAPON_CONVERGENCE:") }
            assertEquals("Ordinary single-origin triggerById must emit 1 beam, not synthesize 3", 1, singleKeys.size)

            // 4. Genuine combo/combined-weapon definition with no anchors/participants safely synthesizes 3 clamped emitters
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val mgr4 = CombatVfxManager(VfxQualityPreset.HIGH)
            mgr4.triggerById(
                effectId = "vfx_weapon_combined_weapon",
                attackerId = "mmpr_red",
                targetIds = listOf("boss"),
                comboStyle = com.example.model.ComboVfxStyle.DRAGON_CANNON,
            )
            mgr4.advanceTime(450L)
            drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, stageSize) {
                drawForegroundVfxPass(
                    instances = mgr4.activeInstances(),
                    quality = VfxQualityPreset.HIGH,
                    resolveAnchor = { if (it == "mmpr_red") Offset(90f, 160f) else Offset(380f, 160f) },
                    stageCenter = Offset(240f, 160f),
                    metrics = metrics,
                )
            }
            val triadBeams = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
                .filter { it.contains(":COMBINED_WEAPON_CONVERGENCE:") }
                .mapNotNull { HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(it) as? PixelEnergyBeamEffectInstance }
            assertEquals(3, triadBeams.size)
            for (beam in triadBeams) {
                assertTrue(beam.origin.x in 20f..460f)
                assertTrue(beam.origin.y in 40f..290f)
            }
        } finally {
            com.example.combat.vfx.CombatVfxRegistry.unregisterCustom(singleConvId)
        }
    }

    @Test
    fun testLiveRendererUpdateCountAdvanceOncePerFrameAcrossB2Effects() {
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        manager.triggerById("vfx_weapon_blaster", "spd_red", listOf("krybot_1"), hitCount = 2)
        manager.triggerById("vfx_weapon_bow", "mmpr_pink", listOf("putty_1"), hitCount = 2)
        manager.triggerById("vfx_energy_beam_laser", "spd_shadow", listOf("krybot_1"))
        manager.advanceTime(250L)

        val drawScope = CanvasDrawScope()
        val bitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(bitmap)
        val anchorResolver: (String) -> Offset = { id ->
            when (id) {
                "spd_red" -> Offset(80f, 90f)
                "mmpr_pink" -> Offset(80f, 160f)
                "spd_shadow" -> Offset(80f, 230f)
                else -> Offset(360f, 160f)
            }
        }

        // Frame 1
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = anchorResolver,
                stageCenter = Offset(240f, 160f),
            )
        }

        val activeKeys = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
        val muzzleKey = activeKeys.first { it.contains(":BLASTER_MUZZLE:") }
        val barrageKey = activeKeys.first { it.contains(":BLASTER_BARRAGE:") }
        val bowKey = activeKeys.first { it.contains(":BOW_ENERGY_VOLLEY:") }
        val beamKey = activeKeys.first { it.contains(":ENERGY_BEAM_CANNON:") }

        val muzzleInst = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(muzzleKey) as PixelBlasterMuzzleFlashEffectInstance
        val barrageInst = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(barrageKey) as PixelBlasterBarrageEffectInstance
        val bowInst = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(bowKey) as PixelBowVolleyEffectInstance
        val beamInst = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(beamKey) as PixelEnergyBeamEffectInstance

        assertEquals(1, muzzleInst.updateCount)
        assertEquals(1, barrageInst.updateCount)
        assertEquals(1, bowInst.updateCount)
        assertEquals(1, beamInst.updateCount)

        // Same-frame duplicate guard must not advance updateCount again
        assertFalse(
            HdPixelVfxCanvasRenderer.advancePersistentPilotKeyOnceForFrame(
                compositeKey = muzzleKey,
                progress = 0.5f,
                origin = Offset(80f, 90f),
                target = Offset(360f, 160f),
                scale = 1f,
            ),
        )
        assertEquals(1, muzzleInst.updateCount)

        // Frame 2
        manager.advanceTime(60L)
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = anchorResolver,
                stageCenter = Offset(240f, 160f),
            )
        }

        assertEquals(2, muzzleInst.updateCount)
        assertEquals(2, barrageInst.updateCount)
        assertEquals(2, bowInst.updateCount)
        assertEquals(2, beamInst.updateCount)
    }

    @Test
    fun testBlasterMuzzleMotifPropagationMultiTargetCentroidFallbackAndStarSlinger() {
        // 1. STAR_SLINGER classified as DUAL_EMITTER while DELTA_SCANNER_BLASTER & AQUITIAN_LASER remain STANDARD_LASER
        assertEquals(
            BlasterPresentationArchetype.DUAL_EMITTER,
            PixelCombatLiveIntegration.resolveBlasterArchetype(Hd2dWeaponStyle.STAR_SLINGER),
        )
        assertEquals(
            BlasterPresentationArchetype.STANDARD_LASER,
            PixelCombatLiveIntegration.resolveBlasterArchetype(Hd2dWeaponStyle.DELTA_SCANNER_BLASTER),
        )
        assertEquals(
            BlasterPresentationArchetype.STANDARD_LASER,
            PixelCombatLiveIntegration.resolveBlasterArchetype(Hd2dWeaponStyle.AQUITIAN_LASER),
        )

        val primary = PixelVfxBuffer.argb(255, 255, 220, 40)
        val secondary = PixelVfxBuffer.argb(255, 0, 240, 255)
        val starSlingerBuf = PixelVfxBuffer(160, 160)
        val standardBuf = PixelVfxBuffer(160, 160)
        PixelCombatLiveIntegration.renderBlasterMuzzleFlashToBuffer(
            buffer = starSlingerBuf,
            origin = Offset(60f, 80f),
            pattern = VfxRenderPattern.BLASTER_BARRAGE,
            primaryColor = primary,
            secondaryColor = secondary,
            progress = 0.16f,
            weaponStyle = Hd2dWeaponStyle.STAR_SLINGER,
            target = Offset(130f, 80f),
        )
        PixelCombatLiveIntegration.renderBlasterMuzzleFlashToBuffer(
            buffer = standardBuf,
            origin = Offset(60f, 80f),
            pattern = VfxRenderPattern.BLASTER_BARRAGE,
            primaryColor = primary,
            secondaryColor = secondary,
            progress = 0.16f,
            weaponStyle = Hd2dWeaponStyle.DELTA_SCANNER_BLASTER,
            target = Offset(130f, 80f),
        )
        assertTrue(starSlingerBuf.pixels.any { it != 0 })
        assertFalse(
            "STAR_SLINGER dual-fork muzzle flash must differ from single-optic STANDARD_LASER",
            starSlingerBuf.pixels.contentEquals(standardBuf.pixels),
        )

        // 2. Motif propagation to PixelBlasterMuzzleFlashEffectInstance (SONIC_WAVE) and multi-target balanced aim centroid
        val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
        mgr.triggerById(
            effectId = "vfx_weapon_blaster",
            attackerId = "ninja_yellow",
            targetIds = listOf("enemy_top", "enemy_bottom"),
            energyMotif = com.example.ui.hd2d.RangerEnergyMotif.SONIC_PULSE,
            hitCount = 2,
        )
        mgr.advanceTime(120L)
        val drawScope = CanvasDrawScope()
        val bitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(bitmap)
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
            drawForegroundVfxPass(
                instances = mgr.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { id ->
                    when (id) {
                        "ninja_yellow" -> Offset(90f, 160f)
                        "enemy_top" -> Offset(360f, 80f)
                        else -> Offset(360f, 240f)
                    }
                },
                stageCenter = Offset(240f, 160f),
            )
        }
        val muzzleKey = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
            .first { it.contains(":BLASTER_MUZZLE:") }
        val muzzleInst = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(muzzleKey) as PixelBlasterMuzzleFlashEffectInstance
        assertEquals(Offset(360f, 160f), muzzleInst.target)
        assertEquals(
            BlasterPresentationArchetype.SONIC_WAVE,
            PixelCombatLiveIntegration.resolveBlasterArchetype(
                weaponStyle = muzzleInst.weaponStyle,
                energyMotif = muzzleInst.energyMotif,
                gridPowerStyle = muzzleInst.gridPowerStyle,
                motifStyle = muzzleInst.motifStyle,
            ),
        )

        // 3. Error fallback path executes cleanly instead of silent swallowing
        var fallbackInvoked = false
        val activeInst = mgr.activeInstances().first()
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
            with(HdPixelVfxCanvasRenderer) {
                renderPersistentBlasterMuzzlePass(
                    inst = activeInst,
                    origin = Offset(90f, 160f),
                    target = Offset(360f, 160f),
                    primary = androidx.compose.ui.graphics.Color.Yellow,
                    secondary = androidx.compose.ui.graphics.Color.Cyan,
                    progress = 0.2f,
                    scale = Float.NaN,
                    motifStyle = "global_default",
                    fallback = { fallbackInvoked = true },
                )
            }
        }
        assertTrue("Expected fallback callback to execute on invalid muzzle render parameters", fallbackInvoked)
    }

    @Test
    fun testWeaponSummonFlashMigrationLifecycleAndNoDuplicateSpriteSheet() {
        assertTrue(HdPixelVfxCanvasRenderer.isMigratedPixelVfxPattern(VfxRenderPattern.WEAPON_SUMMON_FLASH))
        assertTrue(HdPixelVfxCanvasRenderer.isFullyMigratedPixelVfxPattern(VfxRenderPattern.WEAPON_SUMMON_FLASH))

        val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
        val triggered = mgr.triggerById(
            effectId = "vfx_summon_weapon_flash",
            attackerId = "mmpr_red",
            targetIds = listOf("putty_1"),
            eventType = com.example.combat.vfx.CombatVfxEventType.WEAPON_ABILITY_ACTIVATED,
        )
        assertNotNull(triggered)
        assertEquals(VfxRenderPattern.WEAPON_SUMMON_FLASH, triggered!!.spec.pattern)

        val dummySheet = Bitmap.createBitmap(128, 64, Bitmap.Config.ARGB_8888).asImageBitmap()
        val drawScope = CanvasDrawScope()
        val bitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(bitmap)
        val casterAnchor = Offset(96f, 160f)
        val enemyAnchor = Offset(380f, 160f)

        // Frame 1 with PNG spriteSheetLookup active -> must NOT duplicate PNG draw and MUST run PixelVfxEngine
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
            drawForegroundVfxPass(
                instances = mgr.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { id -> if (id == "mmpr_red") casterAnchor else enemyAnchor },
                stageCenter = Offset(240f, 160f),
                spriteSheetLookup = { dummySheet },
            )
        }
        assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
        assertTrue(HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame > 0)

        val flashKeys = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
            .filter { it.contains(":WEAPON_SUMMON_FLASH:") }
        assertEquals(1, flashKeys.size)
        val flashInst = HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(flashKeys.first())
            as PixelWeaponSummonFlashEffectInstance
        assertEquals(1, flashInst.updateCount)

        // Anchor must be at caster weapon tip, not at far enemy target
        val fgBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
        val pixelsNearTip = countNonZeroInBox(fgBuf, (casterAnchor.x + 18f).toInt(), casterAnchor.y.toInt(), 36)
        val pixelsAtEnemy = countNonZeroInBox(fgBuf, enemyAnchor.x.toInt(), enemyAnchor.y.toInt(), 24)
        assertTrue("Expected summon flash pixels near caster weaponTip ($pixelsNearTip)", pixelsNearTip > 0)
        assertEquals("Expected summon flash NOT to draw falsely at enemy center", 0, pixelsAtEnemy)

        // Frame 2 advances persistently without recreating key
        mgr.advanceTime(120L)
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
            drawForegroundVfxPass(
                instances = mgr.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { id -> if (id == "mmpr_red") casterAnchor else enemyAnchor },
                stageCenter = Offset(240f, 160f),
                spriteSheetLookup = { dummySheet },
            )
        }
        assertEquals(2, flashInst.updateCount)

        // Completion prunes persistent instance cleanly
        mgr.advanceTime(600L)
        assertTrue(mgr.activeInstances().isEmpty())
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
            drawForegroundVfxPass(
                instances = mgr.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { id -> if (id == "mmpr_red") casterAnchor else enemyAnchor },
                stageCenter = Offset(240f, 160f),
            )
        }
        assertTrue(HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().isEmpty())
    }

    @Test
    fun testWeaponSummonFlashPreservesWeaponSpecificVisualIdentity() {
        val primary = PixelVfxBuffer.argb(255, 255, 210, 40)
        val secondary = PixelVfxBuffer.argb(255, 40, 230, 255)
        val weaponStyles = listOf(
            VfxWeaponFamily.SWORD to Hd2dWeaponStyle.POWER_SWORD,
            VfxWeaponFamily.DAGGER to Hd2dWeaponStyle.DRAGON_DAGGER,
            VfxWeaponFamily.BOW to Hd2dWeaponStyle.POWER_BOW,
            VfxWeaponFamily.BLASTER to Hd2dWeaponStyle.DELTA_BLASTER,
            VfxWeaponFamily.STAFF to Hd2dWeaponStyle.GOLDEN_POWER_STAFF,
            VfxWeaponFamily.AXE to Hd2dWeaponStyle.ASTRO_AXE,
            VfxWeaponFamily.SPEAR to Hd2dWeaponStyle.POWER_LANCE,
        )
        val renderedBuffers = weaponStyles.map { (family, style) ->
            val buf = PixelVfxBuffer(140, 140)
            PixelCombatLiveIntegration.renderWeaponSummonFlashToBuffer(
                buffer = buf,
                weaponTip = Offset(60f, 70f),
                facingTarget = Offset(120f, 70f),
                primaryColor = primary,
                secondaryColor = secondary,
                progress = 0.28f,
                scale = 1.0f,
                weaponStyle = style,
                weaponFamily = family,
            )
            assertTrue("Expected non-zero pixels for $family", buf.pixels.any { it != 0 })
            family to buf
        }
        for (i in renderedBuffers.indices) {
            for (j in i + 1 until renderedBuffers.size) {
                assertFalse(
                    "Weapon summon flash for ${renderedBuffers[i].first} must differ visually from ${renderedBuffers[j].first}",
                    renderedBuffers[i].second.pixels.contentEquals(renderedBuffers[j].second.pixels),
                )
            }
        }
    }

    @Test
    fun testLiveWeaponAbilityDispatchSpawnsCompanionSummonFlashWithoutCollisions() {
        val mmprRed = com.example.combat.CombatUnit(
            id = "mmpr_red",
            name = "Mighty Morphin Red",
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = 1000,
            maxHp = 1000,
            ep = 80,
            maxEp = 100,
            atk = 120,
            def = 90,
            spd = 110,
            primaryColor = com.example.ui.theme.DangerRed,
            accentColor = androidx.compose.ui.graphics.Color.White,
            season = RangerSeason.MMPR,
        )
        val putty = com.example.combat.CombatUnit(
            id = "putty_1",
            name = "Putty Patroller",
            isAlly = false,
            isZord = false,
            isGiant = false,
            hp = 800,
            maxHp = 800,
            ep = 0,
            maxEp = 0,
            atk = 60,
            def = 60,
            spd = 70,
            primaryColor = androidx.compose.ui.graphics.Color.Gray,
            accentColor = androidx.compose.ui.graphics.Color.White,
        )
        val vfxState = com.example.combat.CombatVfxState(
            id = 42L,
            kind = com.example.combat.VfxKind.WEAPON_ABILITY,
            attackerId = "mmpr_red",
            targetIds = listOf("putty_1"),
            primaryColor = com.example.ui.theme.MorphinGold,
            secondaryColor = mmprRed.primaryColor,
            abilityName = "Power Sword Strike",
        )
        val battleState = com.example.combat.BattleState(
            mode = com.example.combat.BattleMode.GRID_DUNGEON,
            title = "Test",
            inZordPhase = false,
            allies = listOf(mmprRed),
            enemies = listOf(putty),
            activeCombo = GameCatalog.fallbackCombo,
            activeVfx = vfxState,
        )

        val event = com.example.combat.vfx.CombatVfxEventBridge.toPrimaryCombatEvent(vfxState, battleState)
        val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
        val spawned = mgr.dispatch(event)

        assertEquals(2, spawned.size)
        assertTrue(spawned.any { it.spec.id == "vfx_weapon_sword" })
        assertTrue(spawned.any { it.spec.id == "vfx_summon_weapon_flash" })

        // Render across Stage 2 (EXECUTION) and verify both instances coexist with distinct persistent keys
        mgr.advanceTime(220L)
        val drawScope = CanvasDrawScope()
        val bitmap = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        drawScope.draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), Size(480f, 320f)) {
            drawForegroundVfxPass(
                instances = mgr.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { id -> if (id == "mmpr_red") Offset(96f, 160f) else Offset(360f, 160f) },
                stageCenter = Offset(240f, 160f),
            )
        }
        val activeKeys = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
        assertTrue(activeKeys.any { it.contains(":SWORD_ARC_SLASH:") })
        assertTrue(activeKeys.any { it.contains(":WEAPON_SUMMON_FLASH:") })

        // Explicit vfx_summon_weapon_flash trigger does not double-spawn
        val explicitMgr = CombatVfxManager(VfxQualityPreset.HIGH)
        val explicitSpawned = explicitMgr.dispatch(event.copy(eventId = 99L, explicitEffectId = "vfx_summon_weapon_flash"))
        assertEquals(1, explicitSpawned.size)
        assertEquals(VfxRenderPattern.WEAPON_SUMMON_FLASH, explicitSpawned.first().spec.pattern)

        // Normal melee does not spawn summon flash
        val meleeState = vfxState.copy(id = 43L, kind = com.example.combat.VfxKind.MELEE, primaryColor = mmprRed.primaryColor, secondaryColor = mmprRed.accentColor)
        val meleeSpawned = explicitMgr.dispatch(com.example.combat.vfx.CombatVfxEventBridge.toPrimaryCombatEvent(meleeState, battleState))
        assertTrue(meleeSpawned.none { it.spec.pattern == VfxRenderPattern.WEAPON_SUMMON_FLASH })
    }

    @Test
    fun testEquippedAlternateWeaponIdentityPropagationAndLayerEResolution() {
        val baseRanger = com.example.combat.CombatUnit(
            id = "mmpr_red",
            name = "Mighty Morphin Red",
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = 1000,
            maxHp = 1000,
            ep = 80,
            maxEp = 100,
            atk = 120,
            def = 90,
            spd = 110,
            primaryColor = com.example.ui.theme.DangerRed,
            accentColor = androidx.compose.ui.graphics.Color.White,
            season = RangerSeason.MMPR,
            equippedAlternateWeaponId = "",
        )
        val specOpsRanger = baseRanger.copy(equippedAlternateWeaponId = "weapon_specops_mmpr_red")
        val machineRanger = baseRanger.copy(equippedAlternateWeaponId = "weapon_machine_mmpr_red")
        val challengeDef = com.example.model.GridDungeonChallengeCatalog.allChallengeWeapons.first()
        val masteredDef = com.example.model.MasteredWeaponCatalog.allMasteredWeaponMetas.first().weapon

        fun resolveForUnit(unit: com.example.combat.CombatUnit): ResolvedVfxVisualIdentity {
            val vfxState = com.example.combat.CombatVfxState(
                id = 500L,
                kind = com.example.combat.VfxKind.WEAPON_ABILITY,
                attackerId = unit.id,
                targetIds = listOf("putty_1"),
                primaryColor = com.example.ui.theme.MorphinGold,
                secondaryColor = unit.primaryColor,
            )
            val state = com.example.combat.BattleState(
                mode = com.example.combat.BattleMode.GRID_DUNGEON,
                title = "Alt Test",
                inZordPhase = false,
                allies = listOf(unit),
                enemies = emptyList(),
                activeCombo = GameCatalog.fallbackCombo,
                activeVfx = vfxState,
            )
            val event = com.example.combat.vfx.CombatVfxEventBridge.toPrimaryCombatEvent(vfxState, state)
            val ctx = com.example.combat.vfx.CombatVfxRegistry.resolveIdentityContext(event)
            return VfxVisualIdentityResolver.resolve(ctx)
        }

        val resolvedBase = resolveForUnit(baseRanger)
        val resolvedSpecOps = resolveForUnit(specOpsRanger)
        val resolvedMachine = resolveForUnit(machineRanger)

        assertEquals("season_mmpr", resolvedBase.motifStyle)
        assertTrue(resolvedSpecOps.motifStyle.startsWith("alt_specops_"))
        assertTrue(resolvedMachine.motifStyle.startsWith("alt_machine_"))
        assertNotEquals(resolvedBase.motifStyle, resolvedSpecOps.motifStyle)
        assertNotEquals(resolvedSpecOps.motifStyle, resolvedMachine.motifStyle)
        assertEquals(VfxParticleShape.MECHANICAL_SPARK, resolvedMachine.particleShape)

        val resolvedChallenge = VfxVisualIdentityResolver.resolve(
            season = RangerSeason.MMPR,
            characterKey = challengeDef.rangerId,
            equippedAlternateWeaponId = challengeDef.id,
        )
        assertTrue(resolvedChallenge.motifStyle.startsWith("alt_challenge_"))
        assertEquals(challengeDef.auraStyle.primaryColor, resolvedChallenge.primaryColor)

        val resolvedMastered = VfxVisualIdentityResolver.resolve(
            season = RangerSeason.DAIRANGER,
            characterKey = masteredDef.rangerId,
            equippedAlternateWeaponId = masteredDef.id,
        )
        assertTrue(resolvedMastered.motifStyle.startsWith("alt_mastered_"))
        assertEquals(masteredDef.primaryColor, resolvedMastered.primaryColor)

        // Live PixelVfxEngine render with vs without alternate weapon yields distinct pixel buffers
        val drawScope = CanvasDrawScope()
        val b1 = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val b2 = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap()
        val mgrBase = CombatVfxManager(VfxQualityPreset.HIGH)
        val mgrSpec = CombatVfxManager(VfxQualityPreset.HIGH)
        mgrBase.triggerById("vfx_summon_weapon_flash", "mmpr_red", listOf("putty_1"))
        mgrSpec.triggerById(
            effectId = "vfx_summon_weapon_flash",
            attackerId = "mmpr_red",
            targetIds = listOf("putty_1"),
            equippedAlternateWeaponId = "weapon_specops_mmpr_red",
        )
        mgrBase.advanceTime(110L)
        mgrSpec.advanceTime(110L)

        drawScope.draw(Density(1f), LayoutDirection.Ltr, Canvas(b1), Size(480f, 320f)) {
            drawForegroundVfxPass(
                instances = mgrBase.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { id -> if (id == "mmpr_red") Offset(96f, 160f) else Offset(360f, 160f) },
                stageCenter = Offset(240f, 160f),
            )
        }
        val basePixels = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320).pixels.clone()

        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        drawScope.draw(Density(1f), LayoutDirection.Ltr, Canvas(b2), Size(480f, 320f)) {
            drawForegroundVfxPass(
                instances = mgrSpec.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { id -> if (id == "mmpr_red") Offset(96f, 160f) else Offset(360f, 160f) },
                stageCenter = Offset(240f, 160f),
            )
        }
        val specPixels = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320).pixels.clone()
        assertFalse(
            "Alternate weapon Layer E identity must produce distinct rendered pixels vs base signature weapon",
            basePixels.contentEquals(specPixels),
        )
    }

    @Test
    fun testAlternateWeaponInvalidFallbackAndExplicitColorOverridePreservation() {
        val baseline = VfxVisualIdentityResolver.resolve(
            season = RangerSeason.MMPR,
            characterKey = "mmpr_red",
            weaponStyle = Hd2dWeaponStyle.POWER_SWORD,
            equippedAlternateWeaponId = null,
        )
        val blankResolved = VfxVisualIdentityResolver.resolve(
            season = RangerSeason.MMPR,
            characterKey = "mmpr_red",
            weaponStyle = Hd2dWeaponStyle.POWER_SWORD,
            equippedAlternateWeaponId = "   ",
        )
        val unknownResolved = VfxVisualIdentityResolver.resolve(
            season = RangerSeason.MMPR,
            characterKey = "mmpr_red",
            weaponStyle = Hd2dWeaponStyle.POWER_SWORD,
            equippedAlternateWeaponId = "non_existent_weapon_999",
        )
        // Mismatched Ranger ownership (ninja_green SpecOps weapon passed onto mmpr_red)
        val mismatchedResolved = VfxVisualIdentityResolver.resolve(
            season = RangerSeason.MMPR,
            characterKey = "mmpr_red",
            weaponStyle = Hd2dWeaponStyle.POWER_SWORD,
            equippedAlternateWeaponId = "weapon_specops_ninja_green",
        )
        assertEquals(baseline, blankResolved)
        assertEquals(baseline, unknownResolved)
        assertEquals(baseline, mismatchedResolved)

        // Registry validation nulls out mismatched/invalid alternate weapon IDs safely
        val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
        val customPrimary = androidx.compose.ui.graphics.Color(0xFF11EE88)
        val customSecondary = androidx.compose.ui.graphics.Color(0xFFEE22CC)
        val overriddenInst = mgr.triggerById(
            effectId = "vfx_summon_weapon_flash",
            attackerId = "mmpr_red",
            targetIds = listOf("putty_1"),
            primaryColor = customPrimary,
            secondaryColor = customSecondary,
            equippedAlternateWeaponId = "weapon_specops_mmpr_red",
        )!!
        assertEquals("weapon_specops_mmpr_red", overriddenInst.identity.equippedAlternateWeaponId)
        assertFalse(overriddenInst.identity.preferResolvedWeaponPalette)
        assertEquals(customPrimary, overriddenInst.identity.primaryColor)
        assertEquals(customSecondary, overriddenInst.identity.secondaryColor)

        val mismatchedInst = mgr.triggerById(
            effectId = "vfx_summon_weapon_flash",
            attackerId = "mmpr_red",
            targetIds = listOf("putty_1"),
            equippedAlternateWeaponId = "weapon_specops_ninja_green",
        )!!
        assertEquals(null, mismatchedInst.identity.equippedAlternateWeaponId)
        assertFalse(mismatchedInst.identity.preferResolvedWeaponPalette)
    }
}


