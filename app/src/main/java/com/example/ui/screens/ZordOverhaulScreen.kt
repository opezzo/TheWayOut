package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.ui.window.Dialog
import com.example.model.ProfileCatalog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.combat.ZordArtPreview
import com.example.model.ArchetypeCatalog
import com.example.model.AuricConquerorRules
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.OwnedZord
import com.example.model.TerraVentureCatalog
import com.example.model.ZordCollectionCatalog
import com.example.model.ZordCollectionCategory
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordDef
import com.example.model.ZordDeploymentPolicy
import com.example.model.ZordMaterialCatalog
import com.example.model.ZordPartnershipCatalog
import com.example.model.ZordStarAndPrestigeCatalog
import com.example.model.ZordSynergyCatalog
import com.example.model.ZordTeamBonusEngine
import com.example.model.ZordTransformationCatalog
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.EarthPrimeBladeStyle
import com.example.ui.components.EarthPrimeBladesContainer
import com.example.ui.state.ZordsUiTempState
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.SteelElevated
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData
import kotlinx.coroutines.delay

enum class ZordOverhaulSection(val label: String) {
    OVERVIEW("Overview"),
    STATISTICS("Statistics"),
    UPGRADES("Upgrades"),
    ABILITIES("Abilities"),
    COMBINATIONS("Combinations"),
}

enum class ZordRosterSortOption(val label: String) {
    POWER("Power"),
    RANK("Rank"),
    STARS("Star Rank"),
    NAME("Name"),
}

enum class ZordRosterFilterOption(val label: String) {
    ALL("All Machines"),
    UNLOCKED("Unlocked Only"),
    ZORDS_ONLY("Regular Zords"),
    MEGAZORDS_ONLY("Megazords"),
}

