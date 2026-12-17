package com.example.combat.battlefield.living

import androidx.compose.ui.graphics.Color
import com.example.combat.VfxKind
import com.example.model.StatusEffectType
import com.example.model.StoryDifficulty

// =============================================================================
// 1. LIVING ENVIRONMENT ACTIVITY & PROFILE MODELS
// =============================================================================

/**
 * Distinct ongoing ambient activity signature tailored to each registered battlefield.
 */
enum class AmbientMotionKind {
    SKYLINE_SEARCHLIGHTS_AND_TRAFFIC,
    COMMAND_PYLON_ENERGY_HUM,
    REACTOR_PLASMA_CONDUIT_PULSE,
    CITADEL_STORM_EMBER_DRIFT,
    FOUNDRY_SMELTER_HEAT_SHIMMER,
    MOON_DYNAMO_CLOCKWORK_HUM,
    MOON_ORBITAL_PRISM_SWEEP,
    MOON_TESLA_COIL_DISCHARGE,
    MOON_OPTICAL_CRYSTAL_RESONANCE,
    SANCTUM_IMPERIAL_MONOLITH_HUM,
    LUNAR_CATWALK_BEACON_SWEEP,
    HIGHWAY_COASTAL_WIND_STREAKS,
    SPEEDWAY_NEON_CIRCUIT_FLOW,
    CANYON_DUST_UPDRAFT,
    DESERT_FORGE_HEAT_HAZE,
    COSMIC_AURORA_STARDRIFT,
    COASTAL_SPRAY_AND_LIGHTHOUSE,
    HYDRO_VAULT_BUBBLES_AND_STEAM,
    UPPER_ATMOSPHERE_CLOUD_SLIPSTREAM,
    DEEP_SPACE_NEBULA_DRIFT,
    ASTRO_BRIDGE_HOLO_TELEMETRY,
    SHUTTLE_CABIN_EMERGENCY_STROBE,
    EARTH_PRIME_RIFT_AURORA_AND_SMOKE,
    WAREHOUSE_SKYLIGHT_DUST_AND_MONITORS,
    TERRA_VENTURE_DOME_BEACON_DRIFT,
}

/**
 * Distinct periodic timed event occurring naturally in the background/midground layers
 * on an independent real-time cadence (never accelerated by 2x/3x combat speed).
 */
enum class PeriodicEventKind {
    ANGEL_GROVE_SKY_TRANSIT_SWEEP,
    SPIRE_GRID_RELAY_SURGE,
    REACTOR_COOLANT_VENT_CYCLE,
    ZEDD_LIGHTNING_ARC_DISCHARGE,
    FOUNDRY_MOLTEN_POUR_GLOW,
    MOON_F2_DYNAMO_BUS_PULSE,
    MOON_F3_RANGEFINDER_SWEEP,
    MOON_F4_TESLA_ARC_SURGE,
    MOON_F5_OPTICAL_PRISM_SWEEP,
    THRONE_BARRIER_HARMONIC_PULSE,
    LUNAR_ORBITAL_SHUTTLE_PASS,
    HIGHWAY_PATROL_HEADLIGHT_STREAK,
    SPEEDWAY_TURBO_LAP_FLASH,
    CANYON_DISTANT_ROCKFALL_PLUME,
    DESERT_CHIMNEY_PRESSURE_VENT,
    STARLIGHT_COMET_TRANSIT,
    COASTAL_LIGHTHOUSE_FOG_SWEEP,
    SUBCRAFT_SONAR_AND_BALLAST_CYCLE,
    ACT3_STRATOSPHERE_JET_STREAM,
    ACT3_TERRA_VENTURE_BEACON_PASS,
    ACT3_MEGASHIP_SHIELD_DIAGNOSTIC,
    ACT3_SHUTTLE_CABIN_VENT_CYCLE,
    EARTH_PRIME_PORTAL_CRACKLE_SURGE,
    WAREHOUSE_COMMS_UPLINK_SCAN,
    TERRA_VENTURE_COLONY_THRUSTER_FLARE,
}

/**
 * Combat-reactive environmental feedback triggered by authoritative combat events
 * (attacks, impacts, explosions, transformations, Ultimates, Zord/Megazord strikes).
 */
