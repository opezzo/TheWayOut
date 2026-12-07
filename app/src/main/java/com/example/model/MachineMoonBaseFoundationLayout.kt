package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R

/**
 * Deterministic architectural foundation enhancer for Machine Moon Base (6 interconnected floors).
 *
 * Enforces the approved Machine Moon Base dungeon foundation architecture:
 * - Expandable 20x20 initial planning baseline (never a hard maximum; sparse coherent layouts).
 * - Distinct department footprints and floor-specific exclusive room types across all 6 floors.
 * - Eliminates empty chest-only (TREASURE) rooms in favor of purposeful exploration/machinery/tactical spaces.
 * - Optional branches with independent mini-boss challenges that never obstruct the main route.
 * - Atmospheric connective rooms, junctions, dead ends, concealed passages, and cross-floor connections.
 * - 21 uniquely styled checkpoints across main routes, optional branches, and secret routes
 *   with zero visual duplication even on the same floor.
 */
object MachineMoonBaseFoundationLayout {

    const val PLANNING_GRID_BASELINE: Int = GridCoordinate.DEFAULT_PLANNING_GRID_SIZE

    val checkpointDefinitionsByRoomId: Map<String, DungeonCheckpointDef> = mapOf(
        // Floor 1 — 4 distinct checkpoints (Main + Optional Branch)
        "M1_A1" to DungeonCheckpointDef(
            id = "cp_f1_crater_gate",
            visualId = "vis_cp_f1_lunar_beacon_pylon",
            title = "Crater Gate Beacon",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.LUNAR_BEACON_PYLON,
            visualMotif = "Cryo-lit lunar telemetry pylon anchored into regolith blast plates",
            accentColorHex = 0xFF38BDF8L,
            emblemGlyph = "B1",
        ),
        "M1_C3" to DungeonCheckpointDef(
            id = "cp_f1_crucible_relay",
            visualId = "vis_cp_f1_smelting_forge_relay",
            title = "Crucible Forge Relay",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.SMELTING_FORGE_RELAY,
            visualMotif = "Riveted brass smelting manifold vented with amber furnace pipes",
            accentColorHex = 0xFFF59E0BL,
            emblemGlyph = "F1",
        ),
        "M1_A4" to DungeonCheckpointDef(
            id = "cp_f1_west_bunker",
            visualId = "vis_cp_f1_crater_perimeter_bunker",
            title = "Perimeter Blast Bunker",
            routeType = CheckpointRouteType.OPTIONAL_BRANCH,
            visualStyle = CheckpointVisualStyle.CRATER_PERIMETER_BUNKER,
            visualMotif = "Reinforced cast-iron bulkhead recess with amber perimeter strobes",
            accentColorHex = 0xFFFB923CL,
            emblemGlyph = "P1",
        ),
        "M1_D5" to DungeonCheckpointDef(
            id = "cp_f1_slag_alcove",
            visualId = "vis_cp_f1_slag_vent_alcove",
            title = "Slag Vent Sanctuary",
            routeType = CheckpointRouteType.OPTIONAL_BRANCH,
            visualStyle = CheckpointVisualStyle.SLAG_VENT_ALCOVE,
            visualMotif = "Insulated thermal condenser alcove shielded from molten slag",
            accentColorHex = 0xFFEA580CL,
            emblemGlyph = "S1",
        ),

        // Floor 2 — 4 distinct checkpoints (Main + Optional Branch)
        "M2_A1" to DungeonCheckpointDef(
            id = "cp_f2_assembly_dynamo",
            visualId = "vis_cp_f2_assembly_dynamo_node",
            title = "Assembly Dynamo Node",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.ASSEMBLY_DYNAMO_NODE,
            visualMotif = "Twin copper induction coils framing an emerald power bus",
            accentColorHex = 0xFF14B8A6L,
            emblemGlyph = "D2",
        ),
        "M2_D2" to DungeonCheckpointDef(
            id = "cp_f2_conveyor_hub",
            visualId = "vis_cp_f2_conveyor_control_hub",
            title = "Conveyor Control Hub",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.CONVEYOR_CONTROL_HUB,
            visualMotif = "Suspended gantry console overlooking brass Cog assembly tracks",
            accentColorHex = 0xFFEAB308L,
            emblemGlyph = "C2",
        ),
        "M2_D4" to DungeonCheckpointDef(
            id = "cp_f2_substation_node",
            visualId = "vis_cp_f2_conduit_sub_station",
            title = "South Conduit Sub-Station",
            routeType = CheckpointRouteType.OPTIONAL_BRANCH,
            visualStyle = CheckpointVisualStyle.CONDUIT_SUB_STATION,
            visualMotif = "Ceramic insulator rack humming with grounded Morphin current",
            accentColorHex = 0xFF2DD4BFL,
            emblemGlyph = "U2",
        ),
        "M2_H3" to DungeonCheckpointDef(
            id = "cp_f2_prototype_dock",
            visualId = "vis_cp_f2_prototype_dock_terminal",
            title = "Prototype Dock Terminal",
            routeType = CheckpointRouteType.OPTIONAL_BRANCH,
            visualStyle = CheckpointVisualStyle.PROTOTYPE_DOCK_TERMINAL,
            visualMotif = "Diagnostic crane bay terminal bolted beside prototype armor jigs",
            accentColorHex = 0xFF84CC16L,
            emblemGlyph = "T2",
        ),

        // Floor 3 — 3 distinct checkpoints
        "M3_A1" to DungeonCheckpointDef(
            id = "cp_f3_courtyard_prism",
            visualId = "vis_cp_f3_courtyard_prism_spire",
            title = "Courtyard Prism Spire",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.COURTYARD_PRISM_SPIRE,
            visualMotif = "Faceted optical calibration obelisk set in polished chrome tile",
            accentColorHex = 0xFFF43F5EL,
            emblemGlyph = "P3",
        ),
        "M3_D2" to DungeonCheckpointDef(
            id = "cp_f3_artillery_bay",
            visualId = "vis_cp_f3_artillery_munitions_bay",
            title = "Cyber-Arrow Sanctum Node",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.ARTILLERY_MUNITIONS_BAY,
            visualMotif = "Shielded rangefinder alcove ringed with cobalt laser dampeners",
            accentColorHex = 0xFF0EA5E9L,
            emblemGlyph = "A3",
        ),
        "M3_C3" to DungeonCheckpointDef(
            id = "cp_f3_radar_beacon",
            visualId = "vis_cp_f3_orbital_radar_beacon",
            title = "Munitions Overlook Beacon",
            routeType = CheckpointRouteType.OPTIONAL_BRANCH,
            visualStyle = CheckpointVisualStyle.ORBITAL_RADAR_BEACON,
            visualMotif = "Rotating orbital dish pedestal projecting violet grid rings",
            accentColorHex = 0xFFA855F7L,
            emblemGlyph = "R3",
        ),

        // Floor 4 — 3 distinct checkpoints (Main + Optional Branch)
        "M4_A1" to DungeonCheckpointDef(
            id = "cp_f4_gladiator_brazier",
            visualId = "vis_cp_f4_gladiator_portcullis_brazier",
            title = "Gladiator Gate Brazier",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.GLADIATOR_PORTCULLIS_BRAZIER,
            visualMotif = "Emerald plasma brazier forged beside spiked basalt portcullis chains",
            accentColorHex = 0xFF10B981L,
            emblemGlyph = "G4",
        ),
        "M4_D2" to DungeonCheckpointDef(
            id = "cp_f4_capacitor_ring",
            visualId = "vis_cp_f4_colosseum_capacitor_ring",
            title = "Colosseum Capacitor Ring",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.COLOSSEUM_CAPACITOR_RING,
            visualMotif = "Grounded copper surge ring recessed into the arena floor",
            accentColorHex = 0xFF06B6D4L,
            emblemGlyph = "K4",
        ),
        "M4_F5" to DungeonCheckpointDef(
            id = "cp_f4_sub_arena_pod",
            visualId = "vis_cp_f4_sub_arena_maintenance_pod",
            title = "Sub-Arena Maintenance Pod",
            routeType = CheckpointRouteType.OPTIONAL_BRANCH,
            visualStyle = CheckpointVisualStyle.SUB_ARENA_MAINTENANCE_POD,
            visualMotif = "Hydraulic service chamber tucked behind gladiator lift pistons",
            accentColorHex = 0xFFFACC15L,
            emblemGlyph = "M4",
        ),

        // Floor 5 — 4 distinct checkpoints (Main + Optional + Secret Route)
        "M5_A1" to DungeonCheckpointDef(
            id = "cp_f5_gilded_obelisk",
            visualId = "vis_cp_f5_gilded_cog_obelisk",
            title = "Gilded Cog Obelisk",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.GILDED_COG_OBELISK,
            visualMotif = "Interlocking gold gear monolith beneath arched antechamber ribs",
            accentColorHex = 0xFFD8A63AL,
            emblemGlyph = "O5",
        ),
        "M5_D2" to DungeonCheckpointDef(
            id = "cp_f5_telemetry_dome",
            visualId = "vis_cp_f5_spire_telemetry_dome",
            title = "Spire Telemetry Sanctum",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.SPIRE_TELEMETRY_DOME,
            visualMotif = "Holographic monocle optic dais overlooking the defense spire",
            accentColorHex = 0xFFEC4899L,
            emblemGlyph = "T5",
        ),
        "M5_E2" to DungeonCheckpointDef(
            id = "cp_f5_observatory_pod",
            visualId = "vis_cp_f5_spire_observatory_pod",
            title = "East Spire Lookout Pod",
            routeType = CheckpointRouteType.OPTIONAL_BRANCH,
            visualStyle = CheckpointVisualStyle.SPIRE_OBSERVATORY_POD,
            visualMotif = "Cantilevered brass star-chart nacelle with silver horizon lenses",
            accentColorHex = 0xFF38BDF8L,
            emblemGlyph = "L5",
        ),
        "M5_F2" to DungeonCheckpointDef(
            id = "cp_f5_subspace_shrine",
            visualId = "vis_cp_f5_subspace_relay_shrine",
            title = "Hidden Observatory Relay",
            routeType = CheckpointRouteType.SECRET_ROUTE,
            visualStyle = CheckpointVisualStyle.SUBSPACE_RELAY_SHRINE,
            visualMotif = "Concealed indigo subspace dish concealed behind spire partitions",
            accentColorHex = 0xFF6366F1L,
            emblemGlyph = "X5",
        ),

        // Floor 6 — 3 distinct checkpoints
        "M6_A1" to DungeonCheckpointDef(
            id = "cp_f6_promenade_sigil",
            visualId = "vis_cp_f6_imperial_promenade_sigil",
            title = "Imperial Promenade Sigil",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.IMPERIAL_PROMENADE_SIGIL,
            visualMotif = "Crimson crest floor inlay flanked by royal cog standards",
            accentColorHex = 0xFFEF4444L,
            emblemGlyph = "I6",
        ),
        "M6_B2" to DungeonCheckpointDef(
            id = "cp_f6_damocles_sanctuary",
            visualId = "vis_cp_f6_damocles_throne_sanctuary",
            title = "Damocles Throne Sanctuary",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.DAMOCLES_THRONE_SANCTUARY,
            visualMotif = "Sovereign dais beacon beneath King Mondo's royal crest",
            accentColorHex = 0xFFF59E0BL,
            emblemGlyph = "K6",
        ),
        "M6_D2" to DungeonCheckpointDef(
            id = "cp_f6_zeo_altar",
            visualId = "vis_cp_f6_super_zeo_harmonic_altar",
            title = "Royal Observatory Altar",
            routeType = CheckpointRouteType.MAIN_ROUTE,
            visualStyle = CheckpointVisualStyle.SUPER_ZEO_HARMONIC_ALTAR,
            visualMotif = "Crystalline Super Zeo resonance pedestal silhouetted against Earth",
            accentColorHex = 0xFF22D3EEL,
            emblemGlyph = "Z6",
        ),
    )

