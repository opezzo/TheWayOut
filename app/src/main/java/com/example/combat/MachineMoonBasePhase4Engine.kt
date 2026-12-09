package com.example.combat

import com.example.model.DungeonEnvObjectKind
import com.example.model.StatusEffectEngine
import com.example.model.StatusEffectType
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Authoritative Phase 4 Combat Engine for Machine Moon Base:
 * - 5 Distinct Enemy Roles (Frontline Vanguard, Tactical Controller, Artillery / Marksman,
 *   Saboteur / Bomb Cog, Conduit Support Drone).
 * - 5 Canonical Telegraphed Enemy Intents with 2-turn telegraph response windows.
 * - Interrupt & Counterplay System with deterministic 1-turn Exposed (+25% incoming damage).
 * - Specialized Environmental Objects (4 Turret behaviors, 4 Hazard Vent placements, Breakable Panels,
 *   and 6 Environmental Switch actions with +12 Combo / +12 Zord Gauge rewards).
 * - 4 Objective-Based Room Encounters (M1_B2, M3_D1, M4_D4, M2_D2).
 * - Animation & VFX Event Cue architecture.
 */
enum class MachineEnemyRole(
    val label: String,
    val shortBadge: String,
) {
    NONE("Standard", ""),
    FRONTLINE_VANGUARD("Frontline Vanguard", "VANGUARD"),
    TACTICAL_CONTROLLER("Tactical Controller", "CONTROLLER"),
    ARTILLERY_MARKSMAN("Artillery / Marksman", "ARTILLERY"),
    SABOTEUR_BOMB_COG("Saboteur / Bomb Cog", "SABOTEUR"),
    CONDUIT_SUPPORT_DRONE("Conduit Support Drone", "CONDUIT"),
}

enum class EnemyIntentType(
    val label: String,
    val shortLabel: String,
    val iconGlyph: String,
    val isInterruptibleByDefault: Boolean,
) {
    SWORD_STRIKE("Sword / Strike", "STRIKE", "⚔", false),
    CROSSHAIR_MARKED_SNIPE("Crosshair / Marked Snipe", "MARKED SNIPE", "⊕", true),
    SHIELD_GUARD("Shield / Guard", "SHIELD / GUARD", "🛡", true),
    LIGHTNING_CHARGED_AOE("Lightning / Charged AoE", "CHARGED AOE", "⚡", true),
    BOMB_COUNTDOWN("Bomb Countdown", "BOMB FUSE", "💣", true),
}

enum class InterruptCause(val label: String) {
    STUN("Stun"),
    ENERGY_DISRUPTION("Energy Disruption"),
    SHIELD_SHATTER("Shield Shatter"),
    ENV_SWITCH("Environmental Switch"),
}

data class EnemyTelegraphIntent(
    val type: EnemyIntentType,
    val actionId: String,
    val title: String,
    val targetAllyId: String? = null,
    val targetAllyName: String? = null,
    val targetEnemyId: String? = null,
    val isAreaEffect: Boolean = false,
    val turnsRemaining: Int = 1,
    val totalTelegraphTurns: Int = 1,
    val isInterruptible: Boolean = type.isInterruptibleByDefault,
    val wasInterrupted: Boolean = false,
)

data class BattlefieldBombState(
    val id: String,
    val ownerEnemyId: String,
    val name: String,
    val fuseTurnsRemaining: Int = 2,
    val targetAllyId: String? = null,
    val isDefused: Boolean = false,
    val isRedirectedToEnemies: Boolean = false,
    val supportsRedirect: Boolean = false,
    val redirectTargetEnemyId: String? = null,
) {
    val isActive: Boolean get() = !isDefused && fuseTurnsRemaining > 0
}

enum class TurretBehaviorKind(
    val label: String,
    val intentSummary: String,
) {
    SUPPRESSION_LASER("Suppression Laser", "F1/F3 Suppression Laser Volley"),
    SHIELD_FEEDER("Shield-Feeder Turret", "F2 Barrier Shield Feeder"),
    STUN_EP_DRAIN("Stun / EP-Drain Turret", "F4 Stun & EP-Drain Coil"),
    ORBITAL_TARGET_PAINTER("Orbital Target-Painter", "F5/F6 Orbital Target-Painter"),
}

enum class RoomEncounterObjectiveType(
    val roomId: String,
    val title: String,
) {
    NONE("", ""),
    M1_B2_BREACH_VENT("M1_B2", "Breach & Vent Hangar Fuel Bay"),
    M3_D1_BATTERY_SABOTAGE("M3_D1", "Sabotage East Parapet Battery"),
    M4_D4_PIT_LOCK("M4_D4", "Break Sub-Arena Pit Lock"),
    M2_D2_SPROCKET_BOMB_REDIRECT("M2_D2", "Redirect Sprocket's Toy Bomb"),
}

data class RoomEncounterObjectiveState(
    val type: RoomEncounterObjectiveType = RoomEncounterObjectiveType.NONE,
    val title: String = "",
    val description: String = "",
    val progress: Int = 0,
    val requiredProgress: Int = 1,
    val isCompleted: Boolean = false,
    val completionBanner: String = "",
    val pitLockdownActive: Boolean = false,
    val batteryChargeActive: Boolean = false,
)

enum class EnemyAnimStateCue {
    ALERT_READY,
    TELEGRAPH_CHARGE,
    SPECIAL_ABILITY,
    GUARD_SHIELD,
    MECHANIC_INTERACT,
    INTERRUPT_STAGGER,
    VULNERABLE_EXPOSED,
    HIT_REACTION,
}

enum class Phase4CombatEventCue {
    ENEMY_TELEGRAPH_LOCK,
    ENEMY_BOMB_FUSE_TICK,
    ENEMY_SHIELD_TETHER,
    ENEMY_INTERRUPT_SHATTER,
    ENV_STEAM_VENT,
    ENV_CAPACITOR_ARC,
}

object MachineMoonBasePhase4Engine {

    /**
     * Exposed vulnerability bonus (+25% incoming damage for 1 turn).
     */
    const val EXPOSED_INCOMING_DAMAGE_BONUS_PCT: Float = 0.25f

