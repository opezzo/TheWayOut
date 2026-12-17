package com.example.model

import kotlin.random.Random

/**
 * Definition of a dungeon-owned special Supply Chest and its matching dungeon-specific key.
 *
 * Permanent gameplay rule:
 * - A Supply Chest Key can only be earned from the dungeon that owns it ([owningDungeonId]).
 * - That key can only open a special Supply Chest whose [owningDungeonId] matches the key's dungeon.
 * - Future dungeons define their own [DungeonSupplyChestDef] with their own stable [owningDungeonId]
 *   and key balance entry in [PlayerProfile.gridDungeonSupplyKeys] without adding new global currencies
 *   or touching global [PlayerProfile.supplyKeys].
 */
data class DungeonSupplyChestDef(
    val chestId: String,
    val owningDungeonId: String,
    val dungeonDisplayName: String,
    val chestTitle: String,
    val keyDisplayName: String,
    val description: String,
    val keyCost: Long = 1L,
    val guaranteedGridCredits: Long = 90L,
    val guaranteedPowerCoins: Long = 750L,
    val guaranteedMorphinCrystals: Int = 25,
    val guaranteedMaterials: Map<ZordMaterialId, Int> = emptyMap(),
    val zordShardPool: List<String> = emptyList(),
    val zordShardPicks: Int = 2,
    val zordShardRange: IntRange = 5..8,
    val weaponDropPoolIds: List<String> = emptyList(),
    val weaponDropChancePct: Int = 50,
    val duplicateWeaponFallbackCredits: Long = 100L,
)

/**
 * Result of atomically opening a dungeon-owned special Supply Chest.
 */
data class DungeonSupplyChestOpenResult(
    val chestDef: DungeonSupplyChestDef,
    val dungeonId: String,
    val chestId: String,
    val redemptionId: String?,
    val keysConsumed: Long,
    val remainingKeysForDungeon: Long,
    val totalOpenedForDungeon: Long,
    val rewards: GridDungeonRewardBundle,
    val morphinCrystalsEarned: Int,
    val updatedProfile: PlayerProfile,
)

/**
 * Registry of special dungeon-owned Supply Chests keyed by stable dungeon IDs.
 * Future dungeons register their own [DungeonSupplyChestDef] here (or pass custom defs directly
 * to [DungeonSupplyChestEngine]) without sharing balances with Machine Moon Base.
 */
object DungeonSupplyChestCatalog {

    const val MACHINE_MOON_BASE_DUNGEON_ID: String = "grid_dungeon_machine_moon_base"
    const val MACHINE_MOON_BASE_CHEST_ID: String = "supply_chest_machine_moon_base"
    const val MACHINE_MOON_BASE_KEY_NAME: String = "Machine Moon Base Supply Chest Key"

    val MACHINE_MOON_BASE_CHEST: DungeonSupplyChestDef = DungeonSupplyChestDef(
        chestId = MACHINE_MOON_BASE_CHEST_ID,
        owningDungeonId = MACHINE_MOON_BASE_DUNGEON_ID,
        dungeonDisplayName = "Machine Moon Base",
        chestTitle = "Machine Moon Base Supply Chest",
        keyDisplayName = MACHINE_MOON_BASE_KEY_NAME,
        description = "Imperial secret cache exclusive to Machine Moon Base. Requires 1 Machine Moon Base Supply Chest Key earned from the weekly Secret Hunter milestone. Separate from global Supply Vault Keys and the 120-Credit Machine Dungeon Crate.",
        keyCost = 1L,
        guaranteedGridCredits = 90L,
        guaranteedPowerCoins = 750L,
        guaranteedMorphinCrystals = 25,
        guaranteedMaterials = mapOf(
            ZordMaterialId.X to 3,
            ZordMaterialId.Y to 3,
            ZordMaterialId.Z to 3,
            ZordMaterialId.X_A to 3,
        ),
        zordShardPool = GridDungeonCatalog.INDIVIDUAL_SUPER_ZEO_ZORD_IDS,
        zordShardPicks = 2,
        zordShardRange = 5..8,
        weaponDropPoolIds = MachineWeaponCatalog.allWeapons.map { it.id },
        weaponDropChancePct = 50,
        duplicateWeaponFallbackCredits = 100L,
    )

    val allChests: List<DungeonSupplyChestDef> = listOf(
        MACHINE_MOON_BASE_CHEST,
    )

    fun chestById(chestId: String): DungeonSupplyChestDef? =
        allChests.find { it.chestId == chestId }

