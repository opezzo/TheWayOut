package com.example.model

/**
 * Pure Kotlin deterministic state machines & validators for the 5 Machine Moon Base
 * interactive puzzles across Normal and Challenge modes.
 *
 * Validation references [GridPuzzleDef.solutionCode] deterministically without ever exposing
 * raw solution strings to the UI.
 */
object GridDungeonPuzzleEngine {

    const val EFFECT_F1_HEAT_REDUCED = "puzzle_effect:f1_heat_reduced"
    const val EFFECT_F2_AUX_RELAY = "puzzle_effect:f2_aux_relay"
    const val EFFECT_F3_MARKED_DISABLED = "puzzle_effect:f3_marked_disabled"
    const val EFFECT_F4_HAZARD_WEAKENED = "puzzle_effect:f4_hazard_weakened"
    const val EFFECT_F4_SECRET_CLUE = "puzzle_effect:f4_m4c4_clue"
    const val EFFECT_F4_M4C4_CLUE = EFFECT_F4_SECRET_CLUE

    const val PUZZLE_EFFECT_F1_STEAM_VENTED = EFFECT_F1_HEAT_REDUCED
    const val PUZZLE_EFFECT_F1_M1C2_NO_INITIAL_HEAT = EFFECT_F1_HEAT_REDUCED
    const val PUZZLE_EFFECT_F2_BOSS_DOOR_POWERED = "puzzle_effect:f2_boss_door_powered"
    const val PUZZLE_EFFECT_F2_AUX_RELAY_SHIELD_WEAKEN = EFFECT_F2_AUX_RELAY
    const val PUZZLE_EFFECT_F2_AUX_SHIELD_WEAKEN = EFFECT_F2_AUX_RELAY
    const val PUZZLE_EFFECT_F3_AMBUSH_DISABLED = EFFECT_F3_MARKED_DISABLED
    const val PUZZLE_EFFECT_F4_M4C2_HAZARD_WEAKENED = EFFECT_F4_HAZARD_WEAKENED
    const val PUZZLE_EFFECT_F5_M5C2_UNLOCKED = "puzzle_effect:f5_m5c2_unlocked"

    data class PuzzleEvaluationResult(
        val isPrimarySolved: Boolean,
        val isOptionalCompleted: Boolean = false,
        val unlockedSecretRoomId: String? = null,
        val grantedEffectKeys: Set<String> = emptySet(),
        val challengeSteamDamagePct: Int = 0,
        val feedbackMessage: String = "",
    ) {
        val isSolved: Boolean get() = isPrimarySolved
        val solved: Boolean get() = isPrimarySolved
        val isOptionalBonusAchieved: Boolean get() = isOptionalCompleted
        val bonusAchieved: Boolean get() = isOptionalCompleted
        val effectKeys: Set<String> get() = grantedEffectKeys
        val bonusDescription: String get() = feedbackMessage
    }

    // ========================================================================================
    // F1 (M1_C1 / puz_f1_valves): STEAM VALVES + PRESSURE GAUGE + PULL LEVER
    // ========================================================================================

    enum class ValveState(val label: String) {
        OPEN("OPEN"),
        CLOSED("CLOSED");

        fun toggled(): ValveState = if (this == OPEN) CLOSED else OPEN
    }

    data class SteamValvesState(
        val leftValve: ValveState = ValveState.CLOSED,
        val centerValve: ValveState = ValveState.OPEN,
        val rightValve: ValveState = ValveState.CLOSED,
        val regulatorOffsetPsi: Int = 0,
        val isChallengeMode: Boolean = false,
        val challengeDriftPsi: Int = if (isChallengeMode) 15 else 0,
        val toggleCount: Int = 0,
        val failedLeverAttempts: Int = 0,
    ) {
        val baseValvePsi: Int
            get() {
                var psi = 0
                if (leftValve == ValveState.OPEN) psi += 35
                if (centerValve == ValveState.OPEN) psi += 45
                if (rightValve == ValveState.OPEN) psi += 25
                return psi
            }

        val currentPsi: Int
            get() = (baseValvePsi + regulatorOffsetPsi + challengeDriftPsi).coerceIn(0, 120)

        val isSafePressureWindow: Boolean
            get() = currentPsi == 60

        fun encodedState(): String =
            "VALVES:${leftValve.name},${centerValve.name},${rightValve.name}@$currentPsi"
    }

    fun initialSteamValvesState(isChallengeMode: Boolean): SteamValvesState =
        SteamValvesState(
            leftValve = ValveState.CLOSED,
            centerValve = ValveState.OPEN,
            rightValve = ValveState.CLOSED,
            regulatorOffsetPsi = 0,
            isChallengeMode = isChallengeMode,
            challengeDriftPsi = if (isChallengeMode) 15 else 0,
        )

