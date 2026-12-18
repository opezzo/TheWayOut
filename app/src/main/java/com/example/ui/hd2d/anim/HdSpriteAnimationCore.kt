package com.example.ui.hd2d.anim

import androidx.annotation.DrawableRes

/**
 * Universal entity classification for the Ranger Saga HD Sprite-Sheet Animation Framework.
 *
 * Designed to scale cleanly across Rangers, Zords, Megazords, Enemies, Bosses, and Special
 * characters without forcing disparate silhouettes or mechanical weight profiles into a single
 * shared humanoid state machine.
 */
enum class HdEntityClass {
    RANGER,
    ZORD,
    MEGAZORD,
    ENEMY,
    BOSS,
    SPECIAL_CHARACTER,
}

/**
 * Common key contract for entity-specific animation states.
 */
interface HdAnimStateKey {
    val stateKey: String
    val displayName: String
}

/**
 * Complete 9-state animation taxonomy for humanoid Power Rangers.
 */
enum class HdRangerAnimState(
    override val stateKey: String,
    override val displayName: String,
) : HdAnimStateKey {
    STANDARD_IDLE("ranger_standard_idle", "Standard Idle"),
    BATTLE_IDLE("ranger_battle_idle", "Battle-Ready Idle"),
    BASIC_GRID_ATTACK("ranger_basic_grid_attack", "Basic Grid Power Attack"),
    WEAPON_ATTACK("ranger_weapon_attack", "Weapon Attack"),
    UNIQUE_ABILITY("ranger_unique_ability", "Unique Ability"),
    ULTIMATE_ABILITY("ranger_ultimate_ability", "Ultimate Ability"),
    HIT_REACTION("ranger_hit_reaction", "Hit Reaction"),
    BLOCK_REACTION("ranger_block_reaction", "Block Reaction"),
    COMBO_SEQUENCE("ranger_combo_sequence", "Combo Sequence"),
    VICTORY("ranger_victory", "Victory"),
    DEFEAT("ranger_defeat", "Defeat"),
    MODE_TRANSFORM("ranger_mode_transform", "Mode Change Transformation"),
    ENTRANCE("ranger_entrance", "Signature Entrance"),
    ROLL_CALL("ranger_roll_call", "Roll Call");

    companion object {
        val coreNineStates: List<HdRangerAnimState> = listOf(
            STANDARD_IDLE,
            BATTLE_IDLE,
            BASIC_GRID_ATTACK,
            WEAPON_ATTACK,
            UNIQUE_ABILITY,
            ULTIMATE_ABILITY,
            HIT_REACTION,
            VICTORY,
            DEFEAT,
        )
    }
}

/**
 * Independent 10-state animation taxonomy for mechanical Zords (e.g. Dragonzord).
 * Models heavier anticipation, weight transfer, mechanical locomotion, tail/drill weaponry,
 * and powered-down mechanical shutdown rather than humanoid Ranger poses.
 */
enum class HdZordAnimState(
    override val stateKey: String,
    override val displayName: String,
) : HdAnimStateKey {
    IDLE_MECHANICAL("zord_idle_mechanical", "Idle Mechanical"),
    BATTLE_STANCE("zord_battle_stance", "Battle-Ready Stance"),
    MOVEMENT_WALK("zord_movement_walk", "Mechanical Walk / Stomp"),
    BASIC_ATTACK("zord_basic_attack", "Basic Attack"),
    TAIL_ATTACK("zord_tail_attack", "Tail Attack"),
    DRILL_ATTACK("zord_drill_attack", "Drill Attack"),
    SPECIAL_ATTACK("zord_special_attack", "Special Attack"),
    HIT_REACTION("zord_hit_reaction", "Hit Reaction"),
    VICTORY("zord_victory", "Victory"),
    DEFEAT_SHUTDOWN("zord_defeat_shutdown", "Defeat / Shutdown"),
}

/**
 * Forward-compatible state taxonomies for future Megazord and Enemy/Boss rollouts.
 */
