package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlue
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow
import com.example.ui.theme.ShadowViolet

enum class ExpeditionPassRewardKind(val label: String) {
    EXPEDITION_GEMS("EXPEDITION GEMS"),
    RANGER_COSTUME("RANGER COSTUME"),
    PROFILE_TITLE("TITLE"),
    PROFILE_PLAQUE("PROFILE PLAQUE"),
    WEAPON_UPGRADE("WEAPON FORGE"),
    COLOR_CRYSTALS("RANGER CRYSTALS"),
    PROGRESSION_MATERIALS("MATERIALS"),
    CURRENCIES("CURRENCIES"),
}

data class ExpeditionPassLevelDef(
    val level: Int,
    val cumulativeXpRequired: Long,
    val stepXpRequired: Long,
    val title: String,
    val subtitle: String,
    val kind: ExpeditionPassRewardKind,
    val accentColor: Color,
    val expeditionGems: Int = 0,
    val powerCoins: Int = 0,
    val morphinCrystals: Int = 0,
    val upgradeCores: Int = 0,
    val zordAlloys: Int = 0,
    val materialX: Int = 0,
    val materialY: Int = 0,
    val materialZ: Int = 0,
    val gemColor: GemColor? = null,
    val gemTier: GemTier? = null,
    val gemAmount: Int = 0,
    val suitFormId: String? = null,
    val cosmeticUnlockId: String? = null,
)

data class ExpeditionPassSnapshot(
    val totalXp: Long,
    val currentLevel: Int,
    val xpIntoCurrentLevel: Long,
    val xpNeededForNextLevel: Long,
    val progressFraction: Float,
    val isPrestigeUnlocked: Boolean,
    val prestigeCompletedCycles: Int,
    val prestigeClaimedCycles: Int,
    val claimablePrestigeCycles: Int,
    val claimableBaseLevelCount: Int,
) {
    val totalClaimableCount: Int get() = claimableBaseLevelCount + claimablePrestigeCycles
}

/**
 * Free 500-Level Expedition Pass with milestone-based XP scaling, automatic XP overflow preservation,
 * reward on every level (1..500), Prestige loop after Lv. 500, and Lv. 500 unlocks for
 * Blue Centurion, Robo Racer, and the Hidden Prestige Expedition.
 */
object ExpeditionPassCatalog {
    const val MAX_LEVEL: Int = 500
    const val PRESTIGE_XP_STEP: Long = 600L

    const val PRESTIGE_REWARD_EXPEDITION_GEMS: Int = 90
    const val PRESTIGE_REWARD_CRYSTALS: Int = 45
    const val PRESTIGE_REWARD_COINS: Int = 450
    const val PRESTIGE_REWARD_MAT_Z: Int = 2

    fun levelClaimKey(level: Int): String = "EP_$level"
    fun prestigeClaimKey(cycle: Int): String = "EP_P_$cycle"

    /**
     * Milestone-based XP requirement per level (scales smoothly at Lv. 50, 150, 300, 450).
     */
    fun stepXpForLevel(level: Int): Long = when {
        level <= 50 -> 120L
        level <= 150 -> 200L
        level <= 300 -> 300L
        level <= 450 -> 420L
        else -> 560L
    }

    private val cumulativeXpTable: LongArray = LongArray(MAX_LEVEL + 1).also { table ->
        var acc = 0L
        for (lvl in 1..MAX_LEVEL) {
            acc += stepXpForLevel(lvl)
            table[lvl] = acc
        }
    }

    val totalXpForMaxLevel: Long = cumulativeXpTable[MAX_LEVEL]

    fun cumulativeXpForLevel(level: Int): Long =
        cumulativeXpTable[level.coerceIn(0, MAX_LEVEL)]

    /**
     * Generates all 500 free pass level rewards deterministically.
     * Every level from 1..500 contains a meaningful reward.
     */
    val allLevels: List<ExpeditionPassLevelDef> = (1..MAX_LEVEL).map { level ->
        buildLevelDef(level)
    }

    fun getLevel(level: Int): ExpeditionPassLevelDef? =
        allLevels.getOrNull(level - 1)

    fun isPrestigeUnlocked(profile: PlayerProfile): Boolean =
        profile.expeditionPassXp >= totalXpForMaxLevel

