package com.example.model

import kotlin.math.ceil

/**
 * Pure Kotlin single source of truth for Machine Moon Base Environmental Gameplay (Prompt 2):
 * - 6-parameter Ranger capability matching strictly against the selected dungeon team (`profile.squadIds`)
 * - Interactive room scenery inspection, interaction, state persistence, and remote cross-room/cross-floor controls
 * - Optional side puzzles with exact-sequence / any-order evaluation, varied failure responses,
 *   and strict 3-strike weekly lockout (resets via single existing ISO weekly reset pipeline)
 * - Retro 5-digit Zeo symbol cipher consoles + undisclosed per-console secret override codes
 * - 6 Secret Weapon Pedestals (preserving weapon ownership, enabling golden lighting & Gold Zeo monitors)
 * - Floor 6 Zeo Crystal Sanctum (strictly requiring all 6 pedestals placed AND King Mondo defeated),
 *   Zeo Crystal Aura + Insignia permanent unlock, and exact 10-Key Sanctum Chest
 * - Spoiler-free permanent Dungeon Journal view builder.
 */
object MachineMoonBaseEnvironmentEngine {

    // Temporary weekly state keys stored inside `gridDungeonWeeklyClearedRooms`
    // so the existing `GridDungeonProgressionEngine.applyWeeklyResetIfNeeded` resets them automatically.
    const val KEY_PREFIX_OBJ_COND = "env_cond:"
    const val KEY_PREFIX_OBJ_REWARD = "env_rew:"
    const val KEY_PREFIX_REMOTE_SYS = "env_rem:"
    const val KEY_PREFIX_OPT_PUZ_SOLVED = "opt_solved:"
    const val KEY_PREFIX_OPT_PUZ_STRIKES = "opt_strikes:"
    const val KEY_PREFIX_OPT_PUZ_LOCKED = "opt_locked:"
    const val KEY_PREFIX_OPT_PUZ_PROGRESS = "opt_prog:"
    const val KEY_PREFIX_CIPHER_NORMAL = "cipher_norm:"
    const val KEY_PREFIX_CIPHER_OVERRIDE = "cipher_ov:"
    const val KEY_PREFIX_PEDESTAL_PLACED = "pedestal:"
    const val KEY_SANCTUM_CHEST_CLAIMED = "sanctum_chest:M6_D3"

    // Permanent Dungeon Journal prefixes stored in `gridDungeonJournalEntries` (preserved across weekly resets)
    const val JOURNAL_PREFIX_ENV_LINK = "journal:env_link:"
    const val JOURNAL_PREFIX_OPT_PUZZLE = "journal:opt_puz:"
    const val JOURNAL_PREFIX_OPT_PUZZLE_CLUE = "journal:opt_puz_clue:"
    const val JOURNAL_PREFIX_CIPHER_CLUE = "journal:cipher_clue:"
    const val JOURNAL_PREFIX_CIPHER_SOLVED = "journal:cipher:"
    const val JOURNAL_PREFIX_SECRET_OVERRIDE = "journal:override:"
    const val JOURNAL_PREFIX_PEDESTAL = "journal:pedestal:"
    const val JOURNAL_PREFIX_SANCTUM = "journal:sanctum:"

    fun isOptionalPuzzleClueDiscovered(profile: PlayerProfile, puzzleId: String): Boolean =
        "$JOURNAL_PREFIX_OPT_PUZZLE_CLUE$puzzleId" in profile.gridDungeonJournalEntries

    fun isCipherClueDiscovered(profile: PlayerProfile, consoleId: String): Boolean =
        "$JOURNAL_PREFIX_CIPHER_CLUE$consoleId" in profile.gridDungeonJournalEntries

    // ============================================================================================
    // 1. SIX-PARAMETER RANGER CAPABILITY MATCHING (SELECTED DUNGEON TEAM ONLY)
    // ============================================================================================

    /**
     * Evaluates which Rangers on the player's **selected dungeon team (`profile.squadIds`)** satisfy
     * [predicate]. Non-team Rangers in [ownedRangers] are strictly excluded.
     * Any eligible Ranger on the team satisfies the check — they do not need to be the active slot-0 combatant.
     */
    fun findEligibleTeamRangers(
        profile: PlayerProfile,
        ownedRangers: Map<String, OwnedRanger>,
        predicate: RangerCapabilityPredicate,
    ): List<EligibleTeamRanger> {
        val teamIds = profile.squadIds.distinct()
        if (teamIds.isEmpty()) return emptyList()

        return teamIds.mapNotNull { rangerId ->
            val def = GameCatalog.rangers.firstOrNull { it.id == rangerId } ?: return@mapNotNull null
            val owned = ownedRangers[rangerId]
            val stars = (owned?.stars?.toInt() ?: 1).coerceAtLeast(1)
            val colorTag = RangerColorTag.resolveForRanger(def)
            val archetypeProfile = def.archetypeProfile
            val rangerArchetypes = listOfNotNull(archetypeProfile.primary, archetypeProfile.secondary).toSet()
            val archetype = archetypeProfile.primary

            if (predicate.isUnrestricted) {
                return@mapNotNull EligibleTeamRanger(
                    rangerId = def.id,
                    rangerName = def.name,
                    colorTag = colorTag,
                    archetype = archetype,
                    matchedReason = "Dungeon Team Member",
                )
            }

            val reasons = mutableListOf<String>()

            // Parameter 1: Ranger Color
            if (predicate.requiredColors.isNotEmpty()) {
                if (colorTag !in predicate.requiredColors) return@mapNotNull null
                reasons += "${colorTag.label} Ranger"
            }

            // Parameter 2: Combat Archetype (matches primary or secondary archetype)
            if (predicate.requiredArchetypes.isNotEmpty()) {
                val matchedArchetype = rangerArchetypes.firstOrNull { it in predicate.requiredArchetypes }
                    ?: return@mapNotNull null
                reasons += matchedArchetype.displayName
            }

            val unlockedMoves = def.moves.filter { it.unlockStars <= stars }
            val allSkillStatuses = buildSet {
                unlockedMoves.forEach { move ->
                    move.statusEffect?.let(::add)
                    move.teamBuffStatus?.let(::add)
                }
                def.physical.statusEffect?.let(::add)
                def.melee.statusEffect?.let(::add)
                def.special.statusEffect?.let(::add)
            }

            // Parameter 3: Status Effect capability
            if (predicate.requiredStatusEffects.isNotEmpty()) {
                val matched = predicate.requiredStatusEffects.firstOrNull { it in allSkillStatuses }
                    ?: return@mapNotNull null
                reasons += matched.label
            }

            // Parameter 4: Ranged capability
            if (predicate.requiresRanged) {
                val hasRanged = unlockedMoves.any { it.style == MoveStyle.RANGED }
                if (!hasRanged) return@mapNotNull null
                reasons += "Ranged"
            }

            // Parameter 5: Melee capability
            if (predicate.requiresMelee) {
                val hasMelee = unlockedMoves.any { it.style == MoveStyle.MELEE }
                if (!hasMelee) return@mapNotNull null
                reasons += "Melee"
            }

            // Parameter 6: Grid Power capability (unlocked Grid Power move)
            if (predicate.requiresGridPower) {
                val hasGridPower = unlockedMoves.any { it.isGridPower }
                if (!hasGridPower) return@mapNotNull null
                reasons += "Grid Power"
            }

            EligibleTeamRanger(
                rangerId = def.id,
                rangerName = def.name,
                colorTag = colorTag,
                archetype = archetype,
                matchedReason = reasons.joinToString(" • "),
            )
        }
    }

