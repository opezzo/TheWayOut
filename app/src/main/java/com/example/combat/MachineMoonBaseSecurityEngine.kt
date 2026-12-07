package com.example.combat

import com.example.model.DungeonEnvObjectKind
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.GridDungeonPuzzleEngine
import com.example.model.MachineMoonBaseEnvironmentEngine
import com.example.model.PlayerProfile
import com.example.model.StatusEffectEngine
import com.example.model.StatusEffectType
import com.example.model.ZeoSignatureMechanic
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Authoritative Machine Moon Base Turret & Environmental Hazard Engine (Prompt 3 Sections 4 & 5).
 *
 * Turret Lifecycle Rule (strictly enforced):
 * 1. Turret acquires a specific living Ranger target (`ACQUIRING_TARGET`), visibly tracking them.
 * 2. Turret charges (`CHARGING`) with a readable countdown (`chargeProgress / chargeRequiredTurns`).
 * 3. ONLY when `chargeProgress >= chargeRequiredTurns` does it fire (`FIRING` -> `RECOIL`) with
 *    projectile/beam travel, impact effect, Ranger hit reaction, damage number, and real HP loss.
 * 4. Destroying (`hp <= 0`) OR disabling the turret via switch/Prompt 2 control/Turret Decryption Chip
 *    IMMEDIATELY interrupts its charge (`DESTROYED` or `DISABLED`, `chargeProgress = 0`).
 *    No attack can bypass this charge-and-interruption cycle!
 *
 * Multiple Turrets:
 * - Spreads target locks across distinct Rangers when possible and fires sequentially (never confusing simultaneous overlays).
 *
 * Environmental Hazards:
 * - Floor-specific hazards aligned with each department and its Zeo signature mechanic.
 * - Supports 4 active lifecycle states (`INACTIVE`, `WARNING`, `ACTIVE`, `OVERLOADED`) plus `DISABLED_WEEKLY`.
 * - Supports `AUTOMATIC`, `MANUAL_COG`, and `HYBRID` state transitions.
 */
object MachineMoonBaseSecurityEngine {

    const val WEEKLY_TURRET_DESTROYED_PREFIX = "sec_turret_down:"
    const val WEEKLY_HAZARD_DISABLED_PREFIX = "sec_hazard_off:"

    fun turretDestroyedWeeklyKey(roomId: String, turretId: String): String =
        "$WEEKLY_TURRET_DESTROYED_PREFIX${roomId.uppercase()}:$turretId"

    fun hazardDisabledWeeklyKey(roomId: String, hazardId: String): String =
        "$WEEKLY_HAZARD_DISABLED_PREFIX${roomId.uppercase()}:$hazardId"