    fun toggleSteamValve(state: SteamValvesState, valveIndex: Int): SteamValvesState {
        val nextCount = state.toggleCount + 1
        // In Challenge Mode, the pressure gauge drifts each toggle (+10/-15/+5 pattern) requiring regulator trim.
        val nextDrift = if (state.isChallengeMode) {
            when (nextCount % 3) {
                0 -> 10
                1 -> -10
                else -> 15
            }
        } else {
            0
        }
        return when (valveIndex) {
            0 -> state.copy(leftValve = state.leftValve.toggled(), toggleCount = nextCount, challengeDriftPsi = nextDrift)
            1 -> state.copy(centerValve = state.centerValve.toggled(), toggleCount = nextCount, challengeDriftPsi = nextDrift)
            2 -> state.copy(rightValve = state.rightValve.toggled(), toggleCount = nextCount, challengeDriftPsi = nextDrift)
            else -> state
        }
    }

    fun adjustSteamRegulator(state: SteamValvesState, deltaPsi: Int): SteamValvesState =
        state.copy(regulatorOffsetPsi = (state.regulatorOffsetPsi + deltaPsi).coerceIn(-30, 30))

    fun evaluateSteamValves(
        puzzle: GridPuzzleDef,
        state: SteamValvesState,
    ): Pair<SteamValvesState, PuzzleEvaluationResult> {
        val expectedCode = puzzle.solutionCode.ifBlank { "VALVES:OPEN,CLOSED,OPEN@60" }
        val encoded = state.encodedState()
        if (encoded == expectedCode) {
            return state to PuzzleEvaluationResult(
                isPrimarySolved = true,
                isOptionalCompleted = true,
                grantedEffectKeys = setOf(EFFECT_F1_HEAT_REDUCED),
                challengeSteamDamagePct = 0,
                feedbackMessage = "Pressure stabilized at 60 PSI (OPEN • CLOSED • OPEN)! Foundry Valve Wrench unlocked & Smelting Vat [C2] heat stacks reduced by 1.",
            )
        }
        val nextFailed = state.failedLeverAttempts + 1
        val steamDamagePct = if (state.isChallengeMode) 10 else 0
        val resetDrift = if (state.isChallengeMode) -15 else 0
        val nextState = state.copy(
            failedLeverAttempts = nextFailed,
            challengeDriftPsi = resetDrift,
        )
        val msg = if (state.isChallengeMode) {
            "PRESSURE BLOWBACK (${state.currentPsi} PSI)! Challenge steam burst inflicts 10% hazard penalty and shifts gauge drift. Set Left=OPEN, Center=CLOSED, Right=OPEN and trim gauge to 60 PSI."
        } else {
            "Manifold pressure mismatch (${state.currentPsi} PSI). Open Left & Right valves, close Center valve, and stabilize at 60 PSI before pulling the release lever."
        }
        return nextState to PuzzleEvaluationResult(
            isPrimarySolved = false,
            challengeSteamDamagePct = steamDamagePct,
            feedbackMessage = msg,
        )
    }

    // ========================================================================================
    // F2 (M2_B2 / puz_f2_power): 3x3 POWER ROUTING CIRCUIT BOARD
    // ========================================================================================

    enum class CircuitDir(val dc: Int, val dr: Int) {
        NORTH(0, -1),
        EAST(1, 0),
        SOUTH(0, 1),
        WEST(-1, 0);

        val opposite: CircuitDir
            get() = when (this) {
                NORTH -> SOUTH
                SOUTH -> NORTH
                EAST -> WEST
                WEST -> EAST
            }
    }

    enum class CircuitTileKind {
        SOURCE,
        GROUND,
        OVERLOAD,
        AUX_RELAY,
        BLOCKED,
        STRAIGHT,
        ELBOW,
        TEE,
    }

