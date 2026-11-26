package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stars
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.combat.ZordArtPreview
import com.example.model.ArchetypeCatalog
import com.example.model.AuricConquerorRules
import com.example.model.GameCatalog
import com.example.model.MegazordActionCategory
import com.example.model.OwnedZord
import com.example.model.ZordCollectionCatalog
import com.example.model.ZordCollectionCategory
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordDef
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordPartnershipCatalog
import com.example.model.ZordStarAndPrestigeCatalog
import com.example.model.ZordMaterialCatalog
import com.example.model.ZordMaterialId
import com.example.model.ZordSynergyCatalog
import com.example.model.ZordTransformationCatalog
import com.example.model.ZordUpgradeKind
import com.example.ui.components.NineStatGridPanel
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.hd2d.Hd2dZordComponentArtwork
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
import kotlin.math.roundToInt

enum class ZordOverhaulSection(val label: String) {
    OVERVIEW("Overview"),
    STATISTICS("Statistics"),
    UPGRADES("Upgrades"),
    ABILITIES("Abilities"),
    COMBINATIONS("Combinations"),
    MATERIALS("Materials"),
}

@Composable
fun ZordOverhaulScreen(
    data: GameDashboardData,
    onSetActiveZord: (String) -> Unit,
    onSetActiveCombinedZord: (String) -> Unit,
    onUpgradeZord: (String, String) -> Unit,
    onUpgradeZordComponent: (String, String) -> Unit = { _, _ -> },
    onSetZordForm: (OwnedZord, String) -> Unit = { _, _ -> },
) {
    var selectedZordId by rememberSaveable {
        mutableStateOf(
            data.profile.activeZordId.takeIf { GameCatalog.getZord(it) != null }
                ?: GameCatalog.zords.first().id,
        )
    }
    var selectedSection by rememberSaveable { mutableStateOf(ZordOverhaulSection.OVERVIEW) }
    var selectedComponentId by rememberSaveable { mutableStateOf<String?>(null) }
    var showInventoryDrawer by rememberSaveable { mutableStateOf(false) }
    var animatingCombinationId by remember { mutableStateOf<String?>(null) }

    val selectedDef = remember(selectedZordId) {
        GameCatalog.getZord(selectedZordId) ?: GameCatalog.zords.first()
    }
    val selectedOwned = remember(selectedDef.id, data.zords) {
        data.zords.find { it.zordId == selectedDef.id }
    }
    val isEquipped = data.profile.activeZordId == selectedDef.id && data.profile.activeCombinedZordId.isBlank()
    val detailed = remember(selectedDef, selectedOwned, data.profile.squadIds) {
        ZordMaterialCatalog.computeDetailedBreakdown(selectedDef, selectedOwned, data.profile.squadIds)
    }
    val cockpitPassive = remember(selectedDef, data.profile.squadIds) {
        ZordSynergyCatalog.evaluatePassive(selectedDef, data.profile.squadIds)
    }
    val shardStatus = remember(selectedDef, selectedOwned) {
        ZordMasteryCatalog.evaluateShardCollection(selectedDef, selectedOwned)
    }
    val starPrestigeBonus = remember(selectedDef.id, selectedOwned) {
        ZordStarAndPrestigeCatalog.evaluateBonuses(selectedDef.id, selectedOwned)
    }
    val individualZords = remember { ZordCollectionCatalog.individualZords() }
    val megazordRoster = remember { ZordCollectionCatalog.megazords() }
    val activeCosmeticLabel = remember(data.profile.equippedZordCosmeticId) {
        when (data.profile.equippedZordCosmeticId) {
            "zord_skin_obsidian_gold" -> "Obsidian-Gold Coating"
            "zord_skin_prism_overdrive" -> "Prismatic Overdrive Trim"
            else -> "Factory Morphin Alloy"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("zord_overhaul_screen"),
    ) {
        // Pinned Frequent Currency Bar + Expandable Categorized Material Inventory
        Surface(
            color = CommandDeck,
            border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("zord_pinned_currency_bar"),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CurrencyPill("COINS", data.profile.powerCoins.toString(), MorphinGold)
                        CurrencyPill("CORES", data.profile.upgradeCores.toString(), CyberCyan)
                        ZordMaterialId.entries.forEach { mat ->
                            val bal = ZordMaterialCatalog.materialBalance(data.profile, mat)
                            CurrencyPill(mat.code, bal.toString(), mat.accentColor)
                        }
                    }
                    Surface(
                        onClick = { showInventoryDrawer = !showInventoryDrawer },
                        color = if (showInventoryDrawer) MorphinGold else SteelSurface,
                        border = BorderStroke(1.dp, if (showInventoryDrawer) MorphinGold else BorderSteel),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .heightIn(min = 38.dp)
                            .testTag("zord_inventory_toggle"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = if (showInventoryDrawer) "HIDE BAG" else "INVENTORY",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (showInventoryDrawer) ObsidianVoid else TextPrimary,
                            )
                        }
                    }
                }

                if (showInventoryDrawer) {
                    Surface(
                        color = SteelSurface,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zord_categorized_inventory_drawer"),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "CORE CURRENCIES",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MorphinGold,
                            )
                            Text(
                                text = "Power Coins: ${data.profile.powerCoins} • Upgrade Cores: ${data.profile.upgradeCores} • Zord Shards (${selectedDef.name}): ${selectedOwned?.shards ?: 0}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                            )
                            Text(
                                text = "ZORD FOUNDRY MATERIALS (4 ACTIVE TYPES ONLY)",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan,
                            )
                            ZordMaterialId.entries.forEach { mat ->
                                val bal = ZordMaterialCatalog.materialBalance(data.profile, mat)
                                Text(
                                    text = "${mat.code} (${mat.label}): $bal — ${mat.roleSummary}",
                                    fontSize = 9.5.sp,
                                    color = mat.accentColor,
                                )
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
        // Organized Zord & Megazord Collection Selector (Zords vs Megazords)
        item(key = "zord_selector_carousel") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ZORD & MEGAZORD COMMAND BAY",
                    style = MaterialTheme.typography.titleMedium,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )

                // Group 1: Individual Zords (Dragonzord, White Falconzord)
                Text(
                    text = "${ZordCollectionCategory.ZORD.title} (${individualZords.size}) • ${ZordCollectionCategory.ZORD.subtitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DragonEmerald,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.testTag("zord_collection_header_zords"),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    individualZords.forEach { def ->
                        ZordCollectionSelectorChip(
                            def = def,
                            owned = data.zords.find { it.zordId == def.id },
                            selected = def.id == selectedDef.id,
                            active = data.profile.activeZordId == def.id && data.profile.activeCombinedZordId.isBlank(),
                            onSelect = { selectedZordId = def.id },
                        )
                    }
                }

                // Group 2: Megazords & Combined Titan Formations
                Text(
                    text = "${ZordCollectionCategory.MEGAZORD.title} (${megazordRoster.size}) • ${ZordCollectionCategory.MEGAZORD.subtitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.testTag("zord_collection_header_megazords"),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    megazordRoster.forEach { def ->
                        ZordCollectionSelectorChip(
                            def = def,
                            owned = data.zords.find { it.zordId == def.id },
                            selected = def.id == selectedDef.id,
                            active = data.profile.activeZordId == def.id && data.profile.activeCombinedZordId.isBlank(),
                            onSelect = { selectedZordId = def.id },
                        )
                    }
                }
            }
        }

        // 6 Section Filter Chips
        item(key = "zord_section_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ZordOverhaulSection.entries.forEach { section ->
                    val isSelected = section == selectedSection
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedSection = section },
                        label = {
                            Text(
                                text = section.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MorphinGold,
                            selectedLabelColor = ObsidianVoid,
                            containerColor = SteelSurface,
                            labelColor = TextSecondary,
                        ),
                        modifier = Modifier.testTag("zord_section_${section.name.lowercase()}"),
                    )
                }
            }
        }

        when (selectedSection) {
            ZordOverhaulSection.OVERVIEW -> {
                item(key = "overview_hero") {
                    ZordOverviewPanel(
                        def = selectedDef,
                        owned = selectedOwned,
                        activeSquadIds = data.profile.squadIds,
                        isEquipped = isEquipped,
                        powerRating = detailed.metrics.lastOrNull()?.currentValue ?: 0,
                        reactorChargePerTurn = detailed.reactorChargePerTurn,
                        stars = detailed.stars,
                        prestigeLevel = detailed.prestigeLevel,
                        cockpitTitle = cockpitPassive.title,
                        cockpitSummary = cockpitPassive.summary,
                        cockpitActive = cockpitPassive.isPilotBonusActive || cockpitPassive.isTeamBonusActive,
                        cosmeticLabel = activeCosmeticLabel,
                        onEquip = {
                            if (data.profile.activeCombinedZordId.isNotBlank()) {
                                onSetActiveCombinedZord("")
                            }
                            onSetActiveZord(selectedDef.id)
                        },
                        onUnlock = { onUpgradeZord(selectedDef.id, "unlock") },
                    )
                }
                item(key = "overview_partnership_card") {
                    ZordExpeditionPartnershipCard(
                        zordDef = selectedDef,
                        data = data,
                    )
                }
                item(key = "overview_hangar_card") {
                    ZordHangarCard(
                        def = selectedDef,
                        owned = selectedOwned,
                        squadIds = data.profile.squadIds,
                        isActive = isEquipped,
                        xazordCrystals = data.profile.zordAlloys,
                        powerCoins = data.profile.powerCoins,
                        onEquip = {
                            if (data.profile.activeCombinedZordId.isNotBlank()) {
                                onSetActiveCombinedZord("")
                            }
                            onSetActiveZord(selectedDef.id)
                        },
                        onAction = { mode -> onUpgradeZord(selectedDef.id, mode) },
                        onUpgradePassive = {},
                        onToggleForm = if (selectedOwned != null) {
                            { nextFormId -> onSetZordForm(selectedOwned, nextFormId) }
                        } else null,
                    )
                }
            }

            ZordOverhaulSection.STATISTICS -> {
                item(key = "zord_stats_breakdown") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SteelSurface),
                        border = BorderStroke(1.2.dp, selectedDef.color.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zord_statistics_panel"),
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
                                Column {
                                    Text(
                                        text = "${selectedDef.name.uppercase()} • STAT TELEMETRY",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MorphinGold,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = "Rank ${detailed.rank}/100 • ${detailed.stars}★ • Prestige ${detailed.prestigeLevel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberCyan,
                                    )
                                }
                            }
                            val nineStatsComputed = remember(selectedDef, selectedOwned, cockpitPassive) {
                                ZordSynergyCatalog.computeStats(selectedDef, selectedOwned, cockpitPassive)
                            }
                            NineStatGridPanel(
                                stats = nineStatsComputed.nineStats,
                                profile = ArchetypeCatalog.profileForZord(selectedDef.id),
                            )
                            detailed.metrics.forEach { metric ->
                                Surface(
                                    color = CommandDeck,
                                    border = BorderStroke(1.dp, metric.accentColor.copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = metric.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = metric.accentColor,
                                            )
                                            Text(
                                                text = "${metric.currentValue}${metric.unitSuffix}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = TextPrimary,
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = "Base: ${metric.baseValue}${metric.unitSuffix}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                            )
                                            Text(
                                                text = "Gain: +${metric.deltaValue}${metric.unitSuffix} (+${metric.deltaPercent}%)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (metric.deltaValue > 0) SuccessGreen else TextSecondary,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                        Text(
                                            text = metric.combatExplanation,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ZordOverhaulSection.UPGRADES -> {
                item(key = "zord_upgrades_list") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("zord_upgrades_panel"),
                    ) {
                        Text(
                            text = "ZORD UPGRADE & INFUSION BAY",
                            style = MaterialTheme.typography.titleSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        if (selectedOwned?.unlocked != true) {
                            Surface(
                                color = SteelSurface,
                                border = BorderStroke(1.dp, RangerCrimson),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "Assemble ${selectedDef.name} (${selectedOwned?.shards ?: 0}/${selectedDef.unlockShards} Shards) before upgrading.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary,
                                    )
                                    Button(
                                        onClick = { onUpgradeZord(selectedDef.id, "unlock") },
                                        enabled = (selectedOwned?.shards ?: 0L) >= selectedDef.unlockShards.toLong(),
                                        colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp),
                                    ) {
                                        Text("ASSEMBLE ${selectedDef.name.uppercase()}", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        } else {
                            // 1. Targetable Anatomy-Matched Component Upgrades (Lv. 0..15, uses Coins + Cores + X/Y/Z/X_A ONLY)
                            val components = remember(selectedDef.id) {
                                ZordComponentCatalog.componentsFor(selectedDef.id)
                            }
                            val activeCompId = selectedComponentId?.takeIf { id -> components.any { it.id == id } }
                                ?: components.firstOrNull()?.id

                            Text(
                                text = "ANATOMY-MATCHED COMPONENTS (SELECT TO UPGRADE)",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberCyan,
                                fontWeight = FontWeight.ExtraBold,
                            )

                            components.forEach { comp ->
                                val preview = remember(selectedDef.id, comp.id, selectedOwned, data.profile) {
                                    ZordComponentCatalog.previewComponentUpgrade(
                                        zordId = selectedDef.id,
                                        componentId = comp.id,
                                        owned = selectedOwned,
                                        profile = data.profile,
                                    )
                                }
                                val isSelected = comp.id == activeCompId
                                val curLv = preview?.currentLevel ?: 0
                                val curHp = comp.hpPerLevel * curLv
                                val curAtk = comp.atkPerLevel * curLv
                                val curDef = comp.defPerLevel * curLv
                                val curSpd = (comp.spdPerLevel * curLv) / 2

                                Card(
                                    onClick = { selectedComponentId = comp.id },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) SteelElevated else SteelSurface,
                                    ),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.6.dp else 1.dp,
                                        color = if (isSelected) selectedDef.accentColor else BorderSteel,
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("zord_component_card_${comp.id}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            Surface(
                                                color = ObsidianVoid,
                                                border = BorderStroke(1.dp, selectedDef.color.copy(alpha = 0.7f)),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.size(50.dp),
                                            ) {
                                                Hd2dZordComponentArtwork(
                                                    category = comp.visualCategory,
                                                    primaryColor = selectedDef.color,
                                                    accentColor = selectedDef.accentColor,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(4.dp),
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Text(
                                                        text = comp.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = TextPrimary,
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                    Text(
                                                        text = "Lv.$curLv/${comp.maxLevel}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (preview?.isMaxed == true) SuccessGreen else MorphinGold,
                                                    )
                                                }
                                                Text(
                                                    text = "${comp.roleLabel} • ${comp.description}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary,
                                                    maxLines = if (isSelected) 3 else 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }

                                        LinearProgressIndicator(
                                            progress = { curLv.toFloat() / comp.maxLevel.toFloat() },
                                            color = if (preview?.isMaxed == true) SuccessGreen else selectedDef.accentColor,
                                            trackColor = ObsidianVoid,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                        )

                                        if (isSelected && preview != null) {
                                            // Live Before -> After Component Stat Diffs
                                            Surface(
                                                color = CommandDeck,
                                                border = BorderStroke(1.dp, BorderSteel),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    Text(
                                                        text = if (preview.isMaxed) {
                                                            "MAX COMPONENT BONUSES"
                                                        } else {
                                                            "LIVE STAT DIFF (LV.$curLv → LV.${preview.nextLevel})"
                                                        },
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = CyberCyan,
                                                    )
                                                    ComponentStatDiffLine("Component HP", curHp, curHp + preview.hpGain, preview.hpGain)
                                                    ComponentStatDiffLine("Component ATK", curAtk, curAtk + preview.atkGain, preview.atkGain)
                                                    ComponentStatDiffLine("Component DEF", curDef, curDef + preview.defGain, preview.defGain)
                                                    if (preview.spdGain > 0 || curSpd > 0) {
                                                        ComponentStatDiffLine("Component SPD", curSpd, curSpd + preview.spdGain, preview.spdGain)
                                                    }
                                                }
                                            }

                                            if (!preview.isMaxed) {
                                                val matCosts = buildList {
                                                    add("Coins ${preview.ownedCoins}/${preview.requiredCoins}")
                                                    if (preview.requiredCores > 0) {
                                                        add("Cores ${preview.ownedCores}/${preview.requiredCores}")
                                                    }
                                                    preview.requiredMaterials.forEach { (mat, req) ->
                                                        add("${mat.code} ${preview.ownedMaterials[mat] ?: 0}/$req")
                                                    }
                                                }
                                                Text(
                                                    text = "COST: ${matCosts.joinToString(" • ")}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (preview.canAfford) SuccessGreen else MorphinGold,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                Button(
                                                    onClick = { onUpgradeZordComponent(selectedDef.id, comp.id) },
                                                    enabled = preview.canAfford,
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = if (preview.canAfford) DragonEmerald else CommandDeck,
                                                        contentColor = ObsidianVoid,
                                                    ),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 48.dp)
                                                        .testTag("upgrade_component_${comp.id}"),
                                                ) {
                                                    Text(
                                                        text = if (preview.canAfford) {
                                                            "UPGRADE ${comp.name.uppercase()} TO LV.${preview.nextLevel}"
                                                        } else {
                                                            "INSUFFICIENT RESOURCES"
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

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "CORE FRAME, RANK 1–100 & INFUSION",
                                style = MaterialTheme.typography.labelMedium,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )

                            ZordUpgradeKind.entries.forEach { kind ->
                                val preview = remember(selectedDef, selectedOwned, data.profile, data.profile.squadIds, kind) {
                                    ZordMaterialCatalog.buildUpgradePreview(
                                        def = selectedDef,
                                        owned = selectedOwned,
                                        profile = data.profile,
                                        squadIds = data.profile.squadIds,
                                        kind = kind,
                                    )
                                }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                                    border = BorderStroke(1.dp, if (preview.canAfford) MorphinGold else BorderSteel),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("zord_upgrade_card_${kind.modeKey}"),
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
                                                    text = kind.label,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = TextPrimary,
                                                )
                                                Text(
                                                    text = kind.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary,
                                                )
                                            }
                                            Icon(Icons.Filled.Build, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                                        }

                                        // Owned vs Needed Materials
                                        val reqParts = buildList {
                                            if (preview.requiredCoins > 0) add("Coins ${preview.ownedCoins}/${preview.requiredCoins}")
                                            if (preview.requiredCores > 0) add("Cores ${preview.ownedCores}/${preview.requiredCores}")
                                            preview.requiredMaterials.forEach { (mat, req) ->
                                                add("${mat.code} ${preview.ownedMaterials[mat] ?: 0}/$req")
                                            }
                                        }
                                        if (reqParts.isNotEmpty()) {
                                            Text(
                                                text = "COST: ${reqParts.joinToString(" • ")}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (preview.canAfford) SuccessGreen else CyberCyan,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }

                                        // Before -> After Stat Diff Preview
                                        val changedDiffs = preview.statDiffs.filter { it.gain != 0 }
                                        if (changedDiffs.isNotEmpty()) {
                                            Surface(
                                                color = CommandDeck,
                                                border = BorderStroke(1.dp, BorderSteel),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    changedDiffs.forEach { diff ->
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically,
                                                        ) {
                                                            Text(
                                                                text = diff.label,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = TextSecondary,
                                                            )
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Text(
                                                                    text = "${diff.beforeValue}${diff.unitSuffix}",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = TextPrimary,
                                                                )
                                                                Icon(
                                                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                                    contentDescription = null,
                                                                    tint = SuccessGreen,
                                                                    modifier = Modifier
                                                                        .padding(horizontal = 4.dp)
                                                                        .size(12.dp),
                                                                )
                                                                Text(
                                                                    text = "${diff.afterValue}${diff.unitSuffix} (+${diff.gain})",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = SuccessGreen,
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        if (!preview.available && preview.reasonIfUnavailable != null) {
                                            Text(
                                                text = preview.reasonIfUnavailable,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                            )
                                        } else {
                                            Button(
                                                onClick = { onUpgradeZord(selectedDef.id, kind.modeKey) },
                                                enabled = preview.canAfford,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (preview.canAfford) MorphinGold else CommandDeck,
                                                    contentColor = ObsidianVoid,
                                                ),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("apply_zord_upgrade_${kind.modeKey}"),
                                            ) {
                                                Text(
                                                    text = if (preview.canAfford) "UPGRADE ${kind.label.uppercase()}" else "INSUFFICIENT MATERIALS",
                                                    fontWeight = FontWeight.ExtraBold,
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

            ZordOverhaulSection.ABILITIES -> {
                item(key = "zord_abilities_panel") {
                    val rank = (selectedOwned?.level ?: 1L).toInt()
                    val passives = remember(selectedDef.id) { ZordMasteryCatalog.passivesFor(selectedDef.id) }
                    val combatProfile = remember(selectedDef.id) { ZordCombatReworkCatalog.profileFor(selectedDef.id) }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("zord_abilities_panel"),
                    ) {
                        Text(
                            text = if (combatProfile.isMegazord) {
                                "MEGAZORD COMBAT KIT (4 CATEGORIES • ALL 3 BEHAVIORS • ${combatProfile.maxEnergy} EN CAP)"
                            } else {
                                "INDIVIDUAL ZORD KIT (2 OFFENSIVE MOVES • 2/3 BEHAVIORS • ${combatProfile.maxEnergy} EN CAP)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Surface(
                            color = SteelElevated,
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "TACTICAL BEHAVIORS: ${combatProfile.allowedBehaviors.joinToString(" • ") { it.label.uppercase() }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                if (combatProfile.isMegazord && combatProfile.specializationBehavior != null) {
                                    Text(
                                        text = "Megazord Specialization: ${combatProfile.specializationBehavior.label} (+10% potency & bonus stagger/defense)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MorphinGold,
                                    )
                                } else if (!combatProfile.missingBehaviorReason.isNullOrBlank()) {
                                    Text(
                                        text = combatProfile.missingBehaviorReason,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                }
                            }
                        }
                        if (!combatProfile.isMegazord) {
                            combatProfile.individualMoves.forEach { move ->
                                Surface(
                                    color = SteelSurface,
                                    border = BorderStroke(1.dp, (if (move.isSignature) RangerCrimson else DragonEmerald).copy(alpha = 0.65f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = move.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = if (move.energyCost > 0) "${move.energyCost} EN • ${move.multiplier}x" else "+${move.baseEnergyGain} EN • ${move.multiplier}x",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MorphinGold,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        }
                                        Text(
                                            text = move.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                            }
                        } else {
                            MegazordActionCategory.entries.forEach { cat ->
                                val move = combatProfile.megazordMoves[cat]
                                if (move != null) {
                                    Surface(
                                        color = SteelSurface,
                                        border = BorderStroke(1.dp, cat.accentColor.copy(alpha = 0.65f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    text = "${cat.shortLabel}: ${move.name}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                Text(
                                                    text = if (cat.energyCost > 0) "${cat.energyCost} EN" else "+${cat.baseEnergyGain} EN",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = cat.accentColor,
                                                    fontWeight = FontWeight.ExtraBold,
                                                )
                                            }
                                            Text(
                                                text = move.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        ZordExpeditionPartnershipCard(
                            zordDef = selectedDef,
                            data = data,
                        )

                        Text(
                            text = "PASSIVE UNLOCKS (RANKS 25 / 50 / 75 / 100) & 5-STAR PRESTIGE SCALING",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                        )

                        Surface(
                            color = SteelElevated,
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            val archetype = remember(selectedDef.id) { ArchetypeCatalog.profileForZord(selectedDef.id) }
                            val passiveTotals = remember(selectedDef.id, selectedOwned) {
                                ZordMasteryCatalog.evaluatePassives(selectedDef.id, selectedOwned)
                            }
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "5-STAR & PRESTIGE SCALING (${starPrestigeBonus.stars}★ • P${starPrestigeBonus.prestigeLevel} • ${archetype.summaryLabel()}):",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "Star & Prestige upgrades scale ${selectedDef.name} stats by archetype: " +
                                        "HP +${((starPrestigeBonus.totalHpMultiplier - 1f) * 100f).toInt()}%, " +
                                        "ATK +${((starPrestigeBonus.totalAtkMultiplier - 1f) * 100f).toInt()}%, " +
                                        "DEF +${((starPrestigeBonus.totalDefMultiplier - 1f) * 100f).toInt()}%, " +
                                        "SPD +${starPrestigeBonus.totalFlatSpdBonus}.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                                Text(
                                    text = "Duplicate Shard Passive Scaling: +${passiveTotals.shardBoostPct}% passive strength from ${passiveTotals.duplicateShards} ${selectedDef.name} Shards (continuous, uncapped, strictly this Zord's shards).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        passives.forEach { pDef ->
                            val isUnlocked = selectedOwned?.unlocked == true && rank >= pDef.unlockRank
                            Surface(
                                color = SteelSurface,
                                border = BorderStroke(1.dp, if (isUnlocked) pDef.accentColor else BorderSteel),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                                        contentDescription = if (isUnlocked) "Unlocked" else "Locked",
                                        tint = if (isUnlocked) SuccessGreen else TextSecondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "RANK ${pDef.unlockRank}",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (isUnlocked) SuccessGreen else MorphinGold,
                                            )
                                            Text(
                                                text = pDef.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isUnlocked) TextPrimary else TextSecondary,
                                            )
                                        }
                                        Text(
                                            text = pDef.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ZordOverhaulSection.COMBINATIONS -> {
                item(key = "zord_combinations_panel") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("zord_combinations_panel"),
                    ) {
                        Text(
                            text = "RANK 100 COMPATIBLE ZORD COMBINATIONS",
                            style = MaterialTheme.typography.titleSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        ZordCombinationCatalog.allCombinations.forEach { combo ->
                            val eligible = ZordCombinationCatalog.isCombinationEligible(combo, data.zords)
                            val engaged = data.profile.activeCombinedZordId == combo.id
                            val (_, combinedStats) = ZordCombinationCatalog.buildCombinedStats(combo, data.zords, data.profile.squadIds)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                                border = BorderStroke(1.5.dp, if (engaged) SuccessGreen else combo.primaryColor),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("zord_combination_card_${combo.id}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        ZordArtPreview(
                                            zordId = combo.id,
                                            zordName = combo.name,
                                            primaryColor = combo.primaryColor,
                                            accentColor = combo.accentColor,
                                            modifier = Modifier.size(74.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(combo.name, style = MaterialTheme.typography.titleMedium, color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                                            Text(combo.subtitle, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                                            Text(
                                                text = "HP ${combinedStats.hp} • ATK ${combinedStats.atk} • DEF ${combinedStats.def} • SPD ${combinedStats.spd} • PWR ${combinedStats.power}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        combo.requiredZordIds.forEach { reqId ->
                                            val reqDef = GameCatalog.getZord(reqId)
                                            val reqOwned = data.zords.find { it.zordId == reqId }
                                            val reqRank = (reqOwned?.level ?: 0L).toInt()
                                            val reqReady = reqOwned?.unlocked == true && reqRank >= combo.requiredRank
                                            Surface(
                                                color = CommandDeck,
                                                border = BorderStroke(1.dp, if (reqReady) SuccessGreen else BorderSteel),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Text(
                                                    text = "${reqDef?.name ?: reqId}: ${if (reqOwned?.unlocked == true) "R$reqRank/${combo.requiredRank}" else "Locked"}",
                                                    fontSize = 9.5.sp,
                                                    color = if (reqReady) SuccessGreen else TextSecondary,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(combo.loreNote, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(
                                        text = "Component Zords remain independently usable and upgradable at all times.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DragonEmerald,
                                    )
                                    Button(
                                        onClick = {
                                            if (engaged) {
                                                onSetActiveCombinedZord("")
                                            } else {
                                                animatingCombinationId = combo.id
                                                onSetActiveCombinedZord(combo.id)
                                            }
                                        },
                                        enabled = eligible || engaged,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (engaged) RangerCrimson else DragonEmerald,
                                            contentColor = if (engaged) TextPrimary else ObsidianVoid,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("toggle_zord_combination_${combo.id}"),
                                    ) {
                                        Text(
                                            text = when {
                                                engaged -> "DISENGAGE ${combo.name.uppercase()}"
                                                eligible -> "COMBINE & ENGAGE ${combo.name.uppercase()}"
                                                else -> "REQUIRES RANK 100 COMPATIBLE ZORDS"
                                            },
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ZordOverhaulSection.MATERIALS -> {
                item(key = "zord_materials_panel") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("zord_materials_panel"),
                    ) {
                        Text(
                            text = "ZORD FOUNDRY MATERIALS & SOURCES",
                            style = MaterialTheme.typography.titleSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        ZordMaterialId.entries.forEach { mat ->
                            val bal = ZordMaterialCatalog.materialBalance(data.profile, mat)
                            Surface(
                                color = SteelSurface,
                                border = BorderStroke(1.dp, mat.accentColor.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Surface(
                                        color = mat.accentColor.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, mat.accentColor),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.size(44.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = mat.code,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = mat.accentColor,
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mat.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text(mat.roleSummary, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                    Text(
                                        text = "$bal",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = mat.accentColor,
                                        fontWeight = FontWeight.ExtraBold,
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
private fun ZordCollectionSelectorChip(
    def: ZordDef,
    owned: OwnedZord?,
    selected: Boolean,
    active: Boolean,
    onSelect: () -> Unit,
) {
    val unlocked = owned?.unlocked == true
    val stars = (owned?.stars ?: 1L).toInt().coerceIn(1, ZordStarAndPrestigeCatalog.MAX_ZORD_STARS)
    val prestige = (owned?.prestigeLevel ?: 0L).toInt().coerceAtLeast(0)
    val starColor = ZordStarAndPrestigeCatalog.starColorForPrestige(prestige)
    Surface(
        color = if (selected) SteelElevated else SteelSurface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = when {
                selected -> def.color
                active -> MorphinGold
                else -> BorderSteel
            },
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .clickable { onSelect() }
            .testTag("zord_selector_${def.id}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ZordArtPreview(
                zordId = def.id,
                zordName = def.name,
                primaryColor = def.color,
                accentColor = def.accentColor,
                formId = owned?.selectedFormId.orEmpty(),
                modifier = Modifier.size(36.dp),
            )
            Column {
                Text(
                    text = def.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) MorphinGold else TextPrimary,
                    maxLines = 1,
                )
                Text(
                    text = when {
                        active -> "EQUIPPED • R${owned?.level ?: 1} • ${stars}★${if (prestige > 0) " P$prestige" else ""}"
                        unlocked -> "R${owned?.level ?: 1}/100 • ${stars}★${if (prestige > 0) " P$prestige" else ""}"
                        else -> "SHARDS ${owned?.shards ?: 0}/${def.unlockShards}"
                    },
                    fontSize = 9.sp,
                    color = if (unlocked) starColor else TextSecondary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun ZordOverviewPanel(
    def: ZordDef,
    owned: OwnedZord?,
    activeSquadIds: List<String>,
    isEquipped: Boolean,
    powerRating: Int,
    reactorChargePerTurn: Int,
    stars: Int,
    prestigeLevel: Int,
    cockpitTitle: String,
    cockpitSummary: String,
    cockpitActive: Boolean,
    cosmeticLabel: String,
    onEquip: () -> Unit,
    onUnlock: () -> Unit,
) {
    val unlocked = owned?.unlocked == true
    val rank = (owned?.level ?: 1L).toInt()
    val shards = owned?.shards ?: 0L
    val starColor = remember(prestigeLevel) { ZordStarAndPrestigeCatalog.starColorForPrestige(prestigeLevel) }
    val category = remember(def.id) { ZordCollectionCatalog.categoryFor(def.id) }
    val formationAvailable = remember(def.id, activeSquadIds) {
        AuricConquerorRules.isAvailableForFormation(def.id, activeSquadIds)
    }
    val formationUnavailableReason = remember(def.id, activeSquadIds) {
        AuricConquerorRules.unavailabilityReason(def.id, activeSquadIds)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
        border = BorderStroke(1.5.dp, if (isEquipped) MorphinGold else def.color),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ZordArtPreview(
                    zordId = def.id,
                    zordName = def.name,
                    primaryColor = def.color,
                    accentColor = def.accentColor,
                    formId = owned?.selectedFormId.orEmpty(),
                    modifier = Modifier.size(84.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(def.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                    Text("${category.title} • ${def.season.label} • ${def.role}", style = MaterialTheme.typography.labelSmall, color = CyberCyan, fontWeight = FontWeight.Bold)
                    Text("Coating: $cosmeticLabel", style = MaterialTheme.typography.labelSmall, color = MorphinGold)
                    if (unlocked) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            (1..ZordStarAndPrestigeCatalog.MAX_ZORD_STARS).forEach { idx ->
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = if (idx <= stars) starColor else BorderSteel.copy(alpha = 0.45f),
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            if (prestigeLevel > 0) {
                                Text(
                                    text = " • ${ZordStarAndPrestigeCatalog.prestigeBadgeText(prestigeLevel)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = starColor,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                        Text("Rank $rank/100 • Power $powerRating • +$reactorChargePerTurn CHG/Turn", style = MaterialTheme.typography.labelSmall, color = DragonEmerald, fontWeight = FontWeight.Bold)
                    } else {
                        Text("Assembly Shards: $shards / ${def.unlockShards}", style = MaterialTheme.typography.labelSmall, color = MorphinGold, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, if (cockpitActive) MorphinGold else BorderSteel),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(cockpitTitle, style = MaterialTheme.typography.labelMedium, color = if (cockpitActive) MorphinGold else TextSecondary, fontWeight = FontWeight.ExtraBold)
                    Text(cockpitSummary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    if (unlocked) {
                        Text(
                            text = "Star Rank: ${stars}★ • ${ZordStarAndPrestigeCatalog.prestigeTierTitle(prestigeLevel)} (P$prestigeLevel) • Shards: $shards",
                            style = MaterialTheme.typography.labelSmall,
                            color = starColor,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            if (def.isCharacterGiantForm) {
                Surface(
                    color = if (formationAvailable) SuccessGreen.copy(alpha = 0.14f) else RangerCrimson.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, if (formationAvailable) SuccessGreen else RangerCrimson),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auric_giant_formation_status"),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (formationAvailable) {
                                "GIANT FORM LINK ACTIVE • AURIC IN FORMATION"
                            } else {
                                "GIANT FORM UNAVAILABLE"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (formationAvailable) SuccessGreen else RangerCrimson,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = if (formationAvailable) {
                                "Auric the Conqueror is deployed in your active Ranger formation and may fight at Megazord scale."
                            } else {
                                formationUnavailableReason ?: "Requires Auric the Conqueror in your active Ranger formation."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }

            if (unlocked) {
                Button(
                    onClick = onEquip,
                    enabled = !isEquipped && formationAvailable,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            !formationAvailable -> BorderSteel
                            isEquipped -> SuccessGreen
                            else -> MorphinGold
                        },
                        contentColor = ObsidianVoid,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("overhaul_equip_zord_${def.id}"),
                ) {
                    Text(
                        text = when {
                            !formationAvailable -> "REQUIRES AURIC IN ACTIVE FORMATION"
                            isEquipped -> "EQUIPPED AS ACTIVE ZORD"
                            else -> "SET AS ACTIVE ZORD"
                        },
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            } else {
                Button(
                    onClick = onUnlock,
                    enabled = shards >= def.unlockShards.toLong(),
                    colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(
                        text = if (shards >= def.unlockShards.toLong()) "ASSEMBLE ${def.name.uppercase()}" else "NEED ${def.unlockShards - shards} MORE SHARDS",
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ZordExpeditionPartnershipCard(
    zordDef: ZordDef,
    data: GameDashboardData,
) {
    val partnership = remember(zordDef.id) { ZordPartnershipCatalog.partnershipForZord(zordDef.id) } ?: return
    val partnerDef = remember(partnership.designatedRangerId) { GameCatalog.getRanger(partnership.designatedRangerId) }
    val partnerOwned = remember(partnership.designatedRangerId, data.rangers) {
        data.rangers.any { it.rangerId == partnership.designatedRangerId && it.unlocked }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SteelElevated),
        border = BorderStroke(1.2.dp, partnership.accentColor.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zord_partnership_card_${zordDef.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "RANGER PARTNERSHIP PASSIVE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, if (partnerOwned) SuccessGreen else BorderSteel),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text(
                        text = if (partnerOwned) "PARTNER OWNED" else "PARTNER LOCKED",
                        fontSize = 9.sp,
                        color = if (partnerOwned) SuccessGreen else TextSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RangerPortraitThumbnail(
                    rangerId = partnership.designatedRangerId,
                    rangerName = partnerDef?.name ?: partnership.designatedRangerId,
                    accentColor = partnerDef?.color ?: partnership.accentColor,
                    size = 48.dp,
                    locked = !partnerOwned,
                    suitFormId = data.profile.equippedSuits[partnership.designatedRangerId],
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = partnership.passiveName,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Designated Partner: ${partnerDef?.name ?: partnership.designatedRangerId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Ranger: ${partnership.rangerBonusSummary}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DragonEmerald,
                    )
                    Text(
                        text = "Zord: ${partnership.zordBonusSummary}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                    )
                }
            }

            Text(
                text = "Activates automatically on Expeditions when ${partnerDef?.name ?: "the designated Ranger"} deploys with ${zordDef.name}. Any other Ranger can still pair with this Zord without activating this passive.",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
        }
    }
}

@Composable
private fun CurrencyPill(
    label: String,
    value: String,
    color: Color,
) {
    Surface(
        color = SteelSurface,
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, color = TextSecondary)
            Text(value, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = color)
        }
    }
}

@Composable
private fun ComponentStatDiffLine(
    label: String,
    before: Int,
    after: Int,
    gain: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(
            text = if (gain > 0) "+$before → +$after (+$gain)" else "+$before",
            style = MaterialTheme.typography.labelSmall,
            color = if (gain > 0) SuccessGreen else TextPrimary,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}