    fun computeSnapshot(profile: PlayerProfile): ExpeditionPassSnapshot {
        val totalXp = profile.expeditionPassXp.coerceAtLeast(0L)
        var currentLevel = 0
        for (lvl in 1..MAX_LEVEL) {
            if (totalXp >= cumulativeXpTable[lvl]) {
                currentLevel = lvl
            } else {
                break
            }
        }
        val prestigeUnlocked = currentLevel >= MAX_LEVEL
        val xpIntoCurrent: Long
        val xpNeeded: Long
        val prestigeCycles: Int

        if (!prestigeUnlocked) {
            val prevCum = cumulativeXpTable[currentLevel]
            xpNeeded = stepXpForLevel(currentLevel + 1)
            xpIntoCurrent = (totalXp - prevCum).coerceIn(0L, xpNeeded)
            prestigeCycles = 0
        } else {
            val overflow = (totalXp - totalXpForMaxLevel).coerceAtLeast(0L)
            prestigeCycles = (overflow / PRESTIGE_XP_STEP).toInt()
            xpIntoCurrent = overflow % PRESTIGE_XP_STEP
            xpNeeded = PRESTIGE_XP_STEP
        }

        val claimedSet = profile.claimedExpeditionPassLevels.toSet()
        val ledgerSet = profile.claimedRewardLedger.toSet()
        var claimableBase = 0
        for (lvl in 1..currentLevel) {
            val isClaimed = levelClaimKey(lvl) in claimedSet ||
                SecureRewardClaimEngine.expeditionPassLevelClaimId(lvl) in ledgerSet
            if (!isClaimed) claimableBase++
        }

        val prestigeClaimed = (profile.expeditionStats["prestige_claimed"] ?: 0L).toInt().coerceAtLeast(0)
        var claimablePrestige = 0
        for (offset in 1..(prestigeCycles - prestigeClaimed).coerceAtLeast(0)) {
            val cycleIdx = prestigeClaimed + offset
            if (SecureRewardClaimEngine.expeditionPassPrestigeClaimId(cycleIdx) !in ledgerSet) {
                claimablePrestige++
            }
        }

        return ExpeditionPassSnapshot(
            totalXp = totalXp,
            currentLevel = currentLevel,
            xpIntoCurrentLevel = xpIntoCurrent,
            xpNeededForNextLevel = xpNeeded,
            progressFraction = (xpIntoCurrent.toFloat() / xpNeeded.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f),
            isPrestigeUnlocked = prestigeUnlocked,
            prestigeCompletedCycles = prestigeCycles,
            prestigeClaimedCycles = prestigeClaimed,
            claimablePrestigeCycles = claimablePrestige,
            claimableBaseLevelCount = claimableBase,
        )
    }

