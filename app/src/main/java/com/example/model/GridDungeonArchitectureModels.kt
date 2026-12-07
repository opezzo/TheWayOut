package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet

// ============================================================================================
// THE FOUR PLANNED GRID DUNGEONS — SHARED ARCHITECTURE & DUNGEON IDENTITY
// ============================================================================================

enum class GridDungeonId(val id: String, val title: String) {
    MACHINE_MOON_BASE("grid_dungeon_machine_moon_base", "Machine Moon Base"),
    SUBCRAFT("grid_dungeon_subcraft", "The Subcraft"),
    DARK_FORTRESS("grid_dungeon_dark_fortress", "The Dark Fortress"),
    SCORPION_STINGER("grid_dungeon_scorpion_stinger", "The Scorpion Stinger");

    companion object {
        fun fromId(id: String): GridDungeonId =
            entries.find { it.id == id } ?: MACHINE_MOON_BASE
    }
}

data class GridDungeonDef(
    val id: GridDungeonId,
    val name: String,
    val timeline: String,
    val primaryVillain: String,
    val faction: String,
    val headquarters: String,
    val portalPrimaryColor: Color,
    val portalAccentColor: Color,
    val portalDarkColor: Color,
    val totalFloors: Int,
    val isPlayable: Boolean,
    val recommendedPower: Int,
    val loreSummary: String,
    val aestheticSummary: String,
    val supportedMechanics: List<String>,
    @param:androidx.annotation.DrawableRes val bladeBackdropResId: Int = R.drawable.img_dungeon_blade_machine_moon_base,
    val bladeTagline: String = "",
)