    fun chestForDungeon(dungeonId: String): DungeonSupplyChestDef? =
        allChests.find { it.owningDungeonId == dungeonId }

    fun keyDisplayNameForDungeon(dungeonId: String): String =
        chestForDungeon(dungeonId)?.keyDisplayName
            ?: GridDungeonRegistry.allDungeons.find { it.id.id == dungeonId }?.let {
                "${it.name} Supply Chest Key"
            }
            ?: "Dungeon Supply Chest Key"
}

/**
 * Pure Kotlin authoritative rules engine for dungeon-specific Supply Chest Keys and special Supply Chests.
 *
 * Enforces:
 * 1. Strict per-dungeon key isolation in [PlayerProfile.gridDungeonSupplyKeys] (never touches global [PlayerProfile.supplyKeys]).
 * 2. Exact dungeon ownership validation between the key/dungeon context and the target chest.
 * 3. Atomic single-key consumption and reward payout with optional idempotent [redemptionId] ledger guard.
 * 4. Full reusability for future dungeons via parameterized [DungeonSupplyChestDef] and stable dungeon IDs.
 */
object DungeonSupplyChestEngine {

    private const val REDEMPTION_LEDGER_PREFIX = "dungeon_supply_chest:"

    fun redemptionLedgerId(
        dungeonId: String,
        chestId: String,
        redemptionId: String,
    ): String = "$REDEMPTION_LEDGER_PREFIX$dungeonId:$chestId:$redemptionId"

    fun keyBalanceForDungeon(
        profile: PlayerProfile,
        dungeonId: String,
    ): Long {
        if (dungeonId.isBlank()) return 0L
        return (profile.gridDungeonSupplyKeys[dungeonId] ?: 0L).coerceAtLeast(0L)
    }

    fun chestsOpenedForDungeon(
        profile: PlayerProfile,
        dungeonId: String,
    ): Long {
        if (dungeonId.isBlank()) return 0L
        return (profile.gridDungeonSupplyChestsOpened[dungeonId] ?: 0L).coerceAtLeast(0L)
    }

    /**
     * Grants [amount] Supply Chest Keys strictly to [dungeonId] without modifying global [PlayerProfile.supplyKeys]
     * or any other dungeon's key balance.
     */
    fun grantDungeonSupplyKey(
        profile: PlayerProfile,
        dungeonId: String,
        amount: Long = 1L,
    ): Result<PlayerProfile> {
        if (dungeonId.isBlank()) {
            return Result.failure(IllegalArgumentException("Owning dungeonId must not be blank."))
        }
        if (amount <= 0L) {
            return Result.failure(IllegalArgumentException("Key grant amount must be positive (was $amount)."))
        }
        val current = keyBalanceForDungeon(profile, dungeonId)
        val nextKeys = profile.gridDungeonSupplyKeys.toMutableMap().apply {
            this[dungeonId] = current + amount
        }
        return Result.success(
            profile.copy(
                gridDungeonSupplyKeys = nextKeys,
            ),
        )
    }

    /**
     * Validates that [presentingDungeonId] owns [chestDef], that the player holds at least [chestDef.keyCost]
     * matching keys for [chestDef.owningDungeonId], and that [redemptionId] (if provided) has not already been redeemed.
     */
    fun validateOpenRequest(
        profile: PlayerProfile,
        chestDef: DungeonSupplyChestDef,
        presentingDungeonId: String,
        redemptionId: String? = null,
    ): Result<Unit> {
        if (chestDef.owningDungeonId.isBlank() || chestDef.chestId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid dungeon supply chest definition."))
        }
        if (chestDef.keyCost <= 0L) {
            return Result.failure(IllegalArgumentException("Dungeon supply chest keyCost must be positive."))
        }
        if (presentingDungeonId != chestDef.owningDungeonId) {
            return Result.failure(
                IllegalStateException(
                    "Wrong dungeon key: ${chestDef.chestTitle} only accepts a ${chestDef.keyDisplayName} from ${chestDef.dungeonDisplayName}.",
                ),
            )
        }
        val cleanRedemptionId = redemptionId?.trim()?.takeIf { it.isNotEmpty() }
        if (cleanRedemptionId != null) {
            val ledgerId = redemptionLedgerId(chestDef.owningDungeonId, chestDef.chestId, cleanRedemptionId)
            if (ledgerId in profile.claimedRewardLedger) {
                return Result.failure(
                    IllegalStateException("This ${chestDef.chestTitle} redemption has already been processed."),
                )
            }
        }
        val available = keyBalanceForDungeon(profile, chestDef.owningDungeonId)
        if (available < chestDef.keyCost) {
            return Result.failure(
                IllegalStateException(
                    "Requires ${chestDef.keyCost} ${chestDef.keyDisplayName} to open ${chestDef.chestTitle} (Have: $available).",
                ),
            )
        }
        return Result.success(Unit)
    }

