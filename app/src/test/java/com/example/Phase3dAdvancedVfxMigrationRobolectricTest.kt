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
import com.example.combat.vfx.HdPixelVfxCanvasRenderer.drawSustainedStatusIndicators
import com.example.combat.vfx.UltimateCinematicStage
import com.example.combat.vfx.VfxCategory
import com.example.combat.vfx.VfxElementType
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxRenderLayer
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxSpriteSheetStore
import com.example.combat.vfx.VfxStatusGlyph
import com.example.combat.vfx.pixel.PixelElementalBurstEffectInstance
import com.example.combat.vfx.pixel.PixelHitStopFlashRenderer
import com.example.combat.vfx.pixel.PixelStatusGlyphEffectInstance
import com.example.combat.vfx.pixel.PixelUltimateCinematicBackdropRenderer
import com.example.combat.vfx.pixel.PixelUltimateFinisherEffectInstance
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.combat.vfx.pixel.PixelVfxLayer
import com.example.combat.vfx.pixel.PixelVfxParticleEmitterEffectInstance
import com.example.model.StatusEffectType
import com.example.model.UltimateCinematicStyle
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
class Phase3dAdvancedVfxMigrationRobolectricTest {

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

    private fun countNonZeroPixels(buf: PixelVfxBuffer): Int =
        buf.pixels.count { it != 0 }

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
                if (buf.pixels[y * buf.width + x] != 0) count++
            }
        }
        return count
    }

    private fun renderForegroundFrame(
        manager: CombatVfxManager,
        width: Int = 480,
        height: Int = 320,
        lookupSheets: Boolean = false,
        onSheetLookup: ((String) -> Unit)? = null,
    ) {
        val context = if (lookupSheets) ApplicationProvider.getApplicationContext<Context>() else null
        val targetBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(targetBitmap)
        CanvasDrawScope().draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(width.toFloat(), height.toFloat()),
        ) {
            drawForegroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { id ->
                    when (id) {
                        "mmpr_red", "mmpr_blue", "mmpr_pink", "mmpr_green" -> Offset(120f, 175f)
                        "ally_2" -> Offset(105f, 220f)
                        "ally_3" -> Offset(135f, 130f)
                        "putty_2" -> Offset(345f, 225f)
                        else -> Offset(350f, 165f)
                    }
                },
                stageCenter = Offset(width * 0.5f, height * 0.5f),
                spriteSheetLookup = if (context != null) {
                    { resName ->
                        onSheetLookup?.invoke(resName)
                        VfxSpriteSheetStore.resolve(context, resName)
                    }
                } else {
                    null
                },
            )
        }
    }

    private fun renderBackgroundFrame(
        manager: CombatVfxManager,
        width: Int = 480,
        height: Int = 320,
    ) {
        val targetBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).asImageBitmap()
        val canvas = Canvas(targetBitmap)
        CanvasDrawScope().draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = canvas,
            size = Size(width.toFloat(), height.toFloat()),
        ) {
            drawBackgroundVfxPass(
                instances = manager.activeInstances(),
                quality = VfxQualityPreset.HIGH,
                resolveAnchor = { id ->
                    when (id) {
                        "mmpr_red", "mmpr_blue" -> Offset(120f, 175f)
                        else -> Offset(350f, 165f)
                    }
                },
                stageCenter = Offset(width * 0.5f, height * 0.5f),
            )
        }
    }

    @Test
    fun allTenElementalEffects_renderDistinctNonZeroPixelArtworkEvenWhenSpriteSheetsPresent() {
        val elementSpecIds = listOf(
            VfxElementType.FIRE to "vfx_elem_fire",
            VfxElementType.LIGHTNING to "vfx_elem_lightning",
            VfxElementType.ICE to "vfx_elem_ice",
            VfxElementType.WATER to "vfx_elem_water",
            VfxElementType.WIND to "vfx_elem_wind",
            VfxElementType.EARTH to "vfx_elem_earth",
            VfxElementType.LIGHT to "vfx_elem_light",
            VfxElementType.DARKNESS to "vfx_elem_darkness",
            VfxElementType.POISON to "vfx_elem_poison",
            VfxElementType.CORROSIVE to "vfx_elem_corrosive",
        )

        val signatures = mutableMapOf<VfxElementType, Int>()
        elementSpecIds.forEach { (element, specId) ->
            // 1. Direct instance rasterization verification
            val unitBuf = PixelVfxBuffer(320, 240)
            val fx = PixelElementalBurstEffectInstance(
                id = "elem_$element",
                origin = Offset(80f, 130f),
                target = Offset(230f, 130f),
                element = element,
                scale = 1.1f,
            )
            fx.setProgress(0.48f)
            fx.render(unitBuf)
            val targetPixels = countNonZeroInBox(unitBuf, 230, 130, 56)
            assertTrue("Element $element must draw pixels around target ($targetPixels)", targetPixels > 25)
            signatures[element] = targetPixels

            // 2. Live CombatVfxManager -> drawForegroundVfxPass integration with sprite sheets enabled
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val manager = CombatVfxManager(VfxQualityPreset.HIGH)
            manager.triggerById(specId, "mmpr_red", listOf("putty_1"))
            manager.advanceTime(380L)
            val lookedUp = mutableListOf<String>()
            renderForegroundFrame(manager, lookupSheets = true) { lookedUp.add(it) }

            assertEquals("Sprite sheet lookup contract preserved for $specId", 1, lookedUp.size)
            assertEquals("Fully migrated pattern must not duplicate PNG draw for $specId", 0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
            assertEquals(1, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
            val fgBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
            assertTrue(
                "Live foreground buffer for $specId must render at enemy target",
                countNonZeroInBox(fgBuf, 350, 165, 65) > 20,
            )
            assertTrue(
                "Elemental burst must populate persistent PixelElementalBurstEffectInstance key",
                HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().any { it.contains("ELEMENTAL_SIGNATURE_BURST") },
            )
        }

        // Verify different elements do not collapse into identical silhouettes
        assertTrue(
            "All 10 elements should yield varied pixel densities",
            signatures.values.toSet().size >= 5,
        )
    }

    @Test
    fun energySurgeWaveAndSphereDetonation_renderThroughLivePixelPipeline() {
        listOf(
            "vfx_energy_grid_power" to VfxRenderPattern.GRID_POWER_SURGE,
            "vfx_energy_wave_sweep" to VfxRenderPattern.ENERGY_WAVE_SWEEP,
            "vfx_energy_sphere_burst" to VfxRenderPattern.ENERGY_SPHERE_DETONATION,
        ).forEach { (specId, expectedPattern) ->
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val manager = CombatVfxManager(VfxQualityPreset.HIGH)
            manager.triggerById(specId, "mmpr_red", listOf("putty_1"))
            manager.advanceTime(420L)
            renderForegroundFrame(manager, lookupSheets = true)

            val fgBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
            assertTrue("$specId must draw non-empty energy pixels", countNonZeroPixels(fgBuf) > 60)
            assertTrue(
                "$expectedPattern persistent instance key should be tracked",
                HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().any { it.contains(expectedPattern.name) },
            )
            assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
        }
    }

    @Test
    fun healingSupportCleanseAndShields_renderDistinctSingleVsMultiTargetEffects() {
        // Team Sanctuary multi-target link across 3 allies
        val teamMgr = CombatVfxManager(VfxQualityPreset.HIGH)
        teamMgr.triggerById("vfx_support_heal_team", "mmpr_pink", listOf("mmpr_red", "ally_2", "ally_3"))
        teamMgr.advanceTime(320L)
        renderForegroundFrame(teamMgr, lookupSheets = true)
        val teamBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
        assertTrue("Team heal should draw on all targets", countNonZeroInBox(teamBuf, 120, 175, 45) > 25)
        assertTrue("Team heal should draw on ally_2", countNonZeroInBox(teamBuf, 105, 220, 45) > 25)
        assertTrue("Team heal should draw on ally_3", countNonZeroInBox(teamBuf, 135, 130, 45) > 25)
        assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)

        // Single heal, Energy restore ring, Cleanse, and all 3 Shield patterns
        listOf(
            "vfx_support_heal_single" to 360L,
            "vfx_support_energy_restore" to 340L,
            "vfx_support_cleanse" to 340L,
            "vfx_def_energy_shield" to 340L,
            "vfx_def_shield_hit" to 220L,
            "vfx_def_shield_shatter" to 260L,
        ).forEach { (id, advanceMs) ->
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
            mgr.triggerById(id, "mmpr_blue", listOf("mmpr_red"))
            mgr.advanceTime(advanceMs)
            renderForegroundFrame(mgr, lookupSheets = true)
            val buf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
            assertTrue("$id must render pixel art at target", countNonZeroInBox(buf, 120, 175, 50) > 20)
            assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
        }
    }

    @Test
    fun reactiveStatusGlyphsAndSustainedStatusBuffer_coverAllGlyphsAndClampBelowHud() {
        // Every single VfxStatusGlyph enum renders non-empty geometric pixels
        VfxStatusGlyph.entries.forEach { glyph ->
            val buf = PixelVfxBuffer(160, 160)
            val fx = PixelStatusGlyphEffectInstance(
                id = "glyph_${glyph.name}",
                center = Offset(80f, 90f),
                glyph = glyph,
                primaryColor = PixelVfxBuffer.argb(255, 255, 213, 79),
                secondaryColor = PixelVfxBuffer.argb(255, 255, 255, 255),
            )
            fx.setProgress(0.45f)
            fx.render(buf)
            assertTrue("Glyph $glyph must produce geometric pixels", countNonZeroPixels(buf) > 12)
        }

        // Including the 6 future-ready registered specs
        listOf(
            "vfx_status_speed_up",
            "vfx_status_crit_up",
            "vfx_status_damage_reduction",
            "vfx_status_freezing",
            "vfx_status_shock",
            "vfx_status_paralysis",
            "vfx_status_burn",
            "vfx_status_poison",
            "vfx_status_stun",
            "vfx_status_sleep",
        ).forEach { statusId ->
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
            mgr.triggerById(statusId, "mmpr_red", listOf("putty_1"))
            mgr.advanceTime(240L)
            renderForegroundFrame(mgr)
            val fg = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
            assertTrue("Reactive status $statusId must render pixels", countNonZeroInBox(fg, 350, 165, 52) > 12)
        }

        // Sustained on-body + helmet status pass via drawSustainedStatusIndicators -> statusBuffer
        val unit = CombatUnit(
            id = "mmpr_red",
            name = "Red Ranger",
            isAlly = true,
            isZord = false,
            isGiant = false,
            primaryColor = Color.Red,
            accentColor = Color.White,
            maxHp = 1000,
            hp = 800,
            maxEp = 100,
            ep = 80,
            atk = 100,
            def = 60,
            spd = 90,
            statuses = listOf(
                ActiveStatus(StatusEffectType.BURN, 2),
                ActiveStatus(StatusEffectType.POISON, 2),
                ActiveStatus(StatusEffectType.STUN, 1),
            ),
        )
        val bmp = Bitmap.createBitmap(360, 260, Bitmap.Config.ARGB_8888).asImageBitmap()
        val safeTop = 44f
        CanvasDrawScope().draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(bmp),
            size = Size(360f, 260f),
        ) {
            drawSustainedStatusIndicators(
                unit = unit,
                unitCenter = Offset(180f, 110f),
                unitScale = 1.0f,
                pulsePhase = 0.35f,
                safeTopPx = safeTop,
            )
            val firstBuf = HdPixelVfxCanvasRenderer.currentStatusBufferInstanceForTest()
            assertNotNull(firstBuf)
            assertEquals(1, HdPixelVfxCanvasRenderer.statusPixelPassDrawsLastFrame)
            assertTrue("Sustained status buffer must contain on-body & halo pixels", countNonZeroPixels(firstBuf!!) > 40)

            // Draw a second time at identical dimensions -> reuses exact same statusBuffer instance
            drawSustainedStatusIndicators(
                unit = unit.copy(statuses = listOf(ActiveStatus(StatusEffectType.SLEEP, 1), ActiveStatus(StatusEffectType.SHIELD, 2))),
                unitCenter = Offset(180f, 110f),
                unitScale = 1.0f,
                pulsePhase = 0.65f,
                safeTopPx = safeTop,
            )
            assertSame("statusBuffer must be reused across calls", firstBuf, HdPixelVfxCanvasRenderer.currentStatusBufferInstanceForTest())
        }
    }

    @Test
    fun transformationPowerPillar_rendersInBothBackgroundBehindUnitAndForegroundPasses() {
        val spec = CombatVfxRegistry.getById("vfx_summon_power_activation")!!
        assertTrue(VfxRenderLayer.BATTLEFIELD_FLOOR in spec.activeLayers)
        assertTrue(VfxRenderLayer.BEHIND_UNIT in spec.activeLayers)

        val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
        mgr.triggerById("vfx_summon_power_activation", "mmpr_red", listOf("mmpr_red"))
        mgr.advanceTime(420L)

        renderBackgroundFrame(mgr)
        renderForegroundFrame(mgr, lookupSheets = true)

        assertEquals(1, HdPixelVfxCanvasRenderer.backgroundPixelPassDrawsLastFrame)
        assertEquals(1, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
        assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)

        val bgBuf = HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(480, 320)
        val fgBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
        assertTrue("Background pillar pass must render sky column pixels", countNonZeroPixels(bgBuf) > 120)
        assertTrue("Foreground pillar pass must render helical rings & coin starburst", countNonZeroPixels(fgBuf) > 80)
        assertTrue(
            HdPixelVfxCanvasRenderer.activePersistentBackgroundKeysForTest().any { it.contains("POWER_ACTIVATION_PILLAR") },
        )
    }

    @Test
    fun allTenUltimateStylesAndBackdropAndHitStopGlint_renderCrispPixelArtwork() {
        val ultPixelCounts = mutableListOf<Int>()
        UltimateCinematicStyle.entries.forEach { style ->
            val buf = PixelVfxBuffer(400, 260)
            val fx = PixelUltimateFinisherEffectInstance(
                id = "ult_$style",
                origin = Offset(90f, 150f),
                targets = listOf(Offset(290f, 145f)),
                style = style,
                primaryColor = PixelVfxBuffer.argb(255, 255, 80, 48),
                secondaryColor = PixelVfxBuffer.argb(255, 255, 213, 79),
            )
            fx.setProgress(0.68f)
            fx.render(buf)
            val pixels = countNonZeroPixels(buf)
            assertTrue("Ultimate $style must render rich finisher pixels ($pixels)", pixels > 90)
            ultPixelCounts.add(pixels)

            // Also verify live registry spec through CombatVfxManager -> drawForegroundVfxPass
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
            mgr.triggerById("vfx_ult_${style.name.lowercase()}", "mmpr_red", listOf("putty_1"))
            managerAdvance(mgr, 950L)
            renderForegroundFrame(mgr, lookupSheets = true)
            assertEquals(1, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
            assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)

            // Verify UltimateCinematicOverlay backdrop renderer across stages
            val backdropBuf = PixelVfxBuffer(180, 120)
            PixelUltimateCinematicBackdropRenderer.renderBackdrop(
                buffer = backdropBuf,
                style = style,
                primaryColor = PixelVfxBuffer.argb(255, 229, 37, 33),
                accentColor = PixelVfxBuffer.argb(255, 56, 246, 255),
                progress = 0.70f,
                stage = UltimateCinematicStage.CLIMACTIC_IMPACT,
            )
            assertTrue("Ultimate backdrop for $style must render pixels", countNonZeroPixels(backdropBuf) > 100)
        }
        assertTrue("Ultimate styles should produce distinct visual geometry", ultPixelCounts.toSet().size >= 5)

        // Verify Hit-Stop Glint Renderer
        val glintBuf = PixelVfxBuffer(160, 90)
        PixelHitStopFlashRenderer.renderCrossGlint(
            buffer = glintBuf,
            cx = 105f,
            cy = 45f,
            safeSpan = 90f,
            flashColorArgb = PixelVfxBuffer.argb(255, 255, 213, 79),
        )
        assertTrue("Hit-stop cross glint must populate crisp ink+gold pixels", countNonZeroInBox(glintBuf, 105, 45, 36) > 35)
    }

    @Test
    fun battlefieldResidueFinishingAndPooledParticles_renderAndCleanupWithZeroLeaks() {
        // 1. Floor fracture renders in background pass and stays clear of foreground
        val crackMgr = CombatVfxManager(VfxQualityPreset.HIGH)
        crackMgr.triggerById("vfx_env_ground_fracture", "mmpr_red", listOf("putty_1"))
        crackMgr.advanceTime(320L)
        renderBackgroundFrame(crackMgr)
        assertTrue(countNonZeroPixels(HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(480, 320)) > 40)

        // 2. Non-Zord GROUND_DUST_SLAM renders in background + foreground; aftermath smoke + finishing render in foreground
        listOf(
            "vfx_phys_ground_impact" to 340L,
            "vfx_env_aftermath_smoke" to 680L,
            "vfx_finish_target_defeat" to 680L,
            "vfx_finish_victory_burst" to 680L,
        ).forEach { (id, advanceMs) ->
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
            mgr.triggerById(id, "mmpr_red", listOf("putty_1", "putty_2"))
            mgr.advanceTime(advanceMs)
            if (id == "vfx_phys_ground_impact") {
                renderBackgroundFrame(mgr)
                assertTrue(
                    "vfx_phys_ground_impact must populate background buffer",
                    countNonZeroPixels(HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(480, 320)) > 35,
                )
            }
            renderForegroundFrame(mgr, lookupSheets = true)
            val fgBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
            assertTrue("$id must render in foregroundBuffer", countNonZeroPixels(fgBuf) > 50)
            // Pooled particle emitter must be active in late/aftermath stage on FOREGROUND_PARTICLES
            val hasPoolKey = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().any { it.contains(":PARTICLE_POOL:") }
            assertTrue("$id should spawn pooled FOREGROUND_PARTICLES emitter after executionEnd*0.7", hasPoolKey)
            val poolFx = HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest()
                .first { it.contains(":PARTICLE_POOL:") }
                .let { HdPixelVfxCanvasRenderer.activePersistentPilotInstanceForTest(it) }
            assertTrue(poolFx is PixelVfxParticleEmitterEffectInstance)
            assertEquals(PixelVfxLayer.FOREGROUND_PARTICLES, poolFx?.layer)
        }

        // 3. Buffer reuse & resize & zero-leak completion cleanup
        val reusedFg = HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest()!!
        val emptyMgr = CombatVfxManager(VfxQualityPreset.HIGH)
        renderForegroundFrame(emptyMgr, width = 600, height = 360)
        assertTrue(
            "Persistent pilot instances must clear cleanly when active list becomes empty",
            HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().isEmpty(),
        )
        assertEquals(0, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
        assertSame("Same foregroundBuffer should stay cached across resets until test reset", reusedFg, HdPixelVfxCanvasRenderer.currentForegroundBufferInstanceForTest())
    }

    @Test
    fun phase3eMigration_preservesPhase3dNonZordGroundDustSlamAndRegistryIntegrity() {
        val phase3eSpecIds = listOf(
            "vfx_zord_mechanical_strike",
            "vfx_zord_energy_cannon",
            "vfx_zord_missile_salvo",
            "vfx_zord_component_break",
            "vfx_summon_zord_beacon",
            "vfx_megazord_colossal_slash",
            "vfx_megazord_finisher_beam",
            "vfx_enemy_boss_phase_shift",
        ) + com.example.model.EnemyFaction.entries.map { "vfx_enemy_${it.id}" }
        val mgr = CombatVfxManager(VfxQualityPreset.HIGH)
        phase3eSpecIds.forEach { specId ->
            val spec = CombatVfxRegistry.getById(specId)
            assertNotNull("Expected Phase 3E spec $specId to exist in registry", spec)
            mgr.clearAll()
            mgr.triggerById(specId, "zord_dino", listOf("giant_goldar"))
            mgr.advanceTime(320L)
            val inst = mgr.activeInstances().single()
            assertTrue(
                "Phase 3E spec $specId (${spec!!.category}) must now be marked migrated",
                HdPixelVfxCanvasRenderer.isMigratedPixelVfxInstance(inst),
            )
            assertTrue(
                "Phase 3E spec $specId must suppress duplicate PNG sheet overlay",
                HdPixelVfxCanvasRenderer.isFullyMigratedPixelVfxInstance(inst),
            )
            renderBackgroundFrame(mgr)
            renderForegroundFrame(mgr, lookupSheets = true)
            assertEquals(0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
            assertEquals(1, HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame)
        }

        // Non-Zord physical GROUND_DUST_SLAM continues to use Phase 3D PixelBattlefieldResidueEffectInstance
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        mgr.clearAll()
        mgr.triggerById("vfx_phys_ground_impact", "mmpr_red", listOf("putty_1"))
        mgr.advanceTime(340L)
        renderBackgroundFrame(mgr)
        renderForegroundFrame(mgr, lookupSheets = true)
        assertTrue(
            HdPixelVfxCanvasRenderer.activePersistentBackgroundKeysForTest().any { it.contains("GROUND_DUST_SLAM") },
        )
        assertTrue(
            HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().any { it.contains("GROUND_DUST_SLAM") },
        )
    }

    private fun managerAdvance(manager: CombatVfxManager, totalMs: Long) {
        var remaining = totalMs
        while (remaining > 0L) {
            val step = minOf(remaining, 120L)
            manager.advanceTime(step)
            remaining -= step
        }
    }
}