enum class CombatReactionTrigger {
    ATTACK_IMPACT,
    EXPLOSION,
    TRANSFORMATION,
    ULTIMATE,
    ZORD_ATTACK,
    BOSS_PHASE_SHIFT,
}

enum class CombatReactionStyle {
    NEON_FLICKER_AND_WINDOW_GLINT,
    PYLON_RESONANCE_RIPPLE,
    REACTOR_OVERLOAD_ARC,
    CITADEL_CRIMSON_LIGHTNING_RESPONSE,
    FOUNDRY_SPARK_CASCADE,
    MOON_F2_CLOCKWORK_SPARK_BURST,
    MOON_F3_PRISM_REFRACTION_FLASH,
    MOON_F4_HIGH_VOLTAGE_SURGE,
    MOON_F5_IMPERIAL_OPTICAL_FLARE,
    SANCTUM_GOLD_SHOCKWAVE_ECHO,
    LUNAR_DUST_SHOCK_RING,
    ASPHALT_DEBRIS_AND_GUARDRAIL_SPARK,
    NEON_TRACK_OVERDRIVE_STROBE,
    CANYON_DUST_CLOUD_SURGE,
    DESERT_EMBER_ERUPTION,
    COSMIC_NEBULA_RIPPLE,
    COASTAL_MIST_GUST,
    HYDRO_PRESSURE_STEAM_BURST,
    ACT3_ATMOSPHERE_SONIC_RIPPLE,
    ACT3_DEEP_SPACE_WARP_ECHO,
    ACT3_BRIDGE_ALERT_RIM_PULSE,
    ACT3_CABIN_PRESSURE_SHUDDER,
    RUINS_RUBBLE_AND_EMBER_SURGE,
    WAREHOUSE_RAFTER_SPARK_SHUDDER,
    ORBITAL_SHIELD_REFRACTION_PULSE,
}

data class AmbientActivitySpec(
    val motionKind: AmbientMotionKind,
    val description: String,
    /** Natural ambient tempo (independent of 1x/2x/3x combat speed). */
    val naturalTempoScale: Float = 1.0f,
    /** Maximum foreground/midground ambient particles for this environment (capped <= 16). */
    val maxParticles: Int = 10,
    val primaryAccent: Color,
    val secondaryAccent: Color,
)

data class PeriodicEventSpec(
    val eventKind: PeriodicEventKind,
    val displayName: String,
    /** Period in real-time seconds between natural background cycles. */
    val intervalSec: Float,
    /** Active visual duration of one cycle in real-time seconds. */
    val durationSec: Float,
    /** Layer placement: 1 = Far Sky, 2 = Midground Architecture, 3 = Near Framing. */
    val targetLayer: Int = 2,
    val accentColor: Color,
)

data class CombatReactiveSpec(
    val reactionStyle: CombatReactionStyle,
    val supportedTriggers: Set<CombatReactionTrigger>,
    /** Registered PixelVfxEngine effect ID used for heavy combat-triggered environmental echoes. */
    val pixelVfxEffectId: String,
    val maxPulseAlpha: Float = 0.24f,
    val accentColor: Color,
)

data class LightingAtmosphereProfile(
    val ambientTint: Color,
    val rimAccent: Color,
    val lightShaftIntensity: Float,
    /** Cap applied during intense combat (Ultimates/Combos) so fighters remain 100% readable. */
    val intenseCombatAmbientThrottle: Float = 0.42f,
)

// =============================================================================
// 2. SCRIPTED ENVIRONMENTAL DESTRUCTION MODELS
// =============================================================================

/**
 * Progressive destruction states for eligible environmental objects.
 * Destruction is STRICTLY scripted — ordinary attacks can never mutate state automatically.
 */
enum class DestructionState(val stageIndex: Int, val label: String) {
    INTACT(0, "INTACT"),
    DAMAGED(1, "DAMAGED"),
    CRITICAL(2, "CRITICAL"),
    DESTROYED(3, "DESTROYED");

    fun nextStage(): DestructionState = when (this) {
        INTACT -> DAMAGED
        DAMAGED -> CRITICAL
        CRITICAL -> DESTROYED
        DESTROYED -> DESTROYED
    }
}

/**
 * Authorized pathways that may alter a destructible environmental object's [DestructionState].
 * Notice [ORDINARY_ATTACK] is explicitly non-authorizing and rejected by [ScriptedDestructionResolver].
 */