@Composable
fun ZordOverhaulScreen(
    data: GameDashboardData,
    onSetActiveZord: (String) -> Unit,
    onSetActiveCombinedZord: (String) -> Unit,
    onUpgradeZord: (String, String) -> Unit,
    onUpgradeZordComponent: (String, String) -> Unit = { _, _ -> },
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
    val defaultZordId = data.profile.activeZordId.takeIf { GameCatalog.getZord(it) != null }
        ?: GameCatalog.zords.first().id
    var localSelectedZordId by rememberSaveable { mutableStateOf(defaultZordId) }
    var localSelectedComponentId by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedZordId = sessionState?.selectedZordId?.takeIf { GameCatalog.getZord(it) != null }
        ?: localSelectedZordId
    val selectedComponentId = if (sessionState != null) sessionState.selectedComponentId else localSelectedComponentId

    var activeModalSection by rememberSaveable { mutableStateOf<ZordOverhaulSection?>(null) }
    var showPartnershipDialog by rememberSaveable { mutableStateOf(false) }
    var showQuickJumpDialog by rememberSaveable { mutableStateOf(false) }
    var showAuraSelectorDialog by rememberSaveable { mutableStateOf(false) }
    var showCarrierConfigDialog by rememberSaveable { mutableStateOf(false) }
    var animatingCombinationId by remember { mutableStateOf<String?>(null) }

    fun setSelectedZordId(newId: String) {
        localSelectedZordId = newId
        localSelectedComponentId = null
        onUpdateSession { it.copy(selectedZordId = newId, selectedComponentId = null) }
    }

    fun setSelectedComponentId(newCompId: String?) {
        localSelectedComponentId = newCompId
        onUpdateSession { it.copy(selectedComponentId = newCompId) }
    }

    var zordSortOption by rememberSaveable { mutableStateOf(ZordRosterSortOption.POWER) }
    var zordFilterOption by rememberSaveable { mutableStateOf(ZordRosterFilterOption.ALL) }
    var zordSortMenuExpanded by remember { mutableStateOf(false) }

    fun sortAndFilterZords(list: List<ZordDef>): List<ZordDef> {
        val filtered = list.filter { def ->
            val owned = data.zords.find { it.zordId == def.id }
            val isMega = ZordCollectionCatalog.categoryFor(def.id) == ZordCollectionCategory.MEGAZORD
            when (zordFilterOption) {
                ZordRosterFilterOption.ALL -> true
                ZordRosterFilterOption.UNLOCKED -> owned?.unlocked == true
                ZordRosterFilterOption.ZORDS_ONLY -> !isMega
                ZordRosterFilterOption.MEGAZORDS_ONLY -> isMega
            }
        }
        return when (zordSortOption) {
            ZordRosterSortOption.POWER -> filtered.sortedWith(
                compareByDescending<ZordDef> { def -> data.zords.find { it.zordId == def.id }?.unlocked == true }
                    .thenByDescending { def ->
                        val owned = data.zords.find { it.zordId == def.id }
                        ZordMaterialCatalog.computeDetailedBreakdown(def, owned, data.profile.squadIds).metrics.lastOrNull()?.currentValue ?: 0
                    }
                    .thenBy { it.name },
            )
            ZordRosterSortOption.RANK -> filtered.sortedWith(
                compareByDescending<ZordDef> { def -> data.zords.find { it.zordId == def.id }?.unlocked == true }
                    .thenByDescending { def -> (data.zords.find { it.zordId == def.id }?.level ?: 1L).toInt() }
                    .thenBy { it.name },
            )
            ZordRosterSortOption.STARS -> filtered.sortedWith(
                compareByDescending<ZordDef> { def -> data.zords.find { it.zordId == def.id }?.unlocked == true }
                    .thenByDescending { def ->
                        val owned = data.zords.find { it.zordId == def.id }
                        ZordStarAndPrestigeCatalog.effectiveStars(owned)
                    }
                    .thenBy { it.name },
            )
            ZordRosterSortOption.NAME -> filtered.sortedBy { it.name.lowercase() }
        }
    }

    val sortedZords = remember(data.zords, data.profile.squadIds, zordSortOption, zordFilterOption) {
        sortAndFilterZords(GameCatalog.zords)
    }
    val selectedZordIndex = remember(sortedZords, selectedZordId) {
        sortedZords.indexOfFirst { it.id == selectedZordId }.let { if (it >= 0) it else 0 }
    }
    val selectedDef = sortedZords.getOrElse(selectedZordIndex) {
        GameCatalog.getZord(selectedZordId) ?: GameCatalog.zords.first()
    }
    val selectedOwned = remember(selectedDef.id, data.zords) {
        data.zords.find { it.zordId == selectedDef.id }
    }
    val selectedDetailed = remember(selectedDef, selectedOwned, data.profile.squadIds) {
        ZordMaterialCatalog.computeDetailedBreakdown(selectedDef, selectedOwned, data.profile.squadIds)
    }
    val selectedCockpit = remember(selectedDef, data.profile.squadIds) {
        ZordSynergyCatalog.evaluatePassive(selectedDef, data.profile.squadIds)
    }
    val selectedStarPrestige = remember(selectedDef.id, selectedOwned) {
        ZordStarAndPrestigeCatalog.evaluateBonuses(selectedDef.id, selectedOwned)
    }
    val activeAuraId = remember(selectedDef.id, data.profile.equippedZordAuras, data.profile.equippedZordCosmeticId) {
        ProfileCatalog.effectiveAuraForZord(data.profile, selectedDef.id)
    }
    val activeAuraDef = remember(activeAuraId) {
        if (!ProfileCatalog.isDefaultOrEmptyAuraId(activeAuraId)) ProfileCatalog.getCosmetic(activeAuraId) else null
    }
    val activeAuraLabel = remember(activeAuraDef, activeAuraId) {
        when {
            ProfileCatalog.isDefaultOrEmptyAuraId(activeAuraId) -> "Standard (None)"
            activeAuraDef != null -> activeAuraDef.name
            else -> "Standard (None)"
        }
    }
    val activeSquadronIds = remember(data.profile.multiZordIds, data.profile.activeZordId) {
        data.profile.multiZordIds
            .filter { GameCatalog.getZord(it) != null || ZordCombinationCatalog.getCombination(it) != null }
            .distinct()
            .take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
            .ifEmpty { listOf(data.profile.activeZordId) }
    }
    val teamBonus = remember(activeSquadronIds) {
        ZordTeamBonusEngine.evaluateTeam(activeSquadronIds)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .padding(horizontal = 8.dp, vertical = 5.dp)
            .testTag("zord_overhaul_screen"),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // Compact Zord & Megazord Header + Single-Line Sort/Filter Dropdown directly on top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "ZORD & MEGAZORD COMMAND BAY",
                style = MaterialTheme.typography.titleMedium,
                color = MorphinGold,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    CanonicalResourceIcon(kind = CanonicalResourceKind.ZORD_ALLOY_XA, size = 14.dp)
                    Text(
                        text = "${data.profile.zordAlloys}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DragonEmerald,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    CanonicalResourceIcon(kind = CanonicalResourceKind.UPGRADE_CORES, size = 14.dp)
                    Text(
                        text = "${data.profile.upgradeCores}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }

        // Unified Zord Sort & Filter Dropdown
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
        ) {
            Surface(
                onClick = { zordSortMenuExpanded = true },
                color = SteelSurface,
                border = BorderStroke(
                    1.dp,
                    if (zordFilterOption != ZordRosterFilterOption.ALL) CyberCyan else MorphinGold.copy(alpha = 0.75f),
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("zord_sort_dropdown"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Sort,
                            contentDescription = "Sort and filter Zords",
                            tint = MorphinGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Sort: ${zordSortOption.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (zordFilterOption != ZordRosterFilterOption.ALL) {
                            Surface(
                                color = CyberCyan.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, CyberCyan),
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = zordFilterOption.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = "${sortedZords.size} MACHINES",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = "Open Zord sort and filter menu",
                        tint = MorphinGold,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            DropdownMenu(
                expanded = zordSortMenuExpanded,
                onDismissRequest = { zordSortMenuExpanded = false },
                containerColor = SteelElevated,
                modifier = Modifier.widthIn(min = 210.dp),
            ) {
                Text(
                    text = "SORT BY",
                    style = MaterialTheme.typography.labelSmall,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
                ZordRosterSortOption.entries.forEach { opt ->
                    val selected = zordSortOption == opt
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
                            zordSortOption = opt
                            zordSortMenuExpanded = false
                        },
                        modifier = Modifier.testTag("zord_sort_${opt.name.lowercase()}"),
                    )
                }

                Text(
                    text = "FILTER BY",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
                ZordRosterFilterOption.entries.forEach { filt ->
                    val selected = zordFilterOption == filt
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = filt.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) CyberCyan else TextPrimary,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = CyberCyan,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        },
                        onClick = {
                            zordFilterOption = filt
                            zordSortMenuExpanded = false
                        },
                        modifier = Modifier.testTag("zord_filter_${filt.name.lowercase()}"),
                    )
                }
            }
        }

        if (sortedZords.isEmpty()) {
            Surface(
                color = SteelSurface,
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "No Zords match this filter.",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { zordFilterOption = ZordRosterFilterOption.ALL },
                        colors = ButtonDefaults.buttonColors(containerColor = MorphinGold, contentColor = ObsidianVoid),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("SHOW ALL MACHINES", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        } else {
            // Full Xbox 360-Style Blades for Each Zord directly below Sort Dropdown,
            // with the slim Navigation Banner resting underneath the Zord cards.
            EarthPrimeBladesContainer(
                items = sortedZords,
                selectedIndex = selectedZordIndex,
                onSelectIndex = { idx -> setSelectedZordId(sortedZords[idx].id) },
                compactChrome = true,
                showSelectorPills = false,
                navBarAtBottom = true,
                onCenterIndicatorClick = { showQuickJumpDialog = true },
                testTagPrefix = "zord",
                styleFor = { zDef ->
                    val zOwned = data.zords.find { it.zordId == zDef.id }
                    val zEquipped = data.profile.activeZordId == zDef.id && data.profile.activeCombinedZordId.isBlank()
                    zordCardBladeStyle(
                        def = zDef,
                        owned = zOwned,
                        isEquipped = zEquipped,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { zDef, _, contentModifier ->
                val zOwned = remember(zDef.id, data.zords) {
                    data.zords.find { it.zordId == zDef.id }
                }
                val zIsEquipped = data.profile.activeZordId == zDef.id && data.profile.activeCombinedZordId.isBlank()
                val zUnlocked = zOwned?.unlocked == true
                val zRank = (zOwned?.level ?: 1L).toInt()
                val zShards = zOwned?.shards ?: 0L
                val zDetailed = remember(zDef, zOwned, data.profile.squadIds) {
                    ZordMaterialCatalog.computeDetailedBreakdown(zDef, zOwned, data.profile.squadIds)
                }
                val zCockpit = remember(zDef, data.profile.squadIds) {
                    ZordSynergyCatalog.evaluatePassive(zDef, data.profile.squadIds)
                }
                val zNineStats = remember(zDef, zOwned, zCockpit) {
                    ZordSynergyCatalog.computeStats(zDef, zOwned, zCockpit)
                }
                val zCategory = remember(zDef.id) { ZordCollectionCatalog.categoryFor(zDef.id) }
                val zArchetype = remember(zDef.id) { ArchetypeCatalog.profileForZord(zDef.id) }
                val zCompBonus = remember(zDef.id, zOwned) { ZordComponentCatalog.aggregateBonuses(zDef.id, zOwned) }
                val zCompDefs = remember(zDef.id) { ZordComponentCatalog.componentsFor(zDef.id) }
                val zTotalCompLevels = remember(zCompDefs, zOwned) {
                    zCompDefs.sumOf { ZordComponentCatalog.componentLevel(zOwned, it.id) }
                }
                val zMaxCompLevels = remember(zCompDefs) { zCompDefs.sumOf { it.maxLevel } }
                val zStarColor = remember(zDetailed.prestigeLevel) {
                    ZordStarAndPrestigeCatalog.starColorForPrestige(zDetailed.prestigeLevel)
                }
                val zTransformSpec = remember(zDef.id) { ZordTransformationCatalog.specFor(zDef.id) }
                val zActiveForm = remember(zDef.id, zOwned?.selectedFormId) {
                    ZordTransformationCatalog.activeFormFor(zDef.id, zOwned)
                }
                val zCombatProfile = remember(zDef.id, zActiveForm?.formId) {
                    ZordCombatReworkCatalog.profileFor(zDef.id, zActiveForm?.formId)
                }
                val zPartnership = remember(zDef.id) { ZordPartnershipCatalog.partnershipForZord(zDef.id) }
                val zFormationAvailable = remember(zDef.id, data.profile.squadIds) {
                    AuricConquerorRules.isAvailableForFormation(zDef.id, data.profile.squadIds)
                }
                val zFormationReason = remember(zDef.id, data.profile.squadIds) {
                    AuricConquerorRules.unavailabilityReason(zDef.id, data.profile.squadIds)
                }
                val zPowerRating = zDetailed.metrics.lastOrNull()?.currentValue ?: zNineStats.power

                Column(
                    modifier = contentModifier
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 2.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zord_hangar_card_${zDef.id}"),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        // 1. Compact Hero Showcase Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                color = ObsidianVoid,
                                border = BorderStroke(
                                    width = 1.6.dp,
                                    color = if (zIsEquipped) MorphinGold else zDef.color.copy(alpha = 0.85f),
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(96.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    ObsidianVoid,
                                                    zDef.color.copy(alpha = 0.28f),
                                                    ObsidianVoid,
                                                ),
                                            ),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ZordArtPreview(
                                        zordId = zDef.id,
                                        zordName = zDef.name,
                                        primaryColor = zDef.color,
                                        accentColor = zDef.accentColor,
                                        formId = zOwned?.selectedFormId.orEmpty(),
                                        modifier = Modifier.size(88.dp),
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Surface(
                                        color = zDef.season.accent.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, zDef.season.accent.copy(alpha = 0.8f)),
                                        shape = RoundedCornerShape(5.dp),
                                    ) {
                                        Text(
                                            text = zDef.season.badgeCode,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = zDef.season.accent,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp),
                                        )
                                    }
                                    ArchetypeBadgeRow(profile = zArchetype, compact = true)
                                }

                                Text(
                                    text = buildString {
                                        append(zCategory.title.dropLast(1))
                                        append(" • ")
                                        append(zDef.role)
                                        if (zActiveForm != null) {
                                            append(" • ")
                                            append(zActiveForm.shortLabel)
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                OutlinedButton(
                                    onClick = { showAuraSelectorDialog = true },
                                    border = BorderStroke(1.dp, activeAuraDef?.accentColor ?: MorphinGold),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = (activeAuraDef?.accentColor ?: MorphinGold).copy(alpha = 0.12f),
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp),
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .testTag("zord_aura_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = activeAuraDef?.accentColor ?: MorphinGold,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "AURA: ${activeAuraDef?.name?.uppercase() ?: "STANDARD (NONE)"}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = activeAuraDef?.accentColor ?: MorphinGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                if (zUnlocked) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        (1..ZordStarAndPrestigeCatalog.MAX_ZORD_STARS).forEach { idx ->
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = if (idx <= zDetailed.stars) zStarColor else BorderSteel.copy(alpha = 0.45f),
                                                modifier = Modifier.size(13.dp),
                                            )
                                        }
                                        if (zDetailed.prestigeLevel > 0) {
                                            Text(
                                                text = " • ${ZordStarAndPrestigeCatalog.prestigeBadgeText(zDetailed.prestigeLevel)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = zStarColor,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Rank $zRank/100 • PWR $zPowerRating • +${zDetailed.reactorChargePerTurn} CHG",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DragonEmerald,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                } else {
                                    Text(
                                        text = "Assembly Shards: $zShards / ${zDef.unlockShards}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MorphinGold,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        // 2. Compact 2-Tile Telemetry Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                color = CommandDeck,
                                border = BorderStroke(1.dp, BorderSteel),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1.1f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalArrangement = Arrangement.spacedBy(1.dp),
                                ) {
                                    Text("COMBAT TELEMETRY", fontSize = 8.sp, color = TextSecondary, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        text = "HP ${zNineStats.nineStats.hp} • ATK ${zNineStats.nineStats.attack} • DEF ${zNineStats.nineStats.defense} • SPD ${zNineStats.nineStats.speed}",
                                        fontSize = 9.sp,
                                        color = CyberCyan,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Surface(
                                color = CommandDeck,
                                border = BorderStroke(1.dp, BorderSteel),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(0.9f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalArrangement = Arrangement.spacedBy(1.dp),
                                ) {
                                    Text("FRAME & PARTS", fontSize = 8.sp, color = TextSecondary, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        text = "Core T${zOwned?.reactorTier ?: 1} • Hull T${zOwned?.chassisTier ?: 1} • Lv.$zTotalCompLevels/$zMaxCompLevels (+${zCompBonus.atk}A)",
                                        fontSize = 9.sp,
                                        color = MorphinGold,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        // 3. Compact Interactive Link Chips (Partnership / Cockpit & Multi-Zord Squadron)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                onClick = { showPartnershipDialog = true },
                                color = CommandDeck,
                                border = BorderStroke(1.dp, if (zCockpit.isAnyActive) MorphinGold else BorderSteel),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("zord_partnership_chip_${zDef.id}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = if (zPartnership != null) "PARTNER PASSIVE ▸" else "COCKPIT LINK ▸",
                                        fontSize = 8.sp,
                                        color = if (zCockpit.isAnyActive) MorphinGold else TextSecondary,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = zPartnership?.passiveName ?: zCockpit.title,
                                        fontSize = 9.5.sp,
                                        color = if (zCockpit.isAnyActive) SuccessGreen else TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            Surface(
                                onClick = { activeModalSection = ZordOverhaulSection.COMBINATIONS },
                                color = CommandDeck,
                                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("zord_squadron_chip_${zDef.id}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = "SQUADRON (${activeSquadronIds.size}/3) ▸",
                                        fontSize = 8.sp,
                                        color = CyberCyan,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = teamBonus.title,
                                        fontSize = 9.5.sp,
                                        color = DragonEmerald,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        if (zDef.isCharacterGiantForm) {
                            val pairedRangerName = zDef.requiredFormationRangerId
                                ?.let { GameCatalog.getRanger(it)?.name }
                                ?: "Paired Ranger"
                            Surface(
                                color = if (zFormationAvailable) SuccessGreen.copy(alpha = 0.14f) else RangerCrimson.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, if (zFormationAvailable) SuccessGreen else RangerCrimson),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag(if (zDef.id == AuricConquerorRules.GIANT_ZORD_ID) "auric_giant_formation_status" else "giant_form_formation_status_${zDef.id}"),
                            ) {
                                Text(
                                    text = if (zFormationAvailable) {
                                        "GIANT FORM LINK ACTIVE • ${pairedRangerName.uppercase()} DEPLOYED"
                                    } else {
                                        zFormationReason ?: "Requires $pairedRangerName in active Ranger formation."
                                    },
                                    fontSize = 9.sp,
                                    color = if (zFormationAvailable) SuccessGreen else RangerCrimson,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                )
                            }
                        }

                        // 4. 2x2 Condensed Pop-Up Menu Action Grid
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ZordPopupMenuTile(
                                    title = "STATS",
                                    subtitle = "9-Stat & Metrics",
                                    icon = Icons.Filled.Shield,
                                    accentColor = CyberCyan,
                                    testTag = "zord_section_statistics",
                                    onClick = { activeModalSection = ZordOverhaulSection.STATISTICS },
                                    modifier = Modifier.weight(1f),
                                )
                                ZordPopupMenuTile(
                                    title = "UPGRADES",
                                    subtitle = "Parts, Rank & ★",
                                    icon = Icons.Filled.Build,
                                    accentColor = MorphinGold,
                                    testTag = "zord_section_upgrades",
                                    onClick = { activeModalSection = ZordOverhaulSection.UPGRADES },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ZordPopupMenuTile(
                                    title = "SKILLS",
                                    subtitle = "${zCombatProfile.moves.size} Moves & Passives",
                                    icon = Icons.Filled.Bolt,
                                    accentColor = DragonEmerald,
                                    testTag = "zord_section_abilities",
                                    onClick = { activeModalSection = ZordOverhaulSection.ABILITIES },
                                    modifier = Modifier.weight(1f),
                                )
                                ZordPopupMenuTile(
                                    title = "COMBOS",
                                    subtitle = "Squadron & R100",
                                    icon = Icons.Filled.AutoAwesome,
                                    accentColor = RangerCrimson,
                                    testTag = "zord_section_combinations",
                                    onClick = { activeModalSection = ZordOverhaulSection.COMBINATIONS },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        // 4b. Dedicated Carrier Configuration Button (Artillatron, Tor, Pyramidas)
                        val selectedCarrierSpec = com.example.model.CarrierZordCatalog.specFor(zDef.id)
                        if (selectedCarrierSpec != null) {
                            val savedCarrierConfigs = remember(data.profile.carrierConfigurations) {
                                com.example.model.CarrierZordCatalog.loadAllConfigurations(data.profile.carrierConfigurations)
                            }
                            val savedCfg = savedCarrierConfigs[zDef.id]
                            val assignedBayCount = savedCfg?.assignedZordIds?.size ?: 0
                            val activeCarrierBonus = com.example.model.CarrierZordCatalog.activeBonusFor(
                                carrierZordId = zDef.id,
                                configs = savedCarrierConfigs,
                                ownedZords = data.zords,
                            )
                            Surface(
                                onClick = { showCarrierConfigDialog = true },
                                color = selectedCarrierSpec.accentColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.3.dp, MorphinGold),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("open_carrier_config_${zDef.id}"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "CARRIER CONFIGURATION • $assignedBayCount/${selectedCarrierSpec.slots.size} BAYS",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MorphinGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = activeCarrierBonus?.let { "${it.title} (${it.summaryText})" }
                                                ?: "Assign compatible Zords to unlock Max Carrier Mode & ${selectedCarrierSpec.deployableDisplayName}",
                                            fontSize = 9.sp,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = "CONFIGURE →",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = CyberCyan,
                                    )
                                }
                            }
                        }

                        // 5. Primary Bottom Action Row (Equip + Optional Form Toggle, or Unlock/Master Notice)
                        if (zUnlocked) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Button(
                                    onClick = {
                                        if (data.profile.activeCombinedZordId.isNotBlank()) {
                                            onSetActiveCombinedZord("")
                                        }
                                        onSetActiveZord(zDef.id)
                                    },
                                    enabled = !zIsEquipped && zFormationAvailable,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            !zFormationAvailable -> BorderSteel
                                            zIsEquipped -> SuccessGreen
                                            else -> MorphinGold
                                        },
                                        contentColor = ObsidianVoid,
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("overhaul_equip_zord_${zDef.id}"),
                                ) {
                                    Text(
                                        text = when {
                                            !zFormationAvailable -> "REQUIRES AURIC"
                                            zIsEquipped -> "EQUIPPED AS ACTIVE"
                                            else -> "SET AS ACTIVE ZORD"
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                if (zTransformSpec != null && zActiveForm != null) {
                                    val nextForm = zTransformSpec.nextFormAfter(zActiveForm.formId)
                                    OutlinedButton(
                                        onClick = { onSetZordForm(zOwned, nextForm.formId) },
                                        border = BorderStroke(1.3.dp, nextForm.accentColor),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("zord_transform_toggle_${zDef.id}"),
                                    ) {
                                        Text(
                                            text = "→ ${nextForm.shortLabel.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = nextForm.accentColor,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        } else if (EarthPrimeCampaignCatalog.isAct3ReservedZord(zDef.id)) {
                            Surface(
                                color = CyberCyan.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, CyberCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "ACT III EVENT • UNLOCKS VIA ASTRO MEGASHIP EVENT AFTER ACT III",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        } else if (TerraVentureCatalog.exclusiveMasterSourceForZord(zDef.id) != null) {
                            val masterZordSource = TerraVentureCatalog.exclusiveMasterSourceForZord(zDef.id)!!
                            Surface(
                                color = MorphinGold.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, MorphinGold),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("zord_master_exclusive_notice_${zDef.id}"),
                            ) {
                                Text(
                                    text = "TERRA VENTURE • ${masterZordSource.master.masterName.uppercase()} LV.${masterZordSource.reward.requiredLevel} REWARD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                if (zDef.id == com.example.model.CarrierZordCatalog.PYRAMIDAS_ID) {
                                    Surface(
                                        color = MorphinGold.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, MorphinGold),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("pyramidas_exclusive_source_notice"),
                                    ) {
                                        Text(
                                            text = "EXCLUSIVE CHALLENGE DROP: King Mondo (Grid Dungeon — Challenge Mode Only) • $zShards / ${com.example.model.PyramidasAcquisitionPolicy.PYRAMIDAS_UNLOCK_GEMS} Pyramidas Gems",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MorphinGold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { (zShards.toFloat() / zDef.unlockShards.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    color = MorphinGold,
                                    trackColor = CommandDeck,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                )
                                Button(
                                    onClick = { onUpgradeZord(zDef.id, "unlock") },
                                    enabled = zShards >= zDef.unlockShards.toLong(),
                                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("unlock_zord_${zDef.id}"),
                                ) {
                                    Text(
                                        text = if (zShards >= zDef.unlockShards.toLong()) {
                                            "ASSEMBLE ${zDef.name.uppercase()}"
                                        } else if (zDef.id == com.example.model.CarrierZordCatalog.PYRAMIDAS_ID) {
                                            "NEED ${zDef.unlockShards - zShards} MORE PYRAMIDAS GEMS"
                                        } else {
                                            "NEED ${zDef.unlockShards - zShards} MORE SHARDS"
                                        },
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Pop-Up Modal Dialogs for Condensed Zord Details
    when (activeModalSection) {
        ZordOverhaulSection.STATISTICS -> ZordStatisticsDialog(
            selectedDef = selectedDef,
            selectedOwned = selectedOwned,
            detailed = selectedDetailed,
            cockpitPassive = selectedCockpit,
            starPrestigeBonus = selectedStarPrestige,
            onDismiss = { activeModalSection = null },
        )
        ZordOverhaulSection.UPGRADES -> ZordUpgradesDialog(
            selectedDef = selectedDef,
            selectedOwned = selectedOwned,
            selectedComponentId = selectedComponentId,
            onSelectComponentId = { setSelectedComponentId(it) },
            data = data,
            starPrestigeBonus = selectedStarPrestige,
            onUpgradeZord = onUpgradeZord,
            onUpgradeZordComponent = onUpgradeZordComponent,
            onDismiss = { activeModalSection = null },
        )
        ZordOverhaulSection.ABILITIES -> ZordAbilitiesDialog(
            selectedDef = selectedDef,
            selectedOwned = selectedOwned,
            starPrestigeBonus = selectedStarPrestige,
            data = data,
            onDismiss = { activeModalSection = null },
        )
        ZordOverhaulSection.COMBINATIONS -> ZordCombinationsAndSquadronDialog(
            selectedDef = selectedDef,
            selectedOwned = selectedOwned,
            data = data,
            onSelectZordId = { id -> setSelectedZordId(id) },
            onUpdateMultiZordLoadout = onUpdateMultiZordLoadout,
            onSetActiveCombinedZord = onSetActiveCombinedZord,
            onTriggerComboAnim = { comboId -> animatingCombinationId = comboId },
            onDismiss = { activeModalSection = null },
        )
        ZordOverhaulSection.OVERVIEW, null -> Unit
    }

    if (showPartnershipDialog) {
        ZordPartnershipDialog(
            selectedDef = selectedDef,
            selectedOwned = selectedOwned,
            cockpitPassive = selectedCockpit,
            starPrestigeBonus = selectedStarPrestige,
            data = data,
            onDismiss = { showPartnershipDialog = false },
        )
    }

    if (showQuickJumpDialog && sortedZords.isNotEmpty()) {
        ZordQuickJumpDialog(
            sortedZords = sortedZords,
            selectedZordId = selectedDef.id,
            activeZordId = data.profile.activeZordId,
            ownedZords = data.zords,
            onSelectZord = { id -> setSelectedZordId(id) },
            onDismiss = { showQuickJumpDialog = false },
        )
    }

    if (showCarrierConfigDialog) {
        val carrierSpec = com.example.model.CarrierZordCatalog.specFor(selectedDef.id)
        if (carrierSpec != null) {
            CarrierConfigurationDialog(
                spec = carrierSpec,
                data = data,
                onValidateConfig = onValidateCarrierConfiguration,
                onSaveConfig = onSaveCarrierConfiguration,
                onDismiss = { showCarrierConfigDialog = false },
            )
        } else {
            showCarrierConfigDialog = false
        }
    }

    if (showAuraSelectorDialog) {
        ZordAuraSelectorDialog(
            selectedDef = selectedDef,
            activeAuraId = activeAuraId,
            data = data,
            onEquipAura = { auraId ->
                onEquipZordAura(selectedDef.id, auraId)
            },
            onDismiss = { showAuraSelectorDialog = false },
        )
    }

    val activeComboAnim = animatingCombinationId?.let { ZordCombinationCatalog.getCombination(it) }
    if (activeComboAnim != null) {
        val infinite = rememberInfiniteTransition(label = "megazordComboAnim")
        val pulse by infinite.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "megazordComboPulse",
        )
        LaunchedEffect(activeComboAnim.id) {
            delay(2600L)
            animatingCombinationId = null
        }
        AlertDialog(
            onDismissRequest = { animatingCombinationId = null },
            containerColor = ObsidianVoid,
            title = {
                Text(
                    text = "MEGAZORD COMBINATION ENGAGED!",
                    style = MaterialTheme.typography.titleMedium,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ZordArtPreview(
                        zordId = activeComboAnim.id,
                        zordName = activeComboAnim.name,
                        primaryColor = activeComboAnim.primaryColor,
                        accentColor = activeComboAnim.accentColor,
                        modifier = Modifier
                            .size(164.dp)
                            .scale(pulse),
                    )
                    Text(
                        text = activeComboAnim.name.uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = activeComboAnim.accentColor,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = activeComboAnim.subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan,
                    )
                    Text(
                        text = activeComboAnim.finisher.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = DragonEmerald,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { animatingCombinationId = null }) {
                    Text("DEPLOY", color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                }
            },
        )
    }
}

@Composable
private fun ZordPopupMenuTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        color = CommandDeck,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.72f)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(7.dp),
                modifier = Modifier.size(30.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = PixelifySansFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    fontSize = 9.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun zordCardBladeStyle(
    def: ZordDef,
    owned: OwnedZord?,
    isEquipped: Boolean,
): EarthPrimeBladeStyle {
    val unlocked = owned?.unlocked == true
    val rank = (owned?.level ?: 1L).toInt()
    val stars = (owned?.stars ?: 1L).toInt().coerceIn(1, ZordStarAndPrestigeCatalog.MAX_ZORD_STARS)
    val shards = owned?.shards ?: 0L
    val readyToAssemble = !unlocked &&
        !EarthPrimeCampaignCatalog.isAct3ReservedZord(def.id) &&
        TerraVentureCatalog.exclusiveMasterSourceForZord(def.id) == null &&
        shards >= def.unlockShards.toLong()

    val badge = when {
        isEquipped -> "ACTIVE • R$rank • ${stars}★"
        unlocked -> "R$rank/100 • ${stars}★"
        EarthPrimeCampaignCatalog.isAct3ReservedZord(def.id) -> "ACT III"
        TerraVentureCatalog.exclusiveMasterSourceForZord(def.id) != null -> "TERRA VENTURE"
        else -> "$shards/${def.unlockShards} SHARDS"
    }

    val topTint = lerp(Color(0xFF141B2B), def.color, 0.22f)
    val midTint = lerp(Color(0xFF0E1420), def.color, 0.10f)

    return EarthPrimeBladeStyle(
        tagSuffix = def.id,
        verticalTabLabel = shortZordTabLabel(def.name),
        headerTitle = def.name,
        headerBadge = badge,
        accentColor = if (isEquipped) MorphinGold else def.color,
        secondaryAccent = def.accentColor,
        bodyTopColor = topTint,
        bodyMidColor = midTint,
        bodyBottomColor = ObsidianVoid,
        hasAlertDot = isEquipped || readyToAssemble,
    )
}

private fun shortZordTabLabel(name: String): String {
    val compact = name
        .replace(" Megazord", " MZ", ignoreCase = true)
        .replace(" Galactazord", " GZ", ignoreCase = true)
        .replace(" Battle Mode", " BM", ignoreCase = true)
    return if (compact.length <= 13) compact else compact.take(12).trimEnd() + "…"
}

@Composable
fun ZordAuraSelectorDialog(
    selectedDef: ZordDef,
    activeAuraId: String,
    data: GameDashboardData,
    onEquipAura: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val stats = remember(data.profile, data.rangers, data.zords) {
        ProfileCatalog.computeStats(data.profile, data.rangers, data.zords)
    }
    val allZordAuras = remember(selectedDef.id) {
        ProfileCatalog.zordAuraCatalog.filter {
            it.id != ProfileCatalog.DEFAULT_ZORD_AURA_ID && it.isCompatibleWithZord(selectedDef.id)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ObsidianVoid,
            border = BorderStroke(1.5.dp, MorphinGold),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("zord_aura_selector_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header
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
                        Surface(
                            shape = CircleShape,
                            color = MorphinGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, MorphinGold),
                            modifier = Modifier.size(32.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MorphinGold,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "${selectedDef.name.uppercase()} • AURA",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Persistent Mecha Energy Aura (Visual Only)",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("close_zord_aura_dialog"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                HorizontalDivider(color = BorderSteel.copy(alpha = 0.5f), thickness = 1.dp)

                // Scrollable list of auras
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Item 0: Default / Unequip option
                    item {
                        val isDefaultEquipped = ProfileCatalog.isDefaultOrEmptyAuraId(activeAuraId)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDefaultEquipped) MorphinGold.copy(alpha = 0.08f) else SteelSurface.copy(alpha = 0.4f),
                            border = BorderStroke(
                                width = if (isDefaultEquipped) 1.5.dp else 1.dp,
                                color = if (isDefaultEquipped) MorphinGold else BorderSteel.copy(alpha = 0.5f),
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Standard (None)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = "Restore default factory chassis appearance with zero external aura effects.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (isDefaultEquipped) {
                                    Surface(
                                        color = SuccessGreen.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, SuccessGreen),
                                        shape = RoundedCornerShape(6.dp),
                                    ) {
                                        Text(
                                            text = "ACTIVE",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SuccessGreen,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            onEquipAura("none")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CommandDeck),
                                        border = BorderStroke(1.dp, BorderSteel),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("unequip_zord_aura_button"),
                                    ) {
                                        Text(
                                            text = "RESTORE DEFAULT AURA",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Available specific auras
                    items(allZordAuras) { aura ->
                        val isUnlocked = ProfileCatalog.isZordAuraUnlocked(aura, data.profile, stats)
                        val isEquipped = !ProfileCatalog.isDefaultOrEmptyAuraId(activeAuraId) && activeAuraId == aura.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isEquipped -> aura.accentColor.copy(alpha = 0.12f)
                                isUnlocked -> SteelSurface.copy(alpha = 0.5f)
                                else -> ObsidianVoid.copy(alpha = 0.6f)
                            },
                            border = BorderStroke(
                                width = if (isEquipped) 1.5.dp else 1.dp,
                                color = when {
                                    isEquipped -> aura.accentColor
                                    isUnlocked -> aura.accentColor.copy(alpha = 0.6f)
                                    else -> BorderSteel.copy(alpha = 0.35f)
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("zord_aura_item_${aura.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    // Visual color swatch discs
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(aura.accentColor, aura.secondaryColor, Color.Transparent),
                                                ),
                                            ),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = aura.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isUnlocked) TextPrimary else TextSecondary,
                                        )
                                        Text(
                                            text = aura.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (!isUnlocked) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(top = 2.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = null,
                                                    tint = MorphinGold,
                                                    modifier = Modifier.size(11.dp),
                                                )
                                                Text(
                                                    text = aura.unlockHint,
                                                    fontSize = 8.5.sp,
                                                    color = MorphinGold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                when {
                                    isEquipped -> {
                                        Surface(
                                            color = SuccessGreen.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, SuccessGreen),
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = "EQUIPPED",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = SuccessGreen,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                    isUnlocked -> {
                                        Button(
                                            onClick = { onEquipAura(aura.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = aura.accentColor),
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.testTag("equip_aura_${aura.id}"),
                                        ) {
                                            Text(
                                                text = "EQUIP",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ObsidianVoid,
                                            )
                                        }
                                    }
                                    else -> {
                                        Surface(
                                            color = SteelElevated.copy(alpha = 0.5f),
                                            border = BorderStroke(1.dp, BorderSteel.copy(alpha = 0.5f)),
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = "LOCKED",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextSecondary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = SteelElevated),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("DONE", fontWeight = FontWeight.Bold, color = TextPrimary)
                }
            }
        }
    }
}
