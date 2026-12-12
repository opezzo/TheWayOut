package com.example

import android.content.Context
import android.graphics.Bitmap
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
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.test.core.app.ApplicationProvider
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatPacing
import com.example.combat.CombatUnit
import com.example.combat.DungeonBattleEnvObject
import com.example.combat.VfxKind
import com.example.combat.battlefield.BattlefieldCameraAndProjection
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.combat.resolveCombatImpactSpec
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxStageMetrics
import com.example.combat.vfx.VfxStageTiming
import com.example.combat.vfx.pixel.PixelVfxAssetCompositionResolver
import com.example.combat.vfx.pixel.PixelVfxAssetLibrary
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.combat.vfx.pixel.VfxVisualIdentityResolver
import com.example.model.DungeonEnvObjectKind
import com.example.model.EnemyVisualTier
import com.example.model.GameCatalog
import com.example.model.RangerSeason
import com.example.model.TacticalGridEngine
import com.example.ui.screens.ActiveCombatScreen
import com.example.ui.theme.RangerSagaTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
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
class BattlefieldVfxPacingRefinementRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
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
        ep = 65,
        maxEp = 100,
        atk = 240,
        def = 150,
        spd = 105,
        primaryColor = if (isAlly) Color(0xFFE53935) else Color(0xFF7E22CE),
        accentColor = Color(0xFFFFD54F),
        gridSlot = gridSlot,
        enemyVisualTier = tier,
        suitFormId = suitFormId,
        season = season,
    )

    private fun standard6v6State(speedMultiplier: Int = 1): BattleState = BattleState(
        mode = BattleMode.MISSION,
        title = "Angel Grove Plaza",
        inZordPhase = false,
        allies = listOf(
            makeUnit("mmpr_red", "Red Ranger", true, 0, season = RangerSeason.MMPR),
            makeUnit("mmpr_blue", "Blue Ranger", true, 1, season = RangerSeason.MMPR),
            makeUnit("mmpr_black", "Black Ranger", true, 2, season = RangerSeason.MMPR),
            makeUnit("mystic_red", "Mystic Red", true, 3, suitFormId = "suit_mystic_red_battlizer", season = RangerSeason.MYSTIC_FORCE),
            makeUnit("spd_red", "SPD Red", true, 4, season = RangerSeason.SPD),
            makeUnit("ninja_red", "Ninja Red", true, 5, season = RangerSeason.NINJA_STORM),
        ),
        enemies = listOf(
            makeUnit("putty_0", "Putty 1", false, 0),
            makeUnit("putty_1", "Putty 2", false, 1),
            makeUnit("putty_2", "Putty 3", false, 2),
            makeUnit("tenga_3", "Tenga 1", false, 3, tier = EnemyVisualTier.LESSER_ELITE),
            makeUnit("goldar_4", "Goldar", false, 4, tier = EnemyVisualTier.BOSS),
            makeUnit("scorpina_5", "Scorpina", false, 5, tier = EnemyVisualTier.MAJOR_ELITE),
        ),
        activeAllyIndex = 0,
        selectedTargetIndex = 0,
        activeCombo = GameCatalog.fallbackCombo,
        combatSpeedMultiplier = speedMultiplier,
    )

    private fun gridDungeonBattleState(): BattleState = BattleState(
        mode = BattleMode.GRID_DUNGEON,
        title = "Moon Palace Sanctum",
        inZordPhase = false,
        allies = listOf(
            makeUnit("mystic_red", "Mystic Red", true, 0, suitFormId = "suit_mystic_red_battlizer", season = RangerSeason.MYSTIC_FORCE),
            makeUnit("mmpr_red", "Red Ranger", true, 1, season = RangerSeason.MMPR),
            makeUnit("mmpr_green", "Green Ranger", true, 2, season = RangerSeason.MMPR),
            makeUnit("spd_red", "SPD Red", true, 3, season = RangerSeason.SPD),
        ),
        enemies = listOf(
            makeUnit("putty_0", "Putty Guard", false, 0),
            makeUnit("tenga_1", "Tenga Scout", false, 1, tier = EnemyVisualTier.LESSER_ELITE),
            makeUnit("goldar_2", "Goldar", false, 2, tier = EnemyVisualTier.BOSS),
            makeUnit("scorpina_3", "Scorpina", false, 3, tier = EnemyVisualTier.MAJOR_ELITE),
        ),
        activeAllyIndex = 0,
        selectedTargetIndex = 0,
        activeCombo = GameCatalog.fallbackCombo,
        customBackdropResId = R.drawable.img_dungeon_moon_throne_sanctum,
        dungeonFloorNumber = 3,
        dungeonRoomCoord = "2,1",
        dungeonEnvObjects = listOf(
            DungeonBattleEnvObject(
                id = "turret_alpha",
                name = "Plasma Turret",
                kind = DungeonEnvObjectKind.CEILING_TURRET,
                description = "Automated lunar defense turret.",
                hp = 240,
                maxHp = 240,
                slotPosition = "OVERHEAD_RIGHT",
            ),
            DungeonBattleEnvObject(
                id = "panel_beta",
                name = "Cracked Conduit",
                kind = DungeonEnvObjectKind.BREAKABLE_PANEL,
                description = "Weakened grid wall panel.",
                hp = 180,
                maxHp = 180,
                slotPosition = "MID_RIGHT",
            ),
            DungeonBattleEnvObject(
                id = "switch_gamma",
                name = "Shield Relay",
                kind = DungeonEnvObjectKind.ENV_SWITCH,
                description = "Disables enemy room barrier.",
                hp = 100,
                maxHp = 100,
                slotPosition = "FLOOR_CENTER",
            ),
        ),
    )

    private data class PixelBBox(
        val opaqueCount: Int,
        val minX: Int,
        val maxX: Int,
        val minY: Int,
        val maxY: Int,
    ) {
        val widthPx: Int get() = if (opaqueCount == 0) 0 else (maxX - minX + 1)
        val heightPx: Int get() = if (opaqueCount == 0) 0 else (maxY - minY + 1)
    }

    private fun measureOpaqueBBox(buffer: PixelVfxBuffer): PixelBBox {
        var count = 0
        var minX = Int.MAX_VALUE
        var maxX = Int.MIN_VALUE
        var minY = Int.MAX_VALUE
        var maxY = Int.MIN_VALUE
        val w = buffer.width
        val h = buffer.height
        val px = buffer.pixels
        for (y in 0 until h) {
            val row = y * w
            for (x in 0 until w) {
                if (((px[row + x] ushr 24) and 0xFF) > 16) {
                    count++
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        return PixelBBox(count, minX, maxX, minY, maxY)
    }

    // =========================================================================
    // 1. STANDARD BATTLE UI CENTRALITY, REDUCED DOMINANCE & 6v6 LAYOUT
    // =========================================================================

    @Test
    fun standard6v6Battle_stageIsVisuallyCentralUiDoesNotDominateAndTargetsAreAccessible() {
        composeRule.mainClock.autoAdvance = false
        val state = standard6v6State()

        composeRule.setContent {
            RangerSagaTheme {
                ActiveCombatScreen(
                    state = state,
                    turnQueue = emptyList(),
                    onSelectEnemy = {},
                    onRangerAttack = {},
                    onUnleashCombo = {},
                    onCallZordStrike = {},
                    onZordAttack = {},
                    onToggleAuto = {},
                    onTurnTimeout = {},
                    onExitBattle = {},
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        val stageBounds = composeRule.onNodeWithTag("combat_stage_canvas").getUnclippedBoundsInRoot()
        val exitBounds = composeRule.onNodeWithTag("battle_exit_button").getUnclippedBoundsInRoot()
        val speedBounds = composeRule.onNodeWithTag("battle_speed_button").getUnclippedBoundsInRoot()
        val autoBounds = composeRule.onNodeWithTag("battle_auto_button").getUnclippedBoundsInRoot()
        val trayToggleBounds = composeRule.onNodeWithTag("toggle_move_tray_button").getUnclippedBoundsInRoot()
        val physBounds = composeRule.onNodeWithTag("attack_physical_button").getUnclippedBoundsInRoot()
        val meleeBounds = composeRule.onNodeWithTag("attack_melee_button").getUnclippedBoundsInRoot()
        val specialBounds = composeRule.onNodeWithTag("attack_special_button").getUnclippedBoundsInRoot()

        // Stage occupies a commanding central share of the 915dp viewport (>= 44% even with expanded deck!)
        val stageShareExpanded = stageBounds.height.value / 915f
        assertTrue(
            "Standard 6v6 battlefield stage should occupy >= 44% of screen height when deck is expanded (was ${(stageShareExpanded * 100).toInt()}%, height=${stageBounds.height})",
            stageShareExpanded >= 0.44f,
        )

        // Top controls and bottom deck must never overlap the stage and maintain >= 48dp accessible touch height
        assertTrue("Top bar must stay above stage", exitBounds.bottom <= stageBounds.top + 1.dp)
        assertTrue("Bottom deck must sit below stage", trayToggleBounds.top >= stageBounds.bottom - 1.dp)
        assertTrue("Exit button >= 48dp", exitBounds.height >= 47.5.dp)
        assertTrue("Speed button >= 48dp", speedBounds.height >= 47.5.dp)
        assertTrue("Auto button >= 48dp", autoBounds.height >= 47.5.dp)
        assertTrue("Physical move button >= 48dp", physBounds.height >= 47.5.dp)
        assertTrue("Melee move button >= 48dp", meleeBounds.height >= 47.5.dp)
        assertTrue("Special move button >= 48dp", specialBounds.height >= 47.5.dp)

        // All 12 6v6 combatant targets render cleanly below top sky HUD and inside stage bounds
        val allyHud = composeRule.onNodeWithTag("battle_ally_info_bubble").getUnclippedBoundsInRoot()
        val enemyHud = composeRule.onNodeWithTag("battle_enemy_info_bubble").getUnclippedBoundsInRoot()
        val hudBottom = maxOf(allyHud.bottom, enemyHud.bottom)
        for (idx in 0 until TacticalGridEngine.TOTAL_SLOTS) {
            val allyTarget = composeRule.onNodeWithTag("stage_ally_target_$idx")
            allyTarget.assertIsDisplayed()
            assertTrue("Ally $idx below sky HUD", allyTarget.getUnclippedBoundsInRoot().bottom > hudBottom)

            val enemyTarget = composeRule.onNodeWithTag("stage_enemy_target_$idx")
            enemyTarget.assertIsDisplayed()
            assertTrue("Enemy $idx below sky HUD", enemyTarget.getUnclippedBoundsInRoot().bottom > hudBottom)
        }

        // Collapsing the move tray expands the battlefield even further
        composeRule.onNodeWithTag("toggle_move_tray_button").performClick()
        composeRule.mainClock.advanceTimeBy(120L)
        val collapsedStageBounds = composeRule.onNodeWithTag("combat_stage_canvas").getUnclippedBoundsInRoot()
        assertTrue(
            "Collapsing move tray should expand stage height (${collapsedStageBounds.height} > ${stageBounds.height})",
            collapsedStageBounds.height > stageBounds.height + 40.dp,
        )
    }

    // =========================================================================
    // 2. GRID DUNGEON BATTLE PRESENTATION, ENV PROPS & STAGE CENTRALITY
    // =========================================================================

    @Test
    fun gridDungeonBattle_rendersStageCentrallyWithDungeonMapEnvTargetsAndNoOverlap() {
        composeRule.mainClock.autoAdvance = false
        val state = gridDungeonBattleState()
        var mapOpened = false
        val selectedProps = mutableListOf<String>()

        composeRule.setContent {
            RangerSagaTheme {
                ActiveCombatScreen(
                    state = state,
                    turnQueue = emptyList(),
                    onSelectEnemy = {},
                    onSelectEnvObject = { selectedProps.add(it) },
                    onRangerAttack = {},
                    onUnleashCombo = {},
                    onCallZordStrike = {},
                    onZordAttack = {},
                    onToggleAuto = {},
                    onTurnTimeout = {},
                    onExitBattle = {},
                    onOpenDungeonMap = { mapOpened = true },
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        val stageBounds = composeRule.onNodeWithTag("combat_stage_canvas").getUnclippedBoundsInRoot()
        val mapBtnBounds = composeRule.onNodeWithTag("battle_dungeon_map_button").getUnclippedBoundsInRoot()
        val envStripBounds = composeRule.onNodeWithTag("dungeon_env_targets_strip").getUnclippedBoundsInRoot()

        // Even with Grid Dungeon env strip + command deck open, stage holds commanding visual centrality
        val dungeonStageShare = stageBounds.height.value / 915f
        assertTrue(
            "Grid Dungeon battlefield stage should occupy >= 38% of screen height even with env strip & deck open (was ${(dungeonStageShare * 100).toInt()}%, height=${stageBounds.height})",
            dungeonStageShare >= 0.38f,
        )
        assertTrue("Map button >= 48dp accessible height", mapBtnBounds.height >= 47.5.dp)
        assertTrue("Dungeon env strip sits cleanly below stage without covering combatants", envStripBounds.top >= stageBounds.bottom - 1.dp)

        // All 3 Grid Dungeon environmental targets render on-stage
        composeRule.onNodeWithTag("stage_env_target_turret_alpha").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_env_target_panel_beta").assertIsDisplayed()
        composeRule.onNodeWithTag("stage_env_target_switch_gamma").assertIsDisplayed()

        // Map button & env prop selection work cleanly
        composeRule.onNodeWithTag("battle_dungeon_map_button").performClick()
        composeRule.onNodeWithTag("stage_env_target_turret_alpha").performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertTrue("Dungeon map button callback should fire", mapOpened)
        assertTrue("Clicking on-stage dungeon prop should select turret_alpha", selectedProps.contains("turret_alpha"))

        // Collapsing move tray expands Grid Dungeon stage cleanly
        composeRule.onNodeWithTag("toggle_move_tray_button").performClick()
        composeRule.mainClock.advanceTimeBy(120L)
        val expandedStageBounds = composeRule.onNodeWithTag("combat_stage_canvas").getUnclippedBoundsInRoot()
        assertTrue(
            "Collapsing move tray in Grid Dungeon should expand stage height",
            expandedStageBounds.height > stageBounds.height + 40.dp,
        )
    }

    // =========================================================================
    // 3. STRAIGHT-ON CAMERA, HEROIC FIGHTER SCALE & WIDE CENTRAL DUEL CHANNEL
    // =========================================================================

    @Test
    fun straightOnCameraHeroicScaleAnd6v6DuelChannel_deliverBoldSpacingAndDynamicZoom() {
        val state = standard6v6State()
        val env = BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE
        val idleCam = BattlefieldCameraAndProjection.computeCamera(1080f, 760f, env, state, animPhase = 0.25f, vfxProgress = 0f)

        val baseScale = BattlefieldCameraAndProjection.computeBaseSpriteScale(1080f, 760f, isCrowdedGrid = true)
        val nonCrowdedScale = BattlefieldCameraAndProjection.computeBaseSpriteScale(1080f, 760f, isCrowdedGrid = false)
        val colossalScale = BattlefieldCameraAndProjection.computeColossalSpriteScale(1080f, 760f, isMultiZordGrid = false)

        assertEquals(0.85f, BattlefieldCameraAndProjection.BATTLEFIELD_ZOOM_OUT_FACTOR, 0.001f)
        assertTrue("Zoomed-out 6v6 base scale on 1080x760 should be >= 1.70f (was $baseScale)", baseScale >= 1.70f)
        assertTrue("Small-squad scale should exceed crowded 6v6 scale", nonCrowdedScale > baseScale)
        assertTrue("Zoomed-out colossal scale should strongly exceed standard scale (was $colossalScale)", colossalScale >= 2.35f)

        val allies = BattlefieldCameraAndProjection.projectUnits(state.allies, true, state, idleCam, baseScale, colossalScale)
        val enemies = BattlefieldCameraAndProjection.projectUnits(state.enemies, false, state, idleCam, baseScale, colossalScale)

        // Wide central clash lane for beams, slashes, and casting circles across all 3 lanes
        for (lane in 0..2) {
            val channelWidth = enemies[lane].anchor.x - allies[lane].anchor.x
            assertTrue(
                "Central duel channel in lane $lane should be >= 27% of stage width (was ${channelWidth / 1080f})",
                channelWidth >= 1080f * 0.27f,
            )
        }

        // Clean 6v6 separation with zero clumping
        val all12 = allies + enemies
        for (i in all12.indices) {
            for (j in i + 1 until all12.size) {
                val dist = hypot(all12[i].anchor.x - all12[j].anchor.x, all12[i].anchor.y - all12[j].anchor.y)
                assertTrue("6v6 units ${all12[i].unitId} & ${all12[j].unitId} must stay well-separated (dist=$dist)", dist > 75f)
            }
        }

        // Dynamic camera zoom kicks in cleanly during Ultimate while keeping straight-on horizon
        val ultState = state.copy(
            activeVfx = com.example.combat.CombatVfxState(
                id = 99L,
                kind = VfxKind.ULTIMATE,
                attackerId = "mystic_red",
                targetIds = listOf("goldar_4"),
                primaryColor = Color(0xFFFF4500),
                secondaryColor = Color(0xFFFFD54F),
            ),
        )
        val ultCam = BattlefieldCameraAndProjection.computeCamera(1080f, 760f, env, ultState, animPhase = 0.25f, vfxProgress = 0.5f)
        assertTrue("Ultimate attack must trigger noticeable camera zoom pulse (${ultCam.cameraZoom} > ${idleCam.cameraZoom})", ultCam.cameraZoom >= idleCam.cameraZoom + 0.035f)
        assertTrue("Straight-on eye-level horizon preserved during zoom (${ultCam.horizonYFraction})", ultCam.horizonYFraction in 0.54f..0.60f)
    }

    // =========================================================================
    // 4. BOLD VFX SCALING, MULTI-LAYER CHOREOGRAPHY & IDENTITY PRESERVATION
    // =========================================================================

    @Test
    fun boldVfxScaleAndChoreography_preventSmallCircleCollapseAndPreserveMysticBattlizerAnd32Assets() {
        assertTrue(
            "All 32 Group B + 11 Group A approved HD pixel-art strips must be preserved (got ${PixelVfxAssetLibrary.ALL_ASSET_KEYS.size})",
            PixelVfxAssetLibrary.ALL_ASSET_KEYS.size >= 43,
        )

        val stageW = 1080
        val stageH = 760
        val anchors = mapOf(
            "mmpr_red" to Offset(260f, 520f),
            "mystic_red" to Offset(260f, 520f),
            "goldar_4" to Offset(820f, 520f),
        )
        val metrics = VfxStageMetrics(baseUnitSpanPx = 220f)
        val bmp = Bitmap.createBitmap(stageW, stageH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp.asImageBitmap())
        val drawScope = CanvasDrawScope()
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)

        fun renderSample(
            effectId: String,
            attackerId: String,
            targetIds: List<String>,
            progress: Float,
            suitFormId: String? = null,
            vfxKind: VfxKind = VfxKind.SPECIAL,
        ): Pair<PixelBBox, PixelBBox> {
            manager.clearAll()
            HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
            val inst = manager.triggerById(
                effectId = effectId,
                attackerId = attackerId,
                targetIds = targetIds,
                primaryColor = Color(0xFFE53935),
                secondaryColor = Color(0xFFFFD54F),
                suitFormId = suitFormId,
                vfxKind = vfxKind,
            )!!
            val atP = inst.copy(elapsedMs = (inst.durationMs * progress).toLong())
            drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(stageW.toFloat(), stageH.toFloat())) {
                with(HdPixelVfxCanvasRenderer) {
                    drawBackgroundVfxPass(listOf(atP), VfxQualityPreset.HIGH, { anchors[it] }, Offset(stageW * 0.5f, stageH * 0.65f), metrics)
                    drawForegroundVfxPass(listOf(atP), VfxQualityPreset.HIGH, { anchors[it] }, Offset(stageW * 0.5f, stageH * 0.65f), metrics = metrics)
                }
            }
            assertEquals("PixelVfxEngine must remain sole renderer (spriteSheetDrawsLastFrame == 0)", 0, HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame)
            val bg = measureOpaqueBBox(HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(stageW, stageH))
            val fg = measureOpaqueBBox(HdPixelVfxCanvasRenderer.getForegroundBufferForTest(stageW, stageH))
            return bg to fg
        }

        // A. Sword Slash renders bold foreground arc (not tiny circle)
        val (_, slashFg) = renderSample("vfx_sword_slash_arc", "mmpr_red", listOf("goldar_4"), progress = 0.48f, vfxKind = VfxKind.MELEE)
        assertTrue("Sword slash foreground width must be bold (${slashFg.widthPx}px)", slashFg.widthPx >= 110)
        assertTrue("Sword slash foreground height must be bold (${slashFg.heightPx}px)", slashFg.heightPx >= 95)

        // B. Energy Beam spans broadly across the central duel lane
        val (_, beamFg) = renderSample("vfx_energy_beam_laser", "mmpr_red", listOf("goldar_4"), progress = 0.50f, vfxKind = VfxKind.SPECIAL)
        assertTrue("Energy beam must sweep broadly across duel lane (${beamFg.widthPx}px)", beamFg.widthPx >= 320)
        assertTrue("Energy beam vertical thickness must read boldly (${beamFg.heightPx}px)", beamFg.heightPx >= 85)

        // C. Mystic Force Red casting circle renders boldly BEFORE projectile launch (p = 0.16f)
        val (mysticCastBg, mysticCastFg) = renderSample("vfx_energy_blast_bolt", "mystic_red", listOf("goldar_4"), progress = 0.16f, vfxKind = VfxKind.SPECIAL)
        assertTrue("Mystic Force ground casting circle must render boldly behind caster (${mysticCastBg.widthPx}px)", mysticCastBg.widthPx >= 110)
        assertTrue("Mystic Force weapon-tip casting seal must render boldly in foreground (${mysticCastFg.heightPx}px)", mysticCastFg.heightPx >= 95)

        // D. Mystic Force Red Battlized strictly escalates over Base Mystic Force Red while preserving casting circle
        val (baseBg, baseFg) = renderSample("vfx_elem_fire", "mystic_red", listOf("goldar_4"), progress = 0.56f, suitFormId = null)
        val (battBg, battFg) = renderSample("vfx_elem_fire", "mystic_red", listOf("goldar_4"), progress = 0.56f, suitFormId = "suit_mystic_red_battlizer")
        assertTrue("Battlizer behind-unit phoenix surge must exceed base (${battBg.opaqueCount} > ${baseBg.opaqueCount})", battBg.opaqueCount > baseBg.opaqueCount)
        assertTrue("Battlizer foreground inferno must exceed base (${battFg.opaqueCount} > ${baseFg.opaqueCount})", battFg.opaqueCount > baseFg.opaqueCount)

        // Verify Mystic Force casting circle recipe flag preserved for Battlizer
        val battInst = manager.triggerById("vfx_elem_fire", "mystic_red", listOf("goldar_4"), suitFormId = "suit_mystic_red_battlizer")!!
        val battRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(battInst, VfxVisualIdentityResolver.resolve(battInst.identity))
        assertTrue("Mystic Force Red Battlized must keep Mystic Force casting circle", battRecipe.hasMysticCastingCircle)
        assertTrue("Mystic Force Red Battlized must include Sprite Fusion power-up escalation", battRecipe.includeSpriteFusionPowerUp)

        // Verify Mystic Legend form tier scales strictly between Base (1.00f) and Battlizer (1.24f)
        val legendInst = manager.triggerById("vfx_elem_fire", "mystic_red", listOf("goldar_4"), suitFormId = "suit_mystic_red_legend")!!
        val legendRecipe = PixelVfxAssetCompositionResolver.resolveRecipe(legendInst, VfxVisualIdentityResolver.resolve(legendInst.identity))
        assertTrue("Mystic Force Red Legend must keep Mystic Force casting circle", legendRecipe.hasMysticCastingCircle)
        assertEquals(com.example.combat.vfx.pixel.VfxFormTier.LEGEND_SUPER, legendRecipe.formTier)
        assertTrue("Battlizer scale (${battRecipe.formTier.scaleBoost}f) must strictly exceed Legend (${legendRecipe.formTier.scaleBoost}f)", battRecipe.formTier.scaleBoost > legendRecipe.formTier.scaleBoost)
        assertTrue("Legend scale (${legendRecipe.formTier.scaleBoost}f) must strictly exceed Base (1.00f)", legendRecipe.formTier.scaleBoost > 1.00f)

        // E. Transformation & Hex Shield render boldly in both background and foreground passes
        val (transBg, transFg) = renderSample("vfx_summon_power_activation", "mystic_red", listOf("mystic_red"), progress = 0.42f, suitFormId = "suit_mystic_red_battlizer", vfxKind = VfxKind.MODE_CHANGE)
        assertTrue("Transformation pillar background aura must be tall & bold (${transBg.heightPx}px)", transBg.heightPx >= 120)
        assertTrue("Transformation pillar foreground burst must be bold (${transFg.heightPx}px)", transFg.heightPx >= 120)

        val (shieldBg, shieldFg) = renderSample("vfx_def_energy_shield", "mystic_red", listOf("mystic_red"), progress = 0.45f)
        assertTrue("Shield dome background hemisphere must frame the unit (${shieldBg.widthPx}px)", shieldBg.widthPx >= 110)
        assertTrue("Shield dome foreground hemisphere must frame the unit (${shieldFg.widthPx}px)", shieldFg.widthPx >= 110)

        bmp.recycle()
    }

    // =========================================================================
    // 5. CINEMATIC 1x & CLEAN PROPORTIONAL 2x / 3x PACING
    // =========================================================================

    @Test
    fun combatPacing_1xIsCinematicAnd2x3xScaleProportionallyAcrossVfxImpactAndDelays() {
        // Speed rate curve
        assertEquals(1.00f, CombatPacing.speedRate(1), 0.001f)
        assertEquals(1.85f, CombatPacing.speedRate(2), 0.001f)
        assertEquals(2.75f, CombatPacing.speedRate(3), 0.001f)

        // Every VfxKind has cinematic 1x timing and strict monotonic 1x > 2x > 3x scaling without cutting off
        VfxKind.entries.forEach { kind ->
            val d1 = CombatPacing.scaledVfxDurationMs(kind, 1)
            val d2 = CombatPacing.scaledVfxDurationMs(kind, 2)
            val d3 = CombatPacing.scaledVfxDurationMs(kind, 3)
            assertTrue("$kind at 1x must be cinematic >= 1000ms (was $d1)", d1 >= 1000L)
            assertTrue("$kind must satisfy 1x > 2x > 3x ($d1 > $d2 > $d3)", d1 > d2 && d2 > d3)
            assertTrue("$kind at 3x must preserve readable frames >= 260ms (was $d3)", d3 >= 260L)

            val imp1 = resolveCombatImpactSpec(kind, isCrit = false, speedMultiplier = 1)
            val imp2 = resolveCombatImpactSpec(kind, isCrit = false, speedMultiplier = 2)
            val imp3 = resolveCombatImpactSpec(kind, isCrit = false, speedMultiplier = 3)
            assertTrue("$kind impactDelayMs must scale 1x > 2x > 3x", imp1.impactDelayMs > imp2.impactDelayMs && imp2.impactDelayMs > imp3.impactDelayMs)
            assertTrue("$kind hitStopDurationMs must scale 1x > 2x > 3x", imp1.hitStopDurationMs > imp2.hitStopDurationMs && imp2.hitStopDurationMs > imp3.hitStopDurationMs)
            assertTrue("$kind shakeDurationMs must scale 1x > 2x > 3x", imp1.shakeDurationMs > imp2.shakeDurationMs && imp2.shakeDurationMs > imp3.shakeDurationMs)
        }

        // Hierarchy of cinematic weight at 1x: Physical < Melee < Special/GridPower < ModeChange < Combo < Ultimate
        assertTrue(CombatPacing.scaledVfxDurationMs(VfxKind.PHYSICAL, 1) < CombatPacing.scaledVfxDurationMs(VfxKind.MELEE, 1))
        assertTrue(CombatPacing.scaledVfxDurationMs(VfxKind.MELEE, 1) < CombatPacing.scaledVfxDurationMs(VfxKind.SPECIAL, 1))
        assertTrue(CombatPacing.scaledVfxDurationMs(VfxKind.SPECIAL, 1) < CombatPacing.scaledVfxDurationMs(VfxKind.MODE_CHANGE, 1))
        assertTrue(CombatPacing.scaledVfxDurationMs(VfxKind.MODE_CHANGE, 1) < CombatPacing.scaledVfxDurationMs(VfxKind.COMBO, 1))
        assertTrue(CombatPacing.scaledVfxDurationMs(VfxKind.COMBO, 1) < CombatPacing.scaledVfxDurationMs(VfxKind.ULTIMATE, 1))

        // Ranged/spell impact delay is longer than basic melee so projectiles/casting circles read before hit-stop
        val meleeImpact = resolveCombatImpactSpec(VfxKind.MELEE, isCrit = false, speedMultiplier = 1)
        val spellImpact = resolveCombatImpactSpec(VfxKind.SPECIAL, isCrit = false, speedMultiplier = 1)
        assertTrue("Spell/ranged impact delay (${spellImpact.impactDelayMs}ms) must exceed melee (${meleeImpact.impactDelayMs}ms)", spellImpact.impactDelayMs > meleeImpact.impactDelayMs)

        // Auto-battle & ViewModel turn delays scale smoothly 1x > 2x > 3x
        assertTrue(CombatPacing.autoBattlePauseMs(1) > CombatPacing.autoBattlePauseMs(2))
        assertTrue(CombatPacing.autoBattlePauseMs(2) > CombatPacing.autoBattlePauseMs(3))
        assertTrue(CombatPacing.scaleDelayMs(1100L, 1) > CombatPacing.scaleDelayMs(1100L, 2))
        assertTrue(CombatPacing.scaleDelayMs(1100L, 2) > CombatPacing.scaleDelayMs(1100L, 3))

        // VfxStageTiming presets stay aligned with cinematic 1x timing and clean stage handoffs
        assertTrue(VfxStageTiming.FAST_BASIC.totalDurationMs >= 850L)
        assertTrue(VfxStageTiming.SIGNATURE_SPECIAL.totalDurationMs >= 1050L)
        assertTrue(VfxStageTiming.COLOSSAL_FINISHER.totalDurationMs >= 1350L)
        assertTrue(VfxStageTiming.ULTIMATE_CINEMATIC.totalDurationMs >= 1600L)
    }

    // =========================================================================
    // 6. PERFORMANCE, BUFFER REUSE & ZERO-LEAK STABILITY (60-FRAME STRESS)
    // =========================================================================

    @Test
    fun sustained60FrameMultiEffectStress_reusesBuffersRespectsCapsAndCleansUpZeroLeaks() {
        val stageW = 1080
        val stageH = 760
        val anchors = mapOf(
            "mystic_red" to Offset(260f, 520f),
            "mmpr_red" to Offset(220f, 480f),
            "goldar_4" to Offset(820f, 520f),
            "scorpina_5" to Offset(860f, 560f),
        )
        val metrics = VfxStageMetrics(baseUnitSpanPx = 220f)
        val manager = CombatVfxManager(VfxQualityPreset.HIGH)
        val e1 = manager.triggerById("vfx_energy_blast_bolt", "mystic_red", listOf("goldar_4"), suitFormId = "suit_mystic_red_battlizer")!!
        val e2 = manager.triggerById("vfx_energy_beam_laser", "mmpr_red", listOf("scorpina_5"))!!
        val e3 = manager.triggerById("vfx_def_energy_shield", "mystic_red", listOf("mystic_red"))!!
        val e4 = manager.triggerById("vfx_elem_fire", "mystic_red", listOf("goldar_4", "scorpina_5"), suitFormId = "suit_mystic_red_battlizer")!!

        val bmp = Bitmap.createBitmap(stageW, stageH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp.asImageBitmap())
        val drawScope = CanvasDrawScope()

        var initialBgBuffer: PixelVfxBuffer? = null
        var initialFgBuffer: PixelVfxBuffer? = null

        val startNs = System.nanoTime()
        for (frame in 0 until 60) {
            val frac = (frame + 1) / 60f
            val active = listOf(
                e1.copy(elapsedMs = (e1.durationMs * frac).toLong()),
                e2.copy(elapsedMs = (e2.durationMs * frac).toLong()),
                e3.copy(elapsedMs = (e3.durationMs * frac).toLong()),
                e4.copy(elapsedMs = (e4.durationMs * frac).toLong()),
            )
            drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(stageW.toFloat(), stageH.toFloat())) {
                with(HdPixelVfxCanvasRenderer) {
                    drawBackgroundVfxPass(active, VfxQualityPreset.HIGH, { anchors[it] }, Offset(stageW * 0.5f, stageH * 0.65f), metrics)
                    drawForegroundVfxPass(active, VfxQualityPreset.HIGH, { anchors[it] }, Offset(stageW * 0.5f, stageH * 0.65f), metrics = metrics)
                }
            }
            val bgBuf = HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(stageW, stageH)
            val fgBuf = HdPixelVfxCanvasRenderer.getForegroundBufferForTest(stageW, stageH)
            if (frame == 0) {
                initialBgBuffer = bgBuf
                initialFgBuffer = fgBuf
            } else {
                assertSame("Background PixelVfxBuffer must be reused across frames without reallocation", initialBgBuffer, bgBuf)
                assertSame("Foreground PixelVfxBuffer must be reused across frames without reallocation", initialFgBuffer, fgBuf)
            }
        }
        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
        assertTrue("60-frame 4-effect composite stress must complete smoothly under budget (took ${elapsedMs}ms)", elapsedMs < 10_000L)

        // Empty frame tears down 100% of persistent instances and clears both buffers
        drawScope.draw(Density(1f), LayoutDirection.Ltr, canvas, Size(stageW.toFloat(), stageH.toFloat())) {
            with(HdPixelVfxCanvasRenderer) {
                drawBackgroundVfxPass(emptyList(), VfxQualityPreset.HIGH, { anchors[it] }, Offset(stageW * 0.5f, stageH * 0.65f), metrics)
                drawForegroundVfxPass(emptyList(), VfxQualityPreset.HIGH, { anchors[it] }, Offset(stageW * 0.5f, stageH * 0.65f), metrics = metrics)
            }
        }
        assertTrue(HdPixelVfxCanvasRenderer.activePersistentBackgroundKeysForTest().isEmpty())
        assertTrue(HdPixelVfxCanvasRenderer.activePersistentAssetBackgroundKeysForTest().isEmpty())
        assertTrue(HdPixelVfxCanvasRenderer.activePersistentPilotKeysForTest().isEmpty())
        assertTrue(HdPixelVfxCanvasRenderer.activePersistentAssetForegroundKeysForTest().isEmpty())
        assertEquals(0, measureOpaqueBBox(HdPixelVfxCanvasRenderer.getBackgroundBufferForTest(stageW, stageH)).opaqueCount)
        assertEquals(0, measureOpaqueBBox(HdPixelVfxCanvasRenderer.getForegroundBufferForTest(stageW, stageH)).opaqueCount)

        bmp.recycle()
    }
}