enum class DestructionTriggerSource {
    ORDINARY_ATTACK,
    SCRIPTED_ATTACK,
    AUTHORIZED_INTERACTION,
    SCRIPTED_ENCOUNTER_EVENT,
}

data class ScriptedDestructionRule(
    val enabled: Boolean = true,
    /** Explicit ability/effect IDs authorized to advance destruction when targeting this object. */
    val authorizedAttackIds: Set<String> = emptySet(),
    /** Explicit ability keywords authorized to advance destruction (e.g., "breach", "demolish"). */
    val authorizedAbilityKeywords: Set<String> = emptySet(),
    /** Explicit interaction IDs authorized to damage or demolish this object. */
    val authorizedInteractionIds: Set<String> = emptySet(),
    /** Explicit scripted encounter event IDs authorized to alter destruction state. */
    val authorizedScriptedEventIds: Set<String> = emptySet(),
    /** Whether state persists across rounds within the same encounter. */
    val persistAcrossRounds: Boolean = true,
    /** Whether state resets cleanly to [DestructionState.INTACT] when a new encounter begins. */
    val resetOnEncounterEnd: Boolean = true,
    /** PixelVfxEngine effect ID triggered on authorized state transitions. */
    val transitionVfxEffectId: String = "vfx_env_aftermath_smoke",
    /** PixelVfxEngine effect ID triggered on final collapse to [DestructionState.DESTROYED]. */
    val destroyedVfxEffectId: String = "vfx_env_ground_fracture",
)

// =============================================================================
// 3. INTERACTIVE ENVIRONMENTAL OBJECT MODELS
// =============================================================================

enum class EnvObjectCategory(val label: String) {
    CONSOLE_SWITCH("Console / Switch"),
    GENERATOR_CONDUIT("Generator / Conduit"),
    FORCE_FIELD_SECURITY("Force Field / Security"),
    DOOR_MACHINERY("Door / Machinery"),
    EXPLOSIVE_OBJECT("Explosive Object"),
    ENVIRONMENTAL_PROP("Environmental Prop"),
}

enum class EnvInteractionTrigger {
    ATTACK_TRIGGERED,
    COMBAT_ACTION,
    AUTOMATIC_SCRIPTED,
}

enum class EnvActorSide {
    RANGER,
    ENEMY,
}

/**
 * Independent eligibility and cost rule for one side (Rangers or Enemies).
 * Enemies NEVER receive unrestricted access: [enemyAiAuthorized] must be explicitly true.
 */
data class ActorInteractionRule(
    val allowed: Boolean,
    val enemyAiAuthorized: Boolean = false,
    val allowedTriggers: Set<EnvInteractionTrigger> = emptySet(),
    val epCost: Int = 0,
    val consumesTurn: Boolean = true,
    val cooldownTurns: Int = 2,
    val maxUsesPerEncounter: Int = 2,
    val requiredStates: Set<DestructionState> = setOf(DestructionState.INTACT, DestructionState.DAMAGED, DestructionState.CRITICAL),
)

enum class EnvOutcomeKind {
    SHIELD_ACTING_TEAM,
    GRANT_ACTING_TEAM_EP,
    DAMAGE_OPPOSING_TEAM,
    APPLY_STATUS_OPPOSING_TEAM,
    DISABLE_HAZARD,
    OVERLOAD_DETONATION,
    TOGGLE_SECURITY_FIELD,
    ADVANCE_SCRIPTED_DESTRUCTION,
}

data class EnvInteractionOutcomeSpec(
    val outcomeKind: EnvOutcomeKind,
    val magnitude: Int = 0,
    val statusEffect: StatusEffectType? = null,
    val statusTurns: Int = 2,
    val targetHazardId: String? = null,
    val targetDestructibleObjectId: String? = null,
    val pixelVfxEffectId: String = "vfx_env_aftermath_smoke",
    val summaryTemplate: String,
)

/**
 * Normalized straight-on stage placement anchor (preserves exact 5-layer depth & readability).
 */
data class EnvStagePlacement(
    val xFraction: Float,
    /** Fractional Y relative to stage height; Layer 2/3 objects sit near horizon, Layer 4 on floor edge. */
    val yFraction: Float,
    /** Layer 2 = Midground, Layer 3 = Near Framing, Layer 4 = Floor Edge. */
    val renderLayer: Int = 3,
    val slotKey: String,
)

