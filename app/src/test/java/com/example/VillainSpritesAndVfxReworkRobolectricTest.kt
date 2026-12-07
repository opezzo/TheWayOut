package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatUnit
import com.example.combat.CombatVfxState
import com.example.combat.VfxKind
import com.example.combat.vfx.CombatVfxEvent
import com.example.combat.vfx.CombatVfxEventBridge
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.pixel.PixelEnemyFactionEffectInstance
import com.example.combat.vfx.pixel.PixelVfxAssetCompositionResolver
import com.example.combat.vfx.pixel.PixelVfxAssetLibrary
import com.example.combat.vfx.pixel.PixelVfxBuffer
import com.example.combat.vfx.pixel.VfxVisualIdentityResolver
import com.example.model.CombatCodexCatalog
import com.example.model.EnemyFaction
import com.example.model.EnemyVisualTier
import com.example.model.GameCatalog
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VillainSpritesAndVfxReworkRobolectricTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        PixelVfxAssetLibrary.bindContext(context)
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
    }

    @After
    fun tearDown() {
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
    }

    @Test
    fun batch1ApprovedZeddSprites_resolveAccuratelyAndTyrannodroneNotStolen() {
        val lordZedd = OverhaulPipelineCatalog.resolveForEnemy("lord_zedd", "Lord Zedd")
        val zPutty = OverhaulPipelineCatalog.resolveForEnemy("zputty_patroller", "Z-Putty Patroller")
        val scorpina = OverhaulPipelineCatalog.resolveForEnemy("scorpina", "Scorpina")
        val pirantis = OverhaulPipelineCatalog.resolveForEnemy("pirantishead", "Pirantishead")
        val saliguana = OverhaulPipelineCatalog.resolveForEnemy("saliguana", "Saliguana")
        val tyranno = OverhaulPipelineCatalog.resolveForEnemy("tyrannodrone", "Tyrannodrone")

        assertNotNull(lordZedd)
        assertNotNull(zPutty)
        assertNotNull(scorpina)
        assertNotNull(pirantis)
        assertNotNull(saliguana)
        assertNotNull(tyranno)

        assertEquals("lord_zedd", lordZedd!!.enemyKey)
        assertEquals("zputty_patroller", zPutty!!.enemyKey)
        assertEquals("scorpina", scorpina!!.enemyKey)
        assertEquals("pirantishead", pirantis!!.enemyKey)
        assertEquals("saliguana", saliguana!!.enemyKey)
        assertEquals("tyrannodrone", tyranno!!.enemyKey)

        // Ensure all 5 Batch 1 drawables decode as clean transparent 1024x1024 RGBA assets
        listOf(lordZedd, zPutty, scorpina, pirantis, saliguana).forEach { spec ->
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val bmp = BitmapFactory.decodeResource(context.resources, spec.spriteDrawableRes, opts)
            assertNotNull("Expected bitmap for ${spec.enemyKey}", bmp)
            assertEquals("Sprite ${spec.enemyKey} must be 1024w", 1024, bmp.width)
            assertEquals("Sprite ${spec.enemyKey} must be 1024h", 1024, bmp.height)
            assertEquals("Corner (0,0) must be transparent for ${spec.enemyKey}", 0, android.graphics.Color.alpha(bmp.getPixel(0, 0)))
        }
    }

    @Test
    fun batch2ApprovedSpaceAndGalaxySprites_resolveAccuratelyAndDecodeTransparent() {
        val ecliptor = OverhaulPipelineCatalog.resolveForEnemy("sp_major_ecliptor", "Cyber-Ecliptor")
        val darkonda = OverhaulPipelineCatalog.resolveForEnemy("mw_darkonda", "Darkonda")
        val astronema = OverhaulPipelineCatalog.resolveForEnemy("sp_major_astronema", "Astronema")
        val quantron = OverhaulPipelineCatalog.resolveForEnemy("sp_quantron_guard", "Quantron Royal Guard")
        val trakeena = OverhaulPipelineCatalog.resolveForEnemy("cg_trakeena", "Trakeena")

        listOf(
            "ecliptor" to ecliptor,
            "darkonda" to darkonda,
            "astronema" to astronema,
            "quantron" to quantron,
            "trakeena" to trakeena,
        ).forEach { (expectedKey, spec) ->
            assertNotNull("Expected spec for $expectedKey", spec)
            assertEquals(expectedKey, spec!!.enemyKey)
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val bmp = BitmapFactory.decodeResource(context.resources, spec.spriteDrawableRes, opts)
            assertNotNull("Expected bitmap for $expectedKey", bmp)
            assertEquals(1024, bmp.width)
            assertEquals(1024, bmp.height)
            assertEquals("Corner (0,0) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(0, 0)))
        }
    }

    @Test
    fun batch3ApprovedTroobianSprites_resolveWithBlueAndOrangePrecedence() {
        val krybot = OverhaulPipelineCatalog.resolveForEnemy("krybot_trooper", "Krybot Trooper")
        val blueKrybot = OverhaulPipelineCatalog.resolveForEnemy("major_blue_krybot", "Blue-Head Krybot")
        val orangeKrybot = OverhaulPipelineCatalog.resolveForEnemy("major_orange_krybot", "Orange-Head Krybot")
        val morgana = OverhaulPipelineCatalog.resolveForEnemy("major_morgana", "Morgana")
        val gruumm = OverhaulPipelineCatalog.resolveForEnemy("boss_gruumm", "Emperor Gruumm")

        listOf(
            "krybot_trooper" to krybot,
            "blue_head_krybot" to blueKrybot,
            "orange_head_krybot" to orangeKrybot,
            "morgana" to morgana,
            "emperor_gruumm" to gruumm,
        ).forEach { (expectedKey, spec) ->
            assertNotNull("Expected spec for $expectedKey", spec)
            assertEquals(expectedKey, spec!!.enemyKey)
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val bmp = BitmapFactory.decodeResource(context.resources, spec.spriteDrawableRes, opts)
            assertNotNull("Expected bitmap for $expectedKey", bmp)
            assertEquals(1024, bmp.width)
            assertEquals(1024, bmp.height)
            assertEquals("Corner (0,0) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(0, 0)))
        }
    }

    @Test
    fun all22VillainVfxSheets_decodeTransparent768x192_andGroupBCountPreservedAt32() {
        assertEquals(32, PixelVfxAssetLibrary.GROUP_B_ASSET_KEYS.size)
        assertEquals(22, PixelVfxAssetLibrary.VILLAIN_VFX_ASSET_KEYS.size)

        PixelVfxAssetLibrary.VILLAIN_VFX_ASSET_KEYS.forEach { key ->
            val sheet = PixelVfxAssetLibrary.getSheet(key, context)
            assertNotNull("Expected villain VFX sheet $key", sheet)
            assertEquals(768, sheet!!.bitmap.width)
            assertEquals(192, sheet.bitmap.height)
            assertEquals(8, sheet.columns)
            assertEquals(2, sheet.rows)
            assertEquals(16, sheet.totalFrames)
            assertEquals("Corner alpha must be 0 for $key", 0, android.graphics.Color.alpha(sheet.bitmap.getPixel(0, 0)))
        }
    }

    @Test
    fun everyVillainProfileAndAttackPattern_usesExclusivelyNewVillainVfxAssets() {
        val villainKeySet = PixelVfxAssetLibrary.VILLAIN_VFX_ASSET_KEYS.toSet()
        val mgr = CombatVfxManager(VfxQualityPreset.HIGH)

        // Audit every codex profile + additional story/tower villains
        val auditCases = mutableListOf<Triple<String, EnemyFaction, List<String>>>()
        CombatCodexCatalog.profiles.forEach { profile ->
            auditCases += Triple(profile.enemyKey, profile.faction, profile.attackPatterns.ifEmpty { listOf("Attack") })
        }
        auditCases += Triple("ecliptor", EnemyFaction.ZEDDS_EMPIRE, listOf("Dark Sabre Sever", "Cyber Optic Beam"))
        auditCases += Triple("darkonda", EnemyFaction.ZEDDS_EMPIRE, listOf("Venomous Ambush"))
        auditCases += Triple("astronema", EnemyFaction.ZEDDS_EMPIRE, listOf("Wrath Staff Decree"))
        auditCases += Triple("quantron", EnemyFaction.ZEDDS_EMPIRE, listOf("Curved Blade Volley"))
        auditCases += Triple("koragg", EnemyFaction.GRID_ANOMALIES, listOf("Dark Magic Wolf Slash"))
        auditCases += Triple("mesogog", EnemyFaction.MESOGOG_LAB, listOf("Telepathic Mutagen Wave"))

        auditCases.forEach { (enemyKey, faction, moves) ->
            moves.forEach { moveName ->
                val event = CombatVfxEvent(
                    eventId = 100L,
                    eventType = CombatVfxEventType.ATTACK_CONNECTED,
                    attackerId = enemyKey,
                    targetIds = listOf("mmpr_red"),
                    primaryColor = RangerCrimson,
                    secondaryColor = MorphinGold,
                    vfxKind = VfxKind.ENEMY_ABILITY,
                    abilityName = moveName,
                    enemyFaction = faction,
                    enemyTier = EnemyVisualTier.MAJOR_ELITE,
                    enemyCodexKey = enemyKey,
                )
                val inst = mgr.dispatch(event).firstOrNull()
                assertNotNull("Expected ActiveVfxInstance for $enemyKey/$moveName", inst)
                val resolved = VfxVisualIdentityResolver.resolve(inst!!.identity)
                val recipe = PixelVfxAssetCompositionResolver.resolveRecipe(inst, resolved)

                assertTrue(
                    "Recipe ${recipe.recipeId} for $enemyKey/$moveName must start with recipe_villain_",
                    recipe.recipeId.startsWith("recipe_villain_"),
                )
                assertTrue(
                    "Recipe ${recipe.recipeId} for $enemyKey/$moveName must have at least 1 asset layer",
                    recipe.layers.isNotEmpty(),
                )
                assertEquals(false, recipe.includeSpriteFusionPowerUp)
                assertEquals(false, recipe.includeSpriteFusionHolyLight)
                assertEquals(false, recipe.includeSpriteFusionShieldDome)
                recipe.layers.forEach { layer ->
                    assertTrue(
                        "Villain recipe ${recipe.recipeId} used non-villain asset ${layer.assetKey}!",
                        layer.assetKey in villainKeySet,
                    )
                }
            }
        }
    }

    @Test
    fun distinctVillainAbilities_produceDistinctRecipesAndRenderSignatures() {
        val mgr = CombatVfxManager(VfxQualityPreset.HIGH)

        fun recipeIdFor(key: String, move: String, faction: EnemyFaction): String {
            val inst = mgr.dispatch(
                CombatVfxEvent(
                    eventId = 55L,
                    eventType = CombatVfxEventType.ATTACK_CONNECTED,
                    attackerId = key,
                    targetIds = listOf("mmpr_red"),
                    primaryColor = Color.Red,
                    secondaryColor = Color.Cyan,
                    vfxKind = VfxKind.ENEMY_ABILITY,
                    abilityName = move,
                    enemyFaction = faction,
                    enemyTier = EnemyVisualTier.BOSS,
                    enemyCodexKey = key,
                ),
            ).first()
            return PixelVfxAssetCompositionResolver.resolveRecipe(inst, VfxVisualIdentityResolver.resolve(inst.identity)).recipeId
        }

        // Lord Zedd distinct moves
        val zeddBolt = recipeIdFor("lord_zedd", "Z-Staff Crimson Bolt", EnemyFaction.ZEDDS_EMPIRE)
        val zeddSiphon = recipeIdFor("lord_zedd", "Emperor's Grid Siphon", EnemyFaction.ZEDDS_EMPIRE)
        val zeddThrone = recipeIdFor("lord_zedd", "Dark Throne Eruption", EnemyFaction.ZEDDS_EMPIRE)
        assertEquals(3, setOf(zeddBolt, zeddSiphon, zeddThrone).size)

        // Snizzard distinct moves
        val snizzardArrow = recipeIdFor("snizzard", "Serpent Arrow Volley", EnemyFaction.RITAS_ARMADA)
        val snizzardLash = recipeIdFor("snizzard", "Venomous Lash", EnemyFaction.RITAS_ARMADA)
        assertNotEquals(snizzardArrow, snizzardLash)

        // King Mondo distinct moves
        val mondoDamocles = recipeIdFor("king_mondo", "Sword of Damocles Cleave", EnemyFaction.MACHINE_EMPIRE)
        val mondoGearquake = recipeIdFor("king_mondo", "Imperial Gearquake", EnemyFaction.MACHINE_EMPIRE)
        assertNotEquals(mondoDamocles, mondoGearquake)

        // CombatVfxEventBridge propagates enemyCodexKey and abilityName
        val enemy = CombatUnit(
            id = "pirantis_1",
            name = "Pirantishead",
            isAlly = false,
            isZord = false,
            isGiant = false,
            hp = 400,
            maxHp = 400,
            ep = 50,
            maxEp = 50,
            atk = 60,
            def = 40,
            spd = 50,
            primaryColor = Color(0xFF0096C7),
            accentColor = Color.Cyan,
            codexKey = "pirantishead",
        )
        val ally = CombatUnit(
            id = "mmpr_red",
            name = "Red Ranger",
            isAlly = true,
            isZord = false,
            isGiant = false,
            hp = 500,
            maxHp = 500,
            ep = 80,
            maxEp = 80,
            atk = 70,
            def = 50,
            spd = 55,
            primaryColor = RangerCrimson,
            accentColor = Color.White,
        )
        val state = BattleState(
            mode = BattleMode.MISSION,
            title = "Pirantishead Audit",
            inZordPhase = false,
            allies = listOf(ally),
            enemies = listOf(enemy),
            activeCombo = GameCatalog.fallbackCombo,
        )
        val vfxState = CombatVfxState(
            id = 77L,
            kind = VfxKind.ENEMY_ABILITY,
            attackerId = enemy.id,
            targetIds = listOf(ally.id),
            primaryColor = enemy.primaryColor,
            secondaryColor = Color.Cyan,
            abilityName = "Sonic Flute Jam",
            enemyCodexKey = "pirantishead",
        )
        val bridged = CombatVfxEventBridge.toPrimaryCombatEvent(vfxState, state)
        assertEquals("pirantishead", bridged.enemyCodexKey)
        assertEquals("Sonic Flute Jam", bridged.abilityName)
        assertEquals(EnemyFaction.ZEDDS_EMPIRE, bridged.enemyFaction)

        // PixelEnemyFactionEffectInstance with enemyCodexKey renders sonic rings cleanly
        val buf = PixelVfxBuffer(320, 220)
        val fx = PixelEnemyFactionEffectInstance(
            id = "fx_pirantis",
            origin = Offset(250f, 110f),
            targets = listOf(Offset(80f, 115f)),
            pattern = VfxRenderPattern.ENEMY_FACTION_BEAM,
            primaryColor = PixelVfxBuffer.argb(255, 0, 150, 199),
            secondaryColor = PixelVfxBuffer.argb(255, 56, 246, 255),
            enemyFaction = EnemyFaction.ZEDDS_EMPIRE,
            enemyTier = EnemyVisualTier.LESSER_ELITE,
            enemyCodexKey = "pirantishead",
            abilityName = "Sonic Flute Jam",
        )
        fx.setProgress(0.45f)
        fx.render(buf)
        assertTrue(buf.pixels.count { it != 0 } > 100)
    }
}
