package com.example.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import com.example.combat.BattleState
import com.example.combat.CombatHazardState
import com.example.combat.MachineBossCombatState

/**
 * Authoritative Physical Battlefield Environmental Object Architecture for Machine Moon Base.
 *
 * Unifies exploration rooms (all 93 rooms across Floors 1–6) and combat/boss arenas so every
 * switch, lever, concealed panel, valve, pipe, vent, furnace, power conduit, reactor, monitor,
 * targeting assembly, voltage capacitor, circuit breaker, optical emitter, prism relay, cipher
 * terminal, weapon pedestal, Zeo Crystal altar, ceiling turret, and Clockwork Toy Bomb exists as
 * a deterministic physical object integrated into the stage artwork with exact hitbox bounds and
 * authoritative state synchronization.
 *
 * Strict Integrity Rules:
 * - Presentation & interaction layer ONLY: binds directly to existing authoritative engines
 *   (`MachineMoonBaseEnvironmentEngine`, `GridDungeonArchitectureModels`, `MachineMoonBaseBossSystem`,
 *   `CombatViewModel`) without replacing gameplay rules, puzzle solutions, or progression.
 * - Visual state NEVER lies: furnaces glow only when powered/active, conduits illuminate only
 *   after gameplay confirms power routing, Gold Zeo wall monitors display `王` only after pedestal
 *   activation, and concealed panels show ZERO glowing markers before discovery.
 */

enum class PhysicalEnvDepthLayer(val zOrder: Int) {
    BACK_WALL(0),
    CONDUIT_NETWORK(1),
    CEILING_MOUNT(2),
    MID_MACHINERY(3),
    FLOOR_INSTALLATION(4),
}

enum class PhysicalEnvMounting {
    WALL_RECESSED,
    WALL_MOUNTED,
    CEILING_SUSPENDED,
    FLOOR_ANCHORED,
    CONSOLE_ANGLED,
    CONCEALED_PANEL,
}

enum class PhysicalMachineryArchetype {
    WALL_SWITCH,
    MECHANICAL_LEVER,
    CONCEALED_PANEL,
    PRESSURE_VALVE,
    STEAM_VENT,
    INDUSTRIAL_FURNACE,
    POWER_BUS_PANEL,
    REACTOR_CORE,
    WALL_MONITOR,
    CEILING_MONITOR,
    TARGETING_ASSEMBLY,
    SURVEILLANCE_CAMERA,
    VOLTAGE_CAPACITOR,
    CIRCUIT_BREAKER,
    OPTICAL_EMITTER,
    PRISM_RELAY,
    WEAPON_PEDESTAL,
    ZEO_CRYSTAL_ALTAR,
    RETRO_CRT_CONSOLE,
    DESTRUCTIBLE_CASING,
    HYDRAULIC_BULKHEAD,
    CEILING_TURRET,
    CLOCKWORK_BOMB,
    CONVERGENCE_COUPLER,
    CHECKPOINT_STATION,
    OPTIONAL_PUZZLE_ARRAY,
}

enum class PhysicalObjectAnimState {
    IDLE,
    ACTIVATING,
    ACTIVE_RUNNING,
    TOGGLING,
    VALVE_TURNING,
    VENTING_STEAM,
    POWER_ROUTING_FLOW,
    FURNACE_IGNITED,
    TARGET_TRACKING,
    VOLTAGE_SURGING,
    OPTICAL_SYNCING,
    PANEL_OPENING,
    DAMAGED,
    DESTROYED,
    POWERED_OFF,
    LOCKED_SEALED,
    RESONATING,
}

enum class ConduitFlowKind {
    STEAM_PIPE,
    POWER_CONDUIT,
    TARGETING_LINK,
    VOLTAGE_CABLE,
    OPTICAL_BEAM,
    ROYAL_CONDUIT,
}

enum class PhysicalObjectBindingKind {
    ARCHITECTURE_DECOR,
    EXPLORATION_OBJECT,
    WEAPON_PEDESTAL,
    CIPHER_CONSOLE,
    OPTIONAL_PUZZLE,
    ZEO_SANCTUM,
    CORE_ROOM_PUZZLE,
    CONCEALED_SECRET_PANEL,
    CHECKPOINT_MONUMENT,
    COMBAT_ENV_OBJECT,
    BOSS_MECHANIC_STATION,
    CLOCKWORK_BATTLE_BOMB,
}

data class ConduitLinkDef(
    val id: String,
    val fromX: Float,
    val fromY: Float,
    val toX: Float,
    val toY: Float,
    val elbowX: Float? = null,
    val elbowY: Float? = null,
    val flowKind: ConduitFlowKind,
    val isEnergized: Boolean,
    val isDamaged: Boolean = false,
    val zeoDigit: Int? = null,
)

