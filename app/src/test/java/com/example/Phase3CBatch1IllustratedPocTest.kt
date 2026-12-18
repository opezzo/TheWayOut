package com.example

import com.example.combat.VfxKind
import com.example.model.ZordAttackType
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.RangerBattleRenderMode
import com.example.ui.hd2d.anim.HdPhase3CIllustratedPocManifest
import com.example.ui.hd2d.anim.HdPocArtisticApprovalStatus
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimController
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdVfxCueType
import com.example.ui.hd2d.anim.HdZordAnimState
import com.example.ui.hd2d.resolveRangerBattleRenderPlan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest
import javax.imageio.ImageIO

/**
 * Production Integration & Technical Validation suite for Phase 3C Batch 1 —
 * Individually Illustrated Animations (Classic MMPR Green + Dragonzord).
 *
 * Verifies:
 * 1. All 7 illustrated PNG sheets exist, match exact MD5 hashes, exact 256x256-cell atlas
 *    dimensions, RGBA alpha, crisp binary alpha (0 semi-transparent pixels), transparent corners,
 *    zero clipping inside [4..251], and 100% unique frames.
 * 2. All 7 sequences are integrated directly into the production Classic MMPR Green (`mmpr_green`)
 *    and Dragonzord (`zord_dragonzord`) animation packages with zero duplicate preview packages.
 * 3. Normal gameplay combat routing reaches all 7 illustrated sequences (Battle Idle, Dragon Dagger
 *    Attack, Unarmed Kick, Post-Attack Recovery -> Battle Idle, Dragonzord Battle Stance,
 *    Signature Drill Tail Attack, and Hit Reaction) and never gets stuck.
 * 4. Playback stability through [HdSpriteAnimController] at 1x, 2x, and 3x speed.
 * 5. Uncovered states preserve working legacy fallbacks; Metallic Green, protected masters, and
 *    legacy PNG files on disk remain untouched byte-for-byte.
 * 6. Artistic approval status remains explicitly PENDING_USER_IN_GAME_INSPECTION.
 */
class Phase3CBatch1IllustratedPocTest {