    data class CircuitTile(
        val index: Int,
        val col: Int,
        val row: Int,
        val kind: CircuitTileKind,
        val rotationDeg: Int = 0, // 0, 90, 180, 270
        val rotatable: Boolean = true,
    ) {
        fun ports(): Set<CircuitDir> = when (kind) {
            CircuitTileKind.SOURCE -> setOf(CircuitDir.EAST, CircuitDir.SOUTH)
            CircuitTileKind.GROUND -> setOf(CircuitDir.NORTH, CircuitDir.WEST)
            CircuitTileKind.OVERLOAD -> setOf(CircuitDir.WEST, CircuitDir.SOUTH)
            CircuitTileKind.AUX_RELAY -> setOf(CircuitDir.NORTH, CircuitDir.EAST)
            CircuitTileKind.BLOCKED -> emptySet()
            CircuitTileKind.STRAIGHT -> if (rotationDeg % 180 == 0) {
                setOf(CircuitDir.NORTH, CircuitDir.SOUTH)
            } else {
                setOf(CircuitDir.EAST, CircuitDir.WEST)
            }
            CircuitTileKind.ELBOW -> when ((rotationDeg % 360 + 360) % 360) {
                0 -> setOf(CircuitDir.NORTH, CircuitDir.EAST)
                90 -> setOf(CircuitDir.EAST, CircuitDir.SOUTH)
                180 -> setOf(CircuitDir.SOUTH, CircuitDir.WEST)
                else -> setOf(CircuitDir.WEST, CircuitDir.NORTH)
            }
            CircuitTileKind.TEE -> when ((rotationDeg % 360 + 360) % 360) {
                0 -> setOf(CircuitDir.NORTH, CircuitDir.EAST, CircuitDir.WEST)
                90 -> setOf(CircuitDir.NORTH, CircuitDir.EAST, CircuitDir.SOUTH)
                180 -> setOf(CircuitDir.EAST, CircuitDir.SOUTH, CircuitDir.WEST)
                else -> setOf(CircuitDir.NORTH, CircuitDir.SOUTH, CircuitDir.WEST)
            }
        }
    }

    data class PowerRoutingTrace(
        val energizedIndices: Set<Int>,
        val reachesGround: Boolean,
        val hitsOverload: Boolean,
        val reachesAuxRelay: Boolean,
    )

    data class PowerRoutingState(
        val tiles: List<CircuitTile>,
        val isChallengeMode: Boolean = false,
        val overloadCount: Int = 0,
        val moveCount: Int = 0,
    ) {
        fun trace(): PowerRoutingTrace {
            val byCoord = tiles.associateBy { it.col to it.row }
            val start = byCoord[0 to 0] ?: return PowerRoutingTrace(emptySet(), false, false, false)
            val visited = mutableSetOf<Int>()
            val queue = ArrayDeque<CircuitTile>()
            visited += start.index
            queue.add(start)

            while (queue.isNotEmpty()) {
                val cur = queue.removeFirst()
                val curPorts = cur.ports()
                for (dir in curPorts) {
                    val neighbor = byCoord[(cur.col + dir.dc) to (cur.row + dir.dr)] ?: continue
                    if (dir.opposite in neighbor.ports() && neighbor.index !in visited) {
                        visited += neighbor.index
                        queue.add(neighbor)
                    }
                }
            }

            val groundTile = tiles.find { it.kind == CircuitTileKind.GROUND }
            val overloadTile = tiles.find { it.kind == CircuitTileKind.OVERLOAD }
            val auxTile = tiles.find { it.kind == CircuitTileKind.AUX_RELAY }
            return PowerRoutingTrace(
                energizedIndices = visited,
                reachesGround = groundTile != null && groundTile.index in visited,
                hitsOverload = overloadTile != null && overloadTile.index in visited,
                reachesAuxRelay = auxTile != null && auxTile.index in visited,
            )
        }
    }

    fun initialPowerRoutingState(isChallengeMode: Boolean): PowerRoutingState {
        // 3x3 grid:
        // (0,0) SOURCE | (1,0) TEE (rotatable) | (2,0) OVERLOAD
        // (0,1) STRAIGHT (rotatable) | (1,1) ELBOW (rotatable) | (2,1) ELBOW (rotatable)
        // (0,2) AUX_RELAY | (1,2) STRAIGHT or BLOCKED in Challenge | (2,2) GROUND
        val tiles = listOf(
            CircuitTile(0, 0, 0, CircuitTileKind.SOURCE, rotationDeg = 0, rotatable = false),
            CircuitTile(1, 1, 0, CircuitTileKind.TEE, rotationDeg = if (isChallengeMode) 0 else 90, rotatable = true),
            CircuitTile(2, 2, 0, CircuitTileKind.OVERLOAD, rotationDeg = 0, rotatable = false),
            CircuitTile(3, 0, 1, CircuitTileKind.STRAIGHT, rotationDeg = 90, rotatable = true),
            CircuitTile(4, 1, 1, CircuitTileKind.ELBOW, rotationDeg = 180, rotatable = true),
            CircuitTile(5, 2, 1, CircuitTileKind.ELBOW, rotationDeg = if (isChallengeMode) 0 else 90, rotatable = true),
            CircuitTile(6, 0, 2, CircuitTileKind.AUX_RELAY, rotationDeg = 0, rotatable = false),
            if (isChallengeMode) {
                CircuitTile(7, 1, 2, CircuitTileKind.BLOCKED, rotationDeg = 0, rotatable = false)
            } else {
                CircuitTile(7, 1, 2, CircuitTileKind.STRAIGHT, rotationDeg = 0, rotatable = true)
            },
            CircuitTile(8, 2, 2, CircuitTileKind.GROUND, rotationDeg = 0, rotatable = false),
        )
        return PowerRoutingState(tiles = tiles, isChallengeMode = isChallengeMode)
    }

