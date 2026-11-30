package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.material.icons.filled.Star
import com.example.combat.ZordArtPreview
import com.example.model.ArchetypeCatalog
import com.example.model.AuricConquerorRules
import com.example.model.GameCatalog
import com.example.model.MegazordActionCategory
import com.example.model.OwnedZord
import com.example.model.ZordCollectionStatus
import com.example.model.ZordCombatMoveDef
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordComponentCatalog
import com.example.model.ZordDef
import com.example.model.ZordMasteryCatalog
import com.example.model.ZordMoveClassification
import com.example.model.ZordMoveSlotRole
import com.example.model.ZordStarAndPrestigeCatalog
import com.example.model.ZordSynergyCatalog
import com.example.model.ZordTransformationCatalog
import com.example.ui.components.ArcadeSegmentedBar
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
import com.example.ui.components.NineStatGridPanel
import com.example.ui.components.ResourceCostBadge
import com.example.ui.components.UniversalMaterialBannerFlow
import com.example.ui.components.ZordMoveClassBadge
import com.example.ui.theme.ArcadeCabinetDark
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
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Upgraded Zord Hangar Card displaying the live animated Mecha sprite, full 9-stat
 * telemetry, Assigned Pilot & Season Team passive telemetry, Rank 1..100 XAZord Crystal
 * progression, 4 Unique Zord Passives (Ranks 25/50/75/100) enhanceable with excess XAZord Crystals,
 * 3-move Zord / 4-move Megazord Quick-Heavy-Guard kit summary, and upgrade controls.
 */