    fun canAffordResourceCost(
        profile: PlayerProfile,
        cost: InteractionResourceCost,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        if (profile.powerCoins < cost.powerCoins) return false
        if (profile.gridDungeonCredits < cost.gridCredits) return false
        if (profile.zordAlloys < cost.zordMaterials) return false
        if (!cost.requiredItemId.isNullOrBlank()) {
            val held = GridDungeonProgressionEngine.effectiveHeldItems(profile, emptyList(), weekKey)
            val norm = GridDungeonProgressionEngine.normalizeLegacyItemId(cost.requiredItemId)
            if (norm !in held) return false
        }
        return true
    }

    // ============================================================================================
    // 2. ENVIRONMENTAL OBJECT STATE, INSPECTION & INTERACTION
    // ============================================================================================

    fun getObjectCondition(
        profile: PlayerProfile,
        objectDef: DungeonInteractiveObjectDef,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): EnvObjectVisualCondition {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val raw = reset.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_OBJ_COND${objectDef.id}"]
            ?: return objectDef.initialCondition
        return EnvObjectVisualCondition.entries.firstOrNull { it.name == raw } ?: objectDef.initialCondition
    }

    fun isRemoteSystemActive(
        profile: PlayerProfile,
        remoteSystemKey: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return reset.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_REMOTE_SYS$remoteSystemKey"] == weekKey
    }