object GridDungeonRegistry {
    val allDungeons: List<GridDungeonDef> = listOf(
        // 1. Machine Moon Base — Zeo Canon (FULLY IMPLEMENTED & PLAYABLE)
        GridDungeonDef(
            id = GridDungeonId.MACHINE_MOON_BASE,
            name = "Machine Moon Base",
            timeline = "Power Rangers Zeo",
            primaryVillain = "King Mondo",
            faction = "Machine Empire (Royal House of Gadgetry)",
            headquarters = "Lunar Industrial Citadel & Throne Spire",
            portalPrimaryColor = Color(0xFFD8A63A), // Antique Brass Gold
            portalAccentColor = RangerCrimson,
            portalDarkColor = Color(0xFF1E222A), // Soot Gunmetal
            totalFloors = 6,
            isPlayable = true,
            recommendedPower = 1350,
            loreSummary = "Enormous mechanical fortress located in a lunar crater, crowned by a colossal rotating cog-wheel silhouetted directly against a giant glowing cyan-blue Earth. Infiltrate its 6 sectors, dismantle the royal cog assembly lines, and breach King Mondo's throne room to claim the Super Zeo Zords and Megazord.",
            aestheticSummary = "90s CPS-2 Arcade Chibi Industrial Moon Base • Antique brass cogs, riveted gunmetal plates, crimson dual laser turrets, amber furnace smokestacks, and lunar regolith horizons.",
            supportedMechanics = listOf(
                "Foundry Steam Pressure Valves",
                "High-Voltage Circuit Routing",
                "Laser Targeting Decryption",
                "Arena Voltage Overload",
                "Imperial Monocle Frequency Sync",
                "Sword of Damocles Dual-Phase Boss",
            ),
            bladeBackdropResId = R.drawable.img_dungeon_blade_machine_moon_base,
            bladeTagline = "6-SECTOR LUNAR FORTRESS • SUPER ZEO ZORD CRYSTALS & MACHINE WEAPONS",
        ),

        // 2. The Subcraft — Turbo Canon (Architectural Support Only)
        GridDungeonDef(
            id = GridDungeonId.SUBCRAFT,
            name = "The Subcraft",
            timeline = "Power Rangers Turbo",
            primaryVillain = "Divatox",
            faction = "Space Pirates & Piranhatrons",
            headquarters = "Divatox's Submersible Flagship",
            portalPrimaryColor = Color(0xFF0EA5E9), // Deep Ocean Blue
            portalAccentColor = Color(0xFFEAB308), // Pirate Brass
            portalDarkColor = Color(0xFF042F2E), // Sub-aquatic Abyss
            totalFloors = 5,
            isPlayable = false,
            recommendedPower = 1800,
            loreSummary = "Divatox's fish-shaped submarine cruising beneath the ocean depths and through space. Planned architecture supports flooded bulkheads, periscope targeting, torpedo rooms, and pirate booby-traps.",
            aestheticSummary = "Brass portholes, nautical pressure gauges, bioluminescent ocean depth lighting, and pirate treasure vaults.",
            supportedMechanics = listOf(
                "Bulkhead Flood Pumps",
                "Periscope Optical Targeting",
                "Depth Charge Pressure Gates",
                "Pirate Locker Key Decryption",
            ),
            bladeBackdropResId = R.drawable.img_expedition_bg_subcraft_vault,
            bladeTagline = "DEEP OCEAN SUBMERSIBLE • TURBO CANON SECTOR (COMING SOON)",
        ),

        // 3. The Dark Fortress — In Space Canon (Architectural Support Only)
        GridDungeonDef(
            id = GridDungeonId.DARK_FORTRESS,
            name = "The Dark Fortress",
            timeline = "Power Rangers in Space",
            primaryVillain = "Dark Specter & Astronema",
            faction = "United Alliance of Evil",
            headquarters = "Deep Void Celestial Dreadnought",
            portalPrimaryColor = ShadowViolet,
            portalAccentColor = Color(0xFFDC2626), // Neon Red Optics
            portalDarkColor = Color(0xFF140822), // Void Obsidian
            totalFloors = 7,
            isPlayable = false,
            recommendedPower = 2200,
            loreSummary = "The feared planetary flagship of Dark Specter and Astronema. Planned architecture supports corrupted Morphin Grid relays, Quantron deployment tubes, dark command domes, and void plasma barriers.",
            aestheticSummary = "Sleek obsidian alien alloy, violet energy conduits, glowing red sensor arrays, and cosmic void backdrops.",
            supportedMechanics = listOf(
                "Corrupted Grid Energy Relays",
                "Quantron Assembly Pods",
                "Subspace Teleport Conduits",
                "Dark Energy Shield Harmonization",
            ),
            bladeBackdropResId = R.drawable.img_tower_bg_expert_zedd,
            bladeTagline = "DEEP VOID FLAGSHIP • IN SPACE SECTOR (COMING SOON)",
        ),

        // 4. The Scorpion Stinger — Lost Galaxy Canon (Architectural Support Only)
        GridDungeonDef(
            id = GridDungeonId.SCORPION_STINGER,
            name = "The Scorpion Stinger",
            timeline = "Power Rangers Lost Galaxy",
            primaryVillain = "Scorpius & Trakeena",
            faction = "Scorpius Bio-Armada & Stingwingers",
            headquarters = "Living Scorpion-Class Bio-Vessel",
            portalPrimaryColor = DragonEmerald,
            portalAccentColor = Color(0xFFF97316), // Insect Amber
            portalDarkColor = Color(0xFF081C0E), // Chitinous Dark Green
            totalFloors = 6,
            isPlayable = false,
            recommendedPower = 2500,
            loreSummary = "A colossal living bio-vessel shaped like a predatory scorpion. Planned architecture supports pulsating chitin walls, incubation chambers, venomous environmental hazards, and Trakeena's chrysalis lab.",
            aestheticSummary = "Bioluminescent organic slime, calcified insectoid bone arches, pulsating chrysalis pods, and toxic spores.",
            supportedMechanics = listOf(
                "Bio-Venom Neutralization",
                "Chrysalis Metamorphosis Pods",
                "Pulsating Chitin Door Spores",
                "Living Web Bridge Traversal",
            ),
            bladeBackdropResId = R.drawable.img_tower_bg_standard,
            bladeTagline = "LIVING SCORPION BIO-VESSEL • LOST GALAXY SECTOR (COMING SOON)",
        ),
    )

    fun dungeonById(id: GridDungeonId): GridDungeonDef =
        allDungeons.find { it.id == id } ?: allDungeons.first()

    fun dungeonById(idString: String): GridDungeonDef =
        dungeonById(GridDungeonId.fromId(idString))
}

// ============================================================================================
// COORDINATE GRID & ROOM PRESENTATION MODELS
// ============================================================================================

enum class GridRoomCategory(val title: String, val isCombat: Boolean) {
    STANDARD_COMBAT("Combat Sector", true),
    ELITE_COMBAT("Elite Vanguard", true),
    MINOR_BOSS("Sector Boss", true),
    MAJOR_BOSS("Royal Vanguard Boss", true),
    FINAL_BOSS("Supreme Sovereign Boss", true),
    PUZZLE("Mechanic Puzzle", false),
    TREASURE("Dungeon Cache", false),
    SECRET("Secret Chamber", false),
    EXPLORATION("Observation & Intel", false),
    NPC_INTERACTION("Grid Terminal", false),
    SPECIAL_ENCOUNTER("Hazard Bypass", false),
    FLOOR_TRANSITION("Transit Lift", false),
}

