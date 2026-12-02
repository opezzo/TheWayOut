package com.example.ui.hd2d.anim

import com.example.combat.CombatUnit
import com.example.model.GameCatalog
import com.example.model.OpponentTier
import com.example.model.StatusEffectType
import com.example.ui.hd2d.ApprovedRangerArtworkRegistry
import com.example.ui.hd2d.Hd2dRangerAnimPose
import com.example.ui.hd2d.OverhaulPipelineCatalog
import com.example.ui.hd2d.RangerAnimCategory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Workstream A — Complete 12-State Character Animation System for Ranger Saga.
 *
 * Replaces static single-pose idles and abrupt linear attack snaps with a unified,
 * phase-coherent state machine across Rangers, Alternate Suits, Villains, Generals,
 * Bosses, Zords, and Megazords.
 */
enum class CharacterCombatAnimState(
    val displayName: String,
    val isIdleFamily: Boolean,
    val isAttackFamily: Boolean,
    val isReactiveFamily: Boolean,
) {
    /** Used in menus, roster previews, sanctuary, and non-combat scenes. */
    NEUTRAL_IDLE("Neutral Idle", isIdleFamily = true, isAttackFamily = false, isReactiveFamily = false),

    /** Primary battle idle with fighting stance, rhythmic weight shifts, and idle variation. */
    COMBAT_READY_IDLE("Combat-Ready Idle", isIdleFamily = true, isAttackFamily = false, isReactiveFamily = false),

    /** Preparation, backward weight transfer, weapon draw/raise, and barrel charge. */
    ATTACK_ANTICIPATION("Attack Anticipation", isIdleFamily = false, isAttackFamily = true, isReactiveFamily = false),

    /** Full attack execution, forward drive, weapon contact/muzzle flash, and impact sync. */
    ATTACK_EXECUTION_IMPACT("Attack Execution & Impact", isIdleFamily = false, isAttackFamily = true, isReactiveFamily = false),

    /** Post-impact physical momentum continuation so attacks never snap abruptly back to idle. */
    FOLLOW_THROUGH("Follow-Through", isIdleFamily = false, isAttackFamily = true, isReactiveFamily = false),

    /** Natural balance recovery and smooth transition back into [COMBAT_READY_IDLE]. */
    RECOVERY_TRANSITION("Recovery & Transition", isIdleFamily = false, isAttackFamily = true, isReactiveFamily = false),

    /** Multi-stage damage flinch, hit-stop recoil, and posture recovery. */
    DAMAGE_REACTION("Damage Reaction", isIdleFamily = false, isAttackFamily = false, isReactiveFamily = true),

    /** Braced defensive guard/parry posture when an incoming hit is shielded or parried. */
    BLOCK_PARRY_REACTION("Blocking & Parrying", isIdleFamily = false, isAttackFamily = false, isReactiveFamily = true),

    /** Quick lateral sidestep / back-hop evasion when an attack misses or is dodged. */
    DODGE_EVASION_REACTION("Dodging & Evasion", isIdleFamily = false, isAttackFamily = false, isReactiveFamily = true),

    /** Elevated signature or ultimate ability choreography. */
    SPECIAL_ULTIMATE_EXECUTION("Special & Ultimate Attack", isIdleFamily = false, isAttackFamily = true, isReactiveFamily = false),

    /** Post-battle celebration flourish and signature victory hold. */
    VICTORY_STATE("Victory", isIdleFamily = false, isAttackFamily = false, isReactiveFamily = false),

    /** Staggered collapse/kneel on unit defeat. */
    DEFEAT_STATE("Defeat", isIdleFamily = false, isAttackFamily = false, isReactiveFamily = false),
}

/**
 * Workstream A.1 — Formal audit classification for character animations.
 */
enum class AnimationAuditClassification {
    KEEP,
    IMPROVE,
    REPLACE,
    MISSING,
}

/**
 * Workstream A.3 — Entity anatomical & motion archetype determining cadence, weight,
 * and secondary animation behavior (weapons, armor, capes, mechanical servos, tails/wings).
 */