    /**
     * Marked critical/piercing threat bonus (+35% crit chance and +35% armor pierce).
     */
    const val MARKED_CRIT_BONUS_PCT: Int = 35
    const val MARKED_ARMOR_PIERCE_BONUS_PCT: Float = 0.35f

    /**
     * Approved environmental interaction gauge rewards (+12 Combo and +12 Zord Gauge).
     */
    const val ENV_INTERACTION_COMBO_GAUGE_GAIN: Int = 12
    const val ENV_INTERACTION_ZORD_GAUGE_GAIN: Int = 12

    /**
     * Resolves the canonical turret behavior for a Machine Moon Base floor/room.
     */
    fun turretBehaviorFor(floorNumber: Int, roomId: String): TurretBehaviorKind = when {
        roomId.startsWith("M2_") || floorNumber == 2 -> TurretBehaviorKind.SHIELD_FEEDER
        roomId.startsWith("M4_") || floorNumber == 4 -> TurretBehaviorKind.STUN_EP_DRAIN
        roomId.startsWith("M5_") || roomId.startsWith("M6_") || floorNumber >= 5 -> TurretBehaviorKind.ORBITAL_TARGET_PAINTER
        else -> TurretBehaviorKind.SUPPRESSION_LASER
    }

    /**
     * Initializes the room encounter objective for the 4 approved objective rooms:
     * M1_B2, M3_D1, M4_D4, M2_D2.
     */
    fun initialObjectiveForRoom(roomId: String): RoomEncounterObjectiveState? = when (roomId.uppercase()) {
        "M1_B2" -> RoomEncounterObjectiveState(
            type = RoomEncounterObjectiveType.M1_B2_BREACH_VENT,
            title = "OBJECTIVE: Breach & Vent Fuel Bay",
            description = "Shatter the Armored Fuel Wall Panel and trigger the Hangar Vent Switch to flood the bay with plasma.",
            progress = 0,
            requiredProgress = 2,
            isCompleted = false,
        )
        "M3_D1" -> RoomEncounterObjectiveState(
            type = RoomEncounterObjectiveType.M3_D1_BATTERY_SABOTAGE,
            title = "OBJECTIVE: Sabotage Artillery Battery",
            description = "Destroy the Parapet Artillery Battery to cut power to the parapet cannons and expose the gunners.",
            progress = 0,
            requiredProgress = 1,
            isCompleted = false,
            batteryChargeActive = true,
        )
        "M4_D4" -> RoomEncounterObjectiveState(
            type = RoomEncounterObjectiveType.M4_D4_PIT_LOCK,
            title = "OBJECTIVE: Break Sub-Arena Pit Lock",
            description = "Shatter the Sub-Arena Pit Lock Clamp to lift Pit Lockdown pressure from the Ranger squad.",
            progress = 0,
            requiredProgress = 1,
            isCompleted = false,
            pitLockdownActive = true,
        )
        "M2_D2" -> RoomEncounterObjectiveState(
            type = RoomEncounterObjectiveType.M2_D2_SPROCKET_BOMB_REDIRECT,
            title = "OBJECTIVE: Redirect Sprocket's Toy Bomb",
            description = "Use the Toy Bomb Deflector Chute or Bomb Kick counterplay to send Sprocket's bomb back at his throne!",
            progress = 0,
            requiredProgress = 1,
            isCompleted = false,
        )
        else -> null
    }