enum class GridRoomState {
    INACCESSIBLE,      // Completely black square (#000000)
    UNDISCOVERED,      // Dark gray square
    VISITED_UNCLEARED, // Translucent blue
    CLEARED,           // Translucent green
    FULLY_EXPLORED,    // Subtle checkmark or star badge
}

enum class GridDirection(val dx: Int, val dy: Int, val label: String) {
    NORTH(0, -1, "North"),
    SOUTH(0, 1, "South"),
    EAST(1, 0, "East"),
    WEST(-1, 0, "West");

    val opposite: GridDirection get() = when (this) {
        NORTH -> SOUTH
        SOUTH -> NORTH
        EAST -> WEST
        WEST -> EAST
    }
}

data class GridCoordinate(
    val col: Int, // 0 = A, 1 = B, ..., 25 = Z, 26 = AA, etc. (expandable with no hard maximum)
    val row: Int, // 0 = 1, 1 = 2, 2 = 3, etc.
) {
    val id: String get() = "${columnLabel(col)}${row + 1}"

    override fun toString(): String = id

    companion object {
        const val DEFAULT_PLANNING_GRID_SIZE: Int = 20

        /**
         * Encodes any non-negative column index into base-26 spreadsheet labels (A..Z, AA..AZ, BA..),
         * supporting expandable dungeon grids well beyond the 20x20 planning baseline.
         */
        fun columnLabel(col: Int): String {
            if (col < 0) return "A"
            val sb = StringBuilder()
            var n = col
            while (true) {
                val rem = n % 26
                sb.append(('A'.code + rem).toChar())
                n = (n / 26) - 1
                if (n < 0) break
            }
            return sb.reverse().toString()
        }

        fun fromId(coordId: String): GridCoordinate? {
            val trimmed = coordId.trim().uppercase()
            if (trimmed.length < 2) return null
            val firstDigit = trimmed.indexOfFirst { it.isDigit() }
            if (firstDigit <= 0) return null
            val letters = trimmed.substring(0, firstDigit)
            val rowNum = trimmed.substring(firstDigit).toIntOrNull() ?: return null
            if (rowNum <= 0 || letters.any { it !in 'A'..'Z' }) return null
            var col = 0
            letters.forEach { ch ->
                col = col * 26 + (ch - 'A' + 1)
            }
            return GridCoordinate(col = col - 1, row = rowNum - 1)
        }
    }
}

enum class CheckpointRouteType(val label: String) {
    MAIN_ROUTE("Main Route"),
    OPTIONAL_BRANCH("Optional Branch"),
    SECRET_ROUTE("Secret Route"),
}

enum class CheckpointVisualStyle(val label: String) {
    LUNAR_BEACON_PYLON("Lunar Beacon Pylon"),
    SMELTING_FORGE_RELAY("Smelting Forge Relay"),
    CRATER_PERIMETER_BUNKER("Crater Perimeter Bunker"),
    SLAG_VENT_ALCOVE("Slag Vent Alcove"),
    ASSEMBLY_DYNAMO_NODE("Assembly Dynamo Node"),
    CONVEYOR_CONTROL_HUB("Conveyor Control Hub"),
    CONDUIT_SUB_STATION("Conduit Sub-Station"),
    PROTOTYPE_DOCK_TERMINAL("Prototype Dock Terminal"),
    COURTYARD_PRISM_SPIRE("Courtyard Prism Spire"),
    ARTILLERY_MUNITIONS_BAY("Artillery Munitions Bay"),
    ORBITAL_RADAR_BEACON("Orbital Radar Beacon"),
    GLADIATOR_PORTCULLIS_BRAZIER("Gladiator Brazier Gate"),
    COLOSSEUM_CAPACITOR_RING("Colosseum Capacitor Ring"),
    SUB_ARENA_MAINTENANCE_POD("Sub-Arena Maintenance Pod"),
    GILDED_COG_OBELISK("Gilded Cog Obelisk"),
    SPIRE_TELEMETRY_DOME("Spire Telemetry Dome"),
    SPIRE_OBSERVATORY_POD("Spire Observatory Pod"),
    SUBSPACE_RELAY_SHRINE("Subspace Relay Shrine"),
    IMPERIAL_PROMENADE_SIGIL("Imperial Promenade Sigil"),
    DAMOCLES_THRONE_SANCTUARY("Damocles Sanctuary"),
    SUPER_ZEO_HARMONIC_ALTAR("Super Zeo Harmonic Altar"),
}

data class DungeonCheckpointDef(
    val id: String,
    val visualId: String,
    val title: String,
    val routeType: CheckpointRouteType,
    val visualStyle: CheckpointVisualStyle,
    val visualMotif: String,
    val accentColorHex: Long,
    val emblemGlyph: String,
)

