package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveExpeditionDeployment
import com.example.model.BattleTowerId
import com.example.model.ExpeditionCatalog
import com.example.model.ExpeditionCompletionReport
import com.example.model.ExpeditionDef
import com.example.model.ExpeditionDifficulty
import com.example.model.ExpeditionEngine
import com.example.model.ExpeditionPassCatalog
import com.example.model.ExpeditionPassLevelDef
import com.example.model.ExpeditionShopCatalog
import com.example.model.ExpeditionShopCategory
import com.example.model.ExpeditionShopListingDef
import com.example.model.GameCatalog
import com.example.model.ZordPartnershipCatalog
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.ExpeditionPixelSceneCanvas
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.components.ZordPixelPortraitThumbnail
import com.example.ui.state.ExpeditionHubUiTempState
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.delay

/**
 * Primary Expedition Hub Screen replacing the default Clans/Towers tab while preserving
 * Battle Towers & Leaderboards inside the dedicated TOWERS sub-tab.
 *
 * Sub-tabs:
 * 0 - EXPEDITIONS (Turbo Season + Standard + Hidden Prestige, 5 Difficulties, simultaneous offline timers)
 * 1 - PASS 500 (Free 500-Level Expedition Pass + Milestone XP + Claim All + Prestige Loop)
 * 2 - SHOP (Permanent Expedition Credit Shop: Turbo Zords, Turbo Ranger Gems, Lv.500 Blue Centurion & Robo Racer)
 * 3 - TOWERS (Preserved BattleTowerScreen & Leaderboards)
 */
@Composable
fun ExpeditionHubScreen(
    data: GameDashboardData,
    lastExpeditionReport: ExpeditionCompletionReport?,
    onDismissExpeditionReport: () -> Unit,
    onDeployExpedition: (expeditionId: String, difficulty: ExpeditionDifficulty, rangerId: String, zordId: String?) -> Unit,
    onClaimExpedition: (expeditionId: String) -> Unit,
    onClaimAllCompletedExpeditions: () -> Unit = {},
    onRecallExpedition: (expeditionId: String) -> Unit,
    onClaimPassLevel: (Int) -> Unit,
    onClaimPassPrestige: () -> Unit,
    onClaimAllPassRewards: () -> Unit,
    onPurchaseShopItem: (String) -> Unit,
    // Preserved Battle Tower callbacks
    selectedTowerId: BattleTowerId,
    selectedModifierIds: List<String>,
    onSelectTower: (BattleTowerId) -> Unit,
    onToggleModifier: (String) -> Unit,
    onLaunchTower: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenAdvisor: () -> Unit,
    requestedTab: Int? = null,
    onRequestedTabConsumed: () -> Unit = {},
    sessionState: ExpeditionHubUiTempState? = null,
    onUpdateSession: ((ExpeditionHubUiTempState) -> ExpeditionHubUiTempState) -> Unit = {},
) {
    var localSelectedTab by rememberSaveable { mutableIntStateOf(requestedTab?.coerceIn(0, 2) ?: 0) }
    val selectedTab = sessionState?.selectedTab?.coerceIn(0, 2) ?: localSelectedTab
    fun setSelectedTab(newTab: Int) {
        val clamped = newTab.coerceIn(0, 2)
        localSelectedTab = clamped
        onUpdateSession { it.copy(selectedTab = clamped) }
    }
    var deployTargetExpedition by remember { mutableStateOf<ExpeditionDef?>(null) }
    var showPassBrowserDialog by remember { mutableStateOf(false) }

    LaunchedEffect(requestedTab) {
        if (requestedTab != null) {
            setSelectedTab(requestedTab)
            onRequestedTabConsumed()
        }
    }

    val passSnapshot = remember(data.profile.expeditionPassXp, data.profile.claimedExpeditionPassLevels, data.profile.expeditionStats) {
        ExpeditionPassCatalog.computeSnapshot(data.profile)
    }
    val activeDeployments = remember(data.profile.activeExpeditions) {
        ExpeditionEngine.activeDeployments(data.profile)
    }

    // Wall-clock 1-second ticker so offline timers always reflect exact elapsed time
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("expedition_hub_screen"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Hub Telemetry Header
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, BorderSteel),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Filled.Explore, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Column {
                            Text(
                                text = "EXPEDITION HUB • TURBO",
                                style = MaterialTheme.typography.labelLarge,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Active: ${activeDeployments.size} • Pass Lv.${passSnapshot.currentLevel}/${ExpeditionPassCatalog.MAX_LEVEL}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }

                    Surface(
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.75f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("expedition_gems_balance"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            CanonicalResourceIcon(kind = CanonicalResourceKind.EXPEDITION_GEMS, size = 15.dp)
                            Text(
                                text = "${data.profile.expeditionGems}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberCyan,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CommandDeck,
                contentColor = MorphinGold,
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { setSelectedTab(0) },
                    text = {
                        val badge = if (passSnapshot.totalClaimableCount > 0) " (${passSnapshot.totalClaimableCount})" else ""
                        Text("MISSIONS$badge", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp)
                    },
                    modifier = Modifier.testTag("exp_tab_missions"),
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { setSelectedTab(1) },
                    text = { Text("SHOP", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp) },
                    modifier = Modifier.testTag("exp_tab_shop"),
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { setSelectedTab(2) },
                    text = { Text("TOWERS", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp) },
                    modifier = Modifier.testTag("exp_tab_towers"),
                )
            }

            when (selectedTab) {
                0 -> ExpeditionsMissionsTab(
                    data = data,
                    passSnapshot = passSnapshot,
                    nowMs = nowMs,
                    onRequestDeploy = { deployTargetExpedition = it },
                    onClaimExpedition = onClaimExpedition,
                    onClaimAllCompletedExpeditions = onClaimAllCompletedExpeditions,
                    onRecallExpedition = onRecallExpedition,
                    onClaimPassLevel = onClaimPassLevel,
                    onClaimPassPrestige = onClaimPassPrestige,
                    onClaimAllPassRewards = onClaimAllPassRewards,
                    onOpenPassBrowser = { showPassBrowserDialog = true },
                )
                1 -> ExpeditionShopTab(
                    data = data,
                    onPurchase = onPurchaseShopItem,
                )
                else -> BattleTowerScreen(
                    data = data,
                    selectedTowerId = selectedTowerId,
                    selectedModifierIds = selectedModifierIds,
                    onSelectTower = onSelectTower,
                    onToggleModifier = onToggleModifier,
                    onLaunchTower = onLaunchTower,
                    onOpenLeaderboard = onOpenLeaderboard,
                    onOpenAdvisor = onOpenAdvisor,
                )
            }
        }

        if (showPassBrowserDialog) {
            ExpeditionPassBrowserDialog(
                data = data,
                snapshot = passSnapshot,
                onClaimLevel = onClaimPassLevel,
                onClaimPrestige = onClaimPassPrestige,
                onClaimAll = onClaimAllPassRewards,
                onDismiss = { showPassBrowserDialog = false },
            )
        }

        deployTargetExpedition?.let { expedition ->
            ExpeditionDeployDialog(
                expedition = expedition,
                data = data,
                onDismiss = { deployTargetExpedition = null },
                onConfirmDeploy = { diff, rangerId, zordId ->
                    onDeployExpedition(expedition.id, diff, rangerId, zordId)
                    deployTargetExpedition = null
                },
            )
        }

        lastExpeditionReport?.let { report ->
            ExpeditionCompletionReportDialog(
                report = report,
                onDismiss = onDismissExpeditionReport,
            )
        }
    }
}

