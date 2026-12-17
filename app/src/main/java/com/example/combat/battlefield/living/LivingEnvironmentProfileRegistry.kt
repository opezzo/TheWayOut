package com.example.combat.battlefield.living

import androidx.compose.ui.graphics.Color
import com.example.combat.battlefield.BattlefieldEnvironmentRegistry
import com.example.combat.battlefield.BattlefieldEnvironmentSpec
import com.example.model.StatusEffectType
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerCrimson

/**
 * Authoritative shared Environment Profile & Environmental Object Registry covering
 * ALL 14 currently registered Ranger Saga battlefields.
 *
 * Design rules enforced across every profile:
 * - Every environment has a unique ambient motion, periodic event, combat-reactive signature,
 *   and curated set of environmental objects preserving its existing artwork and identity.
 * - Destruction is strictly scripted via [ScriptedDestructionRule].
 * - Rangers and Enemies have independent [ActorInteractionRule] configs; enemy AI is only
 *   authorized on explicitly marked enemy-aligned or contested tactical objects.
 * - Optional hazards are configured ONLY for environments where hazards make clear thematic
 *   and tactical sense (never forced into every environment).
 */
object LivingEnvironmentProfileRegistry {

    private val allTriggers = setOf(
        CombatReactionTrigger.ATTACK_IMPACT,
        CombatReactionTrigger.EXPLOSION,
        CombatReactionTrigger.TRANSFORMATION,
        CombatReactionTrigger.ULTIMATE,
        CombatReactionTrigger.ZORD_ATTACK,
        CombatReactionTrigger.BOSS_PHASE_SHIFT,
    )

    private val heavyTriggers = setOf(
        CombatReactionTrigger.EXPLOSION,
        CombatReactionTrigger.TRANSFORMATION,
        CombatReactionTrigger.ULTIMATE,
        CombatReactionTrigger.ZORD_ATTACK,
        CombatReactionTrigger.BOSS_PHASE_SHIFT,
    )

