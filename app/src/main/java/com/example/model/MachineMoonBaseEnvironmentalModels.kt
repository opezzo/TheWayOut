package com.example.model

import androidx.compose.ui.graphics.Color

/**
 * The five locked Zeo signature environmental mechanics for Machine Moon Base.
 *
 * Exact symbol-to-mechanic assignments (locked):
 * 1 = Pink horizontal oval -> Steam valves and pressure regulation
 * 2 = Yellow two stacked rounded horizontal rectangles -> Power routing
 * 3 = Blue triangle -> Targeting systems
 * 4 = Green rectangle -> Voltage overload
 * 5 = Red star -> Optical frequency synchronization
 */
enum class ZeoSignatureMechanic(
    val digit: Int,
    val symbolName: String,
    val mechanicName: String,
    val shortLabel: String,
    val colorName: String,
    val accentColor: Color,
    val secondaryGlow: Color,
    val primaryFloorIndex: Int,
    val gridPuzzleType: GridPuzzleType,
    val instructionalSummary: String,
) {
    PINK_STEAM_VALVES(
        digit = 1,
        symbolName = "Pink Horizontal Oval",
        mechanicName = "Steam Valves & Pressure Regulation",
        shortLabel = "Steam Pressure",
        colorName = "Pink",
        accentColor = Color(0xFFEC4899),
        secondaryGlow = Color(0xFFFF70B8),
        primaryFloorIndex = 1,
        gridPuzzleType = GridPuzzleType.STEAM_VALVES,
        instructionalSummary = "Vent and balance pressurized foundry steam manifolds to clear thermal hazards and actuate pneumatic locks.",
    ),
    YELLOW_POWER_ROUTING(
        digit = 2,
        symbolName = "Yellow Stacked Horizontal Bars",
        mechanicName = "Power Routing",
        shortLabel = "Power Routing",
        colorName = "Yellow",
        accentColor = Color(0xFFFACC15),
        secondaryGlow = Color(0xFFFFF066),
        primaryFloorIndex = 2,
        gridPuzzleType = GridPuzzleType.POWER_ROUTING,
        instructionalSummary = "Redirect factory conduits and bus relays to energize dormant bulkheads, lifts, and remote substations.",
    ),
    BLUE_TARGETING_SYSTEMS(
        digit = 3,
        symbolName = "Blue Triangle",
        mechanicName = "Targeting Systems",
        shortLabel = "Targeting Systems",
        colorName = "Blue",
        accentColor = Color(0xFF2563EB),
        secondaryGlow = Color(0xFF60A5FA),
        primaryFloorIndex = 3,
        gridPuzzleType = GridPuzzleType.TARGETING_SYSTEM,
        instructionalSummary = "Calibrate or scramble artillery rangefinders, fire-control sensors, and tracking arrays.",
    ),
    GREEN_VOLTAGE_OVERLOAD(
        digit = 4,
        symbolName = "Green Rectangle",
        mechanicName = "Voltage Overload",
        shortLabel = "Voltage Overload",
        colorName = "Green",
        accentColor = Color(0xFF16A34A),
        secondaryGlow = Color(0xFF4ADE80),
        primaryFloorIndex = 4,
        gridPuzzleType = GridPuzzleType.VOLTAGE_OVERLOAD,
        instructionalSummary = "Surge high-tension capacitor banks past safe tolerance to blow arena breakers and shatter shielded circuits.",
    ),
    RED_OPTICAL_SYNC(
        digit = 5,
        symbolName = "Red Five-Point Star",
        mechanicName = "Optical Frequency Synchronization",
        shortLabel = "Optical Sync",
        colorName = "Red",
        accentColor = Color(0xFFDC2626),
        secondaryGlow = Color(0xFFF87171),
        primaryFloorIndex = 5,
        gridPuzzleType = GridPuzzleType.OPTIC_FREQUENCY_SYNC,
        instructionalSummary = "Align prism relays and harmonic optical emitters along exact phase frequencies to pierce imperial light-locks.",
    );

    companion object {
        fun fromDigit(digit: Int): ZeoSignatureMechanic? = entries.firstOrNull { it.digit == digit }

        fun fromPuzzleType(type: GridPuzzleType): ZeoSignatureMechanic =
            entries.first { it.gridPuzzleType == type }

        /**
         * Established floor-level boss signature mechanic counts (reusable by Prompt 3 boss encounters):
         * - Floors 1–3: 1 signature mechanic each
         * - Floor 4: 2 signature mechanics
         * - Floor 5 (Queen Machina): 3 signature mechanics
         * - Floor 6 (King Mondo): all 5 signature mechanics
         */
        fun bossSignatureMechanicsForFloor(floorIndex: Int): List<ZeoSignatureMechanic> = when (floorIndex) {
            1 -> listOf(PINK_STEAM_VALVES)
            2 -> listOf(YELLOW_POWER_ROUTING)
            3 -> listOf(BLUE_TARGETING_SYSTEMS)
            4 -> listOf(GREEN_VOLTAGE_OVERLOAD, YELLOW_POWER_ROUTING)
            5 -> listOf(RED_OPTICAL_SYNC, BLUE_TARGETING_SYSTEMS, GREEN_VOLTAGE_OVERLOAD)
            6 -> entries.toList()
            else -> emptyList()
        }
    }
}