    fun rotatePowerTile(state: PowerRoutingState, tileIndex: Int): PowerRoutingState {
        val target = state.tiles.getOrNull(tileIndex) ?: return state
        if (!target.rotatable) return state
        val updatedTiles = state.tiles.map { t ->
            if (t.index == tileIndex) {
                t.copy(rotationDeg = (t.rotationDeg + 90) % 360)
            } else {
                t
            }
        }
        return state.copy(
            tiles = updatedTiles,
            moveCount = state.moveCount + 1,
        )
    }

    fun evaluatePowerRouting(
        puzzle: GridPuzzleDef,
        state: PowerRoutingState,
    ): Pair<PowerRoutingState, PuzzleEvaluationResult> {
        val expectedCode = puzzle.solutionCode.ifBlank { "POWER:SRC->GROUND|AUX" }
        val primaryPrefix = expectedCode.substringBefore("|")
        val trace = state.trace()

        if (trace.hitsOverload) {
            // In Challenge Mode, triggering an Overload Node scrambles adjacent rotatable conduit tiles!
            val nextState = if (state.isChallengeMode) {
                val scrambled = state.tiles.map { t ->
                    if (t.rotatable && (t.index == 1 || t.index == 4 || t.index == 5)) {
                        t.copy(rotationDeg = (t.rotationDeg + 90) % 360)
                    } else {
                        t
                    }
                }
                state.copy(tiles = scrambled, overloadCount = state.overloadCount + 1)
            } else {
                state.copy(overloadCount = state.overloadCount + 1)
            }
            val msg = if (state.isChallengeMode) {
                "OVERLOAD SHORT-CIRCUIT! Energizing the red Overload Node [2,0] scrambled adjacent Challenge conduits. Rotate [1,0] away from East!"
            } else {
                "Circuit shorted into Overload Node [2,0]! Rotate the top-center T-junction so current bypasses [2,0] and flows toward Ground [2,2]."
            }
            return nextState to PuzzleEvaluationResult(
                isPrimarySolved = false,
                feedbackMessage = msg,
            )
        }

        val currentPrimaryCode = if (trace.reachesGround && !trace.hitsOverload) "POWER:SRC->GROUND" else "POWER:INCOMPLETE"
        if (currentPrimaryCode == primaryPrefix) {
            val optionalAux = trace.reachesAuxRelay
            val effects = if (optionalAux) setOf(EFFECT_F2_AUX_RELAY) else emptySet()
            val msg = if (optionalAux) {
                "Primary Ground bus & Auxiliary Relay [0,2] energized! Cog Relay Fuse unlocked + 30% enemy shield/DEF reduction active in Sector 2."
            } else {
                "Primary Ground bus [2,2] energized! Cog Relay Fuse unlocked for Sector 2."
            }
            return state to PuzzleEvaluationResult(
                isPrimarySolved = true,
                isOptionalCompleted = optionalAux,
                grantedEffectKeys = effects,
                feedbackMessage = msg,
            )
        }

        return state to PuzzleEvaluationResult(
            isPrimarySolved = false,
            feedbackMessage = "Current has not reached Ground Node [2,2]. Rotate the conduit tiles to form a continuous path from Source [0,0] to Ground [2,2].",
        )
    }

    // ========================================================================================
    // F3 (M3_B2 / puz_f3_targeting): 4x4 OPTICAL TARGETING MIRROR GRID
    // ========================================================================================

    enum class MirrorOrientation(val label: String) {
        OFF("OFF"),
        DEG_45("45° /"),
        DEG_90("90° +"),
        DEG_135("135° \\");

        fun next(): MirrorOrientation = when (this) {
            OFF -> DEG_45
            DEG_45 -> DEG_90
            DEG_90 -> DEG_135
            DEG_135 -> OFF
        }

