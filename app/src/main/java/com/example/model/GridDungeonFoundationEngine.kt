package com.example.model

import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Pure Kotlin single source of truth for Machine Moon Base Dungeon Foundation mechanics:
 * - Distinct checkpoint activation (required before map marker & fast travel)
 * - Legitimate checkpoint-to-checkpoint fast travel across all activated weekly checkpoints
 * - Mandatory 30-second uninterrupted checkpoint recovery (+25% max HP living / 50% revive defeated,
 *   once per checkpoint per weekly run, never auto-triggered, never disables fast travel)
 * - Persistent Ranger HP across battles and rooms within the weekly run
 * - Floor-change ordinary combat encounter reset (all ordinary encounters on departed floor reset
 *   together; defeated bosses never reset on floor change)
 * - Within-week room environmental state persistence (mechanisms, destroyed/repaired machinery,
 *   opened doors/passages, environmental changes, discovered cross-floor links)
 * - Permanent Dungeon Journal records preserved across weekly resets.
 */
object GridDungeonFoundationEngine {

    const val KEY_PREFIX_CHECKPOINT_ACTIVE = "cp_active:"
    const val KEY_PREFIX_CHECKPOINT_RECOVERY = "cp_rec:"
    const val KEY_PREFIX_RANGER_HP = "hp:"
    const val KEY_PREFIX_CROSS_FLOOR_DISCOVERED = "xfloor:"
    const val KEY_PREFIX_SECRET_PASSAGE = "secret_conn:"
    const val KEY_PREFIX_COMBAT_CLEARED = "combat:"

    const val JOURNAL_PREFIX_CHECKPOINT = "journal:cp:"
    const val JOURNAL_PREFIX_SECRET = "journal:secret:"
    const val JOURNAL_PREFIX_CROSS_FLOOR = "journal:xfloor:"
    const val JOURNAL_PREFIX_ROOM = "journal:room:"
    const val JOURNAL_PREFIX_BOSS = "journal:boss:"

    fun findRoomById(roomId: String): GridRoomDef? =
        MachineMoonBaseFloorCatalog.floors
            .asSequence()
            .flatMap { it.rooms.values.asSequence() }
            .firstOrNull { it.id == roomId }

    fun findCrossFloorConnectionById(connectionId: String): Pair<GridRoomDef, CrossFloorConnectionDef>? =
        MachineMoonBaseFloorCatalog.floors
            .asSequence()
            .flatMap { it.crossFloorLinks().asSequence() }
            .firstOrNull { (_, link) -> link.id == connectionId }

    // ============================================================================================
    // CHECKPOINT ACTIVATION & FAST TRAVEL
    // ============================================================================================