/**
 * Secondary supporting facility mechanisms distinct from the five Zeo signature mechanics.
 * These are flexible tools usable alongside any signature mechanic on any floor.
 */
enum class SupportingMechanismKind(val label: String) {
    BUTTON("Control Button"),
    SWITCH("Toggle Switch"),
    LEVER("Mechanical Lever"),
    SECURITY_KEY("Keycard / Security Lock"),
    TERMINAL("Diagnostic Terminal"),
    ENERGY_CELL("Removable Energy Cell"),
    MOVABLE_COMPONENT("Movable Assembly"),
    SURVEILLANCE_CAMERA("Security Camera"),
    TURRET_CONTROL("Turret Fire-Control Link"),
    POWER_GATE("Power Routing Gate"),
    REMOTE_RELAY("Remote Sector Relay"),
    DOOR_OVERRIDE("Bulkhead Override"),
}

enum class RoomEnvObjectCategory(val label: String) {
    DESTRUCTIBLE("Destructible Prop"),
    INTERACTIVE_MACHINERY("Interactive Machinery"),
    SECRET_MECHANISM("Secret Mechanism"),
    PUZZLE_COMPONENT("Puzzle Component"),
    COMBAT_RELATED("Combat Tactical System"),
}

enum class EnvObjectVisualCondition(val label: String) {
    INTACT("Intact"),
    ACTIVE("Active / Engaged"),
    POWERED_OFF("Powered Down"),
    DESTROYED("Destroyed"),
    REPAIRED("Repaired"),
    UNLOCKED("Unlocked / Open"),
    SEALED("Sealed"),
    PEDESTAL_EMPTY("Empty Mounting"),
    PEDESTAL_RESONATING("Weapon Mounted — Resonating"),
}

enum class EnvObjectPersistencePolicy {
    /** Once triggered/destroyed/opened, stays in that state until weekly ISO reset. */
    PERMANENT_UNTIL_WEEKLY_RESET,
    /** Can be damaged/destroyed and subsequently repaired/restored (or vice versa) during the week. */
    REPAIRABLE_RESTORABLE,
    /** Can be toggled ON/OFF reversibly across rooms and floors within the weekly run. */
    TOGGLEABLE_REVERSIBLE,
}

/**
 * Ranger color parameter for environmental object interaction matching.
 */
enum class RangerColorTag(val label: String) {
    RED("Red"),
    BLUE("Blue"),
    GREEN("Green"),
    YELLOW("Yellow"),
    PINK("Pink"),
    BLACK("Black"),
    WHITE("White"),
    GOLD("Gold"),
    SILVER("Silver"),
    PURPLE("Purple"),
    ORANGE("Orange"),
    SHADOW("Shadow");

    companion object {
        fun resolveForRanger(ranger: RangerDef): RangerColorTag {
            val key = "${ranger.id}_${ranger.name}".lowercase()
            return when {
                "pink" in key -> PINK
                "white" in key -> WHITE
                "silver" in key -> SILVER
                "purple" in key || "violet" in key -> PURPLE
                "orange" in key -> ORANGE
                "shadow" in key -> SHADOW
                "gold" in key || "solaris" in key || "auric" in key -> GOLD
                "black" in key || "phantom" in key || "magna" in key -> BLACK
                "yellow" in key -> YELLOW
                "green" in key -> GREEN
                "blue" in key || "navy" in key || "aqua" in key || "cyan" in key -> BLUE
                "red" in key || "crimson" in key || "quantum" in key -> RED
                else -> when (ranger.gemColor) {
                    GemColor.RED -> RED
                    GemColor.BLUE -> BLUE
                    GemColor.GREEN -> GREEN
                    GemColor.YELLOW -> YELLOW
                    GemColor.BLACK -> BLACK
                    GemColor.GOLD -> GOLD
                }
            }
        }
    }
}

