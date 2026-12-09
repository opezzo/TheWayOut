package com.example.combat.battlefield.living

import androidx.compose.ui.graphics.Color
import com.example.combat.ActiveStatus
import com.example.combat.CombatPacing
import com.example.combat.CombatUnit
import com.example.combat.VfxKind
import com.example.model.StatusEffectType
import com.example.model.StoryDifficulty
import com.example.model.TacticalGridEngine
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// =============================================================================
// 1. POOLED REAL-TIME LIVING ENVIRONMENT CONTROLLER (PRESENTATION TIMING)
// =============================================================================

/**
 * Reusable pooled reaction slot to guarantee zero per-frame object allocations during combat.
 */
class ActiveEnvReactionSlot {
    var active: Boolean = false
    var trigger: CombatReactionTrigger = CombatReactionTrigger.ATTACK_IMPACT
    var elapsedSec: Float = 0f
    var durationSec: Float = 0.65f
    var intensity: Float = 0f
    var accentColor: Color = Color.White

    fun progress(): Float = if (durationSec <= 0f) 1f else (elapsedSec / durationSec).coerceIn(0f, 1f)

    fun reset() {
        active = false
        elapsedSec = 0f
        durationSec = 0.65f
        intensity = 0f
    }
}

/**
 * Presentation-layer controller driving continuous real-time ambient motion, periodic cycles,
 * pooled combat-reactive lighting echoes, and intense-combat throttling.
 *
 * CRITICAL TIMING CONTRACT:
 * - [ambientClockSec] and [periodicEventProgress] advance strictly on real wall-frame delta
 *   and remain completely independent of 1x / 2x / 3x combat speed multipliers.
 * - Combat-reactive pulses decay proportionally with [CombatPacing.speedRate] so impacts stay
 *   synchronized with accelerated combat animations.
 */