    fun activeCombatEffectKeys(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Set<String> {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return reset.gridDungeonWeeklyClearedRooms.entries
            .filter { (k, v) -> k.startsWith("${KEY_PREFIX_REMOTE_SYS}combat:") && v == weekKey }
            .map { (k, _) -> k.removePrefix(KEY_PREFIX_REMOTE_SYS) }
            .toSet()
    }

    fun inspectEnvironmentObject(
        profile: PlayerProfile,
        ownedRangers: Map<String, OwnedRanger>,
        objectId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<EnvObjectInspectionReport> {
        val obj = MachineMoonBaseEnvironmentalCatalog.objectById(objectId)
            ?: return Result.failure(IllegalArgumentException("Unknown environmental object: $objectId"))
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val condition = getObjectCondition(reset, obj, weekKey)
        val remoteMet = obj.requiresRemoteSystemKey == null ||
            isRemoteSystemActive(reset, obj.requiresRemoteSystemKey, weekKey)

        val eligibilities = obj.methods.map { method ->
            val teamMatches = findEligibleTeamRangers(reset, ownedRangers, method.predicate)
            val canAfford = canAffordResourceCost(reset, method.resourceCost, weekKey)
            val condMet = method.requiresObjectCondition == null || method.requiresObjectCondition == condition
            val alreadyDonePermanent = obj.persistencePolicy == EnvObjectPersistencePolicy.PERMANENT_UNTIL_WEEKLY_RESET &&
                condition != obj.initialCondition &&
                method.outcomeKind != EnvInteractionOutcomeKind.INCOMPATIBLE_ATTEMPT &&
                method.outcomeKind != EnvInteractionOutcomeKind.INSPECT_DISCOVER

            val reason = when {
                !remoteMet -> obj.requiresRemoteSystemHint ?: "Linked remote control is inactive."
                alreadyDonePermanent -> "Already resolved (${condition.label}) until weekly reset."
                !condMet -> "Requires object state: ${method.requiresObjectCondition.label}."
                teamMatches.isEmpty() -> "Requires ${method.predicate.describeRequirements()} on your Dungeon Team."
                !canAfford -> "Insufficient resources (${method.resourceCost.describe()})."
                else -> null
            }

            InspectedMethodEligibility(
                method = method,
                isEligible = reason == null,
                eligibleTeamRangers = teamMatches,
                canAffordResources = canAfford,
                meetsConditionRequirement = condMet,
                unavailableReason = reason,
            )
        }

        val linkedSystems = buildList {
            obj.requiresRemoteSystemHint?.let {
                val statusLabel = if (remoteMet) "ACTIVE" else "INACTIVE"
                add("Prerequisite [$statusLabel]: $it")
            }
            obj.methods.mapNotNull { it.remoteEffectSummary }.distinct().forEach { add("Remote Link: $it") }
            obj.combatEffectSummary?.let { add("Tactical Effect: $it") }
        }

        // Only reveal a clue note during inspection AFTER the player has actually discovered/logged it.
        val discoveredClueNote = when {
            obj.linkedOptionalPuzzleId != null && isOptionalPuzzleClueDiscovered(reset, obj.linkedOptionalPuzzleId) ->
                MachineMoonBaseEnvironmentalCatalog.optionalPuzzleById(obj.linkedOptionalPuzzleId)
                    ?.clueSummary
                    ?.takeIf { it.isNotBlank() }
            obj.linkedCipherConsoleId != null && isCipherClueDiscovered(reset, obj.linkedCipherConsoleId) ->
                MachineMoonBaseEnvironmentalCatalog.consoleById(obj.linkedCipherConsoleId)
                    ?.clueSummary
                    ?.takeIf { it.isNotBlank() }
            else -> null
        }

        return Result.success(
            EnvObjectInspectionReport(
                objectDef = obj,
                currentCondition = condition,
                remotePrerequisiteMet = remoteMet,
                remotePrerequisiteMessage = if (remoteMet) null else obj.requiresRemoteSystemHint,
                methodEligibilities = eligibilities,
                linkedRemoteSystems = linkedSystems,
                discoveredClueNote = discoveredClueNote,
            ),
        )
    }

    fun executeEnvironmentObjectInteraction(
        profile: PlayerProfile,
        ownedRangers: Map<String, OwnedRanger>,
        objectId: String,
        methodId: String,
        isCombatActive: Boolean = false,
        squadMaxHpByRangerId: Map<String, Int> = emptyMap(),
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<EnvObjectInteractionResult> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Environmental interactions are unavailable during active combat."))
        }
        val obj = MachineMoonBaseEnvironmentalCatalog.objectById(objectId)
            ?: return Result.failure(IllegalArgumentException("Unknown environmental object: $objectId"))
        val method = obj.methods.firstOrNull { it.id == methodId }
            ?: return Result.failure(IllegalArgumentException("Unknown interaction method: $methodId"))

        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val currentCond = getObjectCondition(reset, obj, weekKey)

        if (obj.requiresRemoteSystemKey != null && !isRemoteSystemActive(reset, obj.requiresRemoteSystemKey, weekKey)) {
            return Result.failure(
                IllegalStateException(obj.requiresRemoteSystemHint ?: "Remote facility control must be activated first."),
            )
        }

        if (obj.persistencePolicy == EnvObjectPersistencePolicy.PERMANENT_UNTIL_WEEKLY_RESET &&
            currentCond != obj.initialCondition &&
            method.outcomeKind != EnvInteractionOutcomeKind.INCOMPATIBLE_ATTEMPT &&
            method.outcomeKind != EnvInteractionOutcomeKind.INSPECT_DISCOVER
        ) {
            return Result.failure(IllegalStateException("${obj.inspectedName} is already ${currentCond.label} for this weekly run."))
        }

        if (method.requiresObjectCondition != null && currentCond != method.requiresObjectCondition) {
            return Result.failure(
                IllegalStateException("${method.label} requires ${obj.inspectedName} to be ${method.requiresObjectCondition.label}."),
            )
        }

        val teamMatches = findEligibleTeamRangers(reset, ownedRangers, method.predicate)
        if (teamMatches.isEmpty()) {
            return Result.failure(
                IllegalStateException("No Ranger on your selected Dungeon Team meets: ${method.predicate.describeRequirements()}."),
            )
        }

        if (!canAffordResourceCost(reset, method.resourceCost, weekKey)) {
            return Result.failure(
                IllegalStateException("Insufficient resources (${method.resourceCost.describe()})."),
            )
        }

        // Handle intentionally incompatible method attempt with distinct failure feedback/consequence
        if (!method.isValidForObject || method.outcomeKind == EnvInteractionOutcomeKind.INCOMPATIBLE_ATTEMPT) {
            val consequence = method.incorrectConsequence
            var damagedProfile = reset
            var damageApplied = false
            if (consequence != null && consequence.squadChipDamagePct > 0f && squadMaxHpByRangerId.isNotEmpty()) {
                damagedProfile = applyNonLethalEnvironmentalChipDamage(
                    profile = reset,
                    squadMaxHpByRangerId = squadMaxHpByRangerId,
                    damagePct = consequence.squadChipDamagePct,
                    weekKey = weekKey,
                )
                damageApplied = true
            }
            return Result.success(
                EnvObjectInteractionResult(
                    updatedProfile = damagedProfile,
                    succeeded = false,
                    objectId = obj.id,
                    newCondition = currentCond,
                    feedbackTitle = "INCOMPATIBLE METHOD",
                    feedbackMessage = consequence?.message
                        ?: "${method.label} had no effect on ${obj.inspectedName}.",
                    isIncompatibleMethod = true,
                    squadDamageApplied = damageApplied,
                ),
            )
        }

        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        nextCleared["$KEY_PREFIX_OBJ_COND${obj.id}"] = method.resultingCondition.name

        // Bridge into Prompt 1's DungeonRoomStateChangeKind for full foundation interoperability
        val stateChangeKind = when (method.outcomeKind) {
            EnvInteractionOutcomeKind.DESTROY -> DungeonRoomStateChangeKind.MACHINERY_DESTROYED
            EnvInteractionOutcomeKind.REPAIR -> DungeonRoomStateChangeKind.MACHINERY_REPAIRED
            EnvInteractionOutcomeKind.UNLOCK_PASSAGE -> DungeonRoomStateChangeKind.DOOR_OPENED
            else -> DungeonRoomStateChangeKind.MECHANISM_ACTIVATED
        }
        if (method.outcomeKind == EnvInteractionOutcomeKind.DEACTIVATE_TOGGLE) {
            nextCleared.remove("${stateChangeKind.keyPrefix}${obj.roomId}:${obj.id}")
            method.remoteTargetSystemKey?.let { nextCleared.remove("$KEY_PREFIX_REMOTE_SYS$it") }
        } else {
            nextCleared["${stateChangeKind.keyPrefix}${obj.roomId}:${obj.id}"] = weekKey
            method.remoteTargetSystemKey?.let { nextCleared["$KEY_PREFIX_REMOTE_SYS$it"] = weekKey }
        }

        // Award one-time weekly object reward only once per object per ISO week
        val rewardKey = "$KEY_PREFIX_OBJ_REWARD${obj.id}"
        val alreadyRewarded = nextCleared[rewardKey] == weekKey
        val grantCredits = if (!alreadyRewarded && method.rewardCredits > 0L) method.rewardCredits else 0L
        val grantCoins = if (!alreadyRewarded && method.rewardCoins > 0L) method.rewardCoins else 0L
        if (grantCredits > 0L || grantCoins > 0L) {
            nextCleared[rewardKey] = weekKey
        }

        val nextItems = if (!method.grantItemId.isNullOrBlank()) {
            (reset.gridDungeonWeeklyItems + method.grantItemId).distinct()
        } else {
            reset.gridDungeonWeeklyItems
        }

        val discoveredJournalKey = when {
            method.outcomeKind == EnvInteractionOutcomeKind.INSPECT_DISCOVER && !obj.linkedOptionalPuzzleId.isNullOrBlank() ->
                "$JOURNAL_PREFIX_OPT_PUZZLE_CLUE${obj.linkedOptionalPuzzleId}"
            method.outcomeKind == EnvInteractionOutcomeKind.INSPECT_DISCOVER && !obj.linkedCipherConsoleId.isNullOrBlank() ->
                "$JOURNAL_PREFIX_CIPHER_CLUE${obj.linkedCipherConsoleId}"
            !method.journalDiscoverySummary.isNullOrBlank() ->
                "$JOURNAL_PREFIX_ENV_LINK${obj.id}"
            else -> null
        }
        val nextJournal = if (discoveredJournalKey != null) {
            (reset.gridDungeonJournalEntries + discoveredJournalKey).distinct()
        } else {
            reset.gridDungeonJournalEntries
        }

        val updated = reset.copy(
            powerCoins = (reset.powerCoins - method.resourceCost.powerCoins + grantCoins).coerceAtLeast(0L),
            gridDungeonCredits = (reset.gridDungeonCredits - method.resourceCost.gridCredits + grantCredits).coerceAtLeast(0L),
            zordAlloys = (reset.zordAlloys - method.resourceCost.zordMaterials).coerceAtLeast(0L),
            gridDungeonWeeklyItems = nextItems,
            gridDungeonWeeklyClearedRooms = nextCleared,
            gridDungeonJournalEntries = nextJournal,
        )

        val actingRanger = teamMatches.first().rangerName
        return Result.success(
            EnvObjectInteractionResult(
                updatedProfile = updated,
                succeeded = true,
                objectId = obj.id,
                newCondition = method.resultingCondition,
                feedbackTitle = "${obj.inspectedName.uppercase()} — ${method.resultingCondition.label.uppercase()}",
                feedbackMessage = "$actingRanger executed ${method.label}. ${method.successFeedback}",
            ),
        )
    }

    // ============================================================================================
    // 3. OPTIONAL 3-STRIKE SIDE PUZZLES (EXACT-ORDER / ANY-ORDER & VARIED FAILURE RESPONSES)
    // ============================================================================================

    fun getOptionalPuzzleStrikes(
        profile: PlayerProfile,
        puzzleId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Int {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return reset.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_OPT_PUZ_STRIKES$puzzleId"]?.toIntOrNull() ?: 0
    }

    fun isOptionalPuzzleLockedOut(
        profile: PlayerProfile,
        puzzleId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return reset.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_OPT_PUZ_LOCKED$puzzleId"] == weekKey ||
            getOptionalPuzzleStrikes(reset, puzzleId, weekKey) >= OptionalSidePuzzleDef.MAX_OPTIONAL_STRIKES
    }

    fun isOptionalPuzzleSolved(
        profile: PlayerProfile,
        puzzleId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return reset.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_OPT_PUZ_SOLVED$puzzleId"] == weekKey
    }

    fun getOptionalPuzzleProgress(
        profile: PlayerProfile,
        puzzleId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): List<Int> {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val raw = reset.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_OPT_PUZ_PROGRESS$puzzleId"]
            ?: return emptyList()
        if (raw.isBlank()) return emptyList()
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }
    }

    /**
     * Submits a single step selection for an [OptionalSidePuzzleDef].
     * - Enforces exact-sequence vs any-order rules.
     * - Applies the puzzle's specific [EnvPuzzleFailureResponse] on wrong input.
     * - Enforces strict 3-strike weekly lockout for [PuzzleImportance.OPTIONAL_SIDE] puzzles.
     * - Never blocks critical progression or unrelated room rewards.
     */
    fun submitOptionalSidePuzzleStep(
        profile: PlayerProfile,
        puzzleId: String,
        stepIndex: Int,
        isCombatActive: Boolean = false,
        squadMaxHpByRangerId: Map<String, Int> = emptyMap(),
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<OptionalPuzzleAttemptResult> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Puzzles cannot be operated during active combat."))
        }
        val puzzle = MachineMoonBaseEnvironmentalCatalog.optionalPuzzleById(puzzleId)
            ?: return Result.failure(IllegalArgumentException("Unknown optional puzzle: $puzzleId"))
        if (stepIndex !in puzzle.stepLabels.indices) {
            return Result.failure(IllegalArgumentException("Invalid puzzle step index: $stepIndex"))
        }

        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        if (isOptionalPuzzleSolved(reset, puzzleId, weekKey)) {
            return Result.success(
                OptionalPuzzleAttemptResult(
                    updatedProfile = reset,
                    isSolved = true,
                    isLockedOutThisWeek = false,
                    currentStrikes = getOptionalPuzzleStrikes(reset, puzzleId, weekKey),
                    maxStrikes = OptionalSidePuzzleDef.MAX_OPTIONAL_STRIKES,
                    retainedProgressSteps = puzzle.solutionStepIndices,
                    failureResponseApplied = null,
                    feedbackTitle = "ALREADY SOLVED",
                    feedbackMessage = "${puzzle.title} is already completed for this weekly run.",
                ),
            )
        }
        if (puzzle.importance == PuzzleImportance.OPTIONAL_SIDE && isOptionalPuzzleLockedOut(reset, puzzleId, weekKey)) {
            return Result.failure(
                IllegalStateException("${puzzle.title} is locked out (3/3 strikes) until the next weekly reset."),
            )
        }

        val currentProgress = getOptionalPuzzleProgress(reset, puzzleId, weekKey)
        val currentStrikes = getOptionalPuzzleStrikes(reset, puzzleId, weekKey)

        val stepAccepted = when (puzzle.orderMode) {
            EnvPuzzleOrderMode.EXACT_SEQUENCE -> {
                val expectedIndex = puzzle.solutionStepIndices.getOrNull(currentProgress.size)
                expectedIndex != null && stepIndex == expectedIndex
            }
            EnvPuzzleOrderMode.ANY_ORDER -> {
                stepIndex in puzzle.solutionStepIndices && stepIndex !in currentProgress
            }
        }

        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()

        if (stepAccepted) {
            val nextProgress = currentProgress + stepIndex
            val solvedNow = when (puzzle.orderMode) {
                EnvPuzzleOrderMode.EXACT_SEQUENCE -> nextProgress == puzzle.solutionStepIndices
                EnvPuzzleOrderMode.ANY_ORDER -> nextProgress.toSet() == puzzle.solutionStepIndices.toSet()
            }

            if (solvedNow) {
                nextCleared["$KEY_PREFIX_OPT_PUZ_SOLVED${puzzle.id}"] = weekKey
                nextCleared["$KEY_PREFIX_OPT_PUZ_PROGRESS${puzzle.id}"] = nextProgress.joinToString(",")
                puzzle.remoteUnlockKey?.let { nextCleared["$KEY_PREFIX_REMOTE_SYS$it"] = weekKey }

                val nextJournal = (reset.gridDungeonJournalEntries + "$JOURNAL_PREFIX_OPT_PUZZLE${puzzle.id}").distinct()
                val nextWeeklyItems = if (!puzzle.rewardItemId.isNullOrBlank()) {
                    (reset.gridDungeonWeeklyItems + puzzle.rewardItemId).distinct()
                } else {
                    reset.gridDungeonWeeklyItems
                }
                val updated = reset.copy(
                    gridDungeonCredits = reset.gridDungeonCredits + puzzle.rewardCredits,
                    powerCoins = reset.powerCoins + puzzle.rewardCoins,
                    gridDungeonWeeklyItems = nextWeeklyItems,
                    gridDungeonWeeklyClearedRooms = nextCleared,
                    gridDungeonJournalEntries = nextJournal,
                )
                return Result.success(
                    OptionalPuzzleAttemptResult(
                        updatedProfile = updated,
                        isSolved = true,
                        isLockedOutThisWeek = false,
                        currentStrikes = currentStrikes,
                        maxStrikes = OptionalSidePuzzleDef.MAX_OPTIONAL_STRIKES,
                        retainedProgressSteps = nextProgress,
                        failureResponseApplied = null,
                        feedbackTitle = "OPTIONAL PUZZLE SOLVED",
                        feedbackMessage = "${puzzle.title} complete! +${puzzle.rewardCredits} Grid Credits & +${puzzle.rewardCoins} Power Coins." +
                            (puzzle.remoteUnlockDescription?.let { " $it" } ?: ""),
                    ),
                )
            } else {
                nextCleared["$KEY_PREFIX_OPT_PUZ_PROGRESS${puzzle.id}"] = nextProgress.joinToString(",")
                val updated = reset.copy(gridDungeonWeeklyClearedRooms = nextCleared)
                return Result.success(
                    OptionalPuzzleAttemptResult(
                        updatedProfile = updated,
                        isSolved = false,
                        isLockedOutThisWeek = false,
                        currentStrikes = currentStrikes,
                        maxStrikes = OptionalSidePuzzleDef.MAX_OPTIONAL_STRIKES,
                        retainedProgressSteps = nextProgress,
                        failureResponseApplied = null,
                        feedbackTitle = "STEP LOCKED IN",
                        feedbackMessage = "${puzzle.stepLabels[stepIndex]} engaged (${nextProgress.size}/${puzzle.solutionStepIndices.size}).",
                    ),
                )
            }
        }

        // Failure handling according to puzzle-specific failure response + 3-strike optional rule
        val nextStrikes = if (puzzle.importance == PuzzleImportance.OPTIONAL_SIDE) {
            (currentStrikes + 1).coerceAtMost(OptionalSidePuzzleDef.MAX_OPTIONAL_STRIKES)
        } else {
            currentStrikes
        }
        val lockedOut = puzzle.importance == PuzzleImportance.OPTIONAL_SIDE &&
            nextStrikes >= OptionalSidePuzzleDef.MAX_OPTIONAL_STRIKES

        val retainedProgress = when (puzzle.failureResponse) {
            EnvPuzzleFailureResponse.FULL_RESET -> emptyList()
            EnvPuzzleFailureResponse.PARTIAL_RESET -> currentProgress.dropLast(1)
            EnvPuzzleFailureResponse.ALLOW_CORRECTION -> currentProgress
            EnvPuzzleFailureResponse.TRIGGER_CONSEQUENCE -> currentProgress.dropLast(1)
        }

        nextCleared["$KEY_PREFIX_OPT_PUZ_STRIKES${puzzle.id}"] = nextStrikes.toString()
        nextCleared["$KEY_PREFIX_OPT_PUZ_PROGRESS${puzzle.id}"] = retainedProgress.joinToString(",")
        if (lockedOut) {
            nextCleared["$KEY_PREFIX_OPT_PUZ_LOCKED${puzzle.id}"] = weekKey
        }

        var updated = reset.copy(gridDungeonWeeklyClearedRooms = nextCleared)
        if (puzzle.failureResponse == EnvPuzzleFailureResponse.TRIGGER_CONSEQUENCE && squadMaxHpByRangerId.isNotEmpty()) {
            updated = applyNonLethalEnvironmentalChipDamage(
                profile = updated,
                squadMaxHpByRangerId = squadMaxHpByRangerId,
                damagePct = 0.05f,
                weekKey = weekKey,
            )
        }

        val lockoutText = if (lockedOut) {
            " 3/3 strikes reached — this optional puzzle is sealed until next week's reset."
        } else {
            " Strike $nextStrikes/${OptionalSidePuzzleDef.MAX_OPTIONAL_STRIKES}."
        }
        return Result.success(
            OptionalPuzzleAttemptResult(
                updatedProfile = updated,
                isSolved = false,
                isLockedOutThisWeek = lockedOut,
                currentStrikes = nextStrikes,
                maxStrikes = OptionalSidePuzzleDef.MAX_OPTIONAL_STRIKES,
                retainedProgressSteps = retainedProgress,
                failureResponseApplied = puzzle.failureResponse,
                feedbackTitle = if (lockedOut) "OPTIONAL PUZZLE LOCKED" else puzzle.failureResponse.label.uppercase(),
                feedbackMessage = "${puzzle.failureConsequenceNote}$lockoutText",
            ),
        )
    }