        /**
         * Given an incoming beam traveling in [inDir], returns outgoing beam direction(s).
         */
        fun reflect(inDir: CircuitDir, isSplitter: Boolean): List<CircuitDir> {
            return when (this) {
                OFF -> listOf(inDir) // passes straight through when mirror is folded flat
                DEG_45 -> {
                    // '/' mirror: EAST <-> NORTH, WEST <-> SOUTH
                    val primary = when (inDir) {
                        CircuitDir.EAST -> CircuitDir.NORTH
                        CircuitDir.NORTH -> CircuitDir.EAST
                        CircuitDir.WEST -> CircuitDir.SOUTH
                        CircuitDir.SOUTH -> CircuitDir.WEST
                    }
                    if (isSplitter) listOf(inDir, primary).distinct() else listOf(primary)
                }
                DEG_90 -> {
                    // '+' beam prism / 90° coupler: splits or turns perpendicular clockwise
                    val turned = when (inDir) {
                        CircuitDir.EAST -> CircuitDir.SOUTH
                        CircuitDir.SOUTH -> CircuitDir.WEST
                        CircuitDir.WEST -> CircuitDir.NORTH
                        CircuitDir.NORTH -> CircuitDir.EAST
                    }
                    if (isSplitter) listOf(inDir, turned).distinct() else listOf(turned)
                }
                DEG_135 -> {
                    // '\' mirror: EAST <-> SOUTH, WEST <-> NORTH
                    val primary = when (inDir) {
                        CircuitDir.EAST -> CircuitDir.SOUTH
                        CircuitDir.SOUTH -> CircuitDir.EAST
                        CircuitDir.WEST -> CircuitDir.NORTH
                        CircuitDir.NORTH -> CircuitDir.WEST
                    }
                    if (isSplitter) listOf(inDir, primary).distinct() else listOf(primary)
                }
            }
        }
    }

    enum class OpticalCellKind {
        EMPTY,
        EMITTER,
        DAMPENER,
        OPTIONAL_SENSOR,
        HAZARD,
        MIRROR,
        SPLITTER_PRISM,
    }

    data class OpticalCell(
        val col: Int,
        val row: Int,
        val kind: OpticalCellKind,
        val orientation: MirrorOrientation = MirrorOrientation.OFF,
        val locked: Boolean = false,
    )

    data class OpticalRayTrace(
        val litCoords: Set<Pair<Int, Int>>,
        val hitsDampener: Boolean,
        val hitsHazard: Boolean,
        val hitsOptionalSensor: Boolean,
    )

    data class TargetingSystemState(
        val cells: List<OpticalCell>,
        val isChallengeMode: Boolean = false,
    ) {
        fun cellAt(col: Int, row: Int): OpticalCell? =
            cells.find { it.col == col && it.row == row }

        fun traceBeams(): OpticalRayTrace {
            val lit = mutableSetOf<Pair<Int, Int>>()
            var hitsDampener = false
            var hitsHazard = false
            var hitsOptional = false

            data class BeamStep(val col: Int, val row: Int, val dir: CircuitDir)

            val seenSteps = mutableSetOf<BeamStep>()
            val queue = ArrayDeque<BeamStep>()
            // Emitter at (0,0) fires EAST
            lit += (0 to 0)
            queue.add(BeamStep(1, 0, CircuitDir.EAST))

            while (queue.isNotEmpty()) {
                val step = queue.removeFirst()
                if (step.col !in 0..3 || step.row !in 0..3) continue
                if (!seenSteps.add(step)) continue
                val cell = cellAt(step.col, step.row) ?: continue
                lit += (step.col to step.row)

                when (cell.kind) {
                    OpticalCellKind.DAMPENER -> {
                        hitsDampener = true
                    }
                    OpticalCellKind.HAZARD -> {
                        hitsHazard = true
                    }
                    OpticalCellKind.OPTIONAL_SENSOR -> {
                        hitsOptional = true
                    }
                    OpticalCellKind.MIRROR -> {
                        val outDirs = cell.orientation.reflect(step.dir, isSplitter = false)
                        for (d in outDirs) {
                            queue.add(BeamStep(step.col + d.dc, step.row + d.dr, d))
                        }
                    }
                    OpticalCellKind.SPLITTER_PRISM -> {
                        val outDirs = cell.orientation.reflect(step.dir, isSplitter = true)
                        for (d in outDirs) {
                            queue.add(BeamStep(step.col + d.dc, step.row + d.dr, d))
                        }
                    }
                    OpticalCellKind.EMPTY, OpticalCellKind.EMITTER -> {
                        queue.add(BeamStep(step.col + step.dir.dc, step.row + step.dir.dr, step.dir))
                    }
                }
            }

            return OpticalRayTrace(
                litCoords = lit,
                hitsDampener = hitsDampener,
                hitsHazard = hitsHazard,
                hitsOptionalSensor = hitsOptional,
            )
        }
    }

