package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.MenuBook
import com.example.R
import com.example.data.GameRepository
import com.example.model.CombatArchetype
import com.example.model.CombatCodexEngine
import com.example.model.ExpeditionEngine
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.RangerDef
import com.example.model.RangerSeason
import com.example.model.RangerStarAndPrestigeCatalog
import com.example.model.RosterDisplayDensity
import com.example.model.RosterDisplayEntry
import com.example.model.RosterFilterState
import com.example.model.RosterOrganizer
import com.example.model.RosterOwnershipFilter
import com.example.model.RosterSortDirection
import com.example.model.RosterSortOption
import com.example.model.SignatureWeaponCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.model.TacticalGridEngine
import com.example.model.ZordCollectionStatus
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordCombinationDef
import com.example.model.ZordMasteryCatalog
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.EquippedZordBackdropAnimation
import com.example.ui.components.FormationGridEditor
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.hd2d.Hd2dRangerHelmetArtwork
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

@Composable
fun RosterScreen(
    data: GameDashboardData,
    lootOutcome: GameRepository.LootBoxOutcome?,
    onSelectRanger: (String) -> Unit,
    onToggleSquad: (String) -> Unit,
    onSaveFormation: (List<String>, Map<String, Int>) -> Unit = { _, _ -> },
    onSaveFormationSlot: (Int, String, List<String>, Map<String, Int>, String, String, Boolean) -> Unit = { _, _, squad, form, _, _, _ ->
        onSaveFormation(squad, form)
    },
    onSwitchFormationSlot: (Int) -> Unit = {},
    onUnlockOrStarUpRanger: (String) -> Unit,
    onSetActiveZord: (String) -> Unit,
    onUpgradeZord: (String, String) -> Unit,
    onUpgradeZordComponent: (String, String) -> Unit = { _, _ -> },
    onUpgradeZordPassive: (String, Int) -> Unit = { _, _ -> },
    onSetActiveCombinedZord: (String) -> Unit = {},
    onSetZordForm: (OwnedZord, String) -> Unit = { _, _ -> },
    onOpenSupplyPod: (Boolean) -> Unit,
    onOpenSeasonalPod: (RangerSeason, Boolean) -> Unit = { _, useCrystals -> onOpenSupplyPod(useCrystals) },
    isPurchasingCredExchange: Boolean = false,
    onPurchaseCredExchange: (String, Int) -> Unit = { _, _ -> },
    onOpenCombatCodex: () -> Unit = {},
    onDismissLootOutcome: () -> Unit,
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val unlockedEntries = remember(data.rangers) {
        GameCatalog.rangers.mapNotNull { def ->
            val owned = data.rangers.find { it.rangerId == def.id }
            if (owned?.unlocked == true) def to owned else null
        }
    }
    val codexSummary = remember(data.profile.codexDiscoveries, data.profile.claimedCodexRewards) {
        CombatCodexEngine.buildSummary(
            codexDiscoveries = data.profile.codexDiscoveries,
            claimedCodexRewards = data.profile.claimedCodexRewards,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TabRow(
                selectedTabIndex = selectedSubTab,
                containerColor = CommandDeck,
                contentColor = MorphinGold,
            ) {
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = {
                        Text(
                            text = "RANGERS (${unlockedEntries.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.testTag("subtab_rangers"),
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = {
                        Text(
                            text = "FORMATIONS",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.testTag("subtab_formation"),
                )
                Tab(
                    selected = selectedSubTab == 2,
                    onClick = { selectedSubTab = 2 },
                    text = {
                        Text(
                            text = "ZORDS (${data.zords.count { it.unlocked }})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.testTag("subtab_zords"),
                )
                Tab(
                    selected = selectedSubTab == 3,
                    onClick = { selectedSubTab = 3 },
                    text = {
                        Text(
                            text = "PODS",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier.testTag("subtab_pods"),
                )
            }

            // Synchronized Combat Codex Access Point #2 (hidden on Formations to keep fighting-game stage scroll-free)
            if (selectedSubTab != 1) {
                Surface(
                onClick = onOpenCombatCodex,
                color = SteelSurface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (codexSummary.claimableCount > 0) MorphinGold else CyberCyan.copy(alpha = 0.55f),
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .heightIn(min = 48.dp)
                    .testTag("roster_open_combat_codex_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = "Open Combat Codex",
                            tint = CyberCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Column {
                            Text(
                                text = "COMBAT CODEX • ENEMY DOSSIERS",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Research ${codexSummary.overallPercent}% • ${codexSummary.entries.count { it.isEncountered }}/${codexSummary.entries.size} Encountered",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                            )
                        }
                    }
                    Surface(
                        color = if (codexSummary.claimableCount > 0) MorphinGold.copy(alpha = 0.2f) else CommandDeck,
                        border = BorderStroke(
                            1.dp,
                            if (codexSummary.claimableCount > 0) MorphinGold else BorderSteel,
                        ),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = if (codexSummary.claimableCount > 0) {
                                "${codexSummary.claimableCount} CLAIMABLE"
                            } else {
                                "OPEN CODEX"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (codexSummary.claimableCount > 0) MorphinGold else CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            }

            when (selectedSubTab) {
                0 -> RangersTabList(
                    data = data,
                    onSelectRanger = onSelectRanger,
                    onToggleSquad = onToggleSquad,
                    onUnlockOrStarUp = onUnlockOrStarUpRanger,
                )
                1 -> FormationGridEditor(
                    profile = data.profile,
                    unlockedRangers = unlockedEntries,
                    ownedZords = data.zords,
                    onSaveFormation = onSaveFormation,
                    onSaveFormationSlot = onSaveFormationSlot,
                    onSwitchFormationSlot = onSwitchFormationSlot,
                    onInspectRanger = onSelectRanger,
                )
                2 -> ZordsHangarList(
                    data = data,
                    onSetActiveZord = onSetActiveZord,
                    onUpgradeZord = onUpgradeZord,
                    onUpgradeZordComponent = onUpgradeZordComponent,
                    onUpgradeZordPassive = onUpgradeZordPassive,
                    onSetActiveCombinedZord = onSetActiveCombinedZord,
                    onSetZordForm = onSetZordForm,
                )
                else -> SupplyPodsTab(
                    data = data,
                    onOpenSeasonalPod = onOpenSeasonalPod,
                    isPurchasingCredExchange = isPurchasingCredExchange,
                    onPurchaseCredExchange = onPurchaseCredExchange,
                )
            }
        }

        if (lootOutcome != null) {
            SeasonalLootOutcomeDialog(
                outcome = lootOutcome,
                onDismiss = onDismissLootOutcome,
            )
        }
    }
}

@Composable
private fun RangersTabList(
    data: GameDashboardData,
    onSelectRanger: (String) -> Unit,
    onToggleSquad: (String) -> Unit,
    onUnlockOrStarUp: (String) -> Unit,
) {
    var filterState by remember { mutableStateOf(RosterFilterState()) }
    var showAdvancedFilters by remember { mutableStateOf(false) }

    val allEntries = remember(data.rangers, data.profile.squadIds) {
        RosterOrganizer.buildEntries(
            rangers = GameCatalog.rangers,
            ownedRangers = data.rangers,
            squadIds = data.profile.squadIds,
        )
    }
    val filteredEntries = remember(allEntries, filterState) {
        RosterOrganizer.filterAndSort(allEntries, filterState)
    }
    val groupedBySeason = remember(filteredEntries, filterState.groupBySeason) {
        if (filterState.groupBySeason) RosterOrganizer.groupBySeason(filteredEntries) else emptyList()
    }
    val busyExpeditionRangers = remember(data.profile.activeExpeditions) {
        ExpeditionEngine.busyRangerIds(data.profile)
    }
    val unlockedCount = remember(allEntries) { allEntries.count { it.isUnlocked } }
    val activeExtraFilterCount = remember(filterState) {
        listOfNotNull(filterState.archetypeFilter, filterState.seasonFilter, filterState.colorFilter).size
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp
        val columnCount = if (isWide) {
            filterState.displayDensity.tabletColumns
        } else {
            filterState.displayDensity.phoneColumns
        }
        val gridGap = when (filterState.displayDensity) {
            RosterDisplayDensity.COMPACT -> 8.dp
            RosterDisplayDensity.STANDARD -> 11.dp
            RosterDisplayDensity.DETAILED -> 10.dp
        }

        EquippedZordBackdropAnimation(
            activeZordId = data.profile.activeZordId,
            activeCombinedZordId = data.profile.activeCombinedZordId,
            ownedZords = data.zords,
            spotlightColor = CyberCyan,
            dimAlpha = 0.58f,
            zordAlpha = 0.56f,
            alignmentBiasX = 0.50f,
            alignmentBiasY = 0.42f,
            showWatermarkChip = false,
            modifier = Modifier.fillMaxSize(),
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            modifier = Modifier
                .fillMaxSize()
                .testTag("rangers_vertical_grid"),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(gridGap),
            verticalArrangement = Arrangement.spacedBy(gridGap),
        ) {
            // Header & Search + Organization Controls
            item(span = { GridItemSpan(maxLineSpan) }, key = "roster_controls_header") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "RANGER ROSTER ($unlockedCount/${GameCatalog.rangers.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Showing ${filteredEntries.size} Rangers • Tap any card to train or inspect",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                        Surface(
                            color = SteelSurface,
                            border = BorderStroke(1.dp, DragonEmerald.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "SQUAD ${data.profile.squadIds.size}/${TacticalGridEngine.MAX_SQUAD_SIZE}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DragonEmerald,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    // Search bar + Asc/Desc button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = filterState.searchQuery,
                            onValueChange = { filterState = filterState.copy(searchQuery = it) },
                            placeholder = {
                                Text(
                                    text = "Search Rangers, series, role...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "Search Rangers",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            trailingIcon = if (filterState.searchQuery.isNotEmpty()) {
                                {
                                    IconButton(
                                        onClick = { filterState = filterState.copy(searchQuery = "") },
                                        modifier = Modifier.testTag("roster_search_clear"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Clear search",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            } else null,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SteelSurface,
                                unfocusedContainerColor = SteelSurface,
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = BorderSteel,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("roster_search_input"),
                        )

                        Surface(
                            onClick = {
                                val nextDir = if (filterState.sortDirection == RosterSortDirection.DESCENDING) {
                                    RosterSortDirection.ASCENDING
                                } else {
                                    RosterSortDirection.DESCENDING
                                }
                                filterState = filterState.copy(sortDirection = nextDir)
                            },
                            color = SteelSurface,
                            border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.75f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("roster_sort_direction"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (filterState.sortDirection == RosterSortDirection.DESCENDING) {
                                        Icons.Filled.ArrowDownward
                                    } else {
                                        Icons.Filled.ArrowUpward
                                    },
                                    contentDescription = "Toggle sort direction",
                                    tint = MorphinGold,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = filterState.sortDirection.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }

                    // 8-Criterion Sort Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        RosterSortOption.entries.forEach { option ->
                            val selected = filterState.sortOption == option
                            FilterChip(
                                selected = selected,
                                onClick = { filterState = filterState.copy(sortOption = option) },
                                label = {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MorphinGold,
                                    selectedLabelColor = ObsidianVoid,
                                    containerColor = SteelSurface,
                                    labelColor = TextSecondary,
                                ),
                                modifier = Modifier.testTag("roster_sort_${option.name.lowercase()}"),
                            )
                        }
                    }

                    // Display Size + Group By Team + Ownership + Advanced Filters toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RosterDisplayDensity.entries.forEach { density ->
                            val selected = filterState.displayDensity == density
                            FilterChip(
                                selected = selected,
                                onClick = { filterState = filterState.copy(displayDensity = density) },
                                label = {
                                    Text(
                                        text = density.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberCyan,
                                    selectedLabelColor = ObsidianVoid,
                                    containerColor = CommandDeck,
                                    labelColor = TextSecondary,
                                ),
                                modifier = Modifier.testTag("roster_density_${density.name.lowercase()}"),
                            )
                        }

                        FilterChip(
                            selected = filterState.groupBySeason,
                            onClick = { filterState = filterState.copy(groupBySeason = !filterState.groupBySeason) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Groups,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = "Group by Team",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DragonEmerald,
                                selectedLabelColor = ObsidianVoid,
                                containerColor = CommandDeck,
                                labelColor = TextSecondary,
                            ),
                            modifier = Modifier.testTag("roster_group_toggle"),
                        )

                        FilterChip(
                            selected = showAdvancedFilters || activeExtraFilterCount > 0,
                            onClick = { showAdvancedFilters = !showAdvancedFilters },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.FilterList,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = if (activeExtraFilterCount > 0) "Filters ($activeExtraFilterCount)" else "Filters",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RangerCrimson,
                                selectedLabelColor = TextPrimary,
                                containerColor = CommandDeck,
                                labelColor = TextSecondary,
                            ),
                            modifier = Modifier.testTag("roster_filters_toggle"),
                        )
                    }

                    // Ownership Quick Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        RosterOwnershipFilter.entries.forEach { ownFilter ->
                            val selected = filterState.ownershipFilter == ownFilter
                            FilterChip(
                                selected = selected,
                                onClick = { filterState = filterState.copy(ownershipFilter = ownFilter) },
                                label = {
                                    Text(
                                        text = ownFilter.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SuccessGreen,
                                    selectedLabelColor = ObsidianVoid,
                                    containerColor = SteelSurface,
                                    labelColor = TextSecondary,
                                ),
                                modifier = Modifier.testTag("roster_owner_${ownFilter.name.lowercase()}"),
                            )
                        }
                    }

                    // Expandable Advanced Filters (Archetype, Series, Color)
                    AnimatedVisibility(visible = showAdvancedFilters) {
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, BorderSteel),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "FILTER BY ARCHETYPE, SERIES & COLOR",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MorphinGold,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    if (activeExtraFilterCount > 0 || filterState.ownershipFilter != RosterOwnershipFilter.ALL || filterState.searchQuery.isNotBlank()) {
                                        Surface(
                                            onClick = {
                                                filterState = filterState.copy(
                                                    searchQuery = "",
                                                    ownershipFilter = RosterOwnershipFilter.ALL,
                                                    archetypeFilter = null,
                                                    seasonFilter = null,
                                                    colorFilter = null,
                                                )
                                            },
                                            color = SteelSurface,
                                            border = BorderStroke(1.dp, RangerCrimson),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.testTag("roster_filters_reset"),
                                        ) {
                                            Text(
                                                text = "RESET",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RangerCrimson,
                                                fontWeight = FontWeight.ExtraBold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }

                                // Archetype chips
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = filterState.archetypeFilter == null,
                                        onClick = { filterState = filterState.copy(archetypeFilter = null) },
                                        label = { Text("All Archetypes", style = MaterialTheme.typography.labelSmall) },
                                    )
                                    CombatArchetype.entries.forEach { arch ->
                                        FilterChip(
                                            selected = filterState.archetypeFilter == arch,
                                            onClick = {
                                                filterState = filterState.copy(
                                                    archetypeFilter = if (filterState.archetypeFilter == arch) null else arch,
                                                )
                                            },
                                            label = { Text(arch.displayName, style = MaterialTheme.typography.labelSmall) },
                                        )
                                    }
                                }

                                // Season / Series chips
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = filterState.seasonFilter == null,
                                        onClick = { filterState = filterState.copy(seasonFilter = null) },
                                        label = { Text("All Series", style = MaterialTheme.typography.labelSmall) },
                                    )
                                    RangerSeason.entries.forEach { season ->
                                        FilterChip(
                                            selected = filterState.seasonFilter == season,
                                            onClick = {
                                                filterState = filterState.copy(
                                                    seasonFilter = if (filterState.seasonFilter == season) null else season,
                                                )
                                            },
                                            label = { Text(season.badgeCode, style = MaterialTheme.typography.labelSmall) },
                                        )
                                    }
                                }

                                // Ranger Color chips
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = filterState.colorFilter == null,
                                        onClick = { filterState = filterState.copy(colorFilter = null) },
                                        label = { Text("All Colors", style = MaterialTheme.typography.labelSmall) },
                                    )
                                    GemColor.entries.forEach { gemColor ->
                                        FilterChip(
                                            selected = filterState.colorFilter == gemColor,
                                            onClick = {
                                                filterState = filterState.copy(
                                                    colorFilter = if (filterState.colorFilter == gemColor) null else gemColor,
                                                )
                                            },
                                            label = { Text(gemColor.label, style = MaterialTheme.typography.labelSmall) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }, key = "roster_empty_state") {
                    Surface(
                        color = SteelSurface,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "No Rangers match your active search or filters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                            OutlinedButton(
                                onClick = { filterState = RosterFilterState(displayDensity = filterState.displayDensity) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("CLEAR FILTERS", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else if (filterState.groupBySeason) {
                groupedBySeason.forEach { group ->
                    item(span = { GridItemSpan(maxLineSpan) }, key = "season_hdr_${group.season.name}") {
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, group.season.accent.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("roster_group_header_${group.season.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = group.season.label.uppercase(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = group.season.accent,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = group.season.badgeCode,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                }
                                Text(
                                    text = "${group.ownedCount}/${group.entries.size} OWNED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }

                    gridItems(
                        items = group.entries,
                        key = { entry -> "grp_${group.season.name}_${entry.def.id}" },
                        span = { entry ->
                            if (filterState.displayDensity == RosterDisplayDensity.STANDARD && !entry.isUnlocked) {
                                GridItemSpan(maxLineSpan)
                            } else {
                                GridItemSpan(1)
                            }
                        },
                    ) { entry ->
                        RosterEntryCard(
                            entry = entry,
                            density = filterState.displayDensity,
                            equippedSuitId = data.profile.equippedSuits[entry.def.id],
                            onExpedition = entry.def.id in busyExpeditionRangers,
                            onInspect = { onSelectRanger(entry.def.id) },
                            onToggleSquad = { onToggleSquad(entry.def.id) },
                            onUnlock = { onUnlockOrStarUp(entry.def.id) },
                        )
                    }
                }
            } else {
                gridItems(
                    items = filteredEntries,
                    key = { entry -> "flat_${entry.def.id}" },
                    span = { entry ->
                        if (filterState.displayDensity == RosterDisplayDensity.STANDARD && !entry.isUnlocked) {
                            GridItemSpan(maxLineSpan)
                        } else {
                            GridItemSpan(1)
                        }
                    },
                ) { entry ->
                    RosterEntryCard(
                        entry = entry,
                        density = filterState.displayDensity,
                        equippedSuitId = data.profile.equippedSuits[entry.def.id],
                        onExpedition = entry.def.id in busyExpeditionRangers,
                        onInspect = { onSelectRanger(entry.def.id) },
                        onToggleSquad = { onToggleSquad(entry.def.id) },
                        onUnlock = { onUnlockOrStarUp(entry.def.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RosterEntryCard(
    entry: RosterDisplayEntry,
    density: RosterDisplayDensity,
    equippedSuitId: String?,
    onExpedition: Boolean,
    onInspect: () -> Unit,
    onToggleSquad: () -> Unit,
    onUnlock: () -> Unit,
) {
    when (density) {
        RosterDisplayDensity.COMPACT -> CompactRangerGridCard(
            entry = entry,
            equippedSuitId = equippedSuitId,
            onExpedition = onExpedition,
            onInspect = onInspect,
            onUnlock = onUnlock,
        )
        RosterDisplayDensity.STANDARD -> {
            if (entry.isUnlocked && entry.owned != null) {
                UnlockedRangerGridCard(
                    def = entry.def,
                    owned = entry.owned,
                    inSquad = entry.inSquad,
                    equippedSuitId = equippedSuitId,
                    onInspect = onInspect,
                    onToggleSquad = onToggleSquad,
                )
            } else {
                LockedRangerRowCard(
                    def = entry.def,
                    owned = entry.owned,
                    onInspect = onInspect,
                    onUnlock = onUnlock,
                )
            }
        }
        RosterDisplayDensity.DETAILED -> DetailedRangerRowCard(
            entry = entry,
            equippedSuitId = equippedSuitId,
            onExpedition = onExpedition,
            onInspect = onInspect,
            onToggleSquad = onToggleSquad,
            onUnlock = onUnlock,
        )
    }
}

@Composable
private fun CompactRangerGridCard(
    entry: RosterDisplayEntry,
    equippedSuitId: String?,
    onExpedition: Boolean,
    onInspect: () -> Unit,
    onUnlock: () -> Unit,
) {
    val def = entry.def
    val shards = (entry.owned?.shards ?: 0L).toInt()
    val isEventExclusive = def.id in SpecialCampaignCatalog.eventRangerIds
    val canUnlock = !entry.isUnlocked && !isEventExclusive && shards >= def.unlockShards

    Card(
        onClick = if (canUnlock) onUnlock else onInspect,
        colors = CardDefaults.cardColors(containerColor = SteelSurface.copy(alpha = 0.88f)),
        border = BorderStroke(
            width = if (entry.inSquad) 1.8.dp else 1.dp,
            color = when {
                entry.inSquad -> MorphinGold
                canUnlock -> RangerCrimson
                entry.isUnlocked -> def.color.copy(alpha = 0.65f)
                else -> BorderSteel
            },
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("compact_ranger_card_${def.id}"),
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                RangerPortraitThumbnail(
                    rangerId = def.id,
                    rangerName = def.name,
                    accentColor = def.color,
                    size = 56.dp,
                    locked = !entry.isUnlocked,
                    suitFormId = equippedSuitId,
                )
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.TopStart),
                ) {
                    Text(
                        text = def.allSeasons.joinToString("/") { it.badgeCode },
                        fontSize = 8.sp,
                        color = def.season.accent,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }
                if (entry.inSquad || onExpedition) {
                    Surface(
                        color = if (onExpedition) CyberCyan else SuccessGreen,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                        Text(
                            text = if (onExpedition) "EXP" else "SQD",
                            fontSize = 8.sp,
                            color = ObsidianVoid,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
            }
            Text(
                text = def.name,
                style = MaterialTheme.typography.labelSmall,
                color = if (entry.isUnlocked) TextPrimary else TextSecondary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (entry.isUnlocked) {
                val starColor = RangerStarAndPrestigeCatalog.starColorForPrestige(entry.prestigeLevel)
                val prestigeSuffix = if (entry.prestigeLevel > 0) " • P${entry.prestigeLevel}" else ""
                Text(
                    text = "PWR ${entry.power}",
                    fontSize = 10.sp,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
                Text(
                    text = "Lv.${entry.level} • ${entry.starRank}★$prestigeSuffix",
                    fontSize = 9.5.sp,
                    color = if (entry.prestigeLevel > 0) starColor else DragonEmerald,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            } else {
                Text(
                    text = if (canUnlock) "READY!" else "$shards/${def.unlockShards} Gems",
                    fontSize = 10.sp,
                    color = if (canUnlock) RangerCrimson else TextSecondary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DetailedRangerRowCard(
    entry: RosterDisplayEntry,
    equippedSuitId: String?,
    onExpedition: Boolean,
    onInspect: () -> Unit,
    onToggleSquad: () -> Unit,
    onUnlock: () -> Unit,
) {
    val def = entry.def
    val owned = entry.owned
    val weapon = remember(def.id) { SignatureWeaponCatalog.weaponFor(def.id) }
    val weaponRank = (owned?.weaponRank ?: 1L).toInt()
    val shards = (owned?.shards ?: 0L).toInt()
    val isEventExclusive = def.id in SpecialCampaignCatalog.eventRangerIds
    val canUnlock = !entry.isUnlocked && !isEventExclusive && shards >= def.unlockShards

    Card(
        onClick = onInspect,
        colors = CardDefaults.cardColors(containerColor = SteelSurface.copy(alpha = 0.88f)),
        border = BorderStroke(
            width = if (entry.inSquad) 1.8.dp else 1.dp,
            color = if (entry.inSquad) MorphinGold else def.color.copy(alpha = 0.6f),
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("detailed_ranger_card_${def.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RangerPortraitThumbnail(
                    rangerId = def.id,
                    rangerName = def.name,
                    accentColor = def.color,
                    size = 64.dp,
                    locked = !entry.isUnlocked,
                    suitFormId = equippedSuitId,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = def.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "PWR ${entry.power}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Text(
                        text = "${def.allSeasons.joinToString(" / ") { it.label }} • ${def.role}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    ArchetypeBadgeRow(profile = def.archetypeProfile, compact = true)
                    val prestigeSuffix = if (entry.prestigeLevel > 0) " • P${entry.prestigeLevel}" else ""
                    Text(
                        text = if (entry.isUnlocked) {
                            "Lv.${entry.level} • ${entry.starRank}★$prestigeSuffix • Weapon: ${weapon.name} (Rk.$weaponRank)"
                        } else {
                            "Locked • Shards: $shards/${def.unlockShards} • Weapon: ${weapon.name}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (entry.isUnlocked) CyberCyan else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onExpedition) {
                    Surface(
                        color = CyberCyan.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, CyberCyan),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "ON EXPEDITION",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                    }
                }
                if (entry.isUnlocked) {
                    OutlinedButton(
                        onClick = onToggleSquad,
                        border = BorderStroke(1.2.dp, if (entry.inSquad) SuccessGreen else DragonEmerald),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("squad_toggle_${def.id}"),
                    ) {
                        Text(
                            text = if (entry.inSquad) "IN ACTIVE SQUAD" else "ADD TO SQUAD",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (entry.inSquad) SuccessGreen else DragonEmerald,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else if (canUnlock) {
                    Button(
                        onClick = onUnlock,
                        colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("unlock_ranger_${def.id}"),
                    ) {
                        Text("MORPH & UNLOCK", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun UnlockedRangerGridCard(
    def: RangerDef,
    owned: OwnedRanger,
    inSquad: Boolean,
    equippedSuitId: String?,
    onInspect: () -> Unit,
    onToggleSquad: () -> Unit,
) {
    val level = owned.level.toInt()
    val stars = owned.stars.toInt()
    val power = GameCatalog.computeRangerPower(def, owned)

    Card(
        onClick = onInspect,
        colors = CardDefaults.cardColors(containerColor = SteelSurface.copy(alpha = 0.88f)),
        border = BorderStroke(
            width = if (inSquad) 2.dp else 1.2.dp,
            color = if (inSquad) MorphinGold else def.color.copy(alpha = 0.55f),
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ranger_grid_card_${def.id}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Full-bleed HD-2D Ranger Helmet Diorama Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.08f),
            ) {
                Hd2dRangerHelmetArtwork(
                    rangerId = def.id,
                    rangerName = def.name,
                    fallbackDef = def,
                    locked = false,
                    animated = true,
                    compact = false,
                    suitFormId = equippedSuitId,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to ObsidianVoid.copy(alpha = 0.55f),
                                    0.42f to Color.Transparent,
                                    1.0f to ObsidianVoid.copy(alpha = 0.94f),
                                ),
                            ),
                        ),
                )

                // Top Overlay: Multi-Season Affiliation Badges
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    def.allSeasons.forEach { season ->
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, season.accent.copy(alpha = 0.85f)),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = season.badgeCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = season.accent,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                // Top-Right Live Option B Chibi Sprite Badge (tap for signature Selection Flourish!)
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, def.color.copy(alpha = 0.72f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(48.dp)
                        .testTag("roster_live_chibi_${def.id}"),
                ) {
                    Hd2dRangerSpritePreview(
                        rangerId = def.id,
                        rangerName = def.name,
                        fallbackDef = def,
                        suitFormId = equippedSuitId,
                        animCategory = RangerAnimCategory.IDLE,
                        interactiveTapFlourish = true,
                        showPedestal = false,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                // Bottom Overlay: Ranger Name & Role
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = def.role,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Compact Scannable Telemetry + Single Primary Squad Toggle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val prestige = owned.prestigeLevel.toInt().coerceAtLeast(0)
                    val starColor = RangerStarAndPrestigeCatalog.starColorForPrestige(prestige)
                    val prestigeSuffix = if (prestige > 0) " • P$prestige" else ""
                    Text(
                        text = "PWR $power",
                        style = MaterialTheme.typography.labelMedium,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Lv.$level • ${stars}★$prestigeSuffix",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (prestige > 0) starColor else DragonEmerald,
                        fontWeight = FontWeight.Bold,
                    )
                }

                ArchetypeBadgeRow(
                    profile = def.archetypeProfile,
                    compact = true,
                )

                OutlinedButton(
                    onClick = onToggleSquad,
                    border = BorderStroke(1.2.dp, if (inSquad) SuccessGreen else DragonEmerald),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("squad_toggle_${def.id}"),
                ) {
                    if (inSquad) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "IN SQUAD",
                            style = MaterialTheme.typography.labelMedium,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    } else {
                        Text(
                            text = "ADD TO SQUAD",
                            style = MaterialTheme.typography.labelMedium,
                            color = DragonEmerald,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LockedRangerRowCard(
    def: RangerDef,
    owned: OwnedRanger?,
    onInspect: () -> Unit,
    onUnlock: () -> Unit,
) {
    val shards = (owned?.shards ?: 0L).toInt()
    val isEventExclusive = def.id in SpecialCampaignCatalog.eventRangerIds
    val canUnlockWithShards = !isEventExclusive && shards >= def.unlockShards

    Card(
        onClick = onInspect,
        colors = CardDefaults.cardColors(containerColor = SteelSurface.copy(alpha = 0.88f)),
        border = BorderStroke(1.dp, if (isEventExclusive) CyberCyan.copy(alpha = 0.6f) else BorderSteel),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("locked_ranger_card_${def.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RangerPortraitThumbnail(
                    rangerId = def.id,
                    rangerName = def.name,
                    accentColor = def.color,
                    size = 62.dp,
                    locked = true,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = def.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${def.allSeasons.joinToString("/") { it.badgeCode }} • ${def.role}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        ArchetypeBadgeRow(
                            profile = def.archetypeProfile,
                            compact = true,
                        )
                    }
                    if (isEventExclusive) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Unlock via Character Event (Events Tab)",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Shards",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                            Text(
                                text = "$shards / ${def.unlockShards}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (shards.toFloat() / def.unlockShards.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            color = MorphinGold,
                            trackColor = ObsidianVoid,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                        )
                    }
                }
            }

            if (canUnlockWithShards) {
                Button(
                    onClick = onUnlock,
                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("unlock_ranger_${def.id}"),
                ) {
                    Text(
                        text = "MORPH & UNLOCK RANGER",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ZordsHangarList(
    data: GameDashboardData,
    onSetActiveZord: (String) -> Unit,
    onUpgradeZord: (String, String) -> Unit,
    onUpgradeZordComponent: (String, String) -> Unit,
    @Suppress("UNUSED_PARAMETER") onUpgradeZordPassive: (String, Int) -> Unit,
    onSetActiveCombinedZord: (String) -> Unit,
    onSetZordForm: (OwnedZord, String) -> Unit = { _, _ -> },
) {
    ZordOverhaulScreen(
        data = data,
        onSetActiveZord = onSetActiveZord,
        onSetActiveCombinedZord = onSetActiveCombinedZord,
        onUpgradeZord = onUpgradeZord,
        onUpgradeZordComponent = onUpgradeZordComponent,
        onSetZordForm = onSetZordForm,
    )
}

@Composable
private fun ZordCombinationCard(
    combo: ZordCombinationDef,
    data: GameDashboardData,
    onToggleCombine: () -> Unit,
) {
    val isEligible = remember(combo.id, data.zords) {
        ZordCombinationCatalog.isCombinationEligible(combo, data.zords)
    }
    val isEngaged = data.profile.activeCombinedZordId == combo.id
    val (_, combinedStats) = remember(combo.id, data.zords, data.profile.squadIds) {
        ZordCombinationCatalog.buildCombinedStats(combo, data.zords, data.profile.squadIds)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(
            width = if (isEngaged) 2.dp else 1.4.dp,
            brush = Brush.horizontalGradient(
                if (isEngaged) listOf(MorphinGold, DragonEmerald, CyberCyan)
                else listOf(combo.primaryColor.copy(alpha = 0.75f), MorphinGold.copy(alpha = 0.75f)),
            ),
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zord_combination_card_${combo.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = combo.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = combo.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Surface(
                    color = when {
                        isEngaged -> SuccessGreen.copy(alpha = 0.22f)
                        isEligible -> MorphinGold.copy(alpha = 0.2f)
                        else -> CommandDeck
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            isEngaged -> SuccessGreen
                            isEligible -> MorphinGold
                            else -> BorderSteel
                        },
                    ),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = when {
                            isEngaged -> "ACTIVE FORM"
                            isEligible -> "ELIGIBLE"
                            else -> "RANK ${combo.requiredRank} REQ"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isEngaged -> SuccessGreen
                            isEligible -> MorphinGold
                            else -> TextSecondary
                        },
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = combo.loreNote,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            // Participating Compatible Zords Rank Requirements
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                combo.requiredZordIds.forEach { reqId ->
                    val zDef = GameCatalog.getZord(reqId)
                    val owned = data.zords.find { it.zordId == reqId }
                    val rank = if (owned?.unlocked == true) owned.level.toInt() else 0
                    val ready = rank >= combo.requiredRank
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, if (ready) SuccessGreen else BorderSteel),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = zDef?.name ?: reqId,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (owned?.unlocked == true) {
                                    "Rank $rank / ${combo.requiredRank}"
                                } else {
                                    "LOCKED (0/${combo.requiredRank})"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ready) SuccessGreen else MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }

            // Combined Form Preview Stats
            Surface(
                color = ObsidianVoid,
                border = BorderStroke(1.dp, combo.primaryColor.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "HP ${combinedStats.hp} • ATK ${combinedStats.atk} • DEF ${combinedStats.def} • SPD ${combinedStats.spd}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "PWR ${combinedStats.power}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            Text(
                text = "Separate from Zord Passives • Individual Zord ranks & passives remain preserved.",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )

            Button(
                onClick = onToggleCombine,
                enabled = isEligible || isEngaged,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isEngaged) RangerCrimson else DragonEmerald,
                    contentColor = if (isEngaged) TextPrimary else ObsidianVoid,
                    disabledContainerColor = CommandDeck,
                    disabledContentColor = TextSecondary,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("toggle_zord_combination_${combo.id}"),
            ) {
                Text(
                    text = when {
                        isEngaged -> "DISENGAGE ${combo.name.uppercase()}"
                        isEligible -> "ENGAGE ${combo.name.uppercase()} FOR BATTLE"
                        else -> "REACH RANK ${ZordMasteryCatalog.MAX_ZORD_RANK} ON BOTH COMPATIBLE ZORDS"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SupplyPodsTab(
    data: GameDashboardData,
    onOpenSeasonalPod: (RangerSeason, Boolean) -> Unit,
    isPurchasingCredExchange: Boolean,
    onPurchaseCredExchange: (String, Int) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "seasonal_supply_pods") {
            SeasonalSupplyPodsSection(
                data = data,
                onOpenSeasonalPod = onOpenSeasonalPod,
            )
        }
        item(key = "credits_resource_exchange") {
            CredResourceExchangeSection(
                profile = data.profile,
                isPurchasing = isPurchasingCredExchange,
                onPurchaseResource = onPurchaseCredExchange,
            )
        }
    }
}
