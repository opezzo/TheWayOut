package com.example

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatStageCanvas
import com.example.combat.CombatUnit
import com.example.combat.VfxKind
import com.example.combat.battlefield.BattlefieldCameraAndProjection
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.combat.battlefield.DimensionalBattlefieldCanvas
import com.example.combat.vfx.CombatVfxEvent
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxStageMetrics
import com.example.combat.vfx.pixel.CompositeLayerPass
import com.example.combat.vfx.pixel.PixelVfxAssetCompositionResolver
import com.example.combat.vfx.pixel.PixelVfxAssetLibrary
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.combat.vfx.pixel.PixelVfxColorGrade
import com.example.combat.vfx.pixel.PixelVfxSpriteBlend
import com.example.combat.vfx.pixel.VfxFormTier
import com.example.combat.vfx.pixel.VfxVisualIdentityResolver
import com.example.model.EnemyVisualTier
import com.example.model.GameCatalog
import com.example.model.RangerSeason
import com.example.model.TacticalGridEngine
import com.example.ui.theme.RangerSagaTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.hypot

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class UnifiedBattlefieldAndAssetVfxAuditRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        PixelVfxAssetLibrary.bindContext(context)
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
    }

    @After
    fun tearDown() {
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
    }

    private fun makeUnit(
        id: String,
        name: String,
        isAlly: Boolean,
        gridSlot: Int,
        isZord: Boolean = false,
        isMegazord: Boolean = false,
        isGiant: Boolean = false,
        tier: EnemyVisualTier = EnemyVisualTier.STANDARD,
        suitFormId: String? = null,
        season: RangerSeason? = null,
    ): CombatUnit = CombatUnit(
        id = id,
        name = name,
        isAlly = isAlly,
        isZord = isZord,
        isMegazord = isMegazord,
        isGiant = isGiant,
        hp = 1200,
        maxHp = 1200,
        ep = 60,
        maxEp = 100,
        atk = 220,
        def = 140,
        spd = 100,
        primaryColor = if (isAlly) Color(0xFFE53935) else Color(0xFF7E22CE),
        accentColor = Color(0xFFFFD54F),
        gridSlot = gridSlot,
        enemyVisualTier = tier,
        suitFormId = suitFormId,
        season = season,
    )

    private fun full6v6BattleState(): BattleState {
        val allies = listOf(
            makeUnit("mmpr_red", "Red Ranger", true, 0, season = RangerSeason.MMPR),
            makeUnit("mmpr_blue", "Blue Ranger", true, 1, season = RangerSeason.MMPR),
            makeUnit("mmpr_black", "Black Ranger", true, 2, season = RangerSeason.MMPR),
            makeUnit("mystic_red", "Mystic Red", true, 3, suitFormId = "suit_mystic_red_battlizer", season = RangerSeason.MYSTIC_FORCE),
            makeUnit("spd_red", "SPD Red", true, 4, season = RangerSeason.SPD),
            makeUnit("ninja_red", "Ninja Red", true, 5, season = RangerSeason.NINJA_STORM),
        )
        val enemies = listOf(
            makeUnit("putty_0", "Putty 1", false, 0),
            makeUnit("putty_1", "Putty 2", false, 1),
            makeUnit("putty_2", "Putty 3", false, 2),
            makeUnit("tenga_3", "Tenga 1", false, 3, tier = EnemyVisualTier.LESSER_ELITE),
            makeUnit("goldar_4", "Goldar", false, 4, tier = EnemyVisualTier.BOSS),
            makeUnit("scorpina_5", "Scorpina", false, 5, tier = EnemyVisualTier.MAJOR_ELITE),
        )
        return BattleState(
            mode = BattleMode.MISSION,
            title = "Angel Grove Plaza 6v6",
            inZordPhase = false,
            allies = allies,
            enemies = enemies,
            activeAllyIndex = 0,
            selectedTargetIndex = 0,
            activeCombo = GameCatalog.fallbackCombo,
        )
    }

    private fun countOpaquePixels(buffer: PixelVfxBuffer): Int {
        var count = 0
        val px = buffer.pixels
        for (i in px.indices) {
            if (((px[i] ushr 24) and 0xFF) > 12) count++
        }
        return count
    }

    private fun countPixelsInRect(
        buffer: PixelVfxBuffer,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
    ): Int {
        val x0 = left.coerceIn(0, buffer.width - 1)
        val x1 = right.coerceIn(0, buffer.width - 1)
        val y0 = top.coerceIn(0, buffer.height - 1)
        val y1 = bottom.coerceIn(0, buffer.height - 1)
        var count = 0
        for (y in y0..y1) {
            val row = y * buffer.width
            for (x in x0..x1) {
                if (((buffer.pixels[row + x] ushr 24) and 0xFF) > 12) count++
            }
        }
        return count
    }

    // =========================================================================
    // 1. STRAIGHT-ON FIGHTING-GAME BATTLEFIELD & 6v6 PRESERVATION TESTS
    // =========================================================================

    @Test
    fun straightOnBattlefield_all14EnvironmentsUseEyeLevelHorizonAndRenderCleanly() {
        val state = full6v6BattleState()
        val envs = BattlefieldEnvironmentRegistry.allEnvironments
        assertEquals("All 14 environments must remain registered", 14, envs.size)

        val bmp = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp.asImageBitmap())
        val drawScope = CanvasDrawScope()

        envs.forEach { env ->
            assertTrue(
                "Standard straight-on eye-level horizon for ${env.id} should be in 0.54..0.60 (was ${env.horizonFractionStandard})",
                env.horizonFractionStandard in 0.54f..0.60f,
            )
            assertTrue(
                "Colossal horizon for ${env.id} should be in 0.48..0.54 (was ${env.horizonFractionColossal})",
                env.horizonFractionColossal in 0.48f..0.54f,
            )
            assertTrue(
                "Colossal horizon must pull lower than standard horizon for ${env.id}",
                env.horizonFractionColossal < env.horizonFractionStandard,
            )

            val cam = BattlefieldCameraAndProjection.computeCamera(480f, 320f, env, state, 0.35f, 0f)
            assertTrue("Camera horizon must stay straight-on eye-level (${cam.horizonYFraction})", cam.horizonYFraction in 0.48f..0.62f)
            val baseScale = BattlefieldCameraAndProjection.computeBaseSpriteScale(480f, 320f, isCrowdedGrid = true)
            val colossalScale = BattlefieldCameraAndProjection.computeColossalSpriteScale(480f, 320f, isMultiZordGrid = false)
            val allyProj = BattlefieldCameraAndProjection.projectUnits(state.allies, true, state, cam, baseScale, colossalScale)
            val enemyProj = BattlefieldCameraAndProjection.projectUnits(state.enemies, false, state, cam, baseScale, colossalScale)

            drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
                with(DimensionalBattlefieldCanvas) {
                    drawBackdropMidgroundAndGroundLayers(
                        environment = env,
                        camera = cam,
                        state = state,
                        allyPlacements = allyProj,
                        enemyPlacements = enemyProj,
                        baseSpriteScale = baseScale,
                        animPhase = 0.35f,
                        stageClockSec = 2.0f,
                        vfxProgress = 0f,
                    )
                    drawForegroundAtmosphereLayer(
                        environment = env,
                        camera = cam,
                        state = state,
                        stageClockSec = 2.0f,
                        animPhase = 0.35f,
                        vfxProgress = 0f,
                    )
                }
            }
        }
        bmp.recycle()
    }

    @Test
    fun full6v6GridProjection_preservesAll12DistinctSlotsDepthOrderingAndStraightOnGrounding() {
        val state = full6v6BattleState()
        val env = BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE
        val cam = BattlefieldCameraAndProjection.computeCamera(1080f, 760f, env, state, 0f, 0f)
        val baseScale = BattlefieldCameraAndProjection.computeBaseSpriteScale(1080f, 760f, isCrowdedGrid = true)
        val colossalScale = BattlefieldCameraAndProjection.computeColossalSpriteScale(1080f, 760f, isMultiZordGrid = false)

        val allies = BattlefieldCameraAndProjection.projectUnits(state.allies, true, state, cam, baseScale, colossalScale)
        val enemies = BattlefieldCameraAndProjection.projectUnits(state.enemies, false, state, cam, baseScale, colossalScale)
        assertEquals(6, allies.size)
        assertEquals(6, enemies.size)

        // Front column allies (slots 0,1,2) stand closer to center than Back column allies (slots 3,4,5)
        for (lane in 0..2) {
            val allyFront = allies[lane]
            val allyBack = allies[lane + 3]
            assertTrue("Ally Front lane $lane must stand nearer center than Back", allyFront.anchor.x > allyBack.anchor.x)

            val enemyFront = enemies[lane]
            val enemyBack = enemies[lane + 3]
            assertTrue("Enemy Front lane $lane must stand nearer center than Back", enemyFront.anchor.x < enemyBack.anchor.x)
        }

        // Shallow straight-on 3-lane depth progression: Lane 0 < Lane 1 < Lane 2 in Y, scale, and zOrder
        assertTrue(allies[0].anchor.y < allies[1].anchor.y && allies[1].anchor.y < allies[2].anchor.y)
        assertTrue(allies[0].perspectiveScale < allies[1].perspectiveScale && allies[1].perspectiveScale < allies[2].perspectiveScale)
        assertTrue(allies[0].zOrder < allies[1].zOrder && allies[1].zOrder < allies[2].zOrder)
        assertTrue(enemies[0].anchor.y < enemies[1].anchor.y && enemies[1].anchor.y < enemies[2].anchor.y)

        // All 12 combatant anchors are strictly distinct, grounded within fighting deck, and well-separated
        val all12 = allies + enemies
        assertEquals(12, all12.size)
        all12.forEach { p ->
            assertTrue("Anchor must sit below straight-on horizon (${p.unitId})", p.anchor.y > cam.horizonYPx)
            assertTrue("Foot anchor must stay within ground plane (${p.unitId})", p.footAnchor.y <= cam.groundBottomY + 0.5f)
            assertTrue("Contact shadow ellipse should be flatter than wide (${p.unitId})", p.shadowRadiusX > p.shadowRadiusY * 2.5f)
        }
        for (i in all12.indices) {
            for (j in i + 1 until all12.size) {
                val dist = hypot(all12[i].anchor.x - all12[j].anchor.x, all12[i].anchor.y - all12[j].anchor.y)
                assertTrue(
                    "Slots ${all12[i].unitId} and ${all12[j].unitId} must remain cleanly separated (dist=$dist)",
                    dist > 70f,
                )
            }
        }
    }

    @Test
    fun full6v6ComposeStage_rendersAll12InteractiveHitboxesBelowTopHudAndPreservesSelection() {
        composeRule.mainClock.autoAdvance = false
        val state = full6v6BattleState()
        val selectedEnemies = mutableListOf<Int>()
        val selectedAllies = mutableListOf<Int>()

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(width = 390.dp, height = 420.dp)) {
                    CombatStageCanvas(
                        state = state,
                        onSelectEnemy = { selectedEnemies.add(it) },
                        onSelectAlly = { selectedAllies.add(it) },
                        modifier = Modifier.size(width = 390.dp, height = 420.dp),
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        val allyHudBounds = composeRule.onNodeWithTag("battle_ally_info_bubble").getUnclippedBoundsInRoot()
        val enemyHudBounds = composeRule.onNodeWithTag("battle_enemy_info_bubble").getUnclippedBoundsInRoot()
        val hudBottom = maxOf(allyHudBounds.bottom, enemyHudBounds.bottom)

        // All 6 allies and all 6 enemies are displayed and positioned cleanly below top HUD bar
        for (idx in 0 until TacticalGridEngine.TOTAL_SLOTS) {
            val allyNode = composeRule.onNodeWithTag("stage_ally_target_$idx")
            allyNode.assertIsDisplayed()
            assertTrue("Ally $idx center must sit below top HUD", allyNode.getUnclippedBoundsInRoot().bottom > hudBottom)

            val enemyNode = composeRule.onNodeWithTag("stage_enemy_target_$idx")
            enemyNode.assertIsDisplayed()
            assertTrue("Enemy $idx center must sit below top HUD", enemyNode.getUnclippedBoundsInRoot().bottom > hudBottom)
        }

        // Quick tap on back-row enemy slot 5 selects cleanly without occlusion
        composeRule.onNodeWithTag("stage_enemy_target_5").performTouchInput {
            down(center)
            advanceEventTime(45L)
            up()
        }
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals("Back-row enemy slot 5 must be tap-selectable in 6v6", listOf(5), selectedEnemies)
    }

    @Test
    fun colossalMultiZordAndMegazordFraming_maintainsStraightOnStagePresence() {
        val multiZordState = BattleState(
            mode = BattleMode.MISSION,
            title = "Multi-Zord Clash",
            inZordPhase = true,
            allies = listOf(
                makeUnit("zord_tyrannosaurus", "Tyrannosaurus", true, 0, isZord = true, isGiant = true),
                makeUnit("zord_dragonzord", "Dragonzord", true, 1, isZord = true, isGiant = true),
                makeUnit("zord_tigerzord", "Tigerzord", true, 2, isZord = true, isGiant = true),
            ),
            enemies = listOf(
                makeUnit("giant_goldar", "Giant Goldar", false, 0, isGiant = true, tier = EnemyVisualTier.BOSS),
                makeUnit("giant_scorpina", "Giant Scorpina", false, 1, isGiant = true, tier = EnemyVisualTier.MAJOR_ELITE),
            ),
            activeAllyIndex = 0,
            selectedTargetIndex = 0,
            activeCombo = GameCatalog.fallbackCombo,
        )
        val env = BattlefieldEnvironmentRegistry.STARLIGHT_DUNES
        val cam = BattlefieldCameraAndProjection.computeCamera(1080f, 760f, env, multiZordState, 0.2f, 0f)
        assertTrue(cam.isColossalFraming)
        val baseScale = BattlefieldCameraAndProjection.computeBaseSpriteScale(1080f, 760f, isCrowdedGrid = false)
        val colossalScale = BattlefieldCameraAndProjection.computeColossalSpriteScale(1080f, 760f, isMultiZordGrid = true)
        val zords = BattlefieldCameraAndProjection.projectUnits(multiZordState.allies, true, multiZordState, cam, baseScale, colossalScale)
        val giantEnemies = BattlefieldCameraAndProjection.projectUnits(multiZordState.enemies, false, multiZordState, cam, baseScale, colossalScale)
        assertEquals(3, zords.size)
        assertEquals(2, giantEnemies.size)
        (zords + giantEnemies).forEach { z ->
            assertTrue(z.anchor.y > cam.horizonYPx)
            assertTrue(z.footAnchor.y <= cam.groundBottomY + 0.5f)
        }
        assertTrue("Multi-Zord slots 0 and 1 must be generously separated", hypot(zords[0].anchor.x - zords[1].anchor.x, zords[0].anchor.y - zords[1].anchor.y) > 180f)
        assertTrue("Multi-Zord slots 1 and 2 must be generously separated", hypot(zords[1].anchor.x - zords[2].anchor.x, zords[1].anchor.y - zords[2].anchor.y) > 180f)
        assertTrue("Multi-Zord slots 0 and 2 must be generously separated", hypot(zords[0].anchor.x - zords[2].anchor.x, zords[0].anchor.y - zords[2].anchor.y) > 150f)
        assertTrue("Multi-Zord enemy giants must be generously separated", hypot(giantEnemies[0].anchor.x - giantEnemies[1].anchor.x, giantEnemies[0].anchor.y - giantEnemies[1].anchor.y) > 180f)
        assertTrue("Front Zord vs Front Giant must keep wide center clash lane", giantEnemies[0].anchor.x - zords[0].anchor.x >= 1080f * 0.35f)
    }

    // =========================================================================
    // 2. ORIGINAL HD PIXEL-ART VFX ASSETS, COLOR GRADING & COMPOSITION TESTS
    // =========================================================================

    @Test
    fun pixelVfxAssetLibrary_loadsAll32Original8FrameTransparentHdPixelStrips() {
        assertEquals("Exactly 32 bundled vfx_sheet_*_8f.png assets must be registered", 32, PixelVfxAssetLibrary.GROUP_B_ASSET_KEYS.size)
        PixelVfxAssetLibrary.GROUP_B_ASSET_KEYS.forEach { key ->
            val sheet = PixelVfxAssetLibrary.getSheet(key)
            assertNotNull("Bundled original pixel-art asset '$key' must decode cleanly", sheet)
            sheet!!
            assertEquals("Expected 8 animation frames for $key", 8, sheet.totalFrames)
            assertEquals("Expected 64px frame width for $key", 64, sheet.frameWidth)
            assertEquals("Expected 64px frame height for $key", 64, sheet.frameHeight)
            // Verify transparent corner pixel & crisp non-empty sprite content across the strip
            val frame0 = sheet.getFramePixels(0)
            val cornerAlpha = (frame0[0] ushr 24) and 0xFF
            assertEquals("Asset $key must preserve transparent background corner", 0, cornerAlpha)
            var opaqueCount = 0
            for (f in 0 until sheet.totalFrames) {
                for (px in sheet.getFramePixels(f)) {
                    if (((px ushr 24) and 0xFF) > 20) opaqueCount++
                }
            }
            assertTrue("Asset $key must contain visible pixel-art artwork (found $opaqueCount opaque px)", opaqueCount > 200)
        }
    }

    @Test
    fun nonDestructiveColorGradeAndTransformedBlit_preserveOutlinesTransparencyAndApplyRangerPalette() {
        val sheet = PixelVfxAssetLibrary.getSheet(PixelVfxAssetLibrary.SWORD_SLASH)
        assertNotNull(sheet)
        val buffer = PixelVfxBuffer(180, 180)
        val greenGrade = PixelVfxColorGrade(
            primaryArgb = AndroidColor.argb(255, 16, 210, 95),
            secondaryArgb = AndroidColor.argb(255, 255, 215, 64),
            glowArgb = AndroidColor.argb(255, 255, 255, 255),
            strength = 0.85f,
        )

        // Verify dark ink outline preservation (< 0.14 luminance stays dark)
        val inkOut = greenGrade.gradePixel(AndroidColor.argb(255, 8, 10, 14))
        assertTrue("Dark ink outline must stay dark after grading", AndroidColor.green(inkOut) < 40)
        // Verify alpha transparency preservation
        assertEquals("Transparent pixel must stay transparent", 0, greenGrade.gradePixel(0))
        // Verify midtone pixel remaps toward emerald green primary
        val midOut = greenGrade.gradePixel(AndroidColor.argb(255, 150, 120, 120))
        assertTrue("Midtone should shift strongly toward emerald green", AndroidColor.green(midOut) > AndroidColor.red(midOut))

        val written = sheet!!.blitTransformedCentered(
            buffer = buffer,
            frameIndex = 3,
            centerX = 90f,
            centerY = 90f,
            scaleX = 1.45f,
            scaleY = 1.45f,
            rotationRad = 0.25f,
            alpha = 0.95f,
            colorGrade = greenGrade,
            blend = PixelVfxSpriteBlend.ALPHA,
        )
        assertTrue("Transformed blit must write crisp pixel-art pixels into PixelVfxBuffer", written > 150)
        assertTrue("Buffer must contain opaque rendered pixels", countOpaquePixels(buffer) > 150)
    }

    @Test
    fun mysticForceCastingCircle_rendersBeforeProjectileAndDiffersFromMmprRed() {
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        val mysticInst = manager.triggerById(
            effectId = "vfx_energy_blast_bolt",
            attackerId = "mystic_red",
            targetIds = listOf("putty_0"),
            primaryColor = Color(0xFFE53935),
            secondaryColor = Color(0xFFFFD54F),
        )!!
        val mmprInst = manager.triggerById(
            effectId = "vfx_energy_blast_bolt",
            attackerId = "mmpr_red",
            targetIds = listOf("putty_0"),
            primaryColor = Color(0xFFE53935),
            secondaryColor = Color(0xFFFFD54F),
        )!!

        val mysticResolved = VfxVisualIdentityResolver.resolve(mysticInst.identity)
        val mmprResolved = VfxVisualIdentityResolver.resolve(mmprInst.identity)
        val mysticRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(mysticInst, mysticResolved)
        val mmprRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(mmprInst, mmprResolved)

        assertTrue("Mystic Force ranged/spell attack must include arcane casting circle", mysticRecipe.hasMysticCastingCircle)
        assertFalse("MMPR Red ranged attack must NOT get Mystic Force casting circle", mmprRecipe.hasMysticCastingCircle)
        assertTrue("Mystic Force recipe must include behind-unit casting ring", mysticRecipe.hasBackgroundLayers)
        assertNotEquals("Mystic Force and MMPR Red must produce distinct composition recipe IDs", mysticRecipe.recipeId, mmprRecipe.recipeId)

        // Render Mystic Force at preparation (p = 0.18f) BEFORE projectile impact — verify pixels at caster feet & weapon tip!
        val anchors = mapOf(
            "mystic_red" to Offset(120f, 220f),
            "putty_0" to Offset(360f, 220f),
        )
        val bmp = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp.asImageBitmap())
        val drawScope = CanvasDrawScope()
        val prepInst = mysticInst.copy(elapsedMs = (mysticInst.durationMs * 0.18f).toLong())

        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
            with(HdPixelVfxCanvasRenderer) {
                drawBackgroundVfxPass(
                    instances = listOf(prepInst),
                    quality = VfxQualityPreset.HIGH,
                    resolveAnchor = { anchors[it] },
                    stageCenter = Offset(240f, 220f),
                    metrics = VfxStageMetrics(baseUnitSpanPx = 120f),
                )
                drawForegroundVfxPass(
                    instances = listOf(prepInst),
                    quality = VfxQualityPreset.HIGH,
                    resolveAnchor = { anchors[it] },
                    stageCenter = Offset(240f, 220f),
                    metrics = VfxStageMetrics(baseUnitSpanPx = 120f),
                )
            }
        }

        assertEquals("Legacy direct PNG spriteSheetDrawsLastFrame must stay 0", 0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
        assertTrue("Mystic casting circle must draw original asset layers in background pass", HdPixelVfxCanvasRenderer.assetCompositeBackgroundDrawsLastFrame > 0)
        assertTrue("Mystic casting circle must draw original asset layers in foreground pass", HdPixelVfxCanvasRenderer.assetCompositeForegroundDrawsLastFrame > 0)

        val bgBuf = HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(480, 320)
        val fgBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)
        val bgCasterPx = countPixelsInRect(bgBuf, 40, 170, 200, 300)
        val fgWeaponTipPx = countPixelsInRect(fgBuf, 80, 140, 220, 280)
        assertTrue("Background casting ring must render crisp pixels around caster feet ($bgCasterPx)", bgCasterPx > 120)
        assertTrue("Foreground weapon-tip casting seal must render before projectile launch ($fgWeaponTipPx)", fgWeaponTipPx > 120)

        bmp.recycle()
    }

    @Test
    fun mysticForceRedBattlizer_escalatesOverBaseMysticRedWhilePreservingAttackIdentity() {
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        val baseMystic = manager.triggerById(
            effectId = "vfx_elem_fire",
            attackerId = "mystic_red",
            targetIds = listOf("goldar_4"),
            suitFormId = null,
        )!!
        val battlizerMystic = manager.triggerById(
            effectId = "vfx_elem_fire",
            attackerId = "mystic_red",
            targetIds = listOf("goldar_4"),
            suitFormId = "suit_mystic_red_battlizer",
        )!!

        val baseResolved = VfxVisualIdentityResolver.resolve(baseMystic.identity)
        val battResolved = VfxVisualIdentityResolver.resolve(battlizerMystic.identity)
        val baseRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(baseMystic, baseResolved)
        val battRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(battlizerMystic, battResolved)

        assertEquals(VfxFormTier.BASE, baseRecipe.formTier)
        assertEquals(VfxFormTier.BATTLIZER, battRecipe.formTier)
        assertEquals("battlizer_mystic_red_phoenix", battResolved.motifStyle)
        assertTrue("Battlizer scale must exceed base Mystic Force Red", battResolved.scaleMultiplier > baseResolved.scaleMultiplier)
        assertTrue("Battlizer must preserve Mystic Force casting circle identity", battRecipe.hasMysticCastingCircle)
        assertTrue("Battlizer must add escalated Phoenix aura + impact layers", battRecipe.layers.size > baseRecipe.layers.size)
        assertTrue("Battlizer must trigger flash cue", battRecipe.includeSpriteFlashCue)

        // Render both at impact peak (p = 0.62f) and confirm Battlizer produces richer dual-pass coverage
        val anchors = mapOf("mystic_red" to Offset(120f, 220f), "goldar_4" to Offset(360f, 220f))
        val bmp = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp.asImageBitmap())
        val drawScope = CanvasDrawScope()

        fun renderAndMeasure(inst: com.example.combat.vfx.ActiveVfxInstance): Pair<Int, Int> {
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val mid = inst.copy(elapsedMs = (inst.durationMs * 0.62f).toLong())
            drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
                with(HdPixelVfxCanvasRenderer) {
                    drawBackgroundVfxPass(listOf(mid), VfxQualityPreset.HIGH, { anchors[it] }, Offset(240f, 220f), VfxStageMetrics(120f))
                    drawForegroundVfxPass(listOf(mid), VfxQualityPreset.HIGH, { anchors[it] }, Offset(240f, 220f), metrics = VfxStageMetrics(120f))
                }
            }
            val bgPx = countOpaquePixels(HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(480, 320))
            val fgPx = countOpaquePixels(HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320))
            return bgPx to fgPx
        }

        val (baseBgPx, baseFgPx) = renderAndMeasure(baseMystic)
        val (battBgPx, battFgPx) = renderAndMeasure(battlizerMystic)
        assertTrue("Battlizer must produce richer behind-unit Phoenix flame aura (batt=$battBgPx vs base=$baseBgPx)", battBgPx > baseBgPx)
        assertTrue("Battlizer must produce richer foreground fiery impact coverage (batt=$battFgPx vs base=$baseFgPx)", battFgPx > baseFgPx)
        bmp.recycle()
    }

    @Test
    fun transformationsShieldsAndMultiTargetChoreography_renderDualPassAndCleanUpWithZeroLeaks() {
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        val anchors = mapOf(
            "mystic_red" to Offset(120f, 220f),
            "putty_0" to Offset(330f, 180f),
            "putty_1" to Offset(360f, 220f),
            "putty_2" to Offset(390f, 260f),
        )
        val bmp = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp.asImageBitmap())
        val drawScope = CanvasDrawScope()

        // 1. Mode Change / Transformation Pillar (Sprite Fusion power-up + holy-light + morph_grid_8f)
        val transformInst = manager.triggerById(
            effectId = "vfx_summon_power_activation",
            attackerId = "mystic_red",
            targetIds = listOf("mystic_red"),
            suitFormId = "suit_mystic_red_battlizer",
            vfxKind = VfxKind.MODE_CHANGE,
        )!!
        val transformRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(
            transformInst,
            VfxVisualIdentityResolver.resolve(transformInst.identity),
        )
        assertTrue(transformRecipe.includeSpriteFusionPowerUp)
        assertTrue(transformRecipe.includeSpriteFusionHolyLight)
        assertTrue(transformRecipe.hasBackgroundLayers && transformRecipe.hasForegroundLayers)

        // 2. Defensive Shield (Sprite Fusion split back+front hex dome + shield_dome_8f)
        val shieldInst = manager.triggerById(
            effectId = "vfx_def_energy_shield",
            attackerId = "mystic_red",
            targetIds = listOf("mystic_red"),
        )!!
        val shieldRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(
            shieldInst,
            VfxVisualIdentityResolver.resolve(shieldInst.identity),
        )
        assertTrue(shieldRecipe.includeSpriteFusionShieldDome)
        assertTrue(shieldRecipe.hasBackgroundLayers && shieldRecipe.hasForegroundLayers)

        // 3. Multi-Target Elemental AoE across 3 enemies
        val aoeInst = manager.dispatch(
            CombatVfxEvent(
                eventId = 777L,
                eventType = CombatVfxEventType.ATTACK_CONNECTED,
                attackerId = "mystic_red",
                targetIds = listOf("putty_0", "putty_1", "putty_2"),
                primaryColor = Color(0xFFFF4500),
                secondaryColor = Color(0xFFFFD54F),
                vfxKind = VfxKind.SPECIAL,
                abilityName = "Phoenix Inferno Wave",
                isTeamScope = true,
                suitFormId = "suit_mystic_red_battlizer",
            ),
        ).first()

        val activeAtMid = listOf(
            transformInst.copy(elapsedMs = (transformInst.durationMs * 0.40f).toLong()),
            shieldInst.copy(elapsedMs = (shieldInst.durationMs * 0.45f).toLong()),
            aoeInst.copy(elapsedMs = (aoeInst.durationMs * 0.58f).toLong()),
        )

        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
            with(HdPixelVfxCanvasRenderer) {
                drawBackgroundVfxPass(activeAtMid, VfxQualityPreset.HIGH, { anchors[it] }, Offset(240f, 220f), VfxStageMetrics(120f))
                drawForegroundVfxPass(activeAtMid, VfxQualityPreset.HIGH, { anchors[it] }, Offset(240f, 220f), metrics = VfxStageMetrics(120f))
            }
        }
        assertTrue("Background dual-pass composite draws must execute", HdPixelVfxCanvasRenderer.assetCompositeBackgroundDrawsLastFrame > 0)
        assertTrue("Foreground dual-pass composite draws must execute", HdPixelVfxCanvasRenderer.assetCompositeForegroundDrawsLastFrame > 0)
        assertTrue("Background pixel buffer must have rendered pixels", countOpaquePixels(HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(480, 320)) > 200)
        assertTrue("Foreground pixel buffer must have rendered pixels", countOpaquePixels(HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)) > 200)
        assertTrue("Persistent background asset keys should track active composites", HdPixelVfxCanvasRenderer.activePersistentAssetBackgroundKeysForTest().any { it.contains(":ASSET_BG:") })
        assertTrue("Persistent foreground asset keys should track active composites", HdPixelVfxCanvasRenderer.activePersistentAssetForegroundKeysForTest().any { it.contains(":ASSET_FG:") })

        // Empty frame immediately cleans up all composite instances & buffers with zero leaks
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(480f, 320f)) {
            with(HdPixelVfxCanvasRenderer) {
                drawBackgroundVfxPass(emptyList(), VfxQualityPreset.HIGH, { anchors[it] }, Offset(240f, 220f), VfxStageMetrics(120f))
                drawForegroundVfxPass(emptyList(), VfxQualityPreset.HIGH, { anchors[it] }, Offset(240f, 220f), metrics = VfxStageMetrics(120f))
            }
        }
        assertTrue("Empty frame must clear all background pilot keys", HdPixelVfxCanvasRenderer.activePersistentBackgroundKeysForTest().isEmpty())
        assertTrue("Empty frame must clear all background asset keys", HdPixelVfxCanvasRenderer.activePersistentAssetBackgroundKeysForTest().isEmpty())
        assertTrue("Empty frame must clear all foreground pilot keys", HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().isEmpty())
        assertTrue("Empty frame must clear all foreground asset keys", HdPixelVfxCanvasRenderer.activePersistentAssetForegroundKeysForTest().isEmpty())
        assertEquals("Empty frame must zero background buffer", 0, countOpaquePixels(HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(480, 320)))
        assertEquals("Empty frame must zero foreground buffer", 0, countOpaquePixels(HdPixelVfxCanvasRenderer.getForegroundBufferForTest(480, 320)))

        bmp.recycle()
    }

    @Test
    fun all42VfxRenderPatterns_resolveNonEmptyOriginalAssetCompositionRecipes() {
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        val coveredPatterns = mutableSetOf<VfxRenderPattern>()
        val specs = com.example.combat.vfx.CombatVfxRegistry.allSpecs()
        specs.forEach { spec ->
            if (coveredPatterns.add(spec.pattern)) {
                val inst = manager.triggerById(spec.id, "mmpr_red", listOf("putty_0"))!!
                val resolved = VfxVisualIdentityResolver.resolve(inst.identity)
                val recipe = PixelVfxAssetCompositionResolver.resolveRecipe(inst, resolved)
                assertTrue(
                    "Pattern ${spec.pattern} must resolve at least one original-asset or Sprite Fusion layer",
                    recipe.hasBackgroundLayers || recipe.hasForegroundLayers,
                )
                recipe.layers.forEach { layer ->
                    assertNotNull(
                        "Recipe layer asset '${layer.assetKey}' for ${spec.pattern} must exist in PixelVfxAssetLibrary",
                        PixelVfxAssetLibrary.getSheet(layer.assetKey),
                    )
                }
                manager.clearAll()
            }
        }
        assertEquals("All 42 VfxRenderPattern entries must have verified asset composition recipes", 42, coveredPatterns.size)
    }

    @Test
    fun inventoryAuditHonestyCheck_confirms15SeasonsAndVerifiedTimeForceClockAssets() {
        assertEquals("Repo contains 15 RangerSeason entries including TIME_FORCE", 15, RangerSeason.entries.size)
        assertTrue(
            "TIME_FORCE enum entry must exist",
            RangerSeason.entries.any { it == RangerSeason.TIME_FORCE },
        )
        assertTrue(
            "Verified Time Force clock & chrono VFX asset keys must exist in PixelVfxAssetLibrary",
            PixelVfxAssetLibrary.ALL_ASSET_KEYS.containsAll(
                listOf(
                    PixelVfxAssetLibrary.TF_CHRONO_SCAN,
                    PixelVfxAssetLibrary.TF_CLOCK_STRIKE,
                    PixelVfxAssetLibrary.TF_SABER_SLASH,
                    PixelVfxAssetLibrary.TF_VECTOR_BLAST,
                ),
            ),
        )
        assertEquals(14, PixelVfxAssetLibrary.GROUP_D_ASSET_KEYS.size)
        assertEquals(15, PixelVfxAssetLibrary.ALPHA_EFFECT_ASSET_KEYS.size)
        assertTrue(
            "All 14 Group D and 15 Alpha/Opaque Effect VFX sheets must be registered in PixelVfxAssetLibrary",
            PixelVfxAssetLibrary.ALL_ASSET_KEYS.containsAll(
                PixelVfxAssetLibrary.GROUP_D_ASSET_KEYS + PixelVfxAssetLibrary.ALPHA_EFFECT_ASSET_KEYS,
            ),
        )
    }
}
