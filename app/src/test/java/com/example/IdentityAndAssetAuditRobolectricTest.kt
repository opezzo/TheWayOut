package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.GameCatalog
import com.example.model.RangerMasteryCatalog
import com.example.model.RangerMoveCatalog
import com.example.model.RangerSeason
import com.example.model.SeasonalPodCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.TeamSynergyEngine
import com.example.model.WeaponOverhaulCatalog
import com.example.ui.hd2d.AnimFrameSpec
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.Hd2dVictoryPoseVariant
import com.example.ui.hd2d.OptionBRangerChibiRenderer
import com.example.ui.hd2d.RangerAnimCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IdentityAndAssetAuditRobolectricTest {

    private val forbiddenStrings = listOf(
        "Earth Yellow",
        "Yellow Earth",
        "Purple Wolf",
        "Wolf Morpher Gauntlets",
        "triple-claw",
        "Blue Centurion",
    )

    private val shelvedFormTokens = listOf(
        "Triassic",
        "Tricera Shield",
    )

    @Test
    fun all41RangerIdsArePreservedAndUnique() {
        assertEquals(53, GameCatalog.rangers.size)
        assertEquals(53, GameCatalog.rangers.map { it.id }.toSet().size)
    }

    @Test
    fun canonIdentitiesAndWeaponsMatchVerifiedBatch2AndNinjaStormRules() {
        // Ninja Storm canon names
        assertEquals("Red Wind Ranger", GameCatalog.getRanger("ninja_red")!!.name)
        assertEquals("Blue Wind Ranger", GameCatalog.getRanger("ninja_blue")!!.name)
        assertEquals("Yellow Wind Ranger", GameCatalog.getRanger("ninja_yellow")!!.name)
        assertEquals("Crimson Thunder Ranger", GameCatalog.getRanger("ninja_crimson")!!.name)
        assertEquals("Navy Thunder Ranger", GameCatalog.getRanger("ninja_navy")!!.name)
        assertEquals("Green Samurai Ranger", GameCatalog.getRanger("ninja_green")!!.name)

        // Power Rangers in Space (6 live Rangers)
        val inSpaceIds = GameCatalog.rangers.filter { it.season == RangerSeason.IN_SPACE }.map { it.id }.toSet()
        assertEquals(
            setOf("in_space_red", "in_space_blue", "in_space_black", "in_space_yellow", "in_space_pink", "in_space_silver"),
            inSpaceIds,
        )
        assertEquals("Spiral Saber", SignatureWeaponCatalog.weaponFor("in_space_red").name)
        assertEquals("Astro Axe", SignatureWeaponCatalog.weaponFor("in_space_blue").name)
        assertEquals("Lunar Lance", SignatureWeaponCatalog.weaponFor("in_space_black").name)
        assertEquals("Star Slinger", SignatureWeaponCatalog.weaponFor("in_space_yellow").name)
        assertEquals("Satellite Stunner", SignatureWeaponCatalog.weaponFor("in_space_pink").name)
        assertEquals("Super Silverizer", SignatureWeaponCatalog.weaponFor("in_space_silver").name)

        // Alien Rangers of Aquitar + team equipment names
        assertEquals("White Aquitar Ranger", GameCatalog.getRanger("alien_white")!!.name)
        assertEquals("Red Aquitar Ranger", GameCatalog.getRanger("alien_red")!!.name)
        assertEquals("Blue Aquitar Ranger", GameCatalog.getRanger("alien_blue")!!.name)
        assertEquals("Yellow Aquitar Ranger", GameCatalog.getRanger("alien_yellow")!!.name)
        assertEquals("Black Aquitar Ranger", GameCatalog.getRanger("alien_black")!!.name)
        val allowedAquitarWeapons = setOf("Aquitian Saber", "Aquitian Ninja Star", "Aquitian Fist")
        listOf("alien_white", "alien_red", "alien_blue", "alien_yellow", "alien_black").forEach { id ->
            val weaponName = SignatureWeaponCatalog.weaponFor(id).name
            assertTrue("Unexpected Alien weapon name $weaponName for $id", weaponName in allowedAquitarWeapons)
        }

        // Jungle Fury Wolf Ranger + Wolf Morpher
        val wolf = GameCatalog.getRanger("jungle_purple")!!
        assertEquals("Wolf Ranger", wolf.name)
        assertEquals("Wolf Morpher", SignatureWeaponCatalog.weaponFor("jungle_purple").name)

        // Gold Zeo Ranger storing both Trey of Triforia & Jason Lee Scott
        val zeoGold = GameCatalog.getRanger("zeo_gold")!!
        assertEquals("Gold Zeo Ranger", zeoGold.name)
        assertTrue(zeoGold.title.contains("Trey") && zeoGold.title.contains("Jason"))
        assertEquals("Golden Power Staff", SignatureWeaponCatalog.weaponFor("zeo_gold").name)

        // Blue Senturion + Senturion Synergizer
        val centurion = GameCatalog.getRanger("turbo_blue_centurion")!!
        assertEquals("Blue Senturion", centurion.name)
        assertEquals("Senturion Synergizer", SignatureWeaponCatalog.weaponFor("turbo_blue_centurion").name)
    }

    @Test
    fun forbiddenStringsAreCompletelyPurgedFromLiveGameCatalogs() {
        val textCorpus = mutableListOf<String>()
        GameCatalog.rangers.forEach { ranger ->
            textCorpus += ranger.name
            textCorpus += ranger.title
            textCorpus += ranger.role
            textCorpus += ranger.physical.name
            textCorpus += ranger.physical.description
            textCorpus += ranger.melee.name
            textCorpus += ranger.melee.description
            textCorpus += ranger.special.name
            textCorpus += ranger.special.description
            val weapon = SignatureWeaponCatalog.weaponFor(ranger.id)
            textCorpus += weapon.name
            textCorpus += weapon.passiveTitle
            textCorpus += weapon.passiveDescription
            textCorpus += WeaponOverhaulCatalog.ultimateFor(ranger.id).name
            textCorpus += WeaponOverhaulCatalog.ultimateFor(ranger.id).description
            RangerMoveCatalog.movesFor(ranger.id).forEach { m ->
                textCorpus += m.name
                textCorpus += m.description
            }
            val mastery = RangerMasteryCatalog.evaluate(ranger.id, 100)
            textCorpus += mastery.level50Ability.name
            textCorpus += mastery.level50Ability.description
            textCorpus += mastery.level100Ability.name
            textCorpus += mastery.level100Ability.description
        }
        BattlePassCatalog.suitForms.forEach { s ->
            textCorpus += s.name
            textCorpus += s.subtitle
            textCorpus += s.description
        }
        BattleTowerId.entries.forEach { t ->
            textCorpus += t.title
            textCorpus += t.subtitle
        }
        SeasonalPodCatalog.allPodDefinitions.forEach { p ->
            textCorpus += p.name
            textCorpus += p.subtitle
        }
        val ninjaSynergies = TeamSynergyEngine.evaluateSquad(
            listOf("ninja_red", "ninja_blue", "ninja_yellow", "ninja_crimson", "ninja_navy", "ninja_green"),
        )
        ninjaSynergies.activePassives.forEach {
            textCorpus += it.title
            textCorpus += it.subtitle
        }

        val combined = textCorpus.joinToString("\n")
        forbiddenStrings.forEach { forbidden ->
            assertFalse(
                "Forbidden non-canon term '$forbidden' still present in live catalogs",
                combined.contains(forbidden, ignoreCase = true),
            )
        }
    }

    @Test
    fun shelvedFormsAreExcludedFromLiveRosterPassPodsAndTowers() {
        assertFalse(BattlePassCatalog.suitForms.any { it.id == "suit_ninja_red_battlizer" })
        assertFalse(BattlePassCatalog.credOfferings.any { it.suitFormId == "suit_ninja_red_battlizer" })

        val guardedCorpus = mutableListOf<String>()
        listOf("dino_red", "ninja_red", "ninja_green").forEach { id ->
            val r = GameCatalog.getRanger(id)!!
            guardedCorpus += r.name
            guardedCorpus += r.title
            guardedCorpus += r.role
            guardedCorpus += r.physical.name
            guardedCorpus += r.melee.name
            guardedCorpus += r.special.name
            RangerMoveCatalog.movesFor(id).forEach {
                guardedCorpus += it.name
                guardedCorpus += it.description
            }
            guardedCorpus += WeaponOverhaulCatalog.ultimateFor(id).name
            val m = RangerMasteryCatalog.evaluate(id, 100)
            guardedCorpus += m.level50Ability.name
            guardedCorpus += m.level50Ability.description
            guardedCorpus += m.level100Ability.name
            guardedCorpus += m.level100Ability.description
        }
        BattlePassCatalog.suitForms.forEach {
            guardedCorpus += it.name
            guardedCorpus += it.subtitle
            guardedCorpus += it.description
        }
        BattleTowerId.entries.forEach {
            guardedCorpus += it.title
            guardedCorpus += it.subtitle
        }

        val joined = guardedCorpus.joinToString("\n")
        shelvedFormTokens.forEach { token ->
            assertFalse(
                "Shelved form token '$token' leaked into live gameplay text",
                joined.contains(token, ignoreCase = true),
            )
        }
        assertEquals("Tyranno Staff", SignatureWeaponCatalog.weaponFor("dino_red").name)
    }

    @Test
    fun lockedBatch1PngAssetsMeetOptionBDimensionsAndTransparencyRules() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val locked = ApprovedRangerArtworkRegistry.allApprovedSpecs
        assertEquals(52, locked.size)

        locked.forEach { spec ->
            val spriteImg = context.resources.openRawResource(spec.spriteDrawableRes).use {
                javax.imageio.ImageIO.read(it)
            }
            assertNotNull("Missing sprite PNG for ${spec.rangerId}", spriteImg)
            assertEquals(1024, spriteImg.width)
            assertEquals(1024, spriteImg.height)
            assertTrue("Sprite for ${spec.rangerId} must have RGBA alpha channel", spriteImg.colorModel.hasAlpha())
            assertEquals(
                "Top-left corner of ${spec.rangerId} sprite must be transparent",
                0,
                (spriteImg.getRGB(0, 0) ushr 24) and 0xFF,
            )
            // Verify negative-space gap between weapon shaft / arm and hip / torso (around x=348, y=710) is transparent
            if (spec.rangerId in setOf("zeo_gold", "mmpr_pink", "mmpr_blue", "mmpr_white")) {
                assertEquals(
                    "Lateral negative-space pocket between weapon/arm and torso for ${spec.rangerId} must be transparent",
                    0,
                    (spriteImg.getRGB(348, 710) ushr 24) and 0xFF,
                )
            }
            // Verify MMPR Pink upper bowstring pocket (x=295, y=340) is transparent
            if (spec.rangerId == "mmpr_pink") {
                assertEquals(
                    "MMPR Pink upper bowstring pocket must be transparent",
                    0,
                    (spriteImg.getRGB(295, 340) ushr 24) and 0xFF,
                )
            }

            val weaponImg = context.resources.openRawResource(spec.weaponDrawableRes).use {
                javax.imageio.ImageIO.read(it)
            }
            assertNotNull("Missing weapon PNG for ${spec.rangerId}", weaponImg)
            val expectedWeaponDim = if (spec.rangerId == "overdrive_blue") 1024 else 512
            assertEquals(expectedWeaponDim, weaponImg.width)
            assertEquals(expectedWeaponDim, weaponImg.height)
            assertTrue("Weapon for ${spec.rangerId} must have RGBA alpha channel", weaponImg.colorModel.hasAlpha())
            assertEquals(
                "Top-left corner of ${spec.rangerId} weapon must be transparent",
                0,
                (weaponImg.getRGB(0, 0) ushr 24) and 0xFF,
            )
            if (spec.rangerId == "mmpr_pink") {
                assertEquals(
                    "MMPR Pink Power Bow isolated weapon bowstring pocket must be transparent",
                    0,
                    (weaponImg.getRGB(313, 188) ushr 24) and 0xFF,
                )
            }
        }

        // Verify Phase 2 MMPR Green alternate suits & Phase 3 Dragonzord Option B PNGs
        listOf("suit_mmpr_green_metallic").forEach { suitId ->
            val suitSpec = ApprovedRangerArtworkRegistry.resolveForRanger("mmpr_green", suitId)
            assertNotNull("Expected locked Option B suit spec for $suitId", suitSpec)
            val suitImg = context.resources.openRawResource(suitSpec!!.spriteDrawableRes).use {
                javax.imageio.ImageIO.read(it)
            }
            assertNotNull("Missing suit PNG for $suitId", suitImg)
            assertEquals(1024, suitImg.width)
            assertEquals(1024, suitImg.height)
            assertTrue("Suit $suitId must have RGBA alpha channel", suitImg.colorModel.hasAlpha())
            assertEquals(0, (suitImg.getRGB(0, 0) ushr 24) and 0xFF)
            assertEquals(
                "Lateral negative-space pocket between weapon/arm and torso for $suitId must be transparent",
                0,
                (suitImg.getRGB(348, 710) ushr 24) and 0xFF,
            )

            val suitWeaponImg = context.resources.openRawResource(suitSpec.weaponDrawableRes).use {
                javax.imageio.ImageIO.read(it)
            }
            assertNotNull("Missing weapon PNG for $suitId", suitWeaponImg)
            assertEquals(512, suitWeaponImg.width)
            assertEquals(512, suitWeaponImg.height)
            assertTrue("Suit weapon for $suitId must have RGBA alpha channel", suitWeaponImg.colorModel.hasAlpha())
            assertEquals(0, (suitWeaponImg.getRGB(0, 0) ushr 24) and 0xFF)
        }

        val dragonzordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_dragonzord")
        assertNotNull("Expected locked Option B Zord spec for zord_dragonzord", dragonzordSpec)
        val dragonzordImg = context.resources.openRawResource(dragonzordSpec!!.spriteDrawableRes!!).use {
            javax.imageio.ImageIO.read(it)
        }
        assertNotNull("Missing Dragonzord PNG", dragonzordImg)
        assertEquals(1024, dragonzordImg.width)
        assertEquals(1024, dragonzordImg.height)
        assertTrue("Dragonzord PNG must have RGBA alpha channel", dragonzordImg.colorModel.hasAlpha())
        assertEquals(0, (dragonzordImg.getRGB(0, 0) ushr 24) and 0xFF)
        assertEquals(
            "Enclosed negative-space loop inside Dragonzord's curled drill tail (260, 740) must be transparent",
            0,
            (dragonzordImg.getRGB(260, 740) ushr 24) and 0xFF,
        )
    }

    @Test
    fun proceduralOptionBRendererReflectsCanonSkirtVisorAndSuitAccuracy() {
        val idleFrame = AnimFrameSpec(frameIndex = 0, durationMs = 150)
        fun render(rangerId: String) = OptionBRangerChibiRenderer.renderRangerSpriteCanvas(
            spec = Hd2dRangerRegistry.resolve(rangerId),
            frame = idleFrame,
            category = RangerAnimCategory.IDLE,
            victoryVariant = Hd2dVictoryPoseVariant.GUARD_STANCE,
            isHit = false,
            isAttacking = false,
            flutterPhase = 0,
        )

        val alienWhite = render("alien_white")
        val alienRed = render("alien_red")
        val ninjaBlue = render("ninja_blue")
        val zeoGold = render("zeo_gold")
        val wolf = render("jungle_purple")
        val centurion = render("turbo_blue_centurion")

        // All rendered sprites must contain substantial non-transparent pixels
        listOf(alienWhite, alienRed, ninjaBlue, zeoGold, wolf, centurion).forEach { canvas ->
            val opaqueCount = canvas.pixels.count { (it ushr 24) != 0 }
            assertTrue("Rendered sprite canvas must be non-empty", opaqueCount > 500)
        }

        // Delphine (alien_white) skirt region around hip/outer hem differs structurally from unskirted Rangers
        fun hipSilhouettePixelCount(canvas: com.example.ui.hd2d.OptionBPixelCanvas): Int {
            var count = 0
            for (y in 66..73) {
                for (x in 37..66) {
                    if ((canvas.getPx(x, y) ushr 24) != 0) count++
                }
            }
            return count
        }
        assertTrue(
            "Delphine (alien_white) pleated skirt must produce wider hip silhouette than unskirted Tori (ninja_blue)",
            hipSilhouettePixelCount(alienWhite) > hipSilhouettePixelCount(ninjaBlue),
        )
        assertNotEquals(
            "White Aquitar Ranger and Red Aquitar Ranger must not be identical renders",
            alienWhite.pixels.toList(),
            alienRed.pixels.toList(),
        )
    }

    @Test
    fun dragonzordOptionBMeetsStrictCanonAnatomyAndConnectivityRules() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dragonzordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_dragonzord")
        assertNotNull("Expected locked Option B Zord spec for zord_dragonzord", dragonzordSpec)
        assertTrue(com.example.ui.hd2d.ZordCanonDesignRules.REQUIRE_SINGLE_CONNECTED_SILHOUETTE)
        assertTrue(com.example.ui.hd2d.ZordCanonDesignRules.checklist.size >= 5)

        val img = context.resources.openRawResource(dragonzordSpec!!.spriteDrawableRes!!).use {
            javax.imageio.ImageIO.read(it)
        }
        assertNotNull("Missing Dragonzord PNG", img)
        val w = img.width
        val h = img.height
        assertEquals(1024, w)
        assertEquals(1024, h)

        // 1. Verify single 8-connected opaque silhouette component (zero floating drill or stray pixel islands!)
        val visited = BooleanArray(w * h)
        var opaqueTotal = 0
        var bestComponentSize = 0
        val queue = IntArray(w * h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val idx = y * w + x
                val a = (img.getRGB(x, y) ushr 24) and 0xFF
                if (a >= 128) opaqueTotal++
                if (a >= 128 && !visited[idx]) {
                    var head = 0
                    var tail = 0
                    visited[idx] = true
                    queue[tail++] = idx
                    while (head < tail) {
                        val cur = queue[head++]
                        val cx = cur % w
                        val cy = cur / w
                        for (dy in -1..1) {
                            val ny = cy + dy
                            if (ny !in 0 until h) continue
                            for (dx in -1..1) {
                                if (dx == 0 && dy == 0) continue
                                val nx = cx + dx
                                if (nx !in 0 until w) continue
                                val nIdx = ny * w + nx
                                if (!visited[nIdx] && ((img.getRGB(nx, ny) ushr 24) and 0xFF) >= 128) {
                                    visited[nIdx] = true
                                    queue[tail++] = nIdx
                                }
                            }
                        }
                    }
                    if (tail > bestComponentSize) {
                        bestComponentSize = tail
                    }
                }
            }
        }
        assertTrue("Dragonzord sprite must contain substantial opaque pixels", bestComponentSize > 200_000)
        assertEquals(
            "Dragonzord Option B sprite must be a single 8-connected silhouette with zero floating drill or stray islands",
            opaqueTotal,
            bestComponentSize,
        )

        // 2. Verify connected drill tail tip & enclosed negative-space tail loop on TV-canon Dragonzord rework
        assertTrue(
            "Dragonzord drill tip/shaft at (130, 520) must be opaque",
            ((img.getRGB(130, 520) ushr 24) and 0xFF) >= 240,
        )
        assertEquals(
            "Enclosed negative-space loop between Dragonzord's curled drill tail and leg at (260, 740) must be transparent",
            0,
            (img.getRGB(260, 740) ushr 24) and 0xFF,
        )

        // 3. Verify TV-canon armor palette separation:
        //    Gold-and-emerald swept scroll shoulders, golden 6-orb chest core, and emerald knee guards
        fun assertGoldRegion(label: String, cx: Int, cy: Int) {
            var goldPx = 0
            for (py in (cy - 14)..(cy + 14)) {
                for (px in (cx - 14)..(cx + 14)) {
                    val argb = img.getRGB(px, py)
                    if (((argb ushr 24) and 0xFF) < 128) continue
                    val r = (argb ushr 16) and 0xFF
                    val g = (argb ushr 8) and 0xFF
                    val b = argb and 0xFF
                    if (r > 130 && g > 95 && r > b + 45 && g > b + 25) goldPx++
                }
            }
            assertTrue("$label must preserve TV-canon gold filigree armor (found $goldPx)", goldPx > 40)
        }

        fun assertEmeraldGreenRegion(label: String, cx: Int, cy: Int) {
            var greenPx = 0
            for (py in (cy - 14)..(cy + 14)) {
                for (px in (cx - 14)..(cx + 14)) {
                    val argb = img.getRGB(px, py)
                    if (((argb ushr 24) and 0xFF) < 128) continue
                    val r = (argb ushr 16) and 0xFF
                    val g = (argb ushr 8) and 0xFF
                    val b = argb and 0xFF
                    if (g > r + 20 && g > b + 10) greenPx++
                }
            }
            assertTrue("$label must preserve canon emerald-green armor (found $greenPx)", greenPx > 40)
        }

        assertGoldRegion("Swept gold dragon shoulder shield", 340, 280)
        assertGoldRegion("Circular gold 6-orb chest core", 610, 405)
        assertEmeraldGreenRegion("Left knee emerald flame guard", 420, 735)
        assertEmeraldGreenRegion("Right knee emerald flame guard", 755, 745)
    }

    @Test
    fun samuraiStarChopperAndBattleModeMeetStrictCanonConnectivityAndTransparencyRules() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        listOf(
            "chopper" to listOf(489 to 414, 648 to 417),
            "battle" to listOf(632 to 484),
        ).forEach { (formId, negativeSpaceChecks) ->
            val spec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_samurai_star", formId)
            assertNotNull("Expected locked Samurai Star spec for form=$formId", spec)
            val img = context.resources.openRawResource(spec!!.spriteDrawableRes!!).use {
                javax.imageio.ImageIO.read(it)
            }
            assertNotNull("Missing Samurai Star PNG for form=$formId", img)
            val w = img.width
            val h = img.height
            assertEquals(1024, w)
            assertEquals(1024, h)
            assertTrue("Samurai Star $formId must have RGBA alpha", img.colorModel.hasAlpha())
            assertEquals(0, (img.getRGB(0, 0) ushr 24) and 0xFF)

            // Verify single 8-connected opaque silhouette (zero floating rotor smears or stray pixels)
            val visited = BooleanArray(w * h)
            val queue = IntArray(w * h)
            var opaqueTotal = 0
            var bestComponentSize = 0
            var crimsonShurikenPx = 0
            for (y in 0 until h) {
                for (x in 0 until w) {
                    val idx = y * w + x
                    val argb = img.getRGB(x, y)
                    val a = (argb ushr 24) and 0xFF
                    if (a >= 128) {
                        opaqueTotal++
                        val r = (argb ushr 16) and 0xFF
                        val g = (argb ushr 8) and 0xFF
                        val b = argb and 0xFF
                        if (r > 130 && r > g + 55 && r > b + 55) crimsonShurikenPx++
                    }
                    if (a >= 128 && !visited[idx]) {
                        var head = 0
                        var tail = 0
                        visited[idx] = true
                        queue[tail++] = idx
                        while (head < tail) {
                            val cur = queue[head++]
                            val cx = cur % w
                            val cy = cur / w
                            for (dy in -1..1) {
                                val ny = cy + dy
                                if (ny !in 0 until h) continue
                                for (dx in -1..1) {
                                    if (dx == 0 && dy == 0) continue
                                    val nx = cx + dx
                                    if (nx !in 0 until w) continue
                                    val nIdx = ny * w + nx
                                    if (!visited[nIdx] && ((img.getRGB(nx, ny) ushr 24) and 0xFF) >= 128) {
                                        visited[nIdx] = true
                                        queue[tail++] = nIdx
                                    }
                                }
                            }
                        }
                        if (tail > bestComponentSize) bestComponentSize = tail
                    }
                }
            }
            assertTrue("Samurai Star $formId must have substantial opaque area", bestComponentSize > 250_000)
            assertTrue(
                "Samurai Star $formId must feature the TV-canon giant crimson-red shuriken rotor (found $crimsonShurikenPx px)",
                crimsonShurikenPx > 12_000,
            )
            assertEquals(
                "Samurai Star $formId must be a single 8-connected opaque silhouette with zero detached debris",
                opaqueTotal,
                bestComponentSize,
            )

            negativeSpaceChecks.forEach { (px, py) ->
                assertEquals(
                    "Enclosed negative-space pocket ($px,$py) in Samurai Star $formId must be transparent",
                    0,
                    (img.getRGB(px, py) ushr 24) and 0xFF,
                )
            }
        }
    }

    @Test
    fun all21ApprovedSpritesDecodeCleanlyThroughApprovedRangerBitmapStore() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.ui.hd2d.ApprovedRangerBitmapStore.init(context)

        // 52 Locked Base Rangers + 52 Weapons
        val baseSpecs = ApprovedRangerArtworkRegistry.allApprovedSpecs
        assertEquals(52, baseSpecs.size)
        baseSpecs.forEach { spec ->
            assertNotNull("Locked Ranger ${spec.rangerId} must exist in GameCatalog.rangers", GameCatalog.getRanger(spec.rangerId))
            val sprite = com.example.ui.hd2d.ApprovedRangerBitmapStore.loadDrawable(spec.spriteDrawableRes)
            val weapon = com.example.ui.hd2d.ApprovedRangerBitmapStore.loadDrawable(spec.weaponDrawableRes)
            assertNotNull("Failed to decode base Ranger sprite for ${spec.rangerId}", sprite)
            assertNotNull("Failed to decode base Ranger weapon for ${spec.rangerId}", weapon)
        }

        // 22 Locked Alternate Suits
        assertEquals(22, com.example.ui.hd2d.OverhaulPipelineCatalog.buildReport().lockedSuitFormPngs)
        listOf(
            "mmpr_red" to "suit_mmpr_red_dragon_shield",
            "mmpr_blue" to "suit_mmpr_blue_metallic",
            "mmpr_pink" to "suit_mmpr_pink_metallic",
            "mmpr_white" to "suit_mmpr_white_metallic",
            "mmpr_green" to "suit_mmpr_green_metallic",
            "mmpr_ninjor" to "suit_mmpr_ninjor_classic_shinobi",
            "mmpr_ninjor" to "suit_mmpr_ninjor_battle",
            "ninja_green" to "suit_ninja_green_super_samurai",
            "ninja_crimson" to "suit_ninja_crimson_plate",
            "ninja_navy" to "suit_ninja_navy_plate",
            "dino_red" to "suit_dino_red_super",
            "dino_black" to "suit_dino_black_super",
            "dino_yellow" to "suit_dino_yellow_super",
            "dino_white" to "suit_dino_white_super",
            "mystic_green" to "suit_mystic_green_legend",
            "mystic_blue" to "suit_mystic_blue_legend",
            "mystic_red" to "suit_mystic_red_legend",
            "time_force_pink" to "suit_time_force_pink_vector_cycle",
            "ranger_phantom" to "suit_phantom_invisible",
        ).forEach { (rangerId, suitId) ->
            val resolved = ApprovedRangerArtworkRegistry.resolveForRanger(rangerId, suitId)
            assertNotNull("Alternate suit $suitId must resolve in ApprovedRangerArtworkRegistry", resolved)
            assertNotNull(
                "Alternate suit $suitId sprite must decode",
                com.example.ui.hd2d.ApprovedRangerBitmapStore.loadDrawable(resolved!!.spriteDrawableRes),
            )
            assertNotNull(
                "Alternate suit $suitId weapon must decode",
                com.example.ui.hd2d.ApprovedRangerBitmapStore.loadDrawable(resolved.weaponDrawableRes),
            )
            if (suitId.startsWith("suit_dino_") && suitId.endsWith("_super")) {
                val png = context.resources.openRawResource(resolved.spriteDrawableRes).use {
                    javax.imageio.ImageIO.read(it)
                }
                assertNotNull("$suitId PNG must be readable", png)
                assertEquals("$suitId width must be 1024", 1024, png.width)
                assertEquals("$suitId height must be 1024", 1024, png.height)
                assertTrue("$suitId must have RGBA alpha channel", png.colorModel.hasAlpha())
                assertEquals("$suitId top-left corner must be transparent", 0, (png.getRGB(0, 0) ushr 24) and 0xFF)
                assertEquals("$suitId bottom-right corner must be transparent", 0, (png.getRGB(1023, 1023) ushr 24) and 0xFF)
            }
        }

        // 26 Overhauled Zord / Megazord PNG forms
        val lockedZords = listOf(
            "zord_dragonzord",
            "zord_dino_megazord",
            "combo_mega_dragonzord",
            "zord_dragonzord_battle_mode",
            "zord_auric_giant",
            "zord_ninjor_battle_mode",
            "zord_crimson_beetle",
            "zord_navy_beetle",
            "combo_ninja_thunder_megazord",
            "zord_samurai_star",
            "zord_tor_shuttle",
            "zord_tor_shuttle:battle",
            "zord_red_dragon_thunder",
            "zord_robo_racer",
            "zord_robo_racer:cruiser",
            "zord_turbo_red_lightning",
            "zord_turbo_mountain_blaster",
            "zord_turbo_desert_thunder",
            "zord_turbo_dune_star",
            "zord_turbo_wind_chaser",
            "zord_turbo_megazord",
            "zord_white_falcon",
            "zord_astro_megazord:megazord",
            "zord_astro_megazord:megaship",
            "zord_condor_galactazord:zord",
            "zord_condor_galactazord:beast",
            "zord_stratoforce_megazord:megazord",
            "zord_stratoforce_megazord:beast",
            "zord_stratoforce_megazord:aircraft",
            "zord_max_solarzord:vehicle",
            "zord_max_solarzord:warrior",
        )
        assertEquals(58, com.example.ui.hd2d.OverhaulPipelineCatalog.buildReport().lockedZordPngs)
        lockedZords.forEach { zordId ->
            val zordSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord(zordId)
            assertNotNull("$zordId must resolve in OverhaulPipelineCatalog", zordSpec)
            val resId = zordSpec!!.spriteDrawableRes!!
            assertNotNull(
                "$zordId sprite must decode",
                com.example.ui.hd2d.ApprovedRangerBitmapStore.loadDrawable(resId),
            )
            val png = context.resources.openRawResource(resId).use {
                javax.imageio.ImageIO.read(it)
            }
            assertNotNull("$zordId PNG must be readable", png)
            assertEquals("$zordId width must be 1024", 1024, png.width)
            assertEquals("$zordId height must be 1024", 1024, png.height)
            assertTrue("$zordId must have RGBA alpha channel", png.colorModel.hasAlpha())
            assertEquals("$zordId top-left corner must be transparent", 0, (png.getRGB(0, 0) ushr 24) and 0xFF)
            assertEquals("$zordId bottom-right corner must be transparent", 0, (png.getRGB(1023, 1023) ushr 24) and 0xFF)
        }

        // Dragonzord Battle Mode is now earnable via Special Ops Shop while remaining excluded from Cred Shop and Expedition Shop
        assertTrue(
            "Dragonzord Battle Mode must have no Cred Shop shard offering",
            BattlePassCatalog.credOfferings.none { it.shardTargetId == "zord_dragonzord_battle_mode" },
        )
        assertTrue(
            "Dragonzord Battle Mode is now sold in the Special Ops Shop",
            com.example.model.SpecialOpsCatalog.shopListings.any { it.targetId == "zord_dragonzord_battle_mode" },
        )
        assertTrue(
            "Dragonzord Battle Mode must have no Expedition Shop listing",
            com.example.model.ExpeditionShopCatalog.allListings.none { it.targetId == "zord_dragonzord_battle_mode" },
        )

        // Every Alternate Suit Form must bind to a real Ranger & have an actual in-game unlock source or native Mode Change
        val passSuits = com.example.model.SeasonPassTrackId.entries.flatMap { track ->
            BattlePassCatalog.ranksForTrack(track).mapNotNull { it.suitFormId }
        }.toSet()
        val credSuits = BattlePassCatalog.credOfferings.mapNotNull { it.suitFormId }.toSet()
        val expSuits = com.example.model.ExpeditionPassCatalog.allLevels.mapNotNull { it.suitFormId }.toSet()
        val codexSuits = (
            com.example.model.CombatCodexEngine.overallMilestones.mapNotNull { it.suitFormId } +
                com.example.model.EnemyFaction.entries.mapNotNull {
                    com.example.model.CombatCodexEngine.factionCompletionReward(it).suitFormId
                } +
                com.example.model.CombatCodexCatalog.profiles.mapNotNull {
                    com.example.model.CombatCodexEngine.profileCompletionReward(it).suitFormId
                }
            ).toSet()
        val modeChangeSuits = com.example.model.RangerModeChangeCatalog.allSpecs.map { it.transformedSuitFormId }.toSet()
        val allReachableSuitIds = passSuits + credSuits + expSuits + codexSuits + modeChangeSuits +
            BattlePassCatalog.suitForms.filter { it.unlockSourceLabel.isNotBlank() }.map { it.id }.toSet()
        assertEquals(36, BattlePassCatalog.suitForms.size)
        BattlePassCatalog.suitForms.forEach { suit ->
            assertNotNull("Suit ${suit.id} must map to a valid RangerDef", GameCatalog.getRanger(suit.rangerId))
            assertTrue(
                "Suit ${suit.id} (${suit.name}) must have a reachable in-game unlock source (Pass/Tower/Expedition/Cred Shop/Codex)",
                suit.id in allReachableSuitIds,
            )
        }
    }

    @Test
    fun startupFirebaseHelpersDoNotCrashWhenFirebaseIsUninitialized() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Clear any pre-initialized FirebaseApp instances in the Robolectric process
        com.google.firebase.FirebaseApp.getApps(context).toList().forEach { app ->
            runCatching { app.delete() }
        }
        com.example.ai.configureAppCheck(context, null)
        // Must not throw IllegalStateException even if FirebaseApp cannot initialize
        val auth = com.example.ai.safeFirebaseAuth(context)
        if (!com.example.ai.isFirebaseInitialized(context)) {
            assertEquals(null, auth)
        }
    }

    @Test
    fun approvedHelmetBustsMeetUniformDimensionsAndGatingRules() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        com.example.ui.hd2d.ApprovedRangerBitmapStore.init(context)

        // All 52 approved live base Rangers must expose a uniform 256x256 transparent floating helmet bust PNG
        val baseSpecs = ApprovedRangerArtworkRegistry.allApprovedSpecs
        assertEquals(52, baseSpecs.size)
        baseSpecs.forEach { spec ->
            val bustRes = spec.helmetBustDrawableRes
            assertNotNull("Approved Ranger ${spec.rangerId} must have helmetBustDrawableRes", bustRes)
            assertNotNull(
                "Approved Ranger ${spec.rangerId} helmet bust must decode",
                com.example.ui.hd2d.ApprovedRangerBitmapStore.loadDrawable(bustRes!!),
            )
            val png = context.resources.openRawResource(bustRes).use {
                javax.imageio.ImageIO.read(it)
            }
            assertNotNull("Missing helmet bust PNG for ${spec.rangerId}", png)
            assertEquals("${spec.rangerId} helmet bust width must be 256", 256, png.width)
            assertEquals("${spec.rangerId} helmet bust height must be 256", 256, png.height)
            assertTrue("${spec.rangerId} helmet bust must have alpha channel", png.colorModel.hasAlpha())
            assertEquals(0, (png.getRGB(0, 0) ushr 24) and 0xFF)
            assertEquals(0, (png.getRGB(255, 255) ushr 24) and 0xFF)
        }

        // All approved Alternate Suits must expose uniform 256x256 transparent floating helmet bust PNGs
        listOf(
            "mmpr_red" to "suit_mmpr_red_dragon_shield",
            "mmpr_blue" to "suit_mmpr_blue_metallic",
            "mmpr_pink" to "suit_mmpr_pink_metallic",
            "mmpr_white" to "suit_mmpr_white_metallic",
            "mmpr_green" to "suit_mmpr_green_metallic",
            "mmpr_ninjor" to "suit_mmpr_ninjor_classic_shinobi",
            "mmpr_ninjor" to "suit_mmpr_ninjor_battle",
            "ninja_green" to "suit_ninja_green_super_samurai",
            "ninja_crimson" to "suit_ninja_crimson_plate",
            "ninja_navy" to "suit_ninja_navy_plate",
            "dino_red" to "suit_dino_red_super",
            "dino_black" to "suit_dino_black_super",
            "dino_yellow" to "suit_dino_yellow_super",
            "dino_white" to "suit_dino_white_super",
            "mystic_gold" to "suit_mystic_gold_ancient_mystic",
            "mystic_red" to "suit_mystic_red_battlizer",
            "mystic_green" to "suit_mystic_green_legend",
            "mystic_blue" to "suit_mystic_blue_legend",
            "mystic_red" to "suit_mystic_red_legend",
            "time_force_pink" to "suit_time_force_pink_vector_cycle",
            "ranger_phantom" to "suit_phantom_invisible",
        ).forEach { (rangerId, suitId) ->
            val resolved = ApprovedRangerArtworkRegistry.resolveForRanger(rangerId, suitId)
            assertNotNull("Expected approved suit spec for $suitId", resolved)
            val bustRes = resolved!!.helmetBustDrawableRes
            assertNotNull("Approved suit $suitId must have helmetBustDrawableRes", bustRes)
            val png = context.resources.openRawResource(bustRes!!).use {
                javax.imageio.ImageIO.read(it)
            }
            assertEquals("$suitId helmet bust width must be 256", 256, png.width)
            assertEquals("$suitId helmet bust height must be 256", 256, png.height)
            assertEquals(0, (png.getRGB(0, 0) ushr 24) and 0xFF)
        }

        // Recently approved In Space Silver & Mystic Force Rangers resolve cleanly
        listOf("in_space_silver", "mystic_red", "mystic_blue", "mystic_green", "mystic_gold").forEach { approvedId ->
            assertNotNull(
                "Approved Ranger $approvedId must resolve in ApprovedRangerArtworkRegistry",
                ApprovedRangerArtworkRegistry.resolveForRanger(approvedId),
            )
        }
    }

    @Test
    fun lostGalaxyGreenAndOrionModeRemainHiddenAct2StoryTemplateOnly() {
        assertTrue(GameCatalog.rangers.any { it.id == "lost_galaxy_green" })
        assertNotNull(GameCatalog.getRanger("lost_galaxy_green"))
        assertTrue(SignatureWeaponCatalog.allWeapons.any { it.rangerId == "lost_galaxy_green" })
        assertTrue(BattlePassCatalog.suitForms.any { it.rangerId == "lost_galaxy_green" && it.id == "suit_lost_galaxy_green_orion" && it.isModeChangeForm })
        assertNotNull(com.example.model.RangerModeChangeCatalog.specFor("lost_galaxy_green"))
        assertFalse(com.example.model.LootPodEligibilityPolicy.isRangerEligibleForLootPods("lost_galaxy_green"))
        assertFalse(com.example.model.LootPodEligibilityPolicy.allEligibleRangers().any { it.id == "lost_galaxy_green" })

        assertNotNull(GameCatalog.getRangerOrStoryTemplate("lost_galaxy_green"))
        assertNotNull(ApprovedRangerArtworkRegistry.resolveForRanger("lost_galaxy_green"))
        assertNotNull(ApprovedRangerArtworkRegistry.resolveForRanger("lost_galaxy_green", "suit_lost_galaxy_green_orion"))
        assertNotNull(com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_green", null))
        assertNotNull(com.example.ui.hd2d.anim.HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_green", "suit_lost_galaxy_green_orion"))
    }

    @org.junit.After
    fun tearDown() {
        com.example.ui.hd2d.ApprovedRangerBitmapStore.clearCache()
        System.gc()
    }
}


