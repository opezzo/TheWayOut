package com.example

import com.example.data.InMemoryOfflineStorage
import com.example.data.OfflineGameRepository
import com.example.model.CheckpointRecoveryPhase
import com.example.model.CheckpointRouteType
import com.example.model.DungeonRoomStateChangeKind
import com.example.model.GridCoordinate
import com.example.model.GridDungeonChallengeCatalog
import com.example.model.GridDungeonFoundationEngine
import com.example.model.GridDungeonMode
import com.example.model.GridDungeonProgressionEngine
import com.example.model.GridRoomCategory
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.PlayerProfile
import com.example.ui.screens.buildExplorationStageBattleState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Comprehensive verification suite for Machine Moon Base Redesign — Implementation Prompt 1 of 4:
 * Dungeon Foundation (all 16 verification criteria).
 */
class MachineMoonBaseFoundationPrompt1Test {

    private val weekA = "2026-W24"
    private val weekB = "2026-W25"

    private fun freshProfile(week: String = weekA): PlayerProfile = PlayerProfile(
        userId = "test_ranger",
        callsign = "TestRanger",
        squadIds = listOf("mmpr_red", "mmpr_blue", "mmpr_pink"),
        gridDungeonWeekKey = week,
    )

    // --------------------------------------------------------------------------------------------
    // 1–3. 6 Interconnected Floors, Expandable 20x20 Grid, Sparse Distinct Footprints,
    //      No Chest-Only Rooms, Optional Branches & Mini-Bosses, Consistent Architecture
    // --------------------------------------------------------------------------------------------

    @Test
    fun criterion01_sixInterconnectedFloorsWithExpandable20x20AndDistinctLayouts() {
        val floors = MachineMoonBaseFloorCatalog.floors
        assertEquals("Machine Moon Base must have exactly 6 floors", 6, floors.size)

        val fingerprints = floors.map { it.layoutFingerprint() }.toSet()
        assertEquals("Every floor must have a distinct room layout footprint", 6, fingerprints.size)

        val identities = floors.map { it.departmentIdentity }.filter { it.isNotBlank() }.toSet()
        assertEquals("Every floor must have a distinct department identity", 6, identities.size)

        floors.forEach { floor ->
            assertTrue("Floor ${floor.floorIndex} baseline width >= 20", floor.gridWidth >= 20)
            assertTrue("Floor ${floor.floorIndex} baseline height >= 20", floor.gridHeight >= 20)
            assertTrue(
                "Floor ${floor.floorIndex} must be sparse (not fill all 400 cells)",
                floor.rooms.size in 12..80,
            )
            assertTrue(
                "Floor ${floor.floorIndex} must define floor-specific exclusive room types",
                floor.exclusiveRoomTypes.isNotEmpty(),
            )
            assertTrue(
                "Floor ${floor.floorIndex} must include atmospheric connective rooms",
                floor.rooms.values.any { it.isAmbientConnectiveRoom },
            )
        }

        // Expandable coordinate system beyond 20x20 and beyond 26 columns (A..Z, AA..AB)
        assertEquals("A", GridCoordinate.columnLabel(0))
        assertEquals("T", GridCoordinate.columnLabel(19))
        assertEquals("Z", GridCoordinate.columnLabel(25))
        assertEquals("AA", GridCoordinate.columnLabel(26))
        assertEquals("AB", GridCoordinate.columnLabel(27))
        val parsedBeyond26 = GridCoordinate.fromId("AA25")
        assertNotNull(parsedBeyond26)
        assertEquals(26, parsedBeyond26!!.col)
        assertEquals(24, parsedBeyond26.row)
        assertEquals("AA25", parsedBeyond26.id)
    }