data class PhysicalBattlefieldObject(
    val id: String,
    val bindingKey: String,
    val bindingKind: PhysicalObjectBindingKind,
    val roomId: String,
    val floorIndex: Int,
    val displayName: String,
    val sceneryLabel: String,
    val archetype: PhysicalMachineryArchetype,
    val mounting: PhysicalEnvMounting,
    val depthLayer: PhysicalEnvDepthLayer,
    val stageX: Float,
    val stageY: Float,
    val widthFraction: Float,
    val heightFraction: Float,
    val zeoMechanic: ZeoSignatureMechanic? = null,
    val visualCondition: EnvObjectVisualCondition = EnvObjectVisualCondition.INTACT,
    val animState: PhysicalObjectAnimState = PhysicalObjectAnimState.IDLE,
    val isHiddenUntilDiscovered: Boolean = false,
    val isDiscovered: Boolean = true,
    val isInteractive: Boolean = true,
    val isDirectSingleAction: Boolean = false,
    val isSelected: Boolean = false,
    val testTag: String = "",
    // Combat / Boss / Bomb bindings
    val combatEnvObjectId: String? = null,
    val bossConditionId: String? = null,
    val bossSignatureTag: String? = null,
    val bossConditionStepIndex: Int? = null,
    val bossConditionTotalSteps: Int? = null,
    val bossConditionIsNextOrdered: Boolean = false,
    val bossConditionCompleted: Boolean = false,
    val battleBombId: String? = null,
    val bombFuseTurns: Int = 0,
    val hpFraction: Float = 1f,
    val chargeFraction: Float = 0f,
    // Monitor & Pedestal visual flags
    val monitorReadout: String = "",
    val showsGoldZeoCrest: Boolean = false,
    val isMonitorPowered: Boolean = false,
    val subNodeCount: Int = 0,
    val subNodesActivated: Int = 0,
    // Associated reference IDs for exploration handlers
    val refObjectId: String? = null,
    val refSecretRoomId: String? = null,
) {
    /**
     * Exact physical hitbox matching the rendered object bounds, expanded symmetrically
     * only if needed to guarantee accessible touch targets (>= [minTouchPx]) and clamped
     * cleanly inside the stage viewport.
     */
    fun resolveHitboxPx(
        stageWidthPx: Float,
        stageHeightPx: Float,
        minTouchPx: Float = 48f,
    ): Rect {
        val safeW = stageWidthPx.coerceAtLeast(1f)
        val safeH = stageHeightPx.coerceAtLeast(1f)
        val renderW = (safeW * widthFraction).coerceAtLeast(minTouchPx)
        val renderH = (safeH * heightFraction).coerceAtLeast(minTouchPx)
        val cx = (safeW * stageX).coerceIn(renderW * 0.5f, (safeW - renderW * 0.5f).coerceAtLeast(renderW * 0.5f))
        val cy = (safeH * stageY).coerceIn(renderH * 0.5f, (safeH - renderH * 0.5f).coerceAtLeast(renderH * 0.5f))
        val left = (cx - renderW * 0.5f).coerceIn(0f, (safeW - renderW).coerceAtLeast(0f))
        val top = (cy - renderH * 0.5f).coerceIn(0f, (safeH - renderH).coerceAtLeast(0f))
        return Rect(left, top, (left + renderW).coerceAtMost(safeW), (top + renderH).coerceAtMost(safeH))
    }

    /**
     * Exact visual drawing bounds (before touch-target minimum expansion) so pixel art renders
     * crisply to scale while hitboxes remain centered directly over the physical object.
     */
    fun resolveVisualRectPx(stageWidthPx: Float, stageHeightPx: Float): Rect {
        val safeW = stageWidthPx.coerceAtLeast(1f)
        val safeH = stageHeightPx.coerceAtLeast(1f)
        val w = (safeW * widthFraction).coerceAtLeast(24f)
        val h = (safeH * heightFraction).coerceAtLeast(24f)
        val cx = (safeW * stageX).coerceIn(w * 0.5f, (safeW - w * 0.5f).coerceAtLeast(w * 0.5f))
        val cy = (safeH * stageY).coerceIn(h * 0.5f, (safeH - h * 0.5f).coerceAtLeast(h * 0.5f))
        return Rect(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
    }
}

data class PhysicalRoomStageLayout(
    val roomId: String,
    val floorIndex: Int,
    val objects: List<PhysicalBattlefieldObject>,
    val conduits: List<ConduitLinkDef>,
    val pedestalLit: Boolean,
    val isPoweredRoom: Boolean,
    val hazardState: CombatHazardState? = null,
) {
    /** Objects sorted back-to-front by depthLayer for clean painter's-algorithm rendering. */
    val sortedForRender: List<PhysicalBattlefieldObject>
        get() = objects.sortedWith(compareBy<PhysicalBattlefieldObject> { it.depthLayer.zOrder }.thenBy { it.stageY })

    /** Interactive objects sorted front-to-back for deterministic hit-testing. */
    fun hitTest(
        tapOffset: Offset,
        stageWidthPx: Float,
        stageHeightPx: Float,
        minTouchPx: Float = 48f,
    ): PhysicalBattlefieldObject? {
        val candidates = objects
            .filter { it.isInteractive }
            .sortedWith(compareByDescending<PhysicalBattlefieldObject> { it.depthLayer.zOrder }.thenByDescending { it.stageY })
        return candidates.firstOrNull { obj ->
            obj.resolveHitboxPx(stageWidthPx, stageHeightPx, minTouchPx).contains(tapOffset)
        }
    }
}

/**
 * Deterministic resolver mapping every Machine Moon Base exploration room (Floors 1–6, 93 rooms)
 * and every combat/boss encounter into integrated physical battlefield objects and connected
 * pipe/conduit/monitor networks.
 */
object MachineMoonBasePhysicalEnvResolver {

    fun inferFloorFromRoomId(roomId: String, fallbackFloor: Int = 1): Int {
        if (fallbackFloor in 1..6) return fallbackFloor
        val upper = roomId.uppercase()
        if (upper.startsWith("M") && upper.length >= 2) {
            val digit = upper[1].digitToIntOrNull()
            if (digit != null && digit in 1..6) return digit
        }
        return 1
    }

    fun archetypeForSilhouetteKind(
        silhouetteKind: String,
        zeoMechanic: ZeoSignatureMechanic?,
    ): Pair<PhysicalMachineryArchetype, PhysicalEnvMounting> = when (silhouetteKind.lowercase()) {
        "valve" -> PhysicalMachineryArchetype.PRESSURE_VALVE to PhysicalEnvMounting.WALL_MOUNTED
        "crate", "ordnance_pod" -> PhysicalMachineryArchetype.DESTRUCTIBLE_CASING to PhysicalEnvMounting.FLOOR_ANCHORED
        "turret_relay" -> PhysicalMachineryArchetype.WALL_SWITCH to PhysicalEnvMounting.WALL_RECESSED
        "switchbox" -> PhysicalMachineryArchetype.MECHANICAL_LEVER to PhysicalEnvMounting.WALL_MOUNTED
        "bulkhead" -> PhysicalMachineryArchetype.HYDRAULIC_BULKHEAD to PhysicalEnvMounting.WALL_RECESSED
        "power_bus" -> PhysicalMachineryArchetype.POWER_BUS_PANEL to PhysicalEnvMounting.WALL_MOUNTED
        "camera" -> PhysicalMachineryArchetype.SURVEILLANCE_CAMERA to PhysicalEnvMounting.CEILING_SUSPENDED
        "targeting_node", "sensor_pillar" -> PhysicalMachineryArchetype.TARGETING_ASSEMBLY to PhysicalEnvMounting.WALL_MOUNTED
        "capacitor" -> PhysicalMachineryArchetype.VOLTAGE_CAPACITOR to PhysicalEnvMounting.FLOOR_ANCHORED
        "stabilizer" -> PhysicalMachineryArchetype.STEAM_VENT to PhysicalEnvMounting.WALL_RECESSED
        "prism" -> PhysicalMachineryArchetype.OPTICAL_EMITTER to PhysicalEnvMounting.FLOOR_ANCHORED
        "crown_relay" -> PhysicalMachineryArchetype.WALL_SWITCH to PhysicalEnvMounting.WALL_MOUNTED
        "convergence_coupler" -> PhysicalMachineryArchetype.CONVERGENCE_COUPLER to PhysicalEnvMounting.FLOOR_ANCHORED
        "clue_terminal", "clue_plaque", "clue_slate" -> PhysicalMachineryArchetype.WALL_SWITCH to PhysicalEnvMounting.WALL_RECESSED
        else -> when (zeoMechanic) {
            ZeoSignatureMechanic.PINK_STEAM_VALVES -> PhysicalMachineryArchetype.PRESSURE_VALVE to PhysicalEnvMounting.WALL_MOUNTED
            ZeoSignatureMechanic.YELLOW_POWER_ROUTING -> PhysicalMachineryArchetype.POWER_BUS_PANEL to PhysicalEnvMounting.WALL_MOUNTED
            ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS -> PhysicalMachineryArchetype.TARGETING_ASSEMBLY to PhysicalEnvMounting.WALL_MOUNTED
            ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD -> PhysicalMachineryArchetype.VOLTAGE_CAPACITOR to PhysicalEnvMounting.FLOOR_ANCHORED
            ZeoSignatureMechanic.RED_OPTICAL_SYNC -> PhysicalMachineryArchetype.OPTICAL_EMITTER to PhysicalEnvMounting.FLOOR_ANCHORED
            null -> PhysicalMachineryArchetype.MECHANICAL_LEVER to PhysicalEnvMounting.WALL_MOUNTED
        }
    }

    fun animStateForCondition(
        condition: EnvObjectVisualCondition,
        archetype: PhysicalMachineryArchetype,
        zeoMechanic: ZeoSignatureMechanic?,
    ): PhysicalObjectAnimState = when (condition) {
        EnvObjectVisualCondition.DESTROYED -> PhysicalObjectAnimState.DESTROYED
        EnvObjectVisualCondition.POWERED_OFF -> PhysicalObjectAnimState.POWERED_OFF
        EnvObjectVisualCondition.SEALED -> PhysicalObjectAnimState.LOCKED_SEALED
        EnvObjectVisualCondition.PEDESTAL_RESONATING -> PhysicalObjectAnimState.RESONATING
        EnvObjectVisualCondition.PEDESTAL_EMPTY -> PhysicalObjectAnimState.IDLE
        EnvObjectVisualCondition.UNLOCKED -> PhysicalObjectAnimState.PANEL_OPENING
        EnvObjectVisualCondition.REPAIRED -> PhysicalObjectAnimState.ACTIVE_RUNNING
        EnvObjectVisualCondition.ACTIVE -> when (archetype) {
            PhysicalMachineryArchetype.PRESSURE_VALVE -> PhysicalObjectAnimState.VALVE_TURNING
            PhysicalMachineryArchetype.STEAM_VENT -> PhysicalObjectAnimState.VENTING_STEAM
            PhysicalMachineryArchetype.INDUSTRIAL_FURNACE -> PhysicalObjectAnimState.FURNACE_IGNITED
            PhysicalMachineryArchetype.POWER_BUS_PANEL,
            PhysicalMachineryArchetype.REACTOR_CORE,
            -> PhysicalObjectAnimState.POWER_ROUTING_FLOW
            PhysicalMachineryArchetype.TARGETING_ASSEMBLY,
            PhysicalMachineryArchetype.SURVEILLANCE_CAMERA,
            -> PhysicalObjectAnimState.TARGET_TRACKING
            PhysicalMachineryArchetype.VOLTAGE_CAPACITOR,
            PhysicalMachineryArchetype.CIRCUIT_BREAKER,
            -> PhysicalObjectAnimState.VOLTAGE_SURGING
            PhysicalMachineryArchetype.OPTICAL_EMITTER,
            PhysicalMachineryArchetype.PRISM_RELAY,
            -> PhysicalObjectAnimState.OPTICAL_SYNCING
            PhysicalMachineryArchetype.WALL_SWITCH,
            PhysicalMachineryArchetype.MECHANICAL_LEVER,
            -> PhysicalObjectAnimState.TOGGLING
            else -> when (zeoMechanic) {
                ZeoSignatureMechanic.YELLOW_POWER_ROUTING -> PhysicalObjectAnimState.POWER_ROUTING_FLOW
                ZeoSignatureMechanic.PINK_STEAM_VALVES -> PhysicalObjectAnimState.VENTING_STEAM
                ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS -> PhysicalObjectAnimState.TARGET_TRACKING
                ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD -> PhysicalObjectAnimState.VOLTAGE_SURGING
                ZeoSignatureMechanic.RED_OPTICAL_SYNC -> PhysicalObjectAnimState.OPTICAL_SYNCING
                null -> PhysicalObjectAnimState.ACTIVE_RUNNING
            }
        }
        EnvObjectVisualCondition.INTACT -> PhysicalObjectAnimState.IDLE
    }

    /**
     * Resolves all physical battlefield objects, connected conduits/pipes, wall monitors,
     * pedestals, consoles, puzzles, concealed panels, and floor architecture for an Exploration Room.
     */
    fun resolveExplorationRoomLayout(
        roomId: String,
        floorIndex: Int,
        profile: PlayerProfile,
        weekKey: String,
        room: GridRoomDef? = null,
        discoveredSecretIds: Set<String> = emptySet(),
        isPuzzleSolved: Boolean = false,
        isCheckpointActivated: Boolean = false,
        selectedSceneryKey: String? = null,
    ): PhysicalRoomStageLayout {
        val resolvedFloor = inferFloorFromRoomId(roomId, floorIndex)
        val objects = mutableListOf<PhysicalBattlefieldObject>()
        val conduits = mutableListOf<ConduitLinkDef>()

        val roomObjects = MachineMoonBaseEnvironmentalCatalog.objectsInRoom(roomId)
        val roomPedestal = MachineMoonBaseEnvironmentalCatalog.pedestalInRoom(roomId)
        val roomConsole = MachineMoonBaseEnvironmentalCatalog.consoleInRoom(roomId)
        val roomOptionalPuzzle = MachineMoonBaseEnvironmentalCatalog.optionalPuzzleInRoom(roomId)
        val isSanctumRoom = roomId == MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_SANCTUM_ROOM_ID
        val pedestalLit = roomPedestal != null &&
            MachineMoonBaseEnvironmentEngine.isPedestalActivatedThisWeek(profile, roomPedestal.id, weekKey)

        // Check authoritative room power / pressure activation state (NEVER fake-powered!)
        val hasActivatedObject = roomObjects.any { obj ->
            if (obj.linkedOptionalPuzzleId != null || obj.linkedCipherConsoleId != null) {
                false
            } else {
                val c = MachineMoonBaseEnvironmentEngine.getObjectCondition(profile, obj, weekKey)
                c == EnvObjectVisualCondition.ACTIVE || c == EnvObjectVisualCondition.UNLOCKED || c == EnvObjectVisualCondition.REPAIRED
            }
        }
        val optSolved = roomOptionalPuzzle != null &&
            MachineMoonBaseEnvironmentEngine.isOptionalPuzzleSolved(profile, roomOptionalPuzzle.id, weekKey)
        val consoleSolved = roomConsole != null &&
            MachineMoonBaseEnvironmentEngine.isNormalCipherSolvedThisWeek(profile, roomConsole.id, weekKey)
        val isRoomPowered = pedestalLit || isPuzzleSolved || optSolved || consoleSolved || hasActivatedObject

        // 1. Floor-specific Architectural Facility Machinery (wall monitors, furnaces, pipes, reactors)
        addFloorArchitecturalBackdrop(
            objects = objects,
            conduits = conduits,
            roomId = roomId,
            floorIndex = resolvedFloor,
            pedestalLit = pedestalLit,
            isPowered = isRoomPowered,
            hazardState = null,
        )

        // 2. Authoritative Interactive Environmental Objects (all 13 catalog objects)
        roomObjects.forEach { obj ->
            val key = "obj:${obj.id}"
            val condition = MachineMoonBaseEnvironmentEngine.getObjectCondition(profile, obj, weekKey)
            val (archetype, mounting) = archetypeForSilhouetteKind(obj.silhouetteKind, obj.signatureMechanic)
            val depth = when (mounting) {
                PhysicalEnvMounting.CEILING_SUSPENDED -> PhysicalEnvDepthLayer.CEILING_MOUNT
                PhysicalEnvMounting.WALL_RECESSED -> PhysicalEnvDepthLayer.BACK_WALL
                PhysicalEnvMounting.WALL_MOUNTED -> PhysicalEnvDepthLayer.MID_MACHINERY
                else -> PhysicalEnvDepthLayer.FLOOR_INSTALLATION
            }
            val anim = animStateForCondition(condition, archetype, obj.signatureMechanic)
            val isDirectSingle = obj.methods.size == 1 &&
                condition == EnvObjectVisualCondition.INTACT

            val physObj = PhysicalBattlefieldObject(
                id = "phys_obj_${obj.id}",
                bindingKey = key,
                bindingKind = PhysicalObjectBindingKind.EXPLORATION_OBJECT,
                roomId = roomId,
                floorIndex = resolvedFloor,
                displayName = obj.inspectedName,
                sceneryLabel = obj.sceneryLabel,
                archetype = archetype,
                mounting = mounting,
                depthLayer = depth,
                stageX = obj.stageXFraction.coerceIn(0.10f, 0.90f),
                stageY = obj.stageYFraction.coerceIn(0.24f, 0.78f),
                widthFraction = 0.13f,
                heightFraction = 0.17f,
                zeoMechanic = obj.signatureMechanic,
                visualCondition = condition,
                animState = anim,
                isHiddenUntilDiscovered = false,
                isDiscovered = true,
                isInteractive = true,
                isDirectSingleAction = isDirectSingle,
                isSelected = selectedSceneryKey == key,
                testTag = "env_obj_${obj.id}",
                refObjectId = obj.id,
            )
            objects += physObj

            // Connect physical pipe / conduit / optical waveguide from object to facility manifold
            val energized = condition == EnvObjectVisualCondition.ACTIVE ||
                condition == EnvObjectVisualCondition.UNLOCKED ||
                condition == EnvObjectVisualCondition.REPAIRED
            val damaged = condition == EnvObjectVisualCondition.DESTROYED ||
                condition == EnvObjectVisualCondition.POWERED_OFF
            conduits += ConduitLinkDef(
                id = "link_${obj.id}",
                fromX = physObj.stageX,
                fromY = physObj.stageY,
                toX = if (physObj.stageX < 0.5f) 0.04f else 0.96f,
                toY = (physObj.stageY - 0.14f).coerceAtLeast(0.18f),
                elbowX = physObj.stageX,
                elbowY = (physObj.stageY - 0.14f).coerceAtLeast(0.18f),
                flowKind = flowKindForMechanic(obj.signatureMechanic, resolvedFloor),
                isEnergized = energized,
                isDamaged = damaged,
                zeoDigit = obj.signatureMechanic?.digit,
            )
        }

        // 3. Secret Weapon Pedestal (Floor-anchored plinth + Gold Zeo Wall Monitor sync when lit)
        if (roomPedestal != null) {
            val key = "pedestal:${roomPedestal.id}"
            val pedCond = if (pedestalLit) EnvObjectVisualCondition.PEDESTAL_RESONATING else EnvObjectVisualCondition.PEDESTAL_EMPTY
            objects += PhysicalBattlefieldObject(
                id = "phys_pedestal_${roomPedestal.id}",
                bindingKey = key,
                bindingKind = PhysicalObjectBindingKind.WEAPON_PEDESTAL,
                roomId = roomId,
                floorIndex = resolvedFloor,
                displayName = roomPedestal.inspectedName,
                sceneryLabel = roomPedestal.sceneryLabel,
                archetype = PhysicalMachineryArchetype.WEAPON_PEDESTAL,
                mounting = PhysicalEnvMounting.FLOOR_ANCHORED,
                depthLayer = PhysicalEnvDepthLayer.FLOOR_INSTALLATION,
                stageX = roomPedestal.stageXFraction.coerceIn(0.14f, 0.86f),
                stageY = roomPedestal.stageYFraction.coerceIn(0.46f, 0.78f),
                widthFraction = 0.14f,
                heightFraction = 0.21f,
                visualCondition = pedCond,
                animState = if (pedestalLit) PhysicalObjectAnimState.RESONATING else PhysicalObjectAnimState.IDLE,
                isInteractive = true,
                isSelected = selectedSceneryKey == key,
                testTag = "env_pedestal_${roomPedestal.id}",
                showsGoldZeoCrest = pedestalLit,
                refObjectId = roomPedestal.id,
            )
            // Conduit running up from pedestal to wall monitor (energizes ONLY when pedestal activated!)
            conduits += ConduitLinkDef(
                id = "link_pedestal_${roomPedestal.id}",
                fromX = roomPedestal.stageXFraction,
                fromY = roomPedestal.stageYFraction - 0.08f,
                toX = 0.86f,
                toY = 0.25f,
                elbowX = roomPedestal.stageXFraction,
                elbowY = 0.25f,
                flowKind = ConduitFlowKind.ROYAL_CONDUIT,
                isEnergized = pedestalLit,
            )
        }

        // 4. Retro 5-Digit Zeo Cipher Console (Wall-mounted CRT terminal)
        if (roomConsole != null) {
            val key = "console:${roomConsole.id}"
            objects += PhysicalBattlefieldObject(
                id = "phys_console_${roomConsole.id}",
                bindingKey = key,
                bindingKind = PhysicalObjectBindingKind.CIPHER_CONSOLE,
                roomId = roomId,
                floorIndex = resolvedFloor,
                displayName = roomConsole.consoleTitle,
                sceneryLabel = "Wall CRT Terminal",
                archetype = PhysicalMachineryArchetype.RETRO_CRT_CONSOLE,
                mounting = PhysicalEnvMounting.CONSOLE_ANGLED,
                depthLayer = PhysicalEnvDepthLayer.MID_MACHINERY,
                stageX = 0.80f,
                stageY = 0.44f,
                widthFraction = 0.14f,
                heightFraction = 0.18f,
                visualCondition = if (consoleSolved) EnvObjectVisualCondition.ACTIVE else EnvObjectVisualCondition.INTACT,
                animState = if (consoleSolved) PhysicalObjectAnimState.ACTIVE_RUNNING else PhysicalObjectAnimState.IDLE,
                isInteractive = true,
                isSelected = selectedSceneryKey == key,
                testTag = "env_console_${roomConsole.id}",
                isMonitorPowered = true,
                monitorReadout = if (consoleSolved) "UNLOCKED" else "ZEO-5",
                refObjectId = roomConsole.id,
            )
        }

        // 5. Optional 3-Strike Side Puzzle Array (Physical multi-node switches/valves/mirrors)
        if (roomOptionalPuzzle != null) {
            val key = "opt_puz:${roomOptionalPuzzle.id}"
            val locked = MachineMoonBaseEnvironmentEngine.isOptionalPuzzleLockedOut(profile, roomOptionalPuzzle.id, weekKey)
            val cond = when {
                optSolved -> EnvObjectVisualCondition.ACTIVE
                locked -> EnvObjectVisualCondition.SEALED
                else -> EnvObjectVisualCondition.INTACT
            }
            objects += PhysicalBattlefieldObject(
                id = "phys_opt_puz_${roomOptionalPuzzle.id}",
                bindingKey = key,
                bindingKind = PhysicalObjectBindingKind.OPTIONAL_PUZZLE,
                roomId = roomId,
                floorIndex = resolvedFloor,
                displayName = roomOptionalPuzzle.title,
                sceneryLabel = "Auxiliary Control Relay",
                archetype = PhysicalMachineryArchetype.OPTIONAL_PUZZLE_ARRAY,
                mounting = PhysicalEnvMounting.WALL_MOUNTED,
                depthLayer = PhysicalEnvDepthLayer.MID_MACHINERY,
                stageX = 0.22f,
                stageY = 0.44f,
                widthFraction = 0.16f,
                heightFraction = 0.18f,
                zeoMechanic = roomOptionalPuzzle.primaryMechanic,
                visualCondition = cond,
                animState = animStateForCondition(cond, PhysicalMachineryArchetype.OPTIONAL_PUZZLE_ARRAY, roomOptionalPuzzle.primaryMechanic),
                isInteractive = true,
                isSelected = selectedSceneryKey == key,
                testTag = "env_opt_puz_${roomOptionalPuzzle.id}",
                subNodeCount = roomOptionalPuzzle.stepLabels.size.coerceIn(2, 5),
                subNodesActivated = if (optSolved) roomOptionalPuzzle.solutionStepIndices.size else 0,
                refObjectId = roomOptionalPuzzle.id,
            )
            conduits += ConduitLinkDef(
                id = "link_opt_puz_${roomOptionalPuzzle.id}",
                fromX = 0.22f,
                fromY = 0.36f,
                toX = 0.50f,
                toY = 0.24f,
                elbowX = 0.22f,
                elbowY = 0.24f,
                flowKind = flowKindForMechanic(roomOptionalPuzzle.primaryMechanic, resolvedFloor),
                isEnergized = optSolved,
                isDamaged = locked,
                zeoDigit = roomOptionalPuzzle.primaryMechanic.digit,
            )
        }

        // 6. Floor 6 Hidden Zeo Resonance Vault (M6_D3) Central Sanctum Altar
        if (isSanctumRoom) {
            val key = "sanctum:M6_D3"
            val status = MachineMoonBaseEnvironmentEngine.evaluateZeoCrystalUnlockStatus(profile, weekKey)
            objects += PhysicalBattlefieldObject(
                id = "phys_sanctum_m6_d3",
                bindingKey = key,
                bindingKind = PhysicalObjectBindingKind.ZEO_SANCTUM,
                roomId = roomId,
                floorIndex = 6,
                displayName = "Zeo Crystal Sanctum Altar",
                sceneryLabel = "Zeo Crystal Sanctum Pedestal",
                archetype = PhysicalMachineryArchetype.ZEO_CRYSTAL_ALTAR,
                mounting = PhysicalEnvMounting.FLOOR_ANCHORED,
                depthLayer = PhysicalEnvDepthLayer.FLOOR_INSTALLATION,
                stageX = 0.50f,
                stageY = 0.50f,
                widthFraction = 0.20f,
                heightFraction = 0.26f,
                visualCondition = if (status.isSanctumUnlocked || status.isZeoCrystalAuraOwned) {
                    EnvObjectVisualCondition.PEDESTAL_RESONATING
                } else {
                    EnvObjectVisualCondition.PEDESTAL_EMPTY
                },
                animState = if (status.isSanctumUnlocked || status.isZeoCrystalAuraOwned) {
                    PhysicalObjectAnimState.RESONATING
                } else {
                    PhysicalObjectAnimState.IDLE
                },
                isInteractive = true,
                isSelected = selectedSceneryKey == key,
                testTag = "env_zeo_sanctum_pedestal",
                showsGoldZeoCrest = status.isSanctumUnlocked || status.isZeoCrystalAuraOwned,
            )
        }

        // 7. Core Room Puzzle Physical Control Station (mounts core GridRoomDef.puzzle directly into room)
        val corePuzzle = room?.puzzle
        if (corePuzzle != null) {
            val key = "core_puzzle:${corePuzzle.id}"
            val puzMech = inferZeoMechanicForFloor(resolvedFloor)
            val puzArchetype = when (resolvedFloor) {
                1 -> PhysicalMachineryArchetype.PRESSURE_VALVE
                2 -> PhysicalMachineryArchetype.POWER_BUS_PANEL
                3 -> PhysicalMachineryArchetype.TARGETING_ASSEMBLY
                4 -> PhysicalMachineryArchetype.CIRCUIT_BREAKER
                5 -> PhysicalMachineryArchetype.OPTICAL_EMITTER
                else -> PhysicalMachineryArchetype.CONVERGENCE_COUPLER
            }
            val puzX = if (roomOptionalPuzzle != null) 0.50f else 0.34f
            objects += PhysicalBattlefieldObject(
                id = "phys_core_puzzle_${corePuzzle.id}",
                bindingKey = key,
                bindingKind = PhysicalObjectBindingKind.CORE_ROOM_PUZZLE,
                roomId = roomId,
                floorIndex = resolvedFloor,
                displayName = corePuzzle.title,
                sceneryLabel = "Facility Mechanism Panel",
                archetype = puzArchetype,
                mounting = PhysicalEnvMounting.WALL_MOUNTED,
                depthLayer = PhysicalEnvDepthLayer.MID_MACHINERY,
                stageX = puzX,
                stageY = 0.36f,
                widthFraction = 0.14f,
                heightFraction = 0.18f,
                zeoMechanic = puzMech,
                visualCondition = if (isPuzzleSolved) EnvObjectVisualCondition.ACTIVE else EnvObjectVisualCondition.INTACT,
                animState = animStateForCondition(
                    if (isPuzzleSolved) EnvObjectVisualCondition.ACTIVE else EnvObjectVisualCondition.INTACT,
                    puzArchetype,
                    puzMech,
                ),
                isInteractive = true,
                isSelected = selectedSceneryKey == key,
                testTag = "env_puzzle_station_${corePuzzle.id}",
                refObjectId = corePuzzle.id,
            )
            conduits += ConduitLinkDef(
                id = "link_core_puz_${corePuzzle.id}",
                fromX = puzX,
                fromY = 0.30f,
                toX = 0.86f,
                toY = 0.25f,
                elbowX = puzX,
                elbowY = 0.25f,
                flowKind = flowKindForMechanic(puzMech, resolvedFloor),
                isEnergized = isPuzzleSolved,
                zeoDigit = puzMech.digit,
            )
        }

        // 8. Concealed Secret Wall Panels (Strictly NO glow or marker before discovery!)
        val secretClues = GridSecretClueCatalog.allClues.filter { it.sourceRoomId == roomId }
        secretClues.forEachIndexed { idx, clue ->
            val key = "secret_panel:${clue.secretRoomId}"
            val isDisc = clue.secretRoomId in discoveredSecretIds
            objects += PhysicalBattlefieldObject(
                id = "phys_secret_${clue.secretRoomId}",
                bindingKey = key,
                bindingKind = PhysicalObjectBindingKind.CONCEALED_SECRET_PANEL,
                roomId = roomId,
                floorIndex = resolvedFloor,
                displayName = if (isDisc) clue.clueTitle else "Reinforced Wall Seam",
                sceneryLabel = "Wall Bulkhead Plate",
                archetype = PhysicalMachineryArchetype.CONCEALED_PANEL,
                mounting = PhysicalEnvMounting.CONCEALED_PANEL,
                depthLayer = PhysicalEnvDepthLayer.BACK_WALL,
                stageX = (0.14f + idx * 0.72f).coerceIn(0.12f, 0.88f),
                stageY = 0.42f,
                widthFraction = 0.12f,
                heightFraction = 0.18f,
                visualCondition = if (isDisc) EnvObjectVisualCondition.UNLOCKED else EnvObjectVisualCondition.INTACT,
                animState = if (isDisc) PhysicalObjectAnimState.PANEL_OPENING else PhysicalObjectAnimState.IDLE,
                isHiddenUntilDiscovered = true,
                isDiscovered = isDisc,
                isInteractive = true,
                isDirectSingleAction = !isDisc,
                isSelected = selectedSceneryKey == key,
                testTag = "env_concealed_panel_${clue.secretRoomId}",
                refSecretRoomId = clue.secretRoomId,
            )
        }

        // 9. Floor Checkpoint Physical Monument
        if (room?.hasCheckpoint == true) {
            val key = "checkpoint:$roomId"
            objects += PhysicalBattlefieldObject(
                id = "phys_checkpoint_$roomId",
                bindingKey = key,
                bindingKind = PhysicalObjectBindingKind.CHECKPOINT_MONUMENT,
                roomId = roomId,
                floorIndex = resolvedFloor,
                displayName = room.checkpointDef?.title ?: "Facility Checkpoint Relay",
                sceneryLabel = "Checkpoint Relay Pillar",
                archetype = PhysicalMachineryArchetype.CHECKPOINT_STATION,
                mounting = PhysicalEnvMounting.FLOOR_ANCHORED,
                depthLayer = PhysicalEnvDepthLayer.FLOOR_INSTALLATION,
                stageX = 0.66f,
                stageY = 0.56f,
                widthFraction = 0.13f,
                heightFraction = 0.22f,
                visualCondition = if (isCheckpointActivated) EnvObjectVisualCondition.ACTIVE else EnvObjectVisualCondition.INTACT,
                animState = if (isCheckpointActivated) PhysicalObjectAnimState.RESONATING else PhysicalObjectAnimState.IDLE,
                isInteractive = true,
                isDirectSingleAction = !isCheckpointActivated,
                isSelected = selectedSceneryKey == key,
                testTag = "env_checkpoint_station_$roomId",
            )
        }

        return PhysicalRoomStageLayout(
            roomId = roomId,
            floorIndex = resolvedFloor,
            objects = objects,
            conduits = conduits,
            pedestalLit = pedestalLit,
            isPoweredRoom = isRoomPowered,
        )
    }

    /**
     * Resolves all physical battlefield objects for a Combat or Boss Arena (`CombatStageCanvas`).
     *
     * Placement Guarantee:
     * - Architectural backdrop machinery sits in the upper wall band (`y: 0.16..0.34`).
     * - Boss arena Zeo mechanism stations sit along the upper architectural gallery (`y: 0.26..0.34`)
     *   so they NEVER overlap Ranger (`x: 0.14..0.38, y: 0.54..0.82`) or Enemy (`x: 0.62..0.88, y: 0.54..0.82`)
     *   combatant hitboxes!
     * - Active Clockwork Toy Bombs sit in the central tactical lane (`x: 0.48..0.52, y: 0.58`) clear of combatants.
     */
    fun resolveCombatStageLayout(
        state: BattleState,
        selectedBossMechanicId: String? = null,
        selectedBombId: String? = null,
    ): PhysicalRoomStageLayout? {
        val roomId = state.dungeonRoomId
        val floor = inferFloorFromRoomId(roomId, state.dungeonFloorNumber)
        if (roomId.isBlank() && state.dungeonEnvObjects.isEmpty() && state.machineBossState == null && state.activeBombs.isEmpty()) {
            return null
        }

        val objects = mutableListOf<PhysicalBattlefieldObject>()
        val conduits = mutableListOf<ConduitLinkDef>()
        val hazard = state.roomCombatHazard
        val isHazardActive = hazard != null && (hazard.state == CombatHazardState.ACTIVE || hazard.state == CombatHazardState.OVERLOADED)
        val isPowered = state.isPedestalActivatedRoom || isHazardActive ||
            state.dungeonEnvObjects.any { it.isActivated } ||
            (state.machineBossState?.completedConditionIds?.isNotEmpty() == true)

        // 1. Floor-specific Architectural Facility Backdrop (wall monitors, furnaces, conduits, vents)
        if (roomId.isNotBlank() || state.dungeonFloorNumber in 1..6) {
            addFloorArchitecturalBackdrop(
                objects = objects,
                conduits = conduits,
                roomId = roomId.ifBlank { "M${floor}_ARENA" },
                floorIndex = floor,
                pedestalLit = state.isPedestalActivatedRoom,
                isPowered = isPowered,
                hazardState = hazard?.state,
            )
        }

        // 2. Authoritative Combat Environmental Objects (Turrets, Breakable Panels, Wall Switches, Hazard Vents)
        state.dungeonEnvObjects.forEach { obj ->
            val archetype = when (obj.kind) {
                DungeonEnvObjectKind.CEILING_TURRET -> PhysicalMachineryArchetype.CEILING_TURRET
                DungeonEnvObjectKind.BREAKABLE_PANEL -> PhysicalMachineryArchetype.DESTRUCTIBLE_CASING
                DungeonEnvObjectKind.ENV_SWITCH -> PhysicalMachineryArchetype.MECHANICAL_LEVER
                DungeonEnvObjectKind.HAZARD_VENT -> PhysicalMachineryArchetype.STEAM_VENT
            }
            val mounting = when (obj.kind) {
                DungeonEnvObjectKind.CEILING_TURRET -> PhysicalEnvMounting.CEILING_SUSPENDED
                DungeonEnvObjectKind.ENV_SWITCH -> PhysicalEnvMounting.WALL_MOUNTED
                DungeonEnvObjectKind.HAZARD_VENT -> PhysicalEnvMounting.WALL_RECESSED
                DungeonEnvObjectKind.BREAKABLE_PANEL -> PhysicalEnvMounting.WALL_MOUNTED
            }
            val depth = when (obj.kind) {
                DungeonEnvObjectKind.CEILING_TURRET -> PhysicalEnvDepthLayer.CEILING_MOUNT
                else -> PhysicalEnvDepthLayer.MID_MACHINERY
            }
            val anim = when {
                obj.isDestroyed -> PhysicalObjectAnimState.DESTROYED
                obj.isActivated -> when (obj.kind) {
                    DungeonEnvObjectKind.ENV_SWITCH -> PhysicalObjectAnimState.TOGGLING
                    DungeonEnvObjectKind.HAZARD_VENT -> PhysicalObjectAnimState.VENTING_STEAM
                    else -> PhysicalObjectAnimState.ACTIVE_RUNNING
                }
                obj.kind == DungeonEnvObjectKind.CEILING_TURRET && obj.chargeFraction > 0.2f -> PhysicalObjectAnimState.TARGET_TRACKING
                obj.kind == DungeonEnvObjectKind.HAZARD_VENT && isHazardActive -> PhysicalObjectAnimState.VENTING_STEAM
                obj.hpFraction < 0.7f -> PhysicalObjectAnimState.DAMAGED
                !obj.isUnlocked -> PhysicalObjectAnimState.LOCKED_SEALED
                else -> PhysicalObjectAnimState.IDLE
            }
            val slotUpper = obj.slotPosition.uppercase()
            val sx = when {
                "LEFT" in slotUpper -> if ("CEILING" in slotUpper) 0.28f else 0.22f
                "RIGHT" in slotUpper -> if ("CEILING" in slotUpper) 0.72f else 0.78f
                "CENTER" in slotUpper -> 0.50f
                obj.kind == DungeonEnvObjectKind.CEILING_TURRET -> 0.50f
                else -> 0.36f
            }
            val sy = when {
                "CEILING" in slotUpper || obj.kind == DungeonEnvObjectKind.CEILING_TURRET -> 0.22f
                "REAR" in slotUpper || "WALL" in slotUpper -> 0.36f
                else -> 0.44f
            }
            objects += PhysicalBattlefieldObject(
                id = "combat_env_${obj.id}",
                bindingKey = "combat_env:${obj.id}",
                bindingKind = PhysicalObjectBindingKind.COMBAT_ENV_OBJECT,
                roomId = roomId,
                floorIndex = floor,
                displayName = obj.name,
                sceneryLabel = obj.name,
                archetype = archetype,
                mounting = mounting,
                depthLayer = depth,
                stageX = sx,
                stageY = sy,
                widthFraction = if (obj.kind == DungeonEnvObjectKind.CEILING_TURRET) 0.14f else 0.12f,
                heightFraction = if (obj.kind == DungeonEnvObjectKind.CEILING_TURRET) 0.15f else 0.15f,
                zeoMechanic = inferZeoMechanicForFloor(floor),
                visualCondition = when {
                    obj.isDestroyed -> EnvObjectVisualCondition.DESTROYED
                    obj.isActivated -> EnvObjectVisualCondition.ACTIVE
                    !obj.isUnlocked -> EnvObjectVisualCondition.SEALED
                    else -> EnvObjectVisualCondition.INTACT
                },
                animState = anim,
                isInteractive = obj.isTargetable,
                isSelected = state.selectedEnvObjectId == obj.id,
                testTag = "stage_env_target_${obj.id}",
                combatEnvObjectId = obj.id,
                hpFraction = obj.hpFraction,
                chargeFraction = obj.chargeFraction,
            )
            // Link switches/panels/vents to facility conduits
            if (obj.kind == DungeonEnvObjectKind.ENV_SWITCH || obj.kind == DungeonEnvObjectKind.HAZARD_VENT) {
                conduits += ConduitLinkDef(
                    id = "combat_link_${obj.id}",
                    fromX = sx,
                    fromY = sy,
                    toX = 0.50f,
                    toY = 0.20f,
                    elbowX = sx,
                    elbowY = 0.20f,
                    flowKind = flowKindForMechanic(inferZeoMechanicForFloor(floor), floor),
                    isEnergized = obj.isActivated || (obj.kind == DungeonEnvObjectKind.HAZARD_VENT && isHazardActive),
                    isDamaged = obj.isDestroyed,
                )
            }
        }

        // 3. Physical Boss Arena Zeo & Counterplay Mechanisms (Upper Arena Wall Gallery — zero combatant overlap!)
        val bossState: MachineBossCombatState? = state.machineBossState
        if (bossState != null) {
            val conditions = bossState.activePhase.requiredConditions
            val total = conditions.size.coerceAtLeast(1)
            val spanStart = when (total) {
                1 -> 0.50f
                2 -> 0.34f
                3 -> 0.24f
                4 -> 0.18f
                else -> 0.14f
            }
            val spanEnd = 1f - spanStart
            conditions.forEachIndexed { idx, cond ->
                val sx = if (total == 1) 0.50f else spanStart + (spanEnd - spanStart) * (idx.toFloat() / (total - 1).toFloat())
                val sy = 0.31f
                val isDone = cond.id in bossState.completedConditionIds
                val isNext = bossState.activePhase.requireStrictOrder &&
                    bossState.nextRequiredCondition?.id == cond.id
                val archetype = when (cond.zeoMechanic) {
                    ZeoSignatureMechanic.PINK_STEAM_VALVES -> PhysicalMachineryArchetype.PRESSURE_VALVE
                    ZeoSignatureMechanic.YELLOW_POWER_ROUTING -> PhysicalMachineryArchetype.POWER_BUS_PANEL
                    ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS -> PhysicalMachineryArchetype.TARGETING_ASSEMBLY
                    ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD -> PhysicalMachineryArchetype.VOLTAGE_CAPACITOR
                    ZeoSignatureMechanic.RED_OPTICAL_SYNC -> PhysicalMachineryArchetype.OPTICAL_EMITTER
                    null -> when {
                        cond.signatureTag.contains("BOMB", ignoreCase = true) -> PhysicalMachineryArchetype.WALL_SWITCH
                        cond.signatureTag.contains("TURRET", ignoreCase = true) -> PhysicalMachineryArchetype.TARGETING_ASSEMBLY
                        cond.signatureTag.contains("OVERLOAD", ignoreCase = true) -> PhysicalMachineryArchetype.CIRCUIT_BREAKER
                        cond.signatureTag.contains("POLARITY", ignoreCase = true) -> PhysicalMachineryArchetype.OPTICAL_EMITTER
                        else -> PhysicalMachineryArchetype.MECHANICAL_LEVER
                    }
                }
                val anim = when {
                    isDone -> animStateForCondition(EnvObjectVisualCondition.ACTIVE, archetype, cond.zeoMechanic)
                    !bossState.isBossInvulnerable -> PhysicalObjectAnimState.RESONATING
                    isNext -> PhysicalObjectAnimState.ACTIVATING
                    else -> PhysicalObjectAnimState.IDLE
                }
                objects += PhysicalBattlefieldObject(
                    id = "boss_mech_${cond.id}",
                    bindingKey = "boss_mech:${cond.id}",
                    bindingKind = PhysicalObjectBindingKind.BOSS_MECHANIC_STATION,
                    roomId = roomId,
                    floorIndex = floor,
                    displayName = cond.label,
                    sceneryLabel = cond.label,
                    archetype = archetype,
                    mounting = PhysicalEnvMounting.WALL_MOUNTED,
                    depthLayer = PhysicalEnvDepthLayer.MID_MACHINERY,
                    stageX = sx,
                    stageY = sy,
                    widthFraction = if (total >= 4) 0.11f else 0.13f,
                    heightFraction = 0.15f,
                    zeoMechanic = cond.zeoMechanic,
                    visualCondition = if (isDone) EnvObjectVisualCondition.ACTIVE else EnvObjectVisualCondition.INTACT,
                    animState = anim,
                    isInteractive = bossState.isBossInvulnerable && !isDone,
                    isDirectSingleAction = true,
                    isSelected = selectedBossMechanicId == cond.id,
                    testTag = "stage_boss_mech_${cond.id}",
                    bossConditionId = cond.id,
                    bossSignatureTag = cond.signatureTag,
                    bossConditionStepIndex = if (bossState.activePhase.requireStrictOrder) idx + 1 else null,
                    bossConditionTotalSteps = if (bossState.activePhase.requireStrictOrder) total else null,
                    bossConditionIsNextOrdered = isNext,
                    bossConditionCompleted = isDone,
                )
                // Conduit feeding from boss mechanism station toward the boss shield generator on the right
                conduits += ConduitLinkDef(
                    id = "boss_link_${cond.id}",
                    fromX = sx,
                    fromY = sy + 0.05f,
                    toX = 0.78f,
                    toY = 0.44f,
                    elbowX = sx,
                    elbowY = 0.44f,
                    flowKind = flowKindForMechanic(cond.zeoMechanic, floor),
                    isEnergized = isDone || !bossState.isBossInvulnerable,
                    zeoDigit = cond.zeoMechanic?.digit,
                )
            }
        }

        // 4. Physical Clockwork Toy Bombs on the Battlefield Floor (Central lane between squads)
        state.activeBombs.forEachIndexed { idx, bomb ->
            val bx = (0.48f + (idx - (state.activeBombs.size - 1) * 0.5f) * 0.08f).coerceIn(0.40f, 0.58f)
            val by = 0.56f
            objects += PhysicalBattlefieldObject(
                id = "battle_bomb_${bomb.id}",
                bindingKey = "battle_bomb:${bomb.id}",
                bindingKind = PhysicalObjectBindingKind.CLOCKWORK_BATTLE_BOMB,
                roomId = roomId,
                floorIndex = floor,
                displayName = "Clockwork Toy Bomb (${bomb.fuseTurnsRemaining}T)",
                sceneryLabel = "Ticking Toy Bomb",
                archetype = PhysicalMachineryArchetype.CLOCKWORK_BOMB,
                mounting = PhysicalEnvMounting.FLOOR_ANCHORED,
                depthLayer = PhysicalEnvDepthLayer.FLOOR_INSTALLATION,
                stageX = bx,
                stageY = by,
                widthFraction = 0.11f,
                heightFraction = 0.14f,
                visualCondition = EnvObjectVisualCondition.ACTIVE,
                animState = PhysicalObjectAnimState.ACTIVATING,
                isInteractive = true,
                isSelected = selectedBombId == bomb.id,
                testTag = "stage_battle_bomb_${bomb.id}",
                battleBombId = bomb.id,
                bombFuseTurns = bomb.fuseTurnsRemaining,
            )
        }

        return PhysicalRoomStageLayout(
            roomId = roomId,
            floorIndex = floor,
            objects = objects,
            conduits = conduits,
            pedestalLit = state.isPedestalActivatedRoom,
            isPoweredRoom = isPowered,
            hazardState = hazard?.state,
        )
    }

    /**
     * Adds floor-specific architectural machinery (furnaces, reactors, ceiling/wall monitors,
     * power conduits, steam pipes, optical waveguides) to the background wall and ceiling bands.
     *
     * Strictly honors visual truth:
     * - Floor 1 Furnace glows ONLY when [isPowered] or hazard is ACTIVE/OVERLOADED.
     * - Power conduits illuminate ONLY when [isPowered] is true.
     * - Wall Monitor displays Gold Zeo crest (`王`) ONLY when [pedestalLit] is true.
     */
    private fun addFloorArchitecturalBackdrop(
        objects: MutableList<PhysicalBattlefieldObject>,
        conduits: MutableList<ConduitLinkDef>,
        roomId: String,
        floorIndex: Int,
        pedestalLit: Boolean,
        isPowered: Boolean,
        hazardState: CombatHazardState?,
    ) {
        val hazardHot = hazardState == CombatHazardState.ACTIVE || hazardState == CombatHazardState.OVERLOADED
        val hazardWarn = hazardState == CombatHazardState.WARNING
        val hazardDisabled = hazardState == CombatHazardState.DISABLED_WEEKLY

        // Right-wall recessed Facility Monitor (displays Gold Zeo 王 ONLY when pedestalLit == true!)
        objects += PhysicalBattlefieldObject(
            id = "arch_wall_monitor_$roomId",
            bindingKey = "arch_monitor:$roomId",
            bindingKind = PhysicalObjectBindingKind.ARCHITECTURE_DECOR,
            roomId = roomId,
            floorIndex = floorIndex,
            displayName = if (pedestalLit) "Gold Zeo Sync Monitor" else "Facility Wall Monitor",
            sceneryLabel = "Wall Monitor",
            archetype = PhysicalMachineryArchetype.WALL_MONITOR,
            mounting = PhysicalEnvMounting.WALL_RECESSED,
            depthLayer = PhysicalEnvDepthLayer.BACK_WALL,
            stageX = 0.87f,
            stageY = 0.24f,
            widthFraction = 0.15f,
            heightFraction = 0.14f,
            zeoMechanic = inferZeoMechanicForFloor(floorIndex),
            visualCondition = if (pedestalLit || isPowered) EnvObjectVisualCondition.ACTIVE else EnvObjectVisualCondition.POWERED_OFF,
            animState = when {
                pedestalLit -> PhysicalObjectAnimState.RESONATING
                isPowered || hazardHot || hazardWarn -> PhysicalObjectAnimState.ACTIVE_RUNNING
                else -> PhysicalObjectAnimState.POWERED_OFF
            },
            isInteractive = false,
            isMonitorPowered = pedestalLit || isPowered || hazardHot || hazardWarn,
            showsGoldZeoCrest = pedestalLit,
            monitorReadout = when {
                pedestalLit -> "GOLD ZEO"
                hazardHot -> "HAZARD"
                hazardWarn -> "WARN"
                isPowered -> "ONLINE"
                else -> "OFF"
            },
        )

        // Floor-distinct architectural installations
        when (floorIndex) {
            1 -> {
                // Floor 1 — Foundry: Industrial Furnace + Exhaust Steam Vent + Overhead Pipe Run
                objects += PhysicalBattlefieldObject(
                    id = "arch_furnace_$roomId",
                    bindingKey = "arch_furnace:$roomId",
                    bindingKind = PhysicalObjectBindingKind.ARCHITECTURE_DECOR,
                    roomId = roomId,
                    floorIndex = 1,
                    displayName = "Smelter Furnace Bay",
                    sceneryLabel = "Foundry Furnace",
                    archetype = PhysicalMachineryArchetype.INDUSTRIAL_FURNACE,
                    mounting = PhysicalEnvMounting.WALL_RECESSED,
                    depthLayer = PhysicalEnvDepthLayer.BACK_WALL,
                    stageX = 0.14f,
                    stageY = 0.27f,
                    widthFraction = 0.16f,
                    heightFraction = 0.20f,
                    zeoMechanic = ZeoSignatureMechanic.PINK_STEAM_VALVES,
                    animState = when {
                        hazardDisabled -> PhysicalObjectAnimState.POWERED_OFF
                        isPowered || hazardHot -> PhysicalObjectAnimState.FURNACE_IGNITED
                        hazardWarn -> PhysicalObjectAnimState.ACTIVATING
                        else -> PhysicalObjectAnimState.POWERED_OFF
                    },
                    isInteractive = false,
                )
                conduits += ConduitLinkDef(
                    id = "arch_pipe_f1_$roomId",
                    fromX = 0.04f,
                    fromY = 0.19f,
                    toX = 0.80f,
                    toY = 0.19f,
                    flowKind = ConduitFlowKind.STEAM_PIPE,
                    isEnergized = (isPowered || hazardHot) && !hazardDisabled,
                    zeoDigit = 1,
                )
            }
            2 -> {
                // Floor 2 — Power Workshop: Reactor Core + Twin Yellow Power Bus Conduits
                objects += PhysicalBattlefieldObject(
                    id = "arch_reactor_$roomId",
                    bindingKey = "arch_reactor:$roomId",
                    bindingKind = PhysicalObjectBindingKind.ARCHITECTURE_DECOR,
                    roomId = roomId,
                    floorIndex = 2,
                    displayName = "Aux Reactor Conduit Core",
                    sceneryLabel = "Workshop Reactor",
                    archetype = PhysicalMachineryArchetype.REACTOR_CORE,
                    mounting = PhysicalEnvMounting.WALL_RECESSED,
                    depthLayer = PhysicalEnvDepthLayer.BACK_WALL,
                    stageX = 0.15f,
                    stageY = 0.26f,
                    widthFraction = 0.15f,
                    heightFraction = 0.19f,
                    zeoMechanic = ZeoSignatureMechanic.YELLOW_POWER_ROUTING,
                    animState = when {
                        hazardDisabled -> PhysicalObjectAnimState.POWERED_OFF
                        isPowered || hazardHot -> PhysicalObjectAnimState.POWER_ROUTING_FLOW
                        else -> PhysicalObjectAnimState.POWERED_OFF
                    },
                    isInteractive = false,
                )
                conduits += ConduitLinkDef(
                    id = "arch_bus_f2_$roomId",
                    fromX = 0.15f,
                    fromY = 0.22f,
                    toX = 0.84f,
                    toY = 0.22f,
                    flowKind = ConduitFlowKind.POWER_CONDUIT,
                    isEnergized = (isPowered || hazardHot) && !hazardDisabled,
                    zeoDigit = 2,
                )
            }
            3 -> {
                // Floor 3 — Targeting Gallery: Ceiling Monitor Bank + Blue Sensor Array
                objects += PhysicalBattlefieldObject(
                    id = "arch_ceil_mon_$roomId",
                    bindingKey = "arch_ceil_mon:$roomId",
                    bindingKind = PhysicalObjectBindingKind.ARCHITECTURE_DECOR,
                    roomId = roomId,
                    floorIndex = 3,
                    displayName = "Rangefinder Ceiling Monitor",
                    sceneryLabel = "Ceiling Monitor",
                    archetype = PhysicalMachineryArchetype.CEILING_MONITOR,
                    mounting = PhysicalEnvMounting.CEILING_SUSPENDED,
                    depthLayer = PhysicalEnvDepthLayer.CEILING_MOUNT,
                    stageX = 0.16f,
                    stageY = 0.21f,
                    widthFraction = 0.16f,
                    heightFraction = 0.13f,
                    zeoMechanic = ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS,
                    animState = if (isPowered || hazardHot || hazardWarn) PhysicalObjectAnimState.TARGET_TRACKING else PhysicalObjectAnimState.POWERED_OFF,
                    isInteractive = false,
                    isMonitorPowered = isPowered || hazardHot || hazardWarn,
                    monitorReadout = if (hazardHot) "LOCK" else "SCAN",
                )
                conduits += ConduitLinkDef(
                    id = "arch_link_f3_$roomId",
                    fromX = 0.16f,
                    fromY = 0.18f,
                    toX = 0.84f,
                    toY = 0.18f,
                    flowKind = ConduitFlowKind.TARGETING_LINK,
                    isEnergized = (isPowered || hazardHot) && !hazardDisabled,
                    zeoDigit = 3,
                )
            }
            4 -> {
                // Floor 4 — High-Voltage Arena: High-Tension Circuit Breaker + Surge Cables
                objects += PhysicalBattlefieldObject(
                    id = "arch_breaker_$roomId",
                    bindingKey = "arch_breaker:$roomId",
                    bindingKind = PhysicalObjectBindingKind.ARCHITECTURE_DECOR,
                    roomId = roomId,
                    floorIndex = 4,
                    displayName = "Arena High-Voltage Breaker",
                    sceneryLabel = "Voltage Breaker",
                    archetype = PhysicalMachineryArchetype.CIRCUIT_BREAKER,
                    mounting = PhysicalEnvMounting.WALL_MOUNTED,
                    depthLayer = PhysicalEnvDepthLayer.BACK_WALL,
                    stageX = 0.14f,
                    stageY = 0.26f,
                    widthFraction = 0.14f,
                    heightFraction = 0.18f,
                    zeoMechanic = ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD,
                    animState = when {
                        hazardDisabled -> PhysicalObjectAnimState.POWERED_OFF
                        isPowered || hazardHot -> PhysicalObjectAnimState.VOLTAGE_SURGING
                        else -> PhysicalObjectAnimState.IDLE
                    },
                    isInteractive = false,
                )
                conduits += ConduitLinkDef(
                    id = "arch_volt_f4_$roomId",
                    fromX = 0.14f,
                    fromY = 0.21f,
                    toX = 0.84f,
                    toY = 0.21f,
                    flowKind = ConduitFlowKind.VOLTAGE_CABLE,
                    isEnergized = (isPowered || hazardHot) && !hazardDisabled,
                    zeoDigit = 4,
                )
            }
            5 -> {
                // Floor 5 — Optical Spire: Prism Relay Node + Optical Waveguide Beam
                objects += PhysicalBattlefieldObject(
                    id = "arch_prism_$roomId",
                    bindingKey = "arch_prism:$roomId",
                    bindingKind = PhysicalObjectBindingKind.ARCHITECTURE_DECOR,
                    roomId = roomId,
                    floorIndex = 5,
                    displayName = "Spire Optical Prism Relay",
                    sceneryLabel = "Optical Relay",
                    archetype = PhysicalMachineryArchetype.PRISM_RELAY,
                    mounting = PhysicalEnvMounting.WALL_MOUNTED,
                    depthLayer = PhysicalEnvDepthLayer.BACK_WALL,
                    stageX = 0.14f,
                    stageY = 0.25f,
                    widthFraction = 0.14f,
                    heightFraction = 0.17f,
                    zeoMechanic = ZeoSignatureMechanic.RED_OPTICAL_SYNC,
                    animState = when {
                        hazardDisabled -> PhysicalObjectAnimState.POWERED_OFF
                        isPowered || hazardHot -> PhysicalObjectAnimState.OPTICAL_SYNCING
                        else -> PhysicalObjectAnimState.IDLE
                    },
                    isInteractive = false,
                )
                conduits += ConduitLinkDef(
                    id = "arch_optic_f5_$roomId",
                    fromX = 0.18f,
                    fromY = 0.24f,
                    toX = 0.80f,
                    toY = 0.24f,
                    flowKind = ConduitFlowKind.OPTICAL_BEAM,
                    isEnergized = (isPowered || hazardHot) && !hazardDisabled,
                    zeoDigit = 5,
                )
            }
            else -> {
                // Floor 6 — Royal Throne Citadel: Imperial Ceiling Monitor + Royal Gold Conduit
                objects += PhysicalBattlefieldObject(
                    id = "arch_royal_mon_$roomId",
                    bindingKey = "arch_royal_mon:$roomId",
                    bindingKind = PhysicalObjectBindingKind.ARCHITECTURE_DECOR,
                    roomId = roomId,
                    floorIndex = 6,
                    displayName = "Imperial Citadel Monitor",
                    sceneryLabel = "Imperial Monitor",
                    archetype = PhysicalMachineryArchetype.CEILING_MONITOR,
                    mounting = PhysicalEnvMounting.CEILING_SUSPENDED,
                    depthLayer = PhysicalEnvDepthLayer.CEILING_MOUNT,
                    stageX = 0.15f,
                    stageY = 0.21f,
                    widthFraction = 0.16f,
                    heightFraction = 0.13f,
                    animState = if (pedestalLit || isPowered) PhysicalObjectAnimState.RESONATING else PhysicalObjectAnimState.IDLE,
                    isInteractive = false,
                    isMonitorPowered = pedestalLit || isPowered,
                    showsGoldZeoCrest = pedestalLit,
                    monitorReadout = if (pedestalLit) "GOLD ZEO" else "ROYAL",
                )
                conduits += ConduitLinkDef(
                    id = "arch_royal_f6_$roomId",
                    fromX = 0.15f,
                    fromY = 0.18f,
                    toX = 0.86f,
                    toY = 0.18f,
                    flowKind = ConduitFlowKind.ROYAL_CONDUIT,
                    isEnergized = pedestalLit || isPowered,
                )
            }
        }
    }

    fun inferZeoMechanicForFloor(floorIndex: Int): ZeoSignatureMechanic = when (floorIndex) {
        1 -> ZeoSignatureMechanic.PINK_STEAM_VALVES
        2 -> ZeoSignatureMechanic.YELLOW_POWER_ROUTING
        3 -> ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS
        4 -> ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD
        else -> ZeoSignatureMechanic.RED_OPTICAL_SYNC
    }

    fun flowKindForMechanic(mechanic: ZeoSignatureMechanic?, floorIndex: Int): ConduitFlowKind = when (mechanic) {
        ZeoSignatureMechanic.PINK_STEAM_VALVES -> ConduitFlowKind.STEAM_PIPE
        ZeoSignatureMechanic.YELLOW_POWER_ROUTING -> ConduitFlowKind.POWER_CONDUIT
        ZeoSignatureMechanic.BLUE_TARGETING_SYSTEMS -> ConduitFlowKind.TARGETING_LINK
        ZeoSignatureMechanic.GREEN_VOLTAGE_OVERLOAD -> ConduitFlowKind.VOLTAGE_CABLE
        ZeoSignatureMechanic.RED_OPTICAL_SYNC -> ConduitFlowKind.OPTICAL_BEAM
        null -> when (floorIndex) {
            1 -> ConduitFlowKind.STEAM_PIPE
            2 -> ConduitFlowKind.POWER_CONDUIT
            3 -> ConduitFlowKind.TARGETING_LINK
            4 -> ConduitFlowKind.VOLTAGE_CABLE
            5 -> ConduitFlowKind.OPTICAL_BEAM
            else -> ConduitFlowKind.ROYAL_CONDUIT
        }
    }
}
