package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ai.TacticalGridAdvisorViewModel
import com.example.ai.configureAppCheck
import com.example.ai.safeFirebaseAuth
import com.example.auth.AuthScreen
import com.example.auth.signOut
import com.example.combat.BattleLaunchConfig
import com.example.combat.BattleMode
import com.example.data.GameDataRepository
import com.example.data.GameRepository
import com.example.data.OfflineGameRepository
import com.example.data.OfflineSessionPreferences
import com.example.data.SharedPreferencesOfflineStorage
import com.example.model.GridDungeonRegistry
import com.example.ui.components.BackupRecoveryNoticeCard
import com.example.ui.components.CommandCenterBottomNavBar
import com.example.ui.hd2d.ApprovedRangerBitmapStore
import com.example.ui.components.CommandCenterErrorPanel
import com.example.ui.components.CommandCenterNavRail
import com.example.ui.components.CommandCenterSnackbarHost
import com.example.ui.components.CommandCenterTopHeader
import com.example.ui.components.CommandNavItem
import com.example.ui.components.SaveWarningNoticeCard
import com.example.ui.components.UserSettingsState
import com.example.ui.screens.ActiveCombatScreen
import com.example.ui.screens.BattlePassScreen
import com.example.ui.screens.BattleTowerScreen
import com.example.ui.screens.CombatCodexScreen
import com.example.ui.screens.CombatScreen
import com.example.ui.screens.CommandScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.ExpeditionHubScreen
import com.example.ui.screens.GridDungeonExplorationScreen
import com.example.ui.screens.GridDungeonsScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MorphinLoadingScreen
import com.example.ui.screens.RangerDetailScreen
import com.example.ui.screens.RosterScreen
import com.example.ui.screens.TacticalAdvisorSheet
import com.example.ui.screens.TerraVentureScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.screens.customization.FavoriteRangerSelectionScreen
import com.example.ui.state.ActivityDomain
import com.example.ui.state.UiMenuScope
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerSagaTheme
import com.example.viewmodel.CombatViewModel
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.StartupRecoveryUiState
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppDestination

@Serializable
data object CommandRoute : AppDestination

@Serializable
data object RosterRoute : AppDestination

@Serializable
data class RangerDetailRoute(val rangerId: String) : AppDestination

@Serializable
data object CombatRoute : AppDestination

@Serializable
data object EventsRoute : AppDestination

@Serializable
data object ClansRoute : AppDestination

@Serializable
data object LeaderboardRoute : AppDestination

@Serializable
data object PassRoute : AppDestination

@Serializable
data object TerraVentureRoute : AppDestination

@Serializable
data object GridDungeonsRoute : AppDestination

@Serializable
data object FavoriteRangerSelectionRoute : AppDestination

@Serializable
data object CodexRoute : AppDestination

private data class ShellNavItem(
    val route: AppDestination,
    val tag: String,
    val label: String,
    val icon: ImageVector,
    val compactLabel: String = label,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ApprovedRangerBitmapStore.init(applicationContext)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            RangerSagaTheme {
                AppContent()
            }
        }
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_RUNNING_LOW) {
            ApprovedRangerBitmapStore.clearCache()
            com.example.ui.hd2d.anim.HdSpriteAtlasStore.clear()
            com.example.combat.vfx.pixel.PixelVfxAssetLibrary.clearCache()
            com.example.combat.vfx.VfxSpriteSheetStore.clearCache()
        }
    }
}

@Composable
private fun AppContent() {
    val context = LocalContext.current
    val firebaseAuth = remember(context) { safeFirebaseAuth(context) }
    var currentUser by remember { mutableStateOf(firebaseAuth?.currentUser) }
    var isOfflineSession by remember {
        mutableStateOf(
            firebaseAuth == null || OfflineSessionPreferences.isOfflineSessionActive(context),
        )
    }

    DisposableEffect(firebaseAuth) {
        if (firebaseAuth == null) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
                if (auth.currentUser != null && !OfflineSessionPreferences.isOfflineSessionActive(context)) {
                    isOfflineSession = false
                }
            }
            firebaseAuth.addAuthStateListener(listener)
            onDispose { firebaseAuth.removeAuthStateListener(listener) }
        }
    }

    var preLoginSettings by rememberSaveable(stateSaver = UserSettingsState.Saver) {
        mutableStateOf(UserSettingsState())
    }
    var showPreLoginSettings by rememberSaveable { mutableStateOf(false) }
    var showPreLoginTutorialHelp by rememberSaveable { mutableStateOf(false) }

    val updatePreLoginSettings: (
        Float,
        Boolean,
        Float,
        Float,
        Float,
        Boolean,
        Boolean,
        Boolean,
        Boolean,
        Float,
        String,
    ) -> Unit = { brightness, screenShake, masterVol, musicVol, sfxVol, muted, haptics, reducedFlashes, notifications, fontSizeScale, textFontFamily ->
        preLoginSettings = UserSettingsState(
            brightness = brightness,
            screenShake = screenShake,
            masterVolume = masterVol,
            musicVolume = musicVol,
            sfxVolume = sfxVol,
            muted = muted,
            haptics = haptics,
            reducedFlashes = reducedFlashes,
            notifications = notifications,
            fontSizeScale = fontSizeScale,
            textFontFamily = textFontFamily,
        )
    }

    val enterOfflineMode: () -> Unit = {
        showPreLoginSettings = false
        showPreLoginTutorialHelp = false
        OfflineSessionPreferences.setOfflineSessionActive(context, true)
        isOfflineSession = true
    }
    val exitOfflineToSignIn: () -> Unit = {
        OfflineSessionPreferences.setOfflineSessionActive(context, false)
        isOfflineSession = false
    }

    val user = currentUser
    when {
        isOfflineSession -> {
            key(OfflineGameRepository.OFFLINE_USER_ID) {
                RangerSagaShell(
                    currentUserId = OfflineGameRepository.OFFLINE_USER_ID,
                    isOfflineMode = true,
                    onRequestSignIn = exitOfflineToSignIn,
                    onSwitchToOffline = enterOfflineMode,
                    fallbackSettings = preLoginSettings,
                    onUpdateFallbackSettings = updatePreLoginSettings,
                )
            }
        }
        user == null -> {
            RangerSagaTheme(
                fontSizeScale = preLoginSettings.fontSizeScale,
                textFontFamily = preLoginSettings.textFontFamily,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AuthScreen(
                        onAuthSuccess = {
                            showPreLoginSettings = false
                            showPreLoginTutorialHelp = false
                            OfflineSessionPreferences.setOfflineSessionActive(context, false)
                            isOfflineSession = false
                            currentUser = safeFirebaseAuth(context)?.currentUser
                        },
                        onPlayOffline = enterOfflineMode,
                        onOpenSettings = { showPreLoginSettings = true },
                    )
                    if (showPreLoginSettings) {
                        val preLoginTransferController =
                            com.example.ui.components.rememberPreLoginOfflineSaveController()
                        com.example.ui.components.SettingsModal(
                            profile = preLoginSettings.toProfile(),
                            isOfflineMode = true,
                            isPreLogin = true,
                            onUpdateSettings = updatePreLoginSettings,
                            onOpenTutorialHelp = {
                                showPreLoginSettings = false
                                showPreLoginTutorialHelp = true
                            },
                            onSignOut = { showPreLoginSettings = false },
                            onSignIn = { showPreLoginSettings = false },
                            onClose = { showPreLoginSettings = false },
                            offlineSaveTransferState = preLoginTransferController.state,
                            onRequestExportOfflineSave = preLoginTransferController::requestExport,
                            onRequestImportOfflineSave = preLoginTransferController::requestImport,
                            onRequestPreImportBackup = preLoginTransferController::requestPreImportBackup,
                            onConfirmOfflineSaveImport = preLoginTransferController::confirmImport,
                            onCancelOfflineSaveImport = preLoginTransferController::cancelImport,
                            onDismissOfflineSaveStatus = preLoginTransferController::dismissStatus,
                        )
                    }
                    if (showPreLoginTutorialHelp) {
                        com.example.ui.components.Alpha5TutorialHelpScreen(
                            completedTutorialIds = emptyList(),
                            onReplayTutorial = {
                                showPreLoginTutorialHelp = false
                                showPreLoginSettings = true
                            },
                            onClose = {
                                showPreLoginTutorialHelp = false
                                showPreLoginSettings = true
                            },
                        )
                    }
                }
            }
        }
        else -> {
            key(user.uid) {
                RangerSagaShell(
                    currentUserId = user.uid,
                    isOfflineMode = false,
                    onRequestSignIn = exitOfflineToSignIn,
                    onSwitchToOffline = enterOfflineMode,
                    fallbackSettings = preLoginSettings,
                    onUpdateFallbackSettings = updatePreLoginSettings,
                )
            }
        }
    }
}

