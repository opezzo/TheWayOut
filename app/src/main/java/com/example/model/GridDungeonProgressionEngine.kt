package com.example.model

/**
 * Pure Kotlin single source of truth for Machine Moon Base Grid Dungeon Phase 1 & Phase 2 progression,
 * Normal & Challenge room rewards, ISO-week reset rules, sector checkpoints, floor transitions,
 * combat action locks, secret discovery & Grid Scanner Ping, permanent Keycard/Decree authority,
 * catalog auditing, and repository parity between Firestore and Offline storage.
 */
object GridDungeonProgressionEngine {

    val PERMANENT_PROGRESSION_ITEM_IDS: Set<String> = setOf(
        DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id,
        DungeonBoundItemCatalog.MONDO_VAULT_DECREE.id,
    )

    val EAST_CITADEL_AND_ALTAR_ROOM_IDS: Set<String> = setOf(
        "M6_C2",
        "M6_D1",
        "M6_E1",
        "M6_D2",
        "M6_E2",
        "M6_D3",
        "M6_F1",
        "M6_F2",
    )

    const val FLOOR_5_STRICT_PUZZLE_ROOM_ID = "M5_C2"
    const val FLOOR_5_OPTIC_PUZZLE_ID = "puz_f5_optic"
    const val QUEEN_MACHINA_BOSS_ID = "boss_machine_machina"
    const val KING_MONDO_BOSS_ID = "boss_machine_king_mondo"

    val PUZZLE_TOOL_BY_PUZZLE_ID: Map<String, String> = mapOf(
        "puz_f1_valves" to DungeonBoundItemCatalog.FOUNDRY_VALVE_WRENCH.id,
        "puz_f2_routing" to DungeonBoundItemCatalog.CIRCUIT_RELAY_FUSE.id,
        "puz_f3_targeting" to DungeonBoundItemCatalog.TURRET_DECRYPTION_CHIP.id,
        "puz_f4_overload" to DungeonBoundItemCatalog.ARENA_OVERLOAD_CELL.id,
        "puz_f5_optic" to DungeonBoundItemCatalog.IMPERIAL_FREQUENCY_KEY.id,
    )

    val FLOOR_BOSS_ROOM_IDS: Map<Int, String> = mapOf(
        1 to "M1_C3",
        2 to "M2_D2",
        3 to "M3_D2",
        4 to "M4_D2",
        5 to "M5_D2",
        6 to "M6_B2",
    )

    sealed class BossTriggerDecision {
        data class Ready(
            val usedPuzzleTool: Boolean,
            val bossTriggerAdvantageActive: Boolean,
        ) : BossTriggerDecision()

        data class RequiresActivation(
            val requiredToolId: String,
            val requiredToolName: String,
            val canUseBackupOverride: Boolean,
            val reason: String,
        ) : BossTriggerDecision()

        data class Blocked(
            val title: String,
            val reason: String,
            val requiresKeycard: Boolean = false,
        ) : BossTriggerDecision()
    }

    sealed class RoomEntryDecision {
        data object Allowed : RoomEntryDecision()
        data class Blocked(
            val title: String,
            val reason: String,
            val lockReq: GridLockRequirement? = null,
        ) : RoomEntryDecision()
    }

    sealed class FloorTransitionDecision {
        data object Allowed : FloorTransitionDecision()
        data class Blocked(
            val title: String,
            val reason: String,
        ) : FloorTransitionDecision()
    }

    data class CatalogAuditReport(
        val totalRooms: Int,
        val floorRoomCounts: List<Int>,
        val uniqueRoomIds: Int,
        val secretCategoryRooms: Int,
        val concealedRooms: Int,
        val bossRooms: Int,
        val puzzleRooms: Int,
        val standardCombatRooms: Int,
        val eliteCombatRooms: Int,
        val isIntegrityValid: Boolean,
        val issues: List<String>,
        val emptyTreasureRooms: Int = 0,
        val checkpointCount: Int = 0,
        val uniqueCheckpointVisualIds: Int = 0,
        val crossFloorConnectionCount: Int = 0,
        val distinctFloorLayoutCount: Int = 0,
        val optionalBranchRoomCount: Int = 0,
        val miniBossRoomCount: Int = 0,
    )

    fun auditMachineMoonBaseCatalog(): CatalogAuditReport {
        val floors = MachineMoonBaseFloorCatalog.floors
        val allRooms = floors.flatMap { it.rooms.values }
        val floorCounts = floors.map { it.rooms.size }
        val uniqueIds = allRooms.map { it.id }.toSet()
        val issues = mutableListOf<String>()

        if (floors.size != 6) {
            issues += "Expected 6 floors, found ${floors.size}"
        }
        if (allRooms.size < 74) {
            issues += "Expected at least 74 total rooms, found ${allRooms.size}"
        }
        if (uniqueIds.size != allRooms.size) {
            issues += "Duplicate room IDs found (${allRooms.size - uniqueIds.size} duplicate(s))"
        }
        val emptyTreasureRooms = allRooms.count { it.category == GridRoomCategory.TREASURE }
        if (emptyTreasureRooms > 0) {
            issues += "Found $emptyTreasureRooms empty chest-only TREASURE room(s); all empty chest-only rooms must be eliminated"
        }
        val bossRooms = allRooms.filter {
            it.category == GridRoomCategory.MINOR_BOSS ||
                it.category == GridRoomCategory.MAJOR_BOSS ||
                it.category == GridRoomCategory.FINAL_BOSS
        }
        if (bossRooms.size != 6) {
            issues += "Expected 6 main boss rooms, found ${bossRooms.size}"
        }

        val allCheckpoints = allRooms.filter { it.hasCheckpoint }
        val cpIds = allCheckpoints.mapNotNull { it.checkpointDef?.id }.toSet()
        val cpVisualIds = allCheckpoints.mapNotNull { it.checkpointDef?.visualId }.toSet()
        val cpVisualStyles = allCheckpoints.mapNotNull { it.checkpointDef?.visualStyle }.toSet()
        if (allCheckpoints.any { it.checkpointDef == null }) {
            issues += "One or more checkpoint rooms lack a unique DungeonCheckpointDef"
        }
        if (cpIds.size != allCheckpoints.size) {
            issues += "Duplicate checkpoint IDs found"
        }
        if (cpVisualIds.size != allCheckpoints.size || cpVisualStyles.size != allCheckpoints.size) {
            issues += "Duplicate checkpoint visual designs found (${allCheckpoints.size} checkpoints, ${cpVisualIds.size} unique visualIds)"
        }

        val layoutFingerprints = floors.map { it.layoutFingerprint() }.toSet()
        if (layoutFingerprints.size != floors.size) {
            issues += "Two or more floors share an identical room arrangement"
        }

        var crossFloorTotal = 0
        floors.forEach { floor ->
            if (floor.gridWidth < GridCoordinate.DEFAULT_PLANNING_GRID_SIZE ||
                floor.gridHeight < GridCoordinate.DEFAULT_PLANNING_GRID_SIZE
            ) {
                issues += "Floor ${floor.floorIndex} grid (${floor.gridWidth}x${floor.gridHeight}) below 20x20 planning baseline"
            }
            if (floor.roomAt(floor.entryCoordId) == null) {
                issues += "Floor ${floor.floorIndex} missing entryCoordId ${floor.entryCoordId}"
            }
            if (floor.roomAt(floor.exitCoordId) == null) {
                issues += "Floor ${floor.floorIndex} missing exitCoordId ${floor.exitCoordId}"
            }
            if (floor.rooms.values.none { it.bossDef != null }) {
                issues += "Floor ${floor.floorIndex} has no boss room"
            }
            floor.rooms.values.forEach { room ->
                room.connections.forEach { dir ->
                    val targetCoord = GridCoordinate(room.coordinate.col + dir.dx, room.coordinate.row + dir.dy)
                    val neighbor = floor.roomAt(targetCoord.id)
                    if (neighbor == null) {
                        issues += "Room ${room.id} has dangling connection $dir -> ${targetCoord.id}"
                    } else if (dir.opposite !in neighbor.connections) {
                        issues += "Room ${room.id} connection $dir -> ${neighbor.id} is not reciprocal"
                    }
                }
                room.crossFloorConnections.forEach { link ->
                    crossFloorTotal++
                    val targetFloor = floors.find { it.floorIndex == link.targetFloorIndex }
                    if (targetFloor == null || targetFloor.roomAt(link.targetCoordId) == null) {
                        issues += "Room ${room.id} has invalid cross-floor connection ${link.id} -> F${link.targetFloorIndex}:${link.targetCoordId}"
                    }
                }
            }
            // Verify optional branches never obstruct the main route from entry to boss/exit
            val mainRouteReachable = mutableSetOf<String>()
            val queue = ArrayDeque<String>()
            floor.roomAt(floor.entryCoordId)?.let { entry ->
                if (!entry.isOptionalBranch) {
                    mainRouteReachable += entry.coordLabel
                    queue += entry.coordLabel
                }
            }
            while (queue.isNotEmpty()) {
                val curCoord = queue.removeFirst()
                val curRoom = floor.roomAt(curCoord) ?: continue
                curRoom.connections.forEach { dir ->
                    val nextCoord = GridCoordinate(curRoom.coordinate.col + dir.dx, curRoom.coordinate.row + dir.dy).id
                    val nextRoom = floor.roomAt(nextCoord)
                    if (nextRoom != null && !nextRoom.isOptionalBranch && nextCoord !in mainRouteReachable) {
                        mainRouteReachable += nextCoord
                        queue += nextCoord
                    }
                }
            }
            val bossCoord = floor.rooms.values.firstOrNull { it.bossDef != null }?.coordLabel
            if (bossCoord != null && bossCoord !in mainRouteReachable) {
                issues += "Floor ${floor.floorIndex} boss room [$bossCoord] is obstructed by an optional branch"
            }
            if (floor.exitCoordId !in mainRouteReachable) {
                issues += "Floor ${floor.floorIndex} exit room [${floor.exitCoordId}] is obstructed by an optional branch"
            }
        }

        return CatalogAuditReport(
            totalRooms = allRooms.size,
            floorRoomCounts = floorCounts,
            uniqueRoomIds = uniqueIds.size,
            secretCategoryRooms = allRooms.count { it.category == GridRoomCategory.SECRET },
            concealedRooms = allRooms.count { it.isConcealed },
            bossRooms = bossRooms.size,
            puzzleRooms = allRooms.count { it.category == GridRoomCategory.PUZZLE },
            standardCombatRooms = allRooms.count { it.category == GridRoomCategory.STANDARD_COMBAT },
            eliteCombatRooms = allRooms.count { it.category == GridRoomCategory.ELITE_COMBAT },
            isIntegrityValid = issues.isEmpty(),
            issues = issues,
            emptyTreasureRooms = emptyTreasureRooms,
            checkpointCount = allCheckpoints.size,
            uniqueCheckpointVisualIds = cpVisualIds.size,
            crossFloorConnectionCount = crossFloorTotal,
            distinctFloorLayoutCount = layoutFingerprints.size,
            optionalBranchRoomCount = allRooms.count { it.isOptionalBranch },
            miniBossRoomCount = allRooms.count { it.isMiniBossRoom },
        )
    }

