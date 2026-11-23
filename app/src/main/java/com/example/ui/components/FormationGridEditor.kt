package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.GameCatalog
import com.example.model.MoveStyle
import com.example.model.OwnedRanger
import com.example.model.PlayerProfile
import com.example.model.RangerDef
import com.example.model.TacticalGridEngine
import com.example.model.TeamSynergyEngine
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

/**
 * Interactive 6-slot (3×2) tactical formation editor mirroring the live battlefield:
 * Backline (B1=3, B2=4, B3=5) on the left and Frontline (F1=0, F2=1, F3=2) on the right.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormationGridEditor(
    profile: PlayerProfile,
    unlockedRangers: List<Pair<RangerDef, OwnedRanger>>,
    onSaveFormation: (List<String>, Map<String, Int>) -> Unit,
) {
    val initialNormalized = remember(profile.squadIds, profile.squadFormation) {
        TacticalGridEngine.normalizeFormation(profile.squadIds, profile.squadFormation)
    }

    var draftFormation by remember(profile.squadIds, profile.squadFormation) {
        mutableStateOf(initialNormalized)
    }
    var selectedSlot by remember { mutableIntStateOf(0) }

    val slotToRangerId = remember(draftFormation) {
        draftFormation.entries.associate { (id, slot) -> slot to id }
    }
    val draftSquadIds = remember(draftFormation) {
        draftFormation.entries.sortedBy { it.value }.map { it.key }
    }
    val synergy = remember(draftSquadIds) {
        TeamSynergyEngine.evaluateSquad(draftSquadIds)
    }
    val hasChanges = draftFormation != initialNormalized

    fun assignRangerToSlot(rangerId: String, targetSlot: Int) {
        val updated = draftFormation.toMutableMap()
        val existingSlotOfRanger = updated[rangerId]
        val occupantOfTarget = updated.entries.firstOrNull { it.value == targetSlot }?.key

        if (existingSlotOfRanger == targetSlot) return

        if (existingSlotOfRanger != null && occupantOfTarget != null) {
            // Swap positions cleanly
            updated[rangerId] = targetSlot
            updated[occupantOfTarget] = existingSlotOfRanger
        } else if (existingSlotOfRanger != null) {
            // Move Ranger to open slot
            updated[rangerId] = targetSlot
        } else {
            // Deploying bench Ranger into targetSlot
            if (occupantOfTarget != null) {
                updated.remove(occupantOfTarget)
            }
            if (updated.size < TacticalGridEngine.MAX_SQUAD_SIZE) {
                updated[rangerId] = targetSlot
            }
        }
        draftFormation = updated
    }

    fun removeRangerAtSlot(slot: Int) {
        if (draftFormation.size <= 1) return
        val occupant = slotToRangerId[slot] ?: return
        val updated = draftFormation.toMutableMap()
        updated.remove(occupant)
        draftFormation = updated
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("formation_grid_editor"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Tactical Formation Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.2.dp, MorphinGold.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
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
                        ) {
                            Icon(Icons.Filled.GridView, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(20.dp))
                            Text(
                                text = "6v6 BATTLE FORMATION",
                                style = MaterialTheme.typography.titleMedium,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Surface(
                            color = CommandDeck,
                            border = BorderStroke(1.dp, DragonEmerald),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "${draftSquadIds.size}/6 DEPLOYED",
                                style = MaterialTheme.typography.labelSmall,
                                color = DragonEmerald,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Text(
                        text = "Tap any tile (B1–B3 Backline or F1–F3 Frontline), then tap a Ranger below to place or swap. Frontline Rangers shield Backline allies from enemy Melee attacks.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        // 2. Interactive 3×2 Formation Grid (Backline Left, Frontline Right — mirrors CombatStageCanvas)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CommandDeck),
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "BACKLINE (PROTECTED)",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "FRONTLINE (VANGUARD)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    // 3 rows: Top (B1=3, F1=0), Mid (B2=4, F2=1), Bot (B3=5, F3=2)
                    val rows = listOf(3 to 0, 4 to 1, 5 to 2)
                    rows.forEach { (backSlot, frontSlot) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FormationSlotTile(
                                slotIndex = backSlot,
                                occupantId = slotToRangerId[backSlot],
                                equippedSuits = profile.equippedSuits,
                                isSelected = selectedSlot == backSlot,
                                canRemove = draftFormation.size > 1,
                                onSelect = { selectedSlot = backSlot },
                                onRemove = { removeRangerAtSlot(backSlot) },
                                modifier = Modifier.weight(1f),
                            )
                            FormationSlotTile(
                                slotIndex = frontSlot,
                                occupantId = slotToRangerId[frontSlot],
                                equippedSuits = profile.equippedSuits,
                                isSelected = selectedSlot == frontSlot,
                                canRemove = draftFormation.size > 1,
                                onSelect = { selectedSlot = frontSlot },
                                onRemove = { removeRangerAtSlot(frontSlot) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    // Tiered Season Team Combo & Same-Season / Same-Color Passives Readout
                    val activeTier = synergy.primaryComboTier
                    Surface(
                        color = SteelSurface,
                        border = BorderStroke(
                            width = 1.2.dp,
                            color = if (activeTier != null || synergy.activePassives.isNotEmpty()) MorphinGold.copy(alpha = 0.78f) else BorderSteel,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("formation_synergy_panel"),
                    ) {
                        Column(
                            modifier = Modifier.padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (activeTier != null) MorphinGold else TextSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (activeTier != null) {
                                            "${activeTier.badgeLabel}: ${synergy.primaryCombo.name}"
                                        } else {
                                            "TEAM COMBO: ${synergy.primaryCombo.name}"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (activeTier != null) MorphinGold else TextPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        text = if (activeTier != null) {
                                            synergy.primaryCombo.effectSummary
                                        } else {
                                            "Deploy 2+ Rangers from the same season to unlock tiered Duo/Trio/Quad/Full-Team combos!"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (activeTier != null) DragonEmerald else TextSecondary,
                                    )
                                }
                            }

                            if (synergy.activePassives.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    synergy.activePassives.forEach { passive ->
                                        Surface(
                                            color = CommandDeck,
                                            border = BorderStroke(1.dp, passive.accentColor.copy(alpha = 0.8f)),
                                            shape = RoundedCornerShape(8.dp),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                verticalArrangement = Arrangement.spacedBy(1.dp),
                                            ) {
                                                Text(
                                                    text = passive.title,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = passive.accentColor,
                                                    fontWeight = FontWeight.ExtraBold,
                                                )
                                                Text(
                                                    text = passive.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextPrimary,
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Team Passives: Pair 2+ Rangers from the same Season OR same Color to activate stat passives.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                )
                            }
                        }
                    }

                    // Save Formation CTA
                    Button(
                        onClick = { onSaveFormation(draftSquadIds, draftFormation) },
                        enabled = draftSquadIds.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasChanges) RangerCrimson else DragonEmerald,
                            contentColor = if (hasChanges) TextPrimary else ObsidianVoid,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_formation_button"),
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hasChanges) {
                                "SAVE 6-GRID FORMATION (${draftSquadIds.size}/6)"
                            } else {
                                "FORMATION SYNCED (${draftSquadIds.size}/6)"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        // 3. Unlocked Ranger Picker for the Selected Tile
        item {
            Text(
                text = "TAP RANGER TO ASSIGN TO ${TacticalGridEngine.slotLabel(selectedSlot).uppercase()} (${TacticalGridEngine.slotShortCode(selectedSlot)})",
                style = MaterialTheme.typography.labelMedium,
                color = MorphinGold,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                unlockedRangers.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { (def, owned) ->
                            val assignedSlot = draftFormation[def.id]
                            val meleeCount = def.moves.count { it.style == MoveStyle.MELEE }
                            val rangedCount = def.moves.count { it.style == MoveStyle.RANGED }
                            val kitBadge = if (rangedCount == 0) "${meleeCount}M KIT" else "${meleeCount}M/${rangedCount}R"
                            val isSelectedSlotOwner = assignedSlot == selectedSlot

                            Surface(
                                onClick = { assignRangerToSlot(def.id, selectedSlot) },
                                color = if (isSelectedSlotOwner) SteelElevated else SteelSurface,
                                border = BorderStroke(
                                    width = if (isSelectedSlotOwner) 2.dp else 1.dp,
                                    color = when {
                                        isSelectedSlotOwner -> MorphinGold
                                        assignedSlot != null -> SuccessGreen.copy(alpha = 0.75f)
                                        else -> BorderSteel
                                    },
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 64.dp)
                                    .testTag("formation_pick_${def.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    RangerPortraitThumbnail(
                                        rangerId = def.id,
                                        rangerName = def.name,
                                        accentColor = def.color,
                                        size = 44.dp,
                                        suitFormId = profile.equippedSuits[def.id],
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = def.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "Lv.${owned.level} • ${owned.stars}★ • $kitBadge",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = assignedSlot?.let { "SLOT ${TacticalGridEngine.slotShortCode(it)}" } ?: "BENCH",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (assignedSlot != null) SuccessGreen else CyberCyan,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormationSlotTile(
    slotIndex: Int,
    occupantId: String?,
    equippedSuits: Map<String, String>,
    isSelected: Boolean,
    canRemove: Boolean,
    onSelect: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rangerDef = remember(occupantId) { occupantId?.let { GameCatalog.getRanger(it) } }
    val isFront = TacticalGridEngine.isFrontSlot(slotIndex)
    val accentColor = if (isFront) MorphinGold else CyberCyan

    Surface(
        color = if (isSelected) SteelElevated else SteelSurface,
        border = BorderStroke(
            width = if (isSelected) 2.2.dp else 1.dp,
            color = when {
                isSelected -> MorphinGold
                rangerDef != null -> rangerDef.color.copy(alpha = 0.8f)
                else -> BorderSteel
            },
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .heightIn(min = 76.dp)
            .clickable(onClick = onSelect)
            .testTag("formation_slot_$slotIndex"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
        ) {
            if (rangerDef != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RangerPortraitThumbnail(
                        rangerId = rangerDef.id,
                        rangerName = rangerDef.name,
                        accentColor = rangerDef.color,
                        size = 44.dp,
                        suitFormId = equippedSuits[rangerDef.id],
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = TacticalGridEngine.slotShortCode(slotIndex),
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = rangerDef.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = rangerDef.role,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (canRemove) {
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("formation_clear_slot_$slotIndex"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Remove ${rangerDef.name} from ${TacticalGridEngine.slotLabel(slotIndex)}",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = TacticalGridEngine.slotShortCode(slotIndex),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) MorphinGold else accentColor.copy(alpha = 0.7f),
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = if (isSelected) "TAP RANGER BELOW" else "OPEN TILE",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
