package com.example.model

/**
 * Sorting, filtering, display-density, and team-grouping state for the enhanced Ranger Roster.
 * Purely view-layer organization: switching any option never mutates ownership or progression.
 */
enum class RosterSortOption(val label: String) {
    POWER("Power"),
    LEVEL("Level"),
    RANK("Rank"),
    ARCHETYPE("Archetype"),
    COLOR("Color"),
    SEASON("Series"),
    NAME("Name"),
}

enum class RosterSortDirection(val label: String) {
    DESCENDING("Desc"),
    ASCENDING("Asc"),
}

enum class RosterOwnershipFilter(val label: String) {
    ALL("All"),
    OWNED("Owned"),
    LOCKED("Locked"),
    IN_SQUAD("In Squad"),
}

enum class RosterDisplayDensity(val label: String, val phoneColumns: Int, val tabletColumns: Int) {
    COMPACT("Compact", 3, 5),
    STANDARD("Standard", 2, 3),
    DETAILED("Detailed", 1, 2),
}

data class RosterFilterState(
    val searchQuery: String = "",
    val sortOption: RosterSortOption = RosterSortOption.POWER,
    val sortDirection: RosterSortDirection = RosterSortDirection.DESCENDING,
    val ownershipFilter: RosterOwnershipFilter = RosterOwnershipFilter.ALL,
    val archetypeFilter: CombatArchetype? = null,
    val seasonFilter: RangerSeason? = null,
    val colorFilter: GemColor? = null,
    val displayDensity: RosterDisplayDensity = RosterDisplayDensity.STANDARD,
    val groupBySeason: Boolean = false,
)

data class RosterDisplayEntry(
    val def: RangerDef,
    val owned: OwnedRanger?,
    val isUnlocked: Boolean,
    val inSquad: Boolean,
    val power: Int,
    val level: Int,
    val starRank: Int,
    val prestigeLevel: Int = 0,
    val primaryArchetype: CombatArchetype,
    val color: GemColor,
)

data class RosterSeasonGroup(
    val season: RangerSeason,
    val entries: List<RosterDisplayEntry>,
    val ownedCount: Int,
)

object RosterOrganizer {

    fun buildEntries(
        rangers: List<RangerDef> = GameCatalog.rangers,
        ownedRangers: List<OwnedRanger>,
        squadIds: List<String>,
    ): List<RosterDisplayEntry> {
        val ownedById = ownedRangers.associateBy { it.rangerId }
        val squadSet = squadIds.toSet()
        return rangers.map { def ->
            val owned = ownedById[def.id]
            val unlocked = owned?.unlocked == true
            val power = if (unlocked) GameCatalog.computeRangerPower(def, owned) else GameCatalog.computeRangerPower(def, null)
            RosterDisplayEntry(
                def = def,
                owned = owned,
                isUnlocked = unlocked,
                inSquad = def.id in squadSet,
                power = power,
                level = (owned?.level ?: 1L).toInt(),
                starRank = (owned?.stars ?: 1L).toInt(),
                prestigeLevel = (owned?.prestigeLevel ?: 0L).toInt().coerceAtLeast(0),
                primaryArchetype = def.archetypeProfile.primary,
                color = def.gemColor,
            )
        }
    }

    fun filterAndSort(
        entries: List<RosterDisplayEntry>,
        state: RosterFilterState,
    ): List<RosterDisplayEntry> {
        val query = state.searchQuery.trim().lowercase()
        val filtered = entries.filter { entry ->
            val matchesQuery = query.isEmpty() ||
                entry.def.name.lowercase().contains(query) ||
                entry.def.title.lowercase().contains(query) ||
                entry.def.allSeasons.any { it.label.lowercase().contains(query) || it.badgeCode.lowercase().contains(query) } ||
                entry.def.role.lowercase().contains(query)

            val matchesOwnership = when (state.ownershipFilter) {
                RosterOwnershipFilter.ALL -> true
                RosterOwnershipFilter.OWNED -> entry.isUnlocked
                RosterOwnershipFilter.LOCKED -> !entry.isUnlocked
                RosterOwnershipFilter.IN_SQUAD -> entry.inSquad
            }

            val matchesArchetype = state.archetypeFilter == null ||
                entry.def.archetypeProfile.primary == state.archetypeFilter ||
                entry.def.archetypeProfile.secondary == state.archetypeFilter

            val matchesSeason = state.seasonFilter == null || state.seasonFilter in entry.def.allSeasons
            val matchesColor = state.colorFilter == null || entry.color == state.colorFilter

            matchesQuery && matchesOwnership && matchesArchetype && matchesSeason && matchesColor
        }

        val comparator = when (state.sortOption) {
            RosterSortOption.POWER -> compareBy<RosterDisplayEntry> { it.isUnlocked }
                .thenBy { it.power }
                .thenBy { it.def.name }
            RosterSortOption.LEVEL -> compareBy<RosterDisplayEntry> { it.isUnlocked }
                .thenBy { it.level }
                .thenBy { it.power }
            RosterSortOption.RANK -> compareBy<RosterDisplayEntry> { it.isUnlocked }
                .thenBy { it.prestigeLevel }
                .thenBy { it.starRank }
                .thenBy { it.power }
            RosterSortOption.ARCHETYPE -> compareBy<RosterDisplayEntry> { it.primaryArchetype.displayName }
                .thenByDescending { it.power }
            RosterSortOption.COLOR -> compareBy<RosterDisplayEntry> { it.color.label }
                .thenByDescending { it.power }
            RosterSortOption.SEASON -> compareBy<RosterDisplayEntry> { it.def.season.ordinal }
                .thenByDescending { it.power }
            RosterSortOption.NAME -> compareBy<RosterDisplayEntry> { it.def.name.lowercase() }
        }

        val sorted = filtered.sortedWith(comparator)
        return when (state.sortDirection) {
            RosterSortDirection.ASCENDING -> sorted
            RosterSortDirection.DESCENDING -> sorted.reversed()
        }
    }

    fun groupBySeason(entries: List<RosterDisplayEntry>): List<RosterSeasonGroup> {
        val bySeason = entries.groupBy { it.def.season }
        return RangerSeason.entries.mapNotNull { season ->
            val group = bySeason[season].orEmpty()
            if (group.isEmpty()) null
            else RosterSeasonGroup(
                season = season,
                entries = group,
                ownedCount = group.count { it.isUnlocked },
            )
        }
    }
}
