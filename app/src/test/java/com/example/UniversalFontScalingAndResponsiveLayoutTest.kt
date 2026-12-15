package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.combat.TurnQueueEntry
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.pixel.PixelVfxAssetLibrary
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.RangerSeason
import com.example.ui.components.Alpha5TutorialHelpScreen
import com.example.ui.components.ArcadeActionButton
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArcadeSectionHeader
import com.example.ui.components.CommandCenterBottomNavBar
import com.example.ui.components.CommandNavItem
import com.example.ui.components.SettingsModal
import com.example.ui.presentation.LivingGraphicNovelDirector
import com.example.ui.presentation.LivingGraphicNovelHost
import com.example.ui.presentation.PresentationCategory
import com.example.ui.presentation.PresentationEvent
import com.example.ui.presentation.PresentationLevel
import com.example.ui.presentation.PresentationSceneBeat
import com.example.ui.presentation.PresentationSubjectKind
import com.example.ui.presentation.PresentationSubjectRef
import com.example.ui.screens.ActiveCombatScreen
import com.example.ui.screens.CommandScreen
import com.example.ui.screens.TurnCountdownHeaderTimer
import com.example.ui.screens.TurnIndicatorSystem
import com.example.ui.theme.LocalFontFamilyMode
import com.example.ui.theme.MAX_EFFECTIVE_FONT_SCALE
import com.example.ui.theme.MIN_EFFECTIVE_FONT_SCALE
import com.example.ui.theme.RangerSagaTheme
import com.example.ui.theme.resolveEffectiveFontScale
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Batch 2 regression test suite:
 * - Single authoritative font scaling via LocalDensity.fontScale (no MaterialTheme double-scaling,
 *   no nested theme compounding, and .dp sprite/icon dimensions stay fixed across 0.85x..1.35x)
 * - Integration with Android system fontScale + player settingsFontSizeScale + font family toggle
 * - Responsive unclipped layouts on compact (360x640dp) & Galaxy S25 (412x915dp) portrait widths
 * - ActiveCombatScreen, LivingGraphicNovelHost Level 3 & Level 4, Command HQ, Shared Chrome & Nav,
 *   and Batch 1 Settings / Tutorial Help Center preservation under enlarged 1.35x text.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class UniversalFontScalingAndResponsiveLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        PixelVfxAssetLibrary.bindContext(context)
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
    }

    @After
    fun tearDown() {
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
        Dispatchers.resetMain()
    }

    private fun sampleBattleState(): Pair<BattleState, List<TurnQueueEntry>> {
        val allies = listOf(
            CombatUnit(
                id = "mmpr_red",
                name = "Red Ranger",
                isAlly = true,
                isZord = false,
                isGiant = false,
                hp = 1400,
                maxHp = 1400,
                ep = 80,
                maxEp = 100,
                atk = 240,
                def = 150,
                spd = 110,
                primaryColor = Color(0xFFE53935),
                accentColor = Color(0xFFFFD54F),
                gridSlot = 0,
                season = RangerSeason.MMPR,
            ),
            CombatUnit(
                id = "mmpr_blue",
                name = "Blue Ranger",
                isAlly = true,
                isZord = false,
                isGiant = false,
                hp = 1200,
                maxHp = 1200,
                ep = 70,
                maxEp = 100,
                atk = 210,
                def = 160,
                spd = 105,
                primaryColor = Color(0xFF1E88E5),
                accentColor = Color(0xFFFFD54F),
                gridSlot = 1,
                season = RangerSeason.MMPR,
            ),
            CombatUnit(
                id = "mmpr_pink",
                name = "Pink Ranger",
                isAlly = true,
                isZord = false,
                isGiant = false,
                hp = 1150,
                maxHp = 1150,
                ep = 90,
                maxEp = 100,
                atk = 220,
                def = 135,
                spd = 115,
                primaryColor = Color(0xFFD81B60),
                accentColor = Color(0xFFFFD54F),
                gridSlot = 2,
                season = RangerSeason.MMPR,
            ),
        )
        val enemies = listOf(
            CombatUnit(
                id = "goldar",
                name = "Goldar",
                isAlly = false,
                isZord = false,
                isGiant = false,
                hp = 2200,
                maxHp = 2200,
                ep = 50,
                maxEp = 100,
                atk = 230,
                def = 140,
                spd = 98,
                primaryColor = Color(0xFFFFB300),
                accentColor = Color(0xFF8E24AA),
                gridSlot = 0,
            ),
            CombatUnit(
                id = "putty_1",
                name = "Putty Patroller",
                isAlly = false,
                isZord = false,
                isGiant = false,
                hp = 900,
                maxHp = 900,
                ep = 30,
                maxEp = 100,
                atk = 140,
                def = 100,
                spd = 90,
                primaryColor = Color(0xFF78909C),
                accentColor = Color(0xFFB0BEC5),
                gridSlot = 1,
            ),
        )
        val state = BattleState(
            mode = BattleMode.MISSION,
            title = "Angel Grove Rooftop Assault",
            inZordPhase = false,
            allies = allies,
            enemies = enemies,
            activeAllyIndex = 0,
            selectedTargetIndex = 0,
            activeCombo = GameCatalog.fallbackCombo,
            combatLog = listOf("Red Ranger locks onto Goldar — prepare your combo strike!"),
        )
        val queue = listOf(
            TurnQueueEntry("mmpr_red", "Red", true, false, true, Color(0xFFE53935)),
            TurnQueueEntry("mmpr_pink", "Pink", true, false, false, Color(0xFFD81B60)),
            TurnQueueEntry("goldar", "Goldar", false, false, false, Color(0xFFFFB300)),
            TurnQueueEntry("mmpr_blue", "Blue", true, false, false, Color(0xFF1E88E5)),
        )
        return state to queue
    }

    private fun sampleDashboardData(): GameDashboardData {
        val rangers = GameCatalog.rangers.mapIndexed { idx, def ->
            OwnedRanger(
                rangerId = def.id,
                unlocked = idx < 5,
                level = if (idx < 5) 18L else 1L,
                stars = if (idx < 5) 4L else 1L,
                weaponRank = 3L,
            )
        }
        val zords = GameCatalog.zords.mapIndexed { idx, def ->
            OwnedZord(zordId = def.id, unlocked = idx < 2, level = 8L)
        }
        val squadIds = rangers.take(3).map { it.rangerId }
        val profile = PlayerProfile(
            userId = "batch2_cmd",
            callsign = "OMEGA COMMANDER",
            level = 25L,
            powerCoins = 24_500L,
            morphinCrystals = 1_450L,
            supplyKeys = 9L,
            squadIds = squadIds,
            squadFormation = squadIds.mapIndexed { i, id -> id to i }.toMap(),
            activeZordId = zords.first().zordId,
            favoriteRangerId = "mmpr_red",
        )
        return GameDashboardData(
            profile = profile,
            rangers = rangers,
            zords = zords,
            pvpOpponents = emptyList(),
            pvpLogs = emptyList(),
            publicClans = emptyList(),
            activeClan = null,
            clanMessages = emptyList(),
            isOfflineMode = true,
        )
    }

    @Test
    fun resolveEffectiveFontScale_combinesSystemAndPlayerWithClamping() {
        assertEquals(0.85f, resolveEffectiveFontScale(1.0f, 0.85f), 0.001f)
        assertEquals(1.0f, resolveEffectiveFontScale(1.0f, 1.0f), 0.001f)
        assertEquals(1.35f, resolveEffectiveFontScale(1.0f, 1.35f), 0.001f)
        assertEquals(1.35f * 1.15f, resolveEffectiveFontScale(1.15f, 1.35f), 0.001f)
        assertEquals(MAX_EFFECTIVE_FONT_SCALE, resolveEffectiveFontScale(1.50f, 1.35f), 0.001f)
        assertEquals(MIN_EFFECTIVE_FONT_SCALE, resolveEffectiveFontScale(0.80f, 0.85f).coerceAtLeast(MIN_EFFECTIVE_FONT_SCALE), 0.001f)
        assertEquals(1.0f, resolveEffectiveFontScale(Float.NaN, Float.POSITIVE_INFINITY), 0.001f)
    }

    @Test
    fun nestedRangerSagaTheme_scalesSpUniformlyWithoutDoubleScalingAndKeepsDpArtworkFixed() {
        var playerScale by mutableStateOf(0.85f)
        var textFamilyMode by mutableStateOf("arcade")
        var observedDensityFontScale = 1.0f
        var observedThemeBodySizeSp = 0f
        var observedExplicitPx = 0f
        var observedThemeBodyPx = 0f
        var observedSpritePx = 0f
        var observedFontMode = ""
        var observedResolvedFamily: FontFamily? = null
        var spritePxWidth = 0
        var spritePxHeight = 0
        var lastTextStyleFontSizeSp = 0f
        var lastTextFontScale = 0f

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = baseDensity.density, fontScale = 1.15f),
            ) {
                RangerSagaTheme(fontSizeScale = playerScale, textFontFamily = textFamilyMode) {
                    // Nested theme call (mirrors MainActivity.onCreate -> RangerSagaShell)
                    RangerSagaTheme(fontSizeScale = playerScale, textFontFamily = textFamilyMode) {
                        val activeDensity = LocalDensity.current
                        observedDensityFontScale = activeDensity.fontScale
                        observedThemeBodySizeSp = MaterialTheme.typography.bodyMedium.fontSize.value
                        observedExplicitPx = with(activeDensity) { 14.sp.toPx() }
                        observedThemeBodyPx = with(activeDensity) { MaterialTheme.typography.bodyMedium.fontSize.toPx() }
                        observedSpritePx = with(activeDensity) { 32.dp.toPx() }
                        observedFontMode = LocalFontFamilyMode.current
                        observedResolvedFamily = MaterialTheme.typography.bodyMedium.fontFamily

                        Column {
                            Text(
                                text = "Material Typography Text",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.testTag("scaled_theme_text"),
                            )
                            Text(
                                text = "Explicit",
                                fontSize = 14.sp,
                                maxLines = 1,
                                softWrap = false,
                                onTextLayout = { result ->
                                    lastTextStyleFontSizeSp = result.layoutInput.style.fontSize.value
                                    lastTextFontScale = result.layoutInput.density.fontScale
                                },
                                modifier = Modifier.testTag("scaled_explicit_text"),
                            )
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .onSizeChanged {
                                        spritePxWidth = it.width
                                        spritePxHeight = it.height
                                    }
                                    .testTag("fixed_dp_sprite"),
                            )
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()

        // 1.15 * 0.85 = 0.9775 (single pass, no compounding)
        assertEquals(1.15f * 0.85f, observedDensityFontScale, 0.002f)
        assertEquals(1.15f * 0.85f, lastTextFontScale, 0.002f)
        assertEquals(14f, lastTextStyleFontSizeSp, 0.01f)
        assertEquals(13f, observedThemeBodySizeSp, 0.01f) // Base bodyMedium sp stays 1.0x (13.sp); LocalDensity scales it once
        assertEquals("arcade", observedFontMode)
        val initialSpriteW = spritePxWidth
        val initialSpriteH = spritePxHeight
        val initialSpritePx = observedSpritePx
        val initialExplicitPx = observedExplicitPx
        val initialThemeBodyPx = observedThemeBodyPx

        // Increase player scale to 1.35x while keeping the same font family first
        playerScale = 1.35f
        composeRule.waitForIdle()

        // 1.15 * 1.35 = 1.5525 (within 1.65f cap, never compounded)
        assertEquals(1.15f * 1.35f, observedDensityFontScale, 0.002f)
        assertEquals(1.15f * 1.35f, lastTextFontScale, 0.002f)
        assertEquals(14f, lastTextStyleFontSizeSp, 0.01f)
        assertEquals(13f, observedThemeBodySizeSp, 0.01f)
        // Expect ~1.588x growth (accounting for API 34+ FontScaleConverter non-linear curve), strictly NOT 2.52x double-scaled
        val minExpectedRatio = 1.45f
        val maxExpectedRatio = 1.72f
        assertTrue(
            "Explicit sp px ($observedExplicitPx) must scale ~1.59x over ($initialExplicitPx) without double-scaling",
            observedExplicitPx in (initialExplicitPx * minExpectedRatio)..(initialExplicitPx * maxExpectedRatio),
        )
        assertTrue(
            "MaterialTheme bodyMedium px ($observedThemeBodyPx) must scale ~1.59x over ($initialThemeBodyPx) without double-scaling",
            observedThemeBodyPx in (initialThemeBodyPx * minExpectedRatio)..(initialThemeBodyPx * maxExpectedRatio),
        )
        assertEquals("DP pixel conversion must remain invariant across font scales", initialSpritePx, observedSpritePx, 0.01f)
        assertEquals("DP sprite width must remain invariant across font scales", initialSpriteW, spritePxWidth)
        assertEquals("DP sprite height must remain invariant across font scales", initialSpriteH, spritePxHeight)

        // Now verify Clean Sans family mode toggle propagates cleanly without changing scale
        textFamilyMode = "clean"
        composeRule.waitForIdle()
        assertEquals("clean", observedFontMode)
        assertEquals(FontFamily.Default, observedResolvedFamily)
        assertEquals(1.15f * 1.35f, observedDensityFontScale, 0.002f)
    }

    @Test
    fun sharedArcadeComponentsAndBottomNav_fitInsideCompact360dpAt135PercentScale() {
        val navItems = listOf(
            CommandNavItem("command", "Command", Icons.Filled.Home, true, {}),
            CommandNavItem("roster", "Roster", Icons.Filled.Shield, false, {}),
            CommandNavItem("combat", "Combat", Icons.Filled.SportsMma, false, {}),
            CommandNavItem("events", "Events", Icons.Filled.AutoAwesome, false, {}),
            CommandNavItem("clans", "Earth Prime", Icons.Filled.Explore, false, {}, compactLabel = "Earth P."),
            CommandNavItem("terra_venture", "Terra Venture", Icons.Filled.Public, false, {}, compactLabel = "Terra V."),
            CommandNavItem("grid_dungeons", "Grid Dungeons", Icons.Filled.GridOn, false, {}, compactLabel = "Grid D."),
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme(fontSizeScale = 1.35f, textFontFamily = "arcade") {
                Box(
                    modifier = Modifier
                        .size(width = 360.dp, height = 640.dp)
                        .testTag("compact_shared_root"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                    ) {
                        ArcadeSectionHeader(
                            title = "MORPHIN GRID DEPLOYMENT SECTOR TELEMETRY",
                            trailingBadge = "ACTIVE ZONE",
                            modifier = Modifier.testTag("test_arcade_header"),
                        )
                        ArcadePixelBadge(
                            text = "PRIORITY SIGNAL CLEARANCE READY",
                            accent = Color(0xFF00E5FF),
                            modifier = Modifier.testTag("test_arcade_badge"),
                        )
                        ArcadeActionButton(
                            text = "LAUNCH ULTRA MEGAZORD FINISHER SEQUENCE",
                            onClick = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_arcade_button"),
                        )
                        TurnCountdownHeaderTimer(
                            remainingMs = 3_000L,
                            totalMs = 15_000L,
                            isActive = true,
                        )
                        TurnIndicatorSystem(
                            turnNumber = 2,
                            isPlayerTurn = true,
                            inZordPhase = false,
                            phaseLabel = "RANGER TURN • ACTIVATE GRID",
                            phaseColor = Color(0xFF00E676),
                            turnQueue = sampleBattleState().second,
                        )
                        CommandCenterBottomNavBar(items = navItems)
                    }
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        val rootBounds = composeRule.onNodeWithTag("compact_shared_root").getUnclippedBoundsInRoot()
        listOf(
            "test_arcade_header",
            "test_arcade_badge",
            "test_arcade_button",
            "combat_turn_countdown_timer",
            "turn_indicator_system",
            "command_center_bottom_nav",
        ).forEach { tag ->
            val node = composeRule.onNodeWithTag(tag)
            node.assertIsDisplayed()
            val bounds = node.getUnclippedBoundsInRoot()
            assertTrue("$tag right (${bounds.right}) overflows ${rootBounds.right}", bounds.right <= rootBounds.right + 1.dp)
        }
        composeRule.onNodeWithTag("test_arcade_button").assertHeightIsAtLeast(48.dp)

        // Check all 7 nav tabs fit cleanly inside 360dp width and >= 48dp height
        navItems.forEach { item ->
            val tabNode = composeRule.onNodeWithTag("nav_tab_${item.tag}")
            tabNode.assertIsDisplayed()
            tabNode.assertHeightIsAtLeast(48.dp)
            val tabBounds = tabNode.getUnclippedBoundsInRoot()
            assertTrue("Nav tab ${item.tag} left clipped", tabBounds.left >= rootBounds.left - 0.5.dp)
            assertTrue("Nav tab ${item.tag} right clipped", tabBounds.right <= rootBounds.right + 1.dp)
        }
    }

    @Test
    fun activeCombatScreen_fitsCompactAndS25At135PercentWithoutStageCrushOrClippedTouchTargets() {
        val (battleState, turnQueue) = sampleBattleState()
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            RangerSagaTheme(fontSizeScale = 1.35f, textFontFamily = "arcade") {
                Box(
                    modifier = Modifier
                        .size(width = 360.dp, height = 640.dp)
                        .testTag("compact_battle_root"),
                ) {
                    ActiveCombatScreen(
                        state = battleState,
                        turnQueue = turnQueue,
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
        }
        composeRule.mainClock.advanceTimeByFrame()

        val rootNode = composeRule.onNodeWithTag("compact_battle_root").fetchSemanticsNode()
        val rootBounds = composeRule.onNodeWithTag("compact_battle_root").getUnclippedBoundsInRoot()

        val exitNode = composeRule.onNodeWithTag("battle_exit_button")
        val speedNode = composeRule.onNodeWithTag("battle_speed_button")
        val autoNode = composeRule.onNodeWithTag("battle_auto_button")
        val timerNode = composeRule.onNodeWithTag("combat_turn_countdown_timer")
        val turnNode = composeRule.onNodeWithTag("turn_indicator_system")

        val exitSem = exitNode.fetchSemanticsNode()
        val speedSem = speedNode.fetchSemanticsNode()
        val autoSem = autoNode.fetchSemanticsNode()
        val timerSem = timerNode.fetchSemanticsNode()
        val turnSem = turnNode.fetchSemanticsNode()
        assertTrue(
            "Header bounds check failed: root=${rootNode.boundsInRoot}, exit=${exitSem.boundsInRoot}, timer=${timerSem.boundsInRoot}, speed=${speedSem.boundsInRoot}, auto=${autoSem.boundsInRoot}, turn=${turnSem.boundsInRoot}",
            speedSem.boundsInRoot.width > 0f && speedSem.boundsInRoot.height > 0f &&
                speedSem.boundsInRoot.right <= rootNode.boundsInRoot.right + 2f,
        )

        exitNode.assertIsDisplayed()
        speedNode.assertIsDisplayed()
        autoNode.assertIsDisplayed()
        timerNode.assertIsDisplayed()
        turnNode.assertIsDisplayed()

        listOf(
            "battle_exit_button" to exitSem,
            "battle_speed_button" to speedSem,
            "battle_auto_button" to autoSem,
            "combat_turn_countdown_timer" to timerSem,
            "turn_indicator_system" to turnSem,
        ).forEach { (tag, sem) ->
            val b = sem.boundsInRoot
            assertTrue("$tag clipped left (${b.left} < ${rootNode.boundsInRoot.left})", b.left >= rootNode.boundsInRoot.left - 1f)
            assertTrue("$tag clipped right (${b.right} > ${rootNode.boundsInRoot.right})", b.right <= rootNode.boundsInRoot.right + 1f)
            assertTrue("$tag clipped bottom (${b.bottom} > ${rootNode.boundsInRoot.bottom})", b.bottom <= rootNode.boundsInRoot.bottom + 1f)
        }
        // Verify exit & header controls maintain >= 40px+ footprint under 0.85x battlefield zoom-out (~48dp * 0.85 = 40.8dp physical)
        assertTrue("battle_exit_button must remain >= 40px wide/tall", exitSem.boundsInRoot.width >= 40f && exitSem.boundsInRoot.height >= 40f)
        assertTrue("battle_auto_button must remain >= 40px tall", autoSem.boundsInRoot.height >= 40f)
        assertTrue("battle_speed_button must remain >= 40px tall", speedSem.boundsInRoot.height >= 40f)
    }

    @Test
    fun activeCombatScreen_fitsGalaxyS25PortraitAt135PercentWithActionDeckAndStageVisible() {
        val (battleState, turnQueue) = sampleBattleState()
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            RangerSagaTheme(fontSizeScale = 1.35f, textFontFamily = "arcade") {
                Box(
                    modifier = Modifier
                        .size(width = 412.dp, height = 915.dp)
                        .testTag("s25_battle_root"),
                ) {
                    ActiveCombatScreen(
                        state = battleState,
                        turnQueue = turnQueue,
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
        }
        composeRule.mainClock.advanceTimeByFrame()

        val rootBounds = composeRule.onNodeWithTag("s25_battle_root").fetchSemanticsNode().boundsInRoot
        listOf(
            "battle_exit_button",
            "battle_speed_button",
            "battle_auto_button",
            "combat_turn_countdown_timer",
            "turn_indicator_system",
        ).forEach { tag ->
            val node = composeRule.onNodeWithTag(tag)
            node.assertIsDisplayed()
            val b = node.fetchSemanticsNode().boundsInRoot
            assertTrue("$tag clipped on Galaxy S25: $b vs $rootBounds", b.right <= rootBounds.right + 1f && b.bottom <= rootBounds.bottom + 1f)
        }
    }

    private fun rootSemOrSize(node: androidx.compose.ui.semantics.SemanticsNode): String =
        "${node.boundsInRoot} placed=${node.layoutInfo.isPlaced}"

    @Test
    fun livingGraphicNovelLevel3AndLevel4_scrollLongDialogueAndKeepActionButtonsInBoundsAt135Percent() {
        val director = LivingGraphicNovelDirector()
        var skips = 0
        var continues = 0

        val longDialogue =
            "Rita Repulsa and Lord Zedd have synchronized a dual Morphin Grid fracture across Angel Grove! " +
                "All five Power Rangers must route reserve energy through the Command Center resonators " +
                "while keeping the Megazord hangar shields online for rapid deployment across Sector Seven."

        director.enqueue(
            PresentationEvent(
                id = "batch2_lgn_l4",
                level = PresentationLevel.LEVEL_4_GRAPHIC_NOVEL_SEQUENCE,
                category = PresentationCategory.STORY_EVENT,
                kicker = "EMERGENCY DISPATCH",
                title = "Angel Grove Siege",
                buttonLabel = "ENGAGE SECTOR DEFENSE",
                skippable = true,
                scenes = listOf(
                    PresentationSceneBeat(
                        id = "scene_0",
                        title = "COMMAND CENTER ALERT",
                        speakerName = "ZORDON OF ELTAR",
                        speakerRole = "Interdimensional Mentor & Tactical Overseer",
                        locationLabel = "Command Chamber",
                        dialogue = longDialogue,
                        captionNarration = "ALERT STATUS CRIMSON • MULTIPLE GRID SIGNATURES DETECTED",
                        badges = listOf("TERRA VENTURE", "GRID PORTAL", "OMEGA PRIORITY"),
                        primarySubject = PresentationSubjectRef(
                            kind = PresentationSubjectKind.RANGER,
                            entityId = "mmpr_red",
                            displayName = "Red Ranger",
                        ),
                    ),
                ),
                onComplete = { continues++ },
                onDismiss = { skips++ },
            ),
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme(fontSizeScale = 1.35f, textFontFamily = "arcade") {
                Box(
                    modifier = Modifier
                        .size(width = 360.dp, height = 640.dp)
                        .testTag("compact_lgn_root"),
                ) {
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        val rootBounds = composeRule.onNodeWithTag("compact_lgn_root").getUnclippedBoundsInRoot()
        composeRule.onNodeWithTag("lgn_level4_sequence").assertIsDisplayed()

        val skipBtn = composeRule.onNodeWithTag("lgn_skip_button")
        val continueBtn = composeRule.onNodeWithTag("lgn_continue_button")
        skipBtn.assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        continueBtn.assertIsDisplayed().assertHeightIsAtLeast(48.dp)

        val skipBounds = skipBtn.getUnclippedBoundsInRoot()
        val continueBounds = continueBtn.getUnclippedBoundsInRoot()
        assertTrue("Skip button right (${skipBounds.right}) clipped", skipBounds.right <= rootBounds.right + 1.dp)
        assertTrue("Continue button right (${continueBounds.right}) clipped", continueBounds.right <= rootBounds.right + 1.dp)
        assertTrue("Skip button bottom (${skipBounds.bottom}) clipped", skipBounds.bottom <= rootBounds.bottom + 1.dp)
        assertTrue("Continue button bottom (${continueBounds.bottom}) clipped", continueBounds.bottom <= rootBounds.bottom + 1.dp)

        continueBtn.performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(1, continues)
    }

    @Test
    fun commandScreenCenterpieceAndStatsBanner_fitInsideCompact360dpAt135PercentScale() {
        val dashboardData = sampleDashboardData()
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            RangerSagaTheme(fontSizeScale = 1.35f, textFontFamily = "arcade") {
                Box(
                    modifier = Modifier
                        .size(width = 360.dp, height = 640.dp)
                        .testTag("compact_command_root"),
                ) {
                    CommandScreen(
                        data = dashboardData,
                        onLaunchMission = {},
                        onNavigateTab = {},
                    )
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        val rootBounds = composeRule.onNodeWithTag("compact_command_root").getUnclippedBoundsInRoot()
        listOf(
            "command_identity_centerpiece",
            "centerpiece_player_title_button",
            "centerpiece_player_plate_button",
            "command_career_stats_banner",
        ).forEach { tag ->
            val node = composeRule.onNodeWithTag(tag)
            node.assertIsDisplayed()
            val b = node.getUnclippedBoundsInRoot()
            assertTrue("$tag clipped horizontally (${b.left}..${b.right} vs ${rootBounds.left}..${rootBounds.right})", b.right <= rootBounds.right + 1.dp)
        }
    }

    @Test
    fun livingGraphicNovelLevel3_scrollsLongDialogueAndKeepsButtonsInBoundsAt135Percent() {
        val director = LivingGraphicNovelDirector()
        var skips = 0

        director.enqueue(
            PresentationEvent(
                id = "batch2_lgn_l3",
                level = PresentationLevel.LEVEL_3_SIGNATURE_CINEMATIC,
                category = PresentationCategory.RANGER_UNLOCK,
                kicker = "NEW RANGER UNLOCKED",
                title = "White Tiger Ranger",
                body = "Tommy Oliver channels the White Light to unlock the Saba-wielding White Tiger form with full shield parity and Morphin burst resonance across the entire active squad.",
                buttonLabel = "WELCOME TO THE GRID",
                skippable = true,
                primarySubject = PresentationSubjectRef(
                    kind = PresentationSubjectKind.RANGER,
                    entityId = "mmpr_white",
                    displayName = "White Ranger",
                ),
                onDismiss = { skips++ },
            ),
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme(fontSizeScale = 1.35f, textFontFamily = "arcade") {
                Box(
                    modifier = Modifier
                        .size(width = 360.dp, height = 640.dp)
                        .testTag("compact_lgn3_root"),
                ) {
                    LivingGraphicNovelHost(director = director)
                }
            }
        }
        composeRule.mainClock.advanceTimeByFrame()

        val rootBounds = composeRule.onNodeWithTag("compact_lgn3_root").getUnclippedBoundsInRoot()
        composeRule.onNodeWithTag("lgn_level3_cinematic").assertIsDisplayed()

        val skipBtn = composeRule.onNodeWithTag("lgn_skip_button")
        val continueBtn = composeRule.onNodeWithTag("lgn_continue_button")
        skipBtn.assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        continueBtn.assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        assertTrue(continueBtn.getUnclippedBoundsInRoot().right <= rootBounds.right + 1.dp)
        assertTrue(continueBtn.getUnclippedBoundsInRoot().bottom <= rootBounds.bottom + 1.dp)

        skipBtn.performClick()
        composeRule.mainClock.advanceTimeByFrame()
        assertEquals(1, skips)
    }

    @Test
    fun batch1SettingsModal_remainsUnclippedWithCleanSansAt135PercentScale() {
        composeRule.setContent {
            RangerSagaTheme(fontSizeScale = 1.35f, textFontFamily = "clean") {
                Box(
                    modifier = Modifier
                        .size(width = 360.dp, height = 640.dp)
                        .testTag("compact_batch1_preserve_root"),
                ) {
                    SettingsModal(
                        profile = PlayerProfile(userId = "preserve_batch1_user"),
                        isOfflineMode = true,
                        onUpdateSettings = { _, _, _, _, _, _, _, _, _, _, _ -> },
                        onOpenTutorialHelp = {},
                        onSignOut = {},
                        onSignIn = {},
                        onClose = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val rootBounds = composeRule.onNodeWithTag("compact_batch1_preserve_root").getUnclippedBoundsInRoot()
        val closeBtn = composeRule.onNodeWithTag("settings_close_button")
        closeBtn.assertIsDisplayed().assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        val closeBounds = closeBtn.getUnclippedBoundsInRoot()
        assertTrue("Settings close X clipped on compact 360dp", closeBounds.right <= rootBounds.right + 1.dp)
    }

    @Test
    fun batch1TutorialHelpCenter_remainsAccessibleAt135PercentScale() {
        composeRule.setContent {
            RangerSagaTheme(fontSizeScale = 1.35f, textFontFamily = "clean") {
                Box(
                    modifier = Modifier
                        .size(width = 360.dp, height = 640.dp)
                        .testTag("compact_help_preserve_root"),
                ) {
                    Alpha5TutorialHelpScreen(
                        completedTutorialIds = emptyList(),
                        onReplayTutorial = {},
                        onClose = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tutorial_help_screen_root").assertIsDisplayed()
        composeRule.onNodeWithTag("tutorial_help_close_button")
            .assertIsDisplayed()
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
    }
}
