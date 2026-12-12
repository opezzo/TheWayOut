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
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowDropDown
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.example.R
import com.example.data.GameRepository
import com.example.model.CombatArchetype
import com.example.model.EarthPrimeCampaignCatalog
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
import com.example.ui.state.CredExchangeUiTempState
import com.example.ui.state.RosterUiTempState
import com.example.ui.state.ZordsUiTempState
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelElevated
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
    onSaveFormationSlotWithMultiZord: ((Int, String, List<String>, Map<String, Int>, String, String, Boolean, List<String>) -> Unit)? = null,
    onSwitchFormationSlot: (Int) -> Unit = {},
    onUnlockOrStarUpRanger: (String) -> Unit,
    onSetActiveZord: (String) -> Unit,
    onUpgradeZord: (String, String) -> Unit,
    onUpgradeZordComponent: (String, String) -> Unit = { _, _ -> },
    onUpgradeZordPassive: (String, Int) -> Unit = { _, _ -> },
    onSetActiveCombinedZord: (String) -> Unit = {},
    onSetZordForm: (OwnedZord, String) -> Unit = { _, _ -> },
    onUpdateMultiZordLoadout: (List<String>) -> Unit = {},
    onEquipZordAura: (String, String) -> Unit = { _, _ -> },
    onValidateCarrierConfiguration: (com.example.model.SavedCarrierConfiguration) -> com.example.model.CarrierValidationResult = {
        com.example.model.CarrierValidationResult(isValid = true)
    },
    onSaveCarrierConfiguration: (com.example.model.SavedCarrierConfiguration) -> Unit = {},
    onOpenSupplyPod: (Boolean) -> Unit,
    onOpenSeasonalPod: (RangerSeason, Boolean) -> Unit = { _, useCrystals -> onOpenSupplyPod(useCrystals) },
    isPurchasingCredExchange: Boolean = false,
    onPurchaseCredExchange: (String, Int, com.example.model.CredExchangePaymentCurrency) -> Unit = { _, _, _ -> },
    onDismissLootOutcome: () -> Unit,
    rosterSession: RosterUiTempState? = null,
    onUpdateRosterSession: ((RosterUiTempState) -> RosterUiTempState) -> Unit = {},
    zordsSession: ZordsUiTempState? = null,
    onUpdateZordsSession: ((ZordsUiTempState) -> ZordsUiTempState) -> Unit = {},
    credExchangeSession: CredExchangeUiTempState? = null,
    onUpdateCredExchangeSession: ((CredExchangeUiTempState) -> CredExchangeUiTempState) -> Unit = {},
) {
    var localSelectedSubTab by remember { mutableIntStateOf(0) }
    val selectedSubTab = rosterSession?.selectedSubTab?.coerceIn(0, 3) ?: localSelectedSubTab
    fun setSelectedSubTab(tab: Int) {
        val clamped = tab.coerceIn(0, 3)
        localSelectedSubTab = clamped
        onUpdateRosterSession { it.copy(selectedSubTab = clamped) }
    }

    val unlockedEntries = remember(data.rangers) {
        GameCatalog.selectableRangers.mapNotNull { def ->
            val owned = data.rangers.find { it.rangerId == def.id }
            if (owned?.unlocked == true) def to owned else null
        }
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
                    onClick = { setSelectedSubTab(0) },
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
                    onClick = { setSelectedSubTab(1) },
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
                    onClick = { setSelectedSubTab(2) },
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
                    onClick = { setSelectedSubTab(3) },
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

            when (selectedSubTab) {
                0 -> RangersTabList(
                    data = data,
                    onSelectRanger = onSelectRanger,
                    onToggleSquad = onToggleSquad,
                    onUnlockOrStarUp = onUnlockOrStarUpRanger,
                    rosterSession = rosterSession,
                    onUpdateRosterSession = onUpdateRosterSession,
                )
                1 -> FormationGridEditor(
                    profile = data.profile,
                    unlockedRangers = unlockedEntries,
                    ownedZords = data.zords,
                    onSaveFormation = onSaveFormation,
                    onSaveFormationSlot = onSaveFormationSlot,
                    onSaveFormationSlotWithMultiZord = onSaveFormationSlotWithMultiZord,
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
                    onUpdateMultiZordLoadout = onUpdateMultiZordLoadout,
                    onEquipZordAura = onEquipZordAura,
                    onValidateCarrierConfiguration = onValidateCarrierConfiguration,
                    onSaveCarrierConfiguration = onSaveCarrierConfiguration,
                    sessionState = zordsSession,
                    onUpdateSession = onUpdateZordsSession,
                )
                else -> SupplyPodsTab(
                    data = data,
                    onOpenSeasonalPod = onOpenSeasonalPod,
                    isPurchasingCredExchange = isPurchasingCredExchange,
                    onPurchaseCredExchange = onPurchaseCredExchange,
                    credExchangeSession = credExchangeSession,
                    onUpdateCredExchangeSession = onUpdateCredExchangeSession,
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
    rosterSession: RosterUiTempState? = null,
    onUpdateRosterSession: ((RosterUiTempState) -> RosterUiTempState) -> Unit = {},
) {
    var localFilterState by remember { mutableStateOf(RosterFilterState()) }
    var localShowAdvancedFilters by remember { mutableStateOf(false) }

    val filterState = rosterSession?.filterState ?: localFilterState
    val showAdvancedFilters = rosterSession?.showAdvancedFilters ?: localShowAdvancedFilters

    fun updateFilter(transform: (RosterFilterState) -> RosterFilterState) {
        val next = transform(filterState)
        localFilterState = next
        onUpdateRosterSession { it.copy(filterState = next) }
    }

    fun setShowAdvancedFilters(show: Boolean) {
        localShowAdvancedFilters = show
        onUpdateRosterSession { it.copy(showAdvancedFilters = show) }
    }

    var sortMenuExpanded by remember { mutableStateOf(false) }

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
                                text = "RANGER ROSTER ($unlockedCount/${GameCatalog.selectableRangers.size})",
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

                    // Search bar
                    OutlinedTextField(
                        value = filterState.searchQuery,
                        onValueChange = { q -> updateFilter { it.copy(searchQuery = q) } },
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
                                    onClick = { updateFilter { it.copy(searchQuery = "") } },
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
                            .fillMaxWidth()
                            .testTag("roster_search_input"),
                    )

                    // Unified Sort & Filter Dropdown + Asc/Desc Direction Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            Surface(
                                onClick = { sortMenuExpanded = true },
                                color = SteelSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (filterState.activeFilterCount > 0) CyberCyan else MorphinGold.copy(alpha = 0.75f),
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("roster_sort_dropdown"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Sort,
                                            contentDescription = "Sort and filter",
                                            tint = MorphinGold,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Sort: ${filterState.sortOption.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (filterState.activeFilterCount > 0) {
                                            Surface(
                                                color = CyberCyan.copy(alpha = 0.2f),
                                                border = BorderStroke(1.dp, CyberCyan),
                                                shape = RoundedCornerShape(6.dp),
                                            ) {
                                                Text(
                                                    text = "Filter (${filterState.activeFilterCount})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CyberCyan,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.ArrowDropDown,
                                        contentDescription = "Open sort and filter menu",
                                        tint = MorphinGold,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false },
                                containerColor = SteelElevated,
                                modifier = Modifier.widthIn(min = 260.dp, max = 320.dp),
                            ) {
                                Text(
                                    text = "SORT BY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                                RosterSortOption.entries.forEach { option ->
                                    val selected = filterState.sortOption == option
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = option.label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (selected) MorphinGold else TextPrimary,
                                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                                )
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Filled.CheckCircle,
                                                        contentDescription = "Selected sort",
                                                        tint = MorphinGold,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            updateFilter { it.copy(sortOption = option) }
                                            sortMenuExpanded = false
                                        },
                                        modifier = Modifier.testTag("roster_sort_${option.name.lowercase()}"),
                                    )
                                }

                                Text(
                                    text = "FILTER: STATUS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                                RosterOwnershipFilter.entries.forEach { ownFilter ->
                                    val selected = filterState.ownershipFilter == ownFilter
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = ownFilter.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) SuccessGreen else TextPrimary,
                                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                                )
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Filled.CheckCircle,
                                                        contentDescription = "Selected status filter",
                                                        tint = SuccessGreen,
                                                        modifier = Modifier.size(15.dp),
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            updateFilter { it.copy(ownershipFilter = ownFilter) }
                                            sortMenuExpanded = false
                                        },
                                        modifier = Modifier.testTag("roster_owner_${ownFilter.name.lowercase()}"),
                                    )
                                }

                                Text(
                                    text = "FILTER: SERIES",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = filterState.seasonFilter == null,
                                        onClick = { updateFilter { it.copy(seasonFilter = null) } },
                                        label = { Text("All", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("roster_filter_season_all"),
                                    )
                                    RangerSeason.entries.forEach { season ->
                                        FilterChip(
                                            selected = filterState.seasonFilter == season,
                                            onClick = {
                                                updateFilter {
                                                    it.copy(seasonFilter = if (it.seasonFilter == season) null else season)
                                                }
                                            },
                                            label = { Text(season.badgeCode, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.testTag("roster_filter_season_${season.name.lowercase()}"),
                                        )
                                    }
                                }

                                Text(
                                    text = "FILTER: ARCHETYPE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = filterState.archetypeFilter == null,
                                        onClick = { updateFilter { it.copy(archetypeFilter = null) } },
                                        label = { Text("All", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("roster_filter_archetype_all"),
                                    )
                                    CombatArchetype.entries.forEach { arch ->
                                        FilterChip(
                                            selected = filterState.archetypeFilter == arch,
                                            onClick = {
                                                updateFilter {
                                                    it.copy(archetypeFilter = if (it.archetypeFilter == arch) null else arch)
                                                }
                                            },
                                            label = { Text(arch.displayName, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.testTag("roster_filter_archetype_${arch.name.lowercase()}"),
                                        )
                                    }
                                }

                                Text(
                                    text = "FILTER: COLOR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = filterState.colorFilter == null,
                                        onClick = { updateFilter { it.copy(colorFilter = null) } },
                                        label = { Text("All", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("roster_filter_color_all"),
                                    )
                                    GemColor.entries.forEach { gemColor ->
                                        FilterChip(
                                            selected = filterState.colorFilter == gemColor,
                                            onClick = {
                                                updateFilter {
                                                    it.copy(colorFilter = if (it.colorFilter == gemColor) null else gemColor)
                                                }
                                            },
                                            label = { Text(gemColor.label, style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.testTag("roster_filter_color_${gemColor.name.lowercase()}"),
                                        )
                                    }
                                }

                                if (filterState.activeFilterCount > 0 || filterState.searchQuery.isNotBlank()) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "Reset All Filters",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = RangerCrimson,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        },
                                        onClick = {
                                            updateFilter {
                                                it.copy(
                                                    searchQuery = "",
                                                    ownershipFilter = RosterOwnershipFilter.ALL,
                                                    archetypeFilter = null,
                                                    seasonFilter = null,
                                                    colorFilter = null,
                                                    groupBySeason = false,
                                                )
                                            }
                                            sortMenuExpanded = false
                                        },
                                        modifier = Modifier.testTag("roster_filters_reset"),
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = {
                                val nextDir = if (filterState.sortDirection == RosterSortDirection.DESCENDING) {
                                    RosterSortDirection.ASCENDING
                                } else {
                                    RosterSortDirection.DESCENDING
                                }
                                updateFilter { it.copy(sortDirection = nextDir) }
                            },
                            color = SteelSurface,
                            border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.75f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("roster_sort_direction"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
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
                                onClick = { updateFilter { RosterFilterState(displayDensity = it.displayDensity) } },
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
    val isAct3Reserved = EarthPrimeCampaignCatalog.isAct3ReservedRanger(def.id)
    val masterSource = remember(def.id) { com.example.model.TerraVentureCatalog.exclusiveMasterSourceForRanger(def.id) }
    val canUnlock = !entry.isUnlocked && !isEventExclusive && !isAct3Reserved && masterSource == null && shards >= def.unlockShards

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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Hd2dRangerHelmetArtwork(
                    rangerId = def.id,
                    rangerName = def.name,
                    fallbackDef = def,
                    locked = !entry.isUnlocked,
                    animated = false,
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
                                    0.0f to ObsidianVoid.copy(alpha = 0.48f),
                                    0.45f to ObsidianVoid.copy(alpha = 0.32f),
                                    1.0f to ObsidianVoid.copy(alpha = 0.88f),
                                ),
                            ),
                        ),
                )
                RangerPortraitThumbnail(
                    rangerId = def.id,
                    rangerName = def.name,
                    accentColor = def.color,
                    size = 50.dp,
                    locked = !entry.isUnlocked,
                    suitFormId = equippedSuitId,
                )
                Surface(
                    color = ObsidianVoid.copy(alpha = 0.86f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp),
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
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp),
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
                    text = when {
                        isAct3Reserved -> "ACT III"
                        masterSource != null -> "${masterSource.master.masterName.substringAfterLast(' ').uppercase()} LV.${masterSource.reward.requiredLevel}"
                        canUnlock -> "READY!"
                        else -> "$shards/${def.unlockShards} Gems"
                    },
                    fontSize = 10.sp,
                    color = when {
                        isAct3Reserved -> CyberCyan
                        masterSource != null -> MorphinGold
                        canUnlock -> RangerCrimson
                        else -> TextSecondary
                    },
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
    val isAct3Reserved = EarthPrimeCampaignCatalog.isAct3ReservedRanger(def.id)
    val masterSource = remember(def.id) { com.example.model.TerraVentureCatalog.exclusiveMasterSourceForRanger(def.id) }
    val canUnlock = !entry.isUnlocked && !isEventExclusive && !isAct3Reserved && masterSource == null && shards >= def.unlockShards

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
        Box(modifier = Modifier.fillMaxWidth()) {
            Hd2dRangerHelmetArtwork(
                rangerId = def.id,
                rangerName = def.name,
                fallbackDef = def,
                locked = !entry.isUnlocked,
                animated = false,
                compact = false,
                suitFormId = equippedSuitId,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to ObsidianVoid.copy(alpha = 0.78f),
                                0.58f to ObsidianVoid.copy(alpha = 0.62f),
                                1.0f to ObsidianVoid.copy(alpha = 0.88f),
                            ),
                        ),
                    ),
            )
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
                        text = when {
                            entry.isUnlocked -> "Lv.${entry.level} • ${entry.starRank}★$prestigeSuffix • Weapon: ${weapon.name} (Rk.$weaponRank)"
                            isAct3Reserved -> "Reserved for Campaign Act III • Weapon: ${weapon.name}"
                            masterSource != null -> "${masterSource.master.masterName} Reward (Lv.${masterSource.reward.requiredLevel}) • Weapon: ${weapon.name}"
                            else -> "Locked • Shards: $shards/${def.unlockShards} • Weapon: ${weapon.name}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            entry.isUnlocked || isAct3Reserved -> CyberCyan
                            masterSource != null -> MorphinGold
                            else -> TextSecondary
                        },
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

                // Top Overlay: Multi-Season Affiliation Badges (kept clear of top-right 48.dp live chibi box)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(start = 8.dp, top = 8.dp, end = 56.dp),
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
    val isAct3Reserved = EarthPrimeCampaignCatalog.isAct3ReservedRanger(def.id)
    val masterSource = remember(def.id) { com.example.model.TerraVentureCatalog.exclusiveMasterSourceForRanger(def.id) }
    val canUnlockWithShards = !isEventExclusive && !isAct3Reserved && masterSource == null && shards >= def.unlockShards

    Card(
        onClick = onInspect,
        colors = CardDefaults.cardColors(containerColor = SteelSurface.copy(alpha = 0.88f)),
        border = BorderStroke(1.dp, if (masterSource != null) MorphinGold.copy(alpha = 0.7f) else if (isEventExclusive || isAct3Reserved) CyberCyan.copy(alpha = 0.6f) else BorderSteel),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("locked_ranger_card_${def.id}"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Hd2dRangerHelmetArtwork(
                rangerId = def.id,
                rangerName = def.name,
                fallbackDef = def,
                locked = true,
                animated = false,
                compact = false,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to ObsidianVoid.copy(alpha = 0.80f),
                                0.58f to ObsidianVoid.copy(alpha = 0.64f),
                                1.0f to ObsidianVoid.copy(alpha = 0.90f),
                            ),
                        ),
                    ),
            )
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
                    if (isAct3Reserved) {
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
                                text = "Reserved for Campaign Act III",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    } else if (masterSource != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MorphinGold,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Terra Venture • ${masterSource.master.masterName} (Lv.${masterSource.reward.requiredLevel})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    } else if (isEventExclusive) {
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
    onUpdateMultiZordLoadout: (List<String>) -> Unit = {},
    sessionState: ZordsUiTempState? = null,
    onUpdateSession: ((ZordsUiTempState) -> ZordsUiTempState) -> Unit = {},
    onEquipZordAura: (String, String) -> Unit = { _, _ -> },
    onValidateCarrierConfiguration: (com.example.model.SavedCarrierConfiguration) -> com.example.model.CarrierValidationResult = {
        com.example.model.CarrierValidationResult(isValid = true)
    },
    onSaveCarrierConfiguration: (com.example.model.SavedCarrierConfiguration) -> Unit = {},
) {
    ZordOverhaulScreen(
        data = data,
        onSetActiveZord = onSetActiveZord,
        onSetActiveCombinedZord = onSetActiveCombinedZord,
        onUpgradeZord = onUpgradeZord,
        onUpgradeZordComponent = onUpgradeZordComponent,
        onSetZordForm = onSetZordForm,
        onUpdateMultiZordLoadout = onUpdateMultiZordLoadout,
        sessionState = sessionState,
        onUpdateSession = onUpdateSession,
        onEquipZordAura = onEquipZordAura,
        onValidateCarrierConfiguration = onValidateCarrierConfiguration,
        onSaveCarrierConfiguration = onSaveCarrierConfiguration,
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
    val isEngaged = data.profile.activeCombinedZordId == combo.id || data.profile.activeZordId == combo.id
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
    onPurchaseCredExchange: (String, Int, com.example.model.CredExchangePaymentCurrency) -> Unit,
    credExchangeSession: CredExchangeUiTempState? = null,
    onUpdateCredExchangeSession: ((CredExchangeUiTempState) -> CredExchangeUiTempState) -> Unit = {},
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
                sessionState = credExchangeSession,
                onUpdateSession = onUpdateCredExchangeSession,
            )
        }
    }
}