@Composable
private fun ExpeditionsMissionsTab(
    data: GameDashboardData,
    passSnapshot: com.example.model.ExpeditionPassSnapshot,
    nowMs: Long,
    onRequestDeploy: (ExpeditionDef) -> Unit,
    onClaimExpedition: (String) -> Unit,
    onClaimAllCompletedExpeditions: () -> Unit,
    onRecallExpedition: (String) -> Unit,
    onClaimPassLevel: (Int) -> Unit,
    onClaimPassPrestige: () -> Unit,
    onClaimAllPassRewards: () -> Unit,
    onOpenPassBrowser: () -> Unit,
) {
    val expeditions = remember(data.profile.expeditionPassXp) {
        ExpeditionCatalog.visibleExpeditions(data.profile)
    }
    val readyExpeditionCount = remember(data.profile.activeExpeditions, nowMs) {
        ExpeditionEngine.activeDeployments(data.profile).count { it.isReady(nowMs) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("expeditions_missions_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (readyExpeditionCount > 0) {
            item(key = "claim_all_expeditions_bar") {
                Button(
                    onClick = onClaimAllCompletedExpeditions,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MorphinGold,
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("claim_all_expeditions_button"),
                ) {
                    Text(
                        text = "CLAIM ALL READY EXPEDITIONS ($readyExpeditionCount)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }

        // Condensed Expedition Pass Progression Card (Following other passes standards)
        item(key = "condensed_expedition_pass") {
            CondensedExpeditionPassCard(
                snapshot = passSnapshot,
                onClaimAll = onClaimAllPassRewards,
                onOpenPassBrowser = onOpenPassBrowser,
            )
        }

        // Turbo Expedition Season Banner
        item(key = "turbo_season_banner") {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(
                    width = 1.4.dp,
                    brush = Brush.horizontalGradient(listOf(RangerCrimson, MorphinGold, CyberCyan)),
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "POWER RANGERS TURBO • FEATURED EXPEDITION SEASON",
                        style = MaterialTheme.typography.labelLarge,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Deploy any unlocked Ranger & optional Zord simultaneously across multiple expeditions. First completion of each Turbo Expedition guarantees that Turbo Ranger and permanently unlocks their Ranger Gems in the Expedition Shop!",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Text(
                        text = "No featured-Ranger restrictions — pair any Ranger with their designated partner Zord for an Expedition Partnership Passive boost.",
                        style = MaterialTheme.typography.labelSmall,
                        color = DragonEmerald,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        items(expeditions, key = { it.id }) { exp ->
            val deployment = ExpeditionEngine.activeDeploymentFor(data.profile, exp.id)
            val unlocked = ExpeditionCatalog.isExpeditionUnlocked(exp, data.profile)
            val challenge = ExpeditionCatalog.challengeFor(exp.unlockChallengeId)
            val completedCount = data.profile.completedExpeditionCounts[exp.id] ?: 0L

            ExpeditionMissionCard(
                expedition = exp,
                data = data,
                deployment = deployment,
                isUnlocked = unlocked,
                challengeProgress = challenge?.let { "${it.title}: ${it.progressText(data.profile)}" },
                challengeDescription = challenge?.description,
                completedCount = completedCount,
                nowMs = nowMs,
                onDeployClick = { onRequestDeploy(exp) },
                onClaimClick = { onClaimExpedition(exp.id) },
                onRecallClick = { onRecallExpedition(exp.id) },
            )
        }
    }
}

@Composable
private fun ExpeditionMissionCard(
    expedition: ExpeditionDef,
    data: GameDashboardData,
    deployment: ActiveExpeditionDeployment?,
    isUnlocked: Boolean,
    challengeProgress: String?,
    challengeDescription: String?,
    completedCount: Long,
    nowMs: Long,
    onDeployClick: () -> Unit,
    onClaimClick: () -> Unit,
    onRecallClick: () -> Unit,
) {
    var previewDiff by remember(expedition.id) { mutableStateOf(ExpeditionDifficulty.STANDARD) }
    val activeDiff = deployment?.let { ExpeditionDifficulty.fromKey(it.difficultyKey) } ?: previewDiff
    val partnership = remember(deployment?.rangerId, deployment?.zordId) {
        if (deployment != null) {
            ZordPartnershipCatalog.evaluateExpeditionPartnership(deployment.rangerId, deployment.zordId.ifBlank { null })
        } else {
            null
        }
    }
    val remainingMs = deployment?.remainingMs(nowMs) ?: 0L
    val isReady = deployment?.isReady(nowMs) == true
    val progress = deployment?.progressFraction(nowMs) ?: 0f
    val guaranteedRangerName = remember(expedition.guaranteedFirstClearRangerId) {
        expedition.guaranteedFirstClearRangerId?.let { GameCatalog.getRanger(it)?.name }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = if (isReady) 2.dp else 1.2.dp,
            color = when {
                isReady -> SuccessGreen
                deployment != null -> CyberCyan
                !isUnlocked -> BorderSteel
                else -> expedition.accentColor.copy(alpha = 0.78f)
            },
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("expedition_card_${expedition.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top Title + Season / Completion Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, expedition.accentColor),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = expedition.seasonTag,
                                fontSize = 9.sp,
                                color = expedition.accentColor,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        if (completedCount > 0L) {
                            Text(
                                text = "CLEARED ×$completedCount",
                                fontSize = 9.5.sp,
                                color = SuccessGreen,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        } else if (guaranteedRangerName != null) {
                            Text(
                                text = "1ST CLEAR: $guaranteedRangerName",
                                fontSize = 9.5.sp,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = expedition.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = expedition.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }

            // Animated Retro Pixel-Art Expedition Scene
            ExpeditionPixelSceneCanvas(
                expeditionId = expedition.id,
                biome = expedition.biome,
                featuredRangerId = expedition.featuredRangerId,
                deployedRangerId = deployment?.rangerId,
                deployedZordId = deployment?.zordId?.ifBlank { null },
                deployedRangerSuitId = deployment?.rangerId?.let { data.profile.equippedSuits[it] },
                partnershipActive = partnership?.isActive == true,
                isReadyToClaim = isReady,
            )

            if (deployment != null) {
                val deployedRangerName = GameCatalog.getRanger(deployment.rangerId)?.name ?: deployment.rangerId
                val deployedZordName = deployment.zordId.takeIf { it.isNotBlank() }?.let { GameCatalog.getZord(it)?.name }

                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, if (isReady) SuccessGreen else activeDiff.accentColor.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${activeDiff.label.uppercase()} • $deployedRangerName" +
                                    (deployedZordName?.let { " + $it" } ?: ""),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = null,
                                    tint = if (isReady) SuccessGreen else CyberCyan,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (isReady) "READY" else ExpeditionEngine.formatCountdown(remainingMs),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isReady) SuccessGreen else CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }

                        if (partnership?.isActive == true) {
                            Text(
                                text = "★ ${partnership.statusLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            color = if (isReady) SuccessGreen else CyberCyan,
                            trackColor = ObsidianVoid,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                    }
                }

                if (isReady) {
                    Button(
                        onClick = onClaimClick,
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("claim_expedition_${expedition.id}"),
                    ) {
                        Icon(Icons.Filled.Redeem, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CLAIM EXPEDITION REWARDS", fontWeight = FontWeight.ExtraBold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onRecallClick,
                        border = BorderStroke(1.dp, RangerCrimson.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("recall_expedition_${expedition.id}"),
                    ) {
                        Text("RECALL SQUAD (CANCEL)", color = RangerCrimson, fontWeight = FontWeight.Bold)
                    }
                }
            } else if (!isUnlocked) {
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = MorphinGold, modifier = Modifier.size(18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = challengeProgress ?: "Locked Expedition Challenge",
                                style = MaterialTheme.typography.labelMedium,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            if (challengeDescription != null) {
                                Text(
                                    text = challengeDescription,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }
            } else {
                // Idle Unlocked: Quick Difficulty Preview Strip + Rewards Preview + Deploy CTA
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ExpeditionDifficulty.entries.forEach { diff ->
                        val selected = diff == previewDiff
                        FilterChip(
                            selected = selected,
                            onClick = { previewDiff = diff },
                            label = {
                                Text(
                                    text = "${diff.shortLabel} (${ExpeditionEngine.formatCountdown(diff.durationSeconds * 1000L)})",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = diff.accentColor,
                                selectedLabelColor = ObsidianVoid,
                                containerColor = CommandDeck,
                                labelColor = TextSecondary,
                            ),
                        )
                    }
                }

                val estGems = (expedition.baseExpeditionGems * previewDiff.rewardMultiplier).toInt()
                val estCoins = (expedition.basePowerCoins * previewDiff.rewardMultiplier).toInt()
                val estXp = (expedition.basePassXp * previewDiff.passXpMultiplier).toInt()
                Text(
                    text = "Base Rewards (${previewDiff.label}): ~$estGems Exp Gems • ~$estCoins Coins • +$estXp Pass XP • ${expedition.crystalColor.label} Crystals (scales up to 1.55× at S-Rank)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                )

                Button(
                    onClick = onDeployClick,
                    colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("deploy_expedition_${expedition.id}"),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CONFIGURE & DEPLOY", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun ExpeditionDeployDialog(
    expedition: ExpeditionDef,
    data: GameDashboardData,
    onDismiss: () -> Unit,
    onConfirmDeploy: (difficulty: ExpeditionDifficulty, rangerId: String, zordId: String?) -> Unit,
) {
    val busyRangers = remember(data.profile.activeExpeditions) { ExpeditionEngine.busyRangerIds(data.profile) }
    val busyZords = remember(data.profile.activeExpeditions) { ExpeditionEngine.busyZordIds(data.profile) }
    val availableRangers = remember(data.rangers, busyRangers) {
        GameCatalog.rangers.mapNotNull { def ->
            val owned = data.rangers.find { it.rangerId == def.id && it.unlocked }
            if (owned != null && def.id !in busyRangers) def to owned else null
        }.sortedByDescending { (def, owned) -> GameCatalog.computeRangerPower(def, owned) }
    }
    val availableZords = remember(data.zords, busyZords) {
        GameCatalog.zords.mapNotNull { def ->
            val owned = data.zords.find { it.zordId == def.id && it.unlocked }
            if (owned != null && def.id !in busyZords) def to owned else null
        }.sortedByDescending { (def, owned) -> GameCatalog.computeZordPower(def, owned) }
    }

    var selectedDiff by remember { mutableStateOf(ExpeditionDifficulty.STANDARD) }
    var selectedRangerId by remember(availableRangers) { mutableStateOf(availableRangers.firstOrNull()?.first?.id.orEmpty()) }
    var selectedZordId by remember { mutableStateOf<String?>(null) }

    val preview = remember(expedition.id, selectedDiff, selectedRangerId, selectedZordId, data.rangers, data.zords, data.profile) {
        if (selectedRangerId.isBlank()) null
        else ExpeditionEngine.evaluateDeployment(
            expedition = expedition,
            difficulty = selectedDiff,
            rangerId = selectedRangerId,
            zordId = selectedZordId,
            ownedRangers = data.rangers,
            ownedZords = data.zords,
            profile = data.profile,
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommandDeck,
        title = {
            Column {
                Text(
                    text = "DEPLOY: ${expedition.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Assign any available Ranger (no featured restriction) + optional Zord",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // 1. Difficulty Tier Selector (5 Tiers)
                Text("1. DIFFICULTY TIER", style = MaterialTheme.typography.labelSmall, color = CyberCyan, fontWeight = FontWeight.ExtraBold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ExpeditionDifficulty.entries.forEach { diff ->
                        FilterChip(
                            selected = selectedDiff == diff,
                            onClick = { selectedDiff = diff },
                            label = {
                                Text(
                                    text = "${diff.label} (${ExpeditionEngine.formatCountdown(diff.durationSeconds * 1000L)})",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = diff.accentColor,
                                selectedLabelColor = ObsidianVoid,
                                containerColor = SteelSurface,
                                labelColor = TextPrimary,
                            ),
                            modifier = Modifier.testTag("deploy_diff_${diff.key}"),
                        )
                    }
                }

                // 2. Ranger Selector
                Text(
                    text = "2. ASSISTING RANGER (${availableRangers.size} AVAILABLE)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (availableRangers.isEmpty()) {
                    Text(
                        text = "All unlocked Rangers are currently deployed on other expeditions!",
                        style = MaterialTheme.typography.bodySmall,
                        color = RangerCrimson,
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        availableRangers.forEach { (def, owned) ->
                            val isSelected = def.id == selectedRangerId
                            val pwr = GameCatalog.computeRangerPower(def, owned)
                            Surface(
                                onClick = { selectedRangerId = def.id },
                                color = if (isSelected) SteelElevated else SteelSurface,
                                border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) MorphinGold else BorderSteel),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .width(106.dp)
                                    .testTag("deploy_ranger_${def.id}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    RangerPortraitThumbnail(
                                        rangerId = def.id,
                                        rangerName = def.name,
                                        accentColor = def.color,
                                        size = 42.dp,
                                        suitFormId = data.profile.equippedSuits[def.id],
                                    )
                                    Text(
                                        text = def.name,
                                        fontSize = 10.sp,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "PWR $pwr",
                                        fontSize = 9.5.sp,
                                        color = MorphinGold,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Optional Zord Selector
                Text(
                    text = "3. OPTIONAL ZORD SUPPORT (${availableZords.size} AVAILABLE)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.ExtraBold,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = selectedZordId == null,
                        onClick = { selectedZordId = null },
                        label = { Text("No Zord", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    )
                    availableZords.forEach { (zDef, zOwned) ->
                        val partnerMatch = ZordPartnershipCatalog.partnershipForZord(zDef.id)?.designatedRangerId == selectedRangerId
                        val selected = selectedZordId == zDef.id
                        FilterChip(
                            selected = selected,
                            onClick = { selectedZordId = zDef.id },
                            label = {
                                Text(
                                    text = (if (partnerMatch) "★ " else "") + "${zDef.name} (Rk.${zOwned.level})",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (partnerMatch) MorphinGold else CyberCyan,
                                selectedLabelColor = ObsidianVoid,
                                containerColor = SteelSurface,
                                labelColor = if (partnerMatch) MorphinGold else TextPrimary,
                            ),
                            modifier = Modifier.testTag("deploy_zord_${zDef.id}"),
                        )
                    }
                }

                // 4. Live Projected Grade, Partnership & Rewards Preview
                if (preview != null) {
                    Surface(
                        color = ObsidianVoid,
                        border = BorderStroke(
                            width = 1.4.dp,
                            color = if (preview.partnership.isActive) MorphinGold else preview.projectedGrade.accentColor,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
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
                                    text = "PROJECTED GRADE: ${preview.projectedGrade.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = preview.projectedGrade.accentColor,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "PWR ${preview.totalEffectivePower} / ${preview.targetPower}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = preview.partnership.statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (preview.partnership.isActive) MorphinGold else TextSecondary,
                                fontWeight = if (preview.partnership.isActive) FontWeight.ExtraBold else FontWeight.Normal,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ExpeditionRewardChip(kind = CanonicalResourceKind.EXPEDITION_GEMS, text = "+${preview.expeditionGems}")
                                ExpeditionRewardChip(kind = CanonicalResourceKind.POWER_COINS, text = "+${preview.powerCoins}")
                                ExpeditionRewardChip(kind = CanonicalResourceKind.MORPHIN_CRYSTALS, text = "+${preview.morphinCrystals}")
                                ExpeditionRewardChip(kind = CanonicalResourceKind.UPGRADE_CORES, text = "+${preview.upgradeCores}")
                                ExpeditionRewardChip(kind = CanonicalResourceKind.COLOR_CRYSTAL, text = "+${preview.colorCrystalAmount} ${preview.colorCrystalColor.label}")
                                if (preview.materialX > 0) {
                                    ExpeditionRewardChip(kind = CanonicalResourceKind.ZORD_MAT_X, text = "+${preview.materialX} Mat X")
                                }
                                ExpeditionRewardChip(kind = CanonicalResourceKind.PASS_XP, text = "+${preview.passXp} XP")
                            }
                            preview.guaranteesRangerUnlockId?.let { unlockId ->
                                val rName = GameCatalog.getRanger(unlockId)?.name ?: unlockId
                                Text(
                                    text = "★ FIRST CLEAR GUARANTEE: Unlocks $rName + permanent Expedition Shop Gems!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmDeploy(selectedDiff, selectedRangerId, selectedZordId) },
                enabled = selectedRangerId.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_deploy_expedition"),
            ) {
                Text("LAUNCH EXPEDITION", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = TextSecondary)
            }
        },
    )
}

@Composable
private fun ExpeditionCompletionReportDialog(
    report: ExpeditionCompletionReport,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommandDeck,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.Stars, contentDescription = null, tint = report.grade.accentColor, modifier = Modifier.size(24.dp))
                Column {
                    Text(
                        text = "${report.grade.label.uppercase()} • MISSION COMPLETE",
                        style = MaterialTheme.typography.titleMedium,
                        color = report.grade.accentColor,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "${report.expeditionTitle} (${report.difficulty.label})",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (report.partnershipActivated && report.partnershipName != null) {
                    Text(
                        text = "★ PARTNERSHIP PASSIVE TRIGGERED: ${report.partnershipName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ExpeditionRewardChip(kind = CanonicalResourceKind.EXPEDITION_GEMS, text = "+${report.expeditionGemsEarned}")
                    ExpeditionRewardChip(kind = CanonicalResourceKind.POWER_COINS, text = "+${report.powerCoinsEarned}")
                    ExpeditionRewardChip(kind = CanonicalResourceKind.MORPHIN_CRYSTALS, text = "+${report.morphinCrystalsEarned}")
                    ExpeditionRewardChip(kind = CanonicalResourceKind.UPGRADE_CORES, text = "+${report.upgradeCoresEarned}")
                    if (report.materialXEarned > 0) {
                        ExpeditionRewardChip(kind = CanonicalResourceKind.ZORD_MAT_X, text = "+${report.materialXEarned} Mat X")
                    }
                    ExpeditionRewardChip(kind = CanonicalResourceKind.COLOR_CRYSTAL, text = "+${report.colorCrystalAmount} ${report.colorCrystalColor.label}")
                    ExpeditionRewardChip(kind = CanonicalResourceKind.PASS_XP, text = "+${report.passXpEarned} XP")
                }
                Text(
                    text = "Pass Progression: Lv.${report.previousPassLevel} → Lv.${report.newPassLevel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DragonEmerald,
                    fontWeight = FontWeight.Bold,
                )
                report.unlockedRangerId?.let { rId ->
                    val rName = GameCatalog.getRanger(rId)?.name ?: rId
                    Surface(
                        color = ObsidianVoid,
                        border = BorderStroke(1.2.dp, MorphinGold),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "★ NEW RANGER RECRUITED: $rName! Permanent Ranger Gems unlocked in Expedition Shop.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("dismiss_expedition_report"),
            ) {
                Text("COLLECT & CONTINUE", fontWeight = FontWeight.ExtraBold)
            }
        },
    )
}

@Composable
private fun CondensedExpeditionPassCard(
    snapshot: com.example.model.ExpeditionPassSnapshot,
    onClaimAll: () -> Unit,
    onOpenPassBrowser: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.4.dp, MorphinGold),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("condensed_expedition_pass_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FREE 500-LEVEL EXPEDITION PASS",
                        style = MaterialTheme.typography.titleSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Level ${snapshot.currentLevel} / ${ExpeditionPassCatalog.MAX_LEVEL} • ${snapshot.totalClaimableCount} Rewards Claimable",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (snapshot.totalClaimableCount > 0) SuccessGreen else CyberCyan,
                        fontWeight = FontWeight.Bold,
                    )
                }
                OutlinedButton(
                    onClick = onOpenPassBrowser,
                    border = BorderStroke(1.dp, MorphinGold),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = ObsidianVoid, contentColor = MorphinGold),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("BROWSE PASS 500", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            LinearProgressIndicator(
                progress = { snapshot.progressFraction },
                color = MorphinGold,
                trackColor = ObsidianVoid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Next Tier: ${snapshot.xpIntoCurrentLevel} / ${snapshot.xpNeededForNextLevel} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
                if (snapshot.totalClaimableCount > 0) {
                    Button(
                        onClick = onClaimAll,
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("CLAIM ALL (${snapshot.totalClaimableCount})", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpeditionPassBrowserDialog(
    data: GameDashboardData,
    snapshot: com.example.model.ExpeditionPassSnapshot,
    onClaimLevel: (Int) -> Unit,
    onClaimPrestige: () -> Unit,
    onClaimAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommandDeck,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "FREE PASS 500 BROWSER",
                    style = MaterialTheme.typography.titleMedium,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
                TextButton(onClick = onDismiss) {
                    Text("CLOSE", color = TextSecondary, fontWeight = FontWeight.Bold)
                }
            }
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
            ) {
                ExpeditionPassTabContent(
                    data = data,
                    snapshot = snapshot,
                    onClaimLevel = onClaimLevel,
                    onClaimPrestige = onClaimPrestige,
                    onClaimAll = onClaimAll,
                )
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun ExpeditionPassTabContent(
    data: GameDashboardData,
    snapshot: com.example.model.ExpeditionPassSnapshot,
    onClaimLevel: (Int) -> Unit,
    onClaimPrestige: () -> Unit,
    onClaimAll: () -> Unit,
) {
    // 10 clean 50-level range buckets (1-50 ... 451-500) so scrolling all 500 levels is fast
    var selectedBucket by rememberSaveable {
        mutableIntStateOf(((snapshot.currentLevel.coerceAtLeast(1) - 1) / 50).coerceIn(0, 9))
    }
    var claimableOnly by rememberSaveable { mutableStateOf(false) }

    val claimedSet = remember(data.profile.claimedExpeditionPassLevels) {
        data.profile.claimedExpeditionPassLevels.toSet()
    }
    val visibleLevels = remember(selectedBucket, claimableOnly, snapshot.currentLevel, claimedSet) {
        if (claimableOnly) {
            ExpeditionPassCatalog.allLevels.filter { lvl ->
                lvl.level <= snapshot.currentLevel && ExpeditionPassCatalog.levelClaimKey(lvl.level) !in claimedSet
            }
        } else {
            val start = selectedBucket * 50 + 1
            val end = (start + 49).coerceAtMost(ExpeditionPassCatalog.MAX_LEVEL)
            ExpeditionPassCatalog.allLevels.subList(start - 1, end)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("expedition_pass_500_list"),
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Free 500-Level Pass Summary & Claim All
        item(key = "exp_pass_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.4.dp, MorphinGold),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FREE 500-LEVEL EXPEDITION PASS",
                                style = MaterialTheme.typography.titleSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Level ${snapshot.currentLevel} / ${ExpeditionPassCatalog.MAX_LEVEL} • Overflow XP Preserved",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, DragonEmerald),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "100% FREE",
                                fontSize = 10.sp,
                                color = DragonEmerald,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { snapshot.progressFraction },
                        color = MorphinGold,
                        trackColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (snapshot.isPrestigeUnlocked) {
                                "Prestige Cycle XP: ${snapshot.xpIntoCurrentLevel} / ${snapshot.xpNeededForNextLevel}"
                            } else {
                                "Next Level XP: ${snapshot.xpIntoCurrentLevel} / ${snapshot.xpNeededForNextLevel}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                        Text(
                            text = "Total XP: ${snapshot.totalXp}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Lv. 500 Capstone Unlocks: Blue Centurion Ranger Gems + Robo Racer in Shop, Hidden Prestige Expedition & Repeatable Prestige Loop!",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            modifier = Modifier.weight(1f),
                        )
                        if (snapshot.totalClaimableCount > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = onClaimAll,
                                border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.85f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = SuccessGreen.copy(alpha = 0.14f),
                                    contentColor = SuccessGreen,
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("claim_all_expedition_pass"),
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("CLAIM ALL (${snapshot.totalClaimableCount})", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Post-500 Repeatable Prestige Loop Card
        item(key = "exp_pass_prestige") {
            Card(
                colors = CardDefaults.cardColors(containerColor = CommandDeck),
                border = BorderStroke(1.2.dp, if (snapshot.isPrestigeUnlocked) ShadowViolet else BorderSteel),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PRESTIGE LOOP (POST-LV. 500)",
                            style = MaterialTheme.typography.labelLarge,
                            color = ShadowViolet,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = if (snapshot.isPrestigeUnlocked) {
                                "Claimed ${snapshot.prestigeClaimedCycles} • Ready: ${snapshot.claimablePrestigeCycles} (+${ExpeditionPassCatalog.PRESTIGE_REWARD_EXPEDITION_GEMS} Exp Gems, +${ExpeditionPassCatalog.PRESTIGE_REWARD_CRYSTALS} Crystals, +${ExpeditionPassCatalog.PRESTIGE_REWARD_MAT_Z} Mat Z)"
                            } else {
                                "Reach Lv. 500 to unlock repeatable Prestige Caches & Divatox's Subcraft Vault Hidden Expedition"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                    if (snapshot.claimablePrestigeCycles > 0) {
                        Button(
                            onClick = onClaimPrestige,
                            colors = ButtonDefaults.buttonColors(containerColor = ShadowViolet, contentColor = TextPrimary),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("claim_expedition_prestige"),
                        ) {
                            Text("CLAIM", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Tier-Range Browser Chips (1-50 ... 451-500) + Claimable Only Toggle
        item(key = "exp_pass_range_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = claimableOnly,
                    onClick = { claimableOnly = !claimableOnly },
                    label = { Text("Claimable (${snapshot.claimableBaseLevelCount})", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SuccessGreen,
                        selectedLabelColor = ObsidianVoid,
                        containerColor = SteelSurface,
                        labelColor = TextSecondary,
                    ),
                )
                for (bucket in 0..9) {
                    val start = bucket * 50 + 1
                    val end = start + 49
                    FilterChip(
                        selected = !claimableOnly && selectedBucket == bucket,
                        onClick = {
                            claimableOnly = false
                            selectedBucket = bucket
                        },
                        label = { Text("$start–$end", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MorphinGold,
                            selectedLabelColor = ObsidianVoid,
                            containerColor = SteelSurface,
                            labelColor = TextPrimary,
                        ),
                        modifier = Modifier.testTag("exp_pass_bucket_$bucket"),
                    )
                }
            }
        }

        items(visibleLevels, key = { it.level }) { levelDef ->
            val isUnlocked = snapshot.currentLevel >= levelDef.level
            val isClaimed = ExpeditionPassCatalog.levelClaimKey(levelDef.level) in claimedSet
            ExpeditionPassLevelRow(
                levelDef = levelDef,
                isUnlocked = isUnlocked,
                isClaimed = isClaimed,
                onClaim = { onClaimLevel(levelDef.level) },
            )
        }
    }
}

@Composable
private fun ExpeditionPassLevelRow(
    levelDef: ExpeditionPassLevelDef,
    isUnlocked: Boolean,
    isClaimed: Boolean,
    onClaim: () -> Unit,
) {
    Surface(
        color = SteelSurface,
        border = BorderStroke(
            width = if (isUnlocked && !isClaimed) 1.5.dp else 1.dp,
            color = when {
                isClaimed -> SuccessGreen.copy(alpha = 0.5f)
                isUnlocked -> MorphinGold
                else -> BorderSteel
            },
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exp_pass_level_${levelDef.level}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                color = ObsidianVoid,
                border = BorderStroke(1.dp, levelDef.accentColor),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = "LV.${levelDef.level}",
                    fontSize = 10.sp,
                    color = levelDef.accentColor,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = levelDef.kind.label,
                    fontSize = 9.sp,
                    color = levelDef.accentColor,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = levelDef.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = levelDef.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            when {
                isClaimed -> {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Claimed",
                        tint = SuccessGreen,
                        modifier = Modifier.size(22.dp),
                    )
                }
                isUnlocked -> {
                    Button(
                        onClick = onClaim,
                        colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("claim_exp_pass_${levelDef.level}"),
                    ) {
                        Text("CLAIM", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                else -> {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpeditionShopTab(
    data: GameDashboardData,
    onPurchase: (String) -> Unit,
) {
    val byCategory = remember {
        ExpeditionShopCategory.entries.map { cat ->
            cat to ExpeditionShopCatalog.allListings.filter { it.category == cat }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("expedition_shop_list"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "exp_shop_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.2.dp, CyberCyan),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                            Text(
                                text = "EXPEDITION CREDIT SHOP",
                                style = MaterialTheme.typography.titleSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            CanonicalResourceIcon(kind = CanonicalResourceKind.EXPEDITION_GEMS, size = 16.dp)
                            Text(
                                text = "${data.profile.expeditionGems} GEMS",
                                style = MaterialTheme.typography.labelLarge,
                                color = CyberCyan,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    Text(
                        text = "Permanent fixed Expedition Gem prices. All 5 Individual Turbo Zords & Turbo Megazord are permanently available. Clear Turbo Expeditions to unlock Turbo Ranger Gems, and reach Pass Lv. 500 to unlock Blue Centurion & Robo Racer!",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        byCategory.forEach { (category, listings) ->
            item(key = "shop_cat_${category.name}") {
                Text(
                    text = category.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            items(listings, key = { it.id }) { listing ->
                val isUnlocked = ExpeditionShopCatalog.isListingUnlocked(listing, data.profile)
                val canAfford = data.profile.expeditionGems >= listing.expeditionGemPrice
                ExpeditionShopCard(
                    listing = listing,
                    data = data,
                    isUnlocked = isUnlocked,
                    canAfford = canAfford,
                    onBuy = { onPurchase(listing.id) },
                )
            }
        }
    }
}

@Composable
private fun ExpeditionShopCard(
    listing: ExpeditionShopListingDef,
    data: GameDashboardData,
    isUnlocked: Boolean,
    canAfford: Boolean,
    onBuy: () -> Unit,
) {
    val ownedStatus = remember(listing.id, data.rangers, data.zords) {
        if (listing.isZord) {
            val z = data.zords.find { it.zordId == listing.targetId }
            if (z?.unlocked == true) "OWNED (Rk.${z.level} • ${z.shards} Gems)" else "LOCKED (${z?.shards ?: 0} Gems)"
        } else {
            val r = data.rangers.find { it.rangerId == listing.targetId }
            val def = GameCatalog.getRanger(listing.targetId)
            if (r?.unlocked == true) "OWNED (${r.stars}★ • ${r.shards} Gems)" else "GEMS: ${r?.shards ?: 0}/${def?.unlockShards ?: 30}"
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.dp, if (isUnlocked) listing.accentColor.copy(alpha = 0.75f) else BorderSteel),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exp_shop_item_${listing.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!listing.isZord) {
                val rDef = GameCatalog.getRanger(listing.targetId)
                RangerPortraitThumbnail(
                    rangerId = listing.targetId,
                    rangerName = listing.title,
                    accentColor = rDef?.color ?: listing.accentColor,
                    size = 48.dp,
                    locked = !isUnlocked,
                )
            } else {
                val zDef = GameCatalog.getZord(listing.targetId)
                ZordPixelPortraitThumbnail(
                    zordId = listing.targetId,
                    zordName = zDef?.name ?: listing.title,
                    primaryColor = zDef?.color ?: listing.accentColor,
                    accentColor = zDef?.accentColor ?: listing.accentColor,
                    size = 48.dp,
                    locked = !isUnlocked,
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = listing.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isUnlocked) listing.subtitle else ExpeditionShopCatalog.lockReason(listing),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocked) TextSecondary else MorphinGold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = ownedStatus,
                    fontSize = 10.sp,
                    color = DragonEmerald,
                    fontWeight = FontWeight.Bold,
                )
            }

            Button(
                onClick = onBuy,
                enabled = isUnlocked && canAfford,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    contentColor = ObsidianVoid,
                    disabledContainerColor = CommandDeck,
                    disabledContentColor = TextSecondary,
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("buy_exp_shop_${listing.id}"),
            ) {
                if (!isUnlocked) {
                    Icon(Icons.Filled.Lock, contentDescription = "Locked", modifier = Modifier.size(14.dp))
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CanonicalResourceIcon(kind = CanonicalResourceKind.EXPEDITION_GEMS, size = 13.dp)
                        Text("${listing.expeditionGemPrice} GEMS", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpeditionRewardChip(
    kind: CanonicalResourceKind,
    text: String,
) {
    Surface(
        color = SteelSurface,
        border = BorderStroke(1.dp, kind.accentColor.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            CanonicalResourceIcon(kind = kind, size = 16.dp)
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

