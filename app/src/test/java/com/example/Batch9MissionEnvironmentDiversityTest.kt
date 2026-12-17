package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.combat.battlefield.AtmosphereParticleKind
import com.example.combat.battlefield.BattlefieldCameraAndProjection
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.combat.battlefield.DimensionalBattlefieldCanvas
import com.example.combat.battlefield.living.DestructionState
import com.example.combat.battlefield.living.EnvObjectCategory
import com.example.combat.battlefield.living.EnvStagePlacement
import com.example.combat.battlefield.living.LivingEnvObjectState
import com.example.combat.battlefield.living.LivingEnvironmentController
import com.example.combat.battlefield.living.LivingEnvironmentProfileRegistry
import com.example.combat.battlefield.living.LivingEnvironmentRenderer
import com.example.combat.battlefield.living.LivingEnvironmentRuntimeState
import com.example.combat.vfx.pixel.PixelVfxLayer
import com.example.model.BattleTowerId
import com.example.model.ConduitFlowKind
import com.example.model.ConduitLinkDef
import com.example.model.EarthPrimeActThreeCatalog
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.EndlessArenaKind
import com.example.model.GameCatalog
import com.example.model.PhysicalBattlefieldObject
import com.example.model.PhysicalEnvDepthLayer
import com.example.model.PhysicalEnvMounting
import com.example.model.PhysicalMachineryArchetype
import com.example.model.PhysicalObjectAnimState
import com.example.model.PhysicalObjectBindingKind
import com.example.model.PhysicalRoomStageLayout
import com.example.model.SpecialCampaignCatalog
import com.example.model.SpecialOpsCatalog
import com.example.model.SpecialOpsDifficulty
import com.example.model.ZeoSignatureMechanic
import com.example.ui.components.MachineMoonBasePhysicalEnvRenderer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Batch9MissionEnvironmentDiversityTest {

    private fun sampleBattleState(
        mode: BattleMode = BattleMode.MISSION,
        title: String = "Batch 9 Stage",
        customBackdropResId: Int? = null,
        environmentCue: String? = null,
        towerId: BattleTowerId? = null,
        endlessArenaKind: EndlessArenaKind? = null,
        dungeonFloorNumber: Int = 1,
        inZordPhase: Boolean = false,
    ): BattleState {
        val ally = CombatUnit(
            id = "ally_1",
            name = "Dairanger Red",
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = 1000,
            maxHp = 1000,
            ep = 50,
            maxEp = 100,
            atk = 150,
            def = 70,
            spd = 100,
            primaryColor = Color(0xFFDC2626),
            accentColor = Color(0xFFFACC15),
            gridSlot = 0,
        )
        val enemy = CombatUnit(
            id = "enemy_1",
            name = "Rift Vanguard",
            isAlly = false,
            isZord = false,
            isGiant = false,
            hp = 1000,
            maxHp = 1000,
            ep = 20,
            maxEp = 100,
            atk = 120,
            def = 60,
            spd = 90,
            primaryColor = Color(0xFF64748B),
            accentColor = Color(0xFF94A3B8),
            gridSlot = 0,
        )
        return BattleState(
            mode = mode,
            title = title,
            inZordPhase = inZordPhase,
            allies = listOf(ally),
            enemies = listOf(enemy),
            activeAllyIndex = 0,
            selectedTargetIndex = 0,
            activeCombo = GameCatalog.fallbackCombo,
            customBackdropResId = customBackdropResId,
            environmentCue = environmentCue,
            towerId = towerId,
            endlessArenaKind = endlessArenaKind,
            dungeonFloorNumber = dungeonFloorNumber,
        )
    }

    private fun countNonTransparentPixels(bitmap: Bitmap, left: Int, top: Int, right: Int, bottom: Int): Int {
        val x0 = left.coerceIn(0, bitmap.width - 1)
        val x1 = right.coerceIn(0, bitmap.width - 1)
        val y0 = top.coerceIn(0, bitmap.height - 1)
        val y1 = bottom.coerceIn(0, bitmap.height - 1)
        var count = 0
        for (y in y0..y1) {
            for (x in x0..x1) {
                if (((bitmap.getPixel(x, y) ushr 24) and 0xFF) > 10) count++
            }
        }
        return count
    }

    private fun averageLuminance(bitmap: Bitmap, left: Int, top: Int, right: Int, bottom: Int): Double {
        val x0 = left.coerceIn(0, bitmap.width - 1)
        val x1 = right.coerceIn(0, bitmap.width - 1)
        val y0 = top.coerceIn(0, bitmap.height - 1)
        val y1 = bottom.coerceIn(0, bitmap.height - 1)
        var sum = 0.0
        var n = 0
        for (y in y0..y1) {
            for (x in x0..x1) {
                val px = bitmap.getPixel(x, y)
                val r = (px ushr 16) and 0xFF
                val g = (px ushr 8) and 0xFF
                val b = px and 0xFF
                sum += 0.2126 * r + 0.7152 * g + 0.0722 * b
                n++
            }
        }
        return if (n == 0) 0.0 else sum / n
    }

    private fun pixelDiffCount(a: Bitmap, b: Bitmap, left: Int, top: Int, right: Int, bottom: Int): Int {
        var diffs = 0
        for (y in top..bottom) {
            for (x in left..right) {
                if (a.getPixel(x, y) != b.getPixel(x, y)) diffs++
            }
        }
        return diffs
    }

    // =========================================================================
    // 1. ENVIRONMENT-TO-MISSION ASSET ASSIGNMENTS & BACKDROP DIVERSITY
    // =========================================================================

    @Test
    fun registry_all25EnvironmentsHaveValidDecodableDrawablesAnd21DistinctPrimaryBackdrops() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val all = BattlefieldEnvironmentRegistry.allEnvironments
        assertEquals("Expected 25 total registered environments", 25, all.size)
        assertEquals("Expected 25 matching living environment profiles", 25, LivingEnvironmentProfileRegistry.allProfiles.size)

        val uniqueDrawables = all.map { it.backdropResId }.distinct()
        assertEquals("Expected 21 unique primary backdrop drawables across 25 environments", 21, uniqueDrawables.size)

        // Verify the 3 newly registered Batch 9 primary environments exist & decode cleanly
        assertEquals(R.drawable.img_bg_cutscene_earth_prime_ruins, BattlefieldEnvironmentRegistry.EARTH_PRIME_RUINS.backdropResId)
        assertEquals(R.drawable.img_bg_cutscene_resistance_warehouse, BattlefieldEnvironmentRegistry.RESISTANCE_WAREHOUSE.backdropResId)
        assertEquals(R.drawable.img_terra_venture_exterior, BattlefieldEnvironmentRegistry.TERRA_VENTURE_ORBIT.backdropResId)
        assertEquals(AtmosphereParticleKind.ASH_SMOKE, BattlefieldEnvironmentRegistry.EARTH_PRIME_RUINS.atmosphereKind)
        assertEquals(AtmosphereParticleKind.COASTAL_RAIN, BattlefieldEnvironmentRegistry.COASTAL_WIND_CLIFFS.atmosphereKind)
        assertTrue(BattlefieldEnvironmentRegistry.TERRA_VENTURE_ORBIT.isZeroGravitySpaceOrSky)

        // Verify every single registered backdrop drawable actually exists and decodes cleanly
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        uniqueDrawables.forEach { resId ->
            BitmapFactory.decodeResource(context.resources, resId, opts)
            assertTrue("Drawable $resId must decode with positive dimensions", opts.outWidth > 0 && opts.outHeight > 0)
        }
    }

    @Test
    fun campaignActsOneThroughThree_assignAuthenticDiverseBackdropsWithoutGenericFallback() {
        val act1 = EarthPrimeCampaignCatalog.act1Missions
        val act2 = EarthPrimeCampaignCatalog.act2Missions
        val act3 = EarthPrimeActThreeCatalog.missions

        assertEquals(9, act1.size)
        assertEquals(11, act2.size)
        assertTrue(act3.size >= 8)

        // Every Act I, II, and III mission must define an explicit customBackdropResId
        (act1 + act2 + act3).forEach { mission ->
            val resId = mission.customBackdropResId
            assertNotNull("Mission ${mission.id} must define an explicit customBackdropResId", resId)
            val resolved = BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(
                    mode = BattleMode.MISSION,
                    title = mission.title,
                    customBackdropResId = resId,
                    environmentCue = mission.environmentCue,
                ),
            )
            assertEquals(
                "Mission ${mission.id} resolved environment backdrop must match its assigned backdrop",
                resId,
                resolved.backdropResId,
            )
        }

        // Act I: devastated Earth Prime ruins + Dropship highway + burning foundry runway
        val act1EnvIds = act1.map {
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(title = it.title, customBackdropResId = it.customBackdropResId, environmentCue = it.environmentCue),
            ).id
        }.toSet()
        assertTrue("Act I should feature EARTH_PRIME_RUINS", BattlefieldEnvironmentRegistry.EARTH_PRIME_RUINS.id in act1EnvIds)
        assertTrue("Act I should span at least 3 distinct locations", act1EnvIds.size >= 3)

        // Act II: Resistance Warehouse + Evacuation Corridor + Ruins + Cityscape + Starlight Launch Pad
        val act2EnvIds = act2.map {
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(title = it.title, customBackdropResId = it.customBackdropResId, environmentCue = it.environmentCue),
            ).id
        }.toSet()
        assertTrue("Act II should feature RESISTANCE_WAREHOUSE", BattlefieldEnvironmentRegistry.RESISTANCE_WAREHOUSE.id in act2EnvIds)
        assertTrue("Act II should span at least 5 distinct locations", act2EnvIds.size >= 5)

        // Act II Mission 2-7 must carry Lights of Orion cue and Act I M7/M8 must carry Earth Prime Portal Surge
        assertEquals("ACT2_LIGHTS_OF_ORION", act2.first { it.id == EarthPrimeCampaignCatalog.ACT_2_M7 }.environmentCue)
        assertEquals("EARTH_PRIME_PORTAL_SURGE", act1.first { it.id == EarthPrimeCampaignCatalog.ACT_1_M7 }.environmentCue)
        assertEquals("EARTH_PRIME_PORTAL_SURGE", act1.first { it.id == EarthPrimeCampaignCatalog.ACT_1_M8 }.environmentCue)

        // Across Acts I–III combined, at least 8 distinct environments are experienced
        val allCampaignEnvIds = (act1 + act2 + act3).map {
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(title = it.title, customBackdropResId = it.customBackdropResId, environmentCue = it.environmentCue),
            ).id
        }.toSet()
        assertTrue("Campaign Acts I-III should span >= 8 distinct environments (was ${allCampaignEnvIds.size})", allCampaignEnvIds.size >= 8)
    }

    @Test
    fun specialOpsEventsAndTowers_achieveRichEnvironmentDiversityAndPreserveApexZedd() {
        // 1. All 18 rotating Special Ops + 3 Standard Arena tiers have explicit backdrops across >= 11 distinct environments
        val rotating = SpecialOpsCatalog.allRotatingOperations
        assertEquals(18, rotating.size)
        val rotatingEnvIds = rotating.map { op ->
            assertNotNull("Special Op ${op.id} must define customBackdropResId", op.customBackdropResId)
            val mission = SpecialOpsCatalog.buildPlayableMission(op, SpecialOpsDifficulty.entries.first())
            assertEquals("buildPlayableMission must propagate customBackdropResId", op.customBackdropResId, mission.customBackdropResId)
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(
                    mode = BattleMode.SPECIAL_OPS,
                    title = op.title,
                    customBackdropResId = op.customBackdropResId,
                    environmentCue = op.environmentCue,
                ),
            ).id
        }
        assertTrue(
            "18 rotating Special Ops should span >= 11 distinct environments (was ${rotatingEnvIds.distinct().size})",
            rotatingEnvIds.distinct().size >= 11,
        )

        // Standard Arena tiers have 3 distinct arenas
        val standardArenaEnvIds = SpecialOpsCatalog.standardArenaOperations.map { op ->
            assertNotNull("Standard Arena ${op.id} must define customBackdropResId", op.customBackdropResId)
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.SPECIAL_OPS, title = op.title, customBackdropResId = op.customBackdropResId),
            ).id
        }.distinct()
        assertEquals("3 Standard Arena tiers should map to 3 distinct arenas", 3, standardArenaEnvIds.size)

        // Apex Arena Solo preserves Lord Zedd Citadel
        val apexEnv = BattlefieldEnvironmentRegistry.resolveForBattleState(
            sampleBattleState(mode = BattleMode.SPECIAL_OPS, title = "Apex Solo", endlessArenaKind = EndlessArenaKind.SOLO),
        )
        assertEquals(BattlefieldEnvironmentRegistry.TOWER_EXPERT_ZEDD_CITADEL, apexEnv)

        // 2. All 5 Character Events + 5 Zord Events + 5 Shard Farm stages define explicit backdrops spanning >= 10 environments
        val allEventMissions = SpecialCampaignCatalog.eventCampaigns.flatMap { it.chapter.missions } +
            SpecialCampaignCatalog.zordEventCampaigns.flatMap { it.chapter.missions + it.shardFarmMission }
        assertTrue("Expected at least 35 event missions", allEventMissions.size >= 35)
        val eventEnvIds = allEventMissions.map { m ->
            assertNotNull("Event mission ${m.id} must assign customBackdropResId", m.customBackdropResId)
            val def = m.toMissionDef()
            assertEquals("toMissionDef must propagate customBackdropResId", m.customBackdropResId, def.customBackdropResId)
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.MISSION, title = m.title, customBackdropResId = m.customBackdropResId, environmentCue = m.environmentCue),
            ).id
        }.distinct()
        assertTrue("Events should span >= 10 distinct environments (was ${eventEnvIds.size})", eventEnvIds.size >= 10)

        // 3. All 8 Battle Towers map to 8 distinct environments!
        val towerEnvs = BattleTowerId.entries.associateWith { tid ->
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.BATTLE_TOWER, title = tid.name, towerId = tid),
            ).id
        }
        assertEquals("All ${BattleTowerId.entries.size} Battle Towers must resolve to distinct environments", BattleTowerId.entries.size, towerEnvs.values.distinct().size)
        assertEquals(BattlefieldEnvironmentRegistry.TOWER_STANDARD_SPIRE.id, towerEnvs[BattleTowerId.STANDARD])
        assertEquals(BattlefieldEnvironmentRegistry.TOWER_ADVANCED_ABYSS.id, towerEnvs[BattleTowerId.ADVANCED])
        assertEquals(BattlefieldEnvironmentRegistry.TOWER_EXPERT_ZEDD_CITADEL.id, towerEnvs[BattleTowerId.EXPERT_LORD_ZEDD])
        assertEquals(BattlefieldEnvironmentRegistry.STARLIGHT_DUNES.id, towerEnvs[BattleTowerId.GALAXY_STRATOFORCE])
        assertEquals(BattlefieldEnvironmentRegistry.ACT3_DEEP_SPACE_TRANSIT.id, towerEnvs[BattleTowerId.ASTRO_SPACE_SPIRE])

        // 4. Machine Moon Base Floors 1–6 resolve to 6 distinct environments
        val dungeonFloorEnvs = (1..6).map { floor ->
            val rawBackdrop = if (floor % 2 == 1 && floor < 6) R.drawable.img_dungeon_moon_foundry else R.drawable.img_dungeon_moon_throne_sanctum
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.GRID_DUNGEON, title = "Moon Floor $floor", customBackdropResId = rawBackdrop, dungeonFloorNumber = floor),
            ).id
        }
        assertEquals("All 6 Machine Moon Base floors must resolve to 6 distinct environments", 6, dungeonFloorEnvs.distinct().size)
    }

    // =========================================================================
    // 2. VFX LAYER ORDERING, DEPTH DISTINCTNESS & PERIPHERAL FRAMING CLEARANCE
    // =========================================================================

    @Test
    fun vfxLayerOrder_andMoonBaseFloors2To5DistinctArchitecturalMidgrounds() {
        // Strict 9-layer PixelVfxLayer order must remain untouched
        assertEquals(
            listOf(
                PixelVfxLayer.BACKGROUND_FLOOR,
                PixelVfxLayer.BEHIND_UNIT,
                PixelVfxLayer.CHARACTER_ATTACHED,
                PixelVfxLayer.ATTACK_PATTERN,
                PixelVfxLayer.PROJECTILE_BEAM,
                PixelVfxLayer.IMPACT_FLASH,
                PixelVfxLayer.FOREGROUND_PARTICLES,
                PixelVfxLayer.CINEMATIC_OVERLAY,
                PixelVfxLayer.LIGHTING_ATMOSPHERE,
            ),
            PixelVfxLayer.entries,
        )

        // Render Machine Moon Base Floors 2–5 onto offscreen bitmaps and verify every pair differs substantially
        val moonFloors = listOf(
            BattlefieldEnvironmentRegistry.MOON_F2_POWER_WORKSHOP,
            BattlefieldEnvironmentRegistry.MOON_F3_TARGETING_GALLERY,
            BattlefieldEnvironmentRegistry.MOON_F4_VOLTAGE_ARENA,
            BattlefieldEnvironmentRegistry.MOON_F5_OPTICAL_SPIRE,
        )
        val drawScope = CanvasDrawScope()
        val bitmaps = moonFloors.map { env ->
            val bmp = Bitmap.createBitmap(360, 240, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp.asImageBitmap())
            val state = sampleBattleState(mode = BattleMode.GRID_DUNGEON, title = env.displayName, customBackdropResId = env.backdropResId)
            val cam = BattlefieldCameraAndProjection.computeCamera(360f, 240f, env, state, 0.4f, 0f)
            drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(360f, 240f)) {
                with(DimensionalBattlefieldCanvas) {
                    drawBackdropMidgroundAndGroundLayers(
                        environment = env,
                        camera = cam,
                        state = state,
                        allyPlacements = emptyList(),
                        enemyPlacements = emptyList(),
                        baseSpriteScale = 1f,
                        animPhase = 0.4f,
                        stageClockSec = 3.2f,
                        vfxProgress = 0f,
                    )
                }
            }
            bmp
        }
        for (i in bitmaps.indices) {
            for (j in i + 1 until bitmaps.size) {
                val diffs = pixelDiffCount(bitmaps[i], bitmaps[j], 0, 20, 359, 150)
                assertTrue(
                    "Moon Base ${moonFloors[i].id} and ${moonFloors[j].id} must render distinct midground architecture (diffs=$diffs)",
                    diffs > 500,
                )
            }
        }
        bitmaps.forEach { it.recycle() }
    }

    // =========================================================================
    // 3. PHYSICAL ENVIRONMENTAL INTERACTABLES (LIVING ENV + MACHINE MOON BASE)
    // =========================================================================

    @Test
    fun livingEnvObjectRenderer_allSixCategoriesRenderDistinctGroundedPhysicalHardware() {
        val drawScope = CanvasDrawScope()
        val env = BattlefieldEnvironmentRegistry.RESISTANCE_WAREHOUSE
        val stageW = 360
        val stageH = 240
        val bitmapsByCategory = EnvObjectCategory.entries.associateWith { category ->
            val bmp = Bitmap.createBitmap(stageW, stageH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp.asImageBitmap())
            val obj = LivingEnvObjectState(
                defId = "obj_${category.name}",
                environmentId = env.id,
                displayName = category.name,
                category = category,
                placement = EnvStagePlacement(
                    slotKey = "test_${category.name}",
                    xFraction = 0.5f,
                    yFraction = 0.65f,
                    renderLayer = 3,
                ),
                accentColor = Color(0xFF38BDF8),
                destructionState = DestructionState.INTACT,
                isActivated = false,
                isSecurityFieldActive = category == EnvObjectCategory.FORCE_FIELD_SECURITY,
            )
            val controller = LivingEnvironmentController(env.id)
            val runtime = LivingEnvironmentRuntimeState(
                environmentId = env.id,
                objects = listOf(obj),
                hazards = emptyList(),
            )
            val cam = BattlefieldCameraAndProjection.computeCamera(stageW.toFloat(), stageH.toFloat(), env, sampleBattleState(), 0f, 0f)
            drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(stageW.toFloat(), stageH.toFloat())) {
                with(LivingEnvironmentRenderer) {
                    drawLivingObjectsAndHazardsLayer(
                        controller = controller,
                        runtimeState = runtime,
                        camera = cam,
                        eligibleRangerObjectIds = emptySet(),
                    )
                }
            }
            val drawnPixels = countNonTransparentPixels(bmp, 0, 0, stageW - 1, stageH - 1)
            assertTrue("Category $category must render substantial physical hardware pixels (got $drawnPixels)", drawnPixels > 300)
            bmp
        }

        // Every category must be visually distinct from every other category (not a shared generic box)
        val cats = EnvObjectCategory.entries
        for (i in cats.indices) {
            for (j in i + 1 until cats.size) {
                val diffs = pixelDiffCount(bitmapsByCategory.getValue(cats[i]), bitmapsByCategory.getValue(cats[j]), 0, 0, stageW - 1, stageH - 1)
                assertTrue(
                    "Living env categories ${cats[i]} and ${cats[j]} must look physically distinct (diffs=$diffs)",
                    diffs > 80,
                )
            }
        }
        bitmapsByCategory.values.forEach { it.recycle() }
    }

    @Test
    fun machineMoonBasePhysicalEnvRenderer_furnaceGlowsOnlyWhenPowered_andConcealedPanelStaysFlushUntilDiscovered() {
        val drawScope = CanvasDrawScope()
        val rect = Rect(30f, 30f, 110f, 110f)

        fun renderObj(obj: PhysicalBattlefieldObject): Bitmap {
            val bmp = Bitmap.createBitmap(140, 140, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp.asImageBitmap())
            drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(140f, 140f)) {
                with(MachineMoonBasePhysicalEnvRenderer) {
                    drawSinglePhysicalObject(obj = obj, bounds = rect, animClockSec = 1.5f)
                }
            }
            return bmp
        }

        val coldFurnace = PhysicalBattlefieldObject(
            id = "f_cold",
            bindingKey = "furnace",
            bindingKind = PhysicalObjectBindingKind.EXPLORATION_OBJECT,
            roomId = "f1_r1",
            floorIndex = 1,
            displayName = "Foundry Furnace",
            sceneryLabel = "Cold Furnace",
            archetype = PhysicalMachineryArchetype.INDUSTRIAL_FURNACE,
            mounting = PhysicalEnvMounting.WALL_RECESSED,
            depthLayer = PhysicalEnvDepthLayer.MID_MACHINERY,
            stageX = 0.5f,
            stageY = 0.5f,
            widthFraction = 0.25f,
            heightFraction = 0.25f,
            animState = PhysicalObjectAnimState.IDLE,
        )
        val litFurnace = coldFurnace.copy(id = "f_lit", animState = PhysicalObjectAnimState.FURNACE_IGNITED)
        val coldBmp = renderObj(coldFurnace)
        val litBmp = renderObj(litFurnace)
        val coldLum = averageLuminance(coldBmp, 44, 52, 96, 96)
        val litLum = averageLuminance(litBmp, 44, 52, 96, 96)
        val coldAllNonTrans = countNonTransparentPixels(coldBmp, 0, 0, 139, 139)
        val litAllNonTrans = countNonTransparentPixels(litBmp, 0, 0, 139, 139)
        assertTrue("Powered/ignited furnace hearth ($litLum, nonTrans=$litAllNonTrans) must be dramatically brighter than unpowered furnace ($coldLum, nonTrans=$coldAllNonTrans)", litLum > coldLum + 45.0)
        coldBmp.recycle()
        litBmp.recycle()

        // Concealed panel: unlit/flush pre-discovery vs open recessed lever post-discovery
        val hiddenPanel = coldFurnace.copy(
            id = "p_hidden",
            archetype = PhysicalMachineryArchetype.CONCEALED_PANEL,
            mounting = PhysicalEnvMounting.CONCEALED_PANEL,
            isHiddenUntilDiscovered = true,
            isDiscovered = false,
        )
        val openedPanel = hiddenPanel.copy(id = "p_open", isDiscovered = true)
        val hiddenBmp = renderObj(hiddenPanel)
        val openedBmp = renderObj(openedPanel)
        val panelDiff = pixelDiffCount(hiddenBmp, openedBmp, 10, 25, 115, 115)
        assertTrue("Discovered concealed panel must physically retract & reveal recessed lever (diffs=$panelDiff)", panelDiff > 300)
        hiddenBmp.recycle()
        openedBmp.recycle()

        // Full stage layout with connected conduit pipes & Gold Zeo wall monitor renders cleanly with zero crash
        val monitor = coldFurnace.copy(
            id = "mon_gold",
            archetype = PhysicalMachineryArchetype.WALL_MONITOR,
            mounting = PhysicalEnvMounting.WALL_MOUNTED,
            zeoMechanic = ZeoSignatureMechanic.PINK_STEAM_VALVES,
            showsGoldZeoCrest = true,
            isMonitorPowered = true,
        )
        val layout = PhysicalRoomStageLayout(
            roomId = "f6_sanctum",
            floorIndex = 6,
            objects = listOf(litFurnace, openedPanel, monitor),
            conduits = listOf(
                ConduitLinkDef(
                    id = "c1",
                    fromX = 0.2f,
                    fromY = 0.4f,
                    toX = 0.8f,
                    toY = 0.4f,
                    elbowX = 0.5f,
                    elbowY = 0.3f,
                    flowKind = ConduitFlowKind.STEAM_PIPE,
                    isEnergized = true,
                ),
            ),
            pedestalLit = true,
            isPoweredRoom = true,
        )
        val stageBmp = Bitmap.createBitmap(412, 260, Bitmap.Config.ARGB_8888)
        val stageCanvas = Canvas(stageBmp.asImageBitmap())
        drawScope.draw(Density(1f), LayoutDirection.Ltr, stageCanvas, Size(412f, 260f)) {
            with(MachineMoonBasePhysicalEnvRenderer) {
                drawPhysicalStageLayout(layout = layout, animClockSec = 2.4f)
            }
        }
        assertTrue(countNonTransparentPixels(stageBmp, 0, 0, 411, 259) > 1500)
        stageBmp.recycle()
    }

    // =========================================================================
    // 4. RESPONSIVE COMPOSITION, 135% FONT SCALE & PERFORMANCE SAFEGUARDS
    // =========================================================================

    @Test
    fun responsiveCompositionAndPerformanceSafeguards_all25EnvironmentsAndAllCuesRenderCleanly() {
        val viewports = listOf(
            Triple(360f, 640f, 1.0f),   // Compact portrait
            Triple(412f, 915f, 1.35f),  // Galaxy S25 portrait + 135% universal font scale
            Triple(840f, 390f, 1.0f),   // Wide / landscape
        )
        val allCues = listOf(
            "ACT3_UPPER_ATMOSPHERE",
            "ACT3_EMP_DISABLE",
            "ACT3_ASTRO_INTERIOR",
            "ACT3_SHUTTLE_INTERIOR",
            "ACT3_GRID_MUTATION",
            "EARTH_PRIME_PORTAL_SURGE",
            "ACT2_LIGHTS_OF_ORION",
        )
        val drawScope = CanvasDrawScope()

        viewports.forEach { (w, h, fontScale) ->
            val bmp = Bitmap.createBitmap(w.toInt(), h.toInt(), Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp.asImageBitmap())
            val density = Density(density = 1f, fontScale = fontScale)

            BattlefieldEnvironmentRegistry.allEnvironments.forEachIndexed { idx, env ->
                val cue = allCues[idx % allCues.size]
                val state = sampleBattleState(
                    title = env.displayName,
                    customBackdropResId = env.backdropResId,
                    environmentCue = cue,
                )
                val cam = BattlefieldCameraAndProjection.computeCamera(w, h, env, state, 0.3f, 0f)
                assertTrue("Horizon must remain valid for ${env.id} on ${w}x${h}", cam.horizonYPx in (h * 0.45f)..(h * 0.66f))

                val profile = LivingEnvironmentProfileRegistry.profileFor(env.id)
                assertTrue("Max ambient particles must stay bounded <= 16", profile.ambient.maxParticles <= LivingEnvironmentController.MAX_AMBIENT_PARTICLES)
                val controller = LivingEnvironmentController(env.id)
                val runtime = LivingEnvironmentProfileRegistry.createInitialRuntimeState(env.id)

                // Verify ambientThrottle lowers cleanly under intense combat VFX (performance/readability safeguard)
                controller.advanceFrame(realDeltaSec = 0.05f, combatSpeedMultiplier = 1, isIntenseCombat = false)
                val calmThrottle = controller.effectiveAmbientThrottle
                repeat(5) {
                    controller.advanceFrame(realDeltaSec = 0.05f, combatSpeedMultiplier = 1, isIntenseCombat = true)
                }
                val intenseThrottle = controller.effectiveAmbientThrottle
                assertTrue(
                    "Ambient throttle must ease during intense combat VFX (calm=$calmThrottle, intense=$intenseThrottle)",
                    intenseThrottle < calmThrottle && intenseThrottle >= 0.30f,
                )

                // Every living object anchor must remain inside viewport bounds across all viewports
                runtime.objects.forEach { obj ->
                    val anchor = LivingEnvironmentRenderer.resolveObjectAnchor(obj.placement, w, h, cam)
                    assertTrue("Object X out of bounds: ${anchor.x}", anchor.x in 0f..w)
                    assertTrue("Object Y out of bounds: ${anchor.y}", anchor.y in 0f..h)
                }

                // Render complete backdrop/midground/ground + foreground layers without exception
                drawScope.draw(density, LayoutDirection.Ltr, canvas, Size(w, h)) {
                    with(DimensionalBattlefieldCanvas) {
                        drawBackdropMidgroundAndGroundLayers(
                            environment = env,
                            camera = cam,
                            state = state,
                            allyPlacements = emptyList(),
                            enemyPlacements = emptyList(),
                            baseSpriteScale = 1f,
                            animPhase = 0.5f,
                            stageClockSec = 4.2f,
                            vfxProgress = 0.35f,
                            livingController = controller,
                            livingRuntimeState = runtime,
                        )
                        drawForegroundAtmosphereLayer(
                            environment = env,
                            camera = cam,
                            state = state,
                            stageClockSec = 4.2f,
                            animPhase = 0.5f,
                            vfxProgress = 0.35f,
                            livingController = controller,
                        )
                    }
                }
            }
            // Non-trivial pixels rendered across viewport
            assertTrue(countNonTransparentPixels(bmp, 0, 0, w.toInt() - 1, h.toInt() - 1) > 1000)
            bmp.recycle()
        }
    }
}
