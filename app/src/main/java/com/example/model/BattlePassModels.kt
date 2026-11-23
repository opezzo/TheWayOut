package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.DragonEmerald
import com.example.ui.theme.MorphinGold
import com.example.ui.theme.RangerBlack
import com.example.ui.theme.RangerCrimson
import com.example.ui.theme.RangerYellow

enum class PassRewardCategory(val label: String) {
    SUIT_FORM("ALT SUIT FORM"),
    RANGER_SHARDS("RANGER SHARDS"),
    ZORD_SHARDS("ZORD SHARDS"),
    GRID_CREDS("GRID CREDS"),
    CURRENCY("CURRENCIES"),
    SUPPLY_KEYS("SUPPLY VAULT"),
}

enum class PassActCadence(val label: String, val accent: Color) {
    DAILY("DAILY ACT", DragonEmerald),
    WEEKLY("WEEKLY ACT", MorphinGold),
    ELITE_WEEKLY("ELITE WEEKLY", RangerCrimson),
}

/**
 * Equippable alternate Ranger Suit Form earned for free via the Morphin Wave Battle Pass
 * or Cred Offerings (Warframe Nightwave model).
 */
data class SuitFormDef(
    val id: String,
    val rangerId: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val primaryAccent: Color,
    val trimAccent: Color,
    val hpBonusPercent: Int = 0,
    val atkBonusPercent: Int = 0,
    val defBonusPercent: Int = 0,
    val spdBonus: Int = 0,
    val unlockSourceLabel: String,
) {
    fun statSummary(): String {
        val parts = mutableListOf<String>()
        if (atkBonusPercent > 0) parts += "+$atkBonusPercent% ATK"
        if (defBonusPercent > 0) parts += "+$defBonusPercent% DEF"
        if (hpBonusPercent > 0) parts += "+$hpBonusPercent% HP"
        if (spdBonus > 0) parts += "+$spdBonus SPD"
        return parts.joinToString(" • ").ifBlank { "Cosmetic Armor" }
    }
}

data class FreePassRankDef(
    val rank: Int,
    val requiredXp: Int,
    val title: String,
    val subtitle: String,
    val category: PassRewardCategory,
    val powerCoins: Int = 0,
    val morphinCrystals: Int = 0,
    val supplyKeys: Int = 0,
    val upgradeCores: Int = 0,
    val zordAlloys: Int = 0,
    val gridCreds: Int = 0,
    val shardTargetId: String? = null,
    val shardAmount: Int = 0,
    val isZordShard: Boolean = false,
    val suitFormId: String? = null,
)

data class PassActDef(
    val id: String,
    val title: String,
    val description: String,
    val cadence: PassActCadence,
    val rewardXp: Int,
    val targetCount: Int,
)