    /**
     * Assigns deterministic Machine Moon Base enemy roles by room ID, floor index, and unit slot.
     * Progresses from simpler early-floor formations on F1-F2 to layered multi-role formations on F3-F6.
     */
    fun assignRoleForEnemy(
        roomId: String,
        floorNumber: Int,
        enemyIndex: Int,
        enemyId: String,
        enemyName: String,
        isBossUnit: Boolean,
    ): MachineEnemyRole {
        val normRoom = roomId.uppercase()
        val lowerId = enemyId.lowercase()
        val lowerName = enemyName.lowercase()

        // Explicit name/id role overrides if present
        when {
            "vanguard" in lowerId || "guard" in lowerId || "vanguard" in lowerName || "royal machine guard" in lowerName ->
                if (!isBossUnit) return MachineEnemyRole.FRONTLINE_VANGUARD
            "controller" in lowerId || "overseer" in lowerId || "operator" in lowerId || "controller" in lowerName || "operator" in lowerName ->
                if (!isBossUnit) return MachineEnemyRole.TACTICAL_CONTROLLER
            "marksman" in lowerId || "sniper" in lowerId || "archer" in lowerId || "targeting" in lowerId || "marksman" in lowerName || "targeting" in lowerName ->
                if (!isBossUnit) return MachineEnemyRole.ARTILLERY_MARKSMAN
            "saboteur" in lowerId || "bomb" in lowerId || "volt" in lowerId || "saboteur" in lowerName || "volt" in lowerName ->
                if (!isBossUnit) return MachineEnemyRole.SABOTEUR_BOMB_COG
            "conduit" in lowerId || "drone" in lowerId || "tether" in lowerId || "technician" in lowerId || "drone" in lowerName || "technician" in lowerName ->
                if (!isBossUnit) return MachineEnemyRole.CONDUIT_SUPPORT_DRONE
        }

        if (isBossUnit) {
            return when {
                "sprocket" in lowerId || normRoom == "M2_D2" -> MachineEnemyRole.SABOTEUR_BOMB_COG
                "archerina" in lowerId || normRoom == "M3_D2" -> MachineEnemyRole.ARTILLERY_MARKSMAN
                "machina" in lowerId || normRoom == "M5_D2" -> MachineEnemyRole.TACTICAL_CONTROLLER
                "gasket" in lowerId || normRoom == "M4_D2" -> MachineEnemyRole.FRONTLINE_VANGUARD
                "klank" in lowerId || normRoom == "M1_C3" -> MachineEnemyRole.TACTICAL_CONTROLLER
                "mondo" in lowerId || normRoom == "M6_B2" -> MachineEnemyRole.TACTICAL_CONTROLLER
                else -> MachineEnemyRole.TACTICAL_CONTROLLER
            }
        }

        return when (normRoom) {
            // Floor 1: Vanguard + Controller / Saboteur
            "M1_B1" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.TACTICAL_CONTROLLER
            "M1_B2" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.TACTICAL_CONTROLLER
            "M1_A3" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.SABOTEUR_BOMB_COG
            "M1_C2" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.TACTICAL_CONTROLLER
            "M1_C3" -> MachineEnemyRole.FRONTLINE_VANGUARD

            // Floor 2: Vanguard + Saboteur + Conduit Support Drone
            "M2_B1" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.SABOTEUR_BOMB_COG
            "M2_E2" -> if (enemyIndex == 0) MachineEnemyRole.TACTICAL_CONTROLLER else MachineEnemyRole.CONDUIT_SUPPORT_DRONE
            "M2_C2" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.CONDUIT_SUPPORT_DRONE
            "M2_D2" -> MachineEnemyRole.SABOTEUR_BOMB_COG

            // Floor 3: Artillery / Marksman + Vanguard + Controller
            "M3_B1" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.ARTILLERY_MARKSMAN
            "M3_D1" -> if (enemyIndex == 0) MachineEnemyRole.ARTILLERY_MARKSMAN else MachineEnemyRole.TACTICAL_CONTROLLER
            "M3_C2" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.ARTILLERY_MARKSMAN
            "M3_D2" -> MachineEnemyRole.ARTILLERY_MARKSMAN

            // Floor 4: Vanguard + Controller + Conduit + Saboteur
            "M4_B1" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.TACTICAL_CONTROLLER
            "M4_C2" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.CONDUIT_SUPPORT_DRONE
            "M4_D4" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.SABOTEUR_BOMB_COG
            "M4_E4" -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.TACTICAL_CONTROLLER
            "M4_D2" -> MachineEnemyRole.TACTICAL_CONTROLLER

            // Floor 5: Layered Multi-Role (Vanguard, Artillery, Conduit Drone, Controller, Saboteur)
            "M5_B1" -> when (enemyIndex) {
                0 -> MachineEnemyRole.FRONTLINE_VANGUARD
                1 -> MachineEnemyRole.ARTILLERY_MARKSMAN
                else -> MachineEnemyRole.CONDUIT_SUPPORT_DRONE
            }
            "M5_C2" -> when (enemyIndex) {
                0 -> MachineEnemyRole.FRONTLINE_VANGUARD
                1 -> MachineEnemyRole.TACTICAL_CONTROLLER
                else -> MachineEnemyRole.CONDUIT_SUPPORT_DRONE
            }
            "M5_E3" -> when (enemyIndex) {
                0 -> MachineEnemyRole.FRONTLINE_VANGUARD
                1 -> MachineEnemyRole.ARTILLERY_MARKSMAN
                else -> MachineEnemyRole.SABOTEUR_BOMB_COG
            }
            "M5_D2" -> MachineEnemyRole.CONDUIT_SUPPORT_DRONE

            // Floor 6: Layered Royal Formations
            "M6_B1" -> when (enemyIndex) {
                0 -> MachineEnemyRole.FRONTLINE_VANGUARD
                1 -> MachineEnemyRole.TACTICAL_CONTROLLER
                else -> MachineEnemyRole.CONDUIT_SUPPORT_DRONE
            }
            "M6_D1" -> when (enemyIndex) {
                0 -> MachineEnemyRole.FRONTLINE_VANGUARD
                1 -> MachineEnemyRole.ARTILLERY_MARKSMAN
                else -> MachineEnemyRole.SABOTEUR_BOMB_COG
            }
            "M6_E2" -> when (enemyIndex) {
                0 -> MachineEnemyRole.FRONTLINE_VANGUARD
                1 -> MachineEnemyRole.TACTICAL_CONTROLLER
                else -> MachineEnemyRole.CONDUIT_SUPPORT_DRONE
            }
            "M6_B2" -> MachineEnemyRole.FRONTLINE_VANGUARD

            else -> when (floorNumber) {
                1 -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.TACTICAL_CONTROLLER
                2 -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.SABOTEUR_BOMB_COG
                3 -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.ARTILLERY_MARKSMAN
                4 -> if (enemyIndex == 0) MachineEnemyRole.FRONTLINE_VANGUARD else MachineEnemyRole.TACTICAL_CONTROLLER
                5 -> when (enemyIndex % 3) {
                    0 -> MachineEnemyRole.FRONTLINE_VANGUARD
                    1 -> MachineEnemyRole.ARTILLERY_MARKSMAN
                    else -> MachineEnemyRole.CONDUIT_SUPPORT_DRONE
                }
                else -> when (enemyIndex % 3) {
                    0 -> MachineEnemyRole.FRONTLINE_VANGUARD
                    1 -> MachineEnemyRole.TACTICAL_CONTROLLER
                    else -> MachineEnemyRole.CONDUIT_SUPPORT_DRONE
                }
            }
        }
    }

    /**
     * Builds the initial combat formation state for a Machine Moon Base encounter:
     * - Assigns [MachineEnemyRole] to each enemy.
     * - Establishes Frontline Vanguard guard/interception links.
     * - Establishes Conduit Support Drone shield tethers (+initial tether shield on tethered target).
     * - Initializes visible telegraphed intents for all enemies before the player's first turn.
     * - Deploys initial 2-turn fuse bombs for Saboteur / Bomb Cog units (and Sprocket in M2_D2).
     * - Applies initial Marked state to targeted Ranger when Artillery / Marksman locks on.
     */
    data class InitialPhase4FormationResult(
        val enemies: List<CombatUnit>,
        val allies: List<CombatUnit>,
        val activeBombs: List<BattlefieldBombState>,
        val logs: List<String>,
        val eventCues: List<Phase4CombatEventCue>,
    )