class LivingEnvironmentController(
    initialEnvironmentId: String,
) {
    companion object {
        const val MAX_POOLED_REACTIONS = 6
        const val MAX_AMBIENT_PARTICLES = 16
        private val cueCounter = AtomicLong(10_000L)
        fun nextCueId(): Long = cueCounter.incrementAndGet()
    }

    var profile: LivingEnvironmentProfile = LivingEnvironmentProfileRegistry.profileFor(initialEnvironmentId)
        private set

    /** Natural real-time ambient clock in seconds (never accelerated by combat speed). */
    var ambientClockSec: Float = 0f
        private set

    /** Normalized 0f..1f progress of the currently active periodic background event, or 0f when idle. */
    var periodicEventProgress: Float = 0f
        private set

    var isPeriodicEventActive: Boolean = false
        private set

    var isPaused: Boolean = false
        private set

    /** Multiplier (0.35f..1.0f) applied to ambient intensity during intense Ultimates/Combos. */
    var effectiveAmbientThrottle: Float = 1.0f
        private set

    /** Diagnostic counter verifying zero extra allocations past pool capacity. */
    var poolReuseCount: Int = 0
        private set

    private val reactionPool: Array<ActiveEnvReactionSlot> = Array(MAX_POOLED_REACTIONS) { ActiveEnvReactionSlot() }
    private var nextPoolIndex: Int = 0

    fun reset(environmentId: String = profile.environmentId) {
        profile = LivingEnvironmentProfileRegistry.profileFor(environmentId)
        ambientClockSec = 0f
        periodicEventProgress = 0f
        isPeriodicEventActive = false
        effectiveAmbientThrottle = 1.0f
        isPaused = false
        clearReactions()
    }

    fun pause() {
        isPaused = true
    }

    fun resume() {
        isPaused = false
    }

    fun clear() {
        clearReactions()
        periodicEventProgress = 0f
        isPeriodicEventActive = false
        effectiveAmbientThrottle = 1.0f
    }

    private fun clearReactions() {
        for (i in reactionPool.indices) {
            reactionPool[i].reset()
        }
        nextPoolIndex = 0
    }

    /**
     * Advances ambient/periodic clocks in natural real time (independent of [combatSpeedMultiplier])
     * and decays pooled combat reactions scaled by [CombatPacing.speedRate].
     */
    fun advanceFrame(
        realDeltaSec: Float,
        combatSpeedMultiplier: Int,
        isIntenseCombat: Boolean = false,
    ) {
        if (isPaused) return
        val dt = realDeltaSec.coerceIn(0f, 0.1f)
        if (dt <= 0f) return

        // 1. Natural ambient & periodic timing — strictly independent of 1x/2x/3x combat speed!
        ambientClockSec += dt * profile.ambient.naturalTempoScale
        val periodic = profile.periodicEvent
        val cycleSec = periodic.intervalSec.coerceAtLeast(3.0f)
        val activeWindow = periodic.durationSec.coerceIn(0.6f, cycleSec * 0.75f)
        val phaseInCycle = ambientClockSec % cycleSec
        if (phaseInCycle <= activeWindow) {
            isPeriodicEventActive = true
            periodicEventProgress = (phaseInCycle / activeWindow).coerceIn(0f, 1f)
        } else {
            isPeriodicEventActive = false
            periodicEventProgress = 0f
        }

        // 2. Smooth ambient throttling during intense Ultimates / Combos / Zord Finishers
        val targetThrottle = if (isIntenseCombat) {
            profile.lighting.intenseCombatAmbientThrottle.coerceIn(0.32f, 0.75f)
        } else {
            1.0f
        }
        val blend = (dt * 6f).coerceIn(0f, 1f)
        effectiveAmbientThrottle += (targetThrottle - effectiveAmbientThrottle) * blend

        // 3. Combat-reactive pulses scale cleanly with CombatPacing speed rate
        val combatDt = dt * CombatPacing.speedRate(combatSpeedMultiplier)
        for (i in reactionPool.indices) {
            val slot = reactionPool[i]
            if (slot.active) {
                slot.elapsedSec += combatDt
                if (slot.elapsedSec >= slot.durationSec) {
                    slot.reset()
                }
            }
        }
    }

    /**
     * Records a combat-triggered environmental reaction in a pooled slot and optionally
     * produces a bounded [EnvVfxDispatchCue] routed through PixelVfxEngine.
     */
    fun onCombatEvent(
        kind: VfxKind,
        isCrit: Boolean,
        primaryColor: Color,
        targetIds: List<String> = emptyList(),
        cueId: Long = nextCueId(),
    ): EnvVfxDispatchCue? {
        val trigger = mapVfxKindToTrigger(kind, isCrit)
        val reactive = profile.combatReactive
        if (trigger !in reactive.supportedTriggers) return null

        val slot = acquireReactionSlot()
        slot.active = true
        slot.trigger = trigger
        slot.elapsedSec = 0f
        slot.durationSec = when (trigger) {
            CombatReactionTrigger.ULTIMATE, CombatReactionTrigger.ZORD_ATTACK, CombatReactionTrigger.BOSS_PHASE_SHIFT -> 0.95f
            CombatReactionTrigger.EXPLOSION, CombatReactionTrigger.TRANSFORMATION -> 0.78f
            CombatReactionTrigger.ATTACK_IMPACT -> if (isCrit) 0.68f else 0.48f
        }
        slot.intensity = when (trigger) {
            CombatReactionTrigger.ULTIMATE, CombatReactionTrigger.ZORD_ATTACK -> reactive.maxPulseAlpha
            CombatReactionTrigger.BOSS_PHASE_SHIFT, CombatReactionTrigger.EXPLOSION -> reactive.maxPulseAlpha * 0.92f
            CombatReactionTrigger.TRANSFORMATION -> reactive.maxPulseAlpha * 0.85f
            CombatReactionTrigger.ATTACK_IMPACT -> reactive.maxPulseAlpha * (if (isCrit) 0.78f else 0.48f)
        }
        slot.accentColor = if (trigger == CombatReactionTrigger.TRANSFORMATION) primaryColor else reactive.accentColor

        val shouldEmitPixelVfx = trigger == CombatReactionTrigger.ULTIMATE ||
            trigger == CombatReactionTrigger.ZORD_ATTACK ||
            trigger == CombatReactionTrigger.BOSS_PHASE_SHIFT ||
            trigger == CombatReactionTrigger.EXPLOSION ||
            (isCrit && targetIds.isNotEmpty())

        return if (shouldEmitPixelVfx) {
            EnvVfxDispatchCue(
                cueId = cueId,
                effectId = reactive.pixelVfxEffectId,
                anchorKey = targetIds.firstOrNull() ?: "stage_center",
                targetIds = targetIds.take(3),
                primaryColor = slot.accentColor,
                secondaryColor = primaryColor,
                isHazardCue = false,
            )
        } else {
            null
        }
    }

    fun activeReactionCount(): Int {
        var count = 0
        for (i in reactionPool.indices) {
            if (reactionPool[i].active) count++
        }
        return count
    }

    fun activeReactionIntensity(): Float {
        var maxAlpha = 0f
        for (i in reactionPool.indices) {
            val slot = reactionPool[i]
            if (slot.active) {
                val envelope = kotlin.math.sin(slot.progress() * kotlin.math.PI.toFloat()).coerceIn(0f, 1f)
                maxAlpha = max(maxAlpha, slot.intensity * envelope)
            }
        }
        return maxAlpha
    }

    fun activeReactionColor(): Color {
        var bestIntensity = -1f
        var bestColor = profile.combatReactive.accentColor
        for (i in reactionPool.indices) {
            val slot = reactionPool[i]
            if (slot.active && slot.intensity > bestIntensity) {
                bestIntensity = slot.intensity
                bestColor = slot.accentColor
            }
        }
        return bestColor
    }

    fun forEachActiveReaction(block: (ActiveEnvReactionSlot) -> Unit) {
        for (i in reactionPool.indices) {
            val slot = reactionPool[i]
            if (slot.active) block(slot)
        }
    }

    fun maxAmbientParticlesBudget(): Int =
        min(profile.ambient.maxParticles, MAX_AMBIENT_PARTICLES)

    private fun acquireReactionSlot(): ActiveEnvReactionSlot {
        for (i in reactionPool.indices) {
            if (!reactionPool[i].active) return reactionPool[i]
        }
        val reused = reactionPool[nextPoolIndex % reactionPool.size]
        nextPoolIndex = (nextPoolIndex + 1) % reactionPool.size
        poolReuseCount++
        return reused
    }

    private fun mapVfxKindToTrigger(kind: VfxKind, isCrit: Boolean): CombatReactionTrigger = when (kind) {
        VfxKind.ULTIMATE -> CombatReactionTrigger.ULTIMATE
        VfxKind.ZORD_PHYSICAL, VfxKind.ZORD_BEAM, VfxKind.ZORD_FINISHER -> CombatReactionTrigger.ZORD_ATTACK
        VfxKind.MODE_CHANGE -> CombatReactionTrigger.TRANSFORMATION
        VfxKind.BOSS_PHASE_SHIFT -> CombatReactionTrigger.BOSS_PHASE_SHIFT
        VfxKind.COMBO, VfxKind.GRID_POWER -> CombatReactionTrigger.EXPLOSION
        else -> if (isCrit) CombatReactionTrigger.EXPLOSION else CombatReactionTrigger.ATTACK_IMPACT
    }
}

// =============================================================================
// 2. SCRIPTED ENVIRONMENTAL DESTRUCTION RESOLVER (STRICTLY SCRIPTED ONLY)
// =============================================================================