    fun rollChestRewards(
        chestDef: DungeonSupplyChestDef,
        unlockedWeaponIds: Set<String>,
        random: Random = Random.Default,
    ): Pair<GridDungeonRewardBundle, Int> {
        val zordDrops = linkedMapOf<String, Int>()
        if (chestDef.zordShardPool.isNotEmpty() && chestDef.zordShardPicks > 0) {
            val picked = chestDef.zordShardPool.shuffled(random).take(chestDef.zordShardPicks)
            val minShard = chestDef.zordShardRange.first.coerceAtLeast(1)
            val maxShard = chestDef.zordShardRange.last.coerceAtLeast(minShard)
            picked.forEach { zId ->
                zordDrops[zId] = random.nextInt(minShard, maxShard + 1)
            }
        }

        var droppedWeaponId: String? = null
        var duplicateCredits = 0L
        if (chestDef.weaponDropPoolIds.isNotEmpty() && chestDef.weaponDropChancePct > 0 &&
            random.nextInt(100) < chestDef.weaponDropChancePct
        ) {
            val unowned = chestDef.weaponDropPoolIds.filterNot { it in unlockedWeaponIds }
            val chosen = if (unowned.isNotEmpty()) {
                unowned[random.nextInt(unowned.size)]
            } else {
                chestDef.weaponDropPoolIds[random.nextInt(chestDef.weaponDropPoolIds.size)]
            }
            if (chosen in unlockedWeaponIds) {
                duplicateCredits = chestDef.duplicateWeaponFallbackCredits.coerceAtLeast(0L)
            } else {
                droppedWeaponId = chosen
            }
        }

        val bundle = GridDungeonRewardBundle(
            sourceTitle = chestDef.chestTitle,
            isWeeklyFirstMondoClear = false,
            gridDungeonCreditsEarned = chestDef.guaranteedGridCredits.coerceAtLeast(0L) + duplicateCredits,
            powerCoinsEarned = chestDef.guaranteedPowerCoins.coerceAtLeast(0L),
            zordCrystalsEarned = zordDrops,
            droppedMachineWeaponId = droppedWeaponId,
            duplicateWeaponConvertedCredits = duplicateCredits,
            bonusMaterialsEarned = chestDef.guaranteedMaterials.filterValues { it > 0 },
            bonusSuperChargedCrystals = 0,
        )
        return bundle to chestDef.guaranteedMorphinCrystals.coerceAtLeast(0)
    }

