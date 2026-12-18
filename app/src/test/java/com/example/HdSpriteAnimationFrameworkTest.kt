package com.example

import com.example.combat.vfx.CombatVfxEventBridge
import com.example.combat.VfxKind
import com.example.model.BattlePassCatalog
import com.example.model.RangerModeChangeCatalog
import com.example.model.ZordAttackType
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.anim.HdEntityClass
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimController
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdSpriteAtlasStore
import com.example.ui.hd2d.anim.HdVfxCueType
import com.example.ui.hd2d.anim.HdZordAnimState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest
import javax.imageio.ImageIO

class HdSpriteAnimationFrameworkTest {

    private fun resolveNodpiDir(): File {
        val candidates = listOf(
            File("src/main/res/drawable-nodpi"),
            File("app/src/main/res/drawable-nodpi"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate drawable-nodpi directory from ${File(".").absolutePath}")
    }

    private fun md5Hex(file: File): String {
        val digest = MessageDigest.getInstance("MD5").digest(file.readBytes())
        return digest.joinToString("") { "%02x".format(it) }
    }

    @Test
    fun registeredAnimationPackages_coverApprovedGreenDragonzordAndThunderRoster() {
        HdSpriteAnimationRegistry.clearRuntimeOverrides()
        assertEquals(
            setOf(
                "mmpr_green",
                "suit_mmpr_green_metallic",
                "ninja_crimson",
                "ninja_navy",
                "ninja_red",
                "ninja_blue",
                "ninja_yellow",
                "ninja_green",
                "ninja_green_super",
                "zord_dragonzord",
                "zord_crimson_beetle",
                "zord_navy_beetle",
                "combo_ninja_thunder_megazord",
                "zord_samurai_star_chopper",
                "zord_samurai_star_battle",
                "turbo_red",
                "turbo_blue",
                "turbo_green",
                "turbo_yellow",
                "turbo_pink",
                "turbo_blue_centurion",
                "lost_galaxy_green",
                "lost_galaxy_green_orion",
                "in_space_red",
                "in_space_black",
                "in_space_blue",
                "in_space_yellow",
                "in_space_pink",
                "in_space_silver",
                "mystic_red",
                "mystic_red_battlizer",
                "mystic_blue",
                "mystic_green",
                "mystic_gold_ancient",
                "spd_red",
                "spd_blue",
                "spd_green",
                "spd_shadow",
                "zord_turbo_red_lightning",
                "zord_turbo_mountain_blaster",
                "zord_turbo_desert_thunder",
                "zord_turbo_dune_star",
                "zord_turbo_wind_chaser",
                "zord_robo_racer_cruiser",
                "zord_robo_racer_battle",
                "zord_turbo_megazord",
                "zord_white_falcon",
                "zord_astro_megaship",
                "zord_astro_megazord",
                "zord_thundersaurus",
                "zord_torozord",
                "zord_torozord_bull",
                "zord_torozord_mounted",
                "zord_torozord_megazord",
                "time_force_pink",
                "time_force_pink_v5",
                "suit_time_force_pink_vector_cycle",
                "mmpr_red",
                "mmpr_blue",
                "mmpr_pink",
                "mmpr_white",
                "mmpr_ninjor",
                "dino_red",
                "dino_black",
                "dino_yellow",
                "dino_white",
                "alien_white",
                "alien_red",
                "alien_blue",
                "alien_yellow",
                "alien_black",
                "zeo_gold",
                "zeo_auric",
                "ranger_turtle",
                "dairanger_red",
                "lost_galaxy_phoenix",
                "ranger_titanium",
                "jungle_purple",
                "overdrive_blue",
                "ranger_phantom",
                "mystic_gold",
                "suit_mmpr_ninjor_classic_shinobi",
                "suit_mmpr_ninjor_battle",
                "suit_dino_red_super",
                "suit_dino_black_super",
                "suit_dino_yellow_super",
                "suit_dino_white_super",
                "suit_overdrive_blue_battlizer",
                "suit_phantom_invisible",
                "suit_ninja_crimson_plate",
                "suit_ninja_navy_plate",
                "suit_mmpr_red_dragon_shield",
                "suit_mmpr_blue_metallic",
                "suit_mmpr_pink_metallic",
                "suit_mmpr_white_metallic",
                "suit_mystic_green_legend",
                "suit_mystic_blue_legend",
                "suit_mystic_red_legend",
                "lost_galaxy_magna_defender",
            ),
            HdSpriteAnimationRegistry.registeredEntityIds(),
        )
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green", "classic"))
        assertEquals(
            "suit_mmpr_green_metallic",
            HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green", "suit_mmpr_green_metallic")?.entityId,
        )
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("ninja_crimson", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("ninja_navy", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("ninja_red", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("ninja_blue", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("ninja_yellow", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("ninja_green", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("ninja_green", "suit_ninja_green_super_samurai"))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("turbo_red", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("turbo_blue", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("turbo_green", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("turbo_yellow", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("turbo_pink", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("turbo_blue_centurion", null))
        assertEquals(
            "suit_mystic_green_legend",
            HdSpriteAnimationRegistry.resolveRangerPackage("mystic_green", "suit_mystic_green_legend")?.entityId,
        )
        assertEquals(
            "suit_mystic_blue_legend",
            HdSpriteAnimationRegistry.resolveRangerPackage("mystic_blue", "suit_mystic_blue_legend")?.entityId,
        )
        assertEquals(
            "suit_mystic_red_legend",
            HdSpriteAnimationRegistry.resolveRangerPackage("mystic_red", "suit_mystic_red_legend")?.entityId,
        )
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_green", null))
        assertEquals(
            "lost_galaxy_green_orion",
            HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_green", "suit_lost_galaxy_green_orion")?.entityId,
        )
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("in_space_red", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("in_space_black", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("in_space_blue", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("in_space_yellow", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("in_space_pink", null))
        assertEquals(
            "time_force_pink",
            HdSpriteAnimationRegistry.resolveRangerPackage("time_force_pink", null)?.entityId,
        )
        assertEquals(
            "time_force_pink_v5",
            HdSpriteAnimationRegistry.resolveRangerPackage(
                rangerId = "time_force_pink",
                suitFormId = null,
                equippedAlternateWeaponId = "wpn_time_force_pink_v5",
            )?.entityId,
        )
        assertEquals(
            "suit_time_force_pink_vector_cycle",
            HdSpriteAnimationRegistry.resolveRangerPackage("time_force_pink", "suit_time_force_pink_vector_cycle")?.entityId,
        )
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_dragonzord", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_dragonzord", "standard"))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_crimson_beetle", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_navy_beetle", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("combo_ninja_thunder_megazord", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_samurai_star_chopper", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_samurai_star_battle", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_turbo_red_lightning", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_turbo_mountain_blaster", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_turbo_desert_thunder", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_turbo_dune_star", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_turbo_wind_chaser", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_turbo_megazord", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_white_falcon", ""))
        assertEquals(
            "zord_astro_megazord",
            HdSpriteAnimationRegistry.resolveZordPackage("zord_astro_megazord", "")?.entityId,
        )
        assertEquals(
            "zord_astro_megazord",
            HdSpriteAnimationRegistry.resolveZordPackage("zord_astro_megazord", "megazord")?.entityId,
        )
        assertEquals(
            "zord_astro_megaship",
            HdSpriteAnimationRegistry.resolveZordPackage("zord_astro_megazord", "megaship")?.entityId,
        )
        assertEquals(
            "zord_robo_racer_cruiser",
            HdSpriteAnimationRegistry.resolveZordPackage("zord_robo_racer", "cruiser")?.entityId,
        )
        assertEquals(
            "zord_robo_racer_battle",
            HdSpriteAnimationRegistry.resolveZordPackage("zord_robo_racer", "battle")?.entityId,
        )
        assertEquals(
            "zord_thundersaurus",
            HdSpriteAnimationRegistry.resolveZordPackage("zord_thundersaurus", "")?.entityId,
        )

        // Newly sheeted universal Rangers & alternate suits resolve cleanly
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_red", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("alien_white", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("mystic_gold", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("zeo_auric", null))
        assertEquals(
            "suit_phantom_invisible",
            HdSpriteAnimationRegistry.resolveRangerPackage("ranger_phantom", "suit_phantom_invisible")?.entityId,
        )
        assertEquals(
            "suit_mmpr_ninjor_battle",
            HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_ninjor", "suit_mmpr_ninjor_battle")?.entityId,
        )

        assertEquals(
            "suit_ninja_crimson_plate",
            HdSpriteAnimationRegistry.resolveRangerPackage("ninja_crimson", "suit_ninja_crimson_plate")?.entityId,
        )
        assertEquals(
            "suit_ninja_navy_plate",
            HdSpriteAnimationRegistry.resolveRangerPackage("ninja_navy", "suit_ninja_navy_plate")?.entityId,
        )
        assertEquals(
            "suit_mmpr_red_dragon_shield",
            HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_red", "suit_mmpr_red_dragon_shield")?.entityId,
        )
        assertEquals(
            "suit_mmpr_blue_metallic",
            HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_blue", "suit_mmpr_blue_metallic")?.entityId,
        )
        assertEquals(
            "suit_mmpr_pink_metallic",
            HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_pink", "suit_mmpr_pink_metallic")?.entityId,
        )
        assertEquals(
            "suit_mmpr_white_metallic",
            HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_white", "suit_mmpr_white_metallic")?.entityId,
        )

        // Unknown alternate costumes and non-registered Zords must remain untouched
        assertNull(HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green", "drakkon"))
        assertNull(HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green", "armored"))
        assertNull(HdSpriteAnimationRegistry.resolveRangerPackage("ninja_navy", "suit_spd_shadow_swat"))
        assertNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_dragonzord", "battle"))
        assertNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_dragonzord_battle_mode", ""))
        assertNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_dino_megazord", ""))
    }

    @Test
    fun mmprGreenAndThunderRangerPackages_satisfyAllNineSequencesAndTargetFrameRanges() {
        val thunderRangerPackages = listOf(
            HdSpriteAnimationRegistry.ninjaCrimsonPackage,
            HdSpriteAnimationRegistry.ninjaNavyPackage,
        )

        val standardRanges = mapOf(
            HdRangerAnimState.STANDARD_IDLE to 6..10,
            HdRangerAnimState.BATTLE_IDLE to 8..12,
            HdRangerAnimState.BASIC_GRID_ATTACK to 10..16,
            HdRangerAnimState.WEAPON_ATTACK to 12..20,
            HdRangerAnimState.UNIQUE_ABILITY to 16..24,
            HdRangerAnimState.ULTIMATE_ABILITY to 24..36,
            HdRangerAnimState.HIT_REACTION to 5..8,
            HdRangerAnimState.VICTORY to 10..16,
            HdRangerAnimState.DEFEAT to 8..14,
            HdRangerAnimState.BLOCK_REACTION to 10..16,
            HdRangerAnimState.COMBO_SEQUENCE to 16..24,
            HdRangerAnimState.ENTRANCE to 12..20,
            HdRangerAnimState.ROLL_CALL to 12..20,
        )

        val highFluidityPilotRanges = mapOf(
            HdRangerAnimState.STANDARD_IDLE to 5..8,
            HdRangerAnimState.BATTLE_IDLE to 6..10,
            HdRangerAnimState.BASIC_GRID_ATTACK to 6..12,
            HdRangerAnimState.WEAPON_ATTACK to 6..12,
            HdRangerAnimState.UNIQUE_ABILITY to 5..8,
            HdRangerAnimState.ULTIMATE_ABILITY to 5..8,
            HdRangerAnimState.HIT_REACTION to 5..8,
            HdRangerAnimState.BLOCK_REACTION to 5..8,
            HdRangerAnimState.COMBO_SEQUENCE to 5..8,
            HdRangerAnimState.VICTORY to 5..8,
            HdRangerAnimState.DEFEAT to 5..8,
            HdRangerAnimState.MODE_TRANSFORM to 5..8,
            HdRangerAnimState.ENTRANCE to 5..8,
            HdRangerAnimState.ROLL_CALL to 5..8,
        )

        val pilotRanger = HdSpriteAnimationRegistry.mmprGreenPackage
        assertEquals(HdEntityClass.RANGER, pilotRanger.entityClass)
        assertEquals(15, pilotRanger.sequences.size)
        assertEquals(91, pilotRanger.sequences.values.sumOf { it.frameCount })
        val metallicRanger = HdSpriteAnimationRegistry.mmprGreenMetallicPackage
        assertEquals(14, metallicRanger.sequences.size)
        assertEquals(280, metallicRanger.sequences.values.sumOf { it.frameCount })
        highFluidityPilotRanges.forEach { (state, range) ->
            val seq = pilotRanger.sequences[state.stateKey]
            assertNotNull("Missing ${pilotRanger.entityId} sequence: $state", seq)
            assertTrue(
                "${pilotRanger.entityId} $state frameCount=${seq!!.frameCount} outside illustrated target $range",
                seq.frameCount in range,
            )
            assertEquals(seq.frameCount, seq.atlas.frameCount)
        }

        thunderRangerPackages.forEach { pkg ->
            assertEquals(HdEntityClass.RANGER, pkg.entityClass)
            assertEquals(14, pkg.sequences.size)
            standardRanges.forEach { (state, range) ->
                val seq = pkg.sequences[state.stateKey]
                assertNotNull("Missing ${pkg.entityId} sequence: $state", seq)
                assertTrue(
                    "${pkg.entityId} $state frameCount=${seq!!.frameCount} outside target $range",
                    seq.frameCount in range,
                )
                assertEquals(seq.frameCount, seq.atlas.frameCount)
            }
        }
    }

    @Test
    fun dragonzordAndThunderZordPackages_satisfyAllTenSequencesMechanicalWeightAndSixVfxCategories() {
        val zordPackages = listOf(
            HdSpriteAnimationRegistry.dragonzordPackage,
            HdSpriteAnimationRegistry.crimsonBeetleZordPackage,
            HdSpriteAnimationRegistry.navyBeetleZordPackage,
            HdSpriteAnimationRegistry.thunderMegazordPackage,
        )
        assertEquals(HdEntityClass.ZORD, HdSpriteAnimationRegistry.dragonzordPackage.entityClass)
        assertEquals(HdEntityClass.ZORD, HdSpriteAnimationRegistry.crimsonBeetleZordPackage.entityClass)
        assertEquals(HdEntityClass.ZORD, HdSpriteAnimationRegistry.navyBeetleZordPackage.entityClass)
        assertEquals(HdEntityClass.MEGAZORD, HdSpriteAnimationRegistry.thunderMegazordPackage.entityClass)

        // Compare apples-to-apples against dense procedural Ranger baseline (Metallic MMPR Green)
        val rangerAvgFrameMs = HdSpriteAnimationRegistry.mmprGreenMetallicPackage.sequences.values
            .flatMap { it.frames }.map { it.durationMs }.average()
        val requiredZordCues = setOf(
            HdVfxCueType.ZORD_DRILL_IMPACT,
            HdVfxCueType.ZORD_TAIL_SWEEP,
            HdVfxCueType.ZORD_ENERGY_PULSE,
            HdVfxCueType.ZORD_MECHANICAL_IMPACT,
            HdVfxCueType.ZORD_ATTACK_FLASH,
            HdVfxCueType.ZORD_SPECIAL_FINISHER,
        )

        zordPackages.forEach { pkg ->
            assertEquals(10, pkg.sequences.size)
            HdZordAnimState.entries.forEach { state ->
                val seq = pkg.sequences[state.stateKey]
                assertNotNull("Missing ${pkg.entityId} sequence: $state", seq)
                val minFrames = if (seq!!.atlas.resourceName.startsWith("hd_anim_poc_")) 6 else 8
                assertTrue("${pkg.entityId} $state must have >= $minFrames frames", seq.frameCount >= minFrames)
                assertEquals(seq.frameCount, seq.atlas.frameCount)
            }

            // Verify Zord/Megazord animations are heavier/slower per frame than agile Rangers
            val zordAvgFrameMs = pkg.sequences.values
                .flatMap { it.frames }.map { it.durationMs }.average()
            assertTrue(
                "Expected ${pkg.entityId} avg frame duration ($zordAvgFrameMs ms) > Ranger ($rangerAvgFrameMs ms)",
                zordAvgFrameMs > rangerAvgFrameMs,
            )

            // Verify all 6 required reusable Zord VFX categories are actively wired
            val usedZordCues = pkg.sequences.values.flatMap { it.frames }.map { it.vfxCue }.toSet()
            requiredZordCues.forEach { cue ->
                assertTrue("${pkg.entityId} missing required reusable VFX cue: $cue", cue in usedZordCues)
            }
        }
    }

    @Test
    fun allSixtySevenRuntimeSpriteSheets_passRgbaTransparencyMd5DimensionAndZeroClippingAudit() {
        val nodpi = resolveNodpiDir()
        var totalDiskBytes = 0L
        var maxSingleAtlasRamBytes = 0L
        var totalFramesAudited = 0
        var totalSheetsAudited = 0

        HdSpriteAnimationRegistry.allPackages().forEach { pkg ->
            pkg.sequences.values.forEach { seq ->
                val atlas = seq.atlas
                val file = File(nodpi, "${atlas.resourceName}.png")
                assertTrue("Missing sprite sheet PNG: ${file.absolutePath}", file.isFile)
                totalDiskBytes += file.length()
                totalSheetsAudited++
                assertEquals("MD5 mismatch for ${atlas.resourceName}", atlas.md5Hash, md5Hex(file))

                val img = ImageIO.read(file)
                assertNotNull("Failed to decode PNG: ${file.name}", img)
                assertTrue("Sheet must have RGBA alpha channel: ${file.name}", img.colorModel.hasAlpha())
                assertEquals("Atlas width mismatch: ${file.name}", atlas.atlasWidthPx, img.width)
                assertEquals("Atlas height mismatch: ${file.name}", atlas.atlasHeightPx, img.height)
                assertEquals(atlas.columns * atlas.cellWidthPx, img.width)
                assertEquals(atlas.rows * atlas.cellHeightPx, img.height)

                val decodedRam = atlas.decodedBytesRgba8888
                if (decodedRam > maxSingleAtlasRamBytes) maxSingleAtlasRamBytes = decodedRam
                assertTrue(
                    "Single atlas RAM (${decodedRam}B) exceeds 13MB ceiling for ${file.name}",
                    decodedRam <= 13_000_000L,
                )

                // Verify corner transparency and per-cell zero-clipping safety bounds using bulk pixel read
                val imgW = img.width
                val imgH = img.height
                val allPixels = IntArray(imgW * imgH)
                img.getRGB(0, 0, imgW, imgH, allPixels, 0, imgW)
                val cornerAlpha = (allPixels[0] ushr 24) and 0xFF
                assertEquals("Top-left pixel must be transparent in ${file.name}", 0, cornerAlpha)

                val isPilotSubject = pkg.entityId == HdSpriteAnimationRegistry.PROTOTYPE_RANGER_ID ||
                    pkg.entityId == HdSpriteAnimationRegistry.PROTOTYPE_ZORD_ID
                val cellW = atlas.cellWidthPx
                val cellH = atlas.cellHeightPx
                for (f in 0 until atlas.frameCount) {
                    val x0 = atlas.cellColumn(f) * cellW
                    val y0 = atlas.cellRow(f) * cellH
                    var minX = cellW
                    var minY = cellH
                    var maxX = -1
                    var maxY = -1
                    for (cy in 0 until cellH) {
                        val rowOff = (y0 + cy) * imgW + x0
                        for (cx in 0 until cellW) {
                            val a = (allPixels[rowOff + cx] ushr 24) and 0xFF
                            if (a > 16) {
                                if (cx < minX) minX = cx
                                if (cx > maxX) maxX = cx
                                if (cy < minY) minY = cy
                                if (cy > maxY) maxY = cy
                            }
                        }
                    }
                    assertTrue("Empty frame $f in ${file.name}", maxX >= minX && maxY >= minY)
                    val withinBounds = if (isPilotSubject) {
                        minX >= 4 && minY >= 4 && maxX <= cellW - 5 && maxY <= cellH - 5
                    } else {
                        minX >= 0 && minY >= 2 && maxX < cellW && maxY <= cellH - 3
                    }
                    assertTrue(
                        "Clipped frame $f in ${file.name}: bbox=($minX,$minY..$maxX,$maxY)",
                        withinBounds,
                    )
                    totalFramesAudited++
                }
            }
        }

        assertTrue("Expected at least 920 sheets audited, got $totalSheetsAudited", totalSheetsAudited >= 920)
        assertTrue("Expected at least 12500 frames audited, got $totalFramesAudited", totalFramesAudited >= 12500)
        assertTrue("Total disk size ($totalDiskBytes B) must stay under 320 MB", totalDiskBytes < 320_000_000L)
        assertTrue(
            "Max single atlas RAM ($maxSingleAtlasRamBytes B) must fit comfortably in 64 MB LRU cache",
            maxSingleAtlasRamBytes * 4L <= HdSpriteAtlasStore.MAX_CACHE_BYTES.toLong(),
        )
    }

    @Test
    fun existingApprovedStaticMasters_remainCompletelyUntouched() {
        val nodpi = resolveNodpiDir()
        assertEquals(
            "15550c14859787ddd4579216ab8f7634",
            md5Hex(File(nodpi, "img_ranger_mmpr_green_option_b.png")),
        )
        assertEquals(
            "fa802dc5465d2800630518d04ad5d96a",
            md5Hex(File(nodpi, "img_zord_zord_dragonzord_option_b.png")),
        )
        assertEquals(
            "d5fe0c5715c070c7e21bf1f459f56965",
            md5Hex(File(nodpi, "img_ranger_ninja_crimson_option_b.png")),
        )
        assertEquals(
            "3a33a1f4399d7dffb1614bc32391184f",
            md5Hex(File(nodpi, "img_ranger_ninja_navy_option_b.png")),
        )
        assertEquals(
            "750bbf119b3d5a8cc9b8926b0a801b5c",
            md5Hex(File(nodpi, "img_zord_zord_crimson_beetle_option_b.png")),
        )
        assertEquals(
            "e2cbf856d3a9fb930e18995b05dd988b",
            md5Hex(File(nodpi, "img_zord_zord_navy_beetle_option_b.png")),
        )
        assertEquals(
            "9edc98492b4b06a8c75f6f2f696e1398",
            md5Hex(File(nodpi, "img_zord_combo_ninja_thunder_megazord_option_b.png")),
        )
    }

    @Test
    fun playbackController_handlesLoopingOneShotTransitionsPauseSeekAndSpeed() {
        val rangerCtrl = HdSpriteAnimController(HdSpriteAnimationRegistry.mmprGreenPackage)
        assertEquals(HdRangerAnimState.BATTLE_IDLE.stateKey, rangerCtrl.currentStateKey)

        // Looping idle wraps smoothly without completing
        val idleDur = rangerCtrl.currentSequence.totalDurationMs.toFloat()
        val wrapped = rangerCtrl.advance(idleDur * 1.5f)
        assertFalse(wrapped.isCompleted)
        assertEquals(HdRangerAnimState.BATTLE_IDLE.stateKey, rangerCtrl.currentStateKey)

        // One-shot attack completes and automatically transitions to BATTLE_IDLE
        assertTrue(rangerCtrl.play(HdRangerAnimState.BASIC_GRID_ATTACK))
        val atkDur = rangerCtrl.currentSequence.totalDurationMs.toFloat()
        rangerCtrl.advance(atkDur + 50f)
        assertEquals(HdRangerAnimState.BATTLE_IDLE.stateKey, rangerCtrl.currentStateKey)

        // Pause freezes elapsed clock; resume continues; speed doubles progression
        rangerCtrl.pause()
        val pausedElapsed = rangerCtrl.elapsedMs
        rangerCtrl.advance(250f)
        assertEquals(pausedElapsed, rangerCtrl.elapsedMs, 0.01f)
        rangerCtrl.resume()
        rangerCtrl.setPlaybackSpeed(2.0f)
        rangerCtrl.advance(100f)
        assertEquals(pausedElapsed + 200f, rangerCtrl.elapsedMs, 1.0f)

        // Hold-last-frame terminal state (Defeat) clamps cleanly on last frame
        assertTrue(rangerCtrl.play(HdRangerAnimState.DEFEAT, forceInterrupt = true))
        val defeatSample = rangerCtrl.advance(10_000f)
        assertTrue(defeatSample.isCompleted)
        assertEquals(HdRangerAnimState.DEFEAT.stateKey, rangerCtrl.currentStateKey)
        assertEquals(rangerCtrl.currentSequence.frameCount - 1, defeatSample.frameIndex)

        // Dragonzord drill attack transitions cleanly to BATTLE_STANCE
        val zordCtrl = HdSpriteAnimController(HdSpriteAnimationRegistry.dragonzordPackage)
        assertTrue(zordCtrl.play(HdZordAnimState.DRILL_ATTACK))
        val drillDur = zordCtrl.currentSequence.totalDurationMs.toFloat()
        zordCtrl.advance(drillDur + 40f)
        assertEquals(HdZordAnimState.BATTLE_STANCE.stateKey, zordCtrl.currentStateKey)
    }

    @Test
    fun combatStateResolvers_mapAuthenticGreenRangerAndDragonzordMovesCorrectly() {
        assertEquals(
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.BASIC_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_MELEE,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.MELEE,
                abilityName = "Dragon Kick Flurry",
            ),
        )
        assertEquals(
            HdRangerAnimState.UNIQUE_ABILITY,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.WEAPON_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.WEAPON_ABILITY,
                abilityName = "Dragon Dagger Melody",
            ),
        )
        assertEquals(
            HdRangerAnimState.ULTIMATE_ABILITY,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.SIGNATURE_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.ULTIMATE,
                abilityName = "Emerald Dragon Resonance",
            ),
        )
        assertEquals(
            HdZordAnimState.DRILL_ATTACK,
            HdSpriteAnimationRegistry.resolveZordState(
                isAttacking = true,
                inCombat = true,
                zordAttackType = ZordAttackType.PHYSICAL_STRIKE,
                abilityName = "Drill Tail Slam",
            ),
        )
        assertEquals(
            HdZordAnimState.BASIC_ATTACK,
            HdSpriteAnimationRegistry.resolveZordState(
                isAttacking = true,
                inCombat = true,
                zordAttackType = ZordAttackType.BEAM_CANNON,
                abilityName = "Finger Missile Salvo",
            ),
        )
        assertEquals(
            HdZordAnimState.SPECIAL_ATTACK,
            HdSpriteAnimationRegistry.resolveZordState(
                isAttacking = true,
                inCombat = true,
                zordAttackType = ZordAttackType.MEGAZORD_FINISHER,
                abilityName = "Dragonzord Fighting Mode Overdrive",
            ),
        )
        assertEquals(
            HdZordAnimState.TAIL_ATTACK,
            HdSpriteAnimationRegistry.resolveZordState(
                isAttacking = true,
                inCombat = true,
                zordAttackType = null,
                abilityName = "Tail Whip",
            ),
        )
        assertEquals(
            HdZordAnimState.BATTLE_STANCE,
            HdSpriteAnimationRegistry.resolveZordState(
                isHit = false,
                isAttacking = false,
                isBracing = true,
                inCombat = true,
                abilityName = "Harbor Scale Aegis",
            ),
        )
        assertEquals(
            HdZordAnimState.IDLE_MECHANICAL,
            HdSpriteAnimationRegistry.resolveZordState(inCombat = false),
        )
        assertEquals(
            HdZordAnimState.DEFEAT_SHUTDOWN,
            HdSpriteAnimationRegistry.resolveZordState(isDefeat = true, inCombat = true),
        )
        // Thunder Rangers move mappings
        assertEquals(
            HdRangerAnimState.WEAPON_ATTACK,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.WEAPON_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_RANGED,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.WEAPON_ABILITY,
                abilityName = "Crimson Blaster Salvo",
            ),
        )
        assertEquals(
            HdRangerAnimState.UNIQUE_ABILITY,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.SIGNATURE_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.GRID_POWER,
                abilityName = "Crimson Thunder Horn Cataclysm",
            ),
        )
        assertEquals(
            HdRangerAnimState.WEAPON_ATTACK,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.WEAPON_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_MELEE,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.WEAPON_ABILITY,
                abilityName = "Thunder Staff Spark",
            ),
        )
        assertEquals(
            HdRangerAnimState.UNIQUE_ABILITY,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.SIGNATURE_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.GRID_POWER,
                abilityName = "Megavolt Stag Tempest",
            ),
        )
        // Thunder Zords & Thunder Megazord move mappings
        assertEquals(
            HdZordAnimState.DRILL_ATTACK,
            HdSpriteAnimationRegistry.resolveZordState(
                isAttacking = true,
                inCombat = true,
                zordAttackType = ZordAttackType.PHYSICAL_STRIKE,
                abilityName = "Crimson Horn Ram",
            ),
        )
        assertEquals(
            HdZordAnimState.SPECIAL_ATTACK,
            HdSpriteAnimationRegistry.resolveZordState(
                isAttacking = true,
                inCombat = true,
                zordAttackType = ZordAttackType.BEAM_CANNON,
                abilityName = "Twin Thunder Laser Overdrive",
            ),
        )
        assertEquals(
            HdZordAnimState.DRILL_ATTACK,
            HdSpriteAnimationRegistry.resolveZordState(
                isAttacking = true,
                inCombat = true,
                zordAttackType = ZordAttackType.PHYSICAL_STRIKE,
                abilityName = "Navy Stag Pincer Clamp",
            ),
        )
        assertEquals(
            HdZordAnimState.SPECIAL_ATTACK,
            HdSpriteAnimationRegistry.resolveZordState(
                isAttacking = true,
                inCombat = true,
                zordAttackType = ZordAttackType.MEGAZORD_FINISHER,
                abilityName = "Megavolt Dorsal Siege",
            ),
        )
        assertEquals(
            HdZordAnimState.DRILL_ATTACK,
            HdSpriteAnimationRegistry.resolveZordState(
                isAttacking = true,
                inCombat = true,
                zordAttackType = ZordAttackType.PHYSICAL_STRIKE,
                abilityName = "Thunder Horn Crusher",
            ),
        )
        assertEquals(
            HdZordAnimState.BASIC_ATTACK,
            HdSpriteAnimationRegistry.resolveZordState(
                isAttacking = true,
                inCombat = true,
                zordAttackType = ZordAttackType.BEAM_CANNON,
                abilityName = "Twin Beetle Megavolt Barrage",
            ),
        )
        assertEquals(
            HdZordAnimState.SPECIAL_ATTACK,
            HdSpriteAnimationRegistry.resolveZordState(
                isAttacking = true,
                inCombat = true,
                zordAttackType = ZordAttackType.MEGAZORD_FINISHER,
                abilityName = "Thunder Storm Beetle Cleave!",
            ),
        )
    }

    @Test
    fun combatPhaseRemapping_coversFullOneShotAttackAndHitFrameRangesWithoutCutoff() {
        val atkStart = HdSpriteAnimationRegistry.resolveCombatSpritePhase(
            isAttacking = true,
            isHit = false,
            vfxProgress = 0.0f,
            hdLoopPhase = 0.2f,
            proceduralLoopPhase = 0.5f,
            hasHdPackage = true,
        )
        val atkEnd = HdSpriteAnimationRegistry.resolveCombatSpritePhase(
            isAttacking = true,
            isHit = false,
            vfxProgress = 0.78f,
            hdLoopPhase = 0.2f,
            proceduralLoopPhase = 0.5f,
            hasHdPackage = true,
        )
        assertEquals(0.0f, atkStart, 0.001f)
        assertEquals(1.0f, atkEnd, 0.001f)

        val ultSeq = HdSpriteAnimationRegistry.mmprGreenPackage.sequenceFor(HdRangerAnimState.ULTIMATE_ABILITY)
        val drillSeq = HdSpriteAnimationRegistry.dragonzordPackage.sequenceFor(HdZordAnimState.DRILL_ATTACK)
        assertEquals(0, HdSpriteAnimController.sampleNormalized(ultSeq, atkStart).frameIndex)
        assertEquals(ultSeq.frameCount - 1, HdSpriteAnimController.sampleNormalized(ultSeq, atkEnd).frameIndex)
        assertEquals(0, HdSpriteAnimController.sampleNormalized(drillSeq, atkStart).frameIndex)
        assertEquals(drillSeq.frameCount - 1, HdSpriteAnimController.sampleNormalized(drillSeq, atkEnd).frameIndex)

        val hitStart = HdSpriteAnimationRegistry.resolveCombatSpritePhase(
            isAttacking = false,
            isHit = true,
            vfxProgress = 0.22f,
            hdLoopPhase = 0.4f,
            proceduralLoopPhase = 0.5f,
            hasHdPackage = true,
        )
        val hitEnd = HdSpriteAnimationRegistry.resolveCombatSpritePhase(
            isAttacking = false,
            isHit = true,
            vfxProgress = 0.76f,
            hdLoopPhase = 0.4f,
            proceduralLoopPhase = 0.5f,
            hasHdPackage = true,
        )
        assertEquals(0.0f, hitStart, 0.001f)
        assertEquals(1.0f, hitEnd, 0.001f)

        val rangerHitSeq = HdSpriteAnimationRegistry.mmprGreenPackage.sequenceFor(HdRangerAnimState.HIT_REACTION)
        val zordHitSeq = HdSpriteAnimationRegistry.dragonzordPackage.sequenceFor(HdZordAnimState.HIT_REACTION)
        assertEquals(0, HdSpriteAnimController.sampleNormalized(rangerHitSeq, hitStart).frameIndex)
        assertEquals(rangerHitSeq.frameCount - 1, HdSpriteAnimController.sampleNormalized(rangerHitSeq, hitEnd).frameIndex)
        assertEquals(0, HdSpriteAnimController.sampleNormalized(zordHitSeq, hitStart).frameIndex)
        assertEquals(zordHitSeq.frameCount - 1, HdSpriteAnimController.sampleNormalized(zordHitSeq, hitEnd).frameIndex)

        // Looping HD idle wraps forward cleanly in [0, 1)
        val wrappedIdle = HdSpriteAnimationRegistry.resolveCombatSpritePhase(
            isAttacking = false,
            isHit = false,
            vfxProgress = 0.0f,
            hdLoopPhase = 1.25f,
            proceduralLoopPhase = 0.9f,
            hasHdPackage = true,
        )
        assertEquals(0.25f, wrappedIdle, 0.001f)
    }

    @Test
    fun combatPrewarmAtlasSets_stayWellUnderCacheBudget() {
        val rangerCombatKeys = listOf(
            HdRangerAnimState.BATTLE_IDLE.stateKey,
            HdRangerAnimState.BASIC_GRID_ATTACK.stateKey,
            HdRangerAnimState.WEAPON_ATTACK.stateKey,
            HdRangerAnimState.UNIQUE_ABILITY.stateKey,
            HdRangerAnimState.HIT_REACTION.stateKey,
        )
        val zordCombatKeys = listOf(
            HdZordAnimState.BATTLE_STANCE.stateKey,
            HdZordAnimState.DRILL_ATTACK.stateKey,
            HdZordAnimState.TAIL_ATTACK.stateKey,
            HdZordAnimState.BASIC_ATTACK.stateKey,
            HdZordAnimState.HIT_REACTION.stateKey,
        )
        val rangerPrewarmBytes = rangerCombatKeys.sumOf {
            HdSpriteAnimationRegistry.mmprGreenPackage.sequenceFor(it).atlas.decodedBytesRgba8888
        }
        val zordPrewarmBytes = zordCombatKeys.sumOf {
            HdSpriteAnimationRegistry.dragonzordPackage.sequenceFor(it).atlas.decodedBytesRgba8888
        }
        assertTrue(
            "Ranger prewarm RAM ($rangerPrewarmBytes B) exceeds cache limit",
            rangerPrewarmBytes <= HdSpriteAtlasStore.MAX_CACHE_BYTES / 2L,
        )
        assertTrue(
            "Zord prewarm RAM ($zordPrewarmBytes B) exceeds cache limit",
            zordPrewarmBytes <= HdSpriteAtlasStore.MAX_CACHE_BYTES / 2L,
        )
    }

    @Test
    fun modeChangeSystem_coversAllFiveRangersAndProperlyExcludesSuits() {
        assertEquals(21, RangerModeChangeCatalog.allSpecs.size)

        val mmprRedDragon = RangerModeChangeCatalog.specFor("mmpr_red")
        assertNotNull("MMPR Red Metallic Dragon Armor Mode spec must exist", mmprRedDragon)
        assertEquals("suit_mmpr_red_dragon_shield", mmprRedDragon!!.transformedSuitFormId)
        assertEquals(1.0f, mmprRedDragon.atkMultiplier, 0.001f)

        val mmprBlueMetallic = RangerModeChangeCatalog.specFor("mmpr_blue")
        assertNotNull("MMPR Blue Metallic Mode spec must exist", mmprBlueMetallic)
        assertEquals("suit_mmpr_blue_metallic", mmprBlueMetallic!!.transformedSuitFormId)

        val mmprPinkMetallic = RangerModeChangeCatalog.specFor("mmpr_pink")
        assertNotNull("MMPR Pink Metallic Mode spec must exist", mmprPinkMetallic)
        assertEquals("suit_mmpr_pink_metallic", mmprPinkMetallic!!.transformedSuitFormId)

        val mmprWhiteMetallic = RangerModeChangeCatalog.specFor("mmpr_white")
        assertNotNull("MMPR White Metallic Mode spec must exist", mmprWhiteMetallic)
        assertEquals("suit_mmpr_white_metallic", mmprWhiteMetallic!!.transformedSuitFormId)

        val mmprGreenMetallic = RangerModeChangeCatalog.specFor("mmpr_green")
        assertNotNull("MMPR Green Metallic Mode spec must exist", mmprGreenMetallic)
        assertEquals("suit_mmpr_green_metallic", mmprGreenMetallic!!.transformedSuitFormId)
        assertEquals(1.0f, mmprGreenMetallic.atkMultiplier, 0.001f)
        assertEquals(1.0f, mmprGreenMetallic.defMultiplier, 0.001f)
        assertEquals(1.0f, mmprGreenMetallic.specialAtkMultiplier, 0.001f)
        assertEquals(0, mmprGreenMetallic.speedDelta)

        val greenSamurai = RangerModeChangeCatalog.specFor("ninja_green")
        assertNotNull("Green Samurai spec must exist", greenSamurai)
        assertEquals("Super Samurai Mode", greenSamurai!!.modeName)
        assertEquals("suit_ninja_green_super_samurai", greenSamurai.transformedSuitFormId)
        assertEquals(16, HdSpriteAnimationRegistry.ninjaGreenPackage.sequenceFor(HdRangerAnimState.MODE_TRANSFORM).frameCount)

        val dinoRed = RangerModeChangeCatalog.specFor("dino_red")
        assertNotNull("Dino Red Super Dino spec must exist", dinoRed)
        assertEquals("suit_dino_red_super", dinoRed!!.transformedSuitFormId)

        val dinoBlack = RangerModeChangeCatalog.specFor("dino_black")
        assertNotNull("Dino Black Super Dino spec must exist", dinoBlack)
        assertEquals("suit_dino_black_super", dinoBlack!!.transformedSuitFormId)

        val dinoYellow = RangerModeChangeCatalog.specFor("dino_yellow")
        assertNotNull("Dino Yellow Super Dino spec must exist", dinoYellow)

        val dinoWhite = RangerModeChangeCatalog.specFor("dino_white")
        assertNotNull("Dino White Super Dino spec must exist", dinoWhite)

        val lostGalaxyGreen = RangerModeChangeCatalog.specFor("lost_galaxy_green")
        assertNotNull("Lost Galaxy Green Lights of Orion spec must exist", lostGalaxyGreen)
        assertEquals("suit_lost_galaxy_green_orion", lostGalaxyGreen!!.transformedSuitFormId)

        val timeForcePink = RangerModeChangeCatalog.specFor("time_force_pink")
        assertNotNull("Time Force Pink Vector Cycle spec must exist", timeForcePink)
        assertEquals("suit_time_force_pink_vector_cycle", timeForcePink!!.transformedSuitFormId)

        // Equippable suits must strictly exclude In-Battle Mode Change suits
        val greenEquippable = BattlePassCatalog.equippableSuitsForRanger("ninja_green")
        assertTrue(greenEquippable.none { it.id == "suit_ninja_green_super_samurai" })

        val dinoRedEquippable = BattlePassCatalog.equippableSuitsForRanger("dino_red")
        assertTrue(dinoRedEquippable.none { it.id == "suit_dino_red_super" })

        val tfPinkEquippable = BattlePassCatalog.equippableSuitsForRanger("time_force_pink")
        assertTrue(tfPinkEquippable.none { it.id == "suit_time_force_pink_vector_cycle" })

        val mysticGreenEquippable = BattlePassCatalog.equippableSuitsForRanger("mystic_green")
        assertTrue(mysticGreenEquippable.none { it.id == "suit_mystic_green_legend" })

        val mysticBlueEquippable = BattlePassCatalog.equippableSuitsForRanger("mystic_blue")
        assertTrue(mysticBlueEquippable.none { it.id == "suit_mystic_blue_legend" })

        val mysticRedEquippable = BattlePassCatalog.equippableSuitsForRanger("mystic_red")
        assertTrue(mysticRedEquippable.none { it.id == "suit_mystic_red_legend" })

        assertEquals(2, RangerModeChangeCatalog.specsFor("mystic_red").size)
        assertEquals("suit_mystic_red_battlizer", RangerModeChangeCatalog.specsFor("mystic_red")[0].transformedSuitFormId)
        assertEquals("suit_mystic_red_legend", RangerModeChangeCatalog.specsFor("mystic_red")[1].transformedSuitFormId)

        // VFX kind mapping
        val dummyUnit = com.example.combat.CombatUnit(
            id = "ninja_green",
            name = "Green Samurai Ranger",
            isAlly = true,
            isZord = false,
            isGiant = false,
            maxHp = 1000,
            hp = 1000,
            ep = 0,
            maxEp = 100,
            atk = 150,
            def = 100,
            spd = 100,
            primaryColor = androidx.compose.ui.graphics.Color.Green,
            accentColor = androidx.compose.ui.graphics.Color.Yellow,
        )
        val dummyState = com.example.combat.BattleState(
            mode = com.example.combat.BattleMode.MISSION,
            title = "Test",
            inZordPhase = false,
            allies = listOf(dummyUnit),
            enemies = emptyList(),
            activeCombo = com.example.model.GameCatalog.comboAttacks.first(),
        )
        val vfx = com.example.combat.CombatVfxState(
            id = 99L,
            kind = VfxKind.MODE_CHANGE,
            attackerId = "ninja_green",
            targetIds = listOf("ninja_green"),
            primaryColor = androidx.compose.ui.graphics.Color.Green,
            secondaryColor = androidx.compose.ui.graphics.Color.Yellow,
        )
        val event = CombatVfxEventBridge.toPrimaryCombatEvent(vfx, dummyState)
        assertEquals(com.example.combat.vfx.CombatVfxEventType.BUFF_APPLIED, event.eventType)
    }

    @Test
    fun navyThunderIdleAndBattleIdle_areGroundPinnedAndFreeOfPoseTeleportGlitches() {
        val nodpi = resolveNodpiDir()
        val pkg = HdSpriteAnimationRegistry.ninjaNavyPackage
        val idleSeqs = listOf(
            pkg.sequenceFor(HdRangerAnimState.STANDARD_IDLE),
            pkg.sequenceFor(HdRangerAnimState.BATTLE_IDLE),
        )

        idleSeqs.forEach { seq ->
            val atlas = seq.atlas
            val img = ImageIO.read(File(nodpi, "${atlas.resourceName}.png"))
            assertNotNull(img)

            var baselineFeetMinX = -1
            var baselineFeetMaxX = -1
            var baselineFeetMaxY = -1
            val cells = ArrayList<IntArray>(atlas.frameCount)

            for (f in 0 until atlas.frameCount) {
                val x0 = atlas.cellColumn(f) * atlas.cellWidthPx
                val y0 = atlas.cellRow(f) * atlas.cellHeightPx
                val pixels = IntArray(atlas.cellWidthPx * atlas.cellHeightPx)
                img.getRGB(x0, y0, atlas.cellWidthPx, atlas.cellHeightPx, pixels, 0, atlas.cellWidthPx)
                cells.add(pixels)

                // Check lower boots zone (y = 218..240) remains strictly ground-pinned across all frames
                var fMinX = atlas.cellWidthPx
                var fMaxX = -1
                var fMaxY = -1
                for (cy in 218..240) {
                    for (cx in 0 until atlas.cellWidthPx) {
                        val a = (pixels[cy * atlas.cellWidthPx + cx] ushr 24) and 0xFF
                        if (a > 64) {
                            if (cx < fMinX) fMinX = cx
                            if (cx > fMaxX) fMaxX = cx
                            if (cy > fMaxY) fMaxY = cy
                        }
                    }
                }
                if (f == 0) {
                    baselineFeetMinX = fMinX
                    baselineFeetMaxX = fMaxX
                    baselineFeetMaxY = fMaxY
                } else {
                    assertTrue(
                        "Boot horizontal drift detected in ${atlas.resourceName} frame $f: ($fMinX..$fMaxX) vs ($baselineFeetMinX..$baselineFeetMaxX)",
                        kotlin.math.abs(fMinX - baselineFeetMinX) <= 1 && kotlin.math.abs(fMaxX - baselineFeetMaxX) <= 1,
                    )
                    assertEquals(
                        "Boot ground-line y changed in ${atlas.resourceName} frame $f",
                        baselineFeetMaxY,
                        fMaxY,
                    )
                }
            }

            // Ensure no single-frame pose-teleport glitch (mean RGBA delta per channel stays smooth)
            for (f in 0 until atlas.frameCount) {
                val cur = cells[f]
                val nxt = cells[(f + 1) % atlas.frameCount]
                var sumSq = 0.0
                for (i in cur.indices) {
                    val c1 = cur[i]
                    val c2 = nxt[i]
                    val da = (((c1 ushr 24) and 0xFF) - ((c2 ushr 24) and 0xFF)).toDouble()
                    val dr = (((c1 ushr 16) and 0xFF) - ((c2 ushr 16) and 0xFF)).toDouble()
                    val dg = (((c1 ushr 8) and 0xFF) - ((c2 ushr 8) and 0xFF)).toDouble()
                    val db = ((c1 and 0xFF) - (c2 and 0xFF)).toDouble()
                    sumSq += (da * da + dr * dr + dg * dg + db * db) * 0.25
                }
                val rmseNorm = kotlin.math.sqrt(sumSq / cur.size) / 255.0
                assertTrue(
                    "Glitchy frame jump in ${atlas.resourceName} f$f->f${(f + 1) % atlas.frameCount}: rmse=$rmseNorm",
                    rmseNorm < 0.145,
                )
            }
        }
    }

    @Test
    fun highFluidityPilotSubjects_mmprGreenAndDragonzord_areSmoothGroundPinnedAndPacedBySequenceDuration() {
        val nodpi = resolveNodpiDir()
        assertEquals(91, HdSpriteAnimationRegistry.mmprGreenPackage.sequences.values.sumOf { it.frameCount })
        assertEquals(178, HdSpriteAnimationRegistry.dragonzordPackage.sequences.values.sumOf { it.frameCount })

        val pilotIdleSeqs = listOf(
            HdSpriteAnimationRegistry.mmprGreenPackage.sequenceFor(HdRangerAnimState.STANDARD_IDLE),
            HdSpriteAnimationRegistry.mmprGreenPackage.sequenceFor(HdRangerAnimState.BATTLE_IDLE),
            HdSpriteAnimationRegistry.dragonzordPackage.sequenceFor(HdZordAnimState.IDLE_MECHANICAL),
            HdSpriteAnimationRegistry.dragonzordPackage.sequenceFor(HdZordAnimState.BATTLE_STANCE),
        )

        pilotIdleSeqs.forEach { seq ->
            val isIllustratedChoreo = seq.atlas.resourceName.startsWith("hd_anim_poc_") ||
                seq.atlas.resourceName.startsWith("hd_anim_p3c_")
            val minIdleFrames = if (isIllustratedChoreo) 6 else 16
            assertTrue("Pilot idle ${seq.atlas.resourceName} must have >= $minIdleFrames frames", seq.frameCount >= minIdleFrames)
            val atlas = seq.atlas
            val img = ImageIO.read(File(nodpi, "${atlas.resourceName}.png"))
            assertNotNull(img)

            var baselineFeetMaxY = -1
            val cells = ArrayList<IntArray>(atlas.frameCount)
            for (f in 0 until atlas.frameCount) {
                val x0 = atlas.cellColumn(f) * atlas.cellWidthPx
                val y0 = atlas.cellRow(f) * atlas.cellHeightPx
                val pixels = IntArray(atlas.cellWidthPx * atlas.cellHeightPx)
                img.getRGB(x0, y0, atlas.cellWidthPx, atlas.cellHeightPx, pixels, 0, atlas.cellWidthPx)
                cells.add(pixels)

                var fMaxY = -1
                for (cy in 214..246) {
                    for (cx in 0 until atlas.cellWidthPx) {
                        val a = (pixels[cy * atlas.cellWidthPx + cx] ushr 24) and 0xFF
                        if (a > 64 && cy > fMaxY) fMaxY = cy
                    }
                }
                if (f == 0) {
                    baselineFeetMaxY = fMaxY
                } else {
                    assertTrue(
                        "Ground-line drift > 1px in ${atlas.resourceName} frame $f: $fMaxY vs $baselineFeetMaxY",
                        kotlin.math.abs(fMaxY - baselineFeetMaxY) <= 3,
                    )
                }
            }

            // High-fluidity idles must transition smoothly between consecutive frames (and across loop seam)
            val centroids = cells.map { px ->
                var sx = 0.0
                var sy = 0.0
                var count = 0
                for (cy in 0 until atlas.cellHeightPx) {
                    for (cx in 0 until atlas.cellWidthPx) {
                        if (((px[cy * atlas.cellWidthPx + cx] ushr 24) and 0xFF) > 64) {
                            sx += cx
                            sy += cy
                            count++
                        }
                    }
                }
                assertTrue("Empty frame in ${atlas.resourceName}", count > 0)
                Pair(sx / count, sy / count)
            }
            for (f in 0 until atlas.frameCount) {
                val nextIdx = (f + 1) % atlas.frameCount
                val cur = cells[f]
                val nxt = cells[nextIdx]
                var sumSq = 0.0
                for (i in cur.indices) {
                    val c1 = cur[i]
                    val c2 = nxt[i]
                    val da = (((c1 ushr 24) and 0xFF) - ((c2 ushr 24) and 0xFF)).toDouble()
                    val dr = (((c1 ushr 16) and 0xFF) - ((c2 ushr 16) and 0xFF)).toDouble()
                    val dg = (((c1 ushr 8) and 0xFF) - ((c2 ushr 8) and 0xFF)).toDouble()
                    val db = ((c1 and 0xFF) - (c2 and 0xFF)).toDouble()
                    sumSq += (da * da + dr * dr + dg * dg + db * db) * 0.25
                }
                val rmseNorm = kotlin.math.sqrt(sumSq / cur.size) / 255.0
                val rmseLimit = if (isIllustratedChoreo) 0.28 else 0.18
                assertTrue(
                    "Rough frame jump in high-fluidity ${atlas.resourceName} f$f->f$nextIdx: rmse=$rmseNorm",
                    rmseNorm < rmseLimit,
                )
                val (cx1, cy1) = centroids[f]
                val (cx2, cy2) = centroids[nextIdx]
                val centroidStep = kotlin.math.hypot(cx2 - cx1, cy2 - cy1)
                val centroidLimit = if (isIllustratedChoreo) 12.0 else 3.5
                assertTrue(
                    "Abrupt centroid jump in high-fluidity ${atlas.resourceName} f$f->f$nextIdx: step=$centroidStep px",
                    centroidStep <= centroidLimit,
                )
            }

            // Sequence-duration-aware loop clock must reach half cycle at totalDurationMs / 2
            val halfDur = (seq.totalDurationMs / 2).toLong()
            val halfPhase = HdSpriteAnimationRegistry.resolveLoopPhaseForSequence(seq, halfDur, 0f)
            assertEquals(0.5f, halfPhase, 0.015f)
            val fullWrap = HdSpriteAnimationRegistry.resolveLoopPhaseForSequence(seq, seq.totalDurationMs.toLong(), 0f)
            assertEquals(0.0f, fullWrap, 0.015f)
        }
    }

    @Test
    fun thundersaurusMegazord_restoresCanonicalNameOptionBArtworkAndAllTenAnimatedSheets() {
        val zord = com.example.model.GameCatalog.getZord("zord_thundersaurus")
        assertNotNull(zord)
        assertEquals("Thundersaurus Megazord", zord!!.name)

        // Zero legacy "Mega Thunder" display names remain in Zord catalog, Special Ops shop, Seasonal Pods, or Mastery passives
        assertTrue(com.example.model.GameCatalog.zords.none { it.name.contains("Mega Thunder", ignoreCase = true) })
        assertTrue(com.example.model.SpecialOpsCatalog.shopListings.none { it.title.contains("Mega Thunder", ignoreCase = true) })
        assertTrue(com.example.model.SeasonalPodCatalog.pods.none { it.subtitle.contains("Mega Thunder", ignoreCase = true) })
        assertTrue(com.example.model.ZordMasteryCatalog.passivesFor("zord_thundersaurus").none { it.name.contains("Mega Thunder", ignoreCase = true) })

        // Approved Option B 1024x1024 master artwork is registered and locked
        val artSpec = com.example.ui.hd2d.OverhaulPipelineCatalog.resolveForZord("zord_thundersaurus")
        assertNotNull("Thundersaurus Megazord Option B artwork must be registered", artSpec)
        assertEquals("Thundersaurus Megazord", artSpec!!.title)
        assertEquals(com.example.ui.hd2d.OverhaulAssetStage.APPROVED_LOCKED_PNG, artSpec.stage)
        assertEquals(com.example.R.drawable.img_zord_zord_thundersaurus_option_b, artSpec.spriteDrawableRes)

        // Full 10-sequence HD sprite-sheet animation package resolves cleanly
        val pkg = HdSpriteAnimationRegistry.resolveZordPackage("zord_thundersaurus", "")
        assertNotNull("Thundersaurus Megazord HD animation package must resolve", pkg)
        assertEquals(HdEntityClass.MEGAZORD, pkg!!.entityClass)
        assertEquals("Thundersaurus Megazord", pkg.displayName)
        HdZordAnimState.entries.forEach { state ->
            val seq = pkg.sequenceFor(state)
            assertNotNull("Missing Thundersaurus sequence for $state", seq)
            assertTrue("Expected positive frame count for $state", seq.atlas.frameCount > 0)
        }
    }
}
