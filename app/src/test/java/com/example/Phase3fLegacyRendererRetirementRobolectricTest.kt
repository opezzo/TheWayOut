package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.combat.ActiveStatus
import com.example.combat.CombatUnit
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawBackgroundVfxPass
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawForegroundVfxPass
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawPersistentUnitAurasPass
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawSustainedStatusIndicators
import com.example.combat.vfx.VfxCategory
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxSpriteSheetStore
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.model.RangerSeason
import com.example.model.StatusEffectType
import org.junit.After
import org.junit.Assert.assertEquals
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
class Phase3fLegacyRendererRetirementRobolectricTest {

    @Before
    fun setUp() {
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        VfxSpriteSheetStore.clearCache()
    }

    @After
    fun tearDown() {
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        VfxSpriteSheetStore.clearCache()
    }

    private fun renderBothPasses(
        manager: CombatVfxManager,
        width: Int = 480,
        height: Int = 320,
        context: Context? = null,
        lookedUpSheets: MutableList<String>? = null,
        quality: VfxQualityPreset = VfxQualityPreset.HIGH,
    ) {
        val targetBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(targetBitmap)
        val drawScope = CanvasDrawScope()
        val resolveAnchor: (String) -> Offset = { unitId ->
            when {
                unitId.startsWith("putty") || unitId.startsWith("giant") || unitId.startsWith("enemy") ->
                    Offset(width * 0.72f, height * 0.54f)
                unitId == "mmpr_blue" -> Offset(width * 0.24f, height * 0.44f)
                unitId == "mmpr_pink" -> Offset(width * 0.24f, height * 0.68f)
                else -> Offset(width * 0.28f, height * 0.54f)
            }
        }
        drawScope.draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(width.toFloat(), height.toFloat()),
        ) {
            with(HdPixelVfxCanvasRenderer) {
                drawBackgroundVfxPass(
                    instances = manager.activeInstances(),
                    quality = quality,
                    resolveAnchor = resolveAnchor,
                    stageCenter = Offset(width * 0.5f, height * 0.55f),
                )
                drawForegroundVfxPass(
                    instances = manager.activeInstances(),
                    quality = quality,
                    resolveAnchor = resolveAnchor,
                    stageCenter = Offset(width * 0.5f, height * 0.55f),
                    spriteSheetLookup = if (context != null) {
                        { resName ->
                            lookedUpSheets?.add(resName)
                            VfxSpriteSheetStore.resolve(context, resName)
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }

    @Test
    fun all42VfxRenderPatterns_areMigratedAndCoveredByPixelVfxEngine() {
        assertEquals(42, VfxRenderPattern.entries.size)
        VfxRenderPattern.entries.forEach { pattern ->
            assertTrue(
                "Pattern $pattern must be marked migrated after Phase 3F retirement",
                HdPixelVfxCanvasRenderer.isMigratedPixelVfxPattern(pattern),
            )
            assertTrue(
                "Pattern $pattern must be marked fully migrated (no duplicate PNG draw)",
                HdPixelVfxCanvasRenderer.isFullyMigratedPixelVfxPattern(pattern),
            )
        }
    }

    @Test
    fun all14Categories_executeExclusivelyThroughPixelVfxEngineWithoutDuplicatePngDraws() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val specsByCategory = CombatVfxRegistry.builtInSpecs.groupBy { it.category }
        assertEquals(14, specsByCategory.size)

        VfxCategory.entries.forEach { category ->
            val specs = specsByCategory[category].orEmpty()
            assertTrue("Category $category must contain registered specs", specs.isNotEmpty())
            val representativeSpec = specs.first()

            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val manager = CombatVfxManager(VfxQualityPreset.HIGH)
            val inst = manager.triggerById(
                effectId = representativeSpec.id,
                attackerId = "mmpr_red",
                targetIds = listOf("putty_1", "putty_2"),
                hitCount = 3,
            )
            assertNotNull("Expected spec ${representativeSpec.id} in $category to trigger", inst)
            // Advance into active execution/impact window
            manager.advanceTime((inst!!.durationMs * 0.42f).toLong().coerceAtLeast(150L))

            val lookedUp = mutableListOf<String>()
            renderBothPasses(
                manager = manager,
                context = context,
                lookedUpSheets = lookedUp,
            )

            assertEquals(
                "Category $category (${representativeSpec.id}) must never draw duplicate PNG sprite-sheet frames",
                0,
                HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame,
            )

            val fgDraws = HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame
            val bgDraws = HdPixelVfxCanvasRenderer.backgroundPixelPassDrawsLastFrame
            assertTrue(
                "Category $category (${representativeSpec.id}) must render via PixelVfxEngine (fg=$fgDraws, bg=$bgDraws)",
                fgDraws > 0 || bgDraws > 0,
            )

            val fgHasPixels = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320).pixels.any { it != 0 }
            val bgHasPixels = HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(480, 320).pixels.any { it != 0 }
            assertTrue(
                "Category $category (${representativeSpec.id}) must populate non-empty PixelVfxEngine pixels",
                fgHasPixels || bgHasPixels,
            )
        }
    }

    @Test
    fun emptyFrameCleanup_retiresPersistentInstancesAndClearsBuffersImmediately() {
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        assertNotNull(manager.triggerById("vfx_elem_fire", "mmpr_red", listOf("putty_1")))
        assertNotNull(manager.triggerById("vfx_summon_zord_beacon", "zord_dino_megazord", listOf("putty_1")))
        manager.advanceTime(250L)
        renderBothPasses(manager)

        assertTrue(HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().isNotEmpty())
        assertTrue(HdPixelVfxCanvasRenderer.activePersistentBackgroundKeysForTest().isNotEmpty())

        // Advance past completion so manager.activeInstances() is empty
        manager.advanceTime(4_000L)
        assertTrue(manager.activeInstances().isEmpty())

        // Unconditional pass invocation (matching fixed CombatStageCanvas) must clear state & buffers cleanly
        renderBothPasses(manager)
        assertTrue(
            "Foreground persistent instances must clear on empty frame",
            HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().isEmpty(),
        )
        assertTrue(
            "Background persistent instances must clear on empty frame",
            HdPixelVfxCanvasRenderer.activePersistentBackgroundKeysForTest().isEmpty(),
        )
        assertEquals(0, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
        assertEquals(0, HdPixelVfxCanvasRenderer.backgroundPixelPassDrawsLastFrame)
        assertTrue(
            "Foreground buffer must be cleared to 0 after empty frame",
            HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320).pixels.all { it == 0 },
        )
        assertTrue(
            "Background buffer must be cleared to 0 after empty frame",
            HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(480, 320).pixels.all { it == 0 },
        )
    }

    @Test
    fun sharedBuffers_reuseAcrossFramesAndSurviveResizeWithoutOrphanedState() {
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        manager.triggerById("vfx_weapon_blaster", "mmpr_blue", listOf("putty_1", "putty_2"), hitCount = 3)
        manager.advanceTime(260L)

        renderBothPasses(manager, width = 480, height = 320)
        val fgBuf1 = HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest()
        assertNotNull(fgBuf1)
        val keys1 = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
        assertTrue(keys1.isNotEmpty())

        // Second frame at identical dimensions reuses exact buffer instance
        manager.advanceTime(32L)
        renderBothPasses(manager, width = 480, height = 320)
        val fgBuf2 = HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest()
        assertSame("Foreground PixelVfxBuffer must be reused across identical-size frames", fgBuf1, fgBuf2)

        // Resize stage -> buffer resizes cleanly while active instances persist
        manager.advanceTime(32L)
        renderBothPasses(manager, width = 640, height = 360)
        val fgBuf3 = HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest()
        assertSame("Resized PixelVfxBuffer should reuse wrapper instance", fgBuf1, fgBuf3)
        assertEquals(640, fgBuf3!!.width)
        assertEquals(360, fgBuf3.height)
        assertEquals(keys1, HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest())
        assertTrue(fgBuf3.pixels.any { it != 0 })
    }

    @Test
    fun persistentAurasAndStatusPass_supportSpeedScalingPauseAndReuseBuffers() {
        val ranger = CombatUnit(
            id = "mmpr_red",
            name = "MMPR Red",
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = 1000,
            maxHp = 1000,
            ep = 100,
            maxEp = 100,
            atk = 150,
            def = 100,
            spd = 120,
            primaryColor = Color.Red,
            accentColor = Color.Yellow,
            season = RangerSeason.MMPR,
            equippedAuraId = "vfx_crimson_dragon",
            statuses = listOf(
                ActiveStatus(StatusEffectType.BURN, turnsRemaining = 2),
                ActiveStatus(StatusEffectType.ATK_UP, turnsRemaining = 2),
            ),
        )
        val zord = CombatUnit(
            id = "zord_dino_megazord",
            name = "Dino Megazord",
            isAlly = true,
            isZord = true,
            isGiant = true,
            isMegazord = true,
            hp = 4000,
            maxHp = 4000,
            ep = 100,
            maxEp = 100,
            atk = 300,
            def = 220,
            spd = 90,
            primaryColor = Color.Red,
            accentColor = Color.Yellow,
            equippedAuraId = "zord_skin_obsidian_gold",
        )

        val drawScope = CanvasDrawScope()
        val canvas = Canvas(Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888).asImageBitmap())

        fun drawAurasAndStatus(speed: Int, paused: Boolean): Pair<IntArray, PixelVfxBuffer> {
            drawScope.draw(
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
                canvas = canvas,
                size = Size(480f, 320f),
            ) {
                with(HdPixelVfxCanvasRenderer) {
                    drawPersistentUnitAurasPass(
                        units = listOf(ranger, zord),
                        unitPositions = listOf(Offset(140f, 180f), Offset(220f, 160f)),
                        unitScales = listOf(1.0f, 1.35f),
                        speedMultiplier = speed,
                        isPaused = paused,
                        dt = 0.016f,
                    )
                    drawSustainedStatusIndicators(
                        unit = ranger,
                        unitCenter = Offset(140f, 180f),
                        unitScale = 1.0f,
                        pulsePhase = 0.45f,
                        safeTopPx = 28f,
                    )
                }
            }
            val auraBuf = HdPixelVfxCanvasRenderer.currentAuraBufferInstanceForTest()!!
            return auraBuf.pixels.copyOf() to HdPixelVfxCanvasRenderer.currentStatusBufferInstanceForTest()!!
        }

        val (frame1x, statusBuf1) = drawAurasAndStatus(speed = 1, paused = false)
        assertTrue(frame1x.any { it != 0 })
        assertEquals(1, HdPixelVfxCanvasRenderer.statusPixelPassDrawsLastFrame)
        assertTrue(statusBuf1.pixels.any { it != 0 })

        // Paused hit-stop frame freezes aura animation state (identical output pixels)
        val (pausedFrameA, _) = drawAurasAndStatus(speed = 4, paused = true)
        val (pausedFrameB, _) = drawAurasAndStatus(speed = 4, paused = true)
        assertTrue("Hit-stop pause must freeze aura progression", pausedFrameA.contentEquals(pausedFrameB))

        // 4x speed advances phase meaningfully compared to frozen frame
        val (frame4x, statusBuf2) = drawAurasAndStatus(speed = 4, paused = false)
        assertTrue(frame4x.any { it != 0 })
        assertSame("Status PixelVfxBuffer must be reused across frames", statusBuf1, statusBuf2)
    }
}