enum class CharacterMotionArchetype {
    HUMANOID_RANGER,
    ROBOTIC_ENEMY,
    ORGANIC_MONSTER,
    ARMORED_MARTIAL_GENERAL,
    COLOSSAL_ZORD_MECHA,
    COLOSSAL_GIANT_KAIJU,
}

/**
 * Evaluated kinematic & secondary-animation pose sample for a character at a given instant.
 * Grounds foot placement while providing smooth whole-body and secondary sub-part offsets.
 */
data class CharacterKinematicPoseSample(
    val state: CharacterCombatAnimState,
    val archetype: CharacterMotionArchetype,
    /** Normalized progress [0f..1f] within the current state or attack timeline. */
    val stateProgress: Float,
    /** Horizontal displacement in logical pixels (positive = toward opponent). */
    val bodyShiftXPx: Float,
    /** Vertical displacement in logical pixels (negative = upward leap/rise). */
    val bodyShiftYPx: Float,
    /** Forward/backward torso tilt in degrees around the grounded foot pivot. */
    val torsoTiltDeg: Float,
    /** Horizontal squash/stretch multiplier around the grounded foot pivot. */
    val scaleX: Float,
    /** Vertical squash/stretch multiplier around the grounded foot pivot. */
    val scaleY: Float,
    /** Secondary weapon carriage / swing offset in degrees. */
    val secondaryWeaponAngleDeg: Float,
    /** Secondary cape / cloth / wing / tail lag displacement in logical pixels. */
    val secondaryAppendageLagPx: Float,
    /** Secondary mechanical piston / shoulder armor / thruster pulse [0f..1f]. */
    val secondaryMechanicalPulse: Float,
    /** Non-linear sprite-sheet frame phase [0f..1f] honoring anticipation -> impact -> follow-through. */
    val mappedSheetPhase: Float,
    /** Whether an occasional idle variation flourish is active on this cycle. */
    val isIdleVariationActive: Boolean = false,
)

data class CharacterAnimationAuditEntry(
    val entityId: String,
    val entityName: String,
    val entityCategory: String,
    val archetype: CharacterMotionArchetype,
    val hasMultiFrameHdSheet: Boolean,
    val classification: AnimationAuditClassification,
    val supportedStates: Set<CharacterCombatAnimState>,
)

object CharacterAnimationStateMachine {

    // Normalized attack timeline phase boundaries (Workstream A.2 & C.4)
    const val ANTICIPATION_END = 0.20f
    const val EXECUTION_IMPACT_END = 0.54f
    const val FOLLOW_THROUGH_END = 0.78f

    /**
     * Resolves the anatomical motion archetype for any unit ID / combat entity.
     */
    fun resolveMotionArchetype(
        unitId: String,
        isAlly: Boolean,
        isZord: Boolean = false,
        isGiant: Boolean = false,
        enemyTier: OpponentTier? = null,
    ): CharacterMotionArchetype {
        if (isAlly && isZord) return CharacterMotionArchetype.COLOSSAL_ZORD_MECHA
        if (isAlly) return CharacterMotionArchetype.HUMANOID_RANGER
        if (isGiant || isZord || enemyTier == OpponentTier.GIANT_BOSS) {
            return CharacterMotionArchetype.COLOSSAL_GIANT_KAIJU
        }
        val lower = unitId.lowercase()
        return when {
            lower.contains("cog") || lower.contains("krybot") || lower.contains("robo") ||
                lower.contains("cyclobot") || lower.contains("quantron") || lower.contains("klank") ||
                lower.contains("sprocket") || lower.contains("gasket") || lower.contains("mondo") ||
                lower.contains("machina") || lower.contains("archerina") || lower.contains("drone") ||
                lower.contains("blue_head") || lower.contains("orange_head") || lower.contains("sentry") ->
                CharacterMotionArchetype.ROBOTIC_ENEMY

            enemyTier == OpponentTier.BOSS || enemyTier == OpponentTier.MAJOR ||
                lower.contains("goldar") || lower.contains("zedd") || lower.contains("drakkon") ||
                lower.contains("zeltrax") || lower.contains("koragg") || lower.contains("grumm") ||
                lower.contains("astronema") || lower.contains("ecliptor") || lower.contains("scorpina") ||
                lower.contains("rito") || lower.contains("villamax") ->
                CharacterMotionArchetype.ARMORED_MARTIAL_GENERAL

            else -> CharacterMotionArchetype.ORGANIC_MONSTER
        }
    }