    // ============================================================================================
    // 4. FIVE-DIGIT ZEO SYMBOL CIPHER CONSOLES & UNDISCLOSED SECRET OVERRIDES
    // ============================================================================================

    fun isNormalCipherSolvedThisWeek(
        profile: PlayerProfile,
        consoleId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return reset.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_CIPHER_NORMAL$consoleId"] == weekKey
    }

    fun isSecretOverrideRedeemedOnConsoleThisWeek(
        profile: PlayerProfile,
        consoleId: String,
        overrideId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return reset.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_CIPHER_OVERRIDE$consoleId:$overrideId"] == weekKey
    }

    /**
     * Submits a 5-digit Zeo symbol sequence (`1..5`) to a retro cipher console.
     * - Checks undisclosed secret override codes first (tracked independently per console per ISO week).
     * - Checks the console's deterministic normal 5-digit cipher code (separate from Zeo signature puzzles).
     * - Never discloses unactivated secret override codes in any response string.
     */
    fun submitCipherConsoleCode(
        profile: PlayerProfile,
        consoleId: String,
        enteredDigits: List<Int>,
        isCombatActive: Boolean = false,
        squadMaxHpByRangerId: Map<String, Int> = emptyMap(),
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<CipherSubmitResult> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Cipher consoles cannot be used during active combat."))
        }
        val console = MachineMoonBaseEnvironmentalCatalog.consoleById(consoleId)
            ?: return Result.failure(IllegalArgumentException("Unknown cipher console: $consoleId"))
        if (enteredDigits.size != 5 || enteredDigits.any { it !in 1..5 }) {
            return Result.failure(IllegalArgumentException("Enter exactly 5 Zeo symbols (1–5)."))
        }

        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()