    /**
     * Initializes turret lifecycle metadata on room combat objects at battle start,
     * respecting weekly destroyed/disabled turret persistence and Prompt 2 remote security controls.
     */
    fun initializeRoomTurrets(
        roomId: String,
        floorNumber: Int,
        rawObjects: List<DungeonBattleEnvObject>,
        allies: List<CombatUnit>,
        profile: PlayerProfile?,
        weekKey: String,
    ): List<DungeonBattleEnvObject> {
        val normRoom = roomId.uppercase()
        val weeklyFlags = profile?.gridDungeonWeeklyClearedRooms?.keys.orEmpty()
        val livingAllies = allies.filter { it.isAlive }
        val remoteSecurityDisabled = profile != null && when (floorNumber) {
            1 -> MachineMoonBaseEnvironmentEngine.isRemoteSystemActive(profile, "remote_f1_turrets_down", weekKey)
            2 -> MachineMoonBaseEnvironmentEngine.isRemoteSystemActive(profile, "remote_f2_security_off", weekKey)
            3 -> MachineMoonBaseEnvironmentEngine.isRemoteSystemActive(profile, "remote_f3_turret_net_off", weekKey)
            4 -> MachineMoonBaseEnvironmentEngine.isRemoteSystemActive(profile, "remote_f4_barrier_off", weekKey)
            5 -> MachineMoonBaseEnvironmentEngine.isRemoteSystemActive(profile, "remote_f5_optics_off", weekKey)
            else -> false
        }

        var turretOrdinal = 0
        return rawObjects.map { obj ->
            if (obj.kind != DungeonEnvObjectKind.CEILING_TURRET) {
                obj
            } else {
                val destroyedForWeek = turretDestroyedWeeklyKey(normRoom, obj.id) in weeklyFlags
                val chargeReq = when {
                    floorNumber >= 5 -> 2
                    floorNumber >= 3 -> 2
                    else -> 2
                }
                val initialTarget = if (livingAllies.isNotEmpty()) {
                    livingAllies[turretOrdinal % livingAllies.size]
                } else null
                turretOrdinal++

                when {
                    destroyedForWeek -> obj.copy(
                        hp = 0,
                        isDisabled = true,
                        isPermanentlyDestroyed = true,
                        turretState = TurretLifecycleState.DESTROYED,
                        chargeProgress = 0,
                        chargeRequiredTurns = chargeReq,
                        targetAllyId = null,
                        intentSummary = "DESTROYED (Weekly Run)",
                    )
                    remoteSecurityDisabled -> obj.copy(
                        isDisabled = true,
                        turretState = TurretLifecycleState.DISABLED,
                        chargeProgress = 0,
                        chargeRequiredTurns = chargeReq,
                        targetAllyId = null,
                        intentSummary = "OFFLINE (Remote Security Override)",
                    )
                    else -> obj.copy(
                        turretState = TurretLifecycleState.ACQUIRING_TARGET,
                        chargeProgress = 0, // Acquires lock immediately; charges on Turn 1 and fires once charge completes
                        chargeRequiredTurns = chargeReq,
                        targetAllyId = initialTarget?.id,
                        barrelAimAngleDeg = computeAimAngleDeg(turretOrdinal - 1, initialTarget?.gridSlot ?: 0),
                        isRepairableByTechnician = true,
                        intentSummary = if (initialTarget != null) {
                            "LOCKED -> ${initialTarget.name} (Charge 0/$chargeReq)"
                        } else {
                            "Scanning sector..."
                        },
                    )
                }
            }
        }
    }

    /**
     * Computes a readable mechanical barrel aim angle pointing from overhead turret mount toward a Ranger slot.
     */
    fun computeAimAngleDeg(turretIndex: Int, allyGridSlot: Int): Float {
        val baseAngle = 148f + (allyGridSlot % 3) * 11f - (turretIndex % 2) * 6f
        return baseAngle.coerceIn(120f, 210f)
    }

    /**
     * Interrupts a turret immediately when destroyed (`hp <= 0`) or disabled by a facility switch / remote control.
     * Guarantees an interrupted turret CANNOT complete its charge or fire!
     */
    fun interruptTurret(
        turret: DungeonBattleEnvObject,
        destroyed: Boolean,
        reason: String,
    ): DungeonBattleEnvObject {
        val nextState = if (destroyed) TurretLifecycleState.DESTROYED else TurretLifecycleState.DISABLED
        return turret.copy(
            hp = if (destroyed) 0 else turret.hp,
            isDisabled = true,
            isPermanentlyDestroyed = destroyed,
            turretState = nextState,
            chargeProgress = 0,
            targetAllyId = null,
            intentSummary = "${nextState.label.uppercase()}: $reason",
        )
    }

    data class TurretShotResolution(
        val turretId: String,
        val turretName: String,
        val targetAllyId: String,
        val targetAllyName: String,
        val damageDealt: Int,
        val statusApplied: StatusEffectType?,
        val epDrained: Int,
        val logMessage: String,
    )

