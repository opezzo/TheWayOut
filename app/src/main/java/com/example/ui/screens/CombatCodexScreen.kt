package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CodexCompletionFilter
import com.example.model.CodexRewardDef
import com.example.model.CodexRewardSection
import com.example.model.CodexSessionState
import com.example.model.CodexSortOption
import com.example.model.CodexTab
import com.example.model.CombatArchetype
import com.example.model.CombatCodexCatalog
import com.example.model.CombatCodexEngine
import com.example.model.EnemyFaction
import com.example.model.EnemyVisualTier
import com.example.model.ResistanceCategory
import com.example.model.ResolvedCodexEntry
import com.example.model.StatusEffectType
import com.example.model.StoryDifficulty
import com.example.ui.components.ArcadeSegmentedBar
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.EarthPrimeBladeStyle
import com.example.ui.components.EarthPrimeBladesContainer
import com.example.ui.components.StatusEffectIconBadge
import com.example.ui.hd2d.Hd2dEnemyPixelPortrait
import com.example.ui.theme.ArcadeCabinetDark
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.ArcadePixelShapeMedium
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

/**
 * Synchronized Combat Codex Screen shared identically between Main Navigation and Collection/Roster.
 *
 * Strict compliance guarantees:
 * - Progress tracked via Research Completion % ONLY (no Codex XP or Codex Leveling).
 * - Resistances displayed ONLY as qualitative categories (Low, Moderate, High, Very High — never raw %).
 * - Undiscovered weaknesses are NEVER revealed in dossiers, filter chips, or search matches.
 * - Rewards grant existing game resources ONLY (zero combat stat bonuses or enemy debuffs).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CombatCodexScreen(
    data: GameDashboardData,
    session: CodexSessionState,
    onUpdateSession: ((CodexSessionState) -> CodexSessionState) -> Unit,
    onClaimReward: (String) -> Unit,
    onClaimAllSection: (CodexRewardSection) -> Unit = {},
    onBack: () -> Unit,
) {
    val summary = remember(data.profile.codexDiscoveries, data.profile.claimedCodexRewards) {
        CombatCodexEngine.buildSummary(
            codexDiscoveries = data.profile.codexDiscoveries,
            claimedCodexRewards = data.profile.claimedCodexRewards,
        )
    }
    val selectedEntry = remember(summary.entries, session.selectedEnemyKey) {
        session.selectedEnemyKey?.let { key ->
            summary.entries.firstOrNull { it.profile.enemyKey == key }
        }
    }

    BackHandler {
        if (selectedEntry != null) {
            onUpdateSession { it.copy(selectedEnemyKey = null) }
        } else {
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("combat_codex_screen"),
    ) {
        // Top Codex Telemetry Header
        Surface(
            color = ArcadeCabinetDark,
            border = BorderStroke(1.5.dp, ArcadeNeonCyan.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = {
                            if (selectedEntry != null) {
                                onUpdateSession { it.copy(selectedEnemyKey = null) }
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("codex_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = ArcadeNeonCyan,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (selectedEntry != null) selectedEntry.profile.displayName.uppercase() else "ARCADE GRID CODEX",
                            fontFamily = PixelifySansFamily,
                            fontSize = 16.sp,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Research: ${summary.overallPercent}% • ${summary.entries.count { it.isEncountered }}/${summary.entries.size} Enemies • Live Roster & Systems",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcadeNeonCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        color = if (summary.claimableCount > 0) ArcadeNeonGold.copy(alpha = 0.22f) else ArcadePanelDeep,
                        border = BorderStroke(1.5.dp, if (summary.claimableCount > 0) ArcadeNeonGold else ArcadeNeonCyan.copy(alpha = 0.7f)),
                        shape = ArcadePixelShapeSmall,
                    ) {
                        Text(
                            text = "${summary.overallPercent}%",
                            fontFamily = PixelifySansFamily,
                            fontSize = 13.sp,
                            color = if (summary.claimableCount > 0) ArcadeNeonGold else ArcadeNeonCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        )
                    }
                }
                ArcadeSegmentedBar(
                    progress = (summary.overallPercent / 100f).coerceIn(0f, 1f),
                    fillColor = ArcadeNeonCyan,
                    segments = 16,
                    height = 8.dp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (selectedEntry != null) {
            CodexEnemyDossierDetail(
                entry = selectedEntry,
                claimedCodexRewards = data.profile.claimedCodexRewards,
                onClaimProfileReward = onClaimReward,
                modifier = Modifier.weight(1f),
            )
        } else {
            // Synchronized 6-Blade Arcade Codex Navigator
            val tabs = CodexTab.entries
            val selectedTabIndex = tabs.indexOf(session.activeTab).coerceAtLeast(0)
            EarthPrimeBladesContainer(
                items = tabs,
                selectedIndex = selectedTabIndex,
                onSelectIndex = { idx -> onUpdateSession { it.copy(activeTab = tabs[idx]) } },
                compactChrome = true,
                alwaysShowSelectorPills = true,
                pillTestTagFor = { tab -> "codex_tab_${tab.name.lowercase()}" },
                testTagPrefix = "codex",
                styleFor = { tab -> codexBladeStyle(tab, summary.claimableCount) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            ) { tab, _, contentModifier ->
                when (tab) {
                    CodexTab.DOSSIERS -> CodexDossiersTab(
                        entries = summary.entries,
                        discoveredWeaknessPool = summary.discoveredWeaknessPool,
                        claimedCodexRewards = data.profile.claimedCodexRewards,
                        claimableDossierCount = CombatCodexEngine.claimableRewardKeysForSection(
                            summary = summary,
                            claimedCodexRewards = data.profile.claimedCodexRewards,
                            section = CodexRewardSection.DOSSIERS,
                        ).size,
                        session = session,
                        onUpdateSession = onUpdateSession,
                        onClaimAllDossiers = { onClaimAllSection(CodexRewardSection.DOSSIERS) },
                        modifier = contentModifier,
                    )
                    CodexTab.RANGERS -> CodexRangersTab(
                        data = data,
                        modifier = contentModifier,
                    )
                    CodexTab.ZORDS -> CodexZordsTab(
                        data = data,
                        modifier = contentModifier,
                    )
                    CodexTab.SYSTEMS -> CodexSystemsGuideTab(
                        modifier = contentModifier,
                    )
                    CodexTab.FACTIONS -> CodexFactionsTab(
                        summaryEntries = summary.entries,
                        factionPercents = summary.factionPercents,
                        claimedCodexRewards = data.profile.claimedCodexRewards,
                        claimableFactionCount = CombatCodexEngine.claimableRewardKeysForSection(
                            summary = summary,
                            claimedCodexRewards = data.profile.claimedCodexRewards,
                            section = CodexRewardSection.FACTIONS,
                        ).size,
                        onClaimReward = onClaimReward,
                        onClaimAllFactions = { onClaimAllSection(CodexRewardSection.FACTIONS) },
                        onFilterByFaction = { faction ->
                            onUpdateSession {
                                it.copy(
                                    activeTab = CodexTab.DOSSIERS,
                                    factionFilter = faction,
                                )
                            }
                        },
                        modifier = contentModifier,
                    )
                    CodexTab.MILESTONES -> CodexMilestonesTab(
                        summary = summary,
                        claimedCodexRewards = data.profile.claimedCodexRewards,
                        claimableMilestoneCount = CombatCodexEngine.claimableRewardKeysForSection(
                            summary = summary,
                            claimedCodexRewards = data.profile.claimedCodexRewards,
                            section = CodexRewardSection.MILESTONES,
                        ).size,
                        onClaimReward = onClaimReward,
                        onClaimAllMilestones = { onClaimAllSection(CodexRewardSection.MILESTONES) },
                        modifier = contentModifier,
                    )
                }
            }
        }
    }
}

private fun codexBladeStyle(
    tab: CodexTab,
    claimableCount: Int,
): EarthPrimeBladeStyle {
    return when (tab) {
        CodexTab.DOSSIERS -> EarthPrimeBladeStyle(
            tagSuffix = tab.name.lowercase(),
            verticalTabLabel = tab.label.uppercase(),
            headerTitle = "Enemy Dossiers",
            headerBadge = "RESEARCH",
            accentColor = ArcadeNeonCyan,
            secondaryAccent = ArcadeNeonGold,
            bodyTopColor = Color(0xFF10202C),
            bodyMidColor = Color(0xFF0C1520),
            bodyBottomColor = ObsidianVoid,
        )
        CodexTab.RANGERS -> EarthPrimeBladeStyle(
            tagSuffix = tab.name.lowercase(),
            verticalTabLabel = tab.label.uppercase(),
            headerTitle = "Ranger Compendium",
            headerBadge = "ROSTER",
            accentColor = RangerCrimson,
            secondaryAccent = MorphinGold,
            bodyTopColor = Color(0xFF23131A),
            bodyMidColor = Color(0xFF14121C),
            bodyBottomColor = ObsidianVoid,
        )
        CodexTab.ZORDS -> EarthPrimeBladeStyle(
            tagSuffix = tab.name.lowercase(),
            verticalTabLabel = tab.label.uppercase(),
            headerTitle = "Zord & Megazord Index",
            headerBadge = "MACHINES",
            accentColor = DragonEmerald,
            secondaryAccent = CyberCyan,
            bodyTopColor = Color(0xFF10221C),
            bodyMidColor = Color(0xFF0C1618),
            bodyBottomColor = ObsidianVoid,
        )
        CodexTab.SYSTEMS -> EarthPrimeBladeStyle(
            tagSuffix = tab.name.lowercase(),
            verticalTabLabel = tab.label.uppercase(),
            headerTitle = "Combat Systems Guide",
            headerBadge = "MANUAL",
            accentColor = MorphinGold,
            secondaryAccent = ArcadeNeonCyan,
            bodyTopColor = Color(0xFF1B1912),
            bodyMidColor = Color(0xFF121218),
            bodyBottomColor = ObsidianVoid,
        )
        CodexTab.FACTIONS -> EarthPrimeBladeStyle(
            tagSuffix = tab.name.lowercase(),
            verticalTabLabel = tab.label.uppercase(),
            headerTitle = "Enemy Factions",
            headerBadge = "INTEL",
            accentColor = ShadowViolet,
            secondaryAccent = ArcadeNeonCyan,
            bodyTopColor = Color(0xFF1A1429),
            bodyMidColor = Color(0xFF10121E),
            bodyBottomColor = ObsidianVoid,
        )
        CodexTab.MILESTONES -> EarthPrimeBladeStyle(
            tagSuffix = tab.name.lowercase(),
            verticalTabLabel = if (claimableCount > 0) "${tab.label.uppercase()} ($claimableCount)" else tab.label.uppercase(),
            headerTitle = "Codex Milestones",
            headerBadge = if (claimableCount > 0) "$claimableCount READY" else "REWARDS",
            accentColor = ArcadeNeonGold,
            secondaryAccent = SuccessGreen,
            bodyTopColor = Color(0xFF1B1912),
            bodyMidColor = Color(0xFF121218),
            bodyBottomColor = ObsidianVoid,
            hasAlertDot = claimableCount > 0,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CodexDossiersTab(
    entries: List<ResolvedCodexEntry>,
    discoveredWeaknessPool: List<StatusEffectType>,
    claimedCodexRewards: List<String>,
    claimableDossierCount: Int,
    session: CodexSessionState,
    onUpdateSession: ((CodexSessionState) -> CodexSessionState) -> Unit,
    onClaimAllDossiers: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filtersExpanded by remember { mutableStateOf(false) }
    val filteredEntries = remember(entries, session) {
        CombatCodexEngine.filterAndSearch(entries, session)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = session.scrollIndex.coerceAtLeast(0))

    LaunchedEffect(listState.firstVisibleItemIndex) {
        val idx = listState.firstVisibleItemIndex
        if (idx != session.scrollIndex) {
            onUpdateSession { it.copy(scrollIndex = idx) }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (claimableDossierCount > 0) {
            Button(
                onClick = onClaimAllDossiers,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MorphinGold,
                    contentColor = ObsidianVoid,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .heightIn(min = 48.dp)
                    .testTag("codex_claim_all_dossiers"),
            ) {
                Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "CLAIM ALL VERIFIED DOSSIERS ($claimableDossierCount)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        // Search Bar + Unified Sort & Filter Dropdown
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = session.searchQuery,
                    onValueChange = { q -> onUpdateSession { it.copy(searchQuery = q) } },
                    placeholder = {
                        Text(
                            text = "Search enemy, faction, tier, role, discovered weakness...",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = CyberCyan)
                    },
                    trailingIcon = {
                        if (session.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onUpdateSession { it.copy(searchQuery = "") } }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyan,
                        unfocusedBorderColor = BorderSteel,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("codex_search_field"),
                )
                Box {
                    Surface(
                        onClick = { filtersExpanded = true },
                        color = if (filtersExpanded || session.activeFilterCount > 0) CyberCyan.copy(alpha = 0.18f) else SteelSurface,
                        border = BorderStroke(
                            1.dp,
                            if (filtersExpanded || session.activeFilterCount > 0) CyberCyan else MorphinGold.copy(alpha = 0.75f),
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("codex_filter_toggle_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = "Sort and filter Codex dossiers",
                                tint = MorphinGold,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Sort: ${session.sortOption.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            if (session.activeFilterCount > 0) {
                                Text(
                                    text = "(${session.activeFilterCount})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = null,
                                tint = MorphinGold,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = filtersExpanded,
                        onDismissRequest = { filtersExpanded = false },
                        containerColor = SteelSurface,
                        modifier = Modifier.widthIn(min = 260.dp, max = 320.dp),
                    ) {
                        Text(
                            text = "SORT BY",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                        CodexSortOption.entries.forEach { opt ->
                            val selected = session.sortOption == opt
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = opt.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) MorphinGold else TextPrimary,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = MorphinGold,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    onUpdateSession { it.copy(sortOption = opt) }
                                    filtersExpanded = false
                                },
                                modifier = Modifier.testTag("codex_sort_${opt.name.lowercase()}"),
                            )
                        }

                        Text(
                            text = "FILTER: COMPLETION STATUS",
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
                            CodexCompletionFilter.entries.forEach { st ->
                                CodexToggleChip(
                                    label = st.label,
                                    selected = session.completionFilter == st,
                                    onClick = { onUpdateSession { it.copy(completionFilter = st) } },
                                )
                            }
                        }

                        Text(
                            text = "FILTER: FACTION",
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
                            CodexToggleChip(
                                label = "All",
                                selected = session.factionFilter == null,
                                onClick = { onUpdateSession { it.copy(factionFilter = null) } },
                            )
                            EnemyFaction.entries.forEach { faction ->
                                CodexToggleChip(
                                    label = faction.shortLabel,
                                    selected = session.factionFilter == faction,
                                    onClick = {
                                        onUpdateSession {
                                            it.copy(factionFilter = if (it.factionFilter == faction) null else faction)
                                        }
                                    },
                                )
                            }
                        }

                        Text(
                            text = "FILTER: CLASSIFICATION",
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
                            CodexToggleChip(
                                label = "All",
                                selected = session.tierFilter == null,
                                onClick = { onUpdateSession { it.copy(tierFilter = null) } },
                            )
                            EnemyVisualTier.entries.forEach { tier ->
                                CodexToggleChip(
                                    label = tier.displayLabel,
                                    selected = session.tierFilter == tier,
                                    onClick = {
                                        onUpdateSession {
                                            it.copy(tierFilter = if (it.tierFilter == tier) null else tier)
                                        }
                                    },
                                )
                            }
                        }

                        Text(
                            text = "FILTER: COMBAT ROLE",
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
                            CodexToggleChip(
                                label = "All",
                                selected = session.roleFilter == null,
                                onClick = { onUpdateSession { it.copy(roleFilter = null) } },
                            )
                            CombatArchetype.entries.forEach { role ->
                                CodexToggleChip(
                                    label = role.displayName,
                                    selected = session.roleFilter == role,
                                    onClick = {
                                        onUpdateSession {
                                            it.copy(roleFilter = if (it.roleFilter == role) null else role)
                                        }
                                    },
                                )
                            }
                        }

                        if (discoveredWeaknessPool.isNotEmpty()) {
                            Text(
                                text = "FILTER: CONFIRMED WEAKNESS",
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
                                CodexToggleChip(
                                    label = "All",
                                    selected = session.discoveredWeaknessFilter == null,
                                    onClick = { onUpdateSession { it.copy(discoveredWeaknessFilter = null) } },
                                )
                                discoveredWeaknessPool.forEach { w ->
                                    CodexToggleChip(
                                        label = w.label,
                                        selected = session.discoveredWeaknessFilter == w,
                                        onClick = {
                                            onUpdateSession {
                                                it.copy(discoveredWeaknessFilter = if (it.discoveredWeaknessFilter == w) null else w)
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        if (session.activeFilterCount > 0) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Clear All Filters",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = RangerCrimson,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                },
                                onClick = {
                                    onUpdateSession {
                                        it.copy(
                                            searchQuery = "",
                                            factionFilter = null,
                                            tierFilter = null,
                                            roleFilter = null,
                                            discoveredWeaknessFilter = null,
                                            completionFilter = CodexCompletionFilter.ALL,
                                        )
                                    }
                                    filtersExpanded = false
                                },
                                modifier = Modifier.testTag("codex_clear_all_filters_button"),
                            )
                        }
                    }
                }
            }
        }

        // Filtered Enemy Dossier List
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("codex_dossier_list"),
        ) {
            if (filteredEntries.isEmpty()) {
                item {
                    Surface(
                        color = SteelSurface,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "No Matching Enemy Dossiers",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Adjust your search or clear active filters. Undiscovered weaknesses remain hidden until confirmed in battle.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            } else {
                items(filteredEntries, key = { it.profile.enemyKey }) { entry ->
                    val rewardDef = CombatCodexEngine.profileCompletionReward(entry.profile)
                    val rewardClaimable = entry.isFullyVerified && rewardDef.rewardKey !in claimedCodexRewards
                    CodexDossierListCard(
                        entry = entry,
                        rewardClaimable = rewardClaimable,
                        onSelect = {
                            onUpdateSession { it.copy(selectedEnemyKey = entry.profile.enemyKey) }
                        },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CodexDossierListCard(
    entry: ResolvedCodexEntry,
    rewardClaimable: Boolean,
    onSelect: () -> Unit,
) {
    val profile = entry.profile
    val tierColor = profile.visualTier.accentColor
    Card(
        onClick = onSelect,
        colors = CardDefaults.cardColors(containerColor = ArcadePanelDeep),
        border = BorderStroke(
            width = if (rewardClaimable) 2.dp else 1.5.dp,
            color = if (rewardClaimable) ArcadeNeonGold else if (entry.isEncountered) tierColor.copy(alpha = 0.8f) else BorderSteel,
        ),
        shape = ArcadePixelShapeMedium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("codex_entry_${profile.enemyKey}"),
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Hd2dEnemyPixelPortrait(
                    enemyKey = profile.enemyKey,
                    enemyName = profile.displayName,
                    accentColor = tierColor,
                    discovered = entry.isEncountered,
                    size = 54.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = profile.displayName,
                            fontFamily = PixelifySansFamily,
                            fontSize = 14.sp,
                            color = if (entry.isEncountered) TextPrimary else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Surface(
                            color = tierColor.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, tierColor.copy(alpha = 0.8f)),
                            shape = ArcadePixelShapeSmall,
                        ) {
                            Text(
                                text = profile.visualTier.shortBadge,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tierColor,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            )
                        }
                    }
                    Text(
                        text = "${profile.faction.displayName} • ${profile.visualTier.displayLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${entry.completionPercent}%",
                        fontFamily = PixelifySansFamily,
                        fontSize = 14.sp,
                        color = if (entry.isFullyVerified) SuccessGreen else ArcadeNeonCyan,
                        fontWeight = FontWeight.Bold,
                    )
                    if (rewardClaimable) {
                        Text(
                            text = "CLAIMABLE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ArcadeNeonGold,
                        )
                    }
                }
            }

            ArcadeSegmentedBar(
                progress = (entry.completionPercent / 100f).coerceIn(0f, 1f),
                fillColor = if (entry.isFullyVerified) SuccessGreen else tierColor,
                segments = 12,
                height = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArchetypeBadgeRow(profile = profile.archetypeProfile, compact = true)
                Text(
                    text = if (entry.discoveredWeaknesses.isNotEmpty()) {
                        "Weak: ${entry.discoveredWeaknesses.joinToString(", ") { it.label }}"
                    } else if (entry.undiscoveredWeaknessCount > 0) {
                        "${entry.undiscoveredWeaknessCount} Hidden Weakness${if (entry.undiscoveredWeaknessCount == 1) "" else "es"}"
                    } else {
                        "No Weaknesses Logged"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (entry.discoveredWeaknesses.isNotEmpty()) DragonEmerald else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CodexEnemyDossierDetail(
    entry: ResolvedCodexEntry,
    claimedCodexRewards: List<String>,
    onClaimProfileReward: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = entry.profile
    val record = entry.record
    val rewardDef = remember(profile.enemyKey) { CombatCodexEngine.profileCompletionReward(profile) }
    val rewardClaimed = rewardDef.rewardKey in claimedCodexRewards
    val rewardClaimable = entry.isFullyVerified && !rewardClaimed
    var previewDifficulty by remember { mutableStateOf(StoryDifficulty.NORMAL) }
    val keyStatuses = listOf(
        StatusEffectType.STUN,
        StatusEffectType.SLEEP,
        StatusEffectType.BURN,
        StatusEffectType.POISON,
        StatusEffectType.ARMOR_BREAK,
        StatusEffectType.WEAKEN,
        StatusEffectType.ENERGY_DISRUPTION,
    )

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag("codex_detail_${profile.enemyKey}"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Identity & Research Progress Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArcadePanelDeep),
                border = BorderStroke(2.dp, profile.visualTier.accentColor),
                shape = ArcadePixelShapeMedium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Hd2dEnemyPixelPortrait(
                            enemyKey = profile.enemyKey,
                            enemyName = profile.displayName,
                            accentColor = profile.visualTier.accentColor,
                            discovered = entry.isEncountered,
                            size = 72.dp,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName,
                                fontFamily = PixelifySansFamily,
                                fontSize = 18.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${profile.faction.displayName} • ${profile.visualTier.displayLabel}" +
                                    if (profile.isRecurringBoss) " • Recurring Boss" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = profile.visualTier.accentColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = "${entry.completionPercent}%",
                            fontFamily = PixelifySansFamily,
                            fontSize = 20.sp,
                            color = if (entry.isFullyVerified) SuccessGreen else ArcadeNeonCyan,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    ArchetypeBadgeRow(profile = profile.archetypeProfile, compact = false)

                    ArcadeSegmentedBar(
                        progress = (entry.completionPercent / 100f).coerceIn(0f, 1f),
                        fillColor = if (entry.isFullyVerified) SuccessGreen else ArcadeNeonCyan,
                        segments = 14,
                        height = 8.dp,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Encounters: ${record.encounters}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                        Text(
                            text = "Defeats: ${record.defeats}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                        Text(
                            text = "Weaknesses: ${entry.discoveredWeaknesses.size}/${profile.hiddenWeaknesses.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DragonEmerald,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    // Profile 100% Completion Reward Row
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(
                            1.dp,
                            when {
                                rewardClaimed -> SuccessGreen
                                rewardClaimable -> MorphinGold
                                else -> BorderSteel
                            },
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "100% PROFILE RESEARCH REWARD",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = formatCodexRewardText(rewardDef),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            rewardDef.suitFormId?.let { suitId ->
                                CodexSuitRewardPreviewRow(suitFormId = suitId)
                            }
                            Button(
                                onClick = { onClaimProfileReward(rewardDef.rewardKey) },
                                enabled = rewardClaimable,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MorphinGold,
                                    contentColor = ObsidianVoid,
                                    disabledContainerColor = SteelElevated,
                                    disabledContentColor = TextSecondary,
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("codex_claim_${rewardDef.rewardKey}"),
                            ) {
                                Text(
                                    text = when {
                                        rewardClaimed -> "PROFILE REWARD CLAIMED"
                                        rewardClaimable -> "CLAIM 100% PROFILE REWARD"
                                        else -> "REACH 100% RESEARCH TO CLAIM"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Qualitative Resistances Card (LOW / MODERATE / HIGH / VERY HIGH — NEVER raw %)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "STATUS RESISTANCES (QUALITATIVE)",
                        style = MaterialTheme.typography.titleSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Resistances reduce status effectiveness rather than duration. Select a difficulty to inspect resistance shifts:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StoryDifficulty.entries.forEach { diff ->
                            val selected = previewDifficulty == diff
                            Surface(
                                onClick = { previewDifficulty = diff },
                                color = if (selected) diff.accentColor.copy(alpha = 0.22f) else CommandDeck,
                                border = BorderStroke(1.dp, if (selected) diff.accentColor else BorderSteel),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = diff.label.uppercase(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) diff.accentColor else TextSecondary,
                                    maxLines = 1,
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = BorderSteel.copy(alpha = 0.5f))
                    keyStatuses.forEach { status ->
                        val cat = CombatCodexCatalog.resistanceFor(
                            profile = profile,
                            status = status,
                            difficulty = previewDifficulty,
                        )
                        val catColor = when (cat) {
                            ResistanceCategory.LOW -> DragonEmerald
                            ResistanceCategory.MODERATE -> MorphinGold
                            ResistanceCategory.HIGH -> Color(0xFFFF8A65)
                            ResistanceCategory.VERY_HIGH -> RangerCrimson
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                StatusEffectIconBadge(type = status, compact = true)
                                Text(status.label, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                            Text(cat.displayLabel, style = MaterialTheme.typography.labelMedium, color = catColor, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // 3. Discovered Weaknesses Card (STRICTLY hides unconfirmed weaknesses!)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.dp, DragonEmerald.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "CONFIRMED WEAKNESSES",
                        style = MaterialTheme.typography.titleSmall,
                        color = DragonEmerald,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    if (entry.discoveredWeaknesses.isEmpty()) {
                        Text(
                            text = "No weaknesses confirmed yet. Trigger status vulnerabilities in combat to record them permanently.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    } else {
                        entry.discoveredWeaknesses.forEach { w ->
                            Surface(
                                color = DragonEmerald.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, DragonEmerald.copy(alpha = 0.75f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        StatusEffectIconBadge(type = w, compact = true)
                                        Text(
                                            text = w.label.uppercase(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DragonEmerald,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                    Text(
                                        text = w.counterplayHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary,
                                    )
                                }
                            }
                        }
                    }
                    if (entry.undiscoveredWeaknessCount > 0) {
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, BorderSteel),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.VisibilityOff, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${entry.undiscoveredWeaknessCount} Undiscovered Weakness${if (entry.undiscoveredWeaknessCount == 1) "" else "es"} — Hidden until confirmed in battle.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Abilities, Attack Patterns, Special Mechanics, Observed Behavior & Tactical Notes
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "ABILITIES & TACTICAL FIELD INTEL",
                        style = MaterialTheme.typography.titleSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    if (profile.abilities.isEmpty()) {
                        Text(
                            text = "Standard frontline unit — relies on straightforward strikes without complex special abilities.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    } else {
                        profile.abilities.forEach { abil ->
                            val observed = abil.id in record.observedAbilityIds || record.defeats > 0
                            Surface(
                                color = CommandDeck,
                                border = BorderStroke(1.dp, if (observed) CyberCyan.copy(alpha = 0.6f) else BorderSteel),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = if (observed) abil.name else "Unobserved Ability",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (observed) TextPrimary else TextMuted,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        Text(
                                            text = if (observed) "CD ${abil.cooldownTurns}T" else "UNVERIFIED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (observed) CyberCyan else TextMuted,
                                        )
                                    }
                                    Text(
                                        text = if (observed) abil.description else "Engage this adversary in combat to observe this ability.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (observed) TextSecondary else TextMuted,
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = BorderSteel.copy(alpha = 0.5f))

                    Text("ATTACK PATTERNS", style = MaterialTheme.typography.labelSmall, color = CyberCyan, fontWeight = FontWeight.ExtraBold)
                    profile.attackPatterns.forEach { pat ->
                        Text(
                            text = "• ${if (entry.isEncountered) pat else "Encounter unit to verify attack pattern"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (entry.isEncountered) TextPrimary else TextMuted,
                        )
                    }

                    if (profile.specialMechanics.isNotEmpty()) {
                        Text("SPECIAL MECHANICS", style = MaterialTheme.typography.labelSmall, color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                        profile.specialMechanics.forEach { mech ->
                            Text(
                                text = "• ${if (entry.isEncountered) mech else "Encounter unit to verify special mechanics"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (entry.isEncountered) TextPrimary else TextMuted,
                            )
                        }
                    }

                    Text("OBSERVED BEHAVIOR", style = MaterialTheme.typography.labelSmall, color = DragonEmerald, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = if (record.behaviorVerified || entry.isEncountered) {
                            profile.observedBehaviorSummary
                        } else {
                            "Engage this unit in battle to log behavioral telemetry."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (entry.isEncountered) TextSecondary else TextMuted,
                    )

                    Text("TACTICAL NOTES", style = MaterialTheme.typography.labelSmall, color = ShadowViolet, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = profile.tacticalNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun CodexFactionsTab(
    summaryEntries: List<ResolvedCodexEntry>,
    factionPercents: Map<EnemyFaction, Int>,
    claimedCodexRewards: List<String>,
    claimableFactionCount: Int,
    onClaimReward: (String) -> Unit,
    onClaimAllFactions: () -> Unit,
    onFilterByFaction: (EnemyFaction) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (claimableFactionCount > 0) {
            item(key = "codex_claim_all_factions_banner") {
                Button(
                    onClick = onClaimAllFactions,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MorphinGold,
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("codex_claim_all_factions"),
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "CLAIM ALL FACTION REWARDS ($claimableFactionCount)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
        items(EnemyFaction.entries, key = { it.id }) { faction ->
            val pct = factionPercents[faction] ?: 0
            val group = summaryEntries.filter { it.profile.faction == faction }
            val reward = CombatCodexEngine.factionCompletionReward(faction)
            val claimed = reward.rewardKey in claimedCodexRewards
            val claimable = pct >= 100 && !claimed
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(if (claimable) 1.5.dp else 1.dp, if (claimable) MorphinGold else faction.accentColor.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("codex_faction_${faction.id}"),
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
                                text = faction.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "${group.count { it.isEncountered }}/${group.size} Encountered • ${group.count { it.isFullyVerified }}/${group.size} Verified",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (pct >= 100) SuccessGreen else faction.accentColor,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                        color = faction.accentColor,
                        trackColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )

                    Text(
                        text = "100% Faction Reward: ${formatCodexRewardText(reward)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                    )
                    reward.suitFormId?.let { suitId ->
                        CodexSuitRewardPreviewRow(suitFormId = suitId)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            onClick = { onFilterByFaction(faction) },
                            color = CommandDeck,
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                Text(
                                    text = "VIEW DOSSIERS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                        Button(
                            onClick = { onClaimReward(reward.rewardKey) },
                            enabled = claimable,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MorphinGold,
                                contentColor = ObsidianVoid,
                                disabledContainerColor = SteelElevated,
                                disabledContentColor = TextSecondary,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("codex_claim_${reward.rewardKey}"),
                        ) {
                            Text(
                                text = when {
                                    claimed -> "CLAIMED"
                                    claimable -> "CLAIM 100%"
                                    else -> "LOCKED ($pct%)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodexMilestonesTab(
    summary: com.example.model.CodexResearchSummary,
    claimedCodexRewards: List<String>,
    claimableMilestoneCount: Int,
    onClaimReward: (String) -> Unit,
    onClaimAllMilestones: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (claimableMilestoneCount > 0) {
            item(key = "codex_claim_all_milestones_banner") {
                Button(
                    onClick = onClaimAllMilestones,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MorphinGold,
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("codex_claim_all_milestones"),
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "CLAIM ALL MILESTONES ($claimableMilestoneCount)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
        item {
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "RESEARCH COMPLETION MILESTONES",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Milestones grant existing upgrade resources (Power Coins, Crystals, Cores, Alloys, Keys, and Ranger Gems) — never direct combat stat boosts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        items(summary.milestones, key = { it.rewardKey }) { milestone ->
            val claimed = milestone.rewardKey in claimedCodexRewards
            val claimable = summary.overallPercent >= milestone.requiredPercent && !claimed
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(
                    width = if (claimable) 1.6.dp else 1.dp,
                    color = when {
                        claimed -> SuccessGreen
                        claimable -> MorphinGold
                        else -> BorderSteel
                    },
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("codex_milestone_${milestone.rewardKey}"),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = when {
                                    claimed -> Icons.Filled.CheckCircle
                                    claimable -> Icons.Filled.CardGiftcard
                                    else -> Icons.Filled.Lock
                                },
                                contentDescription = null,
                                tint = when {
                                    claimed -> SuccessGreen
                                    claimable -> MorphinGold
                                    else -> TextMuted
                                },
                                modifier = Modifier.size(22.dp),
                            )
                            Column {
                                Text(
                                    text = milestone.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = milestone.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                        Text(
                            text = "${summary.overallPercent.coerceAtMost(milestone.requiredPercent)}/${milestone.requiredPercent}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (summary.overallPercent >= milestone.requiredPercent) SuccessGreen else MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    Text(
                        text = formatCodexRewardText(milestone),
                        style = MaterialTheme.typography.labelMedium,
                        color = DragonEmerald,
                        fontWeight = FontWeight.Bold,
                    )
                    milestone.suitFormId?.let { suitId ->
                        CodexSuitRewardPreviewRow(suitFormId = suitId)
                    }

                    Button(
                        onClick = { onClaimReward(milestone.rewardKey) },
                        enabled = claimable,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MorphinGold,
                            contentColor = ObsidianVoid,
                            disabledContainerColor = SteelElevated,
                            disabledContentColor = TextSecondary,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("codex_claim_${milestone.rewardKey}"),
                    ) {
                        Text(
                            text = when {
                                claimed -> "MILESTONE CLAIMED"
                                claimable -> "CLAIM MILESTONE REWARD"
                                else -> "REACH ${milestone.requiredPercent}% RESEARCH"
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CodexFilterRowTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        color = MorphinGold,
        fontWeight = FontWeight.ExtraBold,
    )
}

@Composable
private fun CodexToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = CyberCyan.copy(alpha = 0.24f),
            selectedLabelColor = CyberCyan,
            containerColor = CommandDeck,
            labelColor = TextSecondary,
        ),
    )
}

@Composable
private fun ActiveFilterRemovableChip(
    label: String,
    onRemove: () -> Unit,
) {
    Surface(
        onClick = onRemove,
        color = CyberCyan.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, CyberCyan),
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = CyberCyan,
                fontWeight = FontWeight.Bold,
            )
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove filter $label",
                tint = CyberCyan,
                modifier = Modifier.size(13.dp),
            )
        }
    }
}

@Composable
private fun CodexSuitRewardPreviewRow(suitFormId: String) {
    val suit = com.example.model.BattlePassCatalog.getSuitForm(suitFormId) ?: return
    val rangerDef = com.example.model.GameCatalog.getRanger(suit.rangerId)
    Surface(
        color = ObsidianVoid.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, suit.trimAccent.copy(alpha = 0.75f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("codex_suit_preview_$suitFormId"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, suit.primaryAccent.copy(alpha = 0.75f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(48.dp),
            ) {
                com.example.ui.hd2d.Hd2dRangerSpritePreview(
                    rangerId = suit.rangerId,
                    rangerName = suit.name,
                    fallbackDef = rangerDef,
                    suitFormId = suit.id,
                    interactiveTapFlourish = false,
                    showPedestal = false,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = if (suit.isModeChangeForm) "MODE CHANGE: ${suit.name}" else suit.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "${rangerDef?.name ?: suit.rangerId} • ${suit.statSummary()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
        }
    }
}

private fun formatCodexRewardText(reward: CodexRewardDef): String = buildList {
    reward.suitFormId?.let { suitId ->
        val suit = com.example.model.BattlePassCatalog.getSuitForm(suitId)
        val suitName = suit?.name ?: suitId
        val prefix = if (suit?.isModeChangeForm == true) "Mode Change: " else ""
        add("$prefix$suitName")
    }
    if (reward.coins > 0) add("${reward.coins} Coins")
    if (reward.crystals > 0) add("${reward.crystals} Crystals")
    if (reward.upgradeCores > 0) add("${reward.upgradeCores} Cores")
    if (reward.zordAlloys > 0) add("${reward.zordAlloys} Alloys")
    if (reward.supplyKeys > 0) add("${reward.supplyKeys} Keys")
    if (reward.gemAmount > 0 && reward.gemColor != null && reward.gemTier != null) {
        add("${reward.gemAmount}x ${reward.gemColor.label} ${reward.gemTier.shortLabel}")
    }
}.joinToString(" • ")