/**
 * Six-parameter Ranger capability predicate evaluated against the player's selected
 * dungeon team (`profile.squadIds`). A single eligible Ranger on the team satisfies it.
 *
 * Parameters:
 * 1. Ranger color (`requiredColors`)
 * 2. Combat archetype (`requiredArchetypes`)
 * 3. Status effect capability (`requiredStatusEffects`)
 * 4. Ranged capability (`requiresRanged`)
 * 5. Melee capability (`requiresMelee`)
 * 6. Grid Power capability (`requiresGridPower`)
 */
data class RangerCapabilityPredicate(
    val requiredColors: Set<RangerColorTag> = emptySet(),
    val requiredArchetypes: Set<CombatArchetype> = emptySet(),
    val requiredStatusEffects: Set<StatusEffectType> = emptySet(),
    val requiresRanged: Boolean = false,
    val requiresMelee: Boolean = false,
    val requiresGridPower: Boolean = false,
) {
    val isUnrestricted: Boolean
        get() = requiredColors.isEmpty() &&
            requiredArchetypes.isEmpty() &&
            requiredStatusEffects.isEmpty() &&
            !requiresRanged &&
            !requiresMelee &&
            !requiresGridPower

    fun describeRequirements(): String {
        if (isUnrestricted) return "Any Dungeon Team Ranger"
        val parts = mutableListOf<String>()
        if (requiredColors.isNotEmpty()) {
            parts += "${requiredColors.joinToString("/") { it.label }} Ranger"
        }
        if (requiredArchetypes.isNotEmpty()) {
            parts += requiredArchetypes.joinToString("/") { it.displayName }
        }
        if (requiredStatusEffects.isNotEmpty()) {
            parts += "${requiredStatusEffects.joinToString("/") { it.label }} Effect"
        }
        if (requiresRanged) parts += "Ranged Attack"
        if (requiresMelee) parts += "Melee Attack"
        if (requiresGridPower) parts += "Unlocked Grid Power"
        return parts.joinToString(" + ")
    }
}

data class InteractionResourceCost(
    val powerCoins: Long = 0L,
    val gridCredits: Long = 0L,
    val zordMaterials: Long = 0L,
    val requiredItemId: String? = null,
) {
    val hasCost: Boolean
        get() = powerCoins > 0L || gridCredits > 0L || zordMaterials > 0L || !requiredItemId.isNullOrBlank()

    fun describe(): String {
        val parts = mutableListOf<String>()
        if (powerCoins > 0L) parts += "$powerCoins Power Coins"
        if (gridCredits > 0L) parts += "$gridCredits Grid Credits"
        if (zordMaterials > 0L) parts += "$zordMaterials Zord Materials"
        if (!requiredItemId.isNullOrBlank()) {
            val itemName = DungeonBoundItemCatalog.byId(requiredItemId)?.name ?: requiredItemId
            parts += "Requires $itemName"
        }
        return if (parts.isEmpty()) "No resource cost" else parts.joinToString(" • ")
    }
}

enum class EnvInteractionOutcomeKind {
    ACTIVATE,
    DEACTIVATE_TOGGLE,
    DESTROY,
    REPAIR,
    UNLOCK_PASSAGE,
    INSPECT_DISCOVER,
    INCOMPATIBLE_ATTEMPT,
}

data class EnvIncorrectConsequence(
    val message: String,
    val squadChipDamagePct: Float = 0f,
    val alertFeedback: String = "",
)

data class RangerInteractionMethod(
    val id: String,
    val label: String,
    val actionDescription: String,
    val predicate: RangerCapabilityPredicate = RangerCapabilityPredicate(),
    val resourceCost: InteractionResourceCost = InteractionResourceCost(),
    val outcomeKind: EnvInteractionOutcomeKind = EnvInteractionOutcomeKind.ACTIVATE,
    val resultingCondition: EnvObjectVisualCondition = EnvObjectVisualCondition.ACTIVE,
    val isValidForObject: Boolean = true,
    val successFeedback: String,
    val incorrectConsequence: EnvIncorrectConsequence? = null,
    val rewardCredits: Long = 0L,
    val rewardCoins: Long = 0L,
    val grantItemId: String? = null,
    val remoteTargetSystemKey: String? = null,
    val remoteTargetRoomId: String? = null,
    val remoteTargetFloorIndex: Int? = null,
    val remoteEffectSummary: String? = null,
    val journalDiscoverySummary: String? = null,
    val requiresObjectCondition: EnvObjectVisualCondition? = null,
)

/**
 * Interactive environmental object blended naturally into a Machine Moon Base room's scenery.
 * No glowing highlights or puzzle markers are shown prior to player selection/inspection.
 */
