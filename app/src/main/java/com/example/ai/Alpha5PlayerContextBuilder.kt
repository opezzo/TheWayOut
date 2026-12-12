package com.example.ai

import com.example.model.BattlePassCatalog
import com.example.model.BattleTowerCatalog
import com.example.model.BattleTowerId
import com.example.model.ExpeditionEngine
import com.example.model.ExpeditionPassCatalog
import com.example.model.GameCatalog
import com.example.model.MasterId
import com.example.model.ProfileCatalog
import com.example.model.TacticalGridEngine
import com.example.model.TerraVentureCatalog
import com.example.model.ZordCombinationCatalog
import com.example.model.ZordModeChangeCatalog
import com.example.viewmodel.GameDashboardData

/**
 * Pure read-only live player state snapshot builder for Alpha 5.
 * Never mutates player state; clearly labels OWNED / LOCKED / EQUIPPED / ACTIVE / UNCLAIMED states.
 */
object Alpha5PlayerContextBuilder {

    fun buildPlayerSnapshot(
        data: GameDashboardData,
        selectedTowerId: BattleTowerId,
        selectedModifiers: List<String>,
    ): String {
        val profile = data.profile
        val stats = ProfileCatalog.computeStats(profile, data.rangers, data.zords)

        val ownedRangers = data.rangers.filter { it.unlocked }
        val lockedRangerCount = (GameCatalog.rangers.size - ownedRangers.size).coerceAtLeast(0)

        val squadLines = profile.squadIds.mapNotNull { id ->
            val def = GameCatalog.getRanger(id) ?: return@mapNotNull null
            val owned = data.rangers.find { it.rangerId == id }
            val slot = profile.squadFormation[id] ?: 0
            val row = if (TacticalGridEngine.isFrontSlot(slot)) "Front" else "Back"
            val suitId = profile.equippedSuits[id]
            val suitTag = if (!suitId.isNullOrBlank()) ", Suit=$suitId" else ""
            val weaponId = profile.equippedMachineWeapons[id]
            val weaponTag = if (!weaponId.isNullOrBlank()) ", MachineWpn=$weaponId" else ""
            "${def.name} [OWNED/EQUIPPED, ${def.season.badgeCode}, ${def.gemColor.label}, ${def.role}, $row slot $slot, Lv.${owned?.level ?: 1}, ${owned?.stars ?: 1}★, Wpn+${owned?.weaponRank ?: 1}$suitTag$weaponTag]"
        }

        val benchOwnedNames = ownedRangers
            .filter { it.rangerId !in profile.squadIds }
            .sortedByDescending { it.level }
            .take(8)
            .mapNotNull { owned ->
                GameCatalog.getRanger(owned.rangerId)?.let { "${it.name} (Lv.${owned.level})" }
            }

        val unlockedZords = data.zords.filter { it.unlocked }
        val unlockedZordNames = unlockedZords.mapNotNull { oz ->
            GameCatalog.getZord(oz.zordId)?.let { "${it.name} (Lv.${oz.level})" }
        }
        val activeZordName = GameCatalog.getZord(profile.activeZordId)?.name ?: "None"
        val activeCombinedName = profile.activeCombinedZordId
            .takeIf { it.isNotBlank() }
            ?.let { id -> ZordCombinationCatalog.allCombinations.find { it.id == id }?.name ?: id }
            ?: "None"
        val ownedModeChangeZords = ZordModeChangeCatalog.allSpecs
            .filter { spec -> unlockedZords.any { it.zordId == spec.zordId } }
            .mapNotNull { spec -> GameCatalog.getZord(spec.zordId)?.name }

        val activeMaster = MasterId.fromIdOrNull(profile.activeMasterId)
        val masterSummary = if (activeMaster != null) {
            val masterLv = TerraVentureCatalog.effectiveMasterLevel(activeMaster, profile)
            val focusNodeId = profile.activeMasterFocusNodes[activeMaster.id].orEmpty().ifBlank { "None selected" }
            "COMMITTED to ${activeMaster.masterName} (Lv.$masterLv, Active Focus Node: $focusNodeId)"
        } else {
            "NO ACTIVE MASTER COMMITMENT (available in Terra Venture tab)"
        }

        val activePassTrack = BattlePassCatalog.activeSeasonPassTrack(profile)
        val passSnapshot = BattlePassCatalog.computeProgressSnapshot(profile, activePassTrack)
        val passClaimable = BattlePassCatalog.countClaimableRewards(profile, data.rangers, data.zords)

        val expActive = ExpeditionEngine.activeDeployments(profile).size
        val expPass = ExpeditionPassCatalog.computeSnapshot(profile)

        val stdSnap = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.STANDARD)
        val advSnap = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.ADVANCED)
        val expTowerSnap = BattleTowerCatalog.snapshotFor(profile, BattleTowerId.EXPERT_LORD_ZEDD)
        val focusedTowerSnap = BattleTowerCatalog.snapshotFor(profile, selectedTowerId)
        val modsText = selectedModifiers
            .mapNotNull { BattleTowerCatalog.modifierById(it)?.name }
            .joinToString(", ")
            .ifBlank { "None" }

        return buildString {
            appendLine("[LIVE PLAYER STATE — READ ONLY]")
            appendLine("Commander: ${profile.callsign.ifBlank { "Commander" }} | Level ${profile.level} | Squad Power: ${stats.squadPower} | Battles Won: ${stats.battlesWon}")
            appendLine("Currencies: Credits=${profile.powerCoins}, Crystals=${profile.morphinCrystals}, Keys=${profile.supplyKeys}, UpgradeCores=${profile.upgradeCores}, ZordAlloys=${profile.zordAlloys}, GridCreds=${profile.gridCreds}, SpecOpsCrystals=${profile.specOpsCrystals}, ExpeditionGems=${profile.expeditionGems}")
            appendLine("Zord Materials: X=${profile.zordMaterials["x"] ?: 0}, Y=${profile.zordMaterials["y"] ?: 0}, Z=${profile.zordMaterials["z"] ?: 0}")
            appendLine("Roster Status: ${ownedRangers.size} OWNED / ${GameCatalog.rangers.size} Total ($lockedRangerCount LOCKED)")
            appendLine("Active Squad (${squadLines.size}/6): ${if (squadLines.isEmpty()) "None equipped" else squadLines.joinToString("; ")}")
            if (benchOwnedNames.isNotEmpty()) {
                appendLine("Top Owned Bench Rangers: ${benchOwnedNames.joinToString(", ")}")
            }
            appendLine("Active Zord: $activeZordName | Active Combined Zord: $activeCombinedName | Owned Zords (${unlockedZords.size}/${GameCatalog.zords.size}): ${unlockedZordNames.take(8).joinToString(", ").ifBlank { "None" }}")
            if (ownedModeChangeZords.isNotEmpty()) {
                appendLine("Owned Mode-Change Zords: ${ownedModeChangeZords.joinToString(", ")}")
            }
            appendLine("Terra Venture Master: $masterSummary | Completed Masters: ${profile.completedMasterIds.size}")
            appendLine("Season Pass: ${activePassTrack.shortLabel} Rank ${passSnapshot.baseRank}/${BattlePassCatalog.MAX_BASE_RANK} (Prestige +${passSnapshot.prestigeRanks}, Claimable Rewards: $passClaimable)")
            appendLine("Expeditions: $expActive Active Deployments | Expedition Pass Lv.${expPass.currentLevel} (Claimable: ${expPass.totalClaimableCount})")
            appendLine("Battle Towers: Standard F${stdSnap.highestFloor}/${BattleTowerId.STANDARD.maxFloor}, Advanced F${advSnap.highestFloor}/${BattleTowerId.ADVANCED.maxFloor}, Expert F${expTowerSnap.highestFloor}/${BattleTowerId.EXPERT_LORD_ZEDD.maxFloor}")
            appendLine("Selected Tower Context: ${selectedTowerId.title}, Current Floor ${focusedTowerSnap.currentFloor}/${selectedTowerId.maxFloor}, Selected Modifiers: $modsText")
            appendLine("Campaign & Gear: Campaign Stars=${stats.campaignStars}, Earth Prime Acts Cleared=${stats.completedEarthPrimeActsCount}/2, Machine Moon Bosses=${stats.machineBossesCleared}, Unlocked Suits=${profile.unlockedSuitIds.size}, Unlocked Machine Weapons=${profile.unlockedMachineWeaponIds.size}")
        }
    }

    fun buildGroundedPrompt(
        question: String,
        data: GameDashboardData,
        selectedTowerId: BattleTowerId,
        selectedModifiers: List<String>,
    ): String {
        val modules = Alpha5KnowledgeBase.buildModulesForQuestion(question)
        val playerSnapshot = buildPlayerSnapshot(data, selectedTowerId, selectedModifiers)
        return buildString {
            appendLine(playerSnapshot)
            appendLine()
            modules.forEach { mod ->
                appendLine(mod.content)
            }
            appendLine("Commander Question: ${question.trim()}")
        }
    }
}