    private fun buildLevelDef(level: Int): ExpeditionPassLevelDef {
        val cumXp = cumulativeXpTable[level]
        val stepXp = stepXpForLevel(level)
        val colorCycle = GemColor.entries[(level - 1) % GemColor.entries.size]

        // Landmark Milestone Rewards (Costumes, Titles, Profile Plaques, Mega Gem Caches)
        return when (level) {
            50 -> ExpeditionPassLevelDef(
                level = level,
                cumulativeXpRequired = cumXp,
                stepXpRequired = stepXp,
                title = "Turbo Red Phantom Drift Suit",
                subtitle = "Ranger Costume + 120 Expedition Gems",
                kind = ExpeditionPassRewardKind.RANGER_COSTUME,
                accentColor = RangerCrimson,
                expeditionGems = 120,
                suitFormId = "suit_turbo_red_phantom",
            )
            100 -> ExpeditionPassLevelDef(
                level = level,
                cumulativeXpRequired = cumXp,
                stepXpRequired = stepXp,
                title = "Title: Turbo Accelerator",
                subtitle = "Profile Title + 150 Expedition Gems + 40 Crystals",
                kind = ExpeditionPassRewardKind.PROFILE_TITLE,
                accentColor = MorphinGold,
                expeditionGems = 150,
                morphinCrystals = 40,
                cosmeticUnlockId = "title_turbo_accelerator",
            )
            150 -> ExpeditionPassLevelDef(
                level = level,
                cumulativeXpRequired = cumXp,
                stepXpRequired = stepXp,
                title = "Turbo Blue Hydraulic Suit",
                subtitle = "Ranger Costume + 160 Expedition Gems",
                kind = ExpeditionPassRewardKind.RANGER_COSTUME,
                accentColor = RangerBlue,
                expeditionGems = 160,
                suitFormId = "suit_turbo_blue_hydraulic",
            )
            200 -> ExpeditionPassLevelDef(
                level = level,
                cumulativeXpRequired = cumXp,
                stepXpRequired = stepXp,
                title = "Plaque: Turbo Tachometer Plate",
                subtitle = "Profile Plaque + 180 Expedition Gems + 3 Mat Y",
                kind = ExpeditionPassRewardKind.PROFILE_PLAQUE,
                accentColor = RangerCrimson,
                expeditionGems = 180,
                materialY = 3,
                cosmeticUnlockId = "plate_turbo_tachometer",
            )
            250 -> ExpeditionPassLevelDef(
                level = level,
                cumulativeXpRequired = cumXp,
                stepXpRequired = stepXp,
                title = "Turbo Green Overclock Suit",
                subtitle = "Ranger Costume + 200 Expedition Gems",
                kind = ExpeditionPassRewardKind.RANGER_COSTUME,
                accentColor = DragonEmerald,
                expeditionGems = 200,
                suitFormId = "suit_turbo_green_overclock",
            )
            300 -> ExpeditionPassLevelDef(
                level = level,
                cumulativeXpRequired = cumXp,
                stepXpRequired = stepXp,
                title = "Title: Expedition Commander",
                subtitle = "Profile Title + 220 Expedition Gems + 4 Mat Z",
                kind = ExpeditionPassRewardKind.PROFILE_TITLE,
                accentColor = CyberCyan,
                expeditionGems = 220,
                materialZ = 4,
                cosmeticUnlockId = "title_expedition_commander",
            )
            350 -> ExpeditionPassLevelDef(
                level = level,
                cumulativeXpRequired = cumXp,
                stepXpRequired = stepXp,
                title = "Turbo Pink Slipstream Suit",
                subtitle = "Ranger Costume + 240 Expedition Gems",
                kind = ExpeditionPassRewardKind.RANGER_COSTUME,
                accentColor = Color(0xFFEC4899),
                expeditionGems = 240,
                suitFormId = "suit_turbo_pink_slipstream",
            )
            400 -> ExpeditionPassLevelDef(
                level = level,
                cumulativeXpRequired = cumXp,
                stepXpRequired = stepXp,
                title = "Plaque: Shift Into Turbo Crest",
                subtitle = "Profile Plaque + 280 Expedition Gems + 80 Crystals",
                kind = ExpeditionPassRewardKind.PROFILE_PLAQUE,
                accentColor = MorphinGold,
                expeditionGems = 280,
                morphinCrystals = 80,
                cosmeticUnlockId = "plate_shift_into_turbo",
            )
            475 -> ExpeditionPassLevelDef(
                level = level,
                cumulativeXpRequired = cumXp,
                stepXpRequired = stepXp,
                title = "Blue Centurion Marshal Armor",
                subtitle = "Ranger Costume + 320 Expedition Gems",
                kind = ExpeditionPassRewardKind.RANGER_COSTUME,
                accentColor = CyberCyan,
                expeditionGems = 320,
                suitFormId = "suit_centurion_marshal",
            )
            500 -> ExpeditionPassLevelDef(
                level = level,
                cumulativeXpRequired = cumXp,
                stepXpRequired = stepXp,
                title = "Centurion Prime Capstone",
                subtitle = "Unlocks Blue Centurion & Robo Racer Shop + Hidden Prestige Expedition + Title & Plaque + 500 Exp Gems",
                kind = ExpeditionPassRewardKind.PROFILE_PLAQUE,
                accentColor = MorphinGold,
                expeditionGems = 500,
                morphinCrystals = 200,
                powerCoins = 2500,
                materialZ = 6,
                cosmeticUnlockId = "plate_centurion_prime",
            )
            else -> when {
                level % 25 == 0 -> ExpeditionPassLevelDef(
                    level = level,
                    cumulativeXpRequired = cumXp,
                    stepXpRequired = stepXp,
                    title = "Turbo Milestone Gem Vault",
                    subtitle = "+${75 + level / 10} Expedition Gems • +30 Morphin Crystals",
                    kind = ExpeditionPassRewardKind.EXPEDITION_GEMS,
                    accentColor = MorphinGold,
                    expeditionGems = 75 + level / 10,
                    morphinCrystals = 30,
                )
                level % 10 == 0 -> ExpeditionPassLevelDef(
                    level = level,
                    cumulativeXpRequired = cumXp,
                    stepXpRequired = stepXp,
                    title = "Weapon Forge Cache (${colorCycle.label})",
                    subtitle = "+${3 + level / 100} Medium ${colorCycle.label} Crystals • +${4 + level / 80} Cores",
                    kind = ExpeditionPassRewardKind.WEAPON_UPGRADE,
                    accentColor = colorCycle.accent,
                    upgradeCores = 4 + level / 80,
                    gemColor = colorCycle,
                    gemTier = if (level >= 250) GemTier.LARGE else GemTier.MEDIUM,
                    gemAmount = 3 + level / 100,
                )
                level % 5 == 0 -> ExpeditionPassLevelDef(
                    level = level,
                    cumulativeXpRequired = cumXp,
                    stepXpRequired = stepXp,
                    title = "Expedition Gem Supply",
                    subtitle = "+${35 + level / 15} Expedition Gems • +${120 + level * 2} Power Coins",
                    kind = ExpeditionPassRewardKind.EXPEDITION_GEMS,
                    accentColor = CyberCyan,
                    expeditionGems = 35 + level / 15,
                    powerCoins = 120 + level * 2,
                )
                level % 4 == 0 -> ExpeditionPassLevelDef(
                    level = level,
                    cumulativeXpRequired = cumXp,
                    stepXpRequired = stepXp,
                    title = "Zord Alloy & Matrix Crate",
                    subtitle = "+${2 + level / 150} Zord Alloys • +${1 + level / 200} Zord Material",
                    kind = ExpeditionPassRewardKind.PROGRESSION_MATERIALS,
                    accentColor = DragonEmerald,
                    zordAlloys = 2 + level / 150,
                    materialX = if (level < 200) 2 else 0,
                    materialY = if (level in 200..379) 2 else 0,
                    materialZ = if (level >= 380) 1 else 0,
                )
                level % 3 == 0 -> ExpeditionPassLevelDef(
                    level = level,
                    cumulativeXpRequired = cumXp,
                    stepXpRequired = stepXp,
                    title = "${colorCycle.label} Ranger Crystals",
                    subtitle = "+${4 + level / 120} ${colorCycle.label} Crystals • +12 Expedition Gems",
                    kind = ExpeditionPassRewardKind.COLOR_CRYSTALS,
                    accentColor = colorCycle.accent,
                    expeditionGems = 12,
                    gemColor = colorCycle,
                    gemTier = if (level >= 300) GemTier.MEDIUM else GemTier.SMALL,
                    gemAmount = 4 + level / 120,
                )
                level % 2 == 0 -> ExpeditionPassLevelDef(
                    level = level,
                    cumulativeXpRequired = cumXp,
                    stepXpRequired = stepXp,
                    title = "Command Upgrade Pack",
                    subtitle = "+${150 + level * 2} Coins • +${2 + level / 125} Cores • +10 Exp Gems",
                    kind = ExpeditionPassRewardKind.CURRENCIES,
                    accentColor = RangerYellow,
                    expeditionGems = 10,
                    powerCoins = 150 + level * 2,
                    upgradeCores = 2 + level / 125,
                )
                else -> ExpeditionPassLevelDef(
                    level = level,
                    cumulativeXpRequired = cumXp,
                    stepXpRequired = stepXp,
                    title = "Expedition Gem Pouch",
                    subtitle = "+${20 + level / 25} Expedition Gems • +${10 + level / 40} Morphin Crystals",
                    kind = ExpeditionPassRewardKind.EXPEDITION_GEMS,
                    accentColor = ShadowViolet,
                    expeditionGems = 20 + level / 25,
                    morphinCrystals = 10 + level / 40,
                )
            }
        }
    }
}