@Composable
private fun RangerSagaShell(
    currentUserId: String,
    isOfflineMode: Boolean,
    onRequestSignIn: () -> Unit,
    onSwitchToOffline: () -> Unit,
    fallbackSettings: UserSettingsState = UserSettingsState(),
    onUpdateFallbackSettings: (
        Float,
        Boolean,
        Float,
        Float,
        Float,
        Boolean,
        Boolean,
        Boolean,
        Boolean,
        Float,
        String,
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: GameViewModel = viewModel(
        key = "${if (isOfflineMode) "offline" else "cloud"}_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo: GameDataRepository = if (isOfflineMode || safeFirebaseAuth(app) == null) {
                    OfflineGameRepository(app)
                } else {
                    runCatching {
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        GameRepository(db)
                    }.getOrElse {
                        OfflineGameRepository(app)
                    }
                }
                GameViewModel(
                    repository = repo,
                    currentUserId = currentUserId,
                    pendingRewardStorage = com.example.data.SharedPreferencesPendingBattleRewardStorage(app),
                )
            }
        },
    )

    val combatViewModel: CombatViewModel = viewModel(key = "combat_${if (isOfflineMode) "offline" else "cloud"}_$currentUserId")
    val advisorViewModel: TacticalGridAdvisorViewModel = viewModel(key = "advisor_${if (isOfflineMode) "offline" else "cloud"}_$currentUserId")

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val startupRecoveryState by viewModel.startupRecoveryState.collectAsStateWithLifecycle()
    val activeBackupRecoveryNotice by viewModel.activeBackupRecoveryNotice.collectAsStateWithLifecycle()
    val activeSaveWarning by viewModel.activeSaveWarning.collectAsStateWithLifecycle()
    val battleState by combatViewModel.battleState.collectAsStateWithLifecycle()
    val completionEvent by combatViewModel.completionEvent.collectAsStateWithLifecycle()
    val lootOutcome by viewModel.lootOutcome.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val rewardNotification by viewModel.rewardNotification.collectAsStateWithLifecycle()
    val isPurchasingCredExchange by viewModel.isPurchasingCredExchange.collectAsStateWithLifecycle()
    val isRecordingTowerOutcome by viewModel.isRecordingTowerOutcome.collectAsStateWithLifecycle()
    val towerOutcomeError by viewModel.towerOutcomeError.collectAsStateWithLifecycle()
    val selectedTowerId by viewModel.selectedTowerId.collectAsStateWithLifecycle()
    val selectedTowerModifiers by viewModel.selectedTowerModifiers.collectAsStateWithLifecycle()
    val lastExpeditionReport by viewModel.lastExpeditionReport.collectAsStateWithLifecycle()
    val codexSessionState by viewModel.codexSessionState.collectAsStateWithLifecycle()
    val tabSessionState by viewModel.tabSessionState.collectAsStateWithLifecycle()
    var lastBattleCompletionEvent by remember { mutableStateOf<com.example.viewmodel.BattleCompletionEvent?>(null) }
    var activeCutscene by remember { mutableStateOf<ActiveCutscenePrompt?>(null) }
    var showAdvisorSheet by remember { mutableStateOf(false) }
    var showSettingsModal by rememberSaveable { mutableStateOf(false) }
    var showTutorialHelpCenter by rememberSaveable { mutableStateOf(false) }
    var returnToSettingsFromHelp by rememberSaveable { mutableStateOf(false) }
    var pendingExpeditionHubTab by remember { mutableStateOf<Int?>(null) }
    var pendingLeaderboardScope by remember { mutableStateOf(com.example.model.LeaderboardScope.GLOBAL) }
    var hasRequestedPlay by rememberSaveable { mutableStateOf(false) }
    var hasEnteredCommandHub by rememberSaveable { mutableStateOf(false) }
    var activeGridDungeonExploreId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeGridDungeonFloor by rememberSaveable { mutableIntStateOf(1) }
    var activeGridDungeonCoord by rememberSaveable { mutableStateOf("A1") }
    var activeGridDungeonRunTools by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var activeGridDungeonTriggeredBossIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var activeGridDungeonChallengeMode by rememberSaveable { mutableStateOf(false) }
    var activeGridDungeonChallengeMods by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var isDungeonMapOverlayInBattle by rememberSaveable { mutableStateOf(false) }
    val isGridDungeonCombatActive = com.example.model.GridDungeonProgressionEngine.isGridDungeonCombatActive(battleState)

    LaunchedEffect(isGridDungeonCombatActive) {
        viewModel.setGridDungeonCombatActive(isGridDungeonCombatActive)
    }

    val presentationState by viewModel.presentationDirector.state.collectAsStateWithLifecycle()
    LaunchedEffect(battleState != null) {
        viewModel.presentationDirector.setCombatContextActive(battleState != null)
    }

    LaunchedEffect(hasRequestedPlay, dashboardState) {
        if (hasRequestedPlay && dashboardState is UiState.Success) {
            hasEnteredCommandHub = true
        }
    }

    LaunchedEffect(completionEvent, dashboardState) {
        val event = completionEvent ?: return@LaunchedEffect
        if (dashboardState is UiState.Success) {
            lastBattleCompletionEvent = event
            viewModel.recordBattleOutcome(
                summary = event.summary,
                cfg = event.config,
                raidDamageTotal = event.raidDamageTotal,
                battleInstanceId = event.battleInstanceId,
                onClanBossDefeated = { bossDefeated ->
                    val raidCfg = event.config as? BattleLaunchConfig.ClanRaid
                    if (raidCfg != null && bossDefeated) {
                        combatViewModel.updateRaidOutcomeBanner(
                            bossDefeated = true,
                            bossName = raidCfg.bossName,
                            damageDealt = event.raidDamageTotal.coerceAtLeast(100L),
                        )
                    }
                },
                onDurablyAccepted = {
                    combatViewModel.consumeCompletionEvent()
                },
            )
        }
    }

    var deployTransitionTitle by remember { mutableStateOf<String?>(null) }
    var deploySlideCounter by remember { mutableIntStateOf(0) }

    LaunchedEffect(deployTransitionTitle) {
        if (deployTransitionTitle != null) {
            delay(1800L)
            deployTransitionTitle = null
        }
    }

    val triggerDeployOverlay: (String) -> Unit = { title ->
        deploySlideCounter += 1
        deployTransitionTitle = title
    }

    val hasActiveBattleResult = battleState?.result != null
    var activeRewardToast by remember { mutableStateOf<com.example.model.RewardNotificationEvent?>(null) }
    LaunchedEffect(statusBanner, hasActiveBattleResult) {
        val msg = statusBanner
        if (msg != null) {
            if (!hasActiveBattleResult) {
                activeRewardToast = com.example.model.RewardNotificationParser.fromBannerMessage(msg)
            }
            viewModel.dismissBanner()
        }
    }
    LaunchedEffect(rewardNotification, hasActiveBattleResult) {
        val evt = rewardNotification
        if (evt != null) {
            if (!hasActiveBattleResult) {
                activeRewardToast = evt
            }
            viewModel.dismissRewardNotification()
        }
    }
    LaunchedEffect(activeRewardToast?.id) {
        val current = activeRewardToast ?: return@LaunchedEffect
        delay(current.durationMs)
        if (activeRewardToast?.id == current.id) {
            activeRewardToast = null
        }
    }

    val profile = (dashboardState as? UiState.Success)?.data?.profile
    RangerSagaTheme(
        fontSizeScale = profile?.settingsFontSizeScale ?: fallbackSettings.fontSizeScale,
        textFontFamily = profile?.settingsTextFontFamily ?: fallbackSettings.textFontFamily,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!hasEnteredCommandHub) {
                TitleScreen(
                    isInitializing = hasRequestedPlay &&
                        dashboardState is UiState.Loading &&
                        !startupRecoveryState.isBlockingError,
                    errorMessage = (dashboardState as? UiState.Error)?.message?.takeIf { hasRequestedPlay },
                    recoveryState = startupRecoveryState,
                    onTapToPlay = { hasRequestedPlay = true },
                    onRetryInit = viewModel::retryInitialization,
                    onSwitchOffline = if (!isOfflineMode) onSwitchToOffline else null,
                    onRequestSignIn = if (isOfflineMode) onRequestSignIn else null,
                    onReturnToTitle = if (hasRequestedPlay) {
                        { hasRequestedPlay = false }
                    } else {
                        null
                    },
                    onOpenSettings = { showSettingsModal = true },
                )
            } else {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = backStackEntry?.destination

        val navigateToTopLevel: (AppDestination) -> Unit = { destination ->
            navController.navigate(destination) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        val shellItems = remember {
            listOf(
                ShellNavItem(CommandRoute, "command", "Command", Icons.Filled.Home),
                ShellNavItem(RosterRoute, "roster", "Roster", Icons.Filled.Shield),
                ShellNavItem(CombatRoute, "combat", "Combat", Icons.Filled.SportsMma),
                ShellNavItem(EventsRoute, "events", "Events", Icons.Filled.AutoAwesome),
                ShellNavItem(ClansRoute, "clans", "Earth Prime", Icons.Filled.Explore, compactLabel = "Earth P."),
                ShellNavItem(TerraVentureRoute, "terra_venture", "Terra Venture", Icons.Filled.Public, compactLabel = "Terra V."),
                ShellNavItem(GridDungeonsRoute, "grid_dungeons", "Grid Dungeons", Icons.Filled.GridOn, compactLabel = "Grid D."),
            )
        }

        val commandNavItems = shellItems.map { item ->
            val selected = currentDestination?.hasRoute(item.route::class) == true ||
                (item.route == RosterRoute && currentDestination?.hasRoute(RangerDetailRoute::class) == true) ||
                (item.route == ClansRoute && currentDestination?.hasRoute(LeaderboardRoute::class) == true) ||
                (item.route == CommandRoute && currentDestination?.hasRoute(PassRoute::class) == true) ||
                (item.route == TerraVentureRoute &&
                    currentDestination?.hasRoute(FavoriteRangerSelectionRoute::class) == true)
            CommandNavItem(
                tag = item.tag,
                label = item.label,
                icon = item.icon,
                selected = selected,
                onClick = { navigateToTopLevel(item.route) },
                compactLabel = item.compactLabel,
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = ObsidianVoid,
                topBar = {
                    val successData = (dashboardState as? UiState.Success)?.data
                    CommandCenterTopHeader(
                        profile = successData?.profile,
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        CommandCenterBottomNavBar(items = commandNavItems)
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useNavigationRail) {
                        CommandCenterNavRail(items = commandNavItems)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize(),
                    ) {
                        when (val ui = dashboardState) {
                            is UiState.Loading -> {
                                MorphinLoadingScreen(
                                    statusText = if (isOfflineMode) "LOADING LOCAL COMMAND SAVE..." else "SYNCHRONIZING MORPHIN GRID...",
                                    subtitleText = if (isOfflineMode) "Offline Command Center initialized" else "Establishing Command Center uplink",
                                )
                            }
                            is UiState.Error -> {
                                CommandCenterErrorPanel(
                                    message = ui.message,
                                    onRetry = viewModel::retryInitialization,
                                    onPlayOffline = if (!isOfflineMode) onSwitchToOffline else null,
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                            is UiState.Success -> {
                                val data = ui.data
                                NavHost(
                                    navController = navController,
                                    startDestination = CommandRoute,
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    composable<CommandRoute> {
                                        DisposableEffect(Unit) {
                                            viewModel.onEngageActivity(ActivityDomain.COMMAND_HUB)
                                            onDispose { }
                                        }
                                        CommandScreen(
                                            data = data,
                                            onLaunchMission = { mission ->
                                                val denial = viewModel.canLaunchMission(mission.id)
                                                if (denial != null) {
                                                    viewModel.showBanner(denial)
                                                } else {
                                                    viewModel.onEngageActivity(ActivityDomain.ACTIVE_BATTLE)
                                                    triggerDeployOverlay(mission.title)
                                                    combatViewModel.startMissionBattle(mission, data.profile, data.rangers, data.zords)
                                                }
                                            },
                                            onNavigateTab = { tabKey ->
                                                when (tabKey) {
                                                    "roster" -> navigateToTopLevel(RosterRoute)
                                                    "battle", "combat" -> navigateToTopLevel(CombatRoute)
                                                    "events" -> navigateToTopLevel(EventsRoute)
                                                    "clans", "expeditions" -> {
                                                        pendingExpeditionHubTab = 0
                                                        navigateToTopLevel(ClansRoute)
                                                    }
                                                    "towers" -> {
                                                        pendingExpeditionHubTab = 2
                                                        navigateToTopLevel(ClansRoute)
                                                    }
                                                    "tower_standard" -> {
                                                        viewModel.selectTower(com.example.model.BattleTowerId.STANDARD)
                                                        pendingExpeditionHubTab = 2
                                                        navigateToTopLevel(ClansRoute)
                                                    }
                                                    "tower_advanced" -> {
                                                        viewModel.selectTower(com.example.model.BattleTowerId.ADVANCED)
                                                        pendingExpeditionHubTab = 2
                                                        navigateToTopLevel(ClansRoute)
                                                    }
                                                    "tower_expert" -> {
                                                        viewModel.selectTower(com.example.model.BattleTowerId.EXPERT_LORD_ZEDD)
                                                        pendingExpeditionHubTab = 2
                                                        navigateToTopLevel(ClansRoute)
                                                    }
                                                    "leaderboard", "leaderboard_global" -> {
                                                        pendingLeaderboardScope = com.example.model.LeaderboardScope.GLOBAL
                                                        navController.navigate(LeaderboardRoute) { launchSingleTop = true }
                                                    }
                                                    "leaderboard_friends" -> {
                                                        pendingLeaderboardScope = com.example.model.LeaderboardScope.FRIENDS
                                                        navController.navigate(LeaderboardRoute) { launchSingleTop = true }
                                                    }
                                                    "advisor" -> showAdvisorSheet = true
                                                    "favorite_ranger_select" -> navController.navigate(FavoriteRangerSelectionRoute) { launchSingleTop = true }
                                                    "profile", "terra_venture" -> navigateToTopLevel(TerraVentureRoute)
                                                    "grid_dungeons" -> navigateToTopLevel(GridDungeonsRoute)
                                                    "pass" -> navController.navigate(PassRoute) { launchSingleTop = true }
                                                    "codex" -> navController.navigate(CodexRoute) { launchSingleTop = true }
                                                    "settings" -> showSettingsModal = true
                                                }
                                            },
                                            onSelectFavoriteRanger = { navController.navigate(FavoriteRangerSelectionRoute) { launchSingleTop = true } },
                                            onEquipTitle = viewModel::equipTitle,
                                            onEquipPlate = viewModel::equipPlate,
                                            onEquipInsignia = viewModel::equipInsignia,
                                            isOfflineMode = isOfflineMode,
                                            onOpenCodex = { navController.navigate(CodexRoute) { launchSingleTop = true } },
                                            onOpenSettings = { showSettingsModal = true },
                                        )
                                    }
                                    composable<RosterRoute> {
                                        DisposableEffect(Unit) {
                                            viewModel.onEnterMenuScope(UiMenuScope.ROSTER)
                                            onDispose {
                                                viewModel.onExitMenuScope(UiMenuScope.ROSTER)
                                            }
                                        }
                                        RosterScreen(
                                            data = data,
                                            lootOutcome = lootOutcome,
                                            onSelectRanger = { rangerId ->
                                                navController.navigate(RangerDetailRoute(rangerId)) {
                                                    launchSingleTop = true
                                                }
                                            },
                                            onToggleSquad = viewModel::toggleSquadMember,
                                            onSaveFormation = viewModel::saveSquadFormation,
                                            onSaveFormationSlot = viewModel::saveFormationSlot,
                                            onSaveFormationSlotWithMultiZord = viewModel::saveFormationSlotWithMultiZord,
                                            onSwitchFormationSlot = viewModel::switchFormationSlot,
                                            onUnlockOrStarUpRanger = viewModel::unlockOrStarUpRanger,
                                            onSetActiveZord = viewModel::setActiveZord,
                                            onUpgradeZord = viewModel::upgradeOrUnlockZord,
                                            onUpgradeZordComponent = viewModel::upgradeZordComponent,
                                            onUpgradeZordPassive = viewModel::upgradeZordPassive,
                                            onSetActiveCombinedZord = viewModel::setActiveCombinedZord,
                                            onSetZordForm = viewModel::setZordForm,
                                            onUpdateMultiZordLoadout = viewModel::updateMultiZordLoadout,
                                            onEquipZordAura = viewModel::equipZordAura,
                                            onValidateCarrierConfiguration = viewModel::validateCarrierConfiguration,
                                            onSaveCarrierConfiguration = viewModel::saveCarrierConfiguration,
                                            onOpenSupplyPod = viewModel::openSupplyPod,
                                            onOpenSeasonalPod = viewModel::openSeasonalSupplyPod,
                                            isPurchasingCredExchange = isPurchasingCredExchange,
                                            onPurchaseCredExchange = viewModel::purchaseCredResourceExchange,
                                            onDismissLootOutcome = viewModel::dismissLootOutcome,
                                            rosterSession = tabSessionState.roster,
                                            onUpdateRosterSession = viewModel::updateRosterTabSession,
                                            zordsSession = tabSessionState.zords,
                                            onUpdateZordsSession = viewModel::updateZordsTabSession,
                                            credExchangeSession = tabSessionState.credExchange,
                                            onUpdateCredExchangeSession = viewModel::updateCredExchangeTabSession,
                                        )
                                    }
                                    composable<RangerDetailRoute> { entry ->
                                        val route = entry.toRoute<RangerDetailRoute>()
                                        RangerDetailScreen(
                                            rangerId = route.rangerId,
                                            data = data,
                                            onBack = { navController.popBackStack() },
                                            onToggleSquad = { viewModel.toggleSquadMember(route.rangerId) },
                                            onTrainLevel = { viewModel.trainRangerLevel(route.rangerId) },
                                            onUnlockOrStarUp = { viewModel.unlockOrStarUpRanger(route.rangerId) },
                                            onPrestige = { viewModel.prestigeRanger(route.rangerId) },
                                            onUpgradeMove = { moveSlot -> viewModel.upgradeRangerMove(route.rangerId, moveSlot) },
                                            onUpgradeWeapon = { viewModel.upgradeRangerWeapon(route.rangerId) },
                                            onToggleWeaponEnhancement = { enhId -> viewModel.toggleWeaponEnhancement(route.rangerId, enhId) },
                                            onEquipSuit = { suitId -> viewModel.equipRangerSuit(route.rangerId, suitId) },
                                            onEquipWeapon = { weaponId -> viewModel.equipMachineWeapon(route.rangerId, weaponId) },
                                            onSelectWeaponPassive = { weaponId, passiveId ->
                                                viewModel.selectMachineWeaponPassive(route.rangerId, weaponId, passiveId)
                                            },
                                        )
                                    }
                                    composable<CombatRoute> {
                                        DisposableEffect(Unit) {
                                            viewModel.onEnterMenuScope(UiMenuScope.COMBAT_HUB)
                                            onDispose {
                                                viewModel.onExitMenuScope(UiMenuScope.COMBAT_HUB)
                                            }
                                        }
                                        CombatScreen(
                                            data = data,
                                            onLaunchMission = { mission, difficulty ->
                                                val denial = viewModel.canLaunchMission(mission.id)
                                                if (denial != null) {
                                                    viewModel.showBanner(denial)
                                                } else {
                                                    val label = if (difficulty != com.example.model.StoryDifficulty.NORMAL) {
                                                        "${mission.title} (${difficulty.label})"
                                                    } else {
                                                        mission.title
                                                    }
                                                    viewModel.onEngageActivity(ActivityDomain.ACTIVE_BATTLE)
                                                    triggerDeployOverlay(label)
                                                    combatViewModel.startMissionBattle(
                                                        mission = mission,
                                                        profile = data.profile,
                                                        ownedRangers = data.rangers,
                                                        ownedZords = data.zords,
                                                        difficulty = difficulty,
                                                    )
                                                }
                                            },
                                            onLaunchActMission = { actMission, difficulty ->
                                                val denial = viewModel.canLaunchMission(actMission.id)
                                                if (denial != null) {
                                                    viewModel.showBanner(denial)
                                                } else {
                                                    val label = if (difficulty != com.example.model.StoryDifficulty.NORMAL) {
                                                        "${actMission.missionCode}: ${actMission.title} (${difficulty.label})"
                                                    } else {
                                                        "${actMission.missionCode}: ${actMission.title}"
                                                    }
                                                    viewModel.presentationDirector.enqueue(
                                                        com.example.ui.presentation.PresentationEventAdapters.fromCampaignScene(
                                                            scene = actMission.introScene,
                                                            missionId = actMission.id,
                                                            confirmLabel = "DEPLOY TO BATTLE",
                                                            onComplete = {
                                                                viewModel.onEngageActivity(ActivityDomain.ACTIVE_BATTLE)
                                                                triggerDeployOverlay(label)
                                                                combatViewModel.startMissionBattle(
                                                                    mission = actMission.toMissionDef(),
                                                                    profile = data.profile,
                                                                    ownedRangers = data.rangers,
                                                                    ownedZords = data.zords,
                                                                    difficulty = difficulty,
                                                                )
                                                            },
                                                        ),
                                                    )
                                                }
                                            },
                                            onSelectDifficulty = viewModel::selectMissionDifficulty,
                                            onClaimChapterChest = viewModel::claimChapterStarChest,
                                            onClaimAllChapterChests = viewModel::claimAllChapterStarChests,
                                            onClaimActMilestone = viewModel::claimActMilestone,
                                            onClaimActChallenge = viewModel::claimActChallenge,
                                            onClaimActMastery = viewModel::claimActMastery,
                                            onReplayCutscene = { scene ->
                                                viewModel.presentationDirector.enqueue(
                                                    com.example.ui.presentation.PresentationEventAdapters.fromCampaignScene(
                                                        scene = scene,
                                                        confirmLabel = "CLOSE BRIEFING",
                                                    ),
                                                )
                                            },
                                            onClaimDailyMission = viewModel::claimDailyMission,
                                            onClaimDailyBonusCrate = viewModel::claimDailyBonusCrate,
                                            onClaimAllDailyRewards = viewModel::claimAllDailyRewards,
                                            onLaunchSpecialOps = { op, difficulty ->
                                                viewModel.onEngageActivity(ActivityDomain.ACTIVE_BATTLE)
                                                triggerDeployOverlay("${op.title} (${difficulty.label})")
                                                combatViewModel.startSpecialOpsBattle(
                                                    operation = op,
                                                    difficulty = difficulty,
                                                    weekKey = com.example.model.SpecialOpsCatalog.currentWeekKey(),
                                                    profile = data.profile,
                                                    ownedRangers = data.rangers,
                                                    ownedZords = data.zords,
                                                )
                                            },
                                            onClaimSpecialOpsChallenge = { challengeId ->
                                                viewModel.claimSpecialOpsChallenge(challengeId)
                                            },
                                            onPurchaseSpecialOpsShopItem = { listingId ->
                                                viewModel.purchaseSpecialOpsShopItem(listingId)
                                            },
                                            onLaunchEndlessArena = { arenaKind ->
                                                viewModel.onEngageActivity(ActivityDomain.ACTIVE_BATTLE)
                                                triggerDeployOverlay("${arenaKind.title} • Wave 1")
                                                combatViewModel.startEndlessArenaBattle(
                                                    arenaKind = arenaKind,
                                                    weekKey = com.example.model.SpecialOpsCatalog.currentWeekKey(),
                                                    profile = data.profile,
                                                    ownedRangers = data.rangers,
                                                    ownedZords = data.zords,
                                                )
                                            },
                                            combatHubSession = tabSessionState.combatHub,
                                            onUpdateCombatHubSession = viewModel::updateCombatHubTabSession,
                                        )
                                    }
                                    composable<EventsRoute> {
                                        val eventRotationState by viewModel.eventRotationState.collectAsStateWithLifecycle()
                                        DisposableEffect(Unit) {
                                            viewModel.onEnterMenuScope(UiMenuScope.COLOR_CRYSTALS)
                                            viewModel.syncEventRotationClock()
                                            onDispose {
                                                viewModel.onExitMenuScope(UiMenuScope.COLOR_CRYSTALS)
                                            }
                                        }
                                        EventsScreen(
                                            data = data,
                                            onLaunchMission = { mission ->
                                                val denial = viewModel.canLaunchMission(mission.id)
                                                if (denial != null) {
                                                    viewModel.showBanner(denial)
                                                } else {
                                                    viewModel.onEngageActivity(ActivityDomain.ACTIVE_BATTLE)
                                                    triggerDeployOverlay(mission.title)
                                                    combatViewModel.startMissionBattle(mission, data.profile, data.rangers, data.zords)
                                                }
                                            },
                                            onClaimChapterChest = viewModel::claimChapterStarChest,
                                            onClaimAllChapterChests = viewModel::claimAllChapterStarChests,
                                            colorCrystalsSession = tabSessionState.colorCrystals,
                                            onUpdateColorCrystalsSession = viewModel::updateColorCrystalsTabSession,
                                            rotationState = eventRotationState,
                                        )
                                    }
                                    composable<TerraVentureRoute> {
                                        DisposableEffect(Unit) {
                                            viewModel.onEngageActivity(ActivityDomain.PROFILE_CUSTOMIZATION)
                                            onDispose { }
                                        }
                                        TerraVentureScreen(
                                            data = data,
                                            onCommitMaster = viewModel::commitMaster,
                                            onCompleteChallenge = viewModel::completeMasterChallenge,
                                            onSelectFocusNode = viewModel::selectMasterFocusNode,
                                            onClaimReward = viewModel::claimMasterReward,
                                            onEquipRangerVfx = viewModel::equipRangerVfx,
                                        )
                                    }
                                    composable<GridDungeonsRoute> {
                                        GridDungeonsScreen(
                                            data = data,
                                            temporaryRunItemIds = activeGridDungeonRunTools,
                                            onEnterDungeon = { dungeon, startFloor, startCoord, isChallengeMode, selectedMods ->
                                                val reachedFloors = com.example.model.GridDungeonProgressionEngine.reachedFastTravelFloors(data.profile)
                                                val reconciledFloor = if (startFloor in reachedFloors) {
                                                    startFloor
                                                } else {
                                                    reachedFloors.maxOrNull()?.coerceIn(1, com.example.model.MachineMoonBaseFloorCatalog.floors.size) ?: 1
                                                }
                                                val floorDef = com.example.model.MachineMoonBaseFloorCatalog.getFloor(reconciledFloor)
                                                val reconciledCoord = if (startFloor == reconciledFloor && floorDef.roomAt(startCoord) != null) {
                                                    startCoord
                                                } else {
                                                    floorDef.entryCoordId
                                                }
                                                activeGridDungeonFloor = reconciledFloor
                                                activeGridDungeonCoord = reconciledCoord
                                                activeGridDungeonExploreId = dungeon.id.id
                                                activeGridDungeonTriggeredBossIds = emptyList()
                                                activeGridDungeonChallengeMode = isChallengeMode
                                                activeGridDungeonChallengeMods = if (isChallengeMode) selectedMods.take(3) else emptyList()
                                                isDungeonMapOverlayInBattle = false
                                                val startRoom = floorDef.roomAt(reconciledCoord)
                                                if (startRoom != null) {
                                                    viewModel.saveGridDungeonExploration(
                                                        exploredRoomIds = listOf(startRoom.id),
                                                        solvedPuzzleIds = emptyList(),
                                                        checkpointFloorCoord = "${reconciledFloor}:${reconciledCoord}",
                                                    )
                                                }
                                            },
                                            onResetCheckpoint = {
                                                activeGridDungeonRunTools = emptyList()
                                                activeGridDungeonTriggeredBossIds = emptyList()
                                                activeGridDungeonChallengeMode = false
                                                activeGridDungeonChallengeMods = emptyList()
                                                viewModel.saveGridDungeonExploration(
                                                    exploredRoomIds = emptyList(),
                                                    solvedPuzzleIds = emptyList(),
                                                    clearCheckpoint = true,
                                                )
                                            },
                                            onOpenChest = { onComplete ->
                                                if (isGridDungeonCombatActive) {
                                                    onComplete(null)
                                                } else {
                                                    viewModel.openGridDungeonChest(onComplete)
                                                }
                                            },
                                            onOpenDungeonSupplyChest = { dungeonId, chestId, onComplete ->
                                                if (isGridDungeonCombatActive) {
                                                    onComplete(null)
                                                } else {
                                                    viewModel.openDungeonSupplyChest(
                                                        dungeonId = dungeonId,
                                                        chestId = chestId,
                                                        onComplete = onComplete,
                                                    )
                                                }
                                            },
                                            onPurchaseOffer = viewModel::purchaseGridDungeonShopOffer,
                                            onEquipWeapon = viewModel::equipMachineWeapon,
                                            onSelectPassive = viewModel::selectMachineWeaponPassive,
                                            onSelectChallengeWeaponPerks = viewModel::selectChallengeWeaponPerks,
                                            onClaimTriumph = viewModel::claimMachineMoonBaseTriumph,
                                            onClaimSecretHunter = viewModel::claimSecretHunterReward,
                                            onClaimModifierMastery = viewModel::claimChallengeModifierMastery,
                                            isGridDungeonCombatActive = isGridDungeonCombatActive,
                                        )
                                    }
                                    composable<FavoriteRangerSelectionRoute> {
                                        FavoriteRangerSelectionScreen(
                                            data = data,
                                            onEquipFavoriteRanger = viewModel::equipFavoriteRanger,
                                            onNavigateBack = { navController.popBackStack() },
                                        )
                                    }
                                    composable<ClansRoute> {
                                        DisposableEffect(Unit) {
                                            viewModel.onEnterMenuScope(UiMenuScope.EXPEDITION_HUB)
                                            onDispose {
                                                viewModel.onExitMenuScope(UiMenuScope.EXPEDITION_HUB)
                                            }
                                        }
                                        ExpeditionHubScreen(
                                            data = data,
                                            lastExpeditionReport = lastExpeditionReport,
                                            onDismissExpeditionReport = viewModel::dismissExpeditionReport,
                                            onDeployExpedition = viewModel::deployExpedition,
                                            onClaimExpedition = viewModel::claimExpedition,
                                            onClaimAllCompletedExpeditions = viewModel::claimAllCompletedExpeditions,
                                            onRecallExpedition = viewModel::recallExpedition,
                                            onClaimPassLevel = viewModel::claimExpeditionPassLevel,
                                            onClaimPassPrestige = viewModel::claimExpeditionPassPrestige,
                                            onClaimAllPassRewards = viewModel::claimAllExpeditionPassRewards,
                                            onPurchaseShopItem = viewModel::purchaseExpeditionShopItem,
                                            selectedTowerId = selectedTowerId,
                                            selectedModifierIds = selectedTowerModifiers,
                                            onSelectTower = viewModel::selectTower,
                                            onToggleModifier = viewModel::toggleTowerModifier,
                                            onLaunchTower = {
                                                val cfg = viewModel.buildCurrentTowerLaunchConfig(data.profile)
                                                viewModel.onEngageActivity(ActivityDomain.ACTIVE_BATTLE)
                                                triggerDeployOverlay("${cfg.towerId.title} • Floor ${cfg.floor}")
                                                combatViewModel.startBattleTowerFloor(cfg, data.profile, data.rangers, data.zords)
                                            },
                                            onOpenLeaderboard = {
                                                pendingLeaderboardScope = com.example.model.LeaderboardScope.GLOBAL
                                                navController.navigate(LeaderboardRoute) { launchSingleTop = true }
                                            },
                                            onOpenAdvisor = { showAdvisorSheet = true },
                                            onClaimTowerPassRank = viewModel::claimFreePassRank,
                                            onClaimTowerPassPrestige = viewModel::claimPrestigeRank,
                                            onClaimAllTowerPass = viewModel::claimAllPassRewards,
                                            onClaimTowerMilestone = viewModel::claimTowerMilestone,
                                            onEquipSuit = viewModel::equipRangerSuit,
                                            requestedTab = pendingExpeditionHubTab,
                                            onRequestedTabConsumed = { pendingExpeditionHubTab = null },
                                            sessionState = tabSessionState.expeditionHub,
                                            onUpdateSession = viewModel::updateExpeditionHubTabSession,
                                        )
                                    }
                                    composable<LeaderboardRoute> {
                                        LeaderboardScreen(
                                            data = data,
                                            onBack = { navController.popBackStack() },
                                            onPublishLeaderboard = viewModel::publishLeaderboard,
                                            onSetOptIn = viewModel::setLeaderboardOptIn,
                                            onAddFriendUid = viewModel::addFriendUid,
                                            onRemoveFriendUid = viewModel::removeFriendUid,
                                            initialScope = pendingLeaderboardScope,
                                        )
                                    }
                                    composable<PassRoute> {
                                        DisposableEffect(Unit) {
                                            viewModel.onEnterMenuScope(UiMenuScope.BATTLE_PASS)
                                            onDispose {
                                                viewModel.onExitMenuScope(UiMenuScope.BATTLE_PASS)
                                            }
                                        }
                                        BattlePassScreen(
                                            data = data,
                                            onBack = { navController.popBackStack() },
                                            onSetActivePass = viewModel::setActiveSeasonPass,
                                            onClaimRank = viewModel::claimFreePassRank,
                                            onClaimPrestige = viewModel::claimPrestigeRank,
                                            onClaimAct = viewModel::claimPassAct,
                                            onClaimAllActs = viewModel::claimAllPassActs,
                                            onClaimAllTrack = viewModel::claimAllPassRewards,
                                            onClaimBattlizerSelection = viewModel::claimSeasonPassBattlizerSelection,
                                            onPurchaseOffering = viewModel::purchaseCredOffering,
                                            onEquipSuit = viewModel::equipRangerSuit,
                                            sessionState = tabSessionState.battlePass,
                                            onUpdateSession = viewModel::updateBattlePassTabSession,
                                        )
                                    }
                                    composable<CodexRoute> {
                                        DisposableEffect(Unit) {
                                            viewModel.onEnterMenuScope(UiMenuScope.CODEX)
                                            onDispose {
                                                viewModel.onExitMenuScope(UiMenuScope.CODEX)
                                            }
                                        }
                                        CombatCodexScreen(
                                            data = data,
                                            session = codexSessionState,
                                            onUpdateSession = viewModel::updateCodexSession,
                                            onClaimReward = viewModel::claimCodexReward,
                                            onClaimAllSection = viewModel::claimAllCodexRewards,
                                            onBack = { navController.popBackStack() },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val exploreDungeonId = activeGridDungeonExploreId
        if (exploreDungeonId != null) {
            (dashboardState as? UiState.Success)?.data?.let { data ->
                val activeDungeon = remember(exploreDungeonId) {
                    GridDungeonRegistry.dungeonById(exploreDungeonId)
                }
                GridDungeonExplorationScreen(
                    dungeon = activeDungeon,
                    data = data,
                    initialFloorIndex = activeGridDungeonFloor,
                    initialCoordId = activeGridDungeonCoord,
                    temporaryRunItemIds = activeGridDungeonRunTools,
                    runTriggeredBossRoomIds = activeGridDungeonTriggeredBossIds,
                    isInActiveBattleOverlay = false,
                    isGridDungeonCombatActive = isGridDungeonCombatActive,
                    isChallengeMode = activeGridDungeonChallengeMode,
                    selectedModifierIds = activeGridDungeonChallengeMods,
                    onCollectTemporaryItem = { itemId ->
                        if (!isGridDungeonCombatActive && itemId !in activeGridDungeonRunTools) {
                            activeGridDungeonRunTools = activeGridDungeonRunTools + itemId
                        }
                    },
                    onRecordRunBossTrigger = { bossRoomId ->
                        if (!isGridDungeonCombatActive && bossRoomId !in activeGridDungeonTriggeredBossIds) {
                            activeGridDungeonTriggeredBossIds = activeGridDungeonTriggeredBossIds + bossRoomId
                        }
                    },
                    onUpdateLocation = { floorIdx, coord ->
                        if (!isGridDungeonCombatActive) {
                            activeGridDungeonFloor = floorIdx
                            activeGridDungeonCoord = coord
                        }
                    },
                    onLaunchRoomBattle = { floorNumber, room, mission, isFirstClear ->
                        if (!isGridDungeonCombatActive) {
                            isDungeonMapOverlayInBattle = false
                            viewModel.onEngageActivity(ActivityDomain.ACTIVE_BATTLE)
                            val modeTag = if (activeGridDungeonChallengeMode) " [CHALLENGE]" else ""
                            triggerDeployOverlay("${activeDungeon.name}$modeTag • Sec $floorNumber [${room.coordLabel}]")
                            val triggerDecision = com.example.model.GridDungeonProgressionEngine.validateBossTriggerActivation(
                                profile = data.profile,
                                room = room,
                                temporaryRunItemIds = activeGridDungeonRunTools,
                                runTriggeredBossIds = activeGridDungeonTriggeredBossIds,
                            )
                            val bossAdvantage = (triggerDecision as? com.example.model.GridDungeonProgressionEngine.BossTriggerDecision.Ready)
                                ?.bossTriggerAdvantageActive == true
                            val activePuzzleEffects = com.example.model.GridDungeonProgressionEngine.activePuzzleEffects(data.profile)
                            combatViewModel.startGridDungeonBattle(
                                dungeonId = activeDungeon.id.id,
                                floorNumber = floorNumber,
                                roomId = room.id,
                                bossId = room.bossDef?.id,
                                mission = mission,
                                isFirstWeeklyClear = isFirstClear,
                                profile = data.profile,
                                ownedRangers = data.rangers,
                                ownedZords = data.zords,
                                roomCoordLabel = room.coordLabel,
                                backdropResId = room.backdropResId,
                                backdropTintHex = room.backdropTintHex,
                                envObjects = room.environmentalObjects,
                                isChallengeMode = activeGridDungeonChallengeMode,
                                selectedChallengeModifierIds = activeGridDungeonChallengeMods,
                                activePuzzleEffects = activePuzzleEffects,
                                bossTriggerAdvantageActive = bossAdvantage,
                            )
                        }
                    },
                    onSolvePuzzle = { room, evalResult, onComplete ->
                        viewModel.solveGridDungeonPuzzle(
                            room = room,
                            evalResult = evalResult,
                            onComplete = onComplete,
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onClaimRoomReward = { room, onComplete ->
                        if (isGridDungeonCombatActive) {
                            onComplete(null)
                        } else {
                            val resolvedReward = com.example.model.GridDungeonProgressionEngine.normalRoomRewardFor(room)
                            viewModel.claimGridDungeonRoomReward(
                                roomId = room.id,
                                credits = resolvedReward.gridCredits,
                                powerCoins = resolvedReward.powerCoins,
                                morphinCrystals = resolvedReward.morphinCrystals,
                                zordShards = resolvedReward.droppedZordShards,
                                bonusMaterials = resolvedReward.bonusMaterials,
                                weeklyItemId = resolvedReward.weeklyItem?.id,
                                onComplete = onComplete,
                            )
                        }
                    },
                    onOpenChest = { onComplete ->
                        if (isGridDungeonCombatActive) {
                            onComplete(null)
                        } else {
                            viewModel.openGridDungeonChest(onComplete)
                        }
                    },
                    onOpenDungeonSupplyChest = { dungeonId, chestId, onComplete ->
                        if (isGridDungeonCombatActive) {
                            onComplete(null)
                        } else {
                            viewModel.openDungeonSupplyChest(
                                dungeonId = dungeonId,
                                chestId = chestId,
                                onComplete = onComplete,
                            )
                        }
                    },
                    onPurchaseOffer = viewModel::purchaseGridDungeonShopOffer,
                    onSaveExploration = { explored, solved, weeklyCleared, unlockedWeekly, triggeredBosses, checkpoint, clearCheckpoint ->
                        if (!isGridDungeonCombatActive) {
                            viewModel.saveGridDungeonExploration(
                                exploredRoomIds = explored,
                                solvedPuzzleIds = solved,
                                weeklyClearedRoomIds = weeklyCleared,
                                unlockedWeeklyItemIds = unlockedWeekly,
                                triggeredBossRoomIds = triggeredBosses,
                                checkpointFloorCoord = checkpoint,
                                clearCheckpoint = clearCheckpoint,
                            )
                        }
                    },
                    onDiscoverSecretRoom = { secretRoomId, onComplete ->
                        viewModel.discoverGridDungeonSecret(secretRoomId, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onTriggerScannerPing = { floorIndex, onComplete ->
                        viewModel.triggerGridScannerPing(floorIndex, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onRechargeScanner = { floorIndex, roomId, onComplete ->
                        viewModel.rechargeGridScannerAtCheckpoint(floorIndex, roomId, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onAscendGridFloor = { fromFloor, toFloor, onComplete ->
                        viewModel.ascendGridDungeonFloor(fromFloor, toFloor, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onActivateCheckpoint = { roomId, onComplete ->
                        viewModel.activateGridDungeonCheckpoint(roomId, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onFastTravelCheckpoint = { fromFloor, targetRoomId, onResult ->
                        viewModel.fastTravelGridDungeonCheckpoint(
                            fromFloor = fromFloor,
                            targetRoomId = targetRoomId,
                            onResult = { dest ->
                                if (dest != null) {
                                    activeGridDungeonFloor = dest.floorIndex
                                    activeGridDungeonCoord = dest.coordLabel
                                }
                                onResult(dest)
                            },
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onCompleteCheckpointRecovery = { roomId, squadMaxHp, onComplete ->
                        viewModel.completeGridDungeonCheckpointRecovery(
                            roomId = roomId,
                            squadMaxHpByRangerId = squadMaxHp,
                            onComplete = onComplete,
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onDiscoverCrossFloorConnection = { connectionId, onComplete ->
                        viewModel.discoverGridDungeonCrossFloorConnection(connectionId, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onTraverseCrossFloorConnection = { fromFloor, connectionId, onResult ->
                        viewModel.traverseGridDungeonCrossFloorConnection(
                            fromFloor = fromFloor,
                            connectionId = connectionId,
                            onResult = { dest ->
                                if (dest != null) {
                                    activeGridDungeonFloor = dest.floorIndex
                                    activeGridDungeonCoord = dest.coordLabel
                                }
                                onResult(dest)
                            },
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onRecordRoomEnvironmentChange = { roomId, kind, objectId ->
                        viewModel.recordGridDungeonRoomEnvironmentChange(
                            roomId = roomId,
                            kind = kind,
                            objectId = objectId,
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onExecuteEnvInteraction = { objectId, methodId, squadMaxHp, onResult ->
                        viewModel.executeGridDungeonEnvInteraction(
                            objectId = objectId,
                            methodId = methodId,
                            squadMaxHpByRangerId = squadMaxHp,
                            onResult = onResult,
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onSubmitOptionalPuzzleStep = { puzzleId, stepIndex, squadMaxHp, onResult ->
                        viewModel.submitGridDungeonOptionalPuzzleStep(
                            puzzleId = puzzleId,
                            stepIndex = stepIndex,
                            squadMaxHpByRangerId = squadMaxHp,
                            onResult = onResult,
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onSubmitCipherCode = { consoleId, enteredDigits, squadMaxHp, onResult ->
                        viewModel.submitGridDungeonCipherCode(
                            consoleId = consoleId,
                            enteredDigits = enteredDigits,
                            squadMaxHpByRangerId = squadMaxHp,
                            onResult = onResult,
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onPlaceWeaponPedestal = { pedestalId, onResult ->
                        viewModel.placeGridDungeonWeaponPedestal(
                            pedestalId = pedestalId,
                            onResult = onResult,
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onClaimZeoCrystalAura = { onResult ->
                        viewModel.claimGridDungeonZeoCrystalAura(
                            onResult = onResult,
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onClaimZeoSanctumChest = { onResult ->
                        viewModel.claimGridDungeonZeoSanctumChest(
                            onResult = onResult,
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onEquipWeapon = viewModel::equipMachineWeapon,
                    onSelectPassive = viewModel::selectMachineWeaponPassive,
                    onSelectChallengeWeaponPerks = viewModel::selectChallengeWeaponPerks,
                    onExitDungeon = {
                        activeGridDungeonExploreId = null
                        activeGridDungeonRunTools = emptyList()
                        activeGridDungeonTriggeredBossIds = emptyList()
                        activeGridDungeonChallengeMode = false
                        activeGridDungeonChallengeMods = emptyList()
                        isDungeonMapOverlayInBattle = false
                    },
                )
            }
        }

        battleState?.let { activeBattle ->
            val turnQueue = remember(activeBattle) {
                combatViewModel.computeTurnOrderQueue(activeBattle)
            }
            val resultSummary = activeBattle.result
            val canGoNextTowerFloor = activeBattle.mode == com.example.combat.BattleMode.BATTLE_TOWER &&
                resultSummary?.victory == true &&
                resultSummary.maxTowerFloor > 0 &&
                resultSummary.completedTowerFloor < resultSummary.maxTowerFloor

            val resolvedBattleInstanceId = remember(
                resultSummary?.battleInstanceId,
                activeBattle.battleInstanceId,
                lastBattleCompletionEvent?.battleInstanceId,
            ) {
                resultSummary?.battleInstanceId?.takeIf { it.isNotBlank() }
                    ?: activeBattle.battleInstanceId.takeIf { it.isNotBlank() }
                    ?: lastBattleCompletionEvent?.battleInstanceId?.takeIf { it.isNotBlank() }
                    ?: "${activeBattle.mode.name}_${activeBattle.title}_${resultSummary?.completedTowerFloor ?: 0}"
            }

            val handleExitBattle: () -> Unit = {
                val lastEvt = lastBattleCompletionEvent
                val missionCfg = lastEvt?.config as? BattleLaunchConfig.Mission
                val finishedActOutro = if (resultSummary?.victory == true) {
                    missionCfg?.mission?.id?.let {
                        com.example.model.EarthPrimeCampaignCatalog.missionById(it)?.outroScene
                    }
                } else {
                    null
                }
                isDungeonMapOverlayInBattle = false
                deployTransitionTitle = null
                viewModel.clearTowerOutcomeError()
                combatViewModel.exitBattle()
                if (finishedActOutro != null) {
                    viewModel.presentationDirector.enqueue(
                        com.example.ui.presentation.PresentationEventAdapters.fromCampaignScene(
                            scene = finishedActOutro,
                            missionId = missionCfg?.mission?.id,
                            confirmLabel = "RETURN TO BASE",
                        ),
                    )
                }
            }

            val handleNextTowerFloor: (() -> Unit)? = if (canGoNextTowerFloor) {
                {
                    val data = (dashboardState as? UiState.Success)?.data
                    val towerId = resultSummary.towerId ?: activeBattle.towerId
                    val completedFloor = resultSummary.completedTowerFloor.coerceAtLeast(1)
                    val activeMods = resultSummary.activeModifierIds.ifEmpty { activeBattle.activeModifierIds }
                    val retryEvt = lastBattleCompletionEvent
                    if (data == null || towerId == null) {
                        viewModel.showBanner("Syncing Battle Tower data — please try again.")
                    } else if (towerOutcomeError != null && retryEvt != null) {
                        viewModel.recordBattleOutcome(
                            summary = retryEvt.summary,
                            cfg = retryEvt.config,
                            raidDamageTotal = retryEvt.raidDamageTotal,
                            battleInstanceId = retryEvt.battleInstanceId,
                        )
                    } else if (!isRecordingTowerOutcome) {
                        viewModel.presentationDirector.dismissActiveForTransition()
                        val nextFloor = (completedFloor + 1).coerceAtMost(towerId.maxFloor)
                        val nextCfg = viewModel.buildTowerFloorLaunchConfig(
                            towerId = towerId,
                            floor = nextFloor,
                            selectedModifiers = activeMods,
                        )
                        triggerDeployOverlay("${towerId.title} • Floor ${nextCfg.floor}")
                        combatViewModel.startBattleTowerFloor(
                            cfg = nextCfg,
                            profile = data.profile,
                            ownedRangers = data.rangers,
                            ownedZords = data.zords,
                        )
                    }
                }
            } else {
                null
            }

            // Single Authoritative Living Graphic Novel Mission-Complete Presentation (replaces legacy overlay)
            var useLegacyResultFallback by remember(resolvedBattleInstanceId) { mutableStateOf(false) }
            LaunchedEffect(resultSummary, resolvedBattleInstanceId) {
                val summary = resultSummary ?: return@LaunchedEffect
                if (!viewModel.presentationDirector.hasActiveOrCompletedBattleResult(resolvedBattleInstanceId)) {
                    val resolvedEnvId = com.example.combat.battlefield.BattlefieldEnvironmentRegistry
                        .resolveForBattleState(activeBattle)
                        .id
                    val battleParticipatingIds = summary.victoryPresentation?.participatingRangerIds
                        ?.takeIf { it.isNotEmpty() }
                        ?: activeBattle.participatingSquadIds
                            .filter { it.isNotBlank() && !it.startsWith("zord_", ignoreCase = true) && !it.startsWith("combo_", ignoreCase = true) }
                            .ifEmpty {
                                activeBattle.allies
                                    .filter { !it.isZord && !it.isMegazord }
                                    .map { it.id }
                            }
                            .distinct()
                    val survivedIds = activeBattle.allies
                        .filter { !it.isZord && !it.isMegazord && it.isAlive }
                        .map { it.id }
                        .toSet()
                    val liveEquippedSuits = buildMap {
                        summary.victoryPresentation?.equippedSuits?.let { putAll(it) }
                        activeBattle.allies.forEach { ally ->
                            ally.suitFormId?.takeIf { it.isNotBlank() }?.let { put(ally.id, it) }
                        }
                    }
                    val liveAltWeapons = buildMap {
                        summary.victoryPresentation?.equippedAlternateWeapons?.let { putAll(it) }
                        activeBattle.allies.forEach { ally ->
                            ally.equippedAlternateWeaponId.takeIf { it.isNotBlank() }?.let { put(ally.id, it) }
                        }
                    }
                    val leadRangerId = battleParticipatingIds.firstOrNull()
                        ?: activeBattle.allies.firstOrNull { !it.isZord && !it.isMegazord }?.id
                    val enqueued = viewModel.presentationDirector.enqueue(
                        com.example.ui.presentation.PresentationEventAdapters.forAuthoritativeBattleResult(
                            summary = summary,
                            battleInstanceId = resolvedBattleInstanceId,
                            leadRangerId = leadRangerId,
                            canAdvanceTowerFloor = canGoNextTowerFloor,
                            isAdvancingTowerFloor = isRecordingTowerOutcome,
                            towerAdvanceError = towerOutcomeError,
                            onAdvanceTowerFloor = handleNextTowerFloor,
                            onContinue = handleExitBattle,
                            environmentId = resolvedEnvId,
                            participatingRangerIds = battleParticipatingIds,
                            survivedRangerIds = survivedIds,
                            equippedSuits = liveEquippedSuits,
                            equippedAlternateWeapons = liveAltWeapons,
                            turnsTaken = activeBattle.turnNumber,
                        ),
                    )
                    useLegacyResultFallback = !enqueued &&
                        !viewModel.presentationDirector.hasActiveOrCompletedBattleResult(resolvedBattleInstanceId)
                }
            }
            LaunchedEffect(resolvedBattleInstanceId, isRecordingTowerOutcome, towerOutcomeError) {
                if (resultSummary != null) {
                    viewModel.presentationDirector.updateActiveMissionResultTowerState(
                        battleInstanceId = resolvedBattleInstanceId,
                        isAdvancing = isRecordingTowerOutcome,
                        errorMessage = towerOutcomeError,
                    )
                }
            }

            ActiveCombatScreen(
                state = activeBattle,
                turnQueue = turnQueue,
                screenShakeEnabled = profile?.settingsScreenShake ?: true,
                onSelectEnemy = combatViewModel::selectEnemyTarget,
                onSelectAlly = combatViewModel::selectAllyTarget,
                onSelectEnvObject = combatViewModel::selectDungeonEnvObject,
                onInteractLivingEnvObject = combatViewModel::interactWithLivingEnvObject,
                onTriggerBossMechanic = combatViewModel::triggerMachineBossMechanic,
                onCounterBattleBomb = combatViewModel::defuseOrRedirectBattleBomb,
                onRangerMove = combatViewModel::performRangerMove,
                onRangerAttack = combatViewModel::performRangerAttack,
                onWeaponAbility = combatViewModel::performWeaponAbility,
                onRangerUltimate = combatViewModel::performRangerUltimate,
                onUnleashCombo = combatViewModel::unleashComboAttack,
                onUnleashComboById = combatViewModel::unleashComboById,
                onCallZordStrike = combatViewModel::callPvpZordStrike,
                onTriggerModeChange = combatViewModel::performModeChange,
                onTriggerModeChangeForm = { targetFormId -> combatViewModel.performModeChange(targetFormId) },
                onZordAttack = combatViewModel::performZordAttack,
                onZordAction = combatViewModel::performZordAction,
                onActivateZordArenaObject = combatViewModel::activateZordArenaObject,
                onSelectActiveZordAlly = combatViewModel::selectActiveZordAlly,
                onTriggerZordFusion = combatViewModel::triggerZordFusion,
                onSeparateFusedZord = { combatViewModel.separateFusedZord(false) },
                onPerformMultiZordCombo = combatViewModel::performMultiZordCombo,
                onPerformMultiZordComboById = combatViewModel::performMultiZordComboById,
                onDeployCarrierZord = combatViewModel::deployCarrierZord,
                onRetreatCarrierDeployedZord = combatViewModel::retreatCarrierDeployedZord,
                onPerformCarrierAssistedUltimate = combatViewModel::performCarrierAssistedUltimate,
                onDismissWeaknessNotification = combatViewModel::dismissWeaknessNotification,
                onToggleAuto = combatViewModel::toggleAutoBattle,
                onCycleCombatSpeed = combatViewModel::cycleCombatSpeed,
                onTurnTimeout = combatViewModel::performTimeoutDefaultAction,
                onSelectEndlessArenaPerk = combatViewModel::selectEndlessArenaPerk,
                onRetreatEndlessArena = combatViewModel::retreatFromEndlessArena,
                onOpenDungeonMap = if (activeBattle.mode == BattleMode.GRID_DUNGEON && activeGridDungeonExploreId != null) {
                    { isDungeonMapOverlayInBattle = true }
                } else {
                    null
                },
                onExitBattle = handleExitBattle,
                isAdvancingTowerFloor = isRecordingTowerOutcome,
                towerAdvanceError = towerOutcomeError,
                onNextTowerFloor = handleNextTowerFloor,
                showLegacyResultOverlay = useLegacyResultFallback,
            )
        }

        if (isDungeonMapOverlayInBattle && battleState != null && exploreDungeonId != null) {
            (dashboardState as? UiState.Success)?.data?.let { data ->
                val activeDungeon = remember(exploreDungeonId) {
                    GridDungeonRegistry.dungeonById(exploreDungeonId)
                }
                GridDungeonExplorationScreen(
                    dungeon = activeDungeon,
                    data = data,
                    initialFloorIndex = activeGridDungeonFloor,
                    initialCoordId = activeGridDungeonCoord,
                    temporaryRunItemIds = activeGridDungeonRunTools,
                    runTriggeredBossRoomIds = activeGridDungeonTriggeredBossIds,
                    isInActiveBattleOverlay = true,
                    isGridDungeonCombatActive = isGridDungeonCombatActive,
                    isChallengeMode = activeGridDungeonChallengeMode,
                    selectedModifierIds = activeGridDungeonChallengeMods,
                    onCollectTemporaryItem = { itemId ->
                        if (!isGridDungeonCombatActive && itemId !in activeGridDungeonRunTools) {
                            activeGridDungeonRunTools = activeGridDungeonRunTools + itemId
                        }
                    },
                    onRecordRunBossTrigger = { bossRoomId ->
                        if (!isGridDungeonCombatActive && bossRoomId !in activeGridDungeonTriggeredBossIds) {
                            activeGridDungeonTriggeredBossIds = activeGridDungeonTriggeredBossIds + bossRoomId
                        }
                    },
                    onUpdateLocation = { floorIdx, coord ->
                        if (!isGridDungeonCombatActive) {
                            activeGridDungeonFloor = floorIdx
                            activeGridDungeonCoord = coord
                        }
                    },
                    onLaunchRoomBattle = { _, _, _, _ -> isDungeonMapOverlayInBattle = false },
                    onSolvePuzzle = { room, evalResult, onComplete ->
                        viewModel.solveGridDungeonPuzzle(
                            room = room,
                            evalResult = evalResult,
                            onComplete = onComplete,
                            isCombatLocked = isGridDungeonCombatActive,
                        )
                    },
                    onClaimRoomReward = { room, onComplete ->
                        if (isGridDungeonCombatActive) {
                            onComplete(null)
                        } else {
                            val resolvedReward = com.example.model.GridDungeonProgressionEngine.normalRoomRewardFor(room)
                            viewModel.claimGridDungeonRoomReward(
                                roomId = room.id,
                                credits = resolvedReward.gridCredits,
                                powerCoins = resolvedReward.powerCoins,
                                morphinCrystals = resolvedReward.morphinCrystals,
                                zordShards = resolvedReward.droppedZordShards,
                                bonusMaterials = resolvedReward.bonusMaterials,
                                weeklyItemId = resolvedReward.weeklyItem?.id,
                                onComplete = onComplete,
                            )
                        }
                    },
                    onOpenChest = { onComplete ->
                        if (isGridDungeonCombatActive) {
                            onComplete(null)
                        } else {
                            viewModel.openGridDungeonChest(onComplete)
                        }
                    },
                    onOpenDungeonSupplyChest = { dungeonId, chestId, onComplete ->
                        if (isGridDungeonCombatActive) {
                            onComplete(null)
                        } else {
                            viewModel.openDungeonSupplyChest(
                                dungeonId = dungeonId,
                                chestId = chestId,
                                onComplete = onComplete,
                            )
                        }
                    },
                    onPurchaseOffer = viewModel::purchaseGridDungeonShopOffer,
                    onSaveExploration = { explored, solved, weeklyCleared, unlockedWeekly, triggeredBosses, checkpoint, clearCheckpoint ->
                        if (!isGridDungeonCombatActive) {
                            viewModel.saveGridDungeonExploration(
                                exploredRoomIds = explored,
                                solvedPuzzleIds = solved,
                                weeklyClearedRoomIds = weeklyCleared,
                                unlockedWeeklyItemIds = unlockedWeekly,
                                triggeredBossRoomIds = triggeredBosses,
                                checkpointFloorCoord = checkpoint,
                                clearCheckpoint = clearCheckpoint,
                            )
                        }
                    },
                    onDiscoverSecretRoom = { secretRoomId, onComplete ->
                        viewModel.discoverGridDungeonSecret(secretRoomId, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onTriggerScannerPing = { floorIndex, onComplete ->
                        viewModel.triggerGridScannerPing(floorIndex, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onRechargeScanner = { floorIndex, roomId, onComplete ->
                        viewModel.rechargeGridScannerAtCheckpoint(floorIndex, roomId, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onAscendGridFloor = { fromFloor, toFloor, onComplete ->
                        viewModel.ascendGridDungeonFloor(fromFloor, toFloor, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onActivateCheckpoint = { roomId, onComplete ->
                        viewModel.activateGridDungeonCheckpoint(roomId, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onFastTravelCheckpoint = { fromFloor, targetRoomId, onResult ->
                        viewModel.fastTravelGridDungeonCheckpoint(fromFloor, targetRoomId, onResult, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onCompleteCheckpointRecovery = { roomId, squadMaxHp, onComplete ->
                        viewModel.completeGridDungeonCheckpointRecovery(roomId, squadMaxHp, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onDiscoverCrossFloorConnection = { connectionId, onComplete ->
                        viewModel.discoverGridDungeonCrossFloorConnection(connectionId, onComplete, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onTraverseCrossFloorConnection = { fromFloor, connectionId, onResult ->
                        viewModel.traverseGridDungeonCrossFloorConnection(fromFloor, connectionId, onResult, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onRecordRoomEnvironmentChange = { roomId, kind, objectId ->
                        viewModel.recordGridDungeonRoomEnvironmentChange(roomId, kind, objectId, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onExecuteEnvInteraction = { objectId, methodId, squadMaxHp, onResult ->
                        viewModel.executeGridDungeonEnvInteraction(objectId, methodId, squadMaxHp, onResult, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onSubmitOptionalPuzzleStep = { puzzleId, stepIndex, squadMaxHp, onResult ->
                        viewModel.submitGridDungeonOptionalPuzzleStep(puzzleId, stepIndex, squadMaxHp, onResult, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onSubmitCipherCode = { consoleId, enteredDigits, squadMaxHp, onResult ->
                        viewModel.submitGridDungeonCipherCode(consoleId, enteredDigits, squadMaxHp, onResult, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onPlaceWeaponPedestal = { pedestalId, onResult ->
                        viewModel.placeGridDungeonWeaponPedestal(pedestalId, onResult, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onClaimZeoCrystalAura = { onResult ->
                        viewModel.claimGridDungeonZeoCrystalAura(onResult, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onClaimZeoSanctumChest = { onResult ->
                        viewModel.claimGridDungeonZeoSanctumChest(onResult, isCombatLocked = isGridDungeonCombatActive)
                    },
                    onEquipWeapon = viewModel::equipMachineWeapon,
                    onSelectPassive = viewModel::selectMachineWeaponPassive,
                    onSelectChallengeWeaponPerks = viewModel::selectChallengeWeaponPerks,
                    onReturnToBattle = { isDungeonMapOverlayInBattle = false },
                    onExitDungeon = {
                        isDungeonMapOverlayInBattle = false
                        combatViewModel.exitBattle()
                        activeGridDungeonExploreId = null
                        activeGridDungeonRunTools = emptyList()
                        activeGridDungeonTriggeredBossIds = emptyList()
                        activeGridDungeonChallengeMode = false
                        activeGridDungeonChallengeMods = emptyList()
                    },
                )
            }
        }

        deployTransitionTitle?.let { missionTitle ->
            MorphinLoadingScreen(
                statusText = "TELEPORTING TO BATTLE ZONE...",
                subtitleText = missionTitle,
                initialSlideIndex = deploySlideCounter,
                onSkip = { deployTransitionTitle = null },
            )
        }

        if (showAdvisorSheet) {
            (dashboardState as? UiState.Success)?.data?.let { data ->
                TacticalAdvisorSheet(
                    data = data,
                    selectedTowerId = selectedTowerId,
                    selectedModifiers = selectedTowerModifiers,
                    advisorViewModel = advisorViewModel,
                    onDismiss = { showAdvisorSheet = false },
                )
            }
        }
        }

        activeCutscene?.let { prompt ->
            com.example.ui.components.ComicCutsceneOverlay(
                scene = prompt.scene,
                confirmLabel = prompt.confirmLabel,
                onFinish = prompt.onConfirm,
                onSkip = prompt.onConfirm,
            )
        }

        // Single Unified 4-Level Living Graphic Novel Presentation Host
        com.example.ui.presentation.LivingGraphicNovelHost(
            director = viewModel.presentationDirector,
        )

        // Global centered, semi-transparent, non-obstructive Reward Collection overlay
        // Coordinated with LivingGraphicNovelHost & active battle results so overlays never collide.
        com.example.ui.components.GlobalRewardNotificationOverlay(
            event = if (presentationState.isBlockingOverlayActive || hasActiveBattleResult) null else activeRewardToast,
        )

        // Persistent (non-toast) offline save backup recovery / reconciliation warning notices
        if (hasEnteredCommandHub) {
            val backupNotice = activeBackupRecoveryNotice
            val saveWarning = activeSaveWarning
            if (backupNotice != null || saveWarning != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    if (backupNotice != null) {
                        BackupRecoveryNoticeCard(
                            notice = backupNotice,
                            onDismiss = viewModel::dismissBackupRecoveryNotice,
                        )
                    } else if (saveWarning != null) {
                        SaveWarningNoticeCard(
                            warningMessage = saveWarning,
                            onRetry = viewModel::retryPendingReconciliation,
                            onDismiss = viewModel::dismissSaveWarning,
                        )
                    }
                }
            }
        }

        val activeTutorial by viewModel.activeTutorial.collectAsStateWithLifecycle()
        activeTutorial?.let { tutorial ->
            com.example.ui.components.Alpha5TutorialOverlay(
                tutorial = tutorial,
                onDismiss = viewModel::dismissTutorial,
                onComplete = { tutId ->
                    viewModel.completeTutorial(tutId)
                },
            )
        }

        if (showSettingsModal) {
            val loadedData = (dashboardState as? UiState.Success)?.data
            val effectiveProfile = loadedData?.profile ?: fallbackSettings.toProfile()
            val offlineSaveTransferState by viewModel.offlineSaveTransferState.collectAsStateWithLifecycle()
            val transferController = com.example.ui.components.rememberViewModelOfflineSaveController(
                viewModel = viewModel,
                isOfflineMode = isOfflineMode,
                transferState = offlineSaveTransferState,
            )
            com.example.ui.components.SettingsModal(
                profile = effectiveProfile,
                isOfflineMode = isOfflineMode,
                isPreLogin = loadedData == null,
                onUpdateSettings = { brightness, screenShake, masterVol, musicVol, sfxVol, muted, haptics, reducedFlashes, notifications, fontSizeScale, textFontFamily ->
                    if (loadedData != null) {
                        viewModel.updateUserSettings(
                            brightness = brightness,
                            screenShake = screenShake,
                            masterVolume = masterVol,
                            musicVolume = musicVol,
                            sfxVolume = sfxVol,
                            muted = muted,
                            haptics = haptics,
                            reducedFlashes = reducedFlashes,
                            notifications = notifications,
                            fontSizeScale = fontSizeScale,
                            textFontFamily = textFontFamily,
                        )
                    } else {
                        onUpdateFallbackSettings(
                            brightness,
                            screenShake,
                            masterVol,
                            musicVol,
                            sfxVol,
                            muted,
                            haptics,
                            reducedFlashes,
                            notifications,
                            fontSizeScale,
                            textFontFamily,
                        )
                    }
                },
                onOpenTutorialHelp = {
                    showSettingsModal = false
                    returnToSettingsFromHelp = true
                    showTutorialHelpCenter = true
                },
                onSignOut = { signOut(credentialManager, scope); showSettingsModal = false },
                onSignIn = { onRequestSignIn(); showSettingsModal = false },
                onClose = { showSettingsModal = false },
                offlineSaveTransferState = transferController.state,
                onRequestExportOfflineSave = transferController::requestExport,
                onRequestImportOfflineSave = transferController::requestImport,
                onRequestPreImportBackup = transferController::requestPreImportBackup,
                onConfirmOfflineSaveImport = transferController::confirmImport,
                onCancelOfflineSaveImport = transferController::cancelImport,
                onDismissOfflineSaveStatus = transferController::dismissStatus,
            )
        }

        if (showTutorialHelpCenter) {
            val completedIds = (dashboardState as? UiState.Success)?.data?.profile?.completedTutorialIds.orEmpty()
            com.example.ui.components.Alpha5TutorialHelpScreen(
                completedTutorialIds = completedIds,
                onReplayTutorial = { tutorial ->
                    showTutorialHelpCenter = false
                    returnToSettingsFromHelp = false
                    if (hasEnteredCommandHub) {
                        viewModel.showTutorial(tutorial)
                    } else {
                        showSettingsModal = true
                    }
                },
                onClose = {
                    showTutorialHelpCenter = false
                    if (returnToSettingsFromHelp) {
                        returnToSettingsFromHelp = false
                        showSettingsModal = true
                    }
                },
            )
        }
      }
    }
}

private data class ActiveCutscenePrompt(
    val scene: com.example.model.ComicSceneDef,
    val confirmLabel: String,
    val onConfirm: () -> Unit,
)
