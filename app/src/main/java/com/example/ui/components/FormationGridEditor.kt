package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AuricConquerorRules
import com.example.model.BattlePassCatalog
import com.example.model.ExpeditionEngine
import com.example.model.GameCatalog
import com.example.model.MoveStyle
import com.example.model.OwnedRanger
import com.example.model.OwnedZord
import com.example.model.PlayerProfile
import com.example.model.RangerDef
import com.example.model.SavedFormationManager
import com.example.model.SavedFormationSlot
import com.example.model.SquadSynergySummary
import com.example.model.TacticalGridEngine
import com.example.model.TeamSynergyEngine
import com.example.model.ZordCombinationCatalog
import com.example.ui.hd2d.Hd2dRangerHelmetArtwork
import com.example.ui.hd2d.Hd2dRangerSpritePreview
import com.example.ui.hd2d.RangerAnimCategory
import com.example.ui.theme.ArcadeNeonCyan
import com.example.ui.theme.ArcadeNeonEmerald
import com.example.ui.theme.ArcadeNeonGold
import com.example.ui.theme.ArcadePanelDeep
import com.example.ui.theme.ArcadePixelOutline
import com.example.ui.theme.ArcadePixelShapeSmall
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

import com.example.model.CombatArchetype
import com.example.model.RosterSortOption

private data class FormationRosterFilter(
    val name: String,
    val label: String,
    val archetype: CombatArchetype? = null,
) {
    companion object {
        val ALL = FormationRosterFilter("ALL", "All")
        val SQUAD = FormationRosterFilter("SQUAD", "In Squad")
        val entries: List<FormationRosterFilter> = listOf(ALL, SQUAD) +
            CombatArchetype.entries.map { arch ->
                FormationRosterFilter(arch.name, arch.displayName, arch)
            }
    }
}