    fun initialTargetingSystemState(isChallengeMode: Boolean): TargetingSystemState {
        // 4x4 optical grid:
        // (0,0) EMITTER -> fires EAST
        // (1,0) SPLITTER_PRISM (in Challenge mode locked at DEG_90 so it splits EAST and SOUTH toward hazard (1,3) unless deflected at (1,2)!)
        // (2,0) Primary Mirror A (needs DEG_135 '\' to bounce EAST beam SOUTH to (2,2))
        // (3,0) HAZARD (hit if Mirror A at (2,0) is OFF)
        // (2,2) Primary Mirror B (needs DEG_135 '\' to bounce SOUTH beam EAST to (3,2) DAMPENER)
        // (3,2) DAMPENER (Primary target)
        // (1,2) Aux Mirror C (if set to DEG_45 '/', bounces SOUTH beam from (1,0) WEST to (0,2) OPTIONAL_SENSOR and prevents hitting (1,3) HAZARD!)
        // (0,2) OPTIONAL_SENSOR (Unlocks M3_E3 & disables Floor 3 Marked ambush)
        // (1,3) HAZARD (Red alarm sensor)
        val cells = mutableListOf<OpticalCell>()
        for (r in 0..3) {
            for (c in 0..3) {
                val cell = when (c to r) {
                    0 to 0 -> OpticalCell(c, r, OpticalCellKind.EMITTER, locked = true)
                    1 to 0 -> OpticalCell(
                        col = c,
                        row = r,
                        kind = OpticalCellKind.SPLITTER_PRISM,
                        orientation = if (isChallengeMode) MirrorOrientation.DEG_90 else MirrorOrientation.OFF,
                        locked = isChallengeMode,
                    )
                    2 to 0 -> OpticalCell(c, r, OpticalCellKind.MIRROR, orientation = MirrorOrientation.DEG_45)
                    3 to 0 -> OpticalCell(c, r, OpticalCellKind.HAZARD, locked = true)
                    2 to 2 -> OpticalCell(c, r, OpticalCellKind.MIRROR, orientation = MirrorOrientation.DEG_90)
                    3 to 2 -> OpticalCell(c, r, OpticalCellKind.DAMPENER, locked = true)
                    1 to 2 -> OpticalCell(c, r, OpticalCellKind.MIRROR, orientation = MirrorOrientation.OFF)
                    0 to 2 -> OpticalCell(c, r, OpticalCellKind.OPTIONAL_SENSOR, locked = true)
                    1 to 3 -> OpticalCell(c, r, OpticalCellKind.HAZARD, locked = true)
                    else -> OpticalCell(c, r, OpticalCellKind.EMPTY, locked = true)
                }
                cells += cell
            }
        }
        return TargetingSystemState(cells = cells, isChallengeMode = isChallengeMode)
    }

    fun cycleOpticalMirror(state: TargetingSystemState, col: Int, row: Int): TargetingSystemState {
        val target = state.cellAt(col, row) ?: return state
        if (target.locked || (target.kind != OpticalCellKind.MIRROR && target.kind != OpticalCellKind.SPLITTER_PRISM)) {
            return state
        }
        val nextCells = state.cells.map { cell ->
            if (cell.col == col && cell.row == row) {
                cell.copy(orientation = cell.orientation.next())
            } else {
                cell
            }
        }
        return state.copy(cells = nextCells)
    }

    fun evaluateTargetingSystem(
        puzzle: GridPuzzleDef,
        state: TargetingSystemState,
    ): PuzzleEvaluationResult {
        val expectedCode = puzzle.solutionCode.ifBlank { "OPTIC:45E,90N|REFL" }
        val primaryPrefix = expectedCode.substringBefore("|")
        val trace = state.traceBeams()

        if (trace.hitsHazard) {
            return PuzzleEvaluationResult(
                isPrimarySolved = false,
                feedbackMessage = "ALARM TRIGGERED! Laser beam struck a red Hazard Sensor. Deflect beams away from [3,0] and [1,3] into the Dampener Node [3,2].",
            )
        }

        val currentPrimaryCode = if (trace.hitsDampener && !trace.hitsHazard) "OPTIC:45E,90N" else "OPTIC:UNALIGNED"
        if (currentPrimaryCode == primaryPrefix) {
            val optionalHit = trace.hitsOptionalSensor
            val unlockedSecret = if (optionalHit) "M3_E3" else null
            val effects = if (optionalHit) setOf(EFFECT_F3_MARKED_DISABLED) else emptySet()
            val msg = if (optionalHit) {
                "Dampener Node [3,2] & Hidden Reflector [0,2] illuminated! Cyber-Artillery Decryption Chip acquired, secret chamber [E3] unlocked, and Sector 3 Marked ambush disabled!"
            } else {
                "Dampener Node [3,2] illuminated! Cyber-Artillery Decryption Chip acquired for Sector 3."
            }
            return PuzzleEvaluationResult(
                isPrimarySolved = true,
                isOptionalCompleted = optionalHit,
                unlockedSecretRoomId = unlockedSecret,
                grantedEffectKeys = effects,
                feedbackMessage = msg,
            )
        }

        return PuzzleEvaluationResult(
            isPrimarySolved = false,
            feedbackMessage = "Laser beam has not reached Dampener Node [3,2]. Angle Mirrors [2,0] and [2,2] to guide the beam into [3,2].",
        )
    }