enum class CrossFloorConnectionKind(val label: String) {
    SECTOR_LIFT("Sector Transit Lift"),
    HIDDEN_SERVICE_SHAFT("Hidden Service Shaft"),
    PRESSURIZED_CHUTE("Pressurized Maintenance Chute"),
    IMPERIAL_TELELIFT("Imperial Spire Tele-Lift"),
}

data class CrossFloorConnectionDef(
    val id: String,
    val targetFloorIndex: Int,
    val targetCoordId: String,
    val label: String,
    val kind: CrossFloorConnectionKind,
    val isConcealed: Boolean = false,
    val requiresFloorBossCleared: Boolean = false,
    val requiredKeyItemId: String? = null,
    val discoveryHint: String = "",
)

enum class DungeonRoomStateChangeKind(val keyPrefix: String, val label: String) {
    MECHANISM_ACTIVATED("mech:", "Activated Mechanism"),
    MACHINERY_DESTROYED("destroyed:", "Destroyed Machinery"),
    MACHINERY_REPAIRED("repaired:", "Repaired Machinery"),
    DOOR_OPENED("door_open:", "Opened Door / Passage"),
    ENVIRONMENTAL_CHANGE("env_change:", "Environmental Change"),
}

enum class CheckpointRecoveryPhase {
    IDLE,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
}

data class CheckpointRecoverySession(
    val roomId: String? = null,
    val phase: CheckpointRecoveryPhase = CheckpointRecoveryPhase.IDLE,
    val remainingSeconds: Int = CHECKPOINT_RECOVERY_DURATION_SECONDS,
    val totalSeconds: Int = CHECKPOINT_RECOVERY_DURATION_SECONDS,
) {
    companion object {
        const val CHECKPOINT_RECOVERY_DURATION_SECONDS: Int = 30
        const val LIVING_RANGER_HEAL_PCT: Float = 0.25f
        const val DEFEATED_RANGER_REVIVE_PCT: Float = 0.50f
    }
}

data class GridLockRequirement(
    val keyItemId: String,
    val keyItemName: String,
    val hint: String,
    val requiresWeeklyItem: Boolean = false,
)

enum class GridPuzzleType {
    STEAM_VALVES,
    POWER_ROUTING,
    TARGETING_SYSTEM,
    VOLTAGE_OVERLOAD,
    OPTIC_FREQUENCY_SYNC,
}

data class GridPuzzleDef(
    val id: String,
    val title: String,
    val description: String,
    val type: GridPuzzleType,
    val mechanicFamily: String,
    val hint: String,
    val solutionCode: String = "SOLVED",
    val rewardCredits: Long = 25L,
    val rewardTemporaryItem: DungeonBoundItemDef? = null,
)

data class GridRoomRewardDef(
    val gridCredits: Long = 15L,
    val powerCoins: Long = 120L,
    val morphinCrystals: Int = 5,
    val droppedZordShards: Map<String, Int> = emptyMap(),
    val temporaryItem: DungeonBoundItemDef? = null,
    val weeklyItem: DungeonBoundItemDef? = null,
    val bonusMaterials: Map<ZordMaterialId, Int> = emptyMap(),
)

enum class DungeonEnvObjectKind(val label: String, val isHazard: Boolean) {
    CEILING_TURRET("Ceiling Turret", true),
    BREAKABLE_PANEL("Breakable Wall Panel", false),
    ENV_SWITCH("Tactical Switch", false),
    HAZARD_VENT("High-Voltage Conduit", true),
}

data class DungeonRoomEnvObjectDef(
    val id: String,
    val name: String,
    val kind: DungeonEnvObjectKind,
    val description: String,
    val maxHp: Int = 240,
    val slotPosition: String = "OVERHEAD_RIGHT",
    val blockedSwitchId: String? = null,
    val unlockedByPanelId: String? = null,
    val effectSummary: String = "",
    val actionId: String = "",
)

enum class DungeonBossTriggerType {
    FOUNDRY_PRESSURE_GATE,
    ASSEMBLY_POWER_GATE,
    LASER_GRID_DISARM,
    ARENA_CAPACITOR_OVERLOAD,
    ORBITAL_FREQUENCY_SYNC,
    DAMOCLES_THRONE_SEAL,
}

data class DungeonBossTriggerDef(
    val id: String,
    val type: DungeonBossTriggerType,
    val title: String,
    val mechanicConnection: String,
    val actionPrompt: String,
    val sequenceSteps: List<String>,
    val preferredToolItemId: String? = null,
    val triggeredLog: String,
    val battleAdvantageNote: String,
)