    private fun buildMiniBossMission(
        id: String,
        title: String,
        miniBossName: String,
        power: Int,
        level: Int,
        accentColor: Color,
        escortCount: Int = 1,
        rewardCoinsOverride: Int? = null,
        rewardAlloysOverride: Int? = null,
    ): MissionDef = MissionDef(
        id = id,
        title = title,
        subtitle = "Machine Moon Base • Optional Branch Mini-Boss",
        isEvent = true,
        isZordMission = false,
        recommendedPower = power,
        recommendedLevel = level,
        enemies = buildList {
            repeat(escortCount.coerceAtLeast(1)) { idx ->
                add(
                    EnemyTemplate(
                        id = "${id}_cog_escort_$idx",
                        name = if (idx == 0) "Machine Empire Cog Escort" else "Scrapyard Cog Minion",
                        isGiant = false,
                        hp = 820 + level * 24,
                        atk = 104 + level * 3,
                        def = 52 + level * 2,
                        spd = 96 + level,
                        color = Color(0xFF94A3B8),
                    ),
                )
            }
            add(
                EnemyTemplate(
                    id = "${id}_miniboss",
                    name = miniBossName,
                    isGiant = false,
                    hp = 1650 + level * 52,
                    atk = 148 + level * 5,
                    def = 78 + level * 3,
                    spd = 104 + level,
                    color = accentColor,
                    tier = OpponentTier.MAJOR,
                ),
            )
        },
        giantBoss = null,
        rewardCoins = rewardCoinsOverride ?: (280 + level * 14),
        rewardCrystals = 20,
        rewardKeys = 0,
        rewardPassXp = 75,
        rewardAlloys = rewardAlloysOverride ?: 2,
        rewardShardTargetId = "",
        rewardShardAmount = 0,
    )