    fun isFinalBossMondoId(bossId: String?): Boolean =
        GridDungeonChallengeCatalog.isFinalBossMondoId(bossId)

    /**
     * Authoritative check for unresolved Grid Dungeon combat encounters.
     * Non-Grid-Dungeon combat modes are unaffected.
     */
    fun isGridDungeonCombatActive(battleState: com.example.combat.BattleState?): Boolean =
        battleState != null &&
            battleState.mode == com.example.combat.BattleMode.GRID_DUNGEON &&
            battleState.result == null

    fun allConcealedSecretRoomIds(): Set<String> =
        MachineMoonBaseFloorCatalog.floors
            .flatMap { it.rooms.values }
            .filter { it.isConcealed }
            .map { it.id }
            .toSet()

    fun normalizeLegacyItemId(itemId: String): String =
        if (itemId == DungeonBoundItemCatalog.LEGACY_OPTIC_SYNC_PRISM_ID) {
            DungeonBoundItemCatalog.IMPERIAL_FREQUENCY_KEY.id
        } else {
            itemId
        }

    fun effectivePermanentItems(profile: PlayerProfile): Set<String> {
        val promotedLegacy = profile.gridDungeonWeeklyItems.filter { it in PERMANENT_PROGRESSION_ITEM_IDS }
        return (profile.gridDungeonPermanentItems + promotedLegacy).map(::normalizeLegacyItemId).toSet()
    }