enum class HdMegazordAnimState(
    override val stateKey: String,
    override val displayName: String,
) : HdAnimStateKey {
    IDLE_REACTOR("megazord_idle_reactor", "Reactor Idle"),
    BATTLE_GUARD("megazord_battle_guard", "Battle Guard"),
    HEAVY_STRIKE("megazord_heavy_strike", "Heavy Strike"),
    WEAPON_FINISHER("megazord_weapon_finisher", "Weapon Finisher"),
    HIT_REACTION("megazord_hit_reaction", "Hit Reaction"),
    VICTORY("megazord_victory", "Victory"),
    SHUTDOWN("megazord_shutdown", "Shutdown"),
}

enum class HdEnemyAnimState(
    override val stateKey: String,
    override val displayName: String,
) : HdAnimStateKey {
    // Standard Enemy States (12)
    IDLE("enemy_idle", "Idle"),
    ALERT_READY("enemy_alert_ready", "Alert / Ready"),
    BASIC_ATTACK("enemy_basic_attack", "Basic Attack"),
    TELEGRAPH_CHARGE("enemy_telegraph_charge", "Telegraph / Charge"),
    SPECIAL_ABILITY("enemy_special_ability", "Special Ability"),
    GUARD_SHIELD("enemy_guard_shield", "Guard / Shield"),
    MECHANIC_INTERACT("enemy_mechanic_interact", "Mechanic / Interact"),
    INTERRUPT_STAGGER("enemy_interrupt_stagger", "Interrupt / Stagger"),
    VULNERABLE_EXPOSED("enemy_vulnerable_exposed", "Vulnerable / Exposed"),
    HIT_REACTION("enemy_hit_reaction", "Hit Reaction"),
    DEFEAT("enemy_defeat", "Defeat"),
    SPAWN_DROP("enemy_spawn_drop", "Spawn / Drop"),

    // Boss & Giant Boss States (7)
    INTRO_TAUNT("boss_intro_taunt", "Intro / Taunt"),
    PHASE_TRANSITION("boss_phase_transition", "Phase Transition"),
    ENV_SYNCHRONIZE("boss_env_synchronize", "Environmental Synchronize"),
    ULTIMATE_FINISHER("boss_ultimate_finisher", "Ultimate Finisher"),
    GIANT_SWEEP("boss_giant_sweep", "Giant Sweep"),
    GIANT_BEAM("boss_giant_beam", "Giant Beam"),
    GIANT_COLLAPSE("boss_giant_collapse", "Giant Collapse"),

    // Expressive Signature Boss Reaction (King Mondo & Giant King Mondo)
    ANGRY_EAR_SPARKS("boss_angry_ear_sparks", "Angry Ear-Sparks Reaction"),

    // Legacy compatibility aliases
    ATTACK("enemy_attack", "Attack"),
    SPECIAL("enemy_special", "Special"),
    HIT("enemy_hit", "Hit");

    companion object {
        val standardEnemyStates: List<HdEnemyAnimState> = listOf(
            IDLE,
            ALERT_READY,
            BASIC_ATTACK,
            TELEGRAPH_CHARGE,
            SPECIAL_ABILITY,
            GUARD_SHIELD,
            MECHANIC_INTERACT,
            INTERRUPT_STAGGER,
            VULNERABLE_EXPOSED,
            HIT_REACTION,
            DEFEAT,
            SPAWN_DROP,
        )

        val bossAndGiantStates: List<HdEnemyAnimState> = listOf(
            INTRO_TAUNT,
            PHASE_TRANSITION,
            ENV_SYNCHRONIZE,
            ULTIMATE_FINISHER,
            GIANT_SWEEP,
            GIANT_BEAM,
            GIANT_COLLAPSE,
        )
    }
}

/**
 * Reusable pixel-art VFX cue taxonomy decoupled from sprite sheets.
 * Covers Ranger combat cues, Dragonzord mechanical VFX categories, and Machine Moon Base enemy/boss cues.
 */
enum class HdVfxCueType {
    NONE,