sealed interface DestructionAttemptResult {
    data class Transitioned(
        val updatedState: LivingEnvironmentRuntimeState,
        val objectId: String,
        val previousState: DestructionState,
        val newState: DestructionState,
        val disabledHazardIds: List<String>,
        val vfxCue: EnvVfxDispatchCue,
        val logMessage: String,
    ) : DestructionAttemptResult

    data class Rejected(
        val reason: String,
    ) : DestructionAttemptResult
}

object ScriptedDestructionResolver {

    /**
     * Evaluates a destruction attempt against strict authorization rules.
     * [DestructionTriggerSource.ORDINARY_ATTACK] is ALWAYS rejected — ordinary attacks
     * must never automatically destroy scenery.
     */
    fun attemptDestruction(
        runtimeState: LivingEnvironmentRuntimeState,
        objectId: String,
        source: DestructionTriggerSource,
        attackOrEventId: String = "",
        abilityName: String = "",
        stepsToAdvance: Int = 1,
        forceTargetState: DestructionState? = null,
        roomBlueprint: GridDungeonRoomEnvironmentBlueprint? = null,
    ): DestructionAttemptResult {
        if (source == DestructionTriggerSource.ORDINARY_ATTACK) {
            return DestructionAttemptResult.Rejected("Ordinary attacks cannot destroy environmental scenery.")
        }

        val def = LivingEnvironmentProfileRegistry.resolveObjectDef(runtimeState.environmentId, objectId, roomBlueprint)
            ?: return DestructionAttemptResult.Rejected("Environmental object '$objectId' not found.")
        val rule = def.destructionRule
            ?: return DestructionAttemptResult.Rejected("Object '${def.displayName}' is not destructible.")
        if (!rule.enabled) {
            return DestructionAttemptResult.Rejected("Destruction is disabled for '${def.displayName}'.")
        }

        val currentObj = runtimeState.objectById(objectId)
            ?: return DestructionAttemptResult.Rejected("Runtime state missing for '$objectId'.")
        if (currentObj.destructionState == DestructionState.DESTROYED) {
            return DestructionAttemptResult.Rejected("'${def.displayName}' is already DESTROYED.")
        }

        val isAuthorized = when (source) {
            DestructionTriggerSource.ORDINARY_ATTACK -> false
            DestructionTriggerSource.SCRIPTED_ATTACK -> {
                val idMatch = attackOrEventId.isNotBlank() && attackOrEventId in rule.authorizedAttackIds
                val lowerAbility = abilityName.lowercase()
                val kwMatch = lowerAbility.isNotBlank() &&
                    rule.authorizedAbilityKeywords.any { kw -> kw.isNotBlank() && lowerAbility.contains(kw.lowercase()) }
                idMatch || kwMatch
            }
            DestructionTriggerSource.AUTHORIZED_INTERACTION -> {
                attackOrEventId.isNotBlank() &&
                    (attackOrEventId in rule.authorizedInteractionIds || attackOrEventId == def.interactionId)
            }
            DestructionTriggerSource.SCRIPTED_ENCOUNTER_EVENT -> {
                attackOrEventId.isNotBlank() && attackOrEventId in rule.authorizedScriptedEventIds
            }
        }

        if (!isAuthorized) {
            return DestructionAttemptResult.Rejected(
                "Unauthorized destruction trigger '$attackOrEventId' for '${def.displayName}'.",
            )
        }

        val prevState = currentObj.destructionState
        val nextState = forceTargetState ?: run {
            var s = prevState
            repeat(stepsToAdvance.coerceIn(1, 3)) { s = s.nextStage() }
            s
        }

        val updatedObjects = runtimeState.objects.map { obj ->
            if (obj.defId == objectId) {
                obj.copy(
                    destructionState = nextState,
                    isSecurityFieldActive = if (nextState == DestructionState.DESTROYED) false else obj.isSecurityFieldActive,
                )
            } else {
                obj
            }
        }

        // Disable any hazard whose counterplay is destroying this object
        val disabledHazardIds = mutableListOf<String>()
        val updatedHazards = if (nextState == DestructionState.DESTROYED) {
            runtimeState.hazards.map { hz ->
                val hDef = LivingEnvironmentProfileRegistry.resolveHazardDef(runtimeState.environmentId, hz.defId, roomBlueprint)
                if (hDef?.counterplay?.disableWhenObjectDestroyedId == objectId && !hz.isDisabledByCounterplay) {
                    disabledHazardIds.add(hz.defId)
                    hz.copy(isDisabledByCounterplay = true, isWarningActive = false, isTriggeredThisTurn = false)
                } else {
                    hz
                }
            }
        } else {
            runtimeState.hazards
        }

        val cue = EnvVfxDispatchCue(
            cueId = LivingEnvironmentController.nextCueId(),
            effectId = if (nextState == DestructionState.DESTROYED) rule.destroyedVfxEffectId else rule.transitionVfxEffectId,
            anchorKey = "env_$objectId",
            targetIds = listOf("env_$objectId"),
            primaryColor = def.accentColor,
            secondaryColor = Color(0xFFFFB74D),
            isHazardCue = false,
        )

        val logMsg = when (nextState) {
            DestructionState.DESTROYED -> "${def.displayName} collapsed (DESTROYED)!"
            else -> "${def.displayName} structural state -> ${nextState.label}."
        }

        val updatedCompletedEvents = if (source == DestructionTriggerSource.SCRIPTED_ENCOUNTER_EVENT && attackOrEventId.isNotBlank()) {
            runtimeState.completedScriptedEvents + attackOrEventId
        } else {
            runtimeState.completedScriptedEvents
        }

        val updatedRuntime = runtimeState.copy(
            objects = updatedObjects,
            hazards = updatedHazards,
            lastEnvironmentalLog = logMsg,
            pendingEnvironmentalVfxCue = cue,
            completedScriptedEvents = updatedCompletedEvents,
        )

        return DestructionAttemptResult.Transitioned(
            updatedState = updatedRuntime,
            objectId = objectId,
            previousState = prevState,
            newState = nextState,
            disabledHazardIds = disabledHazardIds,
            vfxCue = cue,
            logMessage = logMsg,
        )
    }

