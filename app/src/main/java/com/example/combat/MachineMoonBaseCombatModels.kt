package com.example.combat

import androidx.compose.ui.graphics.Color
import com.example.model.EnemyTemplate
import com.example.model.OpponentTier
import com.example.model.ZeoSignatureMechanic

/**
 * Authoritative Prompt 3 data models for Machine Moon Base:
 * - Machine Empire enemy roster & floor distribution (Floors 1–6)
 * - Specialist Cog roles (Technician, Operator, Commander) & adaptive AI directives
 * - Encounter-dependent reinforcement rules (None, Finite, System-Driven)
 * - Mechanical turret lifecycle & tracking/charge/interruption state
 * - Floor-specific environmental hazards (Inactive, Warning, Active, Overloaded, Disabled)
 * - Universal boss invulnerability & damage-phase architecture + King Mondo 4 ordered Zeo sequences
 * - Optional mini-boss signature definitions
 * - Comprehensive Prompt 4 animation & VFX hook contracts
 */

// ============================================================================================
// 1. MACHINE MOON BASE ENEMY ROSTER & COG SPECIALIST ROLES
// ============================================================================================

enum class CogSpecialistRole(
    val label: String,
    val shortBadge: String,
    val aiPriorityOrder: Int,
) {
    BASIC("Basic Cog", "COG", 4),
    TECHNICIAN("Technician Cog", "TECH", 1),
    OPERATOR("Operator Cog", "OPER", 2),
    COMMANDER("Commander Cog", "CMDR", 3),
}