    // Ranger reusable VFX cues
    RANGER_GRID_SPARK,
    RANGER_WEAPON_SLASH,
    RANGER_MELODY_WAVE,
    RANGER_RESONANCE_SURGE,
    RANGER_IMPACT_FLASH,
    RANGER_VICTORY_SHINE,
    RANGER_MODE_TRANSFORM_FLASH,
    RANGER_MYSTIC_SHIELD_BLOCK,
    RANGER_THUNDER_ARC,
    RANGER_HYDRO_WAVE,
    RANGER_WIND_CYCLONE,
    RANGER_PYRO_FLARE,
    RANGER_CHRONO_DIAL,
    RANGER_LASER_BOLT,
    RANGER_SEISMIC_CRUSH,
    RANGER_SOLAR_SEAL,
    RANGER_SHADOW_SLASH,
    RANGER_SONIC_RING,
    RANGER_AEGIS_BARRIER,
    RANGER_MECHA_SONIC_SAW,

    // Zord / Dragonzord reusable VFX cues (6 required categories)
    ZORD_DRILL_IMPACT,
    ZORD_TAIL_SWEEP,
    ZORD_ENERGY_PULSE,
    ZORD_MECHANICAL_IMPACT,
    ZORD_ATTACK_FLASH,
    ZORD_SPECIAL_FINISHER,

    // Machine Moon Base Wave 2-3 Enemy & Boss reusable VFX cues
    MONDO_EAR_SPARKS,
    ENEMY_TELEGRAPH_LOCK,
    ENEMY_BOMB_FUSE_TICK,
    ENEMY_SHIELD_TETHER,
    ENEMY_INTERRUPT_SHATTER,
    BOSS_PHASE_SURGE,
    BOSS_MONOCLE_ORBITAL_BEAM,
    BOSS_DAMOCLES_LIGHTNING,
    ENV_STEAM_VENT,
    ENV_CAPACITOR_ARC,
}

/**
 * Character-specific fixed pivot and ground-alignment specification inside normalized [0..1] cell space.
 * Guarantees consistent ground contact and zero vertical jitter across every sequence and frame.
 */
data class HdPivotPoint(
    val normalizedX: Float = 0.50f,
    val normalizedY: Float = 0.922f,
    val groundAlignY: Float = 0.922f,
    val referenceScale: Float = 1.0f,
)

/**
 * Per-frame timing and event cue metadata enabling crisp anticipation holds, fast impact frames,
 * and decoupled VFX synchronization without duplicating art assets.
 */
data class HdAnimFrameMeta(
    val frameIndex: Int,
    val durationMs: Int,
    val vfxCue: HdVfxCueType = HdVfxCueType.NONE,
    val vfxAnchorX: Float = 0.72f,
    val vfxAnchorY: Float = 0.48f,
    val vfxIntensity: Float = 0f,
    val isImpactFrame: Boolean = false,
)

/**
 * Transparent RGBA sprite-sheet atlas metadata with exact pixel grid layout and asset integrity hash.
 */
data class HdAtlasSheetMeta(
    @DrawableRes val drawableRes: Int,
    val resourceName: String,
    val md5Hash: String,
    val atlasWidthPx: Int,
    val atlasHeightPx: Int,
    val cellWidthPx: Int = 256,
    val cellHeightPx: Int = 256,
    val columns: Int,
    val rows: Int,
    val frameCount: Int,
) {
    val decodedBytesRgba8888: Long
        get() = atlasWidthPx.toLong() * atlasHeightPx.toLong() * 4L

    fun cellColumn(frameIndex: Int): Int = frameIndex.coerceIn(0, frameCount - 1) % columns
    fun cellRow(frameIndex: Int): Int = frameIndex.coerceIn(0, frameCount - 1) / columns
}

/**
 * Declarative animation state transition rule.
 */
data class HdAnimTransitionRule(
    val toStateKey: String,
    val interruptible: Boolean = true,
    val minProgressBeforeInterrupt: Float = 0f,
)

/**
 * Weight & feel preset differentiating nimble martial Rangers from heavy mechanical Zords.
 */
enum class HdMotionWeightProfile {
    AGILE_MARTIAL,
    HEAVY_MECHANICAL,
    COLOSSAL_TITAN,
}

/**
 * Complete metadata definition for a single character animation sequence.
 */
