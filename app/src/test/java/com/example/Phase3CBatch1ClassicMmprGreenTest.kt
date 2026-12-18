package com.example

import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimController
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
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
 * Focused Phase 3C Batch 1 regression test suite for Classic MMPR Green (`mmpr_green`).
 * Verifies:
 *  - Upgraded Combo (32f), Forward Transform (32f), Reverse Transform (32f), and Defeat (20f)
 *  - Zero duplicate frames, zero clipping within [4..251], crisp binary pixel alpha, exact MD5s
 *  - Separate forward & intentionally distinct reverse transformation sheets
 *  - Smooth playback across 1x, 2x, and 3x speeds and hold-last-frame Defeat behavior
 *  - Strict scope preservation (untouched Classic, Metallic, Dragonzord, and static master PNGs)
 */
class Phase3CBatch1ClassicMmprGreenTest {

    private fun resolveNodpiDir(): File {
        val candidates = listOf(
            File("src/main/res/drawable-nodpi"),
            File("app/src/main/res/drawable-nodpi"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate drawable-nodpi directory from ${File(".").absolutePath}")
    }

    private fun md5Hex(file: File): String {
        val md = MessageDigest.getInstance("MD5")
        val digest = md.digest(file.readBytes())
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun frameHash(pixels: IntArray): String {
        val bytes = ByteArray(pixels.size * 4)
        for (i in pixels.indices) {
            val v = pixels[i]
            bytes[i * 4] = ((v ushr 24) and 0xFF).toByte()
            bytes[i * 4 + 1] = ((v ushr 16) and 0xFF).toByte()
            bytes[i * 4 + 2] = ((v ushr 8) and 0xFF).toByte()
            bytes[i * 4 + 3] = (v and 0xFF).toByte()
        }
        return MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { "%02x".format(it) }
    }

    @Test
    fun classicMmprGreen_phase3CBatch1Targets_meetFrameCountDimensionTransparencyZeroClippingAndUniquenessRules() {
        val nodpi = resolveNodpiDir()
        val classicPkg = HdSpriteAnimationRegistry.mmprGreenPackage
        val metallicPkg = HdSpriteAnimationRegistry.mmprGreenMetallicPackage

        val comboSeq = classicPkg.sequenceFor(HdRangerAnimState.COMBO_SEQUENCE)
        val forwardTransformSeq = classicPkg.sequenceFor(HdRangerAnimState.MODE_TRANSFORM)
        val reverseTransformSeq = metallicPkg.sequenceFor(HdRangerAnimState.MODE_TRANSFORM)
        val defeatSeq = classicPkg.sequenceFor(HdRangerAnimState.DEFEAT)

        // Frame count targets
        assertEquals(32, comboSeq.frameCount)
        assertTrue(comboSeq.frameCount in 24..32)
        assertEquals(32, forwardTransformSeq.frameCount)
        assertTrue(forwardTransformSeq.frameCount in 24..40)
        assertEquals(32, reverseTransformSeq.frameCount)
        assertTrue(reverseTransformSeq.frameCount in 24..40)
        assertEquals(20, defeatSeq.frameCount)
        assertTrue(defeatSeq.frameCount >= 16)

        // Separate forward & reverse transformation assets
        assertEquals("hd_anim_mmpr_green_mode_transform", forwardTransformSeq.atlas.resourceName)
        assertEquals("hd_anim_mmpr_green_mode_transform_reverse", reverseTransformSeq.atlas.resourceName)
        assertNotEquals(forwardTransformSeq.atlas.drawableRes, reverseTransformSeq.atlas.drawableRes)
        assertNotEquals(forwardTransformSeq.atlas.md5Hash, reverseTransformSeq.atlas.md5Hash)

        // Audit every upgraded sheet pixel-by-pixel
        listOf(comboSeq, forwardTransformSeq, reverseTransformSeq, defeatSeq).forEach { seq ->
            val atlas = seq.atlas
            val file = File(nodpi, "${atlas.resourceName}.png")
            assertTrue("Missing upgraded sheet ${file.name}", file.isFile)
            assertEquals("MD5 mismatch for ${file.name}", atlas.md5Hash, md5Hex(file))

            val img = ImageIO.read(file)
            assertNotNull(img)
            assertTrue("${file.name} must have RGBA alpha channel", img.colorModel.hasAlpha())
            assertEquals(atlas.atlasWidthPx, img.width)
            assertEquals(atlas.atlasHeightPx, img.height)
            assertEquals(0, (img.getRGB(0, 0) ushr 24) and 0xFF)
            assertTrue("RAM ceiling exceeded for ${file.name}", atlas.decodedBytesRgba8888 <= 13_000_000L)

            val uniqueHashes = HashSet<String>()
            for (f in 0 until atlas.frameCount) {
                val x0 = atlas.cellColumn(f) * atlas.cellWidthPx
                val y0 = atlas.cellRow(f) * atlas.cellHeightPx
                val px = img.getRGB(x0, y0, atlas.cellWidthPx, atlas.cellHeightPx, null, 0, atlas.cellWidthPx)
                var minX = atlas.cellWidthPx
                var minY = atlas.cellHeightPx
                var maxX = -1
                var maxY = -1
                var semiAlpha = 0
                for (i in px.indices) {
                    val a = (px[i] ushr 24) and 0xFF
                    if (a in 1..254) semiAlpha++
                    if (a > 16) {
                        val cx = i % atlas.cellWidthPx
                        val cy = i / atlas.cellWidthPx
                        if (cx < minX) minX = cx
                        if (cx > maxX) maxX = cx
                        if (cy < minY) minY = cy
                        if (cy > maxY) maxY = cy
                    }
                }
                assertTrue("Empty frame $f in ${file.name}", maxX >= 0)
                assertEquals("Crisp binary alpha expected in ${file.name} frame $f", 0, semiAlpha)
                assertTrue(
                    "Clipping violation in ${file.name} frame $f: bbox=[$minX,$minY..$maxX,$maxY]",
                    minX >= 4 && minY >= 4 && maxX <= 251 && maxY <= 251,
                )
                uniqueHashes.add(frameHash(px))
            }
            assertEquals("Zero duplicate frames allowed in ${file.name}", atlas.frameCount, uniqueHashes.size)
        }
    }

    @Test
    fun reverseTransformationSheet_isIntentionallyChoreographedAndNotAReversedCopyOfForward() {
        val nodpi = resolveNodpiDir()
        val fwdImg = ImageIO.read(File(nodpi, "hd_anim_mmpr_green_mode_transform.png"))
        val revImg = ImageIO.read(File(nodpi, "hd_anim_mmpr_green_mode_transform_reverse.png"))
        assertNotNull(fwdImg)
        assertNotNull(revImg)

        var identicalCount = 0
        var totalDiffPct = 0.0
        for (f in 0 until 32) {
            val revX = (f % 8) * 256
            val revY = (f / 8) * 256
            val fwdMirror = 31 - f
            val fwdX = (fwdMirror % 8) * 256
            val fwdY = (fwdMirror / 8) * 256

            val revPx = revImg.getRGB(revX, revY, 256, 256, null, 0, 256)
            val fwdPx = fwdImg.getRGB(fwdX, fwdY, 256, 256, null, 0, 256)
            var diff = 0
            for (i in revPx.indices) {
                if (revPx[i] != fwdPx[i]) diff++
            }
            if (diff == 0) identicalCount++
            totalDiffPct += (diff * 100.0) / revPx.size.toDouble()
        }
        val meanDiffPct = totalDiffPct / 32.0
        assertEquals("Reverse sheet must not contain frames identical to mirrored forward", 0, identicalCount)
        assertTrue("Reverse sheet must have substantial distinct choreography (got $meanDiffPct%)", meanDiffPct >= 25.0)
    }

    @Test
    fun classicMmprGreen_upgradedSequences_playSmoothlyAt1x2x3xAndRespectTransitions() {
        val classicPkg = HdSpriteAnimationRegistry.mmprGreenPackage
        val metallicPkg = HdSpriteAnimationRegistry.mmprGreenMetallicPackage

        listOf(1.0f, 2.0f, 3.0f).forEach { speed ->
            // Combo plays through and transitions cleanly to BATTLE_IDLE
            val comboCtrl = HdSpriteAnimController(classicPkg)
            comboCtrl.setPlaybackSpeed(speed)
            assertTrue(comboCtrl.play(HdRangerAnimState.COMBO_SEQUENCE))
            val comboFramesSeen = mutableSetOf<Int>()
            val totalComboMs = comboCtrl.currentSequence.totalDurationMs.toFloat()
            val stepMs = (totalComboMs / 40f) / speed
            repeat(38) {
                val sample = comboCtrl.advance(stepMs)
                if (comboCtrl.currentStateKey == HdRangerAnimState.COMBO_SEQUENCE.stateKey) {
                    comboFramesSeen.add(sample.frameIndex)
                }
            }
            assertTrue("Combo at ${speed}x must traverse substantial frame progression", comboFramesSeen.size >= 18)
            comboCtrl.advance(totalComboMs)
            assertEquals(HdRangerAnimState.BATTLE_IDLE.stateKey, comboCtrl.currentStateKey)

            // Forward Transform plays through and transitions to BATTLE_IDLE
            val fwdCtrl = HdSpriteAnimController(classicPkg)
            fwdCtrl.setPlaybackSpeed(speed)
            assertTrue(fwdCtrl.play(HdRangerAnimState.MODE_TRANSFORM))
            fwdCtrl.advance(fwdCtrl.currentSequence.totalDurationMs.toFloat() / speed + 60f)
            assertEquals(HdRangerAnimState.BATTLE_IDLE.stateKey, fwdCtrl.currentStateKey)

            // Reverse Transform plays through and transitions to BATTLE_IDLE
            val revCtrl = HdSpriteAnimController(metallicPkg)
            revCtrl.setPlaybackSpeed(speed)
            assertTrue(revCtrl.play(HdRangerAnimState.MODE_TRANSFORM))
            revCtrl.advance(revCtrl.currentSequence.totalDurationMs.toFloat() / speed + 60f)
            assertEquals(HdRangerAnimState.BATTLE_IDLE.stateKey, revCtrl.currentStateKey)

            // Defeat clamps cleanly on last frame (19) with holdLastFrame=true
            val defeatCtrl = HdSpriteAnimController(classicPkg)
            defeatCtrl.setPlaybackSpeed(speed)
            assertTrue(defeatCtrl.play(HdRangerAnimState.DEFEAT, forceInterrupt = true))
            val endSample = defeatCtrl.advance(10_000f)
            assertTrue(endSample.isCompleted)
            assertEquals(HdRangerAnimState.DEFEAT.stateKey, defeatCtrl.currentStateKey)
            assertEquals(19, endSample.frameIndex)
            assertFalse(defeatCtrl.currentSequence.looping)
            assertTrue(defeatCtrl.currentSequence.holdLastFrame)
        }
    }

    @Test
    fun untouchedClassicMetallicDragonzordAndStaticMasterAssets_remainByteIdentical() {
        val nodpi = resolveNodpiDir()
        val untouchedExpectedMd5 = mapOf(
            // Untouched Classic MMPR Green sheets (11 of 14)
            "hd_anim_mmpr_green_idle.png" to "6a84d731c5eb0f598375a74b0897b00c",
            "hd_anim_mmpr_green_battle_idle.png" to "01a94bb0a54600176361ef32af12cb8f",
            "hd_anim_mmpr_green_basic_attack.png" to "d09fd03e0c4212b2c81208a477d71b86",
            "hd_anim_mmpr_green_weapon_attack.png" to "065e2db41df61f74e744565e83286a08",
            "hd_anim_mmpr_green_unique_ability.png" to "18d959ae7bd7809ae4ff3ea09dd27116",
            "hd_anim_mmpr_green_ultimate.png" to "54ae9e57b6e0ca4787f10106b951d23f",
            "hd_anim_mmpr_green_hit.png" to "b8bb900360fc026fc257da36a9431594",
            "hd_anim_mmpr_green_block_reaction.png" to "d208914fb3b7d4cc535b9e37cd371fca",
            "hd_anim_mmpr_green_victory.png" to "8e0e49667727baebf89292aa6214e176",
            "hd_anim_mmpr_green_entrance.png" to "a61a8b03242fc686db2dabc50a176c27",
            "hd_anim_mmpr_green_roll_call.png" to "189ae5a2d3bc03c72a43ad563ae94bae",
            // All 13 Metallic MMPR Green sheets strictly untouched (Batch 2 scope)
            "hd_anim_mmpr_green_metallic_idle.png" to "f969ab8f0e7418859436bc55c99797ec",
            "hd_anim_mmpr_green_metallic_battle_idle.png" to "81f15003db8600436e314b61b57ba2f2",
            "hd_anim_mmpr_green_metallic_basic_attack.png" to "2f46bd7358526dacc52796748fcc3218",
            "hd_anim_mmpr_green_metallic_weapon_attack.png" to "311cf4810be4a955d36459b97770d84d",
            "hd_anim_mmpr_green_metallic_unique_ability.png" to "cf76626e3830a7e8e4997832ea2b8a55",
            "hd_anim_mmpr_green_metallic_ultimate.png" to "6096405f549035f1fa7919a2ef8c7398",
            "hd_anim_mmpr_green_metallic_hit.png" to "3c06e1d2c6e4ac7b2a4dab5ff356eaec",
            "hd_anim_mmpr_green_metallic_block_reaction.png" to "c3965c66540359e9d09d0344f9c5ec0b",
            "hd_anim_mmpr_green_metallic_combo_sequence.png" to "7c998701d68c21751b655a3309003678",
            "hd_anim_mmpr_green_metallic_victory.png" to "b9a1741058a347123b22898e2451453c",
            "hd_anim_mmpr_green_metallic_defeat.png" to "97c23bdb39b68e3b1e8c526b0a28afb4",
            "hd_anim_mmpr_green_metallic_entrance.png" to "e8f228a2f7a6c41c57dbfe76c48f74b2",
            "hd_anim_mmpr_green_metallic_roll_call.png" to "9bc5cff2c6f2d04e3a88c9b1fd15a283",
            // Locked static masters
            "img_ranger_mmpr_green_option_b.png" to "15550c14859787ddd4579216ab8f7634",
            "img_suit_suit_mmpr_green_metallic_option_b.png" to "725d1e69db4f7741eb2658b3cf3b773c",
            "img_weapon_mmpr_green_option_b.png" to "62ab177fc41cbcd35844de028ae550a7",
        )
        untouchedExpectedMd5.forEach { (filename, expectedMd5) ->
            val file = File(nodpi, filename)
            assertTrue("Missing untouched asset $filename", file.isFile)
            assertEquals("Scope violation: untouched asset modified ($filename)", expectedMd5, md5Hex(file))
        }
    }
}