    data class TurretPhaseStepResult(
        val updatedEnvObjects: List<DungeonBattleEnvObject>,
        val updatedAllies: List<CombatUnit>,
        val shotsFired: List<TurretShotResolution>,
        val logs: List<String>,
        val animEvents: List<Prompt3AnimEventRecord>,
    )

    /**
     * Advances all active turrets through the deterministic tracking -> charging -> firing -> recoil cycle.
     * - Multiple turrets pick distinct targets when available and resolve sequentially.
     * - Balance derives from floor number + Challenge Mode scaling (never arbitrary flat numbers ignoring difficulty).
     * - Only turrets whose `chargeProgress >= chargeRequiredTurns` fire; others visibly advance charge & lock on!
     */
    fun resolveTurretsEnemyPhase(
        envObjects: List<DungeonBattleEnvObject>,
        allies: List<CombatUnit>,
        floorNumber: Int,
        isChallengeMode: Boolean,
        challengeModifierIds: List<String>,
        f3MarkedAmbushActive: Boolean,
        f3MarkedAllyId: String?,
        m4c2HazardWeakened: Boolean,
        turnNumber: Int,
    ): TurretPhaseStepResult {
        val updatedObjs = envObjects.toMutableList()
        val updatedAllies = allies.toMutableList()
        val shots = mutableListOf<TurretShotResolution>()
        val logs = mutableListOf<String>()
        val animEvents = mutableListOf<Prompt3AnimEventRecord>()
        val assignedTargetsThisTurn = mutableSetOf<String>()

        val challengeAtkScale = if (isChallengeMode) {
            val modAtk = GridDungeonChallengeCatalog.resolveSelectedModifiers(
                dungeonId = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
                selectedIds = challengeModifierIds,
            ).sumOf { it.enemyAtkBonusPct.toDouble() }.toFloat()
            1.35f + modAtk
        } else {
            1.0f
        }

        for (i in updatedObjs.indices) {
            val obj = updatedObjs[i]
            if (obj.kind != DungeonEnvObjectKind.CEILING_TURRET) continue

            // Destroyed or disabled turrets NEVER fire or charge
            if (obj.isDestroyed || obj.isDisabled) {
                if (obj.turretState != TurretLifecycleState.DESTROYED && obj.isDestroyed) {
                    updatedObjs[i] = interruptTurret(obj, destroyed = true, reason = "Chassis shattered")
                }
                continue
            }

            val aliveIndices = updatedAllies.indices.filter { updatedAllies[it].isAlive }
            if (aliveIndices.isEmpty()) break

            // Select or keep tracked Ranger, avoiding redundant duplicate locks across multiple turrets
            val currentLockedIdx = aliveIndices.firstOrNull { updatedAllies[it].id == obj.targetAllyId }
            val markedIdx = if (f3MarkedAmbushActive && f3MarkedAllyId != null) {
                aliveIndices.firstOrNull { updatedAllies[it].id == f3MarkedAllyId }
            } else null
            val unsharedIdx = aliveIndices.firstOrNull { updatedAllies[it].id !in assignedTargetsThisTurn }
            val targetIdx = currentLockedIdx ?: markedIdx ?: unsharedIdx ?: aliveIndices.first()
            val targetAlly = updatedAllies[targetIdx]
            assignedTargetsThisTurn += targetAlly.id

            val aimDeg = computeAimAngleDeg(i, targetAlly.gridSlot)
            val nextCharge = obj.chargeProgress + 1

            if (nextCharge < obj.chargeRequiredTurns) {
                // Still charging: visible telegraph + energy core glow, NO shot yet!
                updatedObjs[i] = obj.copy(
                    turretState = TurretLifecycleState.CHARGING,
                    chargeProgress = nextCharge,
                    targetAllyId = targetAlly.id,
                    barrelAimAngleDeg = aimDeg,
                    intentSummary = "CHARGING ($nextCharge/${obj.chargeRequiredTurns}) -> ${targetAlly.name}",
                )
                logs += "TURRET CHARGING: ${obj.name} locked onto ${targetAlly.name} ($nextCharge/${obj.chargeRequiredTurns} — destroy or disable to interrupt!)"
                animEvents += Prompt3AnimEventRecord(
                    hook = Prompt3CombatAnimHook.TURRET_CHARGING,
                    actorId = obj.id,
                    targetId = targetAlly.id,
                    detail = "Charge $nextCharge/${obj.chargeRequiredTurns}",
                    turnNumber = turnNumber,
                )
            } else {
                // Charge completed -> FIRE! Real damage, impact, status/EP effect, then enter RECOIL (charge resets to 0)
                val baseFloorDmg = 105 + floorNumber * 16
                var rawDmg = (baseFloorDmg * challengeAtkScale).roundToInt()
                if (markedIdx == targetIdx || targetAlly.isMarked) {
                    rawDmg = (rawDmg * 1.25f).roundToInt()
                }
                if (m4c2HazardWeakened) {
                    rawDmg = (rawDmg * 0.50f).roundToInt().coerceAtLeast(30)
                }
                val mitigated = targetAlly.isGuarding || targetAlly.statuses.any { it.type == StatusEffectType.SHIELD }
                val finalDmg = if (mitigated) (rawDmg * 0.65f).roundToInt().coerceAtLeast(30) else rawDmg

                val turretKind = obj.turretKind ?: TurretBehaviorKind.SUPPRESSION_LASER
                var nextAlly = applyTurretDamageWithBarrier(targetAlly, finalDmg)
                var appliedStatus: StatusEffectType? = null
                var epDrain = 0
                when (turretKind) {
                    TurretBehaviorKind.STUN_EP_DRAIN -> {
                        epDrain = 15
                        nextAlly = nextAlly.copy(ep = (nextAlly.ep - epDrain).coerceAtLeast(0))
                        appliedStatus = StatusEffectType.STUN
                        nextAlly = nextAlly.copy(
                            statuses = StatusEffectEngine.applyStatus(nextAlly.statuses, StatusEffectType.STUN, 1),
                        )
                    }
                    TurretBehaviorKind.ORBITAL_TARGET_PAINTER -> {
                        nextAlly = nextAlly.copy(markedTurnsRemaining = max(nextAlly.markedTurnsRemaining, 2))
                        appliedStatus = StatusEffectType.ARMOR_BREAK
                        nextAlly = nextAlly.copy(
                            statuses = StatusEffectEngine.applyStatus(nextAlly.statuses, StatusEffectType.ARMOR_BREAK, 1),
                        )
                    }
                    TurretBehaviorKind.SHIELD_FEEDER -> {
                        appliedStatus = StatusEffectType.WEAKEN
                        nextAlly = nextAlly.copy(
                            statuses = StatusEffectEngine.applyStatus(nextAlly.statuses, StatusEffectType.WEAKEN, 1),
                        )
                    }
                    TurretBehaviorKind.SUPPRESSION_LASER -> Unit
                }
                updatedAllies[targetIdx] = nextAlly

                // Pick next target for recoil -> next tracking cycle
                val nextAlive = updatedAllies.indices.filter { updatedAllies[it].isAlive }
                val nextLockAlly = nextAlive.firstOrNull { updatedAllies[it].id != targetAlly.id }?.let { updatedAllies[it] }
                    ?: nextAlive.firstOrNull()?.let { updatedAllies[it] }
                updatedObjs[i] = obj.copy(
                    turretState = TurretLifecycleState.RECOIL,
                    chargeProgress = 0,
                    targetAllyId = nextLockAlly?.id,
                    barrelAimAngleDeg = aimDeg,
                    intentSummary = "RECOIL -> Re-acquiring ${nextLockAlly?.name ?: "target"} (0/${obj.chargeRequiredTurns})",
                )
                val extraNote = when {
                    epDrain > 0 -> " (-$epDrain EP + Paralyze)"
                    appliedStatus != null -> " (+${appliedStatus.name})"
                    else -> ""
                }
                val shotLog = "TURRET FIRE! ${obj.name} discharged into ${targetAlly.name} for $finalDmg DMG$extraNote!"
                logs += shotLog
                shots += TurretShotResolution(
                    turretId = obj.id,
                    turretName = obj.name,
                    targetAllyId = targetAlly.id,
                    targetAllyName = targetAlly.name,
                    damageDealt = finalDmg,
                    statusApplied = appliedStatus,
                    epDrained = epDrain,
                    logMessage = shotLog,
                )
                animEvents += Prompt3AnimEventRecord(Prompt3CombatAnimHook.TURRET_FIRING, obj.id, targetAlly.id, "$finalDmg DMG", turnNumber)
                animEvents += Prompt3AnimEventRecord(Prompt3CombatAnimHook.TURRET_IMPACT, obj.id, targetAlly.id, "$finalDmg DMG", turnNumber)
                animEvents += Prompt3AnimEventRecord(Prompt3CombatAnimHook.TURRET_RECOIL, obj.id, null, "Charge reset", turnNumber)
            }
        }

        return TurretPhaseStepResult(
            updatedEnvObjects = updatedObjs,
            updatedAllies = updatedAllies,
            shotsFired = shots,
            logs = logs,
            animEvents = animEvents,
        )
    }