enum class MachineMoonBaseEnemyArchetypeId(
    val id: String,
    val displayName: String,
    val role: CogSpecialistRole,
    val introducedFloor: Int,
    val isBasicCogVariant: Boolean,
    val isFloorExclusive: Boolean = false,
    val primaryColor: Color,
    val baseHp: Int,
    val baseAtk: Int,
    val baseDef: Int,
    val baseSpd: Int,
    val phase4RoleHint: MachineEnemyRole,
    val tacticalSummary: String,
) {
    // Floor 1 — Basic Cogs & Introductory Technicians
    BASIC_COG(
        id = "mmb_basic_cog",
        displayName = "Machine Empire Cog",
        role = CogSpecialistRole.BASIC,
        introducedFloor = 1,
        isBasicCogVariant = true,
        primaryColor = Color(0xFF9BA6B5),
        baseHp = 700,
        baseAtk = 92,
        baseDef = 44,
        baseSpd = 94,
        phase4RoleHint = MachineEnemyRole.FRONTLINE_VANGUARD,
        tacticalSummary = "Relentless Machine Empire foot soldier present across every floor; executes Commander focus-fire directives.",
    ),
    FOUNDRY_TECHNICIAN(
        id = "mmb_foundry_technician",
        displayName = "Foundry Technician Cog",
        role = CogSpecialistRole.TECHNICIAN,
        introducedFloor = 1,
        isBasicCogVariant = false,
        primaryColor = Color(0xFFF472B6),
        baseHp = 760,
        baseAtk = 84,
        baseDef = 50,
        baseSpd = 96,
        phase4RoleHint = MachineEnemyRole.CONDUIT_SUPPORT_DRONE,
        tacticalSummary = "Prioritizes repairing eligible machinery, turrets, and damaged Machine Empire allies.",
    ),

    // Floor 2 — Power-System Operators
    POWER_OPERATOR(
        id = "mmb_power_operator",
        displayName = "Power-System Operator Cog",
        role = CogSpecialistRole.OPERATOR,
        introducedFloor = 2,
        isBasicCogVariant = false,
        primaryColor = Color(0xFFFACC15),
        baseHp = 820,
        baseAtk = 98,
        baseDef = 52,
        baseSpd = 100,
        phase4RoleHint = MachineEnemyRole.TACTICAL_CONTROLLER,
        tacticalSummary = "Operates connected facility turrets, power conduits, and security relays; reinforces Commanders.",
    ),

    // Floor 3 — Stronger Targeting Specialist (explicitly a stronger Basic Cog variant, NOT a new class)
    TARGETING_SPECIALIST_COG(
        id = "mmb_targeting_specialist_cog",
        displayName = "Targeting Specialist Cog",
        role = CogSpecialistRole.BASIC,
        introducedFloor = 3,
        isBasicCogVariant = true,
        primaryColor = Color(0xFF3B82F6),
        baseHp = 940,
        baseAtk = 122,
        baseDef = 58,
        baseSpd = 104,
        phase4RoleHint = MachineEnemyRole.ARTILLERY_MARKSMAN,
        tacticalSummary = "Stronger Basic Cog variant equipped with courtyard rangefinders to paint and snipe high-priority Rangers.",
    ),

    // Floor 4 — Advanced Aggressive / Electrical Specialists
    VOLT_STRIKER_COG(
        id = "mmb_volt_striker_cog",
        displayName = "Volt-Striker Cog",
        role = CogSpecialistRole.BASIC,
        introducedFloor = 4,
        isBasicCogVariant = true,
        primaryColor = Color(0xFF22C55E),
        baseHp = 1060,
        baseAtk = 138,
        baseDef = 64,
        baseSpd = 108,
        phase4RoleHint = MachineEnemyRole.SABOTEUR_BOMB_COG,
        tacticalSummary = "Aggressive high-voltage arena specialist that discharges shock arcs and punishes Rangers disrupting coils.",
    ),
    ARC_COMMANDER_COG(
        id = "mmb_arc_commander_cog",
        displayName = "Arc Commander Cog",
        role = CogSpecialistRole.COMMANDER,
        introducedFloor = 4,
        isBasicCogVariant = false,
        primaryColor = Color(0xFF10B981),
        baseHp = 1140,
        baseAtk = 132,
        baseDef = 72,
        baseSpd = 106,
        phase4RoleHint = MachineEnemyRole.TACTICAL_CONTROLLER,
        tacticalSummary = "Coordinates Machine Empire squads, shields Technicians, and directs focus fire onto disruptive Rangers.",
    ),

    // Floor 5 — Advanced Operators / Sensor Specialists
    OPTIC_SENSOR_OPERATOR(
        id = "mmb_optic_sensor_operator",
        displayName = "Optic Sensor Operator Cog",
        role = CogSpecialistRole.OPERATOR,
        introducedFloor = 5,
        isBasicCogVariant = false,
        primaryColor = Color(0xFFEF4444),
        baseHp = 1180,
        baseAtk = 136,
        baseDef = 70,
        baseSpd = 110,
        phase4RoleHint = MachineEnemyRole.TACTICAL_CONTROLLER,
        tacticalSummary = "Advanced Spire operator managing orbital target-painters, optical prism hazards, and sensor arrays.",
    ),
    SPIRE_SENSOR_COMMANDER(
        id = "mmb_spire_sensor_commander",
        displayName = "Spire Sensor Commander",
        role = CogSpecialistRole.COMMANDER,
        introducedFloor = 5,
        isBasicCogVariant = false,
        primaryColor = Color(0xFFDC2626),
        baseHp = 1260,
        baseAtk = 144,
        baseDef = 76,
        baseSpd = 110,
        phase4RoleHint = MachineEnemyRole.TACTICAL_CONTROLLER,
        tacticalSummary = "Directs Spire security tactics, adapts targeting against Ranger specialists, and protects support units.",
    ),

    // Floor 6 — Royal Machine Guard (exclusive to Floor 6 Imperial Citadel) & Royal Specialists
    ROYAL_MACHINE_GUARD(
        id = "mmb_royal_machine_guard",
        displayName = "Royal Machine Guard",
        role = CogSpecialistRole.COMMANDER,
        introducedFloor = 6,
        isBasicCogVariant = false,
        isFloorExclusive = true,
        primaryColor = Color(0xFFF59E0B),
        baseHp = 1460,
        baseAtk = 162,
        baseDef = 88,
        baseSpd = 112,
        phase4RoleHint = MachineEnemyRole.FRONTLINE_VANGUARD,
        tacticalSummary = "Elite Throne Citadel guard exclusive to Floor 6; coordinates royal formations and shields specialist units.",
    ),
    ROYAL_CITADEL_TECHNICIAN(
        id = "mmb_royal_citadel_technician",
        displayName = "Royal Citadel Technician",
        role = CogSpecialistRole.TECHNICIAN,
        introducedFloor = 6,
        isBasicCogVariant = false,
        isFloorExclusive = true,
        primaryColor = Color(0xFFEAB308),
        baseHp = 1220,
        baseAtk = 134,
        baseDef = 78,
        baseSpd = 108,
        phase4RoleHint = MachineEnemyRole.CONDUIT_SUPPORT_DRONE,
        tacticalSummary = "Royal engineer maintaining Damocles defenses and restoring elite Throne Citadel units.",
    );

    fun toEnemyTemplate(instanceId: String, floorNumber: Int, tier: OpponentTier = OpponentTier.MINOR): EnemyTemplate {
        val floorScale = 1f + (floorNumber.coerceAtLeast(1) - 1) * 0.10f
        return EnemyTemplate(
            id = instanceId,
            name = displayName,
            tier = tier,
            isGiant = false,
            hp = (baseHp * floorScale).toInt(),
            atk = (baseAtk * floorScale).toInt(),
            def = (baseDef * floorScale).toInt(),
            spd = (baseSpd + (floorNumber - 1) * 2).coerceAtMost(135),
            color = primaryColor,
        )
    }
}