    @Test
    fun criterion02_zeroEmptyChestOnlyRoomsAndOptionalBranchesDoNotObstructMainRoute() {
        val allRooms = MachineMoonBaseFloorCatalog.floors.flatMap { it.rooms.values }
        val chestOnlyRooms = allRooms.filter { it.category == GridRoomCategory.TREASURE }
        assertTrue(
            "Empty chest-only TREASURE rooms must be eliminated, found: ${chestOnlyRooms.map { it.id }}",
            chestOnlyRooms.isEmpty(),
        )

        val optionalBranches = allRooms.filter { it.isOptionalBranch }
        assertTrue("Optional branches must exist across the dungeon", optionalBranches.size >= 6)

        val miniBossRooms = allRooms.filter { it.isMiniBossRoom }
        assertTrue("Optional branches must contain substantial mini-boss encounters", miniBossRooms.size >= 3)
        miniBossRooms.forEach { mb ->
            assertTrue("Mini-boss room ${mb.id} must remain on an optional branch", mb.isOptionalBranch)
            assertNotNull("Mini-boss room ${mb.id} must have a real combat encounter", mb.mission)
            assertFalse("Mini-boss room ${mb.id} must not be a main-route floor exit", mb.isFloorExit)
        }

        // Architecture consistency check (deterministic, never randomized)
        val firstSnapshot = MachineMoonBaseFloorCatalog.floors.map { it.layoutFingerprint() }
        val secondSnapshot = MachineMoonBaseFloorCatalog.floors.map { it.layoutFingerprint() }
        assertEquals(firstSnapshot, secondSnapshot)
    }

    @Test
    fun criterion03_catalogAuditConfirmsBiDirectionalConnectionsAndCrossFloorLinks() {
        val audit = GridDungeonProgressionEngine.auditMachineMoonBaseCatalog()
        assertTrue(
            "Catalog audit must report zero structural errors, issues: ${audit.issues}",
            audit.isIntegrityValid,
        )
        assertEquals(6, audit.floorRoomCounts.size)
        assertEquals(6, audit.bossRooms)
        assertEquals(0, audit.emptyTreasureRooms)
        assertEquals(6, audit.distinctFloorLayoutCount)
        assertTrue("Must have multiple checkpoints across floors", audit.checkpointCount >= 18)
        assertEquals(
            "Every checkpoint must have a unique visualId",
            audit.checkpointCount,
            audit.uniqueCheckpointVisualIds,
        )
        assertTrue("Must include cross-floor connections", audit.crossFloorConnectionCount >= 6)
        val concealedCrossFloorCount = MachineMoonBaseFloorCatalog.floors
            .flatMap { it.crossFloorLinks() }
            .count { (_, link) -> link.isConcealed }
        assertTrue("Must include concealed cross-floor connections", concealedCrossFloorCount >= 2)
    }

    // --------------------------------------------------------------------------------------------
    // 4–6. Progressive Discovery, Anti-Teleportation Physical Adjacency, Exploration Presentation
    // --------------------------------------------------------------------------------------------

    @Test
    fun criterion04_physicalAdjacencyAndNoArbitraryTeleportation() {
        val floor1 = MachineMoonBaseFloorCatalog.floor1
        val startRoom = floor1.roomAt(floor1.entryCoordId)!!
        val adjacentDir = startRoom.connections.first()
        val adjacentRoom = floor1.roomAt(
            startRoom.coordinate.col + adjacentDir.dx,
            startRoom.coordinate.row + adjacentDir.dy,
        )!!
        assertEquals(
            adjacentDir,
            GridDungeonFoundationEngine.isPhysicallyAdjacentConnected(startRoom, adjacentRoom),
        )

        // Non-adjacent room cannot be moved to directly
        val farRoom = floor1.rooms.values.first { room ->
            room.id != startRoom.id &&
                GridDungeonFoundationEngine.isPhysicallyAdjacentConnected(startRoom, room) == null &&
                !room.hasCheckpoint
        }
        assertNull(GridDungeonFoundationEngine.isPhysicallyAdjacentConnected(startRoom, farRoom))

        // Arbitrary fast travel to a non-checkpoint room is strictly blocked
        val profile = freshProfile()
        val nonCpTravel = GridDungeonFoundationEngine.canFastTravelToCheckpoint(profile, farRoom.id, weekKey = weekA)
        assertTrue(nonCpTravel is GridDungeonProgressionEngine.FloorTransitionDecision.Blocked)
    }

    @Test
    fun criterion05_battlefieldExplorationPresentationReusesRangersInBattlePositions() {
        val floor1 = MachineMoonBaseFloorCatalog.floor1
        val startRoom = floor1.roomAt(floor1.entryCoordId)!!
        val profile = GridDungeonFoundationEngine.computePersistRangerHpMutation(
            profile = freshProfile(),
            rangerHpById = mapOf("mmpr_red" to 420, "mmpr_blue" to 0, "mmpr_pink" to 310),
            rangerMaxHpById = mapOf("mmpr_red" to 1000, "mmpr_blue" to 900, "mmpr_pink" to 800),
            weekKey = weekA,
        )

        val state = buildExplorationStageBattleState(
            room = startRoom,
            profile = profile,
            ownedRangers = emptyList(),
            weekKey = weekA,
        )

        assertEquals(3, state.allies.size)
        assertTrue("Exploration stage must have no active enemies", state.enemies.isEmpty())
        assertEquals(startRoom.backdropResId, state.customBackdropResId)
        assertEquals(420, state.allies.first { it.id == "mmpr_red" }.hp)
        assertEquals(0, state.allies.first { it.id == "mmpr_blue" }.hp)
        assertEquals(310, state.allies.first { it.id == "mmpr_pink" }.hp)
    }