    private fun transformBaseRoom(
        room: GridRoomDef,
        defaultExclusiveType: String?,
        crossFloorLinksByRoomId: Map<String, List<CrossFloorConnectionDef>>,
        extraConnectionsByCoord: Map<String, Set<GridDirection>>,
    ): GridRoomDef {
        val cpDef = checkpointDefinitionsByRoomId[room.id]
        val extraDirs = extraConnectionsByCoord[room.coordLabel].orEmpty()
        val links = crossFloorLinksByRoomId[room.id].orEmpty()
        // Eliminate empty chest-only TREASURE rooms: convert into purposeful exploration / mechanical rooms
        val resolvedCategory = if (room.category == GridRoomCategory.TREASURE) {
            GridRoomCategory.EXPLORATION
        } else {
            room.category
        }
        val resolvedSubtitle = if (room.category == GridRoomCategory.TREASURE) {
            "${room.subtitle} • Inspection Wing"
        } else {
            room.subtitle
        }
        val isAmbient = resolvedCategory == GridRoomCategory.EXPLORATION &&
            room.mission == null &&
            room.puzzle == null
        val landmarks = buildList {
            add(room.environmentTag)
            if (cpDef != null) add(cpDef.visualMotif)
            if (links.isNotEmpty()) addAll(links.map { it.label })
            if (room.environmentalObjects.isNotEmpty()) addAll(room.environmentalObjects.map { it.name })
        }.distinct()

        // Prompt 4: Assign each Machine Moon Base floor its distinct department artwork while
        // preserving exterior lunar catwalks (img_dungeon_blade_machine_moon_base), Floor 1 Foundry,
        // and Floor 6 Imperial Throne Sanctum.
        val resolvedBackdropResId = when {
            room.backdropResId == R.drawable.img_dungeon_blade_machine_moon_base -> room.backdropResId
            room.floorIndex == 1 -> R.drawable.img_dungeon_moon_foundry
            room.floorIndex == 2 -> R.drawable.img_dungeon_moon_foundry
            room.floorIndex == 3 -> R.drawable.img_dungeon_moon_throne_sanctum
            room.floorIndex == 4 -> R.drawable.img_dungeon_moon_foundry
            room.floorIndex == 5 -> R.drawable.img_dungeon_moon_throne_sanctum
            room.floorIndex == 6 -> R.drawable.img_dungeon_moon_throne_sanctum
            else -> room.backdropResId
        }

        return room.copy(
            category = resolvedCategory,
            subtitle = resolvedSubtitle,
            connections = room.connections + extraDirs,
            backdropResId = resolvedBackdropResId,
            isCheckpoint = cpDef != null,
            checkpointDef = cpDef,
            crossFloorConnections = links,
            exclusiveRoomType = room.exclusiveRoomType ?: defaultExclusiveType,
            isAmbientConnectiveRoom = isAmbient,
            environmentalLandmarks = landmarks,
        )
    }