/**
 * Fighting-Game Character Select style Tactical Formation Screen.
 * Scroll-free outer viewport (besides internal character select tray & popup menus),
 * live animated Equipped Zord stage backdrop, hold-for-more-info Fighter Briefing modal,
 * and comprehensive zero-bloat short-form 9-stat telemetry readout.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FormationGridEditor(
    profile: PlayerProfile,
    unlockedRangers: List<Pair<RangerDef, OwnedRanger>>,
    ownedZords: List<OwnedZord> = emptyList(),
    onSaveFormation: (List<String>, Map<String, Int>) -> Unit,
    onSaveFormationSlot: ((Int, String, List<String>, Map<String, Int>, String, String, Boolean) -> Unit)? = null,
    onSaveFormationSlotWithMultiZord: ((Int, String, List<String>, Map<String, Int>, String, String, Boolean, List<String>) -> Unit)? = null,
    onSwitchFormationSlot: ((Int) -> Unit)? = null,
    onInspectRanger: ((String) -> Unit)? = null,
) {
    val ownedRangerList = remember(unlockedRangers) { unlockedRangers.map { it.second } }
    val savedSlots = remember(
        profile.savedFormations,
        profile.squadIds,
        profile.squadFormation,
        profile.activeZordId,
        profile.activeCombinedZordId,
        profile.multiZordIds,
        ownedRangerList,
        ownedZords,
    ) {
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
    val initialMultiZordIds = remember(currentSavedSlot, ownedZords) {
        SavedFormationManager.resolveEffectiveMultiZordIds(currentSavedSlot, ownedZords)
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
    var draftMultiZordIds by remember(editingSlotIndex, initialMultiZordIds) {
        mutableStateOf(initialMultiZordIds)
    }
    var selectedSlot by remember { mutableIntStateOf(0) }
    var rosterSortOption by remember { mutableStateOf(RosterSortOption.POWER) }
    var rosterFilter by remember { mutableStateOf(FormationRosterFilter.ALL) }

    // Menu modal states (keep main screen completely scroll-free)
    var quickInfoRangerId by remember { mutableStateOf<String?>(null) }
    var showZordMenu by remember { mutableStateOf(false) }
    var showSynergyMenu by remember { mutableStateOf(false) }
    var showSlotMenu by remember { mutableStateOf(false) }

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
    LaunchedEffect(draftSquadIds, draftZordId, ownedZords) {
        if (!AuricConquerorRules.isAvailableForFormation(draftZordId, draftSquadIds)) {
            draftZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
                requestedZordId = draftZordId,
                activeSquadIds = draftSquadIds,
                ownedZords = ownedZords,
            )
        }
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
        draftCombinedZordId != currentSavedSlot.activeCombinedZordId ||
        draftMultiZordIds != initialMultiZordIds

    var focusedRangerId by remember(editingSlotIndex) {
        mutableStateOf(
            slotToRangerId[selectedSlot]
                ?: draftSquadIds.firstOrNull()
                ?: unlockedRangers.firstOrNull()?.first?.id,
        )
    }
    val focusedPair = remember(focusedRangerId, unlockedRangers) {
        unlockedRangers.find { it.first.id == focusedRangerId }
            ?: unlockedRangers.firstOrNull()
    }

    val filteredRoster = remember(unlockedRangers, draftFormation, rosterFilter, rosterSortOption) {
        val base = when (rosterFilter) {
            FormationRosterFilter.ALL -> unlockedRangers
            FormationRosterFilter.SQUAD -> unlockedRangers.filter { (def, _) -> def.id in draftFormation }
            else -> {
                val targetArch = rosterFilter.archetype
                unlockedRangers.filter { (def, _) ->
                    def.archetypeProfile.primary == targetArch || def.archetypeProfile.secondary == targetArch
                }
            }
        }
        when (rosterSortOption) {
            RosterSortOption.POWER -> base.sortedWith(
                compareByDescending<Pair<RangerDef, OwnedRanger>> { (def, owned) -> GameCatalog.computeRangerPower(def, owned) }
                    .thenBy { it.first.name },
            )
            RosterSortOption.LEVEL -> base.sortedWith(
                compareByDescending<Pair<RangerDef, OwnedRanger>> { (_, owned) -> owned.level }
                    .thenByDescending { (def, owned) -> GameCatalog.computeRangerPower(def, owned) },
            )
            RosterSortOption.RANK -> base.sortedWith(
                compareByDescending<Pair<RangerDef, OwnedRanger>> { (_, owned) -> owned.prestigeLevel }
                    .thenByDescending { (_, owned) -> owned.stars }
                    .thenByDescending { (def, owned) -> GameCatalog.computeRangerPower(def, owned) },
            )
            RosterSortOption.NAME -> base.sortedBy { it.first.name.lowercase() }
        }
    }

    val activeZordDisplayName = remember(draftZordId, draftCombinedZordId) {
        if (draftCombinedZordId.isNotBlank()) {
            ZordCombinationCatalog.getCombination(draftCombinedZordId)?.name ?: draftCombinedZordId
        } else {
            GameCatalog.getZord(draftZordId)?.name ?: "Dino Megazord"
        }
    }

    fun assignRangerToSlot(rangerId: String, targetSlot: Int) {
        focusedRangerId = rangerId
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

    fun swapFrontAndBackLines() {
        val updated = draftFormation.mapValues { (_, slot) ->
            if (slot < 3) slot + 3 else slot - 3
        }
        draftFormation = updated
    }

    fun resetDraft() {
        draftName = currentSavedSlot.name
        draftFormation = initialNormalized
        draftZordId = currentSavedSlot.activeZordId.ifBlank { profile.activeZordId }
        draftCombinedZordId = currentSavedSlot.activeCombinedZordId
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("formation_grid_editor"),
    ) {
        val isWide = maxWidth >= 600.dp
        val availableHeight = maxHeight
        val isCompactHeight = availableHeight < 560.dp
        val gap = if (isCompactHeight) 4.dp else 6.dp

        if (isWide) {
            // Wide / Tablet 2-Column Fighting-Game Cabinet Layout (Zero outer scroll)
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    FormationTopPresetBar(
                        savedSlots = savedSlots,
                        editingSlotIndex = editingSlotIndex,
                        activeSlotIndex = activeSlotIndex,
                        liveTeamPower = liveTeamPower,
                        synergy = synergy,
                        zordDisplayName = activeZordDisplayName,
                        onSelectPreset = { editingSlotIndex = it },
                        onOpenSynergyMenu = { showSynergyMenu = true },
                        onOpenZordMenu = { showZordMenu = true },
                        onOpenSlotMenu = { showSlotMenu = true },
                    )

                    FighterSpotlightStage(
                        focusedPair = focusedPair,
                        equippedSuits = profile.equippedSuits,
                        draftFormation = draftFormation,
                        activeZordId = draftZordId,
                        activeCombinedZordId = draftCombinedZordId,
                        ownedZords = ownedZords,
                        onHoldInfo = { id -> quickInfoRangerId = id },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )

                    FormationSaveFooter(
                        editingSlotIndex = editingSlotIndex,
                        activeSlotIndex = activeSlotIndex,
                        hasChanges = hasChanges,
                        canSave = draftSquadIds.isNotEmpty(),
                        canSaveAndActivate = editingSlotIndex != activeSlotIndex && (onSaveFormationSlotWithMultiZord != null || onSaveFormationSlot != null),
                        onSave = {
                            val cleanName = draftName.trim().ifBlank { SavedFormationManager.defaultSlotName(editingSlotIndex) }
                            val activate = editingSlotIndex == activeSlotIndex
                            when {
                                onSaveFormationSlotWithMultiZord != null -> onSaveFormationSlotWithMultiZord(
                                    editingSlotIndex,
                                    cleanName,
                                    draftSquadIds,
                                    draftFormation,
                                    draftZordId,
                                    draftCombinedZordId,
                                    activate,
                                    draftMultiZordIds,
                                )
                                onSaveFormationSlot != null -> onSaveFormationSlot(
                                    editingSlotIndex,
                                    cleanName,
                                    draftSquadIds,
                                    draftFormation,
                                    draftZordId,
                                    draftCombinedZordId,
                                    activate,
                                )
                                else -> onSaveFormation(draftSquadIds, draftFormation)
                            }
                        },
                        onSaveAndActivate = {
                            val cleanName = draftName.trim().ifBlank { SavedFormationManager.defaultSlotName(editingSlotIndex) }
                            if (onSaveFormationSlotWithMultiZord != null) {
                                onSaveFormationSlotWithMultiZord(
                                    editingSlotIndex,
                                    cleanName,
                                    draftSquadIds,
                                    draftFormation,
                                    draftZordId,
                                    draftCombinedZordId,
                                    true,
                                    draftMultiZordIds,
                                )
                            } else {
                                onSaveFormationSlot?.invoke(
                                    editingSlotIndex,
                                    cleanName,
                                    draftSquadIds,
                                    draftFormation,
                                    draftZordId,
                                    draftCombinedZordId,
                                    true,
                                )
                            }
                        },
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    FormationTactical3x2Panel(
                        slotToRangerId = slotToRangerId,
                        equippedSuits = profile.equippedSuits,
                        selectedSlot = selectedSlot,
                        canRemove = draftFormation.size > 1,
                        compact = isCompactHeight,
                        onSelectSlot = { slot ->
                            selectedSlot = slot
                            slotToRangerId[slot]?.let { focusedRangerId = it }
                        },
                        onHoldSlot = { rangerId ->
                            focusedRangerId = rangerId
                            quickInfoRangerId = rangerId
                        },
                        onRemoveSlot = { removeRangerAtSlot(it) },
                    )

                    CharacterSelectRosterTray(
                        filteredRoster = filteredRoster,
                        draftFormation = draftFormation,
                        equippedSuits = profile.equippedSuits,
                        busyRangerIds = busyRangerIds,
                        focusedRangerId = focusedPair?.first?.id,
                        selectedSlot = selectedSlot,
                        rosterSortOption = rosterSortOption,
                        rosterFilter = rosterFilter,
                        hasChanges = hasChanges,
                        columns = 5,
                        compact = isCompactHeight,
                        onSortChange = { rosterSortOption = it },
                        onFilterChange = { rosterFilter = it },
                        onResetDraft = { resetDraft() },
                        onPickRanger = { def -> assignRangerToSlot(def.id, selectedSlot) },
                        onHoldRanger = { def ->
                            focusedRangerId = def.id
                            quickInfoRangerId = def.id
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }
            }
        } else {
            // Portrait Phone Fighting-Game Character Select Layout (100% scroll-free outer screen)
            val tightSplitScreen = availableHeight < 460.dp
            val ultraCompact = availableHeight < 500.dp
            val portraitGap = if (tightSplitScreen) 2.dp else if (ultraCompact) 3.dp else gap
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = if (ultraCompact) 3.dp else 5.dp),
                verticalArrangement = Arrangement.spacedBy(portraitGap),
            ) {
                // 1. Top Arcade Preset Slot + Power / Synergy / Zord / Options Bar
                FormationTopPresetBar(
                    savedSlots = savedSlots,
                    editingSlotIndex = editingSlotIndex,
                    activeSlotIndex = activeSlotIndex,
                    liveTeamPower = liveTeamPower,
                    synergy = synergy,
                    zordDisplayName = activeZordDisplayName,
                    compact = tightSplitScreen,
                    onSelectPreset = { editingSlotIndex = it },
                    onOpenSynergyMenu = { showSynergyMenu = true },
                    onOpenZordMenu = { showZordMenu = true },
                    onOpenSlotMenu = { showSlotMenu = true },
                )

                // 2. Dynamic Fighting-Game Showcase Arena (Equipped Zord Backdrop + P1 Spotlight + 3×2 Tactical Squad)
                val arenaHeight = when {
                    availableHeight < 420.dp -> 102.dp
                    availableHeight < 460.dp -> 114.dp
                    availableHeight < 510.dp -> 136.dp
                    availableHeight < 580.dp -> 158.dp
                    else -> 178.dp
                }
                val spotlightSpriteSize = when {
                    arenaHeight <= 116.dp -> 66.dp
                    arenaHeight <= 136.dp -> 80.dp
                    arenaHeight <= 158.dp -> 94.dp
                    else -> 106.dp
                }
                ArcadePixelPanel(
                    borderColor = focusedPair?.first?.color?.copy(alpha = 0.85f) ?: ArcadeNeonCyan,
                    backgroundColor = ObsidianVoid,
                    showCornerRivets = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(arenaHeight)
                        .testTag("formation_showcase_arena"),
                ) {
                    EquippedZordBackdropAnimation(
                        activeZordId = draftZordId,
                        activeCombinedZordId = draftCombinedZordId,
                        ownedZords = ownedZords,
                        spotlightColor = focusedPair?.first?.color ?: ArcadeNeonCyan,
                        dimAlpha = 0.50f,
                        zordAlpha = 0.60f,
                        alignmentBiasX = 0.30f,
                        alignmentBiasY = 0.56f,
                        showWatermarkChip = !ultraCompact,
                        modifier = Modifier.fillMaxSize(),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (ultraCompact) 4.dp else 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Left: P1 Fighter Spotlight over animated Zord
                        FighterSpotlightCompact(
                            focusedPair = focusedPair,
                            equippedSuits = profile.equippedSuits,
                            draftFormation = draftFormation,
                            spriteSize = spotlightSpriteSize,
                            onHoldInfo = { id -> quickInfoRangerId = id },
                            modifier = Modifier
                                .weight(0.42f)
                                .fillMaxHeight(),
                        )

                        // Right: Interactive 3×2 Tactical Grid
                        FormationTactical3x2Panel(
                            slotToRangerId = slotToRangerId,
                            equippedSuits = profile.equippedSuits,
                            selectedSlot = selectedSlot,
                            canRemove = draftFormation.size > 1,
                            compact = true,
                            onSelectSlot = { slot ->
                                selectedSlot = slot
                                slotToRangerId[slot]?.let { focusedRangerId = it }
                            },
                            onHoldSlot = { rangerId ->
                                focusedRangerId = rangerId
                                quickInfoRangerId = rangerId
                            },
                            onRemoveSlot = { removeRangerAtSlot(it) },
                            modifier = Modifier
                                .weight(0.58f)
                                .fillMaxHeight(),
                        )
                    }
                }

                // 3. Fighting-Game Character Select Grid (Internal tray scroll only — spacious bottom access)
                CharacterSelectRosterTray(
                    filteredRoster = filteredRoster,
                    draftFormation = draftFormation,
                    equippedSuits = profile.equippedSuits,
                    busyRangerIds = busyRangerIds,
                    focusedRangerId = focusedPair?.first?.id,
                    selectedSlot = selectedSlot,
                    rosterSortOption = rosterSortOption,
                    rosterFilter = rosterFilter,
                    hasChanges = hasChanges,
                    columns = 4,
                    compact = ultraCompact,
                    onSortChange = { rosterSortOption = it },
                    onFilterChange = { rosterFilter = it },
                    onResetDraft = { resetDraft() },
                    onPickRanger = { def -> assignRangerToSlot(def.id, selectedSlot) },
                    onHoldRanger = { def ->
                        focusedRangerId = def.id
                        quickInfoRangerId = def.id
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )

                // 5. Fixed Arcade Save / Activate Footer
                FormationSaveFooter(
                    editingSlotIndex = editingSlotIndex,
                    activeSlotIndex = activeSlotIndex,
                    hasChanges = hasChanges,
                    canSave = draftSquadIds.isNotEmpty(),
                    canSaveAndActivate = editingSlotIndex != activeSlotIndex && (onSaveFormationSlotWithMultiZord != null || onSaveFormationSlot != null),
                    onSave = {
                        val cleanName = draftName.trim().ifBlank { SavedFormationManager.defaultSlotName(editingSlotIndex) }
                        val activate = editingSlotIndex == activeSlotIndex
                        when {
                            onSaveFormationSlotWithMultiZord != null -> onSaveFormationSlotWithMultiZord(
                                editingSlotIndex,
                                cleanName,
                                draftSquadIds,
                                draftFormation,
                                draftZordId,
                                draftCombinedZordId,
                                activate,
                                draftMultiZordIds,
                            )
                            onSaveFormationSlot != null -> onSaveFormationSlot(
                                editingSlotIndex,
                                cleanName,
                                draftSquadIds,
                                draftFormation,
                                draftZordId,
                                draftCombinedZordId,
                                activate,
                            )
                            else -> onSaveFormation(draftSquadIds, draftFormation)
                        }
                    },
                    onSaveAndActivate = {
                        val cleanName = draftName.trim().ifBlank { SavedFormationManager.defaultSlotName(editingSlotIndex) }
                        if (onSaveFormationSlotWithMultiZord != null) {
                            onSaveFormationSlotWithMultiZord(
                                editingSlotIndex,
                                cleanName,
                                draftSquadIds,
                                draftFormation,
                                draftZordId,
                                draftCombinedZordId,
                                true,
                                draftMultiZordIds,
                            )
                        } else {
                            onSaveFormationSlot?.invoke(
                                editingSlotIndex,
                                cleanName,
                                draftSquadIds,
                                draftFormation,
                                draftZordId,
                                draftCombinedZordId,
                                true,
                            )
                        }
                    },
                )
            }
        }
    }

    // Menu Modal 1: Hold-for-More-Info Fighter Briefing
    quickInfoRangerId?.let { targetId ->
        val pair = unlockedRangers.find { it.first.id == targetId }
        if (pair != null) {
            FighterQuickInfoDialog(
                def = pair.first,
                owned = pair.second,
                suitFormId = profile.equippedSuits[pair.first.id],
                synergy = synergy,
                assignedSlot = draftFormation[pair.first.id],
                selectedTargetSlot = selectedSlot,
                onAssignToTargetSlot = { assignRangerToSlot(pair.first.id, selectedSlot) },
                onOpenFullDossier = onInspectRanger?.let { inspect -> { inspect(pair.first.id) } },
                onDismiss = { quickInfoRangerId = null },
            )
        }
    }

    // Menu Modal 2: Zord, Combined Zord & Per-Formation Multi-Zord Trio Selection
    if (showZordMenu) {
        val carrierConfigs = remember(profile.carrierConfigurations) {
            com.example.model.CarrierZordCatalog.loadAllConfigurations(profile.carrierConfigurations)
        }
        var zordConflictWarning by remember(editingSlotIndex, showZordMenu) { mutableStateOf<String?>(null) }
        val teamLabel = draftName.trim().ifBlank { currentSavedSlot.name }
        FormationZordMenuDialog(
            unlockedZords = unlockedZords,
            eligibleCombinations = eligibleCombinations,
            ownedZords = ownedZords,
            busyZordIds = busyZordIds,
            selectedZordId = draftZordId,
            selectedCombinedZordId = draftCombinedZordId,
            selectedMultiZordIds = draftMultiZordIds,
            formationSlotTitle = "Formation ${editingSlotIndex + 1} ($teamLabel)",
            activeSquadIds = draftSquadIds,
            conflictMessage = zordConflictWarning,
            onSelectZord = { id ->
                if (AuricConquerorRules.isAvailableForFormation(id, draftSquadIds)) {
                    val candidateMulti = (listOf(id) + draftMultiZordIds.filterNot { it == id }).take(3)
                    val validation = com.example.model.CarrierConflictValidator.validateTeamZordLineup(
                        teamName = teamLabel,
                        slotIndex = editingSlotIndex,
                        lineupZordIds = candidateMulti,
                        carrierConfigs = carrierConfigs,
                    )
                    if (!validation.isValid) {
                        zordConflictWarning = validation.primaryMessage
                    } else {
                        zordConflictWarning = null
                        draftZordId = id
                        draftCombinedZordId = ""
                        draftMultiZordIds = candidateMulti
                    }
                }
            },
            onSelectCombinedZord = { comboId ->
                val candidateMulti = (listOf(comboId) + draftMultiZordIds.filterNot { it == comboId }).take(3)
                val validation = com.example.model.CarrierConflictValidator.validateTeamZordLineup(
                    teamName = teamLabel,
                    slotIndex = editingSlotIndex,
                    lineupZordIds = candidateMulti,
                    carrierConfigs = carrierConfigs,
                )
                if (!validation.isValid) {
                    zordConflictWarning = validation.primaryMessage
                } else {
                    zordConflictWarning = null
                    draftCombinedZordId = comboId
                    draftMultiZordIds = candidateMulti
                }
            },
            onToggleMultiZord = { id ->
                val updated = if (id in draftMultiZordIds) {
                    (draftMultiZordIds - id).ifEmpty { listOf(id) }
                } else if (draftMultiZordIds.size < 3) {
                    draftMultiZordIds + id
                } else {
                    draftMultiZordIds.dropLast(1) + id
                }
                val validation = com.example.model.CarrierConflictValidator.validateTeamZordLineup(
                    teamName = teamLabel,
                    slotIndex = editingSlotIndex,
                    lineupZordIds = updated,
                    carrierConfigs = carrierConfigs,
                )
                if (!validation.isValid) {
                    zordConflictWarning = validation.primaryMessage
                } else {
                    zordConflictWarning = null
                    draftMultiZordIds = updated
                    updated.firstOrNull()?.let { primary ->
                        if (primary.startsWith("combo_")) {
                            draftCombinedZordId = primary
                        } else {
                            draftZordId = primary
                            draftCombinedZordId = ""
                        }
                    }
                }
            },
            onDismiss = { showZordMenu = false },
        )
    }

    // Menu Modal 3: Synergy & Equipped Signature Weapons
    if (showSynergyMenu) {
        FormationSynergyAndWeaponsDialog(
            synergy = synergy,
            draftSquadIds = draftSquadIds,
            unlockedRangers = unlockedRangers,
            equippedSuits = profile.equippedSuits,
            onDismiss = { showSynergyMenu = false },
        )
    }

    // Menu Modal 4: Preset Slot Name / Activate / Swap / Reset
    if (showSlotMenu) {
        FormationSlotOptionsDialog(
            editingSlotIndex = editingSlotIndex,
            activeSlotIndex = activeSlotIndex,
            slotHasSavedSquad = currentSavedSlot.squadIds.isNotEmpty(),
            draftName = draftName,
            hasChanges = hasChanges,
            onDraftNameChange = { draftName = it },
            onActivateSlot = onSwitchFormationSlot?.let { switcher -> { switcher(editingSlotIndex) } },
            onSwapFrontBack = { swapFrontAndBackLines() },
            onResetDraft = { resetDraft() },
            onDismiss = { showSlotMenu = false },
        )
    }
}

@Composable
private fun FormationTopPresetBar(
    savedSlots: List<SavedFormationSlot>,
    editingSlotIndex: Int,
    activeSlotIndex: Int,
    liveTeamPower: Int,
    synergy: SquadSynergySummary,
    zordDisplayName: String,
    compact: Boolean = false,
    onSelectPreset: (Int) -> Unit,
    onOpenSynergyMenu: () -> Unit,
    onOpenZordMenu: () -> Unit,
    onOpenSlotMenu: () -> Unit,
) {
    val barHeight = if (compact) 36.dp else 44.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_formations_card"),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 3 Preset Tabs
        savedSlots.forEach { slot ->
            val isEditing = slot.slotIndex == editingSlotIndex
            val isActive = slot.slotIndex == activeSlotIndex
            Surface(
                onClick = { onSelectPreset(slot.slotIndex) },
                color = if (isEditing) SteelElevated else CommandDeck,
                border = BorderStroke(
                    width = if (isEditing) 1.8.dp else 1.dp,
                    color = when {
                        isEditing -> MorphinGold
                        isActive -> SuccessGreen
                        else -> BorderSteel
                    },
                ),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = barHeight)
                    .testTag("formation_preset_slot_${slot.slotIndex}"),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "S${slot.slotIndex + 1}",
                            fontFamily = PixelifySansFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isEditing) MorphinGold else CyberCyan,
                        )
                        if (isActive) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Active",
                                tint = SuccessGreen,
                                modifier = Modifier.size(10.dp),
                            )
                        }
                    }
                    Text(
                        text = slot.name,
                        fontSize = 8.5.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Synergy & Team Power Menu Pill
        val synActive = synergy.primaryComboTier != null || synergy.activePassives.isNotEmpty()
        Surface(
            onClick = onOpenSynergyMenu,
            color = SteelSurface,
            border = BorderStroke(1.2.dp, if (synActive) MorphinGold else BorderSteel),
            shape = ArcadePixelShapeSmall,
            modifier = Modifier
                .heightIn(min = barHeight)
                .testTag("formation_synergy_panel"),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(11.dp))
                    Text(
                        text = "$liveTeamPower",
                        fontFamily = PixelifySansFamily,
                        fontSize = 9.5.sp,
                        color = MorphinGold,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = if (synActive) DragonEmerald else TextSecondary,
                        modifier = Modifier.size(9.dp),
                    )
                    Text(
                        text = synergy.primaryComboTier?.badgeLabel ?: "SYNERGY",
                        fontSize = 8.sp,
                        color = if (synActive) DragonEmerald else TextSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }
            }
        }

        // Zord Selector Menu Pill
        Surface(
            onClick = onOpenZordMenu,
            color = CommandDeck,
            border = BorderStroke(1.2.dp, CyberCyan.copy(alpha = 0.8f)),
            shape = ArcadePixelShapeSmall,
            modifier = Modifier
                .heightIn(min = barHeight)
                .testTag("formation_open_zord_menu"),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "ZORD",
                    fontFamily = PixelifySansFamily,
                    fontSize = 8.5.sp,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = zordDisplayName.substringBefore(" "),
                    fontSize = 8.5.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
            }
        }

        // Slot Rename / Options Gear Pill
        Surface(
            onClick = onOpenSlotMenu,
            color = SteelSurface,
            border = BorderStroke(1.dp, BorderSteel),
            shape = ArcadePixelShapeSmall,
            modifier = Modifier
                .size(barHeight)
                .testTag("formation_open_slot_menu"),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = "Slot options and rename",
                    tint = MorphinGold,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FighterSpotlightCompact(
    focusedPair: Pair<RangerDef, OwnedRanger>?,
    equippedSuits: Map<String, String>,
    draftFormation: Map<String, Int>,
    onHoldInfo: (String) -> Unit,
    spriteSize: Dp = 112.dp,
    modifier: Modifier = Modifier,
) {
    if (focusedPair == null) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("NO RANGERS", color = TextSecondary, fontFamily = PixelifySansFamily, fontSize = 11.sp)
        }
        return
    }
    val (def, owned) = focusedPair
    val suitId = equippedSuits[def.id]
    val suitDef = remember(suitId) { BattlePassCatalog.getSuitForm(suitId) }
    val slotIdx = draftFormation[def.id]

    Box(
        modifier = modifier
            .clip(ArcadePixelShapeSmall)
            .combinedClickable(
                onClick = {},
                onLongClick = { onHoldInfo(def.id) },
            )
            .padding(top = if (spriteSize < 90.dp) 4.dp else 14.dp, bottom = 2.dp),
    ) {
        // Live animated Option B Ranger sprite standing center stage
        Hd2dRangerSpritePreview(
            rangerId = def.id,
            rangerName = def.name,
            fallbackDef = def,
            suitFormId = suitId,
            animCategory = RangerAnimCategory.IDLE,
            interactiveTapFlourish = true,
            showPedestal = true,
            modifier = Modifier
                .size(spriteSize)
                .align(Alignment.Center),
        )

        // Bottom Spotlight Nameplate + Archetype + Slot + Inline STATS button
        // (Relocated from TopEnd so it never overlaps the equipped Zord's head in the backdrop)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.92f)),
                    ),
                )
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = def.name.uppercase(),
                fontFamily = PixelifySansFamily,
                fontSize = 8.5.sp,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ArcadePixelBadge(
                    text = "LV.${owned.level} ${owned.stars}★",
                    accent = MorphinGold,
                    fontSize = 7.5.sp,
                )
                if (slotIdx != null) {
                    ArcadePixelBadge(
                        text = TacticalGridEngine.slotShortCode(slotIdx),
                        accent = SuccessGreen,
                        fontSize = 7.5.sp,
                    )
                }
                Surface(
                    onClick = { onHoldInfo(def.id) },
                    color = ObsidianVoid.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.85f)),
                    shape = ArcadePixelShapeSmall,
                    modifier = Modifier.testTag("formation_hold_info_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = "Hold Ranger for stats", tint = CyberCyan, modifier = Modifier.size(9.dp))
                        Text("STATS", fontFamily = PixelifySansFamily, fontSize = 7.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                ArchetypeBadgeRow(profile = def.archetypeProfile, compact = true)
                if (suitDef != null) {
                    ArcadePixelBadge(text = "SUIT", accent = CyberCyan, fontSize = 7.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FighterSpotlightStage(
    focusedPair: Pair<RangerDef, OwnedRanger>?,
    equippedSuits: Map<String, String>,
    draftFormation: Map<String, Int>,
    activeZordId: String,
    activeCombinedZordId: String,
    ownedZords: List<OwnedZord>,
    onHoldInfo: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val def = focusedPair?.first
    ArcadePixelPanel(
        borderColor = def?.color?.copy(alpha = 0.85f) ?: ArcadeNeonCyan,
        backgroundColor = ObsidianVoid,
        showCornerRivets = true,
        modifier = modifier.testTag("formation_showcase_arena"),
    ) {
        EquippedZordBackdropAnimation(
            activeZordId = activeZordId,
            activeCombinedZordId = activeCombinedZordId,
            ownedZords = ownedZords,
            spotlightColor = def?.color ?: ArcadeNeonCyan,
            dimAlpha = 0.48f,
            zordAlpha = 0.62f,
            alignmentBiasX = 0.50f,
            alignmentBiasY = 0.56f,
            showWatermarkChip = true,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
        ) {
            FighterSpotlightCompact(
                focusedPair = focusedPair,
                equippedSuits = equippedSuits,
                draftFormation = draftFormation,
                onHoldInfo = onHoldInfo,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun FormationTactical3x2Panel(
    slotToRangerId: Map<Int, String>,
    equippedSuits: Map<String, String>,
    selectedSlot: Int,
    canRemove: Boolean,
    compact: Boolean,
    onSelectSlot: (Int) -> Unit,
    onHoldSlot: (String) -> Unit,
    onRemoveSlot: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp),
    ) {
        // Line headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = "BACKLINE",
                    fontFamily = PixelifySansFamily,
                    fontSize = 8.5.sp,
                    color = CyberCyan,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = MorphinGold, modifier = Modifier.size(10.dp))
                Spacer(Modifier.width(2.dp))
                Text(
                    text = "FRONTLINE",
                    fontFamily = PixelifySansFamily,
                    fontSize = 8.5.sp,
                    color = MorphinGold,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        // 3 rows: Top (B1=3, F1=0), Mid (B2=4, F2=1), Bot (B3=5, F3=2)
        val rows = listOf(3 to 0, 4 to 1, 5 to 2)
        rows.forEach { (backSlot, frontSlot) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (compact) Modifier.weight(1f) else Modifier.height(54.dp)),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FormationSlotTile(
                    slotIndex = backSlot,
                    occupantId = slotToRangerId[backSlot],
                    equippedSuits = equippedSuits,
                    isSelected = selectedSlot == backSlot,
                    canRemove = canRemove,
                    onSelect = { onSelectSlot(backSlot) },
                    onHold = { slotToRangerId[backSlot]?.let(onHoldSlot) },
                    onRemove = { onRemoveSlot(backSlot) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                FormationSlotTile(
                    slotIndex = frontSlot,
                    occupantId = slotToRangerId[frontSlot],
                    equippedSuits = equippedSuits,
                    isSelected = selectedSlot == frontSlot,
                    canRemove = canRemove,
                    onSelect = { onSelectSlot(frontSlot) },
                    onHold = { slotToRangerId[frontSlot]?.let(onHoldSlot) },
                    onRemove = { onRemoveSlot(frontSlot) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FormationSlotTile(
    slotIndex: Int,
    occupantId: String?,
    equippedSuits: Map<String, String>,
    isSelected: Boolean,
    canRemove: Boolean,
    onSelect: () -> Unit,
    onHold: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rangerDef = remember(occupantId) { occupantId?.let { GameCatalog.getRanger(it) } }
    val isFront = TacticalGridEngine.isFrontSlot(slotIndex)
    val accentColor = if (isFront) MorphinGold else CyberCyan
    val borderColor = when {
        isSelected -> MorphinGold
        rangerDef != null -> rangerDef.color.copy(alpha = 0.85f)
        else -> BorderSteel.copy(alpha = 0.8f)
    }

    Box(
        modifier = modifier
            .clip(ArcadePixelShapeSmall)
            .background(
                if (isSelected) SteelElevated.copy(alpha = 0.94f) else ObsidianVoid.copy(alpha = 0.84f),
                ArcadePixelShapeSmall,
            )
            .arcadePixelFrame(
                borderColor = borderColor,
                backgroundColor = Color.Transparent,
                showCornerRivets = false,
            )
            .testTag("formation_slot_$slotIndex")
            .combinedClickable(
                onClick = onSelect,
                onLongClick = onHold,
            )
            .padding(horizontal = 5.dp, vertical = 3.dp),
    ) {
        if (rangerDef != null) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                RangerPortraitThumbnail(
                    rangerId = rangerDef.id,
                    rangerName = rangerDef.name,
                    accentColor = rangerDef.color,
                    size = 34.dp,
                    suitFormId = equippedSuits[rangerDef.id],
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = TacticalGridEngine.slotShortCode(slotIndex),
                        fontFamily = PixelifySansFamily,
                        fontSize = 8.5.sp,
                        color = if (isSelected) MorphinGold else accentColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        text = rangerDef.name,
                        fontSize = 9.5.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (canRemove) {
                    Surface(
                        onClick = onRemove,
                        color = ObsidianVoid.copy(alpha = 0.85f),
                        shape = ArcadePixelShapeSmall,
                        modifier = Modifier
                            .size(22.dp)
                            .testTag("formation_clear_slot_$slotIndex"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Remove ${rangerDef.name}",
                                tint = TextSecondary,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = if (isSelected) "${TacticalGridEngine.slotShortCode(slotIndex)} • PICK" else TacticalGridEngine.slotShortCode(slotIndex),
                    fontFamily = PixelifySansFamily,
                    fontSize = 9.5.sp,
                    color = if (isSelected) MorphinGold else accentColor.copy(alpha = 0.72f),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CharacterSelectRosterTray(
    filteredRoster: List<Pair<RangerDef, OwnedRanger>>,
    draftFormation: Map<String, Int>,
    equippedSuits: Map<String, String>,
    busyRangerIds: Set<String>,
    focusedRangerId: String?,
    selectedSlot: Int,
    rosterSortOption: RosterSortOption,
    rosterFilter: FormationRosterFilter,
    hasChanges: Boolean,
    columns: Int,
    compact: Boolean = false,
    onSortChange: (RosterSortOption) -> Unit,
    onFilterChange: (FormationRosterFilter) -> Unit,
    onResetDraft: () -> Unit,
    onPickRanger: (RangerDef) -> Unit,
    onHoldRanger: (RangerDef) -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    ArcadePixelPanel(
        borderColor = BorderSteel,
        backgroundColor = ArcadePanelDeep,
        showCornerRivets = true,
        modifier = modifier.testTag("formation_character_select_tray"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (compact) 4.dp else 6.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp),
        ) {
            // Menu Option Bar: Unified Sort & Filter Dropdown + Target Slot Prompt
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        Surface(
                            onClick = { sortMenuExpanded = true },
                            color = CommandDeck,
                            border = BorderStroke(
                                1.dp,
                                if (rosterFilter != FormationRosterFilter.ALL) ArcadeNeonCyan else MorphinGold,
                            ),
                            shape = ArcadePixelShapeSmall,
                            modifier = Modifier.testTag("formation_sort_dropdown"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Sort,
                                    contentDescription = "Sort and filter fighters",
                                    tint = MorphinGold,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "Sort: ${rosterSortOption.label}",
                                    fontFamily = PixelifySansFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                )
                                if (rosterFilter != FormationRosterFilter.ALL) {
                                    Text(
                                        text = "• ${rosterFilter.label}",
                                        fontFamily = PixelifySansFamily,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ArcadeNeonCyan,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = null,
                                    tint = MorphinGold,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false },
                            containerColor = SteelElevated,
                            modifier = Modifier.widthIn(min = 200.dp),
                        ) {
                            Text(
                                text = "SORT BY",
                                style = MaterialTheme.typography.labelSmall,
                                color = MorphinGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                            RosterSortOption.entries.forEach { opt ->
                                val selected = rosterSortOption == opt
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
                                        onSortChange(opt)
                                        sortMenuExpanded = false
                                    },
                                    modifier = Modifier.testTag("formation_sort_${opt.name.lowercase()}"),
                                )
                            }

                            Text(
                                text = "FILTER BY",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                            FormationRosterFilter.entries.forEach { f ->
                                val selected = rosterFilter == f
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = f.label,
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
                                        onFilterChange(f)
                                        sortMenuExpanded = false
                                    },
                                    modifier = Modifier.testTag("formation_filter_${f.name.lowercase()}"),
                                )
                            }
                        }
                    }

                    if (hasChanges) {
                        Surface(
                            onClick = onResetDraft,
                            color = CommandDeck,
                            border = BorderStroke(1.dp, RangerCrimson),
                            shape = ArcadePixelShapeSmall,
                        ) {
                            Text(
                                text = "RESET",
                                fontFamily = PixelifySansFamily,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = RangerCrimson,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
                ArcadePixelBadge(
                    text = "SET ${TacticalGridEngine.slotShortCode(selectedSlot)} • HOLD: STATS",
                    accent = ArcadeNeonCyan,
                    fontSize = 7.5.sp,
                )
            }

            // Fighting-Game Character Select Portrait Matrix (Internal scroll ONLY)
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 2.dp, end = 2.dp, top = 2.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                gridItems(filteredRoster, key = { it.first.id }) { (def, owned) ->
                    val assignedSlot = draftFormation[def.id]
                    val isSelectedSlotOwner = assignedSlot == selectedSlot
                    val isFocused = focusedRangerId == def.id
                    val onExpedition = def.id in busyRangerIds
                    val borderColor = when {
                        isSelectedSlotOwner -> MorphinGold
                        isFocused -> ArcadeNeonCyan
                        assignedSlot != null -> SuccessGreen.copy(alpha = 0.85f)
                        else -> def.color.copy(alpha = 0.55f)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (compact) 52.dp else 72.dp)
                            .clip(ArcadePixelShapeSmall)
                            .background(
                                if (isFocused || isSelectedSlotOwner) SteelElevated else SteelSurface,
                                ArcadePixelShapeSmall,
                            )
                            .arcadePixelFrame(
                                borderColor = borderColor,
                                backgroundColor = Color.Transparent,
                                showCornerRivets = isFocused || isSelectedSlotOwner,
                            )
                            .testTag("formation_pick_${def.id}")
                            .combinedClickable(
                                onClick = { onPickRanger(def) },
                                onLongClick = { onHoldRanger(def) },
                            )
                            .padding(3.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center,
                            ) {
                                Hd2dRangerHelmetArtwork(
                                    rangerId = def.id,
                                    rangerName = def.name,
                                    fallbackDef = def,
                                    locked = false,
                                    animated = false,
                                    compact = true,
                                    suitFormId = equippedSuits[def.id],
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(ArcadePixelShapeSmall),
                                )
                                // Top-left: Squad Slot or Level
                                Surface(
                                    color = if (assignedSlot != null) SuccessGreen else ObsidianVoid.copy(alpha = 0.86f),
                                    shape = RoundedCornerShape(3.dp),
                                    modifier = Modifier.align(Alignment.TopStart),
                                ) {
                                    Text(
                                        text = assignedSlot?.let { TacticalGridEngine.slotShortCode(it) } ?: "L${owned.level}",
                                        fontSize = 7.5.sp,
                                        color = if (assignedSlot != null) ObsidianVoid else MorphinGold,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                                    )
                                }
                                // Top-right: EXP or P1 focus marker
                                if (onExpedition || isFocused) {
                                    Surface(
                                        color = if (onExpedition) CyberCyan else MorphinGold,
                                        shape = RoundedCornerShape(3.dp),
                                        modifier = Modifier.align(Alignment.TopEnd),
                                    ) {
                                        Text(
                                            text = if (onExpedition) "EXP" else "P1",
                                            fontSize = 7.sp,
                                            color = ObsidianVoid,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = def.name,
                                fontSize = 8.5.sp,
                                color = if (isFocused || isSelectedSlotOwner) MorphinGold else TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormationSaveFooter(
    editingSlotIndex: Int,
    activeSlotIndex: Int,
    hasChanges: Boolean,
    canSave: Boolean,
    canSaveAndActivate: Boolean,
    onSave: () -> Unit,
    onSaveAndActivate: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onSave,
            enabled = canSave,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (hasChanges) RangerCrimson else DragonEmerald,
                contentColor = if (hasChanges) TextPrimary else ObsidianVoid,
            ),
            shape = ArcadePixelShapeSmall,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("save_formation_button"),
        ) {
            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = if (hasChanges) {
                    "SAVE SLOT ${editingSlotIndex + 1}"
                } else {
                    "SLOT ${editingSlotIndex + 1} SYNCED"
                },
                fontFamily = PixelifySansFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }

        if (canSaveAndActivate) {
            Button(
                onClick = onSaveAndActivate,
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MorphinGold,
                    contentColor = ObsidianVoid,
                ),
                shape = ArcadePixelShapeSmall,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("save_and_activate_slot_$editingSlotIndex"),
            ) {
                Text(
                    text = "SAVE & ACTIVATE",
                    fontFamily = PixelifySansFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
    }
}