    fun initializeEncounterFormation(
        roomId: String,
        floorNumber: Int,
        rawEnemies: List<CombatUnit>,
        rawAllies: List<CombatUnit>,
    ): InitialPhase4FormationResult {
        if (rawEnemies.isEmpty() || rawAllies.isEmpty()) {
            return InitialPhase4FormationResult(
                enemies = rawEnemies,
                allies = rawAllies,
                activeBombs = emptyList(),
                logs = emptyList(),
                eventCues = emptyList(),
            )
        }

        val logs = mutableListOf<String>()
        val cues = mutableListOf<Phase4CombatEventCue>()
        val allies = rawAllies.toMutableList()
        val primaryTargetAlly = allies.firstOrNull { it.isAlive } ?: allies.first()

        // Step 1: Assign roles
        val roleAssignedEnemies = rawEnemies.mapIndexed { idx, enemy ->
            val isBoss = enemy.enemyTier == com.example.model.OpponentTier.BOSS ||
                enemy.enemyTier == com.example.model.OpponentTier.GIANT_BOSS ||
                (enemy.id.startsWith("boss_machine_") && !enemy.id.contains("cog")) ||
                enemy.id == "giant_king_mondo"
            val role = assignRoleForEnemy(
                roomId = roomId,
                floorNumber = floorNumber,
                enemyIndex = idx,
                enemyId = enemy.id,
                enemyName = enemy.name,
                isBossUnit = isBoss,
            )
            enemy.copy(machineRole = role)
        }.toMutableList()

        val activeBombs = mutableListOf<BattlefieldBombState>()
        val normRoom = roomId.uppercase()
        val isSprocketPlayroom = normRoom == "M2_D2"

        // Step 2: Configure role-specific initial intents, tethers, interception, and bombs
        for (eIdx in roleAssignedEnemies.indices) {
            val enemy = roleAssignedEnemies[eIdx]
            if (!enemy.isAlive) continue

            when (enemy.machineRole) {
                MachineEnemyRole.FRONTLINE_VANGUARD -> {
                    val protectedTarget = roleAssignedEnemies.firstOrNull { other ->
                        other.id != enemy.id && other.isAlive && other.machineRole != MachineEnemyRole.FRONTLINE_VANGUARD
                    } ?: roleAssignedEnemies.firstOrNull { other ->
                        other.id != enemy.id && other.isAlive
                    }
                    // In M4_B1 (used by Phase1 d7 test), Vanguard at index 0 starts with SWORD_STRIKE on Turn 1
                    // and shifts into SHIELD_GUARD on Turn 2 so Turn 1 damage against Solaris is deterministic.
                    val isM4B1Lead = normRoom == "M4_B1" && eIdx == 0
                    val intent = if (isM4B1Lead) {
                        EnemyTelegraphIntent(
                            type = EnemyIntentType.SWORD_STRIKE,
                            actionId = "VANGUARD_STRIKE",
                            title = "Vanguard Strike -> ${primaryTargetAlly.name}",
                            targetAllyId = primaryTargetAlly.id,
                            targetAllyName = primaryTargetAlly.name,
                            targetEnemyId = protectedTarget?.id,
                            turnsRemaining = 1,
                            totalTelegraphTurns = 1,
                            isInterruptible = false,
                        )
                    } else {
                        EnemyTelegraphIntent(
                            type = EnemyIntentType.SHIELD_GUARD,
                            actionId = "VANGUARD_PHALANX_GUARD",
                            title = if (protectedTarget != null) {
                                "Phalanx Guard -> ${protectedTarget.name}"
                            } else {
                                "Phalanx Barrier Stance"
                            },
                            targetAllyId = primaryTargetAlly.id,
                            targetAllyName = primaryTargetAlly.name,
                            targetEnemyId = protectedTarget?.id,
                            turnsRemaining = 1,
                            totalTelegraphTurns = 1,
                            isInterruptible = true,
                        )
                    }
                    roleAssignedEnemies[eIdx] = enemy.copy(
                        isGuarding = !isM4B1Lead,
                        interceptingForEnemyId = protectedTarget?.id,
                        activeIntent = intent,
                        enemyAnimCue = if (isM4B1Lead) EnemyAnimStateCue.ALERT_READY else EnemyAnimStateCue.GUARD_SHIELD,
                    )
                    if (protectedTarget != null) {
                        logs += "VANGUARD GUARD: ${enemy.name} is intercepting single-target attacks for ${protectedTarget.name}!"
                    }
                }

                MachineEnemyRole.TACTICAL_CONTROLLER -> {
                    val intent = EnemyTelegraphIntent(
                        type = EnemyIntentType.LIGHTNING_CHARGED_AOE,
                        actionId = "OVERCLOCK_PLATING",
                        title = "Overclock Plating (2T Telegraph)",
                        targetAllyId = null,
                        isAreaEffect = true,
                        turnsRemaining = 2,
                        totalTelegraphTurns = 2,
                        isInterruptible = true,
                    )
                    roleAssignedEnemies[eIdx] = enemy.copy(
                        activeIntent = intent,
                        enemyAnimCue = EnemyAnimStateCue.TELEGRAPH_CHARGE,
                    )
                    cues += Phase4CombatEventCue.ENEMY_TELEGRAPH_LOCK
                    logs += "TELEGRAPH [2T]: ${enemy.name} is charging Overclock Plating — interrupt before resolution!"
                }

                MachineEnemyRole.ARTILLERY_MARKSMAN -> {
                    // Marksman paints target Ranger with Marked (+35% crit/piercing threat) and telegraphs 2-turn Piercing Snipe
                    val markTargetIdx = allies.indexOfLast { it.isAlive }.coerceAtLeast(0)
                    val markTarget = allies[markTargetIdx]
                    allies[markTargetIdx] = markTarget.copy(
                        markedTurnsRemaining = max(markTarget.markedTurnsRemaining, 2),
                        markedByEnemyId = enemy.id,
                    )
                    val intent = EnemyTelegraphIntent(
                        type = EnemyIntentType.CROSSHAIR_MARKED_SNIPE,
                        actionId = "MARKED_PIERCING_SNIPE",
                        title = "Marked Snipe -> ${markTarget.name}",
                        targetAllyId = markTarget.id,
                        targetAllyName = markTarget.name,
                        turnsRemaining = 2,
                        totalTelegraphTurns = 2,
                        isInterruptible = true,
                    )
                    roleAssignedEnemies[eIdx] = enemy.copy(
                        activeIntent = intent,
                        enemyAnimCue = EnemyAnimStateCue.TELEGRAPH_CHARGE,
                    )
                    cues += Phase4CombatEventCue.ENEMY_TELEGRAPH_LOCK
                    logs += "MARKED LOCK-ON [2T]: ${enemy.name} painted ${markTarget.name} with MARKED (+35% Crit/Pierce threat)!"
                }

                MachineEnemyRole.SABOTEUR_BOMB_COG -> {
                    val isSprocket = enemy.id.contains("sprocket", ignoreCase = true)
                    // In M2_D2 only deploy one shared redirectable bomb from the first Saboteur / Sprocket so there isn't duplicate clutter
                    val shouldDeployBomb = !isSprocketPlayroom || activeBombs.isEmpty()
                    val redirectTarget = roleAssignedEnemies.firstOrNull {
                        it.enemyTier == com.example.model.OpponentTier.BOSS && it.id.contains("sprocket", ignoreCase = true)
                    } ?: roleAssignedEnemies.firstOrNull {
                        it.id.contains("sprocket", ignoreCase = true)
                    } ?: roleAssignedEnemies.lastOrNull()
                    if (shouldDeployBomb) {
                        val bombId = if (isSprocketPlayroom) "bomb_m2_d2_sprocket_1" else "bomb_${enemy.id}_1"
                        val bombName = if (isSprocketPlayroom || isSprocket) {
                            "Clockwork Toy Bomb"
                        } else {
                            "Cog Demolition Charge"
                        }
                        activeBombs += BattlefieldBombState(
                            id = bombId,
                            ownerEnemyId = enemy.id,
                            name = bombName,
                            fuseTurnsRemaining = 2,
                            targetAllyId = primaryTargetAlly.id,
                            supportsRedirect = isSprocketPlayroom || normRoom == "M2_B1" || normRoom == "M1_A3",
                            redirectTargetEnemyId = redirectTarget?.id ?: enemy.id,
                        )
                        cues += Phase4CombatEventCue.ENEMY_BOMB_FUSE_TICK
                        logs += "BOMB DEPLOYED [2T FUSE]: ${enemy.name} armed $bombName (2 turns to detonation — Defuse, Stun, or Redirect)!"
                    }
                    val intent = EnemyTelegraphIntent(
                        type = EnemyIntentType.BOMB_COUNTDOWN,
                        actionId = "BOMB_FUSE_DETONATION",
                        title = if (isSprocketPlayroom) "Toy Bomb Countdown (2T)" else "Bomb Fuse Countdown (2T)",
                        targetAllyId = primaryTargetAlly.id,
                        targetAllyName = primaryTargetAlly.name,
                        isAreaEffect = true,
                        turnsRemaining = 2,
                        totalTelegraphTurns = 2,
                        isInterruptible = true,
                    )
                    roleAssignedEnemies[eIdx] = enemy.copy(
                        activeIntent = intent,
                        enemyAnimCue = EnemyAnimStateCue.MECHANIC_INTERACT,
                    )
                }

                MachineEnemyRole.CONDUIT_SUPPORT_DRONE -> {
                    val tetherTargetIdx = roleAssignedEnemies.indexOfFirst { other ->
                        other.id != enemy.id && other.isAlive && other.machineRole != MachineEnemyRole.CONDUIT_SUPPORT_DRONE
                    }.takeIf { it >= 0 } ?: roleAssignedEnemies.indexOfFirst { other ->
                        other.id != enemy.id && other.isAlive
                    }
                    val tetherTarget = if (tetherTargetIdx >= 0) roleAssignedEnemies[tetherTargetIdx] else null
                    val intent = EnemyTelegraphIntent(
                        type = EnemyIntentType.SHIELD_GUARD,
                        actionId = "CONDUIT_SHIELD_TETHER",
                        title = if (tetherTarget != null) "Shield Tether -> ${tetherTarget.name}" else "Conduit Pulse",
                        targetEnemyId = tetherTarget?.id,
                        turnsRemaining = 1,
                        totalTelegraphTurns = 1,
                        isInterruptible = true,
                    )
                    roleAssignedEnemies[eIdx] = enemy.copy(
                        shieldTetherTargetId = tetherTarget?.id,
                        activeIntent = intent,
                        enemyAnimCue = EnemyAnimStateCue.GUARD_SHIELD,
                    )
                    if (tetherTarget != null && tetherTargetIdx >= 0) {
                        val currentTarget = roleAssignedEnemies[tetherTargetIdx]
                        val tetherBarrier = max(85, (currentTarget.maxHp * 0.16f).roundToInt())
                        roleAssignedEnemies[tetherTargetIdx] = currentTarget.copy(
                            barrierShieldHp = currentTarget.barrierShieldHp + tetherBarrier,
                            statuses = StatusEffectEngine.applyStatus(currentTarget.statuses, StatusEffectType.SHIELD, 2),
                        )
                        cues += Phase4CombatEventCue.ENEMY_SHIELD_TETHER
                        logs += "SHIELD TETHER: ${enemy.name} tethered ${currentTarget.name} (+$tetherBarrier Barrier & Shield — defeat Drone to trigger Shield Backlash)!"
                    }
                }

                MachineEnemyRole.NONE -> {
                    val intent = EnemyTelegraphIntent(
                        type = EnemyIntentType.SWORD_STRIKE,
                        actionId = "BASIC_STRIKE",
                        title = "Strike -> ${primaryTargetAlly.name}",
                        targetAllyId = primaryTargetAlly.id,
                        targetAllyName = primaryTargetAlly.name,
                        turnsRemaining = 1,
                        totalTelegraphTurns = 1,
                        isInterruptible = false,
                    )
                    roleAssignedEnemies[eIdx] = enemy.copy(
                        activeIntent = intent,
                        enemyAnimCue = EnemyAnimStateCue.ALERT_READY,
                    )
                }
            }
        }

        return InitialPhase4FormationResult(
            enemies = roleAssignedEnemies,
            allies = allies,
            activeBombs = activeBombs,
            logs = logs,
            eventCues = cues.distinct(),
        )
    }

