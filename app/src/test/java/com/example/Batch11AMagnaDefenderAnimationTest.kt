package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.combat.CombatPacing
import com.example.combat.VfxKind
import com.example.combat.vfx.pixel.PixelVfxLayer
import com.example.model.GameCatalog
import com.example.model.RangerMoveCatalog
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimController
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdUniversalCanonicalBounds
import com.example.ui.hd2d.anim.HdVfxCueType
import com.example.ui.hd2d.drawHd2dRangerBattleSprite
import com.example.ui.theme.RangerSagaTheme
import java.security.MessageDigest
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Batch 11A — Magna Defender Animation Restoration Pilot verification suite.
 *
 * Inspects actual decoded sprite-sheet frames (256x256 cells), pixel-level weapon-to-hand
 * connectivity, inter-frame articulation, grounded boot alignment, 5-stage attack choreography,
 * 1x/2x/3x combat speed pacing, exact Sword/Blaster VFX anchor placement, and live Compose/Skia
 * rendering regression.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Batch11AMagnaDefenderAnimationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    private fun decodeAtlas(drawableRes: Int): Bitmap {
        val opts = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bmp = BitmapFactory.decodeResource(context.resources, drawableRes, opts)
        assertNotNull("Expected sprite atlas drawable $drawableRes to decode cleanly", bmp)
        return bmp
    }

    private fun rawDrawableMd5(drawableRes: Int): String {
        val bytes = context.resources.openRawResource(drawableRes).use { it.readBytes() }
        val digest = MessageDigest.getInstance("MD5").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    private data class CellBounds(
        val minX: Int,
        val minY: Int,
        val maxX: Int,
        val maxY: Int,
        val opaqueCount: Int,
    )

    private fun measureCellBounds(atlas: Bitmap, col: Int, row: Int, cellW: Int = 256, cellH: Int = 256): CellBounds {
        val ox = col * cellW
        val oy = row * cellH
        var minX = cellW
        var minY = cellH
        var maxX = -1
        var maxY = -1
        var count = 0
        for (y in 0 until cellH) {
            for (x in 0 until cellW) {
                if (AndroidColor.alpha(atlas.getPixel(ox + x, oy + y)) > 20) {
                    count++
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        return CellBounds(minX, minY, maxX, maxY, count)
    }

    private fun countOpaqueComponents(atlas: Bitmap, col: Int, row: Int, cellW: Int = 256, cellH: Int = 256): List<Int> {
        val ox = col * cellW
        val oy = row * cellH
        val visited = BooleanArray(cellW * cellH)
        val queue = IntArray(cellW * cellH)
        val componentSizes = mutableListOf<Int>()
        val dx = intArrayOf(-1, 0, 1, -1, 1, -1, 0, 1)
        val dy = intArrayOf(-1, -1, -1, 0, 0, 1, 1, 1)

        for (y in 0 until cellH) {
            for (x in 0 until cellW) {
                val idx = y * cellW + x
                if (visited[idx]) continue
                if (AndroidColor.alpha(atlas.getPixel(ox + x, oy + y)) <= 20) continue
                var head = 0
                var tail = 0
                queue[tail++] = idx
                visited[idx] = true
                while (head < tail) {
                    val cur = queue[head++]
                    val cx = cur % cellW
                    val cy = cur / cellW
                    for (d in 0 until 8) {
                        val nx = cx + dx[d]
                        val ny = cy + dy[d]
                        if (nx in 0 until cellW && ny in 0 until cellH) {
                            val nIdx = ny * cellW + nx
                            if (!visited[nIdx] && AndroidColor.alpha(atlas.getPixel(ox + nx, oy + ny)) > 20) {
                                visited[nIdx] = true
                                queue[tail++] = nIdx
                            }
                        }
                    }
                }
                componentSizes.add(tail)
            }
        }
        return componentSizes.sortedDescending()
    }

    private fun pixelDiffFraction(atlas: Bitmap, frameA: Int, frameB: Int, cols: Int, cellW: Int = 256, cellH: Int = 256): Float {
        val ax = (frameA % cols) * cellW
        val ay = (frameA / cols) * cellH
        val bx = (frameB % cols) * cellW
        val by = (frameB / cols) * cellH
        var changed = 0
        var unionOpaque = 0
        for (y in 0 until cellH) {
            for (x in 0 until cellW) {
                val pa = atlas.getPixel(ax + x, ay + y)
                val pb = atlas.getPixel(bx + x, by + y)
                val oa = AndroidColor.alpha(pa) > 20
                val ob = AndroidColor.alpha(pb) > 20
                if (oa || ob) {
                    unionOpaque++
                    if (pa != pb) changed++
                }
            }
        }
        return if (unionOpaque == 0) 0f else changed.toFloat() / unionOpaque.toFloat()
    }

    @Test
    fun magnaDefenderIdentityAndCompleteAnimationPackageStatesPresent() {
        val pkg = HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_magna_defender", null)
        assertNotNull("Magna Defender animation package must resolve", pkg)
        pkg!!

        assertEquals("lost_galaxy_magna_defender", pkg.entityId)
        assertTrue(
            "Character display name must be Magna Defender (never Magnet Defender)",
            pkg.displayName.contains("Magna Defender") && !pkg.displayName.contains("Magnet Defender", ignoreCase = true),
        )
        val rangerDef = GameCatalog.getRanger("lost_galaxy_magna_defender")
        assertNotNull(rangerDef)
        assertTrue(
            "Catalog ranger name must be Magna Defender",
            rangerDef!!.name.contains("Magna Defender") && !rangerDef.name.contains("Magnet", ignoreCase = true),
        )

        val expectedStates = HdRangerAnimState.coreNineStates + listOf(
            HdRangerAnimState.BLOCK_REACTION,
            HdRangerAnimState.COMBO_SEQUENCE,
            HdRangerAnimState.ENTRANCE,
            HdRangerAnimState.ROLL_CALL,
        )
        for (state in expectedStates) {
            val seq = pkg.sequences[state.stateKey]
            assertNotNull("Missing animation sequence for ${state.stateKey}", seq)
            assertEquals("Frame metadata size must match atlas frameCount for ${state.stateKey}", seq!!.atlas.frameCount, seq.frames.size)
            assertEquals("Cell width must be 256px for ${state.stateKey}", 256, seq.atlas.cellWidthPx)
            assertEquals("Cell height must be 256px for ${state.stateKey}", 256, seq.atlas.cellHeightPx)
        }

        // Verify all 9 core PNG sheets decode at exact atlas dimensions and match declared MD5 hashes
        for (state in HdRangerAnimState.coreNineStates) {
            val seq = pkg.sequenceFor(state.stateKey)
            val bmp = decodeAtlas(seq.atlas.drawableRes)
            try {
                assertEquals("Atlas width mismatch for ${state.stateKey}", seq.atlas.atlasWidthPx, bmp.width)
                assertEquals("Atlas height mismatch for ${state.stateKey}", seq.atlas.atlasHeightPx, bmp.height)
            } finally {
                bmp.recycle()
            }
            assertEquals(
                "MD5 mismatch for restored ${state.stateKey} sheet",
                seq.atlas.md5Hash,
                rawDrawableMd5(seq.atlas.drawableRes),
            )
        }
    }

    @Test
    fun allNineSpriteSheetsExhibitRealFullBodyArticulationNotStaticCutouts() {
        val pkg = HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_magna_defender", null)!!

        // Minimum peak-vs-frame0 pixel change thresholds proving real multi-region body articulation
        val expectedPeakDiffs = mapOf(
            HdRangerAnimState.STANDARD_IDLE to (4 to 0.14f),
            HdRangerAnimState.BATTLE_IDLE to (4 to 0.18f),
            HdRangerAnimState.BASIC_GRID_ATTACK to (5 to 0.42f),
            HdRangerAnimState.WEAPON_ATTACK to (8 to 0.44f),
            HdRangerAnimState.UNIQUE_ABILITY to (9 to 0.34f),
            HdRangerAnimState.ULTIMATE_ABILITY to (13 to 0.38f),
            HdRangerAnimState.HIT_REACTION to (2 to 0.35f),
            HdRangerAnimState.VICTORY to (7 to 0.36f),
            HdRangerAnimState.DEFEAT to (11 to 0.50f),
        )

        for ((state, pair) in expectedPeakDiffs) {
            val (peakFrame, minDiff) = pair
            val seq = pkg.sequenceFor(state.stateKey)
            val bmp = decodeAtlas(seq.atlas.drawableRes)
            try {
                val peakDiff = pixelDiffFraction(bmp, 0, peakFrame, seq.atlas.columns)
                assertTrue(
                    "Expected real full-body articulation in ${state.stateKey} (frame 0 vs $peakFrame diff=$peakDiff, required>=$minDiff)",
                    peakDiff >= minDiff,
                )
                // Confirm consecutive transitions are genuinely animated (not frozen identical frames across the whole sheet)
                var movingTransitions = 0
                for (i in 0 until seq.atlas.frameCount - 1) {
                    if (pixelDiffFraction(bmp, i, i + 1, seq.atlas.columns) >= 0.03f) {
                        movingTransitions++
                    }
                }
                assertTrue(
                    "Expected smooth multi-frame motion in ${state.stateKey} (movingTransitions=$movingTransitions)",
                    movingTransitions >= (seq.atlas.frameCount / 2),
                )
            } finally {
                bmp.recycle()
            }
        }
    }

    @Test
    fun weaponGripContinuityAndZeroFloatingWeaponsOrBakedInVfxBlobs() {
        val pkg = HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_magna_defender", null)!!

        // 1. Check pixel connectivity on ALL armed sprite sheets:
        //    Every frame must have a SINGLE main connected figure+weapon body (no floating disconnected weapon islands!)
        val armedStates = listOf(
            HdRangerAnimState.BATTLE_IDLE,
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
            HdRangerAnimState.VICTORY,
        )
        for (state in armedStates) {
            val seq = pkg.sequenceFor(state.stateKey)
            val bmp = decodeAtlas(seq.atlas.drawableRes)
            try {
                for (frameIdx in 0 until seq.atlas.frameCount) {
                    val col = seq.atlas.cellColumn(frameIdx)
                    val row = seq.atlas.cellRow(frameIdx)
                    val components = countOpaqueComponents(bmp, col, row)
                    assertTrue("${state.stateKey} frame $frameIdx must be non-empty", components.isNotEmpty())
                    val largest = components.first()
                    val detachedPixels = components.drop(1).sum()
                    assertTrue(
                        "${state.stateKey} frame $frameIdx has detached/floating weapon or limb island! " +
                            "(largest=$largest, detached=$detachedPixels, components=$components)",
                        detachedPixels <= 48,
                    )
                }
            } finally {
                bmp.recycle()
            }
        }

        // 2. Verify ZERO baked-in cartoonish VFX blobs (orange teardrop, flat red muzzle orb, or neon white-green boomerang)
        //    inside the 4 attack sprite sheets so movement reads cleanly without VFX.
        val attackStates = listOf(
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
        )
        for (state in attackStates) {
            val seq = pkg.sequenceFor(state.stateKey)
            val bmp = decodeAtlas(seq.atlas.drawableRes)
            try {
                var bakedOrangeMuzzleBlobPx = 0
                var bakedNeonRedBlobPx = 0
                for (y in 0 until bmp.height) {
                    for (x in 0 until bmp.width) {
                        val px = bmp.getPixel(x, y)
                        if (AndroidColor.alpha(px) < 128) continue
                        val r = AndroidColor.red(px)
                        val g = AndroidColor.green(px)
                        val b = AndroidColor.blue(px)
                        // Legacy baked orange teardrop was bright saturated orange (R>225, G 115..165, B<40)
                        if (r > 225 && g in 115..165 && b < 40) bakedOrangeMuzzleBlobPx++
                        // Legacy baked red muzzle circle was pure bright red (R>225, G<45, B<45)
                        if (r > 225 && g < 45 && b < 45) bakedNeonRedBlobPx++
                    }
                }
                assertTrue(
                    "${state.stateKey} must not contain baked-in orange VFX teardrop blobs (found $bakedOrangeMuzzleBlobPx px)",
                    bakedOrangeMuzzleBlobPx < 40,
                )
                assertTrue(
                    "${state.stateKey} must not contain baked-in red VFX orb blobs (found $bakedNeonRedBlobPx px)",
                    bakedNeonRedBlobPx < 40,
                )
            } finally {
                bmp.recycle()
            }
        }
    }

    @Test
    fun consistentProportionsZeroBorderClippingAndGroundedFootContact() {
        val pkg = HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_magna_defender", null)!!

        // Verify standard_idle cell 0 matches HdUniversalCanonicalBounds within +/-0.005f
        val stdSeq = pkg.sequenceFor(HdRangerAnimState.STANDARD_IDLE.stateKey)
        val stdBmp = decodeAtlas(stdSeq.atlas.drawableRes)
        try {
            val cell0 = measureCellBounds(stdBmp, 0, 0)
            val widthFrac = (cell0.maxX - cell0.minX + 1) / 256f
            val heightFrac = (cell0.maxY - cell0.minY + 1) / 256f
            val canonical = HdUniversalCanonicalBounds.boundsByEntityId.getValue("lost_galaxy_magna_defender")
            assertEquals("Canonical widthFraction mismatch", canonical.widthFraction, widthFrac, 0.005f)
            assertEquals("Canonical heightFraction mismatch", canonical.heightFraction, heightFrac, 0.005f)
        } finally {
            stdBmp.recycle()
        }

        // Verify ALL 116 frames across ALL 9 core sheets have zero border clipping & rock-solid grounded foot contact
        for (state in HdRangerAnimState.coreNineStates) {
            val seq = pkg.sequenceFor(state.stateKey)
            val bmp = decodeAtlas(seq.atlas.drawableRes)
            try {
                var frame0MinY = 0
                var lastFrameMinY = 0
                for (f in 0 until seq.atlas.frameCount) {
                    val bounds = measureCellBounds(bmp, seq.atlas.cellColumn(f), seq.atlas.cellRow(f))
                    if (f == 0) frame0MinY = bounds.minY
                    if (f == seq.atlas.frameCount - 1) lastFrameMinY = bounds.minY
                    assertTrue(
                        "${state.stateKey} frame $f clipped left border (minX=${bounds.minX})",
                        bounds.minX >= 4,
                    )
                    assertTrue(
                        "${state.stateKey} frame $f clipped right border (maxX=${bounds.maxX})",
                        bounds.maxX <= 253,
                    )
                    assertTrue(
                        "${state.stateKey} frame $f clipped top border (minY=${bounds.minY})",
                        bounds.minY >= 16,
                    )
                    assertTrue(
                        "${state.stateKey} frame $f must remain grounded near groundAlignY=0.922 (236px), got maxY=${bounds.maxY}",
                        bounds.maxY in 230..238,
                    )
                }
                if (state == HdRangerAnimState.DEFEAT) {
                    assertTrue(
                        "Defeat must drop Magna Defender visibly onto one knee (frame0MinY=$frame0MinY -> lastFrameMinY=$lastFrameMinY)",
                        lastFrameMinY >= frame0MinY + 24,
                    )
                }
            } finally {
                bmp.recycle()
            }
        }
    }

    @Test
    fun attackChoreographyFiveStagesRightFacingAndSwordVsBlasterAnchors() {
        val pkg = HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_magna_defender", null)!!

        val attackStates = listOf(
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
        )

        for (state in attackStates) {
            val seq = pkg.sequenceFor(state.stateKey)
            val frames = seq.frames
            // Stage 1 (Preparation): early frames have NONE VFX and non-impact anticipation
            assertEquals("${state.stateKey} frame 0 should be clean anticipation (NONE VFX)", HdVfxCueType.NONE, frames.first().vfxCue)
            assertFalse("${state.stateKey} frame 0 must not be impact frame", frames.first().isImpactFrame)

            // Stage 3 (Contact / Release): explicit impact frames exist and project forward-right (ally orientation >= 0.70)
            val impactFrames = frames.filter { it.isImpactFrame }
            assertTrue("${state.stateKey} must define explicit impact frames", impactFrames.isNotEmpty())
            for (impact in impactFrames) {
                assertTrue(
                    "${state.stateKey} frame ${impact.frameIndex} impact anchor must face right (>= 0.70f), got ${impact.vfxAnchorX}",
                    impact.vfxAnchorX >= 0.70f,
                )
                assertTrue(
                    "${state.stateKey} frame ${impact.frameIndex} impact must have active decoupled VFX cue",
                    impact.vfxCue != HdVfxCueType.NONE && impact.vfxIntensity >= 0.70f,
                )
            }

            // Stage 5 (Recovery): final frames settle cleanly with NONE VFX back to stance
            assertEquals("${state.stateKey} final recovery frame must clear VFX to NONE", HdVfxCueType.NONE, frames.last().vfxCue)
            assertFalse("${state.stateKey} final recovery frame must not be impact frame", frames.last().isImpactFrame)

            // Verify VFX anchors on impact frames sit directly on/adjacent to actual rendered weapon pixels!
            val bmp = decodeAtlas(seq.atlas.drawableRes)
            try {
                for (impact in impactFrames) {
                    val ox = seq.atlas.cellColumn(impact.frameIndex) * 256
                    val oy = seq.atlas.cellRow(impact.frameIndex) * 256
                    val ax = (impact.vfxAnchorX * 256f).toInt().coerceIn(0, 255)
                    val ay = (impact.vfxAnchorY * 256f).toInt().coerceIn(0, 255)
                    var nearbyOpaque = 0
                    for (dy in -14..14) {
                        for (dx in -14..14) {
                            val px = (ax + dx).coerceIn(0, 255)
                            val py = (ay + dy).coerceIn(0, 255)
                            if (AndroidColor.alpha(bmp.getPixel(ox + px, oy + py)) > 20) {
                                nearbyOpaque++
                            }
                        }
                    }
                    assertTrue(
                        "${state.stateKey} frame ${impact.frameIndex} VFX anchor ($ax,$ay) must align onto actual weapon blade/muzzle pixels (found $nearbyOpaque px)",
                        nearbyOpaque >= 16,
                    )
                }
            } finally {
                bmp.recycle()
            }
        }

        // Verify Sword Mode vs Blaster Mode cue distinction (NOT overwritten by generic choreographer!)
        val basicCues = pkg.sequenceFor(HdRangerAnimState.BASIC_GRID_ATTACK.stateKey).frames.map { it.vfxCue }.toSet()
        val weaponCues = pkg.sequenceFor(HdRangerAnimState.WEAPON_ATTACK.stateKey).frames.map { it.vfxCue }.toSet()
        val uniqueCues = pkg.sequenceFor(HdRangerAnimState.UNIQUE_ABILITY.stateKey).frames.map { it.vfxCue }.toSet()
        val ultCues = pkg.sequenceFor(HdRangerAnimState.ULTIMATE_ABILITY.stateKey).frames.map { it.vfxCue }.toSet()

        assertTrue("BASIC_GRID_ATTACK (Sword Mode) must use RANGER_WEAPON_SLASH", HdVfxCueType.RANGER_WEAPON_SLASH in basicCues)
        assertTrue("WEAPON_ATTACK (Sword Mode) must use RANGER_WEAPON_SLASH", HdVfxCueType.RANGER_WEAPON_SLASH in weaponCues)
        assertTrue("UNIQUE_ABILITY (Blaster Mode) must use RANGER_LASER_BOLT", HdVfxCueType.RANGER_LASER_BOLT in uniqueCues)
        assertFalse("UNIQUE_ABILITY (Blaster Mode) must NOT use sword slash VFX", HdVfxCueType.RANGER_WEAPON_SLASH in uniqueCues)
        assertTrue("ULTIMATE_ABILITY (Blaster Mode) must use RANGER_LASER_BOLT", HdVfxCueType.RANGER_LASER_BOLT in ultCues)
        assertTrue("ULTIMATE_ABILITY (Blaster Mode) must use RANGER_RESONANCE_SURGE", HdVfxCueType.RANGER_RESONANCE_SURGE in ultCues)
        assertFalse("ULTIMATE_ABILITY (Blaster Mode) must NOT use sword slash VFX", HdVfxCueType.RANGER_WEAPON_SLASH in ultCues)

        // Verify state routing separates Sword moves vs Blaster moves cleanly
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
                abilityName = "Magna Defender Cleave",
                rangerId = "lost_galaxy_magna_defender",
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
                abilityName = "Magna Blaster: Saber Rend",
                rangerId = "lost_galaxy_magna_defender",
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
                vfxKind = VfxKind.SPECIAL,
                abilityName = "Defender Grid Cannon",
                rangerId = "lost_galaxy_magna_defender",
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
                abilityName = "Magna Blaster: Nova Judgment!",
                rangerId = "lost_galaxy_magna_defender",
            ),
        )
    }

    @Test
    fun combatSpeeds1x2x3xPreserveAllAttackPhasesAndTransitions() {
        val pkg = HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_magna_defender", null)!!
        val speeds = listOf(1.0f, 2.0f, 3.0f)
        val attackStates = listOf(
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
        )

        for (speed in speeds) {
            for (state in attackStates) {
                val controller = HdSpriteAnimController(pkg, HdRangerAnimState.BATTLE_IDLE.stateKey)
                controller.setPlaybackSpeed(speed)
                assertTrue(controller.play(state, restartIfSame = true, forceInterrupt = true))

                var sawPrepFrame = false
                var sawImpactFrame = false
                var sawPostImpactFrame = false
                var returnedToBattleIdle = false

                // Simulate 60Hz frames (16ms step) up to 2.5s
                for (tick in 0..160) {
                    val sample = controller.advance(16f)
                    if (controller.currentStateKey == state.stateKey) {
                        if (sample.frameIndex <= 2 && !sample.frameMeta.isImpactFrame) sawPrepFrame = true
                        if (sample.frameMeta.isImpactFrame) sawImpactFrame = true
                        if (sawImpactFrame && !sample.frameMeta.isImpactFrame) sawPostImpactFrame = true
                    } else if (controller.currentStateKey == HdRangerAnimState.BATTLE_IDLE.stateKey) {
                        returnedToBattleIdle = true
                        break
                    }
                }
                assertTrue("${state.stateKey} @ ${speed}x must show anticipation/prep", sawPrepFrame)
                assertTrue("${state.stateKey} @ ${speed}x must hit impact frame without skipping", sawImpactFrame)
                assertTrue("${state.stateKey} @ ${speed}x must show follow-through/recovery", sawPostImpactFrame)
                assertTrue("${state.stateKey} @ ${speed}x must return cleanly to BATTLE_IDLE", returnedToBattleIdle)
            }
        }

        // Verify CombatPacing scales cleanly across 1x, 2x, 3x without collapsing durations
        for (kind in listOf(VfxKind.MELEE, VfxKind.WEAPON_ABILITY, VfxKind.SPECIAL, VfxKind.ULTIMATE)) {
            val d1 = CombatPacing.scaledVfxDurationMs(kind, 1)
            val d2 = CombatPacing.scaledVfxDurationMs(kind, 2)
            val d3 = CombatPacing.scaledVfxDurationMs(kind, 3)
            assertTrue("Expected 1x > 2x > 3x >= 180ms for $kind (got $d1, $d2, $d3)", d1 > d2 && d2 > d3 && d3 >= 180L)
        }
    }

    @Test
    fun rangerAnimationAndCharacterIdentityStandardsEnforcedForMagnaDefender() {
        // 1. All 10 pillars codified in ArtBibleStandardRegistry & RangerAnimationIdentityRegistry
        val pillars = com.example.ui.hd2d.ArtBibleStandardRegistry.animationIdentityStandards
        assertEquals(10, pillars.size)
        assertEquals((1..10).toList(), pillars.map { it.sectionNumber })
        assertEquals(6, com.example.ui.hd2d.anim.AttackChoreographyStage.entries.size)

        // 2. Magna Defender individual spec & approval checklist pass strictly
        val spec = com.example.ui.hd2d.ArtBibleStandardRegistry.animationIdentityForRanger("lost_galaxy_magna_defender")
        assertNotNull("Expected Magna Defender animation identity spec", spec)
        spec!!
        assertTrue(spec.fullySuitedAndHelmeted)
        assertTrue(spec.excludesCivilianOrMorphingAnimations)
        assertTrue("Expected strict individual Ranger approval checklist to pass", spec.approvalChecklist.passesStrictApproval)
        assertTrue("Expected at least 5 signature move contracts", spec.moveChoreographyContracts.size >= 5)
        for (contract in spec.moveChoreographyContracts) {
            assertTrue("Move ${contract.moveName} must define all 6 choreography stages", contract.hasAllSixStages())
            assertTrue("Move ${contract.moveName} must read cleanly without VFX", contract.readsCleanlyWithoutVfx)
        }

        // 3. Complete move-name routing for Magna Defender (Sword Mode vs Blaster Mode vs Bastion Guard)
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
                abilityName = "Magna Blaster: Saber Slash",
                rangerId = "lost_galaxy_magna_defender",
            ),
        )
        assertEquals(
            HdRangerAnimState.WEAPON_ATTACK,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.SIGNATURE_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_MELEE,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.SPECIAL,
                abilityName = "Defender Crescent Cleave",
                rangerId = "lost_galaxy_magna_defender",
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
                abilityName = "Magna Blaster: Final Cannon",
                rangerId = "lost_galaxy_magna_defender",
            ),
        )
        assertEquals(
            HdRangerAnimState.BLOCK_REACTION,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.IDLE,
                pose = Hd2dRangerAnimPose.IDLE,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.SPECIAL,
                abilityName = "Torozord's Honor Bastion",
                rangerId = "lost_galaxy_magna_defender",
            ),
        )

        // 4. Verify physical uniqueness between 1-hand Blaster (Unique) vs 2-hand Cannon Brace (Ultimate),
        //    and Basic Cleave vs Weapon Combo without copying choreography across attack slots
        val pkg = HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_magna_defender", null)!!
        val uniqBmp = decodeAtlas(pkg.sequenceFor(HdRangerAnimState.UNIQUE_ABILITY).atlas.drawableRes)
        val ultBmp = decodeAtlas(pkg.sequenceFor(HdRangerAnimState.ULTIMATE_ABILITY).atlas.drawableRes)
        val basicBmp = decodeAtlas(pkg.sequenceFor(HdRangerAnimState.BASIC_GRID_ATTACK).atlas.drawableRes)
        val wpnBmp = decodeAtlas(pkg.sequenceFor(HdRangerAnimState.WEAPON_ATTACK).atlas.drawableRes)
        try {
            fun compareCells(a: Bitmap, aFrame: Int, b: Bitmap, bFrame: Int): Float {
                val ax = (aFrame % 4) * 256
                val ay = (aFrame / 4) * 256
                val bx = (bFrame % 4) * 256
                val by = (bFrame / 4) * 256
                var changed = 0
                var unionOp = 0
                for (y in 0 until 256) {
                    for (x in 0 until 256) {
                        val pa = a.getPixel(ax + x, ay + y)
                        val pb = b.getPixel(bx + x, by + y)
                        val oa = AndroidColor.alpha(pa) > 20
                        val ob = AndroidColor.alpha(pb) > 20
                        if (oa || ob) {
                            unionOp++
                            if (pa != pb) changed++
                        }
                    }
                }
                return if (unionOp == 0) 0f else changed.toFloat() / unionOp.toFloat()
            }
            val blasterVsUltDiff = compareCells(uniqBmp, 6, ultBmp, 10)
            assertTrue(
                "1-hand Blaster vs 2-hand Nova Judgment brace must have genuinely distinct physical choreography (diff=$blasterVsUltDiff)",
                blasterVsUltDiff >= 0.35f,
            )
            val basicVsWeaponDiff = compareCells(basicBmp, 5, wpnBmp, 4)
            assertTrue(
                "Saber Slash vs Saber Rend must have distinct physical sword choreography (diff=$basicVsWeaponDiff)",
                basicVsWeaponDiff >= 0.35f,
            )
        } finally {
            uniqBmp.recycle()
            ultBmp.recycle()
            basicBmp.recycle()
            wpnBmp.recycle()
        }
    }

    @Test
    fun liveBattleRendererAndVfxLayerOrderingRegressionPreservesStatsAndMoves() {
        // Verify PixelVfxLayer ordering keeps background/behind-unit layers distinct from attack/impact/overlay layers
        assertTrue(PixelVfxLayer.BACKGROUND_FLOOR.ordinal < PixelVfxLayer.BEHIND_UNIT.ordinal)
        assertTrue(PixelVfxLayer.BEHIND_UNIT.ordinal < PixelVfxLayer.CHARACTER_ATTACHED.ordinal)
        assertTrue(PixelVfxLayer.CHARACTER_ATTACHED.ordinal < PixelVfxLayer.ATTACK_PATTERN.ordinal)
        assertTrue(PixelVfxLayer.ATTACK_PATTERN.ordinal < PixelVfxLayer.IMPACT_FLASH.ordinal)
        assertTrue(PixelVfxLayer.IMPACT_FLASH.ordinal < PixelVfxLayer.CINEMATIC_OVERLAY.ordinal)

        // Verify Magna Defender's gameplay stats and move catalog remain untouched
        val ranger = GameCatalog.getRanger("lost_galaxy_magna_defender")!!
        assertEquals("lost_galaxy_magna_defender", ranger.id)
        assertTrue("Magna Defender stats must remain intact", ranger.baseHp > 0 && ranger.baseAtk > 0 && ranger.baseDef > 0 && ranger.baseSpd > 0)
        val moves = RangerMoveCatalog.movesFor("lost_galaxy_magna_defender")
        assertTrue("Magna Defender must retain all signature moves (got ${moves.size})", moves.size >= 3)

        // Render Magna Defender across every core combat animation state in Compose Canvas + Skia
        val statesToRender = listOf(
            HdRangerAnimState.STANDARD_IDLE,
            HdRangerAnimState.BATTLE_IDLE,
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
            HdRangerAnimState.HIT_REACTION,
            HdRangerAnimState.VICTORY,
            HdRangerAnimState.DEFEAT,
        )
        composeRule.setContent {
            RangerSagaTheme {
                Canvas(
                    modifier = Modifier
                        .size(260.dp)
                        .testTag("batch11a_magna_defender_stage"),
                ) {
                    statesToRender.forEachIndexed { idx, state ->
                        val isAtk = state in listOf(
                            HdRangerAnimState.BASIC_GRID_ATTACK,
                            HdRangerAnimState.WEAPON_ATTACK,
                            HdRangerAnimState.UNIQUE_ABILITY,
                            HdRangerAnimState.ULTIMATE_ABILITY,
                        )
                        drawHd2dRangerBattleSprite(
                            center = Offset(size.width * 0.5f, size.height * 0.65f),
                            rangerId = "lost_galaxy_magna_defender",
                            isActing = state == HdRangerAnimState.BATTLE_IDLE,
                            isHit = state == HdRangerAnimState.HIT_REACTION,
                            isAttacking = isAtk,
                            idleWave = (idx * 0.11f) % 1f,
                            scale = 1.0f,
                            pose = when (state) {
                                HdRangerAnimState.HIT_REACTION -> Hd2dRangerAnimPose.HIT
                                HdRangerAnimState.VICTORY -> Hd2dRangerAnimPose.VICTORY
                                HdRangerAnimState.DEFEAT -> Hd2dRangerAnimPose.DEFEAT
                                HdRangerAnimState.UNIQUE_ABILITY, HdRangerAnimState.ULTIMATE_ABILITY -> Hd2dRangerAnimPose.ATTACK_SPECIAL
                                HdRangerAnimState.BASIC_GRID_ATTACK, HdRangerAnimState.WEAPON_ATTACK -> Hd2dRangerAnimPose.ATTACK_MELEE
                                else -> Hd2dRangerAnimPose.IDLE
                            },
                            hdRangerAnimState = state,
                            flipHorizontal = false,
                            inCombatScene = state != HdRangerAnimState.STANDARD_IDLE,
                            attackProgress = if (isAtk) 0.52f else 0f,
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("batch11a_magna_defender_stage").assertIsDisplayed()
    }
}