data class PassActProgress(
    val act: PassActDef,
    val currentCount: Int,
    val targetCount: Int,
    val isCompleted: Boolean,
    val isClaimed: Boolean,
) {
    val progressFraction: Float
        get() = (currentCount.toFloat() / targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

data class CredOfferingDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: PassRewardCategory,
    val credCost: Int,
    val powerCoins: Int = 0,
    val morphinCrystals: Int = 0,
    val supplyKeys: Int = 0,
    val upgradeCores: Int = 0,
    val zordAlloys: Int = 0,
    val shardTargetId: String? = null,
    val shardAmount: Int = 0,
    val isZordShard: Boolean = false,
    val suitFormId: String? = null,
)

data class PrestigeCredStatus(
    val unlockedPrestigeRanks: Int,
    val nextClaimableRank: Int?,
    val credRewardPerRank: Int = 25,
)

data class SeasonalMilestoneMarker(
    val rankDef: FreePassRankDef,
    val shortLabel: String,
    val positionFraction: Float,
    val isUnlocked: Boolean,
    val isClaimed: Boolean,
    val isClaimable: Boolean,
    val isNextMilestone: Boolean,
    val remainingXp: Int,
)

data class SeasonalPassProgressSnapshot(
    val currentLevel: Int,
    val baseRank: Int,
    val prestigeRanks: Int,
    val nextTierLevel: Int,
    val currentXp: Long,
    val xpIntoCurrentTier: Int,
    val tierXpSpan: Int,
    val remainingXpForNextTier: Int,
    val tierProgressFraction: Float,
    val seasonProgressFraction: Float,
    val nextTierReward: FreePassRankDef?,
    val nextMajorMilestone: SeasonalMilestoneMarker?,
    val milestoneMarkers: List<SeasonalMilestoneMarker>,
    val claimedBaseCount: Int,
    val claimableCount: Int,
) {
    val isPrestigeActive: Boolean
        get() = currentXp >= BattlePassCatalog.MAX_BASE_XP.toLong()
}

object BattlePassCatalog {
    const val SEASON_TITLE = "MORPHIN WAVE: SHATTERED GRID"
    const val XP_PER_RANK = 100
    const val MAX_BASE_RANK = 15
    const val MAX_BASE_XP = MAX_BASE_RANK * XP_PER_RANK
    const val PRESTIGE_CREDS_PER_RANK = 25

    val suitForms: List<SuitFormDef> = listOf(
        SuitFormDef(
            id = "suit_mmpr_red_dragon_shield",
            rangerId = "mmpr_red",
            name = "Dragon Shield Red",
            subtitle = "Golden Dragon Armor Plating",
            description = "Jason channels Tommy's golden Dragon Shield and Dragon Dagger resonance in battle.",
            primaryAccent = RangerCrimson,
            trimAccent = MorphinGold,
            atkBonusPercent = 6,
            defBonusPercent = 6,
            unlockSourceLabel = "Free Morphin Wave • Rank 5",
        ),
        SuitFormDef(
            id = "suit_mmpr_green_metallic",
            rangerId = "mmpr_green",
            name = "Metallic Emerald Armor",
            subtitle = "90s Shimmering Grid Plate",
            description = "High-gloss metallic energy armor forged from Zeo crystal refraction.",
            primaryAccent = DragonEmerald,
            trimAccent = RangerYellow,
            atkBonusPercent = 8,
            spdBonus = 5,
            unlockSourceLabel = "Free Morphin Wave • Rank 10",
        ),
        SuitFormDef(
            id = "suit_dino_black_super",
            rangerId = "dino_black",
            name = "Super Dino Brachio",
            subtitle = "Awakened Dino-Gem Mode",
            description = "Reinforced obsidian spikes surge with primal Dino Gem armor plating.",
            primaryAccent = RangerBlack,
            trimAccent = MorphinGold,
            hpBonusPercent = 6,
            defBonusPercent = 8,
            unlockSourceLabel = "Free Morphin Wave • Rank 12",
        ),
        SuitFormDef(
            id = "suit_mmpr_green_white_tiger",
            rangerId = "mmpr_green",
            name = "White Tiger Paradigm",
            subtitle = "Legendary Tigerzord Regalia",
            description = "Gold-crested Saba armor channeling the White Light of Goodness.",
            primaryAccent = MorphinGold,
            trimAccent = DragonEmerald,
            atkBonusPercent = 10,
            defBonusPercent = 8,
            unlockSourceLabel = "Free Morphin Wave • Rank 15",
        ),
        SuitFormDef(
            id = "suit_mmpr_red_metallic",
            rangerId = "mmpr_red",
            name = "Metallic Crimson Armor",
            subtitle = "90s Command Center Alloy",
            description = "Classic shimmering crimson battle armor engineered for deep-space assaults.",
            primaryAccent = RangerCrimson,
            trimAccent = RangerYellow,
            hpBonusPercent = 5,
            atkBonusPercent = 7,
            unlockSourceLabel = "Free Cred Shop • 60 Grid Creds",
        ),
        SuitFormDef(
            id = "suit_spd_shadow_swat",
            rangerId = "spd_shadow",
            name = "SWAT Tactical Armor",
            subtitle = "Delta Command Overdrive",
            description = "Heavy tactical stealth vest equipped with hyper-targeting visor optics.",
            primaryAccent = DragonEmerald,
            trimAccent = MorphinGold,
            atkBonusPercent = 8,
            defBonusPercent = 5,
            unlockSourceLabel = "Free Cred Shop • 60 Grid Creds",
        ),
    )

    /**
     * 100% Free 15-Rank Battle Pass (Warframe Nightwave model: zero paid track).
     */
    val freeRanks: List<FreePassRankDef> = listOf(
        FreePassRankDef(
            rank = 1,
            requiredXp = 100,
            title = "50 Grid Creds + 300 Coins",
            subtitle = "Spend Grid Creds freely in Cred Offerings",
            category = PassRewardCategory.GRID_CREDS,
            powerCoins = 300,
            gridCreds = 50,
        ),
        FreePassRankDef(
            rank = 2,
            requiredXp = 200,
            title = "8x Red Tyranno Shards",
            subtitle = "Unlock or promote Mighty Morphin Red",
            category = PassRewardCategory.RANGER_SHARDS,
            shardTargetId = "mmpr_red",
            shardAmount = 8,
        ),
        FreePassRankDef(
            rank = 3,
            requiredXp = 300,
            title = "50 Crystals + 4 Upgrade Cores",
            subtitle = "Morpher Gear & Vault currencies",
            category = PassRewardCategory.CURRENCY,
            morphinCrystals = 50,
            upgradeCores = 4,
        ),
        FreePassRankDef(
            rank = 4,
            requiredXp = 400,
            title = "8x Dino Crimson Shards",
            subtitle = "Recruit Dino Thunder Red Ranger",
            category = PassRewardCategory.RANGER_SHARDS,
            shardTargetId = "dino_red",
            shardAmount = 8,
        ),
        FreePassRankDef(
            rank = 5,
            requiredXp = 500,
            title = "Dragon Shield Red Suit",
            subtitle = "Alternate Suit Form for Red Tyranno (+6% ATK/DEF)",
            category = PassRewardCategory.SUIT_FORM,
            suitFormId = "suit_mmpr_red_dragon_shield",
        ),
        FreePassRankDef(
            rank = 6,
            requiredXp = 600,
            title = "50 Grid Creds + 2 Supply Keys",
            subtitle = "Free Cred Shop funds & Vault Keys",
            category = PassRewardCategory.GRID_CREDS,
            supplyKeys = 2,
            gridCreds = 50,
        ),
        FreePassRankDef(
            rank = 7,
            requiredXp = 700,
            title = "10x Dragonzord Shards",
            subtitle = "Assemble the legendary Emerald Zord",
            category = PassRewardCategory.ZORD_SHARDS,
            shardTargetId = "zord_dragonzord",
            shardAmount = 10,
            isZordShard = true,
        ),
        FreePassRankDef(
            rank = 8,
            requiredXp = 800,
            title = "10x SPD Shadow Shards",
            subtitle = "Recruit Commander Cruger's Shadow Ranger",
            category = PassRewardCategory.RANGER_SHARDS,
            shardTargetId = "spd_shadow",
            shardAmount = 10,
        ),
        FreePassRankDef(
            rank = 9,
            requiredXp = 900,
            title = "75 Crystals + 5 Zord Alloys",
            subtitle = "Megazord Hangar upgrade bundle",
            category = PassRewardCategory.CURRENCY,
            morphinCrystals = 75,
            zordAlloys = 5,
        ),
        FreePassRankDef(
            rank = 10,
            requiredXp = 1000,
            title = "Metallic Emerald Armor Suit",
            subtitle = "Alternate Suit Form for Green Dragon (+8% ATK, +5 SPD)",
            category = PassRewardCategory.SUIT_FORM,
            suitFormId = "suit_mmpr_green_metallic",
        ),
        FreePassRankDef(
            rank = 11,
            requiredXp = 1100,
            title = "75 Grid Creds + 600 Coins",
            subtitle = "Stock up for Alternate Suits in Cred Shop",
            category = PassRewardCategory.GRID_CREDS,
            powerCoins = 600,
            gridCreds = 75,
        ),
        FreePassRankDef(
            rank = 12,
            requiredXp = 1200,
            title = "Super Dino Brachio Suit",
            subtitle = "Alternate Suit Form for Dino Brachio (+8% DEF, +6% HP)",
            category = PassRewardCategory.SUIT_FORM,
            suitFormId = "suit_dino_black_super",
        ),
        FreePassRankDef(
            rank = 13,
            requiredXp = 1300,
            title = "12x Green Dragon Shards",
            subtitle = "Promote Mighty Morphin Green toward 5-Star",
            category = PassRewardCategory.RANGER_SHARDS,
            shardTargetId = "mmpr_green",
            shardAmount = 12,
        ),
        FreePassRankDef(
            rank = 14,
            requiredXp = 1400,
            title = "100 Crystals + 3 Supply Keys",
            subtitle = "High-tier Command Center supply drop",
            category = PassRewardCategory.SUPPLY_KEYS,
            morphinCrystals = 100,
            supplyKeys = 3,
        ),
        FreePassRankDef(
            rank = 15,
            requiredXp = 1500,
            title = "White Tiger Paradigm Suit + 100 Creds",
            subtitle = "Capstone Alternate Suit for Green Dragon (+10% ATK, +8% DEF)",
            category = PassRewardCategory.SUIT_FORM,
            gridCreds = 100,
            suitFormId = "suit_mmpr_green_white_tiger",
        ),
    )

    val acts: List<PassActDef> = listOf(
        PassActDef(
            id = "act_squad_assembly",
            title = "Squad Formation",
            description = "Assign at least 2 Rangers to your active Morphin Squad.",
            cadence = PassActCadence.DAILY,
            rewardXp = 100,
            targetCount = 2,
        ),
        PassActDef(
            id = "act_grid_calibration",
            title = "Grid Patrol",
            description = "Complete 1 Story Mission from Command Center or Combat Hub.",
            cadence = PassActCadence.DAILY,
            rewardXp = 100,
            targetCount = 1,
        ),
        PassActDef(
            id = "act_zord_bay_online",
            title = "Zord Bay Ready",
            description = "Have at least 1 unlocked Megazord ready in your Zord Hangar.",
            cadence = PassActCadence.WEEKLY,
            rewardXp = 150,
            targetCount = 1,
        ),
        PassActDef(
            id = "act_morpher_tuning",
            title = "Morpher Tuning",
            description = "Train any Ranger to Lv.2+ or upgrade Morpher Gear to T2+.",
            cadence = PassActCadence.WEEKLY,
            rewardXp = 150,
            targetCount = 1,
        ),
        PassActDef(
            id = "act_event_vanguard",
            title = "Event Vanguard",
            description = "Clear 2 Campaign or Character Event missions.",
            cadence = PassActCadence.WEEKLY,
            rewardXp = 200,
            targetCount = 2,
        ),
        PassActDef(
            id = "act_clan_vanguard",
            title = "Command Alliance",
            description = "Join a Clan or complete 3 Story Missions.",
            cadence = PassActCadence.ELITE_WEEKLY,
            rewardXp = 300,
            targetCount = 1,
        ),
    )

    val credOfferings: List<CredOfferingDef> = listOf(
        CredOfferingDef(
            id = "cred_suit_red_metallic",
            title = "Metallic Crimson Armor",
            subtitle = "Alternate Suit for Red Tyranno (+7% ATK, +5% HP)",
            category = PassRewardCategory.SUIT_FORM,
            credCost = 60,
            suitFormId = "suit_mmpr_red_metallic",
        ),
        CredOfferingDef(
            id = "cred_suit_spd_swat",
            title = "SWAT Tactical Armor",
            subtitle = "Alternate Suit for SPD Shadow (+8% ATK, +5% DEF)",
            category = PassRewardCategory.SUIT_FORM,
            credCost = 60,
            suitFormId = "suit_spd_shadow_swat",
        ),
        CredOfferingDef(
            id = "cred_shards_green_dragon",
            title = "10x Green Dragon Shards",
            subtitle = "Direct Ranger Shard requisition",
            category = PassRewardCategory.RANGER_SHARDS,
            credCost = 40,
            shardTargetId = "mmpr_green",
            shardAmount = 10,
        ),
        CredOfferingDef(
            id = "cred_shards_solaris_knight",
            title = "10x Solaris Knight Shards",
            subtitle = "Direct Mystic Force Ranger Shards",
            category = PassRewardCategory.RANGER_SHARDS,
            credCost = 40,
            shardTargetId = "mystic_gold",
            shardAmount = 10,
        ),
        CredOfferingDef(
            id = "cred_shards_dragonzord",
            title = "10x Dragonzord Shards",
            subtitle = "Hangar Mecha Assembly Shards",
            category = PassRewardCategory.ZORD_SHARDS,
            credCost = 45,
            shardTargetId = "zord_dragonzord",
            shardAmount = 10,
            isZordShard = true,
        ),
        CredOfferingDef(
            id = "cred_pack_keys_cores",
            title = "2x Supply Keys + 5 Cores",
            subtitle = "Vault Keys & Morpher Gear Upgrade Pack",
            category = PassRewardCategory.SUPPLY_KEYS,
            credCost = 30,
            supplyKeys = 2,
            upgradeCores = 5,
        ),
        CredOfferingDef(
            id = "cred_pack_coins_alloys",
            title = "500 Power Coins + 4 Alloys",
            subtitle = "Training Coins & Zord Alloy Bundle",
            category = PassRewardCategory.CURRENCY,
            credCost = 25,
            powerCoins = 500,
            zordAlloys = 4,
        ),
    )

    fun getSuitForm(id: String?): SuitFormDef? = id?.let { target -> suitForms.find { it.id == target } }

    fun suitsForRanger(rangerId: String): List<SuitFormDef> = suitForms.filter { it.rangerId == rangerId }

    fun equippedSuitForRanger(profile: PlayerProfile, rangerId: String): SuitFormDef? {
        val suitId = profile.equippedSuits[rangerId] ?: return null
        if (suitId !in profile.unlockedSuitIds) return null
        return getSuitForm(suitId)?.takeIf { it.rangerId == rangerId }
    }

    fun currentRank(passXp: Long): Int = (passXp / XP_PER_RANK.toLong()).toInt().coerceIn(0, MAX_BASE_RANK)

    fun prestigeStatus(passXp: Long, claimedKeys: List<String>): PrestigeCredStatus {
        val extraXp = (passXp - MAX_BASE_XP.toLong()).coerceAtLeast(0L)
        val prestigeCount = (extraXp / XP_PER_RANK.toLong()).toInt()
        val nextClaimable = (1..prestigeCount).firstOrNull { offset ->
            val rankNum = MAX_BASE_RANK + offset
            "P_$rankNum" !in claimedKeys
        }?.let { MAX_BASE_RANK + it }
        return PrestigeCredStatus(
            unlockedPrestigeRanks = prestigeCount,
            nextClaimableRank = nextClaimable,
            credRewardPerRank = PRESTIGE_CREDS_PER_RANK,
        )
    }

    fun evaluateActProgress(
        act: PassActDef,
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
        zords: List<OwnedZord>,
    ): PassActProgress {
        val current = when (act.id) {
            "act_squad_assembly" -> profile.squadIds.size
            "act_grid_calibration" -> profile.completedMissions.toInt()
            "act_zord_bay_online" -> zords.count { it.unlocked }
            "act_morpher_tuning" -> if (rangers.any { it.level >= 2L || it.gearTier >= 2L }) 1 else 0
            "act_event_vanguard" -> maxOf(profile.completedMissions.toInt(), profile.missionStars.count { it.value >= 1L })
            "act_clan_vanguard" -> if (profile.clanId.isNotBlank() || profile.completedMissions >= 3L) 1 else 0
            else -> 0
        }
        val clamped = current.coerceAtMost(act.targetCount)
        return PassActProgress(
            act = act,
            currentCount = clamped,
            targetCount = act.targetCount,
            isCompleted = current >= act.targetCount,
            isClaimed = act.id in profile.completedPassActs,
        )
    }

    fun computeProgressSnapshot(profile: PlayerProfile): SeasonalPassProgressSnapshot {
        val xp = profile.passXp.coerceAtLeast(0L)
        val baseRank = currentRank(xp)
        val prestige = prestigeStatus(xp, profile.claimedPassTiers)
        val currentLevel = baseRank + prestige.unlockedPrestigeRanks
        val nextTierLevel = currentLevel + 1
        val tierSpan = XP_PER_RANK
        val xpIntoTier = (xp % tierSpan.toLong()).toInt()
        val remainingXp = (tierSpan - xpIntoTier).coerceIn(1, tierSpan)
        val tierFraction = (xpIntoTier.toFloat() / tierSpan.toFloat()).coerceIn(0f, 1f)
        val seasonFraction = (xp.toFloat() / MAX_BASE_XP.toFloat()).coerceIn(0f, 1f)
        val nextTierDef = freeRanks.firstOrNull { xp < it.requiredXp.toLong() }

        val spotlightRanks = listOf(
            5 to "Dragon Shield",
            7 to "Dragonzord",
            10 to "Metallic Suit",
            12 to "Super Brachio",
            15 to "White Tiger",
        )
        val nextUpcomingMilestoneRank = spotlightRanks
            .mapNotNull { (rank, _) -> freeRanks.find { it.rank == rank } }
            .firstOrNull { xp < it.requiredXp.toLong() }
            ?.rank

        val markers = spotlightRanks.mapNotNull { (rank, shortLabel) ->
            val rankDef = freeRanks.find { it.rank == rank } ?: return@mapNotNull null
            val unlocked = xp >= rankDef.requiredXp.toLong()
            val claimed = "F_${rankDef.rank}" in profile.claimedPassTiers
            SeasonalMilestoneMarker(
                rankDef = rankDef,
                shortLabel = shortLabel,
                positionFraction = (rankDef.rank.toFloat() / MAX_BASE_RANK.toFloat()).coerceIn(0f, 1f),
                isUnlocked = unlocked,
                isClaimed = claimed,
                isClaimable = unlocked && !claimed,
                isNextMilestone = rankDef.rank == nextUpcomingMilestoneRank,
                remainingXp = (rankDef.requiredXp.toLong() - xp).coerceAtLeast(0L).toInt(),
            )
        }

        val claimedBaseCount = profile.claimedPassTiers.count { it.startsWith("F_") }
        val claimableRankCount = freeRanks.count { rank ->
            xp >= rank.requiredXp.toLong() && "F_${rank.rank}" !in profile.claimedPassTiers
        } + if (prestige.nextClaimableRank != null) 1 else 0

        return SeasonalPassProgressSnapshot(
            currentLevel = currentLevel,
            baseRank = baseRank,
            prestigeRanks = prestige.unlockedPrestigeRanks,
            nextTierLevel = nextTierLevel,
            currentXp = xp,
            xpIntoCurrentTier = xpIntoTier,
            tierXpSpan = tierSpan,
            remainingXpForNextTier = remainingXp,
            tierProgressFraction = tierFraction,
            seasonProgressFraction = seasonFraction,
            nextTierReward = nextTierDef,
            nextMajorMilestone = markers.firstOrNull { it.isNextMilestone },
            milestoneMarkers = markers,
            claimedBaseCount = claimedBaseCount,
            claimableCount = claimableRankCount,
        )
    }

    fun countClaimableRewards(
        profile: PlayerProfile,
        rangers: List<OwnedRanger>,
        zords: List<OwnedZord>,
    ): Int {
        val rankClaims = freeRanks.count { rank ->
            profile.passXp >= rank.requiredXp && "F_${rank.rank}" !in profile.claimedPassTiers
        }
        val actClaims = acts.count { act ->
            val p = evaluateActProgress(act, profile, rangers, zords)
            p.isCompleted && !p.isClaimed
        }
        val prestigeClaim = if (prestigeStatus(profile.passXp, profile.claimedPassTiers).nextClaimableRank != null) 1 else 0
        return rankClaims + actClaims + prestigeClaim
    }
}