@Composable
fun ZordHangarCard(
    def: ZordDef,
    owned: OwnedZord?,
    squadIds: List<String>,
    isActive: Boolean,
    xazordCrystals: Long = 0L,
    powerCoins: Long = 0L,
    onEquip: () -> Unit,
    onAction: (String) -> Unit,
    onUpgradePassive: (Int) -> Unit = {},
    onToggleForm: ((String) -> Unit)? = null,
) {
    val unlocked = owned?.unlocked == true
    val shards = (owned?.shards ?: 0L).toInt()
    val level = (owned?.level ?: 1L).toInt().coerceIn(1, ZordMasteryCatalog.MAX_ZORD_RANK)
    val reactor = (owned?.reactorTier ?: 1L).toInt()
    val chassis = (owned?.chassisTier ?: 1L).toInt()

    val passive = remember(def.id, squadIds) {
        ZordSynergyCatalog.evaluatePassive(def, squadIds)
    }
    val stats = remember(def.id, owned, passive) {
        ZordSynergyCatalog.computeStats(def, owned, passive)
    }
    val assignedPilotNames = remember(def.id) {
        ZordSynergyCatalog.assignedPilotIds(def.id).mapNotNull { GameCatalog.getRanger(it)?.name }
    }
    val zordPassives = remember(def.id) { ZordMasteryCatalog.passivesFor(def.id) }
    val nextRankCost = remember(level) { ZordMasteryCatalog.rankUpgradeCost(level) }
    val combinationsInvolving = remember(def.id) { ZordCombinationCatalog.combinationsInvolving(def.id) }
    val shardStatus = remember(def.id, owned) { ZordMasteryCatalog.evaluateShardCollection(def, owned) }
    val zordArchetype = remember(def.id) { ArchetypeCatalog.profileForZord(def.id) }
    val transformSpec = remember(def.id) { ZordTransformationCatalog.specFor(def.id) }
    val activeForm = remember(def.id, owned?.selectedFormId) {
        ZordTransformationCatalog.activeFormFor(def.id, owned)
    }
    val combatProfile = remember(def.id, activeForm?.formId) {
        ZordCombatReworkCatalog.profileFor(def.id, activeForm?.formId)
    }
    val zordComponents = remember(def.id) { ZordComponentCatalog.componentsFor(def.id) }
    val totalComponentLevels = remember(def.id, owned) {
        zordComponents.sumOf { ZordComponentCatalog.componentLevel(owned, it.id) }
    }
    val maxComponentLevels = zordComponents.size * ZordComponentCatalog.MAX_COMPONENT_LEVEL
    val starPrestigeBonus = remember(def.id, owned) { ZordStarAndPrestigeCatalog.evaluateBonuses(def.id, owned) }
    val starColor = remember(starPrestigeBonus.prestigeLevel) {
        ZordStarAndPrestigeCatalog.starColorForPrestige(starPrestigeBonus.prestigeLevel)
    }
    val nextStarCost = remember(starPrestigeBonus.stars) {
        ZordStarAndPrestigeCatalog.starUpgradeCost(starPrestigeBonus.stars)
    }
    val prestigeCoinCost = remember(starPrestigeBonus.prestigeLevel) {
        ZordStarAndPrestigeCatalog.prestigeCoinCost(starPrestigeBonus.prestigeLevel)
    }

    val isMegazord = combatProfile.isMegazord || def.name.contains("Megazord", ignoreCase = true) || def.isCharacterGiantForm
    val formationAvailable = remember(def.id, squadIds) {
        AuricConquerorRules.isAvailableForFormation(def.id, squadIds)
    }
    val formationUnavailableReason = remember(def.id, squadIds) {
        AuricConquerorRules.unavailabilityReason(def.id, squadIds)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = ArcadePanelDeep),
        border = BorderStroke(if (isActive) 2.5.dp else 1.5.dp, if (isActive) ArcadeNeonGold else def.color.copy(alpha = 0.78f)),
        shape = ArcadePixelShapeMedium,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zord_hangar_card_${def.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top Row: Animated HD Pixel Mecha Showcase + Identity + Equip Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    color = ArcadeCabinetDark,
                    border = BorderStroke(1.5.dp, if (isMegazord) ArcadeNeonGold else def.color.copy(alpha = 0.85f)),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier.size(if (isMegazord) 106.dp else 98.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianVoid,
                                        def.color.copy(alpha = 0.28f),
                                        ArcadeCabinetDark,
                                    ),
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
                            modifier = Modifier.size(if (isMegazord) 100.dp else 92.dp),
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
                            color = def.season.accent.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, def.season.accent),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = def.season.badgeCode,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = def.season.accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        ArchetypeBadgeRow(
                            profile = zordArchetype,
                            compact = true,
                        )
                        val statusColor = when (shardStatus.status) {
                            ZordCollectionStatus.ASSEMBLED -> SuccessGreen
                            ZordCollectionStatus.READY_TO_ASSEMBLE -> MorphinGold
                            ZordCollectionStatus.PARTIALLY_COLLECTED -> CyberCyan
                            ZordCollectionStatus.LOCKED -> TextSecondary
                        }
                        Surface(
                            color = statusColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Text(
                                text = shardStatus.status.label,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = statusColor,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = def.name,
                        fontFamily = PixelifySansFamily,
                        fontSize = 15.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (unlocked) {
                            "PWR ${stats.power} • R$level/${ZordMasteryCatalog.MAX_ZORD_RANK} • Comp $totalComponentLevels/$maxComponentLevels • Core T$reactor • Hull T$chassis"
                        } else {
                            "Matching Shards: ${shardStatus.currentShards} / ${shardStatus.requiredShards} (${def.name})"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (unlocked) MorphinGold else if (shardStatus.status == ZordCollectionStatus.READY_TO_ASSEMBLE) MorphinGold else TextSecondary,
                        fontWeight = FontWeight.Bold,
                    )
                    if (assignedPilotNames.isNotEmpty()) {
                        Text(
                            text = "Pilots: ${assignedPilotNames.joinToString(" / ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (combinationsInvolving.isNotEmpty()) {
                        val comboNames = combinationsInvolving.joinToString(", ") { it.name }
                        Text(
                            text = if (unlocked && level >= ZordMasteryCatalog.MAX_ZORD_RANK) {
                                "Rank 100 Combination Ready: $comboNames"
                            } else {
                                "Rank 100 Combination: $comboNames"
                            },
                            fontSize = 9.sp,
                            color = if (unlocked && level >= ZordMasteryCatalog.MAX_ZORD_RANK) SuccessGreen else MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (def.isCharacterGiantForm) {
                        val pairedRangerName = def.requiredFormationRangerId
                            ?.let { GameCatalog.getRanger(it)?.name }
                            ?: "Paired Ranger"
                        Text(
                            text = if (formationAvailable) {
                                "Formation Link Active: $pairedRangerName Deployed"
                            } else {
                                formationUnavailableReason ?: "Requires $pairedRangerName in your active Ranger formation."
                            },
                            fontSize = 9.sp,
                            color = if (formationAvailable) SuccessGreen else RangerCrimson,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (unlocked) {
                    OutlinedButton(
                        onClick = onEquip,
                        enabled = formationAvailable,
                        border = BorderStroke(
                            1.5.dp,
                            when {
                                !formationAvailable -> BorderSteel
                                isActive -> SuccessGreen
                                else -> DragonEmerald
                            },
                        ),
                        shape = ArcadePixelShapeSmall,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("equip_zord_${def.id}"),
                    ) {
                        Text(
                            text = when {
                                !formationAvailable -> "LOCKED"
                                isActive -> "ACTIVE"
                                else -> "EQUIP"
                            },
                            fontFamily = PixelifySansFamily,
                            fontSize = 11.sp,
                            color = when {
                                !formationAvailable -> TextSecondary
                                isActive -> SuccessGreen
                                else -> DragonEmerald
                            },
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Rank 1..100 Segmented Arcade Progress Bar
            if (unlocked) {
                ArcadeSegmentedBar(
                    progress = (level.toFloat() / ZordMasteryCatalog.MAX_ZORD_RANK.toFloat()).coerceIn(0f, 1f),
                    fillColor = if (level >= ZordMasteryCatalog.MAX_ZORD_RANK) SuccessGreen else ArcadeNeonGold,
                    segments = 14,
                    height = 7.dp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Pre-Deployment Transformation Toggle directly on Transformable Zord Cards
            if (transformSpec != null && activeForm != null) {
                val nextForm = transformSpec.nextFormAfter(activeForm.formId)
                Surface(
                    color = CommandDeck,
                    border = BorderStroke(1.2.dp, activeForm.accentColor.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("zord_transform_panel_${def.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val inCombatModeSpec = remember(def.id) { com.example.model.ZordModeChangeCatalog.specFor(def.id) }
                            Text(
                                text = "ACTIVE FORM: ${activeForm.displayName.uppercase()}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = activeForm.accentColor,
                            )
                            Text(
                                text = "${activeForm.statSummary} • Shared Progression",
                                fontSize = 9.sp,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (inCombatModeSpec != null) {
                                Text(
                                    text = "⚡ IN-COMBAT MODE CHANGE: ${inCombatModeSpec.baseFormName} ↔ ${inCombatModeSpec.alternateFormName}",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (unlocked && onToggleForm != null) {
                            OutlinedButton(
                                onClick = { onToggleForm(nextForm.formId) },
                                border = BorderStroke(1.2.dp, nextForm.accentColor),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("zord_transform_toggle_${def.id}"),
                            ) {
                                Text(
                                    text = "→ ${nextForm.shortLabel.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = nextForm.accentColor,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }

            // Full 9-Stat Zord Telemetry Breakdown (1:1 parity with Nine-Stat Combat Engine)
            NineStatGridPanel(
                stats = stats.nineStats,
                profile = zordArchetype,
            )

            // Pilot & Team Passive Bonus Telemetry Box
            Surface(
                color = CommandDeck,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (passive.isAnyActive) SuccessGreen.copy(alpha = 0.78f) else BorderSteel,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (passive.isAnyActive) SuccessGreen else TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = passive.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (passive.isAnyActive) SuccessGreen else MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = passive.summary,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (passive.isAnyActive) TextPrimary else TextSecondary,
                        )
                    }
                }
            }

            // Reworked Mecha Combat Kit Summary (3 Moves & 2/3 Classes for Zords; 4 Moves & All 3 Classes for Megazords)
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, def.accentColor.copy(alpha = 0.45f)),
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
                            text = if (combatProfile.isMegazord) {
                                "MEGAZORD KIT • 4 MOVES • ${combatProfile.maxEnergy} EN"
                            } else {
                                "ZORD KIT • 3 MOVES • ${combatProfile.maxEnergy} EN"
                            },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            combatProfile.availableClassifications
                                .sortedBy { it.ordinal }
                                .forEach { cls ->
                                    ZordMoveClassBadge(classification = cls, compact = true)
                                }
                        }
                    }
                    if (!combatProfile.isMegazord) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            combatProfile.moves.forEach { move ->
                                ReworkedZordMoveMiniChip(
                                    move = move,
                                    accent = move.role.accentColor,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            combatProfile.moves.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    pair.forEach { move ->
                                        ReworkedZordMoveMiniChip(
                                            move = move,
                                            accent = move.megazordCategory?.accentColor ?: move.role.accentColor,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4 Unique Zord Passives (Ranks 25 / 50 / 75 / 100) — separate from Combination system
            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, def.accentColor.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("zord_passives_section_${def.id}"),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "UNIQUE ZORD PASSIVES (R25/50/75/100)",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            CanonicalResourceIcon(kind = CanonicalResourceKind.ZORD_ALLOY_XA, size = 13.dp)
                            Text(
                                text = "XAZord: $xazordCrystals",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DragonEmerald,
                            )
                        }
                    }
                    if (unlocked) {
                        val passiveTotals = remember(def.id, owned) {
                            ZordMasteryCatalog.evaluatePassives(def.id, owned)
                        }
                        Text(
                            text = "Shard Passive Boost: +${passiveTotals.shardBoostPct}% from ${passiveTotals.duplicateShards} ${def.name} Shards (continuous, uncapped)",
                            fontSize = 9.5.sp,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    // 5-Star & Prestige Zord Shard Progression Panel
                    if (unlocked) {
                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.84f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (starPrestigeBonus.prestigeLevel > 0) starColor.copy(alpha = 0.85f) else MorphinGold.copy(alpha = 0.65f),
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("zord_star_prestige_panel_${def.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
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
                                        color = if (starPrestigeBonus.prestigeLevel > 0) starColor.copy(alpha = 0.22f) else CommandDeck,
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
                                    text = "${zordArchetype.summaryLabel()} Star/Prestige Scaling: " +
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
                                        modifier = Modifier.testTag("zord_hangar_star_materials_${def.id}"),
                                    ) {
                                        ResourceCostBadge(
                                            kind = CanonicalResourceKind.ZORD_SHARD,
                                            ownedAmount = shards.toLong(),
                                            requiredAmount = nextStarCost.shardsRequired.toLong(),
                                            labelOverride = "${def.name} Shards",
                                        )
                                        ResourceCostBadge(
                                            kind = CanonicalResourceKind.POWER_COINS,
                                            ownedAmount = powerCoins,
                                            requiredAmount = nextStarCost.powerCoins,
                                        )
                                    }
                                    val canStarUp = shards >= nextStarCost.shardsRequired && powerCoins >= nextStarCost.powerCoins
                                    Button(
                                        onClick = { onAction("star") },
                                        enabled = canStarUp,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MorphinGold,
                                            contentColor = ObsidianVoid,
                                            disabledContainerColor = CommandDeck,
                                            disabledContentColor = TextSecondary,
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("zord_star_up_${def.id}"),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            CanonicalResourceIcon(kind = CanonicalResourceKind.ZORD_SHARD, size = 14.dp)
                                            CanonicalResourceIcon(kind = CanonicalResourceKind.POWER_COINS, size = 14.dp)
                                            Text(
                                                text = "STAR UP (${starPrestigeBonus.stars}★ → ${nextStarCost.targetStar}★) • ${shards}/${nextStarCost.shardsRequired} SHARDS + ${nextStarCost.powerCoins} COINS",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                } else {
                                    UniversalMaterialBannerFlow(
                                        modifier = Modifier.testTag("zord_hangar_prestige_materials_${def.id}"),
                                    ) {
                                        ResourceCostBadge(
                                            kind = CanonicalResourceKind.POWER_COINS,
                                            ownedAmount = powerCoins,
                                            requiredAmount = prestigeCoinCost,
                                        )
                                    }
                                    val canPrestige = powerCoins >= prestigeCoinCost
                                    Button(
                                        onClick = { onAction("prestige") },
                                        enabled = canPrestige,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DragonEmerald,
                                            contentColor = ObsidianVoid,
                                            disabledContainerColor = CommandDeck,
                                            disabledContentColor = TextSecondary,
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("zord_prestige_${def.id}"),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            CanonicalResourceIcon(kind = CanonicalResourceKind.POWER_COINS, size = 14.dp)
                                            Text(
                                                text = "PRESTIGE TO P${starPrestigeBonus.prestigeLevel + 1} (RESETS TO 1★ + PERMANENT STAT BOOST • $prestigeCoinCost COINS)",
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

                    zordPassives.forEach { pDef ->
                        val isPassiveUnlocked = unlocked && level >= pDef.unlockRank

                        Surface(
                            color = ObsidianVoid.copy(alpha = 0.72f),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isPassiveUnlocked) pDef.accentColor.copy(alpha = 0.7f) else BorderSteel,
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Text(
                                            text = "R${pDef.unlockRank}",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isPassiveUnlocked) SuccessGreen else TextSecondary,
                                        )
                                        Text(
                                            text = pDef.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isPassiveUnlocked) TextPrimary else TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                    }
                                    Text(
                                        text = pDef.description,
                                        fontSize = 9.sp,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                Surface(
                                    color = if (isPassiveUnlocked) SuccessGreen.copy(alpha = 0.16f) else CommandDeck,
                                    border = BorderStroke(1.dp, if (isPassiveUnlocked) SuccessGreen.copy(alpha = 0.6f) else BorderSteel),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = if (isPassiveUnlocked) "ACTIVE" else "RANK ${pDef.unlockRank}",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isPassiveUnlocked) SuccessGreen else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Unlock or Upgrade Controls
            if (!unlocked) {
                val masterZordSource = remember(def.id) {
                    com.example.model.TerraVentureCatalog.exclusiveMasterSourceForZord(def.id)
                }
                if (com.example.model.EarthPrimeCampaignCatalog.isAct3ReservedZord(def.id)) {
                    Surface(
                        color = CyberCyan.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, CyberCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "RESERVED FOR ACT III • UNLOCKS VIA ASTRO MEGASHIP EVENT",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                } else if (masterZordSource != null) {
                    Surface(
                        color = MorphinGold.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, MorphinGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zord_hangar_master_exclusive_${def.id}"),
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
                    UniversalMaterialBannerFlow(
                        modifier = Modifier.testTag("zord_hangar_unlock_materials_${def.id}"),
                    ) {
                        ResourceCostBadge(
                            kind = CanonicalResourceKind.ZORD_SHARD,
                            ownedAmount = shards.toLong(),
                            requiredAmount = def.unlockShards.toLong(),
                            labelOverride = "${def.name} Shards",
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
                    Button(
                        onClick = { onAction("unlock") },
                        enabled = shards >= def.unlockShards,
                        colors = ButtonDefaults.buttonColors(containerColor = RangerCrimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("unlock_zord_${def.id}"),
                    ) {
                        Text(
                            text = if (shards >= def.unlockShards) "ASSEMBLE ${def.name.uppercase()}" else "NEED ${def.unlockShards - shards} MATCHING ${def.name.uppercase()} SHARDS",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                if (nextRankCost != null) {
                    UniversalMaterialBannerFlow(
                        modifier = Modifier.testTag("zord_hangar_rank_materials_${def.id}"),
                    ) {
                        ResourceCostBadge(
                            kind = CanonicalResourceKind.ZORD_ALLOY_XA,
                            ownedAmount = xazordCrystals,
                            requiredAmount = nextRankCost.xazordCrystals,
                        )
                        if (nextRankCost.powerCoins > 0L) {
                            ResourceCostBadge(
                                kind = CanonicalResourceKind.POWER_COINS,
                                ownedAmount = powerCoins,
                                requiredAmount = nextRankCost.powerCoins,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val canRankUp = nextRankCost != null &&
                        xazordCrystals >= nextRankCost.xazordCrystals &&
                        powerCoins >= nextRankCost.powerCoins
                    OutlinedButton(
                        onClick = { onAction("level") },
                        enabled = nextRankCost != null && canRankUp,
                        border = BorderStroke(1.dp, if (nextRankCost == null) SuccessGreen else DragonEmerald),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .heightIn(min = 48.dp)
                            .testTag("zord_level_${def.id}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            CanonicalResourceIcon(kind = CanonicalResourceKind.ZORD_ALLOY_XA, size = 13.dp)
                            Text(
                                text = if (nextRankCost == null) "MAX R100" else "RANK+ • ${nextRankCost.xazordCrystals} XA",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (nextRankCost == null) SuccessGreen else DragonEmerald,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { onAction("reactor") },
                        border = BorderStroke(1.dp, MorphinGold),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("zord_core_${def.id}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            CanonicalResourceIcon(kind = CanonicalResourceKind.ZORD_MAT_Y, size = 13.dp)
                            Text("CORE • ${reactor * 3}", style = MaterialTheme.typography.labelSmall, color = MorphinGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    OutlinedButton(
                        onClick = { onAction("chassis") },
                        border = BorderStroke(1.dp, CyberCyan),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("zord_hull_${def.id}"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            CanonicalResourceIcon(kind = CanonicalResourceKind.ZORD_MAT_X, size = 13.dp)
                            Text("HULL • ${chassis * 3}", style = MaterialTheme.typography.labelSmall, color = CyberCyan, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZordStatTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, BorderSteel),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
            Text(value, style = MaterialTheme.typography.labelLarge, color = color, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ReworkedZordMoveMiniChip(
    move: ZordCombatMoveDef,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val energyBadge = if (move.energyCost > 0) "${move.energyCost} EN" else "+${move.baseEnergyGain} EN"
    val subText = if (move.shieldPercent > 0f) "SHIELD+FIX" else "${move.multiplier}x ${move.damageCategory.offensiveStat.shortLabel}"
    Surface(
        color = ObsidianVoid.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, move.classification.accentColor.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ZordMoveClassBadge(classification = move.classification, compact = true)
                Text(
                    text = energyBadge,
                    fontSize = 8.sp,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
            }
            Text(
                text = move.name,
                fontSize = 9.5.sp,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subText,
                fontSize = 8.sp,
                color = TextSecondary,
                maxLines = 1,
            )
        }
    }
}