data class GridRoomDef(
    val id: String,
    val floorIndex: Int,
    val coordinate: GridCoordinate,
    val category: GridRoomCategory,
    val name: String,
    val subtitle: String,
    val description: String,
    val connections: Set<GridDirection>,
    val isConcealed: Boolean = false,
    val lock: GridLockRequirement? = null,
    val puzzle: GridPuzzleDef? = null,
    val mission: MissionDef? = null,
    val bossDef: GridDungeonBossDef? = null,
    val rewards: GridRoomRewardDef = GridRoomRewardDef(),
    val rewardCredits: Long = 15L,
    val isFloorExit: Boolean = false,
    val targetFloorIndex: Int? = null,
    val loreSnippet: String? = null,
    @param:androidx.annotation.DrawableRes val backdropResId: Int = R.drawable.img_dungeon_moon_foundry,
    val backdropTintHex: Long = 0x00000000L,
    val environmentTag: String = "Machine Moon Base Interior",
    val isCheckpoint: Boolean = false,
    val checkpointDef: DungeonCheckpointDef? = null,
    val crossFloorConnections: List<CrossFloorConnectionDef> = emptyList(),
    val exclusiveRoomType: String? = null,
    val isOptionalBranch: Boolean = false,
    val isMiniBossRoom: Boolean = false,
    val isAmbientConnectiveRoom: Boolean = false,
    val environmentalLandmarks: List<String> = emptyList(),
    val environmentalObjects: List<DungeonRoomEnvObjectDef> = emptyList(),
    val bossTriggerCondition: DungeonBossTriggerDef? = null,
    val requiredMechanicTags: List<String> = emptyList(),
) {
    val coordLabel: String get() = coordinate.id

    val hasCheckpoint: Boolean get() = isCheckpoint || checkpointDef != null

    val isBossRoom: Boolean
        get() = bossDef != null ||
            category == GridRoomCategory.MINOR_BOSS ||
            category == GridRoomCategory.MAJOR_BOSS ||
            category == GridRoomCategory.FINAL_BOSS

    val isOrdinaryCombatRoom: Boolean
        get() = (category == GridRoomCategory.STANDARD_COMBAT || category == GridRoomCategory.ELITE_COMBAT) &&
            !isBossRoom &&
            mission != null
}

enum class DungeonMapShape(val label: String) {
    RECTANGULAR("Standard Grid"),
    L_SHAPED("L-Shaped Wing"),
    DIAMOND("Diamond Citadel"),
    BRANCHING("Branching Sector"),
    IRREGULAR("Irregular Citadel"),
}

data class GridFloorDef(
    val floorIndex: Int,
    val dungeonId: GridDungeonId,
    val name: String,
    val sectorName: String,
    val loreSummary: String,
    val gridWidth: Int = GridCoordinate.DEFAULT_PLANNING_GRID_SIZE,
    val gridHeight: Int = GridCoordinate.DEFAULT_PLANNING_GRID_SIZE,
    val rooms: Map<String, GridRoomDef>, // Keyed by coordinate ID e.g. "A1"
    val entryCoordId: String,
    val exitCoordId: String,
    val primaryBossDef: GridDungeonBossDef? = null,
    val mapShape: DungeonMapShape = DungeonMapShape.RECTANGULAR,
    val departmentIdentity: String = "",
    val exclusiveRoomTypes: List<String> = emptyList(),
) {
    val effectiveGridWidth: Int
        get() = maxOf(gridWidth, (rooms.values.maxOfOrNull { it.coordinate.col + 1 } ?: 1))

    val effectiveGridHeight: Int
        get() = maxOf(gridHeight, (rooms.values.maxOfOrNull { it.coordinate.row + 1 } ?: 1))

    fun roomAt(coordId: String): GridRoomDef? = rooms[coordId]

    fun roomAt(col: Int, row: Int): GridRoomDef? {
        val coord = GridCoordinate(col, row)
        return rooms[coord.id]
    }

    fun checkpointRooms(): List<GridRoomDef> = rooms.values.filter { it.hasCheckpoint }

    fun optionalBranchRooms(): List<GridRoomDef> = rooms.values.filter { it.isOptionalBranch }

    fun crossFloorLinks(): List<Pair<GridRoomDef, CrossFloorConnectionDef>> =
        rooms.values.flatMap { room -> room.crossFloorConnections.map { link -> room to link } }

    fun layoutFingerprint(): String =
        rooms.values
            .sortedWith(compareBy({ it.coordinate.row }, { it.coordinate.col }))
            .joinToString("|") { "${it.coordLabel}:${it.connections.sortedBy { d -> d.name }.joinToString(",") { d -> d.name.first().toString() }}" }
}

