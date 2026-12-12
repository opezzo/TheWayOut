package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArchetypeCatalog
import com.example.model.AuricConquerorRules
import com.example.model.BattleTowerId
import com.example.model.ColorSeasonPassCatalog
import com.example.model.CombatArchetype
import com.example.model.CombatStatType
import com.example.model.EarthPrimeCampaignCatalog
import com.example.model.ExpeditionShopCatalog
import com.example.model.GameCatalog
import com.example.model.MachineWeaponCatalog
import com.example.model.MasterId
import com.example.model.OwnedZord
import com.example.model.RangerDef
import com.example.model.RangerModeChangeCatalog
import com.example.model.RangerNineStatCatalog
import com.example.model.RangerSeason
import com.example.model.SignatureWeaponCatalog
import com.example.model.SpecialCampaignCatalog
import com.example.model.SpecialOpsCatalog
import com.example.model.StatusEffectCategory
import com.example.model.StatusEffectRegistry
import com.example.model.StatusEffectType
import com.example.model.TerraVentureCatalog
import com.example.model.ZordCombatMoveDef
import com.example.model.ZordCombatReworkCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordCombinationDef
import com.example.model.ZordDef
import com.example.model.ZordNineStatCatalog
import com.example.model.ZordTransformationCatalog
import com.example.ui.components.ArcadePixelBadge
import com.example.ui.components.ArcadePixelPanel
import com.example.ui.components.ArcadeSectionHeader
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.NineStatGridPanel
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.components.StatusEffectIconBadge
import com.example.ui.components.ZordMoveClassBadge
import com.example.ui.hd2d.Hd2dSignatureWeaponSprite
import com.example.ui.components.ZordPixelPortraitThumbnail
import com.example.ui.hd2d.zordVisualFormFor
import com.example.ui.theme.ArcadeCabinetDark
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadeNeonMagenta
import com.example.ui.theme.ArcadeNeonOrange
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.ArcadePixelShapeSmall
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.GameDashboardData

