package com.example.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Represents one of up to 3 independently saved Ranger Formations.
 * Stores assigned Rangers, equipped Signature Weapons, associated Zord/Combined Zord,
 * 3x2 grid formation arrangement, and calculated Team Power.
 */
@Serializable
data class SavedFormationSlot(
    val slotIndex: Int = 0,
    val name: String = "Squad Alpha",
    val squadIds: List<String> = emptyList(),
    val squadFormation: Map<String, Int> = emptyMap(),
    val activeZordId: String = "zord_dino_megazord",
    val activeCombinedZordId: String = "",
    val multiZordIds: List<String> = emptyList(),
    val equippedWeapons: Map<String, String> = emptyMap(),
    val cachedTeamPower: Int = 0,
)

object SavedFormationManager {
    const val MAX_FORMATIONS: Int = 3

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun defaultSlotName(slotIndex: Int): String = when (slotIndex) {
        0 -> "Squad Alpha"
        1 -> "Squad Beta"
        else -> "Squad Omega"
    }

    /**
     * Resolves the effective Multi-Zord trio (up to 3 distinct Zord/Combined IDs) for a formation slot,
     * falling back cleanly to the slot's primary Zord when no explicit trio has been saved yet.
     */
    fun resolveEffectiveMultiZordIds(
        slot: SavedFormationSlot,
        ownedZords: List<OwnedZord> = emptyList(),
    ): List<String> {
        val raw = slot.multiZordIds
            .filter { it.isNotBlank() }
            .distinct()
            .filter { id ->
                val isBase = GameCatalog.getZord(id) != null
                val isCombo = ZordCombinationCatalog.getCombination(id) != null
                val ownedOk = if (ownedZords.isEmpty()) {
                    isBase || isCombo
                } else {
                    val baseUnlocked = ownedZords.any { it.zordId == id && it.unlocked }
                    val combo = ZordCombinationCatalog.getCombination(id)
                    val comboUnlocked = combo != null && ZordCombinationCatalog.isCombinationEligible(combo, ownedZords)
                    baseUnlocked || comboUnlocked
                }
                val formationOk = if (isBase && slot.squadIds.isNotEmpty()) {
                    AuricConquerorRules.isAvailableForFormation(id, slot.squadIds)
                } else {
                    true
                }
                ownedOk && formationOk
            }
            .take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)

        if (raw.isNotEmpty()) return raw