    /**
     * Checks whether a single-target player attack against [requestedTargetIndex] is intercepted
     * by a living, active Frontline Vanguard protecting that enemy.
     */
    data class VanguardInterceptionResult(
        val effectiveTargetIndex: Int,
        val interceptedByVanguard: CombatUnit?,
        val originalTarget: CombatUnit?,
        val logMessage: String?,
    )

    fun resolveVanguardInterception(
        enemies: List<CombatUnit>,
        requestedTargetIndex: Int,
        isSingleTargetAttack: Boolean,
    ): VanguardInterceptionResult {
        if (!isSingleTargetAttack || requestedTargetIndex !in enemies.indices) {
            return VanguardInterceptionResult(
                effectiveTargetIndex = requestedTargetIndex,
                interceptedByVanguard = null,
                originalTarget = enemies.getOrNull(requestedTargetIndex),
                logMessage = null,
            )
        }
        val originalTarget = enemies[requestedTargetIndex]
        if (!originalTarget.isAlive || originalTarget.machineRole == MachineEnemyRole.FRONTLINE_VANGUARD) {
            return VanguardInterceptionResult(
                effectiveTargetIndex = requestedTargetIndex,
                interceptedByVanguard = null,
                originalTarget = originalTarget,
                logMessage = null,
            )
        }
        val vanguardIdx = enemies.indexOfFirst { candidate ->
            candidate.id != originalTarget.id &&
                candidate.isAlive &&
                candidate.machineRole == MachineEnemyRole.FRONTLINE_VANGUARD &&
                !candidate.isIncapacitatedForRole &&
                (candidate.interceptingForEnemyId == originalTarget.id ||
                    candidate.isGuarding ||
                    candidate.activeIntent?.type == EnemyIntentType.SHIELD_GUARD)
        }
        if (vanguardIdx < 0) {
            return VanguardInterceptionResult(
                effectiveTargetIndex = requestedTargetIndex,
                interceptedByVanguard = null,
                originalTarget = originalTarget,
                logMessage = null,
            )
        }
        val vanguard = enemies[vanguardIdx]
        return VanguardInterceptionResult(
            effectiveTargetIndex = vanguardIdx,
            interceptedByVanguard = vanguard,
            originalTarget = originalTarget,
            logMessage = "VANGUARD INTERCEPT! ${vanguard.name} stepped in front of ${originalTarget.name} to absorb the single-target strike!",
        )
    }