    // 1. Angel Grove Neon Plaza (Calm urban hero arena — NO forced hazard)
    val ANGEL_GROVE_CITYSCAPE = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id,
        displayName = "Angel Grove Neon Plaza",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.SKYLINE_SEARCHLIGHTS_AND_TRAFFIC,
            description = "Sweeping skyline searchlights, distant streetlamp glow, and drifting neon motes.",
            naturalTempoScale = 1.0f,
            maxParticles = 10,
            primaryAccent = CyberCyan,
            secondaryAccent = MorphinGold,
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.ANGEL_GROVE_SKY_TRANSIT_SWEEP,
            displayName = "Angel Grove Monorail Light Pass",
            intervalSec = 9.5f,
            durationSec = 2.6f,
            targetLayer = 2,
            accentColor = CyberCyan,
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.NEON_FLICKER_AND_WINDOW_GLINT,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_env_aftermath_smoke",
            maxPulseAlpha = 0.20f,
            accentColor = CyberCyan,
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF101B36),
            rimAccent = Color(0xFF22D3EE),
            lightShaftIntensity = 0.14f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_plaza_grid_relay",
                environmentId = BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id,
                displayName = "Plaza Power Relay",
                category = EnvObjectCategory.CONSOLE_SWITCH,
                placement = EnvStagePlacement(0.08f, 0.62f, renderLayer = 3, slotKey = "LEFT_CURB"),
                accentColor = CyberCyan,
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.GRANT_ACTING_TEAM_EP,
                    magnitude = 18,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} boosts the Plaza Power Relay (+18 EP to squad)!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedAttackIds = setOf("scripted_plaza_overload"),
                    authorizedScriptedEventIds = setOf("event_plaza_blackout"),
                ),
                contextualPrompt = "BOOST RELAY",
            ),
            LivingEnvObjectDef(
                id = "obj_plaza_street_barrier",
                environmentId = BattlefieldEnvironmentRegistry.ANGEL_GROVE_CITYSCAPE.id,
                displayName = "Reinforced Plaza Barrier",
                category = EnvObjectCategory.ENVIRONMENTAL_PROP,
                placement = EnvStagePlacement(0.92f, 0.62f, renderLayer = 3, slotKey = "RIGHT_CURB"),
                accentColor = MorphinGold,
                isInteractive = false,
                destructionRule = ScriptedDestructionRule(
                    authorizedAttackIds = setOf("scripted_barrier_breach"),
                    authorizedAbilityKeywords = setOf("siege_breach"),
                    authorizedScriptedEventIds = setOf("event_kaiju_landing"),
                ),
            ),
        ),
        hazards = emptyList(),
    )

    // 2. Battle Tower Command Spire (Tactical spire — security console, NO forced hazard)
    val TOWER_STANDARD_SPIRE = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.TOWER_STANDARD_SPIRE.id,
        displayName = "Battle Tower Command Spire",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.COMMAND_PYLON_ENERGY_HUM,
            description = "Synchronized flanking pylon energy pulses and soft holographic static.",
            naturalTempoScale = 0.95f,
            maxParticles = 10,
            primaryAccent = Color(0xFF60A5FA),
            secondaryAccent = CyberCyan,
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.SPIRE_GRID_RELAY_SURGE,
            displayName = "Spire Harmonic Relay Wave",
            intervalSec = 8.0f,
            durationSec = 2.2f,
            targetLayer = 2,
            accentColor = Color(0xFF60A5FA),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.PYLON_RESONANCE_RIPPLE,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_env_aftermath_smoke",
            maxPulseAlpha = 0.22f,
            accentColor = Color(0xFF38BDF8),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF0F2238),
            rimAccent = Color(0xFF60A5FA),
            lightShaftIntensity = 0.15f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_spire_shield_console",
                environmentId = BattlefieldEnvironmentRegistry.TOWER_STANDARD_SPIRE.id,
                displayName = "Spire Aegis Console",
                category = EnvObjectCategory.FORCE_FIELD_SECURITY,
                placement = EnvStagePlacement(0.09f, 0.59f, renderLayer = 3, slotKey = "LEFT_PYLON"),
                accentColor = Color(0xFF60A5FA),
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 15,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.SHIELD_ACTING_TEAM,
                    magnitude = 140,
                    statusEffect = StatusEffectType.SHIELD,
                    statusTurns = 2,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} activates the Spire Aegis Console — squad gains Grid Shield!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedScriptedEventIds = setOf("event_spire_breach"),
                ),
                contextualPrompt = "AEGIS FIELD",
            ),
        ),
        hazards = emptyList(),
    )

    // 3. Advanced Tower Reactor Deck (Optional scheduled plasma conduit surge + counterplay console)
    val TOWER_ADVANCED_ABYSS = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.TOWER_ADVANCED_ABYSS.id,
        displayName = "Advanced Tower Reactor Deck",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.REACTOR_PLASMA_CONDUIT_PULSE,
            description = "Deep violet plasma conduits pulsing up reactor columns with ionized static.",
            naturalTempoScale = 1.05f,
            maxParticles = 12,
            primaryAccent = Color(0xFFA855F7),
            secondaryAccent = CyberCyan,
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.REACTOR_COOLANT_VENT_CYCLE,
            displayName = "Reactor Coolant Purge Cycle",
            intervalSec = 7.5f,
            durationSec = 2.4f,
            targetLayer = 2,
            accentColor = Color(0xFFC084FC),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.REACTOR_OVERLOAD_ARC,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_elem_lightning",
            maxPulseAlpha = 0.24f,
            accentColor = Color(0xFFA855F7),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF1D1038),
            rimAccent = Color(0xFFC084FC),
            lightShaftIntensity = 0.16f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_reactor_stabilizer",
                environmentId = BattlefieldEnvironmentRegistry.TOWER_ADVANCED_ABYSS.id,
                displayName = "Plasma Stabilizer Valve",
                category = EnvObjectCategory.GENERATOR_CONDUIT,
                placement = EnvStagePlacement(0.50f, 0.56f, renderLayer = 3, slotKey = "CENTER_CONDUIT"),
                accentColor = Color(0xFFC084FC),
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION, EnvInteractionTrigger.ATTACK_TRIGGERED),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 2,
                    maxUsesPerEncounter = 3,
                ),
                enemyRule = ActorInteractionRule(
                    allowed = true,
                    enemyAiAuthorized = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 0,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 1,
                ),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.DISABLE_HAZARD,
                    targetHazardId = "haz_reactor_plasma_arc",
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} vents the Plasma Stabilizer Valve — Reactor Arc suppressed!",
                ),
                enemyOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.APPLY_STATUS_OPPOSING_TEAM,
                    statusEffect = StatusEffectType.ENERGY_DISRUPTION,
                    statusTurns = 1,
                    pixelVfxEffectId = "vfx_elem_lightning",
                    summaryTemplate = "{actor} overcharges the Reactor Valve — Rangers suffer Energy Disruption!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedAttackIds = setOf("scripted_reactor_shatter"),
                    authorizedInteractionIds = setOf("interact_obj_reactor_stabilizer_overload"),
                    authorizedScriptedEventIds = setOf("event_reactor_meltdown"),
                ),
                contextualPrompt = "STABILIZE",
            ),
        ),
        hazards = listOf(
            EnvHazardDef(
                id = "haz_reactor_plasma_arc",
                environmentId = BattlefieldEnvironmentRegistry.TOWER_ADVANCED_ABYSS.id,
                displayName = "Plasma Conduit Surge",
                activationMode = HazardActivationMode.SCHEDULED,
                teamEligibility = HazardTeamEligibility.BOTH_TEAMS,
                affectedLanes = setOf(1),
                cycleTurns = 3,
                warningLeadTurns = 1,
                cooldownTurns = 2,
                baseDamage = 65,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION,
                statusTurns = 1,
                warningColor = Color(0xFFC084FC),
                pixelVfxEffectId = "vfx_elem_lightning",
                counterplay = HazardCounterplaySpec(
                    disableByObjectId = "obj_reactor_stabilizer",
                    mitigatedByStatus = StatusEffectType.SHIELD,
                    mitigationMultiplier = 0.5f,
                    counterplayHint = "Trigger Plasma Stabilizer Valve or keep Shield active.",
                ),
            ),
        ),
    )

    // 4. Lord Zedd's Crimson Citadel (Dramatic storm spires + scripted altar + optional storm hazard)
    val TOWER_EXPERT_ZEDD_CITADEL = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.TOWER_EXPERT_ZEDD_CITADEL.id,
        displayName = "Lord Zedd's Crimson Citadel",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.CITADEL_STORM_EMBER_DRIFT,
            description = "Rising crimson forge embers and crackling Z-spire storm arcs.",
            naturalTempoScale = 1.05f,
            maxParticles = 12,
            primaryAccent = RangerCrimson,
            secondaryAccent = MorphinGold,
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.ZEDD_LIGHTNING_ARC_DISCHARGE,
            displayName = "Crimson Spire Lightning Discharge",
            intervalSec = 7.2f,
            durationSec = 1.9f,
            targetLayer = 2,
            accentColor = RangerCrimson,
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.CITADEL_CRIMSON_LIGHTNING_RESPONSE,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_elem_lightning",
            maxPulseAlpha = 0.26f,
            accentColor = RangerCrimson,
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF2D0A14),
            rimAccent = Color(0xFFF59E0B),
            lightShaftIntensity = 0.17f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_citadel_lightning_obelisk",
                environmentId = BattlefieldEnvironmentRegistry.TOWER_EXPERT_ZEDD_CITADEL.id,
                displayName = "Crimson Storm Obelisk",
                category = EnvObjectCategory.GENERATOR_CONDUIT,
                placement = EnvStagePlacement(0.88f, 0.57f, renderLayer = 3, slotKey = "RIGHT_SPIRE"),
                accentColor = RangerCrimson,
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.ATTACK_TRIGGERED, EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 15,
                    consumesTurn = true,
                    cooldownTurns = 2,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(
                    allowed = true,
                    enemyAiAuthorized = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 0,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.DISABLE_HAZARD,
                    targetHazardId = "haz_citadel_crimson_storm",
                    pixelVfxEffectId = "vfx_env_ground_fracture",
                    summaryTemplate = "{actor} grounds the Crimson Storm Obelisk — Citadel lightning suppressed!",
                ),
                enemyOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.DAMAGE_OPPOSING_TEAM,
                    magnitude = 70,
                    statusEffect = StatusEffectType.BURN,
                    statusTurns = 1,
                    pixelVfxEffectId = "vfx_elem_lightning",
                    summaryTemplate = "{actor} channels the Crimson Storm Obelisk — crimson arcs lash the Rangers!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedAttackIds = setOf("scripted_obelisk_shatter"),
                    authorizedAbilityKeywords = setOf("shatter_obelisk"),
                    authorizedScriptedEventIds = setOf("event_zedd_phase_shift"),
                ),
                contextualPrompt = "GROUND OBELISK",
            ),
        ),
        hazards = listOf(
            EnvHazardDef(
                id = "haz_citadel_crimson_storm",
                environmentId = BattlefieldEnvironmentRegistry.TOWER_EXPERT_ZEDD_CITADEL.id,
                displayName = "Crimson Storm Strike",
                activationMode = HazardActivationMode.SCHEDULED,
                teamEligibility = HazardTeamEligibility.ALLIES_ONLY,
                affectedLanes = setOf(0, 2),
                cycleTurns = 4,
                warningLeadTurns = 1,
                cooldownTurns = 2,
                baseDamage = 75,
                statusEffect = StatusEffectType.BURN,
                statusTurns = 1,
                warningColor = RangerCrimson,
                pixelVfxEffectId = "vfx_elem_lightning",
                counterplay = HazardCounterplaySpec(
                    disableByObjectId = "obj_citadel_lightning_obelisk",
                    disableWhenObjectDestroyedId = "obj_citadel_lightning_obelisk",
                    mitigatedByStatus = StatusEffectType.SHIELD,
                    mitigationMultiplier = 0.5f,
                    counterplayHint = "Ground or shatter the Crimson Storm Obelisk during warning turn.",
                ),
            ),
        ),
    )

    // 5. Machine Moon Base Foundry (Smelter vents, explosive forge canister, optional molten vent hazard)
    val MOON_FOUNDRY_DECK = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.MOON_FOUNDRY_DECK.id,
        displayName = "Machine Moon Base Foundry",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.FOUNDRY_SMELTER_HEAT_SHIMMER,
            description = "Glowing rear smelter furnaces, rising forge sparks, and industrial grate glow.",
            naturalTempoScale = 0.92f,
            maxParticles = 12,
            primaryAccent = Color(0xFFF97316),
            secondaryAccent = MorphinGold,
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.FOUNDRY_MOLTEN_POUR_GLOW,
            displayName = "Smelter Ladle Pour Cycle",
            intervalSec = 8.4f,
            durationSec = 2.8f,
            targetLayer = 2,
            accentColor = Color(0xFFFB923C),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.FOUNDRY_SPARK_CASCADE,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_env_aftermath_smoke",
            maxPulseAlpha = 0.24f,
            accentColor = Color(0xFFF97316),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF291610),
            rimAccent = Color(0xFFFB923C),
            lightShaftIntensity = 0.15f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_foundry_slag_canister",
                environmentId = BattlefieldEnvironmentRegistry.MOON_FOUNDRY_DECK.id,
                displayName = "Pressurized Slag Canister",
                category = EnvObjectCategory.EXPLOSIVE_OBJECT,
                placement = EnvStagePlacement(0.52f, 0.60f, renderLayer = 3, slotKey = "CENTER_FOUNDRY"),
                accentColor = Color(0xFFF97316),
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.ATTACK_TRIGGERED, EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 99,
                    maxUsesPerEncounter = 1,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.OVERLOAD_DETONATION,
                    magnitude = 110,
                    statusEffect = StatusEffectType.BURN,
                    statusTurns = 2,
                    targetDestructibleObjectId = "obj_foundry_slag_canister",
                    pixelVfxEffectId = "vfx_elem_fire",
                    summaryTemplate = "{actor} detonates the Pressurized Slag Canister — enemies scorched!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedInteractionIds = setOf("interact_obj_foundry_slag_canister"),
                    authorizedAttackIds = setOf("scripted_slag_detonate"),
                    authorizedScriptedEventIds = setOf("event_foundry_blast"),
                    destroyedVfxEffectId = "vfx_elem_fire",
                ),
                contextualPrompt = "DETONATE",
            ),
            LivingEnvObjectDef(
                id = "obj_foundry_vent_damper",
                environmentId = BattlefieldEnvironmentRegistry.MOON_FOUNDRY_DECK.id,
                displayName = "Furnace Damper Switch",
                category = EnvObjectCategory.DOOR_MACHINERY,
                placement = EnvStagePlacement(0.11f, 0.58f, renderLayer = 3, slotKey = "LEFT_FURNACE"),
                accentColor = MorphinGold,
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 5,
                    consumesTurn = true,
                    cooldownTurns = 2,
                    maxUsesPerEncounter = 3,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.DISABLE_HAZARD,
                    targetHazardId = "haz_foundry_slag_vent",
                    pixelVfxEffectId = "vfx_env_aftermath_smoke",
                    summaryTemplate = "{actor} closes the Furnace Damper — Foundry heat surge sealed!",
                ),
                contextualPrompt = "SEAL VENT",
            ),
        ),
        hazards = listOf(
            EnvHazardDef(
                id = "haz_foundry_slag_vent",
                environmentId = BattlefieldEnvironmentRegistry.MOON_FOUNDRY_DECK.id,
                displayName = "Foundry Heat Vent",
                activationMode = HazardActivationMode.SCHEDULED,
                teamEligibility = HazardTeamEligibility.BOTH_TEAMS,
                affectedLanes = setOf(2),
                cycleTurns = 3,
                warningLeadTurns = 1,
                cooldownTurns = 2,
                baseDamage = 60,
                statusEffect = StatusEffectType.BURN,
                statusTurns = 1,
                warningColor = Color(0xFFF97316),
                pixelVfxEffectId = "vfx_elem_fire",
                counterplay = HazardCounterplaySpec(
                    disableByObjectId = "obj_foundry_vent_damper",
                    mitigatedByStatus = StatusEffectType.SHIELD,
                    mitigationMultiplier = 0.5f,
                    counterplayHint = "Pull the Furnace Damper Switch to seal the front-lane vent.",
                ),
            ),
        ),
    )

    // 5B. Machine Moon Floor 2: Power Relay & Toy Workshop
    val MOON_F2_POWER_WORKSHOP = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.MOON_F2_POWER_WORKSHOP.id,
        displayName = "Machine Moon Power & Toy Workshop",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.MOON_DYNAMO_CLOCKWORK_HUM,
            description = "Copper dynamo coils cycling yellow power routing buses and brass clockwork gears.",
            naturalTempoScale = 1.0f,
            maxParticles = 10,
            primaryAccent = MorphinGold,
            secondaryAccent = Color(0xFFF59E0B),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.MOON_F2_DYNAMO_BUS_PULSE,
            displayName = "Dynamo Power Bus Pulse",
            intervalSec = 8.5f,
            durationSec = 2.2f,
            targetLayer = 2,
            accentColor = MorphinGold,
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.MOON_F2_CLOCKWORK_SPARK_BURST,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_elem_lightning",
            maxPulseAlpha = 0.22f,
            accentColor = MorphinGold,
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF241B0D),
            rimAccent = Color(0xFFFDE047),
            lightShaftIntensity = 0.15f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_f2_dynamo_breaker",
                environmentId = BattlefieldEnvironmentRegistry.MOON_F2_POWER_WORKSHOP.id,
                displayName = "Yellow Bus Dynamo Breaker",
                category = EnvObjectCategory.GENERATOR_CONDUIT,
                placement = EnvStagePlacement(0.12f, 0.59f, renderLayer = 3, slotKey = "LEFT_DYNAMO"),
                accentColor = MorphinGold,
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.GRANT_ACTING_TEAM_EP,
                    magnitude = 16,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} reroutes the Yellow Power Bus (+16 EP to squad)!",
                ),
                contextualPrompt = "ROUTE POWER",
            ),
        ),
        hazards = emptyList(),
    )

    // 5C. Machine Moon Floor 3: Orbital Targeting Gallery
    val MOON_F3_TARGETING_GALLERY = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.MOON_F3_TARGETING_GALLERY.id,
        displayName = "Machine Moon Orbital Targeting Gallery",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.MOON_ORBITAL_PRISM_SWEEP,
            description = "Cobalt-blue prism targeting arrays sweeping orbital rangefinders over the lunar horizon.",
            naturalTempoScale = 0.96f,
            maxParticles = 10,
            primaryAccent = CyberCyan,
            secondaryAccent = Color(0xFF3B82F6),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.MOON_F3_RANGEFINDER_SWEEP,
            displayName = "Orbital Rangefinder Sweep",
            intervalSec = 8.2f,
            durationSec = 2.1f,
            targetLayer = 2,
            accentColor = CyberCyan,
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.MOON_F3_PRISM_REFRACTION_FLASH,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_def_energy_shield",
            maxPulseAlpha = 0.22f,
            accentColor = Color(0xFF38BDF8),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF0D1D36),
            rimAccent = Color(0xFF60A5FA),
            lightShaftIntensity = 0.15f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_f3_prism_scrambler",
                environmentId = BattlefieldEnvironmentRegistry.MOON_F3_TARGETING_GALLERY.id,
                displayName = "Blue Prism Scrambler",
                category = EnvObjectCategory.CONSOLE_SWITCH,
                placement = EnvStagePlacement(0.11f, 0.59f, renderLayer = 3, slotKey = "LEFT_PRISM"),
                accentColor = CyberCyan,
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.SHIELD_ACTING_TEAM,
                    magnitude = 130,
                    statusEffect = StatusEffectType.SHIELD,
                    statusTurns = 2,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} scrambles the Blue Targeting Array — squad shielded!",
                ),
                contextualPrompt = "SCRAMBLE LOCK",
            ),
        ),
        hazards = emptyList(),
    )

    // 5D. Machine Moon Floor 4: High-Voltage Surge Arena
    val MOON_F4_VOLTAGE_ARENA = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.MOON_F4_VOLTAGE_ARENA.id,
        displayName = "Machine Moon High-Voltage Surge Arena",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.MOON_TESLA_COIL_DISCHARGE,
            description = "Towering emerald Tesla capacitor pylons discharging electric arcs across arena catwalks.",
            naturalTempoScale = 1.06f,
            maxParticles = 12,
            primaryAccent = DragonEmerald,
            secondaryAccent = Color(0xFF4ADE80),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.MOON_F4_TESLA_ARC_SURGE,
            displayName = "Tesla Overload Arc Discharge",
            intervalSec = 7.4f,
            durationSec = 2.0f,
            targetLayer = 2,
            accentColor = DragonEmerald,
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.MOON_F4_HIGH_VOLTAGE_SURGE,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_elem_lightning",
            maxPulseAlpha = 0.24f,
            accentColor = DragonEmerald,
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF0E2A1C),
            rimAccent = Color(0xFF4ADE80),
            lightShaftIntensity = 0.16f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_f4_surge_grounding_rod",
                environmentId = BattlefieldEnvironmentRegistry.MOON_F4_VOLTAGE_ARENA.id,
                displayName = "Green Surge Grounding Cell",
                category = EnvObjectCategory.GENERATOR_CONDUIT,
                placement = EnvStagePlacement(0.50f, 0.58f, renderLayer = 3, slotKey = "CENTER_PYLON"),
                accentColor = DragonEmerald,
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION, EnvInteractionTrigger.ATTACK_TRIGGERED),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.OVERLOAD_DETONATION,
                    magnitude = 120,
                    pixelVfxEffectId = "vfx_elem_lightning",
                    summaryTemplate = "{actor} discharges the Green Voltage Cell across enemy ranks!",
                ),
                contextualPrompt = "OVERLOAD CELL",
            ),
        ),
        hazards = emptyList(),
    )

    // 5E. Machine Moon Floor 5: Royal Optical Sync Spire
    val MOON_F5_OPTICAL_SPIRE = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.MOON_F5_OPTICAL_SPIRE.id,
        displayName = "Machine Moon Royal Optical Sync Spire",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.MOON_OPTICAL_CRYSTAL_RESONANCE,
            description = "Crimson optical frequency crystals resonating around Queen Machina's gilded command spire.",
            naturalTempoScale = 0.94f,
            maxParticles = 10,
            primaryAccent = RangerCrimson,
            secondaryAccent = MorphinGold,
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.MOON_F5_OPTICAL_PRISM_SWEEP,
            displayName = "Optical Frequency Prism Sweep",
            intervalSec = 8.4f,
            durationSec = 2.3f,
            targetLayer = 2,
            accentColor = RangerCrimson,
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.MOON_F5_IMPERIAL_OPTICAL_FLARE,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_elem_fire",
            maxPulseAlpha = 0.24f,
            accentColor = RangerCrimson,
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF2B0E1D),
            rimAccent = Color(0xFFF59E0B),
            lightShaftIntensity = 0.16f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_f5_optical_tuner",
                environmentId = BattlefieldEnvironmentRegistry.MOON_F5_OPTICAL_SPIRE.id,
                displayName = "Red Optical Frequency Prism",
                category = EnvObjectCategory.CONSOLE_SWITCH,
                placement = EnvStagePlacement(0.11f, 0.58f, renderLayer = 3, slotKey = "LEFT_CONSOLE"),
                accentColor = RangerCrimson,
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.GRANT_ACTING_TEAM_EP,
                    magnitude = 18,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} tunes the Red Optical Frequency Prism (+18 EP)!",
                ),
                contextualPrompt = "SYNC PRISM",
            ),
        ),
        hazards = emptyList(),
    )

    // 6. Machine Empire Throne Sanctum (Imperial security barrier + enemy-authorized throne relay)
    val MOON_THRONE_SANCTUM = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.MOON_THRONE_SANCTUM.id,
        displayName = "Machine Empire Throne Sanctum",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.SANCTUM_IMPERIAL_MONOLITH_HUM,
            description = "Gilded monolith veins pulsing over polished obsidian with imperial energy static.",
            naturalTempoScale = 0.90f,
            maxParticles = 10,
            primaryAccent = MorphinGold,
            secondaryAccent = Color(0xFFC084FC),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.THRONE_BARRIER_HARMONIC_PULSE,
            displayName = "Imperial Throne Harmonic Sweep",
            intervalSec = 9.0f,
            durationSec = 2.4f,
            targetLayer = 2,
            accentColor = MorphinGold,
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.SANCTUM_GOLD_SHOCKWAVE_ECHO,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_env_ground_fracture",
            maxPulseAlpha = 0.24f,
            accentColor = MorphinGold,
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF271029),
            rimAccent = MorphinGold,
            lightShaftIntensity = 0.16f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_throne_security_matrix",
                environmentId = BattlefieldEnvironmentRegistry.MOON_THRONE_SANCTUM.id,
                displayName = "Imperial Security Matrix",
                category = EnvObjectCategory.FORCE_FIELD_SECURITY,
                placement = EnvStagePlacement(0.50f, 0.55f, renderLayer = 3, slotKey = "THRONE_CENTER"),
                accentColor = MorphinGold,
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION, EnvInteractionTrigger.ATTACK_TRIGGERED),
                    epCost = 15,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(
                    allowed = true,
                    enemyAiAuthorized = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 0,
                    consumesTurn = true,
                    cooldownTurns = 4,
                    maxUsesPerEncounter = 1,
                ),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.APPLY_STATUS_OPPOSING_TEAM,
                    statusEffect = StatusEffectType.ARMOR_BREAK,
                    statusTurns = 2,
                    targetHazardId = "haz_throne_security_beam",
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} disrupts the Imperial Security Matrix — enemy armor weakened!",
                ),
                enemyOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.SHIELD_ACTING_TEAM,
                    magnitude = 120,
                    statusEffect = StatusEffectType.DEF_UP,
                    statusTurns = 2,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} reinforces the Imperial Security Matrix — Machine forces fortified!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedAttackIds = setOf("scripted_throne_matrix_overload"),
                    authorizedScriptedEventIds = setOf("event_throne_collapse"),
                ),
                contextualPrompt = "DISRUPT MATRIX",
            ),
        ),
        hazards = listOf(
            EnvHazardDef(
                id = "haz_throne_security_beam",
                environmentId = BattlefieldEnvironmentRegistry.MOON_THRONE_SANCTUM.id,
                displayName = "Imperial Security Sweep",
                activationMode = HazardActivationMode.TRIGGERED,
                teamEligibility = HazardTeamEligibility.ALLIES_ONLY,
                affectedLanes = setOf(1),
                cycleTurns = 3,
                warningLeadTurns = 1,
                cooldownTurns = 3,
                baseDamage = 55,
                statusEffect = StatusEffectType.ARMOR_BREAK,
                statusTurns = 1,
                warningColor = MorphinGold,
                pixelVfxEffectId = "vfx_energy_beam_laser",
                triggerEventTag = "throne_alarm",
                counterplay = HazardCounterplaySpec(
                    disableByObjectId = "obj_throne_security_matrix",
                    mitigatedByStatus = StatusEffectType.SHIELD,
                    mitigationMultiplier = 0.5f,
                    counterplayHint = "Disrupt the Imperial Security Matrix to cancel the sweep.",
                ),
            ),
        ),
    )

    // 7. Machine Moon Exterior Catwalk (Low-gravity lunar dust, orbital shuttle pass, NO forced hazard)
    val MOON_BASE_APPROACH = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.MOON_BASE_APPROACH.id,
        displayName = "Machine Moon Exterior Catwalk",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.LUNAR_CATWALK_BEACON_SWEEP,
            description = "Slow low-gravity lunar dust drift and distant landing-pad beacon blinks.",
            naturalTempoScale = 0.80f,
            maxParticles = 9,
            primaryAccent = Color(0xFF60A5FA),
            secondaryAccent = Color(0xFF93C5FD),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.LUNAR_ORBITAL_SHUTTLE_PASS,
            displayName = "Lunar Patrol Craft Flyby",
            intervalSec = 11.0f,
            durationSec = 3.0f,
            targetLayer = 1,
            accentColor = Color(0xFF93C5FD),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.LUNAR_DUST_SHOCK_RING,
            supportedTriggers = heavyTriggers,
            pixelVfxEffectId = "vfx_env_ground_fracture",
            maxPulseAlpha = 0.19f,
            accentColor = Color(0xFF60A5FA),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF131C30),
            rimAccent = Color(0xFF93C5FD),
            lightShaftIntensity = 0.13f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_lunar_bulkhead_gate",
                environmentId = BattlefieldEnvironmentRegistry.MOON_BASE_APPROACH.id,
                displayName = "Airlock Bulkhead Controls",
                category = EnvObjectCategory.DOOR_MACHINERY,
                placement = EnvStagePlacement(0.10f, 0.58f, renderLayer = 3, slotKey = "AIRLOCK_LEFT"),
                accentColor = Color(0xFF93C5FD),
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.SHIELD_ACTING_TEAM,
                    magnitude = 100,
                    statusEffect = StatusEffectType.DEF_UP,
                    statusTurns = 2,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} seals the Airlock Bulkhead — squad braces behind blast plating!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedScriptedEventIds = setOf("event_airlock_breach"),
                ),
                contextualPrompt = "BLAST COVER",
            ),
        ),
        hazards = emptyList(),
    )

    // 8. Angel Grove Coastal Highway (Dusk highway — overhead gantry, passing headlights, NO forced hazard)
    val ANGEL_GROVE_HIGHWAY = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.ANGEL_GROVE_HIGHWAY.id,
        displayName = "Angel Grove Coastal Highway",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.HIGHWAY_COASTAL_WIND_STREAKS,
            description = "Warm sunset breeze streaks, overhead gantry beacon pulses, and coastal dust.",
            naturalTempoScale = 1.0f,
            maxParticles = 10,
            primaryAccent = Color(0xFFF59E0B),
            secondaryAccent = Color(0xFFFBBF24),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.HIGHWAY_PATROL_HEADLIGHT_STREAK,
            displayName = "Distant Highway Traffic Streak",
            intervalSec = 8.8f,
            durationSec = 2.0f,
            targetLayer = 2,
            accentColor = Color(0xFFFBBF24),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.ASPHALT_DEBRIS_AND_GUARDRAIL_SPARK,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_env_ground_fracture",
            maxPulseAlpha = 0.21f,
            accentColor = Color(0xFFF59E0B),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF20223B),
            rimAccent = Color(0xFFFBBF24),
            lightShaftIntensity = 0.15f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_highway_signal_gantry",
                environmentId = BattlefieldEnvironmentRegistry.ANGEL_GROVE_HIGHWAY.id,
                displayName = "Overpass Signal Box",
                category = EnvObjectCategory.CONSOLE_SWITCH,
                placement = EnvStagePlacement(0.10f, 0.60f, renderLayer = 3, slotKey = "LEFT_GANTRY"),
                accentColor = Color(0xFFFBBF24),
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 1,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.GRANT_ACTING_TEAM_EP,
                    magnitude = 16,
                    pixelVfxEffectId = "vfx_elem_lightning",
                    summaryTemplate = "{actor} taps the Overpass Signal Box — squad energized (+16 EP)!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedScriptedEventIds = setOf("event_overpass_collapse"),
                ),
                contextualPrompt = "SIGNAL BOOST",
            ),
        ),
        hazards = emptyList(),
    )

    // 9. Turbo Neon Speedway (High-energy circuit arches + optional turbo track surge hazard)
    val TURBO_SPEEDWAY = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.TURBO_SPEEDWAY.id,
        displayName = "Turbo Neon Speedway",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.SPEEDWAY_NEON_CIRCUIT_FLOW,
            description = "Synchronized circuit chase lights along speedway arches and kinetic neon motes.",
            naturalTempoScale = 1.10f,
            maxParticles = 12,
            primaryAccent = RangerCrimson,
            secondaryAccent = Color(0xFF38BDF8),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.SPEEDWAY_TURBO_LAP_FLASH,
            displayName = "Turbo Track Pit-Lane Flash",
            intervalSec = 6.8f,
            durationSec = 1.8f,
            targetLayer = 2,
            accentColor = Color(0xFF38BDF8),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.NEON_TRACK_OVERDRIVE_STROBE,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_env_aftermath_smoke",
            maxPulseAlpha = 0.22f,
            accentColor = Color(0xFF38BDF8),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF1A1533),
            rimAccent = Color(0xFF38BDF8),
            lightShaftIntensity = 0.16f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_speedway_boost_gate",
                environmentId = BattlefieldEnvironmentRegistry.TURBO_SPEEDWAY.id,
                displayName = "Turbo Track Override",
                category = EnvObjectCategory.CONSOLE_SWITCH,
                placement = EnvStagePlacement(0.09f, 0.59f, renderLayer = 3, slotKey = "PIT_CONSOLE"),
                accentColor = Color(0xFF38BDF8),
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 2,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.DISABLE_HAZARD,
                    targetHazardId = "haz_speedway_overdrive_lane",
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} trips the Turbo Track Override — Overdrive Surge diverted!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedScriptedEventIds = setOf("event_speedway_crash"),
                ),
                contextualPrompt = "TRACK OVERRIDE",
            ),
        ),
        hazards = listOf(
            EnvHazardDef(
                id = "haz_speedway_overdrive_lane",
                environmentId = BattlefieldEnvironmentRegistry.TURBO_SPEEDWAY.id,
                displayName = "Turbo Track Voltage Sweep",
                activationMode = HazardActivationMode.SCHEDULED,
                teamEligibility = HazardTeamEligibility.BOTH_TEAMS,
                affectedLanes = setOf(1),
                cycleTurns = 4,
                warningLeadTurns = 1,
                cooldownTurns = 2,
                baseDamage = 55,
                statusEffect = StatusEffectType.ENERGY_DISRUPTION,
                statusTurns = 1,
                warningColor = Color(0xFF38BDF8),
                pixelVfxEffectId = "vfx_elem_lightning",
                counterplay = HazardCounterplaySpec(
                    disableByObjectId = "obj_speedway_boost_gate",
                    mitigatedByStatus = StatusEffectType.SHIELD,
                    mitigationMultiplier = 0.5f,
                    counterplayHint = "Use Turbo Track Override before the center lane discharges.",
                ),
            ),
        ),
    )

    // 10. Command Center Quarry Canyon (Classic PR quarry — scripted boulder outcrop, NO forced hazard)
    val MOUNTAIN_CANYON = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.MOUNTAIN_CANYON.id,
        displayName = "Command Center Quarry Canyon",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.CANYON_DUST_UPDRAFT,
            description = "Sun-warmed quarry dust currents drifting gently past layered sandstone mesas.",
            naturalTempoScale = 0.88f,
            maxParticles = 10,
            primaryAccent = Color(0xFFFB923C),
            secondaryAccent = Color(0xFFFDBA74),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.CANYON_DISTANT_ROCKFALL_PLUME,
            displayName = "Distant Mesa Dust Cascade",
            intervalSec = 10.5f,
            durationSec = 2.6f,
            targetLayer = 2,
            accentColor = Color(0xFFFDBA74),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.CANYON_DUST_CLOUD_SURGE,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_env_ground_fracture",
            maxPulseAlpha = 0.20f,
            accentColor = Color(0xFFFB923C),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF2C1E1A),
            rimAccent = Color(0xFFFB923C),
            lightShaftIntensity = 0.15f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_canyon_rock_outcrop",
                environmentId = BattlefieldEnvironmentRegistry.MOUNTAIN_CANYON.id,
                displayName = "Fractured Quarry Pillar",
                category = EnvObjectCategory.ENVIRONMENTAL_PROP,
                placement = EnvStagePlacement(0.90f, 0.61f, renderLayer = 3, slotKey = "RIGHT_MESA"),
                accentColor = Color(0xFFFB923C),
                isInteractive = false,
                destructionRule = ScriptedDestructionRule(
                    authorizedAttackIds = setOf("scripted_quarry_shatter"),
                    authorizedAbilityKeywords = setOf("quake_shatter"),
                    authorizedScriptedEventIds = setOf("event_canyon_landslide"),
                ),
            ),
        ),
        hazards = emptyList(),
    )

    // 11. Scorched Desert Foundry (Passive/scheduled forge flare + explosive fuel cell)
    val DESERT_FOUNDRY = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.DESERT_FOUNDRY.id,
        displayName = "Scorched Desert Foundry",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.DESERT_FORGE_HEAT_HAZE,
            description = "Shifting thermal haze, glowing desert smelter chimneys, and drifting ash sparks.",
            naturalTempoScale = 0.96f,
            maxParticles = 12,
            primaryAccent = Color(0xFFF97316),
            secondaryAccent = Color(0xFFFBBF24),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.DESERT_CHIMNEY_PRESSURE_VENT,
            displayName = "Smelter Chimney Pressure Vent",
            intervalSec = 7.8f,
            durationSec = 2.5f,
            targetLayer = 2,
            accentColor = Color(0xFFF59E0B),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.DESERT_EMBER_ERUPTION,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_elem_fire",
            maxPulseAlpha = 0.24f,
            accentColor = Color(0xFFF97316),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF311B12),
            rimAccent = Color(0xFFFBBF24),
            lightShaftIntensity = 0.16f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_desert_fuel_cell",
                environmentId = BattlefieldEnvironmentRegistry.DESERT_FOUNDRY.id,
                displayName = "Thermal Fuel Cell",
                category = EnvObjectCategory.EXPLOSIVE_OBJECT,
                placement = EnvStagePlacement(0.89f, 0.59f, renderLayer = 3, slotKey = "RIGHT_SMELTER"),
                accentColor = Color(0xFFF97316),
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.ATTACK_TRIGGERED, EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 99,
                    maxUsesPerEncounter = 1,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.OVERLOAD_DETONATION,
                    magnitude = 105,
                    statusEffect = StatusEffectType.BURN,
                    statusTurns = 2,
                    targetHazardId = "haz_desert_thermal_flare",
                    targetDestructibleObjectId = "obj_desert_fuel_cell",
                    pixelVfxEffectId = "vfx_elem_fire",
                    summaryTemplate = "{actor} ruptures the Thermal Fuel Cell — foes scorched and flare vented!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedInteractionIds = setOf("interact_obj_desert_fuel_cell"),
                    authorizedAttackIds = setOf("scripted_fuel_rupture"),
                    authorizedScriptedEventIds = setOf("event_desert_flare_overload"),
                    destroyedVfxEffectId = "vfx_elem_fire",
                ),
                contextualPrompt = "RUPTURE CELL",
            ),
        ),
        hazards = listOf(
            EnvHazardDef(
                id = "haz_desert_thermal_flare",
                environmentId = BattlefieldEnvironmentRegistry.DESERT_FOUNDRY.id,
                displayName = "Thermal Forge Flare",
                activationMode = HazardActivationMode.PASSIVE,
                teamEligibility = HazardTeamEligibility.BOTH_TEAMS,
                affectedLanes = setOf(0, 1, 2),
                cycleTurns = 4,
                warningLeadTurns = 1,
                cooldownTurns = 3,
                baseDamage = 45,
                statusEffect = StatusEffectType.BURN,
                statusTurns = 1,
                warningColor = Color(0xFFF97316),
                pixelVfxEffectId = "vfx_elem_fire",
                counterplay = HazardCounterplaySpec(
                    disableByObjectId = "obj_desert_fuel_cell",
                    disableWhenObjectDestroyedId = "obj_desert_fuel_cell",
                    mitigatedByStatus = StatusEffectType.SHIELD,
                    mitigationMultiplier = 0.5f,
                    counterplayHint = "Rupture the Thermal Fuel Cell or brace with Shield.",
                ),
            ),
        ),
    )

    // 12. Starlight Cosmic Dunes (Serene cosmic arena — comet pass, crystal focus, NO forced hazard)
    val STARLIGHT_DUNES = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.STARLIGHT_DUNES.id,
        displayName = "Starlight Cosmic Dunes",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.COSMIC_AURORA_STARDRIFT,
            description = "Twinkling deep-space stars, shimmering orbital ring arc, and floating stardust.",
            naturalTempoScale = 0.85f,
            maxParticles = 12,
            primaryAccent = Color(0xFF67E8F9),
            secondaryAccent = Color(0xFF818CF8),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.STARLIGHT_COMET_TRANSIT,
            displayName = "Celestial Comet Transit",
            intervalSec = 10.0f,
            durationSec = 2.8f,
            targetLayer = 1,
            accentColor = Color(0xFF67E8F9),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.COSMIC_NEBULA_RIPPLE,
            supportedTriggers = heavyTriggers,
            pixelVfxEffectId = "vfx_env_aftermath_smoke",
            maxPulseAlpha = 0.22f,
            accentColor = Color(0xFF67E8F9),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF15193C),
            rimAccent = Color(0xFF67E8F9),
            lightShaftIntensity = 0.14f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_starlight_astral_beacon",
                environmentId = BattlefieldEnvironmentRegistry.STARLIGHT_DUNES.id,
                displayName = "Astral Resonance Beacon",
                category = EnvObjectCategory.GENERATOR_CONDUIT,
                placement = EnvStagePlacement(0.50f, 0.54f, renderLayer = 3, slotKey = "ASTRAL_NODE"),
                accentColor = Color(0xFF67E8F9),
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.GRANT_ACTING_TEAM_EP,
                    magnitude = 20,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} attunes the Astral Resonance Beacon (+20 EP to squad)!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedScriptedEventIds = setOf("event_astral_eclipse"),
                ),
                contextualPrompt = "ATTUNE BEACON",
            ),
        ),
        hazards = emptyList(),
    )

    // 13. Coastal Wind Cliffs (Natural scenic arena — lighthouse sweep, sea mist, NO forced hazard)
    val COASTAL_WIND_CLIFFS = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.COASTAL_WIND_CLIFFS.id,
        displayName = "Coastal Wind Cliffs",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.COASTAL_SPRAY_AND_LIGHTHOUSE,
            description = "Drifting ocean mist, weathered cliff gusts, and steady lighthouse beacon rotation.",
            naturalTempoScale = 0.90f,
            maxParticles = 10,
            primaryAccent = Color(0xFF5EEAD4),
            secondaryAccent = Color(0xFF2DD4BF),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.COASTAL_LIGHTHOUSE_FOG_SWEEP,
            displayName = "Lighthouse Beacon & Sea-Spray Surge",
            intervalSec = 8.6f,
            durationSec = 2.6f,
            targetLayer = 2,
            accentColor = Color(0xFF5EEAD4),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.COASTAL_MIST_GUST,
            supportedTriggers = heavyTriggers,
            pixelVfxEffectId = "vfx_env_aftermath_smoke",
            maxPulseAlpha = 0.18f,
            accentColor = Color(0xFF5EEAD4),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF132C3B),
            rimAccent = Color(0xFF5EEAD4),
            lightShaftIntensity = 0.14f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_coastal_wind_shrine",
                environmentId = BattlefieldEnvironmentRegistry.COASTAL_WIND_CLIFFS.id,
                displayName = "Cliffside Signal Lantern",
                category = EnvObjectCategory.ENVIRONMENTAL_PROP,
                placement = EnvStagePlacement(0.89f, 0.57f, renderLayer = 3, slotKey = "CLIFF_LANTERN"),
                accentColor = Color(0xFF5EEAD4),
                isInteractive = false,
                destructionRule = ScriptedDestructionRule(
                    authorizedScriptedEventIds = setOf("event_coastal_typhoon"),
                ),
            ),
        ),
        hazards = emptyList(),
    )

    // 14. Subcraft Hydro Vault (Pressurized bulkheads, sonar pulse, optional steam pressure hazard)
    val SUBCRAFT_VAULT = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.SUBCRAFT_VAULT.id,
        displayName = "Subcraft Hydro Vault",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.HYDRO_VAULT_BUBBLES_AND_STEAM,
            description = "Rising pressurized steam plumes, hydro conduit shimmer, and sonar echo rings.",
            naturalTempoScale = 0.92f,
            maxParticles = 11,
            primaryAccent = Color(0xFF38BDF8),
            secondaryAccent = Color(0xFF0EA5E9),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.SUBCRAFT_SONAR_AND_BALLAST_CYCLE,
            displayName = "Subcraft Sonar & Ballast Pulse",
            intervalSec = 7.4f,
            durationSec = 2.4f,
            targetLayer = 2,
            accentColor = Color(0xFF38BDF8),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.HYDRO_PRESSURE_STEAM_BURST,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_env_aftermath_smoke",
            maxPulseAlpha = 0.23f,
            accentColor = Color(0xFF38BDF8),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF0D2638),
            rimAccent = Color(0xFF38BDF8),
            lightShaftIntensity = 0.15f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_vault_pressure_valve",
                environmentId = BattlefieldEnvironmentRegistry.SUBCRAFT_VAULT.id,
                displayName = "Hydro Pressure Valve",
                category = EnvObjectCategory.DOOR_MACHINERY,
                placement = EnvStagePlacement(0.10f, 0.59f, renderLayer = 3, slotKey = "LEFT_BULKHEAD"),
                accentColor = Color(0xFF38BDF8),
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 2,
                    maxUsesPerEncounter = 3,
                ),
                enemyRule = ActorInteractionRule(
                    allowed = true,
                    enemyAiAuthorized = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 0,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 1,
                ),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.DISABLE_HAZARD,
                    targetHazardId = "haz_vault_steam_vent",
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} equalizes the Hydro Pressure Valve — Steam Vent neutralized!",
                ),
                enemyOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.APPLY_STATUS_OPPOSING_TEAM,
                    statusEffect = StatusEffectType.ACCURACY_DOWN,
                    statusTurns = 1,
                    pixelVfxEffectId = "vfx_env_aftermath_smoke",
                    summaryTemplate = "{actor} floods the Hydro Valve — pressurized mist slows the Rangers!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedAttackIds = setOf("scripted_vault_seal_breach"),
                    authorizedScriptedEventIds = setOf("event_vault_flood"),
                ),
                contextualPrompt = "EQUALIZE VALVE",
            ),
        ),
        hazards = listOf(
            EnvHazardDef(
                id = "haz_vault_steam_vent",
                environmentId = BattlefieldEnvironmentRegistry.SUBCRAFT_VAULT.id,
                displayName = "Pressurized Steam Release",
                activationMode = HazardActivationMode.SCHEDULED,
                teamEligibility = HazardTeamEligibility.BOTH_TEAMS,
                affectedLanes = setOf(0, 2),
                cycleTurns = 3,
                warningLeadTurns = 1,
                cooldownTurns = 2,
                baseDamage = 55,
                statusEffect = StatusEffectType.ACCURACY_DOWN,
                statusTurns = 1,
                warningColor = Color(0xFF38BDF8),
                pixelVfxEffectId = "vfx_env_aftermath_smoke",
                counterplay = HazardCounterplaySpec(
                    disableByObjectId = "obj_vault_pressure_valve",
                    mitigatedByStatus = StatusEffectType.SHIELD,
                    mitigationMultiplier = 0.5f,
                    counterplayHint = "Equalize the Hydro Pressure Valve during warning turn.",
                ),
            ),
        ),
    )

    // 15. Act III: Upper Atmosphere Cloud Deck (High-altitude zero-gravity escort engagement)
    val ACT3_UPPER_ATMOSPHERE = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.ACT3_UPPER_ATMOSPHERE.id,
        displayName = "Upper Atmosphere Cloud Deck",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.UPPER_ATMOSPHERE_CLOUD_SLIPSTREAM,
            description = "High-altitude stratospheric mist ribbons streaming across Earth's sunlit curvature.",
            naturalTempoScale = 0.94f,
            maxParticles = 10,
            primaryAccent = Color(0xFF38BDF8),
            secondaryAccent = Color(0xFFBAE6FD),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.ACT3_STRATOSPHERE_JET_STREAM,
            displayName = "Stratosphere Jet Stream Sweep",
            intervalSec = 8.8f,
            durationSec = 2.5f,
            targetLayer = 1,
            accentColor = Color(0xFF7DD3FC),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.ACT3_ATMOSPHERE_SONIC_RIPPLE,
            supportedTriggers = heavyTriggers,
            pixelVfxEffectId = "vfx_env_aftermath_smoke",
            maxPulseAlpha = 0.20f,
            accentColor = Color(0xFF38BDF8),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF1D4ED8),
            rimAccent = Color(0xFFBAE6FD),
            lightShaftIntensity = 0.16f,
        ),
        objects = emptyList(),
        hazards = emptyList(),
    )

    // 16. Act III: Terra Venture Deep Space Transit (Zero-gravity orbital corridor)
    val ACT3_DEEP_SPACE_TRANSIT = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.ACT3_DEEP_SPACE_TRANSIT.id,
        displayName = "Terra Venture Deep Space Corridor",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.DEEP_SPACE_NEBULA_DRIFT,
            description = "Deep-space indigo nebula drift and distant Terra Venture hull beacons.",
            naturalTempoScale = 0.86f,
            maxParticles = 12,
            primaryAccent = Color(0xFF6366F1),
            secondaryAccent = Color(0xFF38BDF8),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.ACT3_TERRA_VENTURE_BEACON_PASS,
            displayName = "Terra Venture Signal Relay Pass",
            intervalSec = 9.6f,
            durationSec = 2.6f,
            targetLayer = 1,
            accentColor = Color(0xFF67E8F9),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.ACT3_DEEP_SPACE_WARP_ECHO,
            supportedTriggers = heavyTriggers,
            pixelVfxEffectId = "vfx_def_energy_shield",
            maxPulseAlpha = 0.22f,
            accentColor = Color(0xFF6366F1),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF131336),
            rimAccent = Color(0xFF38BDF8),
            lightShaftIntensity = 0.14f,
        ),
        objects = emptyList(),
        hazards = emptyList(),
    )

    // 17. Act III: Astro Megaship Command Bridge (Interior boarding defense deck)
    val ACT3_ASTRO_MEGASHIP_INTERIOR = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.ACT3_ASTRO_MEGASHIP_INTERIOR.id,
        displayName = "Astro Megaship Command Bridge",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.ASTRO_BRIDGE_HOLO_TELEMETRY,
            description = "Cyan holographic star-charts and defensive bulkhead diagnostics pulsing along the bridge.",
            naturalTempoScale = 0.98f,
            maxParticles = 10,
            primaryAccent = Color(0xFF06B6D4),
            secondaryAccent = Color(0xFF67E8F9),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.ACT3_MEGASHIP_SHIELD_DIAGNOSTIC,
            displayName = "Megaship Shield Matrix Diagnostic",
            intervalSec = 7.8f,
            durationSec = 2.1f,
            targetLayer = 2,
            accentColor = Color(0xFF22D3EE),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.ACT3_BRIDGE_ALERT_RIM_PULSE,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_def_energy_shield",
            maxPulseAlpha = 0.22f,
            accentColor = Color(0xFF06B6D4),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF0B253A),
            rimAccent = Color(0xFF67E8F9),
            lightShaftIntensity = 0.15f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_astro_bridge_shield_console",
                environmentId = BattlefieldEnvironmentRegistry.ACT3_ASTRO_MEGASHIP_INTERIOR.id,
                displayName = "DECA Shield Telemetry Console",
                category = EnvObjectCategory.CONSOLE_SWITCH,
                placement = EnvStagePlacement(0.11f, 0.58f, renderLayer = 3, slotKey = "LEFT_BRIDGE_CONSOLE"),
                accentColor = Color(0xFF22D3EE),
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.SHIELD_ACTING_TEAM,
                    magnitude = 120,
                    statusEffect = StatusEffectType.SHIELD,
                    statusTurns = 2,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} engages DECA's Bridge Defense Matrix — squad shielded!",
                ),
                contextualPrompt = "DECA SHIELD",
            ),
        ),
        hazards = emptyList(),
    )

    // 18. Act III: Terra Venture Rescue Shuttle Cabin (Interior boarding defense bay)
    val ACT3_CIVILIAN_SHUTTLE_INTERIOR = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id,
        displayName = "Terra Venture Rescue Shuttle Cabin",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.SHUTTLE_CABIN_EMERGENCY_STROBE,
            description = "Warm amber cabin emergency beacons and pressurized life-support vents along shelter ribs.",
            naturalTempoScale = 0.95f,
            maxParticles = 10,
            primaryAccent = Color(0xFFF59E0B),
            secondaryAccent = Color(0xFFFCD34D),
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.ACT3_SHUTTLE_CABIN_VENT_CYCLE,
            displayName = "Cabin Pressure Equalizer Cycle",
            intervalSec = 8.4f,
            durationSec = 2.2f,
            targetLayer = 2,
            accentColor = Color(0xFFFBBF24),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.ACT3_CABIN_PRESSURE_SHUDDER,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_env_aftermath_smoke",
            maxPulseAlpha = 0.21f,
            accentColor = Color(0xFFF59E0B),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF2B1C0E),
            rimAccent = Color(0xFFFBBF24),
            lightShaftIntensity = 0.15f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_shuttle_bulkhead_lock",
                environmentId = BattlefieldEnvironmentRegistry.ACT3_CIVILIAN_SHUTTLE_INTERIOR.id,
                displayName = "Passenger Bulkhead Seal",
                category = EnvObjectCategory.DOOR_MACHINERY,
                placement = EnvStagePlacement(0.11f, 0.58f, renderLayer = 3, slotKey = "LEFT_CABIN_SEAL"),
                accentColor = Color(0xFFF59E0B),
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.SHIELD_ACTING_TEAM,
                    magnitude = 115,
                    statusEffect = StatusEffectType.SHIELD,
                    statusTurns = 2,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} reinforces the Rescue Shuttle Bulkhead Seal!",
                ),
                contextualPrompt = "SEAL BULKHEAD",
            ),
        ),
        hazards = emptyList(),
    )

    // 23. Earth Prime Shattered Avenue (Ruined twilight city street with emergency Grid relay)
    val EARTH_PRIME_RUINS = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.EARTH_PRIME_RUINS.id,
        displayName = "Earth Prime Shattered Avenue",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.EARTH_PRIME_RIFT_AURORA_AND_SMOKE,
            description = "Swirling Morphin Grid rift aurora above burning skyscrapers and drifting street embers.",
            naturalTempoScale = 0.96f,
            maxParticles = 11,
            primaryAccent = Color(0xFFF97316),
            secondaryAccent = CyberCyan,
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.EARTH_PRIME_PORTAL_CRACKLE_SURGE,
            displayName = "Morphin Grid Rift Crackle",
            intervalSec = 8.6f,
            durationSec = 2.4f,
            targetLayer = 1,
            accentColor = CyberCyan,
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.RUINS_RUBBLE_AND_EMBER_SURGE,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_env_aftermath_smoke",
            maxPulseAlpha = 0.22f,
            accentColor = Color(0xFFF97316),
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF281838),
            rimAccent = Color(0xFF38BDF8),
            lightShaftIntensity = 0.15f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_earth_prime_grid_beacon",
                environmentId = BattlefieldEnvironmentRegistry.EARTH_PRIME_RUINS.id,
                displayName = "Damaged Grid Beacon Box",
                category = EnvObjectCategory.CONSOLE_SWITCH,
                placement = EnvStagePlacement(0.09f, 0.61f, renderLayer = 3, slotKey = "LEFT_RUIN_CURB"),
                accentColor = CyberCyan,
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.GRANT_ACTING_TEAM_EP,
                    magnitude = 18,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} stabilizes the Earth Prime Grid Beacon (+18 EP to squad)!",
                ),
                destructionRule = ScriptedDestructionRule(
                    authorizedScriptedEventIds = setOf("event_earth_prime_rift_collapse"),
                ),
                contextualPrompt = "STABILIZE BEACON",
            ),
        ),
        hazards = emptyList(),
    )

    // 24. Earth Prime Resistance Warehouse (Barricaded refuge interior with wall-mounted comms terminal)
    val RESISTANCE_WAREHOUSE = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.RESISTANCE_WAREHOUSE.id,
        displayName = "Earth Prime Resistance Warehouse",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.WAREHOUSE_SKYLIGHT_DUST_AND_MONITORS,
            description = "Warm sunset skylight shafts, hovering concrete dust motes, and active resistance CRT terminals.",
            naturalTempoScale = 0.88f,
            maxParticles = 9,
            primaryAccent = MorphinGold,
            secondaryAccent = CyberCyan,
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.WAREHOUSE_COMMS_UPLINK_SCAN,
            displayName = "Terra Venture Uplink Ping",
            intervalSec = 9.2f,
            durationSec = 2.3f,
            targetLayer = 2,
            accentColor = CyberCyan,
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.WAREHOUSE_RAFTER_SPARK_SHUDDER,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_env_aftermath_smoke",
            maxPulseAlpha = 0.20f,
            accentColor = MorphinGold,
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF1F2430),
            rimAccent = Color(0xFF22D3EE),
            lightShaftIntensity = 0.16f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_warehouse_barricade_lock",
                environmentId = BattlefieldEnvironmentRegistry.RESISTANCE_WAREHOUSE.id,
                displayName = "Blast Door Lock Switch",
                category = EnvObjectCategory.DOOR_MACHINERY,
                placement = EnvStagePlacement(0.10f, 0.59f, renderLayer = 3, slotKey = "LEFT_COMMS_WALL"),
                accentColor = MorphinGold,
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.SHIELD_ACTING_TEAM,
                    magnitude = 120,
                    statusEffect = StatusEffectType.SHIELD,
                    statusTurns = 2,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} engages the Warehouse Blast Barricade — squad shielded!",
                ),
                contextualPrompt = "LOCK BARRICADE",
            ),
        ),
        hazards = emptyList(),
    )

    // 25. Terra Venture Orbital Perimeter (Space colony exterior defense stage)
    val TERRA_VENTURE_ORBIT = LivingEnvironmentProfile(
        environmentId = BattlefieldEnvironmentRegistry.TERRA_VENTURE_ORBIT.id,
        displayName = "Terra Venture Orbital Perimeter",
        ambient = AmbientActivitySpec(
            motionKind = AmbientMotionKind.TERRA_VENTURE_DOME_BEACON_DRIFT,
            description = "Colony biodome navigation lights, thruster glow, and drifting starlight.",
            naturalTempoScale = 0.86f,
            maxParticles = 10,
            primaryAccent = CyberCyan,
            secondaryAccent = MorphinGold,
        ),
        periodicEvent = PeriodicEventSpec(
            eventKind = PeriodicEventKind.TERRA_VENTURE_COLONY_THRUSTER_FLARE,
            displayName = "Terra Venture Thruster Pulse",
            intervalSec = 9.8f,
            durationSec = 2.6f,
            targetLayer = 1,
            accentColor = Color(0xFF67E8F9),
        ),
        combatReactive = CombatReactiveSpec(
            reactionStyle = CombatReactionStyle.ORBITAL_SHIELD_REFRACTION_PULSE,
            supportedTriggers = allTriggers,
            pixelVfxEffectId = "vfx_def_energy_shield",
            maxPulseAlpha = 0.22f,
            accentColor = CyberCyan,
        ),
        lighting = LightingAtmosphereProfile(
            ambientTint = Color(0xFF0B1530),
            rimAccent = Color(0xFF67E8F9),
            lightShaftIntensity = 0.14f,
        ),
        objects = listOf(
            LivingEnvObjectDef(
                id = "obj_terra_venture_defense_array",
                environmentId = BattlefieldEnvironmentRegistry.TERRA_VENTURE_ORBIT.id,
                displayName = "Colony Perimeter Shield Relay",
                category = EnvObjectCategory.FORCE_FIELD_SECURITY,
                placement = EnvStagePlacement(0.11f, 0.58f, renderLayer = 3, slotKey = "LEFT_ORBITAL_NODE"),
                accentColor = CyberCyan,
                isInteractive = true,
                rangerRule = ActorInteractionRule(
                    allowed = true,
                    allowedTriggers = setOf(EnvInteractionTrigger.COMBAT_ACTION),
                    epCost = 10,
                    consumesTurn = true,
                    cooldownTurns = 3,
                    maxUsesPerEncounter = 2,
                ),
                enemyRule = ActorInteractionRule(allowed = false, enemyAiAuthorized = false),
                rangerOutcome = EnvInteractionOutcomeSpec(
                    outcomeKind = EnvOutcomeKind.SHIELD_ACTING_TEAM,
                    magnitude = 130,
                    statusEffect = StatusEffectType.SHIELD,
                    statusTurns = 2,
                    pixelVfxEffectId = "vfx_def_energy_shield",
                    summaryTemplate = "{actor} boosts the Terra Venture Perimeter Shield Relay!",
                ),
                contextualPrompt = "DOME SHIELD",
            ),
        ),
        hazards = emptyList(),
    )

    val allProfiles: List<LivingEnvironmentProfile> = listOf(
        ANGEL_GROVE_CITYSCAPE,
        TOWER_STANDARD_SPIRE,
        TOWER_ADVANCED_ABYSS,
        TOWER_EXPERT_ZEDD_CITADEL,
        MOON_FOUNDRY_DECK,
        MOON_F2_POWER_WORKSHOP,
        MOON_F3_TARGETING_GALLERY,
        MOON_F4_VOLTAGE_ARENA,
        MOON_F5_OPTICAL_SPIRE,
        MOON_THRONE_SANCTUM,
        MOON_BASE_APPROACH,
        ANGEL_GROVE_HIGHWAY,
        TURBO_SPEEDWAY,
        MOUNTAIN_CANYON,
        DESERT_FOUNDRY,
        STARLIGHT_DUNES,
        COASTAL_WIND_CLIFFS,
        SUBCRAFT_VAULT,
        ACT3_UPPER_ATMOSPHERE,
        ACT3_DEEP_SPACE_TRANSIT,
        ACT3_ASTRO_MEGASHIP_INTERIOR,
        ACT3_CIVILIAN_SHUTTLE_INTERIOR,
        EARTH_PRIME_RUINS,
        RESISTANCE_WAREHOUSE,
        TERRA_VENTURE_ORBIT,
    )

    private val byEnvironmentId: Map<String, LivingEnvironmentProfile> =
        allProfiles.associateBy { it.environmentId }

    private val allObjectsById: Map<String, LivingEnvObjectDef> =
        allProfiles.flatMap { it.objects }.associateBy { it.id }

    private val allHazardsById: Map<String, EnvHazardDef> =
        allProfiles.flatMap { it.hazards }.associateBy { it.id }

    fun profileFor(environmentId: String): LivingEnvironmentProfile =
        byEnvironmentId[environmentId] ?: ANGEL_GROVE_CITYSCAPE

    fun profileFor(spec: BattlefieldEnvironmentSpec): LivingEnvironmentProfile =
        profileFor(spec.id)

    fun objectDefFor(objectId: String): LivingEnvObjectDef? = allObjectsById[objectId]

    fun hazardDefFor(hazardId: String): EnvHazardDef? = allHazardsById[hazardId]

    fun resolveObjectDef(
        environmentId: String,
        objectId: String,
        roomBlueprint: GridDungeonRoomEnvironmentBlueprint? = null,
    ): LivingEnvObjectDef? {
        roomBlueprint?.additionalObjects?.firstOrNull { it.id == objectId }?.let { return it }
        return profileFor(environmentId).objects.firstOrNull { it.id == objectId } ?: allObjectsById[objectId]
    }

    fun resolveHazardDef(
        environmentId: String,
        hazardId: String,
        roomBlueprint: GridDungeonRoomEnvironmentBlueprint? = null,
    ): EnvHazardDef? {
        roomBlueprint?.additionalHazards?.firstOrNull { it.id == hazardId }?.let { return it }
        return profileFor(environmentId).hazards.firstOrNull { it.id == hazardId } ?: allHazardsById[hazardId]
    }

    /**
     * Builds a fresh initial [LivingEnvironmentRuntimeState] for an encounter, optionally merging
     * future [GridDungeonRoomEnvironmentBlueprint] extensions cleanly without mutating base profiles.
     */
    fun createInitialRuntimeState(
        environmentId: String,
        roomBlueprint: GridDungeonRoomEnvironmentBlueprint? = null,
    ): LivingEnvironmentRuntimeState {
        val profile = profileFor(environmentId)
        val mergedObjects = if (roomBlueprint != null && profile.supportsGridDungeonRoomOverrides) {
            profile.objects + roomBlueprint.additionalObjects
        } else {
            profile.objects
        }
        val mergedHazards = if (roomBlueprint != null && profile.supportsGridDungeonRoomOverrides) {
            profile.hazards + roomBlueprint.additionalHazards
        } else {
            profile.hazards
        }
        return LivingEnvironmentRuntimeState(
            environmentId = profile.environmentId,
            objects = mergedObjects.map { def ->
                LivingEnvObjectState(
                    defId = def.id,
                    environmentId = def.environmentId,
                    displayName = def.displayName,
                    category = def.category,
                    placement = def.placement,
                    accentColor = def.accentColor,
                    destructionState = DestructionState.INTACT,
                    isActivated = false,
                    isSecurityFieldActive = def.category == EnvObjectCategory.FORCE_FIELD_SECURITY,
                    rangerCooldownRemaining = 0,
                    enemyCooldownRemaining = 0,
                    rangerUsesRemaining = def.rangerRule.maxUsesPerEncounter,
                    enemyUsesRemaining = def.enemyRule.maxUsesPerEncounter,
                )
            },
            hazards = mergedHazards.map { def ->
                EnvHazardState(
                    defId = def.id,
                    displayName = def.displayName,
                    activationMode = def.activationMode,
                    teamEligibility = def.teamEligibility,
                    affectedLanes = def.affectedLanes,
                    isWarningActive = def.activationMode == HazardActivationMode.SCHEDULED && def.cycleTurns <= 2,
                    isTriggeredThisTurn = false,
                    turnsUntilActivation = def.cycleTurns.coerceAtLeast(1),
                    cooldownRemaining = 0,
                    isDisabledByCounterplay = false,
                    warningColor = def.warningColor,
                    counterplayHint = def.counterplay.counterplayHint,
                )
            },
            activeEncounterTurn = 1,
        )
    }
}
