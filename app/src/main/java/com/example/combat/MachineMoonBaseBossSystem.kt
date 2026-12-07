package com.example.combat

import com.example.model.PlayerProfile
import com.example.model.ZeoSignatureMechanic
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Authoritative Prompt 3 Universal Boss Invulnerability & Damage-Phase Engine for Machine Moon Base.
 *
 * Mandatory Universal Rule (enforced across ALL 6 bosses, including Giant King Mondo):
 * 1. Every boss begins INVULNERABLE (`isBossInvulnerable == true`).
 * 2. Ranger basic attacks, specials, Grid Power, weapon abilities, Ultimates, Combos, Zord moves,
 *    and ordinary damage can NEVER deal HP loss while `isBossInvulnerable == true`.
 * 3. Players satisfy the current phase's required mechanics (environmental Zeo signature mechanics
 *    and/or boss-specific counterplay).
 * 4. Completing ALL required conditions opens a VULNERABLE DAMAGE PHASE (`VULNERABLE_DAMAGE_PHASE`).
 * 5. Players deal real damage to the boss during that damage phase (clamped at the phase's transition
 *    HP threshold so mandatory transitions like Orbus's 50% enlargement or Mondo's stages cannot be bypassed).
 * 6. When the damage phase completes (threshold reached or window closes), the boss advances to the
 *    next phase and RETURNS TO INVULNERABILITY until the next phase's requirements are completed.
 * 7. Boss defeat occurs ONLY after completing the full required phase progression.
 *
 * Signature Allocations (strictly locked to Prompt 2):
 * - Floor 1 (Klank & Orbus): 1 Zeo mechanic (Pink Steam Valves) + 50% HP Orbus Enlargement transition.
 * - Floor 2 (Prince Sprocket): 1 Zeo mechanic (Yellow Power Routing) + Toy Shield + Clockwork Toy Bomb counterplay.
 * - Floor 3 (Princess Archerina): 1 Zeo mechanic (Blue Targeting Systems) + Prism Veil + Turret Decryption Chip + Prism Refract.
 * - Floor 4 (Prince Gasket): 2 Zeo mechanics (Green Voltage Overload, Yellow Power Routing) + Duel Mark + Surge Barrier + Arena Overload Cell.
 * - Floor 5 (Queen Machina): 3 Zeo mechanics (Red Optical Sync, Blue Targeting Systems, Green Voltage Overload) + Frequency Shield + Polarity-Key Synchronization.
 * - Floor 6 (King Mondo): ALL 5 Zeo mechanics + Imperial Combat, Damocles Escalation, Giant Zord Battle (9,500 base HP before Challenge mods), Final Assault
 *   + 4 ordered Zeo symbol sequences of lengths 2, 3, 4, and 5 steps (ONLY King Mondo uses sequences > 2 steps!)
 *   + continuous multi-room persistence across Throne Citadel rooms.
 */
object MachineMoonBaseBossSystem {

    const val GIANT_KING_MONDO_CHALLENGE_BASE_HP: Int = MachineMoonBasePhase5BossEngine.GIANT_KING_MONDO_BASE_HP // 9,500
    const val MONDO_STAGE_PREFIX = "mondo_stage:"
    const val MONDO_SEQ_STEP_PREFIX = "mondo_seq_step:"

    val KING_MONDO_CONNECTED_ROOMS: List<String> = listOf("M6_A1", "M6_B1", "M6_B2", "M6_C2", "M6_D2")

    fun resolveBossEncounterId(bossId: String?, roomId: String, floorNumber: Int): MachineBossEncounterId? {
        val idLower = bossId.orEmpty().lowercase()
        val roomUpper = roomId.uppercase()
        return when {
            "giant_king_mondo" in idLower -> MachineBossEncounterId.GIANT_MONDO
            "king_mondo" in idLower || "mondo" in idLower || roomUpper == "M6_B2" -> MachineBossEncounterId.MONDO
            "machina" in idLower || roomUpper == "M5_D2" -> MachineBossEncounterId.MACHINA
            "gasket" in idLower || roomUpper == "M4_D2" -> MachineBossEncounterId.GASKET
            "archerina" in idLower || roomUpper == "M3_D2" -> MachineBossEncounterId.ARCHERINA
            "sprocket" in idLower || roomUpper == "M2_D2" -> MachineBossEncounterId.SPROCKET
            "klank" in idLower || "orbus" in idLower || roomUpper == "M1_C3" -> MachineBossEncounterId.KLANK_ORBUS
            else -> null
        }
    }