/**
 * Blueprint definition for an environmental object inside a [LivingEnvironmentProfile].
 */
data class LivingEnvObjectDef(
    val id: String,
    val environmentId: String,
    val displayName: String,
    val category: EnvObjectCategory,
    val placement: EnvStagePlacement,
    val accentColor: Color,
    val isInteractive: Boolean = false,
    val rangerRule: ActorInteractionRule = ActorInteractionRule(allowed = false),
    val enemyRule: ActorInteractionRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
    val rangerOutcome: EnvInteractionOutcomeSpec? = null,
    val enemyOutcome: EnvInteractionOutcomeSpec? = null,
    val destructionRule: ScriptedDestructionRule? = null,
    val interactionId: String = "interact_$id",
    /** Optional contextual hint (shown only when object is actively eligible; never a universal button). */
    val contextualPrompt: String = "",
)

/**
 * Live mutable-snapshot state of one environmental object during an active encounter.
 */
data class LivingEnvObjectState(
    val defId: String,
    val environmentId: String,
    val displayName: String,
    val category: EnvObjectCategory,
    val placement: EnvStagePlacement,
    val accentColor: Color,
    val destructionState: DestructionState = DestructionState.INTACT,
    val isActivated: Boolean = false,
    val isSecurityFieldActive: Boolean = false,
    val rangerCooldownRemaining: Int = 0,
    val enemyCooldownRemaining: Int = 0,
    val rangerUsesRemaining: Int = 0,
    val enemyUsesRemaining: Int = 0,
) {
    val isDestroyed: Boolean get() = destructionState == DestructionState.DESTROYED
}

// =============================================================================
// 4. TACTICAL ENVIRONMENTAL HAZARD MODELS
// =============================================================================

enum class HazardActivationMode {
    PASSIVE,
    TRIGGERED,
    SCHEDULED,
}

enum class HazardTeamEligibility {
    ALLIES_ONLY,
    ENEMIES_ONLY,
    BOTH_TEAMS,
}

data class HazardCounterplaySpec(
    /** Interacting with or activating this environmental object disables or delays the hazard. */
    val disableByObjectId: String? = null,
    /** Destroying this scripted-destructible object permanently suppresses the hazard. */
    val disableWhenObjectDestroyedId: String? = null,
    /** Status effect that mitigates hazard damage (e.g., SHIELD or DEF_UP). */
    val mitigatedByStatus: StatusEffectType? = StatusEffectType.SHIELD,
    /** Damage multiplier when mitigated (e.g., 0.5f = 50% reduction). */
    val mitigationMultiplier: Float = 0.5f,
    val counterplayHint: String,
)

/**
 * Scales hazard intensity cleanly against existing difficulty settings without modifying,
 * renaming, or adding difficulty tiers (preserves StoryDifficulty and Grid Dungeon Normal/Challenge).
 */
data class HazardDifficultyConfig(
    val normalDamageMultiplier: Float = 1.0f,
    val hardDamageMultiplier: Float = 1.25f,
    val gridDungeonChallengeMultiplier: Float = 1.30f,
    val enabledOnStoryNormal: Boolean = true,
) {
    fun resolveMultiplier(
        storyDifficulty: StoryDifficulty,
        isGridDungeonChallengeMode: Boolean,
    ): Float {
        var mult = when (storyDifficulty) {
            StoryDifficulty.NORMAL -> normalDamageMultiplier
            StoryDifficulty.HARD -> hardDamageMultiplier
            else -> hardDamageMultiplier
        }
        if (isGridDungeonChallengeMode) {
            mult *= gridDungeonChallengeMultiplier
        }
        return mult
    }
}

data class EnvHazardDef(
    val id: String,
    val environmentId: String,
    val displayName: String,
    val activationMode: HazardActivationMode,
    val teamEligibility: HazardTeamEligibility,
    /** Tactical lanes affected (0 = back lane, 1 = mid lane, 2 = front lane). */
    val affectedLanes: Set<Int> = setOf(0, 1, 2),
    /** Scheduled cycle cadence in turns (e.g., warn on turn N-1, trigger on turn N). */
    val cycleTurns: Int = 3,
    val warningLeadTurns: Int = 1,
    val cooldownTurns: Int = 2,
    val baseDamage: Int = 0,
    val statusEffect: StatusEffectType? = null,
    val statusTurns: Int = 1,
    val warningColor: Color,
    val pixelVfxEffectId: String = "vfx_env_aftermath_smoke",
    val counterplay: HazardCounterplaySpec,
    val difficultyConfig: HazardDifficultyConfig = HazardDifficultyConfig(),
    /** Optional trigger tag for [HazardActivationMode.TRIGGERED] hazards. */
    val triggerEventTag: String? = null,
)

