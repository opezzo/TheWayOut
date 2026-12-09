package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.combat.ZordArtPreview
import com.example.model.ArchetypeCatalog
import com.example.model.AuricConquerorRules
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.GameCatalog
import com.example.model.OwnedZord
import com.example.model.TerraVentureCatalog
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordDef
import com.example.model.ZordDeploymentPolicy
import com.example.model.ZordDetailedBreakdown
import com.example.model.ZordFusionCatalog
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordModeChangeCatalog
import com.example.model.ZordPartnershipCatalog
import com.example.model.ZordStarPrestigeBonuses
import com.example.model.ZordStarAndPrestigeCatalog
import com.example.model.ZordMaterialCatalog
import com.example.model.ZordSynergyCatalog
import com.example.model.ZordPassiveBonus
import com.example.model.ZordTeamBonusEngine
import com.example.model.ZordTransformationCatalog
import com.example.model.ZordUpgradeKind
import com.example.ui.components.CanonicalResourceCatalog
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.NineStatGridPanel
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.components.ResourceCostBadge
import com.example.ui.components.UniversalMaterialBannerFlow
import com.example.ui.components.ZordMoveClassBadge
import com.example.ui.hd2d.Hd2dZordComponentArtwork
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicChrome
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

@Composable
internal fun ZordModalScaffold(
    title: String,
    subtitle: String,
    accentColor: Color,
    panelTag: String,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = ObsidianVoid,
                border = BorderStroke(1.6.dp, accentColor.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .heightIn(max = 680.dp)
                    .testTag(panelTag),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(0.8.dp, MetallicChrome.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = title.uppercase(),
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("${panelTag}_close"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close $title",
                                    tint = TextPrimary,
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        content = content,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ZordStatisticsDialog(
    selectedDef: ZordDef,
    selectedOwned: OwnedZord?,
    detailed: ZordDetailedBreakdown,
    cockpitPassive: ZordPassiveBonus,
    starPrestigeBonus: ZordStarPrestigeBonuses,
    onDismiss: () -> Unit,
) {
    ZordModalScaffold(
        title = "${selectedDef.name} • Stat Telemetry",
        subtitle = "Rank ${detailed.rank}/100 • ${detailed.stars}★ • Prestige ${detailed.prestigeLevel}",
        accentColor = CyberCyan,
        panelTag = "zord_statistics_panel",
        onDismiss = onDismiss,
    ) {
        val nineStatsComputed = remember(selectedDef, selectedOwned, cockpitPassive) {
            ZordSynergyCatalog.computeStats(selectedDef, selectedOwned, cockpitPassive)
        }
        val compBonus = remember(selectedDef.id, selectedOwned) {
            ZordComponentCatalog.aggregateBonuses(selectedDef.id, selectedOwned)
        }
        val compDefsForStats = remember(selectedDef.id) {
            ZordComponentCatalog.componentsFor(selectedDef.id)
        }
        val totalCompLevels = remember(compDefsForStats, selectedOwned) {
            compDefsForStats.sumOf { ZordComponentCatalog.componentLevel(selectedOwned, it.id) }
        }
        val maxCompLevels = remember(compDefsForStats) {
            compDefsForStats.sumOf { it.maxLevel }
        }
        val baseSpdForStats = remember(selectedDef.id) {
            ZordSynergyCatalog.baseSpeed(selectedDef.id)
        }

        Surface(
            color = CommandDeck,
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "ACTIVE STAT SOURCES & MODIFIERS",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MorphinGold,
                )
                Text(
                    text = "• Base Frame & Form: ${selectedDef.baseHp} HP / ${selectedDef.baseAtk} ATK / ${selectedDef.baseDef} DEF / $baseSpdForStats SPD",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                )
                Text(
                    text = "• Rank ${detailed.rank} + Core T${selectedOwned?.reactorTier ?: 1} + Hull T${selectedOwned?.chassisTier ?: 1}: Scales base frame & +${detailed.reactorChargePerTurn} CHG/Turn",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan,
                )
                Text(
                    text = "• Anatomy Components (Lv.$totalCompLevels/$maxCompLevels): +${compBonus.hp} HP • +${compBonus.atk} ATK • +${compBonus.def} DEF • +${compBonus.spd} SPD",
                    style = MaterialTheme.typography.labelSmall,
                    color = DragonEmerald,
                )
                Text(
                    text = "• ${detailed.stars}★ / Prestige ${detailed.prestigeLevel} & Cockpit Link: " +
                        "HP x${"%.2f".format(starPrestigeBonus.totalHpMultiplier)} • " +
                        "ATK x${"%.2f".format(starPrestigeBonus.totalAtkMultiplier)} • " +
                        "DEF x${"%.2f".format(starPrestigeBonus.totalDefMultiplier)} • " +
                        "Cockpit ${if (cockpitPassive.isAnyActive) "ACTIVE" else "STANDBY"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (cockpitPassive.isAnyActive) SuccessGreen else TextSecondary,
                )
            }
        }

        NineStatGridPanel(
            stats = nineStatsComputed.nineStats,
            profile = ArchetypeCatalog.profileForZord(selectedDef.id),
        )

        detailed.metrics.forEach { metric ->
            Surface(
                color = SteelSurface,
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

@Composable
internal fun ZordUpgradesDialog(
    selectedDef: ZordDef,
    selectedOwned: OwnedZord?,
    selectedComponentId: String?,
    onSelectComponentId: (String?) -> Unit,
    data: GameDashboardData,
    starPrestigeBonus: ZordStarPrestigeBonuses,
    onUpgradeZord: (String, String) -> Unit,
    onUpgradeZordComponent: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    ZordModalScaffold(
        title = "${selectedDef.name} • Upgrade & Infusion Bay",
        subtitle = "Anatomy Parts • Rank 1–100 • 5-Star & Prestige",
        accentColor = MorphinGold,
        panelTag = "zord_upgrades_panel",
        onDismiss = onDismiss,
    ) {
        if (selectedOwned?.unlocked != true) {
            val isAct3ReservedZord = EarthPrimeCampaignCatalog.isAct3ReservedZord(selectedDef.id)
            val masterZordSource = TerraVentureCatalog.exclusiveMasterSourceForZord(selectedDef.id)
            Surface(
                color = SteelSurface,
                border = BorderStroke(
                    1.dp,
                    if (masterZordSource != null) MorphinGold else if (isAct3ReservedZord) CyberCyan else RangerCrimson,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isAct3ReservedZord) {
                        Text(
                            text = "${selectedDef.name} (Astro Megaship / Megazord) is saved for Campaign Act III and unlocks via its dedicated Event after completing Act III.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.SemiBold,
                        )
                    } else if (masterZordSource != null) {
                        val curLvl = com.example.model.TerraVentureCatalog.effectiveMasterLevel(masterZordSource.master, data.profile)
                        Text(
                            text = "${selectedDef.name} unlocks exclusively from ${masterZordSource.master.masterName} at Master Level ${masterZordSource.reward.requiredLevel} in Terra Venture (${masterZordSource.master.environmentName}) — Current Level: $curLvl/${masterZordSource.reward.requiredLevel}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.SemiBold,
                        )
                    } else {
                        Text(
                            text = "Assemble ${selectedDef.name} (${selectedOwned?.shards ?: 0}/${selectedDef.unlockShards} Shards) before upgrading.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                        )
                        UniversalMaterialBannerFlow(
                            modifier = Modifier.testTag("zord_unlock_material_banners_${selectedDef.id}"),
                        ) {
                            ResourceCostBadge(
                                kind = CanonicalResourceKind.ZORD_SHARD,
                                ownedAmount = selectedOwned?.shards ?: 0L,
                                requiredAmount = selectedDef.unlockShards.toLong(),
                                labelOverride = "${selectedDef.name} Shards",
                            )
                        }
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
            }
        } else {
            // 1. Anatomy-Matched Component Upgrades (listed first so component cost badges resolve at primary index)
            val components = remember(selectedDef.id) {
                ZordComponentCatalog.componentsFor(selectedDef.id)
            }
            val activeCompId = selectedComponentId?.takeIf { id -> components.any { it.id == id } }
                ?: components.firstOrNull()?.id

            Text(
                text = "ANATOMY-MATCHED COMPONENTS (TAP TO SELECT)",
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
                    onClick = { onSelectComponentId(comp.id) },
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
                                modifier = Modifier.size(48.dp),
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
                                    DialogComponentStatDiffLine("Component HP", curHp, curHp + preview.hpGain, preview.hpGain)
                                    DialogComponentStatDiffLine("Component ATK", curAtk, curAtk + preview.atkGain, preview.atkGain)
                                    DialogComponentStatDiffLine("Component DEF", curDef, curDef + preview.defGain, preview.defGain)
                                    if (preview.spdGain > 0 || curSpd > 0) {
                                        DialogComponentStatDiffLine("Component SPD", curSpd, curSpd + preview.spdGain, preview.spdGain)
                                    }
                                }
                            }

                            if (!preview.isMaxed) {
                                UniversalMaterialBannerFlow(
                                    modifier = Modifier.testTag("zord_component_material_banners_${comp.id}"),
                                ) {
                                    if (preview.requiredCoins > 0) {
                                        ResourceCostBadge(
                                            kind = CanonicalResourceKind.POWER_COINS,
                                            ownedAmount = preview.ownedCoins,
                                            requiredAmount = preview.requiredCoins,
                                        )
                                    }
                                    if (preview.requiredCores > 0) {
                                        ResourceCostBadge(
                                            kind = CanonicalResourceKind.UPGRADE_CORES,
                                            ownedAmount = preview.ownedCores,
                                            requiredAmount = preview.requiredCores,
                                        )
                                    }
                                    preview.requiredMaterials.forEach { (mat, req) ->
                                        ResourceCostBadge(
                                            kind = CanonicalResourceCatalog.fromZordMaterial(mat),
                                            ownedAmount = preview.ownedMaterials[mat] ?: 0L,
                                            requiredAmount = req,
                                            labelOverride = if (mat.label == mat.code) mat.label else "${mat.label} (${mat.code})",
                                        )
                                    }
                                }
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

            // 2. Core Frame, Rank 1–100 & Infusion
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
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val currentZordLevel = (selectedOwned.level).toInt().coerceIn(1, ZordMasteryCatalog.MAX_ZORD_RANK)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = kind.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextPrimary,
                                    )
                                    if (kind == ZordUpgradeKind.RANK_UP) {
                                        Surface(
                                            color = MorphinGold.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, MorphinGold),
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = "CURRENT LEVEL: $currentZordLevel",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = MorphinGold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (kind == ZordUpgradeKind.RANK_UP) {
                                        "Current Level: $currentZordLevel / ${ZordMasteryCatalog.MAX_ZORD_RANK} • Advance Zord Rank using Zord Alloys & Power Coins"
                                    } else {
                                        kind.subtitle
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                            Icon(Icons.Filled.Build, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                        }

                        if (preview.requiredCoins > 0 || preview.requiredCores > 0 || preview.requiredMaterials.isNotEmpty()) {
                            UniversalMaterialBannerFlow(
                                modifier = Modifier.testTag("zord_upgrade_material_banners_${kind.modeKey}"),
                            ) {
                                if (preview.requiredCoins > 0) {
                                    ResourceCostBadge(
                                        kind = CanonicalResourceKind.POWER_COINS,
                                        ownedAmount = preview.ownedCoins,
                                        requiredAmount = preview.requiredCoins,
                                    )
                                }
                                if (preview.requiredCores > 0) {
                                    ResourceCostBadge(
                                        kind = CanonicalResourceKind.UPGRADE_CORES,
                                        ownedAmount = preview.ownedCores,
                                        requiredAmount = preview.requiredCores,
                                    )
                                }
                                preview.requiredMaterials.forEach { (mat, req) ->
                                    ResourceCostBadge(
                                        kind = CanonicalResourceCatalog.fromZordMaterial(mat),
                                        ownedAmount = preview.ownedMaterials[mat] ?: 0L,
                                        requiredAmount = req,
                                        labelOverride = if (mat.label == mat.code) mat.label else "${mat.label} (${mat.code})",
                                    )
                                }
                            }
                        }

                        val changedDiffs = preview.statDiffs.filter { it.gain != 0 }
                        if (kind == ZordUpgradeKind.RANK_UP || changedDiffs.isNotEmpty()) {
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
                                    if (kind == ZordUpgradeKind.RANK_UP) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Current Zord Level",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MorphinGold,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "Lv.$currentZordLevel",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold,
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
                                                    text = "Lv.${(currentZordLevel + 1).coerceAtMost(ZordMasteryCatalog.MAX_ZORD_RANK)} (+1)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SuccessGreen,
                                                    fontWeight = FontWeight.ExtraBold,
                                                )
                                            }
                                        }
                                    }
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
                                    text = when {
                                        !preview.available -> preview.reasonIfUnavailable ?: "MAX RANK REACHED"
                                        !preview.canAfford -> "INSUFFICIENT MATERIALS"
                                        kind == ZordUpgradeKind.RANK_UP -> "ASCEND TO LEVEL ${currentZordLevel + 1}"
                                        else -> "UPGRADE ${kind.label.uppercase()}"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }

            // 3. 5-Star & Prestige Progression
            val shards = selectedOwned.shards
            val starColor = remember(starPrestigeBonus.prestigeLevel) {
                ZordStarAndPrestigeCatalog.starColorForPrestige(starPrestigeBonus.prestigeLevel)
            }
            val nextStarCost = remember(starPrestigeBonus.stars) {
                ZordStarAndPrestigeCatalog.starUpgradeCost(starPrestigeBonus.stars)
            }
            val prestigeCoinCost = remember(starPrestigeBonus.prestigeLevel) {
                ZordStarAndPrestigeCatalog.prestigeCoinCost(starPrestigeBonus.prestigeLevel)
            }
            val zordArchetype = remember(selectedDef.id) { ArchetypeCatalog.profileForZord(selectedDef.id) }

            Text(
                text = "5-STAR & PRESTIGE PROGRESSION",
                style = MaterialTheme.typography.labelMedium,
                color = starColor,
                fontWeight = FontWeight.ExtraBold,
            )

            Surface(
                color = CommandDeck,
                border = BorderStroke(
                    1.2.dp,
                    if (starPrestigeBonus.prestigeLevel > 0) starColor.copy(alpha = 0.85f) else MorphinGold.copy(alpha = 0.7f),
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("zord_star_prestige_panel_${selectedDef.id}"),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            (1..ZordStarAndPrestigeCatalog.MAX_ZORD_STARS).forEach { idx ->
                                val filled = idx <= starPrestigeBonus.stars
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Star $idx",
                                    tint = if (filled) starColor else BorderSteel.copy(alpha = 0.45f),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${starPrestigeBonus.stars}★",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = starColor,
                            )
                        }
                        Surface(
                            color = if (starPrestigeBonus.prestigeLevel > 0) starColor.copy(alpha = 0.22f) else SteelSurface,
                            border = BorderStroke(1.dp, if (starPrestigeBonus.prestigeLevel > 0) starColor else BorderSteel),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = if (starPrestigeBonus.prestigeLevel > 0) {
                                    "PRESTIGE ${ZordStarAndPrestigeCatalog.prestigeBadgeText(starPrestigeBonus.prestigeLevel)} • ${ZordStarAndPrestigeCatalog.prestigeTierTitle(starPrestigeBonus.prestigeLevel).uppercase()}"
                                } else {
                                    "PRESTIGE 0 • BASE STARS"
                                },
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (starPrestigeBonus.prestigeLevel > 0) starColor else TextSecondary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Text(
                        text = "${zordArchetype.summaryLabel()} Scaling: " +
                            "HP +${((starPrestigeBonus.totalHpMultiplier - 1f) * 100f).toInt()}% • " +
                            "ATK +${((starPrestigeBonus.totalAtkMultiplier - 1f) * 100f).toInt()}% • " +
                            "DEF +${((starPrestigeBonus.totalDefMultiplier - 1f) * 100f).toInt()}% • " +
                            "SPD +${starPrestigeBonus.totalFlatSpdBonus} • Shards: $shards",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan,
                    )

                    if (nextStarCost != null) {
                        UniversalMaterialBannerFlow(
                            modifier = Modifier.testTag("zord_hangar_star_materials_${selectedDef.id}"),
                        ) {
                            ResourceCostBadge(
                                kind = CanonicalResourceKind.ZORD_SHARD,
                                ownedAmount = shards,
                                requiredAmount = nextStarCost.shardsRequired,
                                labelOverride = "${selectedDef.name} Shards",
                            )
                            ResourceCostBadge(
                                kind = CanonicalResourceKind.POWER_COINS,
                                ownedAmount = data.profile.powerCoins,
                                requiredAmount = nextStarCost.powerCoins,
                            )
                        }
                        val canStarUp = shards >= nextStarCost.shardsRequired && data.profile.powerCoins >= nextStarCost.powerCoins
                        Button(
                            onClick = { onUpgradeZord(selectedDef.id, "star") },
                            enabled = canStarUp,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MorphinGold,
                                contentColor = ObsidianVoid,
                                disabledContainerColor = SteelSurface,
                                disabledContentColor = TextSecondary,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("zord_star_up_${selectedDef.id}"),
                        ) {
                            Text(
                                text = "STAR UP (${starPrestigeBonus.stars}★ → ${nextStarCost.targetStar}★) • ${shards}/${nextStarCost.shardsRequired} SHARDS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        UniversalMaterialBannerFlow(
                            modifier = Modifier.testTag("zord_hangar_prestige_materials_${selectedDef.id}"),
                        ) {
                            ResourceCostBadge(
                                kind = CanonicalResourceKind.POWER_COINS,
                                ownedAmount = data.profile.powerCoins,
                                requiredAmount = prestigeCoinCost,
                            )
                        }
                        val canPrestige = data.profile.powerCoins >= prestigeCoinCost
                        Button(
                            onClick = { onUpgradeZord(selectedDef.id, "prestige") },
                            enabled = canPrestige,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DragonEmerald,
                                contentColor = ObsidianVoid,
                                disabledContainerColor = SteelSurface,
                                disabledContentColor = TextSecondary,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("zord_prestige_${selectedDef.id}"),
                        ) {
                            Text(
                                text = "PRESTIGE TO P${starPrestigeBonus.prestigeLevel + 1} ($prestigeCoinCost COINS)",
                                style = MaterialTheme.typography.labelSmall,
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

@Composable
internal fun ZordAbilitiesDialog(
    selectedDef: ZordDef,
    selectedOwned: OwnedZord?,
    starPrestigeBonus: ZordStarPrestigeBonuses,
    data: GameDashboardData,
    onDismiss: () -> Unit,
) {
    val rank = (selectedOwned?.level ?: 1L).toInt()
    val passives = remember(selectedDef.id) { ZordMasteryCatalog.passivesFor(selectedDef.id) }
    val activeForm = remember(selectedDef.id, selectedOwned?.selectedFormId) {
        ZordTransformationCatalog.activeFormFor(selectedDef.id, selectedOwned)
    }
    val combatProfile = remember(selectedDef.id, activeForm?.formId) {
        ZordCombatReworkCatalog.profileFor(selectedDef.id, activeForm?.formId)
    }

    ZordModalScaffold(
        title = "${selectedDef.name} • Combat Skills & Passives",
        subtitle = if (combatProfile.isMegazord) {
            "Megazord 4-Move Kit • All 3 Classes • ${combatProfile.maxEnergy} EN"
        } else {
            "Zord 3-Move Kit • 2/3 Classes • ${combatProfile.maxEnergy} EN"
        },
        accentColor = DragonEmerald,
        panelTag = "zord_abilities_panel",
        onDismiss = onDismiss,
    ) {
        Surface(
            color = SteelElevated,
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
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
                        text = "MOVE CLASSIFICATIONS",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        combatProfile.availableClassifications
                            .sortedBy { it.ordinal }
                            .forEach { cls ->
                                ZordMoveClassBadge(classification = cls, compact = true)
                            }
                    }
                }
                if (combatProfile.isMegazord) {
                    Text(
                        text = "Quick > Heavy > Guard > Quick • 4-move Megazord kit accesses all three classifications.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MorphinGold,
                    )
                } else if (!combatProfile.missingClassificationReason.isNullOrBlank()) {
                    Text(
                        text = combatProfile.missingClassificationReason,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        combatProfile.moves.forEach { move ->
            val moveAccent = move.megazordCategory?.accentColor ?: move.role.accentColor
            Surface(
                color = SteelSurface,
                border = BorderStroke(1.dp, move.classification.accentColor.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(12.dp),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            ZordMoveClassBadge(classification = move.classification, compact = true)
                            Text(
                                text = move.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = if (move.energyCost > 0) "${move.energyCost} EN • ${move.multiplier}x" else "+${move.baseEnergyGain} EN • ${move.multiplier}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = moveAccent,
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

        ZordModeChangeCatalog.specFor(selectedDef.id)?.let { modeSpec ->
            Surface(
                color = modeSpec.primaryAuraColor.copy(alpha = 0.14f),
                border = BorderStroke(1.2.dp, modeSpec.secondaryAuraColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("zord_in_combat_mode_change_panel"),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "⚡ IN-COMBAT MODE CHANGE (${modeSpec.baseFormName.uppercase()} ↔ ${modeSpec.alternateFormName.uppercase()})",
                        style = MaterialTheme.typography.labelMedium,
                        color = modeSpec.secondaryAuraColor,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Charges 0..100% during Zord combat (+15/turn, +30 Strike, +35 Signature, +20 Hit). Free action +${(modeSpec.instantBarrierPctMaxHp * 100).toInt()}% Max HP Shield & +${modeSpec.instantEnRestore} EN.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                    modeSpec.alternateMoves.forEach { altMove ->
                        Text(
                            text = "• ${modeSpec.alternateFormName}: ${altMove.name} (${altMove.classification.label}, ${altMove.multiplier}x)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        ZordExpeditionPartnershipSection(zordDef = selectedDef, data = data)

        Text(
            text = "UNIQUE PASSIVES (R25/50/75/100) & SHARD SCALING",
            style = MaterialTheme.typography.labelMedium,
            color = CyberCyan,
            fontWeight = FontWeight.ExtraBold,
        )

        val passiveTotals = remember(selectedDef.id, selectedOwned) {
            ZordMasteryCatalog.evaluatePassives(selectedDef.id, selectedOwned)
        }
        Surface(
            color = SteelElevated,
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Duplicate Shard Passive Boost: +${passiveTotals.shardBoostPct}% from ${passiveTotals.duplicateShards} ${selectedDef.name} Shards (uncapped).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MorphinGold,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Star/Prestige (${starPrestigeBonus.stars}★ P${starPrestigeBonus.prestigeLevel}): HP +${((starPrestigeBonus.totalHpMultiplier - 1f) * 100f).toInt()}% • ATK +${((starPrestigeBonus.totalAtkMultiplier - 1f) * 100f).toInt()}% • DEF +${((starPrestigeBonus.totalDefMultiplier - 1f) * 100f).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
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
                    modifier = Modifier.padding(10.dp),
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

@Composable
internal fun ZordCombinationsAndSquadronDialog(
    selectedDef: ZordDef,
    selectedOwned: OwnedZord?,
    data: GameDashboardData,
    onSelectZordId: (String) -> Unit,
    onUpdateMultiZordLoadout: (List<String>) -> Unit,
    onSetActiveCombinedZord: (String) -> Unit,
    onTriggerComboAnim: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ZordModalScaffold(
        title = "Squadron & Rank 100 Combinations",
        subtitle = "3-Slot Multi-Zord Loadout • Ultra Combined Forms",
        accentColor = RangerCrimson,
        panelTag = "zord_combinations_panel",
        onDismiss = onDismiss,
    ) {
        // 3-Slot Multi-Zord Squadron Loadout Card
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
        val selectedUnlocked = selectedOwned?.unlocked == true
        val isSelectedInSquadron = selectedDef.id in activeSquadronIds

        val activeSlotIdx = data.profile.activeFormationSlot.toInt().coerceIn(0, com.example.model.SavedFormationManager.MAX_FORMATIONS - 1)
        val activeSlotName = remember(data.profile.savedFormations, activeSlotIdx) {
            data.profile.savedFormations[activeSlotIdx.toString()]
                ?.let { com.example.model.SavedFormationManager.decode(it)?.name }
                ?: com.example.model.SavedFormationManager.defaultSlotName(activeSlotIdx)
        }

        Surface(
            color = SteelSurface,
            border = BorderStroke(1.2.dp, CyberCyan.copy(alpha = 0.72f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("multi_zord_loadout_card"),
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FORMATION ${activeSlotIdx + 1} (${activeSlotName.uppercase()}) • TRIO (${activeSquadronIds.size}/3)",
                            style = MaterialTheme.typography.labelLarge,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Synced exclusively to Team Formation ${activeSlotIdx + 1}. Formations 1–3 each save their own trio.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                    Surface(
                        onClick = {
                            if (!selectedUnlocked) return@Surface
                            val updated = if (isSelectedInSquadron) {
                                (activeSquadronIds - selectedDef.id).ifEmpty { listOf(selectedDef.id) }
                            } else if (activeSquadronIds.size < ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS) {
                                activeSquadronIds + selectedDef.id
                            } else {
                                activeSquadronIds.dropLast(1) + selectedDef.id
                            }
                            onUpdateMultiZordLoadout(updated)
                        },
                        enabled = selectedUnlocked,
                        color = when {
                            !selectedUnlocked -> CommandDeck
                            isSelectedInSquadron -> RangerCrimson.copy(alpha = 0.24f)
                            else -> DragonEmerald
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                !selectedUnlocked -> BorderSteel
                                isSelectedInSquadron -> RangerCrimson
                                else -> DragonEmerald
                            },
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("multi_zord_toggle_selected_button"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = when {
                                    !selectedUnlocked -> "LOCKED"
                                    isSelectedInSquadron -> "REMOVE ${selectedDef.name.take(10).uppercase()}"
                                    else -> "ASSIGN ${selectedDef.name.take(10).uppercase()}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    !selectedUnlocked -> TextSecondary
                                    isSelectedInSquadron -> TextPrimary
                                    else -> ObsidianVoid
                                },
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (slotIdx in 0 until ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS) {
                        val slotZordId = activeSquadronIds.getOrNull(slotIdx)
                        val slotDef = slotZordId?.let { GameCatalog.getZord(it) }
                        val slotCombo = slotZordId?.let { ZordCombinationCatalog.getCombination(it) }
                        val slotName = slotDef?.name ?: slotCombo?.name ?: "Empty Slot"
                        val slotColor = slotDef?.color ?: slotCombo?.primaryColor
                        val fusionEligible = slotZordId != null && ZordFusionCatalog.isEligibleForFusion(slotZordId)
                        Surface(
                            onClick = {
                                when {
                                    slotDef != null -> onSelectZordId(slotDef.id)
                                    slotCombo != null -> slotCombo.requiredZordIds.firstOrNull()?.let(onSelectZordId)
                                }
                            },
                            color = CommandDeck,
                            border = BorderStroke(
                                1.dp,
                                slotColor?.copy(alpha = 0.85f) ?: BorderSteel,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("multi_zord_slot_$slotIdx"),
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "SLOT ${slotIdx + 1}",
                                    fontSize = 8.sp,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = slotName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (slotColor != null) TextPrimary else TextSecondary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = when {
                                        slotColor == null -> "Tap Zord to assign"
                                        slotCombo != null -> "Combined Form"
                                        fusionEligible -> "Fusion Ready"
                                        else -> "5-Comp Megazord"
                                    },
                                    fontSize = 7.5.sp,
                                    color = when {
                                        slotCombo != null -> MorphinGold
                                        fusionEligible -> DragonEmerald
                                        else -> CyberCyan
                                    },
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = ObsidianVoid,
                    border = BorderStroke(1.dp, DragonEmerald.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "${teamBonus.title}: ${teamBonus.summary}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DragonEmerald,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        teamBonus.combinationAttack?.let { combo ->
                            Text(
                                text = "Combo Attack: ${combo.name} (${combo.multiplier}x Grid Volley)",
                                fontSize = 9.sp,
                                color = MorphinGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "RANK 100 COMPATIBLE ZORD COMBINATIONS",
            style = MaterialTheme.typography.labelMedium,
            color = MorphinGold,
            fontWeight = FontWeight.ExtraBold,
        )

        ZordCombinationCatalog.allCombinations.forEach { combo ->
            val eligible = ZordCombinationCatalog.isCombinationEligible(combo, data.zords)
            val engaged = data.profile.activeCombinedZordId == combo.id || data.profile.activeZordId == combo.id
            val inSquadron = combo.id in activeSquadronIds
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
                    modifier = Modifier.padding(12.dp),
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
                            modifier = Modifier.size(68.dp),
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
                                onTriggerComboAnim(combo.id)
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
                    if (eligible || inSquadron) {
                        OutlinedButton(
                            onClick = {
                                val nextLoadout = if (inSquadron) {
                                    (activeSquadronIds - combo.id).ifEmpty {
                                        listOf(data.zords.firstOrNull { it.unlocked }?.zordId ?: "zord_dino_megazord")
                                    }
                                } else if (activeSquadronIds.size < ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS) {
                                    activeSquadronIds + combo.id
                                } else {
                                    activeSquadronIds.dropLast(1) + combo.id
                                }
                                onUpdateMultiZordLoadout(nextLoadout)
                            },
                            border = BorderStroke(1.2.dp, if (inSquadron) RangerCrimson else CyberCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("toggle_multi_zord_combination_${combo.id}"),
                        ) {
                            Text(
                                text = if (inSquadron) "REMOVE FROM MULTI-ZORD SQUADRON" else "ASSIGN DIRECTLY TO MULTI-ZORD SQUADRON",
                                color = if (inSquadron) RangerCrimson else CyberCyan,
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
internal fun ZordPartnershipDialog(
    selectedDef: ZordDef,
    selectedOwned: OwnedZord?,
    cockpitPassive: ZordPassiveBonus,
    starPrestigeBonus: ZordStarPrestigeBonuses,
    data: GameDashboardData,
    onDismiss: () -> Unit,
) {
    val unlocked = selectedOwned?.unlocked == true
    val starColor = remember(starPrestigeBonus.prestigeLevel) {
        ZordStarAndPrestigeCatalog.starColorForPrestige(starPrestigeBonus.prestigeLevel)
    }
    val formationAvailable = remember(selectedDef.id, data.profile.squadIds) {
        AuricConquerorRules.isAvailableForFormation(selectedDef.id, data.profile.squadIds)
    }
    val formationUnavailableReason = remember(selectedDef.id, data.profile.squadIds) {
        AuricConquerorRules.unavailabilityReason(selectedDef.id, data.profile.squadIds)
    }

    ZordModalScaffold(
        title = "${selectedDef.name} • Pilots & Synergy",
        subtitle = "Cockpit Link • Ranger Partnership Passive",
        accentColor = MorphinGold,
        panelTag = "zord_partnership_dialog",
        onDismiss = onDismiss,
    ) {
        Surface(
            color = CommandDeck,
            border = BorderStroke(1.dp, if (cockpitPassive.isAnyActive) MorphinGold else BorderSteel),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = cockpitPassive.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (cockpitPassive.isAnyActive) MorphinGold else TextSecondary,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = cockpitPassive.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                if (unlocked) {
                    Text(
                        text = "Star Rank: ${starPrestigeBonus.stars}★ • ${ZordStarAndPrestigeCatalog.prestigeTierTitle(starPrestigeBonus.prestigeLevel)} (P${starPrestigeBonus.prestigeLevel})",
                        style = MaterialTheme.typography.labelSmall,
                        color = starColor,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        if (selectedDef.isCharacterGiantForm) {
            val pairedRangerName = selectedDef.requiredFormationRangerId
                ?.let { GameCatalog.getRanger(it)?.name }
                ?: "Paired Ranger"
            Surface(
                color = if (formationAvailable) SuccessGreen.copy(alpha = 0.14f) else RangerCrimson.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, if (formationAvailable) SuccessGreen else RangerCrimson),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (formationAvailable) {
                            "GIANT FORM LINK ACTIVE • ${pairedRangerName.uppercase()} IN FORMATION"
                        } else {
                            "GIANT FORM UNAVAILABLE"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (formationAvailable) SuccessGreen else RangerCrimson,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = if (formationAvailable) {
                            "$pairedRangerName is deployed in your active Ranger formation and may fight at Megazord scale."
                        } else {
                            formationUnavailableReason ?: "Requires $pairedRangerName in your active Ranger formation."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        ZordExpeditionPartnershipSection(zordDef = selectedDef, data = data)
    }
}

@Composable
internal fun ZordQuickJumpDialog(
    sortedZords: List<ZordDef>,
    selectedZordId: String,
    activeZordId: String,
    ownedZords: List<OwnedZord>,
    onSelectZord: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ZordModalScaffold(
        title = "Select Zord Blade (${sortedZords.size})",
        subtitle = "Tap any Zord or Megazord to jump straight to its blade",
        accentColor = CyberCyan,
        panelTag = "zord_quick_jump_dialog",
        onDismiss = onDismiss,
    ) {
        sortedZords.forEach { def ->
            val owned = ownedZords.find { it.zordId == def.id }
            val unlocked = owned?.unlocked == true
            val isSelected = def.id == selectedZordId
            val isActive = def.id == activeZordId
            Surface(
                onClick = {
                    onSelectZord(def.id)
                    onDismiss()
                },
                color = if (isSelected) SteelElevated else SteelSurface,
                border = BorderStroke(
                    width = if (isSelected) 1.6.dp else 1.dp,
                    color = when {
                        isSelected -> def.color
                        isActive -> MorphinGold
                        else -> BorderSteel
                    },
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("zord_jump_item_${def.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        color = ObsidianVoid,
                        border = BorderStroke(1.dp, def.color.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(
                            modifier = Modifier.background(
                                Brush.verticalGradient(
                                    listOf(ObsidianVoid, def.color.copy(alpha = 0.25f), ObsidianVoid),
                                ),
                            ),
                            contentAlignment = Alignment.Center,
                        ) {
                            ZordArtPreview(
                                zordId = def.id,
                                zordName = def.name,
                                primaryColor = def.color,
                                accentColor = def.accentColor,
                                formId = owned?.selectedFormId.orEmpty(),
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = def.name,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) MorphinGold else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${def.season.badgeCode} • ${def.role}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = when {
                            isActive -> "ACTIVE • R${owned?.level ?: 1}"
                            unlocked -> "R${owned.level} • ${owned.stars}★"
                            else -> "LOCKED"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            isActive -> SuccessGreen
                            unlocked -> MorphinGold
                            else -> TextSecondary
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ZordExpeditionPartnershipSection(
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
                text = "Activates automatically on Expeditions when ${partnerDef?.name ?: "the designated Ranger"} deploys with ${zordDef.name}.",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
        }
    }
}

@Composable
private fun DialogComponentStatDiffLine(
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