    private fun applyTurretDamageWithBarrier(unit: CombatUnit, dmg: Int): CombatUnit {
        if (dmg <= 0) return unit
        if (unit.barrierShieldHp > 0) {
            val absorbed = minOf(unit.barrierShieldHp, dmg)
            val overflow = dmg - absorbed
            return unit.copy(
                barrierShieldHp = unit.barrierShieldHp - absorbed,
                hp = (unit.hp - overflow).coerceAtLeast(0),
            )
        }
        return unit.copy(hp = (unit.hp - dmg).coerceAtLeast(0))
    }

    // ============================================================================================
    // FLOOR-SPECIFIC ENVIRONMENTAL HAZARDS IN COMBAT (SECTION 5)
    // ============================================================================================

    fun resolveRoomCombatHazard(
        roomId: String,
        floorNumber: Int,
        activePuzzleEffects: Set<String>,
        profile: PlayerProfile?,
        weekKey: String,
    ): RoomCombatHazardState? {
        val norm = roomId.uppercase()
        val weeklyFlags = profile?.gridDungeonWeeklyClearedRooms.orEmpty()

        val base: RoomCombatHazardState = when {
            norm in setOf("M1_C2", "M1_C3") || (floorNumber == 1 && norm == "M1_B2") -> RoomCombatHazardState(
                id = "haz_f1_smelter_steam",
                roomId = norm,
                floorNumber = 1,
                name = "Foundry Smelter Steam Vent",
                description = "Superheated foundry manifolds build pressure from Warning to Active thermal blasts unless equalized via Steam Valves.",
                linkedZeoMechanic = ZeoSignatureMechanic.PINK_STEAM_VALVES,
                linkedPrompt2FlagKey = GridDungeonPuzzleEngine.PUZZLE_EFFECT_F1_STEAM_VENTED,
                transitionMode = HazardTransitionMode.HYBRID,
                state = CombatHazardState.WARNING,
                baseDamagePctMaxHp = 0.08f,
            )
            norm in setOf("M2_C2", "M2_D2") -> RoomCombatHazardState(
                id = "haz_f2_power_surge",
                roomId = norm,
                floorNumber = 2,
                name = "Assembly Live Power Bus",
                description = "High-current assembly rails surge through the floor grid; Operators can push them into Overload unless power is re-routed.",
                linkedZeoMechanic = ZeoSignatureMechanic.YELLOW_POWER_ROUTING,
                linkedPrompt2FlagKey = GridDungeonPuzzleEngine.PUZZLE_EFFECT_F2_AUX_RELAY_SHIELD_WEAKEN,
                transitionMode = HazardTransitionMode.HYBRID,
                state = CombatHazardState.INACTIVE,
                baseDamagePctMaxHp = 0.09f,
            )
            norm in setOf("M3_C2", "M3_D1", "M3_D2") -> RoomCombatHazardState(
                id = "haz_f3_targeting_sweep",
                roomId = norm,
                floorNumber = 3,
                name = "Defense Grid Laser Sweep",
                description = "Automated courtyard rangefinders paint and strafe exposed Rangers until the targeting network is scrambled.",
                linkedZeoMechanic = ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS,
                linkedPrompt2FlagKey = GridDungeonPuzzleEngine.PUZZLE_EFFECT_F3_AMBUSH_DISABLED,
                transitionMode = HazardTransitionMode.AUTOMATIC,
                state = CombatHazardState.WARNING,
                baseDamagePctMaxHp = 0.09f,
            )
            norm in setOf("M4_C2", "M4_D2", "M4_D4") -> RoomCombatHazardState(
                id = "haz_f4_arena_shock_coils",
                roomId = norm,
                floorNumber = 4,
                name = "Arena High-Voltage Shock Coils",
                description = "Gladiatorial Tesla coils cycle through Warning, Active, and Overloaded surges unless tripped by the Arena Overload Cell.",
                linkedZeoMechanic = ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD,
                linkedPrompt2FlagKey = GridDungeonPuzzleEngine.PUZZLE_EFFECT_F4_M4C2_HAZARD_WEAKENED,
                transitionMode = HazardTransitionMode.HYBRID,
                state = CombatHazardState.WARNING,
                baseDamagePctMaxHp = 0.10f,
            )
            norm in setOf("M5_C2", "M5_D2") -> RoomCombatHazardState(
                id = "haz_f5_optical_prism_array",
                roomId = norm,
                floorNumber = 5,
                name = "Imperial Optical Prism Array",
                description = "Focused lunar-lens beams sweep the Royal Spire under Operator control until optical frequencies are synchronized.",
                linkedZeoMechanic = ZeoSignatureMechanic.RED_OPTICAL_SYNC,
                linkedPrompt2FlagKey = "puz_f5_optic_synced",
                transitionMode = HazardTransitionMode.MANUAL_COG,
                state = CombatHazardState.WARNING,
                baseDamagePctMaxHp = 0.10f,
            )
            norm in setOf("M6_B1", "M6_B2", "M6_E2") -> RoomCombatHazardState(
                id = "haz_f6_damocles_pylons",
                roomId = norm,
                floorNumber = 6,
                name = "Damocles Sovereign Pylons",
                description = "Imperial throne pylons arc with lunar plasma across escalating combat phases.",
                linkedZeoMechanic = ZeoSignatureMechanic.RED_OPTICAL_SYNC,
                linkedPrompt2FlagKey = null,
                transitionMode = HazardTransitionMode.AUTOMATIC,
                state = CombatHazardState.INACTIVE,
                canBeDisabledForWeek = false,
                baseDamagePctMaxHp = 0.11f,
            )
            else -> return null
        }

        val disabledInWeek = hazardDisabledWeeklyKey(norm, base.id) in weeklyFlags ||
            (base.linkedPrompt2FlagKey != null && base.linkedPrompt2FlagKey in activePuzzleEffects) ||
            (profile != null && base.linkedPrompt2FlagKey != null &&
                MachineMoonBaseEnvironmentEngine.isRemoteSystemActive(profile, base.linkedPrompt2FlagKey, weekKey))

        return if (disabledInWeek && base.canBeDisabledForWeek) {
            base.copy(state = CombatHazardState.DISABLED_WEEKLY)
        } else {
            base
        }
    }

