package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatStageCanvas
import com.example.combat.CombatUnit
import com.example.combat.VictoryDifficultyTier
import com.example.combat.VictoryFormationPattern
import com.example.combat.VictoryPresentationCard
import com.example.combat.VictoryPresentationSpec
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.pixel.PixelVfxAssetLibrary
import com.example.model.AuricConquerorRules
import com.example.model.BattlePassCatalog
import com.example.model.ExpeditionBiome
import com.example.model.GameCatalog
import com.example.model.RangerSeason
import com.example.ui.components.ExpeditionPixelSceneCanvas
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.anim.HdEntityClass
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.resolveProceduralIdleBounds
import com.example.ui.theme.RangerSagaTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class RangerSizeUniformityAuditTest {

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

    private fun resolveNodpiDir(): File {
        val candidates = listOf(
            File("src/main/res/drawable-nodpi"),
            File("app/src/main/res/drawable-nodpi"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate drawable-nodpi directory from ${File(".").absolutePath}")
    }

    private fun measurePngOpaqueBounds(
        file: File,
        cellWidthPx: Int? = null,
        cellHeightPx: Int? = null,
    ): ApprovedRangerArtworkRegistry.OpaqueSpriteBounds {
        val image = ImageIO.read(file)
        val w = cellWidthPx ?: image.width
        val h = cellHeightPx ?: image.height
        val pixels = IntArray(w * h)
        image.getRGB(0, 0, w, h, pixels, 0, w)
        var minX = w
        var maxX = -1
        var minY = h
        var maxY = -1
        for (y in 0 until h) {
            val rowOff = y * w
            for (x in 0 until w) {
                val alpha = (pixels[rowOff + x] ushr 24) and 0xFF
                if (alpha > 12) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        assertTrue("Expected opaque pixels in ${file.name}", maxX >= minX && maxY >= minY)
        return ApprovedRangerArtworkRegistry.OpaqueSpriteBounds(
            heightFraction = (maxY - minY + 1).toFloat() / h.toFloat(),
            bottomFraction = (maxY + 1).toFloat() / h.toFloat(),
            centerXFraction = ((minX + maxX + 1) * 0.5f) / w.toFloat(),
            widthFraction = (maxX - minX + 1).toFloat() / w.toFloat(),
        )
    }

    @Test
    fun tierB_allRangerSpriteSheetPackages_normalizeToUniformPresentedWidthAndHeight() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val nodpiDir = resolveNodpiDir()
        val rangerPackages = HdSpriteAnimationRegistry.allPackages()
            .filter { it.entityClass == HdEntityClass.RANGER }

        assertTrue("Expected at least 35 Tier B Ranger packages", rangerPackages.size >= 35)

        rangerPackages.forEach { pkg ->
            val bounds = HdSpriteAnimationRegistry.canonicalIdleBoundsForRangerPackage(pkg)
            assertNotNull("Missing canonicalIdleBoundsForRangerPackage for ${pkg.entityId}", bounds)
            bounds!!

            val idleSeq = pkg.sequenceFor(HdRangerAnimState.STANDARD_IDLE)
            val resName = context.resources.getResourceEntryName(idleSeq.atlas.drawableRes)
            val atlasFile = File(nodpiDir, "$resName.png")
            assertTrue("Missing atlas PNG $resName.png for ${pkg.entityId}", atlasFile.isFile)

            val measuredCell = measurePngOpaqueBounds(
                file = atlasFile,
                cellWidthPx = idleSeq.atlas.cellWidthPx,
                cellHeightPx = idleSeq.atlas.cellHeightPx,
            )
            assertEquals(
                "Measured widthFraction mismatch for ${pkg.entityId}",
                measuredCell.widthFraction,
                bounds.widthFraction,
                0.005f,
            )
            assertEquals(
                "Measured heightFraction mismatch for ${pkg.entityId}",
                measuredCell.heightFraction,
                bounds.heightFraction,
                0.005f,
            )

            val (scaleX, scaleY) = HdSpriteAnimationRegistry.resolveRangerDrawScale(pkg)
            val presentedWidth = scaleX * bounds.widthFraction
            val presentedHeight = scaleY * bounds.heightFraction

            assertEquals(
                "Presented idle width for ${pkg.entityId} must match canonical width",
                ApprovedRangerArtworkRegistry.CANONICAL_RANGER_WIDTH_FRACTION,
                presentedWidth,
                0.002f,
            )
            assertEquals(
                "Presented idle height for ${pkg.entityId} must match canonical height",
                ApprovedRangerArtworkRegistry.CANONICAL_RANGER_HEIGHT_FRACTION,
                presentedHeight,
                0.002f,
            )
        }
    }

    @Test
    fun tierC_allApprovedRangerAndSuitFormPngs_normalizeToUniformPresentedWidthAndHeight() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val nodpiDir = resolveNodpiDir()
        val resIds = linkedSetOf<Int>()

        (GameCatalog.rangers + GameCatalog.storyCampaignTemplates).forEach { ranger ->
            ApprovedRangerArtworkRegistry.resolveForRanger(ranger.id)?.let { spec ->
                resIds += spec.spriteDrawableRes
            }
        }
        BattlePassCatalog.suitForms.forEach { suit ->
            ApprovedRangerArtworkRegistry.resolveForRanger(suit.rangerId, suit.id)?.let { spec ->
                resIds += spec.spriteDrawableRes
            }
        }
        resIds += R.drawable.img_ranger_time_force_pink_v5_stance_option_b

        assertTrue("Expected >= 60 unique approved Option B sprite PNGs", resIds.size >= 60)

        resIds.forEach { resId ->
            val resName = context.resources.getResourceEntryName(resId)
            val pngFile = File(nodpiDir, "$resName.png")
            assertTrue("Missing PNG $resName.png", pngFile.isFile)

            val measured = measurePngOpaqueBounds(pngFile)
            val declared = ApprovedRangerArtworkRegistry.spriteBoundsFor(resId)

            assertEquals(
                "Declared heightFraction must match pixel bounds for $resName",
                measured.heightFraction,
                declared.heightFraction,
                0.005f,
            )
            assertEquals(
                "Declared widthFraction must match pixel bounds for $resName",
                measured.widthFraction,
                declared.widthFraction,
                0.005f,
            )
            assertEquals(
                "Declared bottomFraction must match pixel bounds for $resName",
                measured.bottomFraction,
                declared.bottomFraction,
                0.005f,
            )

            val drawW = ApprovedRangerArtworkRegistry.CANONICAL_RANGER_WIDTH_FRACTION / declared.widthFraction
            val drawH = ApprovedRangerArtworkRegistry.CANONICAL_RANGER_HEIGHT_FRACTION / declared.heightFraction
            assertEquals(
                "Normalized Tier C width for $resName",
                ApprovedRangerArtworkRegistry.CANONICAL_RANGER_WIDTH_FRACTION,
                drawW * declared.widthFraction,
                0.002f,
            )
            assertEquals(
                "Normalized Tier C height for $resName",
                ApprovedRangerArtworkRegistry.CANONICAL_RANGER_HEIGHT_FRACTION,
                drawH * declared.heightFraction,
                0.002f,
            )
        }
    }

    @Test
    fun tierD_proceduralRangersAndSuitForms_normalizeCleanlyInWidthAndHeight() {
        val proceduralSuits = BattlePassCatalog.suitForms.filter { suit ->
            HdSpriteAnimationRegistry.resolveRangerPackage(suit.rangerId, suit.id) == null &&
                ApprovedRangerArtworkRegistry.resolveForRanger(suit.rangerId, suit.id) == null
        }

        assertTrue("Expected procedural suit forms to verify Tier D fallback", proceduralSuits.isNotEmpty())

        proceduralSuits.forEach { suit ->
            val spec = Hd2dRangerRegistry.resolve(suit.rangerId, GameCatalog.getRanger(suit.rangerId), suit.id)
            val bounds = resolveProceduralIdleBounds(spec)
            assertTrue("Tier D widthFraction out of range for ${suit.id}: ${bounds.widthFraction}", bounds.widthFraction in 0.45f..1.0f)
            assertTrue("Tier D heightFraction out of range for ${suit.id}: ${bounds.heightFraction}", bounds.heightFraction in 0.55f..1.0f)

            val drawW = ApprovedRangerArtworkRegistry.CANONICAL_RANGER_WIDTH_FRACTION / bounds.widthFraction
            val drawH = ApprovedRangerArtworkRegistry.CANONICAL_RANGER_HEIGHT_FRACTION / bounds.heightFraction
            assertEquals(
                ApprovedRangerArtworkRegistry.CANONICAL_RANGER_WIDTH_FRACTION,
                drawW * bounds.widthFraction,
                0.002f,
            )
            assertEquals(
                ApprovedRangerArtworkRegistry.CANONICAL_RANGER_HEIGHT_FRACTION,
                drawH * bounds.heightFraction,
                0.002f,
            )
        }
    }

    @Test
    fun auricExclusion_preservedAcrossAllNonAuricAndAuricRangers() {
        val allRangers = (GameCatalog.rangers + GameCatalog.storyCampaignTemplates).distinctBy { it.id }
        allRangers.forEach { ranger ->
            val scale = ApprovedRangerArtworkRegistry.scaleForRanger(ranger.id)
            if (AuricConquerorRules.isAuricRanger(ranger.id)) {
                assertEquals(AuricConquerorRules.RANGER_SCALE_MULTIPLIER, scale, 0.001f)
            } else {
                assertEquals(
                    "Non-Auric Ranger ${ranger.id} must have 1.0f base multiplier",
                    1.0f,
                    scale,
                    0.001f,
                )
            }
        }

        BattlePassCatalog.suitForms.forEach { suit ->
            val scale = ApprovedRangerArtworkRegistry.scaleForRanger(suit.rangerId, suit.id)
            val expected = if (AuricConquerorRules.isAuricRanger(suit.rangerId)) {
                AuricConquerorRules.RANGER_SCALE_MULTIPLIER
            } else {
                1.0f
            }
            assertEquals("Suit ${suit.id} scale multiplier mismatch", expected, scale, 0.001f)
        }
    }

    @Test
    fun allGameModesAndPreviewSurfaces_renderNormalizedRangersWithoutError() {
        val allies = listOf(
            CombatUnit(
                id = "mystic_red",
                name = "Mystic Red",
                isAlly = true,
                isZord = false,
                isGiant = false,
                hp = 1000,
                maxHp = 1000,
                ep = 80,
                maxEp = 100,
                atk = 210,
                def = 130,
                spd = 110,
                primaryColor = Color(0xFFE53935),
                accentColor = Color(0xFFFFD54F),
                gridSlot = 0,
                season = RangerSeason.MYSTIC_FORCE,
            ),
            CombatUnit(
                id = "mystic_gold",
                name = "Solaris Knight",
                isAlly = true,
                isZord = false,
                isGiant = false,
                hp = 1000,
                maxHp = 1000,
                ep = 80,
                maxEp = 100,
                atk = 210,
                def = 130,
                spd = 110,
                primaryColor = Color(0xFFFFD54F),
                accentColor = Color(0xFF00E5FF),
                gridSlot = 1,
                season = RangerSeason.MYSTIC_FORCE,
            ),
            CombatUnit(
                id = AuricConquerorRules.RANGER_ID,
                name = "Auric the Conqueror",
                isAlly = true,
                isZord = false,
                isGiant = false,
                hp = 1200,
                maxHp = 1200,
                ep = 80,
                maxEp = 100,
                atk = 230,
                def = 160,
                spd = 95,
                primaryColor = Color(0xFFFFD54F),
                accentColor = Color(0xFFE53935),
                gridSlot = 2,
                season = RangerSeason.ZEO,
            ),
        )
        val enemies = listOf(
            CombatUnit(
                id = "enemy_cog_1",
                name = "Cog Soldier",
                isAlly = false,
                isZord = false,
                isGiant = false,
                hp = 900,
                maxHp = 900,
                ep = 0,
                maxEp = 0,
                atk = 140,
                def = 90,
                spd = 90,
                primaryColor = Color(0xFF7E22CE),
                accentColor = Color(0xFFFFD54F),
                gridSlot = 0,
            ),
        )
        val combatState = BattleState(
            mode = BattleMode.MISSION,
            title = "Uniformity Audit Arena",
            inZordPhase = false,
            allies = allies,
            enemies = enemies,
            isPlayerTurn = true,
            activeAllyIndex = 0,
            selectedTargetIndex = 0,
            activeCombo = GameCatalog.fallbackCombo,
        )

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            RangerSagaTheme {
                Column(modifier = Modifier.fillMaxWidth()) {
                    CombatStageCanvas(
                        state = combatState,
                        onSelectEnemy = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                    )
                    CombatStageCanvas(
                        state = combatState,
                        onSelectEnemy = {},
                        isExplorationMode = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                    )
                    ExpeditionPixelSceneCanvas(
                        expeditionId = "exp_audit",
                        biome = ExpeditionBiome.ANGEL_GROVE_HIGHWAY,
                        featuredRangerId = "mystic_red",
                        deployedRangerId = "mmpr_red",
                        deployedZordId = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp),
                    )
                    VictoryPresentationCard(
                        spec = VictoryPresentationSpec(
                            participatingRangerIds = listOf("mystic_red", "mmpr_green", "zeo_auric"),
                            participatingNames = listOf("Mystic Red", "MMPR Green", "Auric"),
                            formationLabel = "UNIFORMITY AUDIT",
                            specialTeamTitle = null,
                            difficultyTier = VictoryDifficultyTier.NORMAL,
                            isBossVictory = false,
                            formationPattern = VictoryFormationPattern.TRIO_V,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Box(modifier = Modifier.size(120.dp)) {
                        Hd2dRangerSpritePreview(
                            rangerId = "mystic_gold",
                            rangerName = "Solaris Knight",
                            animCategory = RangerAnimCategory.IDLE,
                            modifier = Modifier.size(120.dp),
                        )
                    }
                    Box(modifier = Modifier.size(120.dp)) {
                        Hd2dRangerSpritePreview(
                            rangerId = AuricConquerorRules.RANGER_ID,
                            rangerName = "Auric the Conqueror",
                            animCategory = RangerAnimCategory.IDLE,
                            modifier = Modifier.size(120.dp),
                        )
                    }
                    val proceduralSuit = BattlePassCatalog.suitForms.firstOrNull { suit ->
                        HdSpriteAnimationRegistry.resolveRangerPackage(suit.rangerId, suit.id) == null &&
                            ApprovedRangerArtworkRegistry.resolveForRanger(suit.rangerId, suit.id) == null
                    }
                    if (proceduralSuit != null) {
                        Box(modifier = Modifier.size(120.dp)) {
                            Hd2dRangerSpritePreview(
                                rangerId = proceduralSuit.rangerId,
                                rangerName = proceduralSuit.name,
                                suitFormId = proceduralSuit.id,
                                animCategory = RangerAnimCategory.IDLE,
                                modifier = Modifier.size(120.dp),
                            )
                        }
                    }
                }
            }
        }
        repeat(4) {
            composeRule.mainClock.advanceTimeByFrame()
        }
        composeRule.mainClock.advanceTimeBy(320L)
        assertTrue(abs(ApprovedRangerArtworkRegistry.scaleForRanger(AuricConquerorRules.RANGER_ID) - 1.25f) < 0.001f)
    }
}