// ============================================================================================
// 2. ENCOUNTER-DEPENDENT REINFORCEMENTS
// ============================================================================================

enum class ReinforcementMode {
    NONE,
    FINITE,
    SYSTEM_DRIVEN,
}

data class EncounterReinforcementState(
    val mode: ReinforcementMode = ReinforcementMode.NONE,
    val sourceObjectId: String? = null,
    val linkedPrompt2ObjectId: String? = null,
    val spawnerDisplayName: String = "",
    val maxFiniteSpawns: Int = 0,
    val spawnsExecuted: Int = 0,
    val spawnIntervalTurns: Int = 2,
    val turnsUntilNextSpawn: Int = 2,
    val maxSimultaneousEnemies: Int = 4,
    val spawnArchetypeIds: List<MachineMoonBaseEnemyArchetypeId> = listOf(MachineMoonBaseEnemyArchetypeId.BASIC_COG),
    val isSystemDisabled: Boolean = false,
    val playerFeedbackHint: String = "",
) {
    val canSpawnMore: Boolean
        get() = when (mode) {
            ReinforcementMode.NONE -> false
            ReinforcementMode.FINITE -> !isSystemDisabled && spawnsExecuted < maxFiniteSpawns
            ReinforcementMode.SYSTEM_DRIVEN -> !isSystemDisabled
        }
}

// ============================================================================================
// 3. TURRET LIFECYCLE & ENVIRONMENTAL HAZARD MODELS
// ============================================================================================

enum class TurretLifecycleState(val label: String) {
    IDLE("Standby"),
    ACQUIRING_TARGET("Target Lock"),
    CHARGING("Charging"),
    FIRING("Firing"),
    RECOIL("Recoil"),
    DISABLED("Disabled"),
    DESTROYED("Destroyed"),
}

enum class CombatHazardState(val label: String) {
    INACTIVE("Inactive"),
    WARNING("Warning"),
    ACTIVE("Active"),
    OVERLOADED("Overloaded"),
    DISABLED_WEEKLY("Disabled (Weekly)"),
}

enum class HazardTransitionMode {
    AUTOMATIC,
    MANUAL_COG,
    HYBRID,
}

data class RoomCombatHazardState(
    val id: String,
    val roomId: String,
    val floorNumber: Int,
    val name: String,
    val description: String,
    val linkedZeoMechanic: ZeoSignatureMechanic?,
    val linkedPrompt2FlagKey: String?,
    val transitionMode: HazardTransitionMode,
    val state: CombatHazardState = CombatHazardState.INACTIVE,
    val turnsInCurrentState: Int = 0,
    val warningDurationTurns: Int = 1,
    val canBeDisabledForWeek: Boolean = true,
    val baseDamagePctMaxHp: Float = 0.08f,
) {
    val isDisabled: Boolean get() = state == CombatHazardState.DISABLED_WEEKLY
    val isDamagingNow: Boolean get() = state == CombatHazardState.ACTIVE || state == CombatHazardState.OVERLOADED
}