data class DungeonInteractiveObjectDef(
    val id: String,
    val roomId: String,
    val floorIndex: Int,
    val sceneryLabel: String,
    val inspectedName: String,
    val inspectedDescription: String,
    val category: RoomEnvObjectCategory,
    val signatureMechanic: ZeoSignatureMechanic? = null,
    val secondarySignatureMechanics: List<ZeoSignatureMechanic> = emptyList(),
    val supportingMechanism: SupportingMechanismKind? = null,
    val persistencePolicy: EnvObjectPersistencePolicy = EnvObjectPersistencePolicy.PERMANENT_UNTIL_WEEKLY_RESET,
    val initialCondition: EnvObjectVisualCondition = EnvObjectVisualCondition.INTACT,
    /** Normalized position on the room scenery stage (0f..1f) so it blends naturally into scenery. */
    val stageXFraction: Float = 0.5f,
    val stageYFraction: Float = 0.55f,
    val silhouetteKind: String = "machinery",
    val methods: List<RangerInteractionMethod> = emptyList(),
    /** Optional prerequisite remote system key that must be active (possibly from another room/floor). */
    val requiresRemoteSystemKey: String? = null,
    val requiresRemoteSystemHint: String? = null,
    /** Optional Prompt 3 combat hook key (e.g., disabling a room turret or weakening boss shields). */
    val combatEffectKey: String? = null,
    val combatEffectSummary: String? = null,
    val isCriticalPath: Boolean = false,
    /** Optional side puzzle ID whose environmental clue is revealed upon inspecting/interacting with this object. */
    val linkedOptionalPuzzleId: String? = null,
    /** Optional Zeo cipher console ID whose environmental clue is revealed upon inspecting/interacting with this object. */
    val linkedCipherConsoleId: String? = null,
)

enum class EnvPuzzleOrderMode {
    EXACT_SEQUENCE,
    ANY_ORDER,
}

enum class EnvPuzzleFailureResponse(val label: String) {
    FULL_RESET("Full Sequence Reset"),
    PARTIAL_RESET("Last Step Reverted"),
    ALLOW_CORRECTION("Correction Allowed"),
    TRIGGER_CONSEQUENCE("Vent Hazard Consequence"),
}

enum class PuzzleImportance {
    /** Unlimited attempts; never locks player out of progression. */
    CRITICAL_PROGRESSION,
    /** Strict 3-strike lockout per ISO week; never blocks critical progression or unrelated room rewards. */
    OPTIONAL_SIDE,
}

/**
 * Optional side puzzle with deterministic solution, order rule, specific failure response,
 * and strict 3-strike weekly lockout rule.
 */
data class OptionalSidePuzzleDef(
    val id: String,
    val roomId: String,
    val floorIndex: Int,
    val title: String,
    val description: String,
    val primaryMechanic: ZeoSignatureMechanic,
    val secondaryMechanics: List<ZeoSignatureMechanic> = emptyList(),
    val supportingMechanism: SupportingMechanismKind? = null,
    val orderMode: EnvPuzzleOrderMode,
    val failureResponse: EnvPuzzleFailureResponse,
    val stepLabels: List<String>,
    val solutionStepIndices: List<Int>,
    val failureConsequenceNote: String,
    val rewardCredits: Long,
    val rewardCoins: Long,
    val rewardItemId: String? = null,
    val remoteUnlockKey: String? = null,
    val remoteUnlockDescription: String? = null,
    val clueSourceRoomId: String = "",
    val clueObjectId: String = "",
    val clueSummary: String = "",
    val importance: PuzzleImportance = PuzzleImportance.OPTIONAL_SIDE,
) {
    companion object {
        const val MAX_OPTIONAL_STRIKES: Int = 3
    }
}

/**
 * Retro-computer-style 5-digit Zeo symbol cipher console.
 * Strictly separate from the 5 Zeo signature environmental mechanics.
 */
data class ZeoCipherConsoleDef(
    val id: String,
    val roomId: String,
    val floorIndex: Int,
    val consoleTitle: String,
    val locationFlavor: String,
    val normalCode: List<Int>,
    val clueSourceRoomId: String,
    val clueSummary: String,
    val clueObjectId: String = "",
    val normalRewardCredits: Long,
    val normalRewardCoins: Long,
    val normalUnlockKey: String,
    val normalUnlockSummary: String,
)

enum class ZeoSecretOverrideRewardKind {
    ZEO_GOLD_SHARDS,
    SQUAD_SMALL_HEAL,
    CREDITS_AND_COINS,
}

/**
 * Undisclosed secret override code enterable on any 5-digit Zeo cipher console.
 * NEVER disclosed via hints, UI text, map markers, tutorials, or pre-activation indicators.
 */