        // 1. Check secret override codes (same console, zero pre-activation disclosure, per-console weekly limit)
        val matchedOverride = MachineMoonBaseEnvironmentalCatalog.secretOverrides.firstOrNull { it.code == enteredDigits }
        if (matchedOverride != null) {
            val overrideKey = "$KEY_PREFIX_CIPHER_OVERRIDE${console.id}:${matchedOverride.id}"
            if (nextCleared[overrideKey] == weekKey) {
                return Result.success(
                    CipherSubmitResult(
                        updatedProfile = reset,
                        matchedNormalCipher = false,
                        matchedSecretOverride = false,
                        showGoldZeoSymbolConfirmation = false,
                        feedbackTitle = "OVERRIDE ALREADY REDEEMED",
                        feedbackMessage = "This terminal has already executed that authorization routine during the current weekly cycle.",
                    ),
                )
            }

            nextCleared[overrideKey] = weekKey
            val nextJournal = (reset.gridDungeonJournalEntries +
                "$JOURNAL_PREFIX_SECRET_OVERRIDE${matchedOverride.id}:${console.id}").distinct()

            var updated = reset.copy(
                gridDungeonWeeklyClearedRooms = nextCleared,
                gridDungeonJournalEntries = nextJournal,
            )

            var zeoShards = 0L
            when (matchedOverride.rewardKind) {
                ZeoSecretOverrideRewardKind.ZEO_GOLD_SHARDS -> {
                    zeoShards = matchedOverride.zeoGoldShards
                }
                ZeoSecretOverrideRewardKind.SQUAD_SMALL_HEAL -> {
                    if (squadMaxHpByRangerId.isNotEmpty()) {
                        val healMap = nextCleared.toMutableMap()
                        squadMaxHpByRangerId.forEach { (rangerId, rawMax) ->
                            val maxHp = rawMax.coerceAtLeast(1)
                            val curHp = GridDungeonFoundationEngine.getPersistedRangerHp(updated, rangerId, maxHp, weekKey)
                            if (curHp > 0) {
                                val healAmt = ceil(maxHp * matchedOverride.healLivingPct).toInt().coerceAtLeast(1)
                                val newHp = (curHp + healAmt).coerceAtMost(maxHp)
                                healMap["${GridDungeonFoundationEngine.KEY_PREFIX_RANGER_HP}$rangerId"] = "$newHp/$maxHp"
                            }
                        }
                        updated = updated.copy(gridDungeonWeeklyClearedRooms = healMap)
                    }
                }
                ZeoSecretOverrideRewardKind.CREDITS_AND_COINS -> {
                    updated = updated.copy(
                        gridDungeonCredits = updated.gridDungeonCredits + matchedOverride.rewardCredits,
                        powerCoins = updated.powerCoins + matchedOverride.rewardCoins,
                    )
                }
            }

            return Result.success(
                CipherSubmitResult(
                    updatedProfile = updated,
                    matchedNormalCipher = false,
                    matchedSecretOverride = true,
                    showGoldZeoSymbolConfirmation = true,
                    zeoGoldShardsGranted = zeoShards,
                    feedbackTitle = "OVERRIDE ACCEPTED",
                    feedbackMessage = matchedOverride.activationMessage,
                ),
            )
        }