    /**
     * Resets all encounter-scoped destructible objects back to [DestructionState.INTACT].
     */
    fun resetEncounterDestruction(
        runtimeState: LivingEnvironmentRuntimeState,
        roomBlueprint: GridDungeonRoomEnvironmentBlueprint? = null,
    ): LivingEnvironmentRuntimeState {
        val resetObjects = runtimeState.objects.map { obj ->
            val def = LivingEnvironmentProfileRegistry.resolveObjectDef(runtimeState.environmentId, obj.defId, roomBlueprint)
            if (def?.destructionRule?.resetOnEncounterEnd != false) {
                obj.copy(
                    destructionState = DestructionState.INTACT,
                    isActivated = false,
                    isSecurityFieldActive = false,
                )
            } else {
                obj
            }
        }
        return runtimeState.copy(
            objects = resetObjects,
            completedScriptedEvents = emptySet(),
            pendingEnvironmentalVfxCue = null,
        )
    }
}

// =============================================================================
// 3. INTERACTIVE ENVIRONMENTAL OBJECT RESOLVER (SEPARATE RANGER / ENEMY RULES)
// =============================================================================

data class InteractionEligibilityResult(
    val eligible: Boolean,
    val reason: String = "",
    val epCost: Int = 0,
    val consumesTurn: Boolean = true,
)

data class EnvInteractionResult(
    val executed: Boolean,
    val reason: String = "",
    val updatedRuntime: LivingEnvironmentRuntimeState,
    val updatedAllies: List<CombatUnit>,
    val updatedEnemies: List<CombatUnit>,
    val actorEpDelta: Int = 0,
    val consumesTurn: Boolean = false,
    val logMessage: String = "",
    val vfxCue: EnvVfxDispatchCue? = null,
)

object EnvInteractionResolver {

    fun isEligible(
        runtimeState: LivingEnvironmentRuntimeState,
        objectId: String,
        actorSide: EnvActorSide,
        actorEp: Int,
        trigger: EnvInteractionTrigger,
        isEnemyAiRequest: Boolean = false,
        roomBlueprint: GridDungeonRoomEnvironmentBlueprint? = null,
    ): InteractionEligibilityResult {
        val def = LivingEnvironmentProfileRegistry.resolveObjectDef(runtimeState.environmentId, objectId, roomBlueprint)
            ?: return InteractionEligibilityResult(false, "Environmental object not found.")
        if (!def.isInteractive) {
            return InteractionEligibilityResult(false, "'${def.displayName}' is not interactive.")
        }
        val state = runtimeState.objectById(objectId)
            ?: return InteractionEligibilityResult(false, "Object runtime state missing.")

        val rule = if (actorSide == EnvActorSide.RANGER) def.rangerRule else def.enemyRule
        if (!rule.allowed) {
            return InteractionEligibilityResult(false, "${actorSide.name} units cannot interact with '${def.displayName}'.")
        }
        if (actorSide == EnvActorSide.ENEMY && isEnemyAiRequest && !rule.enemyAiAuthorized) {
            return InteractionEligibilityResult(false, "Enemy AI is not authorized for '${def.displayName}'.")
        }
        if (trigger !in rule.allowedTriggers) {
            return InteractionEligibilityResult(false, "Trigger ${trigger.name} is not allowed on '${def.displayName}'.")
        }
        if (state.destructionState !in rule.requiredStates) {
            return InteractionEligibilityResult(false, "'${def.displayName}' is ${state.destructionState.label} and unavailable.")
        }

        val cooldown = if (actorSide == EnvActorSide.RANGER) state.rangerCooldownRemaining else state.enemyCooldownRemaining
        if (cooldown > 0) {
            return InteractionEligibilityResult(false, "'${def.displayName}' is on cooldown ($cooldown turns).")
        }
        val uses = if (actorSide == EnvActorSide.RANGER) state.rangerUsesRemaining else state.enemyUsesRemaining
        if (uses <= 0) {
            return InteractionEligibilityResult(false, "'${def.displayName}' has no remaining uses.")
        }
        if (actorEp < rule.epCost) {
            return InteractionEligibilityResult(false, "Requires ${rule.epCost} EP.")
        }

        return InteractionEligibilityResult(
            eligible = true,
            epCost = rule.epCost,
            consumesTurn = rule.consumesTurn,
        )
    }

    /**
     * Returns only objects currently eligible for a Ranger combat-action interaction
     * (used for contextual stage highlights; never a universal interaction button).
     */
    fun eligibleRangerObjects(
        runtimeState: LivingEnvironmentRuntimeState,
        actorEp: Int,
        roomBlueprint: GridDungeonRoomEnvironmentBlueprint? = null,
    ): List<LivingEnvObjectState> = runtimeState.objects.filter { obj ->
        isEligible(
            runtimeState = runtimeState,
            objectId = obj.defId,
            actorSide = EnvActorSide.RANGER,
            actorEp = actorEp,
            trigger = EnvInteractionTrigger.COMBAT_ACTION,
            isEnemyAiRequest = false,
            roomBlueprint = roomBlueprint,
        ).eligible
    }