/**
 * Live-synchronized Ranger Codex tab reading directly from [GameCatalog.rangers],
 * [ArchetypeCatalog], [RangerNineStatCatalog], and [SignatureWeaponCatalog].
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CodexRangersTab(
    data: GameDashboardData,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var archetypeFilter by remember { mutableStateOf<CombatArchetype?>(null) }
    var seasonFilter by remember { mutableStateOf<RangerSeason?>(null) }
    var expandedRangerId by remember { mutableStateOf<String?>(null) }

    val allRangers = remember { GameCatalog.selectableRangers }
    val ownedById = remember(data.rangers) { data.rangers.associateBy { it.rangerId } }

    val filtered = remember(allRangers, query, archetypeFilter, seasonFilter) {
        val q = query.trim().lowercase()
        allRangers.filter { ranger ->
            val profile = ArchetypeCatalog.profileForRanger(ranger.id)
            val matchesQuery = q.isEmpty() ||
                ranger.name.lowercase().contains(q) ||
                ranger.title.lowercase().contains(q) ||
                ranger.season.label.lowercase().contains(q) ||
                profile.summaryLabel().lowercase().contains(q)
            val matchesArch = archetypeFilter == null ||
                profile.primary == archetypeFilter ||
                profile.secondary == archetypeFilter
            val matchesSeason = seasonFilter == null || seasonFilter in ranger.allSeasons
            matchesQuery && matchesArch && matchesSeason
        }
    }

    val unlockedCount = remember(allRangers, ownedById) {
        allRangers.count { ownedById[it.id]?.unlocked == true }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("codex_rangers_tab"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "LIVE RANGER ARCHIVE • ${filtered.size}/${allRangers.size}",
                    fontFamily = PixelifySansFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArcadeNeonCyan,
                )
                ArcadePixelBadge(
                    text = "$unlockedCount/${allRangers.size} RECRUITED",
                    accent = ArcadeNeonGold,
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        text = "Search Ranger, title, season, or archetype...",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ArcadeNeonCyan) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = ArcadePixelShapeSmall,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArcadeNeonCyan,
                    unfocusedBorderColor = BorderSteel,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("codex_rangers_search"),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CodexCompactArcadeChip(
                    label = "ALL ROLES",
                    selected = archetypeFilter == null,
                    accent = ArcadeNeonCyan,
                    onClick = { archetypeFilter = null },
                )
                CombatArchetype.entries.forEach { arch ->
                    CodexCompactArcadeChip(
                        label = arch.displayName.uppercase(),
                        selected = archetypeFilter == arch,
                        accent = arch.color,
                        onClick = { archetypeFilter = if (archetypeFilter == arch) null else arch },
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CodexCompactArcadeChip(
                    label = "ALL SEASONS",
                    selected = seasonFilter == null,
                    accent = ArcadeNeonGold,
                    onClick = { seasonFilter = null },
                )
                RangerSeason.entries.forEach { season ->
                    CodexCompactArcadeChip(
                        label = season.badgeCode,
                        selected = seasonFilter == season,
                        accent = season.accent,
                        onClick = { seasonFilter = if (seasonFilter == season) null else season },
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .weight(1f)
                .testTag("codex_rangers_list"),
        ) {
            item {
                CodexRangerGemsInventoryCard(data)
            }
            items(filtered, key = { it.id }) { ranger ->
                val owned = ownedById[ranger.id]
                val unlocked = owned?.unlocked == true
                val expanded = expandedRangerId == ranger.id
                CodexRangerEntryCard(
                    ranger = ranger,
                    unlocked = unlocked,
                    level = (owned?.level ?: 1L).toInt(),
                    stars = (owned?.stars ?: 1L).toInt(),
                    expanded = expanded,
                    onToggleExpand = {
                        expandedRangerId = if (expanded) null else ranger.id
                    },
                )
            }
        }
    }
}

@Composable
private fun CodexRangerGemsInventoryCard(
    data: GameDashboardData,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    var filterMode by remember { mutableStateOf("ALL") }

    val allRangers = remember { GameCatalog.selectableRangers }
    val ownedMap = remember(data.rangers) { data.rangers.associateBy { it.rangerId } }
    val totalGems = remember(data.rangers) {
        data.rangers.sumOf { it.shards }
    }

    val displayedRangers = remember(allRangers, ownedMap, filterMode) {
        allRangers.filter { r ->
            val owned = ownedMap[r.id]
            val unlocked = owned?.unlocked == true
            val shards = owned?.shards ?: 0L
            when (filterMode) {
                "READY" -> !unlocked && shards >= r.unlockShards
                "OWNED" -> unlocked
                "LOCKED" -> !unlocked
                else -> true
            }
        }
    }

    ArcadePixelPanel(
        borderColor = ArcadeNeonCyan,
        backgroundColor = ArcadePanelDeep,
        onClick = { expanded = !expanded },
        modifier = modifier
            .fillMaxWidth()
            .testTag("codex_ranger_gems_inventory_card"),
    ) {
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Diamond,
                        contentDescription = null,
                        tint = ArcadeNeonCyan,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "RANGER GEMS INVENTORY",
                        fontFamily = PixelifySansFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonCyan,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ArcadePixelBadge(
                        text = "$totalGems TOTAL GEMS",
                        accent = ArcadeNeonGold,
                        fontSize = 9.sp,
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = ArcadeNeonCyan,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            if (expanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf("ALL" to "All", "READY" to "Ready", "OWNED" to "Owned", "LOCKED" to "Locked").forEach { (mode, label) ->
                        val sel = filterMode == mode
                        Surface(
                            onClick = { filterMode = mode },
                            color = if (sel) ArcadeNeonCyan.copy(alpha = 0.25f) else SteelSurface,
                            border = BorderStroke(1.dp, if (sel) ArcadeNeonCyan else BorderSteel),
                            shape = RoundedCornerShape(4.dp),
                        ) {
                            Text(
                                text = label,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (sel) ArcadeNeonCyan else TextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    displayedRangers.take(24).forEach { r ->
                        val owned = ownedMap[r.id]
                        val unlocked = owned?.unlocked == true
                        val shards = owned?.shards ?: 0L
                        val ready = !unlocked && shards >= r.unlockShards

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SteelSurface.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(r.color),
                                )
                                Text(
                                    text = r.name,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                )
                            }
                            Text(
                                text = if (ready) "$shards/${r.unlockShards} (READY!)" else if (unlocked) "$shards Gems held" else "$shards/${r.unlockShards} Gems",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (ready) ArcadeNeonEmerald else if (unlocked) MorphinGold else TextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodexRangerEntryCard(
    ranger: RangerDef,
    unlocked: Boolean,
    level: Int,
    stars: Int,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
) {
    val archetypeProfile = remember(ranger.id) { ArchetypeCatalog.profileForRanger(ranger.id) }
    val baseNineStats = remember(ranger.id) { RangerNineStatCatalog.baseStatsFor(ranger.id) }
    val weapon = remember(ranger.id) { SignatureWeaponCatalog.weaponFor(ranger.id) }
    val unlockSource = remember(ranger.id) { resolveRangerUnlockSource(ranger.id) }

    ArcadePixelPanel(
        borderColor = if (unlocked) ranger.color else BorderSteel,
        backgroundColor = ArcadePanelDeep,
        onClick = onToggleExpand,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("codex_ranger_${ranger.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RangerPortraitThumbnail(
                    rangerId = ranger.id,
                    rangerName = ranger.name,
                    accentColor = if (unlocked) ranger.color else BorderSteel,
                    size = 54.dp,
                    locked = !unlocked,
                    fallbackDef = ranger,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = ranger.name,
                            fontFamily = PixelifySansFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        ArcadePixelBadge(
                            text = ranger.season.badgeCode,
                            accent = ranger.season.accent,
                        )
                    }
                    Text(
                        text = ranger.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    ArchetypeBadgeRow(profile = archetypeProfile, compact = true)
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ArcadePixelBadge(
                        text = if (unlocked) "LV.$level • ${stars}★" else "LOCKED",
                        accent = if (unlocked) SuccessGreen else TextMuted,
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse Ranger details" else "Expand Ranger details",
                        tint = ArcadeNeonCyan,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Text(
                text = "SOURCE: $unlockSource",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = ArcadeNeonGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (expanded) {
                NineStatGridPanel(
                    stats = baseNineStats,
                    profile = archetypeProfile,
                )
                Surface(
                    color = ArcadeCabinetDark,
                    border = BorderStroke(1.dp, weapon.accentColor.copy(alpha = 0.7f)),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Hd2dSignatureWeaponSprite(
                            rangerId = ranger.id,
                            size = 42.dp,
                            showArcadeFrame = true,
                            accentOverride = weapon.accentColor,
                            animateGlow = false,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "SIGNATURE WEAPON: ${weapon.name.uppercase()} (${weapon.archetype})",
                                fontFamily = PixelifySansFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = weapon.accentColor,
                            )
                            Text(
                                text = "${weapon.passiveTitle} — ${weapon.passiveDescription}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
                val modeChangeSpecs = remember(ranger.id) { RangerModeChangeCatalog.specsFor(ranger.id) }
                modeChangeSpecs.forEach { modeChangeSpec ->
                    Surface(
                        color = ArcadeCabinetDark,
                        border = BorderStroke(1.dp, modeChangeSpec.primaryAuraColor.copy(alpha = 0.72f)),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = "IN-COMBAT MODE CHANGE: ${modeChangeSpec.modeName.uppercase()}",
                                fontFamily = PixelifySansFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = modeChangeSpec.primaryAuraColor,
                            )
                            Text(
                                text = modeChangeSpec.statSummaryLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary,
                            )
                            modeChangeSpec.unlockSourceHint?.takeIf { it.isNotBlank() }?.let { hint ->
                                Text(
                                    text = "Activation Requirement: $hint",
                                    fontSize = 9.5.sp,
                                    color = ArcadeNeonGold,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
                val modifiedWeapons = remember(ranger.id) {
                    MachineWeaponCatalog.allModifiedWeaponsForRanger(ranger.id)
                }
                modifiedWeapons.forEach { modWeapon ->
                    val isMastered = modWeapon.id.startsWith("weapon_mastered_")
                    Surface(
                        color = ArcadeCabinetDark,
                        border = BorderStroke(1.dp, (if (isMastered) ArcadeNeonGold else MorphinGold).copy(alpha = 0.72f)),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = if (isMastered) {
                                    "MASTERED WEAPON: ${modWeapon.name.uppercase()}"
                                } else {
                                    "MACHINE ALTERNATE WEAPON: ${modWeapon.name.uppercase()}"
                                },
                                fontFamily = PixelifySansFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMastered) ArcadeNeonGold else MorphinGold,
                            )
                            Text(
                                text = "Passives: ${modWeapon.passiveOption1.name} / ${modWeapon.passiveOption2.name} • ${modWeapon.subtitle}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CodexMovePill("PHYSICAL", ranger.physical.name, CyberCyan, Modifier.weight(1f))
                    CodexMovePill("MELEE", ranger.melee.name, ArcadeNeonOrange, Modifier.weight(1f))
                    CodexMovePill("SPECIAL", ranger.special.name, ArcadeNeonGold, Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Live-synchronized Zord & Rank-100 Megazord Combination Codex tab.
 * Reads strictly from [GameCatalog.zords], [ZordCombinationCatalog.allCombinations],
 * [ZordTransformationCatalog], and [ZordNineStatCatalog].
 */