data class HdAnimSequenceMeta(
    val stateKey: String,
    val displayName: String,
    val atlas: HdAtlasSheetMeta,
    val nominalFps: Float,
    val frames: List<HdAnimFrameMeta>,
    val looping: Boolean,
    val holdLastFrame: Boolean = false,
    val nextStateKey: String? = null,
    val weightProfile: HdMotionWeightProfile = HdMotionWeightProfile.AGILE_MARTIAL,
    val transitions: List<HdAnimTransitionRule> = emptyList(),
) {
    val frameCount: Int
        get() = frames.size

    val totalDurationMs: Int
        get() = frames.sumOf { it.durationMs }.coerceAtLeast(1)

    fun canTransitionTo(targetStateKey: String, currentNormalizedProgress: Float): Boolean {
        if (targetStateKey == stateKey) return true
        val rule = transitions.firstOrNull { it.toStateKey == targetStateKey } ?: return true
        return rule.interruptible && currentNormalizedProgress >= rule.minProgressBeforeInterrupt
    }
}

/**
 * Self-contained animation package for a single character/entity variant.
 * Enables drop-in asset replacement without modifying gameplay systems.
 */
data class HdCharacterAnimPackage(
    val entityId: String,
    val entityClass: HdEntityClass,
    val variantId: String? = null,
    val displayName: String,
    val pivot: HdPivotPoint,
    val defaultIdleStateKey: String,
    val defaultCombatIdleStateKey: String,
    val sequences: Map<String, HdAnimSequenceMeta>,
    val sourceMastersDirectory: String,
    val synthesizedSequences: Map<String, HdAnimSequenceMeta> = emptyMap(),
) {
    fun sequenceFor(stateKey: String): HdAnimSequenceMeta {
        sequences[stateKey]?.let { return it }
        synthesizedSequences[stateKey]?.let { return it }
        if (stateKey == HdRangerAnimState.COMBO_SEQUENCE.stateKey) {
            sequences[HdRangerAnimState.ULTIMATE_ABILITY.stateKey]?.let { return it }
            sequences[HdRangerAnimState.UNIQUE_ABILITY.stateKey]?.let { return it }
        }
        when (stateKey) {
            HdEnemyAnimState.ATTACK.stateKey -> sequences[HdEnemyAnimState.BASIC_ATTACK.stateKey]?.let { return it }
            HdEnemyAnimState.SPECIAL.stateKey -> sequences[HdEnemyAnimState.SPECIAL_ABILITY.stateKey]?.let { return it }
            HdEnemyAnimState.HIT.stateKey -> sequences[HdEnemyAnimState.HIT_REACTION.stateKey]?.let { return it }
        }
        return sequences[defaultCombatIdleStateKey]
            ?: sequences[defaultIdleStateKey]
            ?: sequences.values.first()
    }

    fun sequenceFor(state: HdAnimStateKey): HdAnimSequenceMeta = sequenceFor(state.stateKey)
}

/**
 * Resolved frame sample returned by [HdSpriteAnimController] for deterministic rendering.
 */
data class HdSpriteAnimSample(
    val sequence: HdAnimSequenceMeta,
    val frameIndex: Int,
    val frameMeta: HdAnimFrameMeta,
    val normalizedProgress: Float,
    val isCompleted: Boolean,
)

/**
 * Playback controller supporting both stateful runtime stepping (play/pause/resume/stop/seek/speed,
 * one-shot completion, automatic transitions) and stateless normalized sampling for Compose Canvas
 * battle animations driven by external animation clocks.
 */
