package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.R
import com.example.data.GameRepository
import com.example.model.GameCatalog
import com.example.model.OwnedRanger
import com.example.model.RangerDef
import com.example.model.RangerRarity
import com.example.model.RangerSeason
import com.example.model.SpecialCampaignCatalog
import com.example.model.TacticalGridEngine
import com.example.model.ZordCollectionStatus
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordCombinationDef
import com.example.model.ZordMasteryCatalog
import com.example.ui.components.ArchetypeBadgeRow
import com.example.ui.components.FormationGridEditor
import com.example.ui.components.RangerPortraitThumbnail
import com.example.ui.hd2d.Hd2dRangerHelmetArtwork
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
    onUnlockOrStarUpRanger: (String) -> Unit,
    onSetActiveZord: (String) -> Unit,
    onUpgradeZord: (String, String) -> Unit,
    onUpgradeZordPassive: (String, Int) -> Unit = { _, _ -> },
    onSetActiveCombinedZord: (String) -> Unit = {},
    onOpenSupplyPod: (Boolean) -> Unit,
    onOpenSeasonalPod: (RangerSeason, Boolean) -> Unit = { _, useCrystals -> onOpenSupplyPod(useCrystals) },
    onDismissLootOutcome: () -> Unit,
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val unlockedEntries = remember(data.rangers) {
        GameCatalog.rangers.mapNotNull { def ->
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
                            text = "6v6 GRID",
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
                    onSaveFormation = onSaveFormation,
                )
                2 -> ZordsHangarList(
                    data = data,
                    onSetActiveZord = onSetActiveZord,
                    onUpgradeZord = onUpgradeZord,
                    onUpgradeZordPassive = onUpgradeZordPassive,
                    onSetActiveCombinedZord = onSetActiveCombinedZord,
                )
                else -> SupplyPodsTab(
                    data = data,
                    onOpenSeasonalPod = onOpenSeasonalPod,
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
    val unlockedEntries = remember(data.rangers) {
        GameCatalog.rangers.mapNotNull { def ->
            val owned = data.rangers.find { it.rangerId == def.id }
            if (owned?.unlocked == true) def to owned else null
        }
    }
    val lockedEntries = remember(data.rangers) {
        GameCatalog.rangers.mapNotNull { def ->
            val owned = data.rangers.find { it.rangerId == def.id }
            if (owned?.unlocked != true) def to owned else null
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columnCount = if (maxWidth < 600.dp) 2 else 3

        LazyVerticalGrid(
            columns = GridCells.Fixed(columnCount),
            modifier = Modifier
                .fillMaxSize()
                .testTag("rangers_vertical_grid"),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "RANGER ROSTER (${unlockedEntries.size}/${GameCatalog.rangers.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Tap any card to train, upgrade gear & inspect moves",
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
            }

            if (unlockedEntries.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        color = SteelSurface,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "No unlocked Rangers yet. Open Supply Pods or unlock Rangers below.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                gridItems(
                    items = unlockedEntries,
                    key = { (def, _) -> "unlocked_${def.id}" },
                ) { (def, owned) ->
                    val inSquad = def.id in data.profile.squadIds
                    UnlockedRangerGridCard(
                        def = def,
                        owned = owned,
                        inSquad = inSquad,
                        onInspect = { onSelectRanger(def.id) },
                        onToggleSquad = { onToggleSquad(def.id) },
                    )
                }
            }

            if (lockedEntries.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "LOCKED RANGERS (${lockedEntries.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }

                gridItems(
                    items = lockedEntries,
                    key = { (def, _) -> "locked_${def.id}" },
                    span = { GridItemSpan(maxLineSpan) },
                ) { (def, owned) ->
                    LockedRangerRowCard(
                        def = def,
                        owned = owned,
                        onInspect = { onSelectRanger(def.id) },
                        onUnlock = { onUnlockOrStarUp(def.id) },
                    )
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
    onInspect: () -> Unit,
    onToggleSquad: () -> Unit,
) {
    val level = owned.level.toInt()
    val stars = owned.stars.toInt()
    val power = GameCatalog.computeRangerPower(def, owned)
    val rarity = remember(def.id) { GameCatalog.toFirestoreRanger(def).rarityEnum() }
    val rarityColor = when (rarity) {
        RangerRarity.LEGENDARY -> MorphinGold
        RangerRarity.EPIC -> RangerCrimson
        RangerRarity.RARE -> DragonEmerald
        RangerRarity.COMMON -> TextSecondary
    }

    Card(
        onClick = onInspect,
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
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

                // Top Overlay: Season Badge + Rarity
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, def.season.accent.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = def.season.badgeCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = def.season.accent,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Surface(
                        color = ObsidianVoid.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, rarityColor.copy(alpha = 0.75f)),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = rarity.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = rarityColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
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
                    Text(
                        text = "PWR $power",
                        style = MaterialTheme.typography.labelMedium,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "Lv.$level • ${stars}★",
                        style = MaterialTheme.typography.labelSmall,
                        color = DragonEmerald,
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
        colors = CardDefaults.cardColors(containerColor = SteelSurface),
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
                            text = "${def.season.badgeCode} • ${def.role}",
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
    onUpgradeZordPassive: (String, Int) -> Unit,
    onSetActiveCombinedZord: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, BorderSteel),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.height(128.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_zord_bay_hangar),
                        contentDescription = "Zord Bay Hangar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.92f)))),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                    ) {
                        Text("MEGAZORD HANGAR", style = MaterialTheme.typography.titleLarge, color = MorphinGold, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "Rank Zords 1–100 with XAZord Crystals, empower 4 unique Passives, and unlock Rank 100 Combinations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }

        // Universal Zord Shard Collection & Assembly Summary Strip
        item(key = "zord_shard_collection_summary") {
            val zordStatuses = remember(data.zords) {
                GameCatalog.zords.map { def ->
                    val owned = data.zords.find { it.zordId == def.id }
                    ZordMasteryCatalog.evaluateShardCollection(def, owned)
                }
            }
            val assembledCount = zordStatuses.count { it.status == ZordCollectionStatus.ASSEMBLED }
            val readyCount = zordStatuses.count { it.status == ZordCollectionStatus.READY_TO_ASSEMBLE }
            val collectingCount = zordStatuses.count { it.status == ZordCollectionStatus.PARTIALLY_COLLECTED }
            val totalZords = GameCatalog.zords.size

            Surface(
                color = CommandDeck,
                border = BorderStroke(1.dp, if (readyCount > 0) MorphinGold else BorderSteel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("zord_shard_collection_summary"),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "ZORD SHARD ASSEMBLY BAY",
                            style = MaterialTheme.typography.labelMedium,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "$assembledCount/$totalZords ASSEMBLED",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Ready: $readyCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (readyCount > 0) MorphinGold else TextSecondary,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "• Collecting: $collectingCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "• Surplus Shards Boost Passives",
                            style = MaterialTheme.typography.labelSmall,
                            color = DragonEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Rank 100 Compatible Zord Combinations Section (separate from individual Zord passives)
        item(key = "zord_combinations_header") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "RANK 100 ZORD COMBINATIONS",
                        style = MaterialTheme.typography.titleSmall,
                        color = MorphinGold,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "COMPATIBLE PAIRS ONLY",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
                ZordCombinationCatalog.allCombinations.forEach { combo ->
                    ZordCombinationCard(
                        combo = combo,
                        data = data,
                        onToggleCombine = {
                            val nextId = if (data.profile.activeCombinedZordId == combo.id) "" else combo.id
                            onSetActiveCombinedZord(nextId)
                        },
                    )
                }
            }
        }

        items(GameCatalog.zords, key = { it.id }) { def ->
            val owned = data.zords.find { it.zordId == def.id }
            val isActive = data.profile.activeZordId == def.id && data.profile.activeCombinedZordId.isBlank()
            ZordHangarCard(
                def = def,
                owned = owned,
                squadIds = data.profile.squadIds,
                isActive = isActive,
                xazordCrystals = data.profile.zordAlloys,
                powerCoins = data.profile.powerCoins,
                onEquip = {
                    if (data.profile.activeCombinedZordId.isNotBlank()) {
                        onSetActiveCombinedZord("")
                    }
                    onSetActiveZord(def.id)
                },
                onAction = { mode -> onUpgradeZord(def.id, mode) },
                onUpgradePassive = { slotIdx -> onUpgradeZordPassive(def.id, slotIdx) },
            )
        }
    }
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
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SeasonalSupplyPodsSection(
                data = data,
                onOpenSeasonalPod = onOpenSeasonalPod,
            )
        }
    }
}
