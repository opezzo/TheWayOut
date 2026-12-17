package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DungeonBoundItemCatalog
import com.example.model.DungeonBossTriggerDef
import com.example.model.DungeonEnvObjectKind
import com.example.model.GridCoordinate
import com.example.model.GridDirection
import com.example.model.GridDungeonDef
import com.example.model.GridDungeonRewardBundle
import com.example.model.GridDungeonShopCatalog
import com.example.model.GridDungeonShopOfferDef
import com.example.model.GridFloorDef
import com.example.model.GridLockRequirement
import com.example.model.GridPuzzleDef
import com.example.model.GridRoomCategory
import com.example.model.GridRoomDef
import com.example.model.GridRoomState
import com.example.model.MachineMoonBaseFloorCatalog
import com.example.model.MissionDef
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun GridDungeonExplorationScreen(
    dungeon: GridDungeonDef,
    data: GameDashboardData,
    initialFloorIndex: Int = 1,
    initialCoordId: String = "A1",
    isChallengeMode: Boolean = false,
    selectedModifierIds: List<String> = emptyList(),
    temporaryRunItemIds: List<String> = emptyList(),
    runTriggeredBossRoomIds: List<String> = emptyList(),
    isInActiveBattleOverlay: Boolean = false,
    isGridDungeonCombatActive: Boolean = isInActiveBattleOverlay,
    onCollectTemporaryItem: (String) -> Unit = {},
    onRecordRunBossTrigger: (String) -> Unit = {},
    onUpdateLocation: (floorIndex: Int, coordId: String) -> Unit = { _, _ -> },
    onLaunchRoomBattle: (
        floorNumber: Int,
        room: GridRoomDef,
        mission: MissionDef,
        isFirstWeeklyClear: Boolean,
    ) -> Unit,
    onSolvePuzzle: (
        room: GridRoomDef,
        evalResult: com.example.model.GridDungeonPuzzleEngine.PuzzleEvaluationResult,
        onComplete: (String?) -> Unit,
    ) -> Unit = { _, _, cb -> cb(null) },
    onClaimRoomReward: (GridRoomDef, onComplete: (String?) -> Unit) -> Unit = { _, cb -> cb(null) },
    onOpenChest: (onComplete: (GridDungeonRewardBundle?) -> Unit) -> Unit,
    onOpenDungeonSupplyChest: (
        dungeonId: String,
        chestId: String,
        onComplete: (com.example.model.DungeonSupplyChestOpenResult?) -> Unit,
    ) -> Unit = { _, _, cb -> cb(null) },
    onPurchaseOffer: (GridDungeonShopOfferDef) -> Unit,
    onSaveExploration: (
        exploredRoomIds: List<String>,
        solvedPuzzleIds: List<String>,
        weeklyClearedRoomIds: List<String>,
        unlockedWeeklyItemIds: List<String>,
        triggeredBossRoomIds: List<String>,
        checkpointFloorCoord: String?,
        clearCheckpoint: Boolean,
    ) -> Unit,
    onDiscoverSecretRoom: (secretRoomId: String, onComplete: (String?) -> Unit) -> Unit = { _, cb -> cb(null) },
    onTriggerScannerPing: (floorIndex: Int, onComplete: (String?) -> Unit) -> Unit = { _, cb -> cb(null) },
    onRechargeScanner: (floorIndex: Int, roomId: String, onComplete: (String?) -> Unit) -> Unit = { _, _, cb -> cb(null) },
    onAscendGridFloor: (fromFloor: Int, toFloor: Int, onComplete: (Boolean) -> Unit) -> Unit = { _, _, cb -> cb(true) },
    onActivateCheckpoint: (roomId: String, onComplete: (Boolean) -> Unit) -> Unit = { _, cb -> cb(true) },
    onFastTravelCheckpoint: (fromFloor: Int, targetRoomId: String, onResult: (GridRoomDef?) -> Unit) -> Unit = { _, _, cb -> cb(null) },
    onCompleteCheckpointRecovery: (roomId: String, squadMaxHpByRangerId: Map<String, Int>, onComplete: (Boolean) -> Unit) -> Unit = { _, _, cb -> cb(true) },
    onDiscoverCrossFloorConnection: (connectionId: String, onComplete: (Boolean) -> Unit) -> Unit = { _, cb -> cb(true) },
    onTraverseCrossFloorConnection: (fromFloor: Int, connectionId: String, onResult: (GridRoomDef?) -> Unit) -> Unit = { _, _, cb -> cb(null) },
    onRecordRoomEnvironmentChange: (roomId: String, kind: com.example.model.DungeonRoomStateChangeKind, objectId: String) -> Unit = { _, _, _ -> },
    onExecuteEnvInteraction: (objectId: String, methodId: String, squadMaxHpByRangerId: Map<String, Int>, onResult: (com.example.model.EnvObjectInteractionResult?) -> Unit) -> Unit = { _, _, _, cb -> cb(null) },
    onSubmitOptionalPuzzleStep: (puzzleId: String, stepIndex: Int, squadMaxHpByRangerId: Map<String, Int>, onResult: (com.example.model.OptionalPuzzleAttemptResult?) -> Unit) -> Unit = { _, _, _, cb -> cb(null) },
    onSubmitCipherCode: (consoleId: String, enteredDigits: List<Int>, squadMaxHpByRangerId: Map<String, Int>, onResult: (com.example.model.CipherSubmitResult?) -> Unit) -> Unit = { _, _, _, cb -> cb(null) },
    onPlaceWeaponPedestal: (pedestalId: String, onResult: (com.example.model.PedestalPlacementResult?) -> Unit) -> Unit = { _, cb -> cb(null) },
    onClaimZeoCrystalAura: (onResult: (com.example.model.ZeoSanctumClaimResult?) -> Unit) -> Unit = { cb -> cb(null) },
    onClaimZeoSanctumChest: (onResult: (com.example.model.ZeoSanctumClaimResult?) -> Unit) -> Unit = { cb -> cb(null) },
    onEquipWeapon: (rangerId: String, weaponId: String) -> Unit,
    onSelectPassive: (rangerId: String, weaponId: String, passiveId: String) -> Unit,
    onSelectChallengeWeaponPerks: (weaponId: String, perkIds: List<String>) -> Unit = { _, _ -> },
    onReturnToBattle: () -> Unit = {},
    onExitDungeon: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = data.profile
    val currentIsoWeek = remember { GridDungeonShopCatalog.currentIsoWeekKey() }
    val normalizedProfile = remember(profile, currentIsoWeek) {
        com.example.model.GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, currentIsoWeek)
    }
    val hasClearedMondoThisWeek = normalizedProfile.gridDungeonWeeklyMondoClearWeek == currentIsoWeek
    val isCombatLocked = isGridDungeonCombatActive || isInActiveBattleOverlay

    var currentFloorNumber by rememberSaveable(dungeon.id.id) {
        mutableIntStateOf(initialFloorIndex.coerceIn(1, MachineMoonBaseFloorCatalog.floors.size))
    }
    var currentCoordId by rememberSaveable(dungeon.id.id) {
        mutableStateOf(
            MachineMoonBaseFloorCatalog.getFloor(currentFloorNumber).roomAt(initialCoordId)?.coordLabel
                ?: MachineMoonBaseFloorCatalog.getFloor(currentFloorNumber).entryCoordId,
        )
    }

    // Start in Map view when opened via active combat's MAP button; otherwise start directly inside the room instance
    var isRoomInstanceMode by rememberSaveable(isInActiveBattleOverlay) {
        mutableStateOf(!isInActiveBattleOverlay)
    }
    var isMapFullscreen by remember { mutableStateOf(false) }
    var showLegendOverlay by remember { mutableStateOf(false) }

    var showWeeklyProgressModal by remember { mutableStateOf(false) }
    var showWeaponsItemsModal by remember { mutableStateOf(false) }
    var showGridShopModal by remember { mutableStateOf(false) }
    var showExitConfirmation by remember { mutableStateOf(false) }
    var showCheckpointFastTravelDialog by remember { mutableStateOf(false) }
    var showDungeonJournalDialog by remember { mutableStateOf(false) }

    // Prompt 2 Environmental Gameplay dialog & scenery selection state
    var selectedSceneryKey by remember(currentFloorNumber, currentCoordId) { mutableStateOf<String?>(null) }
    var inspectedEnvObject by remember { mutableStateOf<com.example.model.DungeonInteractiveObjectDef?>(null) }
    var interactingEnvObject by remember { mutableStateOf<com.example.model.DungeonInteractiveObjectDef?>(null) }
    var activePedestalDialog by remember { mutableStateOf<Pair<com.example.model.WeaponPedestalDef, Boolean>?>(null) }
    var activeCipherConsole by remember { mutableStateOf<com.example.model.ZeoCipherConsoleDef?>(null) }
    var lastCipherResult by remember { mutableStateOf<com.example.model.CipherSubmitResult?>(null) }
    var activeOptionalPuzzle by remember { mutableStateOf<com.example.model.OptionalSidePuzzleDef?>(null) }
    var optionalPuzzleFeedback by remember { mutableStateOf<String?>(null) }
    var showZeoSanctumDialog by remember { mutableStateOf(false) }
    var localEnvProfileOverlay by remember(normalizedProfile, currentIsoWeek) {
        mutableStateOf<com.example.model.PlayerProfile?>(null)
    }

    var activePuzzle by remember { mutableStateOf<GridPuzzleDef?>(null) }
    var activePuzzleRoom by remember { mutableStateOf<GridRoomDef?>(null) }
    var lockBlockedPrompt by remember { mutableStateOf<GridLockRequirement?>(null) }
    var mapNoticeText by remember { mutableStateOf<String?>(null) }
    var roomNoticeText by remember { mutableStateOf<String?>(null) }

    // Reusable 4-Level Living Graphic Novel presentation state & anti-repetition session tracker
    val graphicNovelTracker = remember(dungeon.id.id, currentIsoWeek) {
        com.example.ui.components.LivingGraphicNovelSessionTracker()
    }
    var activeGraphicNovel by remember {
        mutableStateOf<com.example.ui.components.LivingGraphicNovelPresentation?>(null)
    }

    // Mandatory 30-second uninterrupted checkpoint recovery session (NEVER auto-initiated on room entry or fast travel)
    var recoverySession by remember { mutableStateOf(com.example.model.CheckpointRecoverySession()) }
    var roomEntryGeneration by remember { mutableIntStateOf(0) }
    var lastAutoCombatKey by remember { mutableStateOf<String?>(null) }

    // Optimistic local overlays synced immediately alongside repository persistence
    var localExploredRoomIds by remember { mutableStateOf(normalizedProfile.gridDungeonExploredRooms.toSet()) }
    var localSolvedPuzzleIds by remember(currentIsoWeek) {
        mutableStateOf(normalizedProfile.gridDungeonSolvedPuzzles.toSet())
    }
    var localDiscoveredPuzzleIds by remember {
        mutableStateOf(normalizedProfile.gridDungeonDiscoveredPuzzles.toSet())
    }
    var localDiscoveredSecretIds by remember {
        mutableStateOf(normalizedProfile.gridDungeonDiscoveredSecrets.toSet())
    }
    var localActivatedCheckpointRoomIds by remember(currentIsoWeek) { mutableStateOf(emptySet<String>()) }
    var localConsumedRecoveryRoomIds by remember(currentIsoWeek) { mutableStateOf(emptySet<String>()) }
    var localDiscoveredCrossFloorIds by remember(currentIsoWeek) { mutableStateOf(emptySet<String>()) }
    var localRangerHpOverrides by remember(currentIsoWeek) { mutableStateOf<Map<String, String>>(emptyMap()) }
    var localReachedFloors by remember(currentIsoWeek) {
        mutableStateOf(
            com.example.model.GridDungeonProgressionEngine.reachedFastTravelFloors(normalizedProfile, currentIsoWeek) +
                initialFloorIndex.coerceIn(1, MachineMoonBaseFloorCatalog.floors.size),
        )
    }
    var localScannerUsedFloors by remember(currentIsoWeek) { mutableStateOf(emptySet<Int>()) }
    var localScannerRechargedFloors by remember(currentIsoWeek) { mutableStateOf(emptySet<Int>()) }
    // Run-scoped ONLY: Backup Override triggers are never loaded from weeklyClearedRooms
    var localTriggeredBossRoomIds by remember(runTriggeredBossRoomIds) {
        mutableStateOf(runTriggeredBossRoomIds.toSet())
    }
    var localClaimedRoomIds by remember {
        mutableStateOf(
            normalizedProfile.gridDungeonWeeklyClearedRooms
                .filter { (k, v) -> k.startsWith("claimed:") && v == currentIsoWeek }
                .keys
                .map { it.removePrefix("claimed:") }
                .toSet(),
        )
    }

    val effectiveExploredRooms = remember(normalizedProfile.gridDungeonExploredRooms, localExploredRoomIds) {
        normalizedProfile.gridDungeonExploredRooms.toSet() + localExploredRoomIds
    }
    val effectiveSolvedPuzzles = remember(normalizedProfile.gridDungeonSolvedPuzzles, localSolvedPuzzleIds) {
        normalizedProfile.gridDungeonSolvedPuzzles.toSet() + localSolvedPuzzleIds
    }
    val effectiveDiscoveredPuzzles = remember(
        normalizedProfile.gridDungeonDiscoveredPuzzles,
        localDiscoveredPuzzleIds,
        effectiveSolvedPuzzles,
    ) {
        normalizedProfile.gridDungeonDiscoveredPuzzles.toSet() + localDiscoveredPuzzleIds + effectiveSolvedPuzzles
    }
    val effectiveDiscoveredSecrets = remember(normalizedProfile.gridDungeonDiscoveredSecrets, localDiscoveredSecretIds) {
        normalizedProfile.gridDungeonDiscoveredSecrets.toSet() + localDiscoveredSecretIds
    }
    val effectiveTriggeredBossRooms = remember(runTriggeredBossRoomIds, localTriggeredBossRoomIds) {
        runTriggeredBossRoomIds.toSet() + localTriggeredBossRoomIds
    }
    val effectiveClaimedRooms = remember(normalizedProfile.gridDungeonWeeklyClearedRooms, localClaimedRoomIds, currentIsoWeek) {
        val persisted = normalizedProfile.gridDungeonWeeklyClearedRooms
            .filter { (k, v) -> k.startsWith("claimed:") && v == currentIsoWeek }
            .keys
            .map { it.removePrefix("claimed:") }
            .toSet()
        persisted + localClaimedRoomIds
    }
    val effectiveClearedRooms = remember(normalizedProfile.gridDungeonWeeklyClearedRooms, currentIsoWeek) {
        normalizedProfile.gridDungeonWeeklyClearedRooms
            .filter { (k, v) -> k.startsWith("room:") && v == currentIsoWeek }
            .keys
            .map { it.removePrefix("room:") }
            .toSet()
    }
    val effectiveProfile = remember(
        normalizedProfile,
        localEnvProfileOverlay,
        effectiveExploredRooms,
        effectiveSolvedPuzzles,
        effectiveDiscoveredPuzzles,
        effectiveDiscoveredSecrets,
        localActivatedCheckpointRoomIds,
        localConsumedRecoveryRoomIds,
        localDiscoveredCrossFloorIds,
        localRangerHpOverrides,
        localReachedFloors,
        localScannerUsedFloors,
        localScannerRechargedFloors,
        currentIsoWeek,
    ) {
        val baseProfile = localEnvProfileOverlay ?: normalizedProfile
        val nextCleared = baseProfile.gridDungeonWeeklyClearedRooms.toMutableMap()
        localReachedFloors.forEach { fIdx ->
            if (fIdx in 2..6) nextCleared["cp_floor:$fIdx"] = currentIsoWeek
        }
        localActivatedCheckpointRoomIds.forEach { cpRoomId ->
            nextCleared["${com.example.model.GridDungeonFoundationEngine.KEY_PREFIX_CHECKPOINT_ACTIVE}$cpRoomId"] = currentIsoWeek
        }
        localConsumedRecoveryRoomIds.forEach { cpRoomId ->
            nextCleared["${com.example.model.GridDungeonFoundationEngine.KEY_PREFIX_CHECKPOINT_RECOVERY}$cpRoomId"] = currentIsoWeek
        }
        localDiscoveredCrossFloorIds.forEach { linkId ->
            nextCleared["${com.example.model.GridDungeonFoundationEngine.KEY_PREFIX_CROSS_FLOOR_DISCOVERED}$linkId"] = currentIsoWeek
        }
        localRangerHpOverrides.forEach { (hpKey, hpVal) ->
            nextCleared[hpKey] = hpVal
        }
        localScannerRechargedFloors.forEach { fIdx ->
            nextCleared.remove("scan_used:$fIdx")
            nextCleared["scan_recharged:$fIdx"] = currentIsoWeek
        }
        localScannerUsedFloors.forEach { fIdx ->
            if (fIdx !in localScannerRechargedFloors || nextCleared["scan_used:$fIdx"] == currentIsoWeek) {
                nextCleared["scan_used:$fIdx"] = currentIsoWeek
            }
        }
        val solvedToolIds = effectiveSolvedPuzzles.mapNotNull {
            com.example.model.GridDungeonProgressionEngine.PUZZLE_TOOL_BY_PUZZLE_ID[it]
        }
        val mergedWeeklyItems = (
            baseProfile.gridDungeonWeeklyItems.map {
                com.example.model.GridDungeonProgressionEngine.normalizeLegacyItemId(it)
            } + solvedToolIds
            ).distinct()
        baseProfile.copy(
            gridDungeonExploredRooms = effectiveExploredRooms.toList(),
            gridDungeonSolvedPuzzles = effectiveSolvedPuzzles.toList(),
            gridDungeonDiscoveredPuzzles = effectiveDiscoveredPuzzles.toList(),
            gridDungeonDiscoveredSecrets = effectiveDiscoveredSecrets.toList(),
            gridDungeonWeeklyItems = mergedWeeklyItems,
            gridDungeonWeeklyClearedRooms = nextCleared,
        )
    }
    val allHeldItemIds = remember(effectiveProfile, temporaryRunItemIds, currentIsoWeek) {
        com.example.model.GridDungeonProgressionEngine.effectiveHeldItems(
            profile = effectiveProfile,
            temporaryRunItemIds = temporaryRunItemIds,
            weekKey = currentIsoWeek,
        )
    }
    val activatedCheckpointRoomIds = remember(effectiveProfile, currentIsoWeek) {
        com.example.model.GridDungeonFoundationEngine.activatedCheckpointRoomIds(effectiveProfile, currentIsoWeek)
    }
    val activatedCheckpoints = remember(effectiveProfile, currentIsoWeek) {
        com.example.model.GridDungeonFoundationEngine.activatedCheckpointsForFastTravel(effectiveProfile, currentIsoWeek)
    }
    val discoveredCrossFloorIds = remember(effectiveProfile, currentIsoWeek) {
        com.example.model.GridDungeonFoundationEngine.discoveredCrossFloorConnectionIds(effectiveProfile, currentIsoWeek)
    }

    val floor: GridFloorDef = remember(currentFloorNumber) {
        MachineMoonBaseFloorCatalog.getFloor(currentFloorNumber)
    }
    val currentRoom: GridRoomDef = remember(floor, currentCoordId) {
        floor.roomAt(currentCoordId) ?: floor.roomAt(floor.entryCoordId) ?: floor.rooms.values.first()
    }
    val explorationSquadUnits = remember(effectiveProfile, data.rangers, currentIsoWeek) {
        resolveExplorationSquadUnits(effectiveProfile, data.rangers, currentIsoWeek)
    }
    val explorationStageState = remember(currentRoom, effectiveProfile, data.rangers, currentIsoWeek) {
        buildExplorationStageBattleState(currentRoom, effectiveProfile, data.rangers, currentIsoWeek)
    }

    // Clear optimistic HP overrides once repository snapshot catches up after combat
    LaunchedEffect(normalizedProfile.gridDungeonWeeklyClearedRooms) {
        val persistedHpKeys = normalizedProfile.gridDungeonWeeklyClearedRooms.filterKeys {
            it.startsWith(com.example.model.GridDungeonFoundationEngine.KEY_PREFIX_RANGER_HP)
        }
        if (persistedHpKeys.isNotEmpty() && localRangerHpOverrides.isNotEmpty()) {
            localRangerHpOverrides = emptyMap()
        }
    }

    // Ensure initial room is marked explored on mount when not combat locked
    LaunchedEffect(currentRoom.id, isCombatLocked) {
        if (!isCombatLocked && currentRoom.id !in effectiveExploredRooms) {
            localExploredRoomIds = localExploredRoomIds + currentRoom.id
            onSaveExploration(
                listOf(currentRoom.id),
                emptyList(),
                emptyList(),
                emptyList(),
                emptyList(),
                null,
                false,
            )
        }
    }

    // Mandatory 30-second uninterrupted checkpoint recovery countdown
    LaunchedEffect(
        recoverySession.phase,
        recoverySession.roomId,
        recoverySession.remainingSeconds,
        currentRoom.id,
        isCombatLocked,
    ) {
        if (recoverySession.phase == com.example.model.CheckpointRecoveryPhase.IN_PROGRESS) {
            if (recoverySession.roomId != currentRoom.id || isCombatLocked) {
                recoverySession = com.example.model.GridDungeonFoundationEngine.cancelRecoverySessionOnRoomExit(recoverySession)
                return@LaunchedEffect
            }
            kotlinx.coroutines.delay(1000L)
            val ticked = com.example.model.GridDungeonFoundationEngine.tickRecoverySession(recoverySession)
            if (ticked.phase == com.example.model.CheckpointRecoveryPhase.COMPLETED) {
                val targetCpRoomId = recoverySession.roomId ?: currentRoom.id
                val squadMaxHp = explorationSquadUnits.associate { it.id to it.maxHp }
                val res = com.example.model.GridDungeonFoundationEngine.computeCheckpointRecoveryCompletionMutation(
                    profile = effectiveProfile,
                    roomId = targetCpRoomId,
                    squadMaxHpByRangerId = squadMaxHp,
                    isCombatActive = isCombatLocked,
                    weekKey = currentIsoWeek,
                )
                res.onSuccess { (updated, _) ->
                    localConsumedRecoveryRoomIds = localConsumedRecoveryRoomIds + targetCpRoomId
                    localRangerHpOverrides = updated.gridDungeonWeeklyClearedRooms.filterKeys {
                        it.startsWith(com.example.model.GridDungeonFoundationEngine.KEY_PREFIX_RANGER_HP)
                    }
                    roomNoticeText = "Checkpoint Recovery Complete! Living Rangers +25% Max HP • Defeated Rangers Revived at 50% HP."
                    onCompleteCheckpointRecovery(targetCpRoomId, squadMaxHp) { }
                }.onFailure { err ->
                    roomNoticeText = err.localizedMessage ?: "Checkpoint recovery unavailable."
                }
                recoverySession = com.example.model.CheckpointRecoverySession()
            } else {
                recoverySession = ticked
            }
        }
    }

    // Automatic combat initiation when entering an uncleared ordinary combat room (Boss rooms excluded!)
    LaunchedEffect(currentRoom.id, roomEntryGeneration, isCombatLocked, isRoomInstanceMode) {
        if (!isCombatLocked && isRoomInstanceMode && roomEntryGeneration > 0) {
            // Trigger Level 4 Boss Confrontation or Level 2 Mini-Boss reveal strictly on first navigation into uncleared room
            val isBossRoomCleared = currentRoom.id in effectiveClearedRooms
            if (currentRoom.isBossRoom && !isBossRoomCleared) {
                val intro = com.example.model.MachineMoonBaseStoryPresentationCatalog.bossConfrontationSequence(currentFloorNumber)
                graphicNovelTracker.acquireIfEligible(intro)?.let { activeGraphicNovel = it }
            } else if (!isBossRoomCleared) {
                val miniBoss = com.example.combat.OptionalMiniBossSignatureId.entries.firstOrNull {
                    it.roomId == currentRoom.id
                }
                if (miniBoss != null) {
                    val intro = com.example.model.MachineMoonBaseStoryPresentationCatalog.optionalMiniBossIntro(miniBoss)
                    graphicNovelTracker.acquireIfEligible(intro)?.let { activeGraphicNovel = it }
                }
            }

            val shouldStart = com.example.model.GridDungeonFoundationEngine.shouldAutoStartCombatOnRoomEntry(
                profile = effectiveProfile,
                room = currentRoom,
                weekKey = currentIsoWeek,
            )
            val entryKey = "${currentRoom.id}#$roomEntryGeneration"
            val baseMission = currentRoom.mission
            if (shouldStart && baseMission != null && entryKey != lastAutoCombatKey) {
                if (explorationSquadUnits.any { it.isAlive }) {
                    lastAutoCombatKey = entryKey
                    onLaunchRoomBattle(currentFloorNumber, currentRoom, baseMission, false)
                } else {
                    roomNoticeText = "All Rangers are downed (0 HP)! Return to an activated Checkpoint and complete a 30s Team Recovery."
                }
            }
        }
    }

    // Trigger Level 3 / Level 4 Boss Victory reveal once when a floor boss transitions from uncleared -> cleared
    var knownClearedBossRooms by remember(dungeon.id.id, currentIsoWeek) {
        mutableStateOf(
            MachineMoonBaseFloorCatalog.floors
                .mapNotNull { fl -> fl.rooms.values.firstOrNull { it.isBossRoom }?.id }
                .filter { it in effectiveClearedRooms }
                .toSet(),
        )
    }
    LaunchedEffect(effectiveClearedRooms, isCombatLocked) {
        if (isCombatLocked) return@LaunchedEffect
        val newlyClearedBossFloor = MachineMoonBaseFloorCatalog.floors.firstOrNull { fl ->
            val bossId = fl.rooms.values.firstOrNull { it.isBossRoom }?.id
            bossId != null && bossId in effectiveClearedRooms && bossId !in knownClearedBossRooms
        }
        if (newlyClearedBossFloor != null) {
            val bossId = newlyClearedBossFloor.rooms.values.first { it.isBossRoom }.id
            knownClearedBossRooms = knownClearedBossRooms + bossId
            val reveal = if (newlyClearedBossFloor.floorIndex >= 6) {
                com.example.model.MachineMoonBaseStoryPresentationCatalog.kingMondoDefeatFinale()
            } else {
                com.example.model.MachineMoonBaseStoryPresentationCatalog.floorBossVictoryReveal(newlyClearedBossFloor.floorIndex)
            }
            graphicNovelTracker.acquireIfEligible(reveal)?.let { activeGraphicNovel = it }
        }
    }

    // Fade-to-black transition alpha when moving between coordinates/floors
    val transitionAlpha = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    var mapZoomScale by remember { mutableFloatStateOf(0.85f) }
    var mapPanX by remember { mutableFloatStateOf(0f) }
    var mapPanY by remember { mutableFloatStateOf(0f) }

    val navigateWithFade: (Int, String, GridRoomDef, Boolean) -> Unit = { targetFloor, targetCoord, destRoom, openRoomMode ->
        if (isCombatLocked) {
            val msg = "Movement is locked while an unresolved Grid Dungeon combat encounter is active."
            mapNoticeText = msg
            roomNoticeText = msg
        } else {
            // Leaving a checkpoint room before 30 uninterrupted seconds ALWAYS cancels and resets recovery!
            if (recoverySession.phase == com.example.model.CheckpointRecoveryPhase.IN_PROGRESS &&
                destRoom.id != recoverySession.roomId
            ) {
                recoverySession = com.example.model.GridDungeonFoundationEngine.cancelRecoverySessionOnRoomExit(recoverySession)
            }
            mapNoticeText = null
            roomNoticeText = null
            coroutineScope.launch {
                transitionAlpha.animateTo(1f, animationSpec = tween(durationMillis = 120))
                currentFloorNumber = targetFloor
                currentCoordId = targetCoord
                roomEntryGeneration++
                onUpdateLocation(targetFloor, targetCoord)
                if (openRoomMode) {
                    isRoomInstanceMode = true
                    isMapFullscreen = false
                }
                val nextExplored = if (destRoom.id !in effectiveExploredRooms) {
                    localExploredRoomIds = localExploredRoomIds + destRoom.id
                    listOf(destRoom.id)
                } else {
                    emptyList()
                }
                val checkpointStr = if (destRoom.isCheckpoint || targetCoord == MachineMoonBaseFloorCatalog.getFloor(targetFloor).entryCoordId) {
                    "$targetFloor:$targetCoord"
                } else {
                    null
                }
                onSaveExploration(
                    nextExplored,
                    emptyList(),
                    emptyList(),
                    emptyList(),
                    emptyList(),
                    checkpointStr,
                    false,
                )
                transitionAlpha.animateTo(0f, animationSpec = tween(durationMillis = 160))
            }
        }
    }

    val performCheckpointFastTravel: (GridRoomDef) -> Unit = { targetCpRoom ->
        if (isCombatLocked) {
            val msg = "Checkpoint fast travel is locked during active combat."
            mapNoticeText = msg
            roomNoticeText = msg
        } else {
            val decision = com.example.model.GridDungeonFoundationEngine.canFastTravelToCheckpoint(
                profile = effectiveProfile,
                targetRoomId = targetCpRoom.id,
                isCombatActive = isCombatLocked,
                weekKey = currentIsoWeek,
            )
            when (decision) {
                is com.example.model.GridDungeonProgressionEngine.FloorTransitionDecision.Allowed -> {
                    val departingFloor = currentFloorNumber
                    if (recoverySession.phase == com.example.model.CheckpointRecoveryPhase.IN_PROGRESS) {
                        recoverySession = com.example.model.GridDungeonFoundationEngine.cancelRecoverySessionOnRoomExit(recoverySession)
                    }
                    onFastTravelCheckpoint(departingFloor, targetCpRoom.id) { resolvedTarget ->
                        val dest = resolvedTarget ?: targetCpRoom
                        mapZoomScale = 1f
                        mapPanX = 0f
                        mapPanY = 0f
                        navigateWithFade(dest.floorIndex, dest.coordLabel, dest, isRoomInstanceMode)
                    }
                }
                is com.example.model.GridDungeonProgressionEngine.FloorTransitionDecision.Blocked -> {
                    mapNoticeText = decision.reason
                    roomNoticeText = decision.reason
                }
            }
        }
    }

    val attemptEnterRoom: (GridFloorDef, GridRoomDef, Boolean) -> Unit = { targetFloor, destRoom, switchToRoomView ->
        when (
            val decision = com.example.model.GridDungeonProgressionEngine.validateRoomEntry(
                profile = effectiveProfile,
                floor = targetFloor,
                destRoom = destRoom,
                temporaryRunItemIds = temporaryRunItemIds,
                isCombatActive = isCombatLocked,
                weekKey = currentIsoWeek,
            )
        ) {
            is com.example.model.GridDungeonProgressionEngine.RoomEntryDecision.Allowed -> {
                navigateWithFade(targetFloor.floorIndex, destRoom.coordLabel, destRoom, switchToRoomView)
            }
            is com.example.model.GridDungeonProgressionEngine.RoomEntryDecision.Blocked -> {
                if (decision.lockReq != null && !isCombatLocked) {
                    lockBlockedPrompt = decision.lockReq
                } else {
                    mapNoticeText = decision.reason
                    roomNoticeText = decision.reason
                }
            }
        }
    }

    BackHandler {
        when {
            isMapFullscreen -> isMapFullscreen = false
            isInActiveBattleOverlay -> onReturnToBattle()
            else -> showExitConfirmation = true
        }
    }

    val baseDensity = androidx.compose.ui.platform.LocalDensity.current
    val dungeonZoomedOutDensity = remember(baseDensity) {
        androidx.compose.ui.unit.Density(
            density = baseDensity.density * com.example.combat.battlefield.BattlefieldCameraAndProjection.BATTLEFIELD_ZOOM_OUT_FACTOR,
            fontScale = baseDensity.fontScale,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("grid_dungeon_exploration_screen"),
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides dungeonZoomedOutDensity,
        ) {
        Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Tactical Dungeon Header
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, dungeon.portalPrimaryColor.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = (if (isChallengeMode) "CHALLENGE • " else "") +
                                    "${dungeon.name.uppercase()} • SEC $currentFloorNumber/${dungeon.totalFloors}",
                                fontFamily = PixelifySansFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isChallengeMode) RangerCrimson else MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val modSummary = if (isChallengeMode) {
                                "15,000+ PR • ${selectedModifierIds.size}/3 Mods • "
                            } else ""
                            Text(
                                text = "$modSummary[${currentRoom.coordLabel}] ${currentRoom.name}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CyberCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Grid Credits Badge
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianVoid,
                                border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.7f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    CanonicalResourceIcon(kind = CanonicalResourceKind.GRID_CREDS, size = 13.dp)
                                    Text(
                                        text = "${profile.gridDungeonCredits}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MorphinGold,
                                    )
                                }
                            }

                            if (!isMapFullscreen) {
                                Surface(
                                    onClick = { isRoomInstanceMode = !isRoomInstanceMode },
                                    color = if (isRoomInstanceMode) CyberCyan.copy(alpha = 0.2f) else MorphinGold.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, if (isRoomInstanceMode) CyberCyan else MorphinGold),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_toggle_map_room"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isRoomInstanceMode) Icons.Filled.GridOn else Icons.Filled.Explore,
                                            contentDescription = if (isRoomInstanceMode) "Open Map" else "Enter Room",
                                            tint = if (isRoomInstanceMode) CyberCyan else MorphinGold,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            text = if (isRoomInstanceMode) "MAP" else "ROOM",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isRoomInstanceMode) CyberCyan else MorphinGold,
                                        )
                                    }
                                }
                            }

                            if (isInActiveBattleOverlay) {
                                Button(
                                    onClick = onReturnToBattle,
                                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_return_to_battle"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SportsMma,
                                        contentDescription = "Return to Combat",
                                        tint = ObsidianVoid,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "BATTLE",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ObsidianVoid,
                                    )
                                }
                            } else {
                                Surface(
                                    onClick = { showExitConfirmation = true },
                                    color = RangerCrimson.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, RangerCrimson),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_exit_dungeon_instance"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Exit Dungeon",
                                            tint = RangerCrimson,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            text = "EXIT",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = RangerCrimson,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Compact Tactical Action & Loadout Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ExplorationQuickPill(
                            label = "PROGRESS",
                            icon = Icons.Filled.MilitaryTech,
                            accent = MorphinGold,
                            onClick = { showWeeklyProgressModal = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_explore_weekly_progress"),
                        )
                        ExplorationQuickPill(
                            label = "GEAR (${allHeldItemIds.size})",
                            icon = Icons.Filled.Shield,
                            accent = CyberCyan,
                            onClick = { showWeaponsItemsModal = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_explore_weapons_items"),
                        )
                        ExplorationQuickPill(
                            label = "SHOP",
                            icon = Icons.Filled.ShoppingBag,
                            accent = dungeon.portalPrimaryColor,
                            onClick = { showGridShopModal = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_explore_grid_shop"),
                        )
                    }
                }
            }

            // 2. Sector Switcher Strip & Grid Scanner Controls (hidden only when map is expanded fullscreen)
            if (!isMapFullscreen) {
                val scannerCharges = com.example.model.GridDungeonProgressionEngine
                    .scannerChargesRemainingForFloor(effectiveProfile, currentFloorNumber, currentIsoWeek)
                val canRechargeHere = com.example.model.GridDungeonProgressionEngine
                    .canRechargeScannerAtRoom(effectiveProfile, currentRoom, isCombatLocked, currentIsoWeek)

                if (isCombatLocked) {
                    Surface(
                        color = RangerCrimson.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, RangerCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("combat_lock_notice_banner"),
                    ) {
                        Text(
                            text = "COMBAT ACTIVE — Navigation, fast-travel, puzzles, and looting locked until encounter resolves.",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RangerCrimson,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SteelSurface.copy(alpha = 0.7f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MachineMoonBaseFloorCatalog.floors.forEach { f ->
                            val isSelected = f.floorIndex == currentFloorNumber
                            val floorCheckpoints = activatedCheckpoints.filter { it.floorIndex == f.floorIndex }
                            val hasActivatedCheckpoint = floorCheckpoints.isNotEmpty()
                            val bossClearedThisWeek = com.example.model.GridDungeonProgressionEngine
                                .isFloorBossClearedThisWeek(effectiveProfile, f.floorIndex, currentIsoWeek)
                            val sectorStateLabel = when {
                                isSelected -> "ACTIVE"
                                hasActivatedCheckpoint -> "CHECKPOINT ACTIVE"
                                else -> "NO CHECKPOINT"
                            }
                            Surface(
                                onClick = {
                                    if (f.floorIndex != currentFloorNumber) {
                                        when {
                                            isCombatLocked -> {
                                                val msg = "Floor travel is locked during active combat."
                                                mapNoticeText = msg
                                                roomNoticeText = msg
                                            }
                                            floorCheckpoints.isEmpty() -> {
                                                val msg = "Activate a Checkpoint on Sector ${f.floorIndex} during this weekly run to fast-travel there."
                                                mapNoticeText = msg
                                                roomNoticeText = msg
                                            }
                                            floorCheckpoints.size == 1 -> {
                                                performCheckpointFastTravel(floorCheckpoints.first())
                                            }
                                            else -> {
                                                showCheckpointFastTravelDialog = true
                                            }
                                        }
                                    }
                                },
                                color = when {
                                    isSelected -> MorphinGold.copy(alpha = 0.24f)
                                    !hasActivatedCheckpoint || isCombatLocked -> ObsidianVoid.copy(alpha = 0.75f)
                                    else -> ObsidianVoid
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = when {
                                        isSelected -> MorphinGold
                                        !hasActivatedCheckpoint -> RangerCrimson.copy(alpha = 0.55f)
                                        bossClearedThisWeek -> SuccessGreen.copy(alpha = 0.8f)
                                        else -> CyberCyan.copy(alpha = 0.65f)
                                    },
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("floor_selector_${f.floorIndex}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    if (!hasActivatedCheckpoint && !isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Sector ${f.floorIndex}: $sectorStateLabel",
                                            tint = RangerCrimson,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                    Text(
                                        text = "SEC ${f.floorIndex}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = when {
                                            isSelected -> MorphinGold
                                            !hasActivatedCheckpoint -> TextSecondary
                                            else -> TextPrimary
                                        },
                                    )
                                    if (bossClearedThisWeek) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Sector ${f.floorIndex} Boss Cleared ($sectorStateLabel)",
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Legitimate Checkpoint Fast Travel Button (available whenever >=1 checkpoint activated this week)
                        Surface(
                            onClick = {
                                if (isCombatLocked) {
                                    val msg = "Checkpoint fast travel is locked during active combat."
                                    mapNoticeText = msg
                                    roomNoticeText = msg
                                } else {
                                    showCheckpointFastTravelDialog = true
                                }
                            },
                            color = if (activatedCheckpoints.isNotEmpty() && !isCombatLocked) MorphinGold.copy(alpha = 0.18f) else ObsidianVoid,
                            border = BorderStroke(
                                1.dp,
                                if (activatedCheckpoints.isNotEmpty() && !isCombatLocked) MorphinGold else BorderSteel,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_top_checkpoint_fast_travel"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = "Checkpoint Fast Travel",
                                    tint = if (activatedCheckpoints.isNotEmpty() && !isCombatLocked) MorphinGold else TextSecondary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "TRAVEL (${activatedCheckpoints.size})",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (activatedCheckpoints.isNotEmpty() && !isCombatLocked) MorphinGold else TextSecondary,
                                )
                            }
                        }

                        // Permanent Dungeon Journal Button (spoiler-free discovery log)
                        Surface(
                            onClick = { showDungeonJournalDialog = true },
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_open_dungeon_journal"),
                        ) {
                            Text(
                                text = "JOURNAL",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                            )
                        }
                    }

                    // Pinned Grid Scanner Ping Button (always visible on portrait screens without horizontal scrolling)
                    Surface(
                        onClick = {
                            if (isCombatLocked) {
                                val msg = "Grid Scanner Ping is locked during active combat."
                                mapNoticeText = msg
                                roomNoticeText = msg
                            } else {
                                val pingRes = com.example.model.GridDungeonProgressionEngine.computeGridScannerPingMutation(
                                    profile = effectiveProfile,
                                    floorIndex = currentFloorNumber,
                                    isCombatActive = isCombatLocked,
                                    weekKey = currentIsoWeek,
                                )
                                pingRes.onSuccess { (updated, msg) ->
                                    val newlyFoundSecretIds = updated.gridDungeonDiscoveredSecrets.toSet() - effectiveDiscoveredSecrets
                                    localDiscoveredSecretIds = localDiscoveredSecretIds + updated.gridDungeonDiscoveredSecrets
                                    localScannerUsedFloors = localScannerUsedFloors + currentFloorNumber
                                    mapNoticeText = msg
                                    roomNoticeText = msg
                                    newlyFoundSecretIds.firstOrNull()?.let { secretId ->
                                        val secretName = floor.rooms.values.firstOrNull { it.id == secretId }?.name ?: "Hidden Chamber"
                                        val banner = com.example.model.MachineMoonBaseStoryPresentationCatalog
                                            .secretDiscoveryBanner(secretName, currentFloorNumber)
                                        graphicNovelTracker.acquireIfEligible(banner)?.let { activeGraphicNovel = it }
                                    }
                                    onTriggerScannerPing(currentFloorNumber) { }
                                }.onFailure { err ->
                                    val msg = err.localizedMessage ?: "Grid Scanner unavailable."
                                    mapNoticeText = msg
                                    roomNoticeText = msg
                                }
                            }
                        },
                        color = if (scannerCharges > 0 && !isCombatLocked) CyberCyan.copy(alpha = 0.2f) else ObsidianVoid,
                        border = BorderStroke(
                            1.dp,
                            if (scannerCharges > 0 && !isCombatLocked) CyberCyan else BorderSteel,
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_grid_scanner_ping"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = "Grid Scanner Ping",
                                tint = if (scannerCharges > 0 && !isCombatLocked) CyberCyan else TextSecondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "SCAN $scannerCharges/1",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (scannerCharges > 0 && !isCombatLocked) CyberCyan else TextSecondary,
                            )
                        }
                    }

                    // Pinned Contextual Scanner Recharge Button (visible immediately when at an eligible Checkpoint)
                    if (canRechargeHere) {
                        Surface(
                            onClick = {
                                val rechargeRes = com.example.model.GridDungeonProgressionEngine.computeGridScannerRechargeMutation(
                                    profile = effectiveProfile,
                                    floorIndex = currentFloorNumber,
                                    roomId = currentRoom.id,
                                    isCombatActive = isCombatLocked,
                                    weekKey = currentIsoWeek,
                                )
                                rechargeRes.onSuccess { (_, msg) ->
                                    localScannerUsedFloors = localScannerUsedFloors - currentFloorNumber
                                    localScannerRechargedFloors = localScannerRechargedFloors + currentFloorNumber
                                    mapNoticeText = msg
                                    roomNoticeText = msg
                                    onRechargeScanner(currentFloorNumber, currentRoom.id) { }
                                }.onFailure { err ->
                                    val msg = err.localizedMessage ?: "Checkpoint recharge unavailable."
                                    mapNoticeText = msg
                                    roomNoticeText = msg
                                }
                            },
                            color = MorphinGold.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, MorphinGold),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_recharge_scanner"),
                        ) {
                            Text(
                                text = "RECHARGE SCANNER",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
                            )
                        }
                    }
                }
            }

            if (isRoomInstanceMode && !isMapFullscreen && roomNoticeText != null) {
                Surface(
                    color = RangerCrimson.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, RangerCrimson),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                        .testTag("dungeon_navigation_notice"),
                ) {
                    Text(
                        text = roomNoticeText!!,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            // 3. Main Content Body: Coordinate Map View OR Playable Room Instance
            if (!isRoomInstanceMode || isMapFullscreen) {
                InteractiveDungeonMapView(
                    dungeon = dungeon,
                    floor = floor,
                    currentCoordId = currentCoordId,
                    exploredRoomIds = effectiveExploredRooms,
                    discoveredSecretIds = effectiveDiscoveredSecrets,
                    activatedCheckpointIds = activatedCheckpointRoomIds,
                    discoveredCrossFloorIds = discoveredCrossFloorIds,
                    clearedRoomIds = effectiveClearedRooms,
                    claimedRoomIds = effectiveClaimedRooms,
                    solvedPuzzleIds = effectiveSolvedPuzzles,
                    triggeredBossRoomIds = effectiveTriggeredBossRooms,
                    effectiveProfile = effectiveProfile,
                    temporaryRunItemIds = temporaryRunItemIds,
                    currentIsoWeek = currentIsoWeek,
                    zoomScale = mapZoomScale,
                    panX = mapPanX,
                    panY = mapPanY,
                    isMapFullscreen = isMapFullscreen,
                    showLegendOverlay = showLegendOverlay,
                    mapNoticeText = mapNoticeText,
                    onTransform = { zoomDelta, panDeltaX, panDeltaY ->
                        val maxPan = (maxOf(floor.effectiveGridWidth, floor.effectiveGridHeight) * 64f).coerceAtLeast(480f)
                        mapZoomScale = (mapZoomScale * zoomDelta).coerceIn(0.45f, 2.3f)
                        mapPanX = (mapPanX + panDeltaX).coerceIn(-maxPan, maxPan)
                        mapPanY = (mapPanY + panDeltaY).coerceIn(-maxPan, maxPan)
                    },
                    onZoomIn = { mapZoomScale = (mapZoomScale + 0.25f).coerceAtMost(2.3f) },
                    onZoomOut = { mapZoomScale = (mapZoomScale - 0.25f).coerceAtLeast(0.45f) },
                    onRecenter = {
                        mapZoomScale = 0.85f
                        mapPanX = 0f
                        mapPanY = 0f
                        mapNoticeText = null
                    },
                    onToggleFullscreen = { isMapFullscreen = !isMapFullscreen },
                    onToggleLegend = { showLegendOverlay = !showLegendOverlay },
                    onEnterSelectedRoom = {
                        isRoomInstanceMode = true
                        isMapFullscreen = false
                    },
                    onCellSelected = { coordId, cellRoom, state ->
                        if (isCombatLocked) {
                            mapNoticeText = "Map travel is locked while an unresolved Grid Dungeon combat encounter is active."
                            return@InteractiveDungeonMapView
                        }
                        if (cellRoom == null || state == GridRoomState.INACCESSIBLE) {
                            return@InteractiveDungeonMapView
                        }
                        if (coordId == currentCoordId) {
                            isRoomInstanceMode = true
                            isMapFullscreen = false
                            return@InteractiveDungeonMapView
                        }
                        // 1. Legitimate physical corridor navigation ONLY between directly connected adjacent rooms
                        val physicalDir = com.example.model.GridDungeonFoundationEngine.isPhysicallyAdjacentConnected(
                            fromRoom = currentRoom,
                            toRoom = cellRoom,
                        )
                        if (physicalDir != null) {
                            attemptEnterRoom(floor, cellRoom, true)
                            return@InteractiveDungeonMapView
                        }
                        // 2. Legitimate checkpoint fast travel ONLY if the tapped cell is an activated checkpoint
                        if (cellRoom.hasCheckpoint && cellRoom.id in activatedCheckpointRoomIds) {
                            performCheckpointFastTravel(cellRoom)
                            return@InteractiveDungeonMapView
                        }
                        // 3. NO arbitrary room teleportation!
                        mapNoticeText = "Normal navigation follows physically connected corridors. Use an activated Checkpoint for fast travel."
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            } else {
                // Playable Room Instance View (Battlefield Presentation + Checkpoints + Cross-Floor + Directional Controls)
                PlayableRoomInstanceContent(
                    floor = floor,
                    room = currentRoom,
                    explorationStageState = explorationStageState,
                    explorationSquadUnits = explorationSquadUnits,
                    isRoomCleared = currentRoom.id in effectiveClearedRooms ||
                        (currentRoom.puzzle?.id in effectiveSolvedPuzzles) ||
                        (currentRoom.id in effectiveClaimedRooms),
                    isCacheClaimed = currentRoom.id in effectiveClaimedRooms,
                    isPuzzleSolved = currentRoom.puzzle?.id in effectiveSolvedPuzzles,
                    isBossTriggered = currentRoom.bossTriggerCondition == null || (
                        currentRoom.id in effectiveTriggeredBossRooms &&
                            (
                                currentRoom.id != "M6_B2" ||
                                    com.example.model.GridDungeonProgressionEngine.hasImperialRoyalKeycard(effectiveProfile)
                                )
                        ),
                    isBossDefeatedThisWeek = currentRoom.id in effectiveClearedRooms,
                    isCheckpointActivated = currentRoom.id in activatedCheckpointRoomIds,
                    isCheckpointRecoveryConsumed = com.example.model.GridDungeonFoundationEngine.isCheckpointRecoveryConsumed(
                        effectiveProfile,
                        currentRoom.id,
                        currentIsoWeek,
                    ),
                    recoverySession = recoverySession,
                    activatedCheckpointsCount = activatedCheckpoints.size,
                    heldItemIds = allHeldItemIds,
                    discoveredSecretIds = effectiveDiscoveredSecrets,
                    effectiveProfile = effectiveProfile,
                    temporaryRunItemIds = temporaryRunItemIds,
                    currentIsoWeek = currentIsoWeek,
                    isInActiveBattleOverlay = isInActiveBattleOverlay,
                    isCombatLocked = isCombatLocked,
                    selectedSceneryKey = selectedSceneryKey,
                    onSelectScenery = { key -> selectedSceneryKey = key },
                    onOpenEnvObjectInteraction = { obj ->
                        if (!isCombatLocked) interactingEnvObject = obj
                    },
                    onInspectEnvObject = { obj ->
                        if (!isCombatLocked) inspectedEnvObject = obj
                    },
                    onOpenPedestal = { ped ->
                        if (!isCombatLocked) activePedestalDialog = ped to false
                    },
                    onInspectPedestal = { ped ->
                        if (!isCombatLocked) activePedestalDialog = ped to true
                    },
                    onOpenCipherConsole = { console ->
                        if (!isCombatLocked) {
                            lastCipherResult = null
                            activeCipherConsole = console
                        }
                    },
                    onOpenOptionalPuzzle = { optPuz ->
                        if (!isCombatLocked) {
                            optionalPuzzleFeedback = null
                            activeOptionalPuzzle = optPuz
                        }
                    },
                    onOpenZeoSanctum = {
                        if (!isCombatLocked) showZeoSanctumDialog = true
                    },
                    onActivateCheckpoint = { cpRoom ->
                        val res = com.example.model.GridDungeonFoundationEngine.computeCheckpointActivationMutation(
                            profile = effectiveProfile,
                            roomId = cpRoom.id,
                            isCombatActive = isCombatLocked,
                            weekKey = currentIsoWeek,
                        )
                        res.onSuccess { (_, msg) ->
                            localActivatedCheckpointRoomIds = localActivatedCheckpointRoomIds + cpRoom.id
                            roomNoticeText = msg
                            onActivateCheckpoint(cpRoom.id) { }
                        }.onFailure { err ->
                            roomNoticeText = err.localizedMessage ?: "Unable to activate checkpoint."
                        }
                    },
                    onInitiateCheckpointRecovery = { cpRoom ->
                        val sessionRes = com.example.model.GridDungeonFoundationEngine.initiateRecoverySession(
                            profile = effectiveProfile,
                            roomId = cpRoom.id,
                            isCombatActive = isCombatLocked,
                            weekKey = currentIsoWeek,
                        )
                        sessionRes.onSuccess { started ->
                            recoverySession = started
                            roomNoticeText = "Recovery initiated — remain in ${cpRoom.checkpointDef?.title ?: cpRoom.name} for 30 uninterrupted seconds."
                        }.onFailure { err ->
                            roomNoticeText = err.localizedMessage ?: "Checkpoint recovery unavailable."
                        }
                    },
                    onCancelCheckpointRecovery = {
                        recoverySession = com.example.model.GridDungeonFoundationEngine.cancelRecoverySessionOnRoomExit(recoverySession)
                        roomNoticeText = "Checkpoint recovery cancelled. Countdown reset to 30 seconds."
                    },
                    onOpenCheckpointFastTravel = {
                        if (!isCombatLocked) showCheckpointFastTravelDialog = true
                    },
                    onDiscoverCrossFloorLink = { link ->
                        val res = com.example.model.GridDungeonFoundationEngine.computeCrossFloorDiscoveryMutation(
                            profile = effectiveProfile,
                            connectionId = link.id,
                            isCombatActive = isCombatLocked,
                            weekKey = currentIsoWeek,
                        )
                        res.onSuccess { (_, msg) ->
                            localDiscoveredCrossFloorIds = localDiscoveredCrossFloorIds + link.id
                            roomNoticeText = msg
                            onDiscoverCrossFloorConnection(link.id) { }
                        }.onFailure { err ->
                            roomNoticeText = err.localizedMessage ?: "Could not reveal passage."
                        }
                    },
                    onTraverseCrossFloorLink = { link ->
                        val res = com.example.model.GridDungeonFoundationEngine.computeCrossFloorTraversalMutation(
                            profile = effectiveProfile,
                            fromFloor = currentFloorNumber,
                            connectionId = link.id,
                            isCombatActive = isCombatLocked,
                            weekKey = currentIsoWeek,
                        )
                        res.onSuccess { (_, destRoom) ->
                            val departingFloor = currentFloorNumber
                            onTraverseCrossFloorConnection(departingFloor, link.id) { target ->
                                val resolved = target ?: destRoom
                                localReachedFloors = localReachedFloors + resolved.floorIndex
                                mapZoomScale = 1f
                                mapPanX = 0f
                                mapPanY = 0f
                                navigateWithFade(resolved.floorIndex, resolved.coordLabel, resolved, true)
                            }
                        }.onFailure { err ->
                            roomNoticeText = err.localizedMessage ?: "Cross-floor passage is sealed."
                        }
                    },
                    onOpenPuzzle = { puzzle ->
                        if (isCombatLocked) {
                            roomNoticeText = "Puzzle terminals are locked during active Grid Dungeon combat."
                        } else {
                            activePuzzle = puzzle
                            activePuzzleRoom = currentRoom
                        }
                    },
                    onClaimCache = { cacheRoom ->
                        if (isCombatLocked) {
                            roomNoticeText = "Room caches cannot be claimed during active Grid Dungeon combat."
                        } else {
                            onClaimRoomReward(cacheRoom) { msg ->
                                if (msg != null) {
                                    localClaimedRoomIds = localClaimedRoomIds + cacheRoom.id
                                }
                            }
                        }
                    },
                    onInvestigateSecretClue = { secretRoomId ->
                        if (isCombatLocked) {
                            roomNoticeText = "Clue investigation is locked during active Grid Dungeon combat."
                        } else {
                            val res = com.example.model.GridDungeonProgressionEngine.computeSecretDiscoveryMutation(
                                profile = effectiveProfile,
                                secretRoomId = secretRoomId,
                                isCombatActive = isCombatLocked,
                                weekKey = currentIsoWeek,
                            )
                            res.onSuccess { (_, msg) ->
                                localDiscoveredSecretIds = localDiscoveredSecretIds + secretRoomId
                                roomNoticeText = msg
                                onDiscoverSecretRoom(secretRoomId) { }
                            }.onFailure { err ->
                                roomNoticeText = err.localizedMessage ?: "Unable to investigate secret passage."
                            }
                        }
                    },
                    onTriggerBoss = { bossRoom ->
                        if (isCombatLocked) {
                            roomNoticeText = "Boss triggers are locked during active Grid Dungeon combat."
                        } else if (
                            bossRoom.id == "M6_B2" &&
                            !com.example.model.GridDungeonProgressionEngine.hasImperialRoyalKeycard(effectiveProfile)
                        ) {
                            roomNoticeText = "Queen Machina's permanent Imperial Royal Keycard is required to unseal King Mondo's Throne Arena [B2]."
                        } else if (bossRoom.id !in localTriggeredBossRoomIds) {
                            localTriggeredBossRoomIds = localTriggeredBossRoomIds + bossRoom.id
                            onRecordRunBossTrigger(bossRoom.id)
                            onSaveExploration(
                                listOf(bossRoom.id),
                                emptyList(),
                                emptyList(),
                                emptyList(),
                                listOf(bossRoom.id),
                                "${bossRoom.floorIndex}:${bossRoom.coordLabel}",
                                false,
                            )
                        }
                    },
                    onAscendFloor = { nextFloorIdx ->
                        when (
                            val decision = com.example.model.GridDungeonProgressionEngine.validateFloorTransition(
                                profile = effectiveProfile,
                                fromFloor = currentFloorNumber,
                                toFloor = nextFloorIdx,
                                isCombatActive = isCombatLocked,
                                weekKey = currentIsoWeek,
                            )
                        ) {
                            is com.example.model.GridDungeonProgressionEngine.FloorTransitionDecision.Allowed -> {
                                onAscendGridFloor(currentFloorNumber, nextFloorIdx) { allowed ->
                                    if (allowed) {
                                        localReachedFloors = localReachedFloors + nextFloorIdx
                                        val nextFloor = MachineMoonBaseFloorCatalog.getFloor(nextFloorIdx)
                                        val entryRoom = nextFloor.roomAt(nextFloor.entryCoordId) ?: nextFloor.rooms.values.first()
                                        navigateWithFade(nextFloorIdx, entryRoom.coordLabel, entryRoom, true)
                                    } else {
                                        roomNoticeText = "Sector $nextFloorIdx transit verification failed."
                                    }
                                }
                            }
                            is com.example.model.GridDungeonProgressionEngine.FloorTransitionDecision.Blocked -> {
                                roomNoticeText = decision.reason
                            }
                        }
                    },
                    onLaunchBattle = { room ->
                        if (isCombatLocked) {
                            roomNoticeText = "Resolve the active Grid Dungeon battle first."
                        } else if (explorationSquadUnits.none { it.isAlive }) {
                            roomNoticeText = "All Rangers are downed (0 HP)! Recover at an activated Checkpoint before engaging combat."
                        } else {
                            val baseMission = room.mission ?: return@PlayableRoomInstanceContent
                            val isFirstClear = room.bossDef != null &&
                                (profile.gridDungeonBossClears[room.bossDef.id] ?: 0L) == 0L
                            onLaunchRoomBattle(currentFloorNumber, room, baseMission, isFirstClear)
                        }
                    },
                    onReturnToBattle = onReturnToBattle,
                    onNavigateDirection = { direction ->
                        if (isCombatLocked) {
                            roomNoticeText = "Directional exits are locked while Grid Dungeon combat is active."
                        } else if (direction in currentRoom.connections) {
                            val targetCoord = GridCoordinate(
                                currentRoom.coordinate.col + direction.dx,
                                currentRoom.coordinate.row + direction.dy,
                            )
                            val targetRoom = floor.roomAt(targetCoord.id)
                            if (targetRoom != null) {
                                attemptEnterRoom(floor, targetRoom, true)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }
        }

        // Fade-to-Black Transition Veil
        if (transitionAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = transitionAlpha.value.coerceIn(0f, 1f))),
            )
        }

        // Reusable 4-Level Living Graphic Novel Presentation Layer (non-blocking L1 / skippable L2-L4)
        com.example.ui.components.LivingGraphicNovelOverlay(
            presentation = activeGraphicNovel,
            onDismiss = { activeGraphicNovel = null },
            floorIndex = currentFloorNumber,
        )
        }
        }
    }

    // --- Interactive Popups inside Exploration Instance ---

    val ownedRangerMap = remember(data.rangers) { data.rangers.associateBy { it.rangerId } }
    val squadMaxHpMap = remember(explorationSquadUnits) {
        explorationSquadUnits.associate { it.id to it.maxHp }
    }

    if (inspectedEnvObject != null && !isCombatLocked) {
        val obj = inspectedEnvObject!!
        val report = remember(obj.id, effectiveProfile, ownedRangerMap, currentIsoWeek) {
            com.example.model.MachineMoonBaseEnvironmentEngine.inspectEnvironmentObject(
                profile = effectiveProfile,
                ownedRangers = ownedRangerMap,
                objectId = obj.id,
                weekKey = currentIsoWeek,
            ).getOrNull()
        }
        if (report != null) {
            com.example.ui.components.EnvObjectInspectionDialog(
                report = report,
                onInteractNow = {
                    inspectedEnvObject = null
                    interactingEnvObject = obj
                },
                onDismiss = { inspectedEnvObject = null },
            )
        }
    }

    if (interactingEnvObject != null && !isCombatLocked) {
        val obj = interactingEnvObject!!
        val report = remember(obj.id, effectiveProfile, ownedRangerMap, currentIsoWeek) {
            com.example.model.MachineMoonBaseEnvironmentEngine.inspectEnvironmentObject(
                profile = effectiveProfile,
                ownedRangers = ownedRangerMap,
                objectId = obj.id,
                weekKey = currentIsoWeek,
            ).getOrNull()
        }
        if (report != null) {
            com.example.ui.components.EnvObjectInteractionDialog(
                report = report,
                onSelectMethod = { methodId ->
                    val localRes = com.example.model.MachineMoonBaseEnvironmentEngine.executeEnvironmentObjectInteraction(
                        profile = effectiveProfile,
                        ownedRangers = ownedRangerMap,
                        objectId = obj.id,
                        methodId = methodId,
                        isCombatActive = isCombatLocked,
                        squadMaxHpByRangerId = squadMaxHpMap,
                        weekKey = currentIsoWeek,
                    )
                    localRes.onSuccess { res ->
                        localEnvProfileOverlay = res.updatedProfile
                        roomNoticeText = "${res.feedbackTitle}: ${res.feedbackMessage}"
                        onExecuteEnvInteraction(obj.id, methodId, squadMaxHpMap) { remoteRes ->
                            if (remoteRes != null) {
                                localEnvProfileOverlay = remoteRes.updatedProfile
                            }
                        }
                        interactingEnvObject = null
                    }.onFailure { err ->
                        roomNoticeText = err.localizedMessage ?: "Interaction failed."
                    }
                },
                onDismiss = { interactingEnvObject = null },
            )
        }
    }

    if (activeOptionalPuzzle != null && !isCombatLocked) {
        val optPuz = activeOptionalPuzzle!!
        com.example.ui.components.OptionalSidePuzzleDialog(
            puzzle = optPuz,
            profile = effectiveProfile,
            weekKey = currentIsoWeek,
            feedbackBanner = optionalPuzzleFeedback,
            onSelectStep = { stepIdx ->
                val localRes = com.example.model.MachineMoonBaseEnvironmentEngine.submitOptionalSidePuzzleStep(
                    profile = effectiveProfile,
                    puzzleId = optPuz.id,
                    stepIndex = stepIdx,
                    isCombatActive = isCombatLocked,
                    squadMaxHpByRangerId = squadMaxHpMap,
                    weekKey = currentIsoWeek,
                )
                localRes.onSuccess { res ->
                    localEnvProfileOverlay = res.updatedProfile
                    optionalPuzzleFeedback = "${res.feedbackTitle}: ${res.feedbackMessage}"
                    roomNoticeText = res.feedbackMessage
                    onSubmitOptionalPuzzleStep(optPuz.id, stepIdx, squadMaxHpMap) { remoteRes ->
                        if (remoteRes != null) {
                            localEnvProfileOverlay = remoteRes.updatedProfile
                        }
                    }
                }.onFailure { err ->
                    optionalPuzzleFeedback = err.localizedMessage ?: "Optional puzzle locked."
                }
            },
            onDismiss = {
                activeOptionalPuzzle = null
                optionalPuzzleFeedback = null
            },
        )
    }

    if (activeCipherConsole != null && !isCombatLocked) {
        val console = activeCipherConsole!!
        com.example.ui.components.ZeoCipherConsoleDialog(
            console = console,
            profile = effectiveProfile,
            weekKey = currentIsoWeek,
            lastResult = lastCipherResult,
            onSubmitCode = { digits ->
                val localRes = com.example.model.MachineMoonBaseEnvironmentEngine.submitCipherConsoleCode(
                    profile = effectiveProfile,
                    consoleId = console.id,
                    enteredDigits = digits,
                    isCombatActive = isCombatLocked,
                    squadMaxHpByRangerId = squadMaxHpMap,
                    weekKey = currentIsoWeek,
                )
                localRes.onSuccess { res ->
                    localEnvProfileOverlay = res.updatedProfile
                    lastCipherResult = res
                    roomNoticeText = res.feedbackMessage
                    onSubmitCipherCode(console.id, digits, squadMaxHpMap) { remoteRes ->
                        if (remoteRes != null) {
                            localEnvProfileOverlay = remoteRes.updatedProfile
                            lastCipherResult = remoteRes
                        }
                    }
                }.onFailure { err ->
                    roomNoticeText = err.localizedMessage ?: "Cipher input error."
                }
            },
            onDismiss = {
                activeCipherConsole = null
                lastCipherResult = null
            },
        )
    }

    if (activePedestalDialog != null && !isCombatLocked) {
        val (pedestal, inspectOnly) = activePedestalDialog!!
        com.example.ui.components.WeaponPedestalDialog(
            pedestal = pedestal,
            profile = effectiveProfile,
            weekKey = currentIsoWeek,
            inspectOnly = inspectOnly,
            onPlaceWeapon = {
                val localRes = com.example.model.MachineMoonBaseEnvironmentEngine.placeWeaponOnPedestal(
                    profile = effectiveProfile,
                    pedestalId = pedestal.id,
                    isCombatActive = isCombatLocked,
                    weekKey = currentIsoWeek,
                )
                localRes.onSuccess { res ->
                    localEnvProfileOverlay = res.updatedProfile
                    roomNoticeText = res.feedbackMessage
                    val activatedCount = com.example.model.MachineMoonBaseEnvironmentEngine
                        .placedPedestalFloorIndices(res.updatedProfile, currentIsoWeek)
                        .size
                    val reveal = com.example.model.MachineMoonBaseStoryPresentationCatalog
                        .weaponPedestalActivatedReveal(pedestal, activatedCount)
                    graphicNovelTracker.acquireIfEligible(reveal)?.let { activeGraphicNovel = it }
                    onPlaceWeaponPedestal(pedestal.id) { remoteRes ->
                        if (remoteRes != null) {
                            localEnvProfileOverlay = remoteRes.updatedProfile
                        }
                    }
                    activePedestalDialog = null
                }.onFailure { err ->
                    roomNoticeText = err.localizedMessage ?: "Cannot place weapon on pedestal."
                }
            },
            onDismiss = { activePedestalDialog = null },
        )
    }

    if (showZeoSanctumDialog && !isCombatLocked) {
        val sanctumStatus = remember(effectiveProfile, currentIsoWeek) {
            com.example.model.MachineMoonBaseEnvironmentEngine.evaluateZeoCrystalUnlockStatus(
                profile = effectiveProfile,
                weekKey = currentIsoWeek,
            )
        }
        com.example.ui.components.ZeoCrystalSanctumDialog(
            status = sanctumStatus,
            onClaimAura = {
                val localRes = com.example.model.MachineMoonBaseEnvironmentEngine.claimZeoCrystalPedestalAura(
                    profile = effectiveProfile,
                    isCombatActive = isCombatLocked,
                    weekKey = currentIsoWeek,
                )
                localRes.onSuccess { res ->
                    localEnvProfileOverlay = res.updatedProfile
                    roomNoticeText = res.feedbackMessage
                    val reveal = com.example.model.MachineMoonBaseStoryPresentationCatalog.zeoCrystalAuraUnlockedReveal()
                    graphicNovelTracker.acquireIfEligible(reveal)?.let { activeGraphicNovel = it }
                    showZeoSanctumDialog = false
                    onClaimZeoCrystalAura { remoteRes ->
                        if (remoteRes != null) localEnvProfileOverlay = remoteRes.updatedProfile
                    }
                }.onFailure { err ->
                    roomNoticeText = err.localizedMessage ?: "Zeo Crystal Pedestal remains sealed."
                }
            },
            onClaimSanctumChest = {
                val localRes = com.example.model.MachineMoonBaseEnvironmentEngine.claimZeoCrystalSanctumChest(
                    profile = effectiveProfile,
                    isCombatActive = isCombatLocked,
                    weekKey = currentIsoWeek,
                )
                localRes.onSuccess { res ->
                    localEnvProfileOverlay = res.updatedProfile
                    roomNoticeText = res.feedbackMessage
                    onClaimZeoSanctumChest { remoteRes ->
                        if (remoteRes != null) localEnvProfileOverlay = remoteRes.updatedProfile
                    }
                }.onFailure { err ->
                    roomNoticeText = err.localizedMessage ?: "Sanctum chest unavailable."
                }
            },
            onDismiss = { showZeoSanctumDialog = false },
        )
    }

    if (showDungeonJournalDialog) {
        com.example.ui.components.GridDungeonJournalDialog(
            profile = effectiveProfile,
            onDismiss = { showDungeonJournalDialog = false },
        )
    }

    if (activePuzzle != null && activePuzzleRoom != null) {
        val puz = activePuzzle!!
        val r = activePuzzleRoom!!
        val solvedThisWeek = puz.id in effectiveSolvedPuzzles
        val historicallyDiscovered = puz.id in effectiveDiscoveredPuzzles
        var evaluatedInDialog by remember(puz.id) { mutableStateOf(false) }
        InteractivePuzzleDialog(
            puzzle = puz,
            isSolvedThisWeek = solvedThisWeek,
            isHistoricallyDiscovered = historicallyDiscovered,
            isChallengeMode = isChallengeMode,
            onDismiss = {
                activePuzzle = null
                activePuzzleRoom = null
            },
            onEvalResult = { evalResult ->
                evaluatedInDialog = true
                localSolvedPuzzleIds = localSolvedPuzzleIds + puz.id
                localDiscoveredPuzzleIds = localDiscoveredPuzzleIds + puz.id
                localClaimedRoomIds = localClaimedRoomIds + r.id
                evalResult.unlockedSecretRoomId?.let { secId ->
                    localDiscoveredSecretIds = localDiscoveredSecretIds + secId
                }
                puz.rewardTemporaryItem?.let { item ->
                    onCollectTemporaryItem(item.id)
                }
                onSolvePuzzle(r, evalResult) { msg ->
                    if (msg != null) {
                        roomNoticeText = msg
                    }
                }
                onSaveExploration(
                    listOf(r.id),
                    listOf(puz.id),
                    listOf(r.id),
                    listOfNotNull(puz.rewardTemporaryItem?.id),
                    emptyList(),
                    "${r.floorIndex}:${r.coordLabel}",
                    false,
                )
            },
            onSolved = {
                if (!evaluatedInDialog) {
                    localSolvedPuzzleIds = localSolvedPuzzleIds + puz.id
                    localDiscoveredPuzzleIds = localDiscoveredPuzzleIds + puz.id
                    puz.rewardTemporaryItem?.let { item ->
                        onCollectTemporaryItem(item.id)
                    }
                    if (r.id !in effectiveClaimedRooms) {
                        onClaimRoomReward(r) { msg ->
                            if (msg != null) {
                                localClaimedRoomIds = localClaimedRoomIds + r.id
                            }
                        }
                    }
                    onSaveExploration(
                        listOf(r.id),
                        listOf(puz.id),
                        listOf(r.id),
                        listOfNotNull(puz.rewardTemporaryItem?.id),
                        emptyList(),
                        "${r.floorIndex}:${r.coordLabel}",
                        false,
                    )
                }
                activePuzzle = null
                activePuzzleRoom = null
            },
        )
    }

    if (lockBlockedPrompt != null) {
        val req = lockBlockedPrompt!!
        AlertDialog(
            onDismissRequest = { lockBlockedPrompt = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Filled.Lock, contentDescription = null, tint = RangerCrimson)
                    Text(text = "CORRIDOR LOCKED", color = RangerCrimson, fontWeight = FontWeight.ExtraBold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Required Key: ${req.keyItemName}",
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = req.hint,
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { lockBlockedPrompt = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("UNDERSTOOD", color = ObsidianVoid, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
        )
    }

    if (showWeeklyProgressModal) {
        GridDungeonWeeklyProgressDialog(
            dungeon = dungeon,
            profile = profile,
            zords = data.zords,
            hasClearedMondoThisWeek = hasClearedMondoThisWeek,
            currentWeekKey = currentIsoWeek,
            onDismiss = { showWeeklyProgressModal = false },
        )
    }

    if (showWeaponsItemsModal) {
        GridDungeonWeaponsItemsDialog(
            profile = profile,
            rangers = data.rangers,
            temporaryRunItemIds = temporaryRunItemIds,
            onEquipWeapon = onEquipWeapon,
            onSelectPassive = onSelectPassive,
            onSelectChallengeWeaponPerks = onSelectChallengeWeaponPerks,
            onDismiss = { showWeaponsItemsModal = false },
        )
    }

    if (showGridShopModal) {
        GridDungeonShopDialog(
            data = data,
            currentWeekKey = currentIsoWeek,
            dungeonId = dungeon.id.id,
            isCombatLocked = isCombatLocked,
            onOpenChest = onOpenChest,
            onOpenDungeonSupplyChest = onOpenDungeonSupplyChest,
            onPurchaseOffer = onPurchaseOffer,
            onDismiss = { showGridShopModal = false },
        )
    }

    if (showExitConfirmation) {
        AlertDialog(
            onDismissRequest = { showExitConfirmation = false },
            title = {
                Text(
                    text = "EXIT ${dungeon.name.uppercase()}?",
                    color = RangerCrimson,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Text(
                    text = "Your weekly boss clears, weekly keys, and last checkpoint remain saved, but temporary infiltration tools carried for this run will be cleared upon leaving the dungeon.",
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirmation = false
                        onExitDungeon()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_confirm_exit_dungeon"),
                ) {
                    Text("LEAVE DUNGEON", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExitConfirmation = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("STAY IN DUNGEON", color = CyberCyan, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = CommandDeck,
        )
    }

    if (showCheckpointFastTravelDialog) {
        CheckpointFastTravelDialog(
            currentRoomId = currentRoom.id,
            activatedCheckpoints = activatedCheckpoints,
            profile = effectiveProfile,
            weekKey = currentIsoWeek,
            onSelectCheckpoint = { targetCp ->
                showCheckpointFastTravelDialog = false
                performCheckpointFastTravel(targetCp)
            },
            onDismiss = { showCheckpointFastTravelDialog = false },
        )
    }
}

@Composable
private fun InteractiveDungeonMapView(
    dungeon: GridDungeonDef,
    floor: GridFloorDef,
    currentCoordId: String,
    exploredRoomIds: Set<String>,
    discoveredSecretIds: Set<String>,
    activatedCheckpointIds: Set<String>,
    discoveredCrossFloorIds: Set<String>,
    clearedRoomIds: Set<String>,
    claimedRoomIds: Set<String>,
    solvedPuzzleIds: Set<String>,
    triggeredBossRoomIds: Set<String>,
    effectiveProfile: com.example.model.PlayerProfile,
    temporaryRunItemIds: List<String>,
    currentIsoWeek: String,
    zoomScale: Float,
    panX: Float,
    panY: Float,
    isMapFullscreen: Boolean,
    showLegendOverlay: Boolean,
    mapNoticeText: String?,
    onTransform: (zoomDelta: Float, panDeltaX: Float, panDeltaY: Float) -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onRecenter: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleLegend: () -> Unit,
    onEnterSelectedRoom: () -> Unit,
    onCellSelected: (coordId: String, room: GridRoomDef?, state: GridRoomState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeRoom = floor.roomAt(currentCoordId)
    val visibleCols = remember(floor) {
        ((floor.rooms.values.maxOfOrNull { it.coordinate.col } ?: 5) + 2)
            .coerceIn(8, floor.effectiveGridWidth)
    }
    val visibleRows = remember(floor) {
        ((floor.rooms.values.maxOfOrNull { it.coordinate.row } ?: 5) + 2)
            .coerceIn(7, floor.effectiveGridHeight)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Map Sector Banner + Zoom / Expand / Legend Controls
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.dp, dungeon.portalPrimaryColor.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = floor.name.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${floor.effectiveGridWidth}×${floor.effectiveGridHeight} Expandable Grid • ${floor.departmentIdentity.ifBlank { floor.mapShape.label }} • Zoom ${(zoomScale * 100).roundToInt()}%",
                        fontSize = 9.5.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MapControlIconButton(
                        icon = Icons.Filled.Info,
                        contentDescription = "Toggle Map Legend",
                        tint = if (showLegendOverlay) MorphinGold else CyberCyan,
                        onClick = onToggleLegend,
                        modifier = Modifier.testTag("btn_toggle_map_legend"),
                    )
                    MapControlIconButton(
                        icon = if (isMapFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                        contentDescription = if (isMapFullscreen) "Exit Fullscreen Map" else "Expand Fullscreen Map",
                        tint = MorphinGold,
                        onClick = onToggleFullscreen,
                        modifier = Modifier.testTag("btn_toggle_fullscreen_map"),
                    )
                }
            }
        }

        if (mapNoticeText != null) {
            Surface(
                color = RangerCrimson.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, RangerCrimson),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = mapNoticeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        // Interactive Coordinate Grid Canvas (Pinch-to-Zoom, Drag Pan, A1–D4 Matrix)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A0D14))
                .border(1.5.dp, dungeon.portalPrimaryColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .clipToBounds()
                .pointerInput(floor.floorIndex) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        onTransform(zoom, pan.x, pan.y)
                    }
                }
                .testTag("dungeon_coordinate_map_canvas"),
        ) {
            // Subtle Dungeon Floor Backdrop Texture inside Map
            Image(
                painter = painterResource(id = dungeon.bladeBackdropResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.14f,
                modifier = Modifier.fillMaxSize(),
            )

            // Transformable Expandable Coordinate Matrix (20x20 baseline, sparse department footprints, progressive discovery)
            val isExpandedGrid = visibleCols > 4 || visibleRows > 4
            val tileSizeDp = if (isExpandedGrid) 52.dp else 0.dp
            val matrixWidthDp = if (isExpandedGrid) (24.dp + (tileSizeDp + 6.dp) * visibleCols) else 0.dp
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .then(
                        if (isExpandedGrid) {
                            Modifier.requiredWidth(matrixWidthDp + 24.dp)
                        } else {
                            Modifier.fillMaxWidth()
                        },
                    )
                    .padding(12.dp)
                    .offset { IntOffset(panX.roundToInt(), panY.roundToInt()) }
                    .graphicsLayer(scaleX = zoomScale, scaleY = zoomScale),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Column Coordinate Headers (A..Z, AA.. expandable)
                Row(
                    modifier = if (isExpandedGrid) Modifier.width(matrixWidthDp) else Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Spacer(modifier = Modifier.width(18.dp))
                    for (col in 0 until visibleCols) {
                        Text(
                            text = GridCoordinate.columnLabel(col),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = if (isExpandedGrid) Modifier.width(tileSizeDp) else Modifier.weight(1f),
                        )
                    }
                }

                for (row in 0 until visibleRows) {
                    Row(
                        modifier = if (isExpandedGrid) Modifier.width(matrixWidthDp) else Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${row + 1}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(18.dp),
                        )
                        for (col in 0 until visibleCols) {
                            val coordId = GridCoordinate(col, row).id
                            val cellRoom = floor.roomAt(coordId)
                            val isCurrent = coordId == currentCoordId
                            val isConcealedAndHidden = cellRoom != null &&
                                cellRoom.isConcealed &&
                                cellRoom.id !in discoveredSecretIds
                            val isExplored = cellRoom != null && !isConcealedAndHidden && (
                                cellRoom.id in exploredRoomIds || coordId == floor.entryCoordId
                                )

                            val cellState: GridRoomState = when {
                                cellRoom == null || isConcealedAndHidden -> GridRoomState.INACCESSIBLE
                                !isExplored -> GridRoomState.UNDISCOVERED
                                else -> {
                                    val isCombatDone = cellRoom.category.isCombat && cellRoom.id in clearedRoomIds
                                    val isPuzzleDone = cellRoom.puzzle != null && cellRoom.puzzle.id in solvedPuzzleIds
                                    val isCacheDone = cellRoom.category == GridRoomCategory.SECRET &&
                                        cellRoom.id in claimedRoomIds
                                    val isPassiveCleared = (cellRoom.category == GridRoomCategory.EXPLORATION ||
                                        cellRoom.category == GridRoomCategory.FLOOR_TRANSITION ||
                                        cellRoom.category == GridRoomCategory.NPC_INTERACTION ||
                                        cellRoom.category == GridRoomCategory.SPECIAL_ENCOUNTER) &&
                                        cellRoom.id in clearedRoomIds
                                    val triggerSatisfied = cellRoom.bossTriggerCondition == null ||
                                        cellRoom.id in triggeredBossRoomIds
                                    val isCleared = isCombatDone || isPuzzleDone || isCacheDone || isPassiveCleared
                                    if (isCleared && triggerSatisfied) {
                                        GridRoomState.FULLY_EXPLORED
                                    } else if (isCleared) {
                                        GridRoomState.CLEARED
                                    } else {
                                        GridRoomState.VISITED_UNCLEARED
                                    }
                                }
                            }

                            val isRevealedSecret = cellRoom != null &&
                                cellRoom.isConcealed &&
                                cellRoom.id in discoveredSecretIds &&
                                !isExplored
                            val isCellLocked = cellRoom != null &&
                                isExplored &&
                                com.example.model.GridDungeonProgressionEngine.isRoomLockedForUi(
                                    profile = effectiveProfile,
                                    room = cellRoom,
                                    temporaryRunItemIds = temporaryRunItemIds,
                                    weekKey = currentIsoWeek,
                                )
                            // Checkpoint marker appears on the Grid Map ONLY after player activates it!
                            val isActivatedCheckpoint = cellRoom != null &&
                                cellRoom.hasCheckpoint &&
                                cellRoom.id in activatedCheckpointIds
                            // Discovered visible corridor connections (concealed secret exits stay hidden until discovered!)
                            val visibleConnections: Set<GridDirection> = if (cellRoom != null && isExplored) {
                                cellRoom.connections.filter { dir ->
                                    val nCoord = GridCoordinate(col + dir.dx, row + dir.dy)
                                    val neighbor = floor.roomAt(nCoord.id)
                                    neighbor != null && (!neighbor.isConcealed || neighbor.id in discoveredSecretIds)
                                }.toSet()
                            } else {
                                emptySet()
                            }
                            val secretConnections: Set<GridDirection> = if (cellRoom != null && isExplored) {
                                visibleConnections.filter { dir ->
                                    val nCoord = GridCoordinate(col + dir.dx, row + dir.dy)
                                    val neighbor = floor.roomAt(nCoord.id)
                                    neighbor != null && neighbor.isConcealed && neighbor.id in discoveredSecretIds
                                }.toSet()
                            } else {
                                emptySet()
                            }
                            val hasVisibleCrossFloorLink = cellRoom != null &&
                                isExplored &&
                                cellRoom.crossFloorConnections.any { link ->
                                    !link.isConcealed || link.id in discoveredCrossFloorIds
                                }

                            CoordinateGridTile(
                                coordId = coordId,
                                room = cellRoom,
                                state = cellState,
                                isCurrent = isCurrent,
                                isLocked = isCellLocked,
                                isRevealedSecret = isRevealedSecret,
                                isActivatedCheckpoint = isActivatedCheckpoint,
                                visibleConnections = visibleConnections,
                                secretConnections = secretConnections,
                                hasVisibleCrossFloorLink = hasVisibleCrossFloorLink,
                                onClick = { onCellSelected(coordId, cellRoom, cellState) },
                                modifier = if (isExpandedGrid) Modifier.width(tileSizeDp) else Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // Floating Zoom & Recenter Controls (Bottom-Right of Map Canvas)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MapControlIconButton(
                    icon = Icons.Filled.Add,
                    contentDescription = "Zoom In",
                    tint = TextPrimary,
                    onClick = onZoomIn,
                    modifier = Modifier.testTag("btn_map_zoom_in"),
                )
                MapControlIconButton(
                    icon = Icons.Filled.Remove,
                    contentDescription = "Zoom Out",
                    tint = TextPrimary,
                    onClick = onZoomOut,
                    modifier = Modifier.testTag("btn_map_zoom_out"),
                )
                MapControlIconButton(
                    icon = Icons.Filled.MyLocation,
                    contentDescription = "Recenter Map",
                    tint = CyberCyan,
                    onClick = onRecenter,
                    modifier = Modifier.testTag("btn_map_recenter"),
                )
            }

            // Floating Map Legend Overlay
            if (showLegendOverlay) {
                Surface(
                    color = CommandDeck.copy(alpha = 0.96f),
                    border = BorderStroke(1.5.dp, MorphinGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .width(210.dp)
                        .testTag("dungeon_map_legend_overlay"),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "MAP LEGEND",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                            )
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close Legend",
                                tint = TextSecondary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onToggleLegend() },
                            )
                        }
                        LegendSwatchRow(Color(0xFF2563EB).copy(alpha = 0.55f), "Blue: Discovered Room")
                        LegendSwatchRow(SuccessGreen.copy(alpha = 0.50f), "Green: Cleared Sector")
                        LegendSwatchRow(Color(0xFF0A0D14), "Faint Outline: Unexplored")
                        LegendSwatchRow(MorphinGold.copy(alpha = 0.55f), "Gold Bar: Secret / Activated CP")
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = MorphinGold,
                                modifier = Modifier.size(12.dp),
                            )
                            Text("CP Badge: Activated Checkpoint", fontSize = 9.5.sp, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Current Selected Room Summary + Enter Room Button (when not fullscreen)
        if (!isMapFullscreen && activeRoom != null) {
            Surface(
                color = SteelSurface,
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CURRENT POSITION: [${activeRoom.coordLabel}] ${activeRoom.name}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${activeRoom.category.title} • ${activeRoom.environmentTag}",
                            fontSize = 9.5.sp,
                            color = CyberCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onEnterSelectedRoom,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_map_enter_current_room"),
                    ) {
                        Text(
                            text = "ENTER ROOM",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ObsidianVoid,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoordinateGridTile(
    coordId: String,
    room: GridRoomDef?,
    state: GridRoomState,
    isCurrent: Boolean,
    isLocked: Boolean,
    isRevealedSecret: Boolean = false,
    isActivatedCheckpoint: Boolean = false,
    visibleConnections: Set<GridDirection> = emptySet(),
    secretConnections: Set<GridDirection> = emptySet(),
    hasVisibleCrossFloorLink: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Progressive Discovery: Unexplored rooms AND empty spaces render identically as empty, faint grid outlines
    // with ZERO names, icons, puzzle info, encounter info, or secret spoilers!
    val isUnexploredOutline = state == GridRoomState.INACCESSIBLE ||
        (state == GridRoomState.UNDISCOVERED && !isRevealedSecret)

    val cpAccent = room?.checkpointDef?.let { Color(it.accentColorHex) } ?: MorphinGold

    val bgColor = when {
        isUnexploredOutline -> Color.Transparent
        isRevealedSecret -> CyberCyan.copy(alpha = 0.18f)
        state == GridRoomState.VISITED_UNCLEARED -> Color(0xFF2563EB).copy(alpha = 0.42f)
        else -> SuccessGreen.copy(alpha = 0.34f)
    }

    val borderColor = when {
        isCurrent -> MorphinGold
        isUnexploredOutline -> Color(0xFF334155).copy(alpha = 0.32f)
        isActivatedCheckpoint -> cpAccent
        isRevealedSecret -> MorphinGold
        state == GridRoomState.VISITED_UNCLEARED -> RangerBlue
        state == GridRoomState.CLEARED || state == GridRoomState.FULLY_EXPLORED -> SuccessGreen
        else -> BorderSteel
    }

    // NEVER disclose room category, boss icon, or room name when unexplored or concealed
    val accessibleDesc = when {
        isUnexploredOutline -> "Unexplored grid space $coordId"
        isRevealedSecret -> "Discovered secret chamber $coordId"
        isActivatedCheckpoint -> "Activated checkpoint ${room?.checkpointDef?.title ?: coordId}"
        else -> "Room $coordId ${room?.name ?: ""}"
    }

    Box(
        modifier = modifier
            .aspectRatio(1.05f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(
                width = when {
                    isCurrent -> 2.2.dp
                    isUnexploredOutline -> 0.8.dp
                    isActivatedCheckpoint -> 1.8.dp
                    else -> 1.2.dp
                },
                color = borderColor,
                shape = RoundedCornerShape(8.dp),
            )
            .then(
                if (state != GridRoomState.INACCESSIBLE) {
                    Modifier.clickable(onClickLabel = accessibleDesc, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .testTag("grid_cell_$coordId"),
    ) {
        // Discovered physical corridor & secret connection edge markers
        if (!isUnexploredOutline && visibleConnections.isNotEmpty()) {
            visibleConnections.forEach { dir ->
                val connColor = if (dir in secretConnections) MorphinGold else CyberCyan.copy(alpha = 0.9f)
                val align = when (dir) {
                    GridDirection.NORTH -> Alignment.TopCenter
                    GridDirection.SOUTH -> Alignment.BottomCenter
                    GridDirection.WEST -> Alignment.CenterStart
                    GridDirection.EAST -> Alignment.CenterEnd
                }
                val isHorizontal = dir == GridDirection.NORTH || dir == GridDirection.SOUTH
                Box(
                    modifier = Modifier
                        .align(align)
                        .width(if (isHorizontal) 14.dp else 4.dp)
                        .height(if (isHorizontal) 4.dp else 14.dp)
                        .background(connColor, RoundedCornerShape(2.dp)),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            if (!isUnexploredOutline) {
                Text(
                    text = coordId,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isCurrent || isRevealedSecret) MorphinGold else TextPrimary.copy(alpha = 0.85f),
                    modifier = Modifier.align(Alignment.TopStart),
                )
            }

            when {
                isUnexploredOutline -> Unit // Empty faint grid outline ONLY!
                isRevealedSecret -> {
                    Icon(
                        imageVector = if (isLocked) Icons.Filled.Lock else Icons.Filled.Star,
                        contentDescription = if (isLocked) "Locked Secret $coordId" else "Secret Revealed $coordId",
                        tint = if (isLocked) RangerCrimson else MorphinGold,
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.Center),
                    )
                }
                else -> {
                    // Activated Checkpoint marker appears ONLY after activation!
                    if (isActivatedCheckpoint) {
                        Surface(
                            color = cpAccent,
                            shape = RoundedCornerShape(3.dp),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .testTag("grid_checkpoint_marker_$coordId"),
                        ) {
                            Text(
                                text = room?.checkpointDef?.emblemGlyph ?: "CP",
                                fontSize = 6.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ObsidianVoid,
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                            )
                        }
                    } else if (hasVisibleCrossFloorLink) {
                        Text(
                            text = "↕",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CyberCyan,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .testTag("grid_crossfloor_marker_$coordId"),
                        )
                    } else if (state == GridRoomState.FULLY_EXPLORED) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Fully explored",
                            tint = MorphinGold,
                            modifier = Modifier
                                .size(11.dp)
                                .align(Alignment.TopEnd),
                        )
                    } else if (state == GridRoomState.CLEARED) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Cleared",
                            tint = SuccessGreen,
                            modifier = Modifier
                                .size(11.dp)
                                .align(Alignment.TopEnd),
                        )
                    }

                    // Center Room Type Glyph ONLY after discovery
                    val centerIcon: ImageVector? = when {
                        isLocked -> Icons.Filled.Lock
                        room?.category == GridRoomCategory.FINAL_BOSS ||
                            room?.category == GridRoomCategory.MAJOR_BOSS ||
                            room?.category == GridRoomCategory.MINOR_BOSS -> Icons.Filled.Warning
                        room?.category == GridRoomCategory.STANDARD_COMBAT ||
                            room?.category == GridRoomCategory.ELITE_COMBAT -> Icons.Filled.SportsMma
                        room?.category == GridRoomCategory.PUZZLE -> Icons.Filled.Build
                        room?.category == GridRoomCategory.SECRET -> Icons.Filled.ShoppingBag
                        room?.category == GridRoomCategory.FLOOR_TRANSITION -> Icons.Filled.ArrowUpward
                        else -> Icons.Filled.Explore
                    }
                    val centerTint = when {
                        isLocked -> RangerCrimson
                        room?.category == GridRoomCategory.FINAL_BOSS ||
                            room?.category == GridRoomCategory.MAJOR_BOSS -> MorphinGold
                        room?.category?.isCombat == true -> RangerCrimson
                        room?.category == GridRoomCategory.PUZZLE -> CyberCyan
                        else -> TextPrimary
                    }
                    if (centerIcon != null) {
                        Icon(
                            imageVector = centerIcon,
                            contentDescription = room?.category?.title ?: "Room",
                            tint = centerTint,
                            modifier = Modifier
                                .size(16.dp)
                                .align(Alignment.Center),
                        )
                    }

                    if (isCurrent) {
                        Surface(
                            color = MorphinGold,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.align(Alignment.BottomCenter),
                        ) {
                            Text(
                                text = "SQUAD",
                                fontSize = 6.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ObsidianVoid,
                                modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayableRoomInstanceContent(
    floor: GridFloorDef,
    room: GridRoomDef,
    explorationStageState: com.example.combat.BattleState,
    explorationSquadUnits: List<com.example.combat.CombatUnit>,
    isRoomCleared: Boolean,
    isCacheClaimed: Boolean,
    isPuzzleSolved: Boolean,
    isBossTriggered: Boolean,
    isBossDefeatedThisWeek: Boolean,
    isCheckpointActivated: Boolean,
    isCheckpointRecoveryConsumed: Boolean,
    recoverySession: com.example.model.CheckpointRecoverySession,
    activatedCheckpointsCount: Int,
    heldItemIds: Set<String>,
    discoveredSecretIds: Set<String>,
    effectiveProfile: com.example.model.PlayerProfile,
    temporaryRunItemIds: List<String>,
    currentIsoWeek: String,
    isInActiveBattleOverlay: Boolean,
    isCombatLocked: Boolean,
    selectedSceneryKey: String? = null,
    onSelectScenery: (String) -> Unit = {},
    onOpenEnvObjectInteraction: (com.example.model.DungeonInteractiveObjectDef) -> Unit = {},
    onInspectEnvObject: (com.example.model.DungeonInteractiveObjectDef) -> Unit = {},
    onOpenPedestal: (com.example.model.WeaponPedestalDef) -> Unit = {},
    onInspectPedestal: (com.example.model.WeaponPedestalDef) -> Unit = {},
    onOpenCipherConsole: (com.example.model.ZeoCipherConsoleDef) -> Unit = {},
    onOpenOptionalPuzzle: (com.example.model.OptionalSidePuzzleDef) -> Unit = {},
    onOpenZeoSanctum: () -> Unit = {},
    onActivateCheckpoint: (GridRoomDef) -> Unit,
    onInitiateCheckpointRecovery: (GridRoomDef) -> Unit,
    onCancelCheckpointRecovery: () -> Unit,
    onOpenCheckpointFastTravel: () -> Unit,
    onDiscoverCrossFloorLink: (com.example.model.CrossFloorConnectionDef) -> Unit,
    onTraverseCrossFloorLink: (com.example.model.CrossFloorConnectionDef) -> Unit,
    onOpenPuzzle: (GridPuzzleDef) -> Unit,
    onClaimCache: (GridRoomDef) -> Unit,
    onInvestigateSecretClue: (String) -> Unit,
    onTriggerBoss: (GridRoomDef) -> Unit,
    onAscendFloor: (Int) -> Unit,
    onLaunchBattle: (GridRoomDef) -> Unit,
    onReturnToBattle: () -> Unit,
    onNavigateDirection: (GridDirection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Scrollable Room Environment Viewport (adaptive stage height keeps room actions visible above the fold on portrait phones)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            val stageCardHeight = (maxHeight * 0.44f).coerceIn(210.dp, 260.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Room Battlefield Presentation Card (reuses Ranger Saga CombatStageCanvas in Exploration Mode:
                // Rangers stand in normal battle positions; zero walking/movement; room environment is primary subject)
                Card(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = 1.5.dp,
                        color = when {
                            room.hasCheckpoint && room.checkpointDef != null -> Color(room.checkpointDef.accentColorHex)
                            room.bossTriggerCondition != null && !isBossTriggered -> MorphinGold
                            room.category.isCombat -> RangerCrimson
                            else -> CyberCyan
                        },
                    ),
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(stageCardHeight)
                        .testTag("room_backdrop_card_${room.id}"),
                ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    com.example.combat.CombatStageCanvas(
                        state = explorationStageState,
                        onSelectEnemy = {},
                        isExplorationMode = true,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianVoid.copy(alpha = 0.62f),
                                        Color.Transparent,
                                        Color.Transparent,
                                        ObsidianVoid.copy(alpha = 0.82f),
                                    ),
                                ),
                            ),
                    )

                    // Integrated Physical Battlefield Scenery Overlay (two-tap + tap-and-hold, pipes, conduits, furnaces, monitors)
                    com.example.ui.components.RoomEnvironmentSceneryOverlay(
                        roomId = room.id,
                        profile = effectiveProfile,
                        isCombatLocked = isCombatLocked,
                        selectedSceneryKey = selectedSceneryKey,
                        weekKey = currentIsoWeek,
                        onSelectScenery = onSelectScenery,
                        onOpenEnvObjectInteraction = onOpenEnvObjectInteraction,
                        onInspectEnvObject = onInspectEnvObject,
                        onOpenPedestal = onOpenPedestal,
                        onInspectPedestal = onInspectPedestal,
                        onOpenCipherConsole = onOpenCipherConsole,
                        onOpenOptionalPuzzle = onOpenOptionalPuzzle,
                        onOpenZeoSanctum = onOpenZeoSanctum,
                        room = room,
                        discoveredSecretIds = discoveredSecretIds,
                        isPuzzleSolved = isPuzzleSolved,
                        isCheckpointActivated = isCheckpointActivated,
                        onOpenPuzzle = onOpenPuzzle,
                        onInvestigateSecretClue = onInvestigateSecretClue,
                        onActivateCheckpoint = onActivateCheckpoint,
                        modifier = Modifier.fillMaxSize(),
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, CyberCyan),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            val typeTag = room.exclusiveRoomType?.uppercase() ?: room.environmentTag.uppercase()
                            Text(
                                text = "[${room.coordLabel}] • $typeTag",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (room.isOptionalBranch) {
                                Surface(
                                    color = ObsidianVoid.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.8f)),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = if (room.isMiniBossRoom) "OPTIONAL MINI-BOSS" else "OPTIONAL BRANCH",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CyberCyan,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            if (room.hasCheckpoint) {
                                val cpAccent = room.checkpointDef?.let { Color(it.accentColorHex) } ?: MorphinGold
                                Surface(
                                    color = ObsidianVoid.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, cpAccent),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = if (isCheckpointActivated) "CP ACTIVE" else "CHECKPOINT",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = cpAccent,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
                                    )
                                }
                            }
                            if (isRoomCleared || isBossDefeatedThisWeek) {
                                Surface(
                                    color = SuccessGreen.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, SuccessGreen),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = "CLEARED",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SuccessGreen,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = room.name,
                            fontFamily = PixelifySansFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${room.subtitle} • ${room.category.title}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MorphinGold,
                        )
                    }
                }
            }

            // Persistent Squad HP Strip (shows exact live persistent Ranger HP across battles & rooms)
            SquadPersistentHpStrip(allies = explorationSquadUnits)

            // Distinct Checkpoint Station Card (NEVER shown during active combat!)
            if (!isCombatLocked && room.hasCheckpoint && room.checkpointDef != null) {
                CheckpointStationCard(
                    room = room,
                    checkpointDef = room.checkpointDef,
                    isActivated = isCheckpointActivated,
                    isRecoveryConsumed = isCheckpointRecoveryConsumed,
                    recoverySession = recoverySession,
                    activatedCheckpointsCount = activatedCheckpointsCount,
                    isCombatLocked = isCombatLocked,
                    onActivateCheckpoint = { onActivateCheckpoint(room) },
                    onInitiateRecovery = { onInitiateCheckpointRecovery(room) },
                    onCancelRecovery = onCancelCheckpointRecovery,
                    onOpenFastTravel = onOpenCheckpointFastTravel,
                )
            }

            // Room-Type Specific Gameplay Module
            // (Empty exploration & puzzle rooms NEVER render combat controls)

            // Environmental Clue Investigation Card (hidden during active combat)
            val roomClue = remember(room.id) {
                com.example.model.GridSecretClueCatalog.clueForSourceRoom(room.id)
            }
            if (!isCombatLocked && roomClue != null) {
                val isSecretDiscovered = roomClue.secretRoomId in discoveredSecretIds
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, if (isSecretDiscovered) SuccessGreen else MorphinGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("secret_clue_card_${roomClue.secretRoomId}"),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isSecretDiscovered) {
                                "SECRET PASSAGE REVEALED: ${roomClue.clueTitle.uppercase()}"
                            } else {
                                "HIDDEN PASSAGE CLUE: ${roomClue.clueTitle.uppercase()}"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSecretDiscovered) SuccessGreen else MorphinGold,
                        )
                        Text(
                            text = if (isSecretDiscovered) roomClue.discoveryLog else roomClue.cluePrompt,
                            fontSize = 10.5.sp,
                            color = TextPrimary,
                        )
                        if (!isSecretDiscovered) {
                            Button(
                                onClick = { onInvestigateSecretClue(roomClue.secretRoomId) },
                                enabled = !isCombatLocked,
                                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_investigate_clue_${roomClue.secretRoomId}"),
                            ) {
                                Text(
                                    text = "INVESTIGATE ANOMALY",
                                    color = ObsidianVoid,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }

            if (!isCombatLocked && room.puzzle != null) {
                val puz = room.puzzle
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, if (isPuzzleSolved) SuccessGreen else CyberCyan),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isPuzzleSolved) "MECHANIC SOLVED: ${puz.title}" else "MECHANIC PUZZLE: ${puz.title}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isPuzzleSolved) SuccessGreen else CyberCyan,
                        )
                        Text(
                            text = puz.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                        )
                        if (puz.rewardTemporaryItem != null) {
                            Text(
                                text = "Tool Grant: ${puz.rewardTemporaryItem.name}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MorphinGold,
                            )
                        }
                        if (!isPuzzleSolved) {
                            Button(
                                onClick = { onOpenPuzzle(puz) },
                                enabled = !isCombatLocked,
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_access_puzzle"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Build,
                                    contentDescription = null,
                                    tint = ObsidianVoid,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isCombatLocked) "TERMINAL LOCKED (IN COMBAT)" else "INTERACT WITH TERMINAL",
                                    color = ObsidianVoid,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }

            if (!isCombatLocked && room.category == GridRoomCategory.SECRET) {
                val rwd = room.rewards
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, if (isCacheClaimed) SuccessGreen else MorphinGold),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isCacheClaimed) "CACHE SECURED FOR THIS WEEK" else "DUNGEON TREASURE CACHE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isCacheClaimed) SuccessGreen else MorphinGold,
                        )
                        Text(
                            text = "Contents: +${rwd.gridCredits} Grid Credits • +${rwd.powerCoins} Power Coins • +${rwd.morphinCrystals} Morphin Crystals",
                            fontSize = 10.5.sp,
                            color = TextPrimary,
                        )
                        if (!isCacheClaimed) {
                            Button(
                                onClick = { onClaimCache(room) },
                                enabled = !isCombatLocked,
                                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_claim_room_cache"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingBag,
                                    contentDescription = null,
                                    tint = ObsidianVoid,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isCombatLocked) "CACHE LOCKED (IN COMBAT)" else "CLAIM DUNGEON CACHE",
                                    color = ObsidianVoid,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }

            if (!isCombatLocked && room.isFloorExit && room.targetFloorIndex != null) {
                val transitionDecision = com.example.model.GridDungeonProgressionEngine.validateFloorTransition(
                    profile = effectiveProfile,
                    fromFloor = floor.floorIndex,
                    toFloor = room.targetFloorIndex,
                    isCombatActive = isCombatLocked,
                    weekKey = currentIsoWeek,
                )
                val isAscendAllowed = transitionDecision is com.example.model.GridDungeonProgressionEngine.FloorTransitionDecision.Allowed
                if (!isAscendAllowed && transitionDecision is com.example.model.GridDungeonProgressionEngine.FloorTransitionDecision.Blocked) {
                    Text(
                        text = transitionDecision.reason,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RangerCrimson,
                        modifier = Modifier.testTag("ascend_sector_lock_reason"),
                    )
                }
                Button(
                    onClick = { onAscendFloor(room.targetFloorIndex) },
                    enabled = !isCombatLocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAscendAllowed) MorphinGold else BorderSteel,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("btn_ascend_sector"),
                ) {
                    Icon(
                        imageVector = if (isAscendAllowed) Icons.Filled.ArrowUpward else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (isAscendAllowed) ObsidianVoid else TextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isAscendAllowed) {
                            "ASCEND TO SECTOR ${room.targetFloorIndex}"
                        } else {
                            "SECTOR ${room.targetFloorIndex} LIFT SEALED"
                        },
                        color = if (isAscendAllowed) ObsidianVoid else TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            // Combat & Grid Dungeon Boss Trigger Section (ONLY on combat rooms!)
            if (room.category.isCombat && room.mission != null) {
                val triggerDef = room.bossTriggerCondition
                if (triggerDef != null && !isBossTriggered) {
                    BossTriggerConditionPanel(
                        roomId = room.id,
                        trigger = triggerDef,
                        heldItemIds = heldItemIds,
                        isCombatLocked = isCombatLocked,
                        onTriggerActivated = { onTriggerBoss(room) },
                    )
                } else {
                    if (triggerDef != null) {
                        Surface(
                            color = SuccessGreen.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, SuccessGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = triggerDef.triggeredLog,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SuccessGreen,
                                )
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = SteelSurface),
                        border = BorderStroke(1.dp, RangerCrimson.copy(alpha = 0.75f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (room.bossDef != null) {
                                    "BOSS ENCOUNTER: ${room.bossDef.name.uppercase()}"
                                } else {
                                    "HOSTILE FORCE DETECTED"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RangerCrimson,
                            )
                            Text(
                                text = "Recommended Power: ${room.mission.recommendedPower} • Enemies: ${room.mission.enemies.joinToString { it.name }.ifBlank { room.bossDef?.name ?: "Vanguard" }}",
                                fontSize = 10.5.sp,
                                color = TextSecondary,
                            )
                            if (isInActiveBattleOverlay) {
                                Button(
                                    onClick = onReturnToBattle,
                                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("btn_engage_combat_return"),
                                ) {
                                    Text(
                                        text = "COMBAT IN PROGRESS — RETURN TO BATTLE",
                                        color = ObsidianVoid,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { onLaunchBattle(room) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("btn_engage_combat"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SportsMma,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (room.bossDef != null) "ENGAGE SECTOR BOSS" else "ENGAGE COMBAT ENCOUNTER",
                                        color = Color.White,
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Secondary Environmental Context: Cross-Floor Connections, Exits & Mechanisms (hidden during active combat)
            if (!isCombatLocked) {
                if (room.crossFloorConnections.isNotEmpty()) {
                    CrossFloorConnectionsCard(
                        room = room,
                        profile = effectiveProfile,
                        temporaryRunItemIds = temporaryRunItemIds,
                        weekKey = currentIsoWeek,
                        isCombatLocked = isCombatLocked,
                        onDiscoverLink = onDiscoverCrossFloorLink,
                        onTraverseLink = onTraverseCrossFloorLink,
                    )
                }

                RoomExitsEnvironmentalStrip(
                    floor = floor,
                    room = room,
                    discoveredSecretIds = discoveredSecretIds,
                    effectiveProfile = effectiveProfile,
                    temporaryRunItemIds = temporaryRunItemIds,
                    weekKey = currentIsoWeek,
                )

                if (room.environmentalObjects.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = SteelSurface),
                        border = BorderStroke(1.dp, BorderSteel),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = "ENVIRONMENTAL STRUCTURES & MECHANISMS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                            )
                            room.environmentalObjects.forEach { env ->
                                val badgeColor = when (env.kind) {
                                    DungeonEnvObjectKind.CEILING_TURRET -> RangerCrimson
                                    DungeonEnvObjectKind.BREAKABLE_PANEL -> MorphinGold
                                    DungeonEnvObjectKind.ENV_SWITCH -> CyberCyan
                                    DungeonEnvObjectKind.HAZARD_VENT -> Color(0xFFF97316)
                                }
                                Surface(
                                    color = ObsidianVoid,
                                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            color = badgeColor.copy(alpha = 0.18f),
                                            shape = RoundedCornerShape(4.dp),
                                        ) {
                                            Text(
                                                text = env.kind.label.uppercase(),
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = badgeColor,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = env.name,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                            )
                                            Text(
                                                text = env.effectSummary.ifBlank { env.description },
                                                fontSize = 9.5.sp,
                                                color = TextSecondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        // Fixed Bottom Section: Tactical Information Panel directly above LEFT — UP — DOWN — RIGHT controls
        Surface(
            color = CommandDeck,
            border = BorderStroke(1.dp, BorderSteel),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Scrollable Tactical Information Panel directly above directional controls
                val intelScrollState = rememberScrollState()
                LaunchedEffect(room.id) {
                    intelScrollState.scrollTo(0)
                }
                val canScrollIntel = intelScrollState.maxValue > 0
                Surface(
                    color = SteelSurface,
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("room_tactical_info_panel"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "TACTICAL INTEL • SECTOR ${floor.floorIndex} [${room.coordLabel}]",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (canScrollIntel) {
                                    Text(
                                        text = "SCROLL",
                                        fontSize = 7.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary,
                                    )
                                }
                                Text(
                                    text = room.category.title.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 42.dp, max = 92.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(intelScrollState)
                                    .padding(end = if (canScrollIntel) 8.dp else 0.dp)
                                    .testTag("room_tactical_info_scroll"),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = room.description,
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp,
                                    color = TextPrimary,
                                )
                                if (!room.loreSnippet.isNullOrBlank()) {
                                    Text(
                                        text = room.loreSnippet,
                                        fontSize = 9.5.sp,
                                        lineHeight = 13.sp,
                                        color = TextSecondary,
                                    )
                                }
                            }
                            if (canScrollIntel) {
                                val scrollFraction = (intelScrollState.value.toFloat() / intelScrollState.maxValue.coerceAtLeast(1).toFloat())
                                    .coerceIn(0f, 1f)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .width(3.dp)
                                        .height(64.dp)
                                        .background(BorderSteel.copy(alpha = 0.45f), RoundedCornerShape(999.dp)),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(22.dp)
                                            .offset(y = (42f * scrollFraction).dp)
                                            .background(CyberCyan.copy(alpha = 0.85f), RoundedCornerShape(999.dp)),
                                    )
                                }
                            }
                        }
                    }
                }

                // Hide directional navigation bar completely during active combat!
                if (!isCombatLocked) {
                    // Exact Order: LEFT — UP — DOWN — RIGHT
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("room_directional_controls_row"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val navOrder = listOf(
                            Triple(GridDirection.WEST, "LEFT", Icons.AutoMirrored.Filled.ArrowBack) to "dir_left",
                            Triple(GridDirection.NORTH, "UP", Icons.Filled.ArrowUpward) to "dir_up",
                            Triple(GridDirection.SOUTH, "DOWN", Icons.Filled.ArrowDownward) to "dir_down",
                            Triple(GridDirection.EAST, "RIGHT", Icons.AutoMirrored.Filled.ArrowForward) to "dir_right",
                        )
                        navOrder.forEach { (dirSpec, tagName) ->
                            val (dir, label, icon) = dirSpec
                            val neighborCoord = GridCoordinate(
                                room.coordinate.col + dir.dx,
                                room.coordinate.row + dir.dy,
                            )
                            val rawNeighborRoom = if (dir in room.connections) floor.roomAt(neighborCoord.id) else null
                            val isConcealedAndHidden = rawNeighborRoom != null &&
                                rawNeighborRoom.isConcealed &&
                                rawNeighborRoom.id !in discoveredSecretIds
                            val neighborRoom = if (isConcealedAndHidden) null else rawNeighborRoom
                            val canMove = neighborRoom != null
                            val isNeighborLocked = neighborRoom != null &&
                                com.example.model.GridDungeonProgressionEngine.isRoomLockedForUi(
                                    profile = effectiveProfile,
                                    room = neighborRoom,
                                    temporaryRunItemIds = temporaryRunItemIds,
                                    weekKey = currentIsoWeek,
                                )

                            Button(
                                onClick = { onNavigateDirection(dir) },
                                enabled = canMove,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        !canMove -> ObsidianVoid
                                        isNeighborLocked -> RangerCrimson.copy(alpha = 0.25f)
                                        else -> SteelSurface
                                    },
                                    disabledContainerColor = ObsidianVoid.copy(alpha = 0.45f),
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = when {
                                        !canMove -> BorderSteel.copy(alpha = 0.35f)
                                        isNeighborLocked -> RangerCrimson
                                        else -> CyberCyan
                                    },
                                ),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag(tagName),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isNeighborLocked) Icons.Filled.Lock else icon,
                                            contentDescription = label,
                                            tint = when {
                                                !canMove -> TextSecondary.copy(alpha = 0.35f)
                                                isNeighborLocked -> RangerCrimson
                                                else -> CyberCyan
                                            },
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = label,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = when {
                                                !canMove -> TextSecondary.copy(alpha = 0.35f)
                                                isNeighborLocked -> RangerCrimson
                                                else -> TextPrimary
                                            },
                                        )
                                    }
                                    if (neighborRoom != null) {
                                        Text(
                                            text = "[${neighborRoom.coordLabel}]",
                                            fontSize = 8.sp,
                                            color = MorphinGold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BossTriggerConditionPanel(
    roomId: String,
    trigger: DungeonBossTriggerDef,
    heldItemIds: Set<String>,
    isCombatLocked: Boolean = false,
    onTriggerActivated: () -> Unit,
) {
    val completedSteps = remember(roomId) { mutableStateListOf<Int>() }
    val allStepsDone = completedSteps.size >= trigger.sequenceSteps.size
    val normalizedPreferredToolId = trigger.preferredToolItemId?.let {
        com.example.model.GridDungeonProgressionEngine.normalizeLegacyItemId(it)
    }
    val preferredTool = normalizedPreferredToolId?.let { id ->
        DungeonBoundItemCatalog.byId(id)
    }
    val hasPreferredTool = normalizedPreferredToolId != null && normalizedPreferredToolId in heldItemIds
    val requiresMandatoryKeycard = roomId == "M6_B2" ||
        trigger.type == com.example.model.DungeonBossTriggerType.DAMOCLES_THRONE_SEAL
    val isBlockedByMissingKeycard = requiresMandatoryKeycard && !hasPreferredTool

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, if (isBlockedByMissingKeycard) RangerCrimson else MorphinGold),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("boss_trigger_panel_$roomId"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (isBlockedByMissingKeycard) Icons.Filled.Lock else Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = if (isBlockedByMissingKeycard) RangerCrimson else MorphinGold,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "BOSS TRIGGER CONDITION: ${trigger.title.uppercase()}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isBlockedByMissingKeycard) RangerCrimson else MorphinGold,
                )
            }
            Text(
                text = trigger.mechanicConnection,
                fontSize = 10.5.sp,
                color = TextPrimary,
            )
            Text(
                text = "Effect: ${trigger.battleAdvantageNote}",
                fontSize = 9.5.sp,
                color = CyberCyan,
            )
            if (isBlockedByMissingKeycard) {
                Surface(
                    color = RangerCrimson.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, RangerCrimson),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("boss_trigger_keycard_blocked_$roomId"),
                ) {
                    Text(
                        text = "IMPERIAL ROYAL KEYCARD REQUIRED: Defeat Queen Machina in Sector 5 [D2] to obtain the permanent Imperial Royal Keycard. Backup Override cannot bypass King Mondo's Throne Seal.",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = RangerCrimson,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            } else if (!hasPreferredTool && preferredTool != null) {
                Text(
                    text = "Missing Weekly Tool (${preferredTool.name}): 2-step Backup Override unlocks this boss for the current run only (without pre-battle advantage).",
                    fontSize = 9.5.sp,
                    color = MorphinGold,
                    modifier = Modifier.testTag("boss_trigger_backup_override_notice_$roomId"),
                )
            }
            HorizontalDivider(color = BorderSteel)

            trigger.sequenceSteps.forEachIndexed { idx, stepLabel ->
                val isDone = idx in completedSteps
                Surface(
                    onClick = {
                        if (!isCombatLocked && !isBlockedByMissingKeycard && !isDone) {
                            completedSteps.add(idx)
                        }
                    },
                    enabled = !isCombatLocked && !isBlockedByMissingKeycard,
                    color = if (isDone) SuccessGreen.copy(alpha = 0.16f) else ObsidianVoid,
                    border = BorderStroke(1.dp, if (isDone) SuccessGreen else BorderSteel),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_trigger_step_${roomId}_$idx"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${idx + 1}. $stepLabel",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isBlockedByMissingKeycard -> TextSecondary.copy(alpha = 0.5f)
                                isDone -> SuccessGreen
                                else -> TextPrimary
                            },
                        )
                        Icon(
                            imageVector = when {
                                isBlockedByMissingKeycard -> Icons.Filled.Lock
                                isDone -> Icons.Filled.CheckCircle
                                else -> Icons.Filled.Build
                            },
                            contentDescription = if (isDone) "Completed" else "Execute step",
                            tint = when {
                                isBlockedByMissingKeycard -> RangerCrimson
                                isDone -> SuccessGreen
                                else -> MorphinGold
                            },
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            if (hasPreferredTool && preferredTool != null) {
                OutlinedButton(
                    onClick = {
                        if (!isCombatLocked) onTriggerActivated()
                    },
                    enabled = !isCombatLocked,
                    border = BorderStroke(1.2.dp, CyberCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_trigger_fast_track_$roomId"),
                ) {
                    Text(
                        text = "USE ${preferredTool.name.uppercase()} (INSTANT OVERRIDE)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberCyan,
                    )
                }
            }

            Button(
                onClick = {
                    if (!isCombatLocked && !isBlockedByMissingKeycard) onTriggerActivated()
                },
                enabled = !isCombatLocked && !isBlockedByMissingKeycard && allStepsDone,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MorphinGold,
                    disabledContainerColor = BorderSteel.copy(alpha = 0.35f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("btn_trigger_boss_condition"),
            ) {
                Text(
                    text = when {
                        isBlockedByMissingKeycard -> "IMPERIAL ROYAL KEYCARD REQUIRED"
                        allStepsDone -> trigger.actionPrompt
                        else -> "COMPLETE TRIGGER STEPS (${completedSteps.size}/${trigger.sequenceSteps.size})"
                    },
                    color = if (!isBlockedByMissingKeycard && allStepsDone) ObsidianVoid else TextSecondary,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
private fun ExplorationQuickPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = SteelSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = accent, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MapControlIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = CommandDeck.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.size(48.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun LegendSwatchRow(
    color: Color,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
                .border(1.dp, BorderSteel, RoundedCornerShape(3.dp)),
        )
        Text(text = label, fontSize = 9.5.sp, color = TextPrimary)
    }
}