    // --------------------------------------------------------------------------------------------
    // 7. Auto-Combat on Ordinary Combat Rooms vs Boss Room Exception
    // --------------------------------------------------------------------------------------------

    @Test
    fun criterion06_ordinaryCombatAutoStartsOnEntryWhileBossRoomsDoNot() {
        val profile = freshProfile()
        val floor1 = MachineMoonBaseFloorCatalog.floor1
        val ordinaryCombatRoom = floor1.rooms.values.first { it.isOrdinaryCombatRoom && !it.isMiniBossRoom }
        val bossRoom = floor1.rooms.values.first { it.isBossRoom }

        assertTrue(
            "Entering an uncleared ordinary combat room must start combat immediately",
            GridDungeonFoundationEngine.shouldAutoStartCombatOnRoomEntry(profile, ordinaryCombatRoom, weekA),
        )
        assertFalse(
            "Boss rooms must NOT auto-start combat on entry",
            GridDungeonFoundationEngine.shouldAutoStartCombatOnRoomEntry(profile, bossRoom, weekA),
        )

        // After defeating the ordinary combat room on the current floor visit, re-entering does not re-trigger
        val clearedProfile = profile.copy(
            gridDungeonWeeklyClearedRooms = profile.gridDungeonWeeklyClearedRooms +
                ("room:${ordinaryCombatRoom.id}" to weekA),
        )
        assertFalse(
            "Cleared ordinary combat room does not auto-trigger again during same floor visit",
            GridDungeonFoundationEngine.shouldAutoStartCombatOnRoomEntry(clearedProfile, ordinaryCombatRoom, weekA),
        )
    }

    // --------------------------------------------------------------------------------------------
    // 8–10. Distinct Checkpoints, Activation Before Map Marker/Fast Travel,
    //       All 10 Mandatory Checkpoint Recovery Rules & Persistent Ranger HP
    // --------------------------------------------------------------------------------------------

    @Test
    fun criterion07_allCheckpointsHaveStrictlyDistinctVisualDesignsAcrossRoutes() {
        val checkpointRooms = MachineMoonBaseFloorCatalog.floors.flatMap { it.checkpointRooms() }
        assertTrue("Should have checkpoints across all 6 floors", checkpointRooms.size >= 18)

        val defs = checkpointRooms.mapNotNull { it.checkpointDef }
        assertEquals(checkpointRooms.size, defs.size)

        // Zero visual duplication across the entire dungeon (even on the same floor)
        assertEquals(defs.size, defs.map { it.id }.toSet().size)
        assertEquals(defs.size, defs.map { it.visualId }.toSet().size)
        assertEquals(defs.size, defs.map { it.visualStyle }.toSet().size)
        assertEquals(defs.size, defs.map { it.title }.toSet().size)
        assertEquals(defs.size, defs.map { it.emblemGlyph }.toSet().size)

        // Checkpoints span main routes, optional branches, and secret routes
        val routeTypes = defs.map { it.routeType }.toSet()
        assertTrue(CheckpointRouteType.MAIN_ROUTE in routeTypes)
        assertTrue(CheckpointRouteType.OPTIONAL_BRANCH in routeTypes)
        assertTrue(CheckpointRouteType.SECRET_ROUTE in routeTypes)
    }