    // ========================================================================================
    // F4 (M4_B2 / puz_f4_voltage): VOLTAGE OVERLOAD CAPACITOR SWITCHBOARD
    // ========================================================================================

    data class VoltageOverloadState(
        val selectedCapacitors: Set<Int> = setOf(20),
        val groundRodEngaged: Boolean = false,
        val optionalClueProbeEngaged: Boolean = false,
        val isChallengeMode: Boolean = false,
        val challengeDecayVolts: Int = if (isChallengeMode) 10 else 0,
        val stabilizerBoostVolts: Int = 0,
    ) {
        val rawVolts: Int
            get() = selectedCapacitors.sum()

        val effectiveVolts: Int
            get() = (rawVolts - challengeDecayVolts + stabilizerBoostVolts).coerceAtLeast(0)

        fun encodedPrimaryState(): String {
            val sorted = selectedCapacitors.sorted().joinToString("+")
            val gnd = if (groundRodEngaged) "+GND" else ""
            return "VOLTS:$sorted$gnd=$effectiveVolts"
        }
    }

    fun initialVoltageOverloadState(isChallengeMode: Boolean): VoltageOverloadState =
        VoltageOverloadState(
            selectedCapacitors = setOf(20),
            groundRodEngaged = false,
            optionalClueProbeEngaged = false,
            isChallengeMode = isChallengeMode,
            challengeDecayVolts = if (isChallengeMode) 10 else 0,
            stabilizerBoostVolts = 0,
        )

    fun toggleCapacitor(state: VoltageOverloadState, voltage: Int): VoltageOverloadState {
        if (voltage !in setOf(20, 40, 60)) return state
        val nextSet = if (voltage in state.selectedCapacitors) {
            state.selectedCapacitors - voltage
        } else {
            state.selectedCapacitors + voltage
        }
        return state.copy(selectedCapacitors = nextSet)
    }

    fun toggleGroundRod(state: VoltageOverloadState): VoltageOverloadState =
        state.copy(groundRodEngaged = !state.groundRodEngaged)

    fun toggleVoltageClueProbe(state: VoltageOverloadState): VoltageOverloadState =
        state.copy(optionalClueProbeEngaged = !state.optionalClueProbeEngaged)

    fun pulseVoltageStabilizer(state: VoltageOverloadState): VoltageOverloadState {
        if (!state.isChallengeMode) return state
        val nextBoost = if (state.stabilizerBoostVolts == 10) 0 else 10
        return state.copy(stabilizerBoostVolts = nextBoost)
    }

    fun evaluateVoltageOverload(
        puzzle: GridPuzzleDef,
        state: VoltageOverloadState,
    ): Pair<VoltageOverloadState, PuzzleEvaluationResult> {
        val expectedCode = puzzle.solutionCode.ifBlank { "VOLTS:40+60+GND=100" }
        if (state.effectiveVolts > 100 || (state.rawVolts >= 100 && !state.groundRodEngaged)) {
            val resetState = initialVoltageOverloadState(state.isChallengeMode)
            val msg = if (!state.groundRodEngaged && state.rawVolts >= 100) {
                "UNGROUNDED ARC FAULT! 100V load tripped without Ground Rod engaged — capacitor bank reset."
            } else {
                "OVER-VOLTAGE TRIP (${state.effectiveVolts}V > 100V)! Breaker tripped and reset capacitor switches. Combine 40V + 60V with Ground Rod engaged."
            }
            return resetState to PuzzleEvaluationResult(
                isPrimarySolved = false,
                feedbackMessage = msg,
            )
        }

        if (state.encodedPrimaryState() == expectedCode) {
            val effects = buildSet {
                add(EFFECT_F4_HAZARD_WEAKENED)
                if (state.optionalClueProbeEngaged) {
                    add(EFFECT_F4_SECRET_CLUE)
                }
            }
            val msg = if (state.optionalClueProbeEngaged) {
                "100V Grounded Load locked! Arena Power Overload Cell acquired, [C2] Arena hazards weakened, and [C4] Gladiator Cache telemetry clue highlighted!"
            } else {
                "100V Grounded Load locked! Arena Power Overload Cell acquired and [C2] Arena floor hazards weakened."
            }
            return state to PuzzleEvaluationResult(
                isPrimarySolved = true,
                isOptionalCompleted = state.optionalClueProbeEngaged,
                grantedEffectKeys = effects,
                feedbackMessage = msg,
            )
        }

        val hintMsg = if (state.isChallengeMode && state.rawVolts == 100 && state.effectiveVolts != 100) {
            "Challenge Voltage Decay (-10V) active (${state.effectiveVolts}V / 100V). Pulse the Challenge Voltage Stabilizer (+10V) before engaging discharge!"
        } else {
            "Current output is ${state.effectiveVolts}V (Ground Rod: ${if (state.groundRodEngaged) "ON" else "OFF"}). Select 40V + 60V and engage the Ground Rod for exact 100V."
        }
        return state to PuzzleEvaluationResult(
            isPrimarySolved = false,
            feedbackMessage = hintMsg,
        )
    }

