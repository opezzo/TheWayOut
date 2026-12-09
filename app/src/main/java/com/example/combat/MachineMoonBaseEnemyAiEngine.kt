package com.example.combat

import com.example.model.DungeonEnvObjectKind
import com.example.model.EnemyTemplate
import com.example.model.MachineMoonBaseEnvironmentEngine
import com.example.model.OpponentTier
import com.example.model.PlayerProfile
import com.example.model.TacticalGridEngine
import com.example.model.StatusEffectEngine
import com.example.model.StatusEffectType
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Authoritative Machine Moon Base Enemy Roster, Specialist Cog Role AI,
 * Encounter-Dependent Reinforcement System, and Optional Mini-Boss Engine (Prompt 3).
 *
 * Rules enforced:
 * - Basic Cogs appear on every floor (Floors 1–6); encounters may be Basic-Cog-only.
 * - Floor distribution:
 *   - F1: Basic Cogs + Introductory Technicians
 *   - F2: Basic Cogs + Power-System Operators (+ F1 Technicians)
 *   - F3: Basic Cogs + Stronger Targeting Specialists (stronger Basic Cog variant, not a new class) + earlier variants
 *   - F4: Basic Cogs + Advanced Aggressive/Electrical Specialists + earlier variants
 *   - F5: Basic Cogs + Advanced Operators/Sensor Specialists + earlier variants
 *   - F6: Basic Cogs + Advanced Specialists + Royal Machine Guard (Floor 6 exclusive) + earlier variants
 * - Role AI Priority:
 *   1. Technicians prioritize repairing/restoring eligible machinery, defenses, and damaged allies.
 *   2. Operators prioritize activating/operating connected security systems, turrets, hazards, and reinforcing Commanders.
 *   3. Commanders prioritize coordinating allies, protecting Technicians, and directing tactical focus fire.
 * - Destroying a Cog immediately disables its role. Dead/incapacitated Cogs never repair, operate, or coordinate.
 * - Cogs are machines following directives: they NEVER retreat or surrender.
 * - Cogs recognize Ranger actions (disabling machinery, destroying turrets, eliminating support Cogs) and adapt targeting.
 */
object MachineMoonBaseEnemyAiEngine {

    /** Cogs are machines following directives; they never retreat or surrender. */
    const val COGS_CAN_RETREAT: Boolean = false
    const val COGS_CAN_SURRENDER: Boolean = false

    /**
     * Authoritative enemy archetype pool available on a given floor (1..6).
     * Guarantees Basic Cogs appear on every floor and earlier variants remain available on deeper floors,
     * while floor-exclusive variants (such as Floor 6 Royal Machine Guard) never leak onto earlier floors.
     */
    fun availableRosterForFloor(floorNumber: Int): List<MachineMoonBaseEnemyArchetypeId> {
        val f = floorNumber.coerceIn(1, 6)
        return MachineMoonBaseEnemyArchetypeId.entries.filter { arch ->
            if (arch.isFloorExclusive) arch.introducedFloor == f else arch.introducedFloor <= f
        }
    }

