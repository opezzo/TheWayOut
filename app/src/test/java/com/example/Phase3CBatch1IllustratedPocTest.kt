package com.example

import com.example.ui.hd2d.anim.HdPhase3CIllustratedPocManifest
import com.example.ui.hd2d.anim.HdPocArtisticApprovalStatus
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimController
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdZordAnimState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest
import javax.imageio.ImageIO

/**
 * Gate 1 Technical Validation suite for Phase 3C Batch 1 — Individually Illustrated Animation PoC
 * (Classic MMPR Green + Dragonzord).
 *
 * Verifies:
 * 1. All 7 PoC PNG sheets exist, match exact MD5 hashes, exact 256x256-cell atlas dimensions,
 *    RGBA alpha channel, binary alpha (0 semi-transparent pixels), transparent corners,
 *    zero clipping inside [4..251], and 100% unique frames (zero duplicate frames).
 * 2. Playback stability through [HdSpriteAnimController] at 1x, 2x, and 3x speed, including
 *    DRAGON_DAGGER_ATTACK -> ATTACK_RECOVERY -> BATTLE_IDLE seamless state chaining.
 * 3. Protected approved character masters and legacy animations remain untouched byte-for-byte.
 * 4. Artistic approval gate remains explicitly PENDING_USER_IN_GAME_INSPECTION.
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
    fun pocCatalogContainsAllSevenIndependentlyAddressableSequencesPendingArtisticApproval() {
        val entries = HdPhase3CIllustratedPocManifest.allPocEntries
        assertEquals("Expected exactly 7 Batch 1 PoC sequences", 7, entries.size)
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
                "Choreographic PoC frame count must be compact (5..12), not bloated 32-frame quota",
                entry.sequence.frameCount in 5..12,
            )
        }
    }

    @Test
    fun allSevenPocSpriteSheetsPassGate1TechnicalPixelAndIntegrityChecks() {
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
    fun classicMmprGreenPocChainsDragonDaggerAttackThroughRecoveryIntoBattleIdleAt1x2x3x() {
        val pkg = HdPhase3CIllustratedPocManifest.classicMmprGreenPocPackage
        for (speed in listOf(1.0f, 2.0f, 3.0f)) {
            val controller = HdSpriteAnimController(pkg, HdRangerAnimState.WEAPON_ATTACK.stateKey)
            controller.setPlaybackSpeed(speed)

            var sawImpact = false
            var sawRecovery = false
            var returnedToIdle = false
            val seenFrames = mutableSetOf<Pair<String, Int>>()

            // Step in 16ms frames for up to 2.5 simulated seconds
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
        }
    }

    @Test
    fun dragonzordPocPlaysSignatureAttackAndHitReactionCleanlyAt1x2x3x() {
        val pkg = HdPhase3CIllustratedPocManifest.dragonzordPocPackage
        for (speed in listOf(1.0f, 2.0f, 3.0f)) {
            // Signature Drill Tail Attack -> Battle Stance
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

            // Hit Reaction -> Battle Stance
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
    fun protectedMastersAndLegacyProductionPackagesRemainUntouched() {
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

        // Default registry packages must still point to legacy assets until Gate 2 user approval
        val defaultGreenIdle = HdSpriteAnimationRegistry.mmprGreenPackage.sequenceFor(HdRangerAnimState.BATTLE_IDLE)
        assertEquals("hd_anim_mmpr_green_battle_idle", defaultGreenIdle.atlas.resourceName)
        assertNotEquals(
            HdPhase3CIllustratedPocManifest.mmprGreenBattleIdleSequence.atlas.resourceName,
            defaultGreenIdle.atlas.resourceName,
        )

        val defaultZordStance = HdSpriteAnimationRegistry.dragonzordPackage.sequenceFor(HdZordAnimState.BATTLE_STANCE)
        assertEquals("hd_anim_zord_dragonzord_battle_stance", defaultZordStance.atlas.resourceName)

        // Opt-in preview overlay keeps all non-PoC states working while swapping in PoC states
        val greenPreview = HdPhase3CIllustratedPocManifest.createClassicMmprGreenPreviewOverlay()
        assertEquals(
            "hd_anim_poc_mmpr_green_battle_idle",
            greenPreview.sequenceFor(HdRangerAnimState.BATTLE_IDLE).atlas.resourceName,
        )
        assertEquals(
            "hd_anim_poc_mmpr_green_attack_recovery",
            greenPreview.sequenceFor(HdPhase3CIllustratedPocManifest.STATE_KEY_ATTACK_RECOVERY).atlas.resourceName,
        )
        assertFalse(greenPreview.sequences[HdRangerAnimState.VICTORY.stateKey]?.atlas?.resourceName.isNullOrBlank())

        val zordPreview = HdPhase3CIllustratedPocManifest.createDragonzordPreviewOverlay()
        assertEquals(
            "hd_anim_poc_dragonzord_signature_attack",
            zordPreview.sequenceFor(HdZordAnimState.DRILL_ATTACK).atlas.resourceName,
        )
        assertFalse(zordPreview.sequences[HdZordAnimState.VICTORY.stateKey]?.atlas?.resourceName.isNullOrBlank())
    }
}