    // ========================================================================================
    // F5 (M5_B2 / puz_f5_optic): OPTIC FREQUENCY SYNC WAVEFORM CONSOLE
    // ========================================================================================

    data class OpticFrequencySyncState(
        val magentaNm: Int = 620,
        val goldNm: Int = 610,
        val cyanNm: Int = 520,
        val phaseDeg: Int = 0, // Challenge Mode 4th phase-offset control (target: 180°)
        val isChallengeMode: Boolean = false,
    )

    fun initialOpticFrequencyState(isChallengeMode: Boolean): OpticFrequencySyncState =
        OpticFrequencySyncState(
            magentaNm = 620,
            goldNm = 610,
            cyanNm = 520,
            phaseDeg = if (isChallengeMode) 90 else 180,
            isChallengeMode = isChallengeMode,
        )

    fun stepFrequency(
        state: OpticFrequencySyncState,
        channel: Int,
        deltaNm: Int,
    ): OpticFrequencySyncState = when (channel) {
        0 -> state.copy(magentaNm = (state.magentaNm + deltaNm).coerceIn(550, 700))
        1 -> state.copy(goldNm = (state.goldNm + deltaNm).coerceIn(500, 660))
        2 -> state.copy(cyanNm = (state.cyanNm + deltaNm).coerceIn(430, 580))
        else -> state
    }

    fun stepOpticPhase(
        state: OpticFrequencySyncState,
        deltaDeg: Int,
    ): OpticFrequencySyncState {
        val next = ((state.phaseDeg + deltaDeg) % 360 + 360) % 360
        return state.copy(phaseDeg = next)
    }

    fun evaluateOpticFrequency(
        puzzle: GridPuzzleDef,
        state: OpticFrequencySyncState,
    ): PuzzleEvaluationResult {
        val expectedCode = puzzle.solutionCode.ifBlank { "SYNC:650-580|490" }
        val primaryPrefix = expectedCode.substringBefore("|")
        val optionalTarget = expectedCode.substringAfter("|", "490").toIntOrNull() ?: 490

        val currentPrimary = "SYNC:${state.magentaNm}-${state.goldNm}"
        val phaseAligned = !state.isChallengeMode || state.phaseDeg == 180

        if (currentPrimary == primaryPrefix && phaseAligned) {
            val optionalSynced = state.cyanNm == optionalTarget
            val unlockedSecret = if (optionalSynced) "M5_F2" else null
            val msg = if (optionalSynced) {
                "650nm Magenta & 580nm Gold carrier locked + 490nm Cyan sub-harmonic synced! Imperial Frequency Key acquired, [C2] barrier lowered, and Secret Observatory [F2] unlocked!"
            } else {
                "650nm Magenta & 580nm Gold carrier locked! Imperial Frequency Key acquired and [C2] Royal Guard barrier lowered."
            }
            return PuzzleEvaluationResult(
                isPrimarySolved = true,
                isOptionalCompleted = optionalSynced,
                unlockedSecretRoomId = unlockedSecret,
                feedbackMessage = msg,
            )
        }

        val feedback = if (currentPrimary == primaryPrefix && !phaseAligned) {
            "Carrier wavelengths aligned (650nm / 580nm), but Challenge Phase Offset is ${state.phaseDeg}° (requires 180° phase lock)."
        } else {
            "Harmonic carrier out of sync (Magenta: ${state.magentaNm}nm, Gold: ${state.goldNm}nm). Tune Magenta to 650nm and Gold to 580nm (optional Cyan: 490nm)."
        }
        return PuzzleEvaluationResult(
            isPrimarySolved = false,
            feedbackMessage = feedback,
        )
    }
}