    fun effectiveHeldItems(
        profile: PlayerProfile,
        temporaryRunItemIds: Collection<String> = emptyList(),
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Set<String> {
        val normalized = applyWeeklyResetIfNeeded(profile, weekKey)
        val weekly = normalized.gridDungeonWeeklyItems.map(::normalizeLegacyItemId)
        val temp = temporaryRunItemIds.map(::normalizeLegacyItemId)
        return effectivePermanentItems(normalized) + weekly + temp
    }

    fun effectiveSolvedPuzzles(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Set<String> =
        applyWeeklyResetIfNeeded(profile, weekKey).gridDungeonSolvedPuzzles.toSet()

    fun activePuzzleEffects(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Set<String> {
        val normalized = applyWeeklyResetIfNeeded(profile, weekKey)
        val solved = normalized.gridDungeonSolvedPuzzles.toSet()
        val storedEffects = normalized.gridDungeonWeeklyClearedRooms.entries
            .filter { (k, v) -> k.startsWith("peff:") && v == weekKey }
            .map { it.key.removePrefix("peff:") }
            .toSet()
        val baselineEffects = buildSet<String> {
            if ("puz_f1_valves" in solved) {
                add(GridDungeonPuzzleEngine.PUZZLE_EFFECT_F1_STEAM_VENTED)
                add(GridDungeonPuzzleEngine.PUZZLE_EFFECT_F1_M1C2_NO_INITIAL_HEAT)
            }
            if ("puz_f2_routing" in solved) {
                add(GridDungeonPuzzleEngine.PUZZLE_EFFECT_F2_BOSS_DOOR_POWERED)
            }
            if ("puz_f3_targeting" in solved) {
                add(GridDungeonPuzzleEngine.PUZZLE_EFFECT_F3_AMBUSH_DISABLED)
            }
            if ("puz_f4_overload" in solved) {
                add(GridDungeonPuzzleEngine.PUZZLE_EFFECT_F4_M4C2_HAZARD_WEAKENED)
            }
            if ("puz_f5_optic" in solved) {
                add(GridDungeonPuzzleEngine.PUZZLE_EFFECT_F5_M5C2_UNLOCKED)
            }
        }
        return storedEffects + baselineEffects
    }

    fun validateBossTriggerActivation(
        profile: PlayerProfile,
        room: GridRoomDef,
        temporaryRunItemIds: Collection<String> = emptyList(),
        runTriggeredBossIds: Collection<String> = emptyList(),
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): BossTriggerDecision {
        val cond = room.bossTriggerCondition
            ?: return BossTriggerDecision.Ready(usedPuzzleTool = false, bossTriggerAdvantageActive = false)
        val normalized = applyWeeklyResetIfNeeded(profile, weekKey)

        // Strict M6_B2 preservation: Queen Machina's permanent Imperial Royal Keycard is non-bypassable.
        if (room.id == "M6_B2" || cond.type == DungeonBossTriggerType.DAMOCLES_THRONE_SEAL) {
            return if (hasImperialRoyalKeycard(normalized)) {
                BossTriggerDecision.Ready(
                    usedPuzzleTool = true,
                    bossTriggerAdvantageActive = true,
                )
            } else {
                BossTriggerDecision.Blocked(
                    title = "IMPERIAL KEYCARD REQUIRED",
                    reason = "Queen Machina's permanent Imperial Royal Keycard is required to unseal King Mondo's Throne Arena [B2]. Backup Override cannot bypass the Royal Seal.",
                    requiresKeycard = true,
                )
            }
        }

        val requiredToolId = normalizeLegacyItemId(cond.preferredToolItemId.orEmpty())
        val held = effectiveHeldItems(normalized, temporaryRunItemIds, weekKey)
        if (requiredToolId.isNotBlank() && requiredToolId in held) {
            return BossTriggerDecision.Ready(
                usedPuzzleTool = true,
                bossTriggerAdvantageActive = true,
            )
        }
        if (room.id in runTriggeredBossIds) {
            return BossTriggerDecision.Ready(
                usedPuzzleTool = false,
                bossTriggerAdvantageActive = false,
            )
        }
        val toolName = DungeonBoundItemCatalog.byId(requiredToolId)?.name ?: "Sector Puzzle Tool"
        return BossTriggerDecision.RequiresActivation(
            requiredToolId = requiredToolId,
            requiredToolName = toolName,
            canUseBackupOverride = true,
            reason = cond.mechanicConnection,
        )
    }

    fun hasImperialRoyalKeycard(profile: PlayerProfile): Boolean =
        DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id in effectivePermanentItems(profile)

    fun hasMondoVaultDecree(profile: PlayerProfile): Boolean =
        DungeonBoundItemCatalog.MONDO_VAULT_DECREE.id in effectivePermanentItems(profile)

    fun hasDefeatedKingMondo(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val normalized = applyWeeklyResetIfNeeded(profile, weekKey)
        return (normalized.gridDungeonBossClears[KING_MONDO_BOSS_ID] ?: 0L) > 0L ||
            normalized.gridDungeonWeeklyMondoClearWeek == weekKey ||
            normalized.gridDungeonWeeklyClearedRooms["room:M6_B2"] == weekKey ||
            normalized.gridDungeonWeeklyClearedRooms["boss:$KING_MONDO_BOSS_ID"] == weekKey
    }

    fun isFloorBossClearedThisWeek(
        profile: PlayerProfile,
        floorIndex: Int,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val normalized = applyWeeklyResetIfNeeded(profile, weekKey)
        val floor = MachineMoonBaseFloorCatalog.getFloor(floorIndex)
        val bossDef = floor.primaryBossDef
        val bossRoomId = FLOOR_BOSS_ROOM_IDS[floorIndex]
        val cleared = normalized.gridDungeonWeeklyClearedRooms
        return (bossRoomId != null && cleared["room:$bossRoomId"] == weekKey) ||
            (bossDef != null && cleared["boss:${bossDef.id}"] == weekKey) ||
            (floorIndex == 6 && normalized.gridDungeonWeeklyMondoClearWeek == weekKey)
    }

    /**
     * Floors whose entry checkpoints have been legitimately reached during the current ISO week.
     * Sector 1 is always available. Weekly reset wipes Sector 2..6 checkpoint access until reached again.
     */
    fun reachedFastTravelFloors(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Set<Int> {
        val normalized = applyWeeklyResetIfNeeded(profile, weekKey)
        val cleared = normalized.gridDungeonWeeklyClearedRooms
        val checkpointFloor = parseCheckpointFloor(cleared["_checkpoint"])
        val reached = mutableSetOf(1)
        for (floorIdx in 2..6) {
            val hasCheckpointFlag = cleared["cp_floor:$floorIdx"] == weekKey
            val hasActiveFloorCheckpoint = checkpointFloor != null && checkpointFloor == floorIdx
            val hasFloorWeeklyActivity = cleared.entries.any { (k, v) ->
                v == weekKey && (
                    k.startsWith("room:M${floorIdx}_") ||
                        k.startsWith("claimed:M${floorIdx}_") ||
                        k.startsWith("trigger:M${floorIdx}_")
                    )
            }
            if (hasCheckpointFlag || hasActiveFloorCheckpoint || hasFloorWeeklyActivity) {
                reached += floorIdx
            }
        }
        return reached
    }

    fun canFastTravelToFloor(
        profile: PlayerProfile,
        targetFloor: Int,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): FloorTransitionDecision {
        if (isCombatActive) {
            return FloorTransitionDecision.Blocked(
                title = "ACTIVE COMBAT",
                reason = "Fast-travel is locked while an unresolved Grid Dungeon combat encounter is active.",
            )
        }
        if (targetFloor !in 1..MachineMoonBaseFloorCatalog.floors.size) {
            return FloorTransitionDecision.Blocked(
                title = "INVALID SECTOR",
                reason = "Sector $targetFloor does not exist in Machine Moon Base.",
            )
        }
        val reached = reachedFastTravelFloors(profile, weekKey)
        if (targetFloor in reached) {
            return FloorTransitionDecision.Allowed
        }
        val prevFloor = targetFloor - 1
        val prevBossName = MachineMoonBaseFloorCatalog.getFloor(prevFloor).primaryBossDef?.name ?: "Sector $prevFloor Boss"
        val extraHint = if (targetFloor == 6) {
            " and claim Queen Machina's Imperial Royal Keycard to unlock the Great Throne Doors."
        } else {
            " and pass through the Sector $prevFloor exit lift."
        }
        return FloorTransitionDecision.Blocked(
            title = "SECTOR $targetFloor CHECKPOINT LOCKED",
            reason = "Reach Sector $targetFloor legitimately this week first. Defeat $prevBossName in Sector $prevFloor$extraHint",
        )
    }

    fun validateFloorTransition(
        profile: PlayerProfile,
        fromFloor: Int,
        toFloor: Int,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): FloorTransitionDecision {
        if (isCombatActive) {
            return FloorTransitionDecision.Blocked(
                title = "ACTIVE COMBAT",
                reason = "Resolve or retreat from the active battle before ascending sectors.",
            )
        }
        if (fromFloor !in 1..5 || toFloor != fromFloor + 1) {
            return FloorTransitionDecision.Blocked(
                title = "INVALID TRANSIT",
                reason = "Cannot ascend from Sector $fromFloor to Sector $toFloor.",
            )
        }
        val normalized = applyWeeklyResetIfNeeded(profile, weekKey)
        if (!isFloorBossClearedThisWeek(normalized, fromFloor, weekKey)) {
            val bossName = MachineMoonBaseFloorCatalog.getFloor(fromFloor).primaryBossDef?.name ?: "Sector $fromFloor Boss"
            return FloorTransitionDecision.Blocked(
                title = "SECTOR LIFT SEALED",
                reason = "Defeat $bossName in Sector $fromFloor during this weekly run to unlock the lift to Sector $toFloor.",
            )
        }
        if (fromFloor == 5 && !hasImperialRoyalKeycard(normalized)) {
            return FloorTransitionDecision.Blocked(
                title = "IMPERIAL KEYCARD REQUIRED",
                reason = "Queen Machina's Imperial Royal Keycard is required to open the Great Throne Doors to Sector 6.",
            )
        }
        return FloorTransitionDecision.Allowed
    }

    fun validateRoomEntry(
        profile: PlayerProfile,
        floor: GridFloorDef,
        destRoom: GridRoomDef,
        temporaryRunItemIds: Collection<String> = emptyList(),
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): RoomEntryDecision {
        if (isCombatActive) {
            return RoomEntryDecision.Blocked(
                title = "ACTIVE COMBAT",
                reason = "Movement is locked while an unresolved Grid Dungeon encounter is active.",
            )
        }
        val normalized = applyWeeklyResetIfNeeded(profile, weekKey)
        if (destRoom.isConcealed && destRoom.id !in normalized.gridDungeonDiscoveredSecrets) {
            return RoomEntryDecision.Blocked(
                title = "CONCEALED PASSAGE",
                reason = "Chamber [${destRoom.coordLabel}] is concealed. Inspect nearby wall clues or trigger a Grid Scanner Ping first.",
            )
        }
        if (destRoom.id == FLOOR_5_STRICT_PUZZLE_ROOM_ID &&
            FLOOR_5_OPTIC_PUZZLE_ID !in effectiveSolvedPuzzles(normalized, weekKey)
        ) {
            return RoomEntryDecision.Blocked(
                title = "OPTIC SHIELD SEALED",
                reason = "Solve Monocle Optic Frequency Sync in Sector 5 [B2] this week to deactivate the defense barrier into [C2].",
            )
        }
        if (destRoom.id in EAST_CITADEL_AND_ALTAR_ROOM_IDS) {
            val hasDecree = hasMondoVaultDecree(normalized)
            val mondoDefeated = hasDefeatedKingMondo(normalized, weekKey)
            if (!hasDecree || !mondoDefeated) {
                val decree = DungeonBoundItemCatalog.MONDO_VAULT_DECREE
                return RoomEntryDecision.Blocked(
                    title = "MONDO VAULT DECREE REQUIRED",
                    reason = "Defeat King Mondo in Sector 6 [B2] to earn the ${decree.name} and unlock the Super Zeo Crystal Altar & East Citadel Wing.",
                    lockReq = GridLockRequirement(
                        keyItemId = decree.id,
                        keyItemName = decree.name,
                        hint = "Defeat King Mondo in Sector 6 [B2] to claim the permanent Damocles Seal of Authority (Mondo Vault Decree). Queen Machina's Keycard cannot open Mondo's seal.",
                        requiresWeeklyItem = false,
                    ),
                )
            }
        }
        val lockReq = destRoom.lock
        val held = effectiveHeldItems(normalized, temporaryRunItemIds, weekKey)
        if (lockReq != null && normalizeLegacyItemId(lockReq.keyItemId) !in held) {
            return RoomEntryDecision.Blocked(
                title = "CORRIDOR LOCKED",
                reason = lockReq.hint,
                lockReq = lockReq,
            )
        }
        return RoomEntryDecision.Allowed
    }

    fun isRoomLockedForUi(
        profile: PlayerProfile,
        room: GridRoomDef,
        temporaryRunItemIds: Collection<String> = emptyList(),
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val normalized = applyWeeklyResetIfNeeded(profile, weekKey)
        if (room.id == FLOOR_5_STRICT_PUZZLE_ROOM_ID &&
            FLOOR_5_OPTIC_PUZZLE_ID !in effectiveSolvedPuzzles(normalized, weekKey)
        ) {
            return true
        }
        if (room.id in EAST_CITADEL_AND_ALTAR_ROOM_IDS &&
            (!hasMondoVaultDecree(normalized) || !hasDefeatedKingMondo(normalized, weekKey))
        ) {
            return true
        }
        val lockReq = room.lock ?: return false
        return normalizeLegacyItemId(lockReq.keyItemId) !in effectiveHeldItems(normalized, temporaryRunItemIds, weekKey)
    }

    fun scannerChargesRemainingForFloor(
        profile: PlayerProfile,
        floorIndex: Int,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Int {
        if (floorIndex !in 1..MachineMoonBaseFloorCatalog.floors.size) return 0
        val normalized = applyWeeklyResetIfNeeded(profile, weekKey)
        if (floorIndex !in reachedFastTravelFloors(normalized, weekKey)) return 0
        return if (normalized.gridDungeonWeeklyClearedRooms["scan_used:$floorIndex"] == weekKey) 0 else 1
    }

    fun canRechargeScannerAtRoom(
        profile: PlayerProfile,
        room: GridRoomDef,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        if (isCombatActive || !room.isCheckpoint) return false
        val normalized = applyWeeklyResetIfNeeded(profile, weekKey)
        if (room.floorIndex !in reachedFastTravelFloors(normalized, weekKey)) return false
        val currentCharge = scannerChargesRemainingForFloor(normalized, room.floorIndex, weekKey)
        val alreadyRecharged = normalized.gridDungeonWeeklyClearedRooms["scan_recharged:${room.floorIndex}"] == weekKey
        return currentCharge == 0 && !alreadyRecharged
    }

    fun computeSecretDiscoveryMutation(
        profile: PlayerProfile,
        secretRoomId: String,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, String>> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Resolve active Grid Dungeon combat before investigating clues."))
        }
        if (secretRoomId !in allConcealedSecretRoomIds()) {
            return Result.failure(IllegalArgumentException("Unknown concealed chamber: $secretRoomId"))
        }
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        if (secretRoomId in reset.gridDungeonDiscoveredSecrets) {
            val clue = GridSecretClueCatalog.clueForSecretRoom(secretRoomId)
            return Result.success(reset to (clue?.discoveryLog ?: "Concealed chamber already revealed."))
        }
        val updated = reset.copy(
            gridDungeonDiscoveredSecrets = (reset.gridDungeonDiscoveredSecrets + secretRoomId).distinct(),
            gridDungeonJournalEntries = (reset.gridDungeonJournalEntries + "${GridDungeonFoundationEngine.JOURNAL_PREFIX_SECRET}$secretRoomId").distinct(),
        )
        val clue = GridSecretClueCatalog.clueForSecretRoom(secretRoomId)
        val msg = clue?.discoveryLog ?: "Discovered concealed chamber $secretRoomId!"
        return Result.success(updated to msg)
    }

    fun computeGridScannerPingMutation(
        profile: PlayerProfile,
        floorIndex: Int,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, String>> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Grid Scanner Ping is locked during active Grid Dungeon combat."))
        }
        if (floorIndex !in 1..MachineMoonBaseFloorCatalog.floors.size) {
            return Result.failure(IllegalArgumentException("Invalid floor index: $floorIndex"))
        }
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        if (floorIndex !in reachedFastTravelFloors(reset, weekKey)) {
            return Result.failure(IllegalStateException("Sector $floorIndex has not been reached this week."))
        }
        if (scannerChargesRemainingForFloor(reset, floorIndex, weekKey) <= 0) {
            return Result.failure(
                IllegalStateException("Sector $floorIndex Grid Scanner Ping has 0 charges remaining. Recharge at a Sector $floorIndex checkpoint."),
            )
        }
        val floor = MachineMoonBaseFloorCatalog.getFloor(floorIndex)
        val undiscoveredOnFloor = floor.rooms.values
            .filter { it.isConcealed && it.id !in reset.gridDungeonDiscoveredSecrets }
            .sortedBy { it.coordLabel }
        if (undiscoveredOnFloor.isEmpty()) {
            return Result.failure(
                IllegalStateException("All concealed chambers in Sector $floorIndex have already been detected."),
            )
        }
        val nextDiscovered = (reset.gridDungeonDiscoveredSecrets + undiscoveredOnFloor.map { it.id }).distinct()
        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        nextCleared["scan_used:$floorIndex"] = weekKey
        val updated = reset.copy(
            gridDungeonDiscoveredSecrets = nextDiscovered,
            gridDungeonWeeklyClearedRooms = nextCleared,
        )
        val coords = undiscoveredOnFloor.joinToString(", ") { "[${it.coordLabel}]" }
        return Result.success(updated to "Grid Scanner detected concealed Sector $floorIndex chamber(s): $coords!")
    }

    fun computeGridScannerRechargeMutation(
        profile: PlayerProfile,
        floorIndex: Int,
        roomId: String,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, String>> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Cannot recharge Grid Scanner during active combat."))
        }
        val floor = MachineMoonBaseFloorCatalog.getFloor(floorIndex)
        val room = floor.rooms.values.find { it.id == roomId }
            ?: return Result.failure(IllegalArgumentException("Unknown room $roomId in Sector $floorIndex"))
        if (!room.isCheckpoint) {
            return Result.failure(IllegalStateException("Grid Scanner can only recharge at a Sector checkpoint."))
        }
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        if (floorIndex !in reachedFastTravelFloors(reset, weekKey)) {
            return Result.failure(IllegalStateException("Sector $floorIndex checkpoint has not been reached this week."))
        }
        if (scannerChargesRemainingForFloor(reset, floorIndex, weekKey) > 0) {
            return Result.failure(IllegalStateException("Sector $floorIndex Grid Scanner is already at 1/1 capacity."))
        }
        if (reset.gridDungeonWeeklyClearedRooms["scan_recharged:$floorIndex"] == weekKey) {
            return Result.failure(IllegalStateException("Sector $floorIndex checkpoint recharge already used this week."))
        }
        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        nextCleared.remove("scan_used:$floorIndex")
        nextCleared["scan_recharged:$floorIndex"] = weekKey
        val updated = reset.copy(gridDungeonWeeklyClearedRooms = nextCleared)
        return Result.success(updated to "Sector $floorIndex Grid Scanner recharged (1/1) at ${room.name}.")
    }

    fun computeFloorTransitionMutation(
        profile: PlayerProfile,
        fromFloor: Int,
        toFloor: Int,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<PlayerProfile> {
        val decision = validateFloorTransition(
            profile = profile,
            fromFloor = fromFloor,
            toFloor = toFloor,
            isCombatActive = isCombatActive,
            weekKey = weekKey,
        )
        if (decision is FloorTransitionDecision.Blocked) {
            return Result.failure(IllegalStateException(decision.reason))
        }
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val targetFloor = MachineMoonBaseFloorCatalog.getFloor(toFloor)
        val entryRoom = targetFloor.roomAt(targetFloor.entryCoordId) ?: targetFloor.rooms.values.first()
        val nextExplored = (reset.gridDungeonExploredRooms + entryRoom.id).distinct()
        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        // Reset ALL ordinary combat encounters on the departed floor together (bosses never reset)
        GridDungeonFoundationEngine.resetOrdinaryCombatOnDepartedFloor(nextCleared, fromFloor)
        nextCleared["cp_floor:$toFloor"] = weekKey
        nextCleared["_checkpoint"] = "$toFloor:${entryRoom.coordLabel}"
        val nextJournal = (reset.gridDungeonJournalEntries + "${GridDungeonFoundationEngine.JOURNAL_PREFIX_ROOM}${entryRoom.id}").distinct()
        return Result.success(
            reset.copy(
                gridDungeonExploredRooms = nextExplored,
                gridDungeonWeeklyClearedRooms = nextCleared,
                gridDungeonJournalEntries = nextJournal,
            ),
        )
    }

    /**
     * Authoritative Normal Mode room reward table for Standard Combat, Elite Combat, Puzzle,
     * Treasure, and Secret rooms. Guarantees zero +25% Challenge Mode bonus leakage onto Normal.
     */
    fun normalRoomRewardFor(room: GridRoomDef): GridRoomRewardDef = when (room.category) {
        GridRoomCategory.STANDARD_COMBAT -> {
            val mat = listOf(ZordMaterialId.X, ZordMaterialId.Y, ZordMaterialId.Z)[
                (room.floorIndex + room.coordinate.col + room.coordinate.row).mod(3)
            ]
            val baseMaterials = room.rewards.bonusMaterials.ifEmpty { mapOf(mat to 1) }
            GridRoomRewardDef(
                gridCredits = room.rewardCredits.coerceIn(15L, 24L),
                powerCoins = (120L + (room.floorIndex - 1) * 14L).coerceIn(120L, 190L),
                morphinCrystals = 0,
                droppedZordShards = room.rewards.droppedZordShards,
                temporaryItem = room.rewards.temporaryItem,
                weeklyItem = room.rewards.weeklyItem,
                bonusMaterials = baseMaterials,
            )
        }
        GridRoomCategory.ELITE_COMBAT -> {
            GridRoomRewardDef(
                gridCredits = room.rewardCredits.coerceIn(25L, 55L),
                powerCoins = (220L + (room.floorIndex - 1) * 40L).coerceIn(220L, 420L),
                morphinCrystals = 1,
                droppedZordShards = room.rewards.droppedZordShards,
                temporaryItem = room.rewards.temporaryItem,
                weeklyItem = room.rewards.weeklyItem,
                bonusMaterials = room.rewards.bonusMaterials,
            )
        }
        GridRoomCategory.PUZZLE -> {
            val credits = room.puzzle?.rewardCredits ?: room.rewardCredits
            val weeklyTool = room.puzzle?.rewardTemporaryItem ?: room.rewards.weeklyItem ?: room.rewards.temporaryItem
            room.rewards.copy(
                gridCredits = credits,
                temporaryItem = weeklyTool,
                weeklyItem = weeklyTool,
            )
        }
        else -> room.rewards
    }

    private fun reconcileCurrentWeekPuzzleToolsInternal(
        profile: PlayerProfile,
        weekKey: String,
    ): PlayerProfile {
        val solvedTools = profile.gridDungeonSolvedPuzzles.mapNotNull { PUZZLE_TOOL_BY_PUZZLE_ID[it] }
        val normalizedWeekly = (profile.gridDungeonWeeklyItems.map(::normalizeLegacyItemId) + solvedTools)
            .filterNot { it in PERMANENT_PROGRESSION_ITEM_IDS }
            .distinct()
        val mergedDiscoveredPuzzles = (profile.gridDungeonDiscoveredPuzzles + profile.gridDungeonSolvedPuzzles).distinct()
        if (normalizedWeekly == profile.gridDungeonWeeklyItems &&
            mergedDiscoveredPuzzles == profile.gridDungeonDiscoveredPuzzles
        ) {
            return profile
        }
        val nextCleared = profile.gridDungeonWeeklyClearedRooms.toMutableMap()
        solvedTools.forEach { tId ->
            nextCleared["witem:$tId"] = weekKey
        }
        return profile.copy(
            gridDungeonWeeklyItems = normalizedWeekly,
            gridDungeonDiscoveredPuzzles = mergedDiscoveredPuzzles,
            gridDungeonWeeklyClearedRooms = nextCleared,
        )
    }

    /**
     * Enforces deterministic ISO-week rollover reset on [profile].
     * Preserves permanent unlocks, Keycard/Decree credentials, discovered secrets, permanent historical
     * puzzle discovery (`gridDungeonDiscoveredPuzzles`), and lifetime records while clearing weekly ephemeral state:
     * - `gridDungeonWeeklyItems` (all 5 weekly puzzle tools & sector keycards)
     * - `gridDungeonSolvedPuzzles` (all 5 puzzles must be solved again after weekly reset)
     * - `gridDungeonWeeklyClearedRooms` (`_checkpoint`, `cp_floor:*`, `claimed:*`, `room:*`, `puzzle:*`, `peff:*`, `pbonus:*`, `trigger:*`, `witem:*`, `boss:*`, `scan_*`)
     * - weekly `gridDungeonShopPurchases` (`gshop_mat_*` and `gshop_weekly_*`; permanent `gshop_weapon_*` kept)
     * - `gridDungeonWeeklyMondoClearWeek`
     */
    fun applyWeeklyResetIfNeeded(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): PlayerProfile {
        val legacyPromoted = profile.gridDungeonWeeklyItems.filter { it in PERMANENT_PROGRESSION_ITEM_IDS }
        val mergedPermanent = if (legacyPromoted.isNotEmpty()) {
            (profile.gridDungeonPermanentItems + legacyPromoted).distinct()
        } else {
            profile.gridDungeonPermanentItems
        }
        val mergedDiscoveredPuzzles = (profile.gridDungeonDiscoveredPuzzles + profile.gridDungeonSolvedPuzzles).distinct()

        if (profile.gridDungeonWeekKey == weekKey) {
            val base = if (legacyPromoted.isNotEmpty() || mergedDiscoveredPuzzles != profile.gridDungeonDiscoveredPuzzles) {
                profile.copy(
                    gridDungeonPermanentItems = mergedPermanent,
                    gridDungeonDiscoveredPuzzles = mergedDiscoveredPuzzles,
                    gridDungeonWeeklyItems = profile.gridDungeonWeeklyItems.filterNot { it in PERMANENT_PROGRESSION_ITEM_IDS },
                )
            } else {
                profile
            }
            return reconcileCurrentWeekPuzzleToolsInternal(base, weekKey)
        }

        // Legacy compatibility: if profile was created before gridDungeonWeekKey existed AND already
        // contains active entries for the current weekKey, adopt weekKey without wiping current-week work.
        val hasCurrentWeekData = profile.gridDungeonWeekKey.isBlank() && (
            profile.gridDungeonWeeklyMondoClearWeek == weekKey ||
                profile.gridDungeonWeeklyClearedRooms.values.any { it == weekKey } ||
                profile.gridDungeonShopPurchases.keys.any { it.contains("_${weekKey}_") }
            )
        if (hasCurrentWeekData) {
            val cleanedRooms = profile.gridDungeonWeeklyClearedRooms.filter { (k, v) ->
                k == "_checkpoint" || v == weekKey
            }
            val cleanedShop = profile.gridDungeonShopPurchases.filterKeys { k ->
                k.startsWith("gshop_weapon_") || k.startsWith("gshop_mat_") || k.contains("_${weekKey}_")
            }
            val adopted = profile.copy(
                gridDungeonWeekKey = weekKey,
                gridDungeonPermanentItems = mergedPermanent,
                gridDungeonDiscoveredPuzzles = mergedDiscoveredPuzzles,
                gridDungeonWeeklyItems = profile.gridDungeonWeeklyItems.filterNot { it in PERMANENT_PROGRESSION_ITEM_IDS },
                gridDungeonWeeklyClearedRooms = cleanedRooms,
                gridDungeonShopPurchases = cleanedShop,
            )
            return reconcileCurrentWeekPuzzleToolsInternal(adopted, weekKey)
        }

        val preservedWeaponPurchases = profile.gridDungeonShopPurchases.filterKeys {
            it.startsWith("gshop_weapon_")
        }
        val nextMondoWeek = if (profile.gridDungeonWeeklyMondoClearWeek == weekKey) weekKey else ""
        // Preserve permanent discoveries & Dungeon Journal records while resetting all weekly progression
        val preservedJournal = (
            profile.gridDungeonJournalEntries +
                profile.gridDungeonDiscoveredSecrets.map { "${GridDungeonFoundationEngine.JOURNAL_PREFIX_SECRET}$it" }
            ).distinct()
        return profile.copy(
            gridDungeonWeekKey = weekKey,
            gridDungeonExploredRooms = emptyList(),
            gridDungeonWeeklyItems = emptyList(),
            gridDungeonSolvedPuzzles = emptyList(),
            gridDungeonDiscoveredPuzzles = mergedDiscoveredPuzzles,
            gridDungeonPermanentItems = mergedPermanent,
            gridDungeonJournalEntries = preservedJournal,
            gridDungeonWeeklyClearedRooms = emptyMap(),
            gridDungeonShopPurchases = preservedWeaponPurchases,
            gridDungeonWeeklyMondoClearWeek = nextMondoWeek,
        )
    }

    fun computeExplorationMutation(
        profile: PlayerProfile,
        exploredRoomIds: List<String>,
        solvedPuzzleIds: List<String>,
        weeklyClearedRoomIds: List<String>,
        unlockedWeeklyItemIds: List<String>,
        triggeredBossRoomIds: List<String>,
        checkpointFloorCoord: String?,
        clearCheckpoint: Boolean,
        puzzleEffectKeys: List<String> = emptyList(),
        unlockedSecretRoomIds: List<String> = emptyList(),
        completedTriumphIds: List<String> = emptyList(),
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): PlayerProfile {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val nextExplored = (reset.gridDungeonExploredRooms + exploredRoomIds).distinct()
        val nextPuzzles = (reset.gridDungeonSolvedPuzzles + solvedPuzzleIds).distinct()
        val nextDiscoveredPuzzles = (reset.gridDungeonDiscoveredPuzzles + nextPuzzles).distinct()
        val puzzleGrantedTools = nextPuzzles.mapNotNull { PUZZLE_TOOL_BY_PUZZLE_ID[it] }
        // Permanent progression items (Keycard & Decree) must ONLY be granted via boss victory transactions.
        val sanitisedWeeklyItems = (unlockedWeeklyItemIds.map(::normalizeLegacyItemId) + puzzleGrantedTools)
            .filterNot { it in PERMANENT_PROGRESSION_ITEM_IDS }
            .distinct()
        val nextWeeklyItems = (reset.gridDungeonWeeklyItems + sanitisedWeeklyItems).distinct()
        val validSecretIds = unlockedSecretRoomIds.filter { it in allConcealedSecretRoomIds() }
        val nextDiscoveredSecrets = (reset.gridDungeonDiscoveredSecrets + validSecretIds).distinct()
        val nextClearedMap = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        weeklyClearedRoomIds.forEach { rId ->
            if (rId.contains(":")) {
                nextClearedMap[rId] = weekKey
            } else {
                nextClearedMap["room:$rId"] = weekKey
            }
        }
        solvedPuzzleIds.forEach { pId ->
            nextClearedMap["puzzle:$pId"] = weekKey
        }
        // NOTE: Backup Override boss triggers (triggeredBossRoomIds) are run-scoped ONLY and must NOT
        // be persisted in gridDungeonWeeklyClearedRooms across run exit/re-entry.
        sanitisedWeeklyItems.forEach { wId ->
            nextClearedMap["witem:$wId"] = weekKey
        }
        puzzleEffectKeys.filter { it.isNotBlank() }.forEach { eff ->
            nextClearedMap["peff:$eff"] = weekKey
        }
        completedTriumphIds
            .filter { it in MachineMoonBaseTriumphCatalog.validTriumphIds }
            .forEach { tId ->
                nextClearedMap["${MachineMoonBaseTriumphCatalog.KEY_PREFIX_TRIUMPH_DONE}$tId"] = weekKey
            }
        if (clearCheckpoint) {
            nextClearedMap.remove("_checkpoint")
        } else if (!checkpointFloorCoord.isNullOrBlank()) {
            val floorNum = parseCheckpointFloor(checkpointFloorCoord)
            if (floorNum != null && floorNum in 1..6) {
                val canMarkFloorCheckpoint = floorNum == 1 ||
                    nextClearedMap["cp_floor:$floorNum"] == weekKey ||
                    isFloorBossClearedThisWeek(reset, floorNum - 1, weekKey)
                if (canMarkFloorCheckpoint) {
                    nextClearedMap["_checkpoint"] = checkpointFloorCoord
                    nextClearedMap["cp_floor:$floorNum"] = weekKey
                }
            }
        }
        val nextJournal = (
            reset.gridDungeonJournalEntries +
                exploredRoomIds.map { "${GridDungeonFoundationEngine.JOURNAL_PREFIX_ROOM}$it" } +
                validSecretIds.map { "${GridDungeonFoundationEngine.JOURNAL_PREFIX_SECRET}$it" }
            ).distinct()
        return reset.copy(
            gridDungeonExploredRooms = nextExplored,
            gridDungeonSolvedPuzzles = nextPuzzles,
            gridDungeonDiscoveredPuzzles = nextDiscoveredPuzzles,
            gridDungeonWeeklyItems = nextWeeklyItems,
            gridDungeonDiscoveredSecrets = nextDiscoveredSecrets,
            gridDungeonJournalEntries = nextJournal,
            gridDungeonWeeklyClearedRooms = nextClearedMap,
        )
    }

    /**
     * Authoritative Phase 3 interactive puzzle completion mutation:
     * - Awards exact `puzzle.rewardCredits` (`25`, `30`, `35`, `35`, `40`) once per ISO week.
     * - Grants the puzzle's `WEEKLY` tool into `gridDungeonWeeklyItems` so it persists across run exit/re-entry.
     * - Records weekly solve in `gridDungeonSolvedPuzzles` and `puzzle:<id>` AND permanent discovery in `gridDungeonDiscoveredPuzzles`.
     * - Persists active puzzle effect keys (`peff:<key>`) and optional bonus completion (`pbonus:<id>`).
     * - Unlocks any bonus-revealed concealed secret room (e.g., Floor 5 `M5_F2` on 490nm Cyan frequency sync).
     */
    fun computePuzzleSolveMutation(
        profile: PlayerProfile,
        room: GridRoomDef,
        evalResult: GridDungeonPuzzleEngine.PuzzleEvaluationResult,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, String>> {
        val puzzle = room.puzzle
            ?: return Result.failure(IllegalArgumentException("Room ${room.id} does not contain a puzzle."))
        if (!evalResult.solved) {
            return Result.failure(IllegalStateException(evalResult.feedbackMessage))
        }
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val alreadySolvedThisWeek = puzzle.id in reset.gridDungeonSolvedPuzzles ||
            reset.gridDungeonWeeklyClearedRooms["puzzle:${puzzle.id}"] == weekKey ||
            reset.gridDungeonWeeklyClearedRooms["claimed:${room.id}"] == weekKey

        val creditsAwarded = if (alreadySolvedThisWeek) 0L else puzzle.rewardCredits.coerceAtLeast(0L)
        val toolId = normalizeLegacyItemId(
            PUZZLE_TOOL_BY_PUZZLE_ID[puzzle.id]
                ?: puzzle.rewardTemporaryItem?.id.orEmpty(),
        )
        val nextSolved = (reset.gridDungeonSolvedPuzzles + puzzle.id).distinct()
        val nextDiscoveredPuzzles = (reset.gridDungeonDiscoveredPuzzles + puzzle.id).distinct()
        val nextWeeklyItems = if (toolId.isNotBlank() && toolId !in PERMANENT_PROGRESSION_ITEM_IDS) {
            (reset.gridDungeonWeeklyItems + toolId).distinct()
        } else {
            reset.gridDungeonWeeklyItems
        }
        val nextExplored = (reset.gridDungeonExploredRooms + room.id).distinct()
        val secretRoomId = evalResult.unlockedSecretRoomId?.takeIf { it in allConcealedSecretRoomIds() }
        val nextSecrets = if (secretRoomId != null) {
            (reset.gridDungeonDiscoveredSecrets + secretRoomId).distinct()
        } else {
            reset.gridDungeonDiscoveredSecrets
        }
        val nextClearedMap = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        nextClearedMap["room:${room.id}"] = weekKey
        nextClearedMap["claimed:${room.id}"] = weekKey
        nextClearedMap["puzzle:${puzzle.id}"] = weekKey
        if (toolId.isNotBlank()) {
            nextClearedMap["witem:$toolId"] = weekKey
        }
        evalResult.effectKeys.filter { it.isNotBlank() }.forEach { eff ->
            nextClearedMap["peff:$eff"] = weekKey
        }
        if (evalResult.bonusAchieved) {
            nextClearedMap["pbonus:${puzzle.id}"] = weekKey
        }
        val updated = reset.copy(
            gridDungeonCredits = reset.gridDungeonCredits + creditsAwarded,
            gridDungeonExploredRooms = nextExplored,
            gridDungeonSolvedPuzzles = nextSolved,
            gridDungeonDiscoveredPuzzles = nextDiscoveredPuzzles,
            gridDungeonWeeklyItems = nextWeeklyItems,
            gridDungeonDiscoveredSecrets = nextSecrets,
            gridDungeonWeeklyClearedRooms = nextClearedMap,
        )
        val toolName = DungeonBoundItemCatalog.byId(toolId)?.name ?: puzzle.rewardTemporaryItem?.name ?: "Sector Tool"
        val msg = buildString {
            append("${puzzle.title} Solved!")
            if (creditsAwarded > 0L) {
                append(" +$creditsAwarded Grid Credits")
            }
            if (toolId.isNotBlank()) {
                append(" • Acquired $toolName (Weekly)")
            }
            if (evalResult.bonusAchieved && evalResult.bonusDescription.isNotBlank()) {
                append(" • BONUS: ${evalResult.bonusDescription}")
            }
        }
        return Result.success(updated to msg)
    }

    fun computeRoomRewardClaimMutation(
        profile: PlayerProfile,
        roomId: String,
        credits: Long,
        powerCoins: Long,
        morphinCrystals: Int,
        bonusMaterials: Map<ZordMaterialId, Int>,
        weeklyItemId: String?,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, String>> {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val claimedKey = "claimed:$roomId"
        if (reset.gridDungeonWeeklyClearedRooms[claimedKey] == weekKey) {
            return Result.failure(IllegalStateException("Room cache already claimed for cycle $weekKey."))
        }
        val nextClearedMap = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        nextClearedMap[claimedKey] = weekKey
        nextClearedMap["room:$roomId"] = weekKey
        val safeWeeklyItemId = weeklyItemId?.takeIf { it.isNotBlank() && it !in PERMANENT_PROGRESSION_ITEM_IDS }
        if (safeWeeklyItemId != null) {
            nextClearedMap["witem:$safeWeeklyItemId"] = weekKey
        }
        val nextMaterials = reset.zordMaterials.toMutableMap()
        bonusMaterials.forEach { (mat, amt) ->
            if (amt > 0) {
                nextMaterials[mat.key] = (nextMaterials[mat.key] ?: 0L) + amt
            }
        }
        val nextWeeklyItems = if (safeWeeklyItemId != null) {
            (reset.gridDungeonWeeklyItems + safeWeeklyItemId).distinct()
        } else {
            reset.gridDungeonWeeklyItems
        }
        val safeCredits = credits.coerceAtLeast(0L)
        val safeCoins = powerCoins.coerceAtLeast(0L)
        val safeCrystals = morphinCrystals.coerceAtLeast(0)
        val updated = reset.copy(
            gridDungeonCredits = reset.gridDungeonCredits + safeCredits,
            powerCoins = reset.powerCoins + safeCoins,
            morphinCrystals = reset.morphinCrystals + safeCrystals,
            zordMaterials = nextMaterials,
            gridDungeonWeeklyItems = nextWeeklyItems,
            gridDungeonWeeklyClearedRooms = nextClearedMap,
        )
        val msg = buildString {
            append("Room Secured: +$safeCredits Grid Credits")
            if (safeCoins > 0) append(" • +$safeCoins Coins")
            if (safeCrystals > 0) append(" • +$safeCrystals Crystals")
        }
        return Result.success(updated to msg)
    }

    fun computeBossClearMutation(
        profile: PlayerProfile,
        bossId: String,
        rewards: GridDungeonRewardBundle,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): PlayerProfile {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val currentClears = reset.gridDungeonBossClears[bossId] ?: 0L
        val nextClears = reset.gridDungeonBossClears + (bossId to (currentClears + 1L))
        val nextWeekClear = if (isFinalBossMondoId(bossId)) weekKey else reset.gridDungeonWeeklyMondoClearWeek
        val nextWeapons = if (!rewards.droppedMachineWeaponId.isNullOrBlank()) {
            (reset.unlockedMachineWeaponIds + rewards.droppedMachineWeaponId).distinct()
        } else {
            reset.unlockedMachineWeaponIds
        }
        val nextMaterials = reset.zordMaterials.toMutableMap()
        rewards.bonusMaterialsEarned.forEach { (mat, amt) ->
            if (amt > 0) {
                nextMaterials[mat.key] = (nextMaterials[mat.key] ?: 0L) + amt
            }
        }
        val nextPermanentItems = awardPermanentCredentialsForBoss(
            existing = reset.gridDungeonPermanentItems,
            bossId = bossId,
        )
        val nextClearedMap = markBossClearedInWeeklyMap(
            existing = reset.gridDungeonWeeklyClearedRooms,
            bossId = bossId,
            weekKey = weekKey,
        )
        return reset.copy(
            gridDungeonCredits = reset.gridDungeonCredits + rewards.gridDungeonCreditsEarned,
            powerCoins = reset.powerCoins + rewards.powerCoinsEarned,
            gridDungeonBossClears = nextClears,
            gridDungeonWeeklyMondoClearWeek = nextWeekClear,
            unlockedMachineWeaponIds = nextWeapons,
            zordMaterials = nextMaterials,
            gridDungeonPermanentItems = nextPermanentItems,
            gridDungeonWeeklyClearedRooms = nextClearedMap,
        )
    }

    /**
     * Computes Challenge Mode clear persistence cleanly:
     * - Credits ONLY `rewards.gridDungeonCreditsEarned` (never double-adds `duplicateWeaponConvertedCredits`).
     * - Unlocks BOTH `rewards.droppedMachineWeaponId` AND `droppedChallengeWeaponId`.
     * - Updates `gridDungeonBossClears` for canonical boss encounters and `gridDungeonWeeklyMondoClearWeek` for Mondo.
     * - Atomically grants permanent Keycard (Machina) & Decree (King Mondo).
     * - Strictly gates `gridDungeonChallengeClears` and Challenge clear cosmetics on Final Boss King Mondo.
     */
    fun computeChallengeClearMutation(
        profile: PlayerProfile,
        dungeonId: String,
        bossId: String,
        selectedModifierIds: List<String>,
        rewards: GridDungeonRewardBundle,
        droppedChallengeWeaponId: String?,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, String>> {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val cleanMods = GridDungeonChallengeCatalog.sanitizeSelectedModifiers(dungeonId, selectedModifierIds)
        val isFinalMondo = isFinalBossMondoId(bossId)
        val bossDef = GridDungeonCatalog.bossById(bossId)
        val roomDef = if (bossDef == null) findRoomById(bossId) else null

        if (bossDef == null && roomDef == null) {
            return Result.failure(IllegalArgumentException("Invalid Machine Moon Base Challenge target: $bossId"))
        }

        if (bossDef == null && roomDef != null) {
            val claimedKey = "claimed:${roomDef.id}"
            if (reset.gridDungeonWeeklyClearedRooms[claimedKey] == weekKey) {
                return Result.failure(IllegalStateException("Challenge room ${roomDef.id} already claimed for cycle $weekKey."))
            }
        }

        val nextBossClears = if (bossDef != null) {
            reset.gridDungeonBossClears + (bossDef.id to ((reset.gridDungeonBossClears[bossDef.id] ?: 0L) + 1L))
        } else {
            reset.gridDungeonBossClears
        }
        val nextMondoWeek = if (isFinalMondo) weekKey else reset.gridDungeonWeeklyMondoClearWeek

        val canonicalBossId = bossDef?.id ?: roomDef!!.id
        val nextPermanentItems = awardPermanentCredentialsForBoss(
            existing = reset.gridDungeonPermanentItems,
            bossId = canonicalBossId,
        )
        val nextClearedMap = if (bossDef != null) {
            markBossClearedInWeeklyMap(
                existing = reset.gridDungeonWeeklyClearedRooms,
                bossId = canonicalBossId,
                weekKey = weekKey,
            ).toMutableMap()
        } else {
            reset.gridDungeonWeeklyClearedRooms.toMutableMap().apply {
                this["room:${roomDef!!.id}"] = weekKey
                this["claimed:${roomDef.id}"] = weekKey
            }
        }

        // Track distinct weekly Challenge modifiers ONLY on legitimate Final Boss King Mondo clears.
        if (isFinalMondo) {
            cleanMods.forEach { modId ->
                nextClearedMap["${MachineMoonBaseTriumphCatalog.KEY_PREFIX_CHALLENGE_MOD_COMPLETED}$modId"] = weekKey
            }
        }

        val validModIds = GridDungeonChallengeCatalog.modifiersForDungeon(dungeonId).map { it.id }.toSet()
        val distinctWeeklyModsCompleted = nextClearedMap.entries
            .filter { (k, v) ->
                k.startsWith(MachineMoonBaseTriumphCatalog.KEY_PREFIX_CHALLENGE_MOD_COMPLETED) &&
                    v == weekKey
            }
            .map { (k, _) -> k.removePrefix(MachineMoonBaseTriumphCatalog.KEY_PREFIX_CHALLENGE_MOD_COMPLETED) }
            .filter { it in validModIds }
            .toSet()

        val nextChallengeClears = reset.gridDungeonChallengeClears.toMutableMap()
        if (isFinalMondo) {
            nextChallengeClears[dungeonId] = (nextChallengeClears[dungeonId] ?: 0L) + 1L
            val k3 = "${dungeonId}_mod_3"
            if (cleanMods.size >= 3) {
                nextChallengeClears[k3] = (nextChallengeClears[k3] ?: 0L) + 1L
            } else if (distinctWeeklyModsCompleted.size >= MachineMoonBaseTriumphCatalog.MODIFIER_MASTERY_REQUIRED_DISTINCT &&
                (nextChallengeClears[k3] ?: 0L) == 0L
            ) {
                nextChallengeClears[k3] = 1L
            }
        }

        val weaponDrops = listOfNotNull(
            rewards.droppedMachineWeaponId?.takeIf { it.isNotBlank() },
            droppedChallengeWeaponId?.takeIf { it.isNotBlank() },
        )
        val nextWeapons = (reset.unlockedMachineWeaponIds + weaponDrops).distinct()

        val effectiveCosmeticModCount = if (isFinalMondo) {
            maxOf(cleanMods.size, distinctWeeklyModsCompleted.size)
        } else {
            0
        }
        val unlockedCosmetics = if (isFinalMondo) {
            GridDungeonChallengeCatalog.unlockedCosmeticsForChallengeClear(
                dungeonId = dungeonId,
                modifierCount = effectiveCosmeticModCount,
                unlockedWeaponIds = nextWeapons,
            )
        } else {
            emptyList()
        }
        val nextCosmetics = (reset.unlockedCosmeticIds + unlockedCosmetics).distinct()

        val nextMats = reset.zordMaterials.toMutableMap()
        rewards.bonusMaterialsEarned.forEach { (mat, amt) ->
            if (amt > 0) {
                nextMats[mat.key] = (nextMats[mat.key] ?: 0L) + amt
            }
        }

        // rollBossRewards & scaleChallengeRewardBundle already include duplicate conversion inside gridDungeonCreditsEarned.
        val nextCredits = reset.gridDungeonCredits + rewards.gridDungeonCreditsEarned.coerceAtLeast(0L)
        val updated = reset.copy(
            gridDungeonCredits = nextCredits,
            powerCoins = reset.powerCoins + rewards.powerCoinsEarned.coerceAtLeast(0L),
            morphinCrystals = reset.morphinCrystals + rewards.bonusSuperChargedCrystals.coerceAtLeast(0),
            gridDungeonBossClears = nextBossClears,
            gridDungeonWeeklyMondoClearWeek = nextMondoWeek,
            gridDungeonChallengeClears = nextChallengeClears,
            unlockedMachineWeaponIds = nextWeapons,
            unlockedCosmeticIds = nextCosmetics,
            zordMaterials = nextMats,
            gridDungeonPermanentItems = nextPermanentItems,
            gridDungeonWeeklyClearedRooms = nextClearedMap,
        )
        val weaponNote = droppedChallengeWeaponId?.let { id ->
            GridDungeonChallengeCatalog.challengeWeaponById(id)?.let { " • RARE DROP: ${it.name}!" }
        }.orEmpty()
        val msg = if (isFinalMondo) {
            "Challenge Mode Cleared (${cleanMods.size} Mods): +${rewards.gridDungeonCreditsEarned} Grid Credits$weaponNote"
        } else {
            "Challenge Sector Cleared (${cleanMods.size} Mods): +${rewards.gridDungeonCreditsEarned} Grid Credits$weaponNote"
        }
        return Result.success(updated to msg)
    }

    // -------------------------------------------------------------------------
    // Phase 8: Triumphs, Secret Hunter (13/13), & Challenge Modifier Mastery (3/6)
    // -------------------------------------------------------------------------

    fun findRoomById(roomId: String): GridRoomDef? =
        MachineMoonBaseFloorCatalog.floors.asSequence()
            .flatMap { it.rooms.values.asSequence() }
            .firstOrNull { it.id == roomId }

    fun triumphStatus(
        profile: PlayerProfile,
        triumphId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): MachineMoonBaseTriumphStatus {
        if (triumphId !in MachineMoonBaseTriumphCatalog.validTriumphIds) {
            return MachineMoonBaseTriumphStatus.UNDISCOVERED
        }
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val claimedKey = "${MachineMoonBaseTriumphCatalog.KEY_PREFIX_TRIUMPH_CLAIMED}$triumphId"
        val doneKey = "${MachineMoonBaseTriumphCatalog.KEY_PREFIX_TRIUMPH_DONE}$triumphId"
        return when {
            reset.gridDungeonWeeklyClearedRooms[claimedKey] == weekKey -> MachineMoonBaseTriumphStatus.CLAIMED
            reset.gridDungeonWeeklyClearedRooms[doneKey] == weekKey -> MachineMoonBaseTriumphStatus.COMPLETED
            else -> MachineMoonBaseTriumphStatus.UNDISCOVERED
        }
    }

    fun secretHunterProgress(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): SecretHunterProgressState {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val validSecretIds = allConcealedSecretRoomIds()
        val discoveredCount = reset.gridDungeonDiscoveredSecrets.count { it in validSecretIds }
        val totalSecrets = validSecretIds.size.coerceAtLeast(MachineMoonBaseTriumphCatalog.SECRET_HUNTER_REQUIRED_COUNT)
        val claimedThisWeek = reset.gridDungeonWeeklyClearedRooms[MachineMoonBaseTriumphCatalog.KEY_SECRET_HUNTER_CLAIMED] == weekKey
        val status = when {
            claimedThisWeek -> MachineMoonBaseTriumphStatus.CLAIMED
            discoveredCount >= totalSecrets -> MachineMoonBaseTriumphStatus.COMPLETED
            else -> MachineMoonBaseTriumphStatus.UNDISCOVERED
        }
        val choiceId = if (claimedThisWeek) {
            reset.gridDungeonWeeklyClearedRooms[MachineMoonBaseTriumphCatalog.KEY_SECRET_HUNTER_CHOICE]
        } else {
            null
        }
        return SecretHunterProgressState(
            discoveredCount = discoveredCount,
            totalSecrets = totalSecrets,
            status = status,
            claimedChoiceId = choiceId,
        )
    }

    fun completedChallengeModifiersThisWeek(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
        dungeonId: String = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
    ): Set<String> {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val validModIds = GridDungeonChallengeCatalog.modifiersForDungeon(dungeonId).map { it.id }.toSet()
        return reset.gridDungeonWeeklyClearedRooms.entries
            .filter { (k, v) ->
                k.startsWith(MachineMoonBaseTriumphCatalog.KEY_PREFIX_CHALLENGE_MOD_COMPLETED) &&
                    v == weekKey
            }
            .map { (k, _) -> k.removePrefix(MachineMoonBaseTriumphCatalog.KEY_PREFIX_CHALLENGE_MOD_COMPLETED) }
            .filter { it in validModIds }
            .toSet()
    }

    fun challengeModifierMasteryState(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
        dungeonId: String = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
    ): ChallengeModifierMasteryState {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val completedMods = completedChallengeModifiersThisWeek(reset, weekKey, dungeonId)
        val claimedThisWeek = reset.gridDungeonWeeklyClearedRooms[MachineMoonBaseTriumphCatalog.KEY_MODIFIER_MASTERY_CLAIMED] == weekKey
        val required = MachineMoonBaseTriumphCatalog.MODIFIER_MASTERY_REQUIRED_DISTINCT
        val totalAvailable = GridDungeonChallengeCatalog.modifiersForDungeon(dungeonId).size
            .coerceAtLeast(MachineMoonBaseTriumphCatalog.MODIFIER_MASTERY_TOTAL_MODIFIERS)
        val status = when {
            claimedThisWeek -> MachineMoonBaseTriumphStatus.CLAIMED
            completedMods.size >= required -> MachineMoonBaseTriumphStatus.COMPLETED
            else -> MachineMoonBaseTriumphStatus.UNDISCOVERED
        }
        return ChallengeModifierMasteryState(
            completedModifierIds = completedMods,
            requiredDistinctCount = required,
            totalModifiersAvailable = totalAvailable,
            rewardCredits = MachineMoonBaseTriumphCatalog.MODIFIER_MASTERY_CREDITS_REWARD,
            status = status,
        )
    }

    fun hasClaimableTriumphOrMilestone(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val anyTriumph = MachineMoonBaseTriumphCatalog.triumphs.any {
            triumphStatus(reset, it.id, weekKey) == MachineMoonBaseTriumphStatus.COMPLETED
        }
        return anyTriumph ||
            secretHunterProgress(reset, weekKey).isClaimable ||
            challengeModifierMasteryState(reset, weekKey).isClaimable
    }

    fun computeTriumphClaimMutation(
        profile: PlayerProfile,
        triumphId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, String>> {
        val def = MachineMoonBaseTriumphCatalog.byId(triumphId)
            ?: return Result.failure(IllegalArgumentException("Unknown Machine Moon Base Triumph: $triumphId"))
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        return when (triumphStatus(reset, triumphId, weekKey)) {
            MachineMoonBaseTriumphStatus.UNDISCOVERED -> Result.failure(
                IllegalStateException("Triumph '${def.title}' has not been completed in combat this week."),
            )
            MachineMoonBaseTriumphStatus.CLAIMED -> Result.failure(
                IllegalStateException("Triumph '${def.title}' already claimed for cycle $weekKey."),
            )
            MachineMoonBaseTriumphStatus.COMPLETED -> {
                val nextClearedMap = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
                nextClearedMap["${MachineMoonBaseTriumphCatalog.KEY_PREFIX_TRIUMPH_CLAIMED}${def.id}"] = weekKey
                val updated = reset.copy(
                    gridDungeonCredits = reset.gridDungeonCredits + def.rewardCredits,
                    gridDungeonWeeklyClearedRooms = nextClearedMap,
                )
                Result.success(updated to "Triumph Claimed: ${def.title} (+${def.rewardCredits} Grid Credits)")
            }
        }
    }

    fun computeSecretHunterClaimMutation(
        profile: PlayerProfile,
        choice: SecretHunterRewardChoice,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, String>> {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val progress = secretHunterProgress(reset, weekKey)
        if (!progress.isAllDiscovered) {
            return Result.failure(
                IllegalStateException("Discover all ${progress.totalSecrets} Machine Moon Base secrets first (${progress.discoveredCount}/${progress.totalSecrets})."),
            )
        }
        if (progress.status == MachineMoonBaseTriumphStatus.CLAIMED) {
            return Result.failure(
                IllegalStateException("Secret Hunter weekly reward already claimed for cycle $weekKey."),
            )
        }
        val nextClearedMap = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        nextClearedMap[MachineMoonBaseTriumphCatalog.KEY_SECRET_HUNTER_CLAIMED] = weekKey
        nextClearedMap[MachineMoonBaseTriumphCatalog.KEY_SECRET_HUNTER_CHOICE] = choice.id
        val updated = when (choice) {
            SecretHunterRewardChoice.SUPPLY_CHEST_KEY -> {
                val withDungeonKey = DungeonSupplyChestEngine.grantDungeonSupplyKey(
                    profile = reset,
                    dungeonId = DungeonSupplyChestCatalog.MACHINE_MOON_BASE_DUNGEON_ID,
                    amount = MachineMoonBaseTriumphCatalog.SECRET_HUNTER_KEYS_REWARD,
                ).getOrThrow()
                withDungeonKey.copy(
                    gridDungeonWeeklyClearedRooms = nextClearedMap,
                )
            }
            SecretHunterRewardChoice.GRID_CREDITS_60 -> reset.copy(
                gridDungeonCredits = reset.gridDungeonCredits + MachineMoonBaseTriumphCatalog.SECRET_HUNTER_CREDITS_REWARD,
                gridDungeonWeeklyClearedRooms = nextClearedMap,
            )
        }
        return Result.success(updated to "Secret Hunter (13/13) Claimed: ${choice.summary}!")
    }

    fun computeChallengeModifierMasteryClaimMutation(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
        dungeonId: String = GridDungeonChallengeCatalog.MACHINE_MOON_BASE_ID,
    ): Result<Pair<PlayerProfile, String>> {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        val state = challengeModifierMasteryState(reset, weekKey, dungeonId)
        if (state.status == MachineMoonBaseTriumphStatus.UNDISCOVERED) {
            return Result.failure(
                IllegalStateException("Complete ${state.requiredDistinctCount} distinct Challenge modifiers on King Mondo first (${state.completedCount}/${state.requiredDistinctCount})."),
            )
        }
        if (state.status == MachineMoonBaseTriumphStatus.CLAIMED) {
            return Result.failure(
                IllegalStateException("Challenge Modifier Mastery already claimed for cycle $weekKey."),
            )
        }
        val nextClearedMap = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        nextClearedMap[MachineMoonBaseTriumphCatalog.KEY_MODIFIER_MASTERY_CLAIMED] = weekKey
        val nextChallengeClears = reset.gridDungeonChallengeClears.toMutableMap()
        val k3 = "${dungeonId}_mod_3"
        if ((nextChallengeClears[k3] ?: 0L) < 1L) {
            nextChallengeClears[k3] = 1L
        }
        val masteryCosmetics = GridDungeonChallengeCatalog.unlockedCosmeticsForChallengeClear(
            dungeonId = dungeonId,
            modifierCount = state.requiredDistinctCount,
            unlockedWeaponIds = reset.unlockedMachineWeaponIds,
        )
        val nextCosmetics = (reset.unlockedCosmeticIds + masteryCosmetics).distinct()
        val updated = reset.copy(
            gridDungeonCredits = reset.gridDungeonCredits + state.rewardCredits,
            gridDungeonChallengeClears = nextChallengeClears,
            unlockedCosmeticIds = nextCosmetics,
            gridDungeonWeeklyClearedRooms = nextClearedMap,
        )
        return Result.success(
            updated to "Challenge Modifier Mastery (${state.completedCount}/${state.totalModifiersAvailable}) Claimed: +${state.rewardCredits} Grid Credits!",
        )
    }

    fun computeChestOpenMutation(
        profile: PlayerProfile,
        bundle: GridDungeonRewardBundle,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<PlayerProfile> {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        if (reset.gridDungeonCredits < GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST) {
            return Result.failure(
                IllegalStateException("Requires ${GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST} Grid Dungeon Credits to open chest."),
            )
        }
        val nextCredits = reset.gridDungeonCredits - GridDungeonCatalog.DUNGEON_CHEST_CREDIT_COST + bundle.gridDungeonCreditsEarned
        val nextCoins = reset.powerCoins + bundle.powerCoinsEarned
        val nextWeapons = if (!bundle.droppedMachineWeaponId.isNullOrBlank()) {
            (reset.unlockedMachineWeaponIds + bundle.droppedMachineWeaponId).distinct()
        } else {
            reset.unlockedMachineWeaponIds
        }
        val nextMaterials = reset.zordMaterials.toMutableMap()
        bundle.bonusMaterialsEarned.forEach { (mat, amt) ->
            if (amt > 0) {
                nextMaterials[mat.key] = (nextMaterials[mat.key] ?: 0L) + amt
            }
        }
        return Result.success(
            reset.copy(
                gridDungeonCredits = nextCredits,
                powerCoins = nextCoins,
                unlockedMachineWeaponIds = nextWeapons,
                gridDungeonChestsOpened = reset.gridDungeonChestsOpened + 1L,
                zordMaterials = nextMaterials,
            ),
        )
    }

    fun computeShopPurchaseMutation(
        profile: PlayerProfile,
        offer: GridDungeonShopOfferDef,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<Pair<PlayerProfile, String>> {
        val reset = applyWeeklyResetIfNeeded(profile, weekKey)
        if (reset.gridDungeonCredits < offer.creditCost) {
            return Result.failure(
                IllegalStateException("Insufficient Grid Dungeon Credits. Have: ${reset.gridDungeonCredits}, Need: ${offer.creditCost}"),
            )
        }
        val currentPurchases = reset.gridDungeonShopPurchases[offer.id] ?: 0L
        if (currentPurchases >= offer.weeklyPurchaseLimit) {
            return Result.failure(IllegalStateException("Weekly purchase limit reached for this offer."))
        }

        val nextCredits = reset.gridDungeonCredits - offer.creditCost
        val nextPurchases = reset.gridDungeonShopPurchases + (offer.id to (currentPurchases + 1L))
        var nextWeapons = reset.unlockedMachineWeaponIds
        val nextMaterials = reset.zordMaterials.toMutableMap()
        var msg = "Purchased ${offer.title} for ${offer.creditCost} Credits!"

        when (offer.rewardType) {
            GridDungeonShopRewardType.MACHINE_WEAPON -> {
                nextWeapons = (reset.unlockedMachineWeaponIds + offer.targetId).distinct()
                msg = "Unlocked Machine Empire Alternate Weapon: ${offer.title}!"
            }
            GridDungeonShopRewardType.RANGER_CRYSTALS,
            GridDungeonShopRewardType.ZORD_CRYSTALS -> {
                msg = "Acquired ${offer.rewardAmount}x ${offer.title}!"
            }
            GridDungeonShopRewardType.ZORD_MATERIAL_X -> {
                nextMaterials[ZordMaterialId.X.key] = (nextMaterials[ZordMaterialId.X.key] ?: 0L) + offer.rewardAmount
            }
            GridDungeonShopRewardType.ZORD_MATERIAL_Y -> {
                nextMaterials[ZordMaterialId.Y.key] = (nextMaterials[ZordMaterialId.Y.key] ?: 0L) + offer.rewardAmount
            }
            GridDungeonShopRewardType.ZORD_MATERIAL_Z -> {
                nextMaterials[ZordMaterialId.Z.key] = (nextMaterials[ZordMaterialId.Z.key] ?: 0L) + offer.rewardAmount
            }
            GridDungeonShopRewardType.ZORD_MATERIAL_XA -> {
                nextMaterials[ZordMaterialId.X_A.key] = (nextMaterials[ZordMaterialId.X_A.key] ?: 0L) + offer.rewardAmount
            }
            else -> Unit
        }

        val updated = reset.copy(
            gridDungeonCredits = nextCredits,
            gridDungeonShopPurchases = nextPurchases,
            unlockedMachineWeaponIds = nextWeapons,
            zordMaterials = nextMaterials,
        )
        return Result.success(updated to msg)
    }

    private fun parseCheckpointFloor(raw: String?): Int? {
        val part = raw?.substringBefore(':')?.toIntOrNull() ?: return null
        return part.takeIf { it in 1..MachineMoonBaseFloorCatalog.floors.size }
    }

    private fun awardPermanentCredentialsForBoss(
        existing: List<String>,
        bossId: String,
    ): List<String> {
        val extras = buildList {
            if (bossId == QUEEN_MACHINA_BOSS_ID) {
                add(DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id)
            }
            if (isFinalBossMondoId(bossId)) {
                add(DungeonBoundItemCatalog.MONDO_VAULT_DECREE.id)
            }
        }
        return if (extras.isEmpty()) existing else (existing + extras).distinct()
    }

    private fun markBossClearedInWeeklyMap(
        existing: Map<String, String>,
        bossId: String,
        weekKey: String,
    ): Map<String, String> {
        val next = existing.toMutableMap()
        val canonicalBossId = if (isFinalBossMondoId(bossId)) KING_MONDO_BOSS_ID else bossId
        next["boss:$canonicalBossId"] = weekKey
        val matchingFloor = MachineMoonBaseFloorCatalog.floors.find { it.primaryBossDef?.id == canonicalBossId }
        if (matchingFloor != null) {
            FLOOR_BOSS_ROOM_IDS[matchingFloor.floorIndex]?.let { bossRoomId ->
                next["room:$bossRoomId"] = weekKey
            }
        }
        return next
    }
}