    /**
     * Authoritative phase blueprints for each of the 6 Machine Moon Base bosses.
     * Note: Number of signature mechanics != number of damage phases; each boss uses
     * its established mechanics integrated into the universal invulnerability/damage-phase cycle.
     */
    fun buildPhasesForBoss(encounterId: MachineBossEncounterId): List<BossPhaseBlueprint> = when (encounterId) {
        // FLOOR 1: Klank & Orbus (1 Zeo mechanic: Pink Steam Valves + 50% HP Orbus Enlargement)
        MachineBossEncounterId.KLANK_ORBUS -> listOf(
            BossPhaseBlueprint(
                phaseNumber = 1,
                stageTitle = "Phase 1 — Foundry Gatekeepers (Steam Barrier)",
                hpThresholdStopFraction = 0.50f, // Strictly protects 50% HP Orbus enlargement transition!
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f1_p1_steam_vent",
                        label = "Equalize Foundry Steam Manifold",
                        zeoMechanic = ZeoSignatureMechanic.PINK_STEAM_VALVES,
                        signatureTag = "PINK_STEAM",
                        diegeticPrompt = "Vent the foundry's pressurized steam valves to shatter Klank's thermal barrier.",
                    ),
                ),
                requireStrictOrder = false,
                damagePhaseDurationTurns = 2,
                triggersOrbusEnlargement = true,
            ),
            BossPhaseBlueprint(
                phaseNumber = 2,
                stageTitle = "Phase 2 — Enlarged Orbus Rampage",
                hpThresholdStopFraction = 0f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f1_p2_overpressure_vent",
                        label = "Blow Smelter Pressure Release",
                        zeoMechanic = ZeoSignatureMechanic.PINK_STEAM_VALVES,
                        signatureTag = "PINK_STEAM_ENLARGED",
                        diegeticPrompt = "Vent the high-pressure foundry steam lock to stagger Enlarged Orbus and open his armor.",
                    ),
                ),
                requireStrictOrder = false,
                damagePhaseDurationTurns = 2,
            ),
        )

        // FLOOR 2: Prince Sprocket (1 Zeo mechanic: Yellow Power Routing + Toy Shield + Bomb Counterplay)
        MachineBossEncounterId.SPROCKET -> listOf(
            BossPhaseBlueprint(
                phaseNumber = 1,
                stageTitle = "Phase 1 — Toy Shield & Playroom Bomb",
                hpThresholdStopFraction = 0.45f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f2_p1_power_route",
                        label = "Reroute Playroom Power Bus (Drop Toy Shield)",
                        zeoMechanic = ZeoSignatureMechanic.YELLOW_POWER_ROUTING,
                        isBossSignatureMechanic = true,
                        signatureTag = "TOY_SHIELD",
                        diegeticPrompt = "Re-route Yellow Power conduits to drain Prince Sprocket's Toy Shield.",
                    ),
                    BossPhaseConditionDef(
                        id = "f2_p1_bomb_counter",
                        label = "Counter Clockwork Toy Bomb",
                        zeoMechanic = null,
                        isBossSignatureMechanic = true,
                        signatureTag = "TOY_BOMB",
                        diegeticPrompt = "Defuse or redirect Sprocket's Clockwork Toy Bomb back into his throne to crack his guard.",
                    ),
                ),
                requireStrictOrder = false,
                damagePhaseDurationTurns = 2,
            ),
            BossPhaseBlueprint(
                phaseNumber = 2,
                stageTitle = "Phase 2 — Overclocked Gadgetry Throne",
                hpThresholdStopFraction = 0f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f2_p2_power_route",
                        label = "Sever Toy Shield Aux Conduit",
                        zeoMechanic = ZeoSignatureMechanic.YELLOW_POWER_ROUTING,
                        isBossSignatureMechanic = true,
                        signatureTag = "TOY_SHIELD",
                        diegeticPrompt = "Cut Yellow auxiliary power routing to collapse Sprocket's reinforced Toy Shield.",
                    ),
                    BossPhaseConditionDef(
                        id = "f2_p2_bomb_counter",
                        label = "Deflect Mega Toy Bomb",
                        zeoMechanic = null,
                        isBossSignatureMechanic = true,
                        signatureTag = "TOY_BOMB",
                        diegeticPrompt = "Counter Sprocket's escalated Clockwork Toy Bomb to expose his throne.",
                    ),
                ),
                requireStrictOrder = false,
                damagePhaseDurationTurns = 2,
            ),
        )

        // FLOOR 3: Princess Archerina (1 Zeo mechanic: Blue Targeting Systems + Prism Veil + Turret Decryption Chip + Prism Refract)
        MachineBossEncounterId.ARCHERINA -> listOf(
            BossPhaseBlueprint(
                phaseNumber = 1,
                stageTitle = "Phase 1 — Prism Veil & Courtyard Turret Net",
                hpThresholdStopFraction = 0.50f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f3_p1_turret_decryption",
                        label = "Deploy Turret Decryption Chip (Targeting Hijack)",
                        zeoMechanic = ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS,
                        isBossSignatureMechanic = true,
                        signatureTag = "TURRET_DECRYPTION_CHIP",
                        diegeticPrompt = "Link the Turret Decryption Chip into the Blue targeting matrix to jam Archerina's turret grid.",
                    ),
                    BossPhaseConditionDef(
                        id = "f3_p1_prism_refract",
                        label = "Trigger Prism Refract (Pierce Prism Veil)",
                        zeoMechanic = null,
                        isBossSignatureMechanic = true,
                        signatureTag = "PRISM_REFRACT",
                        diegeticPrompt = "Align the courtyard prism emitter to trigger Prism Refract and shatter Prism Veil.",
                    ),
                ),
                requireStrictOrder = false,
                damagePhaseDurationTurns = 2,
            ),
            BossPhaseBlueprint(
                phaseNumber = 2,
                stageTitle = "Phase 2 — Heart-Piercer Telemetry Lock",
                hpThresholdStopFraction = 0f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f3_p2_turret_decryption",
                        label = "Scramble Tracking Array (Turret Decryption)",
                        zeoMechanic = ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS,
                        isBossSignatureMechanic = true,
                        signatureTag = "TURRET_DECRYPTION_CHIP",
                        diegeticPrompt = "Re-scramble Blue targeting fire-control before Archerina completes Heart-Piercer lock.",
                    ),
                    BossPhaseConditionDef(
                        id = "f3_p2_prism_refract",
                        label = "Refract Sovereign Prism Veil",
                        zeoMechanic = null,
                        isBossSignatureMechanic = true,
                        signatureTag = "PRISM_REFRACT",
                        diegeticPrompt = "Bounce redirected turret beams through Prism Refract to shatter her final Prism Veil.",
                    ),
                ),
                requireStrictOrder = false,
                damagePhaseDurationTurns = 2,
            ),
        )

        // FLOOR 4: Prince Gasket (2 Zeo mechanics: Green Voltage Overload + Yellow Power Routing + Duel Mark + Surge Barrier + Arena Overload Cell)
        MachineBossEncounterId.GASKET -> listOf(
            BossPhaseBlueprint(
                phaseNumber = 1,
                stageTitle = "Phase 1 — Arena Duel Mark & Surge Barrier",
                hpThresholdStopFraction = 0.45f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f4_p1_power_routing",
                        label = "Divert Arena Surge Bus (Weaken Surge Barrier)",
                        zeoMechanic = ZeoSignatureMechanic.YELLOW_POWER_ROUTING,
                        isBossSignatureMechanic = true,
                        signatureTag = "SURGE_BARRIER",
                        diegeticPrompt = "Re-route Yellow arena power rails to starve Prince Gasket's Surge Barrier.",
                    ),
                    BossPhaseConditionDef(
                        id = "f4_p1_arena_overload",
                        label = "Detonate Arena Overload Cell (Break Duel Stance)",
                        zeoMechanic = ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD,
                        isBossSignatureMechanic = true,
                        signatureTag = "ARENA_OVERLOAD_CELL",
                        diegeticPrompt = "Discharge Green high-voltage through the Arena Overload Cell to shatter Surge Barrier and disrupt Duel Mark.",
                    ),
                ),
                requireStrictOrder = false,
                damagePhaseDurationTurns = 2,
            ),
            BossPhaseBlueprint(
                phaseNumber = 2,
                stageTitle = "Phase 2 — Colosseum High-Voltage Duel",
                hpThresholdStopFraction = 0f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f4_p2_power_routing",
                        label = "Trip Arena Power Breakers",
                        zeoMechanic = ZeoSignatureMechanic.YELLOW_POWER_ROUTING,
                        isBossSignatureMechanic = true,
                        signatureTag = "SURGE_BARRIER",
                        diegeticPrompt = "Divert Yellow conduit current away from Gasket's overcharged Surge Barrier.",
                    ),
                    BossPhaseConditionDef(
                        id = "f4_p2_arena_overload",
                        label = "Overload Central Capacitor Cell",
                        zeoMechanic = ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD,
                        isBossSignatureMechanic = true,
                        signatureTag = "ARENA_OVERLOAD_CELL",
                        diegeticPrompt = "Trigger Green Voltage Overload on the Arena Overload Cell to drop Gasket's armor completely.",
                    ),
                ),
                requireStrictOrder = false,
                damagePhaseDurationTurns = 2,
            ),
        )

        // FLOOR 5: Queen Machina (3 Zeo mechanics: Red Optical Sync + Blue Targeting Systems + Green Voltage Overload + Frequency Shield + Polarity-Key Sync)
        MachineBossEncounterId.MACHINA -> listOf(
            BossPhaseBlueprint(
                phaseNumber = 1,
                stageTitle = "Phase 1 — Orbital Frequency Shield",
                hpThresholdStopFraction = 0.50f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f5_p1_blue_targeting",
                        label = "Jam Orbital Satellite Uplink",
                        zeoMechanic = ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS,
                        signatureTag = "ORBITAL_TARGETING",
                        diegeticPrompt = "Scramble Blue orbital targeting uplinks feeding Queen Machina's defense grid.",
                    ),
                    BossPhaseConditionDef(
                        id = "f5_p1_red_polarity_sync",
                        label = "Synchronize Polarity-Key Frequency",
                        zeoMechanic = ZeoSignatureMechanic.RED_OPTICAL_SYNC,
                        isBossSignatureMechanic = true,
                        signatureTag = "POLARITY_KEY_SYNC",
                        diegeticPrompt = "Align the Red optical emitter with Queen Machina's active polarity key to collapse her Frequency Shield.",
                    ),
                ),
                requireStrictOrder = false,
                damagePhaseDurationTurns = 2,
            ),
            BossPhaseBlueprint(
                phaseNumber = 2,
                stageTitle = "Phase 2 — Sovereign Harmonic Lattice",
                hpThresholdStopFraction = 0f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f5_p2_green_overload",
                        label = "Overload Spire Capacitor Pylons",
                        zeoMechanic = ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD,
                        signatureTag = "SPIRE_VOLTAGE",
                        diegeticPrompt = "Surge Green capacitor voltage to disable Queen Machina's auxiliary shield relays.",
                    ),
                    BossPhaseConditionDef(
                        id = "f5_p2_blue_targeting",
                        label = "Sever Orbital Rangefinders",
                        zeoMechanic = ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS,
                        signatureTag = "ORBITAL_TARGETING",
                        diegeticPrompt = "Lock out Blue satellite targeting arrays supporting the Spire sanctum.",
                    ),
                    BossPhaseConditionDef(
                        id = "f5_p2_red_polarity_sync",
                        label = "Complete Inverted Polarity-Key Sync",
                        zeoMechanic = ZeoSignatureMechanic.RED_OPTICAL_SYNC,
                        isBossSignatureMechanic = true,
                        signatureTag = "POLARITY_KEY_SYNC",
                        diegeticPrompt = "Match Queen Machina's inverted polarity via Red Optical Frequency Sync to shatter her Sovereign Frequency Shield.",
                    ),
                ),
                requireStrictOrder = false,
                damagePhaseDurationTurns = 2,
            ),
        )

        // FLOOR 6 FINAL BOSS: King Mondo & Giant King Mondo
        // Incorporates ALL 5 Zeo signature mechanics + 4 ordered sequences of lengths 2, 3, 4, and 5
        // Integrated with Imperial Combat, Damocles Escalation, Giant Zord Battle, and Final Assault!
        MachineBossEncounterId.MONDO, MachineBossEncounterId.GIANT_MONDO -> listOf(
            // Stage 1 — Imperial Combat: 2-step ordered Zeo sequence
            BossPhaseBlueprint(
                phaseNumber = 1,
                stageTitle = "Stage 1 — Imperial Combat (2-Symbol Sequence)",
                hpThresholdStopFraction = 0.55f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f6_s1_step1_pink",
                        label = "Imperial Steam Bleed",
                        zeoMechanic = ZeoSignatureMechanic.PINK_STEAM_VALVES,
                        signatureTag = "MONDO_SEQ_1",
                        diegeticPrompt = "Activate the Pink Oval steam manifold first.",
                    ),
                    BossPhaseConditionDef(
                        id = "f6_s1_step2_yellow",
                        label = "Throne Conduit Divert",
                        zeoMechanic = ZeoSignatureMechanic.YELLOW_POWER_ROUTING,
                        signatureTag = "MONDO_SEQ_2",
                        diegeticPrompt = "Follow with Yellow Stacked-Bars power routing to drop Mondo's Imperial barrier.",
                    ),
                ),
                requireStrictOrder = true,
                damagePhaseDurationTurns = 2,
                triggersDamoclesEscalation = true,
            ),
            // Stage 2 — Damocles Escalation: 3-step ordered Zeo sequence
            BossPhaseBlueprint(
                phaseNumber = 2,
                stageTitle = "Stage 2 — Damocles Escalation (3-Symbol Sequence)",
                hpThresholdStopFraction = 0f, // Completing Stage 2 defeats Ranger-scale Mondo & launches Giant Zord Battle!
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f6_s2_step1_yellow",
                        label = "Damocles Bus Routing",
                        zeoMechanic = ZeoSignatureMechanic.YELLOW_POWER_ROUTING,
                        signatureTag = "DAMOCLES_1",
                        diegeticPrompt = "Route Yellow throne power away from the Sword of Damocles.",
                    ),
                    BossPhaseConditionDef(
                        id = "f6_s2_step2_blue",
                        label = "Citadel Targeting Lock",
                        zeoMechanic = ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS,
                        signatureTag = "DAMOCLES_2",
                        diegeticPrompt = "Disrupt Blue Citadel targeting sensors.",
                    ),
                    BossPhaseConditionDef(
                        id = "f6_s2_step3_green",
                        label = "Damocles Conduit Overload",
                        zeoMechanic = ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD,
                        signatureTag = "DAMOCLES_3",
                        diegeticPrompt = "Discharge Green Voltage Overload to disrupt Damocles Escalation.",
                    ),
                ),
                requireStrictOrder = true,
                damagePhaseDurationTurns = 2,
                triggersDamoclesEscalation = true,
            ),
            // Stage 3 — Giant Zord Battle: 4-step ordered Zeo sequence
            BossPhaseBlueprint(
                phaseNumber = 3,
                stageTitle = "Stage 3 — Giant Zord Battle (4-Symbol Sequence)",
                hpThresholdStopFraction = 0.35f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f6_s3_step1_pink",
                        label = "Lunar Core Pressure Vent",
                        zeoMechanic = ZeoSignatureMechanic.PINK_STEAM_VALVES,
                        signatureTag = "GIANT_1",
                        diegeticPrompt = "Vent Pink thermal stabilizers around Giant King Mondo.",
                    ),
                    BossPhaseConditionDef(
                        id = "f6_s3_step2_blue",
                        label = "Orbital Targeting Scramble",
                        zeoMechanic = ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS,
                        signatureTag = "GIANT_2",
                        diegeticPrompt = "Break Blue giant fire-control lock.",
                    ),
                    BossPhaseConditionDef(
                        id = "f6_s3_step3_green",
                        label = "Colossus Arc Overload",
                        zeoMechanic = ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD,
                        signatureTag = "GIANT_3",
                        diegeticPrompt = "Overload Green lunar capacitor relays.",
                    ),
                    BossPhaseConditionDef(
                        id = "f6_s3_step4_red",
                        label = "Zeo Optical Resonance",
                        zeoMechanic = ZeoSignatureMechanic.RED_OPTICAL_SYNC,
                        signatureTag = "GIANT_4",
                        diegeticPrompt = "Synchronize Red optical resonance to stagger Giant King Mondo.",
                    ),
                ),
                requireStrictOrder = true,
                damagePhaseDurationTurns = 2,
                isGiantZordStage = true,
            ),
            // Stage 4 — Final Assault: 5-step ordered Zeo sequence (all 5 Zeo signature mechanics!)
            BossPhaseBlueprint(
                phaseNumber = 4,
                stageTitle = "Stage 4 — Final Assault (5-Symbol Sequence)",
                hpThresholdStopFraction = 0f,
                requiredConditions = listOf(
                    BossPhaseConditionDef(
                        id = "f6_s4_step1_pink",
                        label = "Zeo I — Steam Stabilization",
                        zeoMechanic = ZeoSignatureMechanic.PINK_STEAM_VALVES,
                        signatureTag = "FINAL_1",
                        diegeticPrompt = "Step 1: Pink Oval — Steam Valves.",
                    ),
                    BossPhaseConditionDef(
                        id = "f6_s4_step2_yellow",
                        label = "Zeo II — Power Routing",
                        zeoMechanic = ZeoSignatureMechanic.YELLOW_POWER_ROUTING,
                        signatureTag = "FINAL_2",
                        diegeticPrompt = "Step 2: Yellow Stacked Bars — Power Routing.",
                    ),
                    BossPhaseConditionDef(
                        id = "f6_s4_step3_blue",
                        label = "Zeo III — Targeting Calibration",
                        zeoMechanic = ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS,
                        signatureTag = "FINAL_3",
                        diegeticPrompt = "Step 3: Blue Triangle — Targeting Systems.",
                    ),
                    BossPhaseConditionDef(
                        id = "f6_s4_step4_green",
                        label = "Zeo IV — Voltage Overload",
                        zeoMechanic = ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD,
                        signatureTag = "FINAL_4",
                        diegeticPrompt = "Step 4: Green Rectangle — Voltage Overload.",
                    ),
                    BossPhaseConditionDef(
                        id = "f6_s4_step5_red",
                        label = "Zeo V — Optical Synchronization",
                        zeoMechanic = ZeoSignatureMechanic.RED_OPTICAL_SYNC,
                        signatureTag = "FINAL_5",
                        diegeticPrompt = "Step 5: Red Star — Optical Frequency Synchronization.",
                    ),
                ),
                requireStrictOrder = true,
                damagePhaseDurationTurns = 3,
                isGiantZordStage = true,
                isFinalAssaultStage = true,
            ),
        )
    }

    /**
     * Initializes a Machine Moon Base boss encounter in its mandatory starting INVULNERABLE state.
     * For King Mondo, restores any persisted continuous multi-room stage & completed sequence steps
     * from the current weekly run (`PlayerProfile.gridDungeonWeeklyClearedRooms`)!
     */
    fun initializeBossState(
        bossId: String?,
        roomId: String,
        floorNumber: Int,
        allies: List<CombatUnit>,
        profile: PlayerProfile? = null,
    ): MachineBossCombatState? {
        val encounterId = resolveBossEncounterId(bossId, roomId, floorNumber) ?: return null
        val phases = buildPhasesForBoss(encounterId)

        // Restore King Mondo's continuous multi-room stage & sequence progress if saved this week
        var restoredPhaseIdx = if (encounterId == MachineBossEncounterId.GIANT_MONDO) 2 else 0
        val restoredCompleted = mutableListOf<String>()
        if (encounterId == MachineBossEncounterId.MONDO || encounterId == MachineBossEncounterId.GIANT_MONDO) {
            val flags = profile?.gridDungeonWeeklyClearedRooms?.keys.orEmpty()
            val savedStage = flags.firstOrNull { it.startsWith(MONDO_STAGE_PREFIX) }
                ?.removePrefix(MONDO_STAGE_PREFIX)?.toIntOrNull()
            if (savedStage != null && savedStage in phases.indices) {
                restoredPhaseIdx = if (encounterId == MachineBossEncounterId.GIANT_MONDO) {
                    max(2, savedStage)
                } else {
                    savedStage.coerceIn(0, 1)
                }
            }
            val activeBlueprint = phases[restoredPhaseIdx]
            activeBlueprint.requiredConditions.forEach { cond ->
                if ("$MONDO_SEQ_STEP_PREFIX${cond.id}" in flags) {
                    restoredCompleted += cond.id
                }
            }
        }

        val duelTarget = if (encounterId == MachineBossEncounterId.GASKET) {
            allies.firstOrNull { it.isAlive }?.id
        } else null

        val allAlreadyDone = phases[restoredPhaseIdx].let { bp ->
            if (bp.requireStrictOrder) {
                restoredCompleted == bp.requiredConditions.map { it.id }
            } else {
                bp.requiredConditions.all { it.id in restoredCompleted }
            }
        }

        return MachineBossCombatState(
            encounterId = encounterId,
            roomId = roomId.uppercase(),
            floorNumber = encounterId.floorNumber,
            phases = phases,
            currentPhaseIndex = restoredPhaseIdx,
            damagePhaseState = if (allAlreadyDone) BossDamagePhaseState.VULNERABLE_DAMAGE_PHASE else BossDamagePhaseState.INVULNERABLE,
            completedConditionIds = restoredCompleted,
            damagePhaseTurnsRemaining = if (allAlreadyDone) phases[restoredPhaseIdx].damagePhaseDurationTurns else 0,
            toyShieldActive = encounterId == MachineBossEncounterId.SPROCKET,
            prismVeilActive = encounterId == MachineBossEncounterId.ARCHERINA,
            duelMarkAllyId = duelTarget,
            surgeBarrierActive = encounterId == MachineBossEncounterId.GASKET,
            frequencyShieldActive = encounterId == MachineBossEncounterId.MACHINA,
            activePolarityKey = if (encounterId == MachineBossEncounterId.MACHINA) "ALPHA" else "",
            damoclesEscalationActive = restoredPhaseIdx >= 1 &&
                (encounterId == MachineBossEncounterId.MONDO || encounterId == MachineBossEncounterId.GIANT_MONDO),
            mondoConnectedRoomIds = if (encounterId == MachineBossEncounterId.MONDO || encounterId == MachineBossEncounterId.GIANT_MONDO) {
                KING_MONDO_CONNECTED_ROOMS
            } else emptyList(),
            lastFeedbackMessage = "${encounterId.bossName} is INVULNERABLE — complete the environmental encounter mechanics to open a damage phase!",
        )
    }

    /**
     * Transitions King Mondo's encounter seamlessly into Stage 3 (Giant Zord Battle, 4-step ordered sequence)
     * while preserving invulnerability enforcement for Giant King Mondo.
     */
    fun enterGiantKingMondoStage(currentState: MachineBossCombatState?): MachineBossCombatState {
        val phases = buildPhasesForBoss(MachineBossEncounterId.GIANT_MONDO)
        val stage3Idx = 2.coerceIn(0, phases.lastIndex)
        return (currentState ?: MachineBossCombatState(
            encounterId = MachineBossEncounterId.GIANT_MONDO,
            roomId = "M6_B2",
            floorNumber = 6,
            phases = phases,
        )).copy(
            encounterId = MachineBossEncounterId.GIANT_MONDO,
            phases = phases,
            currentPhaseIndex = stage3Idx,
            damagePhaseState = BossDamagePhaseState.INVULNERABLE,
            completedConditionIds = emptyList(),
            damagePhaseTurnsRemaining = 0,
            damoclesEscalationActive = true,
            mondoConnectedRoomIds = KING_MONDO_CONNECTED_ROOMS,
            lastFeedbackMessage = "GIANT KING MONDO AWAKENS (INVULNERABLE)! Complete the 4-symbol ordered Zeo sequence in the environment!",
        )
    }

    // ============================================================================================
    // MECHANIC COMPLETION & ORDERED ZEO SEQUENCE EVALUATION
    // ============================================================================================

    data class BossMechanicAttemptResult(
        val updatedState: MachineBossCombatState,
        val succeeded: Boolean,
        val openedDamagePhase: Boolean,
        val logMessage: String,
        val animHook: Prompt3CombatAnimHook,
        val persistedMondoKeys: Set<String> = emptySet(),
    )

    /**
     * Attempts to satisfy a boss phase condition by [conditionId] OR by matching [zeoMechanic] / [signatureTag].
     * Enforces strict ordering whenever `activePhase.requireStrictOrder == true` (King Mondo's 2/3/4/5 sequences):
     * - Completing a mechanic out of order returns `succeeded = false` and does NOT advance sequence progress!
     * - Completing the final required condition immediately opens `VULNERABLE_DAMAGE_PHASE`!
     */
    fun attemptBossCondition(
        state: MachineBossCombatState,
        conditionId: String? = null,
        zeoMechanic: ZeoSignatureMechanic? = null,
        signatureTag: String? = null,
        turnNumber: Int = 1,
    ): BossMechanicAttemptResult {
        if (state.damagePhaseState == BossDamagePhaseState.DEFEATED) {
            return BossMechanicAttemptResult(
                updatedState = state,
                succeeded = false,
                openedDamagePhase = false,
                logMessage = "${state.encounterId.bossName} has already been defeated.",
                animHook = Prompt3CombatAnimHook.BOSS_DEFEAT,
            )
        }
        if (state.damagePhaseState == BossDamagePhaseState.VULNERABLE_DAMAGE_PHASE) {
            return BossMechanicAttemptResult(
                updatedState = state,
                succeeded = false,
                openedDamagePhase = false,
                logMessage = "${state.encounterId.bossName} is already VULNERABLE — press the attack!",
                animHook = Prompt3CombatAnimHook.BOSS_DAMAGE_PHASE_OPEN,
            )
        }

        val phase = state.activePhase
        val matchedCondition = when {
            conditionId != null -> phase.requiredConditions.firstOrNull { it.id == conditionId }
            signatureTag != null -> phase.requiredConditions.firstOrNull {
                it.signatureTag.equals(signatureTag, ignoreCase = true) && it.id !in state.completedConditionIds
            }
            zeoMechanic != null -> {
                if (phase.requireStrictOrder) {
                    // For ordered sequences, find if the supplied Zeo symbol matches the NEXT expected step
                    val nextStep = phase.requiredConditions.getOrNull(state.completedConditionIds.size)
                    if (nextStep?.zeoMechanic == zeoMechanic) {
                        nextStep
                    } else {
                        // Out-of-order attempt!
                        return BossMechanicAttemptResult(
                            updatedState = state.copy(
                                lastFeedbackMessage = "SEQUENCE MISMATCH! ${zeoMechanic.symbolName} activated out of order — observe the environmental Zeo sequence!",
                            ),
                            succeeded = false,
                            openedDamagePhase = false,
                            logMessage = "SEQUENCE MISMATCH! ${zeoMechanic.symbolName} (${zeoMechanic.mechanicName}) was triggered out of order — sequence progress unchanged.",
                            animHook = Prompt3CombatAnimHook.BOSS_MECHANIC_FAILURE,
                        )
                    }
                } else {
                    phase.requiredConditions.firstOrNull {
                        it.zeoMechanic == zeoMechanic && it.id !in state.completedConditionIds
                    }
                }
            }
            else -> null
        }

        if (matchedCondition == null) {
            return BossMechanicAttemptResult(
                updatedState = state.copy(
                    lastFeedbackMessage = "That mechanism has no unresolved effect on ${state.encounterId.bossName} right now.",
                ),
                succeeded = false,
                openedDamagePhase = false,
                logMessage = "Mechanic did not match an unresolved phase requirement for ${state.encounterId.bossName}.",
                animHook = Prompt3CombatAnimHook.BOSS_MECHANIC_FAILURE,
            )
        }

        // Strict ordering check when conditionId was explicitly supplied for an ordered boss (King Mondo)
        if (phase.requireStrictOrder) {
            val expectedNext = phase.requiredConditions.getOrNull(state.completedConditionIds.size)
            if (expectedNext == null || expectedNext.id != matchedCondition.id) {
                return BossMechanicAttemptResult(
                    updatedState = state.copy(
                        lastFeedbackMessage = "SEQUENCE OUT OF ORDER! Complete the displayed environmental Zeo symbols in exact order.",
                    ),
                    succeeded = false,
                    openedDamagePhase = false,
                    logMessage = "OUT-OF-ORDER SEQUENCE! ${matchedCondition.label} did not match the next required Zeo symbol.",
                    animHook = Prompt3CombatAnimHook.BOSS_MECHANIC_FAILURE,
                )
            }
        }

        if (matchedCondition.id in state.completedConditionIds) {
            return BossMechanicAttemptResult(
                updatedState = state,
                succeeded = false,
                openedDamagePhase = false,
                logMessage = "${matchedCondition.label} is already completed for this phase.",
                animHook = Prompt3CombatAnimHook.BOSS_MECHANIC_SUCCESS,
            )
        }

        val nextCompleted = state.completedConditionIds + matchedCondition.id
        var nextState = state.copy(completedConditionIds = nextCompleted)

        // Update boss-specific mechanic flags cleanly!
        nextState = when (matchedCondition.signatureTag) {
            "TOY_SHIELD" -> nextState.copy(toyShieldActive = false)
            "TOY_BOMB" -> nextState.copy(sprocketBombCounteredThisPhase = true)
            "TURRET_DECRYPTION_CHIP" -> nextState.copy(turretDecryptionApplied = true)
            "PRISM_REFRACT" -> nextState.copy(prismVeilActive = false, prismRefractTriggered = true)
            "SURGE_BARRIER" -> nextState.copy(surgeBarrierActive = false)
            "ARENA_OVERLOAD_CELL" -> nextState.copy(arenaOverloadCellTriggered = true, surgeBarrierActive = false)
            "POLARITY_KEY_SYNC" -> nextState.copy(frequencyShieldActive = false, polaritySynchronized = true)
            else -> nextState
        }

        val persistKeys = mutableSetOf<String>()
        if (state.encounterId == MachineBossEncounterId.MONDO || state.encounterId == MachineBossEncounterId.GIANT_MONDO) {
            persistKeys += "$MONDO_STAGE_PREFIX${state.currentPhaseIndex}"
            persistKeys += "$MONDO_SEQ_STEP_PREFIX${matchedCondition.id}"
        }

        val allSatisfied = nextState.allCurrentConditionsSatisfied
        return if (allSatisfied) {
            val openedState = nextState.copy(
                damagePhaseState = BossDamagePhaseState.VULNERABLE_DAMAGE_PHASE,
                damagePhaseTurnsRemaining = phase.damagePhaseDurationTurns,
                damagePhaseOpenedCount = state.damagePhaseOpenedCount + 1,
                lastFeedbackMessage = "DAMAGE PHASE OPEN! ${state.encounterId.bossName} is VULNERABLE for ${phase.damagePhaseDurationTurns} turns — strike now!",
            )
            BossMechanicAttemptResult(
                updatedState = openedState,
                succeeded = true,
                openedDamagePhase = true,
                logMessage = "MECHANIC COMPLETE (${matchedCondition.label})! ${state.encounterId.bossName}'s defenses collapsed — DAMAGE PHASE OPEN (${phase.damagePhaseDurationTurns} turns)!",
                animHook = Prompt3CombatAnimHook.BOSS_DAMAGE_PHASE_OPEN,
                persistedMondoKeys = persistKeys,
            )
        } else {
            val remaining = phase.requiredConditions.size - nextCompleted.size
            val progressState = nextState.copy(
                lastFeedbackMessage = "MECHANIC SUCCEEDED: ${matchedCondition.label} ($remaining condition(s) remaining before vulnerability).",
            )
            BossMechanicAttemptResult(
                updatedState = progressState,
                succeeded = true,
                openedDamagePhase = false,
                logMessage = "BOSS MECHANIC SUCCEEDED: ${matchedCondition.label}! ($remaining unresolved condition(s) remain.)",
                animHook = Prompt3CombatAnimHook.BOSS_MECHANIC_SUCCESS,
                persistedMondoKeys = persistKeys,
            )
        }
    }

    // ============================================================================================
    // IRONCLAD DAMAGE PIPELINE GUARD & PHASE ADVANCEMENT
    // ============================================================================================

    data class BossDamageResolution(
        val updatedBossUnit: CombatUnit,
        val updatedBossState: MachineBossCombatState,
        val effectiveDamageApplied: Int,
        val wasBlockedByInvulnerability: Boolean,
        val triggeredPhaseAdvance: Boolean,
        val triggeredOrbusEnlargement: Boolean,
        val triggeredDamoclesEscalation: Boolean,
        val logMessages: List<String>,
        val animEvents: List<Prompt3AnimEventRecord>,
    )

    /**
     * Authoritative damage guard for Machine Moon Base bosses.
     * - If `bossState.isBossInvulnerable` is TRUE -> deals ZERO HP loss (0 damage), emits
     *   `BOSS_INVULNERABLE_BLOCK`, and returns the boss with identical HP!
     * - If `bossState.isBossInvulnerable` is FALSE -> applies real HP damage clamped at the current
     *   phase's `hpThresholdStopFraction` (e.g., 50% for Klank & Orbus Phase 1 -> triggers Orbus enlargement!).
     * - When the threshold is reached, immediately transitions to the next phase and restores INVULNERABILITY!
     */
    fun applyBossGuardedDamage(
        bossUnit: CombatUnit,
        rawIncomingDamage: Int,
        bossState: MachineBossCombatState,
        allies: List<CombatUnit>,
        turnNumber: Int,
    ): BossDamageResolution {
        if (bossState.isBossInvulnerable) {
            return BossDamageResolution(
                updatedBossUnit = bossUnit,
                updatedBossState = bossState.copy(
                    lastFeedbackMessage = "INVULNERABLE! ${bossUnit.name} took 0 DMG — complete the room's encounter mechanics first!",
                ),
                effectiveDamageApplied = 0,
                wasBlockedByInvulnerability = true,
                triggeredPhaseAdvance = false,
                triggeredOrbusEnlargement = false,
                triggeredDamoclesEscalation = false,
                logMessages = listOf("INVULNERABLE! ${bossUnit.name} deflected the attack (0 DMG) — satisfy encounter mechanics to open a Damage Phase!"),
                animEvents = listOf(
                    Prompt3AnimEventRecord(Prompt3CombatAnimHook.BOSS_INVULNERABLE_BLOCK, bossUnit.id, null, "Blocked $rawIncomingDamage DMG", turnNumber),
                ),
            )
        }

        if (rawIncomingDamage <= 0) {
            return BossDamageResolution(
                updatedBossUnit = bossUnit,
                updatedBossState = bossState,
                effectiveDamageApplied = 0,
                wasBlockedByInvulnerability = false,
                triggeredPhaseAdvance = false,
                triggeredOrbusEnlargement = false,
                triggeredDamoclesEscalation = false,
                logMessages = emptyList(),
                animEvents = emptyList(),
            )
        }

        val phase = bossState.activePhase
        val stopHpFloor = if (phase.hpThresholdStopFraction > 0f && bossState.currentPhaseIndex < bossState.phases.lastIndex) {
            max(1, (bossUnit.maxHp * phase.hpThresholdStopFraction).roundToInt())
        } else {
            0
        }

        // Apply barrier absorption + HP loss, clamped at stopHpFloor so mandatory phase transitions cannot be skipped
        var remainingDmg = rawIncomingDamage
        var nextBarrier = bossUnit.barrierShieldHp
        if (nextBarrier > 0) {
            val absorbed = minOf(nextBarrier, remainingDmg)
            nextBarrier -= absorbed
            remainingDmg -= absorbed
        }
        val targetHp = (bossUnit.hp - remainingDmg).coerceAtLeast(stopHpFloor)
        val actualHpLoss = (bossUnit.hp - targetHp).coerceAtLeast(0)
        val effectiveTotal = actualHpLoss + (bossUnit.barrierShieldHp - nextBarrier)

        var nextBoss = bossUnit.copy(
            hp = targetHp,
            barrierShieldHp = nextBarrier,
        )
        var nextState = bossState
        val logs = mutableListOf<String>()
        val events = mutableListOf<Prompt3AnimEventRecord>()
        var advanced = false
        var orbusEnlarged = false
        var damoclesStarted = false

        // Check Boss Defeat
        if (nextBoss.hp <= 0) {
            nextState = bossState.copy(
                damagePhaseState = BossDamagePhaseState.DEFEATED,
                damagePhaseTurnsRemaining = 0,
                lastFeedbackMessage = "${bossUnit.name} DEFEATED!",
            )
            logs += "BOSS DEFEATED! ${bossUnit.name} has been vanquished!"
            events += Prompt3AnimEventRecord(Prompt3CombatAnimHook.BOSS_DEFEAT, bossUnit.id, null, "Defeated", turnNumber)
            return BossDamageResolution(
                updatedBossUnit = nextBoss,
                updatedBossState = nextState,
                effectiveDamageApplied = effectiveTotal,
                wasBlockedByInvulnerability = false,
                triggeredPhaseAdvance = true,
                triggeredOrbusEnlargement = false,
                triggeredDamoclesEscalation = false,
                logMessages = logs,
                animEvents = events,
            )
        }

        // Check mandatory HP threshold transition (advances phase & returns boss to INVULNERABLE!)
        val reachedThreshold = stopHpFloor > 0 && nextBoss.hp <= stopHpFloor && bossState.currentPhaseIndex < bossState.phases.lastIndex
        if (reachedThreshold) {
            val transition = advanceToNextBossPhase(
                bossUnit = nextBoss,
                bossState = bossState,
                allies = allies,
                turnNumber = turnNumber,
                reason = "Phase HP threshold reached",
            )
            nextBoss = transition.first
            nextState = transition.second
            logs += transition.third
            events += transition.fourth
            advanced = true
            orbusEnlarged = nextState.isOrbusEnlarged && !bossState.isOrbusEnlarged
            damoclesStarted = nextState.damoclesEscalationActive && !bossState.damoclesEscalationActive
        }

        return BossDamageResolution(
            updatedBossUnit = nextBoss,
            updatedBossState = nextState,
            effectiveDamageApplied = effectiveTotal,
            wasBlockedByInvulnerability = false,
            triggeredPhaseAdvance = advanced,
            triggeredOrbusEnlargement = orbusEnlarged,
            triggeredDamoclesEscalation = damoclesStarted,
            logMessages = logs,
            animEvents = events,
        )
    }

    /**
     * Decrements the active damage phase window at end of round.
     * When `damagePhaseTurnsRemaining` reaches 0, the damage phase ends and the boss returns to INVULNERABLE!
     */
    fun tickDamagePhaseAtRoundEnd(
        bossUnit: CombatUnit,
        bossState: MachineBossCombatState,
        allies: List<CombatUnit>,
        turnNumber: Int,
    ): Triple<CombatUnit, MachineBossCombatState, List<String>> {
        if (bossState.damagePhaseState != BossDamagePhaseState.VULNERABLE_DAMAGE_PHASE) {
            return Triple(bossUnit, bossState, emptyList())
        }
        val nextTurns = (bossState.damagePhaseTurnsRemaining - 1).coerceAtLeast(0)
        if (nextTurns > 0) {
            return Triple(
                bossUnit,
                bossState.copy(
                    damagePhaseTurnsRemaining = nextTurns,
                    lastFeedbackMessage = "DAMAGE PHASE ACTIVE: $nextTurns turn(s) remaining before ${bossUnit.name} re-engages invulnerability!",
                ),
                emptyList(),
            )
        }
        // Damage window expired: restore invulnerability (and advance or reset current phase mechanics!)
        val canAdvanceOnExpiry = bossState.currentPhaseIndex < bossState.phases.lastIndex &&
            !bossState.activePhase.triggersOrbusEnlargement &&
            !bossState.activePhase.isGiantZordStage
        return if (canAdvanceOnExpiry && bossUnit.hp <= (bossUnit.maxHp * (bossState.activePhase.hpThresholdStopFraction + 0.10f)).roundToInt()) {
            val (u, s, logs, _) = advanceToNextBossPhase(bossUnit, bossState, allies, turnNumber, "Damage phase ended")
            Triple(u, s, logs)
        } else {
            val rearmed = rearmInvulnerabilityForCurrentPhase(bossState, allies)
            Triple(
                bossUnit.copy(isBossInvulnerable = true),
                rearmed,
                listOf("DAMAGE PHASE ENDED! ${bossUnit.name} re-engaged INVULNERABILITY — complete encounter mechanics to open the next window!"),
            )
        }
    }

    private data class PhaseAdvanceQuad(
        val first: CombatUnit,
        val second: MachineBossCombatState,
        val third: List<String>,
        val fourth: List<Prompt3AnimEventRecord>,
    )

    private fun advanceToNextBossPhase(
        bossUnit: CombatUnit,
        bossState: MachineBossCombatState,
        allies: List<CombatUnit>,
        turnNumber: Int,
        reason: String,
    ): PhaseAdvanceQuad {
        val nextIdx = (bossState.currentPhaseIndex + 1).coerceAtMost(bossState.phases.lastIndex)
        val completedPhase = bossState.activePhase
        val nextPhase = bossState.phases[nextIdx]
        val logs = mutableListOf<String>()
        val events = mutableListOf<Prompt3AnimEventRecord>()

        var nextUnit = bossUnit.copy(
            activeBossPhaseIndex = nextIdx,
            isBossInvulnerable = true,
        )

        var enlarged = bossState.isOrbusEnlarged
        if (completedPhase.triggersOrbusEnlargement && !enlarged) {
            enlarged = true
            // Meaningful enlargement transition: ATK & DEF surge + boss returns to invulnerability!
            nextUnit = nextUnit.copy(
                name = "Klank & Enlarged Orbus",
                atk = (nextUnit.atk * 1.24f).roundToInt(),
                def = (nextUnit.def * 1.18f).roundToInt(),
            )
            logs += "ORBUS ENLARGES (50% HP)! Klank hurled Orbus skyward — Enlarged Orbus surges in power and becomes INVULNERABLE!"
            events += Prompt3AnimEventRecord(Prompt3CombatAnimHook.BOSS_ORBUS_ENLARGE, nextUnit.id, null, "50% HP Enlargement", turnNumber)
        }

        var damocles = bossState.damoclesEscalationActive
        if (completedPhase.triggersDamoclesEscalation && !damocles) {
            damocles = true
            nextUnit = nextUnit.copy(
                atk = (nextUnit.atk * 1.18f).roundToInt(),
            )
            logs += "DAMOCLES ESCALATION! King Mondo summons the Sword of Damocles — 3-symbol ordered Zeo sequence engaged!"
        }

        val nextPolarity = if (bossState.encounterId == MachineBossEncounterId.MACHINA) {
            if (bossState.activePolarityKey == "ALPHA") "OMEGA" else "ALPHA"
        } else bossState.activePolarityKey

        val nextDuelMark = if (bossState.encounterId == MachineBossEncounterId.GASKET) {
            allies.firstOrNull { it.isAlive && it.id != bossState.duelMarkAllyId }?.id
                ?: allies.firstOrNull { it.isAlive }?.id
        } else bossState.duelMarkAllyId

        val nextState = bossState.copy(
            currentPhaseIndex = nextIdx,
            damagePhaseState = BossDamagePhaseState.INVULNERABLE,
            completedConditionIds = emptyList(),
            damagePhaseTurnsRemaining = 0,
            isOrbusEnlarged = enlarged,
            toyShieldActive = bossState.encounterId == MachineBossEncounterId.SPROCKET,
            sprocketBombCounteredThisPhase = false,
            prismVeilActive = bossState.encounterId == MachineBossEncounterId.ARCHERINA,
            turretDecryptionApplied = false,
            prismRefractTriggered = false,
            duelMarkAllyId = nextDuelMark,
            surgeBarrierActive = bossState.encounterId == MachineBossEncounterId.GASKET,
            arenaOverloadCellTriggered = false,
            frequencyShieldActive = bossState.encounterId == MachineBossEncounterId.MACHINA,
            activePolarityKey = nextPolarity,
            polaritySynchronized = false,
            damoclesEscalationActive = damocles,
            lastFeedbackMessage = "${nextPhase.stageTitle}: ${nextUnit.name} returned to INVULNERABLE ($reason)!",
        )

        logs += "PHASE TRANSITION -> ${nextPhase.stageTitle}! ${nextUnit.name} is INVULNERABLE again!"
        events += Prompt3AnimEventRecord(Prompt3CombatAnimHook.BOSS_DAMAGE_PHASE_END, nextUnit.id, null, reason, turnNumber)
        events += Prompt3AnimEventRecord(Prompt3CombatAnimHook.BOSS_PHASE_TRANSITION, nextUnit.id, null, nextPhase.stageTitle, turnNumber)

        return PhaseAdvanceQuad(nextUnit, nextState, logs, events)
    }

    private fun rearmInvulnerabilityForCurrentPhase(
        bossState: MachineBossCombatState,
        allies: List<CombatUnit>,
    ): MachineBossCombatState = bossState.copy(
        damagePhaseState = BossDamagePhaseState.INVULNERABLE,
        completedConditionIds = emptyList(),
        damagePhaseTurnsRemaining = 0,
        toyShieldActive = bossState.encounterId == MachineBossEncounterId.SPROCKET,
        sprocketBombCounteredThisPhase = false,
        prismVeilActive = bossState.encounterId == MachineBossEncounterId.ARCHERINA,
        turretDecryptionApplied = false,
        prismRefractTriggered = false,
        duelMarkAllyId = if (bossState.encounterId == MachineBossEncounterId.GASKET) {
            allies.firstOrNull { it.isAlive }?.id
        } else bossState.duelMarkAllyId,
        surgeBarrierActive = bossState.encounterId == MachineBossEncounterId.GASKET,
        arenaOverloadCellTriggered = false,
        frequencyShieldActive = bossState.encounterId == MachineBossEncounterId.MACHINA,
        polaritySynchronized = false,
        lastFeedbackMessage = "${bossState.encounterId.bossName} re-engaged INVULNERABILITY — resolve phase mechanics again!",
    )

    /**
     * Returns the weekly persistence keys encoding King Mondo's continuous multi-room stage
     * and completed ordered Zeo sequence steps.
     */
    fun mondoMultiRoomPersistKeys(bossState: MachineBossCombatState): Set<String> {
        if (bossState.encounterId != MachineBossEncounterId.MONDO &&
            bossState.encounterId != MachineBossEncounterId.GIANT_MONDO
        ) return emptySet()
        return buildSet {
            add("$MONDO_STAGE_PREFIX${bossState.currentPhaseIndex}")
            bossState.completedConditionIds.forEach { condId ->
                add("$MONDO_SEQ_STEP_PREFIX$condId")
            }
        }
    }

    /**
     * Persists King Mondo's continuous multi-room stage & completed sequence steps into
     * `PlayerProfile.gridDungeonWeeklyClearedRooms` so moving between connected Throne Citadel rooms
     * never loses Mondo's sequence progress until weekly reset!
     */
    fun persistMondoMultiRoomStateToProfile(
        profile: PlayerProfile,
        bossState: MachineBossCombatState,
        weekKey: String = com.example.model.GridDungeonShopCatalog.currentIsoWeekKey(),
    ): PlayerProfile {
        val keys = mondoMultiRoomPersistKeys(bossState)
        if (keys.isEmpty()) return profile
        val preserved = profile.gridDungeonWeeklyClearedRooms
            .filterKeys { !it.startsWith(MONDO_STAGE_PREFIX) && !it.startsWith(MONDO_SEQ_STEP_PREFIX) }
            .toMutableMap()
        keys.forEach { k -> preserved[k] = weekKey }
        return profile.copy(gridDungeonWeeklyClearedRooms = preserved)
    }
}