    @Test
    fun criterion08_checkpointActivationRequiredForMapAndFastTravelWithoutAutoRecovery() {
        val cpRoom = MachineMoonBaseFloorCatalog.floor1.checkpointRooms().first()
        val damagedProfile = GridDungeonFoundationEngine.computePersistRangerHpMutation(
            profile = freshProfile(),
            rangerHpById = mapOf("mmpr_red" to 300, "mmpr_blue" to 0),
            rangerMaxHpById = mapOf("mmpr_red" to 1000, "mmpr_blue" to 1000),
            weekKey = weekA,
        )

        // Before activation: not marked on map, fast travel blocked
        assertFalse(GridDungeonFoundationEngine.isCheckpointActivated(damagedProfile, cpRoom.id, weekA))
        assertTrue(
            GridDungeonFoundationEngine.canFastTravelToCheckpoint(damagedProfile, cpRoom.id, weekKey = weekA)
                is GridDungeonProgressionEngine.FloorTransitionDecision.Blocked,
        )

        // Activate checkpoint: marks map & enables fast travel, NEVER heals or consumes recovery
        val (activated, _) = GridDungeonFoundationEngine.computeCheckpointActivationMutation(
            profile = damagedProfile,
            roomId = cpRoom.id,
            weekKey = weekA,
        ).getOrThrow()

        assertTrue(GridDungeonFoundationEngine.isCheckpointActivated(activated, cpRoom.id, weekA))
        assertFalse(GridDungeonFoundationEngine.isCheckpointRecoveryConsumed(activated, cpRoom.id, weekA))
        assertEquals(300, GridDungeonFoundationEngine.getPersistedRangerHp(activated, "mmpr_red", 1000, weekA))
        assertEquals(0, GridDungeonFoundationEngine.getPersistedRangerHp(activated, "mmpr_blue", 1000, weekA))
        assertTrue(
            GridDungeonFoundationEngine.canFastTravelToCheckpoint(activated, cpRoom.id, weekKey = weekA)
                is GridDungeonProgressionEngine.FloorTransitionDecision.Allowed,
        )
    }

    @Test
    fun criterion09_mandatory30SecondRecoveryRulesCancelResetMathOnePerWeekAndFastTravelKept() {
        val cpRoom = MachineMoonBaseFloorCatalog.floor2.checkpointRooms().first()
        var profile = GridDungeonFoundationEngine.computePersistRangerHpMutation(
            profile = freshProfile(),
            rangerHpById = mapOf("mmpr_red" to 400, "mmpr_blue" to 900, "mmpr_pink" to 0),
            rangerMaxHpById = mapOf("mmpr_red" to 1000, "mmpr_blue" to 1000, "mmpr_pink" to 800),
            weekKey = weekA,
        )
        profile = GridDungeonFoundationEngine.computeCheckpointActivationMutation(
            profile = profile,
            roomId = cpRoom.id,
            weekKey = weekA,
        ).getOrThrow().first

        // Rule 1 & 3: Deliberate initiation starts 30-second countdown
        var session = GridDungeonFoundationEngine.initiateRecoverySession(
            profile = profile,
            roomId = cpRoom.id,
            weekKey = weekA,
        ).getOrThrow()
        assertEquals(CheckpointRecoveryPhase.IN_PROGRESS, session.phase)
        assertEquals(30, session.remainingSeconds)

        // Tick 12 seconds then leave room -> Rule 4 & 5: cancels and resets to 30s; does NOT resume
        repeat(12) { session = GridDungeonFoundationEngine.tickRecoverySession(session) }
        assertEquals(18, session.remainingSeconds)
        val cancelled = GridDungeonFoundationEngine.cancelRecoverySessionOnRoomExit(session)
        assertEquals(CheckpointRecoveryPhase.CANCELLED, cancelled.phase)
        assertEquals(30, cancelled.remainingSeconds)
        assertNull(cancelled.roomId)
        assertFalse(GridDungeonFoundationEngine.isCheckpointRecoveryConsumed(profile, cpRoom.id, weekA))

        // Rule 6: Deliberate fresh attempt starts again at full 30 seconds
        session = GridDungeonFoundationEngine.initiateRecoverySession(
            profile = profile,
            roomId = cpRoom.id,
            weekKey = weekA,
        ).getOrThrow()
        assertEquals(30, session.remainingSeconds)
        repeat(29) { session = GridDungeonFoundationEngine.tickRecoverySession(session) }
        assertEquals(CheckpointRecoveryPhase.IN_PROGRESS, session.phase)
        assertEquals(1, session.remainingSeconds)
        session = GridDungeonFoundationEngine.tickRecoverySession(session)
        assertEquals(CheckpointRecoveryPhase.COMPLETED, session.phase)
        assertEquals(0, session.remainingSeconds)

        // Rules 7 & 8: Living Rangers +25% max HP (clamped to maxHp); defeated revive at 50% max HP
        val (recovered, newHpMap) = GridDungeonFoundationEngine.computeCheckpointRecoveryCompletionMutation(
            profile = profile,
            roomId = cpRoom.id,
            squadMaxHpByRangerId = mapOf("mmpr_red" to 1000, "mmpr_blue" to 1000, "mmpr_pink" to 800),
            weekKey = weekA,
        ).getOrThrow()

        assertEquals(650, newHpMap["mmpr_red"]) // 400 + 25% of 1000
        assertEquals(1000, newHpMap["mmpr_blue"]) // 900 + 250 clamped to 1000
        assertEquals(400, newHpMap["mmpr_pink"]) // 0 -> revived at 50% of 800
        assertEquals(650, GridDungeonFoundationEngine.getPersistedRangerHp(recovered, "mmpr_red", 1000, weekA))
        assertEquals(400, GridDungeonFoundationEngine.getPersistedRangerHp(recovered, "mmpr_pink", 800, weekA))

        // Rule 9: One shared recovery per checkpoint per weekly run
        assertTrue(GridDungeonFoundationEngine.isCheckpointRecoveryConsumed(recovered, cpRoom.id, weekA))
        assertTrue(
            GridDungeonFoundationEngine.canInitiateCheckpointRecovery(recovered, cpRoom.id, weekKey = weekA).isFailure,
        )

        // Rule 10: Fast travel remains available even after recovery has been consumed
        assertTrue(
            GridDungeonFoundationEngine.canFastTravelToCheckpoint(recovered, cpRoom.id, weekKey = weekA)
                is GridDungeonProgressionEngine.FloorTransitionDecision.Allowed,
        )
    }