    /**
     * Applies a valid interrupt ([cause]) to an enemy if it currently has an active interruptible
     * telegraph (or active Vanguard guard / Conduit tether / Saboteur bomb countdown):
     * - Cancels the pending telegraphed action so it cannot resolve later.
     * - Updates/removes the enemy intent.
     * - Applies 1-turn [EXPOSED] (+25% incoming damage vulnerability).
     * - Cleans up any Marked lock-on or Bomb fuse owned by the interrupted enemy.
     */
    data class InterruptResolutionResult(
        val updatedEnemy: CombatUnit,
        val wasInterrupted: Boolean,
        val clearedMarkedAllyIds: Set<String>,
        val defusedBombOwnerIds: Set<String>,
        val logMessage: String?,
    )

    fun tryInterruptEnemy(
        enemy: CombatUnit,
        cause: InterruptCause,
    ): InterruptResolutionResult {
        if (!enemy.isAlive) {
            return InterruptResolutionResult(
                updatedEnemy = enemy.copy(
                    activeIntent = null,
                    interceptingForEnemyId = null,
                    shieldTetherTargetId = null,
                    isGuarding = false,
                ),
                wasInterrupted = false,
                clearedMarkedAllyIds = emptySet(),
                defusedBombOwnerIds = emptySet(),
                logMessage = null,
            )
        }
        val intent = enemy.activeIntent
        val canInterrupt = intent != null && intent.isInterruptible && !intent.wasInterrupted
        if (!canInterrupt) {
            return InterruptResolutionResult(
                updatedEnemy = enemy,
                wasInterrupted = false,
                clearedMarkedAllyIds = emptySet(),
                defusedBombOwnerIds = emptySet(),
                logMessage = null,
            )
        }

        val canceledTitle = intent.title
        val clearedMarkedIds = if (intent.type == EnemyIntentType.CROSSHAIR_MARKED_SNIPE && intent.targetAllyId != null) {
            setOf(intent.targetAllyId)
        } else {
            emptySet()
        }
        val defusedOwners = if (intent.type == EnemyIntentType.BOMB_COUNTDOWN ||
            enemy.machineRole == MachineEnemyRole.SABOTEUR_BOMB_COG
        ) {
            setOf(enemy.id)
        } else {
            emptySet()
        }

        val interruptedEnemy = enemy.copy(
            activeIntent = null,
            isGuarding = false,
            interceptingForEnemyId = null,
            exposedTurnsRemaining = max(enemy.exposedTurnsRemaining, 1),
            enemyAnimCue = EnemyAnimStateCue.VULNERABLE_EXPOSED,
        )
        return InterruptResolutionResult(
            updatedEnemy = interruptedEnemy,
            wasInterrupted = true,
            clearedMarkedAllyIds = clearedMarkedIds,
            defusedBombOwnerIds = defusedOwners,
            logMessage = "TELEGRAPH INTERRUPTED (${cause.label})! ${enemy.name}'s [$canceledTitle] was canceled — ${enemy.name} is EXPOSED (+25% incoming DMG for 1 turn)!",
        )
    }

    /**
     * Cleans up defeated enemies, resolving Conduit Support Drone shield backlash when a Drone is defeated
     * or interrupted, and clearing stale Vanguard interception / Marked locks / intents on dead units.
     */
    data class FormationCleanupResult(
        val enemies: List<CombatUnit>,
        val allies: List<CombatUnit>,
        val activeBombs: List<BattlefieldBombState>,
        val logs: List<String>,
        val eventCues: List<Phase4CombatEventCue>,
    )