data class EnvHazardState(
    val defId: String,
    val displayName: String,
    val activationMode: HazardActivationMode,
    val teamEligibility: HazardTeamEligibility,
    val affectedLanes: Set<Int>,
    val isWarningActive: Boolean = false,
    val isTriggeredThisTurn: Boolean = false,
    val turnsUntilActivation: Int = 0,
    val cooldownRemaining: Int = 0,
    val isDisabledByCounterplay: Boolean = false,
    val warningColor: Color,
    val counterplayHint: String,
)

// =============================================================================
// 5. COMPOSITE ENVIRONMENT PROFILE & RUNTIME SNAPSHOT
// =============================================================================

/**
 * Complete Living Battlefield Environment Profile bound 1:1 to a registered
 * [com.example.combat.battlefield.BattlefieldEnvironmentSpec].
 */
data class LivingEnvironmentProfile(
    val environmentId: String,
    val displayName: String,
    val ambient: AmbientActivitySpec,
    val periodicEvent: PeriodicEventSpec,
    val combatReactive: CombatReactiveSpec,
    val lighting: LightingAtmosphereProfile,
    val objects: List<LivingEnvObjectDef> = emptyList(),
    val hazards: List<EnvHazardDef> = emptyList(),
    /** Whether Grid Dungeon expansion rooms may override/extend objects and hazards on this profile. */
    val supportsGridDungeonRoomOverrides: Boolean = true,
)

/**
 * Serializable/immutable runtime snapshot stored inside [com.example.combat.BattleState].
 * Keeps environmental gameplay state cleanly separated from visual rendering.
 */
data class LivingEnvironmentRuntimeState(
    val environmentId: String,
    val objects: List<LivingEnvObjectState> = emptyList(),
    val hazards: List<EnvHazardState> = emptyList(),
    val lastEnvironmentalLog: String? = null,
    val pendingEnvironmentalVfxCue: EnvVfxDispatchCue? = null,
    val completedScriptedEvents: Set<String> = emptySet(),
    val activeEncounterTurn: Int = 1,
) {
    fun objectById(id: String): LivingEnvObjectState? = objects.firstOrNull { it.defId == id }
    fun hazardById(id: String): EnvHazardState? = hazards.firstOrNull { it.defId == id }
}

/**
 * Presentation-only cue emitted by gameplay resolvers for [com.example.combat.vfx.CombatVfxManager]
 * to render through PixelVfxEngine without coupling logic to Compose Canvas.
 */
data class EnvVfxDispatchCue(
    val cueId: Long,
    val effectId: String,
    val anchorKey: String,
    val targetIds: List<String>,
    val primaryColor: Color,
    val secondaryColor: Color,
    val isHazardCue: Boolean = false,
)

// =============================================================================
// 6. GRID DUNGEON EXPANSION COMPATIBILITY CONTRACTS (FOUNDATION ONLY)
// =============================================================================

/**
 * Shared foundation contract allowing future Grid Dungeon content phases to supply
 * room-specific environmental layouts, puzzles, destructible scenery, hazards, secret paths,
 * and boss encounter scripts on top of any of the 14 base [LivingEnvironmentProfile] entries
 * WITHOUT modifying core combat rendering or existing Normal / Challenge difficulty rules.
 */
data class GridDungeonRoomEnvironmentBlueprint(
    val roomId: String,
    val baseEnvironmentId: String,
    val additionalObjects: List<LivingEnvObjectDef> = emptyList(),
    val additionalHazards: List<EnvHazardDef> = emptyList(),
    val scriptedEncounterHooks: List<String> = emptyList(),
    val puzzleUnlockConditionIds: Set<String> = emptySet(),
    val secretBranchTriggerIds: Set<String> = emptySet(),
    val bossEncounterOverrideId: String? = null,
)
