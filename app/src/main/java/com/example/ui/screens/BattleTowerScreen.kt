package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.combat.ZordArtPreview
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.GameCatalog
import com.example.model.ZordCombinationCatalog
import com.example.ui.components.CanonicalResourceIcon
import com.example.ui.components.CanonicalResourceKind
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

@Composable
fun BattleTowerScreen(
    data: GameDashboardData,
    selectedTowerId: BattleTowerId,
    selectedModifierIds: List<String>,
    onSelectTower: (BattleTowerId) -> Unit,
    onToggleModifier: (String) -> Unit,
    onLaunchTower: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenAdvisor: () -> Unit,
) {
    val profile = data.profile
    val snapshot = remember(profile.towerProgress, selectedTowerId) {
        BattleTowerCatalog.snapshotFor(profile, selectedTowerId)
    }
    val towerScore = remember(profile.towerProgress, profile.combatStats) {
        BattleTowerCatalog.computeBattleTowerScore(profile)
    }
    val milestones = remember(selectedTowerId) {
        BattleTowerCatalog.milestones.filter { it.towerId == selectedTowerId }
    }
    val effectiveMods = if (selectedTowerId == BattleTowerId.EXPERT_LORD_ZEDD) {
        selectedModifierIds
    } else {
        emptyList()
    }
    val floorPreviewRewards = remember(selectedTowerId, snapshot.currentFloor, effectiveMods, profile.claimedTowerMilestones) {
        val milestone = BattleTowerCatalog.milestoneFor(selectedTowerId, snapshot.currentFloor)
        val isFirstClear = milestone != null && milestone.milestoneKey !in profile.claimedTowerMilestones
        BattleTowerCatalog.previewFloorRewards(
            towerId = selectedTowerId,
            floor = snapshot.currentFloor,
            activeModifierIds = effectiveMods,
            isFirstClearOfMilestone = isFirstClear,
            hiddenZordCleared = selectedTowerId == BattleTowerId.EXPERT_LORD_ZEDD &&
                snapshot.currentFloor == 50 &&
                BattleTowerCatalog.hasAllThreeModifiers(effectiveMods),
        )
    }

    val activeCombo = remember(profile.activeCombinedZordId, data.zords) {
        ZordCombinationCatalog.getCombination(profile.activeCombinedZordId)
            ?.takeIf { ZordCombinationCatalog.isCombinationEligible(it, data.zords) }
    }
    val equippedZordDef = remember(profile.activeZordId, activeCombo) {
        if (activeCombo != null) {
            null
        } else {
            GameCatalog.getZord(profile.activeZordId) ?: GameCatalog.zords.first()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("battle_tower_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header Card: Multi-Tower Command Hub + Leaderboard + Gemini Advisor
        item(key = "tower_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.5.dp, selectedTowerId.accentColor),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    selectedTowerId.accentColor.copy(alpha = 0.22f),
                                    SteelSurface,
                                ),
                            ),
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BATTLE TOWER CITADEL",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Ascend 3 distinct Morphin Towers • Earn Shards, X/Y/Z Alloys & Rankings",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, MorphinGold),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("TOWER SCORE", fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "$towerScore",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MorphinGold,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onOpenLeaderboard,
                            border = BorderStroke(1.dp, CyberCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("tower_open_leaderboard_button"),
                        ) {
                            Icon(Icons.Filled.Leaderboard, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("LEADERBOARDS", style = MaterialTheme.typography.labelSmall, color = CyberCyan, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenAdvisor,
                            border = BorderStroke(1.dp, MorphinGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("tower_open_advisor_button"),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("GRID ADVISOR", style = MaterialTheme.typography.labelSmall, color = MorphinGold, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Tower Mode Selector (Standard / Advanced / Expert)
        item(key = "tower_selector") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SELECT BATTLE TOWER",
                    style = MaterialTheme.typography.labelLarge,
                    color = MorphinGold,
                    fontWeight = FontWeight.ExtraBold,
                )
                BattleTowerId.entries.forEach { tower ->
                    val towerSnap = remember(profile.towerProgress, tower) {
                        BattleTowerCatalog.snapshotFor(profile, tower)
                    }
                    val selected = tower == selectedTowerId
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) SteelElevated else SteelSurface,
                        ),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) tower.accentColor else BorderSteel,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTower(tower) }
                            .testTag("select_tower_${tower.key}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                color = tower.accentColor.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, tower.accentColor),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when (tower) {
                                            BattleTowerId.STANDARD -> Icons.Filled.Shield
                                            BattleTowerId.ADVANCED -> Icons.Filled.Flag
                                            BattleTowerId.EXPERT_LORD_ZEDD -> Icons.Filled.EmojiEvents
                                        },
                                        contentDescription = tower.title,
                                        tint = tower.accentColor,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = tower.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) MorphinGold else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    Surface(
                                        color = tower.accentColor.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(4.dp),
                                    ) {
                                        Text(
                                            text = tower.difficultyLabel,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = tower.accentColor,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = tower.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "FL ${towerSnap.currentFloor}/${tower.maxFloor}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CyberCyan,
                                )
                                Text(
                                    text = "BEST ${towerSnap.highestFloor}",
                                    fontSize = 9.5.sp,
                                    color = TextSecondary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Tower Status, Checkpoint Rules & Progress Bar
        item(key = "active_tower_status") {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.2.dp, selectedTowerId.accentColor.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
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
                        Text(
                            text = "${selectedTowerId.title.uppercase()} • FLOOR ${snapshot.currentFloor}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                        Text(
                            text = "${snapshot.clearCount} FULL CLEARS",
                            style = MaterialTheme.typography.labelSmall,
                            color = DragonEmerald,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (snapshot.currentFloor.toFloat() / selectedTowerId.maxFloor.toFloat()).coerceIn(0f, 1f) },
                        color = selectedTowerId.accentColor,
                        trackColor = ObsidianVoid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                    )

                    // Checkpoint vs No-Checkpoint Alert Strip
                    Surface(
                        color = ObsidianVoid,
                        border = BorderStroke(
                            1.dp,
                            if (selectedTowerId.checkpointInterval <= 0) RangerCrimson else CyberCyan.copy(alpha = 0.7f),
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
                                imageVector = if (selectedTowerId.checkpointInterval <= 0) Icons.Filled.Warning else Icons.Filled.Flag,
                                contentDescription = null,
                                tint = if (selectedTowerId.checkpointInterval <= 0) RangerCrimson else CyberCyan,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = when (selectedTowerId) {
                                    BattleTowerId.STANDARD ->
                                        "NO CHECKPOINTS: Any defeat resets your active Standard Tower run back to Floor 1 (Highest Floor stays recorded)."
                                    BattleTowerId.ADVANCED ->
                                        "CHECKPOINTS ACTIVE: Saved every 10 floors. Next checkpoint fallback: Floor ${snapshot.checkpointFloor}."
                                    BattleTowerId.EXPERT_LORD_ZEDD ->
                                        "CHECKPOINTS ACTIVE: Saved every 5 floors. Defeat returns you to Floor ${snapshot.checkpointFloor}."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                            )
                        }
                    }

                    // Featured Ranger Strip (Standard: Wolf Ranger / Advanced: Gold Zeo Ranger)
                    selectedTowerId.featuredRangerId?.let { featuredId ->
                        GameCatalog.getRanger(featuredId)?.let { featuredRanger ->
                            Surface(
                                color = CommandDeck,
                                border = BorderStroke(1.dp, featuredRanger.color.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = MorphinGold,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "FEATURED REWARD: ${featuredRanger.name.uppercase()}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MorphinGold,
                                        )
                                        Text(
                                            text = "Floor 50 grants 50 Signature Weapon Crystals • Floor 100 grants 50 Ranger Shards (or Rank 200 on ${selectedTowerId.title} Pass unlocks base Ranger).",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Floor Reward Projection Banner Row
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(1.dp, BorderSteel),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "FLOOR ${snapshot.currentFloor} REWARD PROJECTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (floorPreviewRewards.coins > 0) {
                                    TowerRewardChip(kind = CanonicalResourceKind.POWER_COINS, text = "+${floorPreviewRewards.coins}")
                                }
                                if (floorPreviewRewards.morphinCrystals > 0) {
                                    TowerRewardChip(kind = CanonicalResourceKind.MORPHIN_CRYSTALS, text = "+${floorPreviewRewards.morphinCrystals}")
                                }
                                if (floorPreviewRewards.passXp > 0) {
                                    TowerRewardChip(kind = CanonicalResourceKind.PASS_XP, text = "+${floorPreviewRewards.passXp}")
                                }
                                if (floorPreviewRewards.materialX > 0) {
                                    TowerRewardChip(kind = CanonicalResourceKind.ZORD_MAT_X, text = "+${floorPreviewRewards.materialX}X")
                                }
                                if (floorPreviewRewards.materialY > 0) {
                                    TowerRewardChip(kind = CanonicalResourceKind.ZORD_MAT_Y, text = "+${floorPreviewRewards.materialY}Y")
                                }
                                if (floorPreviewRewards.materialZ > 0) {
                                    TowerRewardChip(kind = CanonicalResourceKind.ZORD_MAT_Z, text = "+${floorPreviewRewards.materialZ}Z")
                                }
                                if (floorPreviewRewards.xazordAlloys > 0) {
                                    TowerRewardChip(kind = CanonicalResourceKind.ZORD_ALLOY_XA, text = "+${floorPreviewRewards.xazordAlloys} X-A")
                                }
                                if (floorPreviewRewards.gridCreds > 0) {
                                    TowerRewardChip(kind = CanonicalResourceKind.GRID_CREDS, text = "+${floorPreviewRewards.gridCreds}")
                                }
                                if (floorPreviewRewards.gemColor != null && floorPreviewRewards.gemAmount > 0) {
                                    TowerRewardChip(kind = CanonicalResourceKind.COLOR_CRYSTAL, text = "+${floorPreviewRewards.gemAmount} ${floorPreviewRewards.gemColor.label}")
                                }
                                if (floorPreviewRewards.featuredShardAmount > 0 && floorPreviewRewards.featuredShardRangerId != null) {
                                    val rName = GameCatalog.getRanger(floorPreviewRewards.featuredShardRangerId)?.name ?: "Shard"
                                    TowerRewardChip(kind = CanonicalResourceKind.RANGER_SHARD, text = "+${floorPreviewRewards.featuredShardAmount} $rName")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Expert Tower Modifiers & Hidden Floor 50 Serpentera Zord Boss Rules
        if (selectedTowerId == BattleTowerId.EXPERT_LORD_ZEDD) {
            item(key = "expert_modifiers") {
                val allThreeLocked = BattleTowerCatalog.hasAllThreeModifiers(selectedModifierIds)
                Card(
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.5.dp, if (allThreeLocked) MorphinGold else RangerCrimson),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expert_tower_modifiers_card"),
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
                                    text = "LORD ZEDD CHALLENGE MODIFIERS",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RangerCrimson,
                                )
                                Text(
                                    text = "Select up to 3 Modifiers (${selectedModifierIds.size}/3 active)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                            Surface(
                                color = if (allThreeLocked) MorphinGold.copy(alpha = 0.2f) else CommandDeck,
                                border = BorderStroke(1.dp, if (allThreeLocked) MorphinGold else BorderSteel),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = if (allThreeLocked) "HIDDEN ZORD ARMED" else "${selectedModifierIds.size}/3 MODS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (allThreeLocked) MorphinGold else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }

                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, if (allThreeLocked) MorphinGold else BorderSteel),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "SECRET FLOOR 50 ENCOUNTER: Defeating Emperor Lord Zedd with all 3 Modifiers active from start triggers the Hidden 2nd-Stage Zord Boss (Serpentera Eclipse Titan). Your currently equipped Zord deploys in battle with a cinematic finishing sequence!",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (allThreeLocked) MorphinGold else TextSecondary,
                                modifier = Modifier.padding(10.dp),
                            )
                        }

                        BattleTowerCatalog.modifiers.forEach { mod ->
                            val isActive = mod.id in selectedModifierIds
                            Surface(
                                color = if (isActive) mod.accentColor.copy(alpha = 0.14f) else CommandDeck,
                                border = BorderStroke(1.dp, if (isActive) mod.accentColor else BorderSteel),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleModifier(mod.id) }
                                    .testTag("tower_modifier_${mod.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mod.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isActive) mod.accentColor else TextPrimary,
                                        )
                                        Text(
                                            text = mod.summary,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                        )
                                    }
                                    Switch(
                                        checked = isActive,
                                        onCheckedChange = { onToggleModifier(mod.id) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = ObsidianVoid,
                                            checkedTrackColor = mod.accentColor,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Equipped Zord Readiness Banner
        item(key = "equipped_zord_banner") {
            val zName = activeCombo?.name ?: equippedZordDef?.name ?: "Dino Megazord"
            val zPrimary = activeCombo?.primaryColor ?: equippedZordDef?.color ?: RangerCrimson
            val zAccent = activeCombo?.accentColor ?: equippedZordDef?.accentColor ?: MorphinGold
            val zId = activeCombo?.requiredZordIds?.firstOrNull() ?: equippedZordDef?.id ?: "zord_dino_megazord"

            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.dp, zAccent.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ZordArtPreview(
                        zordId = zId,
                        zordName = zName,
                        primaryColor = zPrimary,
                        accentColor = zAccent,
                        modifier = Modifier.size(52.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (activeCombo != null) "EQUIPPED COMBINED ZORD" else "EQUIPPED ACTIVE ZORD",
                            fontSize = 9.sp,
                            color = CyberCyan,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = zName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MorphinGold,
                        )
                        Text(
                            text = "Deploys automatically for all Battle Tower Zord encounters without substitution.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }

        // Milestones Preview
        if (milestones.isNotEmpty()) {
            item(key = "tower_milestones") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SteelSurface),
                    border = BorderStroke(1.dp, BorderSteel),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "ONE-TIME FLOOR MILESTONE REWARDS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MorphinGold,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        milestones.forEach { m ->
                            val claimed = m.milestoneKey in profile.claimedTowerMilestones
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (claimed) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                                    contentDescription = if (claimed) "Cleared" else "Locked",
                                    tint = if (claimed) SuccessGreen else TextSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = m.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (claimed) SuccessGreen else TextPrimary,
                                    )
                                    Text(
                                        text = m.rewardLabel,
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

        // Launch Tower Battle CTA
        item(key = "launch_tower_cta") {
            Button(
                onClick = onLaunchTower,
                colors = ButtonDefaults.buttonColors(
                    containerColor = selectedTowerId.accentColor,
                    contentColor = if (selectedTowerId == BattleTowerId.ADVANCED) ObsidianVoid else TextPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("launch_battle_tower_button"),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedTowerId == BattleTowerId.EXPERT_LORD_ZEDD && snapshot.currentFloor == 50) {
                        "CHALLENGE LORD ZEDD • FLOOR 50"
                    } else {
                        "LAUNCH ${selectedTowerId.difficultyLabel} FLOOR ${snapshot.currentFloor}"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun TowerRewardChip(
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