// ============================================================================================
// DUNGEON-BOUND ITEMS & INVENTORY MANAGEMENT
// ============================================================================================

enum class DungeonBoundItemType {
    TEMPORARY, // Removed when player exits dungeon
    WEEKLY,    // Persists across multiple visits in the same weekly cycle
    PERMANENT, // Direct account-level rewards
}

data class DungeonBoundItemDef(
    val id: String,
    val name: String,
    val type: DungeonBoundItemType,
    val description: String,
    val iconTag: String = "KEY",
)

object DungeonBoundItemCatalog {
    const val LEGACY_OPTIC_SYNC_PRISM_ID = "ditem_optic_prism"

    // Weekly puzzle tools (persist across multiple visits within the active ISO week; cleared on weekly reset)
    val FOUNDRY_VALVE_WRENCH = DungeonBoundItemDef(
        id = "ditem_foundry_wrench",
        name = "Foundry Valve Wrench",
        type = DungeonBoundItemType.WEEKLY,
        description = "Heavy machine-cut wrench used to adjust Sector 1 high-pressure steam valves and unlock Klank & Orbus's pressure gate.",
        iconTag = "TOOL",
    )
    val CIRCUIT_RELAY_FUSE = DungeonBoundItemDef(
        id = "ditem_relay_fuse",
        name = "Cog Relay Fuse",
        type = DungeonBoundItemType.WEEKLY,
        description = "Superconducting ceramic fuse required to complete the Sector 2 power conduit and unlock Prince Sprocket's assembly gate.",
        iconTag = "FUSE",
    )
    val TURRET_DECRYPTION_CHIP = DungeonBoundItemDef(
        id = "ditem_turret_chip",
        name = "Cyber-Artillery Decryption Chip",
        type = DungeonBoundItemType.WEEKLY,
        description = "Targeting override chip taken from Quadrafighter avionics to disarm Sector 3 perimeter lasers.",
        iconTag = "CHIP",
    )
    val ARENA_OVERLOAD_CELL = DungeonBoundItemDef(
        id = "ditem_arena_cell",
        name = "Arena Power Overload Cell",
        type = DungeonBoundItemType.WEEKLY,
        description = "High-voltage kinetic capacitor used to overload Prince Gasket's armor grid.",
        iconTag = "CELL",
    )
    val IMPERIAL_FREQUENCY_KEY = DungeonBoundItemDef(
        id = "ditem_imperial_frequency_key",
        name = "Imperial Frequency Key",
        type = DungeonBoundItemType.WEEKLY,
        description = "Calibrated magenta/gold harmonic key recovered from Sector 5 telemetry. Enables instant override on Queen Machina's Monocle Shield.",
        iconTag = "KEY",
    )

    // Backwards-compatible alias pointing to the unified Imperial Frequency Key
    val OPTIC_SYNC_PRISM: DungeonBoundItemDef = IMPERIAL_FREQUENCY_KEY

    // Permanent progression credentials (immune to weekly resets)
    val IMPERIAL_ROYAL_KEYCARD = DungeonBoundItemDef(
        id = "ditem_weekly_imperial_keycard",
        name = "Imperial Royal Keycard",
        type = DungeonBoundItemType.PERMANENT,
        description = "Permanent royal crest credential dropped by Queen Machina. Persists across weekly resets to unlock Mondo's Deep Vault, Floor 6 Transit, and Damocles Seal override.",
        iconTag = "CREST",
    )
    val MONDO_VAULT_DECREE = DungeonBoundItemDef(
        id = "ditem_weekly_mondo_decree",
        name = "Damocles Seal of Authority",
        type = DungeonBoundItemType.PERMANENT,
        description = "Permanent golden royal decree recovered from King Mondo. Unlocks the Super Zeo Crystal Altar and East Citadel Wing.",
        iconTag = "SEAL",
    )

    val allItems: List<DungeonBoundItemDef> = listOf(
        FOUNDRY_VALVE_WRENCH,
        CIRCUIT_RELAY_FUSE,
        TURRET_DECRYPTION_CHIP,
        ARENA_OVERLOAD_CELL,
        IMPERIAL_FREQUENCY_KEY,
        IMPERIAL_ROYAL_KEYCARD,
        MONDO_VAULT_DECREE,
    )

    fun byId(id: String): DungeonBoundItemDef? {
        val normalizedId = if (id == LEGACY_OPTIC_SYNC_PRISM_ID) IMPERIAL_FREQUENCY_KEY.id else id
        return allItems.find { it.id == normalizedId }
    }
}

data class GridSecretClueDef(
    val secretRoomId: String,
    val floorIndex: Int,
    val sourceRoomId: String,
    val clueTitle: String,
    val cluePrompt: String,
    val discoveryLog: String,
)

