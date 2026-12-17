package com.example

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.combat.ActiveStatus
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatStageCanvas
import com.example.combat.CombatUnit
import com.example.combat.CombatantInspectionResolver
import com.example.combat.CombatantInspectionTarget
import com.example.combat.HealthBarVisualTier
import com.example.combat.WeaknessDiscoveryNotification
import com.example.combat.WeaknessNotificationQueue
import com.example.combat.battlefield.BattlefieldCameraAndProjection
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.combat.battlefield.BattlefieldReworkClassification
import com.example.combat.battlefield.DimensionalBattlefieldCanvas
import com.example.model.BattleTowerId
import com.example.model.EndlessArenaKind
import com.example.model.EnemyVisualTier
import com.example.model.GameCatalog
import com.example.model.StatusEffectType
import com.example.ui.screens.ActiveCombatScreen
import com.example.ui.theme.RangerSagaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class BattlefieldPresentationAndHudReworkRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleRanger(
        id: String = "mmpr_red",
        name: String = "Red Ranger",
        hp: Int = 1200,
        maxHp: Int = 1200,
        gridSlot: Int = 0,
        statuses: List<ActiveStatus> = emptyList(),
        shield: Int = 0,
    ): CombatUnit = CombatUnit(
        id = id,
        name = name,
        isAlly = true,
        isZord = false,
        isGiant = false,
        hp = hp,
        maxHp = maxHp,
        ep = 60,
        maxEp = 100,
        atk = 240,
        def = 150,
        spd = 110,
        primaryColor = Color(0xFFE53935),
        accentColor = Color(0xFFFFD54F),
        gridSlot = gridSlot,
        statuses = statuses,
        barrierShieldHp = shield,
    )

    private fun sampleEnemy(
        id: String = "putty_1",
        name: String = "Putty Patroller",
        hp: Int = 900,
        maxHp: Int = 1000,
        gridSlot: Int = 0,
        tier: EnemyVisualTier = EnemyVisualTier.STANDARD,
        isGiant: Boolean = false,
        statuses: List<ActiveStatus> = emptyList(),
    ): CombatUnit = CombatUnit(
        id = id,
        name = name,
        isAlly = false,
        isZord = false,
        isGiant = isGiant,
        hp = hp,
        maxHp = maxHp,
        ep = 0,
        maxEp = 100,
        atk = 180,
        def = 120,
        spd = 95,
        primaryColor = Color(0xFF90A4AE),
        accentColor = Color(0xFFFFB300),
        gridSlot = gridSlot,
        enemyVisualTier = tier,
        codexKey = id,
        statuses = statuses,
    )

    private fun sampleMegazord(
        id: String = "zord_dino_megazord",
        name: String = "Dino Megazord",
        isMegazord: Boolean = true,
        hp: Int = 4200,
        maxHp: Int = 5000,
        statuses: List<ActiveStatus> = emptyList(),
    ): CombatUnit = CombatUnit(
        id = id,
        name = name,
        isAlly = true,
        isZord = true,
        isGiant = true,
        isMegazord = isMegazord,
        hp = hp,
        maxHp = maxHp,
        ep = 80,
        maxEp = 100,
        atk = 420,
        def = 300,
        spd = 90,
        primaryColor = Color(0xFFD32F2F),
        accentColor = Color(0xFFFFD54F),
        gridSlot = 0,
        statuses = statuses,
    )

    private fun sampleBattleState(
        mode: BattleMode = BattleMode.MISSION,
        title: String = "Angel Grove Plaza",
        inZordPhase: Boolean = false,
        allies: List<CombatUnit> = listOf(
            sampleRanger(id = "mmpr_red", name = "Red Ranger", gridSlot = 0),
            sampleRanger(id = "mmpr_blue", name = "Blue Ranger", hp = 840, maxHp = 1100, gridSlot = 3, statuses = listOf(ActiveStatus(StatusEffectType.SHIELD, 2))),
        ),
        enemies: List<CombatUnit> = listOf(
            sampleEnemy(id = "putty_front", name = "Putty Alpha", hp = 720, maxHp = 1000, gridSlot = 0),
            sampleEnemy(
                id = "goldar_boss",
                name = "Goldar",
                hp = 2600,
                maxHp = 3200,
                gridSlot = 4,
                tier = EnemyVisualTier.BOSS,
                statuses = listOf(
                    ActiveStatus(StatusEffectType.ATK_UP, 2),
                    ActiveStatus(StatusEffectType.ARMOR_BREAK, 3),
                    ActiveStatus(StatusEffectType.BURN, 2, stacks = 2),
                ),
            ),
        ),
        customBackdropResId: Int? = null,
        towerId: BattleTowerId? = null,
        endlessArenaKind: EndlessArenaKind? = null,
        weaknessNotifications: List<WeaknessDiscoveryNotification> = emptyList(),
    ): BattleState = BattleState(
        mode = mode,
        title = title,
        inZordPhase = inZordPhase,
        allies = allies,
        enemies = enemies,
        activeAllyIndex = 0,
        selectedTargetIndex = 0,
        activeCombo = GameCatalog.fallbackCombo,
        customBackdropResId = customBackdropResId,
        towerId = towerId,
        endlessArenaKind = endlessArenaKind,
        weaknessNotifications = weaknessNotifications,
    )

    @Test
    fun battlefieldRegistry_accountsForAll14ExistingEnvironmentsAndResolvesModes() {
        val all = BattlefieldEnvironmentRegistry.allEnvironments
        assertEquals("All 25 battlefield environments (14 baseline + 4 Machine Moon Base Floors 2-5 + 4 Act III + 3 Batch 9 Earth Prime/Warehouse/Terra Venture) must be inventoried", 25, all.size)
        assertEquals("Every environment must have a unique ID", all.size, all.map { it.id }.distinct().size)

        val themedVariantIds = setOf(
            BattlefieldEnvironmentRegistry.MOON_F2_POWER_WORKSHOP.id,
            BattlefieldEnvironmentRegistry.MOON_F3_TARGETING_GALLERY.id,
            BattlefieldEnvironmentRegistry.MOON_F4_VOLTAGE_ARENA.id,
            BattlefieldEnvironmentRegistry.MOON_F5_OPTICAL_SPIRE.id,
            BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id,
        )
        val primaryBackdropEnvs = all.filterNot { it.id in themedVariantIds }
        assertEquals("All 20 primary environments must map a unique backdrop drawable", primaryBackdropEnvs.size, primaryBackdropEnvs.map { it.backdropResId }.distinct().size)

        all.forEach { spec ->
            assertTrue("Classification summary must be populated for ${spec.id}", spec.classificationSummary.isNotBlank())
            assertEquals(BattlefieldReworkClassification.ADAPT, spec.classification)
            assertTrue(
                "Colossal horizon must pull lower than standard horizon for ${spec.id}",
                spec.horizonFractionColossal < spec.horizonFractionStandard,
            )
            assertEquals(spec, BattlefieldEnvironmentRegistry.specForId(spec.id))
            if (spec.id !in themedVariantIds) {
                assertEquals(spec, BattlefieldEnvironmentRegistry.specForDrawableRes(spec.backdropResId))
            }
        }

        // Machine Moon Base Floors 2–5 resolve to their dedicated themed floor environments
        assertEquals(
            BattlefieldEnvironmentRegistry.MOON_F2_POWER_WORKSHOP,
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.GRID_DUNGEON, title = "Floor 2", customBackdropResId = R.drawable.img_dungeon_moon_foundry)
                    .copy(dungeonFloorNumber = 2),
            ),
        )
        assertEquals(
            BattlefieldEnvironmentRegistry.MOON_F3_TARGETING_GALLERY,
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.GRID_DUNGEON, title = "Floor 3", customBackdropResId = R.drawable.img_dungeon_moon_throne_sanctum)
                    .copy(dungeonFloorNumber = 3),
            ),
        )
        assertEquals(
            BattlefieldEnvironmentRegistry.MOON_F4_VOLTAGE_ARENA,
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.GRID_DUNGEON, title = "Floor 4", customBackdropResId = R.drawable.img_dungeon_moon_foundry)
                    .copy(dungeonFloorNumber = 4),
            ),
        )
        assertEquals(
            BattlefieldEnvironmentRegistry.MOON_F5_OPTICAL_SPIRE,
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.GRID_DUNGEON, title = "Floor 5", customBackdropResId = R.drawable.img_dungeon_moon_throne_sanctum)
                    .copy(dungeonFloorNumber = 5),
            ),
        )

        // Explicit customBackdropResId always wins for primary dungeon stages (e.g., Floor 6 Throne Sanctum)
        val dungeonState = sampleBattleState(
            mode = BattleMode.GRID_DUNGEON,
            title = "Moon Base Room",
            customBackdropResId = R.drawable.img_dungeon_moon_throne_sanctum,
        )
        assertEquals(
            BattlefieldEnvironmentRegistry.MOON_THRONE_SANCTUM,
            BattlefieldEnvironmentRegistry.resolveForBattleState(dungeonState),
        )

        // Battle Tower spires resolve cleanly to their iconic environments
        assertEquals(
            BattlefieldEnvironmentRegistry.TOWER_EXPERT_ZEDD_CITADEL,
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.BATTLE_TOWER, towerId = BattleTowerId.EXPERT_LORD_ZEDD),
            ),
        )
        assertEquals(
            BattlefieldEnvironmentRegistry.STARLIGHT_DUNES,
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.BATTLE_TOWER, towerId = BattleTowerId.GALAXY_STRATOFORCE),
            ),
        )
        assertEquals(
            BattlefieldEnvironmentRegistry.TOWER_ADVANCED_ABYSS,
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.BATTLE_TOWER, towerId = BattleTowerId.ADVANCED),
            ),
        )
        assertEquals(
            BattlefieldEnvironmentRegistry.TOWER_EXPERT_ZEDD_CITADEL,
            BattlefieldEnvironmentRegistry.resolveForBattleState(
                sampleBattleState(mode = BattleMode.SPECIAL_OPS, endlessArenaKind = EndlessArenaKind.SOLO),
            ),
        )
    }

    @Test
    fun dimensionalCameraAndProjection_enforcesPerspectiveForeshorteningColossalFramingAndCleanCanvasRendering() {
        val stdState = sampleBattleState(
            allies = listOf(
                sampleRanger("r0", "Red", gridSlot = 0),
                sampleRanger("r1", "Blue", gridSlot = 1),
                sampleRanger("r2", "Black", gridSlot = 2),
            ),
        )
        val env = BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE
        val stdCam = BattlefieldCameraAndProjection.computeCamera(
            stageWidthPx = 1080f,
            stageHeightPx = 760f,
            environment = env,
            state = stdState,
            animPhase = 0.25f,
            vfxProgress = 0f,
        )
        val baseScale = BattlefieldCameraAndProjection.computeBaseSpriteScale(1080f, 760f, isCrowdedGrid = false)
        val colossalScale = BattlefieldCameraAndProjection.computeColossalSpriteScale(1080f, 760f, isMultiZordGrid = false)

        val placements = BattlefieldCameraAndProjection.projectUnits(
            units = stdState.allies,
            isAllySide = true,
            state = stdState,
            camera = stdCam,
            baseSpriteScale = baseScale,
            colossalSpriteScale = colossalScale,
        )
        assertEquals(3, placements.size)
        // Lane 0 (far) < Lane 1 (mid) < Lane 2 (near) in both vertical Y and perspective scale
        assertTrue(placements[0].anchor.y < placements[1].anchor.y)
        assertTrue(placements[1].anchor.y < placements[2].anchor.y)
        assertTrue(placements[0].perspectiveScale < placements[1].perspectiveScale)
        assertTrue(placements[1].perspectiveScale < placements[2].perspectiveScale)
        placements.forEach { p ->
            assertTrue("Anchor X inside stage bounds", p.anchor.x in 40f..1040f)
            assertTrue("Anchor Y below horizon", p.anchor.y > stdCam.horizonYPx)
            assertTrue("Foot anchor within ground plane", p.footAnchor.y <= stdCam.groundBottomY + 0.5f)
        }

        // Colossal Megazord battle uses deeper horizon framing & larger grounding shadow
        val zordState = sampleBattleState(
            inZordPhase = true,
            allies = listOf(sampleMegazord()),
            enemies = listOf(sampleEnemy("giant_boss", "Cyclopsis", tier = EnemyVisualTier.BOSS, isGiant = true)),
        )
        val zordCam = BattlefieldCameraAndProjection.computeCamera(
            stageWidthPx = 1080f,
            stageHeightPx = 760f,
            environment = env,
            state = zordState,
            animPhase = 0.5f,
            vfxProgress = 0.5f,
        )
        assertTrue("Colossal camera should flag colossal framing", zordCam.isColossalFraming)
        assertTrue("Colossal horizon should sit lower fractionally than standard", zordCam.horizonYFraction < stdCam.horizonYFraction)

        val zordPlacements = BattlefieldCameraAndProjection.projectUnits(
            units = zordState.allies,
            isAllySide = true,
            state = zordState,
            camera = zordCam,
            baseSpriteScale = baseScale,
            colossalSpriteScale = colossalScale,
        )
        assertTrue(
            "Megazord grounding shadow must exceed standard Ranger shadow",
            zordPlacements.first().shadowRadiusX > placements[1].shadowRadiusX,
        )

        // Render all 14 dimensional environments offscreen (Layers 1–5) verifying zero crashes & rich multi-layer draw ops
        val bmp = Bitmap.createBitmap(360, 260, Bitmap.Config.ARGB_8888)
        val drawScope = CanvasDrawScope()
        val baseCanvas = Canvas(bmp.asImageBitmap())
        BattlefieldEnvironmentRegistry.allEnvironments.forEach { spec ->
            var drawOps = 0
            val countingCanvas = object : Canvas by baseCanvas {
                override fun drawRect(left: Float, top: Float, right: Float, bottom: Float, paint: androidx.compose.ui.graphics.Paint) {
                    drawOps++
                    baseCanvas.drawRect(left, top, right, bottom, paint)
                }
                override fun drawOval(left: Float, top: Float, right: Float, bottom: Float, paint: androidx.compose.ui.graphics.Paint) {
                    drawOps++
                    baseCanvas.drawOval(left, top, right, bottom, paint)
                }
                override fun drawLine(p1: Offset, p2: Offset, paint: androidx.compose.ui.graphics.Paint) {
                    drawOps++
                    baseCanvas.drawLine(p1, p2, paint)
                }
                override fun drawCircle(center: Offset, radius: Float, paint: androidx.compose.ui.graphics.Paint) {
                    drawOps++
                    baseCanvas.drawCircle(center, radius, paint)
                }
                override fun drawPath(path: androidx.compose.ui.graphics.Path, paint: androidx.compose.ui.graphics.Paint) {
                    drawOps++
                    baseCanvas.drawPath(path, paint)
                }
            }
            val cam = BattlefieldCameraAndProjection.computeCamera(360f, 260f, spec, stdState, 0.4f, 0.2f)
            val alliesProj = BattlefieldCameraAndProjection.projectUnits(stdState.allies, true, stdState, cam, 1.3f, 1.8f)
            val enemiesProj = BattlefieldCameraAndProjection.projectUnits(stdState.enemies, false, stdState, cam, 1.3f, 1.8f)
            drawScope.draw(Density(1f), LayoutDirection.Ltr, countingCanvas, Size(360f, 260f)) {
                with(DimensionalBattlefieldCanvas) {
                    drawBackdropMidgroundAndGroundLayers(
                        environment = spec,
                        camera = cam,
                        state = stdState,
                        allyPlacements = alliesProj,
                        enemyPlacements = enemiesProj,
                        baseSpriteScale = 1.3f,
                        animPhase = 0.4f,
                        stageClockSec = 3.2f,
                        vfxProgress = 0.2f,
                    )
                    drawForegroundAtmosphereLayer(
                        environment = spec,
                        camera = cam,
                        state = stdState,
                        stageClockSec = 3.2f,
                        animPhase = 0.4f,
                        vfxProgress = 0.2f,
                    )
                }
            }
            assertTrue("Environment ${spec.id} must execute multi-layer dimensional draw ops (got $drawOps)", drawOps >= 40)
        }
        bmp.recycle()
    }

    @Test
    fun healthBarVisualHierarchy_differentiatesStandardEliteBossAndColossalUnits() {
        val ranger = sampleRanger()
        val minion = sampleEnemy(tier = EnemyVisualTier.STANDARD)
        val elite = sampleEnemy(tier = EnemyVisualTier.MAJOR_ELITE)
        val boss = sampleEnemy(tier = EnemyVisualTier.BOSS)
        val megazord = sampleMegazord()

        assertEquals(HealthBarVisualTier.STANDARD, HealthBarVisualTier.forUnit(ranger, inZordPhase = false))
        assertEquals(HealthBarVisualTier.STANDARD, HealthBarVisualTier.forUnit(minion, inZordPhase = false))
        assertEquals(HealthBarVisualTier.ELITE, HealthBarVisualTier.forUnit(elite, inZordPhase = false))
        assertEquals(HealthBarVisualTier.BOSS, HealthBarVisualTier.forUnit(boss, inZordPhase = false))
        assertEquals(HealthBarVisualTier.COLOSSAL, HealthBarVisualTier.forUnit(megazord, inZordPhase = true))

        assertTrue(HealthBarVisualTier.BOSS.barHeightDp > HealthBarVisualTier.STANDARD.barHeightDp)
        assertTrue(HealthBarVisualTier.COLOSSAL.barHeightDp > HealthBarVisualTier.STANDARD.barHeightDp)
        assertTrue(HealthBarVisualTier.ELITE.barHeightDp > HealthBarVisualTier.STANDARD.barHeightDp)
    }

    @Test
    fun weaknessNotificationQueue_handlesFifoMultipleDiscoveriesDismissalAndResurrectionProtection() {
        val n1 = WeaknessDiscoveryNotification(1L, "goldar", "Goldar", StatusEffectType.BURN, "Goldar weak to Burn!")
        val n2 = WeaknessDiscoveryNotification(2L, "goldar", "Goldar", StatusEffectType.POISON, "Goldar weak to Poison!")
        val n1Dup = WeaknessDiscoveryNotification(3L, "goldar", "Goldar", StatusEffectType.BURN, "Goldar weak to Burn!")

        val q1 = WeaknessNotificationQueue.enqueue(emptyList(), listOf(n1, n2, n1Dup))
        assertEquals("Duplicate (enemyKey, weakness) must be skipped", 2, q1.size)
        assertEquals(1L, WeaknessNotificationQueue.activeHead(q1)?.id)

        // Dismiss head item -> next item advances cleanly
        val dismissedIds = mutableSetOf(1L)
        val q2 = WeaknessNotificationQueue.dismiss(q1, 1L)
        assertEquals(1, q2.size)
        assertEquals(2L, WeaknessNotificationQueue.activeHead(q2)?.id)

        // Simulated stale state trying to re-include dismissed ID 1 must NOT resurrect it
        val q3 = WeaknessNotificationQueue.enqueue(q1, emptyList(), dismissedIds = dismissedIds)
        assertEquals(listOf(n2), q3)

        // UI queue progression on ActiveCombatScreen (deterministic virtual clock)
        composeRule.mainClock.autoAdvance = false
        var uiState by mutableStateOf(sampleBattleState(weaknessNotifications = listOf(n1, n2)))
        composeRule.setContent {
            RangerSagaTheme {
                ActiveCombatScreen(
                    state = uiState,
                    turnQueue = emptyList(),
                    onSelectEnemy = {},
                    onRangerAttack = {},
                    onUnleashCombo = {},
                    onCallZordStrike = {},
                    onZordAttack = {},
                    onDismissWeaknessNotification = { id ->
                        uiState = uiState.copy(
                            weaknessNotifications = WeaknessNotificationQueue.dismiss(uiState.weaknessNotifications, id),
                        )
                    },
                    onToggleAuto = {},
                    onTurnTimeout = {},
                    onExitBattle = {},
                )
            }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("weakness_discovery_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("weakness_queue_count_badge").assertIsDisplayed()

        // Manual dismiss of head notification advances cleanly to second queued item
        composeRule.onNodeWithTag("weakness_banner_dismiss_button").performClick()
        composeRule.mainClock.advanceTimeBy(320L)

        assertEquals(listOf(n2), uiState.weaknessNotifications)
        composeRule.onNodeWithTag("weakness_discovery_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("weakness_queue_count_badge").assertDoesNotExist()

        // Auto-dismiss of second item after AUTO_DISMISS_DURATION_MS clears queue cleanly
        composeRule.mainClock.advanceTimeBy(WeaknessNotificationQueue.AUTO_DISMISS_DURATION_MS + 300L)
        assertTrue(uiState.weaknessNotifications.isEmpty())
        composeRule.onNodeWithTag("weakness_discovery_banner").assertDoesNotExist()
    }

    @Test
    fun inspectionResolver_classifiesAllCombatantTypesCategorizesEffectsAndAutoDismissesOnDefeat() {
        val state = sampleBattleState()
        val boss = state.enemies[1]
        val liveBoss = CombatantInspectionResolver.resolveLiveUnit(
            state = state,
            target = CombatantInspectionTarget(boss.id, isAlly = false),
        )
        assertNotNull(liveBoss)
        assertEquals("BOSS", CombatantInspectionResolver.classifyRole(boss).label)
        assertEquals("ALLY RANGER", CombatantInspectionResolver.classifyRole(state.allies[0]).label)
        assertEquals("ALLY MEGAZORD", CombatantInspectionResolver.classifyRole(sampleMegazord(isMegazord = true)).label)
        assertEquals("ALLY ZORD", CombatantInspectionResolver.classifyRole(sampleMegazord(isMegazord = false)).label)
        assertEquals("GIANT BOSS", CombatantInspectionResolver.classifyRole(sampleEnemy(tier = EnemyVisualTier.BOSS, isGiant = true)).label)
        assertEquals("MAJOR ELITE", CombatantInspectionResolver.classifyRole(sampleEnemy(tier = EnemyVisualTier.MAJOR_ELITE)).label)

        val effects = CombatantInspectionResolver.categorizeEffects(boss.statuses)
        assertEquals(listOf(StatusEffectType.ATK_UP), effects.buffs.map { it.type })
        assertEquals(listOf(StatusEffectType.ARMOR_BREAK), effects.debuffs.map { it.type })
        assertEquals(listOf(StatusEffectType.BURN), effects.statusEffects.map { it.type })

        // Defeating the inspected unit immediately returns null for safe auto-dismiss
        val defeatedState = state.copy(
            enemies = state.enemies.map { if (it.id == boss.id) it.copy(hp = 0) else it },
        )
        assertNull(
            CombatantInspectionResolver.resolveLiveUnit(
                state = defeatedState,
                target = CombatantInspectionTarget(boss.id, isAlly = false),
            ),
        )
    }

    @Test
    fun pressAndHoldInspectionPanel_isIndependentReadOnlyLiveUpdatingAndFixedPosition() {
        composeRule.mainClock.autoAdvance = false
        var battleState by mutableStateOf(sampleBattleState())
        var selectedEnemyCalls = 0
        var selectedAllyCalls = 0

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(width = 390.dp, height = 420.dp)) {
                    CombatStageCanvas(
                        state = battleState,
                        onSelectEnemy = { idx ->
                            selectedEnemyCalls++
                            battleState = battleState.copy(selectedTargetIndex = idx)
                        },
                        onSelectAlly = { idx ->
                            selectedAllyCalls++
                            battleState = battleState.copy(selectedAllyTargetIndex = idx)
                        },
                        modifier = Modifier.size(width = 390.dp, height = 420.dp),
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        // Top HUD bubbles initially show Active Ranger (Red Ranger) and Targeted Enemy (Putty Alpha)
        composeRule.onNodeWithTag("battle_ally_info_bubble").assertIsDisplayed()
        composeRule.onNodeWithTag("battle_enemy_info_bubble").assertIsDisplayed()
        composeRule.onNodeWithTag("combatant_inspection_panel").assertDoesNotExist()

        // 1. Press-and-hold on NON-targeted Boss enemy (index 1: Goldar)
        composeRule.onNodeWithTag("stage_enemy_target_1").performTouchInput {
            down(center)
        }
        composeRule.mainClock.advanceTimeBy(320L)

        // Panel opens showing Goldar's live authoritative data
        composeRule.onNodeWithTag("combatant_inspection_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("inspection_panel_name").assertTextContains("GOLDAR", substring = true, ignoreCase = true)
        composeRule.onNodeWithTag("inspection_panel_role").assertTextContains("BOSS", substring = true, ignoreCase = true)
        composeRule.onNodeWithTag("inspection_panel_hp_text").assertTextContains("2600 / 3200", substring = true)
        composeRule.onNodeWithTag("inspection_panel_buffs").assertIsDisplayed()
        composeRule.onNodeWithTag("inspection_panel_debuffs").assertIsDisplayed()
        composeRule.onNodeWithTag("inspection_panel_statuses").assertIsDisplayed()

        // Strict isolation: target enemy index did NOT change, no tap callbacks fired, top HUD untouched!
        assertEquals("Press-and-hold must NOT change selected enemy target", 0, battleState.selectedTargetIndex)
        assertEquals("Press-and-hold must NOT fire enemy tap callback", 0, selectedEnemyCalls)
        assertEquals("Press-and-hold must NOT fire ally tap callback", 0, selectedAllyCalls)
        assertEquals("Active ally index unchanged", 0, battleState.activeAllyIndex)
        assertEquals("Turn number unchanged", 1, battleState.turnNumber)

        val enemyPanelBounds = composeRule.onNodeWithTag("combatant_inspection_panel").getUnclippedBoundsInRoot()
        val topHudBounds = composeRule.onNodeWithTag("battle_enemy_info_bubble").getUnclippedBoundsInRoot()
        assertTrue(
            "Inspection panel must sit below and never cover top HUD bars",
            enemyPanelBounds.top >= topHudBounds.bottom,
        )

        // 2. Live combat state update while STILL holding: Goldar takes damage -> panel updates live!
        battleState = battleState.copy(
            enemies = battleState.enemies.mapIndexed { idx, u ->
                if (idx == 1) u.copy(hp = 1850) else u
            },
        )
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag("inspection_panel_hp_text").assertTextContains("1850 / 3200", substring = true)

        // 3. Release touch -> panel dismisses immediately without firing tap
        composeRule.onNodeWithTag("stage_enemy_target_1").performTouchInput {
            up()
        }
        composeRule.mainClock.advanceTimeBy(180L)
        composeRule.onNodeWithTag("combatant_inspection_panel").assertDoesNotExist()
        assertEquals("Releasing after hold must NOT trigger tap selection", 0, selectedEnemyCalls)

        // 4. Press-and-hold on Allied Ranger (index 1: Blue Ranger) -> panel appears in the SAME fixed HUD position!
        composeRule.onNodeWithTag("stage_ally_target_1").performTouchInput {
            down(center)
        }
        composeRule.mainClock.advanceTimeBy(320L)
        composeRule.onNodeWithTag("combatant_inspection_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("inspection_panel_name").assertTextContains("BLUE RANGER", substring = true, ignoreCase = true)
        composeRule.onNodeWithTag("inspection_panel_role").assertTextContains("ALLY RANGER", substring = true, ignoreCase = true)
        composeRule.onNodeWithTag("inspection_panel_hp_text").assertTextContains("840 / 1100", substring = true)

        val allyPanelBounds = composeRule.onNodeWithTag("combatant_inspection_panel").getUnclippedBoundsInRoot()
        assertTrue(
            "Inspection panel must remain in a fixed HUD horizontal slot (not follow finger)",
            abs(allyPanelBounds.left.value - enemyPanelBounds.left.value) < 4f,
        )
        assertTrue(
            "Inspection panel must remain anchored at the same fixed bottom HUD slot",
            abs(allyPanelBounds.bottom.value - enemyPanelBounds.bottom.value) < 4f,
        )

        // 5. Mid-hold defeat -> panel auto-dismisses safely without crashing or showing stale unit
        battleState = battleState.copy(
            allies = battleState.allies.mapIndexed { idx, u ->
                if (idx == 1) u.copy(hp = 0) else u
            },
        )
        composeRule.mainClock.advanceTimeBy(180L)
        composeRule.onNodeWithTag("combatant_inspection_panel").assertDoesNotExist()
        // Release the lifted finger from the defeated unit's removed hitbox before testing quick tap
        composeRule.onRoot().performTouchInput { up() }
        composeRule.mainClock.advanceTimeByFrame()

        // 6. Normal quick tap on Enemy 1 still selects target as before
        composeRule.onNodeWithTag("stage_enemy_target_1").performTouchInput {
            down(center)
            advanceEventTime(50L)
            up()
        }
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals("Quick tap must still trigger enemy target selection", 1, selectedEnemyCalls)
        assertEquals("Quick tap must update selectedTargetIndex", 1, battleState.selectedTargetIndex)
        composeRule.onNodeWithTag("combatant_inspection_panel").assertDoesNotExist()
    }

    @Test
    fun pressAndHoldInspectionPanel_worksForSingleMegazordAndGiantKaijuInZordPhase() {
        composeRule.mainClock.autoAdvance = false
        val zordState = sampleBattleState(
            inZordPhase = true,
            allies = listOf(
                sampleMegazord(
                    statuses = listOf(ActiveStatus(StatusEffectType.DEF_UP, 3)),
                ),
            ),
            enemies = listOf(
                sampleEnemy(
                    id = "cyclopsis",
                    name = "Cyclopsis",
                    hp = 6400,
                    maxHp = 8000,
                    tier = EnemyVisualTier.BOSS,
                    isGiant = true,
                ),
            ),
        )
        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(width = 390.dp, height = 420.dp)) {
                    CombatStageCanvas(
                        state = zordState,
                        onSelectEnemy = {},
                        onSelectAlly = {},
                        modifier = Modifier.size(width = 390.dp, height = 420.dp),
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        // Hold single Megazord ally -> inspection panel opens even in 1v1 Zord phase!
        composeRule.onNodeWithTag("stage_ally_target_0").performTouchInput {
            down(center)
        }
        composeRule.mainClock.advanceTimeBy(320L)
        composeRule.onNodeWithTag("combatant_inspection_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("inspection_panel_name").assertTextContains("DINO MEGAZORD", substring = true, ignoreCase = true)
        composeRule.onNodeWithTag("inspection_panel_role").assertTextContains("ALLY MEGAZORD", substring = true, ignoreCase = true)
        composeRule.onNodeWithTag("inspection_panel_hp_text").assertTextContains("4200 / 5000", substring = true)
        composeRule.onNodeWithTag("inspection_panel_buffs").assertIsDisplayed()

        // Release and verify dismissal
        composeRule.onNodeWithTag("stage_ally_target_0").performTouchInput { up() }
        composeRule.mainClock.advanceTimeBy(180L)
        composeRule.onNodeWithTag("combatant_inspection_panel").assertDoesNotExist()

        // Hold Giant Kaiju enemy -> inspection panel opens with GIANT BOSS classification & live HP
        composeRule.onNodeWithTag("stage_enemy_target_0").performTouchInput {
            down(center)
        }
        composeRule.mainClock.advanceTimeBy(320L)
        composeRule.onNodeWithTag("combatant_inspection_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("inspection_panel_name").assertTextContains("CYCLOPSIS", substring = true, ignoreCase = true)
        composeRule.onNodeWithTag("inspection_panel_role").assertTextContains("GIANT BOSS", substring = true, ignoreCase = true)
        composeRule.onNodeWithTag("inspection_panel_hp_text").assertTextContains("6400 / 8000", substring = true)

        composeRule.onNodeWithTag("stage_enemy_target_0").performTouchInput { up() }
        composeRule.mainClock.advanceTimeBy(180L)
        composeRule.onNodeWithTag("combatant_inspection_panel").assertDoesNotExist()
    }
}