    /**
     * Conservatively chooses at most one explicitly enemy-AI-authorized environmental object
     * for an enemy turn. Returns null if no authorized object is currently eligible.
     */
    fun selectAuthorizedEnemyAiInteraction(
        runtimeState: LivingEnvironmentRuntimeState,
        enemyUnit: CombatUnit,
        allies: List<CombatUnit>,
        enemies: List<CombatUnit>,
        roomBlueprint: GridDungeonRoomEnvironmentBlueprint? = null,
    ): String? {
        if (!enemyUnit.isAlive || allies.none { it.isAlive }) return null
        val candidates = runtimeState.objects.filter { obj ->
            val def = LivingEnvironmentProfileRegistry.resolveObjectDef(runtimeState.environmentId, obj.defId, roomBlueprint)
            def != null &&
                def.enemyRule.allowed &&
                def.enemyRule.enemyAiAuthorized &&
                isEligible(
                    runtimeState = runtimeState,
                    objectId = obj.defId,
                    actorSide = EnvActorSide.ENEMY,
                    actorEp = enemyUnit.ep,
                    trigger = EnvInteractionTrigger.COMBAT_ACTION,
                    isEnemyAiRequest = true,
                    roomBlueprint = roomBlueprint,
                ).eligible
        }
        if (candidates.isEmpty()) return null
        // Prefer activating security field or damaging/debuffing Rangers when HP is below 85% or round >= 2
        val preferTactical = runtimeState.activeEncounterTurn >= 2 ||
            enemies.any { it.isAlive && it.hp < (it.maxHp * 0.85f).roundToInt() }
        return if (preferTactical) candidates.first().defId else null
    }

