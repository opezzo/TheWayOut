package com.example

import androidx.compose.ui.geometry.Offset
import com.example.combat.VfxKind
import com.example.combat.vfx.ActiveVfxInstance
import com.example.combat.vfx.CombatVfxEventType
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.VfxCategory
import com.example.combat.vfx.VfxEffectSpec
import com.example.combat.vfx.VfxIdentityContext
import com.example.combat.vfx.VfxRenderPattern
import com.example.combat.vfx.VfxStageMetrics
import com.example.model.BattlePassCatalog
import com.example.model.GameCatalog
import com.example.model.RangerModeChangeCatalog
import com.example.model.RangerMoveCatalog
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.OptionBChoreographyRenderer
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.hd2d.RangerAnimationCatalog
import com.example.ui.hd2d.anim.HdEntityClass
import com.example.ui.hd2d.anim.HdRangerAnimState
import com.example.ui.hd2d.anim.HdSpriteAnimationRegistry
import com.example.ui.hd2d.anim.HdVfxCueType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AllRangersAnimationParityTest {

    @Test
    fun allRangersAndSuitFormsResolveAll12AnimationStates() {
        HdSpriteAnimationRegistry.clearRuntimeOverrides()
        assertTrue("Expected at least 52 playable Rangers, got ${GameCatalog.rangers.size}", GameCatalog.rangers.size >= 52)

        val suitVariants = BattlePassCatalog.suitForms.map { it.rangerId to it.id } +
            listOf("time_force_pink" to "suit_time_force_pink_vector_cycle")

        // Every playable Ranger must resolve a drawn HdCharacterAnimPackage covering all 14 states
        // (with drawn BLOCK_REACTION, COMBO_SEQUENCE, ENTRANCE, and ROLL_CALL sheets directly in pkg.sequences)
        val requiredDrawnStates = listOf(
            HdRangerAnimState.STANDARD_IDLE,
            HdRangerAnimState.BATTLE_IDLE,
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
            HdRangerAnimState.HIT_REACTION,
            HdRangerAnimState.BLOCK_REACTION,
            HdRangerAnimState.COMBO_SEQUENCE,
            HdRangerAnimState.VICTORY,
            HdRangerAnimState.DEFEAT,
            HdRangerAnimState.ENTRANCE,
            HdRangerAnimState.ROLL_CALL,
        )
        GameCatalog.rangers.forEach { ranger ->
            val pkg = HdSpriteAnimationRegistry.resolveRangerPackage(ranger.id, null)
            assertNotNull("Expected drawn HD sprite-sheet package for ${ranger.id}", pkg)
            requiredDrawnStates.forEach { state ->
                val drawn = pkg!!.sequences[state.stateKey]
                assertNotNull("Missing drawn PNG sequence $state for ${ranger.id}", drawn)
                assertTrue("Empty frames for ${ranger.id}:$state", drawn!!.frames.isNotEmpty())
                assertTrue("Duration <= 0 for ${ranger.id}:$state", drawn.totalDurationMs > 0)
            }
            if (RangerModeChangeCatalog.specFor(ranger.id) != null) {
                assertNotNull(
                    "Mode Change Ranger ${ranger.id} must have drawn MODE_TRANSFORM sequence",
                    pkg!!.sequences[HdRangerAnimState.MODE_TRANSFORM.stateKey],
                )
            }
            HdRangerAnimState.entries.forEach { state ->
                val seq = pkg!!.sequenceFor(state)
                assertTrue("Empty frames for ${ranger.id}:$state", seq.frames.isNotEmpty())
                assertTrue("Duration <= 0 for ${ranger.id}:$state", seq.totalDurationMs > 0)
            }
        }

        // Every alternate suit form & mode change form also resolves all 12 states cleanly
        suitVariants.forEach { (rangerId, suitFormId) ->
            val pkg = HdSpriteAnimationRegistry.resolveRangerPackage(rangerId, suitFormId)
            val profile = OptionBChoreographyRenderer.resolveProfile(rangerId, suitFormId)
            HdRangerAnimState.entries.forEach { state ->
                if (pkg != null) {
                    val seq = pkg.sequenceFor(state)
                    assertTrue("Empty frames for $rangerId/$suitFormId:$state", seq.frames.isNotEmpty())
                } else {
                    val m = OptionBChoreographyRenderer.computeMotionFrame(state, 0.50f, profile)
                    assertEquals(state, m.state)
                }
            }
        }
    }

    @Test
    fun tierBRangersHaveMovingWeaponAnchorsImpactFramesAndSynthesizedStates() {
        HdSpriteAnimationRegistry.clearRuntimeOverrides()
        val attackStates = listOf(
            HdRangerAnimState.BASIC_GRID_ATTACK,
            HdRangerAnimState.WEAPON_ATTACK,
            HdRangerAnimState.UNIQUE_ABILITY,
            HdRangerAnimState.ULTIMATE_ABILITY,
        )

        HdSpriteAnimationRegistry.allPackages()
            .filter { it.entityClass == HdEntityClass.RANGER }
            .forEach { pkg ->
                // Check all 12 states resolve cleanly (primary + synthesized BLOCK_REACTION, COMBO_SEQUENCE, MODE_TRANSFORM)
                HdRangerAnimState.entries.forEach { state ->
                    val seq = pkg.sequenceFor(state)
                    assertTrue("${pkg.entityId} $state has no frames", seq.frames.isNotEmpty())
                }
                // Check non-static VFX anchor trajectories and crisp impact peaks across all attack states
                attackStates.forEach { attackState ->
                    val seq = pkg.sequenceFor(attackState)
                    val distinctAnchors = seq.frames.map { "${it.vfxAnchorX},${it.vfxAnchorY}" }.toSet()
                    assertTrue(
                        "${pkg.entityId}:$attackState should have moving vfxAnchor coordinates across frames",
                        distinctAnchors.size >= 3,
                    )
                    assertTrue(
                        "${pkg.entityId}:$attackState should include at least one isImpactFrame peak",
                        seq.frames.any { it.isImpactFrame },
                    )
                    assertTrue(
                        "${pkg.entityId}:$attackState should have at least one active VFX cue",
                        seq.frames.any { it.vfxCue != HdVfxCueType.NONE },
                    )
                }
            }
    }

    @Test
    fun ninjaStormAndTurboRangersHaveIndividualizedCuesAndSequenceNames() {
        val crimsonPkg = HdSpriteAnimationRegistry.resolveRangerPackage("ninja_crimson", null)!!
        val crimsonCues = crimsonPkg.sequences.values.flatMap { it.frames }.map { it.vfxCue }.toSet()
        assertFalse("ninja_crimson should use Thunder cues instead of Melody waves", HdVfxCueType.RANGER_MELODY_WAVE in crimsonCues)
        assertTrue(HdVfxCueType.RANGER_THUNDER_ARC in crimsonCues)

        val navyPkg = HdSpriteAnimationRegistry.resolveRangerPackage("ninja_navy", null)!!
        val navyCues = navyPkg.sequences.values.flatMap { it.frames }.map { it.vfxCue }.toSet()
        assertFalse("ninja_navy should use Thunder/Seismic cues instead of Melody waves", HdVfxCueType.RANGER_MELODY_WAVE in navyCues)
        assertTrue(HdVfxCueType.RANGER_THUNDER_ARC in navyCues)

        // Ninja Storm Wind + Samurai should have distinct display names
        val ninjaIds = listOf("ninja_red", "ninja_blue", "ninja_yellow", "ninja_green")
        val ninjaBasicNames = ninjaIds.map { id ->
            HdSpriteAnimationRegistry.resolveRangerPackage(id, null)!!
                .sequenceFor(HdRangerAnimState.BASIC_GRID_ATTACK).displayName
        }.toSet()
        val ninjaVictoryNames = ninjaIds.map { id ->
            HdSpriteAnimationRegistry.resolveRangerPackage(id, null)!!
                .sequenceFor(HdRangerAnimState.VICTORY).displayName
        }.toSet()
        assertEquals(4, ninjaBasicNames.size)
        assertEquals(4, ninjaVictoryNames.size)

        // Turbo Rangers should have bespoke basic & victory choreography labels
        val turboIds = listOf("turbo_red", "turbo_blue", "turbo_green", "turbo_yellow", "turbo_pink", "turbo_blue_centurion")
        val turboBasicNames = turboIds.map { id ->
            HdSpriteAnimationRegistry.resolveRangerPackage(id, null)!!
                .sequenceFor(HdRangerAnimState.BASIC_GRID_ATTACK).displayName
        }.toSet()
        val turboVictoryNames = turboIds.map { id ->
            HdSpriteAnimationRegistry.resolveRangerPackage(id, null)!!
                .sequenceFor(HdRangerAnimState.VICTORY).displayName
        }.toSet()
        assertEquals(6, turboBasicNames.size)
        assertEquals(6, turboVictoryNames.size)
    }

    @Test
    fun tierCRangersHaveDynamicMotionVfxAnchorsAndAfterimages() {
        val allRangerIds = GameCatalog.rangers.map { it.id }
        assertTrue("Expected playable Rangers to exist", allRangerIds.isNotEmpty())

        allRangerIds.forEach { rangerId ->
            val profile = OptionBChoreographyRenderer.resolveProfile(rangerId)
            val animProfile = RangerAnimationCatalog.profileFor(rangerId)
            assertEquals(animProfile.victoryPoseVariant, profile.victoryPoseVariant)

            // Attack anchors must sweep dynamically across windup -> strike -> follow-through
            listOf(
                HdRangerAnimState.BASIC_GRID_ATTACK,
                HdRangerAnimState.WEAPON_ATTACK,
                HdRangerAnimState.UNIQUE_ABILITY,
                HdRangerAnimState.ULTIMATE_ABILITY,
                HdRangerAnimState.COMBO_SEQUENCE,
            ).forEach { state ->
                val aStart = OptionBChoreographyRenderer.computeVfxAnchorNormalized(state, 0.08f, profile)
                val aMid = OptionBChoreographyRenderer.computeVfxAnchorNormalized(state, 0.50f, profile)
                val aEnd = OptionBChoreographyRenderer.computeVfxAnchorNormalized(state, 0.90f, profile)
                val moved = aStart != aMid || aMid != aEnd
                assertTrue("$rangerId:$state Option B anchor should sweep dynamically", moved)

                val midFrame = OptionBChoreographyRenderer.computeMotionFrame(state, 0.48f, profile)
                assertTrue("$rangerId:$state should display mid-strike speed afterimage or surge", midFrame.showAfterimage)
                assertNotEquals("$rangerId:$state should fire a VFX cue at peak", HdVfxCueType.NONE, midFrame.activeCue)
            }

            // Shield/Block reaction must brace with an active guard cue
            val blockFrame = OptionBChoreographyRenderer.computeMotionFrame(HdRangerAnimState.BLOCK_REACTION, 0.50f, profile)
            assertNotEquals(HdVfxCueType.NONE, blockFrame.activeCue)
            assertTrue(blockFrame.cueIntensity > 0.5f)
        }
    }

    @Test
    fun resolveRangerStateRoutesAll51RangersSignatureMovesBlocksAndModeChanges() {
        // Explicit blocking / support parry routing
        assertEquals(
            HdRangerAnimState.BLOCK_REACTION,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.IDLE,
                pose = Hd2dRangerAnimPose.IDLE,
                isActing = false,
                isAttacking = false,
                isHit = false,
                isBlockingOrParrying = true,
            ),
        )
        assertEquals(
            HdRangerAnimState.BLOCK_REACTION,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.BASIC_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_MELEE,
                isActing = false,
                isAttacking = true,
                isHit = false,
                abilityName = "Hermes Shield Wall",
            ),
        )

        // Tier C & Tier B move routing checks
        assertEquals(
            HdRangerAnimState.WEAPON_ATTACK,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.WEAPON_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_RANGED,
                isActing = false,
                isAttacking = true,
                isHit = false,
                abilityName = "Dairen Rod Strike",
            ),
        )
        assertEquals(
            HdRangerAnimState.ULTIMATE_ABILITY,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.SIGNATURE_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                isActing = false,
                isAttacking = true,
                isHit = false,
                vfxKind = VfxKind.ULTIMATE,
                abilityName = "Solaris Ascension",
            ),
        )
        assertEquals(
            HdRangerAnimState.MODE_TRANSFORM,
            HdSpriteAnimationRegistry.resolveRangerState(
                category = RangerAnimCategory.SIGNATURE_ATTACK,
                pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                isActing = false,
                isAttacking = true,
                isHit = false,
                vfxKind = VfxKind.MODE_CHANGE,
                abilityName = "Super Dino Mode",
            ),
        )

        // Every Ranger's actual cataloged moves resolve cleanly without exceptions
        GameCatalog.rangers.forEach { ranger ->
            val moves = RangerMoveCatalog.movesFor(ranger.id)
            assertTrue("Expected moves for ${ranger.id}", moves.isNotEmpty())
            moves.forEach { move ->
                val inferredVfxKind = when {
                    move.isGridPower -> VfxKind.GRID_POWER
                    move.slotIndex == 3 -> VfxKind.WEAPON_ABILITY
                    else -> VfxKind.MELEE
                }
                val state = HdSpriteAnimationRegistry.resolveRangerState(
                    category = RangerAnimCategory.SIGNATURE_ATTACK,
                    pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                    isActing = false,
                    isAttacking = true,
                    isHit = false,
                    vfxKind = inferredVfxKind,
                    abilityName = move.name,
                )
                assertNotNull(state)
            }
            if (RangerModeChangeCatalog.specFor(ranger.id) != null) {
                assertEquals(
                    HdRangerAnimState.MODE_TRANSFORM,
                    HdSpriteAnimationRegistry.resolveRangerState(
                        category = RangerAnimCategory.SIGNATURE_ATTACK,
                        pose = Hd2dRangerAnimPose.ATTACK_SPECIAL,
                        isActing = false,
                        isAttacking = true,
                        isHit = false,
                        vfxKind = VfxKind.MODE_CHANGE,
                    ),
                )
            }
        }
    }

    @Test
    fun liveVfxWeaponTipTracksDynamicTrajectoryForBothTierBAndTierCRangers() {
        val metrics = VfxStageMetrics()
        val origin = Offset(300f, 360f)
        val stageW = 1080f
        val stageH = 720f

        listOf("mystic_red", "ninja_crimson", "turbo_red", "mmpr_red", "dino_red", "mystic_gold", "alien_white", "jungle_purple").forEach { unitId ->
            val spec = VfxEffectSpec(
                id = "test_vfx_$unitId",
                displayName = "Test Slash",
                category = VfxCategory.VFX_04_WEAPON_EFFECTS,
                associatedEventOrAbility = "Test Slash",
                pattern = VfxRenderPattern.SWORD_ARC_SLASH,
            )
            val inst = ActiveVfxInstance(
                instanceId = 1L,
                spec = spec,
                identity = VfxIdentityContext(
                    unitId = unitId,
                    vfxKind = VfxKind.WEAPON_ABILITY,
                ),
                eventType = CombatVfxEventType.WEAPON_ABILITY_ACTIVATED,
                attackerId = unitId,
                targetIds = listOf("enemy_1"),
            )
            val tipStart = HdPixelVfxCanvasRenderer.resolveDynamicAnimationWeaponTip(
                inst = inst,
                origin = origin,
                facingSign = 1f,
                casterScale = 1f,
                progress = 0.08f,
                metrics = metrics,
                stageWidth = stageW,
                stageHeight = stageH,
            )
            val tipMid = HdPixelVfxCanvasRenderer.resolveDynamicAnimationWeaponTip(
                inst = inst,
                origin = origin,
                facingSign = 1f,
                casterScale = 1f,
                progress = 0.45f,
                metrics = metrics,
                stageWidth = stageW,
                stageHeight = stageH,
            )
            val tipLate = HdPixelVfxCanvasRenderer.resolveDynamicAnimationWeaponTip(
                inst = inst,
                origin = origin,
                facingSign = 1f,
                casterScale = 1f,
                progress = 0.72f,
                metrics = metrics,
                stageWidth = stageW,
                stageHeight = stageH,
            )
            assertTrue(
                "Live weapon tip should dynamically track motion across progress for $unitId (start=$tipStart, mid=$tipMid, late=$tipLate)",
                tipStart != tipMid || tipMid != tipLate,
            )
        }
    }
}