    // --------------------------------------------------------------------------------------------
    // 11–14. Floor-Change Ordinary Combat Reset, Boss Persistence, Environmental State Persistence,
    //        Cross-Floor Connections, and Weekly Dungeon Reset vs Permanent Journal Preservation
    // --------------------------------------------------------------------------------------------

    @Test
    fun criterion10_floorChangeResetsAllOrdinaryCombatOnDepartedFloorButPreservesBossesAndEnvState() {
        val floor1 = MachineMoonBaseFloorCatalog.floor1
        val floor2 = MachineMoonBaseFloorCatalog.floor2
        val f1OrdinaryRooms = floor1.rooms.values.filter { it.isOrdinaryCombatRoom && !it.isMiniBossRoom }
        assertTrue(f1OrdinaryRooms.size >= 2)
        val f1Boss = floor1.primaryBossDef!!
        val f1BossRoom = floor1.rooms.values.first { it.isBossRoom }
        val f2Cp = floor2.checkpointRooms().first()

        var profile = freshProfile()
        // Activate Floor 2 checkpoint, defeat Floor 1 ordinary rooms + Floor 1 boss, persist Ranger damage
        profile = GridDungeonFoundationEngine.computeCheckpointActivationMutation(profile, f2Cp.id, weekKey = weekA)
            .getOrThrow().first
        profile = GridDungeonFoundationEngine.computePersistRangerHpMutation(
            profile = profile,
            rangerHpById = mapOf("mmpr_red" to 510),
            rangerMaxHpById = mapOf("mmpr_red" to 1000),
            weekKey = weekA,
        )
        // Record environmental states (mechanism activated, machinery destroyed, repaired, door opened)
        val f1SampleRoom = floor1.rooms.values.first()
        profile = GridDungeonFoundationEngine.recordRoomEnvironmentStateMutation(
            profile, f1SampleRoom.id, DungeonRoomStateChangeKind.MECHANISM_ACTIVATED, "switch_alpha", weekKey = weekA,
        ).getOrThrow()
        profile = GridDungeonFoundationEngine.recordRoomEnvironmentStateMutation(
            profile, f1SampleRoom.id, DungeonRoomStateChangeKind.MACHINERY_DESTROYED, "turret_01", weekKey = weekA,
        ).getOrThrow()
        profile = GridDungeonFoundationEngine.recordRoomEnvironmentStateMutation(
            profile, f1SampleRoom.id, DungeonRoomStateChangeKind.MACHINERY_REPAIRED, "conduit_02", weekKey = weekA,
        ).getOrThrow()
        profile = GridDungeonFoundationEngine.recordRoomEnvironmentStateMutation(
            profile, f1SampleRoom.id, DungeonRoomStateChangeKind.DOOR_OPENED, "bulkhead_east", weekKey = weekA,
        ).getOrThrow()

        // Mark all Floor 1 ordinary combat rooms and the Floor 1 boss cleared
        val clearedMap = profile.gridDungeonWeeklyClearedRooms.toMutableMap()
        f1OrdinaryRooms.forEach { r ->
            clearedMap["room:${r.id}"] = weekA
            clearedMap["combat:${r.id}"] = weekA
        }
        clearedMap["boss:${f1Boss.id}"] = weekA
        clearedMap["room:${f1BossRoom.id}"] = weekA
        profile = profile.copy(gridDungeonWeeklyClearedRooms = clearedMap)

        // Confirm ordinary rooms are cleared before leaving Floor 1
        f1OrdinaryRooms.forEach { r ->
            assertFalse(GridDungeonFoundationEngine.shouldAutoStartCombatOnRoomEntry(profile, r, weekA))
        }

        // Fast travel from Floor 1 -> Floor 2 checkpoint
        val (afterTravel, dest) = GridDungeonFoundationEngine.computeCheckpointFastTravelMutation(
            profile = profile,
            fromFloor = 1,
            targetRoomId = f2Cp.id,
            weekKey = weekA,
        ).getOrThrow()
        assertEquals(f2Cp.id, dest.id)

        // ALL ordinary combat encounters on departed Floor 1 reset together!
        f1OrdinaryRooms.forEach { r ->
            assertTrue(
                "Ordinary combat room ${r.id} on departed Floor 1 must reset on floor change",
                GridDungeonFoundationEngine.shouldAutoStartCombatOnRoomEntry(afterTravel, r, weekA),
            )
        }

        // Defeated boss encounter does NOT reset when changing floors
        assertTrue(GridDungeonProgressionEngine.isFloorBossClearedThisWeek(afterTravel, 1, weekA))

        // Persistent Ranger HP does NOT reset on floor change
        assertEquals(510, GridDungeonFoundationEngine.getPersistedRangerHp(afterTravel, "mmpr_red", 1000, weekA))

        // Environmental states remain persisted within the same weekly run
        assertTrue(
            GridDungeonFoundationEngine.isRoomEnvironmentStateActive(
                afterTravel, f1SampleRoom.id, DungeonRoomStateChangeKind.MECHANISM_ACTIVATED, "switch_alpha", weekA,
            ),
        )
        assertTrue(
            GridDungeonFoundationEngine.isRoomEnvironmentStateActive(
                afterTravel, f1SampleRoom.id, DungeonRoomStateChangeKind.MACHINERY_DESTROYED, "turret_01", weekA,
            ),
        )
        assertTrue(
            GridDungeonFoundationEngine.isRoomEnvironmentStateActive(
                afterTravel, f1SampleRoom.id, DungeonRoomStateChangeKind.MACHINERY_REPAIRED, "conduit_02", weekA,
            ),
        )
        assertTrue(
            GridDungeonFoundationEngine.isRoomEnvironmentStateActive(
                afterTravel, f1SampleRoom.id, DungeonRoomStateChangeKind.DOOR_OPENED, "bulkhead_east", weekA,
            ),
        )
    }

