package com.example

import com.example.model.BattlePassCatalog
import com.example.model.GameCatalog
import com.example.model.SignatureWeaponCatalog
import com.example.model.StatusEffectType
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.Hd2dRangerRegistry
import com.example.ui.hd2d.Hd2dSignatureWeaponRegistry
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.RangerAnimationCatalog
import com.example.ui.hd2d.RangerStatusVisualReaction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive verification of the approved Option B (Classic 90s Arcade Chibi)
 * sprite sheet & 11-category Ranger animation system across all 41 Rangers,
 * signature weapons, alternate Suit Forms, status reactions, and regression checks.
 */
class RangerAnimationSystemTest {

    @Test
    fun auditAllRangers_verifiesAll41RangersAcrossAll11Categories() {
        val report = RangerAnimationCatalog.auditAllRangers()

        assertEquals(41, report.totalRangersAudited)
        assertEquals(11, report.categoriesPerRanger)
        assertEquals(41 * 11, report.totalSequencesBuilt)
        assertTrue(
            "Missing animation categories found: ${report.missingCategoryByRanger}",
            report.missingCategoryByRanger.isEmpty(),
        )
        assertTrue(
            "Missing weapon alignment found: ${report.missingWeaponAlignmentIds}",
            report.missingWeaponAlignmentIds.isEmpty(),
        )
        assertTrue("Expected complete audit pass", report.isComplete)
    }

    @Test
    fun everyRangerHasUniqueVictoryChoreographyAndRichPersonalityDiversity() {
        val report = RangerAnimationCatalog.auditAllRangers()
        // Every single one of the 41 Rangers has a unique named victory choreography!
        assertEquals(
            "Every Ranger should have a unique victory choreography name",
            41,
            report.uniqueVictoryChoreographies,
        )
        // High diversity of combined personality profiles (not clones)
        assertTrue(
            "Expected at least 35 distinct personality combinations across 41 Rangers, got ${report.uniquePersonalitySignatures}",
            report.uniquePersonalitySignatures >= 35,
        )
    }

    @Test
    fun spriteSheetDimensionsFramesAndTimingAreValidWithinSafeBounds() {
        GameCatalog.rangers.forEach { ranger ->
            val sheet = RangerAnimationCatalog.spriteSheetFor(ranger.id)
            assertEquals(RangerAnimationCatalog.OPTION_B_FRAME_WIDTH_PX, sheet.frameWidthPx)
            assertEquals(RangerAnimationCatalog.OPTION_B_FRAME_HEIGHT_PX, sheet.frameHeightPx)

            RangerAnimCategory.entries.forEach { category ->
                val seq = sheet.sequences[category]
                assertNotNull("Missing sequence $category for ${ranger.id}", seq)
                assertTrue("Empty frames for ${ranger.id}:$category", seq!!.frames.isNotEmpty())
                seq.frames.forEachIndexed { idx, frame ->
                    assertEquals(idx, frame.frameIndex)
                    assertTrue("Invalid frame timing for ${ranger.id}:$category", frame.durationMs in 50..300)
                    assertTrue("bodyOffsetX out of safe bounds", frame.bodyOffsetX in -4f..4f)
                    assertTrue("bodyOffsetY out of safe bounds", frame.bodyOffsetY in -4f..4f)
                    assertTrue("vfxIntensity out of 0..1 bounds", frame.vfxIntensity in 0f..1f)
                }
                // Verify frame resolution across phase boundaries [0f, 0.25f, 0.5f, 0.99f, 1.35f]
                listOf(0f, 0.25f, 0.5f, 0.99f, 1.35f).forEach { phase ->
                    val resolved = RangerAnimationCatalog.resolveFrame(sheet, category, phase)
                    assertTrue(resolved.frameIndex in seq.frames.indices)
                }
            }
        }
    }

    @Test
    fun allAlternateSuitFormsResolveCleanlyWithOptionBAnimationSystem() {
        assertTrue("Expected alternate suit forms to exist", BattlePassCatalog.suitForms.isNotEmpty())
        BattlePassCatalog.suitForms.forEach { suit ->
            val resolvedSpec = Hd2dRangerRegistry.resolve(suit.rangerId, suitFormId = suit.id)
            val sheet = RangerAnimationCatalog.spriteSheetFor(suit.rangerId)
            assertEquals(suit.id, resolvedSpec.suitFormId)
            assertTrue(
                "Sheet for ${suit.rangerId} should list suit ${suit.id}",
                suit.id in sheet.supportedSuitFormIds,
            )
            assertEquals(11, sheet.sequences.size)
        }
    }

    @Test
    fun all41RangersAlignWithSignatureWeaponRegistryAndCatalog() {
        GameCatalog.rangers.forEach { ranger ->
            val catalogWeapon = SignatureWeaponCatalog.weaponFor(ranger.id)
            val visualSpec = Hd2dRangerRegistry.resolve(ranger.id)
            val spriteWeaponStyle = Hd2dSignatureWeaponRegistry.styleForRanger(ranger.id)
            val sheet = RangerAnimationCatalog.spriteSheetFor(ranger.id)

            assertNotNull("Missing signature weapon in catalog for ${ranger.id}", catalogWeapon)
            assertEquals(catalogWeapon!!.id, sheet.signatureWeaponId)
            assertEquals(visualSpec.weaponStyle, spriteWeaponStyle)
        }
    }

    @Test
    fun statusVisualReactionsAndPoseMappingCoverAllCombatStates() {
        assertEquals(
            RangerStatusVisualReaction.STUN_DAZE,
            RangerAnimationCatalog.statusVisualReactionFrom(listOf(StatusEffectType.STUN)),
        )
        assertEquals(
            RangerStatusVisualReaction.BURN_SCORCH,
            RangerAnimationCatalog.statusVisualReactionFrom(listOf(StatusEffectType.BURN)),
        )
        assertEquals(
            RangerStatusVisualReaction.GUARD_SHIELD,
            RangerAnimationCatalog.statusVisualReactionFrom(listOf(StatusEffectType.SHIELD)),
        )
        assertEquals(
            RangerStatusVisualReaction.NONE,
            RangerAnimationCatalog.statusVisualReactionFrom(emptyList()),
        )

        assertEquals(
            RangerAnimCategory.VICTORY,
            RangerAnimationCatalog.categoryFromPose(Hd2dRangerAnimPose.VICTORY),
        )
        assertEquals(
            RangerAnimCategory.SIGNATURE_ATTACK,
            RangerAnimationCatalog.categoryFromPose(Hd2dRangerAnimPose.ATTACK_SPECIAL),
        )
        assertEquals(
            RangerAnimCategory.DAMAGE_REACTION,
            RangerAnimationCatalog.categoryFromPose(Hd2dRangerAnimPose.HIT),
        )
        assertFalse(
            RangerAnimationCatalog.spriteSheetFor("mmpr_red").sequences[RangerAnimCategory.SELECTION]!!.loop,
        )
        assertTrue(
            RangerAnimationCatalog.spriteSheetFor("mmpr_red").sequences[RangerAnimCategory.IDLE]!!.loop,
        )
    }
}
