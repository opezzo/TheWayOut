package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.model.BattlePassCatalog
import com.example.model.GameCatalog
import com.example.model.GemColor
import com.example.model.GemTier
import com.example.model.MachineAlternateWeaponDef
import com.example.model.MachineWeaponCatalog
import com.example.model.MoveProgressionCatalog
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerInventory
import com.example.model.PlayerProfile
import com.example.model.PrefixWeaponPolicyRegistry
import com.example.model.PrefixWeaponSource
import com.example.model.SavedFormationManager
import com.example.model.SeasonalPassProgressSnapshot
import com.example.model.TacticalGridEngine
import com.example.model.ZordCombinationCatalog
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.BorderSteel
import com.example.ui.theme.CommandDeck
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MetallicSilver
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PixelifySansFamily
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet
import com.example.ui.theme.SteelSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Approved Section 3 of Command HQ: Relocated Ranger Team Overview.
 * Displays active 6v6 squad, Front/Back formation tags, active Zord/Combined Zord,
 * total Team Power, and a direct Manage Team shortcut to Roster.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommandRangerTeamOverviewCard(
    profile: PlayerProfile,
    rangers: List<OwnedRanger>,
    zords: List<OwnedZord>,
    onManageTeam: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val teamPower = remember(profile.squadIds, profile.activeZordId, profile.activeCombinedZordId, rangers, zords) {
        SavedFormationManager.computeTeamPower(
            squadIds = profile.squadIds,
            activeZordId = profile.activeZordId,
            activeCombinedZordId = profile.activeCombinedZordId,
            ownedRangers = rangers,
            ownedZords = zords,
        )
    }
    val squadMembers = remember(profile.squadIds, rangers) {
        profile.squadIds.distinct().mapNotNull { id ->
            val def = GameCatalog.getRanger(id) ?: return@mapNotNull null
            val owned = rangers.find { it.rangerId == id }
            def to owned
        }
    }
    val activeZordLabel = remember(profile.activeZordId, profile.activeCombinedZordId) {
        profile.activeCombinedZordId.takeIf { it.isNotBlank() }?.let { cid ->
            ZordCombinationCatalog.allCombinations.find { it.id == cid }?.name
        } ?: GameCatalog.getZord(profile.activeZordId)?.name ?: "No Zord Assigned"
    }

    Box(modifier = modifier.fillMaxWidth().testTag("command_ranger_team_overview")) {
        Surface(
            color = SteelSurface,
            border = BorderStroke(1.2.dp, BorderSteel),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("command_team_overview_card"),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = "RANGER TEAM OVERVIEW",
                            fontFamily = PixelifySansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MorphinGold,
                        )
                        Text(
                            text = "PWR $teamPower • ${squadMembers.size}/6 Deployed • $activeZordLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Surface(
                    onClick = onManageTeam,
                    color = CommandDeck,
                    border = BorderStroke(1.dp, ArcadeNeonCyan.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("command_team_manage_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "EDIT SQUAD",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = ArcadeNeonCyan,
                        )
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Edit Squad",
                            tint = ArcadeNeonCyan,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            val slotAssignments = remember(profile.squadIds, profile.squadFormation, rangers) {
                val slots = arrayOfNulls<Pair<com.example.model.RangerDef, OwnedRanger?>>(6)
                val unassigned = mutableListOf<Pair<com.example.model.RangerDef, OwnedRanger?>>()
                squadMembers.forEach { entry ->
                    val preferredSlot = profile.squadFormation[entry.first.id]
                    if (preferredSlot != null && preferredSlot in 0..5 && slots[preferredSlot] == null) {
                        slots[preferredSlot] = entry
                    } else {
                        unassigned.add(entry)
                    }
                }
                var cursor = 0
                unassigned.forEach { entry ->
                    while (cursor < 6 && slots[cursor] != null) cursor++
                    if (cursor < 6) {
                        slots[cursor] = entry
                        cursor++
                    }
                }
                slots.toList()
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("command_team_slots_grid"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(0..2, 3..5).forEach { rowRange ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowRange.forEach { slotIndex ->
                            val assigned = slotAssignments[slotIndex]
                            val isFront = TacticalGridEngine.isFrontSlot(slotIndex)
                            val slotBadge = if (isFront) "F${slotIndex + 1}" else "B${slotIndex - 2}"
                            val rowAccent = if (isFront) ArcadeNeonCyan else ShadowViolet
                            val borderColor = assigned?.first?.color?.copy(alpha = 0.65f)
                                ?: BorderSteel.copy(alpha = 0.55f)

                            Surface(
                                onClick = onManageTeam,
                                color = if (assigned != null) CommandDeck else ObsidianVoid.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, borderColor),
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 74.dp)
                                    .testTag("command_team_slot_$slotIndex"),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 5.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = slotBadge,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = rowAccent,
                                        )
                                        if (assigned != null) {
                                            Text(
                                                text = "${assigned.second?.stars ?: 1}★",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MorphinGold,
                                            )
                                        } else {
                                            Text(
                                                text = "OPEN",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextSecondary.copy(alpha = 0.7f),
                                            )
                                        }
                                    }

                                    if (assigned != null) {
                                        val (def, owned) = assigned
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            RangerPortraitThumbnail(
                                                rangerId = def.id,
                                                rangerName = def.name,
                                                accentColor = def.color,
                                                size = 26.dp,
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = def.name,
                                                    fontSize = 10.sp,
                                                    lineHeight = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = "Lv.${owned?.level ?: 1}",
                                                    fontSize = 10.sp,
                                                    lineHeight = 12.sp,
                                                    color = def.color,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Text(
                                                text = "Empty Slot",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "Tap to assign",
                                                fontSize = 9.sp,
                                                color = TextSecondary.copy(alpha = 0.65f),
                                                maxLines = 1,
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
    }
    }
}

/**
 * Approved Section 4 of Command HQ: Relocated Inventory Vault Summary.
 * Replaces the old top-bar dropdown drawer with a clean summary card and full 3-tab Vault modal.
 */
@Composable
fun CommandInventorySummaryCard(
    profile: PlayerProfile,
    rangers: List<OwnedRanger>,
    zords: List<OwnedZord>,
    onOpenInventory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalColorCrystals = remember(profile.colorGems) {
        profile.colorGems.values.sum()
    }
    val totalZordMats = remember(profile.zordMaterials) {
        (profile.zordMaterials["x"] ?: 0L) +
            (profile.zordMaterials["y"] ?: 0L) +
            (profile.zordMaterials["z"] ?: 0L)
    }

    Surface(
        onClick = onOpenInventory,
        color = SteelSurface,
        border = BorderStroke(1.2.dp, MorphinGold.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .testTag("command_inventory_card"),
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Inventory2,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = "COMMAND INVENTORY VAULT",
                            fontFamily = PixelifySansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Materials, Color Crystals, Suits & Gear",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "OPEN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Open Inventory Vault",
                        tint = MorphinGold,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                VaultStatPill("CORES", "${profile.upgradeCores}", CyberCyan, Modifier.weight(1f))
                VaultStatPill("ALLOYS", "${profile.zordAlloys}", MorphinGold, Modifier.weight(1f))
                VaultStatPill("Z-MATS", "$totalZordMats", ShadowViolet, Modifier.weight(1f))
                VaultStatPill("CRYSTALS", "$totalColorCrystals", DragonEmerald, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun VaultStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = CommandDeck,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                maxLines = 1,
            )
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
            )
        }
    }
}

/**
 * Approved Section 5 of Command HQ: Enlarged Season Pass Banner.
 * Gives Season Pass generous space freed by retiring Event, Expedition, and Tower banners from HQ.
 */
@Composable
fun CommandEnlargedSeasonPassBanner(
    snapshot: SeasonalPassProgressSnapshot,
    claimableCount: Int,
    nextRewardPreview: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progressFraction = remember(snapshot) {
        if (snapshot.baseRank >= BattlePassCatalog.MAX_BASE_RANK) {
            1f
        } else {
            snapshot.tierProgressFraction.coerceIn(0f, 1f)
        }
    }

    Box(modifier = modifier.fillMaxWidth().testTag("directive_morphin_pass")) {
        Surface(
            onClick = onClick,
            color = Color.Transparent,
            border = BorderStroke(1.6.dp, if (claimableCount > 0) ArcadeNeonGold else MorphinGold.copy(alpha = 0.72f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 112.dp)
                .testTag("command_season_pass_banner"),
        ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF1F1733),
                            Color(0xFF162038),
                            Color(0xFF281D0F),
                        ),
                    ),
                )
                .padding(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            imageVector = Icons.Filled.Stars,
                            contentDescription = null,
                            tint = MorphinGold,
                            modifier = Modifier.size(24.dp),
                        )
                        Column {
                            Text(
                                text = "SEASON PASS • ${snapshot.trackId.shortLabel.uppercase()}",
                                fontFamily = PixelifySansFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MorphinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Rank ${snapshot.baseRank}/${BattlePassCatalog.MAX_BASE_RANK}" +
                                    if (snapshot.prestigeRanks > 0) " • Prestige +${snapshot.prestigeRanks}" else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    if (claimableCount > 0) {
                        Surface(
                            color = ArcadeNeonGold,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "$claimableCount CLAIM",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = ObsidianVoid,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Open Season Pass",
                            tint = MorphinGold,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MorphinGold,
                    trackColor = ObsidianVoid.copy(alpha = 0.7f),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Next Reward: $nextRewardPreview",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "VIEW TRACK →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MorphinGold,
                    )
                }
            }
        }
    }
    }
}

/**
 * Approved Section 6 of Command HQ: Combined Leaderboards (Single unified destination for Global & Friends).
 * Strictly PvE — zero PvP, matchmaking, or clan controls.
 */
@Composable
fun CommandCombinedLeaderboardCard(
    friendCount: Int,
    towerScore: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth().testTag("directive_leaderboards")) {
        Surface(
            onClick = onClick,
            color = SteelSurface,
            border = BorderStroke(1.2.dp, CyberCyan.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .testTag("command_combined_leaderboard_button"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = MorphinGold,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = "LEADERBOARDS (GLOBAL & FRIENDS)",
                            fontFamily = PixelifySansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "PvE Tower Score $towerScore • $friendCount Friends Connected",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Open Leaderboards",
                    tint = CyberCyan,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * Approved Section 7 of Command HQ: Alpha 5 Comprehensive Player-Aware Game Guide.
 */
@Composable
fun CommandAlpha5GuideCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth().testTag("directive_alpha_5")) {
        Surface(
            onClick = onClick,
            color = Color(0xFF142230),
            border = BorderStroke(1.3.dp, ArcadeNeonCyan.copy(alpha = 0.72f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 62.dp)
                .testTag("command_alpha5_guide_button"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = ArcadeNeonCyan,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = "ALPHA 5 — COMMAND GUIDE",
                            fontFamily = PixelifySansFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArcadeNeonCyan,
                        )
                        Text(
                            text = "Ask about your squad, Zords, Towers, Terra Venture, or next upgrades",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Open Alpha 5 Command Guide",
                    tint = ArcadeNeonCyan,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

/**
 * Approved Section 8 of Command HQ: Account Utilities (Relocated Combat Codex & Settings).
 */
@Composable
fun CommandAccountUtilitiesRow(
    isOfflineMode: Boolean,
    onOpenCodex: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("command_account_utilities_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .testTag("command_codex_button"),
        ) {
            Surface(
                onClick = onOpenCodex,
                color = SteelSurface,
                border = BorderStroke(1.2.dp, ArcadeNeonCyan.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("command_open_codex_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = "Open Combat Codex",
                        tint = ArcadeNeonCyan,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = "COMBAT CODEX",
                            fontFamily = PixelifySansFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                        )
                        Text(
                            text = "Intel & Weaknesses",
                            fontSize = 10.sp,
                            color = TextSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .testTag("command_settings_button"),
        ) {
            Surface(
                onClick = onOpenSettings,
                color = SteelSurface,
                border = BorderStroke(1.2.dp, if (isOfflineMode) RangerYellow.copy(alpha = 0.7f) else BorderSteel),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("command_open_settings_button"),
            ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Open Settings",
                    tint = if (isOfflineMode) RangerYellow else MorphinGold,
                    modifier = Modifier.size(20.dp),
                )
                Column {
                    Text(
                        text = "SETTINGS",
                        fontFamily = PixelifySansFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    Text(
                        text = if (isOfflineMode) "Offline Local Save" else "Cloud Linked",
                        fontSize = 10.sp,
                        color = if (isOfflineMode) RangerYellow else ArcadeNeonEmerald,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
        }
    }
}

/**
 * Full 3-tab Inventory Vault Modal (Materials & Currencies, Color Crystals, Suits & Machine Weapons).
 * Preserves 100% of the data previously hidden in the cluttered top-bar dropdown drawer.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommandInventoryModal(
    profile: PlayerProfile,
    rangers: List<OwnedRanger>,
    zords: List<OwnedZord>,
    onOpenBattlePass: () -> Unit,
    onOpenExpeditions: () -> Unit,
    onOpenRoster: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val inventory = remember(profile, rangers, zords) {
        PlayerInventory.fromDashboardState(profile = profile, rangers = rangers, zords = zords)
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            color = ObsidianVoid,
            border = BorderStroke(1.5.dp, MorphinGold.copy(alpha = 0.7f)),
            shape = RoundedCornerShape(16.dp),
            modifier = modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 640.dp)
                .testTag("command_inventory_modal"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.Inventory2, contentDescription = null, tint = MorphinGold)
                        Column {
                            Text(
                                text = "COMMAND INVENTORY VAULT",
                                fontFamily = PixelifySansFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MorphinGold,
                            )
                            Text(
                                text = "All currencies, upgrade materials, crystals & gear",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("command_inventory_close_button"),
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Inventory", tint = TextPrimary)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("Materials", "Color Crystals", "Suits & Gear").forEachIndexed { idx, title ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(title, fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MorphinGold,
                                selectedLabelColor = ObsidianVoid,
                                containerColor = CommandDeck,
                                labelColor = TextSecondary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("command_inventory_tab_$idx"),
                        )
                    }
                }

                HorizontalDivider(color = BorderSteel)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                ) {
                    when (selectedTab) {
                        0 -> {
                            item(key = "inv_currencies") {
                                Text(
                                    text = "CURRENCIES & TOKENS",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    listOf(
                                        Triple("Credits", "${profile.powerCoins}", MorphinGold),
                                        Triple("Morphin Crystals", "${profile.morphinCrystals}", CyberCyan),
                                        Triple("Supply Keys", "${profile.supplyKeys}", RangerYellow),
                                        Triple("Upgrade Cores", "${profile.upgradeCores}", ArcadeNeonCyan),
                                        Triple("Zord Alloys", "${profile.zordAlloys}", MorphinGold),
                                        Triple("Grid Creds", "${profile.gridCreds}", DragonEmerald),
                                        Triple("Spec Ops Crystals", "${profile.specOpsCrystals}", ShadowViolet),
                                        Triple("Expedition Gems", "${profile.expeditionGems}", ArcadeNeonEmerald),
                                    ).forEach { (label, amount, accent) ->
                                        VaultStatPill(label = label, value = amount, accent = accent)
                                    }
                                }
                            }
                            item(key = "inv_zord_mats") {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "ZORD MATERIALS (X / Y / Z)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ShadowViolet,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    VaultStatPill("MAT X", "${profile.zordMaterials["x"] ?: 0L}", CyberCyan, Modifier.weight(1f))
                                    VaultStatPill("MAT Y", "${profile.zordMaterials["y"] ?: 0L}", MorphinGold, Modifier.weight(1f))
                                    VaultStatPill("MAT Z", "${profile.zordMaterials["z"] ?: 0L}", ShadowViolet, Modifier.weight(1f))
                                }
                            }
                            item(key = "inv_quick_links") {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        onClick = onOpenBattlePass,
                                        color = CommandDeck,
                                        border = BorderStroke(1.dp, MorphinGold.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                            Text("SEASON PASS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = MorphinGold)
                                        }
                                    }
                                    Surface(
                                        onClick = onOpenExpeditions,
                                        color = CommandDeck,
                                        border = BorderStroke(1.dp, DragonEmerald.copy(alpha = 0.6f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                            Text("EXPEDITIONS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = DragonEmerald)
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            item(key = "inv_color_crystals") {
                                Text(
                                    text = "COLOR CRYSTALS BY AFFINITY & TIER",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CyberCyan,
                                )
                            }
                            items(GemColor.entries.size, key = { GemColor.entries[it].name }) { idx ->
                                val gemColor = GemColor.entries[idx]
                                Surface(
                                    color = CommandDeck,
                                    border = BorderStroke(1.dp, gemColor.accent.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = gemColor.label.uppercase(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = gemColor.accent,
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            GemTier.entries.forEach { tier ->
                                                val key = gemColor.crystalKey(tier)
                                                val count = profile.colorGems[key] ?: 0L
                                                Text(
                                                    text = "${tier.shortLabel}:$count",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (count > 0L) TextPrimary else TextSecondary,
                                                    fontWeight = if (count > 0L) FontWeight.Bold else FontWeight.Normal,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            val unlockedSuits = profile.unlockedSuitIds.distinct().mapNotNull { id ->
                                BattlePassCatalog.getSuitForm(id)
                            }
                            val unlockedWeaponIds = profile.unlockedMachineWeaponIds.distinct()
                            val machineEmpireWeapons = unlockedWeaponIds
                                .filter { PrefixWeaponPolicyRegistry.sourceForWeaponId(it) == PrefixWeaponSource.GRID_DUNGEON }
                                .mapNotNull { MachineWeaponCatalog.weaponById(it) }
                            val specOpsWeapons = unlockedWeaponIds
                                .filter { PrefixWeaponPolicyRegistry.sourceForWeaponId(it) == PrefixWeaponSource.SPECIAL_OPS }
                                .mapNotNull { MachineWeaponCatalog.weaponById(it) }
                            val masteredWeapons = unlockedWeaponIds
                                .filter { PrefixWeaponPolicyRegistry.sourceForWeaponId(it) == PrefixWeaponSource.TERRA_VENTURE_MASTERED }
                                .mapNotNull { MachineWeaponCatalog.weaponById(it) }
                            val equippedWeaponIds = profile.equippedMachineWeapons.values.toSet()

                            item(key = "inv_suits_header") {
                                Text(
                                    text = "UNLOCKED SUIT FORMS (${unlockedSuits.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MorphinGold,
                                )
                            }
                            item(key = "inv_suits_list") {
                                if (unlockedSuits.isEmpty()) {
                                    Text(
                                        text = "No alternate Suit Forms unlocked yet. Earn Suit Forms in the Season Pass and Cred Shop.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        unlockedSuits.forEach { suit ->
                                            val isEquipped = profile.equippedSuits[suit.rangerId] == suit.id
                                            Surface(
                                                color = CommandDeck,
                                                border = BorderStroke(1.dp, if (isEquipped) MorphinGold else BorderSteel),
                                                shape = RoundedCornerShape(10.dp),
                                            ) {
                                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                                    Text(
                                                        text = suit.name,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (isEquipped) MorphinGold else TextPrimary,
                                                    )
                                                    Text(
                                                        text = if (isEquipped) "EQUIPPED" else "OWNED • Equip in Roster",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isEquipped) DragonEmerald else TextSecondary,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item(key = "inv_machine_weapons_section") {
                                Spacer(modifier = Modifier.height(6.dp))
                                VaultWeaponCategorySection(
                                    title = "MACHINE EMPIRE WEAPONS (${machineEmpireWeapons.size})",
                                    subtitle = "Grid Dungeons • Machine Moon Base & Challenge Drops",
                                    accent = ShadowViolet,
                                    weapons = machineEmpireWeapons,
                                    equippedWeaponIds = equippedWeaponIds,
                                    emptyMessage = "No Machine Empire weapons acquired yet. Clear bosses in Grid Dungeons (Machine Moon Base) to earn them.",
                                    sectionTestTag = "vault_machine_empire_weapons_section",
                                    onOpenRoster = onOpenRoster,
                                )
                            }
                            item(key = "inv_spec_ops_weapons_section") {
                                Spacer(modifier = Modifier.height(6.dp))
                                VaultWeaponCategorySection(
                                    title = "SPEC OPS WEAPONS (${specOpsWeapons.size})",
                                    subtitle = "Special Ops • Black-Ops Missions & Endless Arena",
                                    accent = ArcadeNeonCyan,
                                    weapons = specOpsWeapons,
                                    equippedWeaponIds = equippedWeaponIds,
                                    emptyMessage = "No Spec Ops weapons acquired yet. Clear Master Special Ops missions and Endless Arena milestones to earn them.",
                                    sectionTestTag = "vault_spec_ops_weapons_section",
                                    onOpenRoster = onOpenRoster,
                                )
                            }
                            item(key = "inv_mastered_weapons_section") {
                                Spacer(modifier = Modifier.height(6.dp))
                                VaultWeaponCategorySection(
                                    title = "MASTERED WEAPONS (${masteredWeapons.size})",
                                    subtitle = "Terra Venture • Morphin Master Sanctuary Milestones",
                                    accent = MorphinGold,
                                    weapons = masteredWeapons,
                                    equippedWeaponIds = equippedWeaponIds,
                                    emptyMessage = "No Mastered weapons forged yet. Reach Lv.25, Lv.55, and Lv.85 with Morphin Masters in Terra Venture Sanctuary.",
                                    sectionTestTag = "vault_mastered_weapons_section",
                                    onOpenRoster = onOpenRoster,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultWeaponCategorySection(
    title: String,
    subtitle: String,
    accent: Color,
    weapons: List<MachineAlternateWeaponDef>,
    equippedWeaponIds: Set<String>,
    emptyMessage: String,
    sectionTestTag: String,
    onOpenRoster: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(sectionTestTag),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
        }
        if (weapons.isEmpty()) {
            Surface(
                color = ObsidianVoid.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, BorderSteel.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(10.dp),
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                weapons.forEach { w ->
                    val isEquipped = w.id in equippedWeaponIds
                    val reg = PrefixWeaponPolicyRegistry.registrationForWeaponId(w.id)
                    val rangerName = GameCatalog.getRanger(w.rangerId)?.name
                    Surface(
                        color = CommandDeck,
                        border = BorderStroke(
                            width = if (isEquipped) 1.4.dp else 1.dp,
                            color = if (isEquipped) MorphinGold else accent.copy(alpha = 0.65f),
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenRoster)
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = w.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isEquipped) MorphinGold else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (reg != null) {
                                        Surface(
                                            color = accent.copy(alpha = 0.16f),
                                            border = BorderStroke(0.8.dp, accent.copy(alpha = 0.6f)),
                                            shape = RoundedCornerShape(5.dp),
                                        ) {
                                            Text(
                                                text = reg.prefixLabel.uppercase(),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = buildString {
                                        if (!rangerName.isNullOrBlank()) {
                                            append(rangerName)
                                            append(" • ")
                                        }
                                        append(w.subtitle)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MetallicSilver,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (isEquipped) {
                                    Text(
                                        text = "EQUIPPED",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DragonEmerald,
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = w.name,
                                tint = if (isEquipped) MorphinGold else accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
