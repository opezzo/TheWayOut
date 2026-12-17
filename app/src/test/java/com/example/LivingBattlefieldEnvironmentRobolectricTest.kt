package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.combat.ActiveStatus
import com.example.combat.BattleMode
import com.example.combat.BattleState
import com.example.combat.CombatStageCanvas
import com.example.combat.CombatUnit
import com.example.combat.VfxKind
import com.example.combat.battlefield.BattlefieldCameraAndProjection
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.combat.battlefield.DimensionalBattlefieldCanvas
import com.example.combat.battlefield.living.ActorInteractionRule
import com.example.combat.battlefield.living.DestructionAttemptResult
import com.example.combat.battlefield.living.DestructionState
import com.example.combat.battlefield.living.DestructionTriggerSource
import com.example.combat.battlefield.living.EnvActorSide
import com.example.combat.battlefield.living.EnvHazardDef
import com.example.combat.battlefield.living.EnvHazardResolver
import com.example.combat.battlefield.living.EnvInteractionOutcomeSpec
import com.example.combat.battlefield.living.EnvInteractionResolver
import com.example.combat.battlefield.living.EnvInteractionTrigger
import com.example.combat.battlefield.living.EnvObjectCategory
import com.example.combat.battlefield.living.EnvOutcomeKind
import com.example.combat.battlefield.living.EnvStagePlacement
import com.example.combat.battlefield.living.GridDungeonRoomEnvironmentBlueprint
import com.example.combat.battlefield.living.HazardActivationMode
import com.example.combat.battlefield.living.HazardCounterplaySpec
import com.example.combat.battlefield.living.HazardTeamEligibility
import com.example.combat.battlefield.living.LivingEnvObjectDef
import com.example.combat.battlefield.living.LivingEnvironmentController
import com.example.combat.battlefield.living.LivingEnvironmentProfileRegistry
import com.example.combat.battlefield.living.LivingEnvironmentVfxBridge
import com.example.combat.battlefield.living.ScriptedDestructionResolver
import com.example.combat.battlefield.living.ScriptedDestructionRule
import com.example.combat.vfx.CombatVfxManager
import com.example.combat.vfx.CombatVfxRegistry
import com.example.combat.vfx.HdPixelVfxCanvasRenderer
import com.example.combat.vfx.VfxQualityPreset
import com.example.combat.vfx.VfxStageMetrics
import com.example.combat.vfx.pixel.PixelVfxAssetLibrary
import com.example.model.GameCatalog
import com.example.model.StatusEffectType
import com.example.model.StoryDifficulty
import com.example.ui.theme.RangerSagaTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class LivingBattlefieldEnvironmentRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PixelVfxAssetLibrary.bindContext(context)
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
    }

    @After
    fun tearDown() {
        HdPixelVfxCanvasRenderer.resetForegroundPixelEngineForTest()
    }

    private fun makeUnit(
        id: String,
        name: String,
        isAlly: Boolean,
        gridSlot: Int,
        hp: Int = 1000,
        ep: Int = 60,
        statuses: List<ActiveStatus> = emptyList(),
        shieldHp: Int = 0,
    ): CombatUnit = CombatUnit(
        id = id,
        name = name,
        isAlly = isAlly,
        isZord = false,
        isGiant = false,
        hp = hp,
        maxHp = hp,
        ep = ep,
        maxEp = 100,
        atk = 220,
        def = 160,
        spd = 130,
        primaryColor = if (isAlly) Color(0xFFEF4444) else Color(0xFF9333EA),
        accentColor = Color(0xFFFFD54F),
        statuses = statuses,
        gridSlot = gridSlot,
        barrierShieldHp = shieldHp,
    )

    private fun makeSixVsSixState(
        environmentId: String = BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id,
        mode: BattleMode = BattleMode.MISSION,
        isChallengeMode: Boolean = false,
    ): BattleState {
        val env = BattlefieldEnvironmentRegistry.allEnvironments.first { it.id == environmentId }
        val allies = (0..5).map { idx ->
            makeUnit(id = "ranger_$idx", name = "Ranger $idx", isAlly = true, gridSlot = idx)
        }
        val enemies = (0..5).map { idx ->
            makeUnit(id = "enemy_$idx", name = "Enemy $idx", isAlly = false, gridSlot = idx)
        }
        return BattleState(
            mode = mode,
            title = env.displayName,
            inZordPhase = false,
            allies = allies,
            enemies = enemies,
            activeCombo = GameCatalog.comboAttacks.first(),
            customBackdropResId = env.backdropResId,
            isGridDungeonChallengeMode = isChallengeMode,
            livingEnvState = LivingEnvironmentProfileRegistry.createInitialRuntimeState(env.id),
        )
    }

    // -------------------------------------------------------------------------
    // 1. ALL 14 ENVIRONMENTS HAVE DISTINCT PROFILES & CLEAN COVERAGE
    // -------------------------------------------------------------------------

    @Test
    fun allFourteenEnvironmentsHaveDistinctLivingProfilesAndValidPixelVfxIds() {
        val allEnvs = BattlefieldEnvironmentRegistry.allEnvironments
        assertEquals("Expected all 25 registered battlefields (14 baseline + 4 Machine Moon Base Floors 2-5 + 4 Act III + 3 Batch 9)", 25, allEnvs.size)
        assertEquals("Expected 25 LivingEnvironmentProfiles", 25, LivingEnvironmentProfileRegistry.allProfiles.size)

        val motionKinds = mutableSetOf<Any>()
        val periodicKinds = mutableSetOf<Any>()
        val reactionStyles = mutableSetOf<Any>()
        var hazardEnvs = 0
        var hazardFreeEnvs = 0

        allEnvs.forEach { env ->
            val profile = LivingEnvironmentProfileRegistry.profileFor(env.id)
            assertEquals("1:1 environment ID mapping failed for ${env.id}", env.id, profile.environmentId)
            assertTrue("Duplicate ambient motion kind on ${env.id}", motionKinds.add(profile.ambient.motionKind))
            assertTrue("Duplicate periodic event kind on ${env.id}", periodicKinds.add(profile.periodicEvent.eventKind))
            assertTrue("Duplicate combat reaction style on ${env.id}", reactionStyles.add(profile.combatReactive.reactionStyle))
            assertTrue("Particle cap exceeded on ${env.id}", profile.ambient.maxParticles <= LivingEnvironmentController.MAX_AMBIENT_PARTICLES)

            val (_, reactiveFallback) = CombatVfxRegistry.resolveOrFallback(profile.combatReactive.pixelVfxEffectId)
            assertFalse("Invalid combatReactive PixelVfxEffectId on ${env.id}", reactiveFallback)

            profile.objects.forEach { obj ->
                obj.rangerOutcome?.let { out ->
                    val (_, fb) = CombatVfxRegistry.resolveOrFallback(out.pixelVfxEffectId)
                    assertFalse("Invalid ranger outcome VFX on ${obj.id}", fb)
                }
                obj.enemyOutcome?.let { out ->
                    val (_, fb) = CombatVfxRegistry.resolveOrFallback(out.pixelVfxEffectId)
                    assertFalse("Invalid enemy outcome VFX on ${obj.id}", fb)
                }
            }

            if (profile.hazards.isNotEmpty()) {
                hazardEnvs++
                profile.hazards.forEach { hz ->
                    val (_, fb) = CombatVfxRegistry.resolveOrFallback(hz.pixelVfxEffectId)
                    assertFalse("Invalid hazard VFX on ${hz.id}", fb)
                    assertTrue("Hazard ${hz.id} must define counterplay hint", hz.counterplay.counterplayHint.isNotBlank())
                }
            } else {
                hazardFreeEnvs++
            }
        }

        // Hazards are optional and thematic — NOT forced onto every environment
        assertTrue("Expected selective hazard environments (got $hazardEnvs)", hazardEnvs in 4..9)
        assertTrue("Expected multiple hazard-free environments (got $hazardFreeEnvs)", hazardFreeEnvs >= 5)
    }

    // -------------------------------------------------------------------------
    // 2. REAL-TIME SPEED INDEPENDENCE (1x / 2x / 3x) VS COMBAT REACTION PACING
    // -------------------------------------------------------------------------

    @Test
    fun ambientAndPeriodicTimingRemainNaturalAcross1x2x3xWhileReactionsScaleWithCombatPacing() {
        val envId = BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id
        val c1 = LivingEnvironmentController(envId)
        val c2 = LivingEnvironmentController(envId)
        val c3 = LivingEnvironmentController(envId)

        // Trigger identical combat impact reactions on all 3 controllers
        c1.onCombatEvent(VfxKind.ULTIMATE, isCrit = true, primaryColor = Color.Red, targetIds = listOf("enemy_0"))
        c2.onCombatEvent(VfxKind.ULTIMATE, isCrit = true, primaryColor = Color.Red, targetIds = listOf("enemy_0"))
        c3.onCombatEvent(VfxKind.ULTIMATE, isCrit = true, primaryColor = Color.Red, targetIds = listOf("enemy_0"))

        // Advance 25 wall frames (0.04s each = 1.0s wall time) at 1x, 2x, 3x combat speeds
        repeat(25) {
            c1.advanceFrame(realDeltaSec = 0.04f, combatSpeedMultiplier = 1, isIntenseCombat = false)
            c2.advanceFrame(realDeltaSec = 0.04f, combatSpeedMultiplier = 2, isIntenseCombat = false)
            c3.advanceFrame(realDeltaSec = 0.04f, combatSpeedMultiplier = 3, isIntenseCombat = false)
        }

        // Ambient clock and periodic event progress MUST be identical across 1x, 2x, 3x!
        assertEquals("Ambient clock must not accelerate at 2x", c1.ambientClockSec, c2.ambientClockSec, 0.0001f)
        assertEquals("Ambient clock must not accelerate at 3x", c1.ambientClockSec, c3.ambientClockSec, 0.0001f)
        assertEquals("Periodic cycle must not accelerate at 2x", c1.periodicEventProgress, c2.periodicEventProgress, 0.0001f)
        assertEquals("Periodic cycle must not accelerate at 3x", c1.periodicEventProgress, c3.periodicEventProgress, 0.0001f)

        // Meanwhile combat-reactive slot (duration 0.95s) should still be finishing or done faster at 2x/3x
        val c1Short = LivingEnvironmentController(envId)
        val c3Short = LivingEnvironmentController(envId)
        c1Short.onCombatEvent(VfxKind.ULTIMATE, isCrit = false, primaryColor = Color.Cyan)
        c3Short.onCombatEvent(VfxKind.ULTIMATE, isCrit = false, primaryColor = Color.Cyan)
        repeat(10) {
            c1Short.advanceFrame(realDeltaSec = 0.04f, combatSpeedMultiplier = 1)
            c3Short.advanceFrame(realDeltaSec = 0.04f, combatSpeedMultiplier = 3)
        }
        assertEquals("At 1x after 0.4s, 0.95s reaction is still active", 1, c1Short.activeReactionCount())
        assertEquals("At 3x (2.75x rate), 0.4s advances 1.1s so 0.95s reaction cleanly completes", 0, c3Short.activeReactionCount())
    }

    // -------------------------------------------------------------------------
    // 3. STRICTLY SCRIPTED ENVIRONMENTAL DESTRUCTION RULES
    // -------------------------------------------------------------------------

    @Test
    fun ordinaryAttacksNeverDestroySceneryWhileAuthorizedScriptedTriggersProgressAndResetCleanly() {
        val envId = BattlefieldEnvironmentRegistry.TOWER_EXPERT_ZEDD_CITADEL.id
        var runtime = LivingEnvironmentProfileRegistry.createInitialRuntimeState(envId)
        val obeliskId = "obj_citadel_lightning_obelisk"

        // 1. Ordinary attack MUST ALWAYS BE REJECTED
        val ordinaryAttempt = ScriptedDestructionResolver.attemptDestruction(
            runtimeState = runtime,
            objectId = obeliskId,
            source = DestructionTriggerSource.ORDINARY_ATTACK,
            attackOrEventId = "basic_strike",
            abilityName = "Power Slash",
        )
        assertTrue("Ordinary attacks must NEVER destroy scenery", ordinaryAttempt is DestructionAttemptResult.Rejected)
        assertEquals(DestructionState.INTACT, runtime.objectById(obeliskId)?.destructionState)

        // 2. Unauthorized scripted event MUST BE REJECTED
        val unauthorizedEvent = ScriptedDestructionResolver.attemptDestruction(
            runtimeState = runtime,
            objectId = obeliskId,
            source = DestructionTriggerSource.SCRIPTED_ENCOUNTER_EVENT,
            attackOrEventId = "random_unknown_event",
        )
        assertTrue("Unauthorized scripted event must be rejected", unauthorizedEvent is DestructionAttemptResult.Rejected)
        assertEquals(DestructionState.INTACT, runtime.objectById(obeliskId)?.destructionState)

        // 3. Authorized progression: INTACT -> DAMAGED -> CRITICAL -> DESTROYED
        val step1 = ScriptedDestructionResolver.attemptDestruction(
            runtimeState = runtime,
            objectId = obeliskId,
            source = DestructionTriggerSource.SCRIPTED_ATTACK,
            attackOrEventId = "scripted_obelisk_shatter",
        ) as DestructionAttemptResult.Transitioned
        assertEquals(DestructionState.INTACT, step1.previousState)
        assertEquals(DestructionState.DAMAGED, step1.newState)
        runtime = step1.updatedState

        val step2 = ScriptedDestructionResolver.attemptDestruction(
            runtimeState = runtime,
            objectId = obeliskId,
            source = DestructionTriggerSource.SCRIPTED_ENCOUNTER_EVENT,
            attackOrEventId = "event_zedd_phase_shift",
        ) as DestructionAttemptResult.Transitioned
        assertEquals(DestructionState.CRITICAL, step2.newState)
        runtime = step2.updatedState

        // Persists across round advancement
        val afterTurn = EnvHazardResolver.advanceTurnAndResolveHazards(
            runtimeState = runtime,
            turnNumber = 2,
            allies = listOf(makeUnit("r1", "Red", true, 0)),
            enemies = listOf(makeUnit("e1", "Zedd", false, 0)),
        )
        runtime = afterTurn.updatedRuntime
        assertEquals("Destruction state must persist across rounds", DestructionState.CRITICAL, runtime.objectById(obeliskId)?.destructionState)

        val step3 = ScriptedDestructionResolver.attemptDestruction(
            runtimeState = runtime,
            objectId = obeliskId,
            source = DestructionTriggerSource.SCRIPTED_ENCOUNTER_EVENT,
            attackOrEventId = "event_zedd_phase_shift",
        ) as DestructionAttemptResult.Transitioned
        assertEquals(DestructionState.DESTROYED, step3.newState)
        assertTrue(
            "Destroying Storm Obelisk must disable linked Crimson Storm hazard",
            "haz_citadel_crimson_storm" in step3.disabledHazardIds,
        )
        runtime = step3.updatedState
        assertTrue(runtime.hazardById("haz_citadel_crimson_storm")?.isDisabledByCounterplay == true)

        // 4. Encounter reset cleanly restores INTACT
        val resetRuntime = ScriptedDestructionResolver.resetEncounterDestruction(runtime)
        assertEquals(DestructionState.INTACT, resetRuntime.objectById(obeliskId)?.destructionState)
    }

    // -------------------------------------------------------------------------
    // 4. INTERACTIVE OBJECTS — SEPARATE RANGER / ENEMY RULES & EXPLOSIVE PROPS
    // -------------------------------------------------------------------------

    @Test
    fun interactiveObjectsEnforceSeparateRangerAndEnemyEligibilityCostsCooldownsAndDetonation() {
        // A. Ranger-only Plaza Power Relay (Angel Grove Cityscape) — Enemies & Enemy AI strictly rejected
        val cityRuntime = LivingEnvironmentProfileRegistry.createInitialRuntimeState(
            BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id,
        )
        val allies = listOf(makeUnit("r1", "Red Ranger", true, 0, ep = 50))
        val enemies = listOf(makeUnit("e1", "Goldar", false, 0, ep = 50))

        val enemyCheck = EnvInteractionResolver.isEligible(
            runtimeState = cityRuntime,
            objectId = "obj_plaza_grid_relay",
            actorSide = EnvActorSide.ENEMY,
            actorEp = 50,
            trigger = EnvInteractionTrigger.COMBAT_ACTION,
            isEnemyAiRequest = true,
        )
        assertFalse("Enemy AI must be blocked from Ranger-only Plaza Power Relay", enemyCheck.eligible)
        assertNull(
            "Enemy AI must select null when no enemy-authorized object exists",
            EnvInteractionResolver.selectAuthorizedEnemyAiInteraction(cityRuntime, enemies.first(), allies, enemies),
        )

        val rangerResult = EnvInteractionResolver.resolveInteraction(
            runtimeState = cityRuntime,
            objectId = "obj_plaza_grid_relay",
            actorSide = EnvActorSide.RANGER,
            actorName = "Red Ranger",
            actorEp = 50,
            trigger = EnvInteractionTrigger.COMBAT_ACTION,
            allies = allies,
            enemies = enemies,
        )
        assertTrue("Ranger should successfully activate Plaza Power Relay", rangerResult.executed)
        assertTrue("Acting Ranger team should gain EP", rangerResult.updatedAllies.first().ep > 50)
        assertNotNull("Interaction must emit PixelVfxEngine cue", rangerResult.vfxCue)

        // Immediately on cooldown for Ranger
        val cooldownCheck = EnvInteractionResolver.isEligible(
            runtimeState = rangerResult.updatedRuntime,
            objectId = "obj_plaza_grid_relay",
            actorSide = EnvActorSide.RANGER,
            actorEp = 50,
            trigger = EnvInteractionTrigger.COMBAT_ACTION,
        )
        assertFalse("Relay must enforce cooldown after activation", cooldownCheck.eligible)

        // B. Explicitly Enemy-AI-Authorized Imperial Security Matrix (Moon Throne Sanctum)
        val throneRuntime = LivingEnvironmentProfileRegistry.createInitialRuntimeState(
            BattlefieldEnvironmentRegistry.MOON_THRONE_SANCTUM.id,
        ).copy(activeEncounterTurn = 2)
        val selectedByAi = EnvInteractionResolver.selectAuthorizedEnemyAiInteraction(
            runtimeState = throneRuntime,
            enemyUnit = enemies.first(),
            allies = allies,
            enemies = enemies,
        )
        assertEquals("Enemy AI may select explicitly authorized Throne Matrix", "obj_throne_security_matrix", selectedByAi)
        val enemyAct = EnvInteractionResolver.resolveInteraction(
            runtimeState = throneRuntime,
            objectId = "obj_throne_security_matrix",
            actorSide = EnvActorSide.ENEMY,
            actorName = "King Mondo",
            actorEp = 50,
            trigger = EnvInteractionTrigger.COMBAT_ACTION,
            isEnemyAiRequest = true,
            allies = allies,
            enemies = enemies,
        )
        assertTrue("Authorized Enemy AI interaction should succeed", enemyAct.executed)
        assertTrue("Enemy team should receive shield fortification", enemyAct.updatedEnemies.first().barrierShieldHp > 0)

        // C. Explosive Pressurized Slag Canister (Moon Foundry Deck)
        val foundryRuntime = LivingEnvironmentProfileRegistry.createInitialRuntimeState(
            BattlefieldEnvironmentRegistry.MOON_FOUNDRY_DECK.id,
        )
        val boom = EnvInteractionResolver.resolveInteraction(
            runtimeState = foundryRuntime,
            objectId = "obj_foundry_slag_canister",
            actorSide = EnvActorSide.RANGER,
            actorName = "Blue Ranger",
            actorEp = 40,
            trigger = EnvInteractionTrigger.COMBAT_ACTION,
            allies = allies,
            enemies = enemies,
        )
        assertTrue("Explosive canister detonation must execute", boom.executed)
        assertEquals(DestructionState.DESTROYED, boom.updatedRuntime.objectById("obj_foundry_slag_canister")?.destructionState)
        assertTrue("Enemies must take burn/detonation damage", boom.updatedEnemies.first().hp < enemies.first().hp)
        // Cannot be reused once DESTROYED
        assertFalse(
            EnvInteractionResolver.isEligible(
                runtimeState = boom.updatedRuntime,
                objectId = "obj_foundry_slag_canister",
                actorSide = EnvActorSide.RANGER,
                actorEp = 40,
                trigger = EnvInteractionTrigger.COMBAT_ACTION,
            ).eligible,
        )
    }

    // -------------------------------------------------------------------------
    // 5. TACTICAL HAZARDS — SCHEDULED, PASSIVE, TRIGGERED, LANES, COUNTERPLAY & SCALING
    // -------------------------------------------------------------------------

    @Test
    fun hazardsSupportScheduledPassiveTriggeredModesLaneScopingCounterplayAndDifficultyScaling() {
        // A. SCHEDULED Hazard (Moon Foundry Deck: haz_foundry_slag_vent affects Lane 2 only, cycleTurns = 3)
        var foundryRuntime = LivingEnvironmentProfileRegistry.createInitialRuntimeState(
            BattlefieldEnvironmentRegistry.MOON_FOUNDRY_DECK.id,
        )
        val lane0Ranger = makeUnit("r_top", "Top Ranger", true, gridSlot = 0, hp = 1000) // lane 0
        val lane2Ranger = makeUnit("r_bot", "Bot Ranger", true, gridSlot = 2, hp = 1000) // lane 2
        val lane2Shielded = makeUnit("r_bot_shield", "Shield Ranger", true, gridSlot = 5, hp = 1000, statuses = listOf(ActiveStatus(StatusEffectType.SHIELD, 2))) // lane 2
        val enemies = listOf(makeUnit("e_top", "Bot Cog", false, gridSlot = 0, hp = 1000))

        // Turn 2: turnsUntilActivation 3 -> 2 (not warning yet)
        val t1 = EnvHazardResolver.advanceTurnAndResolveHazards(foundryRuntime, 2, listOf(lane0Ranger, lane2Ranger, lane2Shielded), enemies)
        assertTrue(t1.triggeredHazardIds.isEmpty())
        foundryRuntime = t1.updatedRuntime

        // Turn 3: turnsUntilActivation 2 -> 1 (WARNING ACTIVE!)
        val t2 = EnvHazardResolver.advanceTurnAndResolveHazards(foundryRuntime, 3, listOf(lane0Ranger, lane2Ranger, lane2Shielded), enemies)
        assertTrue("Scheduled hazard must warn before striking", "haz_foundry_slag_vent" in t2.warningHazardIds)
        assertTrue(t2.triggeredHazardIds.isEmpty())
        foundryRuntime = t2.updatedRuntime

        // Turn 4 (NORMAL vs HARD + CHALLENGE scaling check): turnsUntilActivation 1 -> 0 (STRIKES LANE 2 ONLY!)
        val strikeNormal = EnvHazardResolver.advanceTurnAndResolveHazards(
            runtimeState = foundryRuntime,
            turnNumber = 4,
            allies = listOf(lane0Ranger, lane2Ranger, lane2Shielded),
            enemies = enemies,
            storyDifficulty = StoryDifficulty.NORMAL,
            isGridDungeonChallengeMode = false,
        )
        assertTrue("haz_foundry_slag_vent" in strikeNormal.triggeredHazardIds)
        assertEquals("Lane 0 Ranger must NOT be hit by Lane 2 hazard", 1000, strikeNormal.updatedAllies[0].hp)
        val dmgNormal = 1000 - strikeNormal.updatedAllies[1].hp
        val dmgMitigated = 1000 - strikeNormal.updatedAllies[2].hp
        assertTrue("Lane 2 Ranger must take hazard damage", dmgNormal > 0)
        assertTrue("SHIELD counterplay must mitigate hazard damage", dmgMitigated < dmgNormal)

        val strikeHardChallenge = EnvHazardResolver.advanceTurnAndResolveHazards(
            runtimeState = foundryRuntime,
            turnNumber = 4,
            allies = listOf(lane0Ranger, lane2Ranger, lane2Shielded),
            enemies = enemies,
            storyDifficulty = StoryDifficulty.HARD,
            isGridDungeonChallengeMode = true,
        )
        val dmgHardChallenge = 1000 - strikeHardChallenge.updatedAllies[1].hp
        assertTrue("HARD + Challenge must scale above Story NORMAL", dmgHardChallenge > dmgNormal)

        // Counterplay: Pulling Furnace Damper Switch disables haz_foundry_slag_vent
        val counter = EnvInteractionResolver.resolveInteraction(
            runtimeState = foundryRuntime,
            objectId = "obj_foundry_vent_damper",
            actorSide = EnvActorSide.RANGER,
            actorName = "Red",
            actorEp = 50,
            trigger = EnvInteractionTrigger.COMBAT_ACTION,
            allies = listOf(lane0Ranger, lane2Ranger),
            enemies = enemies,
        )
        assertTrue(counter.executed)
        assertTrue(counter.updatedRuntime.hazardById("haz_foundry_slag_vent")?.isDisabledByCounterplay == true)
        val afterDisable = EnvHazardResolver.advanceTurnAndResolveHazards(
            runtimeState = counter.updatedRuntime,
            turnNumber = 4,
            allies = listOf(lane0Ranger, lane2Ranger),
            enemies = enemies,
        )
        assertTrue("Disabled hazard must NOT trigger", afterDisable.triggeredHazardIds.isEmpty())

        // B. TRIGGERED Hazard (Moon Throne Sanctum: haz_throne_security_beam only arms on triggerEventTag)
        var throneRuntime = LivingEnvironmentProfileRegistry.createInitialRuntimeState(
            BattlefieldEnvironmentRegistry.MOON_THRONE_SANCTUM.id,
        )
        val lane1Ranger = makeUnit("r_mid", "Mid Ranger", true, gridSlot = 1, hp = 1000)
        val idleStep = EnvHazardResolver.advanceTurnAndResolveHazards(throneRuntime, 2, listOf(lane1Ranger), enemies)
        assertTrue("Triggered hazard must stay idle without trigger tag", idleStep.warningHazardIds.isEmpty() && idleStep.triggeredHazardIds.isEmpty())

        val armedStep = EnvHazardResolver.advanceTurnAndResolveHazards(
            runtimeState = idleStep.updatedRuntime,
            turnNumber = 3,
            allies = listOf(lane1Ranger),
            enemies = enemies,
            triggeredEventTags = setOf("throne_alarm"),
        )
        assertTrue("Triggered hazard must warn on trigger tag", "haz_throne_security_beam" in armedStep.warningHazardIds)
        val firedStep = EnvHazardResolver.advanceTurnAndResolveHazards(
            runtimeState = armedStep.updatedRuntime,
            turnNumber = 4,
            allies = listOf(lane1Ranger),
            enemies = enemies,
        )
        assertTrue("haz_throne_security_beam" in firedStep.triggeredHazardIds)
        assertTrue("Lane 1 Ranger must be struck by Throne Security Sweep", firedStep.updatedAllies.first().hp < 1000)
    }

    // -------------------------------------------------------------------------
    // 6. PIXELVFXENGINE SOLE RENDERER INTEGRATION & POOL / THROTTLE LIFECYCLE
    // -------------------------------------------------------------------------

    @Test
    fun environmentalCuesRenderSolelyThroughPixelVfxEngineAndControllerPoolsWithoutLeaking() {
        val vfxManager = CombatVfxManager(VfxQualityPreset.HIGH)
        val controller = LivingEnvironmentController(BattlefieldEnvironmentRegistry.TOWER_EXPERT_ZEDD_CITADEL.id)

        // Fire 12 rapid combat events into a 6-slot pool -> guarantees pool reuse, never unbounded growth
        var lastCue = controller.onCombatEvent(VfxKind.ULTIMATE, isCrit = true, primaryColor = Color.Red, targetIds = listOf("enemy_0"))
        repeat(11) {
            val c = controller.onCombatEvent(VfxKind.ZORD_FINISHER, isCrit = true, primaryColor = Color.Yellow, targetIds = listOf("enemy_0"))
            if (c != null) lastCue = c
        }
        assertEquals("Active reaction slots must stay strictly capped at pool size", LivingEnvironmentController.MAX_POOLED_REACTIONS, controller.activeReactionCount())
        assertTrue("Pool must reuse slots without unbounded allocation", controller.poolReuseCount >= 6)

        // Intense combat automatically throttles ambient intensity for readability
        repeat(20) {
            controller.advanceFrame(realDeltaSec = 0.05f, combatSpeedMultiplier = 1, isIntenseCombat = true)
        }
        assertTrue("Intense combat must throttle ambient brightness", controller.effectiveAmbientThrottle < 0.60f)

        // Pause freezes ambient clock; resume restarts it
        controller.pause()
        val pausedClock = controller.ambientClockSec
        controller.advanceFrame(realDeltaSec = 0.05f, combatSpeedMultiplier = 1, isIntenseCombat = false)
        assertEquals("Paused controller must freeze ambient clock", pausedClock, controller.ambientClockSec, 0.0001f)
        controller.resume()
        controller.advanceFrame(realDeltaSec = 0.05f, combatSpeedMultiplier = 1, isIntenseCombat = false)
        assertTrue("Resumed controller must advance ambient clock", controller.ambientClockSec > pausedClock)

        // Dispatch cue strictly through PixelVfxEngine & render offscreen
        assertNotNull(lastCue)
        val spawned = LivingEnvironmentVfxBridge.dispatchCue(vfxManager, lastCue!!)
        assertNotNull("LivingEnvironmentVfxBridge must dispatch into CombatVfxManager", spawned)
        vfxManager.advanceTime(120L)

        val bmp = Bitmap.createBitmap(640, 360, Bitmap.Config.ARGB_8888)
        val drawScope = CanvasDrawScope()
        drawScope.draw(Density(1f), LayoutDirection.Ltr, Canvas(bmp.asImageBitmap()), Size(640f, 360f)) {
            with(HdPixelVfxCanvasRenderer) {
                drawBackgroundVfxPass(
                    instances = vfxManager.activeInstances(),
                    quality = vfxManager.qualityPreset,
                    resolveAnchor = { Offset(320f, 220f) },
                    stageCenter = Offset(320f, 220f),
                    metrics = VfxStageMetrics(baseUnitSpanPx = 100f),
                )
                drawForegroundVfxPass(
                    instances = vfxManager.activeInstances(),
                    quality = vfxManager.qualityPreset,
                    resolveAnchor = { Offset(320f, 220f) },
                    stageCenter = Offset(320f, 220f),
                    spriteSheetLookup = { null },
                    metrics = VfxStageMetrics(baseUnitSpanPx = 100f),
                )
            }
        }
        assertEquals(
            "PixelVfxEngine must remain the sole live combat VFX renderer (0 legacy sheet draws)",
            0,
            HdPixelVfxCanvasRenderer.spriteSheetDrawsLastFrame,
        )
        assertTrue(
            "PixelVfxEngine buffer must have composited the environmental VFX cue",
            HdPixelVfxCanvasRenderer.foregroundPixelPassDrawsLastFrame +
                HdPixelVfxCanvasRenderer.backgroundPixelPassDrawsLastFrame > 0,
        )
    }

    // -------------------------------------------------------------------------
    // 7. ALL 14 ENVIRONMENTS RENDER CLEANLY + CONTEXTUAL TAP + DUNGEON BLUEPRINT HOOK
    // -------------------------------------------------------------------------

    @Test
    fun allFourteenEnvironmentsRenderFiveLayersCleanlyAndSupportGridDungeonExpansionBlueprint() {
        val bmp = Bitmap.createBitmap(824, 480, Bitmap.Config.ARGB_8888)
        val drawScope = CanvasDrawScope()

        BattlefieldEnvironmentRegistry.allEnvironments.forEach { env ->
            val state = makeSixVsSixState(environmentId = env.id)
            val controller = LivingEnvironmentController(env.id)
            controller.advanceFrame(realDeltaSec = 0.25f, combatSpeedMultiplier = 1)
            controller.onCombatEvent(VfxKind.SPECIAL, isCrit = true, primaryColor = Color.Cyan, targetIds = listOf("enemy_0"))
            val camera = BattlefieldCameraAndProjection.computeCamera(824f, 480f, env, state, 0.5f, 0.3f)
            val baseScale = BattlefieldCameraAndProjection.computeBaseSpriteScale(824f, 480f, isCrowdedGrid = true)
            val colossalScale = BattlefieldCameraAndProjection.computeColossalSpriteScale(824f, 480f, isMultiZordGrid = false)
            val allyPlacements = BattlefieldCameraAndProjection.projectUnits(state.allies, true, state, camera, baseScale, colossalScale)
            val enemyPlacements = BattlefieldCameraAndProjection.projectUnits(state.enemies, false, state, camera, baseScale, colossalScale)

            // Straight-on horizon & 6v6 preservation verified for every environment
            assertTrue("Horizon preserved for ${env.id}", camera.horizonYPx / 480f in 0.52f..0.62f)
            assertTrue("6v6 separation preserved for ${env.id}", enemyPlacements.minOf { it.anchor.x } > allyPlacements.maxOf { it.anchor.x })

            drawScope.draw(Density(1f), LayoutDirection.Ltr, Canvas(bmp.asImageBitmap()), Size(824f, 480f)) {
                with(DimensionalBattlefieldCanvas) {
                    drawBackdropMidgroundAndGroundLayers(
                        environment = env,
                        camera = camera,
                        state = state,
                        allyPlacements = allyPlacements,
                        enemyPlacements = enemyPlacements,
                        baseSpriteScale = baseScale,
                        animPhase = 0.5f,
                        stageClockSec = 2.0f,
                        vfxProgress = 0.3f,
                        livingController = controller,
                        livingRuntimeState = state.livingEnvState,
                        eligibleRangerObjectIds = state.livingEnvState?.objects?.map { it.defId }?.toSet().orEmpty(),
                    )
                    drawForegroundAtmosphereLayer(
                        environment = env,
                        camera = camera,
                        state = state,
                        stageClockSec = 2.0f,
                        animPhase = 0.5f,
                        vfxProgress = 0.3f,
                        livingController = controller,
                    )
                }
            }
        }

        // Verify Grid Dungeon expansion blueprint contract extends base profile without mutating base profile
        val baseId = BattlefieldEnvironmentRegistry.MOON_FOUNDRY_DECK.id
        val baseCount = LivingEnvironmentProfileRegistry.profileFor(baseId).objects.size
        val roomBlueprint = GridDungeonRoomEnvironmentBlueprint(
            roomId = "future_vault_puzzle_room_01",
            baseEnvironmentId = baseId,
            additionalObjects = listOf(
                LivingEnvObjectDef(
                    id = "obj_blueprint_secret_conduit",
                    environmentId = baseId,
                    displayName = "Secret Vault Conduit",
                    category = EnvObjectCategory.CONSOLE_SWITCH,
                    placement = EnvStagePlacement(0.45f, 0.56f, renderLayer = 3, slotKey = "SECRET_LOCK"),
                    accentColor = Color.Cyan,
                    isInteractive = true,
                    rangerRule = ActorInteractionRule(allowed = true, allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION), maxUsesPerEncounter = 1),
                    rangerOutcome = EnvInteractionOutcomeSpec(
                        outcomeKind = EnvOutcomeKind.GRANT_ACTING_TEAM_EP,
                        magnitude = 25,
                        summaryTemplate = "{actor} unlocked Secret Vault Conduit!",
                    ),
                    destructionRule = ScriptedDestructionRule(authorizedScriptedEventIds = setOf("secret_room_breach")),
                ),
            ),
            additionalHazards = listOf(
                EnvHazardDef(
                    id = "haz_blueprint_laser_sweep",
                    environmentId = baseId,
                    displayName = "Secret Laser Sweep",
                    activationMode = HazardActivationMode.TRIGGERED,
                    teamEligibility = HazardTeamEligibility.BOTH_TEAMS,
                    affectedLanes = setOf(1),
                    baseDamage = 45,
                    warningColor = Color.Red,
                    counterplay = HazardCounterplaySpec(counterplayHint = "Trigger Secret Vault Conduit."),
                    triggerEventTag = "vault_tripwire",
                ),
            ),
            scriptedEncounterHooks = listOf("secret_room_breach"),
            puzzleUnlockConditionIds = setOf("obj_blueprint_secret_conduit"),
            secretBranchTriggerIds = setOf("branch_secret_treasury"),
        )
        val mergedRuntime = LivingEnvironmentProfileRegistry.createInitialRuntimeState(baseId, roomBlueprint)
        assertEquals("Base profile must remain unmodified", baseCount, LivingEnvironmentProfileRegistry.profileFor(baseId).objects.size)
        assertNotNull(mergedRuntime.objectById("obj_blueprint_secret_conduit"))
        assertNotNull(mergedRuntime.hazardById("haz_blueprint_laser_sweep"))
    }

    @Test
    fun combatStageCanvasShowsContextualEligibleLivingObjectHitboxAndHidesWhenIneligible() {
        var interactedId: String? = null
        val activeState = makeSixVsSixState(
            environmentId = BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id,
            mode = BattleMode.GRID_DUNGEON,
            isChallengeMode = true,
        )

        composeRule.setContent {
            RangerSagaTheme {
                Box(modifier = Modifier.size(width = 412.dp, height = 380.dp)) {
                    CombatStageCanvas(
                        state = activeState,
                        onSelectEnemy = {},
                        onInteractLivingEnvObject = { id -> interactedId = id },
                    )
                }
            }
        }

        // Eligible Ranger object (obj_plaza_grid_relay) renders contextual hitbox & dispatches callback on tap
        composeRule.onNodeWithTag("stage_living_env_object_obj_plaza_grid_relay")
            .assertIsDisplayed()
            .performClick()
        assertEquals("obj_plaza_grid_relay", interactedId)

        // Non-interactive scripted destructible prop (obj_plaza_street_barrier) must NEVER show an interaction hitbox
        assertEquals(
            "Non-interactive environmental prop must not render an interaction hitbox",
            0,
            composeRule.onAllNodesWithTag("stage_living_env_object_obj_plaza_street_barrier").fetchSemanticsNodes().size,
        )
    }
}
