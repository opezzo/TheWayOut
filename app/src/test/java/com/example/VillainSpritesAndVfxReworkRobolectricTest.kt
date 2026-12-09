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
    fun batch4ApprovedDrakkonRegimeSprites_resolveAccuratelyAndDecodeTransparent() {
        val drakkon = OverhaulPipelineCatalog.resolveForEnemy("boss_lord_drakkon", "Lord Drakkon")
        val slayer = OverhaulPipelineCatalog.resolveForEnemy("major_ranger_slayer", "Ranger Slayer")
        val psychoRed = OverhaulPipelineCatalog.resolveForEnemy("major_psycho_red", "Psycho Red")
        val sentry = OverhaulPipelineCatalog.resolveForEnemy("sentry_mastodon", "Mastodon Sentry")
        val dragonGuard = OverhaulPipelineCatalog.resolveForEnemy("major_drakkon_guard", "Black Dragon Guard")
        val finster5 = OverhaulPipelineCatalog.resolveForEnemy("major_finster5", "Finster-5")

        // Precedence guards: non-Drakkon enemies must not be stolen by lord_drakkon
        assertEquals("grid_colossus", OverhaulPipelineCatalog.resolveForEnemy("drakkon_titan", "Grid Colossus Mk-X")?.enemyKey)
        assertEquals(null, OverhaulPipelineCatalog.resolveForEnemy("wf_falcon_sentry", "Corrupted Sky Sentry"))
        assertEquals("tyrannodrone", OverhaulPipelineCatalog.resolveForEnemy("tyrannodrone", "Tyrannodrone")?.enemyKey)
        assertEquals("ranger_sentry", dragonGuard?.enemyKey)

        listOf(
            "lord_drakkon" to drakkon,
            "ranger_slayer" to slayer,
            "psycho_red" to psychoRed,
            "ranger_sentry" to sentry,
            "finster_5" to finster5,
        ).forEach { (expectedKey, spec) ->
            assertNotNull("Expected spec for $expectedKey", spec)
            assertEquals(expectedKey, spec!!.enemyKey)
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val bmp = BitmapFactory.decodeResource(context.resources, spec.spriteDrawableRes, opts)
            assertNotNull("Expected bitmap for $expectedKey", bmp)
            assertEquals(1024, bmp.width)
            assertEquals(1024, bmp.height)
            assertEquals("Top-left (0,0) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(0, 0)))
            assertEquals("Bottom-right (1023,1023) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(1023, 1023)))
        }

        // Enclosed negative-space pocket verification on Ranger Slayer & Finster-5
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val slayerBmp = BitmapFactory.decodeResource(context.resources, slayer!!.spriteDrawableRes, opts)
        assertEquals("Ranger Slayer upper bowstring triangle must be transparent", 0, android.graphics.Color.alpha(slayerBmp.getPixel(376, 309)))
        assertEquals("Ranger Slayer lower bowstring triangle must be transparent", 0, android.graphics.Color.alpha(slayerBmp.getPixel(373, 570)))
        assertEquals("Ranger Slayer cape tear hole must be transparent", 0, android.graphics.Color.alpha(slayerBmp.getPixel(798, 777)))

        val finsterBmp = BitmapFactory.decodeResource(context.resources, finster5!!.spriteDrawableRes, opts)
        assertEquals("Finster-5 left armpit pocket must be transparent", 0, android.graphics.Color.alpha(finsterBmp.getPixel(684, 587)))
    }

    @Test
    fun batch5ApprovedLostGalaxyAndVelocifighterSprites_resolveAccuratelyAndDecodeTransparent() {
        val villamax = OverhaulPipelineCatalog.resolveForEnemy("cg_villamax", "Villamax Vanguard")
        val stingwinger = OverhaulPipelineCatalog.resolveForEnemy("cg_sting_1", "Stingwing Sky Raider")
        val treacheron = OverhaulPipelineCatalog.resolveForEnemy("cg_treacheron", "Treacheron")
        val deviot = OverhaulPipelineCatalog.resolveForEnemy("cgf_guard_2", "Deviot Sky Enforcer")
        val velocifighterLead = OverhaulPipelineCatalog.resolveForEnemy("act3_velocifighter_lead", "Velocifighter Raider")
        val flotillaVanguard = OverhaulPipelineCatalog.resolveForEnemy("act3_velocifighter_flotilla_1", "Flotilla Fighter Vanguard")

        // Precedence & non-collision guards
        assertEquals("velocifighter", velocifighterLead?.enemyKey)
        assertEquals("velocifighter", flotillaVanguard?.enemyKey)
        assertEquals("dark_fortress_dreadnought", OverhaulPipelineCatalog.resolveForEnemy("dark_fortress_dreadnought", "Dark Fortress Dreadnought")?.enemyKey)
        assertEquals("dark_fortress_dreadnought", OverhaulPipelineCatalog.resolveForEnemy("act3_quantron_patrol_cruiser", "Quantron Patrol Cruiser")?.enemyKey)
        assertEquals("dark_fortress_dreadnought", OverhaulPipelineCatalog.resolveForEnemy("act3_in_space_flotilla_flag", "Quantron Destroyer Flotilla")?.enemyKey)
        assertNotEquals("stingwinger", OverhaulPipelineCatalog.resolveForEnemy("cgf_giant_stinger", "Stinger Sky-Dreadnought")?.enemyKey)

        listOf(
            "villamax" to villamax,
            "stingwinger" to stingwinger,
            "treacheron" to treacheron,
            "deviot" to deviot,
            "velocifighter" to velocifighterLead,
        ).forEach { (expectedKey, spec) ->
            assertNotNull("Expected spec for $expectedKey", spec)
            assertEquals(expectedKey, spec!!.enemyKey)
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val bmp = BitmapFactory.decodeResource(context.resources, spec.spriteDrawableRes, opts)
            assertNotNull("Expected bitmap for $expectedKey", bmp)
            assertEquals(1024, bmp.width)
            assertEquals(1024, bmp.height)
            assertEquals("Top-left (0,0) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(0, 0)))
            assertEquals("Bottom-right (1023,1023) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(1023, 1023)))
        }

        val opts = BitmapFactory.Options().apply { inScaled = false }
        val villamaxBmp = BitmapFactory.decodeResource(context.resources, villamax!!.spriteDrawableRes, opts)
        assertEquals("Villamax inner arm-torso pocket must be transparent", 0, android.graphics.Color.alpha(villamaxBmp.getPixel(443, 633)))
        val stingwingerBmp = BitmapFactory.decodeResource(context.resources, stingwinger!!.spriteDrawableRes, opts)
        assertEquals("Stingwinger left armpit pocket must be transparent", 0, android.graphics.Color.alpha(stingwingerBmp.getPixel(655, 570)))
    }

    @Test
    fun batch6ApprovedClassicBossesAndGeneralsSprites_resolveAccuratelyAndDecodeTransparent() {
        val elgar = OverhaulPipelineCatalog.resolveForEnemy("mw_elgar", "Elgar Sky Raider")
        val furio = OverhaulPipelineCatalog.resolveForEnemy("cg_furio_lt", "Radster Sky Vanguard")
        val rito = OverhaulPipelineCatalog.resolveForEnemy("nj_major_rito", "Rito Revolto")
        val vile = OverhaulPipelineCatalog.resolveForEnemy("nj_boss_vile", "Master Vile")
        val serpentera = OverhaulPipelineCatalog.resolveForEnemy("giant_serpentera", "Serpentera Dreadnought")

        // Additional campaign & codex aliases resolve accurately without collisions
        assertEquals("rito_revolto", OverhaulPipelineCatalog.resolveForEnemy("wf_rito_sky", "Rito Revolto")?.enemyKey)
        assertEquals("rito_revolto", OverhaulPipelineCatalog.resolveForEnemy("spec_harbor_rito", "Rito Bone Commando")?.enemyKey)
        assertEquals("master_vile", OverhaulPipelineCatalog.resolveForEnemy("wf_master_vile", "Master Vile")?.enemyKey)
        assertEquals("serpentera", OverhaulPipelineCatalog.resolveForEnemy("serpentera_eclipse", "Serpentera Eclipse Dreadnought")?.enemyKey)

        listOf(
            "elgar" to elgar,
            "furio" to furio,
            "rito_revolto" to rito,
            "master_vile" to vile,
            "serpentera" to serpentera,
        ).forEach { (expectedKey, spec) ->
            assertNotNull("Expected spec for $expectedKey", spec)
            assertEquals(expectedKey, spec!!.enemyKey)
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val bmp = BitmapFactory.decodeResource(context.resources, spec.spriteDrawableRes, opts)
            assertNotNull("Expected bitmap for $expectedKey", bmp)
            assertEquals(1024, bmp.width)
            assertEquals(1024, bmp.height)
            assertEquals("Top-left (0,0) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(0, 0)))
            assertEquals("Bottom-right (1023,1023) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(1023, 1023)))
        }

        val opts = BitmapFactory.Options().apply { inScaled = false }
        val elgarBmp = BitmapFactory.decodeResource(context.resources, elgar!!.spriteDrawableRes, opts)
        assertEquals("Elgar left armpit pocket must be transparent", 0, android.graphics.Color.alpha(elgarBmp.getPixel(742, 592)))
        assertEquals("Elgar sword guard pocket must be transparent", 0, android.graphics.Color.alpha(elgarBmp.getPixel(305, 629)))

        val furioBmp = BitmapFactory.decodeResource(context.resources, furio!!.spriteDrawableRes, opts)
        assertEquals("Furio left armpit pocket must be transparent", 0, android.graphics.Color.alpha(furioBmp.getPixel(695, 537)))
        assertEquals("Furio right armpit pocket must be transparent", 0, android.graphics.Color.alpha(furioBmp.getPixel(385, 545)))

        val ritoBmp = BitmapFactory.decodeResource(context.resources, rito!!.spriteDrawableRes, opts)
        assertEquals("Rito ribcage-arm pocket must be transparent", 0, android.graphics.Color.alpha(ritoBmp.getPixel(722, 504)))

        val vileBmp = BitmapFactory.decodeResource(context.resources, vile!!.spriteDrawableRes, opts)
        assertEquals("Master Vile staff-boot pocket must be transparent", 0, android.graphics.Color.alpha(vileBmp.getPixel(408, 864)))
        assertEquals("Master Vile cape tear pocket must be transparent", 0, android.graphics.Color.alpha(vileBmp.getPixel(304, 765)))

        val serpBmp = BitmapFactory.decodeResource(context.resources, serpentera!!.spriteDrawableRes, opts)
        assertEquals("Serpentera coiled tail loop must be transparent", 0, android.graphics.Color.alpha(serpBmp.getPixel(670, 706)))
    }

    @Test
    fun batch7ApprovedCodexTitansAndGeneralsSprites_resolveAccuratelyAndDecodeTransparent() {
        val cyclopsis = OverhaulPipelineCatalog.resolveForEnemy("cyclopsis", "Cyclopsis Dreadnought")
        val omni = OverhaulPipelineCatalog.resolveForEnemy("giant_omni_titan", "Omni-Magnificence Titan")
        val colossus = OverhaulPipelineCatalog.resolveForEnemy("giant_grid_colossus", "Grid Colossus Mk-X")
        val daiShi = OverhaulPipelineCatalog.resolveForEnemy("dai_shi_general", "Dai Shi Phantom General")
        val zurgane = OverhaulPipelineCatalog.resolveForEnemy("spec_zurgane", "General Zurgane")

        // Additional alias checks & non-collision guards
        assertEquals("cyclopsis", OverhaulPipelineCatalog.resolveForEnemy("spec_cyclopsis_mk2", "Orbital Cyclopsis Mk-II")?.enemyKey)
        assertEquals("cyclopsis", OverhaulPipelineCatalog.resolveForEnemy("wff_giant_cyclopsis_sky", "Sky-Dreadnought Construct")?.enemyKey)
        assertEquals("grid_colossus", OverhaulPipelineCatalog.resolveForEnemy("spec_drakkon_titan", "Grid Colossus Mk-X")?.enemyKey)
        assertEquals("omni_titan", OverhaulPipelineCatalog.resolveForEnemy("arena_std_colossus", "Grand Arena Omni-Colossus")?.enemyKey)
        assertEquals("general_zurgane", OverhaulPipelineCatalog.resolveForEnemy("spec_zurgane_colossus", "Zurgane War Colossus")?.enemyKey)

        listOf(
            "cyclopsis" to cyclopsis,
            "omni_titan" to omni,
            "grid_colossus" to colossus,
            "dai_shi_general" to daiShi,
            "general_zurgane" to zurgane,
        ).forEach { (expectedKey, spec) ->
            assertNotNull("Expected spec for $expectedKey", spec)
            assertEquals(expectedKey, spec!!.enemyKey)
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val bmp = BitmapFactory.decodeResource(context.resources, spec.spriteDrawableRes, opts)
            assertNotNull("Expected bitmap for $expectedKey", bmp)
            assertEquals(1024, bmp.width)
            assertEquals(1024, bmp.height)
            assertEquals("Top-left (0,0) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(0, 0)))
            assertEquals("Bottom-right (1023,1023) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(1023, 1023)))
        }

        val opts = BitmapFactory.Options().apply { inScaled = false }
        val omniBmp = BitmapFactory.decodeResource(context.resources, omni!!.spriteDrawableRes, opts)
        assertEquals("Omni claw pocket must be transparent", 0, android.graphics.Color.alpha(omniBmp.getPixel(188, 619)))
        assertEquals("Omni tentacle pocket must be transparent", 0, android.graphics.Color.alpha(omniBmp.getPixel(959, 543)))
        assertEquals("Omni armpit pocket must be transparent", 0, android.graphics.Color.alpha(omniBmp.getPixel(688, 485)))

        val colossusBmp = BitmapFactory.decodeResource(context.resources, colossus!!.spriteDrawableRes, opts)
        assertEquals("Grid Colossus arm-torso pocket must be transparent", 0, android.graphics.Color.alpha(colossusBmp.getPixel(616, 480)))

        val zurganeBmp = BitmapFactory.decodeResource(context.resources, zurgane!!.spriteDrawableRes, opts)
        assertEquals("Zurgane katana-torso pocket must be transparent", 0, android.graphics.Color.alpha(zurganeBmp.getPixel(384, 611)))
    }

    @Test
    fun batch8ApprovedCodexAndOverlordSprites_resolveAccuratelyAndCoverAllCodexProfiles() {
        val scorpius = OverhaulPipelineCatalog.resolveForEnemy("boss_scorpius", "Scorpius")
        val darkSpecter = OverhaulPipelineCatalog.resolveForEnemy("boss_dark_specter", "Dark Specter")
        val vexor = OverhaulPipelineCatalog.resolveForEnemy("ep_major_foe_protect", "Dread General Vexor")
        val malakor = OverhaulPipelineCatalog.resolveForEnemy("ep2_ambush_boss", "Archon Malakor")
        val guardian = OverhaulPipelineCatalog.resolveForEnemy("grid_anomaly_guardian", "Grid Anomaly Guardian")

        // Alias & precedence guards
        assertEquals("dread_general_vexor", OverhaulPipelineCatalog.resolveForEnemy("ep_giant_vexor", "Portal-Empowered Giant Vexor")?.enemyKey)
        assertEquals("archon_malakor", OverhaulPipelineCatalog.resolveForEnemy("ep2_giant_malakor", "Rift Behemoth Malakor")?.enemyKey)
        assertEquals("grid_anomaly_guardian", OverhaulPipelineCatalog.resolveForEnemy("ep_patrol_1", "Rift Patrol Striker")?.enemyKey)
        assertEquals("grid_anomaly_guardian", OverhaulPipelineCatalog.resolveForEnemy("ep2_block_3", "Corridor Overseer")?.enemyKey)
        assertEquals("grid_anomaly_guardian", OverhaulPipelineCatalog.resolveForEnemy("rd_overlord", "Rift Overlord")?.enemyKey)
        assertEquals("dark_fortress_dreadnought", OverhaulPipelineCatalog.resolveForEnemy("spec_dark_dreadnought", "Dark Specter Dreadnought")?.enemyKey)
        assertEquals("dark_specter", OverhaulPipelineCatalog.resolveForEnemy("maligore_boss", "Maligore")?.enemyKey)

        listOf(
            "scorpius" to scorpius,
            "dark_specter" to darkSpecter,
            "dread_general_vexor" to vexor,
            "archon_malakor" to malakor,
            "grid_anomaly_guardian" to guardian,
        ).forEach { (expectedKey, spec) ->
            assertNotNull("Expected spec for $expectedKey", spec)
            assertEquals(expectedKey, spec!!.enemyKey)
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val bmp = BitmapFactory.decodeResource(context.resources, spec.spriteDrawableRes, opts)
            assertNotNull("Expected bitmap for $expectedKey", bmp)
            assertEquals(1024, bmp.width)
            assertEquals(1024, bmp.height)
            assertEquals("Top-left (0,0) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(0, 0)))
            assertEquals("Bottom-right (1023,1023) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(1023, 1023)))
        }

        // Enclosed negative-space pocket verification
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val scorpiusBmp = BitmapFactory.decodeResource(context.resources, scorpius!!.spriteDrawableRes, opts)
        assertEquals("Scorpius staff-body pocket must be transparent", 0, android.graphics.Color.alpha(scorpiusBmp.getPixel(360, 662)))
        assertEquals("Scorpius tail-arm pocket must be transparent", 0, android.graphics.Color.alpha(scorpiusBmp.getPixel(650, 569)))

        val specterBmp = BitmapFactory.decodeResource(context.resources, darkSpecter!!.spriteDrawableRes, opts)
        assertEquals("Dark Specter wing-torso pocket must be transparent", 0, android.graphics.Color.alpha(specterBmp.getPixel(676, 596)))
        assertEquals("Dark Specter wing tear hole must be transparent", 0, android.graphics.Color.alpha(specterBmp.getPixel(800, 490)))

        val vexorBmp = BitmapFactory.decodeResource(context.resources, vexor!!.spriteDrawableRes, opts)
        assertEquals("Dread General Vexor cape tear slit must be transparent", 0, android.graphics.Color.alpha(vexorBmp.getPixel(323, 756)))

        val malakorBmp = BitmapFactory.decodeResource(context.resources, malakor!!.spriteDrawableRes, opts)
        assertEquals("Archon Malakor lance-boot pocket must be transparent", 0, android.graphics.Color.alpha(malakorBmp.getPixel(413, 867)))
        assertEquals("Archon Malakor cape tear hole must be transparent", 0, android.graphics.Color.alpha(malakorBmp.getPixel(828, 714)))

        // 100% Combat Codex coverage check: every CombatCodexCatalog profile now resolves to a locked Option B sprite!
        CombatCodexCatalog.profiles.forEach { profile ->
            val resolved = OverhaulPipelineCatalog.resolveForEnemy(profile.enemyKey, profile.displayName)
            assertNotNull("Combat Codex profile ${profile.enemyKey} (${profile.displayName}) must resolve to an approved Option B sprite", resolved)
        }
    }

    @Test
    fun batch9ApprovedNinjaStormSprites_resolveAccuratelyAndDecodeTransparent() {
        val kelzak = OverhaulPipelineCatalog.resolveForEnemy("spec_kelzak_1", "Kelzak Shadow Blade")
        val choobo = OverhaulPipelineCatalog.resolveForEnemy("spec_choobo_boss", "Lieutenant Choobo")
        val motodrone = OverhaulPipelineCatalog.resolveForEnemy("spec_motodrone", "Motodrone Overclock")
        val vexacus = OverhaulPipelineCatalog.resolveForEnemy("spec_vexacus_hunter", "Vexacus Bounty Vanguard")
        val lothor = OverhaulPipelineCatalog.resolveForEnemy("spec_lothor_destroyer", "Lothor Hyper-Destroyer")

        // Precedence and variant alias guards
        assertEquals("kelzak", OverhaulPipelineCatalog.resolveForEnemy("spec_choobo_guard", "Kelzak Fury Captain")?.enemyKey)
        assertEquals("kelzak", OverhaulPipelineCatalog.resolveForEnemy("spec_kelzak_assassin", "Abyssal Shadow Blade")?.enemyKey)
        assertEquals("kelzak", OverhaulPipelineCatalog.resolveForEnemy("apex_solo_kelzak", "Shadow Guard Escort")?.enemyKey)
        assertEquals("kelzak", OverhaulPipelineCatalog.resolveForEnemy("arena_kelzak", "Kelzak Shadow Scout")?.enemyKey)
        assertEquals("choobo", OverhaulPipelineCatalog.resolveForEnemy("spec_choobo_goliath", "Super-Choobo Goliath")?.enemyKey)
        assertEquals("motodrone", OverhaulPipelineCatalog.resolveForEnemy("apex_solo_motodrone", "Motodrone Challenger")?.enemyKey)
        assertEquals("vexacus", OverhaulPipelineCatalog.resolveForEnemy("apex_solo_vexacus", "Vexacus Solo Duelist")?.enemyKey)

        listOf(
            "kelzak" to kelzak,
            "choobo" to choobo,
            "motodrone" to motodrone,
            "vexacus" to vexacus,
            "lothor" to lothor,
        ).forEach { (expectedKey, spec) ->
            assertNotNull("Expected spec for $expectedKey", spec)
            assertEquals(expectedKey, spec!!.enemyKey)
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val bmp = BitmapFactory.decodeResource(context.resources, spec.spriteDrawableRes, opts)
            assertNotNull("Expected bitmap for $expectedKey", bmp)
            assertEquals(1024, bmp.width)
            assertEquals(1024, bmp.height)
            assertEquals("Top-left (0,0) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(0, 0)))
            assertEquals("Bottom-right (1023,1023) must be transparent for $expectedKey", 0, android.graphics.Color.alpha(bmp.getPixel(1023, 1023)))
        }

        val opts = BitmapFactory.Options().apply { inScaled = false }
        val kelzakBmp = BitmapFactory.decodeResource(context.resources, kelzak!!.spriteDrawableRes, opts)
        assertEquals("Kelzak arm-hip pocket must be transparent", 0, android.graphics.Color.alpha(kelzakBmp.getPixel(707, 600)))

        val chooboBmp = BitmapFactory.decodeResource(context.resources, choobo!!.spriteDrawableRes, opts)
        assertEquals("Choobo staff-leg pocket must be transparent", 0, android.graphics.Color.alpha(chooboBmp.getPixel(369, 653)))
        assertEquals("Choobo left arm-hip pocket must be transparent", 0, android.graphics.Color.alpha(chooboBmp.getPixel(778, 605)))

        val motoBmp = BitmapFactory.decodeResource(context.resources, motodrone!!.spriteDrawableRes, opts)
        assertEquals("Motodrone wheel spoke 1 must be transparent", 0, android.graphics.Color.alpha(motoBmp.getPixel(140, 771)))
        assertEquals("Motodrone wheel spoke 2 must be transparent", 0, android.graphics.Color.alpha(motoBmp.getPixel(187, 642)))
        assertEquals("Motodrone wheel spoke 3 must be transparent", 0, android.graphics.Color.alpha(motoBmp.getPixel(110, 687)))
        assertEquals("Motodrone wheel spoke 4 must be transparent", 0, android.graphics.Color.alpha(motoBmp.getPixel(214, 729)))

        val vexacusBmp = BitmapFactory.decodeResource(context.resources, vexacus!!.spriteDrawableRes, opts)
        assertEquals("Vexacus left arm pocket must be transparent", 0, android.graphics.Color.alpha(vexacusBmp.getPixel(701, 586)))
        assertEquals("Vexacus right arm pocket must be transparent", 0, android.graphics.Color.alpha(vexacusBmp.getPixel(391, 617)))
        assertEquals("Vexacus fan-skirt pocket must be transparent", 0, android.graphics.Color.alpha(vexacusBmp.getPixel(784, 728)))

        val lothorBmp = BitmapFactory.decodeResource(context.resources, lothor!!.spriteDrawableRes, opts)
        assertEquals("Lothor ponytail loop must be transparent", 0, android.graphics.Color.alpha(lothorBmp.getPixel(649, 240)))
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