        // 2. Check normal 5-digit console cipher (strictly separate from the 5 Zeo signature mechanics)
        if (enteredDigits == console.normalCode) {
            val normalKey = "$KEY_PREFIX_CIPHER_NORMAL${console.id}"
            if (nextCleared[normalKey] == weekKey) {
                return Result.success(
                    CipherSubmitResult(
                        updatedProfile = reset,
                        matchedNormalCipher = true,
                        matchedSecretOverride = false,
                        showGoldZeoSymbolConfirmation = false,
                        feedbackTitle = "CIPHER ALREADY VERIFIED",
                        feedbackMessage = "${console.consoleTitle} is already authenticated for this weekly run.",
                    ),
                )
            }
            nextCleared[normalKey] = weekKey
            nextCleared["$KEY_PREFIX_REMOTE_SYS${console.normalUnlockKey}"] = weekKey
            val nextJournal = (reset.gridDungeonJournalEntries + "$JOURNAL_PREFIX_CIPHER_SOLVED${console.id}").distinct()
            val updated = reset.copy(
                gridDungeonCredits = reset.gridDungeonCredits + console.normalRewardCredits,
                powerCoins = reset.powerCoins + console.normalRewardCoins,
                gridDungeonWeeklyClearedRooms = nextCleared,
                gridDungeonJournalEntries = nextJournal,
            )
            return Result.success(
                CipherSubmitResult(
                    updatedProfile = updated,
                    matchedNormalCipher = true,
                    matchedSecretOverride = false,
                    showGoldZeoSymbolConfirmation = false,
                    feedbackTitle = "ACCESS GRANTED",
                    feedbackMessage = "${console.normalUnlockSummary} +${console.normalRewardCredits} Grid Credits & +${console.normalRewardCoins} Power Coins.",
                ),
            )
        }