    /**
     * Atomically validates ownership & key balance, deducts exactly [chestDef.keyCost] matching key from
     * [PlayerProfile.gridDungeonSupplyKeys], records optional [redemptionId] in [PlayerProfile.claimedRewardLedger],
     * increments [PlayerProfile.gridDungeonSupplyChestsOpened] for [chestDef.owningDungeonId], and grants rewards.
     *
     * Never modifies global [PlayerProfile.supplyKeys], never modifies other dungeons' key balances,
     * and never modifies [PlayerProfile.gridDungeonChestsOpened] (reserved for the 120-credit crate).
     */
    fun computeOpenDungeonSupplyChestMutation(
        profile: PlayerProfile,
        chestDef: DungeonSupplyChestDef,
        presentingDungeonId: String = chestDef.owningDungeonId,
        redemptionId: String? = null,
        weekKey: String = GridDungeonShopCatalog.currentIsoWeekKey(),
        random: Random = Random.Default,
    ): Result<DungeonSupplyChestOpenResult> {
        val reset = GridDungeonProgressionEngine.applyWeeklyResetIfNeeded(profile, weekKey)
        val validation = validateOpenRequest(
            profile = reset,
            chestDef = chestDef,
            presentingDungeonId = presentingDungeonId,
            redemptionId = redemptionId,
        )
        if (validation.isFailure) {
            return Result.failure(validation.exceptionOrNull()!!)
        }

        val currentBalance = keyBalanceForDungeon(reset, chestDef.owningDungeonId)
        val remainingKeys = (currentBalance - chestDef.keyCost).coerceAtLeast(0L)
        val nextKeysMap = reset.gridDungeonSupplyKeys.toMutableMap().apply {
            this[chestDef.owningDungeonId] = remainingKeys
        }
        val nextOpenedCount = chestsOpenedForDungeon(reset, chestDef.owningDungeonId) + 1L
        val nextOpenedMap = reset.gridDungeonSupplyChestsOpened.toMutableMap().apply {
            this[chestDef.owningDungeonId] = nextOpenedCount
        }

        val (bundle, crystalsEarned) = rollChestRewards(
            chestDef = chestDef,
            unlockedWeaponIds = reset.unlockedMachineWeaponIds.toSet(),
            random = random,
        )

        val nextWeapons = if (!bundle.droppedMachineWeaponId.isNullOrBlank()) {
            (reset.unlockedMachineWeaponIds + bundle.droppedMachineWeaponId).distinct()
        } else {
            reset.unlockedMachineWeaponIds
        }
        val nextMaterials = reset.zordMaterials.toMutableMap()
        bundle.bonusMaterialsEarned.forEach { (mat, amt) ->
            if (amt > 0) {
                nextMaterials[mat.key] = (nextMaterials[mat.key] ?: 0L) + amt
            }
        }
        val cleanRedemptionId = redemptionId?.trim()?.takeIf { it.isNotEmpty() }
        val nextLedger = if (cleanRedemptionId != null) {
            SecureRewardClaimEngine.appendToLedger(
                reset.claimedRewardLedger,
                listOf(redemptionLedgerId(chestDef.owningDungeonId, chestDef.chestId, cleanRedemptionId)),
            )
        } else {
            reset.claimedRewardLedger
        }

        val updatedProfile = reset.copy(
            gridDungeonSupplyKeys = nextKeysMap,
            gridDungeonSupplyChestsOpened = nextOpenedMap,
            gridDungeonCredits = reset.gridDungeonCredits + bundle.gridDungeonCreditsEarned,
            powerCoins = reset.powerCoins + bundle.powerCoinsEarned,
            morphinCrystals = reset.morphinCrystals + crystalsEarned,
            unlockedMachineWeaponIds = nextWeapons,
            zordMaterials = nextMaterials,
            claimedRewardLedger = nextLedger,
        )

        return Result.success(
            DungeonSupplyChestOpenResult(
                chestDef = chestDef,
                dungeonId = chestDef.owningDungeonId,
                chestId = chestDef.chestId,
                redemptionId = cleanRedemptionId,
                keysConsumed = chestDef.keyCost,
                remainingKeysForDungeon = remainingKeys,
                totalOpenedForDungeon = nextOpenedCount,
                rewards = bundle,
                morphinCrystalsEarned = crystalsEarned,
                updatedProfile = updatedProfile,
            ),
        )
    }

    /**
     * Builds the authoritative Firestore user-document update payload for a special Dungeon Supply Chest opening.
     * Deliberately excludes global `supplyKeys` and 120-credit crate `gridDungeonChestsOpened`.
     */
    fun buildFirestoreOpenUpdateFields(
        nextProfile: PlayerProfile,
    ): Map<String, Any> = mapOf(
        "gridDungeonSupplyKeys" to nextProfile.gridDungeonSupplyKeys,
        "gridDungeonSupplyChestsOpened" to nextProfile.gridDungeonSupplyChestsOpened,
        "gridDungeonCredits" to nextProfile.gridDungeonCredits,
        "powerCoins" to nextProfile.powerCoins,
        "morphinCrystals" to nextProfile.morphinCrystals,
        "unlockedMachineWeaponIds" to nextProfile.unlockedMachineWeaponIds,
        "zordMaterials" to nextProfile.zordMaterials,
        "claimedRewardLedger" to nextProfile.claimedRewardLedger,
        "gridDungeonWeekKey" to nextProfile.gridDungeonWeekKey,
        "gridDungeonWeeklyItems" to nextProfile.gridDungeonWeeklyItems,
        "gridDungeonSolvedPuzzles" to nextProfile.gridDungeonSolvedPuzzles,
        "gridDungeonDiscoveredPuzzles" to nextProfile.gridDungeonDiscoveredPuzzles,
        "gridDungeonPermanentItems" to nextProfile.gridDungeonPermanentItems,
        "gridDungeonDiscoveredSecrets" to nextProfile.gridDungeonDiscoveredSecrets,
        "gridDungeonWeeklyClearedRooms" to nextProfile.gridDungeonWeeklyClearedRooms,
        "gridDungeonShopPurchases" to nextProfile.gridDungeonShopPurchases,
        "gridDungeonWeeklyMondoClearWeek" to nextProfile.gridDungeonWeeklyMondoClearWeek,
    )
}