    fun activatedCheckpointRoomIds(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Set<String> {
        val normalized = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return normalized.gridDungeonWeeklyClearedRooms.entries
            .filter { (k, v) -> k.startsWith(KEY_PREFIX_CHECKPOINT_ACTIVE) && v == weekKey }
            .map { (k, _) -> k.removePrefix(KEY_PREFIX_CHECKPOINT_ACTIVE) }
            .toSet()
    }

    fun isCheckpointActivated(
        profile: PlayerProfile,
        roomId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean = roomId in activatedCheckpointRoomIds(profile, weekKey)

    fun isCheckpointRecoveryConsumed(
        profile: PlayerProfile,
        roomId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val normalized = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return normalized.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_CHECKPOINT_RECOVERY$roomId"] == weekKey
    }

    fun activatedCheckpointsForFastTravel(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): List<GridRoomDef> {
        val activeIds = activatedCheckpointRoomIds(profile, weekKey)
        return MachineMoonBaseFloorCatalog.floors
            .flatMap { it.checkpointRooms() }
            .filter { it.id in activeIds }
            .sortedWith(compareBy({ it.floorIndex }, { it.coordinate.row }, { it.coordinate.col }))
    }

    /**
     * Activates a checkpoint room so it becomes marked on the Grid Map and eligible for legitimate
     * weekly checkpoint fast travel. NEVER triggers recovery.
     */
    fun computeCheckpointActivationMutation(
        profile: PlayerProfile,
        roomId: String,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, String>> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Cannot activate checkpoints during active combat."))
        }
        val room = findRoomById(roomId)
            ?: return Result.failure(IllegalArgumentException("Unknown room: $roomId"))
        if (!room.hasCheckpoint) {
            return Result.failure(IllegalStateException("${room.name} does not contain a checkpoint beacon."))
        }
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val cpDef = room.checkpointDef
        val cpTitle = cpDef?.title ?: room.name
        val alreadyActive = reset.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_CHECKPOINT_ACTIVE$roomId"] == weekKey
        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        nextCleared["$KEY_PREFIX_CHECKPOINT_ACTIVE$roomId"] = weekKey
        nextCleared["cp_floor:${room.floorIndex}"] = weekKey
        nextCleared["_checkpoint"] = "${room.floorIndex}:${room.coordLabel}"

        val journalKey = "$JOURNAL_PREFIX_CHECKPOINT${cpDef?.id ?: room.id}"
        val nextJournal = (reset.gridDungeonJournalEntries + journalKey + "$JOURNAL_PREFIX_ROOM${room.id}").distinct()
        val nextExplored = (reset.gridDungeonExploredRooms + room.id).distinct()

        val updated = reset.copy(
            gridDungeonExploredRooms = nextExplored,
            gridDungeonWeeklyClearedRooms = nextCleared,
            gridDungeonJournalEntries = nextJournal,
        )
        val msg = if (alreadyActive) {
            "$cpTitle is already synced on the Grid Map."
        } else {
            "Checkpoint Activated: $cpTitle [${room.coordLabel}] — Fast travel unlocked & marked on Grid Map."
        }
        return Result.success(updated to msg)
    }

    fun canFastTravelToCheckpoint(
        profile: PlayerProfile,
        targetRoomId: String,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): GridDungeonProgressionEngine.FloorTransitionDecision {
        if (isCombatActive) {
            return GridDungeonProgressionEngine.FloorTransitionDecision.Blocked(
                title = "ACTIVE COMBAT",
                reason = "Fast travel is locked during an active Grid Dungeon battle.",
            )
        }
        val targetRoom = findRoomById(targetRoomId)
            ?: return GridDungeonProgressionEngine.FloorTransitionDecision.Blocked(
                title = "UNKNOWN CHECKPOINT",
                reason = "Target checkpoint room $targetRoomId does not exist.",
            )
        if (!targetRoom.hasCheckpoint) {
            return GridDungeonProgressionEngine.FloorTransitionDecision.Blocked(
                title = "NOT A CHECKPOINT",
                reason = "Fast travel is restricted exclusively to activated checkpoints. Arbitrary room teleportation is disabled.",
            )
        }
        if (!isCheckpointActivated(profile, targetRoomId, weekKey)) {
            return GridDungeonProgressionEngine.FloorTransitionDecision.Blocked(
                title = "CHECKPOINT NOT ACTIVATED",
                reason = "Reach and activate ${targetRoom.checkpointDef?.title ?: targetRoom.name} during this weekly run to unlock fast travel.",
            )
        }
        return GridDungeonProgressionEngine.FloorTransitionDecision.Allowed
    }

    /**
     * Performs legitimate fast travel to an activated checkpoint on any floor.
     * - Remains available even after checkpoint recovery has been consumed.
     * - Resets ALL ordinary combat encounters on the departed floor if changing floors
     *   (never resetting defeated bosses or persistent Ranger HP).
     * - NEVER initiates checkpoint recovery on arrival.
     */
    fun computeCheckpointFastTravelMutation(
        profile: PlayerProfile,
        fromFloor: Int,
        targetRoomId: String,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, GridRoomDef>> {
        val decision = canFastTravelToCheckpoint(profile, targetRoomId, isCombatActive, weekKey)
        if (decision is GridDungeonProgressionEngine.FloorTransitionDecision.Blocked) {
            return Result.failure(IllegalStateException(decision.reason))
        }
        val targetRoom = findRoomById(targetRoomId)!!
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        if (fromFloor != targetRoom.floorIndex && fromFloor in 1..MachineMoonBaseFloorCatalog.floors.size) {
            resetOrdinaryCombatOnDepartedFloor(nextCleared, fromFloor)
        }
        nextCleared["_checkpoint"] = "${targetRoom.floorIndex}:${targetRoom.coordLabel}"
        val nextExplored = (reset.gridDungeonExploredRooms + targetRoom.id).distinct()
        return Result.success(
            reset.copy(
                gridDungeonExploredRooms = nextExplored,
                gridDungeonWeeklyClearedRooms = nextCleared,
            ) to targetRoom,
        )
    }

    // ============================================================================================
    // MANDATORY 30-SECOND CHECKPOINT RECOVERY & PERSISTENT RANGER HP
    // ============================================================================================

    fun canInitiateCheckpointRecovery(
        profile: PlayerProfile,
        roomId: String,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Unit> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Checkpoint recovery is unavailable during active combat."))
        }
        val room = findRoomById(roomId)
            ?: return Result.failure(IllegalArgumentException("Unknown room: $roomId"))
        if (!room.hasCheckpoint) {
            return Result.failure(IllegalStateException("${room.name} is not a checkpoint room."))
        }
        if (isCheckpointRecoveryConsumed(profile, roomId, weekKey)) {
            return Result.failure(
                IllegalStateException(
                    "${room.checkpointDef?.title ?: room.name}'s weekly recovery has already been used. Fast travel remains available.",
                ),
            )
        }
        return Result.success(Unit)
    }

    fun initiateRecoverySession(
        profile: PlayerProfile,
        roomId: String,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<CheckpointRecoverySession> {
        val check = canInitiateCheckpointRecovery(profile, roomId, isCombatActive, weekKey)
        if (check.isFailure) return Result.failure(check.exceptionOrNull()!!)
        return Result.success(
            CheckpointRecoverySession(
                roomId = roomId,
                phase = CheckpointRecoveryPhase.IN_PROGRESS,
                remainingSeconds = CheckpointRecoverySession.CHECKPOINT_RECOVERY_DURATION_SECONDS,
                totalSeconds = CheckpointRecoverySession.CHECKPOINT_RECOVERY_DURATION_SECONDS,
            ),
        )
    }

    fun tickRecoverySession(session: CheckpointRecoverySession): CheckpointRecoverySession {
        if (session.phase != CheckpointRecoveryPhase.IN_PROGRESS) return session
        val nextSec = (session.remainingSeconds - 1).coerceAtLeast(0)
        return if (nextSec == 0) {
            session.copy(phase = CheckpointRecoveryPhase.COMPLETED, remainingSeconds = 0)
        } else {
            session.copy(remainingSeconds = nextSec)
        }
    }

    /**
     * Leaving the checkpoint room before 30 uninterrupted seconds completes cancels recovery
     * and resets the countdown. Returning does NOT resume the previous countdown.
     */
    fun cancelRecoverySessionOnRoomExit(session: CheckpointRecoverySession): CheckpointRecoverySession =
        if (session.phase == CheckpointRecoveryPhase.IN_PROGRESS) {
            CheckpointRecoverySession(
                roomId = null,
                phase = CheckpointRecoveryPhase.CANCELLED,
                remainingSeconds = CheckpointRecoverySession.CHECKPOINT_RECOVERY_DURATION_SECONDS,
                totalSeconds = CheckpointRecoverySession.CHECKPOINT_RECOVERY_DURATION_SECONDS,
            )
        } else {
            CheckpointRecoverySession(
                roomId = null,
                phase = CheckpointRecoveryPhase.IDLE,
                remainingSeconds = CheckpointRecoverySession.CHECKPOINT_RECOVERY_DURATION_SECONDS,
                totalSeconds = CheckpointRecoverySession.CHECKPOINT_RECOVERY_DURATION_SECONDS,
            )
        }

    fun getPersistedRangerHp(
        profile: PlayerProfile,
        rangerId: String,
        maxHp: Int,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Int {
        val safeMax = maxHp.coerceAtLeast(1)
        val normalized = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val raw = normalized.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_RANGER_HP$rangerId"]
            ?: return safeMax
        val parts = raw.split("/")
        val storedHp = parts.getOrNull(0)?.toIntOrNull() ?: return safeMax
        val storedMax = parts.getOrNull(1)?.toIntOrNull()?.coerceAtLeast(1)
        return if (storedMax != null && storedMax != safeMax && storedHp > 0) {
            ((storedHp.toFloat() / storedMax.toFloat()) * safeMax).roundToInt().coerceIn(1, safeMax)
        } else {
            storedHp.coerceIn(0, safeMax)
        }
    }

    fun computePersistRangerHpMutation(
        profile: PlayerProfile,
        rangerHpById: Map<String, Int>,
        rangerMaxHpById: Map<String, Int>,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): PlayerProfile {
        if (rangerHpById.isEmpty()) return profile
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        rangerHpById.forEach { (rangerId, hp) ->
            val maxHp = (rangerMaxHpById[rangerId] ?: hp).coerceAtLeast(1)
            val clamped = hp.coerceIn(0, maxHp)
            nextCleared["$KEY_PREFIX_RANGER_HP$rangerId"] = "$clamped/$maxHp"
        }
        return reset.copy(gridDungeonWeeklyClearedRooms = nextCleared)
    }

    /**
     * Completes a 30-second checkpoint recovery attempt:
     * - Living Rangers (> 0 HP): restore 25% of max HP (clamped to max HP).
     * - Defeated Rangers (0 HP): revive at 50% of max HP.
     * - Consumes this checkpoint's single shared weekly recovery (`cp_rec:<roomId> = weekKey`).
     * - Preserves checkpoint activation & fast travel (`cp_active:<roomId>` untouched).
     */
    fun computeCheckpointRecoveryCompletionMutation(
        profile: PlayerProfile,
        roomId: String,
        squadMaxHpByRangerId: Map<String, Int>,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, Map<String, Int>>> {
        val check = canInitiateCheckpointRecovery(profile, roomId, isCombatActive, weekKey)
        if (check.isFailure) return Result.failure(check.exceptionOrNull()!!)

        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        val resultingHp = mutableMapOf<String, Int>()

        squadMaxHpByRangerId.forEach { (rangerId, rawMaxHp) ->
            val maxHp = rawMaxHp.coerceAtLeast(1)
            val currentHp = getPersistedRangerHp(reset, rangerId, maxHp, weekKey)
            val newHp = if (currentHp > 0) {
                val healAmount = ceil(maxHp * CheckpointRecoverySession.LIVING_RANGER_HEAL_PCT).toInt().coerceAtLeast(1)
                (currentHp + healAmount).coerceAtMost(maxHp)
            } else {
                ceil(maxHp * CheckpointRecoverySession.DEFEATED_RANGER_REVIVE_PCT).toInt().coerceIn(1, maxHp)
            }
            resultingHp[rangerId] = newHp
            nextCleared["$KEY_PREFIX_RANGER_HP$rangerId"] = "$newHp/$maxHp"
        }
        nextCleared["$KEY_PREFIX_CHECKPOINT_RECOVERY$roomId"] = weekKey

        return Result.success(
            reset.copy(gridDungeonWeeklyClearedRooms = nextCleared) to resultingHp,
        )
    }

    // ============================================================================================
    // FLOOR-CHANGE ORDINARY COMBAT RESET
    // ============================================================================================

    /**
     * Resets ALL ordinary combat encounters on [departedFloorIndex] together when the player leaves
     * that floor. Defeated boss encounters (floor bosses & optional branch mini-bosses), puzzles,
     * mechanisms, destroyed/repaired machinery, opened doors, secrets, and checkpoints are NEVER reset.
     */
    fun resetOrdinaryCombatOnDepartedFloor(
        weeklyMap: MutableMap<String, String>,
        departedFloorIndex: Int,
    ): Int {
        if (departedFloorIndex !in 1..MachineMoonBaseFloorCatalog.floors.size) return 0
        val floor = MachineMoonBaseFloorCatalog.getFloor(departedFloorIndex)
        var resetCount = 0
        floor.rooms.values.forEach { room ->
            if (room.isOrdinaryCombatRoom && !room.isMiniBossRoom && !room.isBossRoom) {
                val removedRoom = weeklyMap.remove("room:${room.id}") != null
                val removedCombat = weeklyMap.remove("$KEY_PREFIX_COMBAT_CLEARED${room.id}") != null
                if (removedRoom || removedCombat) {
                    resetCount++
                }
            }
        }
        return resetCount
    }

    fun isOrdinaryEncounterClearedOnCurrentVisit(
        profile: PlayerProfile,
        room: GridRoomDef,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val normalized = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        if (room.isBossRoom) {
            val bossId = room.bossDef?.id
            return (bossId != null && normalized.gridDungeonWeeklyClearedRooms["boss:$bossId"] == weekKey) ||
                normalized.gridDungeonWeeklyClearedRooms["room:${room.id}"] == weekKey
        }
        return normalized.gridDungeonWeeklyClearedRooms["room:${room.id}"] == weekKey ||
            normalized.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_COMBAT_CLEARED${room.id}"] == weekKey
    }

    /**
     * Entering an ordinary combat room starts its encounter immediately unless already cleared
     * during this floor visit. Boss rooms are an explicit exception — never auto-started on entry.
     */
    fun shouldAutoStartCombatOnRoomEntry(
        profile: PlayerProfile,
        room: GridRoomDef,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        if (room.isBossRoom || room.bossTriggerCondition != null) return false
        if (!room.isOrdinaryCombatRoom) return false
        return !isOrdinaryEncounterClearedOnCurrentVisit(profile, room, weekKey)
    }

    // ============================================================================================
    // ROOM ENVIRONMENTAL STATE & CROSS-FLOOR CONNECTIONS
    // ============================================================================================

    fun recordRoomEnvironmentStateMutation(
        profile: PlayerProfile,
        roomId: String,
        kind: DungeonRoomStateChangeKind,
        objectId: String,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<PlayerProfile> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Room environmental state changes are locked during active combat."))
        }
        if (findRoomById(roomId) == null) {
            return Result.failure(IllegalArgumentException("Unknown room: $roomId"))
        }
        val cleanObj = objectId.trim()
        if (cleanObj.isBlank()) {
            return Result.failure(IllegalArgumentException("Environmental object ID cannot be blank."))
        }
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        nextCleared["${kind.keyPrefix}$roomId:$cleanObj"] = weekKey
        return Result.success(reset.copy(gridDungeonWeeklyClearedRooms = nextCleared))
    }

    fun isRoomEnvironmentStateActive(
        profile: PlayerProfile,
        roomId: String,
        kind: DungeonRoomStateChangeKind,
        objectId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val normalized = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return normalized.gridDungeonWeeklyClearedRooms["${kind.keyPrefix}$roomId:$objectId"] == weekKey
    }

    fun discoveredCrossFloorConnectionIds(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Set<String> {
        val normalized = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val weeklyDiscovered = normalized.gridDungeonWeeklyClearedRooms.entries
            .filter { (k, v) -> k.startsWith(KEY_PREFIX_CROSS_FLOOR_DISCOVERED) && v == weekKey }
            .map { (k, _) -> k.removePrefix(KEY_PREFIX_CROSS_FLOOR_DISCOVERED) }
        val permanentJournal = normalized.gridDungeonJournalEntries
            .filter { it.startsWith(JOURNAL_PREFIX_CROSS_FLOOR) }
            .map { it.removePrefix(JOURNAL_PREFIX_CROSS_FLOOR) }
        return (weeklyDiscovered + permanentJournal).toSet()
    }

    fun isCrossFloorConnectionDiscovered(
        profile: PlayerProfile,
        connection: CrossFloorConnectionDef,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean = !connection.isConcealed || connection.id in discoveredCrossFloorConnectionIds(profile, weekKey)

    fun computeCrossFloorDiscoveryMutation(
        profile: PlayerProfile,
        connectionId: String,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, String>> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Cannot inspect passages during active combat."))
        }
        val (_, link) = findCrossFloorConnectionById(connectionId)
            ?: return Result.failure(IllegalArgumentException("Unknown cross-floor connection: $connectionId"))
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        nextCleared["$KEY_PREFIX_CROSS_FLOOR_DISCOVERED${link.id}"] = weekKey
        val nextJournal = (reset.gridDungeonJournalEntries + "$JOURNAL_PREFIX_CROSS_FLOOR${link.id}").distinct()
        return Result.success(
            reset.copy(
                gridDungeonWeeklyClearedRooms = nextCleared,
                gridDungeonJournalEntries = nextJournal,
            ) to "Discovered Cross-Floor Passage: ${link.label}!",
        )
    }

    fun computeCrossFloorTraversalMutation(
        profile: PlayerProfile,
        fromFloor: Int,
        connectionId: String,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, GridRoomDef>> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Cannot change floors during active combat."))
        }
        val (sourceRoom, link) = findCrossFloorConnectionById(connectionId)
            ?: return Result.failure(IllegalArgumentException("Unknown cross-floor connection: $connectionId"))
        if (sourceRoom.floorIndex != fromFloor) {
            return Result.failure(IllegalStateException("Cross-floor passage ${link.label} is on Floor ${sourceRoom.floorIndex}, not Floor $fromFloor."))
        }
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        if (link.isConcealed && !isCrossFloorConnectionDiscovered(reset, link, weekKey)) {
            return Result.failure(IllegalStateException("This hidden cross-floor passage has not been discovered yet."))
        }
        if (link.requiresFloorBossCleared &&
            !GridDungeonProgressionEngine.isFloorBossClearedThisWeek(reset, fromFloor, weekKey)
        ) {
            val bossName = MachineMoonBaseFloorCatalog.getFloor(fromFloor).primaryBossDef?.name ?: "Sector $fromFloor Boss"
            return Result.failure(IllegalStateException("Defeat $bossName on Floor $fromFloor first to unlock ${link.label}."))
        }
        if (!link.requiredKeyItemId.isNullOrBlank()) {
            val held = GridDungeonProgressionEngine.effectiveHeldItems(reset, emptyList(), weekKey)
            if (GridDungeonProgressionEngine.normalizeLegacyItemId(link.requiredKeyItemId) !in held) {
                val itemName = DungeonBoundItemCatalog.byId(link.requiredKeyItemId)?.name ?: link.requiredKeyItemId
                return Result.failure(IllegalStateException("$itemName is required to traverse ${link.label}."))
            }
        }
        val targetFloor = MachineMoonBaseFloorCatalog.getFloor(link.targetFloorIndex)
        val targetRoom = targetFloor.roomAt(link.targetCoordId)
            ?: return Result.failure(IllegalStateException("Destination ${link.targetCoordId} missing on Floor ${link.targetFloorIndex}."))

        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        if (fromFloor != targetRoom.floorIndex) {
            resetOrdinaryCombatOnDepartedFloor(nextCleared, fromFloor)
        }
        nextCleared["cp_floor:${targetRoom.floorIndex}"] = weekKey
        nextCleared["_checkpoint"] = "${targetRoom.floorIndex}:${targetRoom.coordLabel}"

        val nextExplored = (reset.gridDungeonExploredRooms + targetRoom.id).distinct()
        val nextDiscoveredSecrets = if (targetRoom.isConcealed) {
            (reset.gridDungeonDiscoveredSecrets + targetRoom.id).distinct()
        } else {
            reset.gridDungeonDiscoveredSecrets
        }
        val nextJournal = (reset.gridDungeonJournalEntries + "$JOURNAL_PREFIX_ROOM${targetRoom.id}").distinct()

        return Result.success(
            reset.copy(
                gridDungeonExploredRooms = nextExplored,
                gridDungeonDiscoveredSecrets = nextDiscoveredSecrets,
                gridDungeonWeeklyClearedRooms = nextCleared,
                gridDungeonJournalEntries = nextJournal,
            ) to targetRoom,
        )
    }

    /**
     * Checks whether moving directly between [fromRoom] and [toRoom] on the same floor is a valid
     * physical corridor step (no arbitrary room teleportation!).
     */
    fun isPhysicallyAdjacentConnected(
        fromRoom: GridRoomDef,
        toRoom: GridRoomDef,
    ): GridDirection? {
        if (fromRoom.floorIndex != toRoom.floorIndex) return null
        val dx = toRoom.coordinate.col - fromRoom.coordinate.col
        val dy = toRoom.coordinate.row - fromRoom.coordinate.row
        val dir = GridDirection.entries.find { it.dx == dx && it.dy == dy } ?: return null
        return if (dir in fromRoom.connections && dir.opposite in toRoom.connections) dir else null
    }
}
