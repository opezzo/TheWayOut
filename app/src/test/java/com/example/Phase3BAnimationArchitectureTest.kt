package com.example

import com.example.combat.VfxKind
import com.example.ui.hd2d.ArtBibleStandardRegistry
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.RangerAnimationCatalog
import com.example.ui.hd2d.RangerBattleRenderMode
import com.example.ui.hd2d.anim.HdMmprGreenAndDragonzordFullBodyManifest
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdRangerChoreoHelper
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdVfxCueType
import com.example.ui.hd2d.anim.HdZordAnimState
import com.example.ui.hd2d.anim.RangerAnimationIdentityRegistry
import com.example.ui.hd2d.anim.WeaponCarriageMode
import com.example.ui.hd2d.resolveRangerBattleRenderPlan
import com.example.ui.hd2d.resolveZordSpriteFallbackState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/**
 * Phase 3B verification suite validating:
 * - Dedicated MMPR Green (Classic & Metallic) identity and choreography contracts
 * - Exclusive manifest ownership of all 14 MMPR Green sequences (including ENTRANCE & ROLL_CALL)
 * - Bypass of generic HdRangerChoreoHelper overrides on MMPR Green & Dragon Shield Block integrity
 * - Dragonzord choreography contracts, impact-hygiene, and floor-aligned movement anchors
 * - Phase 3C target frame-count documentation with Phase 3B frame counts preserved unchanged
 * - Zord renderer fallback forwarding and HD-backed Ranger legacy evaluation bypass
 */
class Phase3BAnimationArchitectureTest {

    @Test
    fun mmprGreenClassicAndMetallicIdentitySpecs_registerAndEnforceWeaponContinuity() {
        val classic = RangerAnimationIdentityRegistry.specForRanger("mmpr_green")
        val metallic = RangerAnimationIdentityRegistry.specForRanger("suit_mmpr_green_metallic")
        assertNotNull("Expected classic mmpr_green identity spec", classic)
        assertNotNull("Expected metallic mmpr_green identity spec", metallic)
        classic!!
        metallic!!

        assertEquals(classic, ArtBibleStandardRegistry.animationIdentityForRanger("mmpr_green"))
        assertEquals(metallic, ArtBibleStandardRegistry.animationIdentityForRanger("suit_mmpr_green_metallic"))

        listOf(classic, metallic).forEach { spec ->
            assertTrue(spec.fullySuitedAndHelmeted)
            assertTrue(spec.excludesCivilianOrMorphingAnimations)
            assertTrue(spec.approvalChecklist.passesStrictApproval)
            assertEquals(6, spec.moveChoreographyContracts.size)
            spec.moveChoreographyContracts.forEach { move ->
                assertTrue("${spec.rangerId}:${move.moveName} missing 6 stages", move.hasAllSixStages())
                assertTrue(move.readsCleanlyWithoutVfx)
            }
        }

        val kickMove = classic.moveChoreographyContracts.first { it.targetAnimState == HdRangerAnimState.BASIC_GRID_ATTACK }
        assertEquals(WeaponCarriageMode.UNARMED_MARTIAL_ARTS, kickMove.carriageMode)
        assertTrue(HdVfxCueType.RANGER_WEAPON_SLASH in kickMove.forbiddenVfxCues)

        val slashMove = classic.moveChoreographyContracts.first { it.targetAnimState == HdRangerAnimState.WEAPON_ATTACK }
        assertEquals(WeaponCarriageMode.DAGGER_SINGLE_HAND, slashMove.carriageMode)
        assertTrue(HdVfxCueType.RANGER_WEAPON_SLASH in slashMove.expectedVfxCues)

        val melodyMove = classic.moveChoreographyContracts.first { it.targetAnimState == HdRangerAnimState.UNIQUE_ABILITY }
        assertEquals(WeaponCarriageMode.DAGGER_FLUTE_POSTURE, melodyMove.carriageMode)
        assertTrue(HdVfxCueType.RANGER_MELODY_WAVE in melodyMove.expectedVfxCues)

        val resonanceMove = classic.moveChoreographyContracts.first { it.targetAnimState == HdRangerAnimState.ULTIMATE_ABILITY }
        assertTrue(HdVfxCueType.RANGER_RESONANCE_SURGE in resonanceMove.expectedVfxCues)

        val blockMove = classic.moveChoreographyContracts.first { it.targetAnimState == HdRangerAnimState.BLOCK_REACTION }
        assertEquals(WeaponCarriageMode.DRAGON_SHIELD_ENERGY_GUARD, blockMove.carriageMode)
        assertTrue(HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK in blockMove.expectedVfxCues)
        assertTrue(HdVfxCueType.RANGER_AEGIS_BARRIER in blockMove.forbiddenVfxCues)

        val classicTransform = classic.moveChoreographyContracts.first { it.targetAnimState == HdRangerAnimState.MODE_TRANSFORM }
        val metallicTransform = metallic.moveChoreographyContracts.first { it.targetAnimState == HdRangerAnimState.MODE_TRANSFORM }
        assertTrue(classicTransform.moveName.contains("classic -> metallic", ignoreCase = true))
        assertTrue(metallicTransform.moveName.contains("metallic -> classic", ignoreCase = true))
    }