@Composable
fun CodexZordsTab(
    data: GameDashboardData,
    modifier: Modifier = Modifier,
) {
    var expandedZordId by remember { mutableStateOf<String?>(null) }
    val previewFormIds = remember { mutableStateMapOf<String, String>() }

    val allZords = remember { GameCatalog.zords }
    val ownedZordsById = remember(data.zords) { data.zords.associateBy { it.zordId } }
    val combinations = remember { ZordCombinationCatalog.allCombinations }
    val unlockedCount = remember(allZords, ownedZordsById) {
        allZords.count { ownedZordsById[it.id]?.unlocked == true }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("codex_zords_tab"),
    ) {
        item {
            ArcadeSectionHeader(
                title = "INDIVIDUAL ZORDS & MEGAZORDS",
                accent = ArcadeNeonCyan,
                trailingBadge = "$unlockedCount/${allZords.size} ASSEMBLED",
            )
        }

        items(allZords, key = { it.id }) { zord ->
            val owned = ownedZordsById[zord.id]
            val unlocked = owned?.unlocked == true
            val transformSpec = remember(zord.id) { ZordTransformationCatalog.specFor(zord.id) }
            val activeFormId = previewFormIds[zord.id]
                ?: owned?.selectedFormId?.takeIf { it.isNotBlank() }
                ?: transformSpec?.defaultFormId.orEmpty()
            val activeForm = transformSpec?.resolveForm(activeFormId)
            val expanded = expandedZordId == zord.id

            CodexZordEntryCard(
                zord = zord,
                unlocked = unlocked,
                rank = (owned?.level ?: 1L).toInt(),
                activeFormId = activeFormId,
                activeFormLabel = activeForm?.displayName,
                activeFormSummary = activeForm?.statSummaryText,
                canToggleForm = transformSpec != null,
                expanded = expanded,
                onToggleForm = {
                    if (transformSpec != null) {
                        previewFormIds[zord.id] = transformSpec.nextFormAfter(activeFormId).formId
                    }
                },
                onToggleExpand = {
                    expandedZordId = if (expanded) null else zord.id
                },
            )
        }

        item {
            Spacer(modifier = Modifier.size(4.dp))
            ArcadeSectionHeader(
                title = "ESTABLISHED RANK-100 COMBINATIONS",
                accent = ArcadeNeonGold,
                trailingBadge = "${combinations.size} VERIFIED",
            )
        }

        items(combinations, key = { it.id }) { combo ->
            CodexCombinationCard(combo = combo, ownedZordsById = ownedZordsById)
        }
    }
}

