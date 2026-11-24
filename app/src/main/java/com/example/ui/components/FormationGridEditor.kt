package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.sp
import com.example.model.ExpeditionEngine
import com.example.model.GameCatalog
import com.example.model.MoveStyle
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.RangerDef
import com.example.model.SavedFormationManager
import com.example.model.SignatureWeaponCatalog
import com.example.model.TacticalGridEngine
import com.example.model.TeamSynergyEngine
import com.example.model.ZordCombinationCatalog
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
 * Interactive 6-slot (3×2) tactical formation editor supporting 3 independent Saved Formations.
 * Each slot stores assigned Rangers, equipped Signature Weapons, associated Zord / Combined Zord,
 * grid arrangement, and dynamically recalculated cumulative Team Power.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormationGridEditor(
    profile: PlayerProfile,
    unlockedRangers: List<Pair<RangerDef, OwnedRanger>>,
    ownedZords: List<OwnedZord> = emptyList(),
    onSaveFormation: (List<String>, Map<String, Int>) -> Unit,
    onSaveFormationSlot: ((Int, String, List<String>, Map<String, Int>, String, String, Boolean) -> Unit)? = null,
    onSwitchFormationSlot: ((Int) -> Unit)? = null,
) {
    val ownedRangerList = remember(unlockedRangers) { unlockedRangers.map { it.second } }
    val savedSlots = remember(profile.savedFormations, profile.squadIds, profile.squadFormation, profile.activeZordId, profile.activeCombinedZordId, ownedRangerList, ownedZords) {
        SavedFormationManager.loadAllSlots(profile, ownedRangerList, ownedZords)
    }
    val activeSlotIndex = profile.activeFormationSlot.toInt().coerceIn(0, SavedFormationManager.MAX_FORMATIONS - 1)
    var editingSlotIndex by remember(activeSlotIndex) { mutableIntStateOf(activeSlotIndex) }

    val currentSavedSlot = savedSlots[editingSlotIndex]
    val initialNormalized = remember(currentSavedSlot) {
        if (currentSavedSlot.squadIds.isEmpty()) {
            emptyMap()
        } else {
            TacticalGridEngine.normalizeFormation(currentSavedSlot.squadIds, currentSavedSlot.squadFormation)
        }
    }

    var draftName by remember(editingSlotIndex, currentSavedSlot.name) {
        mutableStateOf(currentSavedSlot.name)
    }
    var draftFormation by remember(editingSlotIndex, currentSavedSlot.squadIds, currentSavedSlot.squadFormation) {
        mutableStateOf(initialNormalized)
    }
    var draftZordId by remember(editingSlotIndex, currentSavedSlot.activeZordId) {
        mutableStateOf(currentSavedSlot.activeZordId.ifBlank { profile.activeZordId })
    }
    var draftCombinedZordId by remember(editingSlotIndex, currentSavedSlot.activeCombinedZordId) {
        mutableStateOf(currentSavedSlot.activeCombinedZordId)
    }
    var selectedSlot by remember { mutableIntStateOf(0) }

    val unlockedZords = remember(ownedZords) {
        GameCatalog.zords.filter { zDef -> ownedZords.any { it.zordId == zDef.id && it.unlocked } }
    }
    val eligibleCombinations = remember(ownedZords) {
        ZordCombinationCatalog.allCombinations.filter { ZordCombinationCatalog.isCombinationEligible(it, ownedZords) }
    }
    val busyRangerIds = remember(profile.activeExpeditions) { ExpeditionEngine.busyRangerIds(profile) }
    val busyZordIds = remember(profile.activeExpeditions) { ExpeditionEngine.busyZordIds(profile) }

    val slotToRangerId = remember(draftFormation) {
        draftFormation.entries.associate { (id, slot) -> slot to id }
    }
    val draftSquadIds = remember(draftFormation) {
        draftFormation.entries.sortedBy { it.value }.map { it.key }
    }
    val synergy = remember(draftSquadIds) {
        TeamSynergyEngine.evaluateSquad(draftSquadIds)
    }
    val liveTeamPower = remember(draftSquadIds, draftZordId, draftCombinedZordId, ownedRangerList, ownedZords) {
        SavedFormationManager.computeTeamPower(
            squadIds = draftSquadIds,
            activeZordId = draftZordId,
            activeCombinedZordId = draftCombinedZordId,
            ownedRangers = ownedRangerList,
            ownedZords = ownedZords,
        )
    }
    val hasChanges = draftFormation != initialNormalized ||
        draftName.trim() != currentSavedSlot.name.trim() ||
        draftZordId != currentSavedSlot.activeZordId ||
        draftCombinedZordId != currentSavedSlot.activeCombinedZordId

    fun assignRangerToSlot(rangerId: String, targetSlot: Int) {
        val updated = draftFormation.toMutableMap()
        val existingSlotOfRanger = updated[rangerId]
        val occupantOfTarget = updated.entries.firstOrNull { it.value == targetSlot }?.key

        if (existingSlotOfRanger == targetSlot) return

        if (existingSlotOfRanger != null && occupantOfTarget != null) {
            updated[rangerId] = targetSlot
            updated[occupantOfTarget] = existingSlotOfRanger
        } else if (existingSlotOfRanger != null) {
            updated[rangerId] = targetSlot
        } else {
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
        // 0. 3 Independent Saved Formations Slot Switcher
        item(key = "saved_formations_bar") {
            Card(
                colors = CardDefaults.cardColors(containerColor = SteelSurface),
                border = BorderStroke(1.2.dp, MorphinGold.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("saved_formations_card"),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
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
                            Icon(Icons.Filled.GridView, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = "SAVED FORMATIONS (3 SLOTS)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Surface(
                            color = ObsidianVoid,
                            border = BorderStroke(1.dp, MorphinGold),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "PWR $liveTeamPower",
                                    style = MaterialTheme.typography.labelSmall,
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
                        savedSlots.forEach { slot ->
                            val isEditing = slot.slotIndex == editingSlotIndex
                            val isActive = slot.slotIndex == activeSlotIndex
                            Surface(
                                onClick = { editingSlotIndex = slot.slotIndex },
                                color = if (isEditing) SteelElevated else CommandDeck,
                                border = BorderStroke(
                                    width = if (isEditing) 2.dp else 1.dp,
                                    color = when {
                                        isEditing -> MorphinGold
                                        isActive -> SuccessGreen
                                        else -> BorderSteel
                                    },
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 66.dp)
                                    .testTag("formation_preset_slot_${slot.slotIndex}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "SLOT ${slot.slotIndex + 1}",
                                            fontSize = 9.5.sp,
                                            color = if (isEditing) MorphinGold else CyberCyan,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        if (isActive) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = "Active Formation",
                                                tint = SuccessGreen,
                                                modifier = Modifier.size(13.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = slot.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = if (slot.squadIds.isEmpty()) "Empty" else "${slot.squadIds.size}R • ${slot.cachedTeamPower}",
                                        fontSize = 9.5.sp,
                                        color = if (slot.squadIds.isEmpty()) TextSecondary else DragonEmerald,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { if (it.length <= 24) draftName = it },
                            label = { Text("Formation Name", style = MaterialTheme.typography.labelSmall) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CommandDeck,
                                unfocusedContainerColor = CommandDeck,
                                focusedBorderColor = MorphinGold,
                                unfocusedBorderColor = BorderSteel,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("formation_slot_name_input"),
                        )
                        if (editingSlotIndex != activeSlotIndex && currentSavedSlot.squadIds.isNotEmpty() && onSwitchFormationSlot != null) {
                            OutlinedButton(
                                onClick = { onSwitchFormationSlot(editingSlotIndex) },
                                border = BorderStroke(1.2.dp, SuccessGreen),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("activate_formation_slot_$editingSlotIndex"),
                            ) {
                                Text(
                                    text = "ACTIVATE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }

                    Text(
                        text = "Editing Slot ${editingSlotIndex + 1} never overwrites other slots. Tap a tile (B1–B3 Backline, F1–F3 Frontline), then tap a Ranger below.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
            }
        }

        // 1. Associated Zord & Combined Zord Picker for this Formation Slot
        item(key = "formation_zord_picker") {
            Card(
                colors = CardDefaults.cardColors(containerColor = CommandDeck),
                border = BorderStroke(1.dp, BorderSteel),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "ASSOCIATED ZORD / COMBINED ZORD",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyan,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        unlockedZords.forEach { zDef ->
                            val selected = draftCombinedZordId.isBlank() && draftZordId == zDef.id
                            val isBusy = zDef.id in busyZordIds
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    draftZordId = zDef.id
                                    draftCombinedZordId = ""
                                },
                                label = {
                                    Text(
                                        text = if (isBusy) "${zDef.name} (EXP)" else zDef.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MorphinGold,
                                    selectedLabelColor = ObsidianVoid,
                                    containerColor = SteelSurface,
                                    labelColor = TextPrimary,
                                ),
                                modifier = Modifier.testTag("formation_zord_${zDef.id}"),
                            )
                        }
                        eligibleCombinations.forEach { combo ->
                            val selected = draftCombinedZordId == combo.id
                            FilterChip(
                                selected = selected,
                                onClick = { draftCombinedZordId = combo.id },
                                label = {
                                    Text(
                                        text = "★ ${combo.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DragonEmerald,
                                    selectedLabelColor = ObsidianVoid,
                                    containerColor = SteelSurface,
                                    labelColor = DragonEmerald,
                                ),
                                modifier = Modifier.testTag("formation_combo_${combo.id}"),
                            )
                        }
                    }
                }
            }
        }

        // 2. Interactive 3×2 Formation Grid (Backline Left, Frontline Right — mirrors CombatStageCanvas)
        item(key = "formation_3x2_grid") {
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

                    // Equipped Signature Weapons Summary for this Formation
                    if (draftSquadIds.isNotEmpty()) {
                        Surface(
                            color = SteelSurface,
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "EQUIPPED WEAPONS (${draftSquadIds.size}/6)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    draftSquadIds.forEach { rId ->
                                        val weapon = SignatureWeaponCatalog.weaponFor(rId)
                                        val owned = unlockedRangers.find { it.first.id == rId }?.second
                                        val wRank = (owned?.weaponRank ?: 1L).toInt()
                                        Surface(
                                            color = CommandDeck,
                                            border = BorderStroke(1.dp, BorderSteel),
                                            shape = RoundedCornerShape(6.dp),
                                        ) {
                                            Text(
                                                text = "${weapon.name} Rk.$wRank",
                                                fontSize = 10.sp,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }
                            }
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
                                                    text = "${passive.category.badgeLabel} • ${passive.title}",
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
                                val qualifyingNotes = synergy.activePassives
                                    .flatMap { it.qualifyingNotes }
                                    .distinct()
                                if (qualifyingNotes.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        qualifyingNotes.forEach { note ->
                                            Text(
                                                text = "• $note",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyberCyan,
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Team Passives: Pair 2+ Rangers from the same Season, Color, or Partnership (e.g. Thunder Brothers / Wind Trio) to activate passives.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberCyan,
                                )
                            }
                        }
                    }

                    // Save Formation Slot CTA(s)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                if (onSaveFormationSlot != null) {
                                    onSaveFormationSlot(
                                        editingSlotIndex,
                                        draftName.trim().ifBlank { SavedFormationManager.defaultSlotName(editingSlotIndex) },
                                        draftSquadIds,
                                        draftFormation,
                                        draftZordId,
                                        draftCombinedZordId,
                                        editingSlotIndex == activeSlotIndex,
                                    )
                                } else {
                                    onSaveFormation(draftSquadIds, draftFormation)
                                }
                            },
                            enabled = draftSquadIds.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (hasChanges) RangerCrimson else DragonEmerald,
                                contentColor = if (hasChanges) TextPrimary else ObsidianVoid,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("save_formation_button"),
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (hasChanges) {
                                    "SAVE SLOT ${editingSlotIndex + 1}"
                                } else {
                                    "SLOT ${editingSlotIndex + 1} SYNCED"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                            )
                        }

                        if (editingSlotIndex != activeSlotIndex && onSaveFormationSlot != null) {
                            Button(
                                onClick = {
                                    onSaveFormationSlot(
                                        editingSlotIndex,
                                        draftName.trim().ifBlank { SavedFormationManager.defaultSlotName(editingSlotIndex) },
                                        draftSquadIds,
                                        draftFormation,
                                        draftZordId,
                                        draftCombinedZordId,
                                        true,
                                    )
                                },
                                enabled = draftSquadIds.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MorphinGold,
                                    contentColor = ObsidianVoid,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("save_and_activate_slot_$editingSlotIndex"),
                            ) {
                                Text(
                                    text = "SAVE & ACTIVATE",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Unlocked Ranger Picker for the Selected Tile
        item(key = "formation_picker_header") {
            Text(
                text = "TAP RANGER TO ASSIGN TO ${TacticalGridEngine.slotLabel(selectedSlot).uppercase()} (${TacticalGridEngine.slotShortCode(selectedSlot)})",
                style = MaterialTheme.typography.labelMedium,
                color = MorphinGold,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        item(key = "formation_picker_grid") {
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
                            val onExpedition = def.id in busyRangerIds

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
                                            text = buildString {
                                                append(assignedSlot?.let { "SLOT ${TacticalGridEngine.slotShortCode(it)}" } ?: "BENCH")
                                                if (onExpedition) append(" • EXP")
                                            },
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