    /**
     * Resolves the authoritative [CharacterCombatAnimState] from combat context.
     */
    fun resolveState(
        inCombatScene: Boolean,
        isAlive: Boolean = true,
        isVictory: Boolean = false,
        isAttacking: Boolean = false,
        isSpecialOrUltimate: Boolean = false,
        isHit: Boolean = false,
        isBlockingOrParrying: Boolean = false,
        isDodgingOrEvading: Boolean = false,
        attackProgress: Float = 0f,
    ): CharacterCombatAnimState {
        if (!isAlive) return CharacterCombatAnimState.DEFEAT_STATE
        if (isVictory) return CharacterCombatAnimState.VICTORY_STATE
        if (isDodgingOrEvading) return CharacterCombatAnimState.DODGE_EVASION_REACTION
        if (isBlockingOrParrying) return CharacterCombatAnimState.BLOCK_PARRY_REACTION
        if (isHit) return CharacterCombatAnimState.DAMAGE_REACTION
        if (isAttacking) {
            val p = attackProgress.coerceIn(0f, 1f)
            return when {
                p < ANTICIPATION_END -> CharacterCombatAnimState.ATTACK_ANTICIPATION
                p < EXECUTION_IMPACT_END -> if (isSpecialOrUltimate) {
                    CharacterCombatAnimState.SPECIAL_ULTIMATE_EXECUTION
                } else {
                    CharacterCombatAnimState.ATTACK_EXECUTION_IMPACT
                }
                p < FOLLOW_THROUGH_END -> CharacterCombatAnimState.FOLLOW_THROUGH
                else -> CharacterCombatAnimState.RECOVERY_TRANSITION
            }
        }
        return if (inCombatScene) {
            CharacterCombatAnimState.COMBAT_READY_IDLE
        } else {
            CharacterCombatAnimState.NEUTRAL_IDLE
        }
    }