    @Test
    fun criterion11_concealedCrossFloorConnectionRequiresDiscoveryAndResetsDepartedFloorCombat() {
        val concealedPair = MachineMoonBaseFloorCatalog.floors
            .flatMap { it.crossFloorLinks() }
            .first { (_, link) -> link.isConcealed && !link.requiresFloorBossCleared && link.requiredKeyItemId == null }
        val (sourceRoom, link) = concealedPair
        val sourceFloor = MachineMoonBaseFloorCatalog.getFloor(sourceRoom.floorIndex)
        val ordinaryRoom = sourceFloor.rooms.values.first { it.isOrdinaryCombatRoom && !it.isMiniBossRoom }

        val profile = freshProfile().copy(
            gridDungeonWeeklyClearedRooms = mapOf("room:${ordinaryRoom.id}" to weekA),
        )

        // Concealed before discovery
        assertFalse(GridDungeonFoundationEngine.isCrossFloorConnectionDiscovered(profile, link, weekA))
        assertTrue(
            GridDungeonFoundationEngine.computeCrossFloorTraversalMutation(
                profile, sourceRoom.floorIndex, link.id, weekKey = weekA,
            ).isFailure,
        )

        // Discover concealed passage -> recorded in weekly state & permanent journal
        val (discovered, _) = GridDungeonFoundationEngine.computeCrossFloorDiscoveryMutation(
            profile, link.id, weekKey = weekA,
        ).getOrThrow()
        assertTrue(GridDungeonFoundationEngine.isCrossFloorConnectionDiscovered(discovered, link, weekA))
        assertTrue(
            "${GridDungeonFoundationEngine.JOURNAL_PREFIX_CROSS_FLOOR}${link.id}" in discovered.gridDungeonJournalEntries,
        )

        // Traverse passage -> moves to target floor and resets departed floor's ordinary combat
        val (traversed, targetRoom) = GridDungeonFoundationEngine.computeCrossFloorTraversalMutation(
            discovered, sourceRoom.floorIndex, link.id, weekKey = weekA,
        ).getOrThrow()
        assertEquals(link.targetFloorIndex, targetRoom.floorIndex)
        assertEquals(link.targetCoordId, targetRoom.coordLabel)
        assertTrue(GridDungeonFoundationEngine.shouldAutoStartCombatOnRoomEntry(traversed, ordinaryRoom, weekA))
    }