data class ZeoSecretOverrideDef(
    val id: String,
    val code: List<Int>,
    val rewardKind: ZeoSecretOverrideRewardKind,
    val zeoGoldShards: Long = 0L,
    val healLivingPct: Float = 0f,
    val rewardCredits: Long = 0L,
    val rewardCoins: Long = 0L,
    val activationMessage: String,
    val journalTitle: String,
)

/**
 * One of six secret weapon pedestals (one per floor), each mapped to a unique Machine Weapon.
 */
data class WeaponPedestalDef(
    val id: String,
    val roomId: String,
    val floorIndex: Int,
    val requiredWeaponId: String,
    val sceneryLabel: String,
    val inspectedName: String,
    val inspectedDescription: String,
    val stageXFraction: Float,
    val stageYFraction: Float,
)

data class ZeoCrystalUnlockStatus(
    val placedPedestalFloorIndices: Set<Int>,
    val totalPedestalsRequired: Int,
    val isKingMondoDefeated: Boolean,
    val isSanctumUnlocked: Boolean,
    val isZeoCrystalAuraOwned: Boolean,
    val isSanctumChestClaimedThisWeek: Boolean,
) {
    val allSixPedestalsPlaced: Boolean get() = placedPedestalFloorIndices.size >= totalPedestalsRequired
}

data class EligibleTeamRanger(
    val rangerId: String,
    val rangerName: String,
    val colorTag: RangerColorTag,
    val archetype: CombatArchetype,
    val matchedReason: String,
)

data class InspectedMethodEligibility(
    val method: RangerInteractionMethod,
    val isEligible: Boolean,
    val eligibleTeamRangers: List<EligibleTeamRanger>,
    val canAffordResources: Boolean,
    val meetsConditionRequirement: Boolean,
    val unavailableReason: String? = null,
)

data class EnvObjectInspectionReport(
    val objectDef: DungeonInteractiveObjectDef,
    val currentCondition: EnvObjectVisualCondition,
    val remotePrerequisiteMet: Boolean,
    val remotePrerequisiteMessage: String?,
    val methodEligibilities: List<InspectedMethodEligibility>,
    val linkedRemoteSystems: List<String>,
    /** Populated ONLY after the player has discovered and logged this object's clue in the Dungeon Journal. */
    val discoveredClueNote: String? = null,
)

data class EnvObjectInteractionResult(
    val updatedProfile: PlayerProfile,
    val succeeded: Boolean,
    val objectId: String,
    val newCondition: EnvObjectVisualCondition,
    val feedbackTitle: String,
    val feedbackMessage: String,
    val isIncompatibleMethod: Boolean = false,
    val squadDamageApplied: Boolean = false,
)

data class OptionalPuzzleAttemptResult(
    val updatedProfile: PlayerProfile,
    val isSolved: Boolean,
    val isLockedOutThisWeek: Boolean,
    val currentStrikes: Int,
    val maxStrikes: Int,
    val retainedProgressSteps: List<Int>,
    val failureResponseApplied: EnvPuzzleFailureResponse?,
    val feedbackTitle: String,
    val feedbackMessage: String,
)

data class CipherSubmitResult(
    val updatedProfile: PlayerProfile,
    val matchedNormalCipher: Boolean,
    val matchedSecretOverride: Boolean,
    val showGoldZeoSymbolConfirmation: Boolean,
    val zeoGoldShardsGranted: Long = 0L,
    val feedbackTitle: String,
    val feedbackMessage: String,
)

data class PedestalPlacementResult(
    val updatedProfile: PlayerProfile,
    val placed: Boolean,
    val pedestalId: String,
    val weaponName: String,
    val totalPlacedThisWeek: Int,
    val feedbackMessage: String,
)

data class ZeoSanctumClaimResult(
    val updatedProfile: PlayerProfile,
    val claimed: Boolean,
    val keysGranted: Long = 0L,
    val auraUnlocked: Boolean = false,
    val feedbackMessage: String,
)

enum class DungeonJournalCategory(val label: String) {
    CHECKPOINTS("Checkpoints"),
    MECHANICS_AND_CONTROLS("Remote Systems & Controls"),
    PUZZLES_AND_CIPHERS("Puzzles & Ciphers"),
    SECRETS_AND_PEDESTALS("Secrets & Weapon Pedestals"),
    PASSAGES_AND_ROOMS("Passages & Exploration"),
}

data class DungeonJournalEntryView(
    val rawKey: String,
    val category: DungeonJournalCategory,
    val title: String,
    val detail: String,
    val floorIndex: Int? = null,
)