    fun enhanceFloor1(raw: GridFloorDef): GridFloorDef {
        val crossFloor = mapOf(
            "M1_D3" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f1_f2_lift",
                    targetFloorIndex = 2,
                    targetCoordId = "A1",
                    label = "Assembly Sector Elevator (To Floor 2)",
                    kind = CrossFloorConnectionKind.SECTOR_LIFT,
                    isConcealed = false,
                    requiresFloorBossCleared = true,
                ),
            ),
            "M1_E3" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f1_f2_vent_shaft",
                    targetFloorIndex = 2,
                    targetCoordId = "A2",
                    label = "Concealed Thermal Service Shaft (To Floor 2 [A2])",
                    kind = CrossFloorConnectionKind.HIDDEN_SERVICE_SHAFT,
                    isConcealed = true,
                    requiresFloorBossCleared = true,
                    discoveryHint = "Inspect the welded slag exhaust shaft to locate a cross-floor climb to Sector 2.",
                ),
            ),
        )
        val extraDirs = mapOf("B4" to setOf(GridDirection.SOUTH))
        val transformed = raw.rooms.mapValues { (_, r) ->
            val excl = when (r.coordLabel) {
                "C1", "C2" -> "Smelting Crucible"
                "B4", "A4" -> "Slag Press Gallery"
                "B3", "E3" -> "Thermal Vent Conduit"
                else -> "Crater Foundry Sector"
            }
            transformBaseRoom(r, excl, crossFloor, extraDirs)
        }.toMutableMap()

        transformed["B5"] = GridRoomDef(
            id = "M1_B5",
            floorIndex = 1,
            coordinate = GridCoordinate(1, 4),
            category = GridRoomCategory.EXPLORATION,
            name = "Slag Conveyance Catwalk",
            subtitle = "Optional Foundry Branch • Connective Span",
            description = "Elevated iron catwalk spanning molten ore troughs. Branches west toward the crater rim lookout and east toward the Crucible Warden's foundry pit.",
            connections = setOf(GridDirection.NORTH, GridDirection.WEST, GridDirection.EAST),
            rewardCredits = 15L,
            backdropResId = R.drawable.img_dungeon_moon_foundry,
            backdropTintHex = 0x22EA580CL,
            environmentTag = "Slag Conveyance Catwalk",
            exclusiveRoomType = "Slag Press Gallery",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Overhead Ore Buckets", "Thermal Expansion Bridge"),
        )
        transformed["A5"] = GridRoomDef(
            id = "M1_A5",
            floorIndex = 1,
            coordinate = GridCoordinate(0, 4),
            category = GridRoomCategory.EXPLORATION,
            name = "Crater Rim Ore Overlook",
            subtitle = "Dead-End Observation Alcove",
            description = "Quiet dead-end viewport carved into the lunar crater ridge. Blue Earthlight reflects off stacked alloy ingots awaiting smelting.",
            connections = setOf(GridDirection.EAST),
            rewardCredits = 18L,
            loreSnippet = "Foundry logs reveal Klank rerouted excess pressure into the lower slag press during Zord assembly spikes.",
            backdropResId = R.drawable.img_dungeon_blade_machine_moon_base,
            backdropTintHex = 0x1E38BDF8L,
            environmentTag = "Crater Rim Viewport",
            exclusiveRoomType = "Crater Rim Overlook",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Lunar Crater Viewport", "Foundry Dispatch Terminal"),
        )
        transformed["C5"] = GridRoomDef(
            id = "M1_C5",
            floorIndex = 1,
            coordinate = GridCoordinate(2, 4),
            category = GridRoomCategory.ELITE_COMBAT,
            name = "Crucible Press Pit — Giant Cog Lair",
            subtitle = "Optional Branch Mini-Boss",
            description = "An optional heavy smelting pit guarded by the towering Giant Cog Soldier. Its hydraulic overpressure slams shake the gantry; defeating it opens passage to the Slag Vent Sanctuary.",
            connections = setOf(GridDirection.WEST, GridDirection.EAST),
            mission = buildMiniBossMission(
                id = "m1_c5_giant_cog_soldier",
                title = "Giant Cog Soldier",
                miniBossName = "Giant Cog Soldier",
                power = 1560,
                level = 22,
                accentColor = Color(0xFFF97316),
                rewardCoinsOverride = 420,
                rewardAlloysOverride = 3,
            ),
            rewardCredits = 55L,
            backdropResId = R.drawable.img_dungeon_moon_foundry,
            backdropTintHex = 0x2CEB5757L,
            environmentTag = "Crucible Press Pit",
            exclusiveRoomType = "Smelting Crucible",
            isOptionalBranch = true,
            isMiniBossRoom = true,
            environmentalLandmarks = listOf("Hydraulic Slag Hammer", "Superheated Ingot Vat"),
        )
        transformed["D5"] = GridRoomDef(
            id = "M1_D5",
            floorIndex = 1,
            coordinate = GridCoordinate(3, 4),
            category = GridRoomCategory.EXPLORATION,
            name = "Slag Vent Sanctuary",
            subtitle = "Optional Branch Checkpoint",
            description = "An insulated cooling sanctuary behind the Crucible Press. Houses a distinct thermal condenser checkpoint beacon.",
            connections = setOf(GridDirection.WEST),
            rewardCredits = 20L,
            backdropResId = R.drawable.img_dungeon_moon_foundry,
            backdropTintHex = 0x24EA580CL,
            environmentTag = "Thermal Condenser Alcove",
            isCheckpoint = true,
            checkpointDef = checkpointDefinitionsByRoomId["M1_D5"],
            exclusiveRoomType = "Thermal Vent Conduit",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Thermal Condenser Pylon", "Cooling Manifold Gauge"),
        )

        return raw.copy(
            gridWidth = PLANNING_GRID_BASELINE,
            gridHeight = PLANNING_GRID_BASELINE,
            rooms = transformed,
            mapShape = DungeonMapShape.BRANCHING,
            departmentIdentity = "Smelting Foundry & Outer Crater Defenses",
            exclusiveRoomTypes = listOf("Smelting Crucible", "Slag Press Gallery", "Thermal Vent Conduit", "Crater Rim Overlook"),
        )
    }

    fun enhanceFloor2(raw: GridFloorDef): GridFloorDef {
        val crossFloor = mapOf(
            "M2_D3" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f2_f3_lift",
                    targetFloorIndex = 3,
                    targetCoordId = "A1",
                    label = "Courtyard Rail Lift (To Floor 3)",
                    kind = CrossFloorConnectionKind.SECTOR_LIFT,
                    isConcealed = false,
                    requiresFloorBossCleared = true,
                ),
            ),
            "M2_A2" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f2_f1_vent_return",
                    targetFloorIndex = 1,
                    targetCoordId = "E3",
                    label = "Concealed Thermal Shaft (Down to Floor 1 [E3])",
                    kind = CrossFloorConnectionKind.HIDDEN_SERVICE_SHAFT,
                    isConcealed = true,
                    requiresFloorBossCleared = false,
                    discoveryHint = "Descend the concealed foundry exhaust shaft back to Floor 1.",
                ),
            ),
            "M2_E3" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f2_f3_chute",
                    targetFloorIndex = 3,
                    targetCoordId = "A2",
                    label = "Pressurized Blueprint Chute (To Floor 3 [A2])",
                    kind = CrossFloorConnectionKind.PRESSURIZED_CHUTE,
                    isConcealed = true,
                    requiresFloorBossCleared = true,
                    discoveryHint = "A pneumatic blueprint lift rises directly beneath the Floor 3 Sniper Perch.",
                ),
            ),
        )
        val extraDirs = mapOf("F2" to setOf(GridDirection.EAST))
        val transformed = raw.rooms.mapValues { (_, r) ->
            val excl = when (r.coordLabel) {
                "B2", "D4" -> "Dynamo Substation"
                "B1", "C2", "D2" -> "Automated Assembly Track"
                else -> "Cog Fabrication Bay"
            }
            transformBaseRoom(r, excl, crossFloor, extraDirs)
        }.toMutableMap()

        transformed["G2"] = GridRoomDef(
            id = "M2_G2",
            floorIndex = 2,
            coordinate = GridCoordinate(6, 1),
            category = GridRoomCategory.EXPLORATION,
            name = "Overhead Crane Gantry",
            subtitle = "Optional Assembly Wing • Connective Junction",
            description = "Suspended maintenance walkway threading between colossal magnetic assembly cranes.",
            connections = setOf(GridDirection.WEST, GridDirection.NORTH, GridDirection.SOUTH),
            rewardCredits = 16L,
            backdropResId = R.drawable.img_expedition_bg_desert_foundry,
            backdropTintHex = 0x2014B8A6L,
            environmentTag = "Magnetic Crane Gantry",
            exclusiveRoomType = "Automated Assembly Track",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Magnetic Hoist Rails", "Chassis Sorting Hooks"),
        )
        transformed["G1"] = GridRoomDef(
            id = "M2_G1",
            floorIndex = 2,
            coordinate = GridCoordinate(6, 0),
            category = GridRoomCategory.EXPLORATION,
            name = "Calibration Diagnostics Alcove",
            subtitle = "Dead-End Schematic Room",
            description = "Quiet dead-end diagnostics booth displaying flickering schematics of Prince Sprocket's Cog production quotas.",
            connections = setOf(GridDirection.SOUTH),
            rewardCredits = 18L,
            loreSnippet = "Diagnostic telemetry shows Surge Bus B feeding directly into Sector 2's prototype hangar.",
            backdropResId = R.drawable.img_tower_bg_advanced,
            backdropTintHex = 0x200EA5E9L,
            environmentTag = "Diagnostics Alcove",
            exclusiveRoomType = "Dynamo Substation",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Oscilloscope Wall", "Blueprint Plotting Table"),
        )
        transformed["G3"] = GridRoomDef(
            id = "M2_G3",
            floorIndex = 2,
            coordinate = GridCoordinate(6, 2),
            category = GridRoomCategory.ELITE_COMBAT,
            name = "Scrap Compactor & Trash Annex",
            subtitle = "Secret Optional Mini-Boss",
            description = "Hidden disposal chute piled with discarded Cog parts where the Secret Necromancer Cog Soldier reassembles fallen Cog minions in battle. Completely optional and bypassable on the main route.",
            connections = setOf(GridDirection.NORTH, GridDirection.EAST),
            mission = buildMiniBossMission(
                id = "m2_g3_necromancer_cog_soldier",
                title = "Secret Necromancer Cog Soldier",
                miniBossName = "Necromancer Cog Soldier",
                power = 1720,
                level = 24,
                accentColor = Color(0xFF14B8A6),
                escortCount = 2,
                rewardCoinsOverride = 480,
                rewardAlloysOverride = 4,
            ),
            rewardCredits = 65L,
            backdropResId = R.drawable.img_dungeon_moon_foundry,
            backdropTintHex = 0x2814B8A6L,
            environmentTag = "Scrap Trash Compactor",
            exclusiveRoomType = "Scrap Disposal Compactor",
            isOptionalBranch = true,
            isMiniBossRoom = true,
            environmentalLandmarks = listOf("Discarded Cog Scrap Piles", "Magnetic Reassembly Crane"),
        )
        transformed["H3"] = GridRoomDef(
            id = "M2_H3",
            floorIndex = 2,
            coordinate = GridCoordinate(7, 2),
            category = GridRoomCategory.EXPLORATION,
            name = "Prototype Dock Terminal",
            subtitle = "Optional Branch Checkpoint",
            description = "A secluded prototype fabrication dock equipped with an independent lime-lit diagnostic checkpoint terminal.",
            connections = setOf(GridDirection.WEST),
            rewardCredits = 22L,
            backdropResId = R.drawable.img_tower_bg_advanced,
            backdropTintHex = 0x2284CC16L,
            environmentTag = "Prototype Dock Terminal",
            isCheckpoint = true,
            checkpointDef = checkpointDefinitionsByRoomId["M2_H3"],
            exclusiveRoomType = "Prototype Containment Dock",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Prototype Crane Dock", "Power Calibration Bus"),
        )

        val floor2Normalized = transformed.mapValues { (_, r) ->
            if (r.backdropResId == R.drawable.img_dungeon_blade_machine_moon_base) r
            else r.copy(backdropResId = R.drawable.img_dungeon_moon_foundry)
        }
        return raw.copy(
            gridWidth = PLANNING_GRID_BASELINE,
            gridHeight = PLANNING_GRID_BASELINE,
            rooms = floor2Normalized,
            mapShape = DungeonMapShape.L_SHAPED,
            departmentIdentity = "Cog Automation & High-Voltage Distribution",
            exclusiveRoomTypes = listOf("Automated Assembly Track", "Dynamo Substation", "Prototype Containment Dock"),
        )
    }

    fun enhanceFloor3(raw: GridFloorDef): GridFloorDef {
        val crossFloor = mapOf(
            "M3_D3" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f3_f4_lift",
                    targetFloorIndex = 4,
                    targetCoordId = "A1",
                    label = "Colossus Transit Gate (To Floor 4)",
                    kind = CrossFloorConnectionKind.SECTOR_LIFT,
                    isConcealed = false,
                    requiresFloorBossCleared = true,
                ),
            ),
            "M3_A2" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f3_f2_chute_return",
                    targetFloorIndex = 2,
                    targetCoordId = "E3",
                    label = "Pressurized Blueprint Chute (Down to Floor 2 [E3])",
                    kind = CrossFloorConnectionKind.PRESSURIZED_CHUTE,
                    isConcealed = true,
                    requiresFloorBossCleared = false,
                    discoveryHint = "Return via the concealed pneumatic lift down to Sector 2.",
                ),
            ),
            "M3_E3" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f3_f4_shaft",
                    targetFloorIndex = 4,
                    targetCoordId = "A2",
                    label = "Hidden Arena Service Shaft (To Floor 4 [A2])",
                    kind = CrossFloorConnectionKind.HIDDEN_SERVICE_SHAFT,
                    isConcealed = true,
                    requiresFloorBossCleared = true,
                    discoveryHint = "Maintenance conduit descending directly into Sector 4's Basalt Drainage Chute.",
                ),
            ),
        )
        val extraDirs = mapOf("D1" to setOf(GridDirection.EAST))
        val transformed = raw.rooms.mapValues { (_, r) ->
            val excl = when (r.coordLabel) {
                "D1", "C3" -> "Cyber-Artillery Battery"
                "E2", "E3" -> "Optical Radar Dome"
                else -> "Royal Courtyard Bastion"
            }
            transformBaseRoom(r, excl, crossFloor, extraDirs)
        }.toMutableMap()

        transformed["E1"] = GridRoomDef(
            id = "M3_E1",
            floorIndex = 3,
            coordinate = GridCoordinate(4, 0),
            category = GridRoomCategory.EXPLORATION,
            name = "Quadrafighter Hangar Catwalk",
            subtitle = "Optional Hangar Wing • Connective Bridge",
            description = "Open-air steel gantry overlooking docked Machine Empire Quadrafighters under the dark lunar sky.",
            connections = setOf(GridDirection.WEST, GridDirection.EAST),
            rewardCredits = 18L,
            backdropResId = R.drawable.img_dungeon_blade_machine_moon_base,
            backdropTintHex = 0x222563EBL,
            environmentTag = "Quadrafighter Hangar Bridge",
            exclusiveRoomType = "Quadrafighter Hangar Bay",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Quadrafighter Launch Clamps", "Lunar Flight Beacon"),
        )
        transformed["F1"] = GridRoomDef(
            id = "M3_F1",
            floorIndex = 3,
            coordinate = GridCoordinate(5, 0),
            category = GridRoomCategory.EXPLORATION,
            name = "Artillery Sighting Terrace",
            subtitle = "Optional Branch Junction",
            description = "Elevated lunar parapet overlooking Earth's horizon, connecting the hangar catwalk to the squadron commander's bay.",
            connections = setOf(GridDirection.WEST, GridDirection.SOUTH),
            rewardCredits = 20L,
            loreSnippet = "Star-rangefinder logs track orbital patrol sweeps across Earth's upper atmosphere.",
            backdropResId = R.drawable.img_tower_bg_advanced,
            backdropTintHex = 0x24EC4899L,
            environmentTag = "Artillery Sighting Terrace",
            exclusiveRoomType = "Cyber-Artillery Battery",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Optical Rangefinder Turret", "Orbital Sightline Grid"),
        )
        transformed["F2"] = GridRoomDef(
            id = "M3_F2",
            floorIndex = 3,
            coordinate = GridCoordinate(5, 1),
            category = GridRoomCategory.ELITE_COMBAT,
            name = "Quadrafighter Command Dock",
            subtitle = "Optional Branch Mini-Boss",
            description = "Optional flight deck commanded by the Quadrafighter Squadron Commander. High-risk side encounter off the main courtyard route.",
            connections = setOf(GridDirection.NORTH),
            mission = buildMiniBossMission("m3_f2_commander", "Quadrafighter Squadron Commander", "Quadrafighter Commander", 1860, 26, Color(0xFFEC4899)),
            rewardCredits = 52L,
            backdropResId = R.drawable.img_dungeon_moon_throne_sanctum,
            backdropTintHex = 0x28EC4899L,
            environmentTag = "Quadrafighter Command Deck",
            exclusiveRoomType = "Quadrafighter Hangar Bay",
            isOptionalBranch = true,
            isMiniBossRoom = true,
            environmentalLandmarks = listOf("Armored Fighter Launch Bay", "Targeting Calibration Ring"),
        )

        val floor3Normalized = transformed.mapValues { (_, r) ->
            if (r.backdropResId == R.drawable.img_dungeon_blade_machine_moon_base) r
            else r.copy(backdropResId = R.drawable.img_dungeon_moon_throne_sanctum)
        }
        return raw.copy(
            gridWidth = PLANNING_GRID_BASELINE,
            gridHeight = PLANNING_GRID_BASELINE,
            rooms = floor3Normalized,
            mapShape = DungeonMapShape.DIAMOND,
            departmentIdentity = "Orbital Defense Batteries & Quadrafighter Hangars",
            exclusiveRoomTypes = listOf("Cyber-Artillery Battery", "Quadrafighter Hangar Bay", "Optical Radar Dome"),
        )
    }

    fun enhanceFloor4(raw: GridFloorDef): GridFloorDef {
        val crossFloor = mapOf(
            "M4_D3" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f4_f5_lift",
                    targetFloorIndex = 5,
                    targetCoordId = "A1",
                    label = "Imperial Archway Stairwell (To Floor 5)",
                    kind = CrossFloorConnectionKind.SECTOR_LIFT,
                    isConcealed = false,
                    requiresFloorBossCleared = true,
                ),
            ),
            "M4_A2" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f4_f3_shaft_return",
                    targetFloorIndex = 3,
                    targetCoordId = "E3",
                    label = "Hidden Arena Service Shaft (Up to Floor 3 [E3])",
                    kind = CrossFloorConnectionKind.HIDDEN_SERVICE_SHAFT,
                    isConcealed = true,
                    requiresFloorBossCleared = false,
                    discoveryHint = "Climb back through the hidden service shaft to Floor 3.",
                ),
            ),
            "M4_C4" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f4_f5_service_lift",
                    targetFloorIndex = 5,
                    targetCoordId = "A2",
                    label = "Sub-Arena Imperial Lift (To Floor 5 [A2])",
                    kind = CrossFloorConnectionKind.IMPERIAL_TELELIFT,
                    isConcealed = true,
                    requiresFloorBossCleared = true,
                    discoveryHint = "A concealed hydraulic freight lift ascends straight to Sector 5's Subspace Terminal.",
                ),
            ),
        )
        val extraDirs = mapOf("E4" to setOf(GridDirection.EAST, GridDirection.SOUTH))
        val transformed = raw.rooms.mapValues { (_, r) ->
            val excl = when (r.coordLabel) {
                "B2", "C2" -> "Surge Capacitor Vault"
                "D2", "E4" -> "Gladiator Proving Pit"
                else -> "Colossus Arena Wing"
            }
            transformBaseRoom(r, excl, crossFloor, extraDirs)
        }.toMutableMap()

        transformed["F4"] = GridRoomDef(
            id = "M4_F4",
            floorIndex = 4,
            coordinate = GridCoordinate(5, 3),
            category = GridRoomCategory.EXPLORATION,
            name = "Spectator Telemetry Gallery",
            subtitle = "Optional Arena Wing • Connective Gallery",
            description = "Tiered iron observation gallery where Machine Empire nobles monitor gladiator bouts through armoured viewports.",
            connections = setOf(GridDirection.WEST, GridDirection.SOUTH),
            rewardCredits = 20L,
            backdropResId = R.drawable.img_expedition_bg_desert_foundry,
            backdropTintHex = 0x2216A34AL,
            environmentTag = "Spectator Telemetry Gallery",
            exclusiveRoomType = "Spectator Telemetry Box",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Armored Viewing Balconies", "Combat Scoring Displays"),
        )
        transformed["E5"] = GridRoomDef(
            id = "M4_E5",
            floorIndex = 4,
            coordinate = GridCoordinate(4, 4),
            category = GridRoomCategory.ELITE_COMBAT,
            name = "Gilded Proving Pit — Golden Cog",
            subtitle = "Optional Branch Mini-Boss",
            description = "Sunken basalt proving pit patrolled by the armored Golden Cog Soldier. Its gilded reflective plating resists brute force, rewarding generous Grid Credits and Power Coins on victory.",
            connections = setOf(GridDirection.NORTH, GridDirection.EAST),
            mission = buildMiniBossMission(
                id = "m4_e5_golden_cog_soldier",
                title = "Golden Cog Soldier",
                miniBossName = "Golden Cog Soldier",
                power = 2040,
                level = 28,
                accentColor = Color(0xFFFACC15),
                rewardCoinsOverride = 680,
                rewardAlloysOverride = 5,
            ),
            rewardCredits = 85L,
            backdropResId = R.drawable.img_dungeon_moon_throne_sanctum,
            backdropTintHex = 0x28FACC15L,
            environmentTag = "Gilded Proving Pit",
            exclusiveRoomType = "Gladiator Proving Pit",
            isOptionalBranch = true,
            isMiniBossRoom = true,
            environmentalLandmarks = listOf("Spiked Arena Pillars", "Gilded Treasury Vault Doors"),
        )
        transformed["F5"] = GridRoomDef(
            id = "M4_F5",
            floorIndex = 4,
            coordinate = GridCoordinate(5, 4),
            category = GridRoomCategory.EXPLORATION,
            name = "Sub-Arena Maintenance Pod",
            subtitle = "Optional Branch Checkpoint",
            description = "A quiet hydraulic lift chamber behind the gladiator stands offering a distinct optional-branch checkpoint.",
            connections = setOf(GridDirection.NORTH, GridDirection.WEST),
            rewardCredits = 22L,
            backdropResId = R.drawable.img_dungeon_moon_foundry,
            backdropTintHex = 0x24FACC15L,
            environmentTag = "Hydraulic Maintenance Pod",
            isCheckpoint = true,
            checkpointDef = checkpointDefinitionsByRoomId["M4_F5"],
            exclusiveRoomType = "Surge Capacitor Vault",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Hydraulic Lift Pistons", "Diagnostic Capacitor Pod"),
        )

        val floor4Normalized = transformed.mapValues { (_, r) ->
            if (r.backdropResId == R.drawable.img_dungeon_blade_machine_moon_base) r
            else r.copy(backdropResId = R.drawable.img_dungeon_moon_foundry)
        }
        return raw.copy(
            gridWidth = PLANNING_GRID_BASELINE,
            gridHeight = PLANNING_GRID_BASELINE,
            rooms = floor4Normalized,
            mapShape = DungeonMapShape.IRREGULAR,
            departmentIdentity = "Gladiator Colosseum & Surge Capacitor Works",
            exclusiveRoomTypes = listOf("Gladiator Proving Pit", "Spectator Telemetry Box", "Surge Capacitor Vault"),
        )
    }

    fun enhanceFloor5(raw: GridFloorDef): GridFloorDef {
        val crossFloor = mapOf(
            "M5_D3" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f5_f6_throne_lift",
                    targetFloorIndex = 6,
                    targetCoordId = "A1",
                    label = "Great Throne Doors Lift (To Floor 6)",
                    kind = CrossFloorConnectionKind.IMPERIAL_TELELIFT,
                    isConcealed = false,
                    requiresFloorBossCleared = true,
                    requiredKeyItemId = DungeonBoundItemCatalog.IMPERIAL_ROYAL_KEYCARD.id,
                ),
            ),
            "M5_A2" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f5_f4_return",
                    targetFloorIndex = 4,
                    targetCoordId = "C4",
                    label = "Sub-Arena Imperial Lift (Down to Floor 4 [C4])",
                    kind = CrossFloorConnectionKind.IMPERIAL_TELELIFT,
                    isConcealed = true,
                    requiresFloorBossCleared = false,
                    discoveryHint = "Take the hidden freight lift back down to Sector 4's under-arena cache.",
                ),
            ),
        )
        val extraDirs = mapOf("D4" to setOf(GridDirection.SOUTH))
        val transformed = raw.rooms.mapValues { (_, r) ->
            val excl = when (r.coordLabel) {
                "B2", "C2", "D2" -> "Monocle Sensor Sanctum"
                "A2", "F2" -> "Subspace Relay Deck"
                else -> "Gilded Cog Gallery"
            }
            transformBaseRoom(r, excl, crossFloor, extraDirs)
        }.toMutableMap()

        transformed["D5"] = GridRoomDef(
            id = "M5_D5",
            floorIndex = 5,
            coordinate = GridCoordinate(3, 4),
            category = GridRoomCategory.EXPLORATION,
            name = "Spire Promenade Junction",
            subtitle = "Optional Spire Wing • Connective Hall",
            description = "Gilded colonnade linking the southern reliquary wing to the Imperial Observatory Balcony and Praetorian Sentinel Hall.",
            connections = setOf(GridDirection.NORTH, GridDirection.WEST, GridDirection.EAST),
            rewardCredits = 22L,
            backdropResId = R.drawable.img_dungeon_moon_throne_sanctum,
            backdropTintHex = 0x20D8A63AL,
            environmentTag = "Gilded Spire Promenade",
            exclusiveRoomType = "Gilded Cog Gallery",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Gilded Cog Columns", "Orbital Signal Banners"),
        )
        transformed["C5"] = GridRoomDef(
            id = "M5_C5",
            floorIndex = 5,
            coordinate = GridCoordinate(2, 4),
            category = GridRoomCategory.EXPLORATION,
            name = "Imperial Observatory Balcony",
            subtitle = "Dead-End Panoramic Terrace",
            description = "Quiet brass observatory terrace suspended above the Machine Moon Base outer walls, framing the giant glowing Earth.",
            connections = setOf(GridDirection.EAST),
            rewardCredits = 24L,
            loreSnippet = "Queen Machina's astronomical ledger charts Zeo energy surges across Angel Grove.",
            backdropResId = R.drawable.img_dungeon_blade_machine_moon_base,
            backdropTintHex = 0x20EC4899L,
            environmentTag = "Imperial Observatory Terrace",
            exclusiveRoomType = "Subspace Relay Deck",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Brass Celestial Astrolabe", "Earth-Facing Balcony"),
        )
        transformed["E5"] = GridRoomDef(
            id = "M5_E5",
            floorIndex = 5,
            coordinate = GridCoordinate(4, 4),
            category = GridRoomCategory.ELITE_COMBAT,
            name = "Praetorian Sentinel Chamber",
            subtitle = "Optional Branch Mini-Boss",
            description = "An optional armored garrison hall defended by Queen Machina's Praetorian Spire Sentinel.",
            connections = setOf(GridDirection.WEST),
            mission = buildMiniBossMission("m5_e5_praetorian", "Praetorian Spire Sentinel", "Praetorian Spire Sentinel", 2180, 29, Color(0xFFD8A63A)),
            rewardCredits = 60L,
            backdropResId = R.drawable.img_dungeon_moon_throne_sanctum,
            backdropTintHex = 0x2AE11D48L,
            environmentTag = "Praetorian Garrison Hall",
            exclusiveRoomType = "Monocle Sensor Sanctum",
            isOptionalBranch = true,
            isMiniBossRoom = true,
            environmentalLandmarks = listOf("Praetorian Armor Alcoves", "Magenta Laser Columns"),
        )

        val floor5Normalized = transformed.mapValues { (_, r) ->
            if (r.backdropResId == R.drawable.img_dungeon_blade_machine_moon_base) r
            else r.copy(backdropResId = R.drawable.img_dungeon_moon_throne_sanctum)
        }
        return raw.copy(
            gridWidth = PLANNING_GRID_BASELINE,
            gridHeight = PLANNING_GRID_BASELINE,
            rooms = floor5Normalized,
            mapShape = DungeonMapShape.BRANCHING,
            departmentIdentity = "Royal Antechamber & Orbital Telemetry Spire",
            exclusiveRoomTypes = listOf("Gilded Cog Gallery", "Monocle Sensor Sanctum", "Subspace Relay Deck"),
        )
    }

    fun enhanceFloor6(raw: GridFloorDef): GridFloorDef {
        val crossFloor = mapOf(
            "M6_A1" to listOf(
                CrossFloorConnectionDef(
                    id = "xf_f6_f5_return",
                    targetFloorIndex = 5,
                    targetCoordId = "D3",
                    label = "Descend Great Throne Lift (To Floor 5 [D3])",
                    kind = CrossFloorConnectionKind.IMPERIAL_TELELIFT,
                    isConcealed = false,
                    requiresFloorBossCleared = false,
                ),
            ),
        )
        val extraDirs = mapOf("E1" to setOf(GridDirection.EAST))
        val transformed = raw.rooms.mapValues { (_, r) ->
            val excl = when (r.coordLabel) {
                "B2" -> "Damocles Throne Hall"
                "D2", "D3" -> "Super Zeo Harmonic Altar"
                else -> "Royal Phalanx Promenade"
            }
            transformBaseRoom(r, excl, crossFloor, extraDirs)
        }.toMutableMap()

        transformed["F1"] = GridRoomDef(
            id = "M6_F1",
            floorIndex = 6,
            coordinate = GridCoordinate(5, 0),
            category = GridRoomCategory.EXPLORATION,
            name = "Damocles Crown Overlook",
            subtitle = "Optional Citadel Wing • Connective Balcony",
            description = "High spire catwalk behind the giant rotating Machine Moon cog, linking the East Citadel to the Crown Automaton Bay.",
            connections = setOf(GridDirection.WEST, GridDirection.SOUTH),
            rewardCredits = 25L,
            backdropResId = R.drawable.img_dungeon_blade_machine_moon_base,
            backdropTintHex = 0x22F59E0BL,
            environmentTag = "Damocles Crown Overlook",
            exclusiveRoomType = "Royal Phalanx Promenade",
            isOptionalBranch = true,
            isAmbientConnectiveRoom = true,
            environmentalLandmarks = listOf("Rotating Colossal Cog Silhouette", "Citadel Spire Parapet"),
        )
        transformed["F2"] = GridRoomDef(
            id = "M6_F2",
            floorIndex = 6,
            coordinate = GridCoordinate(5, 1),
            category = GridRoomCategory.ELITE_COMBAT,
            name = "Crown Automaton Bastion",
            subtitle = "Optional Citadel Mini-Boss",
            description = "Optional apex bastion housing King Mondo's ceremonial Damocles Crown Automaton.",
            connections = setOf(GridDirection.NORTH),
            mission = buildMiniBossMission("m6_f2_crown_automaton", "Damocles Crown Automaton", "Damocles Crown Automaton", 2380, 32, Color(0xFFF59E0B)),
            rewardCredits = 68L,
            backdropResId = R.drawable.img_dungeon_moon_throne_sanctum,
            backdropTintHex = 0x2CF59E0BL,
            environmentTag = "Crown Automaton Bastion",
            exclusiveRoomType = "Damocles Throne Hall",
            isOptionalBranch = true,
            isMiniBossRoom = true,
            environmentalLandmarks = listOf("Sovereign Power Pylons", "Damocles Crest Pedestal"),
        )

        return raw.copy(
            gridWidth = PLANNING_GRID_BASELINE,
            gridHeight = PLANNING_GRID_BASELINE,
            rooms = transformed,
            mapShape = DungeonMapShape.IRREGULAR,
            departmentIdentity = "Supreme Imperial Citadel & Super Zeo Altar",
            exclusiveRoomTypes = listOf("Damocles Throne Hall", "Royal Phalanx Promenade", "Super Zeo Harmonic Altar"),
        )
    }
}