        return Result.success(
            CipherSubmitResult(
                updatedProfile = reset,
                matchedNormalCipher = false,
                matchedSecretOverride = false,
                showGoldZeoSymbolConfirmation = false,
                feedbackTitle = "INVALID SEQUENCE",
                feedbackMessage = "Console rejected code ${enteredDigits.joinToString("-")}. Check floor maintenance logs for valid cipher sequences.",
            ),
        )
    }

    // ============================================================================================
    // 5. SIX SECRET WEAPON PEDESTALS & FLOOR 6 ZEO CRYSTAL SANCTUM
    // ============================================================================================

    fun isPedestalActivatedThisWeek(
        profile: PlayerProfile,
        pedestalId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return reset.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_PEDESTAL_PLACED$pedestalId"] == weekKey
    }

    fun isPedestalRoomIlluminated(
        profile: PlayerProfile,
        roomId: String,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Boolean {
        val pedestal = MachineMoonBaseEnvironmentalCatalog.pedestalInRoom(roomId) ?: return false
        return isPedestalActivatedThisWeek(profile, pedestal.id, weekKey)
    }

    fun placedPedestalFloorIndices(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Set<Int> {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        return MachineMoonBaseEnvironmentalCatalog.weaponPedestals
            .filter { reset.gridDungeonWeeklyClearedRooms["$KEY_PREFIX_PEDESTAL_PLACED${it.id}"] == weekKey }
            .map { it.floorIndex }
            .toSet()
    }

    /**
     * Places the matching owned Machine Weapon onto a secret weapon pedestal.
     * - Weapon REMAINS owned and usable in `profile.unlockedMachineWeaponIds` (never removed!).
     * - Activates golden room lighting & Gold Zeo Ranger symbol (`王`) on room monitors for the weekly run.
     * - Resets automatically at ISO weekly rollover.
     */
    fun placeWeaponOnPedestal(
        profile: PlayerProfile,
        pedestalId: String,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<PedestalPlacementResult> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Pedestals cannot be used during active combat."))
        }
        val pedestal = MachineMoonBaseEnvironmentalCatalog.pedestalById(pedestalId)
            ?: return Result.failure(IllegalArgumentException("Unknown weapon pedestal: $pedestalId"))
        val weapon = MachineWeaponCatalog.weaponById(pedestal.requiredWeaponId)
            ?: return Result.failure(IllegalStateException("Missing catalog weapon: ${pedestal.requiredWeaponId}"))

        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        if (pedestal.requiredWeaponId !in reset.unlockedMachineWeaponIds) {
            return Result.failure(
                IllegalStateException("You must own ${weapon.name} before placing it on ${pedestal.inspectedName}."),
            )
        }

        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        val alreadyPlaced = nextCleared["$KEY_PREFIX_PEDESTAL_PLACED${pedestal.id}"] == weekKey
        nextCleared["$KEY_PREFIX_PEDESTAL_PLACED${pedestal.id}"] = weekKey
        nextCleared["${DungeonRoomStateChangeKind.ENVIRONMENTAL_CHANGE.keyPrefix}${pedestal.roomId}:${pedestal.id}"] = weekKey

        val nextJournal = (reset.gridDungeonJournalEntries + "$JOURNAL_PREFIX_PEDESTAL${pedestal.id}").distinct()
        val updated = reset.copy(
            // Crucial: preserve unlockedMachineWeaponIds untouched so weapon remains owned & usable!
            unlockedMachineWeaponIds = reset.unlockedMachineWeaponIds,
            gridDungeonWeeklyClearedRooms = nextCleared,
            gridDungeonJournalEntries = nextJournal,
        )
        val totalPlaced = placedPedestalFloorIndices(updated, weekKey).size
        val message = if (alreadyPlaced) {
            "${weapon.name} is already resonating on ${pedestal.inspectedName} ($totalPlaced/6 pedestals active)."
        } else {
            "${weapon.name} resonates on ${pedestal.inspectedName}! Golden ambient light fills the chamber and the Gold Zeo crest flashes across the room monitors ($totalPlaced/6). Your weapon remains owned and ready for battle."
        }
        return Result.success(
            PedestalPlacementResult(
                updatedProfile = updated,
                placed = true,
                pedestalId = pedestal.id,
                weaponName = weapon.name,
                totalPlacedThisWeek = totalPlaced,
                feedbackMessage = message,
            ),
        )
    }

    /**
     * Evaluates the Floor 6 Hidden Zeo Resonance Vault (`M6_D3`) unlock state.
     * BOTH conditions are strictly mandatory:
     * 1. All 6 secret weapon pedestals activated this week (one per floor)
     * 2. King Mondo defeated.
     * Neither condition alone unlocks the Sanctum!
     */
    fun evaluateZeoCrystalUnlockStatus(
        profile: PlayerProfile,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): ZeoCrystalUnlockStatus {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val placedFloors = placedPedestalFloorIndices(reset, weekKey)
        val totalRequired = MachineMoonBaseEnvironmentalCatalog.weaponPedestals.size
        val kingMondoDefeated = GridDungeonProgressionEngine.isFloorBossClearedThisWeek(reset, 6, weekKey) ||
            (reset.gridDungeonBossClears[MachineMoonBaseEnvironmentalCatalog.KING_MONDO_BOSS_ID] ?: 0L) > 0L

        val unlocked = placedFloors.size >= totalRequired && kingMondoDefeated
        val auraOwned = MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_AURA_COSMETIC_ID in reset.unlockedCosmeticIds
        val chestClaimed = reset.gridDungeonWeeklyClearedRooms[KEY_SANCTUM_CHEST_CLAIMED] == weekKey

        return ZeoCrystalUnlockStatus(
            placedPedestalFloorIndices = placedFloors,
            totalPedestalsRequired = totalRequired,
            isKingMondoDefeated = kingMondoDefeated,
            isSanctumUnlocked = unlocked,
            isZeoCrystalAuraOwned = auraOwned,
            isSanctumChestClaimedThisWeek = chestClaimed,
        )
    }

    /**
     * Permanently unlocks the Zeo Crystal Aura (`vfx_zeo_crystal_aura`) and Zeo Crystal Medallion
     * insignia (`insignia_zeo_crystal_master`) once BOTH Floor 6 Sanctum conditions are satisfied.
     */
    fun claimZeoCrystalPedestalAura(
        profile: PlayerProfile,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<ZeoSanctumClaimResult> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Sanctum pedestal cannot be accessed during active combat."))
        }
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val status = evaluateZeoCrystalUnlockStatus(reset, weekKey)
        if (!status.isSanctumUnlocked) {
            val missing = buildList {
                if (!status.allSixPedestalsPlaced) {
                    add("activate all 6 weapon pedestals (${status.placedPedestalFloorIndices.size}/6)")
                }
                if (!status.isKingMondoDefeated) {
                    add("defeat King Mondo")
                }
            }.joinToString(" and ")
            return Result.failure(
                IllegalStateException("The Zeo Crystal Sanctum remains sealed. You must $missing."),
            )
        }

        val nextCosmetics = (reset.unlockedCosmeticIds +
            MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_AURA_COSMETIC_ID +
            MachineMoonBaseEnvironmentalCatalog.ZEO_CRYSTAL_INSIGNIA_ID).distinct()
        val nextJournal = (reset.gridDungeonJournalEntries + "${JOURNAL_PREFIX_SANCTUM}zeo_crystal_aura").distinct()
        val updated = reset.copy(
            unlockedCosmeticIds = nextCosmetics,
            gridDungeonJournalEntries = nextJournal,
        )
        return Result.success(
            ZeoSanctumClaimResult(
                updatedProfile = updated,
                claimed = true,
                auraUnlocked = true,
                feedbackMessage = "Zeo Crystal Insignia awakened! Permanently unlocked the Zeo Crystal Aura (six swirling hollow Zeo symbols) and Zeo Crystal Medallion Insignia.",
            ),
        )
    }

    /**
     * Claims the Floor 6 Sanctum chest granting **exactly 10 Grid Dungeon Keys (`supplyKeys + 10L`)**
     * once per weekly run without altering the existing Grid Dungeon Shop chest/reward system.
     */
    fun claimZeoCrystalSanctumChest(
        profile: PlayerProfile,
        isCombatActive: Boolean = false,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
    ): Result<ZeoSanctumClaimResult> {
        if (isCombatActive) {
            return Result.failure(IllegalStateException("Sanctum chest cannot be opened during active combat."))
        }
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val status = evaluateZeoCrystalUnlockStatus(reset, weekKey)
        if (!status.isSanctumUnlocked) {
            return Result.failure(
                IllegalStateException("Sanctum chest is sealed until all 6 weapon pedestals are resonating and King Mondo is defeated."),
            )
        }
        if (status.isSanctumChestClaimedThisWeek) {
            return Result.failure(
                IllegalStateException("The Zeo Crystal Sanctum chest has already been claimed this week."),
            )
        }

        val nextCleared = reset.gridDungeonWeeklyClearedRooms.toMutableMap()
        nextCleared[KEY_SANCTUM_CHEST_CLAIMED] = weekKey
        val nextJournal = (reset.gridDungeonJournalEntries + "${JOURNAL_PREFIX_SANCTUM}sanctum_chest").distinct()
        val updated = reset.copy(
            supplyKeys = reset.supplyKeys + MachineMoonBaseEnvironmentalCatalog.ZEO_SANCTUM_CHEST_KEY_REWARD,
            gridDungeonWeeklyClearedRooms = nextCleared,
            gridDungeonJournalEntries = nextJournal,
        )
        return Result.success(
            ZeoSanctumClaimResult(
                updatedProfile = updated,
                claimed = true,
                keysGranted = MachineMoonBaseEnvironmentalCatalog.ZEO_SANCTUM_CHEST_KEY_REWARD,
                feedbackMessage = "Opened the Zeo Crystal Sanctum Chest! Received +${MachineMoonBaseEnvironmentalCatalog.ZEO_SANCTUM_CHEST_KEY_REWARD} Grid Dungeon Keys.",
            ),
        )
    }

    // ============================================================================================
    // 6. SPOILER-FREE PERMANENT DUNGEON JOURNAL VIEW BUILDER
    // ============================================================================================

    /**
     * Builds human-readable Dungeon Journal entries strictly from what the player has actually
     * discovered in [profile.gridDungeonJournalEntries]. NEVER includes undiscovered rooms,
     * unactivated secret override codes, unfound pedestals, or locked future content.
     */
    fun buildJournalEntries(profile: PlayerProfile): List<DungeonJournalEntryView> {
        return profile.gridDungeonJournalEntries.distinct().mapNotNull { raw ->
            when {
                raw.startsWith(GridDungeonFoundationEngine.JOURNAL_PREFIX_CHECKPOINT) -> {
                    val cpId = raw.removePrefix(GridDungeonFoundationEngine.JOURNAL_PREFIX_CHECKPOINT)
                    val room = MachineMoonBaseFloorCatalog.floors
                        .flatMap { it.checkpointRooms() }
                        .firstOrNull { it.checkpointDef?.id == cpId || it.id == cpId }
                    if (room != null) {
                        DungeonJournalEntryView(
                            rawKey = raw,
                            category = DungeonJournalCategory.CHECKPOINTS,
                            title = room.checkpointDef?.title ?: room.name,
                            detail = "Floor ${room.floorIndex} [${room.coordLabel}] — ${room.name}",
                            floorIndex = room.floorIndex,
                        )
                    } else null
                }
                raw.startsWith(JOURNAL_PREFIX_ENV_LINK) -> {
                    val objId = raw.removePrefix(JOURNAL_PREFIX_ENV_LINK)
                    val obj = MachineMoonBaseEnvironmentalCatalog.objectById(objId)
                    if (obj != null) {
                        val summary = obj.methods.firstNotNullOfOrNull { it.journalDiscoverySummary }
                            ?: obj.inspectedDescription
                        DungeonJournalEntryView(
                            rawKey = raw,
                            category = DungeonJournalCategory.MECHANICS_AND_CONTROLS,
                            title = obj.inspectedName,
                            detail = "Floor ${obj.floorIndex} (${obj.roomId}): $summary",
                            floorIndex = obj.floorIndex,
                        )
                    } else null
                }
                raw.startsWith(JOURNAL_PREFIX_OPT_PUZZLE_CLUE) -> {
                    val puzId = raw.removePrefix(JOURNAL_PREFIX_OPT_PUZZLE_CLUE)
                    val puz = MachineMoonBaseEnvironmentalCatalog.optionalPuzzleById(puzId)
                    if (puz != null && puz.clueSummary.isNotBlank()) {
                        DungeonJournalEntryView(
                            rawKey = raw,
                            category = DungeonJournalCategory.PUZZLES_AND_CIPHERS,
                            title = "Clue: ${puz.title}",
                            detail = "Found in ${puz.clueSourceRoomId} (for Floor ${puz.floorIndex} ${puz.roomId}): ${puz.clueSummary}",
                            floorIndex = puz.floorIndex,
                        )
                    } else null
                }
                raw.startsWith(JOURNAL_PREFIX_CIPHER_CLUE) -> {
                    val consoleId = raw.removePrefix(JOURNAL_PREFIX_CIPHER_CLUE)
                    val console = MachineMoonBaseEnvironmentalCatalog.consoleById(consoleId)
                    if (console != null && console.clueSummary.isNotBlank()) {
                        DungeonJournalEntryView(
                            rawKey = raw,
                            category = DungeonJournalCategory.PUZZLES_AND_CIPHERS,
                            title = "Cipher Log: ${console.consoleTitle}",
                            detail = "Found in ${console.clueSourceRoomId} (for Floor ${console.floorIndex} ${console.roomId}): ${console.clueSummary}",
                            floorIndex = console.floorIndex,
                        )
                    } else null
                }
                raw.startsWith(JOURNAL_PREFIX_OPT_PUZZLE) -> {
                    val puzId = raw.removePrefix(JOURNAL_PREFIX_OPT_PUZZLE)
                    val puz = MachineMoonBaseEnvironmentalCatalog.optionalPuzzleById(puzId)
                    if (puz != null) {
                        DungeonJournalEntryView(
                            rawKey = raw,
                            category = DungeonJournalCategory.PUZZLES_AND_CIPHERS,
                            title = puz.title,
                            detail = "Floor ${puz.floorIndex} (${puz.roomId}) — Solved optional ${puz.primaryMechanic.shortLabel} mechanism.",
                            floorIndex = puz.floorIndex,
                        )
                    } else null
                }
                raw.startsWith(JOURNAL_PREFIX_CIPHER_SOLVED) -> {
                    val consoleId = raw.removePrefix(JOURNAL_PREFIX_CIPHER_SOLVED)
                    val console = MachineMoonBaseEnvironmentalCatalog.consoleById(consoleId)
                    if (console != null) {
                        DungeonJournalEntryView(
                            rawKey = raw,
                            category = DungeonJournalCategory.PUZZLES_AND_CIPHERS,
                            title = console.consoleTitle,
                            detail = "Floor ${console.floorIndex} (${console.roomId}) — Verified cipher sequence ${console.normalCode.joinToString("-")}.",
                            floorIndex = console.floorIndex,
                        )
                    } else null
                }
                raw.startsWith(JOURNAL_PREFIX_SECRET_OVERRIDE) -> {
                    val payload = raw.removePrefix(JOURNAL_PREFIX_SECRET_OVERRIDE)
                    val parts = payload.split(":")
                    val overrideId = parts.getOrNull(0).orEmpty()
                    val consoleId = parts.getOrNull(1).orEmpty()
                    val overrideDef = MachineMoonBaseEnvironmentalCatalog.secretOverrides.firstOrNull { it.id == overrideId }
                    val console = MachineMoonBaseEnvironmentalCatalog.consoleById(consoleId)
                    if (overrideDef != null) {
                        DungeonJournalEntryView(
                            rawKey = raw,
                            category = DungeonJournalCategory.SECRETS_AND_PEDESTALS,
                            title = overrideDef.journalTitle,
                            detail = "Activated on ${console?.consoleTitle ?: consoleId} (Sequence ${overrideDef.code.joinToString("-")}).",
                            floorIndex = console?.floorIndex,
                        )
                    } else null
                }
                raw.startsWith(JOURNAL_PREFIX_PEDESTAL) -> {
                    val pedId = raw.removePrefix(JOURNAL_PREFIX_PEDESTAL)
                    val ped = MachineMoonBaseEnvironmentalCatalog.pedestalById(pedId)
                    val weapon = ped?.let { MachineWeaponCatalog.weaponById(it.requiredWeaponId) }
                    if (ped != null) {
                        DungeonJournalEntryView(
                            rawKey = raw,
                            category = DungeonJournalCategory.SECRETS_AND_PEDESTALS,
                            title = ped.inspectedName,
                            detail = "Floor ${ped.floorIndex} (${ped.roomId}) — Resonated with ${weapon?.name ?: ped.requiredWeaponId}.",
                            floorIndex = ped.floorIndex,
                        )
                    } else null
                }
                raw.startsWith(JOURNAL_PREFIX_SANCTUM) -> {
                    val suffix = raw.removePrefix(JOURNAL_PREFIX_SANCTUM)
                    val (title, detail) = if (suffix == "zeo_crystal_aura") {
                        "Zeo Crystal Sanctum — Aura Awakened" to "Floor 6 (M6_D3) — Unlocked Zeo Crystal Aura & Medallion Insignia."
                    } else {
                        "Zeo Crystal Sanctum — Treasury Vault" to "Floor 6 (M6_D3) — Claimed 10 Grid Dungeon Keys from the Sanctum Chest."
                    }
                    DungeonJournalEntryView(
                        rawKey = raw,
                        category = DungeonJournalCategory.SECRETS_AND_PEDESTALS,
                        title = title,
                        detail = detail,
                        floorIndex = 6,
                    )
                }
                raw.startsWith(GridDungeonFoundationEngine.JOURNAL_PREFIX_CROSS_FLOOR) -> {
                    val linkId = raw.removePrefix(GridDungeonFoundationEngine.JOURNAL_PREFIX_CROSS_FLOOR)
                    val found = GridDungeonFoundationEngine.findCrossFloorConnectionById(linkId)
                    if (found != null) {
                        val (srcRoom, link) = found
                        DungeonJournalEntryView(
                            rawKey = raw,
                            category = DungeonJournalCategory.PASSAGES_AND_ROOMS,
                            title = link.label,
                            detail = "Cross-floor route: Floor ${srcRoom.floorIndex} (${srcRoom.id}) -> Floor ${link.targetFloorIndex} (${link.targetCoordId}).",
                            floorIndex = srcRoom.floorIndex,
                        )
                    } else null
                }
                raw.startsWith(GridDungeonFoundationEngine.JOURNAL_PREFIX_ROOM) -> {
                    val roomId = raw.removePrefix(GridDungeonFoundationEngine.JOURNAL_PREFIX_ROOM)
                    val room = GridDungeonFoundationEngine.findRoomById(roomId)
                    if (room != null) {
                        DungeonJournalEntryView(
                            rawKey = raw,
                            category = DungeonJournalCategory.PASSAGES_AND_ROOMS,
                            title = room.name,
                            detail = "Floor ${room.floorIndex} [${room.coordLabel}] — ${room.environmentTag}.",
                            floorIndex = room.floorIndex,
                        )
                    } else null
                }
                else -> null
            }
        }
    }

    // ============================================================================================
    // INTERNAL HELPERS
    // ============================================================================================

    private fun applyNonLethalEnvironmentalChipDamage(
        profile: PlayerProfile,
        squadMaxHpByRangerId: Map<String, Int>,
        damagePct: Float,
        weekKey: String,
    ): PlayerProfile {
        val nextCleared = profile.gridDungeonWeeklyClearedRooms.toMutableMap()
        squadMaxHpByRangerId.forEach { (rangerId, rawMax) ->
            val maxHp = rawMax.coerceAtLeast(1)
            val currentHp = GridDungeonFoundationEngine.getPersistedRangerHp(profile, rangerId, maxHp, weekKey)
            if (currentHp > 1) {
                val chip = ceil(maxHp * damagePct).toInt().coerceAtLeast(1)
                val newHp = (currentHp - chip).coerceAtLeast(1)
                nextCleared["${GridDungeonFoundationEngine.KEY_PREFIX_RANGER_HP}$rangerId"] = "$newHp/$maxHp"
            }
        }
        return profile.copy(gridDungeonWeeklyClearedRooms = nextCleared)
    }
}