    @Test
    fun criterion12_weeklyResetRestoresTemporaryStateWhilePreservingPermanentJournalAndDiscoveries() {
        val cpRoom = MachineMoonBaseFloorCatalog.floor1.checkpointRooms().first()
        var profile = freshProfile(weekA).copy(
            gridDungeonExploredRooms = listOf(cpRoom.id, "M1_A1"),
            gridDungeonSolvedPuzzles = listOf("puz_f1_valves"),
            gridDungeonDiscoveredSecrets = listOf("M1_B3"),
            gridDungeonDiscoveredPuzzles = listOf("puz_f1_valves"),
            gridDungeonPermanentItems = listOf("ditem_weekly_imperial_keycard"),
            gridDungeonWeeklyItems = listOf("ditem_foundry_wrench"),
        )
        profile = GridDungeonFoundationEngine.computeCheckpointActivationMutation(profile, cpRoom.id, weekKey = weekA)
            .getOrThrow().first
        profile = GridDungeonFoundationEngine.recordRoomEnvironmentStateMutation(
            profile, cpRoom.id, DungeonRoomStateChangeKind.MACHINERY_DESTROYED, "turret_x", weekKey = weekA,
        ).getOrThrow()
        profile = GridDungeonFoundationEngine.computePersistRangerHpMutation(
            profile, mapOf("mmpr_red" to 120), mapOf("mmpr_red" to 1000), weekKey = weekA,
        )

        // Advance to next ISO week
        val afterWeeklyReset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekB)

        // Temporary weekly state restored to initial state
        assertEquals(weekB, afterWeeklyReset.gridDungeonWeekKey)
        assertTrue(afterWeeklyReset.gridDungeonExploredRooms.isEmpty())
        assertTrue(afterWeeklyReset.gridDungeonSolvedPuzzles.isEmpty())
        assertTrue(afterWeeklyReset.gridDungeonWeeklyItems.isEmpty())
        assertTrue(afterWeeklyReset.gridDungeonWeeklyClearedRooms.isEmpty())
        assertFalse(GridDungeonFoundationEngine.isCheckpointActivated(afterWeeklyReset, cpRoom.id, weekB))
        assertFalse(
            GridDungeonFoundationEngine.isRoomEnvironmentStateActive(
                afterWeeklyReset, cpRoom.id, DungeonRoomStateChangeKind.MACHINERY_DESTROYED, "turret_x", weekB,
            ),
        )
        assertEquals(1000, GridDungeonFoundationEngine.getPersistedRangerHp(afterWeeklyReset, "mmpr_red", 1000, weekB))