enum class ExpeditionShopCategory(val label: String) {
    TURBO_ZORDS("TURBO ZORDS"),
    TURBO_RANGER_GEMS("RANGER GEMS"),
    PRESTIGE_LEGENDS("LV.500 LEGENDS"),
}

data class ExpeditionShopListingDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: ExpeditionShopCategory,
    val targetId: String,
    val isZord: Boolean,
    val gemQuantity: Int,
    val expeditionGemPrice: Long,
    val autoAssembleZordIfLocked: Boolean = false,
    val requiredExpeditionId: String? = null,
    val requiresPassLevel500: Boolean = false,
    val accentColor: Color,
)

/**
 * Permanent Expedition Credit Shop with fixed Expedition Gem prices.
 * - All 5 Individual Turbo Zords & Turbo Megazord are permanently available without shard-farming missions.
 * - Each of the 5 Turbo Ranger Gem listings unlocks permanently after first completion of its expedition.
 * - Blue Centurion Ranger Gems & Robo Racer Zord Gems unlock permanently upon completing Pass Level 500.
 */
object ExpeditionShopCatalog {

    val allListings: List<ExpeditionShopListingDef> = listOf(
        // Individual Turbo Zords (Permanent fixed prices)
        ExpeditionShopListingDef(
            id = "eshop_zord_turbo_red_lightning",
            title = "Red Lightning Turbozord",
            subtitle = "Individual Turbo Zord • Unlocks / +20 Zord Gems",
            category = ExpeditionShopCategory.TURBO_ZORDS,
            targetId = "zord_turbo_red_lightning",
            isZord = true,
            gemQuantity = 20,
            expeditionGemPrice = 180L,
            autoAssembleZordIfLocked = true,
            accentColor = RangerCrimson,
        ),
        ExpeditionShopListingDef(
            id = "eshop_zord_turbo_mountain_blaster",
            title = "Mountain Blaster Turbozord",
            subtitle = "Individual Turbo Zord • Unlocks / +20 Zord Gems",
            category = ExpeditionShopCategory.TURBO_ZORDS,
            targetId = "zord_turbo_mountain_blaster",
            isZord = true,
            gemQuantity = 20,
            expeditionGemPrice = 180L,
            autoAssembleZordIfLocked = true,
            accentColor = RangerBlue,
        ),
        ExpeditionShopListingDef(
            id = "eshop_zord_turbo_desert_thunder",
            title = "Desert Thunder Turbozord",
            subtitle = "Individual Turbo Zord • Unlocks / +20 Zord Gems",
            category = ExpeditionShopCategory.TURBO_ZORDS,
            targetId = "zord_turbo_desert_thunder",
            isZord = true,
            gemQuantity = 20,
            expeditionGemPrice = 180L,
            autoAssembleZordIfLocked = true,
            accentColor = DragonEmerald,
        ),
        ExpeditionShopListingDef(
            id = "eshop_zord_turbo_dune_star",
            title = "Dune Star Turbozord",
            subtitle = "Individual Turbo Zord • Unlocks / +20 Zord Gems",
            category = ExpeditionShopCategory.TURBO_ZORDS,
            targetId = "zord_turbo_dune_star",
            isZord = true,
            gemQuantity = 20,
            expeditionGemPrice = 180L,
            autoAssembleZordIfLocked = true,
            accentColor = RangerYellow,
        ),
        ExpeditionShopListingDef(
            id = "eshop_zord_turbo_wind_chaser",
            title = "Wind Chaser Turbozord",
            subtitle = "Individual Turbo Zord • Unlocks / +20 Zord Gems",
            category = ExpeditionShopCategory.TURBO_ZORDS,
            targetId = "zord_turbo_wind_chaser",
            isZord = true,
            gemQuantity = 20,
            expeditionGemPrice = 180L,
            autoAssembleZordIfLocked = true,
            accentColor = Color(0xFFEC4899),
        ),
        ExpeditionShopListingDef(
            id = "eshop_zord_turbo_megazord",
            title = "Turbo Megazord",
            subtitle = "Five-Turbozord Megazord • Unlocks / +25 Zord Gems",
            category = ExpeditionShopCategory.TURBO_ZORDS,
            targetId = "zord_turbo_megazord",
            isZord = true,
            gemQuantity = 25,
            expeditionGemPrice = 340L,
            autoAssembleZordIfLocked = true,
            accentColor = MorphinGold,
        ),
        // Turbo Ranger Gem Listings (Permanently unlocked on first clear of each Turbo Expedition)
        ExpeditionShopListingDef(
            id = "eshop_ranger_turbo_red",
            title = "Turbo Red Ranger Gems (x15)",
            subtitle = "Unlocked by clearing Red Lightning Highway Blitz",
            category = ExpeditionShopCategory.TURBO_RANGER_GEMS,
            targetId = "turbo_red",
            isZord = false,
            gemQuantity = 15,
            expeditionGemPrice = 100L,
            requiredExpeditionId = "exp_turbo_red",
            accentColor = RangerCrimson,
        ),
        ExpeditionShopListingDef(
            id = "eshop_ranger_turbo_blue",
            title = "Turbo Blue Ranger Gems (x15)",
            subtitle = "Unlocked by clearing Mountain Blaster Canyon Run",
            category = ExpeditionShopCategory.TURBO_RANGER_GEMS,
            targetId = "turbo_blue",
            isZord = false,
            gemQuantity = 15,
            expeditionGemPrice = 100L,
            requiredExpeditionId = "exp_turbo_blue",
            accentColor = RangerBlue,
        ),
        ExpeditionShopListingDef(
            id = "eshop_ranger_turbo_green",
            title = "Turbo Green Ranger Gems (x15)",
            subtitle = "Unlocked by clearing Desert Thunder Foundry Siege",
            category = ExpeditionShopCategory.TURBO_RANGER_GEMS,
            targetId = "turbo_green",
            isZord = false,
            gemQuantity = 15,
            expeditionGemPrice = 100L,
            requiredExpeditionId = "exp_turbo_green",
            accentColor = DragonEmerald,
        ),
        ExpeditionShopListingDef(
            id = "eshop_ranger_turbo_yellow",
            title = "Turbo Yellow Ranger Gems (x15)",
            subtitle = "Unlocked by clearing Dune Star Oasis Relay",
            category = ExpeditionShopCategory.TURBO_RANGER_GEMS,
            targetId = "turbo_yellow",
            isZord = false,
            gemQuantity = 15,
            expeditionGemPrice = 100L,
            requiredExpeditionId = "exp_turbo_yellow",
            accentColor = RangerYellow,
        ),
        ExpeditionShopListingDef(
            id = "eshop_ranger_turbo_pink",
            title = "Turbo Pink Ranger Gems (x15)",
            subtitle = "Unlocked by clearing Wind Chaser Coastal Intercept",
            category = ExpeditionShopCategory.TURBO_RANGER_GEMS,
            targetId = "turbo_pink",
            isZord = false,
            gemQuantity = 15,
            expeditionGemPrice = 100L,
            requiredExpeditionId = "exp_turbo_pink",
            accentColor = Color(0xFFEC4899),
        ),
        // Pass Lv. 500 Exclusive Permanent Listings (Blue Centurion + Robo Racer)
        ExpeditionShopListingDef(
            id = "eshop_ranger_blue_centurion",
            title = "Blue Centurion Ranger Gems (x15)",
            subtitle = "Pass Lv. 500 Unlock • Collect Gems & recruit via Roster",
            category = ExpeditionShopCategory.PRESTIGE_LEGENDS,
            targetId = "turbo_blue_centurion",
            isZord = false,
            gemQuantity = 15,
            expeditionGemPrice = 160L,
            requiresPassLevel500 = true,
            accentColor = CyberCyan,
        ),
        ExpeditionShopListingDef(
            id = "eshop_zord_robo_racer",
            title = "Robo Racer Zord Gems (x20)",
            subtitle = "Pass Lv. 500 Unlock • Blue Centurion's Partner Zord",
            category = ExpeditionShopCategory.PRESTIGE_LEGENDS,
            targetId = "zord_robo_racer",
            isZord = true,
            gemQuantity = 20,
            expeditionGemPrice = 240L,
            autoAssembleZordIfLocked = true,
            requiresPassLevel500 = true,
            accentColor = CyberCyan,
        ),
    )

    fun getListing(id: String): ExpeditionShopListingDef? = allListings.find { it.id == id }

    fun isListingUnlocked(listing: ExpeditionShopListingDef, profile: PlayerProfile): Boolean {
        if (listing.requiresPassLevel500) {
            return ExpeditionPassCatalog.isPrestigeUnlocked(profile)
        }
        val reqExp = listing.requiredExpeditionId ?: return true
        return (profile.completedExpeditionCounts[reqExp] ?: 0L) >= 1L
    }

    fun lockReason(listing: ExpeditionShopListingDef): String = when {
        listing.requiresPassLevel500 -> "Complete Expedition Pass Level 500 to unlock"
        listing.requiredExpeditionId != null -> {
            val expTitle = ExpeditionCatalog.getExpedition(listing.requiredExpeditionId)?.title ?: "Featured Expedition"
            "Complete $expTitle once to unlock"
        }
        else -> ""
    }
}