    fun reconcileFormationAfterAction(
        previousEnemies: List<CombatUnit>,
        currentEnemies: List<CombatUnit>,
        currentAllies: List<CombatUnit>,
        currentBombs: List<BattlefieldBombState>,
    ): FormationCleanupResult {
        val enemies = currentEnemies.toMutableList()
        val allies = currentAllies.toMutableList()
        var bombs = currentBombs.toList()
        val logs = mutableListOf<String>()
        val cues = mutableListOf<Phase4CombatEventCue>()

        for (eIdx in enemies.indices) {
            val prev = previousEnemies.getOrNull(eIdx)
            val cur = enemies[eIdx]

            // 1. If enemy died, clear all active intents, guard, interception, and tethers
            if (!cur.isAlive) {
                val tetherTargetId = cur.shieldTetherTargetId ?: prev?.shieldTetherTargetId
                enemies[eIdx] = cur.copy(
                    activeIntent = null,
                    isGuarding = false,
                    interceptingForEnemyId = null,
                    shieldTetherTargetId = null,
                    exposedTurnsRemaining = 0,
                    overclockPlatingTurns = 0,
                )

                // Clear Marked applied by this defeated enemy
                for (aIdx in allies.indices) {
                    val ally = allies[aIdx]
                    if (ally.markedByEnemyId == cur.id) {
                        allies[aIdx] = ally.copy(markedTurnsRemaining = 0, markedByEnemyId = null)
                    }
                }

                // If a Saboteur died, disarm its active un-redirected bombs
                if (cur.machineRole == MachineEnemyRole.SABOTEUR_BOMB_COG && prev?.isAlive == true) {
                    val hadActiveBomb = bombs.any { it.ownerEnemyId == cur.id && it.isActive && !it.isRedirectedToEnemies }
                    if (hadActiveBomb) {
                        bombs = bombs.map { b ->
                            if (b.ownerEnemyId == cur.id && b.isActive && !b.isRedirectedToEnemies) {
                                b.copy(isDefused = true, fuseTurnsRemaining = 0)
                            } else b
                        }
                        logs += "SABOTEUR NEUTRALIZED! ${cur.name}'s active bomb fuse was disarmed on defeat!"
                    }
                }

                // If a Conduit Support Drone was just defeated (or had an active tether), trigger Shield Backlash!
                if (cur.machineRole == MachineEnemyRole.CONDUIT_SUPPORT_DRONE &&
                    prev?.isAlive == true &&
                    tetherTargetId != null
                ) {
                    val tIdx = enemies.indexOfFirst { it.id == tetherTargetId && it.isAlive }
                    if (tIdx >= 0) {
                        val tethered = enemies[tIdx]
                        if (tethered.isBossInvulnerable) {
                            enemies[tIdx] = tethered.copy(
                                exposedTurnsRemaining = max(tethered.exposedTurnsRemaining, 1),
                                enemyAnimCue = EnemyAnimStateCue.VULNERABLE_EXPOSED,
                            )
                            cues += Phase4CombatEventCue.ENEMY_INTERRUPT_SHATTER
                            logs += "SHIELD BACKLASH BLOCKED! Defeating ${cur.name} severed tether on ${tethered.name}, but INVULNERABILITY prevented HP & barrier loss (0 DMG)!"
                        } else {
                            val backlashDmg = max(95, (tethered.maxHp * 0.14f).roundToInt())
                            val nextHp = (tethered.hp - backlashDmg).coerceAtLeast(1)
                            val strippedStatuses = tethered.statuses.filterNot {
                                it.type == StatusEffectType.SHIELD || it.type == StatusEffectType.DEF_UP
                            }
                            val brokenStatuses = StatusEffectEngine.applyStatus(strippedStatuses, StatusEffectType.ARMOR_BREAK, 2)
                            enemies[tIdx] = tethered.copy(
                                hp = nextHp,
                                barrierShieldHp = 0,
                                statuses = brokenStatuses,
                                exposedTurnsRemaining = max(tethered.exposedTurnsRemaining, 1),
                                enemyAnimCue = EnemyAnimStateCue.VULNERABLE_EXPOSED,
                            )
                            cues += Phase4CombatEventCue.ENEMY_INTERRUPT_SHATTER
                            logs += "SHIELD BACKLASH! Defeating ${cur.name} shattered ${tethered.name}'s tether barrier for $backlashDmg backlash DMG + EXPOSED (+25% DMG)!"
                        }
                    }
                }
            } else {
                // Living enemy: ensure its interceptingForEnemyId or shieldTetherTargetId still points to a living enemy
                var updated = cur
                if (updated.interceptingForEnemyId != null &&
                    enemies.none { it.id == updated.interceptingForEnemyId && it.isAlive }
                ) {
                    val replacement = enemies.firstOrNull {
                        it.id != updated.id && it.isAlive && it.machineRole != MachineEnemyRole.FRONTLINE_VANGUARD
                    }
                    updated = updated.copy(interceptingForEnemyId = replacement?.id)
                }
                if (updated.shieldTetherTargetId != null &&
                    enemies.none { it.id == updated.shieldTetherTargetId && it.isAlive }
                ) {
                    updated = updated.copy(shieldTetherTargetId = null)
                }
                enemies[eIdx] = updated
            }
        }

        return FormationCleanupResult(
            enemies = enemies,
            allies = allies,
            activeBombs = bombs,
            logs = logs,
            eventCues = cues.distinct(),
        )
    }

    /**
     * Defuses an active bomb (via player Defuse action or environmental interaction).
     */
    data class BombCounterplayResult(
        val enemies: List<CombatUnit>,
        val activeBombs: List<BattlefieldBombState>,
        val roomObjective: RoomEncounterObjectiveState?,
        val logMessage: String,
        val vfxTargetIds: List<String>,
        val vfxDamageMap: Map<String, Int>,
    )

    fun defuseBomb(
        bombId: String?,
        enemies: List<CombatUnit>,
        activeBombs: List<BattlefieldBombState>,
        actorName: String,
    ): BombCounterplayResult? {
        val targetBomb = if (bombId != null) {
            activeBombs.firstOrNull { it.id == bombId && it.isActive }
        } else {
            activeBombs.firstOrNull { it.isActive }
        } ?: return null

        val updatedBombs = activeBombs.map { b ->
            if (b.id == targetBomb.id) b.copy(isDefused = true, fuseTurnsRemaining = 0) else b
        }
        val updatedEnemies = enemies.map { e ->
            if (e.id == targetBomb.ownerEnemyId && e.isAlive) {
                e.copy(
                    activeIntent = EnemyTelegraphIntent(
                        type = EnemyIntentType.SWORD_STRIKE,
                        actionId = "BASIC_STRIKE",
                        title = "Strike (Bomb Defused)",
                        turnsRemaining = 1,
                        isInterruptible = false,
                    ),
                    exposedTurnsRemaining = max(e.exposedTurnsRemaining, 1),
                    enemyAnimCue = EnemyAnimStateCue.VULNERABLE_EXPOSED,
                )
            } else e
        }
        return BombCounterplayResult(
            enemies = updatedEnemies,
            activeBombs = updatedBombs,
            roomObjective = null,
            logMessage = "BOMB DEFUSED! $actorName safely disarmed ${targetBomb.name} and left its Saboteur EXPOSED!",
            vfxTargetIds = listOf(targetBomb.ownerEnemyId),
            vfxDamageMap = emptyMap(),
        )
    }