    /**
     * Returns the room-appropriate Machine Empire enemy composition for any Machine Moon Base room.
     * Ensures:
     * - Basic-Cog-only patrol rooms exist on early/mid floors.
     * - Floor-specific specialist roles appear according to the room's facility department.
     * - Earlier variants continue appearing alongside newer specialists on deeper floors.
     */
    fun rosterArchetypesForRoom(roomId: String, floorNumber: Int): List<MachineMoonBaseEnemyArchetypeId> {
        val norm = roomId.uppercase()
        return when (norm) {
            // Floor 1 — Klank & Orbus: Basic Cogs & Introductory Technicians (includes Basic-Cog-only patrol)
            "M1_A3" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
            )
            "M1_B1" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.FOUNDRY_TECHNICIAN,
            )
            "M1_B2", "M1_C2" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.FOUNDRY_TECHNICIAN,
            )

            // Floor 2 — Prince Sprocket: Basic Cogs & Power-System Operators (+ F1 Technician)
            "M2_B1" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.POWER_OPERATOR,
            )
            "M2_C2" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.POWER_OPERATOR,
                MachineMoonBaseEnemyArchetypeId.FOUNDRY_TECHNICIAN,
            )
            "M2_E2" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
            )

            // Floor 3 — Princess Archerina: Basic Cogs & Stronger Targeting Specialists (+ earlier variants)
            "M3_B1" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.TARGETING_SPECIALIST_COG,
            )
            "M3_C2" -> listOf(
                MachineMoonBaseEnemyArchetypeId.TARGETING_SPECIALIST_COG,
                MachineMoonBaseEnemyArchetypeId.POWER_OPERATOR,
            )
            "M3_D1" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.TARGETING_SPECIALIST_COG,
                MachineMoonBaseEnemyArchetypeId.FOUNDRY_TECHNICIAN,
            )

            // Floor 4 — Prince Gasket: Basic Cogs & Advanced Aggressive/Electrical Specialists (+ earlier variants)
            "M4_B1" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.VOLT_STRIKER_COG,
            )
            "M4_C2" -> listOf(
                MachineMoonBaseEnemyArchetypeId.VOLT_STRIKER_COG,
                MachineMoonBaseEnemyArchetypeId.ARC_COMMANDER_COG,
                MachineMoonBaseEnemyArchetypeId.FOUNDRY_TECHNICIAN,
            )
            "M4_D4", "M4_E4" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.VOLT_STRIKER_COG,
                MachineMoonBaseEnemyArchetypeId.POWER_OPERATOR,
            )

            // Floor 5 — Queen Machina: Basic Cogs & Advanced Operators/Sensor Specialists (+ earlier variants)
            "M5_B1" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.OPTIC_SENSOR_OPERATOR,
                MachineMoonBaseEnemyArchetypeId.TARGETING_SPECIALIST_COG,
            )
            "M5_C2" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.SPIRE_SENSOR_COMMANDER,
                MachineMoonBaseEnemyArchetypeId.OPTIC_SENSOR_OPERATOR,
            )
            "M5_E3" -> listOf(
                MachineMoonBaseEnemyArchetypeId.VOLT_STRIKER_COG,
                MachineMoonBaseEnemyArchetypeId.OPTIC_SENSOR_OPERATOR,
                MachineMoonBaseEnemyArchetypeId.FOUNDRY_TECHNICIAN,
            )

            // Floor 6 — King Mondo: Basic Cogs, Advanced Specialists & Royal Machine Guard
            "M6_B1" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.ROYAL_MACHINE_GUARD,
                MachineMoonBaseEnemyArchetypeId.OPTIC_SENSOR_OPERATOR,
            )
            "M6_D1" -> listOf(
                MachineMoonBaseEnemyArchetypeId.ROYAL_MACHINE_GUARD,
                MachineMoonBaseEnemyArchetypeId.TARGETING_SPECIALIST_COG,
                MachineMoonBaseEnemyArchetypeId.ROYAL_CITADEL_TECHNICIAN,
            )
            "M6_E2" -> listOf(
                MachineMoonBaseEnemyArchetypeId.BASIC_COG,
                MachineMoonBaseEnemyArchetypeId.ROYAL_MACHINE_GUARD,
                MachineMoonBaseEnemyArchetypeId.SPIRE_SENSOR_COMMANDER,
            )

            else -> when (floorNumber.coerceIn(1, 6)) {
                1 -> listOf(MachineMoonBaseEnemyArchetypeId.BASIC_COG, MachineMoonBaseEnemyArchetypeId.FOUNDRY_TECHNICIAN)
                2 -> listOf(MachineMoonBaseEnemyArchetypeId.BASIC_COG, MachineMoonBaseEnemyArchetypeId.POWER_OPERATOR)
                3 -> listOf(MachineMoonBaseEnemyArchetypeId.BASIC_COG, MachineMoonBaseEnemyArchetypeId.TARGETING_SPECIALIST_COG)
                4 -> listOf(MachineMoonBaseEnemyArchetypeId.BASIC_COG, MachineMoonBaseEnemyArchetypeId.VOLT_STRIKER_COG, MachineMoonBaseEnemyArchetypeId.ARC_COMMANDER_COG)
                5 -> listOf(MachineMoonBaseEnemyArchetypeId.BASIC_COG, MachineMoonBaseEnemyArchetypeId.OPTIC_SENSOR_OPERATOR, MachineMoonBaseEnemyArchetypeId.SPIRE_SENSOR_COMMANDER)
                else -> listOf(MachineMoonBaseEnemyArchetypeId.BASIC_COG, MachineMoonBaseEnemyArchetypeId.ROYAL_MACHINE_GUARD, MachineMoonBaseEnemyArchetypeId.ROYAL_CITADEL_TECHNICIAN)
            }
        }
    }

    /**
     * Resolves the [CogSpecialistRole] of any enemy CombatUnit from its ID, name, and floor.
     */
    fun resolveCogRole(enemy: CombatUnit, floorNumber: Int, roomId: String): CogSpecialistRole {
        if (enemy.cogRole != CogSpecialistRole.BASIC) return enemy.cogRole
        val combined = "${enemy.id} ${enemy.name}".lowercase()
        return when {
            "technician" in combined || "tech" in combined || "conduit" in combined || "drone" in combined ->
                CogSpecialistRole.TECHNICIAN
            "operator" in combined || "sensor" in combined || "relay" in combined ->
                CogSpecialistRole.OPERATOR
            "commander" in combined || "overseer" in combined || "royal_machine_guard" in combined || "royal machine guard" in combined ->
                CogSpecialistRole.COMMANDER
            "targeting" in combined || "volt" in combined || "basic_cog" in combined ->
                CogSpecialistRole.BASIC
            enemy.machineRole == MachineEnemyRole.CONDUIT_SUPPORT_DRONE -> CogSpecialistRole.TECHNICIAN
            enemy.machineRole == MachineEnemyRole.TACTICAL_CONTROLLER && floorNumber in listOf(2, 5) -> CogSpecialistRole.OPERATOR
            enemy.machineRole == MachineEnemyRole.TACTICAL_CONTROLLER && floorNumber >= 4 -> CogSpecialistRole.COMMANDER
            roomId.uppercase() in setOf("M1_B1", "M1_B2", "M1_C2") && enemy.gridSlot > 0 -> CogSpecialistRole.TECHNICIAN
            roomId.uppercase() in setOf("M2_B1", "M2_C2") && enemy.gridSlot > 0 -> CogSpecialistRole.OPERATOR
            else -> CogSpecialistRole.BASIC
        }
    }

    /**
     * Resolves an enemy's MachineMoonBaseEnemyArchetypeId for display/telemetry/roster auditing.
     */
    fun resolveArchetypeForUnit(enemy: CombatUnit, floorNumber: Int): MachineMoonBaseEnemyArchetypeId {
        val idLower = enemy.id.lowercase()
        val nameLower = enemy.name.lowercase()
        MachineMoonBaseEnemyArchetypeId.entries.firstOrNull { arch ->
            arch.id in idLower || arch.displayName.lowercase() in nameLower
        }?.let { return it }

        return when (enemy.cogRole) {
            CogSpecialistRole.TECHNICIAN -> if (floorNumber >= 6) {
                MachineMoonBaseEnemyArchetypeId.ROYAL_CITADEL_TECHNICIAN
            } else {
                MachineMoonBaseEnemyArchetypeId.FOUNDRY_TECHNICIAN
            }
            CogSpecialistRole.OPERATOR -> if (floorNumber >= 5) {
                MachineMoonBaseEnemyArchetypeId.OPTIC_SENSOR_OPERATOR
            } else {
                MachineMoonBaseEnemyArchetypeId.POWER_OPERATOR
            }
            CogSpecialistRole.COMMANDER -> when {
                floorNumber >= 6 -> MachineMoonBaseEnemyArchetypeId.ROYAL_MACHINE_GUARD
                floorNumber == 5 -> MachineMoonBaseEnemyArchetypeId.SPIRE_SENSOR_COMMANDER
                else -> MachineMoonBaseEnemyArchetypeId.ARC_COMMANDER_COG
            }
            CogSpecialistRole.BASIC -> when {
                "targeting" in nameLower || enemy.machineRole == MachineEnemyRole.ARTILLERY_MARKSMAN ->
                    MachineMoonBaseEnemyArchetypeId.TARGETING_SPECIALIST_COG
                "volt" in nameLower || (floorNumber == 4 && enemy.machineRole == MachineEnemyRole.SABOTEUR_BOMB_COG) ->
                    MachineMoonBaseEnemyArchetypeId.VOLT_STRIKER_COG
                else -> MachineMoonBaseEnemyArchetypeId.BASIC_COG
            }
        }
    }

    /**
     * Assigns floor-authentic Cog specialist roles onto newly spawned Machine Moon Base combat enemies.
     */
    fun enrichEnemiesWithCogRoles(
        enemies: List<CombatUnit>,
        floorNumber: Int,
        roomId: String,
    ): List<CombatUnit> {
        val roomRoster = rosterArchetypesForRoom(roomId, floorNumber)
        return enemies.mapIndexed { idx, enemy ->
            val isBoss = enemy.enemyTier == OpponentTier.BOSS ||
                enemy.enemyTier == OpponentTier.GIANT_BOSS ||
                (enemy.id.startsWith("boss_machine_") && !enemy.id.contains("cog")) ||
                enemy.id == "giant_king_mondo"
            if (isBoss) {
                enemy.copy(cogRole = CogSpecialistRole.COMMANDER)
            } else if ("miniboss" in enemy.id.lowercase()) {
                enemy.copy(cogRole = CogSpecialistRole.COMMANDER)
            } else {
                val explicitRole = resolveCogRole(enemy, floorNumber, roomId)
                val rosterArch = roomRoster.getOrNull(idx)
                val resolvedRole = if (explicitRole != CogSpecialistRole.BASIC) {
                    explicitRole
                } else {
                    rosterArch?.role ?: CogSpecialistRole.BASIC
                }
                enemy.copy(cogRole = resolvedRole)
            }
        }
    }

    // ============================================================================================
    // SPECIALIST COG ROLE AI — DECISION & EXECUTION
    // ============================================================================================

    enum class CogAiActionKind {
        REPAIR_MACHINERY_OR_TURRET,
        REPAIR_OR_SUPPORT_ALLY,
        OPERATE_TURRET_OR_SECURITY,
        OPERATE_HAZARD_OR_REINFORCE_COMMANDER,
        COMMANDER_COORDINATE_AND_PROTECT,
        NECROMANCER_REVIVE_MINION,
        MINIBOSS_SIGNATURE_STRIKE,
        DIRECTED_STRIKE,
        FALLBACK_STRIKE,
    }

    data class CogAiTurnDecision(
        val actorId: String,
        val role: CogSpecialistRole,
        val actionKind: CogAiActionKind,
        val targetAllyId: String? = null,
        val targetEnemyId: String? = null,
        val targetObjectId: String? = null,
        val updatedEnemies: List<CombatUnit>,
        val updatedEnvObjects: List<DungeonBattleEnvObject>,
        val updatedHazard: RoomCombatHazardState?,
        val updatedDirectiveTargetAllyId: String?,
        val damageDealtToAlly: Int = 0,
        val logMessage: String,
        val animHook: Prompt3CombatAnimHook,
    )

    /**
     * Records a disruptive Ranger action (destroying a turret, disabling security/machinery,
     * defeating a Technician/Operator/Commander) so Cogs recognize and prioritize that Ranger!
     */
    fun recordRangerThreatAction(
        currentThreatScores: Map<String, Int>,
        rangerId: String,
        threatWeight: Int,
    ): Map<String, Int> {
        if (rangerId.isBlank() || threatWeight <= 0) return currentThreatScores
        val next = currentThreatScores.toMutableMap()
        next[rangerId] = (next[rangerId] ?: 0) + threatWeight
        return next
    }

    /**
     * Selects the highest-priority living Ranger target, honoring:
     * 1. Active Commander focus-fire directive (if a living Commander is still standing!)
     * 2. Highest Ranger threat score (Rangers who disrupted machinery/security/support Cogs)
     * 3. Marked Rangers or frontline Rangers.
     */
    fun selectAdaptiveTargetAlly(
        allies: List<CombatUnit>,
        enemies: List<CombatUnit>,
        commanderDirectiveTargetId: String?,
        rangerThreatScores: Map<String, Int>,
    ): CombatUnit? {
        val livingAllies = allies.filter { it.isAlive }
        if (livingAllies.isEmpty()) return null

        val hasLivingCommander = enemies.any {
            it.isAlive && !it.isIncapacitatedForRole && it.cogRole == CogSpecialistRole.COMMANDER
        }
        if (hasLivingCommander && commanderDirectiveTargetId != null) {
            livingAllies.firstOrNull { it.id == commanderDirectiveTargetId }?.let { return it }
        }

        // Highest threat Ranger (who disabled machinery/security or eliminated support Cogs)
        val topThreat = livingAllies
            .map { ally -> ally to (rangerThreatScores[ally.id] ?: 0) }
            .filter { it.second > 0 }
            .maxByOrNull { it.second }
            ?.first
        if (topThreat != null) return topThreat

        // Marked target
        livingAllies.firstOrNull { it.isMarked }?.let { return it }

        // Frontline fallback
        return livingAllies.firstOrNull { TacticalGridEngine.isFrontSlot(it.gridSlot) } ?: livingAllies.first()
    }

    /**
     * Immediately disables a destroyed Cog's role effects (clears Commander directives if no Commander remains,
     * cleans up dead unit states so living Cogs adapt immediately).
     */
    fun reconcileRolesAfterUnitChange(
        enemies: List<CombatUnit>,
        currentDirectiveTargetAllyId: String?,
    ): Pair<List<CombatUnit>, String?> {
        val hasLivingCommander = enemies.any {
            it.isAlive && !it.isIncapacitatedForRole && it.cogRole == CogSpecialistRole.COMMANDER
        }
        val nextDirective = if (hasLivingCommander) currentDirectiveTargetAllyId else null
        val cleaned = enemies.map { e ->
            if (!e.isAlive) {
                e.copy(
                    isGuarding = false,
                    interceptingForEnemyId = null,
                    shieldTetherTargetId = null,
                    activeIntent = null,
                )
            } else {
                e
            }
        }
        return cleaned to nextDirective
    }

    /**
     * Executes one specialist Cog's adaptive turn decision following the strict priority hierarchy:
     * 1. Technician: repair eligible machinery/turrets -> repair damaged ally -> fallback attack.
     * 2. Operator: operate active turret/security -> escalate hazard or reinforce living Commander -> fallback attack.
     * 3. Commander: coordinate & protect living Technician / issue adaptive focus-fire directive -> fallback attack.
     * 4. Basic Cog: obey living Commander directive or strike highest-threat Ranger.
     * 5. Optional Mini-Boss Necromancer Cog: revive a defeated Cog minion when available!
     */
    fun executeCogSpecialistTurn(
        actorIndex: Int,
        enemies: List<CombatUnit>,
        allies: List<CombatUnit>,
        envObjects: List<DungeonBattleEnvObject>,
        hazard: RoomCombatHazardState?,
        commanderDirectiveTargetId: String?,
        rangerThreatScores: Map<String, Int>,
        roomId: String,
    ): CogAiTurnDecision? {
        val actor = enemies.getOrNull(actorIndex) ?: return null
        if (!actor.isAlive || actor.isIncapacitatedForRole) return null

        val livingAllies = allies.filter { it.isAlive }
        if (livingAllies.isEmpty()) return null

        val mutableEnemies = enemies.toMutableList()
        val mutableObjects = envObjects.toMutableList()
        val threatTarget = selectAdaptiveTargetAlly(allies, enemies, commanderDirectiveTargetId, rangerThreatScores)
            ?: livingAllies.first()

        // Special Case: Secret Necromancer Cog Soldier revives defeated Cog minions!
        val isNecromancer = "necromancer" in actor.id.lowercase() || "necromancer" in actor.name.lowercase()
        if (isNecromancer) {
            val deadMinionIdx = mutableEnemies.indexOfFirst { other ->
                other.id != actor.id && !other.isAlive && other.enemyTier != OpponentTier.BOSS && other.enemyTier != OpponentTier.GIANT_BOSS
            }
            if (deadMinionIdx >= 0) {
                val fallen = mutableEnemies[deadMinionIdx]
                val revivedHp = max(120, (fallen.maxHp * 0.50f).roundToInt())
                mutableEnemies[deadMinionIdx] = fallen.copy(
                    hp = revivedHp,
                    barrierShieldHp = max(60, (fallen.maxHp * 0.12f).roundToInt()),
                    statuses = emptyList(),
                    exposedTurnsRemaining = 0,
                    enemyAnimCue = EnemyAnimStateCue.ALERT_READY,
                )
                return CogAiTurnDecision(
                    actorId = actor.id,
                    role = actor.cogRole,
                    actionKind = CogAiActionKind.NECROMANCER_REVIVE_MINION,
                    targetEnemyId = fallen.id,
                    updatedEnemies = mutableEnemies,
                    updatedEnvObjects = mutableObjects,
                    updatedHazard = hazard,
                    updatedDirectiveTargetAllyId = commanderDirectiveTargetId,
                    logMessage = "SCRAP REANIMATION! ${actor.name} reconstructed ${fallen.name} ($revivedHp HP) from the scrap pile!",
                    animHook = Prompt3CombatAnimHook.MINIBOSS_NECROMANCER_REVIVE,
                )
            }
        }

        // Role 1: TECHNICIAN (Priority #1: Repair eligible machinery/turrets -> repair living ally -> fallback attack)
        if (actor.cogRole == CogSpecialistRole.TECHNICIAN) {
            val repairableObjIdx = mutableObjects.indexOfFirst { obj ->
                obj.isRepairableByTechnician &&
                    !obj.isPermanentlyDestroyed &&
                    (obj.hp in 1 until obj.maxHp || (obj.isDisabled && obj.kind == DungeonEnvObjectKind.CEILING_TURRET))
            }
            if (repairableObjIdx >= 0) {
                val obj = mutableObjects[repairableObjIdx]
                val repairAmt = max(140, (obj.maxHp * 0.35f).roundToInt())
                val restored = obj.copy(
                    hp = (obj.hp + repairAmt).coerceAtMost(obj.maxHp),
                    isDisabled = false,
                    turretState = if (obj.kind == DungeonEnvObjectKind.CEILING_TURRET) TurretLifecycleState.ACQUIRING_TARGET else obj.turretState,
                )
                mutableObjects[repairableObjIdx] = restored
                return CogAiTurnDecision(
                    actorId = actor.id,
                    role = CogSpecialistRole.TECHNICIAN,
                    actionKind = CogAiActionKind.REPAIR_MACHINERY_OR_TURRET,
                    targetObjectId = obj.id,
                    updatedEnemies = mutableEnemies,
                    updatedEnvObjects = mutableObjects,
                    updatedHazard = hazard,
                    updatedDirectiveTargetAllyId = commanderDirectiveTargetId,
                    logMessage = "TECHNICIAN REPAIR: ${actor.name} restored ${obj.name} (+$repairAmt integrity)!",
                    animHook = Prompt3CombatAnimHook.COG_TECHNICIAN_REPAIR,
                )
            }

            // Repair/support most damaged living ally (prioritizing Commanders/Operators/Bosses)
            val damagedAllyIdx = mutableEnemies.indices
                .filter { i ->
                    val u = mutableEnemies[i]
                    u.isAlive && u.hp < u.maxHp
                }
                .sortedWith(
                    compareBy<Int> { i ->
                        when (mutableEnemies[i].cogRole) {
                            CogSpecialistRole.COMMANDER -> 0
                            CogSpecialistRole.OPERATOR -> 1
                            CogSpecialistRole.TECHNICIAN -> 2
                            CogSpecialistRole.BASIC -> 3
                        }
                    }.thenBy { i -> mutableEnemies[i].hp.toFloat() / mutableEnemies[i].maxHp.coerceAtLeast(1) },
                )
                .firstOrNull()

            if (damagedAllyIdx != null) {
                val targetUnit = mutableEnemies[damagedAllyIdx]
                val healAmt = max(95, (targetUnit.maxHp * 0.16f).roundToInt())
                val shieldAmt = max(70, (targetUnit.maxHp * 0.10f).roundToInt())
                mutableEnemies[damagedAllyIdx] = targetUnit.copy(
                    hp = (targetUnit.hp + healAmt).coerceAtMost(targetUnit.maxHp),
                    barrierShieldHp = targetUnit.barrierShieldHp + shieldAmt,
                )
                return CogAiTurnDecision(
                    actorId = actor.id,
                    role = CogSpecialistRole.TECHNICIAN,
                    actionKind = CogAiActionKind.REPAIR_OR_SUPPORT_ALLY,
                    targetEnemyId = targetUnit.id,
                    updatedEnemies = mutableEnemies,
                    updatedEnvObjects = mutableObjects,
                    updatedHazard = hazard,
                    updatedDirectiveTargetAllyId = commanderDirectiveTargetId,
                    logMessage = "TECHNICIAN SUPPORT: ${actor.name} repaired ${targetUnit.name} (+$healAmt HP, +$shieldAmt Barrier)!",
                    animHook = Prompt3CombatAnimHook.COG_TECHNICIAN_REPAIR,
                )
            }
        }

        // Role 2: OPERATOR (Priority #2: Operate active turret/security -> escalate hazard or reinforce Commander -> fallback attack)
        if (actor.cogRole == CogSpecialistRole.OPERATOR) {
            val operableTurretIdx = mutableObjects.indexOfFirst { obj ->
                obj.kind == DungeonEnvObjectKind.CEILING_TURRET && !obj.isDestroyed && !obj.isDisabled
            }
            if (operableTurretIdx >= 0) {
                val turret = mutableObjects[operableTurretIdx]
                val boostedCharge = (turret.chargeProgress + 1).coerceAtMost(turret.chargeRequiredTurns)
                val updatedTurret = turret.copy(
                    chargeProgress = boostedCharge,
                    turretState = TurretLifecycleState.CHARGING,
                    targetAllyId = threatTarget.id,
                    intentSummary = "Operator Overclock -> ${threatTarget.name} (${boostedCharge}/${turret.chargeRequiredTurns})",
                )
                mutableObjects[operableTurretIdx] = updatedTurret
                return CogAiTurnDecision(
                    actorId = actor.id,
                    role = CogSpecialistRole.OPERATOR,
                    actionKind = CogAiActionKind.OPERATE_TURRET_OR_SECURITY,
                    targetObjectId = turret.id,
                    targetAllyId = threatTarget.id,
                    updatedEnemies = mutableEnemies,
                    updatedEnvObjects = mutableObjects,
                    updatedHazard = hazard,
                    updatedDirectiveTargetAllyId = commanderDirectiveTargetId,
                    logMessage = "OPERATOR OVERRIDE: ${actor.name} overclocked ${turret.name} toward ${threatTarget.name} (Charge $boostedCharge/${turret.chargeRequiredTurns})!",
                    animHook = Prompt3CombatAnimHook.COG_OPERATOR_SECURITY_ACTIVATE,
                )
            }

            if (hazard != null && !hazard.isDisabled && hazard.state != CombatHazardState.OVERLOADED) {
                val nextHazardState = when (hazard.state) {
                    CombatHazardState.INACTIVE -> CombatHazardState.WARNING
                    CombatHazardState.WARNING -> CombatHazardState.ACTIVE
                    CombatHazardState.ACTIVE -> CombatHazardState.OVERLOADED
                    else -> hazard.state
                }
                val updatedHazard = hazard.copy(state = nextHazardState, turnsInCurrentState = 0)
                return CogAiTurnDecision(
                    actorId = actor.id,
                    role = CogSpecialistRole.OPERATOR,
                    actionKind = CogAiActionKind.OPERATE_HAZARD_OR_REINFORCE_COMMANDER,
                    updatedEnemies = mutableEnemies,
                    updatedEnvObjects = mutableObjects,
                    updatedHazard = updatedHazard,
                    updatedDirectiveTargetAllyId = commanderDirectiveTargetId,
                    logMessage = "OPERATOR SYSTEM LINK: ${actor.name} escalated ${hazard.name} to ${nextHazardState.label.uppercase()}!",
                    animHook = Prompt3CombatAnimHook.COG_OPERATOR_SECURITY_ACTIVATE,
                )
            }

            val commanderIdx = mutableEnemies.indexOfFirst { other ->
                other.id != actor.id && other.isAlive && other.cogRole == CogSpecialistRole.COMMANDER
            }
            if (commanderIdx >= 0) {
                val cmdr = mutableEnemies[commanderIdx]
                val shieldBoost = max(90, (cmdr.maxHp * 0.14f).roundToInt())
                mutableEnemies[commanderIdx] = cmdr.copy(
                    barrierShieldHp = cmdr.barrierShieldHp + shieldBoost,
                    statuses = StatusEffectEngine.applyStatus(cmdr.statuses, StatusEffectType.ATK_UP, 2),
                )
                return CogAiTurnDecision(
                    actorId = actor.id,
                    role = CogSpecialistRole.OPERATOR,
                    actionKind = CogAiActionKind.OPERATE_HAZARD_OR_REINFORCE_COMMANDER,
                    targetEnemyId = cmdr.id,
                    updatedEnemies = mutableEnemies,
                    updatedEnvObjects = mutableObjects,
                    updatedHazard = hazard,
                    updatedDirectiveTargetAllyId = commanderDirectiveTargetId,
                    logMessage = "OPERATOR REINFORCEMENT: ${actor.name} routed auxiliary power to ${cmdr.name} (+$shieldBoost Barrier + ATK UP)!",
                    animHook = Prompt3CombatAnimHook.COG_OPERATOR_SECURITY_ACTIVATE,
                )
            }
        }

        // Role 3: COMMANDER (Priority #3: Coordinate allies, protect Technicians, issue adaptive focus-fire directive)
        if (actor.cogRole == CogSpecialistRole.COMMANDER) {
            val livingTechIdx = mutableEnemies.indexOfFirst { other ->
                other.id != actor.id && other.isAlive && other.cogRole == CogSpecialistRole.TECHNICIAN
            }
            val livingAlliesCount = mutableEnemies.count { it.isAlive && it.id != actor.id }
            if (livingAlliesCount > 0 && (livingTechIdx >= 0 || commanderDirectiveTargetId != threatTarget.id)) {
                if (livingTechIdx >= 0) {
                    val tech = mutableEnemies[livingTechIdx]
                    mutableEnemies[livingTechIdx] = tech.copy(
                        barrierShieldHp = tech.barrierShieldHp + max(100, (tech.maxHp * 0.16f).roundToInt()),
                        statuses = StatusEffectEngine.applyStatus(tech.statuses, StatusEffectType.SHIELD, 2),
                    )
                    mutableEnemies[actorIndex] = actor.copy(
                        isGuarding = true,
                        interceptingForEnemyId = tech.id,
                    )
                }
                // Coordinate all living allies with tactical ATK buff and focus-fire directive on highest-threat Ranger
                for (i in mutableEnemies.indices) {
                    val allyUnit = mutableEnemies[i]
                    if (allyUnit.isAlive && allyUnit.id != actor.id) {
                        mutableEnemies[i] = allyUnit.copy(
                            statuses = StatusEffectEngine.applyStatus(allyUnit.statuses, StatusEffectType.ATK_UP, 2),
                        )
                    }
                }
                val techNote = if (livingTechIdx >= 0) " shielding ${mutableEnemies[livingTechIdx].name} and" else ""
                return CogAiTurnDecision(
                    actorId = actor.id,
                    role = CogSpecialistRole.COMMANDER,
                    actionKind = CogAiActionKind.COMMANDER_COORDINATE_AND_PROTECT,
                    targetAllyId = threatTarget.id,
                    targetEnemyId = if (livingTechIdx >= 0) mutableEnemies[livingTechIdx].id else null,
                    updatedEnemies = mutableEnemies,
                    updatedEnvObjects = mutableObjects,
                    updatedHazard = hazard,
                    updatedDirectiveTargetAllyId = threatTarget.id,
                    logMessage = "COMMANDER DIRECTIVE: ${actor.name} coordinated Machine forces,$techNote marking ${threatTarget.name} for focus fire!",
                    animHook = Prompt3CombatAnimHook.COG_COMMANDER_COORDINATE,
                )
            }
        }

        // Sensible fallback (never wastes turn!): strike adaptive priority Ranger
        val directedByCommander = commanderDirectiveTargetId == threatTarget.id &&
            enemies.any { it.isAlive && it.cogRole == CogSpecialistRole.COMMANDER }
        val baseDmg = max(48, (actor.atk * (if (directedByCommander) 1.15f else 1.0f) - threatTarget.def * 0.42f).roundToInt())
        val isMiniBoss = "miniboss" in actor.id.lowercase()
        val actionKind = when {
            isMiniBoss -> CogAiActionKind.MINIBOSS_SIGNATURE_STRIKE
            directedByCommander -> CogAiActionKind.DIRECTED_STRIKE
            else -> CogAiActionKind.FALLBACK_STRIKE
        }
        val logText = when (actionKind) {
            CogAiActionKind.MINIBOSS_SIGNATURE_STRIKE ->
                "MINI-BOSS SURGE! ${actor.name} unleashed a signature strike on ${threatTarget.name} for $baseDmg DMG!"
            CogAiActionKind.DIRECTED_STRIKE ->
                "DIRECTED ASSAULT: ${actor.name} executed Commander focus-fire against ${threatTarget.name} for $baseDmg DMG!"
            else ->
                "${actor.name} engaged ${threatTarget.name} for $baseDmg DMG!"
        }
        return CogAiTurnDecision(
            actorId = actor.id,
            role = actor.cogRole,
            actionKind = actionKind,
            targetAllyId = threatTarget.id,
            updatedEnemies = mutableEnemies,
            updatedEnvObjects = mutableObjects,
            updatedHazard = hazard,
            updatedDirectiveTargetAllyId = commanderDirectiveTargetId,
            damageDealtToAlly = baseDmg,
            logMessage = logText,
            animHook = if (isMiniBoss) Prompt3CombatAnimHook.MINIBOSS_SIGNATURE_SKILL else Prompt3CombatAnimHook.ENEMY_ATTACK,
        )
    }

    // ============================================================================================
    // ENCOUNTER-DEPENDENT REINFORCEMENTS (SECTION 3)
    // ============================================================================================

    const val WEEKLY_SPAWNER_DISABLED_PREFIX = "sec_spawner_off:"

    fun spawnerDisabledWeeklyKey(roomId: String, sourceObjectId: String): String =
        "$WEEKLY_SPAWNER_DISABLED_PREFIX${roomId.uppercase()}:$sourceObjectId"

    /**
     * Resolves encounter-dependent reinforcement rules per room (no universal cap!).
     * - Some rooms have NONE (standard patrols, mini-bosses).
     * - Some rooms have FINITE reinforcement reserves (e.g., Floor 2 Assembly Line `M2_C2`, Floor 4 Arena Gate `M4_D4`).
     * - Some rooms have SYSTEM_DRIVEN reinforcement bays that continuously deploy Cogs UNTIL disabled/destroyed
     *   (integrates with Prompt 2's weekly environmental state so disabling the system persists for the weekly run!).
     */
    fun resolveReinforcementStateForRoom(
        roomId: String,
        floorNumber: Int,
        profile: PlayerProfile?,
        weekKey: String,
    ): EncounterReinforcementState {
        val norm = roomId.uppercase()
        val weeklySet = profile?.gridDungeonWeeklyClearedRooms?.keys.orEmpty()

        return when (norm) {
            // System-driven Floor 1 Foundry Drop-Chute (stops once foundry conveyor/spawner is disabled!)
            "M1_B2" -> {
                val srcId = "env_m1_b2_wall"
                val disabled = spawnerDisabledWeeklyKey(norm, srcId) in weeklySet ||
                    (profile != null && MachineMoonBaseEnvironmentEngine.isRemoteSystemActive(profile, "remote_f1_spawner_off", weekKey))
                EncounterReinforcementState(
                    mode = ReinforcementMode.SYSTEM_DRIVEN,
                    sourceObjectId = srcId,
                    linkedPrompt2ObjectId = "env_f1_b2_relay",
                    spawnerDisplayName = "Foundry Conveyor Drop-Chute",
                    spawnIntervalTurns = 2,
                    turnsUntilNextSpawn = 2,
                    maxSimultaneousEnemies = 3,
                    spawnArchetypeIds = listOf(MachineMoonBaseEnemyArchetypeId.BASIC_COG, MachineMoonBaseEnemyArchetypeId.FOUNDRY_TECHNICIAN),
                    isSystemDisabled = disabled,
                    playerFeedbackHint = "Disable or breach the Foundry Drop-Chute machinery to halt continuous Cog reinforcements.",
                )
            }
            // Finite Floor 2 Assembly Reserve
            "M2_C2" -> EncounterReinforcementState(
                mode = ReinforcementMode.FINITE,
                spawnerDisplayName = "Assembly Line Reserve Queue",
                maxFiniteSpawns = 2,
                spawnIntervalTurns = 2,
                turnsUntilNextSpawn = 2,
                maxSimultaneousEnemies = 4,
                spawnArchetypeIds = listOf(MachineMoonBaseEnemyArchetypeId.BASIC_COG, MachineMoonBaseEnemyArchetypeId.POWER_OPERATOR),
                playerFeedbackHint = "Finite assembly reserve: up to 2 backup Cogs will deploy from the line.",
            )
            // System-driven Floor 3 Defense Grid Deployment Pad
            "M3_D1" -> {
                val srcId = "env_m3_d1_battery"
                val disabled = spawnerDisabledWeeklyKey(norm, srcId) in weeklySet
                EncounterReinforcementState(
                    mode = ReinforcementMode.SYSTEM_DRIVEN,
                    sourceObjectId = srcId,
                    linkedPrompt2ObjectId = "env_f3_c1_sensor_grid",
                    spawnerDisplayName = "Parapet Drop-Pod Beacon",
                    spawnIntervalTurns = 2,
                    turnsUntilNextSpawn = 2,
                    maxSimultaneousEnemies = 4,
                    spawnArchetypeIds = listOf(MachineMoonBaseEnemyArchetypeId.BASIC_COG, MachineMoonBaseEnemyArchetypeId.TARGETING_SPECIALIST_COG),
                    isSystemDisabled = disabled,
                    playerFeedbackHint = "Destroy the Parapet Artillery Battery to cut the drop-pod beacon and stop reinforcements.",
                )
            }
            // Finite Floor 4 Sub-Arena Pit Gate
            "M4_D4" -> EncounterReinforcementState(
                mode = ReinforcementMode.FINITE,
                spawnerDisplayName = "Arena Holding Gate",
                maxFiniteSpawns = 2,
                spawnIntervalTurns = 2,
                turnsUntilNextSpawn = 2,
                maxSimultaneousEnemies = 4,
                spawnArchetypeIds = listOf(MachineMoonBaseEnemyArchetypeId.VOLT_STRIKER_COG, MachineMoonBaseEnemyArchetypeId.BASIC_COG),
                playerFeedbackHint = "Two reserve arena gladiators wait behind the sub-arena gate.",
            )
            // System-driven Floor 5 Orbital Teleporter Relay
            "M5_C2" -> {
                val srcId = "env_m5_c2_turret"
                val disabled = spawnerDisabledWeeklyKey(norm, srcId) in weeklySet
                EncounterReinforcementState(
                    mode = ReinforcementMode.SYSTEM_DRIVEN,
                    sourceObjectId = srcId,
                    spawnerDisplayName = "Spire Transport Relay",
                    spawnIntervalTurns = 2,
                    turnsUntilNextSpawn = 2,
                    maxSimultaneousEnemies = 4,
                    spawnArchetypeIds = listOf(MachineMoonBaseEnemyArchetypeId.BASIC_COG, MachineMoonBaseEnemyArchetypeId.OPTIC_SENSOR_OPERATOR),
                    isSystemDisabled = disabled,
                    playerFeedbackHint = "Shut down the Spire Transport Relay turret node to sever endless Spire reinforcements.",
                )
            }
            else -> EncounterReinforcementState(mode = ReinforcementMode.NONE)
        }
    }

    data class ReinforcementTickResult(
        val updatedState: EncounterReinforcementState,
        val spawnedEnemy: CombatUnit?,
        val logMessage: String?,
        val newlyDisabledWeeklyKey: String?,
    )

    /**
     * Advances reinforcement countdown at end of enemy round.
     * For SYSTEM_DRIVEN encounters, if the linked combat object is destroyed/activated/disabled,
     * immediately disables the reinforcement system and returns its weekly persistence key.
     */
    fun tickReinforcements(
        state: EncounterReinforcementState,
        currentEnemies: List<CombatUnit>,
        envObjects: List<DungeonBattleEnvObject>,
        roomId: String,
        floorNumber: Int,
        turnNumber: Int,
    ): ReinforcementTickResult {
        if (state.mode == ReinforcementMode.NONE) {
            return ReinforcementTickResult(state, null, null, null)
        }
        if (state.isSystemDisabled) {
            return ReinforcementTickResult(state, null, null, null)
        }

        // Check if system-driven spawner source was destroyed or disabled in combat
        if (state.mode == ReinforcementMode.SYSTEM_DRIVEN && state.sourceObjectId != null) {
            val sourceObj = envObjects.firstOrNull { it.id == state.sourceObjectId }
            if (sourceObj != null && (sourceObj.isDestroyed || sourceObj.isDisabled || sourceObj.isActivated)) {
                val disabledState = state.copy(isSystemDisabled = true)
                return ReinforcementTickResult(
                    updatedState = disabledState,
                    spawnedEnemy = null,
                    logMessage = "REINFORCEMENT SYSTEM DISABLED! ${state.spawnerDisplayName} is offline — no further Machine reinforcements will deploy!",
                    newlyDisabledWeeklyKey = spawnerDisabledWeeklyKey(roomId, state.sourceObjectId),
                )
            }
        }

        if (!state.canSpawnMore) {
            return ReinforcementTickResult(state, null, null, null)
        }

        val livingCount = currentEnemies.count { it.isAlive }
        if (livingCount >= state.maxSimultaneousEnemies) {
            return ReinforcementTickResult(state, null, null, null)
        }

        val nextCountdown = state.turnsUntilNextSpawn - 1
        if (nextCountdown > 0) {
            return ReinforcementTickResult(
                updatedState = state.copy(turnsUntilNextSpawn = nextCountdown),
                spawnedEnemy = null,
                logMessage = "${state.spawnerDisplayName} charging reinforcement deployment ($nextCountdown turn remaining — ${state.playerFeedbackHint})",
                newlyDisabledWeeklyKey = null,
            )
        }

        val arch = state.spawnArchetypeIds[state.spawnsExecuted % state.spawnArchetypeIds.size.coerceAtLeast(1)]
        val nextSpawnCount = state.spawnsExecuted + 1
        val instanceId = "${roomId.lowercase()}_reinf_${nextSpawnCount}_${arch.id}"
        val template = arch.toEnemyTemplate(instanceId = instanceId, floorNumber = floorNumber)
        val spawned = CombatUnit(
            id = template.id,
            name = template.name,
            isAlly = false,
            isZord = false,
            isGiant = false,
            hp = template.hp,
            maxHp = template.hp,
            ep = 100,
            maxEp = 100,
            atk = template.atk,
            def = template.def,
            spd = template.spd,
            primaryColor = template.color,
            accentColor = template.color,
            enemyTier = template.tier,
            gridSlot = currentEnemies.size % 6,
            machineRole = arch.phase4RoleHint,
            cogRole = arch.role,
            codexKey = "machine_cog",
            enemyAnimCue = EnemyAnimStateCue.ALERT_READY,
        )
        return ReinforcementTickResult(
            updatedState = state.copy(
                spawnsExecuted = nextSpawnCount,
                turnsUntilNextSpawn = state.spawnIntervalTurns,
            ),
            spawnedEnemy = spawned,
            logMessage = "REINFORCEMENT DEPLOYED! ${state.spawnerDisplayName} dropped ${spawned.name} onto the battlefield (Turn $turnNumber)!",
            newlyDisabledWeeklyKey = null,
        )
    }

    // ============================================================================================
    // OPTIONAL MINI-BOSS CATALOG LOOKUP (SECTION 13)
    // ============================================================================================

    fun optionalMiniBossForRoom(roomId: String): OptionalMiniBossSignatureId? =
        OptionalMiniBossSignatureId.entries.firstOrNull { it.roomId.equals(roomId, ignoreCase = true) }

    fun allFeaturedOptionalMiniBosses(): List<OptionalMiniBossSignatureId> =
        OptionalMiniBossSignatureId.entries.toList()
}