// ============================================================================================
// 4. UNIVERSAL BOSS INVULNERABILITY & DAMAGE-PHASE ARCHITECTURE
// ============================================================================================

enum class BossDamagePhaseState(val label: String) {
    INVULNERABLE("Invulnerable"),
    VULNERABLE_DAMAGE_PHASE("Vulnerable — Damage Phase"),
    PHASE_TRANSITION("Phase Transition"),
    DEFEATED("Defeated"),
}

data class BossPhaseConditionDef(
    val id: String,
    val label: String,
    val zeoMechanic: ZeoSignatureMechanic?,
    val isBossSignatureMechanic: Boolean = false,
    val signatureTag: String = "",
    val diegeticPrompt: String,
)

data class BossPhaseBlueprint(
    val phaseNumber: Int,
    val stageTitle: String,
    val hpThresholdStopFraction: Float, // Clamps damage phase so boss cannot skip mandatory transitions (e.g. 0.50f for Orbus)
    val requiredConditions: List<BossPhaseConditionDef>,
    val requireStrictOrder: Boolean = false, // TRUE ONLY for King Mondo's ordered 2/3/4/5 Zeo sequences!
    val damagePhaseDurationTurns: Int = 2,
    val triggersOrbusEnlargement: Boolean = false,
    val triggersDamoclesEscalation: Boolean = false,
    val isGiantZordStage: Boolean = false,
    val isFinalAssaultStage: Boolean = false,
)

data class MachineBossCombatState(
    val encounterId: MachineBossEncounterId,
    val roomId: String,
    val floorNumber: Int,
    val phases: List<BossPhaseBlueprint>,
    val currentPhaseIndex: Int = 0,
    val damagePhaseState: BossDamagePhaseState = BossDamagePhaseState.INVULNERABLE,
    val completedConditionIds: List<String> = emptyList(),
    val damagePhaseTurnsRemaining: Int = 0,
    val damagePhaseOpenedCount: Int = 0,
    val isOrbusEnlarged: Boolean = false,
    val toyShieldActive: Boolean = false,
    val sprocketBombCounteredThisPhase: Boolean = false,
    val prismVeilActive: Boolean = false,
    val turretDecryptionApplied: Boolean = false,
    val prismRefractTriggered: Boolean = false,
    val duelMarkAllyId: String? = null,
    val surgeBarrierActive: Boolean = false,
    val arenaOverloadCellTriggered: Boolean = false,
    val frequencyShieldActive: Boolean = false,
    val activePolarityKey: String = "ALPHA",
    val polaritySynchronized: Boolean = false,
    val damoclesEscalationActive: Boolean = false,
    val mondoConnectedRoomIds: List<String> = emptyList(),
    val lastFeedbackMessage: String = "",
) {
    val activePhase: BossPhaseBlueprint
        get() = phases[currentPhaseIndex.coerceIn(0, (phases.size - 1).coerceAtLeast(0))]

    /** Boss is invulnerable unless explicitly in VULNERABLE_DAMAGE_PHASE (and not defeated). */
    val isBossInvulnerable: Boolean
        get() = damagePhaseState != BossDamagePhaseState.VULNERABLE_DAMAGE_PHASE

    val requiredOrderedZeoSequence: List<ZeoSignatureMechanic>
        get() = if (activePhase.requireStrictOrder) {
            activePhase.requiredConditions.mapNotNull { it.zeoMechanic }
        } else {
            emptyList()
        }

    val nextRequiredCondition: BossPhaseConditionDef?
        get() = if (activePhase.requireStrictOrder) {
            activePhase.requiredConditions.getOrNull(completedConditionIds.size)
        } else {
            activePhase.requiredConditions.firstOrNull { it.id !in completedConditionIds }
        }

    val allCurrentConditionsSatisfied: Boolean
        get() = if (activePhase.requireStrictOrder) {
            completedConditionIds == activePhase.requiredConditions.map { it.id }
        } else {
            activePhase.requiredConditions.all { it.id in completedConditionIds }
        }
}