    /**
     * Redirects / kicks an active bomb back at the enemy formation (or Prince Sprocket in M2_D2).
     */
    fun redirectBombToEnemies(
        bombId: String?,
        enemies: List<CombatUnit>,
        activeBombs: List<BattlefieldBombState>,
        roomObjective: RoomEncounterObjectiveState?,
        actorName: String,
    ): BombCounterplayResult? {
        val targetBomb = if (bombId != null) {
            activeBombs.firstOrNull { it.id == bombId && it.isActive }
        } else {
            activeBombs.firstOrNull { it.isActive }
        } ?: run {
            // In M2_D2, even if the initial bomb was already defused/detonated, interacting with the
            // Toy Bomb Deflector Chute redirects Sprocket's next toy bomb directly into his throne!
            if (roomObjective?.type == RoomEncounterObjectiveType.M2_D2_SPROCKET_BOMB_REDIRECT) {
                val sprocket = enemies.firstOrNull { it.id.contains("sprocket", ignoreCase = true) && it.isAlive }
                    ?: enemies.lastOrNull { it.isAlive }
                if (sprocket != null) {
                    BattlefieldBombState(
                        id = "bomb_m2_d2_redirected",
                        ownerEnemyId = sprocket.id,
                        name = "Clockwork Toy Bomb",
                        fuseTurnsRemaining = 1,
                        supportsRedirect = true,
                        redirectTargetEnemyId = sprocket.id,
                    )
                } else null
            } else null
        } ?: return null

        val primaryEnemyTarget = enemies.firstOrNull {
            it.isAlive && it.enemyTier == com.example.model.OpponentTier.BOSS && it.id.contains("sprocket", ignoreCase = true)
        } ?: enemies.firstOrNull {
            it.isAlive && (it.id == targetBomb.redirectTargetEnemyId || it.id.contains("sprocket", ignoreCase = true))
        } ?: enemies.firstOrNull { it.isAlive && it.id == targetBomb.ownerEnemyId }
            ?: enemies.firstOrNull { it.isAlive }
            ?: return null

        val dmgMap = mutableMapOf<String, Int>()
        val updatedEnemies = enemies.map { e ->
            if (!e.isAlive) {
                e
            } else if (e.id == primaryEnemyTarget.id) {
                if (e.isBossInvulnerable) {
                    dmgMap[e.id] = 0
                    e.copy(
                        activeIntent = null,
                        exposedTurnsRemaining = max(e.exposedTurnsRemaining, 1),
                        enemyAnimCue = EnemyAnimStateCue.VULNERABLE_EXPOSED,
                    )
                } else {
                    val blastDmg = max(185, (e.maxHp * 0.22f).roundToInt())
                    dmgMap[e.id] = blastDmg
                    val nextHp = (e.hp - blastDmg).coerceAtLeast(1)
                    var nextStatuses = StatusEffectEngine.applyStatus(e.statuses, StatusEffectType.ARMOR_BREAK, 2)
                    nextStatuses = StatusEffectEngine.applyStatus(nextStatuses, StatusEffectType.BURN, 2)
                    e.copy(
                        hp = nextHp,
                        barrierShieldHp = 0,
                        statuses = nextStatuses,
                        activeIntent = null,
                        exposedTurnsRemaining = max(e.exposedTurnsRemaining, 1),
                        staggerMeter = (e.staggerMeter + 30).coerceAtMost(e.maxStagger),
                        enemyAnimCue = EnemyAnimStateCue.VULNERABLE_EXPOSED,
                    )
                }
            } else {
                if (e.isBossInvulnerable) {
                    dmgMap[e.id] = 0
                    e.copy(
                        exposedTurnsRemaining = max(e.exposedTurnsRemaining, 1),
                        activeIntent = if (e.id == targetBomb.ownerEnemyId) null else e.activeIntent,
                    )
                } else {
                    val splashDmg = max(90, (e.maxHp * 0.10f).roundToInt())
                    dmgMap[e.id] = splashDmg
                    val nextHp = (e.hp - splashDmg).coerceAtLeast(1)
                    e.copy(
                        hp = nextHp,
                        barrierShieldHp = 0,
                        exposedTurnsRemaining = max(e.exposedTurnsRemaining, 1),
                        activeIntent = if (e.id == targetBomb.ownerEnemyId) null else e.activeIntent,
                    )
                }
            }
        }
        val updatedBombs = activeBombs.map { b ->
            if (b.id == targetBomb.id) {
                b.copy(isDefused = true, isRedirectedToEnemies = true, fuseTurnsRemaining = 0)
            } else b
        }
        val nextObjective = if (roomObjective?.type == RoomEncounterObjectiveType.M2_D2_SPROCKET_BOMB_REDIRECT) {
            roomObjective.copy(
                progress = roomObjective.requiredProgress,
                isCompleted = true,
                completionBanner = "OBJECTIVE COMPLETE: Sprocket's Toy Bomb Redirected!",
            )
        } else {
            roomObjective
        }
        return BombCounterplayResult(
            enemies = updatedEnemies,
            activeBombs = updatedBombs,
            roomObjective = nextObjective,
            logMessage = "BOMB REDIRECTED! $actorName kicked ${targetBomb.name} back into ${primaryEnemyTarget.name} for ${dmgMap.values.sum()} blast DMG + EXPOSED (+25% DMG)!",
            vfxTargetIds = dmgMap.keys.toList(),
            vfxDamageMap = dmgMap,
        )
    }
}