    fun resolveInteraction(
        runtimeState: LivingEnvironmentRuntimeState,
        objectId: String,
        actorSide: EnvActorSide,
        actorName: String,
        actorEp: Int,
        trigger: EnvInteractionTrigger,
        isEnemyAiRequest: Boolean = false,
        allies: List<CombatUnit>,
        enemies: List<CombatUnit>,
        roomBlueprint: GridDungeonRoomEnvironmentBlueprint? = null,
    ): EnvInteractionResult {
        val check = isEligible(
            runtimeState = runtimeState,
            objectId = objectId,
            actorSide = actorSide,
            actorEp = actorEp,
            trigger = trigger,
            isEnemyAiRequest = isEnemyAiRequest,
            roomBlueprint = roomBlueprint,
        )
        if (!check.eligible) {
            return EnvInteractionResult(
                executed = false,
                reason = check.reason,
                updatedRuntime = runtimeState,
                updatedAllies = allies,
                updatedEnemies = enemies,
            )
        }

        val def = LivingEnvironmentProfileRegistry.resolveObjectDef(runtimeState.environmentId, objectId, roomBlueprint)!!
        val rule = if (actorSide == EnvActorSide.RANGER) def.rangerRule else def.enemyRule
        val outcome = (if (actorSide == EnvActorSide.RANGER) def.rangerOutcome else def.enemyOutcome)
            ?: return EnvInteractionResult(
                executed = false,
                reason = "No interaction outcome configured for ${actorSide.name}.",
                updatedRuntime = runtimeState,
                updatedAllies = allies,
                updatedEnemies = enemies,
            )

        var nextAllies = allies
        var nextEnemies = enemies
        var nextRuntime = runtimeState

        when (outcome.outcomeKind) {
            EnvOutcomeKind.SHIELD_ACTING_TEAM -> {
                if (actorSide == EnvActorSide.RANGER) {
                    nextAllies = nextAllies.map { u -> applyShieldOrStatus(u, outcome.magnitude, outcome.statusEffect, outcome.statusTurns) }
                } else {
                    nextEnemies = nextEnemies.map { u -> applyShieldOrStatus(u, outcome.magnitude, outcome.statusEffect, outcome.statusTurns) }
                }
            }
            EnvOutcomeKind.GRANT_ACTING_TEAM_EP -> {
                if (actorSide == EnvActorSide.RANGER) {
                    nextAllies = nextAllies.map { u ->
                        if (!u.isAlive) u else u.copy(ep = (u.ep + outcome.magnitude).coerceAtMost(u.maxEp))
                    }
                } else {
                    nextEnemies = nextEnemies.map { u ->
                        if (!u.isAlive) u else u.copy(ep = (u.ep + outcome.magnitude).coerceAtMost(u.maxEp))
                    }
                }
            }
            EnvOutcomeKind.DAMAGE_OPPOSING_TEAM -> {
                if (actorSide == EnvActorSide.RANGER) {
                    nextEnemies = nextEnemies.map { u -> applyEnvDamageAndStatus(u, outcome.magnitude, outcome.statusEffect, outcome.statusTurns) }
                } else {
                    nextAllies = nextAllies.map { u -> applyEnvDamageAndStatus(u, outcome.magnitude, outcome.statusEffect, outcome.statusTurns) }
                }
            }
            EnvOutcomeKind.APPLY_STATUS_OPPOSING_TEAM -> {
                if (actorSide == EnvActorSide.RANGER) {
                    nextEnemies = nextEnemies.map { u -> applyEnvDamageAndStatus(u, outcome.magnitude, outcome.statusEffect, outcome.statusTurns) }
                } else {
                    nextAllies = nextAllies.map { u -> applyEnvDamageAndStatus(u, outcome.magnitude, outcome.statusEffect, outcome.statusTurns) }
                }
                if (outcome.targetHazardId != null && actorSide == EnvActorSide.RANGER) {
                    nextRuntime = nextRuntime.copy(
                        hazards = nextRuntime.hazards.map { hz ->
                            if (hz.defId == outcome.targetHazardId) {
                                hz.copy(isDisabledByCounterplay = true, isWarningActive = false, isTriggeredThisTurn = false)
                            } else {
                                hz
                            }
                        },
                    )
                }
            }
            EnvOutcomeKind.DISABLE_HAZARD -> {
                val targetHz = outcome.targetHazardId
                nextRuntime = nextRuntime.copy(
                    hazards = nextRuntime.hazards.map { hz ->
                        if (targetHz == null || hz.defId == targetHz) {
                            hz.copy(isDisabledByCounterplay = true, isWarningActive = false, isTriggeredThisTurn = false)
                        } else {
                            hz
                        }
                    },
                )
            }
            EnvOutcomeKind.OVERLOAD_DETONATION -> {
                // Damages opposing team and triggers authorized scripted destruction on the explosive object itself
                if (actorSide == EnvActorSide.RANGER) {
                    nextEnemies = nextEnemies.map { u -> applyEnvDamageAndStatus(u, outcome.magnitude, outcome.statusEffect, outcome.statusTurns) }
                } else {
                    nextAllies = nextAllies.map { u -> applyEnvDamageAndStatus(u, outcome.magnitude, outcome.statusEffect, outcome.statusTurns) }
                }
                val destructTarget = outcome.targetDestructibleObjectId ?: def.id
                val destr = ScriptedDestructionResolver.attemptDestruction(
                    runtimeState = nextRuntime,
                    objectId = destructTarget,
                    source = DestructionTriggerSource.AUTHORIZED_INTERACTION,
                    attackOrEventId = def.interactionId,
                    forceTargetState = DestructionState.DESTROYED,
                    roomBlueprint = roomBlueprint,
                )
                if (destr is DestructionAttemptResult.Transitioned) {
                    nextRuntime = destr.updatedState
                }
            }
            EnvOutcomeKind.TOGGLE_SECURITY_FIELD -> {
                val currentObj = nextRuntime.objectById(objectId)
                val nextFieldActive = !(currentObj?.isSecurityFieldActive ?: false)
                nextRuntime = nextRuntime.copy(
                    objects = nextRuntime.objects.map { o ->
                        if (o.defId == objectId) o.copy(isSecurityFieldActive = nextFieldActive) else o
                    },
                )
                if (outcome.targetHazardId != null && actorSide == EnvActorSide.RANGER) {
                    nextRuntime = nextRuntime.copy(
                        hazards = nextRuntime.hazards.map { hz ->
                            if (hz.defId == outcome.targetHazardId) {
                                hz.copy(isDisabledByCounterplay = true, isWarningActive = false)
                            } else {
                                hz
                            }
                        },
                    )
                }
                if (outcome.magnitude > 0) {
                    if (actorSide == EnvActorSide.RANGER) {
                        nextAllies = nextAllies.map { u -> applyShieldOrStatus(u, outcome.magnitude, outcome.statusEffect, outcome.statusTurns) }
                    } else {
                        nextEnemies = nextEnemies.map { u -> applyShieldOrStatus(u, outcome.magnitude, outcome.statusEffect, outcome.statusTurns) }
                    }
                }
            }
            EnvOutcomeKind.ADVANCE_SCRIPTED_DESTRUCTION -> {
                val destructTarget = outcome.targetDestructibleObjectId ?: def.id
                val destr = ScriptedDestructionResolver.attemptDestruction(
                    runtimeState = nextRuntime,
                    objectId = destructTarget,
                    source = DestructionTriggerSource.AUTHORIZED_INTERACTION,
                    attackOrEventId = def.interactionId,
                    stepsToAdvance = 1,
                    roomBlueprint = roomBlueprint,
                )
                if (destr is DestructionAttemptResult.Transitioned) {
                    nextRuntime = destr.updatedState
                }
            }
        }

        val updatedObjects = nextRuntime.objects.map { obj ->
            if (obj.defId == objectId) {
                if (actorSide == EnvActorSide.RANGER) {
                    obj.copy(
                        isActivated = true,
                        rangerCooldownRemaining = rule.cooldownTurns,
                        rangerUsesRemaining = (obj.rangerUsesRemaining - 1).coerceAtLeast(0),
                    )
                } else {
                    obj.copy(
                        isActivated = true,
                        enemyCooldownRemaining = rule.cooldownTurns,
                        enemyUsesRemaining = (obj.enemyUsesRemaining - 1).coerceAtLeast(0),
                    )
                }
            } else {
                obj
            }
        }

        val targetIds = when (outcome.outcomeKind) {
            EnvOutcomeKind.DAMAGE_OPPOSING_TEAM, EnvOutcomeKind.APPLY_STATUS_OPPOSING_TEAM, EnvOutcomeKind.OVERLOAD_DETONATION ->
                (if (actorSide == EnvActorSide.RANGER) nextEnemies else nextAllies).filter { it.isAlive }.map { it.id }.take(3)
            EnvOutcomeKind.SHIELD_ACTING_TEAM, EnvOutcomeKind.GRANT_ACTING_TEAM_EP ->
                (if (actorSide == EnvActorSide.RANGER) nextAllies else nextEnemies).filter { it.isAlive }.map { it.id }.take(3)
            else -> listOf("env_$objectId")
        }.ifEmpty { listOf("env_$objectId") }

        val cue = EnvVfxDispatchCue(
            cueId = LivingEnvironmentController.nextCueId(),
            effectId = outcome.pixelVfxEffectId,
            anchorKey = "env_$objectId",
            targetIds = targetIds,
            primaryColor = def.accentColor,
            secondaryColor = Color(0xFFFFD54F),
            isHazardCue = false,
        )

        val logLine = if (outcome.summaryTemplate.contains("{actor}")) {
            outcome.summaryTemplate.replace("{actor}", actorName)
        } else {
            "$actorName activated ${def.displayName}: ${outcome.summaryTemplate}"
        }
        val finalRuntime = nextRuntime.copy(
            objects = updatedObjects,
            lastEnvironmentalLog = logLine,
            pendingEnvironmentalVfxCue = cue,
        )

        return EnvInteractionResult(
            executed = true,
            updatedRuntime = finalRuntime,
            updatedAllies = nextAllies,
            updatedEnemies = nextEnemies,
            actorEpDelta = -rule.epCost,
            consumesTurn = rule.consumesTurn,
            logMessage = logLine,
            vfxCue = cue,
        )
    }