object GridSecretClueCatalog {
    val allClues: List<GridSecretClueDef> = listOf(
        GridSecretClueDef(
            secretRoomId = "M1_B3",
            floorIndex = 1,
            sourceRoomId = "M1_B2",
            clueTitle = "Thermal Vent Grating",
            cluePrompt = "Warm foundry exhaust leaks through a welded seam along the southern wall.",
            discoveryLog = "Exposed Hidden Heat Vent Conduit [B3] beneath the slag furnace.",
        ),
        GridSecretClueDef(
            secretRoomId = "M1_C4",
            floorIndex = 1,
            sourceRoomId = "M1_B4",
            clueTitle = "Bolted Service Hatch",
            cluePrompt = "Old maintenance schematics mark a sealed emergency cache east of the press.",
            discoveryLog = "Unbolted Forgotten Maintenance Supply Cache [C4].",
        ),
        GridSecretClueDef(
            secretRoomId = "M1_E3",
            floorIndex = 1,
            sourceRoomId = "M1_D3",
            clueTitle = "Welded Magma Chute",
            cluePrompt = "An unlit chute behind the slag gantry hides a recessed maintenance crawlway.",
            discoveryLog = "Revealed Slag Chute Secret Overlook [E3] beside the lift corridor.",
        ),
        GridSecretClueDef(
            secretRoomId = "M2_A2",
            floorIndex = 2,
            sourceRoomId = "M2_A1",
            clueTitle = "Pulsing Conduit Seam",
            cluePrompt = "Residual Zord power arcs faintly through an unmarked floor plate to the south.",
            discoveryLog = "Uncovered Dormant Zord Battery Alcove [A2].",
        ),
        GridSecretClueDef(
            secretRoomId = "M2_E3",
            floorIndex = 2,
            sourceRoomId = "M2_E2",
            clueTitle = "Archived Schematic Alcove",
            cluePrompt = "Sprocket's vault blueprints conceal a false rear bulkhead facing south.",
            discoveryLog = "Opened Auxiliary Blueprint Chamber [E3].",
        ),
        GridSecretClueDef(
            secretRoomId = "M3_A2",
            floorIndex = 3,
            sourceRoomId = "M3_A1",
            clueTitle = "Hangar Blast Door",
            cluePrompt = "A decommissioned Quadrafighter bay hatch sits recessed behind coolant tanks.",
            discoveryLog = "Unlocked Quadrafighter Salvage Dock [A2].",
        ),
        GridSecretClueDef(
            secretRoomId = "M3_E3",
            floorIndex = 3,
            sourceRoomId = "M3_E2",
            clueTitle = "Telemetry Blackbox Panel",
            cluePrompt = "Shadow telemetry fiber trails behind a decoy circuit cabinet on the south wall.",
            discoveryLog = "Exposed Imperial Spy Surveillance Room [E3].",
        ),
        GridSecretClueDef(
            secretRoomId = "M4_A2",
            floorIndex = 4,
            sourceRoomId = "M4_A1",
            clueTitle = "Challenger Locker Panel",
            cluePrompt = "A concealed gladiator weapon rack hums behind the arena staging armor wall.",
            discoveryLog = "Revealed Arena Champion Armory [A2].",
        ),
        GridSecretClueDef(
            secretRoomId = "M4_C4",
            floorIndex = 4,
            sourceRoomId = "M4_D4",
            clueTitle = "Gilded Trophy Seam",
            cluePrompt = "Scratch marks beneath Prince Gasket's plinth indicate a sliding vault west.",
            discoveryLog = "Opened Gasket's Private Trophy Chamber [C4].",
        ),
        GridSecretClueDef(
            secretRoomId = "M5_A2",
            floorIndex = 5,
            sourceRoomId = "M5_A1",
            clueTitle = "Encrypted Carrier Relay",
            cluePrompt = "Magenta carrier whispers emanate from an unmarked subspace conduit south.",
            discoveryLog = "Accessed Royal Subspace Comms Terminal [A2].",
        ),
        GridSecretClueDef(
            secretRoomId = "M5_F2",
            floorIndex = 5,
            sourceRoomId = "M5_E2",
            clueTitle = "Hidden Spire Partition",
            cluePrompt = "Star-chart projections align on a hidden eastern hatch beneath the spire dome.",
            discoveryLog = "Revealed Imperial Cog Observatory [F2].",
        ),
        GridSecretClueDef(
            secretRoomId = "M6_C1",
            floorIndex = 6,
            sourceRoomId = "M6_B1",
            clueTitle = "Imperial Vault Crevice",
            cluePrompt = "Royal keycard receptors glint within the recessed stonework east of the phalanx.",
            discoveryLog = "Located Mondo's Deep Vault [C1] — Imperial Royal Keycard required to enter.",
        ),
        GridSecretClueDef(
            secretRoomId = "M6_D3",
            floorIndex = 6,
            sourceRoomId = "M6_D2",
            clueTitle = "Zeo Crystal Harmonic Seam",
            cluePrompt = "Resonant Zeo chimes vibrate through the southern observatory floorplate.",
            discoveryLog = "Revealed Hidden Zeo Resonance Vault [D3].",
        ),
    )