        // Permanent discoveries and Dungeon Journal records preserved
        assertTrue("M1_B3" in afterWeeklyReset.gridDungeonDiscoveredSecrets)
        assertTrue("puz_f1_valves" in afterWeeklyReset.gridDungeonDiscoveredPuzzles)
        assertTrue("ditem_weekly_imperial_keycard" in afterWeeklyReset.gridDungeonPermanentItems)
        assertTrue(afterWeeklyReset.gridDungeonJournalEntries.isNotEmpty())
        assertTrue(
            afterWeeklyReset.gridDungeonJournalEntries.any {
                it.startsWith(GridDungeonFoundationEngine.JOURNAL_PREFIX_CHECKPOINT)
            },
        )
    }

    // --------------------------------------------------------------------------------------------
    // 15–16. Difficulty System Preserved & OfflineGameRepository End-to-End Integration
    // --------------------------------------------------------------------------------------------

    @Test
    fun criterion13_normalAndChallengeDifficultySystemPreservedExactly() {
        val modes = GridDungeonMode.entries
        assertEquals(listOf(GridDungeonMode.NORMAL, GridDungeonMode.CHALLENGE), modes)
        assertEquals("Normal Difficulty", GridDungeonMode.NORMAL.label)
        assertEquals("Challenge Mode (15,000+ PR)", GridDungeonMode.CHALLENGE.label)
        assertEquals(15_000, GridDungeonChallengeCatalog.CHALLENGE_BASE_POWER_RATING)
        assertEquals(3, GridDungeonChallengeCatalog.MAX_SELECTABLE_MODIFIERS)
    }

    @Test
    fun criterion14_offlineRepositoryPersistsFoundationActionsEndToEnd() = runBlocking {
        val repo = OfflineGameRepository(InMemoryOfflineStorage())
        repo.ensurePlayerInitialized().getOrThrow()
        val floor1Cp = MachineMoonBaseFloorCatalog.floor1.checkpointRooms().first()
        val floor2Cp = MachineMoonBaseFloorCatalog.floor2.checkpointRooms().first()

        suspend fun currentProfile(): PlayerProfile = repo.observeProfile(OfflineGameRepository.OFFLINE_USER_ID).first()!!

        // 1. Persist damaged & downed Ranger HP
        repo.persistGridDungeonRangerHp(
            profile = currentProfile(),
            rangerHpById = mapOf("mmpr_red" to 350, "mmpr_blue" to 0),
            rangerMaxHpById = mapOf("mmpr_red" to 1000, "mmpr_blue" to 800),
            weekKey = weekA,
        ).getOrThrow()

        // 2. Activate Floor 1 & Floor 2 checkpoints
        repo.activateGridDungeonCheckpoint(currentProfile(), floor1Cp.id, weekKey = weekA).getOrThrow()
        repo.activateGridDungeonCheckpoint(currentProfile(), floor2Cp.id, weekKey = weekA).getOrThrow()

        // 3. Record room environmental change
        repo.recordGridDungeonRoomEnvironmentChange(
            profile = currentProfile(),
            roomId = floor1Cp.id,
            kind = DungeonRoomStateChangeKind.DOOR_OPENED,
            objectId = "north_blast_door",
            weekKey = weekA,
        ).getOrThrow()

        // 4. Complete 30s checkpoint recovery on Floor 1 checkpoint
        val recoveredHp = repo.completeGridDungeonCheckpointRecovery(
            profile = currentProfile(),
            roomId = floor1Cp.id,
            squadMaxHpByRangerId = mapOf("mmpr_red" to 1000, "mmpr_blue" to 800),
            weekKey = weekA,
        ).getOrThrow()
        assertEquals(600, recoveredHp["mmpr_red"])
        assertEquals(400, recoveredHp["mmpr_blue"])

        // 5. Fast travel from Floor 1 to Floor 2 checkpoint (and back to Floor 1 even after recovery consumed!)
        val dest2 = repo.fastTravelGridDungeonCheckpoint(
            profile = currentProfile(),
            fromFloor = 1,
            targetRoomId = floor2Cp.id,
            weekKey = weekA,
        ).getOrThrow()
        assertEquals(floor2Cp.id, dest2.id)

        val dest1 = repo.fastTravelGridDungeonCheckpoint(
            profile = currentProfile(),
            fromFloor = 2,
            targetRoomId = floor1Cp.id,
            weekKey = weekA,
        ).getOrThrow()
        assertEquals(floor1Cp.id, dest1.id)

        // Verify persisted state on the observed profile
        val finalProfile = currentProfile()
        assertTrue(GridDungeonFoundationEngine.isCheckpointActivated(finalProfile, floor1Cp.id, weekA))
        assertTrue(GridDungeonFoundationEngine.isCheckpointActivated(finalProfile, floor2Cp.id, weekA))
        assertTrue(GridDungeonFoundationEngine.isCheckpointRecoveryConsumed(finalProfile, floor1Cp.id, weekA))
        assertEquals(600, GridDungeonFoundationEngine.getPersistedRangerHp(finalProfile, "mmpr_red", 1000, weekA))
        assertEquals(400, GridDungeonFoundationEngine.getPersistedRangerHp(finalProfile, "mmpr_blue", 800, weekA))
        assertTrue(
            GridDungeonFoundationEngine.isRoomEnvironmentStateActive(
                finalProfile, floor1Cp.id, DungeonRoomStateChangeKind.DOOR_OPENED, "north_blast_door", weekA,
            ),
        )
    }
}