    private fun applyShieldOrStatus(
        unit: CombatUnit,
        shieldHp: Int,
        status: StatusEffectType?,
        turns: Int,
    ): CombatUnit {
        if (!unit.isAlive) return unit
        var updated = unit.copy(barrierShieldHp = unit.barrierShieldHp + shieldHp.coerceAtLeast(0))
        if (status != null) {
            updated = appendOrRefreshStatus(updated, status, turns)
        }
        return updated
    }

    private fun applyEnvDamageAndStatus(
        unit: CombatUnit,
        damage: Int,
        status: StatusEffectType?,
        turns: Int,
    ): CombatUnit {
        if (!unit.isAlive) return unit
        var remainingDamage = damage.coerceAtLeast(0)
        var shield = unit.barrierShieldHp
        if (shield > 0 && remainingDamage > 0) {
            val absorbed = min(shield, remainingDamage)
            shield -= absorbed
            remainingDamage -= absorbed
        }
        val newHp = (unit.hp - remainingDamage).coerceAtLeast(1) // Env effects soften/chip without unfair hidden one-shots unless low
        var updated = unit.copy(hp = if (unit.hp <= remainingDamage) 0 else newHp, barrierShieldHp = shield)
        if (updated.isAlive && status != null) {
            updated = appendOrRefreshStatus(updated, status, turns)
        }
        return updated
    }
}

// =============================================================================
// 4. TACTICAL ENVIRONMENTAL HAZARD RESOLVER
// =============================================================================

data class EnvHazardTurnResult(
    val updatedRuntime: LivingEnvironmentRuntimeState,
    val updatedAllies: List<CombatUnit>,
    val updatedEnemies: List<CombatUnit>,
    val triggeredHazardIds: List<String>,
    val warningHazardIds: List<String>,
    val logs: List<String>,
    val vfxCues: List<EnvVfxDispatchCue>,
)

object EnvHazardResolver {

    /**
     * Advances turn-based cooldowns, updates hazard warnings, and resolves active hazards cleanly
     * with lane scoping, team eligibility, counterplay mitigation, and existing difficulty scaling.
     */
    fun advanceTurnAndResolveHazards(
        runtimeState: LivingEnvironmentRuntimeState,
        turnNumber: Int,
        allies: List<CombatUnit>,
        enemies: List<CombatUnit>,
        storyDifficulty: StoryDifficulty = StoryDifficulty.NORMAL,
        isGridDungeonChallengeMode: Boolean = false,
        inZordPhase: Boolean = false,
        triggeredEventTags: Set<String> = emptySet(),
        roomBlueprint: GridDungeonRoomEnvironmentBlueprint? = null,
    ): EnvHazardTurnResult {
        // 1. Tick interactive object cooldowns once per round
        val tickedObjects = runtimeState.objects.map { obj ->
            obj.copy(
                rangerCooldownRemaining = (obj.rangerCooldownRemaining - 1).coerceAtLeast(0),
                enemyCooldownRemaining = (obj.enemyCooldownRemaining - 1).coerceAtLeast(0),
            )
        }

        if (runtimeState.hazards.isEmpty()) {
            return EnvHazardTurnResult(
                updatedRuntime = runtimeState.copy(objects = tickedObjects, activeEncounterTurn = turnNumber),
                updatedAllies = allies,
                updatedEnemies = enemies,
                triggeredHazardIds = emptyList(),
                warningHazardIds = emptyList(),
                logs = emptyList(),
                vfxCues = emptyList(),
            )
        }

        var nextAllies = allies
        var nextEnemies = enemies
        val triggeredIds = mutableListOf<String>()
        val warningIds = mutableListOf<String>()
        val logs = mutableListOf<String>()
        val cues = mutableListOf<EnvVfxDispatchCue>()

        val updatedHazards = runtimeState.hazards.map { hz ->
            val def = LivingEnvironmentProfileRegistry.resolveHazardDef(runtimeState.environmentId, hz.defId, roomBlueprint)
                ?: return@map hz.copy(isTriggeredThisTurn = false)

            if (hz.isDisabledByCounterplay) {
                return@map hz.copy(isWarningActive = false, isTriggeredThisTurn = false)
            }
            if (storyDifficulty == StoryDifficulty.NORMAL && !isGridDungeonChallengeMode && !def.difficultyConfig.enabledOnStoryNormal) {
                return@map hz.copy(isWarningActive = false, isTriggeredThisTurn = false)
            }

            if (hz.cooldownRemaining > 0) {
                return@map hz.copy(
                    cooldownRemaining = (hz.cooldownRemaining - 1).coerceAtLeast(0),
                    isWarningActive = false,
                    isTriggeredThisTurn = false,
                )
            }

            var shouldTrigger = false
            var nextWarning = false
            var nextTurnsUntil = hz.turnsUntilActivation

            when (def.activationMode) {
                HazardActivationMode.SCHEDULED -> {
                    val remaining = (hz.turnsUntilActivation - 1).coerceAtLeast(0)
                    if (remaining <= 0) {
                        shouldTrigger = true
                        nextWarning = false
                        nextTurnsUntil = def.cycleTurns
                    } else {
                        nextWarning = remaining <= def.warningLeadTurns
                        nextTurnsUntil = remaining
                    }
                }
                HazardActivationMode.PASSIVE -> {
                    val remaining = (hz.turnsUntilActivation - 1).coerceAtLeast(0)
                    if (remaining <= 0) {
                        shouldTrigger = true
                        nextTurnsUntil = def.cycleTurns.coerceAtLeast(1)
                        nextWarning = nextTurnsUntil <= def.warningLeadTurns
                    } else {
                        nextTurnsUntil = remaining
                        nextWarning = remaining <= def.warningLeadTurns
                    }
                }
                HazardActivationMode.TRIGGERED -> {
                    val tagMatched = def.triggerEventTag != null && def.triggerEventTag in triggeredEventTags
                    if (hz.isWarningActive) {
                        shouldTrigger = true
                        nextWarning = false
                        nextTurnsUntil = 0
                    } else if (tagMatched) {
                        nextWarning = true
                        nextTurnsUntil = 1
                    }
                }
            }

            if (nextWarning) {
                warningIds.add(def.id)
                logs.add("WARNING: ${def.displayName} charging on lanes ${def.affectedLanes.sorted().joinToString("/")} (${def.counterplay.counterplayHint}).")
            }

            if (shouldTrigger) {
                triggeredIds.add(def.id)
                val diffMult = def.difficultyConfig.resolveMultiplier(storyDifficulty, isGridDungeonChallengeMode)
                val scaledDamage = (def.baseDamage * diffMult).roundToInt()
                val affectedTargetIds = mutableListOf<String>()

                if (def.teamEligibility == HazardTeamEligibility.ALLIES_ONLY || def.teamEligibility == HazardTeamEligibility.BOTH_TEAMS) {
                    nextAllies = nextAllies.map { u ->
                        if (u.isAlive && isUnitInAffectedLanes(u, def.affectedLanes, inZordPhase)) {
                            affectedTargetIds.add(u.id)
                            applyHazardToUnit(u, scaledDamage, def)
                        } else {
                            u
                        }
                    }
                }
                if (def.teamEligibility == HazardTeamEligibility.ENEMIES_ONLY || def.teamEligibility == HazardTeamEligibility.BOTH_TEAMS) {
                    nextEnemies = nextEnemies.map { u ->
                        if (u.isAlive && isUnitInAffectedLanes(u, def.affectedLanes, inZordPhase)) {
                            affectedTargetIds.add(u.id)
                            applyHazardToUnit(u, scaledDamage, def)
                        } else {
                            u
                        }
                    }
                }

                if (affectedTargetIds.isNotEmpty()) {
                    cues.add(
                        EnvVfxDispatchCue(
                            cueId = LivingEnvironmentController.nextCueId(),
                            effectId = def.pixelVfxEffectId,
                            anchorKey = affectedTargetIds.first(),
                            targetIds = affectedTargetIds.take(4),
                            primaryColor = def.warningColor,
                            secondaryColor = Color(0xFFFFF59D),
                            isHazardCue = true,
                        ),
                    )
                    logs.add("HAZARD: ${def.displayName} struck ${affectedTargetIds.size} unit(s)!")
                }

                hz.copy(
                    isWarningActive = false,
                    isTriggeredThisTurn = true,
                    turnsUntilActivation = nextTurnsUntil,
                    cooldownRemaining = def.cooldownTurns,
                )
            } else {
                hz.copy(
                    isWarningActive = nextWarning,
                    isTriggeredThisTurn = false,
                    turnsUntilActivation = nextTurnsUntil,
                )
            }
        }

        val updatedRuntime = runtimeState.copy(
            objects = tickedObjects,
            hazards = updatedHazards,
            activeEncounterTurn = turnNumber,
            lastEnvironmentalLog = logs.lastOrNull() ?: runtimeState.lastEnvironmentalLog,
            pendingEnvironmentalVfxCue = cues.firstOrNull() ?: runtimeState.pendingEnvironmentalVfxCue,
        )

        return EnvHazardTurnResult(
            updatedRuntime = updatedRuntime,
            updatedAllies = nextAllies,
            updatedEnemies = nextEnemies,
            triggeredHazardIds = triggeredIds,
            warningHazardIds = warningIds,
            logs = logs,
            vfxCues = cues,
        )
    }