    fun clueForSourceRoom(roomId: String): GridSecretClueDef? =
        allClues.find { it.sourceRoomId == roomId }

    fun clueForSecretRoom(secretRoomId: String): GridSecretClueDef? =
        allClues.find { it.secretRoomId == secretRoomId }
}

// ============================================================================================
// DUNGEON MODIFIERS
// ============================================================================================

data class GridDungeonModifierDef(
    val id: String,
    val name: String,
    val description: String,
    val enemyBuffSummary: String,
    val bonusCreditMultiplier: Float,
)

object GridDungeonModifierCatalog {
    val moonBaseModifiers: List<GridDungeonModifierDef> = listOf(
        GridDungeonModifierDef(
            id = "mod_automated_defenses",
            name = "Automated Defense Grids",
            description = "Fortress automated sensors shield all Machine Empire units with active defensive matrixes.",
            enemyBuffSummary = "+18% Enemy DEF & 10% Damage Barrier",
            bonusCreditMultiplier = 0.25f,
        ),
        GridDungeonModifierDef(
            id = "mod_reinforced_armor",
            name = "Reinforced Imperial Cog Armor",
            description = "High-density steel alloy plates reduce physical impact and piercing force.",
            enemyBuffSummary = "Enemies resist 20% Slash & Pierce Damage",
            bonusCreditMultiplier = 0.25f,
        ),
        GridDungeonModifierDef(
            id = "mod_production_reinforcements",
            name = "Overclocked Assembly Lines",
            description = "Foundries operate at maximum capacity, deploying rapid Cog vanguard units.",
            enemyBuffSummary = "+1 Extra Cog Guard in Standard & Elite Battles",
            bonusCreditMultiplier = 0.30f,
        ),
        GridDungeonModifierDef(
            id = "mod_power_disruption",
            name = "Subspace Power Jammer",
            description = "Machine Empire electromagnetic jamming dampens Ranger Morphin Grid telemetry.",
            enemyBuffSummary = "Rangers start with -5 EP & take 10% more Shock damage",
            bonusCreditMultiplier = 0.35f,
        ),
    )
}

// ============================================================================================
// RUNTIME DUNGEON SESSION STATE
// ============================================================================================

data class GridDungeonSessionState(
    val dungeonId: GridDungeonId = GridDungeonId.MACHINE_MOON_BASE,
    val currentFloorIndex: Int = 1,
    val currentCoordId: String = "A1",
    val selectedCoordId: String = "A1",
    val temporaryInventoryItemIds: Set<String> = emptySet(),
    val weeklyInventoryItemIds: Set<String> = emptySet(),
    val clearedRoomIdsThisRun: Set<String> = emptySet(),
    val defeatedBossIdsThisRun: Set<String> = emptySet(),
    val solvedPuzzleIdsThisRun: Set<String> = emptySet(),
    val selectedDifficulty: StoryDifficulty = StoryDifficulty.NORMAL,
    val activeModifierIds: Set<String> = emptySet(),
    val isKingMondoDefeatedThisRun: Boolean = false,
    val isPostBossFreeRoamActive: Boolean = false,
    val mapZoomLevel: Float = 1.0f,
    val isMapFullscreen: Boolean = false,
    val showLegendOverlay: Boolean = false,
) {
    val currentFullRoomId: String get() = "M${currentFloorIndex}_$currentCoordId"

    fun hasTemporaryItem(itemId: String): Boolean = itemId in temporaryInventoryItemIds
    fun hasWeeklyItem(itemId: String): Boolean = itemId in weeklyInventoryItemIds
    fun hasAnyItem(itemId: String): Boolean = hasTemporaryItem(itemId) || hasWeeklyItem(itemId)

    fun isRoomCleared(roomId: String): Boolean = roomId in clearedRoomIdsThisRun
    fun isPuzzleSolved(puzzleId: String): Boolean = puzzleId in solvedPuzzleIdsThisRun
    fun isBossDefeated(bossId: String): Boolean = bossId in defeatedBossIdsThisRun
}