    /**
     * Evaluates a smooth, grounded [CharacterKinematicPoseSample] for any combat or non-combat frame.
     */
    fun evaluatePoseSample(
        state: CharacterCombatAnimState,
        archetype: CharacterMotionArchetype,
        idleWave: Float,
        attackProgress: Float = 0f,
        cycleCount: Int = 0,
        activeStatuses: List<StatusEffectType> = emptyList(),
    ): CharacterKinematicPoseSample {
        val isAsleep = StatusEffectType.SLEEP in activeStatuses
        val isFrozen = StatusEffectType.COMBAT_LOCKDOWN in activeStatuses
        val isStunned = StatusEffectType.STUN in activeStatuses
        val directionSign = if (archetype == CharacterMotionArchetype.HUMANOID_RANGER ||
            archetype == CharacterMotionArchetype.COLOSSAL_ZORD_MECHA
        ) 1f else -1f

        val waveRad = (idleWave * 2f * PI).toFloat()
        val sinWave = sin(waveRad)
        val cosWave = cos(waveRad)

        return when (state) {
            CharacterCombatAnimState.NEUTRAL_IDLE -> {
                // Calm, relaxed non-combat breathing & subtle head/shoulder sway
                val breath = sinWave * 1.4f
                CharacterKinematicPoseSample(
                    state = state,
                    archetype = archetype,
                    stateProgress = idleWave.coerceIn(0f, 1f),
                    bodyShiftXPx = cosWave * 0.6f,
                    bodyShiftYPx = -breath * 0.55f,
                    torsoTiltDeg = sinWave * 0.9f,
                    scaleX = 1f - breath * 0.006f,
                    scaleY = 1f + breath * 0.009f,
                    secondaryWeaponAngleDeg = sinWave * 1.6f,
                    secondaryAppendageLagPx = cosWave * 1.8f,
                    secondaryMechanicalPulse = 0.35f + 0.25f * sinWave,
                    mappedSheetPhase = idleWave.coerceIn(0f, 1f),
                )
            }

            CharacterCombatAnimState.COMBAT_READY_IDLE -> {
                if (isFrozen) {
                    // Encased in frost: rigid stance with subtle high-frequency shiver
                    val shiver = sin(waveRad * 4f) * 0.8f
                    return CharacterKinematicPoseSample(
                        state = state,
                        archetype = archetype,
                        stateProgress = idleWave,
                        bodyShiftXPx = shiver,
                        bodyShiftYPx = 0f,
                        torsoTiltDeg = 1.5f * directionSign,
                        scaleX = 1f,
                        scaleY = 0.99f,
                        secondaryWeaponAngleDeg = 0f,
                        secondaryAppendageLagPx = 0f,
                        secondaryMechanicalPulse = 0.1f,
                        mappedSheetPhase = 0.15f,
                    )
                }
                if (isAsleep) {
                    // Drowsy slouched breathing motion
                    val slowBreath = sin(waveRad)
                    return CharacterKinematicPoseSample(
                        state = state,
                        archetype = archetype,
                        stateProgress = idleWave,
                        bodyShiftXPx = -1.5f * directionSign,
                        bodyShiftYPx = 2.2f + slowBreath * 1.4f,
                        torsoTiltDeg = (4.8f + slowBreath * 1.6f) * directionSign,
                        scaleX = 1.01f - slowBreath * 0.012f,
                        scaleY = 0.96f + slowBreath * 0.016f,
                        secondaryWeaponAngleDeg = -8f * directionSign,
                        secondaryAppendageLagPx = slowBreath * 1.2f,
                        secondaryMechanicalPulse = 0.18f,
                        mappedSheetPhase = (idleWave * 0.5f).coerceIn(0f, 1f),
                    )
                }
                val isVariation = (cycleCount % 3 == 2) && !isStunned
                val variationBoost = if (isVariation) 1.35f else 1f
                when (archetype) {
                    CharacterMotionArchetype.ROBOTIC_ENEMY -> {
                        // Quantized servo cadence & piston hum
                        val stepSin = (sin(waveRad * 2f) * 3f).toInt() / 3f
                        CharacterKinematicPoseSample(
                            state = state,
                            archetype = archetype,
                            stateProgress = idleWave,
                            bodyShiftXPx = stepSin * 1.4f * directionSign,
                            bodyShiftYPx = -kotlin.math.abs(stepSin) * 2.0f,
                            torsoTiltDeg = (1.8f + stepSin * 1.5f) * directionSign,
                            scaleX = 1f + stepSin * 0.010f,
                            scaleY = 1f - stepSin * 0.010f,
                            secondaryWeaponAngleDeg = stepSin * 3.5f,
                            secondaryAppendageLagPx = stepSin * 2.0f,
                            secondaryMechanicalPulse = 0.55f + 0.45f * kotlin.math.abs(stepSin),
                            mappedSheetPhase = idleWave.coerceIn(0f, 1f),
                            isIdleVariationActive = isVariation,
                        )
                    }
                    CharacterMotionArchetype.COLOSSAL_ZORD_MECHA,
                    CharacterMotionArchetype.COLOSSAL_GIANT_KAIJU -> {
                        // Heavy hydraulic breathing & reactor core thrum
                        CharacterKinematicPoseSample(
                            state = state,
                            archetype = archetype,
                            stateProgress = idleWave,
                            bodyShiftXPx = cosWave * 1.8f * directionSign,
                            bodyShiftYPx = -sinWave * 2.6f,
                            torsoTiltDeg = (1.6f + sinWave * 1.4f) * directionSign,
                            scaleX = 1f - sinWave * 0.012f,
                            scaleY = 1f + sinWave * 0.015f,
                            secondaryWeaponAngleDeg = sinWave * 2.8f,
                            secondaryAppendageLagPx = cosWave * 3.4f,
                            secondaryMechanicalPulse = 0.50f + 0.50f * sinWave,
                            mappedSheetPhase = idleWave.coerceIn(0f, 1f),
                            isIdleVariationActive = isVariation,
                        )
                    }
                    CharacterMotionArchetype.ORGANIC_MONSTER -> {
                        // Predatory forward-leaning heave & claw/tail sway
                        CharacterKinematicPoseSample(
                            state = state,
                            archetype = archetype,
                            stateProgress = idleWave,
                            bodyShiftXPx = (1.8f + sinWave * 2.2f * variationBoost) * directionSign,
                            bodyShiftYPx = -kotlin.math.abs(cosWave) * 2.8f,
                            torsoTiltDeg = (2.8f + sinWave * 2.4f * variationBoost) * directionSign,
                            scaleX = 1.01f - sinWave * 0.016f,
                            scaleY = 0.99f + sinWave * 0.018f,
                            secondaryWeaponAngleDeg = cosWave * 4.5f,
                            secondaryAppendageLagPx = sinWave * 4.0f,
                            secondaryMechanicalPulse = 0.40f + 0.30f * sinWave,
                            mappedSheetPhase = idleWave.coerceIn(0f, 1f),
                            isIdleVariationActive = isVariation,
                        )
                    }
                    else -> {
                        // Athletic martial fighting stance with weight transfer & weapon readiness
                        val sway = if (isStunned) sinWave * 3.8f else sinWave * 2.0f * variationBoost
                        CharacterKinematicPoseSample(
                            state = state,
                            archetype = archetype,
                            stateProgress = idleWave,
                            bodyShiftXPx = (1.2f + cosWave * 1.6f * variationBoost) * directionSign,
                            bodyShiftYPx = -kotlin.math.abs(sinWave) * 2.2f,
                            torsoTiltDeg = (2.0f + sway) * directionSign,
                            scaleX = 1f - sinWave * 0.012f,
                            scaleY = 1f + sinWave * 0.015f,
                            secondaryWeaponAngleDeg = (3.0f + cosWave * 3.2f * variationBoost) * directionSign,
                            secondaryAppendageLagPx = -sinWave * 3.2f,
                            secondaryMechanicalPulse = 0.45f + 0.35f * sinWave,
                            mappedSheetPhase = idleWave.coerceIn(0f, 1f),
                            isIdleVariationActive = isVariation,
                        )
                    }
                }
            }

            CharacterCombatAnimState.ATTACK_ANTICIPATION -> {
                val localP = (attackProgress / ANTICIPATION_END).coerceIn(0f, 1f)
                val ease = sin(localP * (PI / 2.0)).toFloat()
                CharacterKinematicPoseSample(
                    state = state,
                    archetype = archetype,
                    stateProgress = localP,
                    bodyShiftXPx = -10f * ease * directionSign,
                    bodyShiftYPx = 2.5f * ease,
                    torsoTiltDeg = -7.5f * ease * directionSign,
                    scaleX = 1f + 0.04f * ease,
                    scaleY = 1f - 0.045f * ease,
                    secondaryWeaponAngleDeg = -18f * ease * directionSign,
                    secondaryAppendageLagPx = 5f * ease * directionSign,
                    secondaryMechanicalPulse = 0.65f + 0.35f * ease,
                    mappedSheetPhase = (localP * 0.24f).coerceIn(0f, 0.24f),
                )
            }

            CharacterCombatAnimState.ATTACK_EXECUTION_IMPACT,
            CharacterCombatAnimState.SPECIAL_ULTIMATE_EXECUTION -> {
                val span = (EXECUTION_IMPACT_END - ANTICIPATION_END).coerceAtLeast(0.05f)
                val localP = ((attackProgress - ANTICIPATION_END) / span).coerceIn(0f, 1f)
                val drive = sin(localP * (PI / 2.0)).toFloat()
                val isSpecial = state == CharacterCombatAnimState.SPECIAL_ULTIMATE_EXECUTION
                val lungeDist = if (isSpecial) 26f else 20f
                CharacterKinematicPoseSample(
                    state = state,
                    archetype = archetype,
                    stateProgress = localP,
                    bodyShiftXPx = (-10f + (10f + lungeDist) * drive) * directionSign,
                    bodyShiftYPx = if (isSpecial) -5.5f * sin(localP * PI).toFloat() else -2.0f * drive,
                    torsoTiltDeg = (-7.5f + 16.5f * drive) * directionSign,
                    scaleX = 1.04f + 0.05f * sin(localP * PI).toFloat(),
                    scaleY = 0.96f + 0.05f * drive,
                    secondaryWeaponAngleDeg = (-18f + 36f * drive) * directionSign,
                    secondaryAppendageLagPx = -8.5f * drive * directionSign,
                    secondaryMechanicalPulse = 1.0f,
                    mappedSheetPhase = (0.24f + localP * 0.44f).coerceIn(0.24f, 0.68f),
                )
            }

            CharacterCombatAnimState.FOLLOW_THROUGH -> {
                val span = (FOLLOW_THROUGH_END - EXECUTION_IMPACT_END).coerceAtLeast(0.05f)
                val localP = ((attackProgress - EXECUTION_IMPACT_END) / span).coerceIn(0f, 1f)
                val settle = 1f - (localP * 0.42f)
                CharacterKinematicPoseSample(
                    state = state,
                    archetype = archetype,
                    stateProgress = localP,
                    bodyShiftXPx = 20f * settle * directionSign,
                    bodyShiftYPx = 1.6f * localP,
                    torsoTiltDeg = (9.0f - 3.5f * localP) * directionSign,
                    scaleX = 1.03f - 0.02f * localP,
                    scaleY = 0.98f + 0.01f * localP,
                    secondaryWeaponAngleDeg = (18f - 6f * localP) * directionSign,
                    secondaryAppendageLagPx = (-8.5f + 5.0f * localP) * directionSign,
                    secondaryMechanicalPulse = 0.85f - 0.25f * localP,
                    mappedSheetPhase = (0.68f + localP * 0.18f).coerceIn(0.68f, 0.86f),
                )
            }

            CharacterCombatAnimState.RECOVERY_TRANSITION -> {
                val span = (1f - FOLLOW_THROUGH_END).coerceAtLeast(0.05f)
                val localP = ((attackProgress - FOLLOW_THROUGH_END) / span).coerceIn(0f, 1f)
                val rem = 1f - sin(localP * (PI / 2.0)).toFloat()
                CharacterKinematicPoseSample(
                    state = state,
                    archetype = archetype,
                    stateProgress = localP,
                    bodyShiftXPx = 11.6f * rem * directionSign,
                    bodyShiftYPx = 1.6f * rem,
                    torsoTiltDeg = (2.0f + 3.5f * rem) * directionSign,
                    scaleX = 1f + 0.01f * rem,
                    scaleY = 1f - 0.01f * rem,
                    secondaryWeaponAngleDeg = (3.0f + 9.0f * rem) * directionSign,
                    secondaryAppendageLagPx = -3.5f * rem * directionSign,
                    secondaryMechanicalPulse = 0.50f,
                    mappedSheetPhase = (0.86f + localP * 0.14f).coerceIn(0.86f, 1.0f),
                )
            }

            CharacterCombatAnimState.DAMAGE_REACTION -> {
                val recoil = sin(attackProgress.coerceIn(0f, 1f) * PI).toFloat()
                CharacterKinematicPoseSample(
                    state = state,
                    archetype = archetype,
                    stateProgress = attackProgress.coerceIn(0f, 1f),
                    bodyShiftXPx = -12f * recoil * directionSign,
                    bodyShiftYPx = -2.2f * recoil,
                    torsoTiltDeg = -9.5f * recoil * directionSign,
                    scaleX = 1.05f * recoil + (1f - recoil),
                    scaleY = 0.94f * recoil + (1f - recoil),
                    secondaryWeaponAngleDeg = -14f * recoil * directionSign,
                    secondaryAppendageLagPx = 6.5f * recoil * directionSign,
                    secondaryMechanicalPulse = 0.25f,
                    mappedSheetPhase = attackProgress.coerceIn(0f, 1f),
                )
            }

            CharacterCombatAnimState.BLOCK_PARRY_REACTION -> {
                val brace = sin(attackProgress.coerceIn(0f, 1f) * PI).toFloat()
                CharacterKinematicPoseSample(
                    state = state,
                    archetype = archetype,
                    stateProgress = attackProgress.coerceIn(0f, 1f),
                    bodyShiftXPx = -4.5f * brace * directionSign,
                    bodyShiftYPx = 2.4f * brace,
                    torsoTiltDeg = -3.5f * brace * directionSign,
                    scaleX = 1f + 0.03f * brace,
                    scaleY = 1f - 0.04f * brace,
                    secondaryWeaponAngleDeg = 22f * brace * directionSign,
                    secondaryAppendageLagPx = 3.0f * brace * directionSign,
                    secondaryMechanicalPulse = 0.80f,
                    mappedSheetPhase = 0.35f,
                )
            }

            CharacterCombatAnimState.DODGE_EVASION_REACTION -> {
                val hop = sin(attackProgress.coerceIn(0f, 1f) * PI).toFloat()
                CharacterKinematicPoseSample(
                    state = state,
                    archetype = archetype,
                    stateProgress = attackProgress.coerceIn(0f, 1f),
                    bodyShiftXPx = -18f * hop * directionSign,
                    bodyShiftYPx = -6.5f * hop,
                    torsoTiltDeg = -6.0f * hop * directionSign,
                    scaleX = 0.96f,
                    scaleY = 1.04f,
                    secondaryWeaponAngleDeg = -10f * hop * directionSign,
                    secondaryAppendageLagPx = 9.0f * hop * directionSign,
                    secondaryMechanicalPulse = 0.90f,
                    mappedSheetPhase = 0.50f,
                )
            }

            CharacterCombatAnimState.VICTORY_STATE -> {
                CharacterKinematicPoseSample(
                    state = state,
                    archetype = archetype,
                    stateProgress = idleWave,
                    bodyShiftXPx = 0f,
                    bodyShiftYPx = -kotlin.math.abs(sinWave) * 3.0f,
                    torsoTiltDeg = -3.2f * directionSign + sinWave * 1.4f,
                    scaleX = 1.03f,
                    scaleY = 1.04f,
                    secondaryWeaponAngleDeg = 14f * directionSign,
                    secondaryAppendageLagPx = sinWave * 3.5f,
                    secondaryMechanicalPulse = 0.85f,
                    mappedSheetPhase = idleWave.coerceIn(0f, 1f),
                )
            }

            CharacterCombatAnimState.DEFEAT_STATE -> {
                CharacterKinematicPoseSample(
                    state = state,
                    archetype = archetype,
                    stateProgress = 1f,
                    bodyShiftXPx = -6f * directionSign,
                    bodyShiftYPx = 5f,
                    torsoTiltDeg = -12f * directionSign,
                    scaleX = 0.94f,
                    scaleY = 0.88f,
                    secondaryWeaponAngleDeg = -22f * directionSign,
                    secondaryAppendageLagPx = 0f,
                    secondaryMechanicalPulse = 0.0f,
                    mappedSheetPhase = 1f,
                )
            }
        }
    }