        val fallbackPrimary = slot.activeCombinedZordId.takeIf { it.isNotBlank() }
            ?: slot.activeZordId.takeIf { it.isNotBlank() }
            ?: "zord_dino_megazord"
        return listOf(fallbackPrimary)
    }

    /**
     * Loads all 3 formation slots from [PlayerProfile.savedFormations].
     * Slot 0 automatically mirrors the player's existing active squad & multi-Zord trio if not
     * explicitly saved yet, preserving 100% of existing player setups without resetting anything.
     */
    fun loadAllSlots(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
    ): List<SavedFormationSlot> {
        return (0 until MAX_FORMATIONS).map { idx ->
            val raw = profile.savedFormations[idx.toString()]
            val parsed = raw?.let { decode(it) }
            val slot = when {
                parsed != null -> parsed.copy(slotIndex = idx)
                idx == 0 -> buildFromActiveProfile(profile, ownedRangers, ownedZords, slotIndex = 0)
                else -> {
                    val defaultPrimary = profile.activeZordId.ifBlank { "zord_dino_megazord" }
                    SavedFormationSlot(
                        slotIndex = idx,
                        name = defaultSlotName(idx),
                        squadIds = emptyList(),
                        squadFormation = emptyMap(),
                        activeZordId = defaultPrimary,
                        activeCombinedZordId = "",
                        multiZordIds = listOf(defaultPrimary),
                        equippedWeapons = emptyMap(),
                        cachedTeamPower = 0,
                    )
                }
            }
            recomputeSlotTelemetry(slot, ownedRangers, ownedZords)
        }
    }

    fun buildFromActiveProfile(
        profile: PlayerProfile,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
        slotIndex: Int = profile.activeFormationSlot.toInt().coerceIn(0, MAX_FORMATIONS - 1),
        name: String = defaultSlotName(slotIndex),
    ): SavedFormationSlot {
        val cleanSquad = profile.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
        val normalizedFormation = TacticalGridEngine.normalizeFormation(cleanSquad, profile.squadFormation)
        val weapons = cleanSquad.associateWith { rangerId ->
            SignatureWeaponCatalog.weaponFor(rangerId).id
        }
        val primaryZord = profile.activeZordId.ifBlank { "zord_dino_megazord" }
        val activeTrio = profile.multiZordIds
            .filter { it.isNotBlank() }
            .distinct()
            .take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
            .ifEmpty { listOf(profile.activeCombinedZordId.ifBlank { primaryZord }) }
        val base = SavedFormationSlot(
            slotIndex = slotIndex.coerceIn(0, MAX_FORMATIONS - 1),
            name = name.ifBlank { defaultSlotName(slotIndex) },
            squadIds = cleanSquad,
            squadFormation = normalizedFormation,
            activeZordId = primaryZord,
            activeCombinedZordId = profile.activeCombinedZordId,
            multiZordIds = activeTrio,
            equippedWeapons = weapons,
            cachedTeamPower = 0,
        )
        return recomputeSlotTelemetry(base, ownedRangers, ownedZords)
    }

    /**
     * Dynamically refreshes equipped weapon IDs, per-formation Multi-Zord trio, and live cumulative
     * Team Power (Rangers + active Zord) without mutating any other formation slot.
     */
    fun recomputeSlotTelemetry(
        slot: SavedFormationSlot,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
    ): SavedFormationSlot {
        val distinctIds = slot.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
        val normalizedFormation = if (distinctIds.isEmpty()) {
            emptyMap()
        } else {
            TacticalGridEngine.normalizeFormation(distinctIds, slot.squadFormation)
        }
        val weapons = distinctIds.associateWith { id ->
            slot.equippedWeapons[id] ?: SignatureWeaponCatalog.weaponFor(id).id
        }
        val sanitizedZordId = AuricConquerorRules.sanitizeActiveZordForFormation(
            requestedZordId = slot.activeZordId,
            activeSquadIds = distinctIds,
            ownedZords = ownedZords,
        )
        val sanitizedMultiZords = resolveEffectiveMultiZordIds(
            slot = slot.copy(
                squadIds = distinctIds,
                activeZordId = sanitizedZordId,
            ),
            ownedZords = ownedZords,
        )
        val teamPower = computeTeamPower(
            squadIds = distinctIds,
            activeZordId = sanitizedZordId,
            activeCombinedZordId = slot.activeCombinedZordId,
            ownedRangers = ownedRangers,
            ownedZords = ownedZords,
        )
        return slot.copy(
            squadIds = distinctIds,
            squadFormation = normalizedFormation,
            activeZordId = sanitizedZordId,
            multiZordIds = sanitizedMultiZords,
            equippedWeapons = weapons,
            cachedTeamPower = teamPower,
        )
    }

    fun computeTeamPower(
        squadIds: List<String>,
        activeZordId: String,
        activeCombinedZordId: String,
        ownedRangers: List<OwnedRanger>,
        ownedZords: List<OwnedZord>,
    ): Int {
        val rangerPower = squadIds.distinct().sumOf { id ->
            val def = GameCatalog.getRanger(id) ?: return@sumOf 0
            val owned = ownedRangers.find { it.rangerId == id }
            GameCatalog.computeRangerPower(def, owned)
        }
        val zordPower = if (activeCombinedZordId.isNotBlank()) {
            val combo = ZordCombinationCatalog.getCombination(activeCombinedZordId)
            if (combo != null && ZordCombinationCatalog.isCombinationEligible(combo, ownedZords)) {
                ZordCombinationCatalog.buildCombinedStats(combo, ownedZords, squadIds).second.power
            } else {
                0
            }
        } else {
            val zDef = GameCatalog.getZord(activeZordId)
            val ownedZord = ownedZords.find { it.zordId == activeZordId && it.unlocked }
            val formationEligible = AuricConquerorRules.isAvailableForFormation(activeZordId, squadIds)
            if (zDef != null && ownedZord != null && formationEligible) {
                val passive = ZordSynergyCatalog.evaluatePassive(zDef, squadIds)
                ZordSynergyCatalog.computeStats(zDef, ownedZord, passive).power
            } else {
                0
            }
        }
        return rangerPower + zordPower
    }

    /**
     * Saves [updatedSlot] strictly into its own index in [existingMap], ensuring editing one
     * formation never overwrites any other formation slot.
     */
    fun upsertSlot(
        existingMap: Map<String, String>,
        updatedSlot: SavedFormationSlot,
    ): Map<String, String> {
        val clampedIndex = updatedSlot.slotIndex.coerceIn(0, MAX_FORMATIONS - 1)
        val cleanSquad = updatedSlot.squadIds.distinct().take(TacticalGridEngine.MAX_SQUAD_SIZE)
        val cleanMultiZords = updatedSlot.multiZordIds
            .filter { it.isNotBlank() }
            .distinct()
            .take(ZordDeploymentPolicy.MAX_MULTI_ZORD_SLOTS)
            .ifEmpty {
                listOf(updatedSlot.activeCombinedZordId.ifBlank { updatedSlot.activeZordId.ifBlank { "zord_dino_megazord" } })
            }
        val sanitized = updatedSlot.copy(
            slotIndex = clampedIndex,
            name = updatedSlot.name.trim().ifBlank { defaultSlotName(clampedIndex) }.take(24),
            squadIds = cleanSquad,
            squadFormation = if (cleanSquad.isEmpty()) emptyMap() else TacticalGridEngine.normalizeFormation(cleanSquad, updatedSlot.squadFormation),
            multiZordIds = cleanMultiZords,
            equippedWeapons = cleanSquad.associateWith { id ->
                updatedSlot.equippedWeapons[id] ?: SignatureWeaponCatalog.weaponFor(id).id
            },
        )
        return existingMap.toMutableMap().apply {
            this[clampedIndex.toString()] = encode(sanitized)
        }
    }

    fun encode(slot: SavedFormationSlot): String = json.encodeToString(slot)

    fun decode(raw: String): SavedFormationSlot? = runCatching {
        json.decodeFromString<SavedFormationSlot>(raw)
    }.getOrNull()
}