@Composable
private fun CodexZordEntryCard(
    zord: ZordDef,
    unlocked: Boolean,
    rank: Int,
    activeFormId: String,
    activeFormLabel: String?,
    activeFormSummary: String?,
    canToggleForm: Boolean,
    expanded: Boolean,
    onToggleForm: () -> Unit,
    onToggleExpand: () -> Unit,
) {
    val archetype = remember(zord.id) { ArchetypeCatalog.profileForZord(zord.id) }
    val baseStats = remember(zord.id) { ZordNineStatCatalog.baseStatsFor(zord.id) }
    val visualForm = remember(zord.id, activeFormId) { zordVisualFormFor(zord.id, activeFormId) }
    val unlockSource = remember(zord.id) { resolveZordUnlockSource(zord.id) }
    val isMegazord = remember(zord.id, activeFormId) {
        com.example.model.ZordCombatReworkCatalog.profileFor(zord.id, activeFormId).isMegazord ||
            com.example.model.ZordCollectionCatalog.categoryFor(zord.id) == com.example.model.ZordCollectionCategory.MEGAZORD ||
            zord.name.contains("Megazord", ignoreCase = true) ||
            zord.isCharacterGiantForm
    }

    ArcadePixelPanel(
        borderColor = if (isMegazord) ArcadeNeonGold else zord.color,
        backgroundColor = ArcadePanelDeep,
        onClick = onToggleExpand,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("codex_zord_${zord.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ZordPixelPortraitThumbnail(
                    zordId = zord.id,
                    zordName = zord.name,
                    primaryColor = zord.color,
                    accentColor = if (isMegazord) ArcadeNeonGold else zord.accentColor,
                    formId = activeFormId,
                    size = if (isMegazord) 64.dp else 56.dp,
                    locked = !unlocked,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = zord.name,
                            fontFamily = PixelifySansFamily,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        ArcadePixelBadge(
                            text = zord.season.badgeCode,
                            accent = zord.season.accent,
                        )
                    }
                    Text(
                        text = "${visualForm.name.replace('_', ' ')} • ${zord.role}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    ArchetypeBadgeRow(profile = archetype, compact = true)
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ArcadePixelBadge(
                        text = if (unlocked) "RANK $rank" else "LOCKED",
                        accent = if (unlocked) SuccessGreen else TextMuted,
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Collapse Zord details" else "Expand Zord details",
                        tint = ArcadeNeonCyan,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Text(
                text = "SOURCE: $unlockSource",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = ArcadeNeonGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (canToggleForm && activeFormLabel != null) {
                Surface(
                    onClick = onToggleForm,
                    color = ArcadeCabinetDark,
                    border = BorderStroke(1.dp, ArcadeNeonCyan.copy(alpha = 0.8f)),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("codex_zord_transform_${zord.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = "Preview alternate Zord form",
                            tint = ArcadeNeonCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TRANSFORMABLE FORM: ${activeFormLabel.uppercase()}",
                                fontFamily = PixelifySansFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ArcadeNeonCyan,
                            )
                            if (!activeFormSummary.isNullOrBlank()) {
                                Text(
                                    text = "$activeFormSummary • Tap to preview alternate form",
                                    fontSize = 9.sp,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            if (expanded) {
                NineStatGridPanel(stats = baseStats, profile = archetype)
                val combatProfile = remember(zord.id, activeFormId) {
                    ZordCombatReworkCatalog.profileFor(zord.id, activeFormId)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (combatProfile.isMegazord) "MEGAZORD MOVES (4)" else "ZORD MOVES (3)",
                        fontFamily = PixelifySansFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonCyan,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    combatProfile.availableClassifications.forEach { cls ->
                        ZordMoveClassBadge(classification = cls, compact = true)
                    }
                }
                combatProfile.moves.chunked(2).forEach { rowMoves ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowMoves.forEach { move ->
                            CodexZordMovePill(move = move, modifier = Modifier.weight(1f))
                        }
                        if (rowMoves.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CodexCombinationCard(
    combo: ZordCombinationDef,
    ownedZordsById: Map<String, OwnedZord>,
) {
    val reqNames = remember(combo.id) {
        combo.requiredZordIds.map { id -> GameCatalog.getZord(id)?.name ?: id }
    }
    val isReady = remember(combo.id, ownedZordsById) {
        combo.requiredZordIds.all { reqId ->
            val owned = ownedZordsById[reqId]
            owned?.unlocked == true && owned.level >= combo.requiredRank
        }
    }

    ArcadePixelPanel(
        borderColor = if (isReady) SuccessGreen else ArcadeNeonGold,
        backgroundColor = ArcadePanelDeep,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("codex_combo_${combo.id}"),
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ZordPixelPortraitThumbnail(
                    zordId = combo.id,
                    zordName = combo.name,
                    primaryColor = combo.primaryColor,
                    accentColor = combo.accentColor,
                    size = 64.dp,
                    locked = false,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = combo.name.uppercase(),
                        fontFamily = PixelifySansFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ArcadeNeonGold,
                    )
                    Text(
                        text = combo.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "REQUIRES: ${reqNames.joinToString(" + ")} (Rank ${combo.requiredRank})",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isReady) SuccessGreen else ArcadeNeonCyan,
                    )
                }
            }
            Text(
                text = combo.loreNote,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
            Text(
                text = "FINISHER: ${combo.finisher.name} (${combo.finisher.multiplier}x) • HP x${combo.combinedHpMultiplier} • ATK x${combo.combinedAtkMultiplier} • DEF x${combo.combinedDefMultiplier}",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = ArcadeNeonEmerald,
            )
        }
    }
}

/**
 * Live-synchronized Combat & Gameplay Systems Guide tab reflecting the exact
 * Nine-Stat system, Six-Archetype wheel, Dual-Archetype secondary-only drawbacks,
 * Status Effects, Special Ops, Expeditions, Events, and Battle Towers.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CodexSystemsGuideTab(
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("codex_systems_tab"),
    ) {
        // 1. Nine-Stat Combat System
        item {
            ArcadePixelPanel(
                borderColor = ArcadeNeonCyan,
                backgroundColor = ArcadePanelDeep,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    ArcadeSectionHeader(
                        title = "NINE-STAT COMBAT ENGINE",
                        accent = ArcadeNeonCyan,
                        trailingBadge = "3 DAMAGE TYPES",
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CombatStatType.entries.forEach { stat ->
                            ArcadePixelBadge(
                                text = "${stat.shortLabel} • ${stat.displayName.uppercase()}",
                                accent = ArcadeNeonCyan,
                            )
                        }
                    }
                    Text(
                        text = "• MELEE DAMAGE: Attack (ATK) vs Defense (DEF)\n" +
                            "• RANGED DAMAGE: Ranged Attack (R-ATK) vs Ranged Defense (R-DEF)\n" +
                            "• SPECIAL / GRID DAMAGE: Special Attack (S-ATK) vs Special Defense (S-DEF)\n" +
                            "• ACCURACY (ACC): Governs hit probability cleanly without inflating raw damage.\n" +
                            "• SPEED (SPD): Governs combat tempo and turn-order queue priority.\n" +
                            "• ADDITIVE MODIFIERS: Archetypes, passives, buffs, and form shifts stack additively.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        lineHeight = 18.sp,
                    )
                }
            }
        }

        // 2. Six-Archetype Wheel & Dual-Archetype Rule
        item {
            ArcadePixelPanel(
                borderColor = ArcadeNeonGold,
                backgroundColor = ArcadePanelDeep,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ArcadeSectionHeader(
                        title = "SIX-ARCHETYPE WHEEL",
                        accent = ArcadeNeonGold,
                        trailingBadge = "VGD>CND>SNT>MRK>INF>ENG",
                    )
                    Surface(
                        color = ArcadeCabinetDark,
                        border = BorderStroke(1.dp, ArcadeNeonGold.copy(alpha = 0.7f)),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "DUAL-ARCHETYPE RULE: Single-archetype units receive only their primary archetype's bonuses and drawback. Dual-archetype units gain bonuses from BOTH archetypes and receive drawbacks EXCLUSIVELY from their secondary archetype.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcadeNeonGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                    CombatArchetype.entries.forEach { arch ->
                        Surface(
                            color = ArcadeCabinetDark,
                            border = BorderStroke(1.dp, arch.color.copy(alpha = 0.7f)),
                            shape = ArcadePixelShapeSmall,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "${arch.displayName.uppercase()} [${arch.shortCode}]",
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = arch.color,
                                    )
                                    Text(
                                        text = "BEATS ${arch.strongAgainst.shortCode} • WEAK TO ${arch.weakAgainst.shortCode}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextSecondary,
                                    )
                                }
                                Text(
                                    text = "+${arch.positiveAlignment1.shortLabel}, +${arch.positiveAlignment2.shortLabel}  |  -${arch.negativeAlignment.shortLabel}  •  ${arch.roleSummary}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2b. Zord & Megazord Tactical Combat Overhaul
        item {
            ArcadePixelPanel(
                borderColor = MorphinGold,
                backgroundColor = ArcadePanelDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("codex_zord_combat_guide"),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    ArcadeSectionHeader(
                        title = "ZORD & MEGAZORD CLASH COMBAT",
                        accent = MorphinGold,
                        trailingBadge = "QUICK > HEAVY > GUARD",
                    )
                    Text(
                        text = "• INDIVIDUAL ZORDS (3 MOVES • 80 EN CAP): Deploy 3 classified moves covering 2 of 3 classifications tailored to each Zord's combat role.\n" +
                            "• MEGAZORDS & COMBOS (4 MOVES • 120 EN CAP): Command 4 moves (Physical, Special, Defense, Finisher) with full access to Quick, Heavy, and Guard.\n" +
                            "• MATCHUP CYCLE: Quick defeats Heavy • Heavy defeats Guard • Guard defeats Quick • Matching types resolve Neutral.\n" +
                            "• TACTICAL UNCERTAINTY: Enemy Kaiju moves stay hidden until attack resolution — read fight tempo instead of guaranteed previews.\n" +
                            "• EPHEMERAL COMPONENT INTEGRITY: Damaged Zord systems scale combat penalties dynamically during battle and reset to 100% after every fight with zero repairs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        lineHeight = 18.sp,
                    )
                }
            }
        }

        // 3. Full 17-Status Effects Glossary & Qualitative Resistances
        item {
            ArcadePixelPanel(
                borderColor = ArcadeNeonMagenta,
                backgroundColor = ArcadePanelDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("codex_status_glossary"),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ArcadeSectionHeader(
                        title = "STATUS EFFECTS GLOSSARY (${StatusEffectType.entries.size})",
                        accent = ArcadeNeonMagenta,
                        trailingBadge = "STACKING & COUNTERPLAY",
                    )
                    Text(
                        text = "Enemy dossiers display qualitative resistance ratings (Low to Very High). High resistance reduces effect potency, never duration. Hidden weaknesses stay masked until triggered in battle.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    StatusEffectCategory.entries.forEach { category ->
                        val catSpecs = StatusEffectRegistry.specsByCategory(category)
                        if (catSpecs.isNotEmpty()) {
                            Text(
                                text = category.label.uppercase(),
                                fontFamily = PixelifySansFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = category.accentColor,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                            catSpecs.forEach { spec ->
                                Surface(
                                    color = ArcadeCabinetDark,
                                    border = BorderStroke(1.dp, spec.accentColor.copy(alpha = 0.65f)),
                                    shape = ArcadePixelShapeSmall,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("codex_status_spec_${spec.type.name.lowercase()}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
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
                                                StatusEffectIconBadge(type = spec.type, compact = true)
                                                Text(
                                                    text = spec.type.label.uppercase(),
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Text(
                                                text = "MAX ${spec.maxStacks} • ${spec.potencySummary}",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = spec.accentColor,
                                            )
                                        }
                                        Text(
                                            text = "${spec.mechanicsSummary} (${spec.stackingRule.label})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                        )
                                        Text(
                                            text = "Counterplay: ${spec.counterplaySummary}",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DragonEmerald,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Active Game Modes & Currencies
        item {
            ArcadePixelPanel(
                borderColor = ArcadeNeonEmerald,
                backgroundColor = ArcadePanelDeep,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    ArcadeSectionHeader(
                        title = "MODES, PASSES & CURRENCIES",
                        accent = ArcadeNeonEmerald,
                        trailingBadge = "LIVE SYNC",
                    )
                    Text(
                        text = "• MACHINE MOON BASE GRID DUNGEON (6 Floors): Tactical dungeon featuring rotating puzzles, Grid Credits, 6 Machine Empire Alternate Weapons (dual passives + custom Ultimates), and Super Zeo Zords I–V / Super Zeo Megazord.\n" +
                            "• EARTH PRIME CAMPAIGN (Acts I–II): Narrative graphic-novel missions unlocking Red Dairanger (Act I), Red Dragon Thunder Zord, Lost Galaxy Green Orion Mode, and Condor Galactazord.\n" +
                            "• BATTLE TOWERS (4 Towers + Passes): Standard (Wolf Ranger), Advanced (Gold Zeo Ranger), Expert Lord Zedd's Throne (Serpentera Eclipse Titan), and Tower 4 Galaxy Stratoforce Spire (Stratoforce Megazord & Lost Galaxy Phoenix Ranger).\n" +
                            "• TERRA VENTURE MASTERS SANCTUARY (${MasterId.entries.size} Masters • Lv.1–100): Train under Zordon, Gosei, Princess Shayla, Master Kaku (Turtle Ranger & Tor), Captain Mitchell (Titanium Ranger & Max Solarzord), and Dimitria to unlock Focus Nodes, Lv.20 Titles, and Lv.60 Insignias.\n" +
                            "• COLOR SEASON PASSES (6 Crystal Tracks + Main Pass): 200-rank color tracks at ${ColorSeasonPassCatalog.COLOR_PASS_XP_PER_RANK} XP/Rank matching each Ranger's Gem Color, culminating in Rank 200 Sovereign Armor Vault picks.\n" +
                            "• IN-COMBAT MODE CHANGES (${RangerModeChangeCatalog.allSpecs.size} Specs): Charge 100% in battle to shift into Super Samurai Mode, Super Dino Mode, Orion Mode, or Red Dragon Fire Armor.\n" +
                            "• SPECIAL OPS & EXPEDITIONS: ${SpecialOpsCatalog.WEEKLY_ACTIVE_MISSION_COUNT} weekly rotating Ops for Spec Ops Crystals (Green Samurai, Samurai Star Zord, Auric), plus the 500-Level Turbo Expedition Pass for Blue Senturion and Robo Racer.\n" +
                            "• CHARACTER EVENTS & CRYSTAL TRIALS: Featured Ranger/Zord unlock campaigns plus 24 Color Crystal Trials and preserved Ranger Gems across Supply Vault & Shop.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        lineHeight = 18.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun CodexCompactArcadeChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (selected) accent.copy(alpha = 0.24f) else ArcadeCabinetDark,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else BorderSteel),
        shape = ArcadePixelShapeSmall,
        modifier = Modifier.heightIn(min = 34.dp),
    ) {
        Text(
            text = label,
            fontFamily = PixelifySansFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) accent else TextSecondary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun CodexZordMovePill(
    move: ZordCombatMoveDef,
    modifier: Modifier = Modifier,
) {
    val accent = move.megazordCategory?.accentColor ?: move.role.accentColor
    val energyLabel = if (move.energyCost > 0) "${move.energyCost} EN" else "+${move.baseEnergyGain} EN"
    Surface(
        color = ObsidianVoid,
        border = BorderStroke(1.dp, move.classification.accentColor.copy(alpha = 0.65f)),
        shape = ArcadePixelShapeSmall,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ZordMoveClassBadge(classification = move.classification, compact = true)
                Text(
                    text = energyLabel,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                )
            }
            Text(
                text = move.name,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CodexMovePill(
    tag: String,
    moveName: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ObsidianVoid,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
        shape = ArcadePixelShapeSmall,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = tag,
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
            )
            Text(
                text = moveName,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun resolveRangerUnlockSource(rangerId: String): String {
    if (EarthPrimeCampaignCatalog.isAct3ReservedRanger(rangerId)) {
        return "Earth Prime Act III (Reserved Upcoming Release)"
    }
    if (rangerId == "dairanger_red") {
        return "Earth Prime Campaign • Act I Clear"
    }
    if (rangerId == "lost_galaxy_green") {
        return "Earth Prime Campaign • Act II Clear"
    }
    if (rangerId == "lost_galaxy_phoenix") {
        return "Battle Tower 4 (Galaxy Stratoforce) Pass Rank 200"
    }
    if (rangerId == "ranger_turtle") {
        return "Terra Venture Sanctuary • Master Kaku"
    }
    if (rangerId == "ranger_titanium") {
        return "Terra Venture Sanctuary • Captain Mitchell"
    }
    if (rangerId == AuricConquerorRules.RANGER_ID) {
        return "Special Ops Shop & Auric Event"
    }
    BattleTowerId.entries.firstOrNull { it.featuredRangerId == rangerId }?.let { tower ->
        return "${tower.title} & Tower Battle Pass"
    }
    if (SpecialOpsCatalog.shopListings.any { it.targetId == rangerId }) {
        return "Special Ops Shop (Spec Ops Crystals)"
    }
    SpecialCampaignCatalog.eventCampaigns.firstOrNull { it.featuredRangerId == rangerId }?.let {
        return "Character Event • ${it.chapter.title}"
    }
    ExpeditionShopCatalog.allListings.firstOrNull { !it.isZord && it.targetId == rangerId }?.let { listing ->
        return if (listing.requiresPassLevel500) {
            "Expedition Pass Lv. 500 & Expedition Shop"
        } else {
            "Turbo Expeditions & Expedition Shop"
        }
    }
    ColorSeasonPassCatalog.themeSpecs.values.firstOrNull { rangerId in it.milestoneUnlockRangerIds }?.let { colorPass ->
        return "${colorPass.gemColor.label} Season Pass & Supply Vault"
    }
    return "Supply Vault Pods, Story Campaign & Shard Missions"
}

private fun resolveZordUnlockSource(zordId: String): String {
    if (zordId == com.example.model.CarrierZordCatalog.PYRAMIDAS_ID) {
        return "Machine Moon Base Grid Dungeon • King Mondo (Challenge Mode Only)"
    }
    if (zordId == com.example.model.CarrierZordCatalog.ARTILLATRON_ID) {
        return "Turbo Command Hangar & Turbo Expeditions"
    }
    if (zordId == "zord_super_zeo_megazord") {
        return "Machine Moon Base Grid Dungeon • King Mondo Vault"
    }
    if (zordId.startsWith("zord_super_zeo_")) {
        return "Machine Moon Base Grid Dungeon & Dungeon Shop"
    }
    if (zordId == "zord_tor_shuttle") {
        return "Terra Venture Sanctuary • Master Kaku Exclusive"
    }
    if (zordId == "zord_max_solarzord") {
        return "Terra Venture Sanctuary • Captain Mitchell Exclusive"
    }
    if (zordId == "zord_red_dragon_thunder") {
        return "Earth Prime Act I & Red Dragon Thunder Event"
    }
    if (zordId == "zord_condor_galactazord") {
        return "Earth Prime Act II • Condor Galactazord Trial"
    }
    if (zordId == "zord_stratoforce_megazord") {
        return "Battle Tower 4 (Galaxy Stratoforce) • Pass Rank 150"
    }
    if (zordId == "zord_astro_megazord" || zordId == "zord_mega_winger") {
        return "In Space Zord Foundry, Story & Battle Towers"
    }
    if (zordId == "zord_crimson_beetle" || zordId == "zord_navy_beetle") {
        return "Thunder Ninjas Zord Foundry & Tower Milestones"
    }
    if (zordId == "zord_auric_giant") {
        return "Character Event • Auric the Conqueror (Giant Form)"
    }
    if (zordId == "zord_ninjor_battle_mode") {
        return "Character Event • Temple of Power (Ninjor Battle Mode)"
    }
    if (zordId == "zord_torozord") {
        return "Character Event • Magna Defender (Torozord Giant Form)"
    }
    if (zordId == "zord_dragonzord_battle_mode") {
        return "Locked • Retrieval Source Pending"
    }
    if (zordId == "zord_robo_racer") {
        return "Expedition Exclusive (Pass Lv. 500 & Expedition Shop)"
    }
    if (SpecialOpsCatalog.shopListings.any { it.targetId == zordId }) {
        return "Special Ops Shop (Spec Ops Crystals)"
    }
    if (zordId == SpecialCampaignCatalog.WHITE_FALCON_ZORD_ID) {
        return "Zord Unlock Event • White Falconzord Campaign"
    }
    if (ExpeditionShopCatalog.allListings.any { it.isZord && it.targetId == zordId }) {
        return "Turbo Expeditions & Expedition Shop"
    }
    return "Zord Hangar Shards, Story Bosses & Battle Towers"
}