    /**
     * Maps a normalized attack progress [0f..1f] to a non-linear sprite-sheet phase [0f..1f]
     * that respects Anticipation -> Execution/Impact -> Follow-Through -> Recovery.
     */
    fun resolvePhaseCoherentSpriteProgress(
        rawVfxProgress: Float,
        isActingAttacker: Boolean,
        isStruckTarget: Boolean,
        idlePhase: Float,
    ): Float {
        if (isActingAttacker) {
            val p = rawVfxProgress.coerceIn(0f, 1f)
            return when {
                p < ANTICIPATION_END -> (p / ANTICIPATION_END) * 0.24f
                p < EXECUTION_IMPACT_END -> 0.24f + ((p - ANTICIPATION_END) / (EXECUTION_IMPACT_END - ANTICIPATION_END)) * 0.44f
                p < FOLLOW_THROUGH_END -> 0.68f + ((p - EXECUTION_IMPACT_END) / (FOLLOW_THROUGH_END - EXECUTION_IMPACT_END)) * 0.18f
                else -> 0.86f + ((p - FOLLOW_THROUGH_END) / (1f - FOLLOW_THROUGH_END).coerceAtLeast(0.01f)) * 0.14f
            }.coerceIn(0f, 1f)
        }
        if (isStruckTarget) {
            return ((rawVfxProgress - 0.18f) / 0.58f).coerceIn(0f, 1f)
        }
        return idlePhase.coerceIn(0f, 1f)
    }