    private fun isUnitInAffectedLanes(
        unit: CombatUnit,
        affectedLanes: Set<Int>,
        inZordPhase: Boolean,
    ): Boolean {
        if (inZordPhase || unit.isZord || unit.isMegazord || unit.isGiant) return affectedLanes.isNotEmpty()
        return TacticalGridEngine.laneRow(unit.gridSlot) in affectedLanes
    }

    private fun applyHazardToUnit(
        unit: CombatUnit,
        scaledDamage: Int,
        def: EnvHazardDef,
    ): CombatUnit {
        if (!unit.isAlly && unit.isBossInvulnerable) return unit
        val mitigatedStatus = def.counterplay.mitigatedByStatus
        val hasMitigation = mitigatedStatus != null &&
            (unit.statuses.any { it.type == mitigatedStatus } || (mitigatedStatus == StatusEffectType.SHIELD && unit.barrierShieldHp > 0))
        val finalDamage = if (hasMitigation) {
            (scaledDamage * def.counterplay.mitigationMultiplier).roundToInt()
        } else {
            scaledDamage
        }

        var rem = finalDamage.coerceAtLeast(0)
        var shield = unit.barrierShieldHp
        if (shield > 0 && rem > 0) {
            val absorbed = min(shield, rem)
            shield -= absorbed
            rem -= absorbed
        }
        val newHp = (unit.hp - rem).coerceAtLeast(0)
        var updated = unit.copy(hp = newHp, barrierShieldHp = shield)
        if (updated.isAlive && def.statusEffect != null && !hasMitigation) {
            updated = appendOrRefreshStatus(updated, def.statusEffect, def.statusTurns)
        }
        return updated
    }
}

private fun appendOrRefreshStatus(
    unit: CombatUnit,
    status: StatusEffectType,
    turns: Int,
): CombatUnit {
    val existing = unit.statuses.firstOrNull { it.type == status }
    val nextStatuses = if (existing != null) {
        unit.statuses.map { st ->
            if (st.type == status) st.copy(turnsRemaining = max(st.turnsRemaining, turns)) else st
        }
    } else {
        unit.statuses + ActiveStatus(type = status, turnsRemaining = turns)
    }
    return unit.copy(statuses = nextStatuses)
}