class HdSpriteAnimController(
    val animPackage: HdCharacterAnimPackage,
    initialStateKey: String = animPackage.defaultIdleStateKey,
) {
    var currentStateKey: String = initialStateKey
        private set

    var elapsedMs: Float = 0f
        private set

    var isPlaying: Boolean = true
        private set

    var isCompleted: Boolean = false
        private set

    var playbackSpeed: Float = 1.0f
        private set

    val currentSequence: HdAnimSequenceMeta
        get() = animPackage.sequenceFor(currentStateKey)

    fun play(
        stateKey: String,
        restartIfSame: Boolean = false,
        forceInterrupt: Boolean = false,
    ): Boolean {
        val current = currentSequence
        val norm = (elapsedMs / current.totalDurationMs.toFloat()).coerceIn(0f, 1f)
        if (stateKey == currentStateKey && !restartIfSame) {
            isPlaying = true
            return true
        }
        if (!forceInterrupt && !current.canTransitionTo(stateKey, norm)) {
            return false
        }
        currentStateKey = animPackage.sequenceFor(stateKey).stateKey
        elapsedMs = 0f
        isPlaying = true
        isCompleted = false
        return true
    }

    fun play(
        state: HdAnimStateKey,
        restartIfSame: Boolean = false,
        forceInterrupt: Boolean = false,
    ): Boolean = play(state.stateKey, restartIfSame, forceInterrupt)

    fun pause() {
        isPlaying = false
    }

    fun resume() {
        isPlaying = true
    }

    fun stop() {
        isPlaying = false
        elapsedMs = 0f
        isCompleted = false
    }

    fun setPlaybackSpeed(speed: Float) {
        playbackSpeed = speed.coerceIn(0.1f, 4.0f)
    }

    fun seekNormalized(normalized: Float) {
        val clamped = normalized.coerceIn(0f, 1f)
        elapsedMs = clamped * currentSequence.totalDurationMs.toFloat()
        isCompleted = !currentSequence.looping && clamped >= 1f
    }

    fun seekFrame(frameIndex: Int) {
        val seq = currentSequence
        val target = frameIndex.coerceIn(0, (seq.frames.size - 1).coerceAtLeast(0))
        var acc = 0
        for (i in 0 until target) {
            acc += seq.frames[i].durationMs
        }
        elapsedMs = acc.toFloat()
        isCompleted = false
    }

    fun advance(deltaMs: Float): HdSpriteAnimSample {
        if (!isPlaying || deltaMs <= 0f) {
            return sampleCurrent()
        }
        val seq = currentSequence
        val total = seq.totalDurationMs.toFloat().coerceAtLeast(1f)
        elapsedMs += deltaMs * playbackSpeed

        if (seq.looping) {
            elapsedMs %= total
            isCompleted = false
        } else if (elapsedMs >= total) {
            val next = seq.nextStateKey
            if (next != null && !seq.holdLastFrame && (animPackage.sequences.containsKey(next) || animPackage.synthesizedSequences.containsKey(next))) {
                val overflow = elapsedMs - total
                currentStateKey = next
                elapsedMs = overflow.coerceAtLeast(0f) % animPackage.sequenceFor(next).totalDurationMs.toFloat()
                isCompleted = false
            } else {
                elapsedMs = total
                isCompleted = true
            }
        }
        return sampleCurrent()
    }

    fun sampleCurrent(): HdSpriteAnimSample {
        val seq = currentSequence
        val total = seq.totalDurationMs.toFloat().coerceAtLeast(1f)
        val normalized = (elapsedMs / total).coerceIn(0f, 1f)
        return sampleNormalized(seq, normalized, completedOverride = isCompleted)
    }

    companion object {
        /**
         * Stateless deterministic frame sampler respecting per-frame millisecond durations,
         * looping vs one-shot clamping, and hold-last-frame semantics.
         */
        fun sampleNormalized(
            sequence: HdAnimSequenceMeta,
            normalizedPhase: Float,
            completedOverride: Boolean? = null,
        ): HdSpriteAnimSample {
            val frames = sequence.frames
            if (frames.isEmpty()) {
                val fallback = HdAnimFrameMeta(frameIndex = 0, durationMs = 100)
                return HdSpriteAnimSample(sequence, 0, fallback, 0f, completedOverride ?: false)
            }
            val clampedPhase = if (sequence.looping) {
                ((normalizedPhase % 1f) + 1f) % 1f
            } else {
                normalizedPhase.coerceIn(0f, 1f)
            }
            val totalMs = sequence.totalDurationMs.toFloat().coerceAtLeast(1f)
            val targetMs = clampedPhase * totalMs

            var acc = 0f
            var chosen = frames.last()
            for (frame in frames) {
                acc += frame.durationMs
                if (targetMs < acc || frame === frames.last()) {
                    chosen = frame
                    break
                }
            }
            val completed = completedOverride ?: (!sequence.looping && clampedPhase >= 0.999f)
            return HdSpriteAnimSample(
                sequence = sequence,
                frameIndex = chosen.frameIndex.coerceIn(0, sequence.atlas.frameCount - 1),
                frameMeta = chosen,
                normalizedProgress = clampedPhase,
                isCompleted = completed,
            )
        }
    }
}