    /**
     * Workstream A.1 — Complete Character Animation Audit Report covering all Rangers, Zords/Megazords,
     * and Enemy/Boss profiles.
     */
    fun buildCompleteAnimationAuditCatalog(): List<CharacterAnimationAuditEntry> {
        val allStates = CharacterCombatAnimState.entries.toSet()
        val entries = mutableListOf<CharacterAnimationAuditEntry>()

        GameCatalog.rangers.forEach { ranger ->
            val hasHd = HdSpriteAnimationRegistry.resolveRangerPackage(ranger.id, null) != null
            val hasApprovedMaster = ApprovedRangerArtworkRegistry.isLockedApproved(ranger.id)
            entries += CharacterAnimationAuditEntry(
                entityId = ranger.id,
                entityName = ranger.name,
                entityCategory = "RANGER",
                archetype = CharacterMotionArchetype.HUMANOID_RANGER,
                hasMultiFrameHdSheet = hasHd,
                classification = if (hasHd) AnimationAuditClassification.KEEP else if (hasApprovedMaster) AnimationAuditClassification.IMPROVE else AnimationAuditClassification.REPLACE,
                supportedStates = allStates,
            )
        }

        GameCatalog.zords.forEach { zord ->
            val hasHd = HdSpriteAnimationRegistry.resolveZordPackage(zord.id) != null
            entries += CharacterAnimationAuditEntry(
                entityId = zord.id,
                entityName = zord.name,
                entityCategory = if (zord.name.contains("Megazord", ignoreCase = true)) "MEGAZORD" else "ZORD",
                archetype = CharacterMotionArchetype.COLOSSAL_ZORD_MECHA,
                hasMultiFrameHdSheet = hasHd,
                classification = if (hasHd) AnimationAuditClassification.KEEP else AnimationAuditClassification.IMPROVE,
                supportedStates = allStates,
            )
        }

        val distinctEnemies = com.example.model.CampaignCatalog.chapters
            .flatMap { it.missions }
            .flatMap { it.opponents }
            .distinctBy { it.id }

        distinctEnemies.forEach { enemy ->
            val archetype = resolveMotionArchetype(
                unitId = enemy.id,
                isAlly = false,
                isZord = false,
                isGiant = enemy.tier == OpponentTier.GIANT_BOSS,
                enemyTier = enemy.tier,
            )
            entries += CharacterAnimationAuditEntry(
                entityId = enemy.id,
                entityName = enemy.name,
                entityCategory = "ENEMY_OR_BOSS",
                archetype = archetype,
                hasMultiFrameHdSheet = false,
                classification = AnimationAuditClassification.IMPROVE,
                supportedStates = allStates,
            )
        }

        return entries
    }
}