    @Test
    fun mmprGreenManifestOwnsAllFourteenStatesDirectlyAndBypassedGenericChoreoHelper() {
        val manifestClassic = HdMmprGreenAndDragonzordFullBodyManifest.mmprGreenBasePackage
        val manifestMetallic = HdMmprGreenAndDragonzordFullBodyManifest.mmprGreenMetallicPackage

        assertEquals(15, manifestClassic.sequences.size)
        assertEquals(14, manifestMetallic.sequences.size)
        assertTrue(manifestClassic.synthesizedSequences.isEmpty())
        assertTrue(manifestMetallic.synthesizedSequences.isEmpty())

        HdRangerAnimState.entries.forEach { state ->
            assertNotNull("Manifest mmpr_green missing $state", manifestClassic.sequences[state.stateKey])
            assertNotNull("Manifest suit_mmpr_green_metallic missing $state", manifestMetallic.sequences[state.stateKey])
        }

        // Exact registry wiring directly mirrors manifest without mutation or parity fallback injection
        assertEquals(manifestClassic, HdSpriteAnimationRegistry.mmprGreenPackage)
        assertEquals(manifestMetallic, HdSpriteAnimationRegistry.mmprGreenMetallicPackage)

        // Generic choreo helper must not claim or overwrite mmpr_green / suit_mmpr_green_metallic
        assertNull(HdRangerChoreoHelper.specForPackage("mmpr_green"))
        assertNull(HdRangerChoreoHelper.specForPackage("suit_mmpr_green_metallic"))
        assertEquals(manifestClassic, HdRangerChoreoHelper.applyIndividualizedChoreography(manifestClassic))
        assertEquals(manifestMetallic, HdRangerChoreoHelper.applyIndividualizedChoreography(manifestMetallic))

        // Block reaction keeps authored Dragon Shield guard cue instead of generic RANGER_AEGIS_BARRIER
        listOf(HdSpriteAnimationRegistry.mmprGreenPackage, HdSpriteAnimationRegistry.mmprGreenMetallicPackage).forEach { pkg ->
            val blockCues = pkg.sequenceFor(HdRangerAnimState.BLOCK_REACTION).frames.map { it.vfxCue }.toSet()
            assertTrue(HdVfxCueType.RANGER_MYSTIC_SHIELD_BLOCK in blockCues)
            assertFalse(HdVfxCueType.RANGER_AEGIS_BARRIER in blockCues)

            // Unarmed kick flurry uses spark/impact cues, never a weapon slash arc
            val kickCues = pkg.sequenceFor(HdRangerAnimState.BASIC_GRID_ATTACK).frames.map { it.vfxCue }.toSet()
            assertFalse(HdVfxCueType.RANGER_WEAPON_SLASH in kickCues)
            assertTrue(HdVfxCueType.RANGER_IMPACT_FLASH in kickCues)

            // Roll call preserves hold-last-frame and entrance preserves non-looping battle transition
            val entrance = pkg.sequenceFor(HdRangerAnimState.ENTRANCE)
            assertFalse(entrance.looping)
            assertEquals(HdRangerAnimState.BATTLE_IDLE.stateKey, entrance.nextStateKey)
            val rollCall = pkg.sequenceFor(HdRangerAnimState.ROLL_CALL)
            assertFalse(rollCall.looping)
            assertTrue(rollCall.holdLastFrame)
        }

        // Mode transform distinguishes directional labels classic -> metallic vs metallic -> classic
        assertTrue(
            HdSpriteAnimationRegistry.mmprGreenPackage.sequenceFor(HdRangerAnimState.MODE_TRANSFORM)
                .displayName.startsWith("Classic -> Metallic Emerald Armor Ignition"),
        )
        assertEquals(
            "Metallic -> Classic Dragon Guard Restore",
            HdSpriteAnimationRegistry.mmprGreenMetallicPackage.sequenceFor(HdRangerAnimState.MODE_TRANSFORM).displayName,
        )

        // Dragon Shield Transfer routes cleanly to BLOCK_REACTION
        assertEquals(
            HdRangerAnimState.BLOCK_REACTION,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.SIGNATURE_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                isActing = true,
                isAttacking = true,
                isHit = false,
                inCombat = true,
                vfxKind = VfxKind.SPECIAL,
                abilityName = "Dragon Shield Transfer",
                rangerId = "mmpr_green",
            ),
        )
    }

    @Test
    fun phase3BPreservesExistingFrameCountsWhileDocumentingPhase3CTargets() {
        assertEquals(91, HdSpriteAnimationRegistry.mmprGreenPackage.sequences.values.sumOf { it.frameCount })
        assertEquals(280, HdSpriteAnimationRegistry.mmprGreenMetallicPackage.sequences.values.sumOf { it.frameCount })
        assertEquals(178, HdSpriteAnimationRegistry.dragonzordPackage.sequences.values.sumOf { it.frameCount })

        val greenTargets = ArtBibleStandardRegistry.phase3CAnimationTargets("mmpr_green")
        val comboTarget = greenTargets.firstOrNull { it.stateKey == HdRangerAnimState.COMBO_SEQUENCE.stateKey }
        val modeTarget = greenTargets.firstOrNull { it.stateKey == HdRangerAnimState.MODE_TRANSFORM.stateKey }
        val defeatTarget = greenTargets.firstOrNull { it.stateKey == HdRangerAnimState.DEFEAT.stateKey }

        assertNotNull(comboTarget)
        assertEquals(20, comboTarget!!.phase3AActualFrames)
        assertEquals(24, comboTarget.minTargetFrames)
        assertEquals(32, comboTarget.maxTargetFrames)

        assertNotNull(modeTarget)
        assertEquals(12, modeTarget!!.phase3AActualFrames)
        assertEquals(32, modeTarget.minTargetFrames)
        assertEquals(40, modeTarget.maxTargetFrames)

        assertNotNull(defeatTarget)
        assertEquals(12, defeatTarget!!.phase3AActualFrames)
        assertEquals(16, defeatTarget.minTargetFrames)
        assertNull(defeatTarget.maxTargetFrames)

        val metallicTargets = ArtBibleStandardRegistry.phase3CAnimationTargets("suit_mmpr_green_metallic")
        assertTrue(metallicTargets.any { it.stateKey == HdRangerAnimState.MODE_TRANSFORM.stateKey && it.minTargetFrames == 32 && it.maxTargetFrames == 40 })

        val dragonzordTargets = ArtBibleStandardRegistry.phase3CAnimationTargets("zord_dragonzord")
        assertEquals(1, dragonzordTargets.size)
        assertTrue(dragonzordTargets.first().preserveCurrentApprovedCount)
        assertEquals(212, dragonzordTargets.first().phase3AActualFrames)
    }

    @Test
    fun dragonzordChoreographySpecAndManifest_enforceCueHygieneFloorWalkAndAttackImpacts() {
        val spec = ArtBibleStandardRegistry.animationChoreographyForZord("zord_dragonzord")
        assertNotNull(spec)
        assertEquals(10, spec!!.stateChoreographyContracts.size)

        val pkg = HdSpriteAnimationRegistry.dragonzordPackage
        val nonAttackZeroImpactStates = listOf(
            HdZordAnimState.IDLE_MECHANICAL,
            HdZordAnimState.BATTLE_STANCE,
            HdZordAnimState.MOVEMENT_WALK,
            HdZordAnimState.DEFEAT_SHUTDOWN,
        )
        nonAttackZeroImpactStates.forEach { state ->
            val seq = pkg.sequenceFor(state)
            assertTrue("$state should not emit attack VFX cues", seq.frames.all { it.vfxCue == HdVfxCueType.NONE })
            assertTrue("$state should have zero vfxIntensity", seq.frames.all { it.vfxIntensity == 0f })
            assertTrue("$state must not flag attack impact frames", seq.frames.none { it.isImpactFrame })
        }

        // Victory roar keeps roar energy pulse without inappropriate attack impact frames
        val victorySeq = pkg.sequenceFor(HdZordAnimState.VICTORY)
        assertTrue(victorySeq.frames.any { it.vfxCue == HdVfxCueType.ZORD_ENERGY_PULSE })
        assertTrue("Victory roar must not carry attack impact flags", victorySeq.frames.none { it.isImpactFrame })

        // Hit reaction emits recoil impact cue cleanly without outgoing attack impact flags
        val hitSeq = pkg.sequenceFor(HdZordAnimState.HIT_REACTION)
        assertTrue(hitSeq.frames.any { it.vfxCue == HdVfxCueType.ZORD_MECHANICAL_IMPACT })
        assertTrue("Hit recoil must not carry outgoing attack impact flags", hitSeq.frames.none { it.isImpactFrame })

        // Movement walk locks ground-contact stage anchor to floor groundAlignY
        val walkSeq = pkg.sequenceFor(HdZordAnimState.MOVEMENT_WALK)
        assertTrue(walkSeq.frames.all { it.vfxAnchorY == pkg.pivot.groundAlignY })

        // Combat attack sequences retain attack cues and active impact peaks
        listOf(
            HdZordAnimState.BASIC_ATTACK to HdVfxCueType.ZORD_ATTACK_FLASH,
            HdZordAnimState.TAIL_ATTACK to HdVfxCueType.ZORD_TAIL_SWEEP,
            HdZordAnimState.DRILL_ATTACK to HdVfxCueType.ZORD_DRILL_IMPACT,
            HdZordAnimState.SPECIAL_ATTACK to HdVfxCueType.ZORD_SPECIAL_FINISHER,
        ).forEach { (attackState, expectedCue) ->
            val seq = pkg.sequenceFor(attackState)
            assertTrue("$attackState missing expected cue $expectedCue", seq.frames.any { it.vfxCue == expectedCue })
            assertTrue("$attackState missing impact frames", seq.frames.any { it.isImpactFrame })
            assertTrue("$attackState should preserve windup/settle NONE frames", seq.frames.any { it.vfxCue == HdVfxCueType.NONE })
        }
    }

    @Test
    fun zordFallbackStateResolver_forwardsMovingVictoryDefeatAndCombatFlags() {
        assertEquals(
            HdZordAnimState.DEFEAT_SHUTDOWN,
            resolveZordSpriteFallbackState(zordId = "zord_dragonzord", isDefeat = true, isVictory = true, isMoving = true),
        )
        assertEquals(
            HdZordAnimState.VICTORY,
            resolveZordSpriteFallbackState(zordId = "zord_dragonzord", isVictory = true, isMoving = true, inCombat = true),
        )
        assertEquals(
            HdZordAnimState.MOVEMENT_WALK,
            resolveZordSpriteFallbackState(zordId = "zord_dragonzord", isMoving = true, inCombat = true),
        )
        assertEquals(
            HdZordAnimState.BATTLE_STANCE,
            resolveZordSpriteFallbackState(zordId = "zord_dragonzord", inCombat = true),
        )
        assertEquals(
            HdZordAnimState.IDLE_MECHANICAL,
            resolveZordSpriteFallbackState(zordId = "zord_dragonzord"),
        )
        assertEquals(
            HdZordAnimState.DRILL_ATTACK,
            resolveZordSpriteFallbackState(
                zordId = "zord_dragonzord",
                hdZordAnimState = HdZordAnimState.DRILL_ATTACK,
                isMoving = true,
            ),
        )
    }

    @Test
    fun rangerBattleRenderPlan_bypassesLegacyEvaluationForHdRangersWhilePreservingFallback() {
        // 1. HD-backed Ranger (mmpr_green Classic & Metallic) with loaded atlas NEVER touches RangerAnimationCatalog
        listOf(null, "suit_mmpr_green_metallic").forEach { suitFormId ->
            val hdPlan = resolveRangerBattleRenderPlan(
                rangerId = "mmpr_green",
                suitFormId = suitFormId,
                resolvedCategory = RangerAnimCategory.IDLE,
                resolvedPose = Hd2dRangerAnimPose.IDLE,
                atlasAvailableChecker = { true },
                legacySheetProvider = {
                    fail("Legacy spriteSheetFor must be bypassed for HD-backed mmpr_green ($suitFormId)")
                    RangerAnimationCatalog.spriteSheetFor(it)
                },
                legacyFrameProvider = { _, _, _ ->
                    fail("Legacy resolveFrame must be bypassed for HD-backed mmpr_green ($suitFormId)")
                    error("unreachable")
                },
            )
            assertEquals(RangerBattleRenderMode.HD_SPRITE_SHEET, hdPlan.mode)
            assertNotNull(hdPlan.hdAnimPkg)
            assertNotNull(hdPlan.hdSequence)
            assertNull(hdPlan.resolvedLegacySheet)
            assertNull(hdPlan.resolvedLegacyFrame)
        }

        // 2. Non-HD Ranger (or custom fallback without HD atlas) cleanly uses legacy / Option B fallback
        var legacyCalls = 0
        val nonHdPlan = resolveRangerBattleRenderPlan(
            rangerId = "unknown_non_hd_ranger_fallback",
            resolvedCategory = RangerAnimCategory.IDLE,
            resolvedPose = Hd2dRangerAnimPose.IDLE,
            atlasAvailableChecker = { false },
            legacySheetProvider = {
                legacyCalls++
                RangerAnimationCatalog.spriteSheetFor("mmpr_red")
            },
        )
        assertEquals(RangerBattleRenderMode.LEGACY_OR_OPTION_B_FALLBACK, nonHdPlan.mode)
        assertNull(nonHdPlan.hdAnimPkg)
        assertEquals(1, legacyCalls)
        assertNotNull(nonHdPlan.resolvedLegacySheet)
        assertNotNull(nonHdPlan.resolvedLegacyFrame)

        // 3. Even an HD-backed Ranger safely falls back if an atlas is unavailable (Option B resilience)
        val missingAtlasPlan = resolveRangerBattleRenderPlan(
            rangerId = "mmpr_green",
            resolvedCategory = RangerAnimCategory.BASIC_ATTACK,
            resolvedPose = Hd2dRangerAnimPose.ATTACK_MELEE,
            isAttacking = true,
            atlasAvailableChecker = { false },
        )
        assertEquals(RangerBattleRenderMode.LEGACY_OR_OPTION_B_FALLBACK, missingAtlasPlan.mode)
        assertNotNull(missingAtlasPlan.hdAnimPkg)
        assertNotNull(missingAtlasPlan.resolvedLegacySheet)
        assertNotNull(missingAtlasPlan.resolvedLegacyFrame)
    }

    @Test
    fun otherRangersContinueUsingExistingChoreoHelperWithoutRegressions() {
        val magnaSpec = ArtBibleStandardRegistry.animationIdentityForRanger("lost_galaxy_magna_defender")
        assertNotNull(magnaSpec)
        assertTrue(magnaSpec!!.approvalChecklist.passesStrictApproval)
        assertNotNull(HdRangerChoreoHelper.specForPackage("lost_galaxy_magna_defender"))
        assertNotNull(HdRangerChoreoHelper.specForPackage("mmpr_red"))
        val magnaPkg = HdSpriteAnimationRegistry.resolveRangerPackage("lost_galaxy_magna_defender")
        assertNotNull(magnaPkg)
        assertTrue(
            "Expected Magna Defender to retain at least 13 authored sequences (got ${magnaPkg!!.sequences.size})",
            magnaPkg.sequences.size >= 13,
        )
        HdRangerAnimState.entries.forEach { state ->
            assertTrue(
                "Expected non-empty sequence for Magna Defender state $state",
                magnaPkg.sequenceFor(state).frames.isNotEmpty(),
            )
        }
        val mmprRedPkg = HdSpriteAnimationRegistry.resolveRangerPackage("mmpr_red")
        assertNotNull(mmprRedPkg)
        HdRangerAnimState.entries.forEach { state ->
            assertTrue(
                "Expected non-empty sequence for MMPR Red state $state",
                mmprRedPkg!!.sequenceFor(state).frames.isNotEmpty(),
            )
        }
    }
}
