package com.example

import com.example.combat.VfxKind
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
                "ninja_crimson",
                "ninja_navy",
                "zord_dragonzord",
                "zord_crimson_beetle",
                "zord_navy_beetle",
                "combo_ninja_thunder_megazord",
            ),
            HdSpriteAnimationRegistry.registeredEntityIds(),
        )
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green", "classic"))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("ninja_crimson", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveRangerPackage("ninja_navy", null))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_dragonzord", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_dragonzord", "standard"))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_crimson_beetle", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_navy_beetle", ""))
        assertNotNull(HdSpriteAnimationRegistry.resolveZordPackage("combo_ninja_thunder_megazord", ""))

        // Alternate costumes and non-registered entities must remain untouched
        assertNull(HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green", "drakkon"))
        assertNull(HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green", "armored"))
        assertNull(HdSpriteAnimationRegistry.resolveRangerPackage("ninja_navy", "suit_ninja_navy_plate"))
        assertNull(HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_red", null))
        assertNull(HdSpriteAnimationRegistry.resolveRangerPackage("alien_white", null))
        assertNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_dragonzord", "battle"))
        assertNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_dragonzord_battle_mode", ""))
        assertNull(HdSpriteAnimationRegistry.resolveZordPackage("zord_dino_megazord", ""))
    }

    @Test
    fun mmprGreenAndThunderRangerPackages_satisfyAllNineSequencesAndTargetFrameRanges() {
        val rangerPackages = listOf(
            HdSpriteAnimationRegistry.mmprGreenPackage,
            HdSpriteAnimationRegistry.ninjaCrimsonPackage,
            HdSpriteAnimationRegistry.ninjaNavyPackage,
        )

        val expectedRanges = mapOf(
            HdRangerAnimState.STANDARD_IDLE to 6..10,
            HdRangerAnimState.BATTLE_IDLE to 8..12,
            HdRangerAnimState.BASIC_GRID_ATTACK to 10..16,
            HdRangerAnimState.WEAPON_ATTACK to 12..20,
            HdRangerAnimState.UNIQUE_ABILITY to 16..24,
            HdRangerAnimState.ULTIMATE_ABILITY to 24..36,
            HdRangerAnimState.HIT_REACTION to 5..8,
            HdRangerAnimState.VICTORY to 10..16,
            HdRangerAnimState.DEFEAT to 8..14,
        )

        rangerPackages.forEach { pkg ->
            assertEquals(HdEntityClass.RANGER, pkg.entityClass)
            assertEquals(9, pkg.sequences.size)
            expectedRanges.forEach { (state, range) ->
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

        val rangerAvgFrameMs = HdSpriteAnimationRegistry.mmprGreenPackage.sequences.values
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
                assertTrue("${pkg.entityId} $state must have >= 8 frames", seq!!.frameCount >= 8)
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
                    "Single atlas RAM (${decodedRam}B) exceeds 6.5MB ceiling for ${file.name}",
                    decodedRam <= 6_500_000L,
                )

                // Verify corner transparency and per-cell zero-clipping safety bounds
                val cornerAlpha = (img.getRGB(0, 0) ushr 24) and 0xFF
                assertEquals("Top-left pixel must be transparent in ${file.name}", 0, cornerAlpha)

                for (f in 0 until atlas.frameCount) {
                    val x0 = atlas.cellColumn(f) * atlas.cellWidthPx
                    val y0 = atlas.cellRow(f) * atlas.cellHeightPx
                    var minX = atlas.cellWidthPx
                    var minY = atlas.cellHeightPx
                    var maxX = -1
                    var maxY = -1
                    for (cy in 0 until atlas.cellHeightPx) {
                        for (cx in 0 until atlas.cellWidthPx) {
                            val a = (img.getRGB(x0 + cx, y0 + cy) ushr 24) and 0xFF
                            if (a > 16) {
                                if (cx < minX) minX = cx
                                if (cx > maxX) maxX = cx
                                if (cy < minY) minY = cy
                                if (cy > maxY) maxY = cy
                            }
                        }
                    }
                    assertTrue("Empty frame $f in ${file.name}", maxX >= minX && maxY >= minY)
                    assertTrue(
                        "Clipped frame $f in ${file.name}: bbox=($minX,$minY..$maxX,$maxY)",
                        minX >= 4 && minY >= 4 && maxX <= atlas.cellWidthPx - 5 && maxY <= atlas.cellHeightPx - 5,
                    )
                    totalFramesAudited++
                }
            }
        }

        assertEquals(67, totalSheetsAudited)
        assertEquals(828, totalFramesAudited)
        assertTrue("Total disk size ($totalDiskBytes B) must stay under 25 MB", totalDiskBytes < 25_000_000L)
        assertTrue(
            "Max single atlas RAM ($maxSingleAtlasRamBytes B) must fit comfortably in 36 MB LRU cache",
            maxSingleAtlasRamBytes * 4L <= HdSpriteAtlasStore.MAX_CACHE_BYTES.toLong(),
        )
    }

    @Test
    fun existingApprovedStaticMasters_remainCompletelyUntouched() {
        val nodpi = resolveNodpiDir()
        assertEquals(
            "bec62b834cda8a78fff9b7cc756ca1d1",
            md5Hex(File(nodpi, "img_ranger_mmpr_green_option_b.png")),
        )
        assertEquals(
            "fa802dc5465d2800630518d04ad5d96a",
            md5Hex(File(nodpi, "img_zord_zord_dragonzord_option_b.png")),
        )
        assertEquals(
            "6e66eb37eed719fb0b00504d87d4ff6e",
            md5Hex(File(nodpi, "img_ranger_ninja_crimson_option_b.png")),
        )
        assertEquals(
            "c00b1de21a69a3e543e8448adf01b099",
            md5Hex(File(nodpi, "img_ranger_ninja_navy_option_b.png")),
        )
        assertEquals(
            "3456153b8b41e716b0cc3e408cc1af9d",
            md5Hex(File(nodpi, "img_zord_zord_crimson_beetle_option_b.png")),
        )
        assertEquals(
            "fd59ee68dc8f644547c6f3a9e8f90952",
            md5Hex(File(nodpi, "img_zord_zord_navy_beetle_option_b.png")),
        )
        assertEquals(
            "ca89f58e0ae2d4e8809bface45ce4634",
            md5Hex(File(nodpi, "img_zord_combo_ninja_thunder_megazord_option_b.png")),
        )
    }

    @Test
    fun playbackController_handlesLoopingOneShotTransitionsPauseSeekAndSpeed() {
        val rangerCtrl = HdSpriteAnimController(HdSpriteAnimationRegistry.mmprGreenPackage)
        assertEquals(HdRangerAnimState.STANDARD_IDLE.stateKey, rangerCtrl.currentStateKey)

        // Looping idle wraps smoothly without completing
        val idleDur = rangerCtrl.currentSequence.totalDurationMs.toFloat()
        val wrapped = rangerCtrl.advance(idleDur * 1.5f)
        assertFalse(wrapped.isCompleted)
        assertEquals(HdRangerAnimState.STANDARD_IDLE.stateKey, rangerCtrl.currentStateKey)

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
        assertEquals(9, defeatSample.frameIndex)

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
}