    private fun drawableFile(name: String): File {
        val candidates = listOf(
            File("src/main/res/drawable-nodpi/$name.png"),
            File("app/src/main/res/drawable-nodpi/$name.png"),
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate drawable-nodpi/$name.png from ${File(".").absolutePath}")
    }

    private fun md5Hex(file: File): String {
        val digest = MessageDigest.getInstance("MD5").digest(file.readBytes())
        return digest.joinToString("") { "%02x".format(it) }
    }

    @Test
    fun batch1CatalogContainsAllSevenProductionSequencesPendingArtisticApproval() {
        val entries = HdPhase3CIllustratedPocManifest.allPocEntries
        assertEquals("Expected exactly 7 Batch 1 illustrated sequences", 7, entries.size)
        assertEquals(7, entries.map { it.pocId }.toSet().size)

        val expectedIds = setOf(
            HdPhase3CIllustratedPocManifest.POC_ID_MMPR_GREEN_BATTLE_IDLE,
            HdPhase3CIllustratedPocManifest.POC_ID_MMPR_GREEN_DRAGON_DAGGER_ATTACK,
            HdPhase3CIllustratedPocManifest.POC_ID_MMPR_GREEN_UNARMED_KICK_ATTACK,
            HdPhase3CIllustratedPocManifest.POC_ID_MMPR_GREEN_ATTACK_RECOVERY,
            HdPhase3CIllustratedPocManifest.POC_ID_DRAGONZORD_BATTLE_STANCE,
            HdPhase3CIllustratedPocManifest.POC_ID_DRAGONZORD_SIGNATURE_ATTACK,
            HdPhase3CIllustratedPocManifest.POC_ID_DRAGONZORD_HIT_REACTION,
        )
        assertEquals(expectedIds, entries.map { it.pocId }.toSet())

        entries.forEach { entry ->
            assertNotNull(HdPhase3CIllustratedPocManifest.entryFor(entry.pocId))
            assertEquals(
                "Artistic approval must remain pending until user inspects in-game playback",
                HdPocArtisticApprovalStatus.PENDING_USER_IN_GAME_INSPECTION,
                entry.artisticApprovalStatus,
            )
            assertTrue(
                "Choreographic illustrated frame count must be compact (5..12)",
                entry.sequence.frameCount in 5..12,
            )
        }
    }

    @Test
    fun allSevenIllustratedSpriteSheetsPassGate1TechnicalPixelAndIntegrityChecks() {
        for (entry in HdPhase3CIllustratedPocManifest.allPocEntries) {
            val atlas = entry.sequence.atlas
            val file = drawableFile(atlas.resourceName)
            assertTrue("${atlas.resourceName}.png must exist", file.exists())
            assertEquals(
                "MD5 mismatch for ${atlas.resourceName}",
                atlas.md5Hash,
                md5Hex(file),
            )

            val img = ImageIO.read(file)
            assertNotNull("Failed to decode ${atlas.resourceName}", img)
            assertEquals(atlas.atlasWidthPx, img.width)
            assertEquals(atlas.atlasHeightPx, img.height)
            assertEquals(atlas.columns * 256, img.width)
            assertEquals(atlas.rows * 256, img.height)
            assertEquals(atlas.frameCount, entry.sequence.frames.size)
            assertTrue("${atlas.resourceName} must carry alpha channel", img.colorModel.hasAlpha())

            // Verify transparent outer sheet corners
            assertEquals(0, (img.getRGB(0, 0) ushr 24) and 0xFF)
            assertEquals(0, (img.getRGB(img.width - 1, 0) ushr 24) and 0xFF)
            assertEquals(0, (img.getRGB(0, img.height - 1) ushr 24) and 0xFF)
            assertEquals(0, (img.getRGB(img.width - 1, img.height - 1) ushr 24) and 0xFF)

            val frameHashes = mutableSetOf<String>()
            var semiTransparentPixels = 0
            for (f in 0 until atlas.frameCount) {
                val ox = atlas.cellColumn(f) * atlas.cellWidthPx
                val oy = atlas.cellRow(f) * atlas.cellHeightPx
                val md = MessageDigest.getInstance("MD5")
                var minX = 256
                var minY = 256
                var maxX = -1
                var maxY = -1
                var opaqueCount = 0

                for (py in 0 until 256) {
                    for (px in 0 until 256) {
                        val p = img.getRGB(ox + px, oy + py)
                        val a = (p ushr 24) and 0xFF
                        md.update((p ushr 24).toByte())
                        md.update((p ushr 16).toByte())
                        md.update((p ushr 8).toByte())
                        md.update(p.toByte())
                        if (a in 1..254) semiTransparentPixels++
                        if (a > 0) {
                            opaqueCount++
                            if (px < minX) minX = px
                            if (py < minY) minY = py
                            if (px > maxX) maxX = px
                            if (py > maxY) maxY = py
                        }
                    }
                }
                assertTrue("${atlas.resourceName} frame $f must not be empty", opaqueCount > 2500)
                assertTrue(
                    "${atlas.resourceName} frame $f clipped horizontally ($minX..$maxX)",
                    minX >= 4 && maxX <= 251,
                )
                assertTrue(
                    "${atlas.resourceName} frame $f clipped vertically ($minY..$maxY)",
                    minY >= 4 && maxY <= 251,
                )
                frameHashes.add(md.digest().joinToString("") { "%02x".format(it) })
            }
            assertEquals(
                "${atlas.resourceName} must have 0 semi-transparent pixels",
                0,
                semiTransparentPixels,
            )
            assertEquals(
                "${atlas.resourceName} must have zero duplicate frames",
                atlas.frameCount,
                frameHashes.size,
            )
        }
    }

    @Test
    fun allSevenIllustratedSequencesAreLiveInProductionPackagesAndUncoveredFallbacksRemainActive() {
        val greenPkg = HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green")
        assertNotNull("Production Classic MMPR Green package must resolve", greenPkg)
        greenPkg!!

        // 4 Classic MMPR Green illustrated sequences directly active in production
        assertEquals(HdRangerAnimState.BATTLE_IDLE.stateKey, greenPkg.defaultIdleStateKey)
        assertEquals(HdRangerAnimState.BATTLE_IDLE.stateKey, greenPkg.defaultCombatIdleStateKey)
        assertEquals(
            "hd_anim_poc_mmpr_green_battle_idle",
            greenPkg.sequenceFor(HdRangerAnimState.BATTLE_IDLE).atlas.resourceName,
        )
        assertEquals(
            "hd_anim_poc_mmpr_green_dragon_dagger_attack",
            greenPkg.sequenceFor(HdRangerAnimState.WEAPON_ATTACK).atlas.resourceName,
        )
        assertEquals(
            "hd_anim_poc_mmpr_green_unarmed_kick_attack",
            greenPkg.sequenceFor(HdRangerAnimState.BASIC_GRID_ATTACK).atlas.resourceName,
        )
        assertEquals(
            "hd_anim_poc_mmpr_green_attack_recovery",
            greenPkg.sequenceFor(HdPhase3CIllustratedPocManifest.STATE_KEY_ATTACK_RECOVERY).atlas.resourceName,
        )

        // Remaining 11 Classic MMPR Green states now use Phase 3C individually illustrated sheets (15/15 total)
        assertEquals("hd_anim_p3c_mmpr_green_standard_idle", greenPkg.sequenceFor(HdRangerAnimState.STANDARD_IDLE).atlas.resourceName)
        assertEquals("hd_anim_p3c_mmpr_green_unique_ability", greenPkg.sequenceFor(HdRangerAnimState.UNIQUE_ABILITY).atlas.resourceName)
        assertEquals("hd_anim_p3c_mmpr_green_ultimate_ability", greenPkg.sequenceFor(HdRangerAnimState.ULTIMATE_ABILITY).atlas.resourceName)
        assertEquals("hd_anim_p3c_mmpr_green_hit_reaction", greenPkg.sequenceFor(HdRangerAnimState.HIT_REACTION).atlas.resourceName)
        assertEquals("hd_anim_p3c_mmpr_green_block_reaction", greenPkg.sequenceFor(HdRangerAnimState.BLOCK_REACTION).atlas.resourceName)
        assertEquals("hd_anim_p3c_mmpr_green_combo_sequence", greenPkg.sequenceFor(HdRangerAnimState.COMBO_SEQUENCE).atlas.resourceName)
        assertEquals("hd_anim_p3c_mmpr_green_victory", greenPkg.sequenceFor(HdRangerAnimState.VICTORY).atlas.resourceName)
        assertEquals("hd_anim_p3c_mmpr_green_defeat", greenPkg.sequenceFor(HdRangerAnimState.DEFEAT).atlas.resourceName)
        assertEquals("hd_anim_p3c_mmpr_green_mode_transform", greenPkg.sequenceFor(HdRangerAnimState.MODE_TRANSFORM).atlas.resourceName)
        assertEquals("hd_anim_p3c_mmpr_green_entrance", greenPkg.sequenceFor(HdRangerAnimState.ENTRANCE).atlas.resourceName)
        assertEquals("hd_anim_p3c_mmpr_green_roll_call", greenPkg.sequenceFor(HdRangerAnimState.ROLL_CALL).atlas.resourceName)

        // Metallic MMPR Green remains strictly untouched (out of Batch 1 scope)
        val metallicPkg = HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_green", "suit_mmpr_green_metallic")
        assertNotNull(metallicPkg)
        metallicPkg!!
        assertEquals("hd_anim_mmpr_green_metallic_battle_idle", metallicPkg.sequenceFor(HdRangerAnimState.BATTLE_IDLE).atlas.resourceName)
        assertEquals("hd_anim_mmpr_green_metallic_weapon_attack", metallicPkg.sequenceFor(HdRangerAnimState.WEAPON_ATTACK).atlas.resourceName)
        assertEquals("hd_anim_mmpr_green_metallic_basic_attack", metallicPkg.sequenceFor(HdRangerAnimState.BASIC_GRID_ATTACK).atlas.resourceName)
        assertFalse(metallicPkg.sequences.containsKey(HdPhase3CIllustratedPocManifest.STATE_KEY_ATTACK_RECOVERY))

        // 3 Dragonzord illustrated sequences directly active in production
        val zordPkg = HdSpriteAnimationRegistry.resolveZordPackage("zord_dragonzord")
        assertNotNull("Production Dragonzord package must resolve", zordPkg)
        zordPkg!!
        assertEquals(
            "hd_anim_poc_dragonzord_battle_stance",
            zordPkg.sequenceFor(HdZordAnimState.BATTLE_STANCE).atlas.resourceName,
        )
        assertEquals(
            "hd_anim_poc_dragonzord_signature_attack",
            zordPkg.sequenceFor(HdZordAnimState.DRILL_ATTACK).atlas.resourceName,
        )
        assertEquals(
            "hd_anim_poc_dragonzord_hit_reaction",
            zordPkg.sequenceFor(HdZordAnimState.HIT_REACTION).atlas.resourceName,
        )

        // Uncovered Dragonzord states keep working legacy fallbacks
        assertEquals("hd_anim_zord_dragonzord_idle", zordPkg.sequenceFor(HdZordAnimState.IDLE_MECHANICAL).atlas.resourceName)
        assertEquals("hd_anim_zord_dragonzord_walk", zordPkg.sequenceFor(HdZordAnimState.MOVEMENT_WALK).atlas.resourceName)
        assertEquals("hd_anim_zord_dragonzord_basic_attack", zordPkg.sequenceFor(HdZordAnimState.BASIC_ATTACK).atlas.resourceName)
        assertEquals("hd_anim_zord_dragonzord_tail_attack", zordPkg.sequenceFor(HdZordAnimState.TAIL_ATTACK).atlas.resourceName)
        assertEquals("hd_anim_zord_dragonzord_special_attack", zordPkg.sequenceFor(HdZordAnimState.SPECIAL_ATTACK).atlas.resourceName)
        assertEquals("hd_anim_zord_dragonzord_victory", zordPkg.sequenceFor(HdZordAnimState.VICTORY).atlas.resourceName)
        assertEquals("hd_anim_zord_dragonzord_defeat", zordPkg.sequenceFor(HdZordAnimState.DEFEAT_SHUTDOWN).atlas.resourceName)
    }

    @Test
    fun normalGameplayCombatRoutingReachesAllSevenIllustratedSequencesAndReturnsCleanlyToIdle() {
        val greenPkg = HdSpriteAnimationRegistry.mmprGreenPackage
        val zordPkg = HdSpriteAnimationRegistry.dragonzordPackage

        // 1. Classic MMPR Green default combat idle -> Battle Idle (illustrated)
        val greenIdleState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.IDLE,
            pose = Hd2dRangerAnimPose.IDLE,
            isActing = false,
            isAttacking = false,
            isHit = false,
            inCombat = true,
            rangerId = "mmpr_green",
        )
        assertEquals(HdRangerAnimState.BATTLE_IDLE, greenIdleState)
        assertEquals("hd_anim_poc_mmpr_green_battle_idle", greenPkg.sequenceFor(greenIdleState).atlas.resourceName)

        // 2. Classic MMPR Green Move 0 ("Dragon Kick Flurry", live emitted VfxKind.MELEE) -> Unarmed Kick (illustrated)
        val kickState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.BASIC_ATTACK,
            pose = Hd2dRangerAnimPose.ATTACK_MELEE,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = VfxKind.MELEE,
            abilityName = "Dragon Kick Flurry",
            rangerId = "mmpr_green",
        )
        assertEquals(HdRangerAnimState.BASIC_GRID_ATTACK, kickState)
        assertEquals("hd_anim_poc_mmpr_green_unarmed_kick_attack", greenPkg.sequenceFor(kickState).atlas.resourceName)