// ============================================================================================
// 5. OPTIONAL MINI-BOSS DEFINITIONS
// ============================================================================================

enum class OptionalMiniBossSignatureId(
    val id: String,
    val roomId: String,
    val floorNumber: Int,
    val displayName: String,
    val signatureMechanicName: String,
    val signatureDescription: String,
    val rewardCredits: Long,
    val rewardCoins: Int,
    val rewardAlloys: Int,
    val accentColor: Color,
    val isSecretTrashRoomEncounter: Boolean = false,
) {
    GIANT_COG_SOLDIER(
        id = "miniboss_giant_cog_soldier",
        roomId = "M1_C5",
        floorNumber = 1,
        displayName = "Giant Cog Soldier",
        signatureMechanicName = "Overpressure Hydraulic Slam",
        signatureDescription = "Towering armored Cog chassis that winds up heavy floor-shaking hydraulic slams; stagger or vent pressure to expose its core.",
        rewardCredits = 55L,
        rewardCoins = 420,
        rewardAlloys = 3,
        accentColor = Color(0xFFF97316),
    ),
    SECRET_NECROMANCER_COG_SOLDIER(
        id = "miniboss_necromancer_cog_soldier",
        roomId = "M2_G3",
        floorNumber = 2,
        displayName = "Necromancer Cog Soldier",
        signatureMechanicName = "Scrap-Assembly Reanimation",
        signatureDescription = "Hidden deep inside the Scrap Disposal & Trash Compactor annex; actively reassembles and revives defeated Cog minions until destroyed.",
        rewardCredits = 65L,
        rewardCoins = 480,
        rewardAlloys = 4,
        accentColor = Color(0xFF14B8A6),
        isSecretTrashRoomEncounter = true,
    ),
    GOLDEN_COG_SOLDIER(
        id = "miniboss_golden_cog_soldier",
        roomId = "M4_E5",
        floorNumber = 4,
        displayName = "Golden Cog Soldier",
        signatureMechanicName = "Gilded Treasury Surge",
        signatureDescription = "Gilded high-output royal enforcer encased in reflective gold plating; yields rich Grid Credits and Power Coins on defeat.",
        rewardCredits = 85L,
        rewardCoins = 680,
        rewardAlloys = 5,
        accentColor = Color(0xFFFACC15),
    ),
}

// ============================================================================================
// 6. PROMPT 4 ANIMATION & VFX HOOK CONTRACTS (SECTION 15)
// ============================================================================================

enum class Prompt3CombatAnimHook {
    ENEMY_IDLE,
    ENEMY_PREPARE,
    ENEMY_TELEGRAPH,
    ENEMY_TARGET_ACQUIRE,
    ENEMY_TAUNT_REACTION,
    ENEMY_ATTACK,
    ENEMY_HIT_STAGGER,
    ENEMY_MECHANIC_REACTION,
    COG_TECHNICIAN_REPAIR,
    COG_OPERATOR_SECURITY_ACTIVATE,
    COG_OPERATOR_SECURITY_SHUTDOWN,
    COG_COMMANDER_COORDINATE,
    TURRET_TRACKING,
    TURRET_CHARGING,
    TURRET_FIRING,
    TURRET_RECOIL,
    TURRET_IMPACT,
    TURRET_DESTROYED,
    HAZARD_WARNING,
    HAZARD_ACTIVE,
    HAZARD_OVERLOADED,
    HAZARD_DISABLED,
    BOSS_INVULNERABLE_BLOCK,
    BOSS_MECHANIC_SUCCESS,
    BOSS_MECHANIC_FAILURE,
    BOSS_DAMAGE_PHASE_OPEN,
    BOSS_DAMAGE_PHASE_END,
    BOSS_PHASE_TRANSITION,
    BOSS_ORBUS_ENLARGE,
    BOSS_DEFEAT,
    MINIBOSS_SIGNATURE_SKILL,
    MINIBOSS_NECROMANCER_REVIVE,
}

data class Prompt3AnimEventRecord(
    val hook: Prompt3CombatAnimHook,
    val actorId: String,
    val targetId: String? = null,
    val detail: String = "",
    val turnNumber: Int = 1,
)