    data class HazardTickResult(
        val updatedHazard: RoomCombatHazardState,
        val updatedAllies: List<CombatUnit>,
        val totalDamageDealt: Int,
        val logMessage: String?,
        val animEvent: Prompt3AnimEventRecord?,
    )

    /**
     * Advances a room combat hazard according to its transition mode (`AUTOMATIC`, `MANUAL_COG`, `HYBRID`)
     * and applies battlefield impact when `ACTIVE` or `OVERLOADED`.
     */
    fun tickCombatHazard(
        hazard: RoomCombatHazardState,
        allies: List<CombatUnit>,
        turnNumber: Int,
    ): HazardTickResult {
        if (hazard.isDisabled) {
            return HazardTickResult(hazard, allies, 0, null, null)
        }

        val nextState = when (hazard.transitionMode) {
            HazardTransitionMode.MANUAL_COG -> hazard.state // Only shifts when an Operator or environmental interaction changes it
            HazardTransitionMode.AUTOMATIC, HazardTransitionMode.HYBRID -> when (hazard.state) {
                CombatHazardState.INACTIVE -> CombatHazardState.WARNING
                CombatHazardState.WARNING -> CombatHazardState.ACTIVE
                CombatHazardState.ACTIVE -> if (hazard.turnsInCurrentState >= 1) CombatHazardState.OVERLOADED else CombatHazardState.ACTIVE
                CombatHazardState.OVERLOADED -> CombatHazardState.WARNING
                CombatHazardState.DISABLED_WEEKLY -> CombatHazardState.DISABLED_WEEKLY
            }
        }

        val updatedHazard = hazard.copy(
            state = nextState,
            turnsInCurrentState = if (nextState == hazard.state) hazard.turnsInCurrentState + 1 else 0,
        )

        if (!updatedHazard.isDamagingNow) {
            val hook = if (nextState == CombatHazardState.WARNING) Prompt3CombatAnimHook.HAZARD_WARNING else null
            val msg = if (nextState == CombatHazardState.WARNING) {
                "HAZARD WARNING: ${hazard.name} is building energy — prepare counterplay or brace!"
            } else null
            return HazardTickResult(
                updatedHazard = updatedHazard,
                updatedAllies = allies,
                totalDamageDealt = 0,
                logMessage = msg,
                animEvent = hook?.let { Prompt3AnimEventRecord(it, hazard.id, null, nextState.label, turnNumber) },
            )
        }

        val mult = if (nextState == CombatHazardState.OVERLOADED) 1.45f else 1.0f
        var totalDmg = 0
        val damagedAllies = allies.map { ally ->
            if (!ally.isAlive) {
                ally
            } else {
                val dmg = max(28, (ally.maxHp * hazard.baseDamagePctMaxHp * mult).roundToInt())
                totalDmg += dmg
                applyTurretDamageWithBarrier(ally, dmg)
            }
        }
        val hook = if (nextState == CombatHazardState.OVERLOADED) {
            Prompt3CombatAnimHook.HAZARD_OVERLOADED
        } else {
            Prompt3CombatAnimHook.HAZARD_ACTIVE
        }
        return HazardTickResult(
            updatedHazard = updatedHazard,
            updatedAllies = damagedAllies,
            totalDamageDealt = totalDmg,
            logMessage = "ENVIRONMENTAL HAZARD [${nextState.label.uppercase()}]: ${hazard.name} struck the squad ($totalDmg total DMG)!",
            animEvent = Prompt3AnimEventRecord(hook, hazard.id, null, "${nextState.label} ($totalDmg DMG)", turnNumber),
        )
    }

    /**
     * Permanently disables a room hazard for the current weekly run (returns updated hazard + weekly key).
     */
    fun disableHazardForWeeklyRun(hazard: RoomCombatHazardState): Pair<RoomCombatHazardState, String?> {
        val next = hazard.copy(state = CombatHazardState.DISABLED_WEEKLY)
        val key = if (hazard.canBeDisabledForWeek) hazardDisabledWeeklyKey(hazard.roomId, hazard.id) else null
        return next to key
    }
}