        // 3. Classic MMPR Green Move 1 ("Dragon Dagger Melody", live emitted VfxKind.PHYSICAL) -> Unique Ability
        val daggerMelodyState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.BASIC_ATTACK,
            pose = Hd2dRangerAnimPose.ATTACK_RANGED,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = VfxKind.PHYSICAL,
            abilityName = "Dragon Dagger Melody",
            rangerId = "mmpr_green",
        )
        assertEquals(HdRangerAnimState.UNIQUE_ABILITY, daggerMelodyState)

        // 3b. Classic MMPR Green offensive weapon abilities -> Dragon Dagger Attack (illustrated)
        val weaponAbilityState = HdSpriteAnimationRegistry.resolveRangerState(
            category = RangerAnimCategory.WEAPON_ATTACK,
            pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
            isActing = true,
            isAttacking = true,
            isHit = false,
            inCombat = true,
            vfxKind = VfxKind.WEAPON_ABILITY,
            abilityName = "Dragon Dagger Counter-Chord",
            rangerId = "mmpr_green",
        )
        assertEquals(HdRangerAnimState.WEAPON_ATTACK, weaponAbilityState)
        assertEquals("hd_anim_poc_mmpr_green_dragon_dagger_attack", greenPkg.sequenceFor(weaponAbilityState).atlas.resourceName)

        // 4. Post-attack recovery window (0.78f..<1.0f) plays ATTACK_RECOVERY after WEAPON_ATTACK, then clears cleanly at >=1.0f
        val activeRecoveryKey = HdSpriteAnimationRegistry.resolvePostAttackRecoveryStateKey(
            pkg = greenPkg,
            completedAttackStateKey = weaponAbilityState.stateKey,
            isAttacker = true,
            isAttacking = false,
            isHit = false,
            isAlive = true,
            vfxProgress = 0.85f,
        )
        assertEquals(HdPhase3CIllustratedPocManifest.STATE_KEY_ATTACK_RECOVERY, activeRecoveryKey)

        val recoveryPhase = HdSpriteAnimationRegistry.resolveCombatSpritePhase(
            isAttacking = false,
            isHit = false,
            vfxProgress = 0.89f,
            hdLoopPhase = 0.25f,
            proceduralLoopPhase = 0.25f,
            hasHdPackage = true,
            isRecoveringFromAttack = true,
        )
        assertEquals(0.5f, recoveryPhase, 0.02f)

        val recoveryRenderPlan = resolveRangerBattleRenderPlan(
            rangerId = "mmpr_green",
            resolvedCategory = RangerAnimCategory.IDLE,
            resolvedPose = Hd2dRangerAnimPose.IDLE,
            inCombatScene = true,
            hdRangerAnimState = HdRangerAnimState.BATTLE_IDLE,
            hdStateKeyOverride = activeRecoveryKey,
            idleWave = recoveryPhase,
            atlasAvailableChecker = { true },
        )
        assertEquals(RangerBattleRenderMode.HD_SPRITE_SHEET, recoveryRenderPlan.mode)
        assertEquals(
            "hd_anim_poc_mmpr_green_attack_recovery",
            recoveryRenderPlan.hdSequence?.atlas?.resourceName,
        )

        // Recovery exits cleanly once VFX completes (never stuck)
        assertNull(
            HdSpriteAnimationRegistry.resolvePostAttackRecoveryStateKey(
                pkg = greenPkg,
                completedAttackStateKey = weaponAbilityState.stateKey,
                isAttacker = true,
                isAttacking = false,
                isHit = false,
                isAlive = true,
                vfxProgress = 1.0f,
            ),
        )

        // 5. Dragonzord combat stance, signature Drill Tail Slam, and Hit Reaction
        val zordStance = HdSpriteAnimationRegistry.resolveZordState(
            inCombat = true,
            zordId = "zord_dragonzord",
        )
        assertEquals(HdZordAnimState.BATTLE_STANCE, zordStance)
        assertEquals("hd_anim_poc_dragonzord_battle_stance", zordPkg.sequenceFor(zordStance).atlas.resourceName)

        val zordSignature = HdSpriteAnimationRegistry.resolveZordState(
            isAttacking = true,
            inCombat = true,
            zordAttackType = ZordAttackType.PHYSICAL_STRIKE,
            abilityName = "Drill Tail Slam",
            zordId = "zord_dragonzord",
        )
        assertEquals(HdZordAnimState.DRILL_ATTACK, zordSignature)
        assertEquals("hd_anim_poc_dragonzord_signature_attack", zordPkg.sequenceFor(zordSignature).atlas.resourceName)

        val zordHit = HdSpriteAnimationRegistry.resolveZordState(
            isHit = true,
            inCombat = true,
            zordId = "zord_dragonzord",
        )
        assertEquals(HdZordAnimState.HIT_REACTION, zordHit)
        assertEquals("hd_anim_poc_dragonzord_hit_reaction", zordPkg.sequenceFor(zordHit).atlas.resourceName)
    }

    @Test
    fun classicMmprGreenProductionPackageChainsDragonDaggerAttackThroughRecoveryIntoBattleIdleAt1x2x3x() {
        val pkg = HdSpriteAnimationRegistry.mmprGreenPackage
        for (speed in listOf(1.0f, 2.0f, 3.0f)) {
            val controller = HdSpriteAnimController(pkg, HdRangerAnimState.WEAPON_ATTACK.stateKey)
            controller.setPlaybackSpeed(speed)

            var sawImpact = false
            var sawRecovery = false
            var returnedToIdle = false
            val seenFrames = mutableSetOf<Pair<String, Int>>()

            for (step in 0 until 160) {
                val sample = controller.advance(16f)
                seenFrames.add(sample.sequence.stateKey to sample.frameIndex)
                if (sample.sequence.stateKey == HdRangerAnimState.WEAPON_ATTACK.stateKey && sample.frameMeta.isImpactFrame) {
                    sawImpact = true
                }
                if (sample.sequence.stateKey == HdPhase3CIllustratedPocManifest.STATE_KEY_ATTACK_RECOVERY) {
                    sawRecovery = true
                }
                if (sawRecovery && sample.sequence.stateKey == HdRangerAnimState.BATTLE_IDLE.stateKey) {
                    returnedToIdle = true
                    break
                }
            }

            assertTrue("Expected Dragon Dagger impact frame at ${speed}x", sawImpact)
            assertTrue("Expected transition into ATTACK_RECOVERY at ${speed}x", sawRecovery)
            assertTrue("Expected ATTACK_RECOVERY to return smoothly into BATTLE_IDLE at ${speed}x", returnedToIdle)
            assertTrue("Expected multiple unique frames sampled at ${speed}x", seenFrames.size >= 8)

            // Also verify Unarmed Kick returns cleanly to BATTLE_IDLE without getting stuck
            val kickCtrl = HdSpriteAnimController(pkg, HdRangerAnimState.BASIC_GRID_ATTACK.stateKey)
            kickCtrl.setPlaybackSpeed(speed)
            var kickImpact = false
            var kickReturned = false
            for (step in 0 until 120) {
                val sample = kickCtrl.advance(16f)
                if (sample.sequence.stateKey == HdRangerAnimState.BASIC_GRID_ATTACK.stateKey && sample.frameMeta.isImpactFrame) {
                    kickImpact = true
                }
                if (sample.sequence.stateKey == HdRangerAnimState.BATTLE_IDLE.stateKey) {
                    kickReturned = true
                    break
                }
            }
            assertTrue("Expected Unarmed Kick impact frame at ${speed}x", kickImpact)
            assertTrue("Expected Unarmed Kick to return to BATTLE_IDLE at ${speed}x", kickReturned)
        }
    }

    @Test
    fun dragonzordProductionPackagePlaysSignatureAttackAndHitReactionCleanlyAt1x2x3x() {
        val pkg = HdSpriteAnimationRegistry.dragonzordPackage
        for (speed in listOf(1.0f, 2.0f, 3.0f)) {
            val attackCtrl = HdSpriteAnimController(pkg, HdZordAnimState.DRILL_ATTACK.stateKey)
            attackCtrl.setPlaybackSpeed(speed)
            var sawDrillImpact = false
            var returnedToStance = false
            for (step in 0 until 120) {
                val sample = attackCtrl.advance(16f)
                if (sample.sequence.stateKey == HdZordAnimState.DRILL_ATTACK.stateKey && sample.frameMeta.isImpactFrame) {
                    sawDrillImpact = true
                }
                if (sample.sequence.stateKey == HdZordAnimState.BATTLE_STANCE.stateKey) {
                    returnedToStance = true
                    break
                }
            }
            assertTrue("Expected Dragonzord drill impact at ${speed}x", sawDrillImpact)
            assertTrue("Expected Dragonzord signature attack to return to BATTLE_STANCE at ${speed}x", returnedToStance)

            val hitCtrl = HdSpriteAnimController(pkg, HdZordAnimState.HIT_REACTION.stateKey)
            hitCtrl.setPlaybackSpeed(speed)
            var hitReturned = false
            for (step in 0 until 100) {
                val sample = hitCtrl.advance(16f)
                if (sample.sequence.stateKey == HdZordAnimState.BATTLE_STANCE.stateKey) {
                    hitReturned = true
                    break
                }
            }
            assertTrue("Expected Dragonzord hit reaction to return to BATTLE_STANCE at ${speed}x", hitReturned)
        }
    }

    @Test
    fun protectedMastersAndLegacyDiskAssetsRemainUntouchedByteForByte() {
        // Protected approved master images must remain byte-for-byte identical
        assertEquals(
            "15550c14859787ddd4579216ab8f7634",
            md5Hex(drawableFile("img_ranger_mmpr_green_option_b")),
        )
        assertEquals(
            "62ab177fc41cbcd35844de028ae550a7",
            md5Hex(drawableFile("img_weapon_mmpr_green_option_b")),
        )
        assertEquals(
            "fa802dc5465d2800630518d04ad5d96a",
            md5Hex(drawableFile("img_zord_zord_dragonzord_option_b")),
        )
        assertEquals(
            "725d1e69db4f7741eb2658b3cf3b773c",
            md5Hex(drawableFile("img_suit_suit_mmpr_green_metallic_option_b")),
        )

        // Replaced legacy PNG sheets remain preserved on disk (non-destructive rollback safety)
        assertEquals("01a94bb0a54600176361ef32af12cb8f", md5Hex(drawableFile("hd_anim_mmpr_green_battle_idle")))
        assertEquals("d09fd03e0c4212b2c81208a477d71b86", md5Hex(drawableFile("hd_anim_mmpr_green_basic_attack")))
        assertEquals("065e2db41df61f74e744565e83286a08", md5Hex(drawableFile("hd_anim_mmpr_green_weapon_attack")))
        assertEquals("dcdddb4a2d1972d99c8654679defeb2e", md5Hex(drawableFile("hd_anim_zord_dragonzord_battle_stance")))
        assertEquals("4ab9cf539b2c9a2f5f7b6772be2cebbd", md5Hex(drawableFile("hd_anim_zord_dragonzord_drill_attack")))
        assertEquals("f448a3f3b1b457c71606e5d59d4c6c44", md5Hex(drawableFile("hd_anim_zord_dragonzord_hit")))
    }

    @Test
    fun classicMmprGreenUnarmedKickHasMovingFootAnchoredVfxTrajectoryAndPreservesCues() {
        val kickSeq = HdSpriteAnimationRegistry.mmprGreenPackage.sequenceFor(HdRangerAnimState.BASIC_GRID_ATTACK)
        assertEquals(7, kickSeq.frameCount)
        assertEquals(7, kickSeq.frames.size)

        val expectedAnchors = listOf(
            0.70f to 0.85f, // F0: planted ready stance
            0.69f to 0.86f, // F1: coil / weight shift
            0.69f to 0.74f, // F2: chambered knee lift
            0.86f to 0.50f, // F3: full extended kick impact
            0.84f to 0.47f, // F4: elevated follow-through
            0.63f to 0.79f, // F5: retracting chamber
            0.69f to 0.85f, // F6: planted recovery
        )
        kickSeq.frames.forEachIndexed { idx, frame ->
            val (expX, expY) = expectedAnchors[idx]
            assertEquals("Frame $idx vfxAnchorX mismatch", expX, frame.vfxAnchorX, 0.001f)
            assertEquals("Frame $idx vfxAnchorY mismatch", expY, frame.vfxAnchorY, 0.001f)
        }

        // At least 3 distinct anchor positions (7 distinct foot poses) matching vertical lift & horizontal thrust
        val distinctAnchors = kickSeq.frames.map { "${it.vfxAnchorX},${it.vfxAnchorY}" }.toSet()
        assertTrue("Expected >= 3 distinct kicking-foot VFX anchors, got ${distinctAnchors.size}", distinctAnchors.size >= 3)
        assertEquals(7, distinctAnchors.size)
        assertTrue("Impact frame F3 must thrust forward of ready stance F0", kickSeq.frames[3].vfxAnchorX > kickSeq.frames[0].vfxAnchorX + 0.10f)
        assertTrue("Impact frame F3 must rise above chambered knee F2", kickSeq.frames[3].vfxAnchorY < kickSeq.frames[2].vfxAnchorY - 0.15f)
        assertTrue("Follow-through frame F4 must sit higher than impact peak F3", kickSeq.frames[4].vfxAnchorY < kickSeq.frames[3].vfxAnchorY)
        assertTrue("Landing frame F6 must return to ground level", kickSeq.frames[6].vfxAnchorY >= 0.84f)

        // Preserve frame 3 impact flash, frame 4 Grid Spark, and zero weapon slash cues
        assertEquals(HdVfxCueType.RANGER_IMPACT_FLASH, kickSeq.frames[3].vfxCue)
        assertTrue(kickSeq.frames[3].isImpactFrame)
        assertEquals(1.0f, kickSeq.frames[3].vfxIntensity, 0.001f)

        assertEquals(HdVfxCueType.RANGER_GRID_SPARK, kickSeq.frames[4].vfxCue)
        assertFalse(kickSeq.frames[4].isImpactFrame)
        assertEquals(0.55f, kickSeq.frames[4].vfxIntensity, 0.001f)

        listOf(0, 1, 2, 5, 6).forEach { idx ->
            assertEquals("Frame $idx should have no active VFX cue", HdVfxCueType.NONE, kickSeq.frames[idx].vfxCue)
            assertFalse("Frame $idx should not be an impact frame", kickSeq.frames[idx].isImpactFrame)
        }
        assertTrue(kickSeq.frames.none { it.vfxCue == HdVfxCueType.RANGER_WEAPON_SLASH })
    }
}
